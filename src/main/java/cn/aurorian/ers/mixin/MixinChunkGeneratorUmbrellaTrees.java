package cn.aurorian.ers.mixin;

import cn.aurorian.oasis.world.UmbrellaTreeDecoration;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChunkGenerator.class)
public abstract class MixinChunkGeneratorUmbrellaTrees {
    @Inject(method = "applyBiomeDecoration", at = @At("HEAD"))
    private void oasis$decorateTrees(
            WorldGenLevel region, ChunkAccess chunk, StructureManager manager, CallbackInfo ci) {
        UmbrellaTreeDecoration.generate(region, chunk, manager, (ChunkGenerator) (Object) this);
    }
}
