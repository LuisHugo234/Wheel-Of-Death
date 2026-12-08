package com.luishugomod01.entity;

import com.luishugomod01.network.OndaSueloPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class ZoglinDemoledorEntity extends Monster {

    public static final int ESTADO_NORMAL = 0;
    public static final int ESTADO_PREPARANDO_CARGA = 1;
    public static final int ESTADO_CARGANDO = 2;

    protected static final EntityDataAccessor<Integer> DATA_ESTADO =
            SynchedEntityData.defineId(ZoglinDemoledorEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_ATTACK_ANIM_TICKS =
            SynchedEntityData.defineId(ZoglinDemoledorEntity.class, EntityDataSerializers.INT);

    private int prepTicks = 0;
    private int chargeTicks = 0;
    private int chargeCooldown = 60;
    private int meleeCooldown = 0;
    private double chargeDirX = 0.0;
    private double chargeDirZ = 1.0;
    private final java.util.Set<Integer> chargeHitIds = new java.util.HashSet<>();

    public ZoglinDemoledorEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 45;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 115.0)
                .add(Attributes.ARMOR, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.90)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.15);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ESTADO, ESTADO_NORMAL);
        builder.define(DATA_ATTACK_ANIM_TICKS, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new ZoglinDemoledorCombatGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    public int getEstado() {
        return this.entityData.get(DATA_ESTADO);
    }

    public int getAttackAnimTicks() {
        return this.entityData.get(DATA_ATTACK_ANIM_TICKS);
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
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ZOGLIN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ZOGLIN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOGLIN_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ZOGLIN_STEP, 0.35F, 0.78F);
    }

    @Override
    public float getVoicePitch() {
        return 0.75F + this.random.nextFloat() * 0.10F;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        this.spawnAtLocation(level, new ItemStack(Items.ROTTEN_FLESH, 3 + this.random.nextInt(4)));
        this.spawnAtLocation(level, new ItemStack(Items.BONE, 2 + this.random.nextInt(3)));
        if (this.random.nextFloat() < 0.15F) {
            this.spawnAtLocation(level, new ItemStack(Items.IRON_BLOCK, 1));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int attackAnim = this.entityData.get(DATA_ATTACK_ANIM_TICKS);
        if (attackAnim > 0) {
            this.entityData.set(DATA_ATTACK_ANIM_TICKS, attackAnim - 1);
        }

        if (this.chargeCooldown > 0) {
            this.chargeCooldown--;
        }
        if (this.meleeCooldown > 0) {
            this.meleeCooldown--;
        }

        int estado = this.getEstado();
        if (estado == ESTADO_PREPARANDO_CARGA) {
            this.tickPreparandoCarga(serverLevel);
        } else if (estado == ESTADO_CARGANDO) {
            this.tickCargando(serverLevel);
        }
    }

    private void tickPreparandoCarga(ServerLevel serverLevel) {
        this.getNavigation().stop();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            this.lookAt(target, 30.0F, 30.0F);
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            float yaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            this.setYRot(yaw);
            this.setYBodyRot(yaw);
            this.setYHeadRot(yaw);
        }

        if (this.prepTicks % 2 == 0) {
            float rad = this.getYRot() * ((float) Math.PI / 180.0F);
            double snoutX = this.getX() - Mth.sin(rad) * 1.15;
            double snoutZ = this.getZ() + Mth.cos(rad) * 1.15;
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, snoutX, this.getY() + 1.05, snoutZ, 2, 0.22, 0.12, 0.22, 0.015);
            BlockPos belowPos = this.blockPosition().below();
            BlockState belowState = serverLevel.getBlockState(belowPos);
            if (!belowState.isAir()) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, belowState), this.getX(), this.getY() + 0.1, this.getZ(), 4, 0.45, 0.05, 0.45, 0.08);
            }
        }

        this.prepTicks--;
        if (this.prepTicks <= 0) {
            if (target != null && target.isAlive()) {
                double dx = target.getX() - this.getX();
                double dz = target.getZ() - this.getZ();
                double len = Math.hypot(dx, dz);
                if (len > 1.0E-4) {
                    this.chargeDirX = dx / len;
                    this.chargeDirZ = dz / len;
                } else {
                    float rad = this.getYRot() * ((float) Math.PI / 180.0F);
                    this.chargeDirX = -Mth.sin(rad);
                    this.chargeDirZ = Mth.cos(rad);
                }
            } else {
                float rad = this.getYRot() * ((float) Math.PI / 180.0F);
                this.chargeDirX = -Mth.sin(rad);
                this.chargeDirZ = Mth.cos(rad);
            }
            this.chargeTicks = 32;
            this.chargeHitIds.clear();
            this.entityData.set(DATA_ESTADO, ESTADO_CARGANDO);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ZOGLIN_ANGRY, SoundSource.HOSTILE, 1.3F, 0.72F);
        }
    }

    private void tickCargando(ServerLevel serverLevel) {
        this.getNavigation().stop();

        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive()) {
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            double len = Math.hypot(dx, dz);
            if (len > 1.0E-4) {
                double tx = dx / len;
                double tz = dz / len;
                double bx = this.chargeDirX * 0.95 + tx * 0.05;
                double bz = this.chargeDirZ * 0.95 + tz * 0.05;
                double bLen = Math.hypot(bx, bz);
                if (bLen > 1.0E-4) {
                    this.chargeDirX = bx / bLen;
                    this.chargeDirZ = bz / bLen;
                }
            }
        }

        float chargeYaw = (float) (Mth.atan2(this.chargeDirZ, this.chargeDirX) * (180.0 / Math.PI)) - 90.0F;
        this.setYRot(chargeYaw);
        this.setYBodyRot(chargeYaw);
        this.setYHeadRot(chargeYaw);

        this.setDeltaMovement(this.chargeDirX * 0.56, this.getDeltaMovement().y, this.chargeDirZ * 0.56);

        if (this.tickCount % 2 == 0) {
            BlockPos belowPos = this.blockPosition().below();
            BlockState belowState = serverLevel.getBlockState(belowPos);
            if (!belowState.isAir()) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, belowState), this.getX(), this.getY() + 0.15, this.getZ(), 5, 0.4, 0.08, 0.4, 0.1);
            }
        }

        boolean hitHardWall = this.handleChargeBlockBreaking(serverLevel);
        if (hitHardWall || (this.horizontalCollision && this.hasRealWallAhead(serverLevel))) {
            this.endChargeOnWallImpact(serverLevel);
            return;
        }

        if (this.checkChargeEntityImpact(serverLevel)) {
            return;
        }

        this.chargeTicks--;
        if (this.chargeTicks <= 0) {
            this.chargeHitIds.clear();
            this.entityData.set(DATA_ESTADO, ESTADO_NORMAL);
        }
    }

    private boolean handleChargeBlockBreaking(ServerLevel serverLevel) {
        AABB frontBox = this.getBoundingBox().move(this.chargeDirX * 0.9, 0.0, this.chargeDirZ * 0.9).inflate(0.25, 0.0, 0.25);
        int minX = Mth.floor(frontBox.minX);
        int minY = Mth.floor(frontBox.minY);
        int minZ = Mth.floor(frontBox.minZ);
        int maxX = Mth.floor(frontBox.maxX);
        int maxY = Mth.floor(frontBox.maxY);
        int maxZ = Mth.floor(frontBox.maxZ);

        boolean blocked = false;
        int feetY = this.blockPosition().getY();

        for (BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.isAir() || state.liquid()) {
                continue;
            }
            if (this.isFragileChargeBlock(serverLevel, pos, state)) {
                serverLevel.destroyBlock(pos.immutable(), true, this);
                continue;
            }
            if (pos.getY() >= feetY + 1 && !state.getCollisionShape(serverLevel, pos).isEmpty()) {
                blocked = true;
            }
        }
        return blocked;
    }

    private boolean hasRealWallAhead(ServerLevel serverLevel) {
        AABB wallBox = this.getBoundingBox().move(this.chargeDirX * 0.75, 0.0, this.chargeDirZ * 0.75).inflate(0.20, 0.0, 0.20);
        int minX = Mth.floor(wallBox.minX);
        int minZ = Mth.floor(wallBox.minZ);
        int maxX = Mth.floor(wallBox.maxX);
        int maxZ = Mth.floor(wallBox.maxZ);
        int wallMinY = this.blockPosition().getY() + 1;
        int wallMaxY = Mth.floor(wallBox.maxY);

        for (BlockPos pos : BlockPos.betweenClosed(minX, wallMinY, minZ, maxX, wallMaxY, maxZ)) {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.isAir() || state.liquid() || this.isFragileChargeBlock(serverLevel, pos, state)) {
                continue;
            }
            if (!state.getCollisionShape(serverLevel, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean isFragileChargeBlock(ServerLevel serverLevel, BlockPos pos, BlockState state) {
        if (serverLevel.getBlockEntity(pos) != null) {
            return false;
        }
        if (state.getDestroySpeed(serverLevel, pos) < 0.0F) {
            return false;
        }
        if (state.is(BlockTags.LEAVES)
                || state.is(BlockTags.FENCES)
                || state.is(BlockTags.FENCE_GATES)
                || state.is(BlockTags.WOODEN_DOORS)
                || state.is(BlockTags.FLOWERS)
                || state.is(BlockTags.REPLACEABLE)
                || state.is(BlockTags.CROPS)
                || state.is(BlockTags.SAPLINGS)) {
            return true;
        }
        Block block = state.getBlock();
        return block == Blocks.GLASS
                || block == Blocks.TINTED_GLASS
                || block == Blocks.GLASS_PANE
                || block == Blocks.SWEET_BERRY_BUSH
                || block == Blocks.TORCH
                || block == Blocks.WALL_TORCH
                || block == Blocks.SOUL_TORCH
                || block == Blocks.SOUL_WALL_TORCH
                || block == Blocks.REDSTONE_TORCH
                || block == Blocks.REDSTONE_WALL_TORCH
                || block == Blocks.BAMBOO
                || block == Blocks.SUGAR_CANE
                || block instanceof StainedGlassBlock
                || block instanceof StainedGlassPaneBlock
                || block instanceof BushBlock;
    }

    private void endChargeOnWallImpact(ServerLevel serverLevel) {
        this.entityData.set(DATA_ESTADO, ESTADO_NORMAL);
        this.chargeTicks = 0;
        this.chargeHitIds.clear();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);

        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.RAVAGER_STUNNED, SoundSource.HOSTILE, 1.3F, 0.72F);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.9F, 0.60F);

        double fx = this.getX() + this.chargeDirX * 1.1;
        double fz = this.getZ() + this.chargeDirZ * 1.1;
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, fx, this.getY() + 0.9, fz, 3, 0.4, 0.3, 0.4, 0.05);
        BlockPos belowPos = this.blockPosition().below();
        BlockState belowState = serverLevel.getBlockState(belowPos);
        if (!belowState.isAir()) {
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, belowState), fx, this.getY() + 0.4, fz, 16, 0.6, 0.3, 0.6, 0.15);
        }

        this.enviarOndaSuelo(serverLevel, this.getX(), this.getY() + 0.08, this.getZ(), 0.5F, 3.8F, 420);
    }

    private boolean checkChargeEntityImpact(ServerLevel serverLevel) {
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                this.getBoundingBox().inflate(0.55, 0.25, 0.55),
                e -> e != this && e.isAlive()
                        && !this.chargeHitIds.contains(e.getId())
                        && !(e instanceof Player p && (p.isCreative() || p.isSpectator())));

        if (victims.isEmpty()) {
            return false;
        }

        LivingEntity currentTarget = this.getTarget();
        LivingEntity primaryVictim = null;
        for (LivingEntity victim : victims) {
            this.chargeHitIds.add(victim.getId());
            victim.hurtServer(serverLevel, this.damageSources().mobAttack(this), 16.0F);
            this.lanzarPorCornada(victim, this.chargeDirX * 0.65, 1.28, this.chargeDirZ * 0.65);
            if (victim instanceof Player || victim == currentTarget) {
                primaryVictim = victim;
            }
        }

        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ZOGLIN_ATTACK, SoundSource.HOSTILE, 1.5F, 0.72F);

        if (primaryVictim == null) {
            return false;
        }

        this.entityData.set(DATA_ATTACK_ANIM_TICKS, 12);
        this.entityData.set(DATA_ESTADO, ESTADO_NORMAL);
        this.chargeTicks = 0;
        this.chargeHitIds.clear();
        this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);

        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.0F, 0.75F);

        this.enviarOndaSuelo(serverLevel, primaryVictim.getX(), primaryVictim.getY() + 0.08, primaryVictim.getZ(), 0.6F, 4.5F, 480);
        return true;
    }

    private void enviarOndaSuelo(ServerLevel serverLevel, double x, double y, double z, float startRadius, float maxRadius, int durationMs) {
        OndaSueloPayload onda = new OndaSueloPayload(
                serverLevel.dimension().identifier().toString(),
                x, y, z,
                startRadius, maxRadius, durationMs, 0x9B30FF
        );
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.distanceToSqr(x, y, z) <= 64.0 * 64.0) {
                ServerPlayNetworking.send(sp, onda);
            }
        }
    }

    private void lanzarPorCornada(LivingEntity victim, double vx, double vy, double vz) {
        victim.setDeltaMovement(vx, vy, vz);
        if (victim instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    public void startChargePrep(LivingEntity target) {
        this.prepTicks = 16;
        this.chargeCooldown = 140 + this.random.nextInt(41);
        this.entityData.set(DATA_ESTADO, ESTADO_PREPARANDO_CARGA);
        this.getNavigation().stop();
        if (target != null) {
            this.lookAt(target, 45.0F, 45.0F);
        }
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ZOGLIN_ANGRY, SoundSource.HOSTILE, 1.4F, 0.65F);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 0.7F, 0.75F);
        }
    }

    public void performMeleeGore(ServerLevel serverLevel, LivingEntity target) {
        this.meleeCooldown = 22;
        this.entityData.set(DATA_ATTACK_ANIM_TICKS, 10);
        target.hurtServer(serverLevel, this.damageSources().mobAttack(this), 12.0F);

        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double len = Math.max(0.01, Math.hypot(dx, dz));
        this.lanzarPorCornada(target, (dx / len) * 0.65, 1.18, (dz / len) * 0.65);

        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.ZOGLIN_ATTACK, SoundSource.HOSTILE, 1.3F, 0.75F);
    }

    static class ZoglinDemoledorCombatGoal extends Goal {
        private final ZoglinDemoledorEntity zoglin;
        private int repathTicks = 0;

        ZoglinDemoledorCombatGoal(ZoglinDemoledorEntity zoglin) {
            this.zoglin = zoglin;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = this.zoglin.getTarget();
            return target != null && target.isAlive()
                    && !(target instanceof Player p && (p.isCreative() || p.isSpectator()));
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity target = this.zoglin.getTarget();
            if (target == null || !target.isAlive()) {
                return false;
            }
            if (target instanceof Player p && (p.isCreative() || p.isSpectator())) {
                return false;
            }
            return this.zoglin.distanceToSqr(target) <= 40.0 * 40.0;
        }

        @Override
        public void start() {
            this.repathTicks = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.zoglin.getTarget();
            if (target == null || !(this.zoglin.level() instanceof ServerLevel serverLevel)) {
                return;
            }

            if (this.zoglin.getEstado() != ESTADO_NORMAL) {
                return;
            }

            this.zoglin.getLookControl().setLookAt(target, 30.0F, 30.0F);
            double distSq = this.zoglin.distanceToSqr(target);

            if (this.zoglin.chargeCooldown <= 0
                    && distSq >= 6.0 * 6.0
                    && distSq <= 18.0 * 18.0
                    && this.zoglin.hasLineOfSight(target)) {
                this.zoglin.startChargePrep(target);
                return;
            }

            if (distSq <= 2.8 * 2.8 && this.zoglin.hasLineOfSight(target)) {
                if (this.zoglin.meleeCooldown <= 0) {
                    this.zoglin.performMeleeGore(serverLevel, target);
                }
            }

            if (this.repathTicks <= 0) {
                this.repathTicks = 6;
                this.zoglin.getNavigation().moveTo(target, 1.15);
            } else {
                this.repathTicks--;
            }
        }
    }
}
