package cn.aurorian.oasis.world;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Composes authored roots, trunks and crowns with short wood-to-wood transitions. */
public final class MainUmbrellaTreeGenerator {
    public static final int VARIANT_COUNT = 3;
    private static final Map<Integer, Template> TEMPLATES = new HashMap<>();

    private MainUmbrellaTreeGenerator() {}

    /** A nonzero variant preserves the existing explicit whole-sample selection. */
    public static Result generate(LevelAccessor level, BlockPos origin, long seed, int variant) {
        return generate(level, origin, seed, variant, variant, variant);
    }

    public static Result generate(LevelAccessor level, BlockPos origin, long seed, int roots, int trunk, int crown) {
        Plan plan = plan(origin, seed, roots, trunk, crown);
        Result r = plan.result();
        int placed = UmbrellaTreePlacement.place(level, origin, plan.blocks(), false);
        return new Result(
                r.rootVariant(),
                r.trunkVariant(),
                r.crownVariant(),
                r.rotation(),
                r.mirrored(),
                r.extraHeight(),
                placed);
    }

    public static Plan plan(BlockPos origin, long seed, int roots, int trunk, int crown) {
        RandomSource random = RandomSource.create(seed);
        int rootId = roots == 0 ? 1 + random.nextInt(VARIANT_COUNT) : roots;
        int trunkId = trunk == 0 ? 1 + random.nextInt(VARIANT_COUNT) : trunk;
        int crownId = crown == 0 ? 1 + random.nextInt(VARIANT_COUNT) : crown;
        Template rootTemplate = load(rootId);
        Template trunkTemplate = load(trunkId);
        Template crownTemplate = load(crownId);
        int quarterTurns = random.nextInt(4);
        Rotation rotation = Rotation.values()[quarterTurns];
        boolean mirrored = random.nextBoolean();
        Mirror mirror = mirrored ? Mirror.FRONT_BACK : Mirror.NONE;
        // Height variation is applied uniformly after composition by UmbrellaTreeHeight.
        int extraHeight = 0;
        Map<BlockPos, BlockState> geometry =
                UmbrellaTreePalette.prepare(compose(rootTemplate, trunkTemplate, crownTemplate, extraHeight));
        Map<BlockPos, BlockState> plan = new LinkedHashMap<>();
        for (Map.Entry<BlockPos, BlockState> block : geometry.entrySet()) {
            BlockPos relative = block.getKey();
            if (mirrored) relative = new BlockPos(-relative.getX(), relative.getY(), relative.getZ());
            BlockPos pos = relative.rotate(rotation).offset(origin);
            BlockState state = block.getValue().mirror(mirror).rotate(rotation);
            plan.put(pos, state);
        }
        return new Plan(plan, new Result(rootId, trunkId, crownId, quarterTurns * 90, mirrored, extraHeight, 0));
    }

    public record Plan(Map<BlockPos, BlockState> blocks, Result result) {}

    private static Map<BlockPos, BlockState> compose(Template roots, Template trunk, Template crown, int extraHeight) {
        int rootEnd = roots.root.getY() + 11;
        int trunkStart = trunk.root.getY() + 12;
        int trunkEnd = trunk.firstLeafY - 9;
        int crownStart = crown.firstLeafY - 8;
        Map<BlockPos, BlockState> result = new LinkedHashMap<>();
        BlockPos rootOffset = BlockPos.ZERO.subtract(roots.root);
        addPart(result, roots, roots.root.getY(), rootEnd, rootOffset, Integer.MAX_VALUE, 0);
        List<BlockPos> lower = section(roots, rootEnd, rootOffset);
        // Preserve the sample's original adjacent cross-sections whenever possible.
        int rootGap = roots == trunk ? 1 : 4;
        BlockPos trunkOffset = roots == trunk
                ? rootOffset
                : center(lower).above(rootGap).subtract(center(section(trunk, trunkStart, BlockPos.ZERO)));
        int seam = trunkStart + (trunkEnd - trunkStart) / 2;
        addPart(result, trunk, trunkStart, trunkEnd, trunkOffset, seam, extraHeight);
        List<BlockPos> upper = section(trunk, trunkStart, trunkOffset);
        if (rootGap > 1) bridge(result, lower, upper);
        lower = section(trunk, trunkEnd, trunkOffset.above(extraHeight));
        int crownGap = trunk == crown ? 1 : 4;
        BlockPos crownOffset = trunk == crown
                ? trunkOffset.above(extraHeight)
                : center(lower).above(crownGap).subtract(center(section(crown, crownStart, BlockPos.ZERO)));
        upper = section(crown, crownStart, crownOffset);
        addPart(result, crown, crownStart, Integer.MAX_VALUE, crownOffset, Integer.MAX_VALUE, 0);
        if (crownGap > 1) bridge(result, lower, upper);
        return result;
    }

    private static void addPart(
            Map<BlockPos, BlockState> result,
            Template template,
            int low,
            int high,
            BlockPos offset,
            int seam,
            int extraHeight) {
        for (TreeBlock block : template.blocks) {
            int y = block.pos.getY();
            if (y < low || y > high) continue;
            int copies = y == seam ? extraHeight + 1 : 1;
            for (int i = 0; i < copies; i++) {
                int lift = y > seam ? extraHeight : i;
                result.put(block.pos.offset(offset).above(lift), block.state);
            }
        }
    }

