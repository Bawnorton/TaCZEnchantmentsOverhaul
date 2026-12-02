package com.bawnorton.tacz_eo.client.mixin.injectors.tacz;

import com.bawnorton.tacz_eo.client.render.GunEnchantmentRendering;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.renderer.block.DisplayGunMeshGroup;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = DisplayGunMeshGroup.class, remap = false)
abstract class DisplayGunMeshGroupMixin {
    @WrapOperation(
            method = "tryRender",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/api/item/IGun;getIGunOrNull(Lnet/minecraft/world/item/ItemStack;)Lcom/tacz/guns/api/item/IGun;"
            )
    )
    private static IGun useBufferedDisplayModel(ItemStack stack, Operation<IGun> original) {
        return GunEnchantmentRendering.needsBufferedModel(stack) ? null : original.call(stack);
    }
}
