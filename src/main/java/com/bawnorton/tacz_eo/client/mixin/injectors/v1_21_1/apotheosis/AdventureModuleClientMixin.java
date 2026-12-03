package com.bawnorton.tacz_eo.client.mixin.injectors.v1_21_1.apotheosis;

import com.bawnorton.tacz_eo.client.tooltip.v1_21_1.GunTooltipLayout;
import com.bawnorton.tacz_eo.mixin.plugin.annotation.IfModLoaded;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Either;
import com.tacz.guns.api.item.IGun;
import dev.shadowsoffire.apotheosis.client.AdventureModuleClient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;

@IfModLoaded("apotheosis")
@Mixin(value = AdventureModuleClient.class, remap = false)
abstract class AdventureModuleClientMixin {
    @WrapOperation(
            method = "affixTooltips",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;addAll(ILjava/util/Collection;)Z"
            )
    )
    private static boolean markAffixLines(List<Component> tooltip, int index, Collection<Component> affixes, Operation<Boolean> original, ItemTooltipEvent e) {
        boolean added = original.call(tooltip, index, affixes);
        if (added && e.getItemStack().getItem() instanceof IGun) {
            affixes.forEach(line -> GunTooltipLayout.placeBeforePrompt(line, GunTooltipLayout.Section.AFFIXES));
        }
        return added;
    }

    @WrapOperation(
            method = "comps",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(ILjava/lang/Object;)V"
            )
    )
    private static void keepAffixPlacement(List<Either<FormattedText, TooltipComponent>> tooltip, int index, Object replacement, Operation<Void> original, @Local Either<FormattedText, TooltipComponent> previous) {
        if (replacement instanceof Either<?, ?> entry) {
            previous.left().ifPresent(text -> entry.right().ifPresent(component -> GunTooltipLayout.copyPlacement(text, component)));
        }
        original.call(tooltip, index, replacement);
    }
}
