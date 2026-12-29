package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.entity.ParasitoSculkEntity;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.oguh.caliz.CalizSangreManager;
import com.luishugomod01.ruleta.CursosActivos;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import com.luishugomod01.vidas.VidasJugadorAccessor;
import com.mojang.datafixers.util.Either;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.util.Unit;
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements VidasJugadorAccessor {

    @Unique
    private int ruleta$vidas = -1;

    @Unique
    private boolean ruleta$vidasInicializadas = false;

    @Unique
    private Component ruleta$ultimoMensajeMuerte = null;

    @Unique
    private Component ruleta$mensajeMuerteOverride = null;

    @Shadow
    protected abstract void removeEntitiesOnShoulder();

    @Override
    public int ruleta$getVidas() {
        return this.ruleta$vidas;
    }

    @Override
    public void ruleta$setVidas(int vidas) {
        this.ruleta$vidas = Math.max(0, vidas);
    }

    @Override
    public boolean ruleta$isVidasInicializadas() {
        return this.ruleta$vidasInicializadas;
    }

    @Override
    public void ruleta$setVidasInicializadas(boolean inicializadas) {
        this.ruleta$vidasInicializadas = inicializadas;
    }

    @Override
    public Component ruleta$getUltimoMensajeMuerte() {
        return this.ruleta$ultimoMensajeMuerte;
    }

    @Override
    public void ruleta$setMensajeMuerteOverride(Component msg) {
        this.ruleta$mensajeMuerteOverride = msg;
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void ruleta$capturarMensajeMuerte(DamageSource damageSource, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (MomentoLugoServerManager.estaEnMomentoLugo(self.getUUID())) {
            self.setHealth(self.getMaxHealth());
            if (self.level() instanceof ServerLevel sLvl && MomentoLugoServerManager.esParticipanteVivo(self.getUUID())) {
                MomentoLugoServerManager.eliminarParticipante(sLvl.getServer(), self, "eliminado");
            }
            ci.cancel();
            return;
        }
        Component msg = this.ruleta$mensajeMuerteOverride != null
                ? this.ruleta$mensajeMuerteOverride
                : self.getCombatTracker().getDeathMessage();
        this.ruleta$ultimoMensajeMuerte = msg;
        Ruleta_Hardcore.removerCadenasVacio(self);
        GameType mode = self.gameMode.getGameModeForPlayer();
        if (mode == GameType.SURVIVAL || mode == GameType.ADVENTURE) {
            this.ruleta$mensajeMuerteOverride = null;
            this.removeEntitiesOnShoulder();
            ((LivingEntityDeathInvoker) self).ruleta$invokeCreateWitherRose(self.getKillCredit());
            ControlledSpectatorServerManager.manejarMuerteSinPantalla(
                    self,
                    damageSource,
                    msg,
                    () -> ((LivingEntityDeathInvoker) self).ruleta$invokeDropAllDeathLoot((ServerLevel) self.level(), damageSource)
            );
            ci.cancel();
        }
    }

    @Redirect(
            method = "die",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/damagesource/CombatTracker;getDeathMessage()Lnet/minecraft/network/chat/Component;"
            )
    )
    private Component ruleta$reemplazarMensajeMuerte(CombatTracker tracker) {
        if (this.ruleta$mensajeMuerteOverride != null) {
            return this.ruleta$mensajeMuerteOverride;
        }
        return tracker.getDeathMessage();
    }

    @Inject(method = "die", at = @At("TAIL"))
    private void ruleta$limpiarOverrideMuerte(DamageSource damageSource, CallbackInfo ci) {
        this.ruleta$mensajeMuerteOverride = null;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void ruleta$guardarVidasNbt(ValueOutput output, CallbackInfo ci) {
        output.putInt("PermaRuletaVidas", this.ruleta$vidas);
        output.putBoolean("PermaRuletaVidasInit", this.ruleta$vidasInicializadas);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void ruleta$cargarVidasNbt(ValueInput input, CallbackInfo ci) {
        this.ruleta$vidas = input.getIntOr("PermaRuletaVidas", -1);
        this.ruleta$vidasInicializadas = input.getBooleanOr("PermaRuletaVidasInit", false);
    }

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void ruleta$restaurarVidasAlRevivir(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        if (oldPlayer instanceof VidasJugadorAccessor oldAccessor) {
            this.ruleta$vidas = oldAccessor.ruleta$getVidas();
            this.ruleta$vidasInicializadas = oldAccessor.ruleta$isVidasInicializadas();
            ServerPlayer self = (ServerPlayer) (Object) this;
            if (this.ruleta$vidasInicializadas && this.ruleta$vidas <= 0) {
                self.setGameMode(GameType.SPECTATOR);
            }
            Ruleta_Hardcore.sincronizarVidasJugador(self);
            Ruleta_Hardcore.aplicarMochilaMaldita(self);
            Ruleta_Hardcore.reiniciarDescansoJugador(self);
            CalizSangreManager.aplicarModificadorVida(self);
        }
    }

    @Inject(method = "drop(Z)V", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearDropTeclaCadenaVacio(boolean dropAll, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (MomentoLugoServerManager.estaEnMomentoLugo(self.getUUID())
                || ParasitoSculkEntity.estaPoseido(self.getUUID())
                || self.getInventory().getSelectedItem().is(Ruleta_Hardcore.CADENA_VACIO)) {
            self.inventoryMenu.broadcastChanges();
            self.inventoryMenu.sendAllDataToRemote();
            if (self.containerMenu != self.inventoryMenu) {
                self.containerMenu.sendAllDataToRemote();
            }
            ci.cancel();
        }
    }

    @Inject(method = "drop(Lnet/minecraft/world/item/ItemStack;ZLnet/minecraft/util/Prediction;)Lnet/minecraft/world/entity/item/ItemEntity;", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearDropStackCadenaVacio(ItemStack stack, boolean randomly, Prediction prediction, CallbackInfoReturnable<ItemEntity> cir) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (MomentoLugoServerManager.estaEnMomentoLugo(self.getUUID())
                || ParasitoSculkEntity.estaPoseido(self.getUUID())
                || (stack != null && stack.is(Ruleta_Hardcore.CADENA_VACIO))) {
            self.inventoryMenu.broadcastChanges();
            self.inventoryMenu.sendAllDataToRemote();
            if (self.containerMenu != self.inventoryMenu) {
                self.containerMenu.sendAllDataToRemote();
            }
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "setGameMode", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearCambioModoEliminado(GameType gameType, CallbackInfoReturnable<Boolean> cir) {
        if (this.ruleta$vidasInicializadas && this.ruleta$vidas <= 0 && gameType != GameType.SPECTATOR) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearCamaEnLunaDeSangre(
            AbstractBedBlock bedBlock,
            BlockState state,
            BedRule bedRule,
            BlockPos pos,
            CallbackInfoReturnable<Either<Player.BedSleepingProblem, Unit>> cir
    ) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (CursosActivos.isBloodMoonActive() && self.level().dimension().equals(Level.OVERWORLD)) {
            self.sendOverlayMessage(
                    Component.literal("No puedes descansar durante la Luna de Sangre...")
                            .withStyle(ChatFormatting.RED)
            );
            cir.setReturnValue(Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
    }

    @Inject(method = "teleportTo(DDD)V", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearTeleportBunkerSimple(double x, double y, double z, CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        if (self.level() instanceof ServerLevel sLvl
                && BunkerOguhManager.debeBloquearTeletransporte(self, sLvl, x, y, z)) {
            ci.cancel();
        }
    }

    @Inject(
            method = "teleportTo(Lnet/minecraft/server/level/ServerLevel;DDDLjava/util/Set;FFZ)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$bloquearTeleportBunkerNivel(
            ServerLevel level,
            double x,
            double y,
            double z,
            Set<Relative> relatives,
            float yRot,
            float xRot,
            boolean resetCamera,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        double destX = (relatives != null && relatives.contains(Relative.X)) ? self.getX() + x : x;
        double destY = (relatives != null && relatives.contains(Relative.Y)) ? self.getY() + y : y;
        double destZ = (relatives != null && relatives.contains(Relative.Z)) ? self.getZ() + z : z;
        if (BunkerOguhManager.debeBloquearTeletransporte(self, level, destX, destY, destZ)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "teleport(Lnet/minecraft/world/level/portal/TeleportTransition;)Lnet/minecraft/server/level/ServerPlayer;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$bloquearTeleportTransitionBunker(
            TeleportTransition transition,
            CallbackInfoReturnable<ServerPlayer> cir
    ) {
        if (transition == null) {
            return;
        }
        ServerPlayer self = (ServerPlayer) (Object) this;
        ServerLevel destLevel = transition.newLevel();
        Vec3 pos = transition.position();
        double destX = (transition.relatives().contains(Relative.X)) ? self.getX() + pos.x : pos.x;
        double destY = (transition.relatives().contains(Relative.Y)) ? self.getY() + pos.y : pos.y;
        double destZ = (transition.relatives().contains(Relative.Z)) ? self.getZ() + pos.z : pos.z;
        if (BunkerOguhManager.debeBloquearTeletransporte(self, destLevel, destX, destY, destZ)) {
            cir.setReturnValue(self);
        }
    }
}
