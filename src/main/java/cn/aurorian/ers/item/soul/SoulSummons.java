package cn.aurorian.ers.item.soul;

import cn.aurorian.ers.entity.ErsTamable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** A soul keeps its UUID across summons. Only its latest incarnation can load from disk. */
public final class SoulSummons extends SavedData {
    private static final String GENERATION = "ers:SummonGeneration";
    private static final Factory<SoulSummons> FACTORY = new Factory<>(SoulSummons::new, SoulSummons::load);
    private final Map<UUID, Long> generations = new HashMap<>();

    private static SoulSummons get(ServerLevel level) {
        // Shared by all dimensions, even when the owner is offline.
        return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "ers_soul_summons");
    }

    public static boolean isCurrent(ServerLevel level, ErsTamable<?> pet) {
        return get(level).isCurrent(pet.getUUID(), pet.getPersistentData());
    }

    boolean isCurrent(UUID id, CompoundTag entityData) {
        Long current = generations.get(id);
        return current == null || current.longValue() == entityData.getLong(GENERATION);
    }

    static void release(ServerLevel level, UUID id) {
        // No previously spawned copy can match this generation, even in unloaded chunks.
        get(level).release(id);
    }

    void release(UUID id) {
        generations.put(id, -1L);
        setDirty();
    }

    static void commit(ServerLevel level, ErsTamable<?> pet) {
        get(level).commit(pet.getUUID(), pet.getPersistentData());
    }

    void commit(UUID id, CompoundTag entityData) {
        long next = Math.max(generations.getOrDefault(id, 0L), entityData.getLong(GENERATION)) + 1;
        entityData.putLong(GENERATION, next);
        generations.put(id, next);
        setDirty();
    }

    static SoulSummons load(CompoundTag tag, HolderLookup.Provider registries) {
        SoulSummons data = new SoulSummons();
        ListTag entries = tag.getList("Souls", Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            data.generations.put(entry.getUUID("Id"), entry.getLong("Generation"));
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        generations.forEach((id, generation) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Id", id);
            entry.putLong("Generation", generation);
            entries.add(entry);
        });
        tag.put("Souls", entries);
        return tag;
    }
}
