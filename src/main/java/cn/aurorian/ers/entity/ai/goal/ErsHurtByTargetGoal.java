package cn.aurorian.ers.entity.ai.goal;

import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;

public class ErsHurtByTargetGoal extends HurtByTargetGoal {
    private static final double PACK_RANGE = 16;
    private static final int PACK_ANGER_TICKS = 300;
    private static final TargetingConditions PACK_TARGETING = TargetingConditions.forCombat();

    private final List<PterocursorXianluoEntity> hostilePack = new ArrayList<>();
    private int lastHurtTimestamp;
    private int packAngerUntil;

    public ErsHurtByTargetGoal(PathfinderMob mob, Class<?>... ignoredAttackers) {
        super(mob, ignoredAttackers);
    }

    @Override
    public boolean canUse() {
        return mob.getLastHurtByMobTimestamp() != lastHurtTimestamp && super.canUse();
    }

    @Override
    public void start() {
        super.start();
        lastHurtTimestamp = mob.getLastHurtByMobTimestamp();
        if (mob.getLastHurtByMob() instanceof PterocursorXianluoEntity attacker) {
            rememberPack(attacker);
        }
    }

    @Override
    public boolean canContinueToUse() {
        int timestamp = mob.getLastHurtByMobTimestamp();
        if (timestamp != lastHurtTimestamp && canUse()) {
            if (!(mob.getLastHurtByMob() instanceof PterocursorXianluoEntity attacker)) {
                return hostilePack.isEmpty() && super.canContinueToUse();
            }
            lastHurtTimestamp = timestamp;
            rememberPack(attacker);
        }
        if (hostilePack.isEmpty()) return super.canContinueToUse();
        if (mob.tickCount >= packAngerUntil) return false;

        LivingEntity current = mob.getTarget();
        LivingEntity closest = null;
        double followDistance = getFollowDistance();
        double bestDistance = followDistance * followDistance;
        boolean canKeepCurrent = current instanceof PterocursorXianluoEntity && hostilePack.contains(current)
                && isPackTarget(current) && mob.distanceToSqr(current) <= bestDistance;
        for (PterocursorXianluoEntity member : hostilePack) {
            double distance = mob.distanceToSqr(member);
            if (distance <= bestDistance && (distance < bestDistance || closest == null || member == current)
                    && isPackTarget(member)
                    && canAttack(member, PACK_TARGETING)) {
                closest = member;
                bestDistance = distance;
            }
        }
        if (closest == null && canKeepCurrent) closest = current;
        if (closest != null) {
            if (closest != current) mob.setTarget(closest);
            targetMob = mob.getTarget();
            if (super.canContinueToUse()) return true;
        }

        // Remember the surviving pack when it breaks line of sight or leaves pursuit range.
        if (mob.getTarget() != null) mob.setTarget(null);
        targetMob = null;
        return hostilePack.stream().anyMatch(this::isPackTarget);
    }

    private void rememberPack(PterocursorXianluoEntity attacker) {
        if (isPackTarget(attacker)) {
            if (!hostilePack.contains(attacker)) hostilePack.add(attacker);
            UUID owner = attacker.getOwnerUUID();
            for (PterocursorXianluoEntity member : mob.level().getEntitiesOfClass(PterocursorXianluoEntity.class,
                    attacker.getBoundingBox().inflate(PACK_RANGE, 10, PACK_RANGE),
                    candidate -> candidate != mob && Objects.equals(candidate.getOwnerUUID(), owner)
                            && isPackTarget(candidate))) {
                if (!hostilePack.contains(member)) hostilePack.add(member);
            }
            packAngerUntil = mob.tickCount + PACK_ANGER_TICKS;
        }
    }

    private boolean isPackTarget(LivingEntity target) {
        if (mob instanceof TamableAnimal animal && target instanceof TamableAnimal candidate
                && animal.getOwnerUUID() != null && animal.getOwnerUUID().equals(candidate.getOwnerUUID())) {
            return false;
        }
        return target.isAlive() && target.level() == mob.level() && mob.canAttack(target) && !mob.isAlliedTo(target);
    }

    @Override
    public void stop() {
        hostilePack.clear();
        super.stop();
    }
}
