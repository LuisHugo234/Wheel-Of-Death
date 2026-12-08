package com.luishugomod01.mixin;

import com.luishugomod01.network.OndaSueloPayload;
import com.luishugomod01.ruleta.CursosActivos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(EnderDragon.class)
public abstract class EnderDragonMixin {

    @Unique
    private int ruleta$holdingTicks = 0;

    @Unique
    private EnderDragonPhase<?> ruleta$lastPhase = null;

    @Unique
    private int ruleta$landingWaveCooldown = 0;

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void ruleta$dragonDelAbismoAiStep(CallbackInfo ci) {
        EnderDragon self = (EnderDragon) (Object) this;
        if (!(self.level() instanceof ServerLevel serverLevel)
                || !CursosActivos.isElDragonDelAbismo()
                || !self.isAlive()) {
            return;
        }

        if (!self.entityTags().contains("ruleta_dragon_abismo")) {
            self.addTag("ruleta_dragon_abismo");
            AttributeInstance maxHp = self.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) {
                maxHp.setBaseValue(600.0);
            }
            self.setHealth(Math.min(600.0F, self.getHealth() * 3.0F));
        }

        List<DragonFireball> fireballs = serverLevel.getEntitiesOfClass(
                DragonFireball.class,
                self.getBoundingBox().inflate(24.0),
                fb -> fb.isAlive()
                        && fb.getOwner() == self
                        && !fb.entityTags().contains("ruleta_abismo_extra")
                        && !fb.entityTags().contains("ruleta_abismo_original")
        );
        for (DragonFireball fb : fireballs) {
            fb.addTag("ruleta_abismo_original");
            Vec3 baseDir = fb.getDeltaMovement();
            if (baseDir.lengthSqr() < 1.0E-5) {
                baseDir = self.getHeadLookVector(1.0F);
            }
            Vec3 norm = baseDir.normalize();
            float[] angles = new float[] { -14.0F, 14.0F };
            for (float deg : angles) {
                float rad = deg * ((float) Math.PI / 180.0F);
                double cos = Mth.cos(rad);
                double sin = Mth.sin(rad);
                double rx = norm.x * cos - norm.z * sin;
                double rz = norm.x * sin + norm.z * cos;
                DragonFireball extra = new DragonFireball(serverLevel, self, new Vec3(rx, norm.y, rz));
                extra.setPos(fb.getX(), fb.getY(), fb.getZ());
                extra.addTag("ruleta_abismo_extra");
                serverLevel.addFreshEntity(extra);
            }
        }

        EnderDragonPhase<?> curPhase = self.getPhaseManager().getCurrentPhase().getPhase();
        if (curPhase == EnderDragonPhase.SITTING_FLAMING) {
            List<AreaEffectCloud> clouds = serverLevel.getEntitiesOfClass(
                    AreaEffectCloud.class,
                    self.head.getBoundingBox().inflate(10.0),
                    c -> c.isAlive() && c.getOwner() == self && !c.entityTags().contains("ruleta_abismo_wither_cloud")
            );
            for (AreaEffectCloud cloud : clouds) {
                cloud.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
                cloud.addTag("ruleta_abismo_wither_cloud");
            }
        }

        boolean frenesi = self.getHealth() <= self.getMaxHealth() * 0.5F;
        if (self.tickCount % 3 == 0) {
            serverLevel.sendParticles(
                    new DustParticleOptions(0xB218FF, 1.4F),
                    self.getX(), self.getY() + 2.0, self.getZ(),
                    frenesi ? 12 : 6, 3.2, 1.8, 3.2, 0.02
            );
            serverLevel.sendParticles(
                    ParticleTypes.PORTAL,
                    self.getX(), self.getY() + 2.0, self.getZ(),
                    frenesi ? 16 : 8, 3.0, 1.8, 3.0, 0.08
            );
        }

