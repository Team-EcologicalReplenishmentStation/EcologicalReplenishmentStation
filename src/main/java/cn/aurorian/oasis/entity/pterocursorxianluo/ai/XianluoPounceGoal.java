package cn.aurorian.oasis.entity.pterocursorxianluo.ai;

import cn.aurorian.oasis.entity.pterocursorxianluo.PterocursorXianluoEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;

public class XianluoPounceGoal extends Goal {
    private final PterocursorXianluoEntity mob;

    public XianluoPounceGoal(PterocursorXianluoEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        return this.mob.canStartPounce();
    }

    @Override
    public void start() {
        this.mob.startPounce();
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.isPouncing();
    }

    @Override
    public void stop() {
        this.mob.stopPounce();
    }
}
