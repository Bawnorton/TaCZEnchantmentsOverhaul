package com.bawnorton.tacz_eo.client.mixin.injectors.jacaranda;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.compat.jacaranda.JacarandaGunRenderer;
import com.bawnorton.tacz_eo.mixin.plugin.annotation.IfModLoaded;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.jacaranda.mc.ItemHook;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@IfModLoaded("jacaranda")
@Mixin(value = ItemHook.class, remap = false)
abstract class ItemHookMixin {
    @SuppressWarnings("NameDoesntMatchTargetClass")
    @WrapMethod(method = "special")
    private static void rememberItemBuffers(BlockEntityWithoutLevelRenderer renderer, ItemStack stack, ItemDisplayContext context,
                                            PoseStack pose, MultiBufferSource buffers, int light, int overlay,
                                            Operation<Void> renderItem, Operation<Void> original) {
        JacarandaGunRenderer gunRenderer = tacz_eo$getGunRenderer();
        MultiBufferSource previous = gunRenderer.setItemBuffers(buffers);
        try {
            original.call(renderer, stack, context, pose, buffers, light, overlay, renderItem);
        } finally {
            gunRenderer.setItemBuffers(previous);
        }
    }

    @WrapOperation(
            method = "effects",
            at = @At(
                    value = "FIELD",
                    target = "Ldev/jacaranda/core/fx/FxFrame;outline:Z",
                    opcode = Opcodes.PUTFIELD
            )
    )
    private static void hideFirstPersonGunOutline(@Coerce Object frame, boolean outline, Operation<Void> original) {
        original.call(frame, outline && !tacz_eo$getGunRenderer().isRenderingFirstPersonGun());
    }

    @Unique
    private static JacarandaGunRenderer tacz_eo$getGunRenderer() {
        return TACZEO.getCompat().getJacarandaCompat().orElseThrow().getRenderer();
    }
}
