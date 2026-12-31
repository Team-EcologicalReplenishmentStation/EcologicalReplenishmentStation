package cn.aurorian.oasis.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Places the authored tree without changing its proportions, branches or canopy. */
public final class LeaningUmbrellaTreeGenerator {
    // Root position in the reference structure, rather than its bounding-box corner.
    private static final BlockPos ROOT = new BlockPos(39, 0, 54);
    private static List<TreeBlock> template;

    private LeaningUmbrellaTreeGenerator() {}

    /** Seed changes only orientation; zero keeps the reference orientation. */
    public static int generate(LevelAccessor level, BlockPos origin, long seed) {
        return UmbrellaTreePlacement.place(level, origin, plan(origin, seed), false);
    }

    public static Map<BlockPos, BlockState> plan(BlockPos origin, long seed) {
        Rotation rotation =
                switch ((int) Math.floorMod(seed, 4L)) {
                    case 1 -> Rotation.CLOCKWISE_90;
                    case 2 -> Rotation.CLOCKWISE_180;
                    case 3 -> Rotation.COUNTERCLOCKWISE_90;
                    default -> Rotation.NONE;
                };
        Map<BlockPos, BlockState> placed = new LinkedHashMap<>();
        Map<BlockPos, BlockState> source = new LinkedHashMap<>();
        for (TreeBlock block : getTemplate()) source.put(block.pos, block.state);
        for (var entry : UmbrellaTreePalette.prepare(source).entrySet()) {
            TreeBlock block = new TreeBlock(entry.getKey(), entry.getValue());
            BlockPos pos = block.pos.subtract(ROOT).rotate(rotation).offset(origin);
            BlockState state = block.state.rotate(rotation);
            placed.put(pos, state);
        }
        return placed;
    }

    private static synchronized List<TreeBlock> getTemplate() {
        if (template != null) return template;
        try (InputStream stream =
                LeaningUmbrellaTreeGenerator.class.getResourceAsStream("/data/oasis/structures/leaning_umbrella_tree.nbt")) {
            if (stream == null) throw new IOException("Missing leaning_umbrella_tree.nbt");
            CompoundTag data = NbtIo.readCompressed(stream, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            ListTag paletteTags = data.getList("palette", Tag.TAG_COMPOUND);
            List<BlockState> palette = new ArrayList<>();
            for (int i = 0; i < paletteTags.size(); i++) {
                BlockState state =
                        NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), paletteTags.getCompound(i));
                if (state.is(Blocks.STRIPPED_BIRCH_WOOD) || state.is(Blocks.STRIPPED_BIRCH_LOG)) {
                    state = Blocks.BIRCH_WOOD
                            .defaultBlockState()
                            .setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
                }
                palette.add(state);
            }
            List<TreeBlock> blocks = new ArrayList<>();
            ListTag blockTags = data.getList("blocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < blockTags.size(); i++) {
                CompoundTag block = blockTags.getCompound(i);
                BlockState state = palette.get(block.getInt("state"));
                if (state.isAir() || state.is(Blocks.STRUCTURE_VOID)) continue;
                ListTag pos = block.getList("pos", Tag.TAG_INT);
                blocks.add(new TreeBlock(new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2)), state));
            }
            // Read blocks only, excluding the reference's chicken and dropped egg.
            template = List.copyOf(blocks);
            return template;
        } catch (IOException exception) {
            throw new IllegalStateException("无法读取树木结构资源：" + exception.getMessage(), exception);
        }
    }

    private record TreeBlock(BlockPos pos, BlockState state) {}
}
