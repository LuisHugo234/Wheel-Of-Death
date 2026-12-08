package com.luishugomod01.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class DelfinTorpedoEntity extends Monster {

    public static final int ESTADO_PATRULLA = 0;
    public static final int ESTADO_FIJANDO = 1;
    public static final int ESTADO_LANZADO = 2;

    private static final EntityDataAccessor<Integer> DATA_ESTADO =
            SynchedEntityData.defineId(DelfinTorpedoEntity.class, EntityDataSerializers.INT);

    private int stateTicks = 0;
    private int reacquireCooldown = 20;
    private double patrolAngle = 0.0;
    private Vec3 launchDir = new Vec3(0.0, 0.0, 1.0);
    private boolean detonated = false;

    public DelfinTorpedoEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 10;
        this.patrolAngle = this.random.nextDouble() * Math.PI * 2.0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.38)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.40)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ESTADO, ESTADO_PATRULLA);
    }

    public int getEstado() {
        return this.entityData.get(DATA_ESTADO);
    }

    private void setEstado(int estado) {
        this.entityData.set(DATA_ESTADO, estado);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        if (damageSource.is(DamageTypeTags.IS_DROWNING)) {
            return false;
        }
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        if (this.isInWater()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
        this.setNoGravity(this.isInWater() || this.getEstado() == ESTADO_LANZADO);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);

        if (this.detonated) {
            return;
        }

        int estado = this.getEstado();
        this.stateTicks++;

        if (estado == ESTADO_PATRULLA) {
            if (this.reacquireCooldown > 0) {
                this.reacquireCooldown--;
            }

            this.patrolAngle += 0.045;
            double swimSpeed = this.isInWater() ? 0.24 : 0.10;
            double vx = Math.cos(this.patrolAngle) * swimSpeed;
            double vz = Math.sin(this.patrolAngle) * swimSpeed;
            double vy = this.isInWater() ? Math.sin(this.tickCount * 0.1) * 0.03 : -0.08;

            BlockPos abovePos = this.blockPosition().above();
            if (this.isInWater() && serverLevel.isEmptyBlock(abovePos)) {
                vy = Math.min(vy, -0.04);
            }
            Vec3 newVel = this.getDeltaMovement().scale(0.75).add(vx * 0.25, vy * 0.35, vz * 0.25);
            this.setDeltaMovement(newVel);
            orientToVector(newVel, 0.22F);

            if (this.reacquireCooldown <= 0) {
                ServerPlayer target = buscarObjetivoValido(serverLevel);
                if (target != null) {
                    this.setTarget(target);
                    this.setEstado(ESTADO_FIJANDO);
                    this.stateTicks = 0;
                    serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 1.15F, 1.25F);
                    serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                            SoundEvents.CONDUIT_ACTIVATE, SoundSource.HOSTILE, 0.7F, 1.5F);
                }
            }
            return;
        }

        if (estado == ESTADO_FIJANDO) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.60));
            LivingEntity target = this.getTarget();
            if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                this.setEstado(ESTADO_PATRULLA);
                this.stateTicks = 0;
                this.reacquireCooldown = 30;
                return;
            }

            Vec3 toTarget = new Vec3(
                    target.getX() - this.getX(),
                    target.getY() + target.getBbHeight() * 0.5 - (this.getY() + 0.3),
                    target.getZ() - this.getZ()
            );
            orientToVector(toTarget, 0.65F);

            if (this.stateTicks == 6) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 1.15F, 1.55F);
            } else if (this.stateTicks == 12) {
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 1.15F, 1.90F);
            }

            if (this.stateTicks >= 18) {
                if (toTarget.lengthSqr() > 1.0E-4) {
                    this.launchDir = toTarget.normalize();
                } else {
                    this.launchDir = this.getLookAngle().normalize();
                }
                orientToVector(this.launchDir, 1.0F);
                this.setEstado(ESTADO_LANZADO);
                this.stateTicks = 0;
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.TRIDENT_RIPTIDE_2.value(), SoundSource.HOSTILE, 1.1F, 0.85F);
                Vec3 tailBurst = this.position().add(0.0, 0.3, 0.0).subtract(this.launchDir.scale(0.75));
                serverLevel.sendParticles(ParticleTypes.BUBBLE, tailBurst.x, tailBurst.y, tailBurst.z, 18, 0.2, 0.2, 0.2, 0.08);
            }
            return;
        }

        if (estado == ESTADO_LANZADO) {
            Vec3 step = this.launchDir.scale(1.15);
            this.setDeltaMovement(step);
            orientToVector(this.launchDir, 1.0F);

            Vec3 tailPos = this.position().add(0.0, 0.3, 0.0).subtract(this.launchDir.scale(0.6));
            serverLevel.sendParticles(ParticleTypes.BUBBLE, tailPos.x, tailPos.y, tailPos.z, 4, 0.12, 0.12, 0.12, 0.04);
            serverLevel.sendParticles(ParticleTypes.SMOKE, tailPos.x, tailPos.y, tailPos.z, 2, 0.08, 0.08, 0.08, 0.02);

            Vec3 start = this.position().add(0.0, 0.3, 0.0);
            HitResult blockHit = serverLevel.clip(new ClipContext(
                    start,
                    start.add(step),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    this
            ));
            if (this.horizontalCollision || this.verticalCollision || blockHit.getType() == HitResult.Type.BLOCK) {
                detonar(serverLevel);
                return;
            }

            List<Entity> hits = serverLevel.getEntities(
                    this,
                    this.getBoundingBox().inflate(0.25),
                    e -> e != this && e.isAlive() && esObjetivoDeImpacto(e)
            );
            for (Entity hit : hits) {
                if (hit.entityTags().contains("montura_acuatica_evaluada")
                        && !this.getBoundingBox().intersects(hit.getBoundingBox())) {
                    continue;
                }
                detonar(serverLevel);
                return;
            }

            if (this.stateTicks >= 45) {
                this.setEstado(ESTADO_PATRULLA);
                this.stateTicks = 0;
                this.reacquireCooldown = 60;
                this.setDeltaMovement(this.getDeltaMovement().scale(0.25));
            }
        }
    }

    private void orientToVector(Vec3 dir, float lerp) {
        if (dir.lengthSqr() < 1.0E-5) {
            return;
        }
        double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float targetYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = Mth.clamp((float) (-(Mth.atan2(dir.y, horiz) * (180.0 / Math.PI))), -55.0F, 55.0F);
        float yaw = Mth.rotLerp(lerp, this.getYRot(), targetYaw);
        float pitch = Mth.lerp(lerp, this.getXRot(), targetPitch);
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.yBodyRot = yaw;
        this.yRotO = yaw;
        this.yBodyRotO = yaw;
        this.yHeadRotO = yaw;
        this.setXRot(pitch);
    }

    private ServerPlayer buscarObjetivoValido(ServerLevel level) {
        ServerPlayer best = null;
        double bestDistSq = 20.0 * 20.0;
        for (ServerPlayer sp : level.players()) {
            if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
                continue;
            }
            double distSq = this.distanceToSqr(sp);
            if (distSq > bestDistSq) {
                continue;
            }
            if (!(sp.isInWater() || sp.isPassenger() || estaCercaDelAgua(level, sp.blockPosition(), 4))) {
                continue;
            }
            if (this.hasLineOfSight(sp)) {
                best = sp;
                bestDistSq = distSq;
            }
        }
        return best;
    }

    private static boolean estaCercaDelAgua(ServerLevel level, BlockPos pos, int radius) {
        for (int dx = -radius; dx <= radius; dx += 2) {
            for (int dy = -2; dy <= 1; dy++) {
                for (int dz = -radius; dz <= radius; dz += 2) {
                    if (level.getFluidState(pos.offset(dx, dy, dz)).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean esObjetivoDeImpacto(Entity e) {
        if (e instanceof Player p) {
            return !p.isSpectator();
        }
        return e instanceof AbstractFish || e instanceof Tadpole || e instanceof WaterAnimal;
    }

    private void detonar(ServerLevel level) {
        if (this.detonated) {
            return;
        }
        this.detonated = true;
        boolean submerged = this.isInWater();
        double ex = this.getX();
        double ey = this.getY() + 0.3;
        double ez = this.getZ();

        level.explode(this, ex, ey, ez, 3.0F, Level.ExplosionInteraction.MOB);

        if (submerged) {
            DamageSource expSource = level.damageSources().explosion(this, this);
            List<LivingEntity> nearby = level.getEntitiesOfClass(
                    LivingEntity.class,
                    this.getBoundingBox().inflate(6.0),
                    e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
            );
            for (LivingEntity victim : nearby) {
                double dist = Math.sqrt(victim.distanceToSqr(ex, ey, ez));
                if (dist <= 6.0) {
                    float factor = (float) Math.max(0.0, 1.0 - dist / 6.0);
                    float dmg = 42.0F * factor * factor;
                    if (dmg >= 1.0F) {
                        victim.hurtServer(level, expSource, dmg);
                    }
                }
            }
        }

        this.discard();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);
        if (this.detonated) {
            return;
        }
        this.spawnAtLocation(level, new ItemStack(Items.GUNPOWDER, 1 + this.random.nextInt(2)));
        this.spawnAtLocation(level, new ItemStack(Items.COD, 1 + this.random.nextInt(2)));
        if (this.random.nextFloat() < 0.20F) {
            this.spawnAtLocation(level, new ItemStack(Items.IRON_INGOT, 1));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.DOLPHIN_AMBIENT_WATER;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
