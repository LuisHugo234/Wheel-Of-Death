package com.luishugomod01.mixin;

import com.luishugomod01.oguh.diamante.DiamanteOguhSavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {

    @Inject(method = "placeBlock", at = @At("RETURN"))
    private void ruleta$onPlaceBlock(BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())
                && context != null
                && !context.getLevel().isClientSide()
                && context.getLevel() instanceof ServerLevel serverLevel
                && DiamanteOguhSavedData.esMenaDiamante(state)) {
            DiamanteOguhSavedData.registrarMenaColocada(serverLevel, context.getClickedPos());
        }
    }
}