    private static List<BlockPos> section(Template template, int y, BlockPos offset) {
        List<BlockPos> result = new ArrayList<>();
        for (TreeBlock block : template.blocks) {
            if (block.pos.getY() == y && UmbrellaTreePalette.isWood(block.state)) {
                result.add(block.pos.offset(offset));
            }
        }
        if (result.isEmpty()) throw new IllegalStateException("树木模块缺少连接截面。");
        return result;
    }

    private static BlockPos center(List<BlockPos> points) {
        long x = 0, z = 0;
        for (BlockPos point : points) {
            x += point.getX();
            z += point.getZ();
        }
        return new BlockPos(
                (int) Math.round((double) x / points.size()), points.get(0).getY(), (int)
                        Math.round((double) z / points.size()));
    }

    private static void bridge(Map<BlockPos, BlockState> result, List<BlockPos> lower, List<BlockPos> upper) {
        // Match both ways so every cut wood column joins the opposite section.
        // Only sweep existing wood columns: do not fill the hollow center with a disk.
        for (BlockPos point : lower) connect(result, point, nearest(point, upper));
        for (BlockPos point : upper) connect(result, nearest(point, lower), point);
    }

    private static BlockPos nearest(BlockPos point, List<BlockPos> candidates) {
        return candidates.stream()
                .min(Comparator.comparingDouble(point::distSqr))
                .orElseThrow();
    }

    private static void connect(Map<BlockPos, BlockState> result, BlockPos from, BlockPos to) {
        BlockPos previous = from;
        int steps = Math.max(1, from.distManhattan(to) * 2);
        for (int i = 1; i <= steps; i++) {
            double t = (double) i / steps;
            BlockPos next = new BlockPos(
                    (int) Math.round(from.getX() + (to.getX() - from.getX()) * t),
                    (int) Math.round(from.getY() + (to.getY() - from.getY()) * t),
                    (int) Math.round(from.getZ() + (to.getZ() - from.getZ()) * t));
            // Face-connected steps avoid diagonal-only joints in thin shell walls.
            while (!previous.equals(next)) {
                if (previous.getX() != next.getX())
                    previous = previous.offset(Integer.signum(next.getX() - previous.getX()), 0, 0);
                else if (previous.getZ() != next.getZ())
                    previous = previous.offset(0, 0, Integer.signum(next.getZ() - previous.getZ()));
                else previous = previous.above(Integer.signum(next.getY() - previous.getY()));
                result.putIfAbsent(previous, Blocks.BIRCH_WOOD.defaultBlockState());
            }
        }
    }

    private static synchronized Template load(int variant) {
        if (variant < 1 || variant > VARIANT_COUNT)
            throw new IllegalArgumentException("Unknown tree variant: " + variant);
        if (TEMPLATES.containsKey(variant)) return TEMPLATES.get(variant);
        String path = "/data/oasis/structures/main_umbrella_tree_" + variant + ".nbt";
        try (InputStream stream = MainUmbrellaTreeGenerator.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing " + path);
            CompoundTag data = NbtIo.readCompressed(stream, net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            ListTag paletteTags = data.getList("palette", Tag.TAG_COMPOUND);
            List<BlockState> palette = new ArrayList<>();
            for (int i = 0; i < paletteTags.size(); i++) {
                palette.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), paletteTags.getCompound(i)));
            }
            List<TreeBlock> blocks = new ArrayList<>();
            int bottom = Integer.MAX_VALUE;
            int firstLeaf = Integer.MAX_VALUE;
            ListTag blockTags = data.getList("blocks", Tag.TAG_COMPOUND);
            for (int i = 0; i < blockTags.size(); i++) {
                CompoundTag block = blockTags.getCompound(i);
                BlockState state = palette.get(block.getInt("state"));
                // These samples contain only birch wood and mangrove foliage;
                // exclude captured ground, air and all entities.
                if (!UmbrellaTreePalette.isWood(state) && !UmbrellaTreePalette.isLeaves(state)) continue;
                ListTag xyz = block.getList("pos", Tag.TAG_INT);
                BlockPos pos = new BlockPos(xyz.getInt(0), xyz.getInt(1), xyz.getInt(2));
                if (UmbrellaTreePalette.isLeaves(state)) {
                    firstLeaf = Math.min(firstLeaf, pos.getY());
                } else {
                    bottom = Math.min(bottom, pos.getY());
                }
                blocks.add(new TreeBlock(pos, state));
            }
            if (bottom == Integer.MAX_VALUE || firstLeaf <= bottom || firstLeaf == Integer.MAX_VALUE) {
                throw new IOException("Invalid tree geometry: " + path);
            }
            long x = 0;
            long z = 0;
            int roots = 0;
            for (TreeBlock block : blocks) {
                if (UmbrellaTreePalette.isWood(block.state) && block.pos.getY() <= bottom + 2) {
                    x += block.pos.getX();
                    z += block.pos.getZ();
                    roots++;
                }
            }
            BlockPos root =
                    new BlockPos((int) Math.round((double) x / roots), bottom, (int) Math.round((double) z / roots));
            Template template = new Template(List.copyOf(blocks), root, firstLeaf);
            TEMPLATES.put(variant, template);
            return template;
        } catch (IOException exception) {
            throw new IllegalStateException("无法读取第三种树结构：" + exception.getMessage(), exception);
        }
    }

    public record Result(
            int rootVariant,
            int trunkVariant,
            int crownVariant,
            int rotation,
            boolean mirrored,
            int extraHeight,
            int placed) {}

    private record Template(List<TreeBlock> blocks, BlockPos root, int firstLeafY) {}

    private record TreeBlock(BlockPos pos, BlockState state) {}
}
