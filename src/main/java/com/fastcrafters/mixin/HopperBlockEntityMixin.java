package com.sharksmp.mixin;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(HopperBlockEntity.class)
public class HopperBlockEntityMixin {

    @ModifyConstant(method = "tryMoveItems", constant = @Constant(intValue = 8))
    private static int fastCooldown(int original) {
        return 1;
    }

    @ModifyConstant(
        method = "tryMoveInItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;",
        constant = @Constant(intValue = 1)
    )
    private static int transferFourItems(int original) {
        return 4;
    }
}
