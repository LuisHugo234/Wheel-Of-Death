package com.luishugomod01.mixin;

import com.luishugomod01.network.OndaSueloPayload;
import com.luishugomod01.ruleta.CursosActivos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(WitherBoss.class)
public abstract class WitherBossMixin {

    @Unique
    private int ruleta$bedrockStuckChecks = 0;

    @Unique
    private int ruleta$burstCooldown = 100;

    @Unique
    private int ruleta$reinforceCooldown = 360;

    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void ruleta$senorDeLaDesolacionTick(ServerLevel serverLevel, CallbackInfo ci) {
        if (!CursosActivos.isSenorDeLaDesolacion()) {
            return;
        }
        WitherBoss self = (WitherBoss) (Object) this;
        if (!self.isAlive()) {
            return;
        }

        if (!self.entityTags().contains("ruleta_wither_desolacion")) {
            self.addTag("ruleta_wither_desolacion");
            AttributeInstance maxHp = self.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) {
                maxHp.setBaseValue(500.0);
            }
            AttributeInstance armor = self.getAttribute(Attributes.ARMOR);
            if (armor != null) {
                armor.setBaseValue(6.0);
            }
            AttributeInstance kbRes = self.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kbRes != null) {
                kbRes.setBaseValue(1.0);
            }
            if (self.getInvulnerableTicks() <= 0 && self.getHealth() >= 295.0F) {
                self.setHealth(500.0F);
            }
        }

        int invul = self.getInvulnerableTicks();
        if (invul > 0) {
            if (invul % 10 == 0) {
                self.heal(10.0F);
            }
            if (invul == 1) {
                self.setHealth(500.0F);
            }
            return;
        }

        if (self.tickCount % 20 == 0) {
            this.ruleta$manejarAntiCheese(serverLevel, self);
        }

        if (!self.entityTags().contains("ruleta_wither_desolacion_fase2")
                && self.getHealth() <= self.getMaxHealth() * 0.5F) {
            this.ruleta$activarFaseDesatada(serverLevel, self);
        }

        if (self.entityTags().contains("ruleta_wither_desolacion_fase2")) {
            this.ruleta$tickFaseDesatada(serverLevel, self);
        }
    }

    @Unique
    private void ruleta$manejarAntiCheese(ServerLevel serverLevel, WitherBoss self) {
        BlockPos center = self.blockPosition();
        AABB checkBox = self.getBoundingBox().inflate(0.5);
        boolean hayObstruccion = false;
        boolean tocaIrrompible = false;

        for (BlockPos pos : BlockPos.betweenClosed(
                center.getX() - 3, center.getY() - 1, center.getZ() - 3,
                center.getX() + 3, center.getY() + 4, center.getZ() + 3)) {
            BlockState state = serverLevel.getBlockState(pos);
            if (state.isAir() || state.liquid()) {
                continue;
            }
            if (state.getCollisionShape(serverLevel, pos).isEmpty()) {
                continue;
            }
            if (new AABB(pos).intersects(checkBox)) {
                hayObstruccion = true;
            }
            if (state.getDestroySpeed(serverLevel, pos) < 0.0F) {
                if (new AABB(pos).intersects(self.getBoundingBox().inflate(0.35))) {
                    tocaIrrompible = true;
                }
            }
        }

        if (hayObstruccion || self.horizontalCollision || self.verticalCollision) {
            boolean rompioAlgo = false;
            for (BlockPos pos : BlockPos.betweenClosed(
                    center.getX() - 3, center.getY() - 1, center.getZ() - 3,
                    center.getX() + 3, center.getY() + 4, center.getZ() + 3)) {
                BlockState state = serverLevel.getBlockState(pos);
                if (!state.isAir() && state.getDestroySpeed(serverLevel, pos) >= 0.0F && WitherBoss.canDestroy(state)) {
                    serverLevel.destroyBlock(pos.immutable(), true, self);
                    rompioAlgo = true;
                }
            }
            if (rompioAlgo) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, self.getX(), self.getY() + 1.5, self.getZ(), 18, 1.4, 1.2, 1.4, 0.04);
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, self.getX(), self.getY() + 1.5, self.getZ(), 14, 1.4, 1.2, 1.4, 0.03);
            }
        }

        if (tocaIrrompible) {
            this.ruleta$bedrockStuckChecks++;
            if (this.ruleta$bedrockStuckChecks >= 2) {
                this.ruleta$bedrockStuckChecks = 0;
                this.ruleta$teletransportarFueraDeBedrock(serverLevel, self);
            }
        } else {
            this.ruleta$bedrockStuckChecks = 0;
        }
    }

    @Unique
    private void ruleta$teletransportarFueraDeBedrock(ServerLevel serverLevel, WitherBoss self) {
        ServerPlayer nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                double d = sp.distanceToSqr(self);
                if (d < bestDist) {
                    bestDist = d;
                    nearest = sp;
                }
            }
        }

        double dirX = 0.0;
        double dirZ = 0.0;
        if (nearest != null && bestDist > 1.0) {
            double dx = nearest.getX() - self.getX();
            double dz = nearest.getZ() - self.getZ();
            double len = Math.max(0.01, Math.hypot(dx, dz));
            dirX = dx / len;
            dirZ = dz / len;
        } else {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            dirX = Math.cos(angle);
            dirZ = Math.sin(angle);
        }

        boolean techoNether = serverLevel.dimension().equals(Level.NETHER) && self.getY() >= 120.0;
        for (int attempt = 0; attempt < 16; attempt++) {
            double dist = 4.0 + ThreadLocalRandom.current().nextDouble() * 3.0;
            double spread = (attempt == 0) ? 0.0 : (ThreadLocalRandom.current().nextDouble() - 0.5) * 1.4;
            double candX = self.getX() + dirX * dist - dirZ * spread;
            double candZ = self.getZ() + dirZ * dist + dirX * spread;
            double candY = techoNether
                    ? Math.max(40.0, self.getY() - 6.0 - attempt * 0.5)
                    : (nearest != null ? nearest.getY() + 2.0 : self.getY() + (attempt % 3) - 1.0);

            BlockPos base = BlockPos.containing(candX, candY, candZ);
            if (this.ruleta$esEspacioLibreWither(serverLevel, base)) {
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, self.getX(), self.getY() + 1.5, self.getZ(), 20, 0.8, 1.0, 0.8, 0.05);
                self.teleportTo(candX, candY, candZ);
                serverLevel.playSound(null, candX, candY, candZ,
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.4F, 0.5F);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, candX, candY + 1.5, candZ, 22, 0.8, 1.0, 0.8, 0.05);
                return;
            }
        }
    }

    @Unique
    private boolean ruleta$esEspacioLibreWither(ServerLevel serverLevel, BlockPos base) {
        for (BlockPos pos : BlockPos.betweenClosed(
                base.getX() - 1, base.getY(), base.getZ() - 1,
                base.getX() + 1, base.getY() + 3, base.getZ() + 1)) {
            if (!serverLevel.getBlockState(pos).getCollisionShape(serverLevel, pos).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private void ruleta$activarFaseDesatada(ServerLevel serverLevel, WitherBoss self) {
        self.addTag("ruleta_wither_desolacion_fase2");
        serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.3F, 0.75F);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, self.getX(), self.getY() + 1.5, self.getZ(), 40, 1.8, 1.5, 1.8, 0.08);

        OndaSueloPayload onda = new OndaSueloPayload(
                serverLevel.dimension().identifier().toString(),
                self.getX(), self.getY() + 0.2, self.getZ(),
                1.0F, 9.0F, 650, 0x4B1468
        );
        for (ServerPlayer sp : serverLevel.players()) {
            if (sp.distanceToSqr(self) <= 64.0 * 64.0) {
                ServerPlayNetworking.send(sp, onda);
            }
            if (sp.isAlive() && !sp.isCreative() && !sp.isSpectator() && sp.distanceToSqr(self) <= 10.0 * 10.0) {
                Vec3 push = sp.position().subtract(self.position()).multiply(1.0, 0.0, 1.0);
                if (push.lengthSqr() < 1.0E-4) {
                    push = new Vec3(1.0, 0.0, 0.0);
                } else {
                    push = push.normalize();
                }
                sp.setDeltaMovement(push.x * 1.15, 0.45, push.z * 1.15);
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
            }
        }

        this.ruleta$invocarEsqueletosWither(serverLevel, self, 4);
    }

    @Unique
    private void ruleta$tickFaseDesatada(ServerLevel serverLevel, WitherBoss self) {
        this.ruleta$burstCooldown--;
        if (this.ruleta$burstCooldown <= 0) {
            this.ruleta$burstCooldown = 100;
            LivingEntity target = this.ruleta$buscarObjetivo(serverLevel, self);
            if (target != null && self.hasLineOfSight(target)) {
                double sx = self.getX();
                double sy = self.getY() + self.getEyeHeight();
                double sz = self.getZ();
                Vec3 baseDir = new Vec3(
                        target.getX() - sx,
                        target.getY() + target.getBbHeight() * 0.5 - sy,
                        target.getZ() - sz
                );
                if (baseDir.lengthSqr() > 1.0E-4) {
                    Vec3 norm = baseDir.normalize();
                    float[] angles = new float[] { -12.0F, 0.0F, 12.0F };
                    for (float deg : angles) {
                        float rad = deg * ((float) Math.PI / 180.0F);
                        double cos = Mth.cos(rad);
                        double sin = Mth.sin(rad);
                        double rx = norm.x * cos - norm.z * sin;
                        double rz = norm.x * sin + norm.z * cos;
                        WitherSkull skull = new WitherSkull(serverLevel, self, new Vec3(rx, norm.y, rz));
                        skull.setPos(sx + rx * 1.2, sy, sz + rz * 1.2);
                        skull.setDangerous(true);
                        skull.addTag("ruleta_desolacion_skull");
                        serverLevel.addFreshEntity(skull);
                    }
                    serverLevel.playSound(null, self.getX(), self.getY(), self.getZ(),
                            SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 1.3F, 0.75F);
                }
            }
        }

        this.ruleta$reinforceCooldown--;
        if (this.ruleta$reinforceCooldown <= 0) {
            this.ruleta$reinforceCooldown = 360;
            List<WitherSkeleton> nearby = serverLevel.getEntitiesOfClass(
                    WitherSkeleton.class,
                    self.getBoundingBox().inflate(24.0),
                    Entity::isAlive
            );
            if (nearby.size() < 2) {
                int toSpawn = Math.min(2, 4 - nearby.size());
                if (toSpawn > 0) {
                    this.ruleta$invocarEsqueletosWither(serverLevel, self, toSpawn);
                }
            }
        }
    }

    @Unique
    private LivingEntity ruleta$buscarObjetivo(ServerLevel serverLevel, WitherBoss self) {
        LivingEntity target = self.getTarget();
        if (target != null && target.isAlive() && !(target instanceof Player p && (p.isCreative() || p.isSpectator()))
                && target.distanceToSqr(self) <= 36.0 * 36.0) {
            return target;
        }
        ServerPlayer nearest = null;
        double best = 36.0 * 36.0;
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
    private void ruleta$invocarEsqueletosWither(ServerLevel serverLevel, WitherBoss self, int count) {
        LivingEntity target = this.ruleta$buscarObjetivo(serverLevel, self);
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / Math.max(1, count) + ThreadLocalRandom.current().nextDouble() * 0.5;
            double radius = 3.0 + ThreadLocalRandom.current().nextDouble() * 3.0;
            double sx = self.getX() + Math.cos(angle) * radius;
            double sz = self.getZ() + Math.sin(angle) * radius;
            double sy = self.getY();

            BlockPos probe = BlockPos.containing(sx, sy, sz);
            for (int dy = 0; dy <= 3; dy++) {
                BlockPos p = probe.above(dy);
                if (serverLevel.getBlockState(p).getCollisionShape(serverLevel, p).isEmpty()
                        && serverLevel.getBlockState(p.above()).getCollisionShape(serverLevel, p.above()).isEmpty()) {
                    sy = p.getY();
                    break;
                }
            }

            EntityType<?> wsType = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "wither_skeleton"))
                    .orElse(null);
            if (wsType != null && wsType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED) instanceof WitherSkeleton minion) {
                minion.snapTo(sx, sy, sz, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
                ItemStack sword = new ItemStack(Items.IRON_SWORD);
                serverLevel.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg ->
                        reg.get(Enchantments.SHARPNESS).ifPresent(h -> sword.enchant(h, 2)));
                minion.setItemSlot(EquipmentSlot.MAINHAND, sword);
                minion.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
                minion.addTag("ruleta_desolacion_minion");
                if (target != null) {
                    minion.setTarget(target);
                }
                serverLevel.addFreshEntity(minion);
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sx, sy + 1.0, sz, 10, 0.3, 0.5, 0.3, 0.03);
            }
        }
    }
}
