package com.bawnorton.tacz_eo.client.mixin.injectors.v1_21_1.tacz;

import com.bawnorton.tacz_eo.client.tooltip.v1_21_1.GunTooltipLayout;
import com.bawnorton.tacz_eo.enchantment.v1_21_1.EnchantmentValueEffects;
import com.bawnorton.tacz_eo.enchantment.v1_21_1.HeadshotCondition;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.tacz.guns.client.tooltip.ClientGunTooltip;
import com.tacz.guns.item.GunTooltipPart;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientGunTooltip.class, remap = false)
abstract class ClientGunTooltipMixin implements GunTooltipLayout.DetachableRows {
    @Shadow
    @Final
    private ItemStack gun;
    @Shadow
    private int maxWidth;
    @Shadow
    private MutableComponent tips;
    @Shadow
    private MutableComponent packInfo;
    @Unique
    private int tacz_eo$gunBodyWidth;
    @Unique
    private boolean tacz_eo$rowsDetached;

    @Inject(
            method = "getText",
            at = @At(
                    value = "FIELD",
                    target = "Lcom/tacz/guns/item/GunTooltipPart;UPGRADES_TIP:Lcom/tacz/guns/item/GunTooltipPart;",
                    opcode = Opcodes.GETSTATIC
            )
    )
    private void measureGunBody(CallbackInfo ci) {
        tacz_eo$gunBodyWidth = maxWidth;
    }

    @Override
    public GunTooltipLayout.Rows tacz_eo$detachRows() {
        maxWidth = tacz_eo$gunBodyWidth;
        tacz_eo$rowsDetached = true;
        return new GunTooltipLayout.Rows(tips, packInfo);
    }

    @Inject(method = "shouldShow", at = @At("HEAD"), cancellable = true)
    private void suppressDetachedRows(GunTooltipPart part, CallbackInfoReturnable<Boolean> cir) {
        if (tacz_eo$rowsDetached && (part == GunTooltipPart.UPGRADES_TIP || part == GunTooltipPart.PACK_INFO)) {
            cir.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(
            method = "getText",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/util/AttachmentDataUtils;getDamageWithAttachment(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;)D"
            )
    )
    private double showDamageEffects(double original) {
        return EnchantmentValueEffects.apply(
                gun,
                EnchantmentEffectComponents.DAMAGE,
                (float) original,
                RandomSource.create(0L),
                effect -> effect.requirements().isEmpty()
        );
    }

    @ModifyExpressionValue(
            method = "getText",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/tacz/guns/util/AttachmentDataUtils;getHeadshotMultiplier(Lnet/minecraft/world/item/ItemStack;Lcom/tacz/guns/resource/pojo/data/gun/GunData;)D"
            )
    )
    private double showHeadshotEffects(double original) {
        return EnchantmentValueEffects.apply(
                gun,
                EnchantmentEffectComponents.DAMAGE,
                (float) original,
                RandomSource.create(0L),
                effect -> effect.requirements().filter(HeadshotCondition.class::isInstance).isPresent()
        );
    }
}
