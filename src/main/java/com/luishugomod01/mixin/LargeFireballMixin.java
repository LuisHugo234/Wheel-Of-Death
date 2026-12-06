package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.OndaSueloPayload;
import com.luishugomod01.ruleta.CursosActivos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {

    @Shadow
    private int explosionPower;

    @Inject(
            method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/phys/Vec3;I)V",
            at = @At("TAIL")
    )
    private void ruleta$triplicarPoderExplosivoEnderGhast(
            Level level,
            LivingEntity shooter,
            Vec3 movement,
            int explosionPower,
            CallbackInfo ci
    ) {
        if (shooter instanceof Ghast && shooter.entityTags().contains("ghast_demoniaco")) {
            this.explosionPower = 4;
            ((LargeFireball) (Object) this).addTag("volcanico_ghast");
        } else if (CursosActivos.isEnderGhast() && shooter instanceof Ghast) {
            this.explosionPower = 3;
        }
    }

    @Inject(method = "onHit", at = @At("TAIL"))
    private void ruleta$ondaEmpujeGhastDemoniaco(HitResult result, CallbackInfo ci) {
        LargeFireball self = (LargeFireball) (Object) this;
        if (!self.entityTags().contains("volcanico_ghast") || !(self.level() instanceof ServerLevel sLvl)) {
            return;
        }
        Vec3 pos = result.getLocation();
        sLvl.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.4, pos.z, 24, 1.4, 0.8, 1.4, 0.12);
        sLvl.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.4, pos.z, 28, 1.8, 0.9, 1.8, 0.08);
        sLvl.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.2F, 0.72F);

        OndaSueloPayload wave = new OndaSueloPayload(
                sLvl.dimension().identifier().toString(),
                pos.x, pos.y, pos.z,
                0.7F, 7.5F, 520, 0xFF3B00
        );
        for (ServerPlayer sp : sLvl.players()) {
            if (sp.distanceToSqr(pos) <= 96.0 * 96.0) {
                ServerPlayNetworking.send(sp, wave);
            }
        }

        AABB area = new AABB(pos.x - 7.5, pos.y - 5.5, pos.z - 7.5, pos.x + 7.5, pos.y + 5.5, pos.z + 7.5);
        for (ServerPlayer sp : sLvl.getEntitiesOfClass(ServerPlayer.class, area, p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
            double dx = sp.getX() - pos.x;
            double dz = sp.getZ() - pos.z;
            double dist = Math.max(0.4, Math.sqrt(dx * dx + dz * dz));
            if (dist <= 7.5) {
                double factor = 1.0 - (dist / 7.5);
                double pushH = 1.35 * factor + 0.55;
                sp.stopFallFlying();
                sp.setDeltaMovement(
                        sp.getDeltaMovement().x + (dx / dist) * pushH,
                        Math.max(sp.getDeltaMovement().y, 0.65 * factor + 0.35),
                        sp.getDeltaMovement().z + (dz / dist) * pushH
                );
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
            }
        }
    }
}
