package com.sharksmp.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrafterBlockEntity.class)
public abstract class CrafterBlockEntityMixin {

    @Shadow public abstract boolean isSlotDisabled(int slot);
    @Shadow public abstract ItemStack getItem(int slot);

    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void stackUpTo64(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (this.isSlotDisabled(slot)) {
            cir.setReturnValue(false);
            return;
        }

        ItemStack current = this.getItem(slot);
        if (!current.isEmpty() && ItemStack.isSameItemSameComponents(current, stack) && current.getCount() < current.getMaxStackSize()) {
            cir.setReturnValue(true);
            return;
        }

        for (int i = 0; i < 9; i++) {
            if (this.isSlotDisabled(i)) continue;
            ItemStack other = this.getItem(i);
            if (!other.isEmpty() && ItemStack.isSameItemSameComponents(other, stack) && other.getCount() < other.getMaxStackSize()) {
                cir.setReturnValue(false);
                return;
            }
        }

        cir.setReturnValue(current.isEmpty());
    }
}
