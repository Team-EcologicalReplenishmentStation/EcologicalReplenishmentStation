package cn.aurorian.ers.event;

import cn.aurorian.ers.entity.Feedable;
import cn.aurorian.ers.EcologicalReplenishmentStation;
import cn.aurorian.ers.api.ProjectileDeflector;
import cn.aurorian.ers.api.hitbox.SubHitboxEntity;
import cn.aurorian.ers.api.hitbox.SubHitboxProvider;
import cn.aurorian.ers.entity.ErsTamable;
import cn.aurorian.ers.entity.ErsTamableVehicle;
import cn.aurorian.ers.entity.ErsEntity;
import cn.aurorian.ers.entity.MobRotDirection;
import cn.aurorian.ers.entity.creatures.remipessicarius.RemipesSicariusEntity;
import cn.aurorian.ers.init.*;
import cn.aurorian.ers.item.FilledGildedHorn;
import cn.aurorian.ers.item.soul.SoulFlute;
import cn.aurorian.ers.item.soul.SoulSummons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = EcologicalReplenishmentStation.MODID)
public class EntityEventHandler {
    private static final double DEFAULT_PROJECTILE_DEFLECTION_THRESHOLD = 8.0;

    @SubscribeEvent
    public static void onSoulReleaseTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) SoulFlute.tickReleases(player);
    }

    @SubscribeEvent
    public static void onSoulOwnerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) SoulFlute.onLogin(player);
    }

    @SubscribeEvent
    public static void onSoulJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level
                && event.getEntity() instanceof ErsTamable<?> pet && pet.isSoul()) {
            // Reject unloaded copies before they can overwrite the current soul inventory.
            if (event.loadedFromDisk() && !SoulSummons.isCurrent(level, pet)) {
                event.setCanceled(true);
                return;
            }
            SoulFlute.onSoulJoin(level, pet);
        }
    }

    @SubscribeEvent
    public static void onSoulFlute(PlayerInteractEvent.EntityInteract event) {
        if (!event.getItemStack().is(ErsItems.SOUL_FLUTE.get())) return;
        Entity target = event.getTarget() instanceof SubHitboxEntity part ? part.getParent() : event.getTarget();
        if (!(target instanceof ErsTamable<?> pet)) return;
        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getEntity() instanceof ServerPlayer player) {
            if (pet.isOwnedBy(player) && !pet.isSoul() && !pet.isVehicle() && !pet.isPassenger()) {
                SoulFlute.capture(player, event.getItemStack(), pet);
            } else {
                event.getItemStack().use(player.level(), player, event.getHand());
            }
        }
    }

    @SubscribeEvent
    public static void onCollectMultipartMount(PlayerInteractEvent.EntityInteract event) {
        if (!event.getItemStack().is(ErsItems.GILDED_HORN.get())
                || !(event.getTarget() instanceof ErsTamable<?> mount)
                || !(mount instanceof SubHitboxProvider)
                || !mount.isTame() || !mount.isOwnedBy(event.getEntity())
                || !mount.isAlive() || mount.isSoul()) return;

        if (mount.level().isClientSide) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        FilledGildedHorn.hornPickup(event.getEntity(), event.getHand(), mount).ifPresent(result -> {
            event.setCancellationResult(result);
            event.setCanceled(true);
        });
    }

    @SubscribeEvent
    public static void onFeedErsCreature(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget() instanceof SubHitboxEntity part ? part.getParent() : event.getTarget();
        if (!(target instanceof ErsEntity<?>)) return;

        ItemStack stack = event.getItemStack();
        boolean fastGrow = stack.is(ErsItems.FAST_GROWTH_FEED.get())
                && target instanceof ErsTamableVehicle<?>;
        boolean instantTame = stack.is(ErsItems.INSTANT_TAME_FEED.get())
                && target instanceof TamableAnimal animal
                && !animal.isTame();
        boolean makeElite = stack.is(ErsItems.ELITE_POTION.get())
                && target instanceof ErsTamableVehicle<?> vehicle
                && !vehicle.isElite();
        if (!fastGrow && !instantTame && !makeElite) return;

        event.setCanceled(true);
        event.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getLevel().isClientSide) return;

        if (fastGrow) {
            ErsTamable<?> creature = (ErsTamable<?>) target;
            creature.setAgeInTicks(creature.getAgeInTicks() + 24000);
            creature.updateAgeFromServer();
        } else if (instantTame && target instanceof TamableAnimal animal) {
            animal.tame(event.getEntity());
        } else if (makeElite && target instanceof ErsTamableVehicle<?> vehicle) {
            vehicle.setCanBeElite(true);
            vehicle.updateAgeFromServer();
        }

        if ((fastGrow || instantTame) && target instanceof Feedable animal) {
            animal.consumeFood(event.getEntity(), event.getHand(), stack, ItemStack.EMPTY);
        } else {
            stack.consume(1, event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof AbstractArrow arrow)
                || !(event.getRayTraceResult() instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity hit = entityHit.getEntity();
        Entity target = hit instanceof SubHitboxEntity part ? part.getParent() : hit;
        if (target == null || !target.getType().is(ErsTagKeys.ARMORED)
                || !(target.level() instanceof ServerLevel level)) {
            return;
        }

        double damage = getProjectileImpactDamage(level, arrow, hit);
        boolean shouldDeflect = target instanceof ProjectileDeflector deflector
                ? deflector.shouldDeflectProjectile(damage)
                : damage < DEFAULT_PROJECTILE_DEFLECTION_THRESHOLD;
        if (!shouldDeflect) {
            return;
        }

        event.setCanceled(true);
        arrow.setDeltaMovement(arrow.getDeltaMovement()
                .multiply(
                        -0.2 + Mth.nextDouble(level.random, -0.2, 0.2),
                        -0.3,
                        -0.2 + Mth.nextDouble(level.random, -0.2, 0.2)));
        level.sendParticles(
                ParticleTypes.CRIT,
                entityHit.getLocation().x,
                entityHit.getLocation().y,
                entityHit.getLocation().z,
                10,
                0.2,
                0.2,
                0.2,
                0.1);

        level.playSound(
                null,
                target.getX(),
                target.getY(),
                target.getZ(),
                SoundEvents.SHIELD_BLOCK,
                SoundSource.NEUTRAL,
                1.0F,
                1.0F);
    }

    private static double getProjectileImpactDamage(ServerLevel level, AbstractArrow arrow, Entity hit) {
        Entity attacker = arrow.getOwner();
        if (attacker == null) {
            attacker = arrow;
        }

        ItemStack weapon = arrow.getWeaponItem();
        if (arrow instanceof ThrownTrident trident) {
            DamageSource source = level.damageSources().trident(trident, attacker);
            return EnchantmentHelper.modifyDamage(level, weapon, hit, source, 8.0F);
        }

        double baseDamage = arrow.getBaseDamage();
        if (weapon != null) {
            DamageSource source = level.damageSources().arrow(arrow, attacker);
            baseDamage = EnchantmentHelper.modifyDamage(level, weapon, hit, source, (float) baseDamage);
        }

        float speed = (float) arrow.getDeltaMovement().length();
        int damage = Mth.ceil(Mth.clamp(speed * baseDamage, 0.0, Integer.MAX_VALUE));
        if (arrow.isCritArrow()) {
            // Use the largest possible critical hit before vanilla rolls its damage bonus.
            return Math.min((long) damage + damage / 2 + 1, Integer.MAX_VALUE);
        }
        return damage;
    }

    @SubscribeEvent
    public static void onVehicleHitPlayer(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0
                && event.getSource().getEntity() instanceof ErsTamableVehicle<?> vehicle) {
            vehicle.onPlayerDamaged(player);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (event.getSource().is(DamageTypes.MOB_ATTACK) && event.getEntity() instanceof ServerPlayer player) {
            if (player.getVehicle() instanceof ErsTamableVehicle<?> tamable) {
                SimpleContainer inventory = tamable.getInventory();
                if (inventory != null) {
                    for (int i = 1; i <= 3; i++) {
                        ItemStack itemStack = inventory.getItem(i);
                        if (!itemStack.isEmpty()) {
                            if (itemStack.is(ErsItems.RIDING_GUIDE.get())) {
                                event.setNewDamage(0);
                                return;
                            }
                        }
                    }
                }
            }
        }

        if (event.getEntity().getHealth() - event.getNewDamage() > 0.0F) {
            return;
        }

        if (event.getEntity() instanceof ErsTamableVehicle<?> vehicle && vehicle.getInventory() != null) {
            for (int i = 1; i <= 3; i++) {
                ItemStack itemStack = vehicle.getInventory().getItem(i);
                if (!itemStack.isEmpty()) {
                    if (itemStack.is(Items.TOTEM_OF_UNDYING)) {
                        vehicle.getInventory().removeItem(i, 1);
                        vehicle.setHealth(vehicle.getMaxHealth());
                        vehicle.level()
                                .playSound(
                                        vehicle,
                                        vehicle.getOnPos(),
                                        SoundEvents.TOTEM_USE,
                                        SoundSource.NEUTRAL,
                                        1.0F,
                                        1.0F);
                        return;
                    }
                }
            }
        }

        if (event.getEntity() instanceof ErsTamable<?> pet && pet.isRespawnEnable() && !pet.isSoul()) {
            BlockPos pos = pet.getRespawnPos();
            ServerLevel respawnlevel = null;
            for (ServerLevel level : pet.getServer().getAllLevels()) {
                if (level.dimension().toString().equals(pet.getDimension())) {
                    respawnlevel = level;
                    break;
                }
            }

            if (respawnlevel == null) return;

            if (respawnlevel.getBlockState(pos).is(ErsBlocks.SOUL_CUBE.get())) {
                pet.level().playSound(pet, pet.getOnPos(), SoundEvents.TOTEM_USE, SoundSource.NEUTRAL, 0.8F, 1.0F);
                pet.ejectPassengers();

                pet.clearFire();
                pet.teleportTo(
                        respawnlevel, pos.getX(), pos.getY() + 1, pos.getZ(), null, pet.getYRot(), pet.getXRot());
                pet.setHealth(1);
                pet.removeAllEffects();

                if (pet.doAgeTick()) {
                    pet.setCommand(1);
                    pet.setAgeInTicks((int) (pet.getAgeInTicks() * 0.9));

                    if (pet instanceof ErsTamableVehicle<?> vehicle) {
                        vehicle.setRotDirection(MobRotDirection.of(MobRotDirection.RotDirection.NONE, false));
                        if (pet.getAgeInDays() < 38) {
                            vehicle.setElite(false);
                            if (pet.getAgeInDays() < 20) {
                                vehicle.setMature(false);
                            }
                        }
                        vehicle.updateAgeFromServer();
                    }
                } else {
                    pet.setBaby(true);
                }
                event.setNewDamage(0.0F);
            }
        }
    }

    @SubscribeEvent
    public static void onAnimalDie(LivingDeathEvent event) {
        if (event.getEntity() instanceof AbstractFish
                && event.getSource().getEntity() instanceof ErsTamable<?> swampDragon
                && event.getSource().getEntity().getType().is(ErsTagKeys.PISCIVOROUS)) {
            if (!swampDragon.isTame()) swampDragon.feed(8);
            swampDragon.feed(2);
        }

        if (event.getEntity() instanceof Animal
                && event.getSource().getEntity() instanceof ErsTamable<?> tamable
                && event.getSource().getEntity().getType().is(ErsTagKeys.PREDATOR)) {
            if (!tamable.isTame()) tamable.feed(8);
            tamable.feed(2);
        }

        if (event.getEntity().getType().is(net.minecraft.tags.EntityTypeTags.UNDEAD)
                && event.getSource().getEntity() instanceof ErsTamable<?> tamable
                && event.getSource().getEntity().getType().is(ErsTagKeys.SCAVENGER)) {
            if (!tamable.isTame()) tamable.feed(10);
            tamable.feed(10);
            tamable.heal(10);
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ErsTamableVehicle<?> vehicle
                && vehicle.isElite()
                && !vehicle.isTame()
                && vehicle.getRandom().nextFloat() < 0.1F) {
            event.getDrops().add(new ItemEntity(
                    vehicle.level(),
                    vehicle.getX(),
                    vehicle.getY(),
                    vehicle.getZ(),
                    new ItemStack(ErsItems.ELITE_POTION.get())));
        }

        if (event.getEntity() instanceof AbstractFish
                && event.getSource().getEntity() instanceof RemipesSicariusEntity) {
            event.getDrops().clear();
        }
    }

    @SubscribeEvent
    public static void onLivingEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof net.minecraft.world.entity.LivingEntity living && living.hasEffect(ErsMobEffects.BLEEDING)) {
            if (living.level() instanceof ServerLevel serverLevel) {
                SimpleParticleType type = living.isInWater()
                        ? ErsParticleType.BLOOD.get()
                        : ErsParticleType.DRIPPING_BLOOD.get();
                serverLevel.sendParticles(
                        type,
                        living.getX(),
                        living.getY(),
                        living.getZ(),
                        1,
                        0.8,
                        0.8,
                        0.8,
                        0);
            }
        }
    }
}
