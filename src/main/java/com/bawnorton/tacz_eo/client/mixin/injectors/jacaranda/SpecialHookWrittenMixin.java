package com.bawnorton.tacz_eo.client.mixin.injectors.jacaranda;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.mixin.plugin.annotation.IfModLoaded;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("jacaranda")
@Mixin(targets = "dev.jacaranda.mc.SpecialHook$Written", remap = false)
abstract class SpecialHookWrittenMixin {
    @Unique
    private boolean tacz_eo$gunGeometry;

    @ModifyExpressionValue(
            method = "add",
            at = @At(
                    value = "FIELD",
                    target = "Ldev/jacaranda/mc/SpecialHook$Written;limit:I",
                    opcode = Opcodes.GETFIELD
            )
    )
    private int allowDetailedGunGeometry(int limit) {
        tacz_eo$gunGeometry |= TACZEO.getCompat().getJacarandaCompat().orElseThrow().getRenderer().isCapturingGun();
        return tacz_eo$gunGeometry ? Math.max(limit, 12_288) : limit;
    }

    @Inject(
            method = "clear",
            at = @At("HEAD")
    )
    private void resetGunGeometry(CallbackInfo ci) {
        tacz_eo$gunGeometry = false;
    }
}
