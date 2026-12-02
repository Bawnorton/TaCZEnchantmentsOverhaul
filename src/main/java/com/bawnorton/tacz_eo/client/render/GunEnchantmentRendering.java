package com.bawnorton.tacz_eo.client.render;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.config.TACZEOConfig;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;

public final class GunEnchantmentRendering {
    private GunEnchantmentRendering() {
    }

    private static boolean hasFoil(ItemStack stack) {
        return TACZEOConfig.get().showGunEnchantmentGlint && stack.hasFoil();
    }

    public static RenderType glintType(ItemStack stack) {
        if (hasFoil(stack)) {
            return TACZEO.getCompat()
                    .getJacarandaCompat()
                    .map(compat -> compat.getRenderer().glintType())
                    .orElse(RenderType.glint());
        }
        return null;
    }

    public static RenderType bufferedGlintType(MultiBufferSource buffers, RenderType glint) {
        if (glint == RenderType.glint()) return glint;

        MultiBufferSource.BufferSource flushable = flushableBuffers(buffers);
        if (flushable != null) {
            boolean registered = TACZEO.getCompat()
                    .getJacarandaCompat()
                    .map(compat -> compat.getRenderer().registerGlintBuffer(flushable, glint))
                    .orElse(false);

            if (registered) return glint;
        }

        return RenderType.glint();

    }

    public static VertexConsumer foilBuffer(MultiBufferSource buffers, RenderType material, RenderType glint) {
        if (glint == RenderType.glint()) {
            return ItemRenderer.getFoilBuffer(buffers, material, true, true);
        }
        return VertexMultiConsumer.create(buffers.getBuffer(glint), buffers.getBuffer(material));
    }


    public static MultiBufferSource.BufferSource flushableBuffers(MultiBufferSource buffers) {
        if (buffers instanceof MultiBufferSource.BufferSource source) {
            return source;
        }
        MultiBufferSource itemBuffers = TACZEO.getCompat()
                .getJacarandaCompat()
                .map(compat -> compat.getRenderer().getItemBuffers())
                .orElse(null);
        return itemBuffers instanceof MultiBufferSource.BufferSource source ? source : null;
    }

    public static boolean needsBufferedModel(ItemStack stack) {
        return hasFoil(stack) || TACZEO.getCompat()
                .getJacarandaCompat()
                .map(compat -> compat.getRenderer().appliesTo(stack))
                .orElse(false);
    }
}
