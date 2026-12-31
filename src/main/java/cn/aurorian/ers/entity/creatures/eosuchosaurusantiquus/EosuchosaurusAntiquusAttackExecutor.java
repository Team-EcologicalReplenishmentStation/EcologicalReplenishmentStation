package cn.aurorian.ers.entity.creatures.eosuchosaurusantiquus;

import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.effect.ErsBleedingEffect;
import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.MobAttack;
import cn.aurorian.ers.init.ErsItems;
import cn.aurorian.ers.util.ErsUtils;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class EosuchosaurusAntiquusAttackExecutor {
    private static final EosuchosaurusAntiquusAttackExecutor INSTANCE = new EosuchosaurusAntiquusAttackExecutor();

    public static EosuchosaurusAntiquusAttackExecutor getInstance() {
        return INSTANCE;
    }

    public void executeAttack(MobAttack attack, EosuchosaurusAntiquusEntity mount) {
        if (attack.animatorTick == AttackType.ANTIQUUS_ATTACK.getAnimationLength() - 9) {
            double range = 1.4 * mount.getRenderSize();
            double damage = mount.getAttributeValue(Attributes.ATTACK_DAMAGE);
            damage = mount.checkEquipment(ErsItems.BULLY_STICK.get()) ? damage * 1.4 : damage;
            Vector3f foodPos = mount.getFoodPosition();
            double x = mount.getX() + foodPos.x;
            double y = mount.getY() + foodPos.y;
            double z = mount.getZ() + foodPos.z;

            List<AttackHit> entities = AttackHit.find(mount,
                            new AABB(x - range, y - range, z - range, x + range * 0.7, y + range, z + range * 0.7),
                            entity -> entity != mount.getControllingPassenger()
                                    && entity != mount.getOwner());

            for (AttackHit hit : entities) {
                LivingEntity living = hit.target();
                hit.hurt(mount.level().damageSources().mobAttack(mount), (float) damage);
                ErsBleedingEffect.giveBleedingEffect(living, 2);
                mount.setBloody(true);
            }
        }
    }

    public void executeTurningAttack(MobAttack attack, EosuchosaurusAntiquusEntity mount) {
        if (attack.animatorTick == AttackType.ANTIQUUS_ATTACK_TURN.getAnimationLength() - 8) {
            Vec3 pos = mount.position();
            double range = 2 * mount.getScale();
            double startX = pos.x;
            double startY = pos.y;
            double startZ = pos.z;

            AABB attackBox = new AABB(
                    startX - range, startY - range, startZ - range, startX + range, startY + range, startZ + range);

            List<AttackHit> entities = AttackHit.find(mount, attackBox);
            double damage = mount.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.2;
            for (AttackHit hit : entities) {
                LivingEntity livingEntity = hit.target();
                if (livingEntity.equals(mount.getControllingPassenger())) continue;
                hit.hurt(mount.level().damageSources().mobAttack(mount), (float) damage);
                ErsBleedingEffect.giveBleedingEffect(livingEntity, 2);
                mount.setBloody(true);
            }
        }

        if (attack.animatorTick == AttackType.ANTIQUUS_ATTACK_TURN.getAnimationLength()) {
            Player player = (Player) mount.getControllingPassenger();
            attack.turningAttackDirection =
                    Objects.requireNonNullElse(player, mount).getLookAngle().normalize();

            float playerYaw = Objects.requireNonNullElse(player, mount).getYHeadRot();
            float bodyYaw = mount.yBodyRot;
            float yawDiff = Mth.wrapDegrees(playerYaw - bodyYaw);

            if (yawDiff > 0) {
                mount.triggerAnim("attack", "right_attack");
            } else {
                mount.triggerAnim("attack", "left_attack");
            }
        }

        if (attack.animatorTick == 1) {
            mount.setYBodyRot(ErsUtils.yRotationFromDirection(attack.turningAttackDirection));
        }
    }
}
