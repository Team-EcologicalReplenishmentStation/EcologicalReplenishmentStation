package cn.aurorian.oasis.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Inserts unchanged wood cross-sections; never rescales roots, branches or leaves. */
final class UmbrellaTreeHeight {
    private UmbrellaTreeHeight() {}

    static Map<BlockPos, BlockState> vary(Map<BlockPos, BlockState> source, long seed) {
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
        // Preserve the bottom twelve layers and an eight-layer buffer under the crown.
        int low = bottom + 12;
        int high = firstLeaf - 9;
        if (high < low) return source;
        var sections = new HashMap<Integer, Integer>();
        for (var entry : source.entrySet()) {
            if (UmbrellaTreePalette.isWood(entry.getValue()))
                sections.merge(entry.getKey().getY(), 1, Integer::sum);
        }
        var candidates = new ArrayList<Integer>();
        for (int y = low; y <= high; y++) {
            if (sections.containsKey(y - 1) && sections.containsKey(y) && sections.containsKey(y + 1))
                candidates.add(y);
        }
        if (candidates.isEmpty()) return source;
        int limit = Math.min(8, Math.max(1, (firstLeaf - bottom) * 15 / 100));
        RandomSource random = RandomSource.create(seed ^ 0x6A09E667F3BCC909L);
        int extra = random.nextInt(limit + 1);
        if (extra == 0) return source;
        int[] additions = new int[high - low + 1];
        // Spread the inserted layers across the trunk instead of making one long straight seam.
        for (int i = 0; i < extra; i++) {
            int index = Math.min(candidates.size() - 1, (2 * i + 1) * candidates.size() / (2 * extra));
            additions[candidates.get(index) - low]++;
        }
        var result = new HashMap<BlockPos, BlockState>();
        for (var entry : source.entrySet()) {
            BlockPos pos = entry.getKey();
            int lift = 0;
            for (int y = low; y <= high && y < pos.getY(); y++) lift += additions[y - low];
            int copies = pos.getY() >= low && pos.getY() <= high ? additions[pos.getY() - low] : 0;
            for (int i = 0; i <= copies; i++) result.put(pos.above(lift + i), entry.getValue());
        }
        return UmbrellaTreePalette.prepare(result);
    }
}
