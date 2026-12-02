package com.bawnorton.tacz_eo.client.mixin.injectors.tacz;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.client.render.GunEnchantmentRendering;
import com.bawnorton.tacz_eo.client.render.GunGlintRenderer;
import com.bawnorton.tacz_eo.compat.jacaranda.JacarandaGunRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.renderer.item.ExternalGunItemVboRenderer;
import com.tacz.guns.client.renderer.item.StaticGunRenderResult;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ExternalGunItemVboRenderer.class, remap = false)
abstract class ExternalGunItemVboRendererMixin {
    @WrapMethod(method = "tryRender")
    private static StaticGunRenderResult renderWithGlint(
            ItemStack stack,
            ItemDisplayContext context,
            boolean useLod,
            PoseStack pose,
            MultiBufferSource buffers,
            int packedLight,
            int packedOverlay,
            Operation<StaticGunRenderResult> original
    ) {
        RenderType previous = GunGlintRenderer.setStaticItemGlint(GunEnchantmentRendering.glintType(stack));
        try {
            return original.call(stack, context, useLod, pose, buffers, packedLight, packedOverlay);
        } finally {
            GunGlintRenderer.setStaticItemGlint(previous);
        }
    }

    @Inject(
            method = "tryRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/client/renderer/external/ExternalGunAppearance;resolve(Lnet/minecraft/world/item/ItemStack;Z)Lcom/tacz/guns/client/renderer/external/ExternalGunAppearance$Resolution;"
            ),
            cancellable = true
    )
    private static void keepBufferedEffects(
            ItemStack stack,
            ItemDisplayContext context,
            boolean useLod,
            PoseStack pose,
            MultiBufferSource buffers,
            int packedLight,
            int packedOverlay,
            CallbackInfoReturnable<StaticGunRenderResult> cir
    ) {
        Boolean applies = TACZEO.getCompat()
                .getJacarandaCompat()
                .map(compat -> compat.getRenderer().appliesTo(stack))
                .orElse(false);
        boolean capture = applies && buffers.getClass() != MultiBufferSource.BufferSource.class;
        if (capture || GunGlintRenderer.staticItemGlint() != null && !GunGlintRenderer.canReplay()) {
            cir.setReturnValue(StaticGunRenderResult.UNSUPPORTED);
        }
    }
}
