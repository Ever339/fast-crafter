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

    // Transfer once every 20 ticks (1.0 second) — change to 8 if you want vanilla speed but 64 items at once
    @ModifyConstant(method = "tryMoveItems", constant = @Constant(intValue = 8))
    private static int stackCooldown(int original) {
        return 20;
    }

    // Move up to 64 items (an entire stack) in a single transfer instead of 1
    @ModifyConstant(
        method = "tryMoveInItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;",
        constant = @Constant(intValue = 1)
    )
    private static int transferFullStack(int original) {
        return 64;
    }
}
