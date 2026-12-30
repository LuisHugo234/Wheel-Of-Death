package com.luishugomod01.mixin;

import com.luishugomod01.oguh.diamante.DiamanteOguhSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public abstract class PistonBaseBlockMixin {

    @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
    private static void ruleta$bloquearEmpujeMenaDiamanteColocada(
            BlockState state,
            Level level,
            BlockPos pos,
            Direction movementDirection,
            boolean allowDestroy,
            Direction pistonFacing,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (level != null
                && !level.isClientSide()
                && level instanceof ServerLevel serverLevel
                && DiamanteOguhSavedData.esMenaDiamante(state)
                && DiamanteOguhSavedData.esMenaColocada(serverLevel, pos)) {
            cir.setReturnValue(false);
        }
    }
}
