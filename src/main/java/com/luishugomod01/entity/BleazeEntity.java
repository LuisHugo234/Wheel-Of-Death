package com.luishugomod01.entity;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class BleazeEntity extends Monster {

    private static final EntityDataAccessor<Boolean> DATA_CHARGING =
            SynchedEntityData.defineId(BleazeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CHARGE_TICKS =
            SynchedEntityData.defineId(BleazeEntity.class, EntityDataSerializers.INT);

    private static final DustParticleOptions CYAN_DUST = new DustParticleOptions(0x7FFFFF, 1.0F);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();

    private int orbCooldown = 100;
    private int chargeTicks = 0;
    private int ticksBuscandoVacio = 0;
    private double orbitAngle = 0.0;
    private int orbitDir = 1;

    public BleazeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 25;
        this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0;
        this.orbitDir = this.random.nextBoolean() ? 1 : -1;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 110.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.FLYING_SPEED, 0.32)
                .add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.75)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.ATTACK_DAMAGE, 6.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_CHARGING, false);
        builder.define(DATA_CHARGE_TICKS, 0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 40.0F));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public boolean isCharging() {
        return this.entityData.get(DATA_CHARGING);
    }

    public int getChargeTicks() {
        return this.entityData.get(DATA_CHARGE_TICKS);
    }

    private void setCharging(boolean charging) {
        this.entityData.set(DATA_CHARGING, charging);
    }

    private void setChargeTicks(int ticks) {
        this.entityData.set(DATA_CHARGE_TICKS, ticks);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void checkBelowWorld() {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        if (damageSource.is(DamageTypeTags.IS_FALL)
                || damageSource.is(DamageTypeTags.IS_FIRE)
                || damageSource.is(DamageTypeTags.IS_DROWNING)
                || damageSource.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return false;
        }
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            this.idleAnimationState.startIfStopped(this.tickCount);
            if (this.isCharging()) {
                this.chargeAnimationState.startIfStopped(this.tickCount);
            } else {
                this.chargeAnimationState.stop();
            }
            return;
        }
        if (this.level().dimension().equals(Level.END) && this.getY() < 38.0) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, Math.max(vel.y, 0.24), vel.z);
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            Player nearest = serverLevel.getNearestPlayer(this, 40.0);
            if (nearest != null && !nearest.isCreative() && !nearest.isSpectator()) {
                this.setTarget(nearest);
                target = nearest;
            } else {
                target = null;
            }
        }

        if (target == null) {
            if (this.isCharging()) {
                this.chargeTicks = 0;
                this.setCharging(false);
                this.setChargeTicks(0);
            }
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x * 0.85, Math.sin(this.tickCount * 0.08) * 0.02, vel.z * 0.85);
            return;
        }

        this.getLookControl().setLookAt(target, 30.0F, 30.0F);
        double dxFace = target.getX() - this.getX();
        double dyFace = target.getEyeY() - this.getEyeY();
        double dzFace = target.getZ() - this.getZ();
        double horizDistFace = Math.sqrt(dxFace * dxFace + dzFace * dzFace);
        float targetYaw = (float) (Mth.atan2(dzFace, dxFace) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = Mth.clamp((float) (-(Mth.atan2(dyFace, horizDistFace) * (180.0 / Math.PI))), -35.0F, 35.0F);
        float turnStep = this.isCharging() ? 1.0F : 0.45F;
        float newYaw = Mth.rotLerp(turnStep, this.getYRot(), targetYaw);
        this.setYRot(newYaw);
        this.setYHeadRot(newYaw);
        this.yBodyRot = newYaw;
        this.yRotO = newYaw;
        this.yBodyRotO = newYaw;
        this.yHeadRotO = newYaw;
        this.setXRot(Mth.rotLerp(turnStep, this.getXRot(), targetPitch));

        double distSq = this.distanceToSqr(target);
        double dist = Math.sqrt(distSq);

        boolean overVoid = estaSobreVacio(serverLevel, this.blockPosition());
        if (overVoid) {
            this.ticksBuscandoVacio = 0;
        } else {
            this.ticksBuscandoVacio++;
        }

        this.orbitAngle += 0.028 * this.orbitDir;
        if (this.tickCount % 120 == 0 && this.random.nextFloat() < 0.35F) {
            this.orbitDir = -this.orbitDir;
        }

        double desiredRadius = dist < 13.0 ? 23.0 : 19.0;
        double desiredY = Mth.clamp(target.getY() + 4.5 + Math.sin(this.tickCount * 0.06) * 1.4, 48.0, 105.0);

        Vec3 desiredPos = null;
        for (int attempt = 0; attempt < 6; attempt++) {
            double angle = this.orbitAngle + attempt * (Math.PI / 3.0);
            double cx = target.getX() + Math.cos(angle) * desiredRadius;
            double cz = target.getZ() + Math.sin(angle) * desiredRadius;
            BlockPos candidate = BlockPos.containing(cx, desiredY, cz);
            if (estaSobreVacio(serverLevel, candidate) && serverLevel.isEmptyBlock(candidate)) {
                desiredPos = new Vec3(cx, desiredY, cz);
                break;
            }
        }

        if (desiredPos == null) {
            double cx = target.getX() + Math.cos(this.orbitAngle) * desiredRadius;
            double cz = target.getZ() + Math.sin(this.orbitAngle) * desiredRadius;
            desiredPos = new Vec3(cx, desiredY, cz);
        }

        Vec3 toDesired = desiredPos.subtract(this.position());
        double toLen = toDesired.length();
        Vec3 currentVel = this.getDeltaMovement();
        if (toLen > 0.4) {
            double speed = this.isCharging() ? 0.10 : (dist < 13.0 ? 0.36 : 0.28);
            Vec3 step = toDesired.scale(1.0 / toLen).scale(speed);
            this.setDeltaMovement(currentVel.scale(0.75).add(step.scale(0.25)));
        } else {
            this.setDeltaMovement(currentVel.scale(0.8));
        }

        if (this.level().dimension().equals(Level.END) && this.getY() < 38.0) {
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, Math.max(vel.y, 0.26), vel.z);
        }

        if (this.orbCooldown > 0) {
            this.orbCooldown--;
        }

        if (this.chargeTicks > 0) {
            this.chargeTicks++;
            this.setCharging(true);
            this.setChargeTicks(this.chargeTicks);

            if (this.chargeTicks % 2 == 0) {
                Vec3 look = this.getLookAngle();
                double fx = this.getX() + look.x * 0.8;
                double fy = this.getEyeY() - 0.15 + look.y * 0.8;
                double fz = this.getZ() + look.z * 0.8;
                serverLevel.sendParticles(ParticleTypes.END_ROD, fx, fy, fz, 2, 0.18, 0.18, 0.18, 0.02);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, fx, fy, fz, 2, 0.15, 0.15, 0.15, 0.02);
                serverLevel.sendParticles(CYAN_DUST, fx, fy, fz, 3, 0.2, 0.2, 0.2, 0.01);
            }

            if (this.chargeTicks >= 30) {
                lanzarOrbe(serverLevel, target);
                this.chargeTicks = 0;
                this.setCharging(false);
                this.setChargeTicks(0);
                this.orbCooldown = 360 + this.random.nextInt(121);
            }
            return;
        }

        boolean inEnd = serverLevel.dimension().equals(Level.END);
        boolean canFireByVoid = !inEnd || overVoid || this.entityTags().contains("bleaze_comando") || this.ticksBuscandoVacio > 160;
        if (this.orbCooldown <= 0 && canFireByVoid && dist <= 38.0 && this.hasLineOfSight(target)) {
            this.chargeTicks = 1;
            this.setCharging(true);
            this.setChargeTicks(1);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, SoundSource.HOSTILE, 1.3F, 0.55F);
        }
    }

    private void lanzarOrbe(ServerLevel serverLevel, LivingEntity target) {
        double dxFace = target.getX() - this.getX();
        double dyFace = target.getEyeY() - this.getEyeY();
        double dzFace = target.getZ() - this.getZ();
        double horizDist = Math.sqrt(dxFace * dxFace + dzFace * dzFace);
        float targetYaw = (float) (Mth.atan2(dzFace, dxFace) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = Mth.clamp((float) (-(Mth.atan2(dyFace, horizDist) * (180.0 / Math.PI))), -35.0F, 35.0F);
        this.setYRot(targetYaw);
        this.setYHeadRot(targetYaw);
        this.yBodyRot = targetYaw;
        this.setXRot(targetPitch);

        Vec3 look = this.calculateViewVector(targetPitch, targetYaw);
        double ox = this.getX() + look.x * 0.75;
        double oy = this.getEyeY() + look.y * 0.75;
        double oz = this.getZ() + look.z * 0.75;

        BleazeOrbeEntity orbe = new BleazeOrbeEntity(serverLevel, this, ox, oy, oz);
        orbe.setPos(ox, oy, oz);
        double dx = target.getX() - ox;
        double dy = target.getY() + target.getBbHeight() * 0.5 - oy;
        double dz = target.getZ() - oz;
        orbe.shoot(dx, dy, dz, 0.75F, 0.0F);
        serverLevel.addFreshEntity(orbe);
        serverLevel.playSound(null, ox, oy, oz, SoundEvents.BREEZE_SHOOT, SoundSource.HOSTILE, 1.2F, 0.65F);
    }

    public static boolean estaSobreVacio(ServerLevel level, BlockPos center) {
        int minY = level.getMinY();
        int topY = Math.min(center.getY(), level.getMaxY() - 1);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(center.getX() + dx, topY, center.getZ() + dz);
                for (int y = topY; y >= minY; y--) {
                    pos.setY(y);
                    BlockState state = level.getBlockState(pos);
                    if (!state.isAir() && !state.getCollisionShape(level, pos).isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);

        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(Items.ENDER_PEARL, 2 + this.random.nextInt(3)));
        if (this.random.nextFloat() < 0.35F) {
            drops.add(new ItemStack(Items.SHULKER_SHELL, 1 + this.random.nextInt(2)));
        }
        if (this.random.nextFloat() < 0.25F) {
            drops.add(new ItemStack(Ruleta_Hardcore.CRISTAL_ENERGIA, 1));
        }

        ServerPlayer directKiller = damageSource.getEntity() instanceof ServerPlayer sp
                && sp.distanceToSqr(this) <= 48.0 * 48.0 ? sp : null;
        boolean overVoid = estaSobreVacio(level, this.blockPosition());

        for (ItemStack stack : drops) {
            if (overVoid && directKiller != null) {
                ItemEntity itemEntity = new ItemEntity(level,
                        directKiller.getX(), directKiller.getY() + 0.5, directKiller.getZ(), stack);
                itemEntity.setNoPickUpDelay();
                level.addFreshEntity(itemEntity);
            } else {
                this.spawnAtLocation(level, stack);
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENDERMAN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
