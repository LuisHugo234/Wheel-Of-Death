package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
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
