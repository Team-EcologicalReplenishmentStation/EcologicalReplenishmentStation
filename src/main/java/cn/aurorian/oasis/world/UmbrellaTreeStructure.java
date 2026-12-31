package cn.aurorian.oasis.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/** Structures can span all chunks of an authored tree without feature-region write limits. */
public final class UmbrellaTreeStructure extends Structure {
    public static final MapCodec<UmbrellaTreeStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    settingsCodec(instance),
                    UmbrellaTreeKind.CODEC.fieldOf("tree").forGetter(tree -> tree.kind))
            .apply(instance, UmbrellaTreeStructure::new));
    private final UmbrellaTreeKind kind;

    public UmbrellaTreeStructure(StructureSettings settings, UmbrellaTreeKind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().getMiddleBlockX();
        int z = context.chunkPos().getMiddleBlockZ();
        int y = surface(context, x, z);
        BlockPos origin = new BlockPos(x, y, z);
        // Check the noise source, not distant chunks which have not yet been generated.
        if (y <= context.chunkGenerator().getSeaLevel()
                || !context.validBiome()
                        .test(context.biomeSource()
                                .getNoiseBiome(
                                        x >> 2,
                                        y >> 2,
                                        z >> 2,
                                        context.randomState().sampler()))) return Optional.empty();
        long seed = context.random().nextLong();
        Map<BlockPos, BlockState> plan = kind.plan(origin, seed);
        Map<Long, Integer> heights = new HashMap<>();
        for (var entry : plan.entrySet()) {
            BlockPos pos = entry.getKey();
            if (context.heightAccessor().isOutsideBuildHeight(pos)) return Optional.empty();
            // Sample slopes on an eight-block grid instead of thousands of expensive noise columns.
            int sx = Math.floorDiv(pos.getX(), 8) * 8;
            int sz = Math.floorDiv(pos.getZ(), 8) * 8;
            int ground = heights.computeIfAbsent(BlockPos.asLong(sx, 0, sz), ignored -> surface(context, sx, sz));
            if (pos.getY() <= y + 2 && UmbrellaTreePalette.isWood(entry.getValue())) {
                if (ground <= context.chunkGenerator().getSeaLevel() || Math.abs(ground - y) > 6)
                    return Optional.empty();
            } else if (pos.getY() > y + 8 && ground >= pos.getY() - 2) {
                return Optional.empty();
            }
        }
        UmbrellaTreePiece piece = new UmbrellaTreePiece(kind, origin, seed, plan);
        return Optional.of(new GenerationStub(origin, builder -> builder.addPiece(piece)));
    }

    private static int surface(GenerationContext context, int x, int z) {
        return context.chunkGenerator()
                .getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
    }

    @Override
    public StructureType<?> type() {
        return OasisTreeWorldgen.UMBRELLA_TREE.get();
    }
}
