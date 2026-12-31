package cn.aurorian.ers.entity.projectile;

import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.init.ErsEntities;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.mixin.ThrownTridentAccessor;
import cn.aurorian.ers.util.TickHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class DragonClawHarpoonEntity extends ThrownTrident {
    public DragonClawHarpoonEntity(EntityType<? extends ThrownTrident> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.setPickupItemStack(new ItemStack(ErsItems.DRAGON_CLAW_HARPOON.get()));
        this.entityData.set(ThrownTridentAccessor.ers$getLoyaltyAccessor(), (byte) 2);
        this.setBaseDamage(15.0D);
    }

    public DragonClawHarpoonEntity(Level pLevel, LivingEntity thrower, ItemStack pStack) {
        this(ErsEntities.DRAGON_CLAW_HARPOON.get(), pLevel);
        this.setPos(thrower.getX(), thrower.getEyeY() - 0.1F, thrower.getZ());
        this.setOwner(thrower);
        this.setPickupItemStack(pStack.copy());
        this.entityData.set(ThrownTridentAccessor.ers$getLoyaltyAccessor(), (byte) 2);
        this.entityData.set(ThrownTridentAccessor.ers$getFoilAccessor(), pStack.hasFoil());
        this.setBaseDamage(15.0D);
    }

    List<Entity> lootedEntities;

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (lootedEntities != null && !lootedEntities.isEmpty()) {
                lootedEntities.forEach(entity -> {
                    ItemEntity itemEntity = (ItemEntity) entity;
                    itemEntity.teleportTo(this.position().x, this.position().y, this.position().z);
                });
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        Entity effectTarget = target instanceof SubHitboxEntity part && part.getParent() != null
                ? part.getParent() : target;
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().trident(this, owner == null ? this : owner);
        float damage = 15.0F;
        if (this.level() instanceof ServerLevel serverLevel) {
            damage = EnchantmentHelper.modifyDamage(serverLevel, this.getWeaponItem(), effectTarget, source, damage);
        }
        ((ThrownTridentAccessor) this).ers$setDealtDamage(true);
        if (target.hurt(source, damage)) {
            if (effectTarget.getType() == EntityType.ENDERMAN) {
                return;
            }
            if (this.level() instanceof ServerLevel serverLevel) {
                EnchantmentHelper.doPostAttackEffectsWithItemSource(serverLevel, effectTarget, source, this.getWeaponItem());
            }
            if (effectTarget instanceof LivingEntity livingTarget) {
                this.doKnockback(livingTarget, source);
                this.doPostHurtEffects(livingTarget);
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01D, -0.1D, -0.01D));
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.0F);

        if (level() instanceof ServerLevel serverLevel) {
            double startX = position().x;
            double startY = position().y;
            double startZ = position().z;
            AABB attackBox =
                    new AABB(startX - 2.5, startY - 2.5, startZ - 2.5, startX + 2.5, startY + 2.5, startZ + 2.5);
            TickHelper.tickLater(
                    serverLevel,
                    2,
                    () -> lootedEntities = this.level()
                            .getEntities(
                                    this,
                                    attackBox,
                                    item -> item instanceof ItemEntity
                                            && ((ItemEntity) item).getItem().is(ItemTags.FISHES)));
        }
    }
}
