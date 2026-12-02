package com.bawnorton.tacz_eo.compat.jacaranda;

import com.bawnorton.tacz_eo.client.mixin.injectors.jacaranda.GlintsAccessor;
import com.bawnorton.tacz_eo.compat.ModQuery;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.jacaranda.mc.ItemHook;
//? if <=1.20.1 {
/*import dev.jacaranda.mc.Glints;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Contract;

import java.util.function.IntConsumer;

public final class JacarandaGunRenderer {
    private FirstPersonRender firstPersonRender;
    private boolean capturingGun;
    private MultiBufferSource itemBuffers;

    public boolean appliesTo(ItemStack stack) {
        return stack.isEnchanted() && !ModQuery.isModAbsent("jacaranda");
    }

    public RenderType glintType() {
        if (ItemHook.glintOff()) {
            return null;
        }

        int tint = ItemHook.glintTint();
        if (tint != 0) {
            //? if <=1.20.1 {
            /*RenderType tinted = GlintsAccessor.createTintedGlint(Glints.ITEM, tint);
            *///?} else {
            RenderType tinted = GlintsAccessor.createTintedGlint(0, tint);
            //?}
            if (tinted != null) {
                return tinted;
            }
        }
        return RenderType.glint();
    }

    public MultiBufferSource setItemBuffers(MultiBufferSource buffers) {
        MultiBufferSource previous = itemBuffers;
        itemBuffers = buffers;
        return previous;
    }

    public MultiBufferSource.BufferSource flushableBuffers(MultiBufferSource buffers) {
        if (buffers instanceof MultiBufferSource.BufferSource source) {
            return source;
        }
        return itemBuffers instanceof MultiBufferSource.BufferSource source ? source : null;
    }

    @SuppressWarnings("Contract")
    @Contract("_, _ -> _")
    public boolean registerGlintBuffer(MultiBufferSource.BufferSource buffers, RenderType glint) {
        return GlintsAccessor.registerBuffer(buffers, glint);
    }

    public boolean setCapturingGun(boolean capturing) {
        boolean previous = capturingGun;
        capturingGun = capturing;
        return previous;
    }

    public boolean isCapturingGun() {
        return capturingGun;
    }

    public void renderFirstPerson(
            LocalPlayer player,
            ItemStack stack,
            ItemDisplayContext context,
            PoseStack poseStack,
            MultiBufferSource buffers,
            int light,
            IntConsumer renderGun
    ) {
        FirstPersonRender previous = firstPersonRender;
        FirstPersonRender render = new FirstPersonRender(stack, context, renderGun);
        PoseStack itemPose = new PoseStack();
        itemPose.last().pose().set(poseStack.last().pose());
        itemPose.last().normal().set(poseStack.last().normal());
        firstPersonRender = render;
        try {
            Minecraft.getInstance().getItemRenderer().renderStatic(
                    player,
                    stack,
                    context,
                    context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
                    itemPose,
                    buffers,
                    player.level(),
                    light,
                    OverlayTexture.NO_OVERLAY,
                    player.getId()
            );
        } finally {
            firstPersonRender = previous;
        }
        if (!render.rendered) {
            renderGun.accept(light);
        }
    }

    public boolean renderCustomItem(ItemStack stack, ItemDisplayContext context, MultiBufferSource captureBuffers, int light) {
        FirstPersonRender render = firstPersonRender;
        if (render == null || render.rendered || render.stack != stack || render.context != context) {
            return false;
        }

        render.rendered = true;
        render.captureBuffers = captureBuffers;
        try {
            render.renderGun.accept(light);
        } finally {
            render.captureBuffers = null;
        }
        return true;
    }

    public MultiBufferSource modelBuffers(ItemStack stack, MultiBufferSource buffers) {
        FirstPersonRender render = firstPersonRender;
        return render != null && render.stack == stack && render.captureBuffers != null ? render.captureBuffers : buffers;
    }

    public boolean isCapturingFirstPersonGun() {
        return firstPersonRender != null && firstPersonRender.captureBuffers != null;
    }

    public boolean isRenderingFirstPersonGun() {
        return firstPersonRender != null && firstPersonRender.rendered;
    }

    private static final class FirstPersonRender {
        private final ItemStack stack;
        private final ItemDisplayContext context;
        private final IntConsumer renderGun;
        private MultiBufferSource captureBuffers;
        private boolean rendered;

        private FirstPersonRender(ItemStack stack, ItemDisplayContext context, IntConsumer renderGun) {
            this.stack = stack;
            this.context = context;
            this.renderGun = renderGun;
        }
    }
}
