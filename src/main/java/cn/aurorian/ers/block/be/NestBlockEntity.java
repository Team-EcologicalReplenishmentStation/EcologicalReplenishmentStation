package cn.aurorian.ers.block.be;

import cn.aurorian.ers.block.NestBlock;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NestBlockEntity extends BlockEntity implements GeoBlockEntity {
    private static final String BUILDER_TAG = "NestBuilder";
    private @Nullable UUID builderId;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public NestBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(getBlockEntityType(pBlockState), pPos, pBlockState);
    }

    public void setBuilderId(UUID builderId) {
        this.builderId = builderId;
        setChanged();
    }

    public @Nullable UUID getBuilderId() {
        return builderId;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (builderId != null) tag.putUUID(BUILDER_TAG, builderId);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        builderId = tag.hasUUID(BUILDER_TAG) ? tag.getUUID(BUILDER_TAG) : null;
    }

    private static BlockEntityType<NestBlockEntity> getBlockEntityType(BlockState pState) {
        return ((NestBlock) pState.getBlock()).getBlockEntityType();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
