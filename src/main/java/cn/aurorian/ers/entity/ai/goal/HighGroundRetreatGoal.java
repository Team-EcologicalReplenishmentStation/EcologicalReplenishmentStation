package cn.aurorian.ers.entity.ai.goal;

import cn.aurorian.ers.entity.ErsFlyableVehicle;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Leave an elevated player after a sustained, unsuccessful close-range pursuit. */
public final class HighGroundRetreatGoal extends Goal {
    private static final int RETREAT_TICKS = 100;
    private static final int AVOID_TICKS = 200;
    private static final double SAFE_DISTANCE = 16;
    private final ErsTamableVehicle<?> mob;
    private Player watched;
    private final HighGroundPursuit pursuit = new HighGroundPursuit();
    private Vec3 lastPosition;
    private int progressCheck;
    private UUID avoided;
    private double approachY;
    private int avoidUntil;
    private int retreatUntil;
    private int nextPath;
    private boolean retreating;

    public HighGroundRetreatGoal(ErsTamableVehicle<?> mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean isRetreating() {
        return retreating;
    }

    public void recordHit(Player player) {
        if (player == watched && !retreating) pursuit.reset();
    }

    public boolean avoids(LivingEntity target) {
        return avoided != null && mob.tickCount < avoidUntil && avoided.equals(target.getUUID())
                && HighGroundPursuit.elevated(target.getY() - approachY);
    }

    private boolean canRetreat() {
        return !mob.isVehicle() && !mob.isPassenger() && !mob.isLeashed() && !mob.isRestingForSleep()
                && mob.getCommand() != 1 && !mob.isOrderedToSit()
                && !(mob instanceof ErsFlyableVehicle<?> flier
                        && (flier.isFlying() || flier.isAiFlying() || flier.isAiTakingOff()));
    }

    private double horizontalDistanceSqr(Vec3 pos) {
        double dx = pos.x - watched.getX();
        double dz = pos.z - watched.getZ();
        return dx * dx + dz * dz;
    }

    @Override
    public boolean canUse() {
        if (!(mob.getTarget() instanceof Player player) || !player.isAlive() || !player.onGround()
                || player.isCreative() || player.isSpectator() || player.isPassenger()
                || !HighGroundPursuit.elevated(player.getY() - mob.getY()) || !canRetreat() || !mob.canAttack(player)) {
            watched = null;
            return false;
        }
        if (player != watched) pursuit.reset();
        watched = player;
        double range = Math.max(5, mob.getBbWidth() * 2 + 1);
        if (horizontalDistanceSqr(mob.position()) > range * range) {
            watched = null;
            return false;
        }
        var path = mob.getNavigation().getPath();
        return pursuit.shouldRetreat(mob.tickCount, path != null && !path.isDone() && path.canReach());
    }

    @Override
    public void start() {
        retreating = true;
        avoided = watched.getUUID();
        approachY = mob.getY();
        avoidUntil = mob.tickCount + AVOID_TICKS;
        retreatUntil = mob.tickCount + RETREAT_TICKS;
        nextPath = mob.tickCount;
        lastPosition = mob.position();
        progressCheck = mob.tickCount + 30;
        mob.setTarget(null);
        mob.getNavigation().stop();
    }

    @Override
    public boolean canContinueToUse() {
        if (!watched.isAlive() || watched.level() != mob.level() || watched.isCreative() || watched.isSpectator()
                || !avoids(watched)) {
            avoidUntil = 0;
            return false;
        }
        return canRetreat() && mob.tickCount < retreatUntil
                && horizontalDistanceSqr(mob.position()) < SAFE_DISTANCE * SAFE_DISTANCE
                && (mob.getTarget() == null || mob.getTarget() == watched);
    }

    @Override
    public void tick() {
        if (mob.getTarget() == watched) mob.setTarget(null);
        if (!mob.getAttackState().getType().canMove() || mob.tickCount < nextPath) return;
        nextPath = mob.tickCount + 10;
        var navigation = mob.getNavigation();
        double distance = horizontalDistanceSqr(mob.position());
        if (mob.tickCount >= progressCheck) {
            if (mob.distanceToSqr(lastPosition) < 1) navigation.stop();
            progressCheck = mob.tickCount + 30;
            lastPosition = mob.position();
        }
        var current = navigation.getPath();
        if (current != null && !current.isDone() && current.getEndNode() != null
                && horizontalDistanceSqr(current.getEndNode().asVec3()) > distance + 1) return;

        // Project the threat onto our plane so a tall pillar does not bias the search downwards.
        Vec3 danger = new Vec3(watched.getX(), mob.getY(), watched.getZ());
        for (int attempt = 0; attempt < 3; attempt++) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 6, danger);
            if (away == null || horizontalDistanceSqr(away) <= distance + 4) continue;
            var path = navigation.createPath(away.x, away.y, away.z, 0);
            if (path == null || path.getEndNode() == null
                    || horizontalDistanceSqr(path.getEndNode().asVec3()) <= distance + 4) continue;
            if (navigation.moveTo(path, 1.6)) {
                mob.setSprinting(true);
                return;
            }
        }
        mob.setSprinting(false);
        navigation.stop();
    }

    @Override
    public void stop() {
        retreating = false;
        watched = null;
        mob.getNavigation().stop();
        mob.setSprinting(false);
    }
}
