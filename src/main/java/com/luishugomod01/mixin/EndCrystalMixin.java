package com.luishugomod01.mixin;

import com.luishugomod01.ruleta.CursosActivos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(EndCrystal.class)
public abstract class EndCrystalMixin {

    @Unique
    private boolean ruleta$abismoDisparado = false;

    @Inject(method = "onDestroyedBy", at = @At("HEAD"))
    private void ruleta$onCrystalDestroyedAbismo(ServerLevel serverLevel, DamageSource damageSource, CallbackInfo ci) {
        if (this.ruleta$abismoDisparado
                || !CursosActivos.isElDragonDelAbismo()
                || !serverLevel.dimension().equals(Level.END)) {
            return;
        }
        this.ruleta$abismoDisparado = true;
        EndCrystal self = (EndCrystal) (Object) this;

        BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", "lightning_bolt"))
                .ifPresent(type -> {
                    if (type.create(serverLevel, EntitySpawnReason.TRIGGERED) instanceof LightningBolt bolt) {
                        bolt.snapTo(self.getX(), self.getY(), self.getZ(), 0.0F, 0.0F);
                        bolt.setVisualOnly(false);
                        serverLevel.addFreshEntity(bolt);
                    }
                });

        serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                SoundEvents.ENDERMAN_SCREAM, SoundSource.HOSTILE, 1.1F, 0.8F);
        serverLevel.sendParticles(ParticleTypes.PORTAL, self.getX(), self.getY() + 1.0, self.getZ(), 32, 0.8, 0.8, 0.8, 0.12);

        ServerPlayer attacker = null;
        if (damageSource.getEntity() instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
            attacker = sp;
        } else {
            double best = 64.0 * 64.0;
            for (ServerPlayer sp : serverLevel.players()) {
                if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                    double d = sp.distanceToSqr(self);
                    if (d < best) {
                        best = d;
                        attacker = sp;
                    }
                }
            }
        }

        this.ruleta$invocarPhantomElite(serverLevel, self.getX(), self.getY() + 3.0, self.getZ(), attacker);

        if (attacker != null
                && attacker.distanceToSqr(self) > 12.0 * 12.0
                && ThreadLocalRandom.current().nextBoolean()) {
            this.ruleta$invocarPhantomElite(serverLevel, self.getX() + 1.5, self.getY() + 3.5, self.getZ() - 1.5, attacker);
        } else {
            this.ruleta$invocarEndermiteElite(serverLevel, self.getX(), self.getY() + 1.2, self.getZ(), attacker);
        }
    }

    @Unique
    private void ruleta$invocarPhantomElite(ServerLevel serverLevel, double x, double y, double z, ServerPlayer target) {
        EntityType<?> phantomType = BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", "phantom"))
                .orElse(null);
        if (phantomType != null && phantomType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED) instanceof Phantom phantom) {
            phantom.snapTo(x, y, z, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
            AttributeInstance maxHp = phantom.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) {
                maxHp.setBaseValue(36.0);
            }
            phantom.setHealth(36.0F);
            AttributeInstance atk = phantom.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) {
                atk.setBaseValue(8.0);
            }
            phantom.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 6000, 0));
            phantom.addEffect(new MobEffectInstance(MobEffects.SPEED, 6000, 0));
            if (target != null) {
                phantom.setTarget(target);
            }
            serverLevel.addFreshEntity(phantom);
        }
    }

    @Unique
    private void ruleta$invocarEndermiteElite(ServerLevel serverLevel, double x, double y, double z, ServerPlayer target) {
        EntityType<?> miteType = BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", "endermite"))
                .orElse(null);
        if (miteType != null && miteType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED) instanceof Endermite mite) {
            mite.snapTo(x, y, z, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
            AttributeInstance maxHp = mite.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) {
                maxHp.setBaseValue(30.0);
            }
            mite.setHealth(30.0F);
            AttributeInstance atk = mite.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) {
                atk.setBaseValue(7.0);
            }
            mite.addEffect(new MobEffectInstance(MobEffects.SPEED, 6000, 1));
            mite.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 6000, 0));
            mite.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0));
            if (target != null) {
                mite.setTarget(target);
                Vec3 dir = target.position().subtract(x, y, z).multiply(1.0, 0.0, 1.0);
                if (dir.lengthSqr() > 1.0E-4) {
                    Vec3 norm = dir.normalize();
                    mite.setDeltaMovement(norm.x * 0.55, 0.35, norm.z * 0.55);
                }
            }
            serverLevel.addFreshEntity(mite);
        }
    }
}
