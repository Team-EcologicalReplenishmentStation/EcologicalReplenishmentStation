package cn.aurorian.oasis.world;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Small, support-safe canopy variations: authored leaves remain untouched, only edge leaves are added. */
final class UmbrellaTreeCanopy {
    private UmbrellaTreeCanopy() {}

    static Map<BlockPos, BlockState> vary(Map<BlockPos, BlockState> source, long seed) {
        int mode = (int) Math.floorMod(seed ^ 0x94D049BB133111EBL, 4L);
        if (mode == 0) return source;
        Set<BlockPos> leaves = new HashSet<>();
        int firstLeaf = Integer.MAX_VALUE;
        for (var entry : source.entrySet()) {
            if (UmbrellaTreePalette.isLeaves(entry.getValue())) {
                leaves.add(entry.getKey());
                firstLeaf = Math.min(firstLeaf, entry.getKey().getY());
            }
        }
        Map<BlockPos, BlockState> result = new LinkedHashMap<>(source);
        for (BlockPos leaf : leaves) {
            if (leaf.getY() < firstLeaf + 2) continue;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos next = leaf.relative(direction);
                if (result.containsKey(next)) continue;
                int hash = Math.floorMod(next.getX() * 73428767 + next.getY() * 912931 + next.getZ() * 193939L, 17);
                boolean add =
                        mode == 1 ? hash < 3 : mode == 2 ? hash < 5 : hash < 2 || (leaf.getY() - firstLeaf) % 4 == mode;
                if (add) result.put(next, source.get(leaf));
            }
        }
        return UmbrellaTreePalette.prepare(result);
    }
}
