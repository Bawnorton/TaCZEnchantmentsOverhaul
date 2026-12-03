package com.bawnorton.tacz_eo.client.mixin.injectors.v1_21_1.neoforge;

import com.bawnorton.tacz_eo.client.tooltip.v1_21_1.GunTooltipLayout;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(value = ClientHooks.class, remap = false)
abstract class ClientHooksMixin {
    @ModifyExpressionValue(
            method = "gatherTooltipComponentsFromElements",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/neoforge/client/event/RenderTooltipEvent$GatherComponents;getTooltipElements()Ljava/util/List;",
                    ordinal = 0
            )
    )
    private static List<Either<FormattedText, TooltipComponent>> layoutGunTooltip(List<Either<FormattedText, TooltipComponent>> elements) {
        GunTooltipLayout.arrange(elements);
        return elements;
    }
}
