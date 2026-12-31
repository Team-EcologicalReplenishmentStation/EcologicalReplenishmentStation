package cn.aurorian.ers.util;

import cn.aurorian.ers.EcologicalReplenishmentStation;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.keyframe.event.SoundKeyframeEvent;

public class SimpleAutoPlayingSoundKeyFrameHandler<A extends GeoAnimatable>
        implements AnimationController.SoundKeyframeHandler<A> {
    private final String namespace;

    public SimpleAutoPlayingSoundKeyFrameHandler() {
        this.namespace = EcologicalReplenishmentStation.MODID;
    }

    public SimpleAutoPlayingSoundKeyFrameHandler(String namespace) {
        this.namespace = namespace;
    }

    @Override
    public void handle(SoundKeyframeEvent<A> soundKeyframeEvent) {
        ClientSimpleAutoPlayingSoundKeyFrameHandler.handle(soundKeyframeEvent, namespace);
    }
}
