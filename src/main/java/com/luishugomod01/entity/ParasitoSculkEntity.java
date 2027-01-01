package com.luishugomod01.entity;

import com.luishugomod01.network.ParasitoSculkSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ParasitoSculkEntity extends Monster {

    public static final int ESTADO_ACECHANDO = 0;
    public static final int ESTADO_SALTANDO = 1;
    public static final int ESTADO_MONTADO = 2;
    public static final int ESTADO_ATURDIDO = 3;
    public static final int ESTADO_HUYENDO = 4;

    private static final EntityDataAccessor<Integer> DATA_ESTADO =
            SynchedEntityData.defineId(ParasitoSculkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HOST_ID =
            SynchedEntityData.defineId(ParasitoSculkEntity.class, EntityDataSerializers.INT);

    private static final Map<UUID, ParasitoSculkEntity> POSEIDOS = new ConcurrentHashMap<>();

    private UUID hostUuid = null;
    private final int[] sequence = new int[6];
    private int currentIndex = 0;
    private int latchCooldown = 0;
    private int leapTicks = 0;
    private int drainTimer = 0;
    private int steerTimer = 0;
    private int stunTimer = 0;
    private int fleeTimer = 0;
    private float steerX = 0.0F;
    private float steerZ = 1.0F;
    private boolean steerJump = false;
    private float steerYawDelta = 0.0F;

    public ParasitoSculkEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 15;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.FOLLOW_RANGE, 36.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.15)
                .add(Attributes.ATTACK_DAMAGE, 3.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ESTADO, ESTADO_ACECHANDO);
        builder.define(DATA_HOST_ID, -1);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        GroundPathNavigation nav = new GroundPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8));
    }

    public int getEstado() {
        return this.entityData.get(DATA_ESTADO);
    }

    private void setEstado(int estado) {
        this.entityData.set(DATA_ESTADO, estado);
    }

    public int getHostEntityId() {
        return this.entityData.get(DATA_HOST_ID);
    }

    private void setHostEntityId(int hostId) {
        this.entityData.set(DATA_HOST_ID, hostId);
    }

    public static boolean estaPoseido(UUID playerUuid) {
        if (playerUuid == null) {
            return false;
        }
        ParasitoSculkEntity p = POSEIDOS.get(playerUuid);
        if (p == null || !p.isAlive() || p.getEstado() != ESTADO_MONTADO) {
            if (p != null) {
                POSEIDOS.remove(playerUuid, p);
            }
            return false;
        }
        return true;
    }

    public static void procesarTeclaQte(ServerPlayer player, int keyIndex) {
        if (player == null || keyIndex < 0 || keyIndex > 7) {
            return;
        }
        ParasitoSculkEntity parasito = POSEIDOS.get(player.getUUID());
        if (parasito == null || !parasito.isAlive() || parasito.getEstado() != ESTADO_MONTADO) {
            POSEIDOS.remove(player.getUUID());
            enviarDesactivacion(player);
            return;
        }
        if (player.level() instanceof ServerLevel sLvl) {
            parasito.manejarTeclaQte(sLvl, player, keyIndex);
        }
    }

    public static boolean liberarSiEstaPoseido(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        ParasitoSculkEntity parasito = POSEIDOS.remove(player.getUUID());
        boolean estabaMontado = parasito != null && parasito.isAlive() && parasito.getEstado() == ESTADO_MONTADO;
        if (estabaMontado) {
            parasito.desmontarLimpiamente();
            detenerMovimientoResidual(player);
        }
        enviarDesactivacion(player);
        return estabaMontado;
    }

    public static void limpiarEstadoEnMemoria() {
        POSEIDOS.clear();
    }

    private static void detenerMovimientoResidual(ServerPlayer host) {
        if (host != null && !host.hasDisconnected()) {
            host.setDeltaMovement(0.0D, host.getDeltaMovement().y, 0.0D);
            host.needsSync = true;
        }
    }

    private static void enviarDesactivacion(ServerPlayer player) {
        if (player != null && !player.hasDisconnected()) {
            ServerPlayNetworking.send(player, new ParasitoSculkSyncPayload(false, -1, "", 0, false, 0.0F, 0.0F, false, 0.0F));
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);

        if (this.latchCooldown > 0) {
            this.latchCooldown--;
        }

        int estado = this.getEstado();
        if (estado == ESTADO_MONTADO) {
            procesarEstadoMontado(serverLevel);
            return;
        }
        if (estado == ESTADO_ATURDIDO) {
            this.stunTimer--;
            this.getNavigation().stop();
            if (this.stunTimer <= 0) {
                this.setEstado(ESTADO_HUYENDO);
                this.fleeTimer = 200;
            }
            return;
        }
        if (estado == ESTADO_HUYENDO) {
            procesarEstadoHuyendo(serverLevel);
            return;
        }
        if (estado == ESTADO_SALTANDO) {
            procesarEstadoSaltando(serverLevel);
            return;
        }

        procesarEstadoAcechando(serverLevel);
    }

    private void procesarEstadoAcechando(ServerLevel serverLevel) {
        ServerPlayer target = buscarObjetivoValido(serverLevel, 36.0);
        if (target == null) {
            this.setTarget(null);
            return;
        }
        this.setTarget(target);
        this.getNavigation().moveTo(target, 1.0);

        double distSq = this.distanceToSqr(target);
        if (distSq <= 144.0 && this.tickCount % 25 == 0) {
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 0.65F, 0.7F);
        }

        if (this.latchCooldown <= 0 && distSq <= 5.2 * 5.2 && this.hasLineOfSight(target)) {
            this.setEstado(ESTADO_SALTANDO);
            this.leapTicks = 0;
            Vec3 targetEye = target.getEyePosition();
            Vec3 delta = targetEye.subtract(this.position());
            Vec3 horiz = new Vec3(delta.x, 0.0, delta.z);
            double hLen = Math.max(0.01, horiz.length());
            Vec3 vel = horiz.scale(0.68 / hLen).add(0.0, Mth.clamp(delta.y * 0.16 + 0.42, 0.35, 0.65), 0.0);
            this.setDeltaMovement(vel);
            this.getNavigation().stop();
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.6F, 1.55F);
        }
    }

    private void procesarEstadoSaltando(ServerLevel serverLevel) {
        this.leapTicks++;
        ServerPlayer target = buscarObjetivoValido(serverLevel, 16.0);
        if (target != null && this.distanceToSqr(target) <= 1.6 * 1.6) {
            iniciarMontura(serverLevel, target);
            return;
        }
        if (this.leapTicks > 24 || (this.onGround() && this.leapTicks > 4)) {
            this.setEstado(ESTADO_ACECHANDO);
            this.leapTicks = 0;
        }
    }

    private void procesarEstadoMontado(ServerLevel serverLevel) {
        ServerPlayer host = resolverHost(serverLevel);
        if (host == null || !host.isAlive() || host.hasDisconnected() || host.level() != serverLevel) {
            soltarPorInvalidez(host);
            return;
        }
        GameType gm = host.gameMode.getGameModeForPlayer();
        if (gm == GameType.CREATIVE || gm == GameType.SPECTATOR) {
            soltarPorInvalidez(host);
            return;
        }

        this.setNoGravity(true);
        this.noPhysics = true;
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0.0F;
        this.getNavigation().stop();
        posicionarEnRostro(host);

        this.steerTimer--;
        if (this.steerTimer <= 0) {
            elegirNuevoSteer();
            sincronizarCliente(host, false);
        }

        this.drainTimer++;
        if (this.drainTimer >= 20) {
            this.drainTimer = 0;
            host.setInvulnerableTime(0);
            host.hurtServer(serverLevel, serverLevel.damageSources().sonicBoom(this), 2.5F);
            this.heal(2.0F);
            serverLevel.playSound(null, host.getX(), host.getY() + host.getBbHeight(), host.getZ(),
                    SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.HOSTILE, 0.7F, 0.85F);
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, host.getX(), host.getY() + host.getBbHeight() + 0.1, host.getZ(), 5, 0.22, 0.2, 0.22, 0.03);
            serverLevel.sendParticles(ParticleTypes.SCULK_CHARGE_POP, host.getX(), host.getY() + host.getBbHeight(), host.getZ(), 6, 0.25, 0.15, 0.25, 0.02);
        }
    }

    private void procesarEstadoHuyendo(ServerLevel serverLevel) {
        this.fleeTimer--;
        if (this.fleeTimer <= 0) {
            this.setEstado(ESTADO_ACECHANDO);
            return;
        }
        LivingEntity threat = this.hostUuid != null ? resolverHost(serverLevel) : null;
        if (threat == null) {
            threat = serverLevel.getNearestPlayer(this, 24.0);
        }
        if (threat != null) {
            Vec3 away = this.position().subtract(threat.position());
            double len = Math.max(0.01, Math.sqrt(away.x * away.x + away.z * away.z));
            double destX = this.getX() + (away.x / len) * 10.0;
            double destZ = this.getZ() + (away.z / len) * 10.0;
            this.getNavigation().moveTo(destX, this.getY(), destZ, 1.33);
        }
    }

    private ServerPlayer buscarObjetivoValido(ServerLevel serverLevel, double range) {
        ServerPlayer nearest = null;
        double bestDistSq = range * range;
        for (ServerPlayer sp : serverLevel.players()) {
            if (!sp.isAlive() || sp.hasDisconnected()) {
                continue;
            }
            GameType gm = sp.gameMode.getGameModeForPlayer();
            if (gm != GameType.SURVIVAL && gm != GameType.ADVENTURE) {
                continue;
            }
            if (estaPoseido(sp.getUUID()) || FrogzillaEntity.estaDevorado(sp.getUUID())) {
                continue;
            }
            double dSq = sp.distanceToSqr(this);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                nearest = sp;
            }
        }
        return nearest;
    }

    private ServerPlayer resolverHost(ServerLevel serverLevel) {
        if (this.hostUuid == null) {
            return null;
        }
        Entity e = serverLevel.getEntity(this.hostUuid);
        return e instanceof ServerPlayer sp ? sp : null;
    }

    private void iniciarMontura(ServerLevel serverLevel, ServerPlayer target) {
        if (target.containerMenu != target.inventoryMenu) {
            target.closeContainer();
        }
        this.hostUuid = target.getUUID();
        this.setHostEntityId(target.getId());
        this.setEstado(ESTADO_MONTADO);
        POSEIDOS.put(this.hostUuid, this);

        this.currentIndex = 0;
        this.drainTimer = 0;
        int prev = -1;
        for (int i = 0; i < 6; i++) {
            int k = this.random.nextInt(8);
            if (k == prev) {
                k = (k + 1 + this.random.nextInt(7)) % 8;
            }
            this.sequence[i] = k;
            prev = k;
        }
        elegirNuevoSteer();

        this.setNoGravity(true);
        this.noPhysics = true;
        this.getNavigation().stop();
        posicionarEnRostro(target);
        sincronizarCliente(target, false);
        serverLevel.playSound(null, target.getX(), target.getY() + target.getBbHeight(), target.getZ(),
                SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.85F, 1.35F);
    }

    private void posicionarEnRostro(LivingEntity host) {
        if (host == null) {
            return;
        }
        float headYaw = host.getYHeadRot();
        double rad = Math.toRadians(headYaw);
        double fx = -Math.sin(rad);
        double fz = Math.cos(rad);
        double faceCenterY = host.getEyeY() - 0.12D;
        double tx = host.getX() + fx * 0.28D;
        double ty = faceCenterY - 0.25D;
        double tz = host.getZ() + fz * 0.28D;
        this.setPos(tx, ty, tz);
        this.xo = tx;
        this.yo = ty;
        this.zo = tz;
        this.setYRot(headYaw);
        this.setYBodyRot(headYaw);
        this.setYHeadRot(headYaw);
        this.yRotO = headYaw;
        this.yBodyRotO = headYaw;
        this.yHeadRotO = headYaw;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && this.getEstado() == ESTADO_MONTADO && this.getHostEntityId() != -1) {
            Entity e = this.level().getEntity(this.getHostEntityId());
            if (e instanceof LivingEntity livingHost) {
                posicionarEnRostro(livingHost);
            }
        }
    }

    private void elegirNuevoSteer() {
        this.steerTimer = 10 + this.random.nextInt(13);
        int sx = this.random.nextInt(3) - 1;
        int sz = this.random.nextInt(3) - 1;
        if (sx == 0 && sz == 0) {
            sz = this.random.nextBoolean() ? 1 : -1;
        }
        this.steerX = (float) sx;
        this.steerZ = (float) sz;
        this.steerJump = this.random.nextFloat() < 0.25F;
        this.steerYawDelta = (this.random.nextFloat() * 9.0F) - 4.5F;
    }

    private void sincronizarCliente(ServerPlayer host, boolean errorFlash) {
        if (host == null || host.hasDisconnected()) {
            return;
        }
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(this.sequence[i]);
        }
        ServerPlayNetworking.send(host, new ParasitoSculkSyncPayload(
                true,
                this.getId(),
                sb.toString(),
                this.currentIndex,
                errorFlash,
                this.steerX,
                this.steerZ,
                this.steerJump,
                this.steerYawDelta
        ));
    }

    private void manejarTeclaQte(ServerLevel serverLevel, ServerPlayer host, int keyIndex) {
        if (this.currentIndex < 0 || this.currentIndex >= 6) {
            liberarConHuida(serverLevel, host);
            return;
        }
        if (keyIndex == this.sequence[this.currentIndex]) {
            this.currentIndex++;
            serverLevel.playSound(null, host.getX(), host.getY() + host.getBbHeight(), host.getZ(),
                    SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.8F, 0.9F + this.currentIndex * 0.15F);
            if (this.currentIndex >= 6) {
                liberarConHuida(serverLevel, host);
            } else {
                sincronizarCliente(host, false);
            }
        } else {
            this.currentIndex = Math.max(0, this.currentIndex - 1);
            serverLevel.playSound(null, host.getX(), host.getY() + host.getBbHeight(), host.getZ(),
                    SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.9F, 0.6F);
            host.setInvulnerableTime(0);
            host.hurtServer(serverLevel, serverLevel.damageSources().sonicBoom(this), 2.0F);
            sincronizarCliente(host, true);
        }
    }

    private void liberarConHuida(ServerLevel serverLevel, ServerPlayer host) {
        desmontarLimpiamente();
        detenerMovimientoResidual(host);
        enviarDesactivacion(host);
        this.latchCooldown = 300;
        this.stunTimer = 10;
        this.setEstado(ESTADO_ATURDIDO);

        if (host != null) {
            Vec3 away = this.position().subtract(host.position());
            double len = Math.sqrt(away.x * away.x + away.z * away.z);
            double dx = len > 0.01 ? (away.x / len) : -Math.sin(Math.toRadians(host.getYRot()));
            double dz = len > 0.01 ? (away.z / len) : Math.cos(Math.toRadians(host.getYRot()));
            this.setDeltaMovement(dx * 0.95, 0.38, dz * 0.95);
            serverLevel.playSound(null, host.getX(), host.getY() + host.getBbHeight(), host.getZ(),
                    SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.9F, 1.0F);
            serverLevel.playSound(null, host.getX(), host.getY() + host.getBbHeight(), host.getZ(),
                    SoundEvents.SCULK_CATALYST_BLOOM, SoundSource.HOSTILE, 0.9F, 1.1F);
            serverLevel.sendParticles(ParticleTypes.SCULK_SOUL, host.getX(), host.getY() + host.getBbHeight(), host.getZ(), 14, 0.4, 0.3, 0.4, 0.05);
        }
    }

    private void soltarPorInvalidez(ServerPlayer host) {
        desmontarLimpiamente();
        detenerMovimientoResidual(host);
        enviarDesactivacion(host);
        this.latchCooldown = 100;
        this.setEstado(ESTADO_ACECHANDO);
    }

    private void desmontarLimpiamente() {
        if (this.hostUuid != null) {
            POSEIDOS.remove(this.hostUuid, this);
        }
        this.hostUuid = null;
        this.setHostEntityId(-1);
        this.setNoGravity(false);
        this.noPhysics = false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        if (this.getEstado() == ESTADO_MONTADO && this.hostUuid != null && damageSource.getEntity() != null) {
            boolean hurt = super.hurtServer(level, damageSource, amount);
            if (hurt) {
                ServerPlayer host = resolverHost(level);
                if (!this.isAlive()) {
                    desmontarLimpiamente();
                    detenerMovimientoResidual(host);
                    enviarDesactivacion(host);
                } else {
                    this.currentIndex++;
                    if (this.currentIndex >= 6) {
                        liberarConHuida(level, host);
                    } else {
                        sincronizarCliente(host, false);
                    }
                }
            }
            return hurt;
        }
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (this.level() instanceof ServerLevel sLvl && this.hostUuid != null) {
            ServerPlayer host = resolverHost(sLvl);
            desmontarLimpiamente();
            detenerMovimientoResidual(host);
            enviarDesactivacion(host);
        } else {
            desmontarLimpiamente();
        }
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (this.level() instanceof ServerLevel sLvl && this.hostUuid != null) {
            ServerPlayer host = resolverHost(sLvl);
            desmontarLimpiamente();
            detenerMovimientoResidual(host);
            enviarDesactivacion(host);
        } else {
            desmontarLimpiamente();
        }
        super.remove(reason);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);
        int count = 1 + this.random.nextInt(2);
        this.spawnAtLocation(level, new ItemStack(this.random.nextBoolean() ? Items.SCULK : Items.SCULK_VEIN, count));
        if (this.random.nextFloat() < 0.15F) {
            this.spawnAtLocation(level, new ItemStack(Items.ECHO_SHARD, 1));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SCULK_CLICKING;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SCULK_BLOCK_BREAK;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SCULK_SHRIEKER_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.SCULK_BLOCK_STEP, 0.25F, 1.3F);
    }
}
