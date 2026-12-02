package com.bawnorton.tacz_eo.client.mixin.injectors.tacz;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.client.render.GunEnchantmentRendering;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GunItemRendererWrapper.class, remap = false)
abstract class GunItemRendererWrapperMixin {
    @Unique
    private static ItemStack tacz_eo$renderedStack;

    @WrapOperation(
            method = "renderSlotTexture",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;",
                    remap = true
            )
    )
    private static VertexConsumer addSlotFoil(MultiBufferSource buffers, RenderType type, Operation<VertexConsumer> original) {
        RenderType glint = tacz_eo$renderedStack == null ? null : GunEnchantmentRendering.glintType(tacz_eo$renderedStack);
        if (glint == null) {
            return original.call(buffers, type);
        }
        return GunEnchantmentRendering.foilBuffer(buffers, type, GunEnchantmentRendering.bufferedGlintType(buffers, glint));
    }

    @WrapMethod(method = "renderByItem", remap = true)
    private void renderCustomGun(ItemStack stack, ItemDisplayContext transformType, PoseStack poseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay, Operation<Void> original) {
        ItemStack previousStack = tacz_eo$renderedStack;
        boolean previousCapture = TACZEO.getCompat()
                .getJacarandaCompat()
                .map(compat -> compat.getRenderer()
                        .setCapturingGun(
                                transformType != ItemDisplayContext.GUI && compat.getRenderer().appliesTo(stack)
                        )
                )
                .orElse(false);
        try {
            tacz_eo$renderedStack = stack;
            if (!transformType.firstPerson() || !TACZEO.getCompat()
                    .getJacarandaCompat()
                    .map(compat -> compat.getRenderer().renderCustomItem(stack, transformType, pBuffer, pPackedLight))
                    .orElse(false)) {
                original.call(stack, transformType, poseStack, pBuffer, pPackedLight, pPackedOverlay);
            }
        } finally {
            tacz_eo$renderedStack = previousStack;
            TACZEO.getCompat()
                    .getJacarandaCompat()
                    .ifPresent(compat -> compat.getRenderer().setCapturingGun(previousCapture));
        }
    }

    @WrapMethod(method = "renderFirstPerson")
    private void renderWithJacaranda(LocalPlayer player, ItemStack stack, ItemDisplayContext ctx, PoseStack poseStack, MultiBufferSource bufferSource, int light, float partialTick, Operation<Void> original) {
        boolean applies = TACZEO.getCompat()
                .getJacarandaCompat()
                .map(compat -> compat.getRenderer().appliesTo(stack))
                .orElse(false);
        if (applies) {
            TACZEO.getCompat()
                    .getJacarandaCompat()
                    .ifPresent(compat -> compat.getRenderer().renderFirstPerson(
                            player,
                            stack,
                            ctx,
                            poseStack,
                            bufferSource,
                            light,
                            itemLight -> original.call(player, stack, ctx, poseStack, bufferSource, itemLight, partialTick)
                    ));
        } else {
            original.call(player, stack, ctx, poseStack, bufferSource, light, partialTick);
        }
    }
}
