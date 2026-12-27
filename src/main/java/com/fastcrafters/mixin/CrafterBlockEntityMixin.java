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
    private void fillAllSlotsEvenlyTo64(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (this.isSlotDisabled(slot)) {
            cir.setReturnValue(false);
            return;
        }

        ItemStack current = this.getItem(slot);
        if (!current.isEmpty()) {
            if (!ItemStack.isSameItemSameComponents(current, stack) || current.getCount() >= current.getMaxStackSize()) {
                cir.setReturnValue(false);
                return;
            }
        }

        int currentCount = current.isEmpty() ? 0 : current.getCount();

        // Only allow placing into this slot if no other enabled slot has fewer items (up to 64)
        for (int i = 0; i < 9; i++) {
            if (i == slot || this.isSlotDisabled(i)) continue;
            ItemStack other = this.getItem(i);
            int otherCount = other.isEmpty() ? 0 : other.getCount();
            if (otherCount < currentCount) {
                cir.setReturnValue(false);
                return;
            }
        }

        cir.setReturnValue(true);
    }
}
