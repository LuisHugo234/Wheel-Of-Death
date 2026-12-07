package com.luishugomod01.entity;

import com.luishugomod01.network.OndaSueloPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class CarceleroCadenasEntity extends Monster {

    private static final ConcurrentHashMap<UUID, Integer> CHAINED_PLAYERS = new ConcurrentHashMap<>();

    protected static final EntityDataAccessor<Integer> DATA_CHAINED_TARGET_ID =
            SynchedEntityData.defineId(CarceleroCadenasEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> DATA_CHAIN_THROWING =
            SynchedEntityData.defineId(CarceleroCadenasEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DATA_ANVIL_SLAMMING =
            SynchedEntityData.defineId(CarceleroCadenasEntity.class, EntityDataSerializers.BOOLEAN);
    protected static final EntityDataAccessor<Boolean> DATA_MELEE_SWING =
            SynchedEntityData.defineId(CarceleroCadenasEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState throwChainAnimationState = new AnimationState();
    public final AnimationState anvilSlamAnimationState = new AnimationState();
    public final AnimationState meleeAnimationState = new AnimationState();

    private int chainCooldown = 60;
    private int chainWindupTicks = 0;
    private UUID pendingChainTargetUuid = null;
    private int chainActiveTicks = 0;
    private UUID chainedPlayerUuid = null;

    private int slamCooldown = 80;
    private int slamWindupTicks = 0;
    private float lockedSlamYaw = 0.0F;

    private int meleeCooldown = 0;
    private int meleeAnimTicks = 0;

    public CarceleroCadenasEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 110;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 190.0)
                .add(Attributes.MOVEMENT_SPEED, 0.29)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.ARMOR, 16.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.95)
                .add(Attributes.FOLLOW_RANGE, 36.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHAINED_TARGET_ID, -1);
        builder.define(DATA_CHAIN_THROWING, false);
        builder.define(DATA_ANVIL_SLAMMING, false);
        builder.define(DATA_MELEE_SWING, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new CarceleroCombatGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    public int getChainedTargetId() {
        return this.entityData.get(DATA_CHAINED_TARGET_ID);
    }

    public boolean isChainThrowing() {
        return this.entityData.get(DATA_CHAIN_THROWING);
    }

    public boolean isAnvilSlamming() {
        return this.entityData.get(DATA_ANVIL_SLAMMING);
    }

    public boolean isMeleeSwing() {
        return this.entityData.get(DATA_MELEE_SWING);
    }

    public static boolean estaEncadenado(UUID playerUuid) {
        return playerUuid != null && CHAINED_PLAYERS.containsKey(playerUuid);
    }

    public static void limpiarEncadenados() {
        CHAINED_PLAYERS.clear();
    }

    private void liberarCadena() {
        if (this.chainedPlayerUuid != null) {
            CHAINED_PLAYERS.remove(this.chainedPlayerUuid, this.getId());
            this.chainedPlayerUuid = null;
        }
        this.chainActiveTicks = 0;
        this.entityData.set(DATA_CHAINED_TARGET_ID, -1);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.liberarCadena();
        super.remove(reason);
    }

    @Override
    public void die(DamageSource damageSource) {
        this.liberarCadena();
        super.die(damageSource);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        var rng = ThreadLocalRandom.current();
        this.spawnAtLocation(level, new ItemStack(Items.IRON_CHAIN, 4 + rng.nextInt(5)));
        this.spawnAtLocation(level, new ItemStack(Items.IRON_BLOCK, 2 + rng.nextInt(2)));
        float rareRoll = rng.nextFloat();
        if (rareRoll < 0.08F) {
            this.spawnAtLocation(level, new ItemStack(Items.HEAVY_CORE, 1));
        } else if (rareRoll < 0.43F) {
            this.spawnAtLocation(level, new ItemStack(Items.NETHERITE_SCRAP, 1));
        }
        if (rng.nextFloat() < 0.20F) {
            this.spawnAtLocation(level, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.idleAnimationState.startIfStopped(this.tickCount);
            if (this.isChainThrowing()) {
                this.throwChainAnimationState.startIfStopped(this.tickCount);
            } else {
                this.throwChainAnimationState.stop();
            }
            if (this.isAnvilSlamming()) {
                this.anvilSlamAnimationState.startIfStopped(this.tickCount);
            } else {
                this.anvilSlamAnimationState.stop();
            }
            if (this.isMeleeSwing()) {
                this.meleeAnimationState.startIfStopped(this.tickCount);
            } else {
                this.meleeAnimationState.stop();
            }

            float yawRad = this.yBodyRot * ((float) Math.PI / 180.0F);
            double sinY = Mth.sin(yawRad);
            double cosY = Mth.cos(yawRad);
            int smokeInterval = this.isAnvilSlamming() ? 3 : 5;
            if (this.tickCount % smokeInterval == 0) {
                double ventBackX = this.getX() + sinY * 0.55;
                double ventY = this.getY() + 1.95;
                double ventBackZ = this.getZ() - cosY * 0.55;
                this.level().addParticle(ParticleTypes.SMOKE,
                        ventBackX + cosY * 0.28, ventY, ventBackZ + sinY * 0.28,
                        sinY * 0.03, 0.04, -cosY * 0.03);
                this.level().addParticle(ParticleTypes.SMOKE,
                        ventBackX - cosY * 0.28, ventY, ventBackZ - sinY * 0.28,
                        sinY * 0.03, 0.04, -cosY * 0.03);
            }
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (this.chainCooldown > 0) this.chainCooldown--;
        if (this.slamCooldown > 0) this.slamCooldown--;
        if (this.meleeCooldown > 0) this.meleeCooldown--;

        if (this.meleeAnimTicks > 0) {
            this.meleeAnimTicks--;
            if (this.meleeAnimTicks <= 0) {
                this.entityData.set(DATA_MELEE_SWING, false);
            }
        }

        if (this.chainWindupTicks > 0) {
            this.chainWindupTicks--;
            if (this.chainWindupTicks == 0) {
                this.entityData.set(DATA_CHAIN_THROWING, false);
                if (this.pendingChainTargetUuid != null) {
                    Player p = serverLevel.getPlayerByUUID(this.pendingChainTargetUuid);
                    if (p instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator() && !sp.isCreative()
                            && this.distanceTo(sp) <= 16.5 && this.hasLineOfSight(sp)) {
                        this.liberarCadena();
                        this.chainedPlayerUuid = sp.getUUID();
                        this.chainActiveTicks = 100;
                        this.entityData.set(DATA_CHAINED_TARGET_ID, sp.getId());
                        CHAINED_PLAYERS.put(this.chainedPlayerUuid, this.getId());
                        serverLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.85F, 1.35F);
                        serverLevel.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 1.0, sp.getZ(), 14, 0.3, 0.4, 0.3, 0.12);
                    }
                    this.pendingChainTargetUuid = null;
                }
            }
        }

        if (this.chainActiveTicks > 0 && this.chainedPlayerUuid != null) {
            Player p = serverLevel.getPlayerByUUID(this.chainedPlayerUuid);
            if (!(p instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator() || sp.isCreative() || sp.level() != serverLevel) {
                this.liberarCadena();
            } else {
                this.chainActiveTicks--;
                double dist = this.distanceTo(sp);
                if (sp.isFallFlying()) {
                    sp.stopFallFlying();
                }
                if (dist > 5.0) {
                    Vec3 anchor = new Vec3(this.getX(), this.getY() + 1.0, this.getZ());
                    Vec3 dir = anchor.subtract(sp.position());
                    double len = Math.max(0.01, dir.length());
                    Vec3 pullDir = dir.scale(1.0 / len);
                    double excess = dist - 5.0;
                    double pullStrength = Math.min(1.35, 0.45 + excess * 0.25);
                    sp.setDeltaMovement(pullDir.x * pullStrength, Math.max(0.14, pullDir.y * pullStrength + 0.12), pullDir.z * pullStrength);
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                    if (this.tickCount % 6 == 0) {
                        serverLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 0.9F, 1.25F);
                    }
                }
                if (this.chainActiveTicks <= 0) {
                    this.liberarCadena();
                }
            }
        }

        if (this.slamWindupTicks > 0) {
            this.slamWindupTicks--;
            this.setYRot(this.lockedSlamYaw);
            this.setYBodyRot(this.lockedSlamYaw);
            this.setYHeadRot(this.lockedSlamYaw);
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (this.tickCount % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 2.4, this.getZ(), 2, 0.35, 0.2, 0.35, 0.02);
                serverLevel.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 2.2, this.getZ(), 3, 0.3, 0.25, 0.3, 0.02);
            }
            if (this.slamWindupTicks == 0) {
                this.executeAnvilSlam(serverLevel);
                this.entityData.set(DATA_ANVIL_SLAMMING, false);
            }
        }
    }

    public void startChainThrow(ServerPlayer target) {
        this.chainCooldown = 200;
        this.chainWindupTicks = 8;
        this.pendingChainTargetUuid = target.getUUID();
        this.entityData.set(DATA_CHAIN_THROWING, true);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.3F, 0.85F);
        }
    }

    public void startAnvilSlam(LivingEntity target) {
        this.slamCooldown = 140;
        this.slamWindupTicks = 22;
        if (target != null) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            this.lockedSlamYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
        } else {
            this.lockedSlamYaw = this.getYRot();
        }
        this.setYRot(this.lockedSlamYaw);
        this.setYBodyRot(this.lockedSlamYaw);
        this.setYHeadRot(this.lockedSlamYaw);
        this.entityData.set(DATA_ANVIL_SLAMMING, true);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.9F, 0.55F);
        }
    }

    private void executeAnvilSlam(ServerLevel serverLevel) {
        float rad = this.lockedSlamYaw * ((float) Math.PI / 180.0F);
        double impactX = this.getX() - Mth.sin(rad) * 2.1;
        double impactY = this.getY();
        double impactZ = this.getZ() + Mth.cos(rad) * 2.1;

        serverLevel.playSound(null, impactX, impactY, impactZ,
                SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.8F, 0.65F);
        serverLevel.playSound(null, impactX, impactY, impactZ,
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2F, 0.75F);
        serverLevel.sendParticles(ParticleTypes.LAVA, impactX, impactY + 0.3, impactZ, 18, 1.1, 0.3, 1.1, 0.12);
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, impactX, impactY + 0.2, impactZ, 14, 1.2, 0.2, 1.2, 0.04);

        OndaSueloPayload onda = new OndaSueloPayload(
                serverLevel.dimension().identifier().toString(),
                impactX, impactY, impactZ,
                0.4F, 3.0F, 480, 0xFF5500
        );
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.distanceToSqr(impactX, impactY, impactZ) <= 64.0 * 64.0) {
                ServerPlayNetworking.send(sp, onda);
            }
        }

        for (LivingEntity victim : serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(3.5, 2.0, 3.5),
                e -> e != this && e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            double distSq = victim.distanceToSqr(impactX, impactY, impactZ);
            if (distSq <= 2.4 * 2.4) {
                victim.hurtServer(serverLevel, this.damageSources().mobAttack(this), 18.0F);
                if (victim instanceof ServerPlayer sp) {
                    sp.getCooldowns().addCooldown(new ItemStack(Items.SHIELD), 120);
                    sp.stopUsingItem();
                    Vec3 push = victim.position().subtract(impactX, impactY, impactZ).multiply(1.0, 0.0, 1.0);
                    if (push.lengthSqr() < 1.0E-4) {
                        push = new Vec3(-Mth.sin(rad), 0.0, Mth.cos(rad));
                    } else {
                        push = push.normalize();
                    }
                    sp.setDeltaMovement(push.x * 0.95, 0.38, push.z * 0.95);
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                }
            }
        }
    }

    public void triggerMelee(LivingEntity target) {
        this.meleeCooldown = 22;
        this.meleeAnimTicks = 11;
        this.entityData.set(DATA_MELEE_SWING, true);
        if (this.level() instanceof ServerLevel serverLevel && target != null && target.isAlive()) {
            target.hurtServer(serverLevel, this.damageSources().mobAttack(this), 12.0F);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.1F, 0.75F);
        }
    }

    private static class CarceleroCombatGoal extends Goal {
        private final CarceleroCadenasEntity carcelero;

        CarceleroCombatGoal(CarceleroCadenasEntity carcelero) {
            this.carcelero = carcelero;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.carcelero.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.carcelero.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public void tick() {
            LivingEntity target = this.carcelero.getTarget();
            if (target == null) return;

            if (this.carcelero.isAnvilSlamming()) {
                this.carcelero.getNavigation().stop();
                return;
            }

            this.carcelero.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double dist = this.carcelero.distanceTo(target);

            if (this.carcelero.slamCooldown <= 0 && dist <= 5.5 && (this.carcelero.chainedPlayerUuid != null || dist <= 3.6)) {
                this.carcelero.getNavigation().stop();
                this.carcelero.startAnvilSlam(target);
                return;
            }

            if (target instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()
                    && this.carcelero.chainCooldown <= 0 && this.carcelero.chainWindupTicks <= 0
                    && this.carcelero.chainedPlayerUuid == null
                    && dist >= 4.0 && dist <= 16.0 && this.carcelero.hasLineOfSight(sp)) {
                this.carcelero.getNavigation().stop();
                this.carcelero.startChainThrow(sp);
                return;
            }

            if (dist <= 2.6 && this.carcelero.meleeCooldown <= 0 && this.carcelero.chainWindupTicks <= 0) {
                this.carcelero.triggerMelee(target);
            }

            if (dist > 2.0) {
                this.carcelero.getNavigation().moveTo(target, 1.0);
            } else {
                this.carcelero.getNavigation().stop();
            }
        }
    }
}
