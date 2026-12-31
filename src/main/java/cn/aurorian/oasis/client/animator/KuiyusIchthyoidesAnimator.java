package cn.aurorian.oasis.client.animator;

import cn.aurorian.ers.client.animator.instance.ChlamydoselachusAcanthodiiAnimator;
import cn.aurorian.oasis.entity.kuiyusichthyoides.KuiyusIchthyoidesEntity;

public class KuiyusIchthyoidesAnimator extends ChlamydoselachusAcanthodiiAnimator {
    private static final String[] TAIL_BONES = {"tail_1", "tail_2", "tail_3"};

    public KuiyusIchthyoidesAnimator(KuiyusIchthyoidesEntity entity) {
        super(entity);
    }

    @Override
    protected String[] getTailBoneNames() {
        return TAIL_BONES;
    }
}
