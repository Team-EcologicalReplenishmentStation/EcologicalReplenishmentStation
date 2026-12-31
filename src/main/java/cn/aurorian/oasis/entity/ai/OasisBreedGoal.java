package cn.aurorian.oasis.entity.ai;

import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.HasGender;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;

public class OasisBreedGoal extends BreedGoal {
    private static final double PARTNER_SEARCH_DISTANCE = 32.0D;
    private static final double BREED_DISTANCE = 2.0D;
    private static final int BREED_DELAY = 60;
    private static final int MAX_BREED_TIME = 120;

    private int breedDelay;
    private final double moveSpeed;

    public OasisBreedGoal(ErsTamable tamable, double speed) {
        super(tamable, speed);
        this.moveSpeed = speed;
    }

    @Override
    public boolean canUse() {
        if (this.animal.isBaby()) return false;
        if (!this.animal.isInLove()) return false;

        this.partner = this.findPartner();
        return this.partner != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.partner != null
                && this.partner.isAlive()
                && this.partner.isInLove()
                && this.breedDelay < MAX_BREED_TIME;
    }

    @Override
    public void stop() {
        super.stop();
        this.breedDelay = 0;
    }

    @Override
    public void tick() {
        this.animal.getLookControl().setLookAt(this.partner, 10.0F, (float) this.animal.getMaxHeadXRot());
        this.animal.getNavigation().moveTo(this.partner, this.moveSpeed);
        ++this.breedDelay;
        if (this.breedDelay >= BREED_DELAY
                && (!(this.animal instanceof HasGender gender) || !gender.getGender())
                && boundingBoxDistanceToSqr(this.animal, this.partner) < BREED_DISTANCE * BREED_DISTANCE) {
            this.breed();
        }
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private Animal findPartner() {
        AABB searchBox = this.animal.getBoundingBox().inflate(PARTNER_SEARCH_DISTANCE);
        List<Animal> candidates = this.level.getEntitiesOfClass(
                Animal.class,
                searchBox,
                candidate -> candidate.getClass() == this.animal.getClass()
                        && this.animal.canMate(candidate)
                        && boundingBoxDistanceToSqr(this.animal, candidate)
                                <= PARTNER_SEARCH_DISTANCE * PARTNER_SEARCH_DISTANCE);

        Animal nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Animal candidate : candidates) {
            double distance = boundingBoxDistanceToSqr(this.animal, candidate);
            if (distance < nearestDistance) {
                nearest = candidate;
                nearestDistance = distance;
            }
        }
        return nearest;
    }

    private static double boundingBoxDistanceToSqr(Entity first, Entity second) {
        AABB firstBox = first.getBoundingBox();
        AABB secondBox = second.getBoundingBox();
        double x = axisDistance(firstBox.minX, firstBox.maxX, secondBox.minX, secondBox.maxX);
        double y = axisDistance(firstBox.minY, firstBox.maxY, secondBox.minY, secondBox.maxY);
        double z = axisDistance(firstBox.minZ, firstBox.maxZ, secondBox.minZ, secondBox.maxZ);
        return x * x + y * y + z * z;
    }

    private static double axisDistance(double firstMin, double firstMax, double secondMin, double secondMax) {
        if (firstMax < secondMin) return secondMin - firstMax;
        if (secondMax < firstMin) return firstMin - secondMax;
        return 0.0D;
    }
}
