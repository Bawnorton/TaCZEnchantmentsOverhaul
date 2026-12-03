/*!stonecutter-disabled
package com.bawnorton.tacz_eo.mixin.injectors.v1_20_1.tacz;

import com.bawnorton.tacz_eo.TACZEO;
import com.bawnorton.tacz_eo.mixin.injectors.tacz.ItemMixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.common.extensions.IForgeItem;
import net.neoforged.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = AbstractGunItem.class, remap = false)
abstract class AbstractGunItemMixin extends ItemMixin implements IGun, IForgeItem {
    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        ResourceLocation enchantmentId = ForgeRegistries.ENCHANTMENTS.getKey(enchantment);
        ResourceLocation gunId = getGunId(stack);
        if (TACZEO.canApplyEnchantmentToGun(enchantmentId, gunId)) {
            return true;
        }
        return enchantment.category.canEnchant(stack.getItem());
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        if (TACZEO.getCompat().getApotheosisModernRagnarokCompat().isPresent()) {
            return IForgeItem.super.getEnchantmentValue(stack);
        }
        return 15;
    }

    @Override
    public int getDefaultTooltipHideFlags(@NotNull ItemStack stack) {
        return ItemStack.TooltipPart.ENCHANTMENTS.getMask();
    }

    @Override
    protected boolean overrideIsEnchantable(ItemStack stack, Operation<Boolean> original) {
        return true;
    }
}
*/