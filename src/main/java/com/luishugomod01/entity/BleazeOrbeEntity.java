package com.luishugomod01.entity;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class BleazeOrbeEntity extends ThrowableItemProjectile {

    private static final DustParticleOptions CYAN_DUST = new DustParticleOptions(0x7FFFFF, 1.0F);

    private double launchX = 0.0;
    private double launchY = 80.0;
    private double launchZ = 0.0;

    public BleazeOrbeEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public BleazeOrbeEntity(Level level, LivingEntity shooter, double launchX, double launchY, double launchZ) {
        super(Ruleta_Hardcore.BLEAZE_ORBE, level);
        this.setOwner(shooter);
        this.setNoGravity(true);
        this.launchX = launchX;
        this.launchY = launchY;
        this.launchZ = launchZ;
    }

    @Override
    protected Item getDefaultItem() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public float getPickRadius() {
        return 0.45F;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        Entity attacker = damageSource.getEntity();
        Entity direct = damageSource.getDirectEntity();
        if (attacker instanceof Player || (direct instanceof Projectile p && p.getOwner() instanceof Player)) {
            destruirEnParticulas(level);
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (this.tickCount > 120) {
            this.discard();
            return;
        }

        List<Projectile> incoming = serverLevel.getEntitiesOfClass(
                Projectile.class,
                this.getBoundingBox().inflate(0.35),
                p -> p != this && p.isAlive() && p.getOwner() instanceof Player
        );
        if (!incoming.isEmpty()) {
            destruirEnParticulas(serverLevel);
            return;
        }

        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 2, 0.08, 0.08, 0.08, 0.01);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), 2, 0.08, 0.08, 0.08, 0.01);
        serverLevel.sendParticles(CYAN_DUST, this.getX(), this.getY(), this.getZ(), 3, 0.1, 0.1, 0.1, 0.01);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Entity hit = result.getEntity();
        if (hit instanceof BleazeEntity || hit == this.getOwner()) {
            return;
        }
        if (hit instanceof Projectile p && p.getOwner() instanceof Player) {
            destruirEnParticulas(serverLevel);
            return;
        }
        if (!(hit instanceof ServerPlayer player)) {
            return;
        }

        if (player.isBlocking() && !Ruleta_Hardcore.tieneEscudoBloqueadoBleaze(player)) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.1, player.getZ(), 22, 0.35, 0.45, 0.35, 0.12);
            serverLevel.sendParticles(CYAN_DUST, player.getX(), player.getY() + 1.1, player.getZ(), 18, 0.35, 0.45, 0.35, 0.05);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.3F, 0.8F);
            Ruleta_Hardcore.activarBloqueoEscudoBleaze(player, 600);
            this.discard();
            return;
        }

        LivingEntity livingOwner = this.getOwner() instanceof LivingEntity le ? le : null;
        DamageSource dmgSource = this.damageSources().mobProjectile(this, livingOwner);
        player.hurtServer(serverLevel, dmgSource, 6.0F);

        double destX = this.launchX;
        double destY = this.launchY;
        double destZ = this.launchZ;
        BleazeEntity bleaze = this.getOwner() instanceof BleazeEntity b && b.isAlive() ? b : null;
        if (bleaze != null) {
            destX = bleaze.getX();
            destY = bleaze.getY();
            destZ = bleaze.getZ();
        }

        double oldX = player.getX();
        double oldY = player.getY();
        double oldZ = player.getZ();

        player.teleportTo(destX, destY, destZ);
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, false, true, true));

        serverLevel.sendParticles(ParticleTypes.END_ROD, oldX, oldY + 1.0, oldZ, 20, 0.35, 0.5, 0.35, 0.1);
        serverLevel.sendParticles(ParticleTypes.END_ROD, destX, destY + 1.0, destZ, 25, 0.4, 0.5, 0.4, 0.12);
        serverLevel.playSound(null, destX, destY, destZ, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2F, 0.85F);

        if (bleaze != null) {
            Vec3 away = bleaze.position().subtract(oldX, oldY, oldZ);
            Vec3 flatAway = new Vec3(away.x, 0.0, away.z);
            if (flatAway.lengthSqr() > 1.0E-4) {
                flatAway = flatAway.normalize();
            } else {
                Vec3 look = bleaze.getLookAngle();
                flatAway = new Vec3(-look.x, 0.0, -look.z).normalize();
            }
            double rx = bleaze.getX() + flatAway.x * 6.0;
            double ry = bleaze.getY() + 2.0;
            double rz = bleaze.getZ() + flatAway.z * 6.0;
            bleaze.teleportTo(rx, ry, rz);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, rx, ry + 1.0, rz, 18, 0.35, 0.5, 0.35, 0.06);
        }

        this.discard();
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.BLOCK && this.level() instanceof ServerLevel serverLevel) {
            destruirEnParticulas(serverLevel);
            return;
        }
        if (result.getType() == HitResult.Type.ENTITY) {
            EntityHitResult ehr = (EntityHitResult) result;
            if (ehr.getEntity() instanceof BleazeEntity || ehr.getEntity() == this.getOwner()) {
                return;
            }
            super.onHit(result);
        }
    }

    private void destruirEnParticulas(ServerLevel serverLevel) {
        serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 18, 0.25, 0.25, 0.25, 0.1);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), 14, 0.25, 0.25, 0.25, 0.06);
        serverLevel.sendParticles(CYAN_DUST, this.getX(), this.getY(), this.getZ(), 16, 0.25, 0.25, 0.25, 0.04);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 1.0F, 1.3F);
        this.discard();
    }
}
