package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.entity.CarceleroCadenasEntity;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Projectile.class)
public abstract class ProjectileMixin {

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void ruleta$reflejarOtrosProyectilesADistancia(HitResult hitResult, CallbackInfo ci) {
        Projectile selfProj = (Projectile) (Object) this;
        if (selfProj instanceof ThrownEnderpearl
                && selfProj.level() instanceof ServerLevel pearlLvl) {
            if (selfProj.getOwner() instanceof ServerPlayer ownerSp
                    && CarceleroCadenasEntity.estaEncadenado(ownerSp.getUUID())) {
                pearlLvl.playSound(null, ownerSp.getX(), ownerSp.getY(), ownerSp.getZ(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.1F, 0.8F);
                pearlLvl.playSound(null, ownerSp.getX(), ownerSp.getY(), ownerSp.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.5F, 1.4F);
                ownerSp.sendOverlayMessage(Component.literal("§c⛓ ¡Estás encadenado!"));
                selfProj.discard();
                ci.cancel();
                return;
            }
            if (selfProj.getOwner() instanceof ServerPlayer ownerSp
                    && BunkerOguhManager.estaProtegidoEnBunker(ownerSp)) {
                BunkerOguhManager.notificarTeletransporteBloqueado(ownerSp);
                selfProj.discard();
                ci.cancel();
                return;
            }
            Vec3 hitLoc = hitResult != null ? hitResult.getLocation() : selfProj.position();
            if (BunkerOguhManager.esPuertaCerrada(pearlLvl)
                    && (BunkerOguhManager.esPosicionDentroVolumenBunker(pearlLvl, hitLoc.x, hitLoc.y, hitLoc.z, 0.9)
                        || BunkerOguhManager.esPosicionDentroVolumenBunker(pearlLvl, selfProj.getX(), selfProj.getY(), selfProj.getZ(), 0.9))) {
                if (selfProj.getOwner() instanceof ServerPlayer ownerSp) {
                    BunkerOguhManager.notificarCompuertaSellada(ownerSp);
                }
                selfProj.discard();
                ci.cancel();
                return;
            }
        }
        if (selfProj instanceof Snowball
                && selfProj.level() instanceof ServerLevel snowLvl
                && snowLvl.dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)) {
            ServerPlayer lanzador = selfProj.getOwner() instanceof ServerPlayer ownerSp ? ownerSp : null;
            if (hitResult instanceof BlockHitResult bhr) {
                BlockPos hitPos = bhr.getBlockPos();
                MomentoLugoServerManager.manejarImpactoBolaNieveBloque(
                        snowLvl.getServer(), snowLvl, lanzador, hitPos, snowLvl.getBlockState(hitPos));
                selfProj.discard();
                ci.cancel();
                return;
            }
            if (hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof ServerPlayer vicSp) {
                MomentoLugoServerManager.manejarImpactoBolaNieveJugador(
                        snowLvl.getServer(), snowLvl, lanzador, vicSp, selfProj.getDeltaMovement());
                selfProj.discard();
                ci.cancel();
                return;
            }
        }
        if (!(selfProj instanceof ThrownEnderpearl)
                && selfProj.level() instanceof ServerLevel sLvl
                && BunkerOguhManager.isEventoRefugioActivo()
                && (BunkerOguhManager.esPosicionDentroVolumenBunker(sLvl, selfProj.getX(), selfProj.getY(), selfProj.getZ(), 0.4)
                    || (hitResult instanceof EntityHitResult hitEnt && hitEnt.getEntity() instanceof ServerPlayer hitSp
                        && BunkerOguhManager.estaProtegidoEnBunker(hitSp)))) {
            Entity owner = selfProj.getOwner();
            if (!(owner instanceof ServerPlayer ownerSp && BunkerOguhManager.estaProtegidoEnBunker(ownerSp))) {
                sLvl.sendParticles(ParticleTypes.SMOKE, selfProj.getX(), selfProj.getY(), selfProj.getZ(), 6, 0.12, 0.12, 0.12, 0.02);
                sLvl.playSound(null, selfProj.getX(), selfProj.getY(), selfProj.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.55f, 1.45f);
                selfProj.discard();
                ci.cancel();
                return;
            }
        }
        if (!(selfProj instanceof ThrownEnderpearl)
                && selfProj.level() instanceof ServerLevel sLvl
                && (MomentoOguhServerManager.esPosicionDentroDeSantuario(sLvl, selfProj.getX(), selfProj.getY(), selfProj.getZ(), 0.75)
                    || (hitResult instanceof EntityHitResult hitEnt && hitEnt.getEntity() instanceof ServerPlayer hitSp
                        && MomentoOguhServerManager.estaProtegidoEnSantuario(hitSp)))) {
            Entity owner = selfProj.getOwner();
            if (!(owner instanceof ServerPlayer ownerSp && MomentoOguhServerManager.estaProtegidoEnSantuario(ownerSp))) {
                sLvl.sendParticles(ParticleTypes.WITCH, selfProj.getX(), selfProj.getY(), selfProj.getZ(), 8, 0.15, 0.15, 0.15, 0.02);
                sLvl.playSound(null, selfProj.getX(), selfProj.getY(), selfProj.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.65f, 1.45f);
                selfProj.discard();
                ci.cancel();
                return;
            }
        }

        if (!CursosActivos.isBrujaReflejante()) return;
        if (!(hitResult instanceof EntityHitResult entityHit)) return;

        Projectile self = (Projectile) (Object) this;
        // Flechas/tridentes ya tienen su lógica dedicada; pociones y perlas no son armas de proyectil reflejables aquí
        if (self instanceof AbstractArrow || self instanceof AbstractThrownPotion || self instanceof ThrownEnderpearl) {
            return;
        }
        if (!(self.level() instanceof ServerLevel serverLevel)) return;
        if (self.getOwner() instanceof Enemy) return;

        if (entityHit.getEntity() instanceof LivingEntity defender && defender.isAlive()) {
            boolean tieneEscudo = (defender instanceof Witch) || Ruleta_Hardcore.tieneEscudoReflejante(defender, serverLevel);
            if (!tieneEscudo) return;

            Ruleta_Hardcore.emitirDestelloEscudoMagico(serverLevel, defender, self.position());

            Entity shooter = self.getOwner();
            Vec3 vel = self.getDeltaMovement();
            double speed = Math.max(1.35, vel.length());
            double vx, vy, vz;
            if (shooter instanceof LivingEntity target && target.isAlive()) {
                double dx = target.getX() - self.getX();
                double dy = (target.getEyeY() - 0.15) - self.getY();
                double dz = target.getZ() - self.getZ();
                double dist = Math.max(0.1, Math.sqrt(dx * dx + dy * dy + dz * dz));
                vx = (dx / dist) * speed;
                vy = (dy / dist) * speed + 0.05;
                vz = (dz / dist) * speed;
                self.setPos(self.getX() + (dx / dist) * 0.7, self.getY() + (dy / dist) * 0.4, self.getZ() + (dz / dist) * 0.7);
            } else {
                vx = -vel.x;
                vy = -vel.y + 0.08;
                vz = -vel.z;
                self.setPos(self.getX() + vx * 0.4, self.getY() + vy * 0.4, self.getZ() + vz * 0.4);
            }
            self.setOwner(defender);
            self.setDeltaMovement(vx, vy, vz);
            self.setYRot(self.getYRot() + 180.0f);
            self.setXRot(-self.getXRot());
            serverLevel.getChunkSource().sendToTrackingPlayers(self, new ClientboundSetEntityMotionPacket(self));
            ci.cancel();
        }
    }
}
