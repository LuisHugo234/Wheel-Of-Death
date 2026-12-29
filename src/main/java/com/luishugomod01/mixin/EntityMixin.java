package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "broadcastToPlayer", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarEntidadesCordura(ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
        Entity self = (Entity) (Object) this;
        if (self.entityTags().contains("alucinacion_cordura")) {
            if (!Ruleta_Hardcore.puedeVerAlucinacion(player.getUUID())) {
                cir.setReturnValue(false);
            }
        } else if (self.entityTags().contains("pesadilla_materializada")) {
            if (!Ruleta_Hardcore.estaEnCorduraMinima(player.getUUID())) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "canSpawnSprintParticle", at = @At("HEAD"), cancellable = true)
    private void ruleta$ocultarParticulasSprintMomentoLugo(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player p
                && p.isInvisible()
                && p.level().dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canUsePortal", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearPortalEnBunker(boolean allowPassengers, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayer sp && BunkerOguhManager.estaProtegidoEnBunker(sp)) {
            BunkerOguhManager.notificarTeletransporteBloqueado(sp);
            cir.setReturnValue(false);
        }
    }
}
