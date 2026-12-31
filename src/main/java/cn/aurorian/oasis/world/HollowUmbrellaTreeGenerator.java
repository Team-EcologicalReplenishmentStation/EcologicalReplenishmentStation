package cn.aurorian.oasis.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Places the authored tree without changing its proportions, branches or canopy. */
public final class HollowUmbrellaTreeGenerator {
    public static final int VARIANT_COUNT = 2;
    private static final Map<Integer, Template> TEMPLATES = new HashMap<>();

    private HollowUmbrellaTreeGenerator() {}

    /** Origin is the standing position, one block above the marked ground layer. */
    public static Result generate(LevelAccessor level, BlockPos origin, long seed, int variant) {
        Plan plan = plan(origin, seed, variant);
        return new Result(plan.variant(), UmbrellaTreePlacement.place(level, origin, plan.blocks(), true));
    }

    public static Plan plan(BlockPos origin, long seed, int variant) {
        RandomSource random = RandomSource.create(seed);
        int selected = variant == 0 ? 1 + random.nextInt(VARIANT_COUNT) : variant;
        Template template = getTemplate(selected);
        Rotation rotation = Rotation.values()[random.nextInt(4)];
        Mirror mirror = random.nextBoolean() ? Mirror.FRONT_BACK : Mirror.NONE;
        Map<BlockPos, BlockState> placed = new HashMap<>();
        Map<BlockPos, BlockState> source = new HashMap<>();
        for (TreeBlock block : template.blocks) source.put(block.pos, block.state);
        for (var entry : UmbrellaTreePalette.prepare(source).entrySet()) {
            TreeBlock block = new TreeBlock(entry.getKey(), entry.getValue());
            BlockPos relative = block.pos.subtract(template.anchor);
            if (mirror == Mirror.FRONT_BACK)
                relative = new BlockPos(-relative.getX(), relative.getY(), relative.getZ());
            BlockPos pos = relative.rotate(rotation).offset(origin);
            BlockState state = block.state.mirror(mirror).rotate(rotation);
            placed.put(pos, state);
        }
        return new Plan(selected, placed);
    }

    public record Plan(int variant, Map<BlockPos, BlockState> blocks) {}

    private static synchronized Template getTemplate(int variant) {
        if (variant < 1 || variant > VARIANT_COUNT) throw new IllegalArgumentException("Invalid variant: " + variant);
        if (TEMPLATES.containsKey(variant)) return TEMPLATES.get(variant);
        try (InputStream stream = HollowUmbrellaTreeGenerator.class.getResourceAsStream(
                "/data/oasis/structures/hollow_umbrella_tree_" + variant + ".nbt")) {
            if (stream == null) throw new IOException("Missing second-tree template");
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
            Integer groundY = null;
            ListTag blockTags = data.getList("blocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < blockTags.size(); i++) {
                CompoundTag block = blockTags.getCompound(i);
                BlockState state = palette.get(block.getInt("state"));
                ListTag pos = block.getList("pos", Tag.TAG_INT);
                if (state.is(Blocks.GRASS_BLOCK)) {
                    if (groundY != null && groundY != pos.getInt(1)) throw new IOException("Non-flat ground markers");
                    groundY = pos.getInt(1);
                    continue;
                }
                if (state.isAir() || state.is(Blocks.STRUCTURE_VOID) || state.is(Blocks.DIRT)) continue;
                blocks.add(new TreeBlock(new BlockPos(pos.getInt(0), pos.getInt(1), pos.getInt(2)), state));
            }
            // Ground markers determine placement but are never copied; entities are ignored.
            if (groundY == null) throw new IOException("Missing ground markers");
            long x = 0, z = 0;
            int roots = 0;
            for (TreeBlock block : blocks) {
                if (UmbrellaTreePalette.isWood(block.state) && block.pos.getY() <= groundY + 2) {
                    x += block.pos.getX();
                    z += block.pos.getZ();
                    roots++;
                }
            }
            if (roots == 0) throw new IOException("Missing roots at ground");
            BlockPos anchor = new BlockPos(
                    (int) Math.round((double) x / roots), groundY + 1, (int) Math.round((double) z / roots));
            Template template = new Template(List.copyOf(blocks), anchor);
            TEMPLATES.put(variant, template);
            return template;
        } catch (IOException exception) {
            throw new IllegalStateException("无法读取树木结构资源：" + exception.getMessage(), exception);
        }
    }

    public record Result(int variant, int placed) {}

    private record Template(List<TreeBlock> blocks, BlockPos anchor) {}

    private record TreeBlock(BlockPos pos, BlockState state) {}
}
