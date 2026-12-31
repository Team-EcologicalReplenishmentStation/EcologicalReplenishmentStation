package cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.ai;

import static cn.aurorian.ers.init.ErsVehicleAi.*;

import cn.aurorian.ers.entity.creatures.aquicornisdinosauriformis.AquicornisDinosauriformisEntity;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

final class AquicornisForageBehavior extends Behavior<AquicornisDinosauriformisEntity> {
    private MemoryModuleType<BlockPos> key;
    private BlockPos pos;
    private long nextPath;
    private long deadline;
    private int progress;

    AquicornisForageBehavior() {
        super(Map.of(), 300);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, AquicornisDinosauriformisEntity mob) {
        key = AquicornisForageSensor.target(mob);
        return key != null;
    }

    @Override
    protected void start(ServerLevel level, AquicornisDinosauriformisEntity mob, long time) {
        pos = mob.getBrain().getMemory(key).orElseThrow();
        nextPath = time;
        deadline = time + 200;
        progress = 0;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, AquicornisDinosauriformisEntity mob, long time) {
        return key == AquicornisForageSensor.target(mob) && mob.getBrain().isMemoryValue(key, pos);
    }

    @Override
    protected void tick(ServerLevel level, AquicornisDinosauriformisEntity mob, long time) {
        var brain = mob.getBrain();
        var navigation = mob.getNavigation();
        if (mob.distanceToSqr(Vec3.atCenterOf(pos)) > 4) {
            progress = 0;
            if (time >= deadline) {
                navigation.stop();
                brain.setMemoryWithExpiry(UNREACHABLE_POS.get(), pos, 200);
                brain.eraseMemory(key);
            } else if (time >= nextPath) {
                navigation.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.0);
                nextPath = time + 20;
            }
            return;
        }

        navigation.stop();
        boolean digging = key == DIG_POS.get();
        mob.getLookControl().setLookAt(pos.getX() + 0.5, pos.getY() + (digging ? 1 : 0.5), pos.getZ() + 0.5);
        // The original goals advanced their animation counters every other server tick.
        if (progress++ == 0) mob.triggerAnim("attack", digging ? "dig" : "attack");
        if (progress < (digging ? 80 : 60)) return;

        brain.eraseMemory(key);
        if (digging) {
            dig(level, mob);
            brain.setMemoryWithExpiry(DIG_COOLDOWN.get(), true, 2400);
        } else {
            mob.triggerAnim("attack", "attack");
            level.setBlock(pos, level.getBlockState(pos).setValue(BlockStateProperties.AGE_3, 0), 2);
            level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, mob.getSoundSource(), 1, 1);
            mob.feed(5);
            mob.heal(5);
        }
    }

    @Override
    protected void stop(ServerLevel level, AquicornisDinosauriformisEntity mob, long time) {
        mob.getNavigation().stop();
        // Keep the location across interruptions, but restart the animation on return.
        pos = null;
    }

    private void dig(ServerLevel level, AquicornisDinosauriformisEntity mob) {
        boolean savanna = level.getBiome(mob.blockPosition()).is(Biomes.SAVANNA);
        var id = EcologicalReplenishmentStation.prefix(savanna ? "dinosauriformis/savana" : "dinosauriformis/swamp");
        var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
        var params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.THIS_ENTITY, mob)
                .create(LootContextParamSets.GIFT);
        loot.getRandomItems(params, stack -> level.addFreshEntity(
                new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack)));
    }
}
