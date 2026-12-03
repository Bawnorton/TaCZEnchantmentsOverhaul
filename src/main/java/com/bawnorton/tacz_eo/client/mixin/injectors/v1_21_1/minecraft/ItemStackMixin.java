package com.bawnorton.tacz_eo.client.mixin.injectors.v1_21_1.minecraft;

import com.bawnorton.tacz_eo.client.tooltip.v1_21_1.GunTooltipLayout;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IGun;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @WrapOperation(
            method = "getTooltipLines",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"
            )
    )
    private void markEnchantmentLines(ItemStack stack, DataComponentType<? extends TooltipProvider> type, Item.TooltipContext context, Consumer<Component> lines, TooltipFlag flag, Operation<Void> original) {
        if (type != DataComponents.ENCHANTMENTS || !(stack.getItem() instanceof IGun)) {
            original.call(stack, type, context, lines, flag);
            return;
        }

        Consumer<Component> markLine = line -> {
            lines.accept(line);
            GunTooltipLayout.placeBeforePrompt(line, GunTooltipLayout.Section.ENCHANTMENTS);
        };

        original.call(stack, type, context, markLine, flag);
    }
}
