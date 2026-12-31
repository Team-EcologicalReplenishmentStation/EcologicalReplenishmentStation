package cn.aurorian.ers.mixin.geckolib;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.loading.math.MolangQueries;
import software.bernie.geckolib.loading.math.value.Variable;

@Mixin(value = MolangQueries.class, remap = false)
public abstract class MolangQueriesClientMixin {
    @Shadow
    static void registerVariable(Variable variable) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void ers$registerLegacyNan(CallbackInfo ci) {
        // Match the dedicated-server fallback for exported Molang offsets.
        registerVariable(new Variable("nan", 0));
    }
}
