package cn.aurorian.ers.entity.creatures.pterochirusdux;

import cn.aurorian.ers.api.hitbox.AttackHit;
import cn.aurorian.ers.entity.AttackType;
import cn.aurorian.ers.entity.MobAttack;
import cn.aurorian.ers.init.ErsItems;
import java.util.List;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class PterochirusDuxAttackExecutor {
    private static final PterochirusDuxAttackExecutor INSTANCE = new PterochirusDuxAttackExecutor();

    public static PterochirusDuxAttackExecutor getInstance() {
        return INSTANCE;
    }

    public void executeAttack(MobAttack attack, PterochirusDuxEntity mount) {
        if (!attack.triggered) {
            attack.triggered = true;
            mount.triggerOverlayAnimation("pterochirus_dux.attack");
        }

        if (attack.animatorTick == AttackType.DUX_ATTACK.getAnimationLength() - 5) {
            double range = 1.6 * mount.getRenderSize();
            double damage = mount.getAttributeValue(Attributes.ATTACK_DAMAGE);
            damage = mount.checkEquipment(ErsItems.BULLY_STICK.get()) ? damage * 1.4 : damage;
            Vector3f foodPos = mount.getFoodPosition();
            double x = mount.getX() + foodPos.x;
            double y = mount.getY() + foodPos.y;
            double z = mount.getZ() + foodPos.z;

            List<AttackHit> entities = AttackHit.find(mount,
                            new AABB(x - range, y - range, z - range, x + range, y + range, z + range),
                            entity -> entity != mount.getControllingPassenger()
                                    && entity != mount.getOwner());

            for (AttackHit hit : entities) {
                hit.hurt(mount.level().damageSources().mobAttack(mount), (float) damage);
            }
        }
    }

    public void executeFallOnGround(MobAttack attack, PterochirusDuxEntity mount) {
        if (mount.checkEquipment(ErsItems.RIDING_GUIDE.get())) {
            mount.ejectPassengers();
        }
    }
}
