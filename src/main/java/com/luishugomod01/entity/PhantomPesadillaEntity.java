package com.luishugomod01.entity;

import com.luishugomod01.Ruleta_Hardcore;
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
import net.minecraft.util.Mth;
import net.minecraft.util.Prediction;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PhantomPesadillaEntity extends Monster {

    public static final int TIPO_OSCURO = 1;
    public static final int TIPO_EXPLOSIVO = 2;
    public static final int TIPO_SOMNIFERO = 3;

    private static final EntityDataAccessor<Integer> DATA_TIPO =
            SynchedEntityData.defineId(PhantomPesadillaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_PICADA =
            SynchedEntityData.defineId(PhantomPesadillaEntity.class, EntityDataSerializers.BOOLEAN);

    private UUID ownerUuid;
    private int abilityCooldown = 0;
    private int orbitTimer = 50;
    private int swoopTicks = 0;
    private double orbitAngle;
    private int orbitDir;

    public PhantomPesadillaEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.moveControl = new FlyingMoveControl(this, 20, true);
        this.xpReward = 12;
        this.orbitAngle = this.random.nextDouble() * Math.PI * 2.0;
        this.orbitDir = this.random.nextBoolean() ? 1 : -1;
        this.orbitTimer = 40 + this.random.nextInt(40);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 45.0)
                .add(Attributes.ARMOR, 4.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0)
                .add(Attributes.FLYING_SPEED, 0.42)
                .add(Attributes.MOVEMENT_SPEED, 0.42)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2)
                .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TIPO, TIPO_OSCURO);
        builder.define(DATA_PICADA, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        return nav;
    }

    public int getTipoPesadilla() {
        return Mth.clamp(this.entityData.get(DATA_TIPO), TIPO_OSCURO, TIPO_SOMNIFERO);
    }

    public void setTipoPesadilla(int tipo) {
        int clamped = Mth.clamp(tipo, TIPO_OSCURO, TIPO_SOMNIFERO);
        this.entityData.set(DATA_TIPO, clamped);
        aplicarAtributosPorTipo(clamped, true);
    }

    public boolean isPicada() {
        return this.entityData.get(DATA_PICADA);
    }

    public void setPicada(boolean picada) {
        this.entityData.set(DATA_PICADA, picada);
    }

    public UUID getOwnerUuid() {
        return this.ownerUuid;
    }

    public void setOwnerUuid(UUID ownerUuid) {
        this.ownerUuid = ownerUuid;
    }

    private void aplicarAtributosPorTipo(int tipo, boolean restaurarVida) {
        double maxHp;
        double armor;
        double attack;
        if (tipo == TIPO_EXPLOSIVO) {
            maxHp = 50.0;
            armor = 6.0;
            attack = 7.0;
        } else if (tipo == TIPO_SOMNIFERO) {
            maxHp = 40.0;
            armor = 4.0;
            attack = 6.0;
        } else {
            maxHp = 45.0;
            armor = 4.0;
            attack = 8.0;
        }
        AttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(maxHp);
        }
        AttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(armor);
        }
        AttributeInstance atkAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atkAttr != null) {
            atkAttr.setBaseValue(attack);
        }
        if (restaurarVida) {
            this.setHealth((float) maxHp);
        } else if (this.getHealth() > (float) maxHp) {
            this.setHealth((float) maxHp);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("TipoPesadilla", this.getTipoPesadilla());
        if (this.ownerUuid != null) {
            output.putString("OwnerUuid", this.ownerUuid.toString());
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int tipo = Mth.clamp(input.getIntOr("TipoPesadilla", TIPO_OSCURO), TIPO_OSCURO, TIPO_SOMNIFERO);
        this.entityData.set(DATA_TIPO, tipo);
        aplicarAtributosPorTipo(tipo, false);
        input.getString("OwnerUuid").ifPresent(str -> {
            try {
                this.ownerUuid = UUID.fromString(str);
            } catch (IllegalArgumentException ignored) {
            }
        });
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount) {
        if (damageSource.is(DamageTypeTags.IS_FALL)) {
            return false;
        }
        return super.hurtServer(level, damageSource, amount);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);

        if (this.abilityCooldown > 0) {
            this.abilityCooldown--;
        }

        LivingEntity target = resolverObjetivo(serverLevel);
        if (target == null) {
            if (this.isPicada()) {
                this.setPicada(false);
                this.swoopTicks = 0;
            }
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x * 0.85, Math.sin(this.tickCount * 0.09) * 0.03, vel.z * 0.85);
            return;
        }

        if (this.isPicada()) {
            this.swoopTicks++;
            Vec3 targetCenter = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
            Vec3 dir = targetCenter.subtract(this.position());
            double dist = dir.length();

            if (dist > 0.05) {
                Vec3 step = dir.scale(1.0 / dist).scale(0.54);
                this.setDeltaMovement(this.getDeltaMovement().scale(0.35).add(step.scale(0.65)));
                orientarHaciaVector(dir, 0.65F);
            }

            if (dist <= 2.1 || this.getBoundingBox().inflate(0.35).intersects(target.getBoundingBox())) {
                if (this.doHurtTarget(serverLevel, target) && target instanceof ServerPlayer sp && this.abilityCooldown <= 0) {
                    aplicarHabilidadVariante(serverLevel, sp);
                    this.abilityCooldown = 40;
                }
                finalizarPicada();
            } else if (this.swoopTicks > 70 || this.horizontalCollision) {
                finalizarPicada();
            }
        } else {
            this.orbitAngle += 0.055 * this.orbitDir;
            if (this.tickCount % 100 == 0 && this.random.nextFloat() < 0.35F) {
                this.orbitDir = -this.orbitDir;
            }

            double radius = 7.5;
            double desiredX = target.getX() + Math.cos(this.orbitAngle) * radius;
            double desiredZ = target.getZ() + Math.sin(this.orbitAngle) * radius;
            double desiredY = target.getY() + 6.5 + Math.sin(this.tickCount * 0.08) * 1.3;

            BlockPos checkPos = BlockPos.containing(desiredX, desiredY, desiredZ);
            if (!serverLevel.isEmptyBlock(checkPos)) {
                desiredY = target.getY() + 3.0;
            }

            Vec3 toDesired = new Vec3(desiredX, desiredY, desiredZ).subtract(this.position());
            double len = toDesired.length();
            if (len > 0.3) {
                Vec3 step = toDesired.scale(1.0 / len).scale(0.36);
                this.setDeltaMovement(this.getDeltaMovement().scale(0.72).add(step.scale(0.28)));
            }

            Vec3 vel = this.getDeltaMovement();
            if (vel.horizontalDistanceSqr() > 0.002) {
                orientarHaciaVector(vel, 0.35F);
            } else {
                orientarHaciaVector(target.position().subtract(this.position()), 0.35F);
            }

            this.orbitTimer--;
            if (this.orbitTimer <= 0 && this.distanceToSqr(target) <= 44.0 * 44.0) {
                this.setPicada(true);
                this.swoopTicks = 0;
                serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 0.9F, 0.85F);
            }
        }
    }

    private void finalizarPicada() {
        this.setPicada(false);
        this.swoopTicks = 0;
        this.orbitTimer = 50 + this.random.nextInt(45);
        Vec3 vel = this.getDeltaMovement();
        this.setDeltaMovement(vel.x * 0.6, 0.32, vel.z * 0.6);
    }

    private LivingEntity resolverObjetivo(ServerLevel serverLevel) {
        if (this.ownerUuid != null) {
            Entity e = serverLevel.getEntity(this.ownerUuid);
            if (e instanceof ServerPlayer owner && owner.isAlive() && !owner.isCreative() && !owner.isSpectator()
                    && owner.distanceToSqr(this) <= 64.0 * 64.0) {
                this.setTarget(owner);
                return owner;
            }
        }
        LivingEntity current = this.getTarget();
        if (current instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                && p.distanceToSqr(this) <= 48.0 * 48.0) {
            return p;
        }
        Player nearest = serverLevel.getNearestPlayer(this, 40.0);
        if (nearest != null && nearest.isAlive() && !nearest.isCreative() && !nearest.isSpectator()) {
            this.setTarget(nearest);
            return nearest;
        }
        this.setTarget(null);
        return null;
    }

    private void orientarHaciaVector(Vec3 dir, float lerpFactor) {
        double horiz = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float targetYaw = (float) (Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
        float targetPitch = Mth.clamp((float) (-(Mth.atan2(dir.y, Math.max(0.001, horiz)) * (180.0 / Math.PI))), -55.0F, 55.0F);
        float newYaw = Mth.rotLerp(lerpFactor, this.getYRot(), targetYaw);
        this.setYRot(newYaw);
        this.setYHeadRot(newYaw);
        this.yBodyRot = newYaw;
        this.yRotO = newYaw;
        this.yBodyRotO = newYaw;
        this.yHeadRotO = newYaw;
        this.setXRot(Mth.rotLerp(lerpFactor, this.getXRot(), targetPitch));
    }

    private void aplicarHabilidadVariante(ServerLevel level, ServerPlayer sp) {
        int tipo = this.getTipoPesadilla();
        if (tipo == TIPO_OSCURO) {
            Inventory inv = sp.getInventory();
            List<Integer> slotsValidos = new ArrayList<>();
            for (int i = 0; i <= 35; i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty() && !stack.is(Ruleta_Hardcore.CADENA_VACIO)) {
                    slotsValidos.add(i);
                }
            }
            if (!slotsValidos.isEmpty()) {
                int slot = slotsValidos.get(this.random.nextInt(slotsValidos.size()));
                ItemStack extraido = inv.getItem(slot).copy();
                inv.setItem(slot, ItemStack.EMPTY);
                sp.drop(extraido, true, Prediction.SERVER_ONLY);
                sp.inventoryMenu.broadcastChanges();
            }
            sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 0.9F, 0.7F);
            level.sendParticles(ParticleTypes.PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 20, 0.4, 0.5, 0.4, 0.12);
        } else if (tipo == TIPO_EXPLOSIVO) {
            PrimedTnt tnt = new PrimedTnt(level, sp.getX(), sp.getY(), sp.getZ(), this);
            tnt.setFuse(50);
            level.addFreshEntity(tnt);
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.2F, 1.0F);
            level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 0.6, sp.getZ(), 14, 0.35, 0.35, 0.35, 0.04);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, sp.getX(), sp.getY() + 0.6, sp.getZ(), 10, 0.35, 0.35, 0.35, 0.02);
        } else if (tipo == TIPO_SOMNIFERO) {
            sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2));
            sp.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 80, 1));
            int food = sp.getFoodData().getFoodLevel();
            sp.getFoodData().setFoodLevel(Math.max(0, food - 2));
            sp.setSprinting(false);
            Ruleta_Hardcore.bloquearSprintSomnifero(sp, 60);
            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.0F, 0.65F);
            level.sendParticles(ParticleTypes.SOUL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 16, 0.4, 0.4, 0.4, 0.04);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean causedByPlayer) {
        super.dropCustomDeathLoot(level, damageSource, causedByPlayer);
        this.spawnAtLocation(level, new ItemStack(Items.PHANTOM_MEMBRANE, 1 + this.random.nextInt(2)));
        int tipo = this.getTipoPesadilla();
        if (tipo == TIPO_OSCURO && this.random.nextFloat() < 0.15F) {
            this.spawnAtLocation(level, new ItemStack(Items.ENDER_PEARL, 1));
        } else if (tipo == TIPO_EXPLOSIVO && this.random.nextFloat() < 0.20F) {
            this.spawnAtLocation(level, new ItemStack(Items.GUNPOWDER, 1));
        } else if (tipo == TIPO_SOMNIFERO && this.random.nextFloat() < 0.20F) {
            this.spawnAtLocation(level, new ItemStack(Items.GLOWSTONE_DUST, 1));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PHANTOM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }
}
