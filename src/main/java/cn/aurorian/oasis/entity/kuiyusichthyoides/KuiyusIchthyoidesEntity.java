package cn.aurorian.oasis.entity.kuiyusichthyoides;

import cn.aurorian.ers.entity.creatures.acanthodeschlamydoselachoides.AcanthodesChlamydoselachoidesEntity;
import cn.aurorian.oasis.init.OasisItems;
import cn.aurorian.oasis.client.animator.KuiyusIchthyoidesAnimator;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

public class KuiyusIchthyoidesEntity extends AcanthodesChlamydoselachoidesEntity {
    private final KuiyusIchthyoidesAnimator animator = new KuiyusIchthyoidesAnimator(this);

    @Override
    public KuiyusIchthyoidesAnimator getAnimator() {
        return animator;
    }

    public KuiyusIchthyoidesEntity(EntityType<? extends WaterAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
        AnimationController<KuiyusIchthyoidesEntity> main = new AnimationController<>(this, "main", 4, state -> {
            String animation = !isInWater() ? "animation.flop"
                    : isAggressive() ? "animation.quickly_swim" : "animation.swim";
            return state.setAndContinue(RawAnimation.begin().thenLoop(animation));
        });
        AnimationController<KuiyusIchthyoidesEntity> extra = new AnimationController<>(
                this, "extra", 4, state -> PlayState.STOP)
                .triggerableAnim("attack", RawAnimation.begin().thenPlay("animation.attack"));
        controllerRegistrar.add(main, extra);
    }

    @Override
    protected @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(InteractionResult.PASS);
    }

    @Override
    public @NotNull ItemStack getBucketItemStack() {
        return new ItemStack(OasisItems.KUIYUS_ICHTHYOIDES_BUCKET.get());
    }
}
