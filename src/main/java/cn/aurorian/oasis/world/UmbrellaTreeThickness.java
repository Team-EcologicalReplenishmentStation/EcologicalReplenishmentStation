package cn.aurorian.oasis.world;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Safe trunk thickening variants. They only add exterior wood, never cut authored wood. */
final class UmbrellaTreeThickness {
    private UmbrellaTreeThickness() {}

    static Map<BlockPos, BlockState> vary(Map<BlockPos, BlockState> source, long seed) {
        int mode = (int) Math.floorMod(seed ^ 0xD1B54A32D192ED03L, 4L);
        if (mode == 0) return source;
        int bottom = source.entrySet().stream()
                .filter(e -> UmbrellaTreePalette.isWood(e.getValue()))
                .mapToInt(e -> e.getKey().getY())
                .min()
                .orElse(0);
        int firstLeaf = source.entrySet().stream()
                .filter(e -> UmbrellaTreePalette.isLeaves(e.getValue()))
                .mapToInt(e -> e.getKey().getY())
                .min()
                .orElse(bottom);
        Map<BlockPos, BlockState> result = new LinkedHashMap<>(source);
        for (int y = bottom + 3; y < firstLeaf - 3; y++) {
            Set<BlockPos> slice = new HashSet<>();
            for (var entry : source.entrySet()) {
                if (entry.getKey().getY() == y && UmbrellaTreePalette.isWood(entry.getValue()))
                    slice.add(entry.getKey());
            }
            if (slice.isEmpty()) continue;
            Set<BlockPos> exterior = exteriorAir(slice);
            for (BlockPos wood : slice) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos next = wood.relative(direction);
                    if (!exterior.contains(next)) continue;
                    // A: one-sided shell, B: two-sided shell, C: alternating shell.
                    boolean add = mode == 1
                            || (mode == 2 && ((y + wood.getX() + wood.getZ()) & 1) == 0)
                            || (mode == 3 && (y - bottom) % 3 != 1);
                    if (add) result.putIfAbsent(next, source.get(wood));
                }
            }
        }
        return UmbrellaTreePalette.prepare(result);
    }

    private static Set<BlockPos> exteriorAir(Set<BlockPos> slice) {
        int minX = slice.stream().mapToInt(BlockPos::getX).min().orElse(0) - 2;
        int maxX = slice.stream().mapToInt(BlockPos::getX).max().orElse(0) + 2;
        int minZ = slice.stream().mapToInt(BlockPos::getZ).min().orElse(0) - 2;
        int maxZ = slice.stream().mapToInt(BlockPos::getZ).max().orElse(0) + 2;
        BlockPos start = new BlockPos(minX, 0, minZ);
        Set<BlockPos> outside = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        outside.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            BlockPos p = queue.removeFirst();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = p.relative(direction);
                if (next.getX() < minX
                        || next.getX() > maxX
                        || next.getZ() < minZ
                        || next.getZ() > maxZ
                        || next.getY() != 0
                        || slice.contains(next)
                        || !outside.add(next)) continue;
                queue.addLast(next);
            }
        }
        return outside;
    }
}
