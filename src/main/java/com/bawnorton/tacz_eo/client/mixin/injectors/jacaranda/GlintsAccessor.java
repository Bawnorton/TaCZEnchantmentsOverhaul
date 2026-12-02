package com.bawnorton.tacz_eo.client.mixin.injectors.jacaranda;

import com.bawnorton.tacz_eo.mixin.plugin.annotation.IfModLoaded;
import dev.jacaranda.mc.Glints;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("jacaranda")
@Mixin(value = Glints.class, remap = false)
public interface GlintsAccessor {
    @Invoker("tinted")
    static RenderType createTintedGlint(int kind, int tint) {
        throw new AssertionError();
    }

    @Invoker("fixed")
    static boolean registerBuffer(MultiBufferSource.BufferSource buffers, RenderType glint) {
        throw new AssertionError();
    }
}
