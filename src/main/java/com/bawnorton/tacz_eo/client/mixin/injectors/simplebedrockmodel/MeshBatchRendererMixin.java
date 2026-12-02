package com.bawnorton.tacz_eo.client.mixin.injectors.simplebedrockmodel;

import com.bawnorton.tacz_eo.client.render.GunGlintRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "com.github.mcmodderanchor.simplebedrockmodel.v2.client.mesh.render.MeshBatchRenderer", remap = false)
abstract class MeshBatchRendererMixin {
    @Shadow
    @Final
    private Matrix4f projection;

    @Shadow
    private VertexBuffer bound;

    @Unique
    private Matrix4f tacz_eo$glintView;

    @Inject(
            method = "uploadModelView",
            at = @At("HEAD")
    )
    private void rememberGunTransform(Matrix4f modelView, CallbackInfo ci) {
        if (GunGlintRenderer.staticItemGlint() != null) {
            tacz_eo$glintView = modelView;
        }
    }

    @WrapMethod(method = "finishMaterial")
    private void drawGunGlint(Operation<Void> original) {
        Matrix4f modelView = tacz_eo$glintView;
        tacz_eo$glintView = null;
        VertexBuffer mesh = bound;
        original.call();
        RenderType glint = GunGlintRenderer.staticItemGlint();
        if (glint != null && modelView != null && mesh != null && mesh.getFormat() == DefaultVertexFormat.NEW_ENTITY) {
            mesh.bind();
            try {
                GunGlintRenderer.drawBound(mesh, modelView, projection, glint);
            } finally {
                VertexBuffer.unbind();
            }
        }
    }
}
