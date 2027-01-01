package com.luishugomod01.mixin;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.network.ConejismoInvertSyncPayload;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.oguh.caliz.CalizSangreManager;
import com.luishugomod01.ruleta.AntiRelogManager;
import com.luishugomod01.ruleta.CampeonCaosAccessor;
import com.luishugomod01.ruleta.ColosoRuinaAccessor;
import com.luishugomod01.ruleta.CursosActivos;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LlamaSpit;
import net.minecraft.world.entity.projectile.ShulkerBullet;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected ItemStack useItem;

    @Unique
    private Item ruleta$lastUsedItem;

    @Unique
    private boolean ruleta$lastUsedWasFood;

    @Unique
    private MobEffectInstance ruleta$prevAbsorptionEffect;

    @Unique
    private float ruleta$prevAbsorptionAmount;

    @Unique
    private final java.util.ArrayDeque<Long> ruleta$shieldHitTicks = new java.util.ArrayDeque<>();

    @Unique
    private long ruleta$cegueraAbisalExpiry = 0L;

    @Unique
    private long ruleta$corrupcionVacioExpiry = 0L;

    @Unique
    private long ruleta$lastDirectPlayerHitTick = Long.MIN_VALUE;

    @Unique
    private float ruleta$calizHpAntes = -1.0f;

    @Unique
    private static boolean ruleta$esMuerteAmbientalOPasiva(DamageSource damageSource) {
        return damageSource.is(DamageTypeTags.IS_FALL)
                || damageSource.is(DamageTypeTags.IS_FIRE)
                || damageSource.is(DamageTypeTags.IS_DROWNING)
                || damageSource.is(DamageTypes.LAVA)
                || damageSource.is(DamageTypes.HOT_FLOOR)
                || damageSource.is(DamageTypes.CAMPFIRE)
                || damageSource.is(DamageTypes.IN_WALL)
                || damageSource.is(DamageTypes.CRAMMING)
                || damageSource.is(DamageTypes.CACTUS);
    }

    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void ruleta$escalarParedes(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.horizontalCollision && self.entityTags().contains("apoc_mutante")) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void ruleta$inmunidadCreeperMulticreeper(ServerLevel level, DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        // Santuario Efímero y Destierro (Momento Oguh): Zona Segura total frente a mobs, proyectiles, explosiones o ataques externos
        if (self instanceof ServerPlayer sp
                && (MomentoOguhServerManager.estaProtegidoEnSantuario(sp)
                    || MomentoOguhServerManager.estaEnDestierroOguh(sp)
                    || (BunkerOguhManager.isEventoRefugioActivo() && BunkerOguhManager.estaProtegidoEnBunker(sp)))
                && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            cir.setReturnValue(false);
            return;
        }
        if (self instanceof CampeonCaosAccessor acc && acc.ruleta$getCampeonTier() == 5
                && level.getGameTime() <= acc.ruleta$getFaseIntangibleHastaTick()
                && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            cir.setReturnValue(false);
            return;
        }
        if (CursosActivos.isSenorDeLaDesolacion()
                && self instanceof net.minecraft.world.entity.boss.wither.WitherBoss
                && (damageSource.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                        || damageSource.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING))) {
            cir.setReturnValue(false);
            return;
        }
        if (damageSource.getEntity() instanceof ServerPlayer attacker) {
            MomentoOguhServerManager.registrarRuidoAtaque(attacker);
        }

        // Cordura Fase 1: Las alucinaciones no hacen daño y se desvanecen en humo al ser golpeadas
        if (self.entityTags().contains("alucinacion_cordura")) {
            if (damageSource.getEntity() instanceof Player) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, self.getX(), self.getY() + 0.9, self.getZ(), 14, 0.35, 0.55, 0.35, 0.04);
                level.sendParticles(ParticleTypes.SCULK_SOUL, self.getX(), self.getY() + 0.9, self.getZ(), 6, 0.25, 0.45, 0.25, 0.03);
                level.playSound(null, self.getX(), self.getY(), self.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT, 0.35f, 1.35f);
                self.discard();
                cir.setReturnValue(false);
                return;
            }
        }
        if (damageSource.getEntity() instanceof LivingEntity attacker && attacker.entityTags().contains("alucinacion_cordura")) {
            cir.setReturnValue(false);
            return;
        }

        // Cordura Fase 2: Las pesadillas materializadas solo interactúan con jugadores en 0% de cordura
        if (self.entityTags().contains("pesadilla_materializada")) {
            if (damageSource.getEntity() instanceof Player attackerPlayer) {
                if (!(attackerPlayer instanceof ServerPlayer sp) || !Ruleta_Hardcore.estaEnCorduraMinima(sp.getUUID())) {
                    cir.setReturnValue(false);
                    return;
                }
            }
        }
        if (self instanceof ServerPlayer victim
                && damageSource.getEntity() instanceof Rabbit rabbit
                && (rabbit.entityTags().contains("conejo_conejismo") || CursosActivos.isConejismo())) {
            AntiRelogManager.registrarConejismo(victim, 200);
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(),
                    SoundEvents.RABBIT_ATTACK, SoundSource.HOSTILE, 1.0f, 1.15f);
            level.sendParticles(ParticleTypes.WITCH, victim.getX(), victim.getY() + 1.1, victim.getZ(),
                    12, 0.35, 0.45, 0.35, 0.04);
            cir.setReturnValue(false);
            return;
        }

        if (self instanceof ServerPlayer victim
                && damageSource.getEntity() instanceof LivingEntity attacker
                && attacker.entityTags().contains("pesadilla_materializada")
                && !Ruleta_Hardcore.estaEnCorduraMinima(victim.getUUID())) {
            cir.setReturnValue(false);
            return;
        }

        if (self instanceof Creeper creeper) {
            if (damageSource.is(DamageTypeTags.IS_EXPLOSION)
                    && damageSource.getEntity() instanceof Creeper sourceCreeper
                    && sourceCreeper.entityTags().contains("mini_multicreeper")) {
                cir.setReturnValue(false);
                return;
            }
            if (CursosActivos.isCreeperFantasma()
                    && creeper.entityTags().contains("creeper_fantasma")
                    && damageSource.is(DamageTypeTags.IS_PROJECTILE)) {
                cir.setReturnValue(false);
                return;
            }
            if (creeper.entityTags().contains("creeper_termonuclear")) {
                boolean esAguaArrojadiza = damageSource.getDirectEntity() instanceof AbstractThrownPotion thrownPotion
                        && thrownPotion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
                if (damageSource.getDirectEntity() instanceof Snowball
                        || esAguaArrojadiza
                        || damageSource.is(DamageTypes.FREEZE)) {
                    Ruleta_Hardcore.enfriarCreeperTermonuclear(creeper, level, 45);
                }
            }
        }
    }

    @ModifyVariable(method = "hurtServer", at = @At("HEAD"), argsOnly = true)
    private float ruleta$multiplicarDanoEntrante(float amount, ServerLevel level, DamageSource damageSource) {
        if (CursosActivos.isDanoColateral() && damageSource.is(DamageTypes.ENDER_PEARL)) {
            amount *= 3.0f;
        }
        if (CursosActivos.isCaidaBrutal() && (Object) this instanceof Player
                && damageSource.is(DamageTypeTags.IS_FALL)) {
            amount *= 1.25f;
        }
        if (CursosActivos.isMuerteEspinosa() && damageSource.is(DamageTypes.CACTUS)) {
            amount = 1.0E9f;
        }
        if (CursosActivos.isMagmaContacto() && damageSource.is(DamageTypes.HOT_FLOOR)) {
            amount = 1.0E9f;
        }
        if (CursosActivos.isUltraFundido() && (Object) this instanceof Player
                && damageSource.is(DamageTypeTags.IS_FIRE)) {
            amount *= 10.0f;
        }
        if (CursosActivos.isCreepersEscondidos() && damageSource.getEntity() instanceof Creeper creeper
                && creeper.entityTags().contains("creeper_escondido")) {
            amount *= (1.0f / 3.0f);
        }
        if (CursosActivos.isEscupitajoMortal() && (Object) this instanceof Player
                && (damageSource.is(DamageTypes.SPIT) || damageSource.getDirectEntity() instanceof LlamaSpit)) {
            amount = 10.0f;
        }
        if ((Object) this instanceof CampeonCaosAccessor acc && acc.ruleta$getCampeonTier() == 4
                && damageSource.is(DamageTypeTags.IS_PROJECTILE)) {
            amount *= 0.65f;
        }
        return amount;
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void ruleta$efectosPostGolpe(ServerLevel level, DamageSource damageSource, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        if (CursosActivos.isCieloHostil() && cir.getReturnValueZ()
                && amount > 0.0F
                && self instanceof ServerPlayer sp
                && !sp.isCreative() && !sp.isSpectator()
                && sp.isFallFlying()
                && (damageSource.getEntity() != null || damageSource.getDirectEntity() != null)) {
            Ruleta_Hardcore.deshabilitarElytrasCieloHostil(sp, 160);
        }

        if (CursosActivos.isCuccosSalvajes() && cir.getReturnValueZ()
                && self instanceof Chicken chicken && damageSource.getEntity() instanceof Player) {
            chicken.addTag("cucco_enfurecido");
            List<Chicken> flock = level.getEntitiesOfClass(Chicken.class, chicken.getBoundingBox().inflate(18.0), Entity::isAlive);
            for (Chicken c : flock) {
                c.addTag("cucco_enfurecido");
            }
            if (flock.size() > 1) {
                chicken.playAmbientSound();
            }
        }

        // Cucaracha Plateada: los lepismas otorgan Lentitud II por 5s (100 ticks) al golpear al jugador y alertan a otros lepismas a un máximo de 12 bloques
        if (CursosActivos.isCucarachaPlateada() && cir.getReturnValueZ()
                && self instanceof Player player && damageSource.getEntity() instanceof Silverfish) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 1));
            List<Silverfish> nearbySilverfish = level.getEntitiesOfClass(
                    Silverfish.class,
                    player.getBoundingBox().inflate(12.0),
                    Entity::isAlive
            );
            for (Silverfish sf : nearbySilverfish) {
                if (sf.getTarget() == null || !sf.getTarget().isAlive()) {
                    sf.setTarget(player);
                }
            }
        }

        // Rey de lo Profundo (Nivel 4): el Elder Guardian aplica Debilidad I (+1 por cada golpe recibido por el rayo) por 20s (400 ticks)
        if (CursosActivos.isReyDeLoProfundo() && cir.getReturnValueZ()
                && self instanceof Player player && damageSource.getEntity() instanceof ElderGuardian
                && damageSource.is(DamageTypes.INDIRECT_MAGIC)) {
            MobEffectInstance currentWeakness = player.getEffect(MobEffects.WEAKNESS);
            int nextAmplifier = (currentWeakness != null) ? Math.min(254, currentWeakness.getAmplifier() + 1) : 0;
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 400, nextAmplifier));
        }

        // El Verdugo (Nivel 6): Piglin Bruto desarma al jugador al golpearlo (sin necesidad de críticos, sin mensaje en pantalla ni chat)
        if (CursosActivos.isElVerdugo() && cir.getReturnValueZ()
                && damageSource.getEntity() instanceof PiglinBrute brute && brute.entityTags().contains("piglin_verdugo")
                && self instanceof ServerPlayer sp) {
            boolean esCriticoVerdugo = (!brute.onGround() && brute.fallDistance > 0.0F)
                    || ThreadLocalRandom.current().nextFloat() < 0.28F;
            if (esCriticoVerdugo) {
                ItemStack held = sp.getMainHandItem();
                if (!held.isEmpty()) {
                    level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 1.0, sp.getZ(), 20, 0.3, 0.4, 0.3, 0.15);
                    level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.2f, 0.9f);
                    level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.2f, 0.8f);
                    level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.PIGLIN_BRUTE_ANGRY, SoundSource.HOSTILE, 1.2f, 0.9f);
                    ItemEntity dropped = new ItemEntity(level, sp.getX(), sp.getY() + 0.5, sp.getZ(), held.copy());
                    dropped.setDefaultPickUpDelay();
                    level.addFreshEntity(dropped);
                    sp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    sp.getCooldowns().addCooldown(held, 60);
                }
            }
        }

        // Ceguera Abisal (Nivel 5): En el End o Deep Dark, cualquier golpe de un mob hostil aplica Ceguera y Oscuridad por 8s
        if (CursosActivos.isCegueraAbisal() && cir.getReturnValueZ()
                && self instanceof ServerPlayer sp && damageSource.getEntity() instanceof Monster) {
            boolean enEnd = sp.level().dimension().equals(Level.END);
            boolean enDeepDark = sp.level().getBiome(sp.blockPosition()).is(Biomes.DEEP_DARK);
            if (enEnd || enDeepDark) {
                sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 160, 0, false, true, true));
                sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, false, true, true));
                this.ruleta$cegueraAbisalExpiry = level.getGameTime() + 160L;
            }
        }

        // Corrupción del Vacío (Nivel 6): golpe de Enderman o proyectil de Shulker desactiva la armadura por 5s
        if (CursosActivos.isCorrupcionVacio() && cir.getReturnValueZ() && self instanceof ServerPlayer sp) {
            boolean deVacio = damageSource.getEntity() instanceof Enderman
                    || damageSource.getEntity() instanceof Shulker
                    || damageSource.getDirectEntity() instanceof ShulkerBullet;
            if (deVacio) {
                this.ruleta$corrupcionVacioExpiry = level.getGameTime() + 100L;
                level.sendParticles(ParticleTypes.PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 35, 0.35, 0.5, 0.35, 0.2);
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SHULKER_BULLET_HIT, SoundSource.PLAYERS, 1.2f, 0.5f);
                sp.sendSystemMessage(Component.literal("§5§l☠ ¡CORRUPCIÓN DEL VACÍO! §dTu armadura ha quedado completamente inutilizada por 5 segundos..."), true);
            }
        }

        // Telaraña al Fallo (Nivel 2): araña salta/impacta sobre el jugador y coloca telaraña temporal por 2.5s
        if (CursosActivos.isTelaranaAlFallo() && cir.getReturnValueZ()
                && self instanceof ServerPlayer sp && damageSource.getEntity() instanceof Spider) {
            Ruleta_Hardcore.colocarTelaranaTemporal(level, sp.blockPosition());
        }

        if (CursosActivos.isMulticreeper() && cir.getReturnValueZ()
                && self instanceof Creeper creeper && creeper.isAlive()
                && !creeper.entityTags().contains("mini_multicreeper")
                && !creeper.entityTags().contains("creeper_fantasma")
                && !creeper.entityTags().contains("creeper_termonuclear")
                && !creeper.entityTags().contains("creeper_antimateria")
                && !creeper.entityTags().contains("creeper_cosmico")
                && !creeper.entityTags().contains("creeper_avispon")
                && !creeper.entityTags().contains("creeper_escondido")
                && damageSource.getDirectEntity() instanceof Player player
                && !damageSource.is(DamageTypeTags.IS_PROJECTILE)
                && !damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
            if (ThreadLocalRandom.current().nextFloat() < 0.30f) {
                Ruleta_Hardcore.dividirMulticreeper(level, creeper, player);
            }
        }

        if (CursosActivos.isGritoPrimal() && cir.getReturnValueZ()
                && self instanceof ServerPlayer sp && damageSource.getEntity() instanceof Enderman) {
            Ruleta_Hardcore.aplicarGritoPrimal(sp, level);
        }

        if (CursosActivos.isSombraParpadeante() && cir.getReturnValueZ()
                && self instanceof Enderman enderman && enderman.isAlive()
                && damageSource.getEntity() instanceof ServerPlayer sp
                && !damageSource.is(DamageTypeTags.IS_PROJECTILE)) {
            Ruleta_Hardcore.teletransportarEndermanAEspalda(enderman, sp, level);
        }

        // Super Murciélago (Nivel 1): omnivampirismo del 50% del daño infligido
        if (CursosActivos.isSuperMurcielago() && cir.getReturnValueZ()
                && damageSource.getEntity() instanceof Bat bat && bat.isAlive()) {
            bat.heal(amount * 0.5f);
        }

        if (cir.getReturnValueZ() && damageSource.getEntity() instanceof Player) {
            this.ruleta$lastDirectPlayerHitTick = level.getGameTime();
        }

        if (cir.getReturnValueZ()) {
            if (damageSource.getEntity() instanceof CampeonCaosAccessor atkAcc && atkAcc.ruleta$getCampeonTier() > 0) {
                byte atkTier = atkAcc.ruleta$getCampeonTier();
                LivingEntity attackerLiving = (LivingEntity) damageSource.getEntity();
                if (atkTier == 1) {
                    if (attackerLiving.isAlive()) {
                        attackerLiving.heal(amount * 0.5f);
                    }
                    self.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                } else if (atkTier == 2 && self instanceof ServerPlayer sp) {
                    EquipmentSlot[] armorSlots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
                    for (EquipmentSlot slot : armorSlots) {
                        ItemStack armor = sp.getItemBySlot(slot);
                        if (!armor.isEmpty() && armor.isDamageableItem()) {
                            armor.hurtAndBreak(Math.max(3, Math.round(amount * 3.0f)), sp, slot);
                        }
                    }
                } else if (atkTier == 3 && self instanceof ServerPlayer sp && ThreadLocalRandom.current().nextFloat() < 0.20f) {
                    ItemStack held = sp.getMainHandItem();
                    if (!held.isEmpty() && !held.is(Ruleta_Hardcore.CADENA_VACIO)) {
                        ItemEntity dropped = new ItemEntity(level, sp.getX(), sp.getY() + 0.5, sp.getZ(), held.copy());
                        dropped.setDefaultPickUpDelay();
                        level.addFreshEntity(dropped);
                        sp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                        sp.getCooldowns().addCooldown(held, 40);
                    }
                }
            }

            if (self instanceof CampeonCaosAccessor defAcc && defAcc.ruleta$getCampeonTier() > 0) {
                byte defTier = defAcc.ruleta$getCampeonTier();
                if (defTier == 1 && !damageSource.is(DamageTypes.THORNS) && !damageSource.is(DamageTypeTags.IS_PROJECTILE)
                        && damageSource.getDirectEntity() instanceof LivingEntity meleeAtk && meleeAtk.isAlive() && meleeAtk != self) {
                    meleeAtk.hurtServer(level, level.damageSources().thorns(self), Math.max(0.5f, amount * 0.25f));
                } else if (defTier == 2 && self.isAlive()) {
                    AreaEffectCloud cloud = new AreaEffectCloud(level, self.getX(), self.getY(), self.getZ());
                    cloud.setOwner(self);
                    cloud.setRadius(2.8F);
                    cloud.setDuration(100);
                    cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
                    cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 2));
                    cloud.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                    level.addFreshEntity(cloud);
                }
            }
        }
    }

    @Inject(method = "isBlocking", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloqueoEscudoBleazeIsBlocking(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player player && Ruleta_Hardcore.tieneEscudoBloqueadoBleaze(player)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloqueoEscudoBleazeStartUsing(InteractionHand hand, CallbackInfo ci) {
        if ((Object) this instanceof Player player && Ruleta_Hardcore.tieneEscudoBloqueadoBleaze(player)
                && Ruleta_Hardcore.esEscudo(player.getItemInHand(hand))) {
            ci.cancel();
        }
    }

    @Inject(method = "applyItemBlocking", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloqueoEscudoBleazeApplyBlocking(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof Player player && Ruleta_Hardcore.tieneEscudoBloqueadoBleaze(player)) {
            player.stopUsingItem();
            cir.setReturnValue(0.0F);
        }
    }

    @Inject(method = "applyItemBlocking", at = @At("RETURN"))
    private void ruleta$escudoPesadoConsumoComida(ServerLevel level, DamageSource damageSource, float damage, CallbackInfoReturnable<Float> cir) {
        if (cir.getReturnValueF() > 0.0f && (Object) this instanceof ServerPlayer sp) {
            if (damageSource.getEntity() instanceof CampeonCaosAccessor atkAcc && atkAcc.ruleta$getCampeonTier() == 2) {
                ItemStack blockingStack = sp.getItemBlockingWith();
                if (blockingStack != null && !blockingStack.isEmpty() && blockingStack.isDamageableItem()) {
                    EquipmentSlot shieldSlot = sp.getOffhandItem() == blockingStack ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND;
                    blockingStack.hurtAndBreak(Math.max(3, Math.round(damage * 3.0f)), sp, shieldSlot);
                }
            }
            // Berserker (Nivel 5): Vindicador rompe el escudo por 10 segundos y aplica Lentitud III por 2 segundos debido al impacto cinético
            if (CursosActivos.isBerserker() && damageSource.getEntity() instanceof Vindicator vindicator
                    && vindicator.entityTags().contains("berserker_equipado")) {
                ItemStack blockingStack = sp.getItemBlockingWith();
                if (blockingStack == null || blockingStack.isEmpty()) {
                    blockingStack = new ItemStack(Items.SHIELD);
                }
                sp.getCooldowns().addCooldown(blockingStack, 200);
                sp.stopUsingItem();
                sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2));
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.4f, 0.75f);
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.65f, 0.7f);
                level.sendParticles(ParticleTypes.CRIT, sp.getX(), sp.getY() + 1.0, sp.getZ(), 25, 0.35, 0.45, 0.35, 0.2);
                sp.sendSystemMessage(Component.literal("§4🪓 ¡IMPACTO BERSERKER! §cTu escudo ha sido destrozado por 10 segundos."), true);
            }

            if (!CursosActivos.isEscudoPesado()) return;
            // Consume el doble de comida por el esfuerzo de bloquear el impacto
            int currentFood = sp.getFoodData().getFoodLevel();
            sp.getFoodData().setFoodLevel(Math.max(0, currentFood - 2));
            sp.causeFoodExhaustion(4.0f);

            // Deshabilitar el escudo al recibir 5 golpes seguidos en un rango de 10 segundos (200 ticks)
            long now = level.getGameTime();
            while (!this.ruleta$shieldHitTicks.isEmpty() && now - this.ruleta$shieldHitTicks.peekFirst() > 200L) {
                this.ruleta$shieldHitTicks.pollFirst();
            }
            this.ruleta$shieldHitTicks.addLast(now);
            if (this.ruleta$shieldHitTicks.size() >= 5) {
                this.ruleta$shieldHitTicks.clear();
                ItemStack blockingStack = sp.getItemBlockingWith();
                if (blockingStack == null || blockingStack.isEmpty()) {
                    blockingStack = new ItemStack(Items.SHIELD);
                }
                sp.getCooldowns().addCooldown(blockingStack, 100);
                sp.stopUsingItem();
                level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.0f, 0.9f);
            }
        }
    }

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void ruleta$capturarItemConsumido(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (this.useItem != null && !this.useItem.isEmpty()) {
            this.ruleta$lastUsedItem = this.useItem.getItem();
            this.ruleta$lastUsedWasFood = this.useItem.has(DataComponents.FOOD);
            if (CursosActivos.isManzanaRegeneradora() && this.ruleta$lastUsedItem == Items.GOLDEN_APPLE) {
                MobEffectInstance prevAbs = self.getEffect(MobEffects.ABSORPTION);
                this.ruleta$prevAbsorptionEffect = prevAbs != null ? new MobEffectInstance(prevAbs) : null;
                this.ruleta$prevAbsorptionAmount = self.getAbsorptionAmount();
            } else {
                this.ruleta$prevAbsorptionEffect = null;
                this.ruleta$prevAbsorptionAmount = 0.0f;
            }
        } else {
            this.ruleta$lastUsedItem = null;
            this.ruleta$lastUsedWasFood = false;
            this.ruleta$prevAbsorptionEffect = null;
            this.ruleta$prevAbsorptionAmount = 0.0f;
        }
    }

    @Inject(method = "completeUsingItem", at = @At("TAIL"))
    private void ruleta$efectosConsumoAlimentos(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.level().isClientSide() || this.ruleta$lastUsedItem == null) return;

        Item consumed = this.ruleta$lastUsedItem;
        boolean wasFood = this.ruleta$lastUsedWasFood;
        MobEffectInstance prevAbsEffect = this.ruleta$prevAbsorptionEffect;
        float prevAbsAmount = this.ruleta$prevAbsorptionAmount;
        this.ruleta$lastUsedItem = null;
        this.ruleta$lastUsedWasFood = false;
        this.ruleta$prevAbsorptionEffect = null;
        this.ruleta$prevAbsorptionAmount = 0.0f;

        // Manzanas Regeneradoras: las manzanas de oro comunes no otorgan absorción, pero preservan una absorción previa más fuerte
        if (CursosActivos.isManzanaRegeneradora() && consumed == Items.GOLDEN_APPLE) {
            self.removeEffect(MobEffects.ABSORPTION);
            self.setAbsorptionAmount(0.0f);
            if (prevAbsEffect != null && prevAbsAmount > 0.0f) {
                self.addEffect(prevAbsEffect);
                self.setAbsorptionAmount(prevAbsAmount);
            }
        }

        // Comida Echada a Perder (Nivel 1): 5% de probabilidad de recibir Infestado por 15s (300 ticks)
        // No cuentan: Manzanas de oro, Manzanas de oro encantadas, Zanahorias doradas y cualquier alimento cocinado
        if (CursosActivos.isComidaEchada() && wasFood && !ruleta$esComidaExentaInfestado(consumed)) {
            if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
                self.addEffect(new MobEffectInstance(MobEffects.INFESTED, 300, 0));
            }
        }

        // Contaminación Cruzada: los alimentos crudos dan Hambre II y Veneno I
        if (CursosActivos.isContaminacionCruzada() && ruleta$esAlimentoCrudo(consumed)) {
            self.addEffect(new MobEffectInstance(MobEffects.HUNGER, 400, 1));
            self.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 0));
        }

        // Ceguera Abisal: la leche no puede disipar la Ceguera y Oscuridad mientras sigan activas
        if (CursosActivos.isCegueraAbisal() && consumed == Items.MILK_BUCKET && this.ruleta$cegueraAbisalExpiry > self.level().getGameTime()) {
            int remaining = (int) (this.ruleta$cegueraAbisalExpiry - self.level().getGameTime());
            self.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, remaining, 0, false, true, true));
            self.addEffect(new MobEffectInstance(MobEffects.DARKNESS, remaining, 0, false, true, true));
            if (self instanceof ServerPlayer sp) {
                sp.sendOverlayMessage(Component.literal("§8§l¡La Ceguera Abisal no puede disiparse con leche!").withStyle(ChatFormatting.DARK_RED));
            }
        }

        // Desierto Abrasador: el efecto de insolación se reinicia al beber agua / pociones o leche
        if (CursosActivos.isDesiertoAbrasador() && (consumed == Items.POTION || consumed == Items.MILK_BUCKET) && self instanceof Player player) {
            Ruleta_Hardcore.reiniciarInsolacion(player.getUUID());
        }
    }

    @Unique
    private static boolean ruleta$esComidaExentaInfestado(Item item) {
        return item == Items.GOLDEN_APPLE
                || item == Items.ENCHANTED_GOLDEN_APPLE
                || item == Items.GOLDEN_CARROT
                || item == Items.COOKED_BEEF
                || item == Items.COOKED_PORKCHOP
                || item == Items.COOKED_CHICKEN
                || item == Items.COOKED_MUTTON
                || item == Items.COOKED_RABBIT
                || item == Items.COOKED_COD
                || item == Items.COOKED_SALMON
                || item == Items.BAKED_POTATO
                || item == Items.DRIED_KELP
                || item == Items.BREAD
                || item == Items.COOKIE
                || item == Items.PUMPKIN_PIE
                || item == Items.MUSHROOM_STEW
                || item == Items.RABBIT_STEW
                || item == Items.BEETROOT_SOUP
                || item == Items.SUSPICIOUS_STEW;
    }

    @Unique
    private static boolean ruleta$esAlimentoCrudo(Item item) {
        return item == Items.BEEF
                || item == Items.PORKCHOP
                || item == Items.CHICKEN
                || item == Items.MUTTON
                || item == Items.RABBIT
                || item == Items.COD
                || item == Items.SALMON
                || item == Items.TROPICAL_FISH
                || item == Items.PUFFERFISH
                || item == Items.ROTTEN_FLESH
                || item == Items.POTATO
                || item == Items.POISONOUS_POTATO;
    }

    @Inject(method = "decreaseAirSupply", at = @At("RETURN"), cancellable = true)
    private void ruleta$sinOxigenoTripleAgotamiento(int currentSupply, CallbackInfoReturnable<Integer> cir) {
        if (!CursosActivos.isSinOxigeno()) {
            return;
        }
        if (!((Object) this instanceof Player)) {
            return;
        }
        int vanillaResult = cir.getReturnValueI();
        int diff = currentSupply - vanillaResult;
        if (diff > 0) {
            cir.setReturnValue(Math.max(-20, currentSupply - diff * 3));
        }
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void ruleta$ignorarArmaduraEnderPearl(DamageSource damageSource, float damage,
            CallbackInfoReturnable<Float> cir) {
        if (CursosActivos.isDanoColateral() && damageSource.is(DamageTypes.ENDER_PEARL)) {
            cir.setReturnValue(damage);
        }
        if (CursosActivos.isCaidaBrutal() && (Object) this instanceof Player && damageSource.is(DamageTypeTags.IS_FALL)) {
            cir.setReturnValue(damage);
        }
        if (CursosActivos.isEscupitajoMortal() && (Object) this instanceof Player
                && (damageSource.is(DamageTypes.SPIT) || damageSource.getDirectEntity() instanceof LlamaSpit)) {
            cir.setReturnValue(damage);
        }
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("HEAD"), cancellable = true)
    private void ruleta$ignorarEncantamientosArmaduraEnderPearl(DamageSource damageSource, float damage,
            CallbackInfoReturnable<Float> cir) {
        if (CursosActivos.isEscupitajoMortal() && (Object) this instanceof Player
                && (damageSource.is(DamageTypes.SPIT) || damageSource.getDirectEntity() instanceof LlamaSpit)) {
            cir.setReturnValue(damage);
            return;
        }
        if ((CursosActivos.isDanoColateral() && damageSource.is(DamageTypes.ENDER_PEARL))
                || (CursosActivos.isCaidaBrutal() && (Object) this instanceof Player && damageSource.is(DamageTypeTags.IS_FALL))) {
            LivingEntity self = (LivingEntity) (Object) this;
            if (self.hasEffect(MobEffects.RESISTANCE) && !damageSource.is(DamageTypeTags.BYPASSES_RESISTANCE)) {
                var effect = self.getEffect(MobEffects.RESISTANCE);
                if (effect != null) {
                    int factor = 25 - (effect.getAmplifier() + 1) * 5;
                    damage = Math.max((damage * factor) / 25.0f, 0.0f);
                }
            }
            cir.setReturnValue(damage);
        }
    }

    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearCorrerInventarioPesado(boolean sprinting, CallbackInfo ci) {
        if (sprinting && CursosActivos.isInventarioPesado() && (Object) this instanceof Player player
                && !player.isCreative() && !player.isSpectator() && Ruleta_Hardcore.tieneInventarioLleno(player)) {
            player.setSprinting(false);
            ci.cancel();
        }
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"), cancellable = true)
    private void ruleta$errorTotemico(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof Mob mob && mob instanceof CampeonCaosAccessor acc
                && acc.ruleta$getCampeonTier() == 4 && !acc.ruleta$isDoradoRevivido()
                && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && mob.level() instanceof ServerLevel sLvl) {
            acc.ruleta$setDoradoRevivido(true);
            Ruleta_Hardcore.activarRevivirDorado(mob, sLvl);
            cir.setReturnValue(true);
            return;
        }
        if (!CursosActivos.isErrorTotemico())
            return;
        if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;

        boolean failedAny = false;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = self.getItemInHand(hand);
            if (!held.has(DataComponents.DEATH_PROTECTION))
                continue;

            // 2% de probabilidad de fallo por cada tótem disponible
            if (ThreadLocalRandom.current().nextFloat() < 0.02f) {
                held.shrink(1);
                failedAny = true;
                self.level().playSound(null, self.getX(), self.getY(), self.getZ(),
                        SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 0.4f);
            } else {
                if (failedAny && self instanceof ServerPlayer sp) {
                    sp.sendSystemMessage(Component.literal(
                            "§e⚠ ¡Un tótem sufrió un §4ERROR TOTÉMICO§e, pero el tótem de tu otra mano te salvó!"));
                }
                return;
            }
        }

        if (failedAny) {
            if (self instanceof ServerPlayer sp) {
                sp.sendSystemMessage(Component.literal(
                        "§4§l☠ ¡ERROR TOTÉMICO! §cTu tótem de la inmortalidad ha fallado y no ha podido salvarte..."));
                if (sp.level().getServer() != null) {
                    sp.level().getServer().getPlayerList().broadcastSystemMessage(
                            Component.literal("§c☠ ¡El tótem de " + sp.getScoreboardName()
                                    + " sufrió un §4ERROR TOTÉMICO§c y falló!"),
                            false);
                }
            }
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void ruleta$totemInestable(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && CursosActivos.isTotemInestable() && (Object) this instanceof Player player) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
        }
    }

    // Creepers Escondidos (Nivel 3): no sueltan drops ni experiencia al morir
    @Inject(method = "dropAllDeathLoot", at = @At("HEAD"), cancellable = true)
    private void ruleta$cancelCreeperEscondidoLoot(ServerLevel level, DamageSource damageSource, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer sp) {
            Ruleta_Hardcore.removerCadenasVacio(sp);
        }
        if (self.entityTags().contains("creeper_escondido")) {
            ci.cancel();
            return;
        }
        if (CursosActivos.isAdiosGranjas()) {
            boolean golpeDirectoJugador = damageSource.getEntity() instanceof Player;
            boolean recienteJugador = (level.getGameTime() - this.ruleta$lastDirectPlayerHitTick) <= 100L;
            boolean muertePasiva = ruleta$esMuerteAmbientalOPasiva(damageSource);

            if (self instanceof IronGolem) {
                if (!(self instanceof ColosoRuinaAccessor col && col.ruleta$isColosoRuina())) {
                    self.skipDropExperience();
                    ci.cancel();
                }
                return;
            }
            if (self instanceof ZombifiedPiglin) {
                if (recienteJugador && (!muertePasiva || golpeDirectoJugador)) {
                    if (ThreadLocalRandom.current().nextBoolean()) {
                        self.spawnAtLocation(level, new ItemStack(Items.ROTTEN_FLESH, 1));
                    }
                } else {
                    self.skipDropExperience();
                }
                ci.cancel();
                return;
            }
            if (self instanceof Evoker) {
                if (!golpeDirectoJugador || muertePasiva || !Ruleta_Hardcore.puedeDropearTotemEvoker(level, self.blockPosition())) {
                    if (!recienteJugador || (muertePasiva && !golpeDirectoJugador)) {
                        self.skipDropExperience();
                    }
                    ci.cancel();
                }
                return;
            }
            if (self instanceof Monster || self instanceof Enemy) {
                if (self instanceof Silverfish) {
                    self.skipDropExperience();
                }
                if (!recienteJugador || (muertePasiva && !golpeDirectoJugador)) {
                    self.skipDropExperience();
                    ci.cancel();
                    return;
                }
            }
        }
        if (self instanceof Mob mob && mob instanceof CampeonCaosAccessor acc
                && acc.ruleta$getCampeonTier() > 0 && damageSource.getEntity() instanceof Player killer) {
            Ruleta_Hardcore.dropearLootCampeonCaos(mob, level, killer, acc.ruleta$getCampeonTier());
        }
    }

    @Inject(method = "shouldDropExperience", at = @At("HEAD"), cancellable = true)
    private void ruleta$cancelCreeperEscondidoXp(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.entityTags().contains("creeper_escondido")) {
            cir.setReturnValue(false);
            return;
        }
        if (CursosActivos.isAdiosGranjas() && self instanceof Silverfish) {
            cir.setReturnValue(false);
            return;
        }
        if (CursosActivos.isAdiosGranjas()
                && (self instanceof Monster || self instanceof Enemy)
                && self.level() instanceof ServerLevel serverLevel
                && (serverLevel.getGameTime() - this.ruleta$lastDirectPlayerHitTick) > 100L) {
            cir.setReturnValue(false);
        }
    }

    // Corrupción del Vacío (Nivel 6): anulación de armadura y absorción
    @Inject(method = "getArmorValue", at = @At("HEAD"), cancellable = true)
    private void ruleta$anularArmaduraCorrupcion(CallbackInfoReturnable<Integer> cir) {
        if (CursosActivos.isCorrupcionVacio() && this.ruleta$corrupcionVacioExpiry > ((LivingEntity) (Object) this).level().getGameTime()) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("HEAD"), cancellable = true)
    private void ruleta$anularAbsorcionCorrupcion(DamageSource damageSource, float damage, CallbackInfoReturnable<Float> cir) {
        if (CursosActivos.isCorrupcionVacio() && this.ruleta$corrupcionVacioExpiry > ((LivingEntity) (Object) this).level().getGameTime()) {
            cir.setReturnValue(damage);
        }
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("HEAD"), cancellable = true)
    private void ruleta$anularEncantamientosCorrupcion(DamageSource damageSource, float damage, CallbackInfoReturnable<Float> cir) {
        if (CursosActivos.isCorrupcionVacio() && this.ruleta$corrupcionVacioExpiry > ((LivingEntity) (Object) this).level().getGameTime()) {
            cir.setReturnValue(damage);
        }
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void ruleta$berserkerIgnorarMitadArmadura(DamageSource damageSource, float damage, CallbackInfoReturnable<Float> cir) {
        if (CursosActivos.isBerserker() && damageSource.getEntity() instanceof Vindicator vindicator
                && vindicator.entityTags().contains("berserker_equipado")) {
            float postArmor = cir.getReturnValueF();
            if (postArmor < damage) {
                cir.setReturnValue((damage + postArmor) * 0.5f);
            }
        } else if (damageSource.getEntity() instanceof CampeonCaosAccessor acc && acc.ruleta$getCampeonTier() == 5) {
            float postArmor = cir.getReturnValueF();
            if (postArmor < damage) {
                cir.setReturnValue(postArmor + (damage - postArmor) * 0.35f);
            }
        }
    }

    // Anomalía Gravitacional (Nivel 6): triplica el knockback en el End
    @ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double ruleta$triplicarKnockbackEnEnd(double strength) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer sp
                && (MomentoOguhServerManager.estaProtegidoEnSantuario(sp)
                    || MomentoOguhServerManager.estaEnDestierroOguh(sp)
                    || (BunkerOguhManager.isEventoRefugioActivo() && BunkerOguhManager.estaProtegidoEnBunker(sp)))) {
            return 0.0;
        }
        if (CursosActivos.isAnomaliaGravitacional() && self instanceof ServerPlayer
                && self.level().dimension().equals(Level.END)) {
            return strength * 3.0;
        }
        return strength;
    }

    // Anomalía Gravitacional (Nivel 6) y Mega Hoglin (Nivel 5): control de salto
    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void ruleta$anomaliaSalto(CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (CursosActivos.isMegaHoglin() && self instanceof ServerPlayer sp
                && Ruleta_Hardcore.estaDesestabilizadoHoglin(sp.getUUID(), sp.level().getGameTime())) {
            sp.sendSystemMessage(Component.literal("§c🐗 ¡Estás desestabilizado por el Mega Hoglin y no puedes saltar!"), true);
            ci.cancel();
            return;
        }
        if (CursosActivos.isAnomaliaGravitacional() && self instanceof ServerPlayer sp
                && sp.level().dimension().equals(Level.END)) {
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, true));
        }
    }

    @Inject(method = "canGlide", at = @At("HEAD"), cancellable = true)
    private void ruleta$bloquearPlaneoCieloHostil(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self instanceof ServerPlayer sp && Ruleta_Hardcore.tieneElytrasBloqueadasCieloHostil(sp.getUUID())) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "randomTeleport(DDDZLnet/minecraft/tags/TagKey;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$bloquearRandomTeleportTagBunker(
            double x,
            double y,
            double z,
            boolean showParticles,
            net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> validBlocks,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if ((Object) this instanceof ServerPlayer sp
                && sp.level() instanceof ServerLevel sLvl
                && BunkerOguhManager.debeBloquearTeletransporte(sp, sLvl, x, y, z)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "randomTeleport(DDDZLjava/util/function/Predicate;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void ruleta$bloquearRandomTeleportPredicateBunker(
            double x,
            double y,
            double z,
            boolean showParticles,
            java.util.function.Predicate<net.minecraft.world.level.block.state.BlockState> validBlock,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if ((Object) this instanceof ServerPlayer sp
                && sp.level() instanceof ServerLevel sLvl
                && BunkerOguhManager.debeBloquearTeletransporte(sp, sLvl, x, y, z)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "actuallyHurt", at = @At("HEAD"))
    private void ruleta$capturarHpCalizAntes(ServerLevel level, DamageSource damageSource, float amount, CallbackInfo ci) {
        if (CalizSangreManager.isActive()) {
            this.ruleta$calizHpAntes = ((LivingEntity) (Object) this).getHealth();
        } else {
            this.ruleta$calizHpAntes = -1.0f;
        }
    }

    @Inject(method = "actuallyHurt", at = @At("RETURN"))
    private void ruleta$registrarDanoCalizDespues(ServerLevel level, DamageSource damageSource, float amount, CallbackInfo ci) {
        if (this.ruleta$calizHpAntes > 0.0f) {
            float before = this.ruleta$calizHpAntes;
            this.ruleta$calizHpAntes = -1.0f;
            LivingEntity self = (LivingEntity) (Object) this;
            CalizSangreManager.registrarDanoValido(self, damageSource, before, self.getHealth());
        }
    }
}
