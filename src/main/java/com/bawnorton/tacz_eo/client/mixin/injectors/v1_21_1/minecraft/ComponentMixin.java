package com.bawnorton.tacz_eo.client.mixin.injectors.v1_21_1.minecraft;

import com.bawnorton.tacz_eo.client.tooltip.v1_21_1.GunTooltipLayout;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Component.class)
interface ComponentMixin {
    @ModifyReturnValue(
            method = {
                    "copy",
                    "plainCopy"
            },
            at = @At("RETURN")
    )
    private MutableComponent copyTooltipPlacement(MutableComponent copy) {
        GunTooltipLayout.copyPlacement(this, copy);
        return copy;
    }
}
