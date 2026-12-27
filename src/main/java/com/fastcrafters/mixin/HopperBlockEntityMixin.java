package com.sharksmp.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BooleanSupplier;

@Mixin(HopperBlockEntity.class)
public abstract class HopperBlockEntityMixin {

    @Unique
    private static boolean sharksmp$isBulkTransferring = false;

    @Shadow
    private void setCooldown(int cooldown) {
        throw new AssertionError();
    }

    @Shadow
    private static boolean tryMoveItems(Level level, BlockPos pos, BlockState state, HopperBlockEntity blockEntity, BooleanSupplier validator) {
        throw new AssertionError();
    }

    @Inject(method = "setCooldown", at = @At("HEAD"), cancellable = true)
    private void fastHopperCooldown(int cooldown, CallbackInfo ci) {
        if (cooldown > 1) {
            ci.cancel();
            this.setCooldown(1);
        }
    }

    @Inject(method = "tryMoveItems", at = @At("RETURN"))
    private static void transferFullStackInOneTick(Level level, BlockPos pos, BlockState state, HopperBlockEntity blockEntity, BooleanSupplier validator, CallbackInfoReturnable<Boolean> cir) {
        if (sharksmp$isBulkTransferring || !cir.getReturnValue()) {
            return;
        }

        sharksmp$isBulkTransferring = true;
        try {
            for (int i = 0; i < 63; i++) {
                ((HopperBlockEntityMixin) (Object) blockEntity).setCooldown(0);
                if (!tryMoveItems(level, pos, state, blockEntity, validator)) {
                    break;
                }
            }
        } finally {
            sharksmp$isBulkTransferring = false;
        }
    }
}

