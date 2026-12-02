package com.bawnorton.tacz_eo.client.render;

import com.bawnorton.tacz_eo.TACZEO;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
//? if <=1.20.1 {
/*import com.tacz.guns.compat.oculus.OculusCompat;
import net.neoforged.client.event.RegisterShadersEvent;
import net.neoforged.fml.common.Mod.EventBusSubscriber;
*///?} else {
import com.tacz.guns.compat.iris.IrisCompat;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
//?}
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;

import java.io.IOException;

//? if <=1.20.1 {
/*@EventBusSubscriber(modid = TACZEO.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
*///?} else {
@EventBusSubscriber(modid = TACZEO.MOD_ID, value = Dist.CLIENT)
//?}
public final class GunGlintRenderer {
    private static ShaderInstance shader;
    private static ImmediatePass immediatePass;
    private static RenderType staticItemGlint;

    private GunGlintRenderer() {
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        ShaderInstance gunGlint = new ShaderInstance(event.getResourceProvider(), "rendertype_glint", DefaultVertexFormat.NEW_ENTITY) {
            @Override
            public String getName() {
                return TACZEO.MOD_ID + ":gun_glint";
            }
        };
        event.registerShader(gunGlint, loaded -> shader = loaded);
    }

    public static boolean canReplay() {
        //? if <=1.20.1 {
        /*return shader != null && !OculusCompat.isUsingRenderPack();
        *///?} else {
        return shader != null && !IrisCompat.isUsingRenderPack();
        //?}
    }

    public static ImmediatePass setImmediatePass(ImmediatePass pass) {
        ImmediatePass previous = immediatePass;
        immediatePass = pass;
        return previous;
    }

    public static RenderType immediateGlint(RenderType material) {
        return immediatePass != null && immediatePass.material == material ? immediatePass.glint : null;
    }

    public static RenderType setStaticItemGlint(RenderType glint) {
        RenderType previous = staticItemGlint;
        staticItemGlint = glint;
        return previous;
    }

    public static RenderType staticItemGlint() {
        return staticItemGlint;
    }

    public static void drawBound(VertexBuffer buffer, Matrix4f modelView, Matrix4f projection, RenderType glint) {
        ShaderInstance previous = RenderSystem.getShader();
        glint.setupRenderState();
        try {
            buffer.drawWithShader(modelView, projection, shader);
        } finally {
            glint.clearRenderState();
            RenderSystem.setShader(() -> previous);
        }
    }

    public record ImmediatePass(RenderType material, RenderType glint) {
    }
}
