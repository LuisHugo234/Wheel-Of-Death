package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WitherSkull.class)
public abstract class WitherSkullMixin {

    @Unique
    private boolean ruleta$esCalaveraDesolacion(WitherSkull self) {
        return CursosActivos.isSenorDeLaDesolacion()
                && (self.getOwner() instanceof WitherBoss || self.entityTags().contains("ruleta_desolacion_skull"));
    }

    @Unique
    private void ruleta$aplicarImpactoDesolacion(WitherSkull self, LivingEntity target) {
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 2));
        Vec3 push = target.position().subtract(self.position()).multiply(1.0, 0.0, 1.0);
        if (push.lengthSqr() < 1.0E-4) {
            Vec3 vel = self.getDeltaMovement().multiply(1.0, 0.0, 1.0);
            if (vel.lengthSqr() < 1.0E-4) {
                push = new Vec3(1.0, 0.0, 0.0);
            } else {
                push = vel.normalize();
            }
        } else {
            push = push.normalize();
        }
        target.setDeltaMovement(push.x * 1.15, 0.42, push.z * 1.15);
        if (target instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    @Inject(method = "onHitEntity", at = @At("TAIL"))
    private void ruleta$onHitEntityDesolacion(EntityHitResult hitResult, CallbackInfo ci) {
        WitherSkull self = (WitherSkull) (Object) this;
        if (!self.level().isClientSide()
                && this.ruleta$esCalaveraDesolacion(self)
                && hitResult.getEntity() instanceof LivingEntity target) {
            this.ruleta$aplicarImpactoDesolacion(self, target);
        }
    }

    @Inject(method = "onHit", at = @At("TAIL"))
    private void ruleta$onHitDesolacion(HitResult hitResult, CallbackInfo ci) {
        WitherSkull self = (WitherSkull) (Object) this;
        if (self.level() instanceof ServerLevel serverLevel
                && self.isDangerous()
                && this.ruleta$esCalaveraDesolacion(self)) {
            for (ServerPlayer sp : serverLevel.players()) {
                if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator()
                        && sp.distanceToSqr(self) <= 3.5 * 3.5) {
                    this.ruleta$aplicarImpactoDesolacion(self, sp);
                }
            }
        }
    }
}
