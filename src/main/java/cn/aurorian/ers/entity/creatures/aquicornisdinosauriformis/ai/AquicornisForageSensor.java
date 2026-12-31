package cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class AquicornisForageSensor extends Sensor<AquicornisDinosauriformisEntity> {
    private static final int RANGE = 16;

    public AquicornisForageSensor() {
        super(40);
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(DIG_POS.get(), BERRY_POS.get(), UNREACHABLE_POS.get(), DIG_COOLDOWN.get());
    }

    private static boolean canDig(AquicornisDinosauriformisEntity mob) {
        if (!mob.isTame() || !mob.isInLove() || mob.getBrain().hasMemoryValue(DIG_COOLDOWN.get())) return false;
        var biome = mob.level().getBiome(mob.blockPosition());
        return biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP) || biome.is(Biomes.SAVANNA);
    }

    private static boolean ripe(BlockState state) {
        return state.is(Blocks.SWEET_BERRY_BUSH) && state.getValue(BlockStateProperties.AGE_3) == 3;
    }

    static MemoryModuleType<BlockPos> target(AquicornisDinosauriformisEntity mob) {
        if (valid(mob, DIG_POS.get())) return DIG_POS.get();
        return valid(mob, BERRY_POS.get()) ? BERRY_POS.get() : null;
    }

    private static boolean valid(AquicornisDinosauriformisEntity mob, MemoryModuleType<BlockPos> key) {
        var brain = mob.getBrain();
        BlockPos pos = brain.getMemory(key).orElse(null);
        if (pos == null) return false;
        if (pos.closerToCenterThan(mob.position(), RANGE) && mob.level().hasChunkAt(pos)) {
            BlockState state = mob.level().getBlockState(pos);
            if (key == DIG_POS.get() ? canDig(mob) && state.is(Blocks.GRASS_BLOCK)
                    : mob.getHunger() < 80 && ripe(state)) return true;
        }
        brain.eraseMemory(key);
        return false;
    }

    @Override
    protected void doTick(ServerLevel level, AquicornisDinosauriformisEntity mob) {
        var brain = mob.getBrain();
        if (!brain.isActive(Activity.IDLE)) return;
        boolean dig = canDig(mob) && !valid(mob, DIG_POS.get());
        boolean berries = mob.getHunger() < 80 && !valid(mob, BERRY_POS.get());
        if (!dig && !berries) return;

        // Check palettes once per loaded section, then retain the original nearest-first order.
        BlockPos origin = mob.blockPosition();
        int minX = SectionPos.blockToSectionCoord(origin.getX() - RANGE);
        int minZ = SectionPos.blockToSectionCoord(origin.getZ() - RANGE);
        int minY = SectionPos.blockToSectionCoord(origin.getY() - 2);
        int maxY = SectionPos.blockToSectionCoord(origin.getY() + 2);
        int width = SectionPos.blockToSectionCoord(origin.getX() + RANGE) - minX + 1;
        int depth = SectionPos.blockToSectionCoord(origin.getZ() + RANGE) - minZ + 1;
        LevelChunkSection[] sections = new LevelChunkSection[width * depth * (maxY - minY + 1)];
        boolean hasGrass = false;
        boolean hasBerries = false;
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                var chunk = level.getChunkSource().getChunkNow(minX + x, minZ + z);
                if (chunk == null) continue;
                for (int y = minY; y <= maxY; y++) {
                    int index = level.getSectionIndexFromSectionY(y);
                    if (index < 0 || index >= chunk.getSections().length) continue;
                    var section = chunk.getSection(index);
                    if (section.hasOnlyAir()) continue;
                    boolean grass = dig && section.maybeHas(state -> state.is(Blocks.GRASS_BLOCK));
                    boolean ripeBerries = berries && section.maybeHas(AquicornisForageSensor::ripe);
                    if (!grass && !ripeBerries) continue;
                    sections[((y - minY) * depth + z) * width + x] = section;
                    hasGrass |= grass;
                    hasBerries |= ripeBerries;
                }
            }
        }
        dig = hasGrass;
        berries = hasBerries;
        if (!dig && !berries) return;

        BlockPos blocked = brain.getMemory(UNREACHABLE_POS.get()).orElse(null);
        for (BlockPos pos : BlockPos.withinManhattan(origin, RANGE, 2, RANGE)) {
            int x = SectionPos.blockToSectionCoord(pos.getX()) - minX;
            int y = SectionPos.blockToSectionCoord(pos.getY()) - minY;
            int z = SectionPos.blockToSectionCoord(pos.getZ()) - minZ;
            var section = sections[(y * depth + z) * width + x];
            if (section == null || pos.equals(blocked) || !pos.closerToCenterThan(mob.position(), RANGE)) continue;
            BlockState state = section.getBlockState(pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15);
            if (dig && state.is(Blocks.GRASS_BLOCK)) {
                brain.setMemoryWithExpiry(DIG_POS.get(), pos.immutable(), 600);
                dig = false;
            } else if (berries && ripe(state)) {
                brain.setMemoryWithExpiry(BERRY_POS.get(), pos.immutable(), 600);
                berries = false;
            }
            if (!dig && !berries) break;
        }
    }
}