        if (frenesi && !self.entityTags().contains("ruleta_dragon_abismo_frenesi")) {
            self.addTag("ruleta_dragon_abismo_frenesi");
            serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4.0F, 0.7F);
            serverLevel.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), self.getX(), self.getY() + 2.2, self.getZ(), 45, 3.5, 2.0, 3.5, 0.08);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, self.getX(), self.getY() + 2.2, self.getZ(), 30, 3.0, 2.0, 3.0, 0.06);
        }

        if (self.entityTags().contains("ruleta_dragon_abismo_frenesi")) {
            if (curPhase == EnderDragonPhase.HOLDING_PATTERN) {
                this.ruleta$holdingTicks++;
                if (this.ruleta$holdingTicks >= 115) {
                    ServerPlayer target = this.ruleta$buscarJugadorCercano(serverLevel, self, 96.0);
                    if (target != null) {
                        this.ruleta$holdingTicks = 0;
                        if (ThreadLocalRandom.current().nextFloat() < 0.30F) {
                            self.getPhaseManager().setPhase(EnderDragonPhase.STRAFE_PLAYER);
                            if (self.getPhaseManager().getCurrentPhase() instanceof DragonStrafePlayerPhase strafe) {
                                strafe.setTarget(target);
                            }
                        } else {
                            self.getPhaseManager().setPhase(EnderDragonPhase.CHARGING_PLAYER);
                            if (self.getPhaseManager().getCurrentPhase() instanceof DragonChargePlayerPhase charge) {
                                charge.setTarget(target.position());
                            }
                        }
                    }
                }
            } else {
                this.ruleta$holdingTicks = 0;
            }

            if (this.ruleta$landingWaveCooldown > 0) {
                this.ruleta$landingWaveCooldown--;
            }

            boolean esFaseSentada = curPhase == EnderDragonPhase.SITTING_SCANNING
                    || curPhase == EnderDragonPhase.SITTING_FLAMING
                    || curPhase == EnderDragonPhase.SITTING_ATTACKING;
            if (this.ruleta$landingWaveCooldown <= 0
                    && this.ruleta$lastPhase == EnderDragonPhase.LANDING
                    && esFaseSentada) {
                this.ruleta$landingWaveCooldown = 60;
                this.ruleta$dispararOndaAterrizaje(serverLevel, self);
            }
        }

        this.ruleta$lastPhase = curPhase;
    }

    @Unique
    private ServerPlayer ruleta$buscarJugadorCercano(ServerLevel serverLevel, EnderDragon self, double maxDist) {
        ServerPlayer nearest = null;
        double best = maxDist * maxDist;
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                double d = sp.distanceToSqr(self);
                if (d < best) {
                    best = d;
                    nearest = sp;
                }
            }
        }
        return nearest;
    }

    @Unique
    private void ruleta$dispararOndaAterrizaje(ServerLevel serverLevel, EnderDragon self) {
        OndaSueloPayload onda = new OndaSueloPayload(
                serverLevel.dimension().identifier().toString(),
                self.getX(), self.getY() + 0.3, self.getZ(),
                1.5F, 14.0F, 750, 0xB218FF
        );
        for (ServerPlayer sp : serverLevel.players()) {
            ServerPlayNetworking.send(sp, onda);
        }

        serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.0F, 0.75F);
        serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 2.5F, 0.65F);

        for (int i = 0; i < 36; i++) {
            double ang = (Math.PI * 2.0 * i) / 36.0;
            double px = self.getX() + Math.cos(ang) * 4.5;
            double pz = self.getZ() + Math.sin(ang) * 4.5;
            serverLevel.sendParticles(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), px, self.getY() + 0.6, pz, 2, 0.25, 0.2, 0.25, 0.04);
        }

        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                double distSq = sp.distanceToSqr(self);
                if (distSq <= 12.0 * 12.0) {
                    sp.hurtServer(serverLevel, serverLevel.damageSources().dragonBreath(), 6.0F);
                    double dist = Math.sqrt(distSq);
                    double scale = Math.max(0.95, 1.75 * (1.0 - dist / 14.0));
                    Vec3 push = sp.position().subtract(self.position()).multiply(1.0, 0.0, 1.0);
                    if (push.lengthSqr() < 1.0E-4) {
                        push = new Vec3(1.0, 0.0, 0.0);
                    } else {
                        push = push.normalize();
                    }
                    sp.setDeltaMovement(push.x * scale, 0.62, push.z * scale);
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                }
            }
        }
    }
}
