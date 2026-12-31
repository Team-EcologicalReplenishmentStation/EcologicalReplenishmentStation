package cn.aurorian.oasis.event;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.oasis.entity.caeruleus.CaeruleusEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import java.util.Comparator;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public final class CaeruleusDistractionHandler {
    @SubscribeEvent
    public static void redirectTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide
                || !(event.getNewAboutToBeSetTarget() instanceof Player player)) return;
        // Also intercept later target selection, so an attacker cannot immediately reacquire the player.
        mob.level().getEntitiesOfClass(CaeruleusEntity.class,
                        mob.getBoundingBox().inflate(CaeruleusEntity.DISTRACTION_RANGE),
                        rabbit -> rabbit.isAlive() && rabbit.isDistracting() && rabbit.isOwnedBy(player))
                .stream().min(Comparator.comparingDouble(mob::distanceToSqr))
                .ifPresent(event::setNewAboutToBeSetTarget);
    }
}
