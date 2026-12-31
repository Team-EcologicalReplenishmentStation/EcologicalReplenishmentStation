package cn.aurorian.ers.entity.creatures.dentisauruslongirostris.ai;

import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.creatures.dentisauruslongirostris.DentisaurusLongirostrisEntity;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;

final class DentisaurusCatchFish extends Behavior<DentisaurusLongirostrisEntity> {
    DentisaurusCatchFish() {
        super(Map.of());
    }

    static boolean canFish(DentisaurusLongirostrisEntity mob) {
        if (!mob.isMature() || mob.getCommand() != 0 || mob.getTarget() != null
                || !mob.isInWater() || !mob.onGround()) return false;
        if (!mob.isCatchingFish() && (!mob.getAttackState().isEmpty() || mob.isMoving() || !mob.getNavigation().isDone()
                || mob.tickCount <= mob.getEntityData().get(DentisaurusLongirostrisEntity.NEXT_CHANGE_TIME))) {
            return false;
        }
        return mob.getWaterDepth() < 3;
    }

    @Override
    protected void start(ServerLevel level, DentisaurusLongirostrisEntity mob, long time) {
        if (mob.isCatchingFish()) return;
        AttackType type;
        if (mob.getRandom().nextFloat() < 0.25F) type = AttackType.SWAMP_DRAGON_CATCH_FISH_SMALL;
        else if (mob.getRandom().nextFloat() < 0.5F) type = AttackType.SWAMP_DRAGON_CATCH_FISH_MIDDLE;
        else return;

        mob.getNavigation().stop();
        mob.getEntityData().set(DentisaurusLongirostrisEntity.NEXT_CHANGE_TIME,
                mob.tickCount + mob.getRandom().nextIntBetweenInclusive(1200, 1600));
        mob.startAttack(type);
    }

    @Override
    protected boolean timedOut(long time) {
        // MobAttack owns the animation duration and reward frames.
        return false;
    }

    @Override
    protected boolean canStillUse(ServerLevel level, DentisaurusLongirostrisEntity mob, long time) {
        return mob.isCatchingFish();
    }

    @Override
    protected void stop(ServerLevel level, DentisaurusLongirostrisEntity mob, long time) {
        mob.cancelFishing();
    }
}
