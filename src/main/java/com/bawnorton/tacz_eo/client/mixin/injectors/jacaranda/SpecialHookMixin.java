package com.bawnorton.tacz_eo.client.mixin.injectors.jacaranda;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.mixin.plugin.annotation.IfModLoaded;
import dev.jacaranda.mc.SpecialHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("jacaranda")
@Mixin(value = SpecialHook.class, remap = false)
abstract class SpecialHookMixin {
    @Inject(
            method = "part",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void captureOnlyTheGun(CallbackInfo ci) {
        if (TACZEO.getCompat().getJacarandaCompat().orElseThrow().getRenderer().isCapturingFirstPersonGun()) {
            ci.cancel();
        }
    }
}
