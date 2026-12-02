package com.bawnorton.tacz_eo.client.mixin.injectors.tacz;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.client.render.GunEnchantmentRendering;
import com.bawnorton.tacz_eo.client.render.GunGlintRenderer;
import com.bawnorton.tacz_eo.compat.jacaranda.JacarandaGunRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.compat.ar.ARCompat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@SuppressWarnings("ConstantValue")
@Mixin(value = BedrockModel.class, remap = false)
abstract class BedrockModelMixin {
    @WrapMethod(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V")
    private void replayGunFoil(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay,
                               float red, float green, float blue, float alpha, MultiBufferSource bufferSource, Operation<Void> original) {
        GunGlintRenderer.ImmediatePass previous = GunGlintRenderer.setImmediatePass(null);
        try {
            if ((Object) this instanceof BedrockGunModel model && model.getCurrentGunItem() != null) {
                RenderType glint = GunEnchantmentRendering.glintType(model.getCurrentGunItem());
                MultiBufferSource.BufferSource source = TACZEO.getCompat()
                        .getJacarandaCompat()
                        .map(compat -> compat.getRenderer().flushableBuffers(bufferSource))
                        .orElse(null);
                if (glint != null && renderType.format() == DefaultVertexFormat.NEW_ENTITY
                        && source != null && source.getClass() == MultiBufferSource.BufferSource.class
                        && GunGlintRenderer.canReplay() && !ARCompat.shouldAccelerate()
                ) {
                    source.endBatch(renderType);
                    GunGlintRenderer.setImmediatePass(new GunGlintRenderer.ImmediatePass(renderType, glint));
                }
            }
            original.call(matrixStack, transformType, renderType, light, overlay, red, green, blue, alpha, bufferSource);
        } finally {
            GunGlintRenderer.setImmediatePass(previous);
        }
    }

    @WrapOperation(
            method = "render*",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;",
                            remap = true
                    )
                    //? if <=1.20.1 {
                    /*, @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;",
                            remap = true
                    )
                    *///?}
            }
    )
    private VertexConsumer addGunFoil(@Coerce MultiBufferSource buffers, RenderType type, Operation<VertexConsumer> original,
                                      @Share("gunFoil") LocalRef<RenderType> gunFoil) {
        if ((Object) this instanceof BedrockGunModel model && model.getCurrentGunItem() != null) {
            ItemStack gun = model.getCurrentGunItem();
            MultiBufferSource modelBuffers = TACZEO.getCompat()
                    .getJacarandaCompat()
                    .map(compat -> compat.getRenderer().modelBuffers(gun, buffers))
                    .orElse(null);
            if (GunGlintRenderer.immediateGlint(type) == null) {
                RenderType glint = GunEnchantmentRendering.glintType(gun);
                if (glint != null) {
                    RenderType bufferedGlint = GunEnchantmentRendering.bufferedGlintType(buffers, glint);
                    gunFoil.set(bufferedGlint);
                    return GunEnchantmentRendering.foilBuffer(modelBuffers, type, bufferedGlint);
                }
            }
            if (modelBuffers != buffers) {
                return modelBuffers.getBuffer(type);
            }
        }

        return original.call(buffers, type);
    }

    @WrapOperation(
            method = "render*",
            at = {
                    @At(
                            value = "INVOKE",
                            target = "Lcom/tacz/guns/util/RenderHelper;endBatch(Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/RenderType;)V"
                    )
                    //? if <=1.20.1 {
                    /*, @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch(Lnet/minecraft/client/renderer/RenderType;)V",
                            remap = true
                    )
                    *///?}
            }
    )
    private void flushGunFoil(@Coerce MultiBufferSource buffer, RenderType renderType, Operation<Void> original,
                              @Share("gunFoil") LocalRef<RenderType> gunFoil) {
        original.call(buffer, renderType);
        boolean replay = GunGlintRenderer.immediateGlint(renderType) != null;
        RenderType bufferedGlint = gunFoil.get();
        if (replay || bufferedGlint != null) {
            MultiBufferSource.BufferSource source = TACZEO.getCompat()
                    .getJacarandaCompat()
                    .map(compat -> compat.getRenderer().flushableBuffers(buffer))
                    .orElse(null);
            if (source != null) {
                if (source != buffer) {
                    source.endBatch(renderType);
                }
                if (bufferedGlint != null) {
                    source.endBatch(bufferedGlint);
                }
            }
            if (replay) {
                GunGlintRenderer.setImmediatePass(null);
            }
        }
    }
}
