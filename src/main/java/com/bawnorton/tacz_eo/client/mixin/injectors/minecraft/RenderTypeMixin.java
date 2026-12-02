package com.bawnorton.tacz_eo.client.mixin.injectors.minecraft;

import com.bawnorton.tacz_eo.client.render.GunGlintRenderer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
//? if <=1.20.1 {
/*import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.BufferBuilder;
*///?}
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderType.class)
abstract class RenderTypeMixin {
    @Inject(
            //? if <=1.20.1 {
            /*method = "end",
            *///?} else {
            method = "draw",
            //?}
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/RenderType;clearRenderState()V",
                    shift = At.Shift.AFTER
            )
    )
    private void drawGunGlint(CallbackInfo ci
            //? if <=1.20.1 {
            /*, @Local BufferBuilder.RenderedBuffer rendered
            *///?}
    ) {
        RenderType type = (RenderType) (Object) this;
        RenderType glint = GunGlintRenderer.immediateGlint(type);
        if (glint == null) {
            return;
        }
        //? if <=1.20.1 {
        /*if (rendered.isEmpty()) {
            return;
        }
        *///?}
        VertexBuffer buffer = type.format().getImmediateDrawVertexBuffer();
        GunGlintRenderer.drawBound(buffer, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(), glint);
    }
}
