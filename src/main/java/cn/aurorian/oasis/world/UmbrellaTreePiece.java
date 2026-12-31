package cn.aurorian.oasis.world;

import cn.aurorian.oasis.init.OasisBlocks;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public final class UmbrellaTreePiece extends StructurePiece {
    private final UmbrellaTreeKind kind;
    private final BlockPos origin;
    private final long seed;
    private Map<BlockPos, BlockState> blocks;

    public UmbrellaTreePiece(UmbrellaTreeKind kind, BlockPos origin, long seed, Map<BlockPos, BlockState> blocks) {
        super(OasisTreeWorldgen.UMBRELLA_TREE_PIECE.get(), 0, bounds(blocks, origin));
        this.kind = kind;
        this.origin = origin;
        this.seed = seed;
        this.blocks = blocks;
        setOrientation(null);
    }

    public UmbrellaTreePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(OasisTreeWorldgen.UMBRELLA_TREE_PIECE.get(), tag);
        kind = UmbrellaTreeKind.valueOf(tag.getString("TreeKind"));
        origin = BlockPos.of(tag.getLong("Origin"));
        seed = tag.getLong("TreeSeed");
    }

    private static BoundingBox bounds(Map<BlockPos, BlockState> blocks, BlockPos origin) {
        BoundingBox box = BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow();
        return new BoundingBox(
                box.minX(), Math.min(box.minY(), origin.getY() - 12), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putString("TreeKind", kind.name());
        tag.putLong("Origin", origin.asLong());
        tag.putLong("TreeSeed", seed);
    }

    private synchronized Map<BlockPos, BlockState> blocks() {
        if (blocks == null) blocks = kind.plan(origin, seed);
        return blocks;
    }

    @Override
    public void postProcess(
            WorldGenLevel level,
            StructureManager manager,
            ChunkGenerator generator,
            RandomSource random,
            BoundingBox chunkBox,
            ChunkPos chunk,
            BlockPos pivot) {
        Map<BlockPos, BlockState> plan = blocks();
        for (var entry : plan.entrySet()) {
            BlockPos pos = entry.getKey();
            if (!chunkBox.isInside(pos)) continue;
            BlockState state = entry.getValue();
            // Intersecting crowns must never replace supporting wood with leaves.
            if (!(UmbrellaTreePalette.isLeaves(state) && UmbrellaTreePalette.isWood(level.getBlockState(pos))))
                level.setBlock(pos, state, 2);
            // Extend only ground-level wood columns, preserving each hollow center.
            if (pos.getY() <= origin.getY() + 1
                    && UmbrellaTreePalette.isWood(state)
                    && !plan.containsKey(pos.below())) {
                for (int depth = 1; depth <= 12; depth++) {
                    BlockPos below = pos.below(depth);
                    if (!chunkBox.isInside(below) || level.isOutsideBuildHeight(below)) break;
                    BlockState old = level.getBlockState(below);
                    if (!old.canBeReplaced() || !old.getFluidState().isEmpty()) break;
                    level.setBlock(below, OasisBlocks.UMBRELLA_TREE.get().defaultBlockState(), 2);
                }
            }
        }
    }
}
