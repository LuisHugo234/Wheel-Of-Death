package com.luishugomod01;

import com.luishugomod01.entity.BleazeEntity;
import com.luishugomod01.entity.BleazeOrbeEntity;
import com.luishugomod01.entity.CarceleroCadenasEntity;
import com.luishugomod01.entity.DelfinTorpedoEntity;
import com.luishugomod01.entity.FrogzillaEntity;
import com.luishugomod01.entity.HombreRocaEntity;
import com.luishugomod01.entity.MimicEntity;
import com.luishugomod01.entity.ParasitoSculkEntity;
import com.luishugomod01.entity.PhantomPesadillaEntity;
import com.luishugomod01.entity.RocaProyectilEntity;
import com.luishugomod01.entity.ZoglinDemoledorEntity;
import com.luishugomod01.item.CadenaVacioItem;
import com.luishugomod01.item.CorazonDoradoItem;
import com.luishugomod01.item.CorazonRojoItem;
import com.luishugomod01.item.MaterialRuletaItem;
import com.luishugomod01.item.PastillaCorduraItem;
import com.luishugomod01.network.AbrirMenuAdminPayload;
import com.luishugomod01.network.AbrirMenuEstadoPayload;
import com.luishugomod01.network.AbrirMenuRevivirPayload;
import com.luishugomod01.network.AccionAdminPayload;
import com.luishugomod01.network.BloodMoonSyncPayload;
import com.luishugomod01.network.SombraParpadeanteSyncPayload;
import com.luishugomod01.network.ConejismoInvertSyncPayload;
import com.luishugomod01.network.FrogzillaDevourSyncPayload;
import com.luishugomod01.network.FrogzillaEscapeTapPayload;
import com.luishugomod01.network.GuardarConfigAdminPayload;
import com.luishugomod01.network.ImpactoEscudoPayload;
import com.luishugomod01.network.MomentoLugoAnuncioPayload;
import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.luishugomod01.network.SillasLocasSentarsePayload;
import com.luishugomod01.network.SillasLocasSyncPayload;
import com.luishugomod01.network.PescaTesorosLanzarPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.luishugomod01.network.ChoqueEsferasTurboPayload;
import com.luishugomod01.network.LugoDiceAccionPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import com.luishugomod01.network.SplashToonSyncPayload;
import com.luishugomod01.network.TicTacBoomSyncPayload;
import com.luishugomod01.network.MomentoOguhPayload;
import com.luishugomod01.network.MomentoOguhRetoSyncPayload;
import com.luishugomod01.network.MuerteFantasmaPayload;
import com.luishugomod01.network.OguhDestierroPayload;
import com.luishugomod01.network.OguhMeteoroPayload;
import com.luishugomod01.network.OguhSilencioSyncPayload;
import com.luishugomod01.network.CalizSangreOrbePayload;
import com.luishugomod01.network.CalizSangreSyncPayload;
import com.luishugomod01.network.ForjaOguhSyncPayload;
import com.luishugomod01.network.OguhCompletadoFeedbackPayload;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import com.luishugomod01.network.TornadosAbismoSyncPayload;
import com.luishugomod01.lugo.MomentoLugoSavedData;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.PremiosLugoManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import com.luishugomod01.oguh.MomentoOguhServerManager;
import com.luishugomod01.oguh.TipoMomentoOguh;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.oguh.caliz.CalizSangreManager;
import com.luishugomod01.oguh.diamante.FiebreDiamanteManager;
import com.luishugomod01.oguh.tornados.TornadosAbismoManager;
import com.luishugomod01.network.OndaSueloPayload;
import com.luishugomod01.network.ParasitoSculkKeyPayload;
import com.luishugomod01.network.ParasitoSculkSyncPayload;
import com.luishugomod01.network.RanaCamaraRollPayload;
import com.luishugomod01.network.RitualRevivirPayload;
import com.luishugomod01.network.RuletaAnimacionPayload;
import com.luishugomod01.network.SolicitarRevivirJugadorPayload;
import com.luishugomod01.network.SpectatorSwitchPayload;
import com.luishugomod01.network.SpectatorSyncPayload;
import com.luishugomod01.network.VidasJugadorPayload;
import com.luishugomod01.network.VidasSyncPayload;
import com.luishugomod01.ruleta.AntiRelogManager;
import com.luishugomod01.ruleta.CatalogoCastigos;
import com.luishugomod01.ruleta.CampeonCaosAccessor;
import com.luishugomod01.ruleta.ColosoRuinaAccessor;
import com.luishugomod01.ruleta.CreeperCustomAccessor;
import com.luishugomod01.ruleta.CursosActivos;
import com.luishugomod01.ruleta.GhastDemoniacoAccessor;
import com.luishugomod01.ruleta.NigromanteAccessor;
import com.luishugomod01.ruleta.NivelRuleta;
import com.luishugomod01.ruleta.PhantomRaptorAccessor;
import com.luishugomod01.ruleta.RuletaPersistencia;
import com.luishugomod01.ruleta.WallClimberAccessor;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import com.luishugomod01.vidas.VidasJugadorAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Unit;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.rabbit.Rabbit;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.breeze.Breeze;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.illager.Illusioner;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.entity.monster.piglin.PiglinBrute;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Ruleta_Hardcore implements ModInitializer {
    public static final String MOD_ID = "ruleta_hardcore";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ResourceKey<EntityType<?>> MIMIC_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "mimic")
    );

    public static final ResourceKey<Item> PASTILLA_CORDURA_KEY = ResourceKey.create(
            Registries.ITEM,
            Identifier.fromNamespaceAndPath(MOD_ID, "pastilla_cordura")
    );

    public static final Item PASTILLA_CORDURA = Registry.register(
            BuiltInRegistries.ITEM,
            PASTILLA_CORDURA_KEY,
            new PastillaCorduraItem(new Item.Properties()
                    .setId(PASTILLA_CORDURA_KEY)
                    .stacksTo(16)
                    .rarity(Rarity.UNCOMMON))
    );

    public static final ResourceKey<Item> NUCLEO_SLIME_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "nucleo_slime"));
    public static final Item NUCLEO_SLIME = Registry.register(
            BuiltInRegistries.ITEM, NUCLEO_SLIME_KEY,
            new MaterialRuletaItem(new Item.Properties().setId(NUCLEO_SLIME_KEY).stacksTo(64).rarity(Rarity.UNCOMMON),
                    "§aObtenido de Slimes Grandes §7(raro) §ao del Slime Gigante §7(garantizado).",
                    "§8Ingrediente para forjar Corazones de Vida.")
    );

    public static final ResourceKey<Item> COLMILLO_HOGLIN_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "colmillo_hoglin"));
    public static final Item COLMILLO_HOGLIN = Registry.register(
            BuiltInRegistries.ITEM, COLMILLO_HOGLIN_KEY,
            new MaterialRuletaItem(new Item.Properties().setId(COLMILLO_HOGLIN_KEY).stacksTo(64).rarity(Rarity.UNCOMMON),
                    "§eObtenido de Hoglins §7(raro) §eo del Mega Hoglin §7(garantizado).",
                    "§8Ingrediente para forjar Corazones de Vida.")
    );

    public static final ResourceKey<Item> ESENCIA_ENDERMITE_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "esencia_endermite"));
    public static final Item ESENCIA_ENDERMITE = Registry.register(
            BuiltInRegistries.ITEM, ESENCIA_ENDERMITE_KEY,
            new MaterialRuletaItem(new Item.Properties().setId(ESENCIA_ENDERMITE_KEY).stacksTo(64).rarity(Rarity.UNCOMMON),
                    "§dObtenido de Endermites §7(raro) §do del Giga-Endermite §7(garantizado).",
                    "§8Ingrediente para forjar Corazones de Vida.")
    );

    public static final ResourceKey<Item> CRISTAL_ENERGIA_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "cristal_energia"));
    public static final Item CRISTAL_ENERGIA = Registry.register(
            BuiltInRegistries.ITEM, CRISTAL_ENERGIA_KEY,
            new MaterialRuletaItem(new Item.Properties().setId(CRISTAL_ENERGIA_KEY).stacksTo(64).rarity(Rarity.RARE),
                    "§5Crafteable o drop de Breeze / Elder Guardian.",
                    "§8Catalizador esencial para Corazón Rojo y Dorado.")
    );

    public static final ResourceKey<Item> CORAZON_WARDEN_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "corazon_warden"));
    public static final Item CORAZON_WARDEN = Registry.register(
            BuiltInRegistries.ITEM, CORAZON_WARDEN_KEY,
            new MaterialRuletaItem(new Item.Properties().setId(CORAZON_WARDEN_KEY).stacksTo(16).rarity(Rarity.EPIC),
                    "§3Latido abisal obtenido al derrotar al Warden.",
                    "§8Ingrediente clave para forjar el §6Corazón Dorado§8.")
    );

    public static final ResourceKey<Item> CORAZON_ROJO_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "corazon_rojo"));
    public static final Item CORAZON_ROJO = Registry.register(
            BuiltInRegistries.ITEM, CORAZON_ROJO_KEY,
            new CorazonRojoItem(new Item.Properties().setId(CORAZON_ROJO_KEY).stacksTo(16).rarity(Rarity.RARE))
    );

    public static final ResourceKey<Item> CORAZON_DORADO_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "corazon_dorado"));
    public static final Item CORAZON_DORADO = Registry.register(
            BuiltInRegistries.ITEM, CORAZON_DORADO_KEY,
            new CorazonDoradoItem(new Item.Properties().setId(CORAZON_DORADO_KEY).stacksTo(1).rarity(Rarity.EPIC))
    );

    public static final ResourceKey<Item> CADENA_VACIO_KEY = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "cadena_vacio"));
    public static final Item CADENA_VACIO = Registry.register(
            BuiltInRegistries.ITEM, CADENA_VACIO_KEY,
            new CadenaVacioItem(new Item.Properties().setId(CADENA_VACIO_KEY).stacksTo(1).rarity(Rarity.EPIC))
    );

    public static final EntityType<MimicEntity> MIMIC = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            MIMIC_KEY,
            EntityType.Builder.of(MimicEntity::new, MobCategory.MONSTER)
                    .sized(0.88F, 0.88F)
                    .clientTrackingRange(10)
                    .build(MIMIC_KEY)
    );

    // --- Audios personalizados del Hombre Roca ---
    // Al arrojar la roca: reproduce aleatoriamente "Hoo-hoo-hoo!", "Bowling!" o "Luis Hugo!"
    public static final SoundEvent HOMBRE_ROCA_THROW_SOUND = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.throw"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.throw"))
    );

    // Al matar a un jugador: reproduce "Bye-bye!"
    public static final SoundEvent HOMBRE_ROCA_KILL_SOUND = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.kill"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.kill"))
    );

    // Al morir / ser derrotado el Hombre Roca: reproduce "Ohhhh"
    public static final SoundEvent HOMBRE_ROCA_DEATH_SOUND = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.death"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.death"))
    );

    // Sonido pasivo (cuando ronda por ahí / AFK): reproduce "Ho ho ho ho hoi"
    public static final SoundEvent HOMBRE_ROCA_AMBIENT_SOUND = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.ambient"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "entity.hombre_roca.ambient"))
    );

    public static final SoundEvent SONIDO_MOMENTO_LUGO_ANUNCIO = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "momento_lugo_anuncio"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "momento_lugo_anuncio"))
    );

    public static final SoundEvent SONIDO_OGUH_COMPLETADO = Registry.register(
            BuiltInRegistries.SOUND_EVENT,
            Identifier.fromNamespaceAndPath(MOD_ID, "oguh_completado"),
            SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(MOD_ID, "oguh_completado"))
    );

    public static final ResourceKey<EntityType<?>> HOMBRE_ROCA_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "hombre_roca")
    );

    public static final EntityType<HombreRocaEntity> HOMBRE_ROCA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            HOMBRE_ROCA_KEY,
            EntityType.Builder.of(HombreRocaEntity::new, MobCategory.MONSTER)
                    .sized(0.78F, 2.15F)
                    .clientTrackingRange(10)
                    .build(HOMBRE_ROCA_KEY)
    );

    public static final ResourceKey<EntityType<?>> ROCA_PROYECTIL_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "roca_proyectil")
    );

    public static final EntityType<RocaProyectilEntity> ROCA_PROYECTIL = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            ROCA_PROYECTIL_KEY,
            EntityType.Builder.<RocaProyectilEntity>of(RocaProyectilEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(ROCA_PROYECTIL_KEY)
    );

    public static final ResourceKey<EntityType<?>> FROGZILLA_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "frogzilla")
    );

    public static final EntityType<FrogzillaEntity> FROGZILLA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            FROGZILLA_KEY,
            EntityType.Builder.of(FrogzillaEntity::new, MobCategory.MONSTER)
                    .sized(2.1F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(2)
                    .build(FROGZILLA_KEY)
    );

    public static final ResourceKey<EntityType<?>> CARCELERO_CADENAS_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "carcelero_cadenas")
    );

    public static final EntityType<CarceleroCadenasEntity> CARCELERO_CADENAS = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            CARCELERO_CADENAS_KEY,
            EntityType.Builder.of(CarceleroCadenasEntity::new, MobCategory.MONSTER)
                    .sized(1.10F, 2.60F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(CARCELERO_CADENAS_KEY)
    );

    public static final ResourceKey<EntityType<?>> BLEAZE_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "bleaze")
    );

    public static final EntityType<BleazeEntity> BLEAZE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            BLEAZE_KEY,
            EntityType.Builder.of(BleazeEntity::new, MobCategory.MONSTER)
                    .sized(0.65F, 1.80F)
                    .eyeHeight(1.41F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(BLEAZE_KEY)
    );

    public static final ResourceKey<EntityType<?>> BLEAZE_ORBE_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "bleaze_orbe")
    );

    public static final EntityType<BleazeOrbeEntity> BLEAZE_ORBE = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            BLEAZE_ORBE_KEY,
            EntityType.Builder.<BleazeOrbeEntity>of(BleazeOrbeEntity::new, MobCategory.MISC)
                    .sized(0.55F, 0.55F)
                    .clientTrackingRange(8)
                    .updateInterval(10)
                    .build(BLEAZE_ORBE_KEY)
    );

    public static final ResourceKey<EntityType<?>> DELFIN_TORPEDO_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "delfin_torpedo")
    );

    public static final EntityType<DelfinTorpedoEntity> DELFIN_TORPEDO = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            DELFIN_TORPEDO_KEY,
            EntityType.Builder.of(DelfinTorpedoEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 0.65F)
                    .eyeHeight(0.32F)
                    .clientTrackingRange(10)
                    .build(DELFIN_TORPEDO_KEY)
    );

    public static final ResourceKey<EntityType<?>> ZOGLIN_DEMOLEDOR_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "zoglin_demoledor")
    );

    public static final EntityType<ZoglinDemoledorEntity> ZOGLIN_DEMOLEDOR = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            ZOGLIN_DEMOLEDOR_KEY,
            EntityType.Builder.of(ZoglinDemoledorEntity::new, MobCategory.MONSTER)
                    .sized(1.85F, 1.85F)
                    .eyeHeight(1.38F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(ZOGLIN_DEMOLEDOR_KEY)
    );

    public static final ResourceKey<EntityType<?>> PHANTOM_PESADILLA_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "phantom_pesadilla")
    );

    public static final EntityType<PhantomPesadillaEntity> PHANTOM_PESADILLA = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            PHANTOM_PESADILLA_KEY,
            EntityType.Builder.of(PhantomPesadillaEntity::new, MobCategory.MONSTER)
                    .sized(1.05F, 0.55F)
                    .eyeHeight(0.28F)
                    .clientTrackingRange(10)
                    .build(PHANTOM_PESADILLA_KEY)
    );

    public static final ResourceKey<EntityType<?>> PARASITO_SCULK_KEY = ResourceKey.create(
            Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "parasito_sculk")
    );

    public static final EntityType<ParasitoSculkEntity> PARASITO_SCULK = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            PARASITO_SCULK_KEY,
            EntityType.Builder.of(ParasitoSculkEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 0.55F)
                    .eyeHeight(0.30F)
                    .clientTrackingRange(10)
                    .build(PARASITO_SCULK_KEY)
    );

    public static final String[] MOBS_CUSTOM = new String[] {
            "mimic",
            "hombre_roca",
            "frogzilla",
            "coloso_ruina",
            "creeper_termonuclear",
            "creeper_atomico",
            "ghast_demoniaco",
            "creeper_antimateria",
            "creeper_cosmico",
            "creeper_fantasma",
            "creeper_avispon",
            "creeper_escondido",
            "mini_creeper",
            "el_verdugo",
            "mega_hoglin",
            "berserker",
            "nigromante_criptas",
            "colosal_fusion",
            "cazador_igneo",
            "intruso_calaverico",
            "giga_endermite",
            "phantom_alfa",
            "phantom_raptor",
            "slime_gigante",
            "cucco_salvaje",
            "apocalipsis_zombie",
            "pykete",
            "sombra_parpadeante",
            "campeon_carmesi",
            "campeon_toxico",
            "campeon_abisal",
            "campeon_dorado",
            "campeon_espectral",
            "carcelero_cadenas",
            "bleaze",
            "delfin_torpedo",
            "zoglin_demoledor",
            "phantom_oscuro",
            "phantom_explosivo",
            "phantom_somnifero",
            "parasito_sculk"
    };

    private static EntityType<?> CREEPER_TYPE_CACHE = null;
    private static EntityType<?> WARDEN_TYPE_CACHE = null;
    private static EntityType<?> WITHER_SKELETON_TYPE_CACHE = null;
    private static EntityType<?> ZOMBIE_NAUTILUS_TYPE_CACHE = null;
    private static EntityType<?> DOLPHIN_TYPE_CACHE = null;
    private static EntityType<?> ENDERMITE_TYPE_CACHE = null;
    private static EntityType<?> ENDERMAN_TYPE_CACHE = null;
    private static EntityType<?> PHANTOM_TYPE_CACHE = null;
    private static EntityType<?> STRAY_TYPE_CACHE = null;
    private static EntityType<?> WITCH_TYPE_CACHE = null;
    private static EntityType<?> BAT_TYPE_CACHE = null;
    private static EntityType<?> BREEZE_TYPE_CACHE = null;
    private static EntityType<?> ILLUSIONER_TYPE_CACHE = null;
    private static EntityType<?> CREAKING_TYPE_CACHE = null;
    private static EntityType<?> LIGHTNING_BOLT_TYPE_CACHE = null;
    private static EntityType<?> MAGMA_CUBE_TYPE_CACHE = null;

    private static final Map<UUID, Integer> TICKS_EXPOSICION_NIEVE = new HashMap<>();
    private static final Map<UUID, Integer> TICKS_INSOLACION_DESIERTO = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_EXPLOSION_MINERIA = new HashMap<>();
    private static final Map<UUID, Integer> TICKS_OSCURIDAD_PARANOIA = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_PARANOIA_NOTIFICACION = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_ONDA_PHANTOM_ALFA = new HashMap<>();
    private static final Map<UUID, Integer> TICKS_AVISO_RAYO = new HashMap<>();
    private static final Map<UUID, Integer> RAYOS_IMPACTADOS = new HashMap<>();
    private static final Map<UUID, Integer> BLOQUEO_ESCUDO_BLEAZE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_AVISO_ESCUDO_BLEAZE = new HashMap<>();
    private static final Map<UUID, Integer> BLOQUEO_ELYTRA_CIELO_HOSTIL = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<UUID, java.util.Deque<Long>> HISTORIAL_COHETES_CIELO_HOSTIL = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> JUGADORES_SUELO_PREVIO = new HashMap<>();
    private static final Map<UUID, Long> DESESTABILIZACION_HOGLIN_EXPIRY = new HashMap<>();
    private static final Map<UUID, Boolean> COLOSAL_SUELO_PREVIO = new HashMap<>();
    private static final Map<UUID, Integer> TEMPERATURA_CREEPER_TERMONUCLEAR = new HashMap<>();
    private static final Map<UUID, ServerBossEvent> BOSS_BARS_ACTIVOS = new HashMap<>();
    private static final Map<UUID, ItemStack> ESQUELETO_ARCO_ORIGINAL = new HashMap<>();
    private static final Set<UUID> ESQUELETO_EVALUADO_MELEE = new HashSet<>();
    private static final Map<UUID, Long> ULTIMA_INVOCACION_BRUJA = new HashMap<>();
    private record RaptoPhantom(UUID phantomId, double targetY, long expiryTick) {}
    private static final Map<UUID, RaptoPhantom> RAPTOS_PHANTOM = new HashMap<>();
    private record ArrastrePykete(UUID drownedId, double destinoX, double destinoY, double destinoZ, int ticksRestantes) {}
    private static final Map<UUID, ArrastrePykete> ARRASTRES_PYKETE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_GRITO_ENDERMAN = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_PARPADEO_SOMBRA = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_GRITO_PRIMAL_JUGADOR = new HashMap<>();
    private static final Map<UUID, Integer> SOMBRA_TARGET_SYNC_JUGADOR = new HashMap<>();
    private static final Map<UUID, Boolean> SOMBRA_SILENCIO_SYNC_JUGADOR = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_PULSO_SOMBRA_JUGADOR = new HashMap<>();
    private static final int MAX_COFRES_MIMIC_EVALUADOS = 8192;
    private static final Set<GlobalPos> COFRES_MIMIC_EVALUADOS = new HashSet<>();
    private static final Map<UUID, Integer> CORDURA_JUGADOR = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_BAJADA_CORDURA = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_SONIDO_CORDURA = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_ALUCINACION_CORDURA = new HashMap<>();
    private static final Map<UUID, UUID> ESCUDO_REFLEJANTE_BRUJA = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_AURA_BRUJA_REFLEJANTE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_PISOTON_RAVAGER = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_CHILLIDO_MURCIELAGO = new HashMap<>();
    private static final Map<UUID, Boolean> SLIME_GIGANTE_EN_AIRE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMA_ONDA_SLIME_GIGANTE = new HashMap<>();
    private static final Map<Integer, Integer> BARCOS_ACIDOS_SEGUNDOS = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_GIRO_VERDUGO = new HashMap<>();
    private static final Map<UUID, Integer> VERDUGO_GIRO_WINDUP = new HashMap<>();
    private static final Map<Integer, Integer> COLOSO_SEGUNDO_PULSO = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_ANILLO_NIGROMANTE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_PARPADEO_ENDERMITE = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_SALTO_BERSERKER = new HashMap<>();
    private static final Map<UUID, Long> BERSERKER_SALTO_ACTIVO = new HashMap<>();
    private static final Map<BlockPos, Long> ULTIMO_IMPUESTO_SANGRE = new HashMap<>();

    private record HieloTemporal(ServerLevel level, BlockPos pos, BlockState prevState, long expiryTick) {}
    private static final Map<net.minecraft.core.GlobalPos, HieloTemporal> HIELO_TEMPORAL_NIGROMANTE = new HashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Long, Long> EVOKER_TOTEM_CHUNK_COOLDOWN = new java.util.concurrent.ConcurrentHashMap<>();

    public static final int DESCANSO_MAX_TICKS = 48000;
    private static final Map<UUID, Integer> DESCANSO_PESADILLAS = new HashMap<>();
    private static final Map<UUID, Integer> TICKS_CAMA_PESADILLAS = new HashMap<>();
    private static final Set<UUID> AVISO_50_PESADILLAS = new HashSet<>();
    private static final Set<UUID> AVISO_0_PESADILLAS = new HashSet<>();
    private static final Map<UUID, Integer> COOLDOWN_OLEADA_PESADILLAS = new HashMap<>();
    private static final Map<UUID, Long> BLOQUEO_SPRINT_SOMNIFERO = new HashMap<>();

    public static boolean puedeDropearTotemEvoker(ServerLevel level, BlockPos pos) {
        long chunkKey = ((long) (pos.getX() >> 4) & 0xFFFFFFFFL) | (((long) (pos.getZ() >> 4) & 0xFFFFFFFFL) << 32);
        long now = level.getGameTime();
        Long last = EVOKER_TOTEM_CHUNK_COOLDOWN.get(chunkKey);
        if (last != null && (now - last) < 12000L) {
            return false;
        }
        EVOKER_TOTEM_CHUNK_COOLDOWN.put(chunkKey, now);
        return true;
    }

    public static int[] obtenerSlotsMochilaMaldita(UUID uuid) {
        List<Integer> pool = new ArrayList<>(27);
        for (int i = 9; i <= 35; i++) {
            pool.add(i);
        }
        long seed = uuid.getMostSignificantBits() ^ uuid.getLeastSignificantBits() ^ 0x52554C45544136L;
        java.util.Collections.shuffle(pool, new java.util.Random(seed));
        int[] res = new int[6];
        for (int i = 0; i < 6; i++) {
            res[i] = pool.get(i);
        }
        return res;
    }

    public static void aplicarMochilaMaldita(ServerPlayer sp) {
        if (sp == null || !CursosActivos.isMochilaMaldita()) {
            return;
        }
        GameType gm = sp.gameMode.getGameModeForPlayer();
        if (gm == GameType.CREATIVE || gm == GameType.SPECTATOR) {
            return;
        }
        int[] bloqueados = obtenerSlotsMochilaMaldita(sp.getUUID());
        Set<Integer> setBloqueados = new HashSet<>();
        for (int s : bloqueados) {
            setBloqueados.add(s);
        }
        var inv = sp.getInventory();
        boolean changed = false;

        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (!setBloqueados.contains(i) && inv.getItem(i).is(CADENA_VACIO)) {
                inv.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu != null && sp.containerMenu.getCarried().is(CADENA_VACIO)) {
            sp.containerMenu.setCarried(ItemStack.EMPTY);
            changed = true;
        }

        for (int slotIdx : bloqueados) {
            ItemStack actual = inv.getItem(slotIdx);
            if (!actual.is(CADENA_VACIO)) {
                if (!actual.isEmpty()) {
                    ItemStack copy = actual.copy();
                    inv.setItem(slotIdx, ItemStack.EMPTY);
                    boolean movido = false;
                    for (int j = 0; j <= 35; j++) {
                        if (setBloqueados.contains(j)) continue;
                        if (inv.getItem(j).isEmpty()) {
                            inv.setItem(j, copy);
                            movido = true;
                            break;
                        }
                    }
                    if (!movido) {
                        sp.drop(copy, false, net.minecraft.util.Prediction.SERVER_ONLY);
                    }
                }
                inv.setItem(slotIdx, new ItemStack(CADENA_VACIO));
                changed = true;
            }
        }

        if (changed) {
            sp.inventoryMenu.broadcastChanges();
        }
    }

    public static void removerCadenasVacio(ServerPlayer sp) {
        if (sp == null) return;
        var inv = sp.getInventory();
        boolean changed = false;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(CADENA_VACIO)) {
                inv.setItem(i, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu != null && sp.containerMenu.getCarried().is(CADENA_VACIO)) {
            sp.containerMenu.setCarried(ItemStack.EMPTY);
            changed = true;
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
        }
    }

    public static void aplicarMochilaMalditaATodos(MinecraftServer srv) {
        if (srv == null || !CursosActivos.isMochilaMaldita()) return;
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            aplicarMochilaMaldita(sp);
        }
    }

    public static void limpiarCadenasVacioTodos(MinecraftServer srv) {
        if (srv == null) return;
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            removerCadenasVacio(sp);
        }
    }

    public static boolean esElegibleCampeonCaos(Mob mob) {
        if (mob == null || !(mob instanceof net.minecraft.world.entity.monster.Enemy)) {
            return false;
        }
        if (mob instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
                || mob instanceof net.minecraft.world.entity.boss.wither.WitherBoss
                || mob instanceof net.minecraft.world.entity.monster.warden.Warden
                || mob instanceof FrogzillaEntity
                || mob instanceof MimicEntity
                || mob instanceof HombreRocaEntity
                || mob instanceof CarceleroCadenasEntity
                || mob instanceof BleazeEntity
                || mob instanceof DelfinTorpedoEntity
                || mob instanceof ZoglinDemoledorEntity
                || mob instanceof PhantomPesadillaEntity
                || mob instanceof ParasitoSculkEntity
                || mob instanceof ElderGuardian) {
            return false;
        }
        if (mob instanceof ColosoRuinaAccessor col && col.ruleta$isColosoRuina()) {
            return false;
        }
        if (mob instanceof GhastDemoniacoAccessor gh && gh.ruleta$isGhastDemoniaco()) {
            return false;
        }
        if (mob instanceof NigromanteAccessor nig && nig.ruleta$isNigromante()) {
            return false;
        }
        for (String tag : mob.entityTags()) {
            if (tag.startsWith("oguh_") || tag.startsWith("evento_oguh")
                    || tag.equals("alucinacion_cordura") || tag.equals("pesadilla_materializada")
                    || tag.equals("coloso_ruina") || tag.equals("ghast_demoniaco")
                    || tag.equals("nigromante_criptas") || tag.equals("creeper_termonuclear")
                    || tag.equals("creeper_cosmico") || tag.equals("creeper_antimateria")
                    || tag.equals("creeper_fantasma") || tag.equals("creeper_atomico")
                    || tag.equals("creeper_avispon") || tag.equals("creeper_escondido")
                    || tag.equals("mini_multicreeper")) {
                return false;
            }
        }
        return true;
    }

    public static void intentarSpawnearCarcelero(ServerLevel level, Mob spawnerMob) {
        if (!CursosActivos.isCarceleroDeCadenas() || level == null || spawnerMob == null) {
            return;
        }
        if (!(spawnerMob instanceof net.minecraft.world.entity.monster.Enemy)) {
            return;
        }
        boolean valido = false;
        if (level.dimension().equals(Level.OVERWORLD)) {
            long dayTime = ((level.getOverworldClockTime() % 24000L) + 24000L) % 24000L;
            if (dayTime >= 12500L && dayTime <= 23500L) {
                valido = true;
            }
        }
        var sm = level.structureManager();
        BlockPos pos = spawnerMob.blockPosition();
        if (!valido && level.dimension().equals(Level.OVERWORLD)) {
            if (sm.getStructureWithPieceAt(pos, h -> h.is(net.minecraft.world.level.levelgen.structure.BuiltinStructures.STRONGHOLD)).isValid()) {
                valido = true;
            }
        } else if (!valido && level.dimension().equals(Level.NETHER)) {
            if (sm.getStructureWithPieceAt(pos, h -> h.is(net.minecraft.world.level.levelgen.structure.BuiltinStructures.FORTRESS)
                    || h.is(net.minecraft.world.level.levelgen.structure.BuiltinStructures.BASTION_REMNANT)).isValid()) {
                valido = true;
            }
        }
        if (!valido || ThreadLocalRandom.current().nextFloat() >= 0.02F) {
            return;
        }
        var cercanos = level.getEntitiesOfClass(CarceleroCadenasEntity.class, spawnerMob.getBoundingBox().inflate(48.0), Entity::isAlive);
        if (!cercanos.isEmpty()) {
            return;
        }
        CarceleroCadenasEntity carcelero = CARCELERO_CADENAS.create(level, EntitySpawnReason.NATURAL);
        if (carcelero != null) {
            carcelero.snapTo(spawnerMob.getX(), spawnerMob.getY(), spawnerMob.getZ(), spawnerMob.getYRot(), 0.0F);
            level.addFreshEntity(carcelero);
        }
    }

    public static void intentarSpawnearParasitoSculk(ServerLevel level, Mob spawnerMob) {
        if (!CursosActivos.isParasitoSculk() || level == null || spawnerMob == null) {
            return;
        }
        if (!(spawnerMob instanceof net.minecraft.world.entity.monster.Enemy)) {
            return;
        }
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        long dayTime = ((level.getOverworldClockTime() % 24000L) + 24000L) % 24000L;
        if (dayTime < 12500L || dayTime > 23500L) {
            return;
        }
        BlockPos pos = spawnerMob.blockPosition();
        if (level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, pos) > 7) {
            return;
        }
        if (ThreadLocalRandom.current().nextFloat() >= 0.04F) {
            return;
        }
        var cercanos = level.getEntitiesOfClass(ParasitoSculkEntity.class, spawnerMob.getBoundingBox().inflate(64.0), Entity::isAlive);
        if (cercanos.size() >= 2) {
            return;
        }
        ParasitoSculkEntity parasito = PARASITO_SCULK.create(level, EntitySpawnReason.NATURAL);
        if (parasito != null) {
            parasito.snapTo(spawnerMob.getX(), spawnerMob.getY(), spawnerMob.getZ(), spawnerMob.getYRot(), 0.0F);
            level.addFreshEntity(parasito);
        }
    }

    public static void intentarSpawnearZoglinDemoledor(ServerLevel level, Mob spawnerMob) {
        if (!CursosActivos.isZoglinDemoledor() || level == null || spawnerMob == null) {
            return;
        }
        if (!(spawnerMob instanceof net.minecraft.world.entity.monster.Enemy)) {
            return;
        }
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return;
        }
        long dayTime = ((level.getOverworldClockTime() % 24000L) + 24000L) % 24000L;
        boolean validoTiempo = (dayTime >= 12500L && dayTime <= 23500L) || level.isThundering();
        if (!validoTiempo) {
            return;
        }
        var biome = level.getBiome(spawnerMob.blockPosition());
        boolean biomaSalvaje = biome.is(net.minecraft.world.level.biome.Biomes.DARK_FOREST)
                || biome.is(net.minecraft.world.level.biome.Biomes.SWAMP)
                || biome.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP)
                || biome.is(net.minecraft.world.level.biome.Biomes.OLD_GROWTH_PINE_TAIGA)
                || biome.is(net.minecraft.world.level.biome.Biomes.OLD_GROWTH_SPRUCE_TAIGA)
                || biome.is(net.minecraft.world.level.biome.Biomes.BADLANDS)
                || biome.is(net.minecraft.world.level.biome.Biomes.ERODED_BADLANDS)
                || biome.is(net.minecraft.world.level.biome.Biomes.WOODED_BADLANDS);
        if (!biomaSalvaje || ThreadLocalRandom.current().nextFloat() >= 0.025F) {
            return;
        }
        var cercanos = level.getEntitiesOfClass(ZoglinDemoledorEntity.class, spawnerMob.getBoundingBox().inflate(96.0), Entity::isAlive);
        if (!cercanos.isEmpty()) {
            return;
        }
        ZoglinDemoledorEntity zoglin = ZOGLIN_DEMOLEDOR.create(level, EntitySpawnReason.NATURAL);
        if (zoglin != null) {
            zoglin.snapTo(spawnerMob.getX(), spawnerMob.getY(), spawnerMob.getZ(), spawnerMob.getYRot(), 0.0F);
            level.addFreshEntity(zoglin);
        }
    }

    public static byte sortearTierCampeonCaos() {
        int roll = ThreadLocalRandom.current().nextInt(100);
        if (roll < 28) return 1;
        if (roll < 52) return 2;
        if (roll < 74) return 3;
        if (roll < 88) return 4;
        return 5;
    }

    public static void configurarCampeonCaos(Mob mob, byte tier) {
        if (mob == null || tier < 1 || tier > 5) return;
        if (mob instanceof CampeonCaosAccessor acc) {
            acc.ruleta$setCampeonTier(tier);
        }
        mob.addTag("campeon_caos");
        var scaleAttr = mob.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(scaleAttr.getBaseValue() * 1.25);
        }
        var hpAttr = mob.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            double nuevaHp = Math.max(80.0, hpAttr.getBaseValue() * 2.5);
            hpAttr.setBaseValue(nuevaHp);
            mob.setHealth((float) nuevaHp);
        }
        var dmgAttr = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 1.55);
        }
        var armorAttr = mob.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(armorAttr.getBaseValue() + 10.0);
        }
        var kbAttr = mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(Math.min(1.0, kbAttr.getBaseValue() + 0.60));
        }
        if (tier == 5) {
            var spdAttr = mob.getAttribute(Attributes.MOVEMENT_SPEED);
            if (spdAttr != null) {
                spdAttr.setBaseValue(spdAttr.getBaseValue() * 1.40);
            }
        }
    }

    public static void tickCampeonCaos(Mob mob, ServerLevel level, byte tier) {
        if (mob == null || !mob.isAlive() || !(mob instanceof CampeonCaosAccessor acc)) {
            return;
        }
        long now = level.getGameTime();
        if (now % 9 == 0) {
            int colorRgb = switch (tier) {
                case 1 -> 0xFF2E38;
                case 2 -> 0x39FF14;
                case 3 -> 0xA23BFF;
                case 4 -> 0xFFD000;
                case 5 -> 0x6CEEFF;
                default -> 0xFFFFFF;
            };
            level.sendParticles(
                    new net.minecraft.core.particles.DustParticleOptions(colorRgb, 0.65F),
                    mob.getX(), mob.getY() + 0.15, mob.getZ(),
                    1, 0.30, 0.12, 0.30, 0.01
            );
        }

        if (!(mob.getTarget() instanceof ServerPlayer target) || !target.isAlive() || target.isSpectator()) {
            return;
        }

        if (tier == 3 && (now - acc.ruleta$getUltimoHabilidadCampeonTick()) >= 120L) {
            acc.ruleta$setUltimoHabilidadCampeonTick(now);
            double distSq = mob.distanceToSqr(target);
            if (distSq <= 64.0) {
                Vec3 cur = target.getDeltaMovement();
                target.setDeltaMovement(cur.x, 1.15, cur.z);
                target.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(target));
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + 0.5, target.getZ(), 18, 0.3, 0.4, 0.3, 0.12);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SHULKER_TELEPORT, SoundSource.HOSTILE, 1.0f, 0.7f);
            } else if (distSq <= 576.0) {
                Vec3 pull = mob.position().subtract(target.position()).normalize().scale(1.45);
                target.setDeltaMovement(pull.x, Math.max(0.38, pull.y + 0.3), pull.z);
                target.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(target));
                level.sendParticles(ParticleTypes.PORTAL, target.getX(), target.getY() + 1.0, target.getZ(), 20, 0.3, 0.5, 0.3, 0.15);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 0.6f);
            }
        } else if (tier == 5) {
            if (now <= acc.ruleta$getFaseIntangibleHastaTick()) {
                mob.setInvisible(true);
            } else {
                if (mob.isInvisible() && !mob.hasEffect(MobEffects.INVISIBILITY)) {
                    mob.setInvisible(false);
                }
                if ((now - acc.ruleta$getUltimoHabilidadCampeonTick()) >= 140L) {
                    acc.ruleta$setUltimoHabilidadCampeonTick(now);
                    acc.ruleta$setFaseIntangibleHastaTick(now + 40L);
                    Vec3 look = target.getLookAngle();
                    Vec3 behind = target.position().subtract(new Vec3(look.x, 0.0, look.z).normalize().scale(2.2));
                    mob.teleportTo(behind.x, target.getY(), behind.z);
                    level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 18, 0.35, 0.5, 0.35, 0.05);
                    level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 1.1f, 1.4f);
                }
            }
        }
    }

    public static void activarRevivirDorado(Mob mob, ServerLevel level) {
        mob.setHealth(Math.max(1.0f, mob.getMaxHealth() * 0.75f));
        mob.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 2400, 1));
        mob.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 1));
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, mob.getX(), mob.getY() + 1.0, mob.getZ(), 45, 0.6, 0.8, 0.6, 0.35);
        level.playSound(null, mob.getX(), mob.getY(), mob.getZ(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.5f, 1.0f);
        for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, mob.getBoundingBox().inflate(7.0))) {
            if (sp.isAlive() && !sp.isSpectator()) {
                Vec3 push = sp.position().subtract(mob.position());
                double len = Math.max(0.1, push.horizontalDistance());
                sp.setDeltaMovement(push.x / len * 1.4, 0.55, push.z / len * 1.4);
                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
            }
        }
    }

    public static void dropearLootCampeonCaos(Mob mob, ServerLevel level, Player killer, byte tier) {
        if (mob == null || level == null || killer == null) return;
        int baseXp = mob.getExperienceReward(level, killer);
        if (baseXp > 0) {
            ExperienceOrb.award(level, mob.position(), baseXp * 4);
        }
        var rng = ThreadLocalRandom.current();
        switch (tier) {
            case 1 -> {
                int totems = rng.nextFloat() < 0.35f ? 2 : 1;
                for (int i = 0; i < totems; i++) {
                    mob.spawnAtLocation(level, new ItemStack(Items.TOTEM_OF_UNDYING));
                }
                mob.spawnAtLocation(level, new ItemStack(Items.GOLDEN_APPLE, 2 + rng.nextInt(3)));
            }
            case 2 -> {
                var enchRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
                int choice = rng.nextInt(6);
                var key = switch (choice) {
                    case 0 -> Enchantments.MENDING;
                    case 1 -> Enchantments.PROTECTION;
                    case 2 -> Enchantments.SHARPNESS;
                    case 3 -> Enchantments.UNBREAKING;
                    case 4 -> Enchantments.LOOTING;
                    default -> Enchantments.EFFICIENCY;
                };
                int lvl = switch (choice) {
                    case 0 -> 1;
                    case 1 -> 4;
                    case 2, 5 -> 5;
                    default -> 3;
                };
                ItemStack book = EnchantmentHelper.createBook(new EnchantmentInstance(enchRegistry.getOrThrow(key), lvl));
                mob.spawnAtLocation(level, book);
                mob.spawnAtLocation(level, new ItemStack(Items.DIAMOND, 3 + rng.nextInt(3)));
                mob.spawnAtLocation(level, new ItemStack(Items.EXPERIENCE_BOTTLE, 6));
            }
            case 3 -> {
                if (rng.nextFloat() < 0.40f) {
                    mob.spawnAtLocation(level, new ItemStack(Items.NETHERITE_INGOT, 1));
                } else {
                    mob.spawnAtLocation(level, new ItemStack(Items.ANCIENT_DEBRIS, 2 + rng.nextInt(2)));
                }
                if (rng.nextFloat() < 0.30f) {
                    mob.spawnAtLocation(level, new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1));
                }
            }
            case 4 -> {
                mob.spawnAtLocation(level, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
                if (rng.nextFloat() < 0.45f) {
                    mob.spawnAtLocation(level, new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                }
            }
            case 5 -> {
                mob.spawnAtLocation(level, new ItemStack(Items.TOTEM_OF_UNDYING, 2));
                float bonus = rng.nextFloat();
                if (bonus < 0.15f) {
                    mob.spawnAtLocation(level, new ItemStack(Items.NETHER_STAR, 1));
                } else if (bonus < 0.40f) {
                    mob.spawnAtLocation(level, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 1));
                }
            }
        }
    }

    public record VorticeAntimateria(ServerLevel level, double x, double y, double z, long tickFin) {}
    private static final List<VorticeAntimateria> VORTICES_ANTIMATERIA = new ArrayList<>();

    public static Map<UUID, Integer> getRayosImpactados() {
        return RAYOS_IMPACTADOS;
    }

    public static Map<UUID, Integer> getBloqueoEscudoBleaze() {
        return BLOQUEO_ESCUDO_BLEAZE;
    }

    public static Map<UUID, Integer> getDescansoPesadillas() {
        return DESCANSO_PESADILLAS;
    }

    public static Map<UUID, Integer> getCorduraJugador() {
        return CORDURA_JUGADOR;
    }

    public static void purgarEstadosExpirados(MinecraftServer server, long currentTick) {
        if (server == null) {
            return;
        }
        long now = server.overworld().getGameTime();
        DESESTABILIZACION_HOGLIN_EXPIRY.entrySet().removeIf(e -> e.getValue() <= now);
        BLOQUEO_SPRINT_SOMNIFERO.entrySet().removeIf(e -> e.getValue() <= now);
        ULTIMO_GRITO_PRIMAL_JUGADOR.entrySet().removeIf(e -> now - e.getValue() >= 900L);
        ULTIMA_PARANOIA_NOTIFICACION.entrySet().removeIf(e -> now - e.getValue() >= 800L);
        TICKS_INSOLACION_DESIERTO.entrySet().removeIf(e -> e.getValue() <= 0);
        TICKS_EXPOSICION_NIEVE.entrySet().removeIf(e -> e.getValue() <= 0);
        TICKS_OSCURIDAD_PARANOIA.entrySet().removeIf(e -> e.getValue() <= 0);
        SOMBRA_TARGET_SYNC_JUGADOR.entrySet().removeIf(e -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(e.getKey());
            return sp == null || sp.hasDisconnected();
        });
        SOMBRA_SILENCIO_SYNC_JUGADOR.entrySet().removeIf(e -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(e.getKey());
            return sp == null || sp.hasDisconnected();
        });
        ULTIMO_PULSO_SOMBRA_JUGADOR.entrySet().removeIf(e -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(e.getKey());
            return sp == null || sp.hasDisconnected();
        });
    }

    public static int getDescansoPct(UUID id) {
        if (!CursosActivos.isPesadillas() || id == null) {
            return -1;
        }
        int ticks = Math.clamp(DESCANSO_PESADILLAS.getOrDefault(id, DESCANSO_MAX_TICKS), 0, DESCANSO_MAX_TICKS);
        return Math.round((ticks * 100.0F) / (float) DESCANSO_MAX_TICKS);
    }

    public static void reiniciarDescansoJugador(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID id = player.getUUID();
        DESCANSO_PESADILLAS.put(id, DESCANSO_MAX_TICKS);
        TICKS_CAMA_PESADILLAS.remove(id);
        AVISO_50_PESADILLAS.remove(id);
        AVISO_0_PESADILLAS.remove(id);
        COOLDOWN_OLEADA_PESADILLAS.remove(id);
        sincronizarEstadoPeligrosJugador(player);
    }

    public static void inicializarFlagsDescansoCargado(UUID id, int ticks) {
        if (id == null) {
            return;
        }
        int pct = Math.round((Math.clamp(ticks, 0, DESCANSO_MAX_TICKS) * 100.0F) / (float) DESCANSO_MAX_TICKS);
        if (pct <= 50) {
            AVISO_50_PESADILLAS.add(id);
        }
        if (ticks <= 0) {
            AVISO_0_PESADILLAS.add(id);
        }
    }

    public static void bloquearSprintSomnifero(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) {
            return;
        }
        long expiry = player.level().getGameTime() + ticks;
        BLOQUEO_SPRINT_SOMNIFERO.put(player.getUUID(), expiry);
        player.setSprinting(false);
    }

    public static boolean esEscudo(ItemStack stack) {
        return !stack.isEmpty() && (stack.is(Items.SHIELD) || stack.has(net.minecraft.core.component.DataComponents.BLOCKS_ATTACKS));
    }

    public static boolean tieneEscudoBloqueadoBleaze(Player player) {
        return player != null && BLOQUEO_ESCUDO_BLEAZE.getOrDefault(player.getUUID(), 0) > 0;
    }

    public static int getTicksBloqueoEscudoBleaze(UUID uuid) {
        return BLOQUEO_ESCUDO_BLEAZE.getOrDefault(uuid, 0);
    }

    public static void aplicarCooldownEscudoBleaze(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) return;
        player.getCooldowns().addCooldown(Items.SHIELD.getDefaultInstance(), ticks);
        if (esEscudo(player.getMainHandItem())) {
            player.getCooldowns().addCooldown(player.getMainHandItem(), ticks);
        }
        if (esEscudo(player.getOffhandItem())) {
            player.getCooldowns().addCooldown(player.getOffhandItem(), ticks);
        }
    }

    public static void activarBloqueoEscudoBleaze(ServerPlayer player, int ticks) {
        if (player == null || ticks <= 0) return;
        BLOQUEO_ESCUDO_BLEAZE.put(player.getUUID(), ticks);
        if (esEscudo(player.getUseItem())) {
            player.stopUsingItem();
        }
        aplicarCooldownEscudoBleaze(player, ticks);
        if (player.level().getServer() != null) {
            RuletaPersistencia.guardar(player.level().getServer());
        }
    }

    public static boolean tieneElytrasBloqueadasCieloHostil(UUID uuid) {
        return uuid != null && BLOQUEO_ELYTRA_CIELO_HOSTIL.getOrDefault(uuid, 0) > 0;
    }

    public static void deshabilitarElytrasCieloHostil(ServerPlayer sp, int ticks) {
        if (sp == null || ticks <= 0 || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        BLOQUEO_ELYTRA_CIELO_HOSTIL.put(sp.getUUID(), Math.max(ticks, BLOQUEO_ELYTRA_CIELO_HOSTIL.getOrDefault(sp.getUUID(), 0)));
        if (sp.isFallFlying()) {
            sp.stopFallFlying();
        }
        sp.getCooldowns().addCooldown(Items.ELYTRA.getDefaultInstance(), ticks);
        if (sp.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, sp.getX(), sp.getY() + 1.0, sp.getZ(), 10, 0.35, 0.35, 0.35, 0.03);
            serverLevel.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 8, 0.3, 0.3, 0.3, 0.04);
            serverLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.9F, 0.85F);
        }
    }

    private static void intentarSpawnDelfinTorpedo(ServerLevel level, ServerPlayer player) {
        var cercanos = level.getEntitiesOfClass(DelfinTorpedoEntity.class, player.getBoundingBox().inflate(64.0), Entity::isAlive);
        if (cercanos.size() >= 3) {
            return;
        }
        if (ThreadLocalRandom.current().nextFloat() >= 0.22F) {
            return;
        }
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double dist = 16.0 + ThreadLocalRandom.current().nextDouble() * 22.0;
            int sx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int sz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            int sy = Math.clamp((int) Math.floor(player.getY()) + ThreadLocalRandom.current().nextInt(-6, 5), level.getMinY() + 2, level.getMaxY() - 2);
            BlockPos pos = new BlockPos(sx, sy, sz);
            var biome = level.getBiome(pos);
            boolean esOceanoORio = biome.is(net.minecraft.tags.BiomeTags.IS_OCEAN)
                    || biome.is(net.minecraft.tags.BiomeTags.IS_DEEP_OCEAN)
                    || biome.is(net.minecraft.tags.BiomeTags.IS_RIVER);
            if (!esOceanoORio) {
                continue;
            }
            if (!level.getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                    || !level.getFluidState(pos.below()).is(net.minecraft.tags.FluidTags.WATER)) {
                continue;
            }
            DelfinTorpedoEntity delfin = DELFIN_TORPEDO.create(level, EntitySpawnReason.NATURAL);
            if (delfin != null) {
                delfin.snapTo(sx + 0.5, sy + 0.2, sz + 0.5, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(delfin);
                return;
            }
        }
    }

    private static void intentarSpawnBleaze(ServerLevel level, ServerPlayer player) {
        var cercanos = level.getEntitiesOfClass(BleazeEntity.class, player.getBoundingBox().inflate(80.0), Entity::isAlive);
        if (cercanos.size() >= 2) {
            return;
        }
        boolean cercaEndCity = level.structureManager()
                .getStructureWithPieceAt(player.blockPosition(), h -> h.is(net.minecraft.world.level.levelgen.structure.BuiltinStructures.END_CITY))
                .isValid();
        if (!cercaEndCity) {
            BlockPos base = player.blockPosition();
            for (int i = 0; i < 12; i++) {
                int ox = base.getX() + ThreadLocalRandom.current().nextInt(-24, 25);
                int oz = base.getZ() + ThreadLocalRandom.current().nextInt(-24, 25);
                int oy = Math.clamp(base.getY() + ThreadLocalRandom.current().nextInt(-10, 16), level.getMinY() + 1, level.getMaxY() - 2);
                var st = level.getBlockState(new BlockPos(ox, oy, oz));
                if (st.is(Blocks.PURPUR_BLOCK) || st.is(Blocks.PURPUR_PILLAR) || st.is(Blocks.END_STONE_BRICKS)) {
                    cercaEndCity = true;
                    break;
                }
            }
        }
        float chance = cercaEndCity ? 0.14F : 0.03F;
        if (ThreadLocalRandom.current().nextFloat() >= chance) {
            return;
        }
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double dist = 18.0 + ThreadLocalRandom.current().nextDouble() * 22.0;
            int sx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int sz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            if ((double) sx * sx + (double) sz * sz <= 700.0 * 700.0) {
                continue;
            }
            int sy = ThreadLocalRandom.current().nextInt(50, 96);
            BlockPos spawnPos = new BlockPos(sx, sy, sz);
            if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above())) {
                continue;
            }
            if (!BleazeEntity.estaSobreVacio(level, spawnPos)) {
                continue;
            }
            BleazeEntity bleaze = BLEAZE.create(level, EntitySpawnReason.NATURAL);
            if (bleaze != null) {
                bleaze.snapTo(sx + 0.5, sy, sz + 0.5, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
                level.addFreshEntity(bleaze);
                return;
            }
        }
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Ruleta Hardcore inicializada correctamente.");

        FabricDefaultAttributeRegistry.register(MIMIC, MimicEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(HOMBRE_ROCA, HombreRocaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(FROGZILLA, FrogzillaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CARCELERO_CADENAS, CarceleroCadenasEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(BLEAZE, BleazeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(DELFIN_TORPEDO, DelfinTorpedoEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ZOGLIN_DEMOLEDOR, ZoglinDemoledorEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PHANTOM_PESADILLA, PhantomPesadillaEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(PARASITO_SCULK, ParasitoSculkEntity.createAttributes());

        PayloadTypeRegistry.clientboundPlay().register(RuletaAnimacionPayload.TYPE, RuletaAnimacionPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MuerteFantasmaPayload.TYPE, MuerteFantasmaPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BloodMoonSyncPayload.TYPE, BloodMoonSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SombraParpadeanteSyncPayload.TYPE, SombraParpadeanteSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AbrirMenuAdminPayload.TYPE, AbrirMenuAdminPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AbrirMenuEstadoPayload.TYPE, AbrirMenuEstadoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(VidasSyncPayload.TYPE, VidasSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(VidasJugadorPayload.TYPE, VidasJugadorPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RitualRevivirPayload.TYPE, RitualRevivirPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(AbrirMenuRevivirPayload.TYPE, AbrirMenuRevivirPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(FrogzillaDevourSyncPayload.TYPE, FrogzillaDevourSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(RanaCamaraRollPayload.TYPE, RanaCamaraRollPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OndaSueloPayload.TYPE, OndaSueloPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ImpactoEscudoPayload.TYPE, ImpactoEscudoPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MomentoOguhPayload.TYPE, MomentoOguhPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MomentoOguhRetoSyncPayload.TYPE, MomentoOguhRetoSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OguhMeteoroPayload.TYPE, OguhMeteoroPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OguhSilencioSyncPayload.TYPE, OguhSilencioSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OguhDestierroPayload.TYPE, OguhDestierroPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SupernovaOguhSyncPayload.TYPE, SupernovaOguhSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TornadosAbismoSyncPayload.TYPE, TornadosAbismoSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CalizSangreSyncPayload.TYPE, CalizSangreSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(CalizSangreOrbePayload.TYPE, CalizSangreOrbePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(OguhCompletadoFeedbackPayload.TYPE, OguhCompletadoFeedbackPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ForjaOguhSyncPayload.TYPE, ForjaOguhSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SpectatorSyncPayload.TYPE, SpectatorSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ConejismoInvertSyncPayload.TYPE, ConejismoInvertSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ParasitoSculkSyncPayload.TYPE, ParasitoSculkSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MomentoLugoHudPayload.TYPE, MomentoLugoHudPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MomentoLugoBriefingPayload.TYPE, MomentoLugoBriefingPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(MomentoLugoAnuncioPayload.TYPE, MomentoLugoAnuncioPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(TicTacBoomSyncPayload.TYPE, TicTacBoomSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ConstruirMemoriaSyncPayload.TYPE, ConstruirMemoriaSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SplashToonSyncPayload.TYPE, SplashToonSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PaginasMortalesSyncPayload.TYPE, PaginasMortalesSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LugoDiceSyncPayload.TYPE, LugoDiceSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(LugoDiceAccionPayload.TYPE, LugoDiceAccionPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(BarridoInfernalSyncPayload.TYPE, BarridoInfernalSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ChoqueEsferasSyncPayload.TYPE, ChoqueEsferasSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ChoqueEsferasTurboPayload.TYPE, ChoqueEsferasTurboPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SillasLocasSyncPayload.TYPE, SillasLocasSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SillasLocasSentarsePayload.TYPE, SillasLocasSentarsePayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(PescaTesorosSyncPayload.TYPE, PescaTesorosSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(PescaTesorosLanzarPayload.TYPE, PescaTesorosLanzarPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(GuardarConfigAdminPayload.TYPE, GuardarConfigAdminPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AccionAdminPayload.TYPE, AccionAdminPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SolicitarRevivirJugadorPayload.TYPE, SolicitarRevivirJugadorPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(FrogzillaEscapeTapPayload.TYPE, FrogzillaEscapeTapPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ParasitoSculkKeyPayload.TYPE, ParasitoSculkKeyPayload.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SpectatorSwitchPayload.TYPE, SpectatorSwitchPayload.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(ParasitoSculkKeyPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> ParasitoSculkEntity.procesarTeclaQte(player, payload.keyIndex()));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(LugoDiceAccionPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> MomentoLugoServerManager.manejarAccionLugoDice(srv, player, payload.bandera()));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(ChoqueEsferasTurboPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> MomentoLugoServerManager.manejarTurboChoqueEsferas(srv, player, payload.dirX(), payload.dirZ()));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(SillasLocasSentarsePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> MomentoLugoServerManager.manejarSentarseSillasLocas(srv, player));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(PescaTesorosLanzarPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> MomentoLugoServerManager.manejarLanzamientoPescaTesoros(srv, player, payload.power01(), payload.aimYawDeg()));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(SpectatorSwitchPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> ControlledSpectatorServerManager.cambiarObjetivo(player, srv, payload.delta()));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(FrogzillaEscapeTapPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv != null) {
                srv.execute(() -> FrogzillaEntity.registrarPulsacionEscape(player));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(SolicitarRevivirJugadorPayload.TYPE, (payload, context) -> {
            ServerPlayer invocador = context.player();
            MinecraftServer srv = invocador.level().getServer();
            if (srv == null) {
                return;
            }
            srv.execute(() -> procesarSolicitudRevivirJugador(invocador, payload.objetivoUuid(), payload.manoPrincipal()));
        });

        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(
                net.minecraft.world.item.CreativeModeTabs.INGREDIENTS
        ).register(entries -> {
            entries.accept(NUCLEO_SLIME);
            entries.accept(COLMILLO_HOGLIN);
            entries.accept(ESENCIA_ENDERMITE);
            entries.accept(CRISTAL_ENERGIA);
            entries.accept(CORAZON_WARDEN);
        });
        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(
                net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES
        ).register(entries -> {
            entries.accept(PASTILLA_CORDURA);
            entries.accept(CORAZON_ROJO);
            entries.accept(CORAZON_DORADO);
        });

        ServerPlayNetworking.registerGlobalReceiver(GuardarConfigAdminPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv == null || !esAdministrador(player, srv)) {
                return;
            }
            srv.execute(() -> {
                aplicarConfiguracionAdmin(srv, payload.ruletaAutomatica(), payload.vidasIniciales(), payload.aplicarAJugadoresActuales());
            });
        });

        ServerPlayNetworking.registerGlobalReceiver(AccionAdminPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            MinecraftServer srv = player.level().getServer();
            if (srv == null || !esAdministrador(player, srv)) {
                return;
            }
            srv.execute(() -> {
                switch (payload.accion()) {
                    case "girar" -> ejecutarGiroAleatorio(player.createCommandSourceStack());
                    case "ver_estado" -> ServerPlayNetworking.send(player, new AbrirMenuEstadoPayload(
                            CursosActivos.obtenerMaldicionesActivasDetalladas(),
                            CursosActivos.isBloodMoonActive(),
                            CursosActivos.isEclipseActive()
                    ));
                    case "bloodmoon_toggle" -> {
                        boolean nuevoEstado = !CursosActivos.isBloodMoonActive();
                        CursosActivos.setBloodMoonActive(nuevoEstado);
                        if (nuevoEstado) {
                            CursosActivos.setUltimoDiaBloodMoon(srv.overworld().getOverworldClockTime() / 24000L);
                        }
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        player.sendSystemMessage(Component.literal(
                                nuevoEstado
                                        ? "§4[PermaRuleta] §c¡Evento de Luna de Sangre iniciado desde el panel!"
                                        : "§e[PermaRuleta] Evento de Luna de Sangre detenido."
                        ));
                    }
                    case "eclipse_toggle" -> {
                        boolean nuevoEstado = !CursosActivos.isEclipseActive();
                        CursosActivos.setEclipseActive(nuevoEstado);
                        if (nuevoEstado) {
                            CursosActivos.setUltimoDiaEclipse(srv.overworld().getOverworldClockTime() / 24000L);
                        }
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        player.sendSystemMessage(Component.literal(
                                nuevoEstado
                                        ? "§5[PermaRuleta] §d¡Evento de Eclipse Solar iniciado desde el panel!"
                                        : "§e[PermaRuleta] Evento de Eclipse Solar detenido."
                        ));
                    }
                    default -> {}
                }
            });
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            RuletaPersistencia.cargar(server);
            MomentoLugoSavedData.cargar(server);
            MomentoOguhServerManager.onServerStarted(server);
            ControlledSpectatorServerManager.onServerStarted(server);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            restaurarTodoHieloTemporal();
            limpiarBossBars();
            proximoTickGiroAutomaticoPermitido = 0L;
            MomentoLugoServerManager.detenerYRestaurarSeguro(server);
            MomentoLugoSavedData.guardar(server);
            MomentoOguhServerManager.onServerStopping(server);
            ControlledSpectatorServerManager.onServerStopping(server);
            RuletaPersistencia.guardar(server);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> limpiarEstadoEnMemoria());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("ruleta")
                .then(Commands.literal("girar")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> ejecutarGiroAleatorio(ctx.getSource()))
                    .then(Commands.literal("1").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_1)))
                    .then(Commands.literal("2").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_2)))
                    .then(Commands.literal("3").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_3)))
                    .then(Commands.literal("4").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_4)))
                    .then(Commands.literal("5").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_5)))
                    .then(Commands.literal("6").executes(ctx -> ejecutarGiroNivel(ctx.getSource(), NivelRuleta.NIVEL_6)))
                    .then(Commands.literal("momento_oguh").executes(ctx -> ejecutarMomentoOguhAleatorio(ctx.getSource())))
                    .then(Commands.literal("Momento_Oguh").executes(ctx -> ejecutarMomentoOguhAleatorio(ctx.getSource())))
                    .then(Commands.literal("momento_lugo").executes(ctx -> ejecutarMomentoLugoSorpresa(ctx.getSource())))
                    .then(Commands.literal("Momento_Lugo").executes(ctx -> ejecutarMomentoLugoSorpresa(ctx.getSource()))))
                .then(Commands.literal("activar")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("creepersperla").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creepersperla")))
                    .then(Commands.literal("fuegofatuo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "fuegofatuo")))
                    .then(Commands.literal("apocalipsis").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "apocalipsis")))
                    .then(Commands.literal("wardens").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "wardens")))
                    .then(Commands.literal("cuevastenebrosas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cuevastenebrosas")))
                    .then(Commands.literal("comidaechada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "comidaechada")))
                    .then(Commands.literal("cuccossalvajes").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cuccossalvajes")))
                    .then(Commands.literal("cadaverespisados").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cadaverespisados")))
                    .then(Commands.literal("vacaexplosiva").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "vacaexplosiva")))
                    .then(Commands.literal("corrientesaereas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "corrientesaereas")))
                    .then(Commands.literal("invasionazul").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "invasionazul")))
                    .then(Commands.literal("speedpers").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "speedpers")))
                    .then(Commands.literal("filomortal").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "filomortal")))
                    .then(Commands.literal("muerteespinosa").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "muerteespinosa")))
                    .then(Commands.literal("cucarachaplateada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cucarachaplateada")))
                    .then(Commands.literal("abejasasesinas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "abejasasesinas")))
                    .then(Commands.literal("cargapesada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cargapesada")))
                    .then(Commands.literal("vexgrandes").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "vexgrandes")))
                    .then(Commands.literal("resistenciafisica").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "resistenciafisica")))
                    .then(Commands.literal("escudopesado").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "escudopesado")))
                    .then(Commands.literal("wingardiumleviosa").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "wingardiumleviosa")))
                    .then(Commands.literal("lavaactiva").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "lavaactiva")))
                    .then(Commands.literal("webones").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "webones")))
                    .then(Commands.literal("mineriainestable").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "mineriainestable")))
                    .then(Commands.literal("errortotemico").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "errortotemico")))
                    .then(Commands.literal("artesmaritimos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "artesmaritimos")))
                    .then(Commands.literal("boogiewoogie").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "boogiewoogie")))
                    .then(Commands.literal("energiaposeica").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "energiaposeica")))
                    .then(Commands.literal("infestacionminera").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "infestacionminera")))
                    .then(Commands.literal("muerteinstantanea").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "muerteinstantanea")))
                    .then(Commands.literal("manzanaregeneradora").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "manzanaregeneradora")))
                    .then(Commands.literal("magmacontacto").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "magmacontacto")))
                    .then(Commands.literal("contaminacioncruzada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "contaminacioncruzada")))
                    .then(Commands.literal("sinoxigeno").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "sinoxigeno")))
                    .then(Commands.literal("fallamecanica").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "fallamecanica")))
                    .then(Commands.literal("adivinaquien").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "adivinaquien")))
                    .then(Commands.literal("danocolateral").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "danocolateral")))
                    .then(Commands.literal("ultrafundido").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "ultrafundido")))
                    .then(Commands.literal("contaminacion").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "contaminacion")))
                    .then(Commands.literal("congelacionprofunda").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "congelacionprofunda")))
                    .then(Commands.literal("escopeta").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "escopeta")))
                    .then(Commands.literal("reydeloprofundo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "reydeloprofundo")))
                    .then(Commands.literal("desiertoabrasador").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "desiertoabrasador")))
                    .then(Commands.literal("paranoianocturna").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "paranoianocturna")))
                    .then(Commands.literal("intrusoscalavericos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "intrusoscalavericos")))
                    .then(Commands.literal("spiderman").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "spiderman")))
                    .then(Commands.literal("enderghast").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "enderghast")))
                    .then(Commands.literal("kaboom").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "kaboom")))
                    .then(Commands.literal("ataqueslimes").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "ataqueslimes")))
                    .then(Commands.literal("gigaendermite").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "gigaendermite")))
                    .then(Commands.literal("megahoglin").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "megahoglin")))
                    .then(Commands.literal("creepersescondidos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creepersescondidos")))
                    .then(Commands.literal("creepercosmico").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creepercosmico")))
                    .then(Commands.literal("torbellinoigneo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "torbellinoigneo")))
                    .then(Commands.literal("phantomalfa").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "phantomalfa")))
                    .then(Commands.literal("cegueraabisal").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cegueraabisal")))
                    .then(Commands.literal("permadeath").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "permadeath")))
                    .then(Commands.literal("apocalipsis6").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "apocalipsis6")))
                    .then(Commands.literal("lunasangre").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "lunasangre")))
                    .then(Commands.literal("monturaacuatica").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "monturaacuatica")))
                    .then(Commands.literal("eclipsesolar").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "eclipsesolar")))
                    .then(Commands.literal("elverdugo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "elverdugo")))
                    .then(Commands.literal("maresacidos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "maresacidos")))
                    .then(Commands.literal("parecequevallover").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "parecequevallover")))
                    .then(Commands.literal("tensionmuscular").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "tensionmuscular")))
                    .then(Commands.literal("falladimensional").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "falladimensional")))
                    .then(Commands.literal("anomaliagravitacional").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "anomaliagravitacional")))
                    .then(Commands.literal("corrupcionvacio").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "corrupcionvacio")))
                    .then(Commands.literal("refuerzospodridos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "refuerzospodridos")))
                    .then(Commands.literal("maldicionyunque").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "maldicionyunque")))
                    .then(Commands.literal("inventariopesado").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "inventariopesado")))
                    .then(Commands.literal("caidabrutal").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "caidabrutal")))
                    .then(Commands.literal("ojosenlaoscuridad").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "ojosenlaoscuridad")))
                    .then(Commands.literal("telaranaalfallo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "telaranaalfallo")))
                    .then(Commands.literal("brujareflejante").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "brujareflejante")))
                    .then(Commands.literal("pykete").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "pykete")))
                    .then(Commands.literal("fragmentacionhelada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "fragmentacionhelada")))
                    .then(Commands.literal("multicreeper").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "multicreeper")))
                    .then(Commands.literal("creeperantimateria").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creeperantimateria")))
                    .then(Commands.literal("gritoprimal").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "gritoprimal")))
                    .then(Commands.literal("comopedro").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "comopedro")))
                    .then(Commands.literal("creeperavispon").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creeperavispon")))
                    .then(Commands.literal("colosalfusion").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "colosalfusion")))
                    .then(Commands.literal("cazadorigneo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cazadorigneo")))
                    .then(Commands.literal("sombraparpadeante").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "sombraparpadeante")))
                    .then(Commands.literal("berserker").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "berserker")))
                    .then(Commands.literal("nigromantecriptas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "nigromantecriptas")))
                    .then(Commands.literal("creeperfantasma").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creeperfantasma")))
                    .then(Commands.literal("creepertermonuclear").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "creepertermonuclear")))
                    .then(Commands.literal("colosoruina").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "colosoruina")))
                    .then(Commands.literal("hombreroca").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "hombreroca")))
                    .then(Commands.literal("escupitajomortal").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "escupitajomortal")))
                    .then(Commands.literal("camellosfuriosos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "camellosfuriosos")))
                    .then(Commands.literal("toteminestable").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "toteminestable")))
                    .then(Commands.literal("supermurcielago").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "supermurcielago")))
                    .then(Commands.literal("cordura").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cordura")))
                    .then(Commands.literal("mimic").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "mimic")))
                    .then(Commands.literal("esqueletosconespada").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "esqueletosconespada")))
                    .then(Commands.literal("brujasnigromantes").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "brujasnigromantes")))
                    .then(Commands.literal("phantomsraptores").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "phantomsraptores")))
                    .then(Commands.literal("travesurasranicas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "travesurasranicas")))
                    .then(Commands.literal("frogzilla").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "frogzilla")))
                    .then(Commands.literal("conejismo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "conejismo")))
                    .then(Commands.literal("techocidio").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "techocidio")))
                    .then(Commands.literal("plagafungica").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "plagafungica")))
                    .then(Commands.literal("impuestodesangre").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "impuestodesangre")))
                    .then(Commands.literal("intolerancialactea").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "intolerancialactea")))
                    .then(Commands.literal("ghastsdemoniacos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "ghastsdemoniacos")))
                    .then(Commands.literal("adiosgranjas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "adiosgranjas")))
                    .then(Commands.literal("delfinestorpedo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "delfinestorpedo")))
                    .then(Commands.literal("mochilamaldita").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "mochilamaldita")))
                    .then(Commands.literal("campeonesdelcaos").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "campeonesdelcaos")))
                    .then(Commands.literal("carcelerodecadenas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "carcelerodecadenas")))
                    .then(Commands.literal("bleaze").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "bleaze")))
                    .then(Commands.literal("cielohostil").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "cielohostil")))
                    .then(Commands.literal("pesadillas").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "pesadillas")))
                    .then(Commands.literal("senordeladesolacion").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "senordeladesolacion")))
                    .then(Commands.literal("eldragondelabismo").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "eldragondelabismo")))
                    .then(Commands.literal("parasitosculk").executes(ctx -> ejecutarActivacionDirecta(ctx.getSource(), "parasitosculk")))
                    .then(construirSubcomandoActivarMomentoOguh("momento_oguh"))
                    .then(construirSubcomandoActivarMomentoOguh("Momento_Oguh"))
                    .then(construirSubcomandoActivarMomentoLugo("momento_lugo"))
                    .then(construirSubcomandoActivarMomentoLugo("Momento_Lugo")))
                .then(Commands.literal("participo")
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayerOrException();
                        return MomentoLugoServerManager.inscribirJugador(sp, ctx.getSource().getServer());
                    }))
                .then(Commands.literal("espectear")
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayerOrException();
                        return MomentoLugoServerManager.alternarEspecteo(sp, ctx.getSource().getServer());
                    }))
                .then(Commands.literal("reclamar")
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayerOrException();
                        return PremiosLugoManager.reclamarPremio(sp, ctx.getSource().getServer());
                    }))
                .then(Commands.literal("bloodmoon")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("iniciar").executes(ctx -> {
                        var srv = ctx.getSource().getServer();
                        long dayTime = ((srv.overworld().getOverworldClockTime() % 24000L) + 24000L) % 24000L;
                        if (dayTime < 12000L || dayTime >= 23000L) {
                            ctx.getSource().sendFailure(Component.literal("§c[PermaRuleta] Es de día (tick " + dayTime + "). Usa primero /time set 12500 para iniciar la noche de Luna de Sangre."));
                            return 0;
                        }
                        CursosActivos.setBloodMoonActive(true);
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        ctx.getSource().sendSuccess(() -> Component.literal("§4[PermaRuleta] §c¡Evento de Luna de Sangre forzado para esta noche!"), true);
                        return 1;
                    }))
                    .then(Commands.literal("detener").executes(ctx -> {
                        var srv = ctx.getSource().getServer();
                        CursosActivos.setBloodMoonActive(false);
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Evento de Luna de Sangre detenido."), true);
                        return 1;
                    })))
                .then(Commands.literal("eclipse")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("iniciar").executes(ctx -> {
                        var srv = ctx.getSource().getServer();
                        long dayTime = ((srv.overworld().getOverworldClockTime() % 24000L) + 24000L) % 24000L;
                        if (dayTime >= 12000L) {
                            ctx.getSource().sendFailure(Component.literal("§c[PermaRuleta] Es de noche (tick " + dayTime + "). Usa primero /time set 1000 para iniciar el Eclipse Solar."));
                            return 0;
                        }
                        CursosActivos.setEclipseActive(true);
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        ctx.getSource().sendSuccess(() -> Component.literal("§5[PermaRuleta] §d¡Evento de Eclipse Solar forzado para este día!"), true);
                        return 1;
                    }))
                    .then(Commands.literal("detener").executes(ctx -> {
                        var srv = ctx.getSource().getServer();
                        CursosActivos.setEclipseActive(false);
                        RuletaPersistencia.guardar(srv);
                        sincronizarLunaSangreClientes(srv);
                        ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Evento de Eclipse Solar detenido."), true);
                        return 1;
                    })))
                .then(Commands.literal("estado").executes(ctx -> {
                    var source = ctx.getSource();
                    ServerPlayer sp = source.getPlayer();
                    if (sp != null) {
                        var lista = CursosActivos.obtenerMaldicionesActivasDetalladas();
                        boolean bloodMoon = CursosActivos.isBloodMoonActive();
                        boolean eclipse = CursosActivos.isEclipseActive();
                        ServerPlayNetworking.send(sp, new AbrirMenuEstadoPayload(lista, bloodMoon, eclipse));
                    } else {
                        if (!CursosActivos.hayMaldicionesActivas() && !CursosActivos.isBloodMoonActive() && !CursosActivos.isEclipseActive()) {
                            source.sendSuccess(() -> Component.literal("§a[PermaRuleta] No hay ninguna maldición activa en el mundo."), false);
                        } else {
                            source.sendSuccess(() -> Component.literal("§6§l[PermaRuleta] Maldiciones activas:"), false);
                            for (Component c : CursosActivos.obtenerMensajesMaldicionesActivas()) {
                                source.sendSuccess(() -> c, false);
                            }
                            if (CursosActivos.isBloodMoonActive()) {
                                source.sendSuccess(() -> Component.literal("  §4§l☾ ESTADO ACTUAL:§c ¡LUNA DE SANGRE EN CURSO ESTA NOCHE!"), false);
                            }
                            if (CursosActivos.isEclipseActive()) {
                                source.sendSuccess(() -> Component.literal("  §5§l☼ ESTADO ACTUAL:§d ¡ECLIPSE SOLAR EN CURSO ESTE DÍA!"), false);
                            }
                        }
                    }
                    return 1;
                }))
                .then(Commands.literal("config")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayer();
                        if (sp != null) {
                            ServerPlayNetworking.send(sp, crearAbrirMenuAdminPayload());
                        } else {
                            String modo = CursosActivos.isRuletaAutomatica() ? "AUTOMÁTICO" : "MANUAL";
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "[PermaRuleta] Config actual: Modo=" + modo + ", VidasIniciales=" + CursosActivos.getVidasIniciales()
                                            + " | Usa: /ruleta config modo <auto|manual> o /ruleta config vidas <1-20>"), false);
                        }
                        return 1;
                    })
                    .then(Commands.literal("modo")
                        .then(Commands.literal("auto").executes(ctx -> {
                            aplicarConfiguracionAdmin(ctx.getSource().getServer(), true, CursosActivos.getVidasIniciales(), false);
                            return 1;
                        }))
                        .then(Commands.literal("manual").executes(ctx -> {
                            aplicarConfiguracionAdmin(ctx.getSource().getServer(), false, CursosActivos.getVidasIniciales(), false);
                            return 1;
                        })))
                    .then(Commands.literal("vidas")
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 20))
                            .executes(ctx -> {
                                int cant = IntegerArgumentType.getInteger(ctx, "cantidad");
                                aplicarConfiguracionAdmin(ctx.getSource().getServer(), CursosActivos.isRuletaAutomatica(), cant, false);
                                return 1;
                            })
                            .then(Commands.literal("aplicar_todos").executes(ctx -> {
                                int cant = IntegerArgumentType.getInteger(ctx, "cantidad");
                                aplicarConfiguracionAdmin(ctx.getSource().getServer(), CursosActivos.isRuletaAutomatica(), cant, true);
                                return 1;
                            })))))
                .then(Commands.literal("cordura")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.argument("porcentaje", IntegerArgumentType.integer(0, 100))
                        .executes(ctx -> {
                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                            int pct = IntegerArgumentType.getInteger(ctx, "porcentaje");
                            return ejecutarSetCordura(ctx.getSource(), sp, pct);
                        })
                        .then(Commands.argument("jugador", EntityArgument.player())
                            .executes(ctx -> {
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "jugador");
                                int pct = IntegerArgumentType.getInteger(ctx, "porcentaje");
                                return ejecutarSetCordura(ctx.getSource(), target, pct);
                            }))))
                .then(Commands.literal("descanso")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.argument("objetivo", EntityArgument.player())
                        .then(Commands.argument("porcentaje", IntegerArgumentType.integer(0, 100))
                            .executes(ctx -> {
                                ServerPlayer target = EntityArgument.getPlayer(ctx, "objetivo");
                                int pct = IntegerArgumentType.getInteger(ctx, "porcentaje");
                                return ejecutarSetDescanso(ctx.getSource(), target, pct);
                            }))))
                .then(Commands.literal("vidas")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.literal("agregar")
                        .then(Commands.argument("jugador", EntityArgument.player())
                            .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 20))
                                .executes(ctx -> ejecutarAgregarVidas(
                                        ctx.getSource(),
                                        EntityArgument.getPlayer(ctx, "jugador"),
                                        IntegerArgumentType.getInteger(ctx, "cantidad")
                                )))))
                    .then(Commands.literal("quitar")
                        .then(Commands.argument("jugador", EntityArgument.player())
                            .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, 20))
                                .executes(ctx -> ejecutarAgregarVidas(
                                        ctx.getSource(),
                                        EntityArgument.getPlayer(ctx, "jugador"),
                                        -IntegerArgumentType.getInteger(ctx, "cantidad")
                                ))))))
                .then(Commands.literal("limpiar")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> {
                        var srv = ctx.getSource().getServer();
                        CursosActivos.limpiar();
                        CatalogoCastigos.reiniciar();
                        RuletaPersistencia.limpiar(srv);
                        VORTICES_ANTIMATERIA.clear();
                        DESESTABILIZACION_HOGLIN_EXPIRY.clear();
                        TEMPERATURA_CREEPER_TERMONUCLEAR.clear();
                        ESQUELETO_ARCO_ORIGINAL.clear();
                        ESQUELETO_EVALUADO_MELEE.clear();
                        ULTIMA_INVOCACION_BRUJA.clear();
                        RAPTOS_PHANTOM.clear();
                        ARRASTRES_PYKETE.clear();
                        limpiarBossBars();
                        ULTIMO_GRITO_ENDERMAN.clear();
                        ULTIMO_PARPADEO_SOMBRA.clear();
                        ULTIMO_GRITO_PRIMAL_JUGADOR.clear();
                        SOMBRA_TARGET_SYNC_JUGADOR.clear();
                        SOMBRA_SILENCIO_SYNC_JUGADOR.clear();
                        ULTIMO_PULSO_SOMBRA_JUGADOR.clear();
                        COFRES_MIMIC_EVALUADOS.clear();
                        ESCUDO_REFLEJANTE_BRUJA.clear();
                        ULTIMO_AURA_BRUJA_REFLEJANTE.clear();
                        BERSERKER_SALTO_ACTIVO.clear();
                        restaurarTodoHieloTemporal();
                        EVOKER_TOTEM_CHUNK_COOLDOWN.clear();
                        limpiarCadenasVacioTodos(srv);
                        CORDURA_JUGADOR.clear();
                        ULTIMA_BAJADA_CORDURA.clear();
                        ULTIMO_SONIDO_CORDURA.clear();
                        ULTIMA_ALUCINACION_CORDURA.clear();
                        DESCANSO_PESADILLAS.clear();
                        TICKS_CAMA_PESADILLAS.clear();
                        AVISO_50_PESADILLAS.clear();
                        AVISO_0_PESADILLAS.clear();
                        COOLDOWN_OLEADA_PESADILLAS.clear();
                        BLOQUEO_SPRINT_SOMNIFERO.clear();
                        TICKS_EXPOSICION_NIEVE.clear();
                        TICKS_INSOLACION_DESIERTO.clear();
                        ULTIMA_EXPLOSION_MINERIA.clear();
                        TICKS_OSCURIDAD_PARANOIA.clear();
                        ULTIMA_PARANOIA_NOTIFICACION.clear();
                        TICKS_AVISO_RAYO.clear();
                        RAYOS_IMPACTADOS.clear();
                        BLOQUEO_ESCUDO_BLEAZE.clear();
                        ULTIMO_AVISO_ESCUDO_BLEAZE.clear();
                        BLOQUEO_ELYTRA_CIELO_HOSTIL.clear();
                        HISTORIAL_COHETES_CIELO_HOSTIL.clear();
                        JUGADORES_SUELO_PREVIO.clear();
                        ranaTraviesaCooldowns.clear();
                        ranaTraviesaAtaques.clear();
                        ultimoAnguloCamaraRana.clear();
                        limpiarTareasProgramadas();
                        ParasitoSculkEntity.limpiarEstadoEnMemoria();
                        AntiRelogManager.limpiarTodo(srv);
                        srv.overworld().getGameRules().set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 100, srv);
                        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                            limpiarSorderaYSombraJugador(sp);
                            sincronizarEstadoPeligrosJugador(sp);
                        }
                        MomentoOguhServerManager.detenerYLimpiar(srv, false);
                        MomentoOguhServerManager.limpiarPendientesPersistentes(srv);
                        ControlledSpectatorServerManager.limpiarPersistente(srv);
                        CalizSangreManager.limpiarCorazonesTodos(srv);
                        MomentoLugoServerManager.detenerYRestaurarSeguro(srv);
                        for (ServerLevel lvl : srv.getAllLevels()) {
                            lvl.getGameRules().set(GameRules.NATURAL_HEALTH_REGENERATION, true, srv);
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Se han desactivado todas las maldiciones y reiniciado el catálogo."), true);
                        return 1;
                    }))
                .then(Commands.literal("test_menu_revivir")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayer();
                        if (sp == null || sp.hasDisconnected()) {
                            ctx.getSource().sendFailure(Component.literal("§c[PermaRuleta] Este comando debe ejecutarlo un jugador en línea."));
                            return 0;
                        }
                        List<AbrirMenuRevivirPayload.JugadorEliminado> demo = List.of(
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "LuisHugo"),
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "AlexHardcore"),
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "SteveCaido"),
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "MinaPro"),
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "ElSobreviviente"),
                                new AbrirMenuRevivirPayload.JugadorEliminado(UUID.randomUUID(), "Fantasma99")
                        );
                        ServerPlayNetworking.send(sp, new AbrirMenuRevivirPayload(true, demo));
                        return 1;
                    }))
                .then(Commands.literal("test_fantasma")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayer();
                        String name = sp != null ? sp.getScoreboardName() : "JugadorPrueba";
                        UUID uuid = sp != null ? sp.getUUID() : MuerteFantasmaPayload.EMPTY_UUID;
                        Component msg = Component.translatable("death.fell.accident.generic", Component.literal(name));
                        MinecraftServer srv = ctx.getSource().getServer();
                        MuerteFantasmaPayload payload = new MuerteFantasmaPayload(uuid, name, msg, 2, CursosActivos.getVidasIniciales(), false);
                        for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
                            ServerPlayNetworking.send(player, payload);
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[PermaRuleta] Animación de prueba del fantasma enviada a todos los jugadores."), false);
                        return 1;
                    })
                    .then(Commands.literal("eliminado").executes(ctx -> {
                        ServerPlayer sp = ctx.getSource().getPlayer();
                        String name = sp != null ? sp.getScoreboardName() : "JugadorPrueba";
                        UUID uuid = sp != null ? sp.getUUID() : MuerteFantasmaPayload.EMPTY_UUID;
                        Component msg = Component.translatable("death.attack.outOfWorld", Component.literal(name));
                        MinecraftServer srv = ctx.getSource().getServer();
                        MuerteFantasmaPayload payload = new MuerteFantasmaPayload(uuid, name, msg, 0, CursosActivos.getVidasIniciales(), true);
                        for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
                            ServerPlayNetworking.send(player, payload);
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal("§4[PermaRuleta] Animación de prueba de ELIMINACIÓN enviada a todos los jugadores."), false);
                        return 1;
                    })))
                .then(Commands.literal("revivir")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(Commands.argument("jugador", EntityArgument.player())
                        .executes(ctx -> ejecutarRitualRevivirComando(ctx.getSource(), EntityArgument.getPlayer(ctx, "jugador"), 1))
                        .then(Commands.argument("vidas", IntegerArgumentType.integer(1, 20))
                            .executes(ctx -> ejecutarRitualRevivirComando(ctx.getSource(), EntityArgument.getPlayer(ctx, "jugador"), IntegerArgumentType.getInteger(ctx, "vidas"))))))
                .then(Commands.literal("test_revivir")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> ejecutarTestRitualRevivir(ctx.getSource())))
                .then(Commands.literal("test_oguh")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .executes(ctx -> enviarAccionMomentoOguh(ctx.getSource(), "iniciar",
                            "§4[PermaRuleta] ☠ Iniciando secuencia completa del Momento Oguh."))
                    .then(Commands.literal("mantener")
                        .executes(ctx -> enviarAccionMomentoOguh(ctx.getSource(), "mantener",
                                "§4[PermaRuleta] ☠ Iniciando Momento Oguh persistente (usa /ruleta test_oguh cerrar para replegar la manta).")))
                    .then(Commands.literal("cabezazo")
                        .executes(ctx -> enviarAccionMomentoOguh(ctx.getSource(), "cabezazo",
                                "§c[PermaRuleta] Oguh ejecuta un cabezazo desde la grieta.")))
                    .then(Commands.literal("cerrar")
                        .executes(ctx -> enviarAccionMomentoOguh(ctx.getSource(), "cerrar",
                                "§e[PermaRuleta] Cerrando grieta y replegando la manta del cielo de Oguh.")))
                    .then(Commands.literal("destierro")
                        .executes(ctx -> {
                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                            MomentoOguhServerManager.iniciarDestierroPrueba(sp, ctx.getSource().getServer());
                            ctx.getSource().sendSuccess(() -> Component.literal("§4[PermaRuleta] ☠ Ejecutando prueba de Animación de Destierro de Oguh."), false);
                            return 1;
                        })))
                .then(construirComandoRuletaSummon()
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)))
            );

            // Inyección en el comando nativo /summon de Minecraft para admitir /summon <mob_custom> [pos]
            var nativeSummon = Commands.literal("summon")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER));
            for (String mob : MOBS_CUSTOM) {
                nativeSummon.then(Commands.literal(mob)
                        .executes(ctx -> spawnMobCustom(ctx.getSource(), mob, ctx.getSource().getPosition()))
                        .then(Commands.argument("pos", Vec3Argument.vec3())
                                .executes(ctx -> spawnMobCustom(ctx.getSource(), mob, Vec3Argument.getVec3(ctx, "pos")))));
            }
            dispatcher.register(nativeSummon);
        });

        // Espejismo de Ender Pearl: 5% de probabilidad de generar un Creeper al lanzar
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (player != null && world != null
                    && world.dimension().equals(MomentoLugoServerManager.DIM_MOMENTO_LUGO)
                    && player.getItemInHand(hand).is(Items.FISHING_ROD)) {
                return InteractionResult.FAIL;
            }
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                ItemStack held = sp.getItemInHand(hand);
                if (BunkerOguhManager.debeBloquearItemTeletransporte(sp, held)) {
                    return InteractionResult.FAIL;
                }
                if (MomentoLugoServerManager.isEnJuego() && world instanceof ServerLevel serverLevel) {
                    MomentoLugoServerManager.manejarUsarItem(serverLevel.getServer(), sp, hand, held);
                }
                if (tieneEscudoBloqueadoBleaze(sp) && esEscudo(held)) {
                    int rem = getTicksBloqueoEscudoBleaze(sp.getUUID());
                    aplicarCooldownEscudoBleaze(sp, rem);
                    sp.stopUsingItem();
                    if (world instanceof ServerLevel sLvl) {
                        long now = sLvl.getGameTime();
                        long prev = ULTIMO_AVISO_ESCUDO_BLEAZE.getOrDefault(sp.getUUID(), Long.MIN_VALUE);
                        if (now - prev >= 10L) {
                            ULTIMO_AVISO_ESCUDO_BLEAZE.put(sp.getUUID(), now);
                            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.55F, 0.55F);
                            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.45F, 1.6F);
                            Vec3 look = sp.getLookAngle();
                            double px = sp.getX() + look.x * 0.65;
                            double py = sp.getEyeY() - 0.25 + look.y * 0.65;
                            double pz = sp.getZ() + look.z * 0.65;
                            sLvl.sendParticles(ParticleTypes.END_ROD, px, py, pz, 2, 0.08, 0.08, 0.08, 0.01);
                            sLvl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(0x6CE8FF, 0.85F),
                                    px, py, pz, 4, 0.12, 0.12, 0.12, 0.01);
                        }
                    }
                    return InteractionResult.FAIL;
                }
                if (held.is(Items.FIREWORK_ROCKET)
                        && CursosActivos.isCieloHostil()
                        && sp.isFallFlying()
                        && !sp.isCreative()
                        && !sp.isSpectator()
                        && world instanceof ServerLevel serverLevel) {
                    if (ThreadLocalRandom.current().nextFloat() < 0.15F) {
                        held.shrink(1);
                        serverLevel.explode(null, sp.getX(), sp.getY() + 0.8, sp.getZ(), 1.6F, false, Level.ExplosionInteraction.NONE);
                        serverLevel.sendParticles(ParticleTypes.EXPLOSION, sp.getX(), sp.getY() + 0.9, sp.getZ(), 3, 0.25, 0.25, 0.25, 0.02);
                        serverLevel.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 0.9, sp.getZ(), 12, 0.35, 0.35, 0.35, 0.06);
                        serverLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.9F, 1.15F);
                        Vec3 look = sp.getLookAngle();
                        Vec3 currentVel = sp.getDeltaMovement();
                        sp.setDeltaMovement(currentVel.x - look.x * 0.45, Math.min(currentVel.y, 0.0) - 0.18, currentVel.z - look.z * 0.45);
                        sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
                        deshabilitarElytrasCieloHostil(sp, 160);
                        return InteractionResult.FAIL;
                    }
                    long now = serverLevel.getGameTime();
                    var deque = HISTORIAL_COHETES_CIELO_HOSTIL.computeIfAbsent(sp.getUUID(), k -> new java.util.ArrayDeque<>());
                    while (!deque.isEmpty() && now - deque.peekFirst() > 100L) {
                        deque.pollFirst();
                    }
                    deque.addLast(now);
                    if (deque.size() >= 3) {
                        deque.clear();
                        held.shrink(1);
                        serverLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.ITEM_BREAK.value(), SoundSource.PLAYERS, 0.7F, 0.8F);
                        deshabilitarElytrasCieloHostil(sp, 160);
                        return InteractionResult.FAIL;
                    }
                }
                if (held.is(Items.ENDER_PEARL)
                        && CursosActivos.isCreepersEnPerla()
                        && ThreadLocalRandom.current().nextFloat() < 0.05f) {
                    ServerLevel serverLevel = (ServerLevel) world;
                    BuiltInRegistries.ENTITY_TYPE
                        .getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper"))
                        .ifPresent(entityType -> {
                            var entity = entityType.create(serverLevel, EntitySpawnReason.MOB_SUMMONED);
                            if (entity != null) {
                                entity.setPos(sp.getX(), sp.getY(), sp.getZ());
                                serverLevel.addFreshEntity(entity);
                            }
                        });
                }
            }
            return InteractionResult.PASS;
        });

        // Falla Dimensional (Nivel 5): al cruzar portal del Nether (Nether <-> Overworld), 15% de sobrecargar e invocar 2 Blazes agresivos
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, origin, destination) -> {
            MomentoOguhServerManager.onPlayerChangeDimension(player, origin, destination);
            if (CursosActivos.isFallaDimensional() && !player.isCreative() && !player.isSpectator()) {
                boolean esNetherOverworld = (origin.dimension().equals(Level.NETHER) && destination.dimension().equals(Level.OVERWORLD))
                        || (origin.dimension().equals(Level.OVERWORLD) && destination.dimension().equals(Level.NETHER));
                if (esNetherOverworld && ThreadLocalRandom.current().nextFloat() < 0.15f) {
                    ejecutarFallaDimensional(player, destination);
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                MomentoOguhServerManager.registrarRuidoAtaque(sp);
            }
            return InteractionResult.PASS;
        });

        // Muerte Instantánea (Nivel 3) y desestabilización de Mega Hoglin (Nivel 5)
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (!world.isClientSide() && MomentoLugoServerManager.isEnJuego() && player instanceof ServerPlayer sp && world instanceof ServerLevel serverLevel) {
                MomentoLugoServerManager.manejarAtacarEnArena(serverLevel.getServer(), sp, pos);
                if (!MomentoLugoServerManager.puedeRomperParticipante(sp, pos, world.getBlockState(pos))) {
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide() && MomentoLugoServerManager.estaEnBriefing(player.getUUID())) {
                return InteractionResult.FAIL;
            }
            if (!world.isClientSide() && MomentoLugoServerManager.isEnJuego() && player instanceof ServerPlayer sp && world instanceof ServerLevel serverLevel) {
                return MomentoLugoServerManager.manejarUseBlockEnJuego(serverLevel, sp, hand, hitResult);
            }
            if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                if (BunkerOguhManager.debeBloquearUsoBloque(world, player, hand, hitResult)) {
                    return InteractionResult.FAIL;
                }
                MomentoOguhServerManager.registrarRuidoUsarBloque(sp, hand, hitResult.getBlockPos(), world.getBlockState(hitResult.getBlockPos()));
            }
            if (CursosActivos.isMegaHoglin() && !player.isCreative() && !player.isSpectator()
                    && estaDesestabilizadoHoglin(player.getUUID(), world.getGameTime())
                    && player.getItemInHand(hand).getItem() instanceof BlockItem) {
                if (!world.isClientSide() && player instanceof ServerPlayer sp) {
                    sp.sendSystemMessage(Component.literal("§c🐗 ¡Estás desestabilizado por el Mega Hoglin y no puedes colocar bloques!"), true);
                }
                return InteractionResult.FAIL;
            }
            if (!world.isClientSide() && CursosActivos.isMuerteInstantanea()
                    && world instanceof ServerLevel serverLevel
                    && player instanceof ServerPlayer sp
                    && !sp.isCreative() && !sp.isSpectator()) {
                BlockState hitState = serverLevel.getBlockState(hitResult.getBlockPos());
                if (hitState.is(BlockTags.WOODEN_BUTTONS)
                        || hitState.is(BlockTags.WOODEN_TRAPDOORS)
                        || hitState.is(BlockTags.WOODEN_DOORS)
                        || hitState.is(BlockTags.FENCE_GATES)) {
                    sp.sendOverlayMessage(Component.literal("§4☠ Muerte Instantánea: §cno toques mecanismos de madera."));
                    sp.hurtServer(serverLevel, serverLevel.damageSources().generic(), 1.0E9f);
                }
            }
            return InteractionResult.PASS;
        });

        // ¡Apocalipsis Minecraft !!!! (Nivel 6) y Creepers Escondidos (Nivel 5) al picar bloques
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClientSide() && BunkerOguhManager.debeBloquearRomperBloque(world, player, pos)) {
                return false;
            }
            if (!world.isClientSide() && MomentoLugoServerManager.isEnJuego() && player instanceof ServerPlayer sp
                    && sp.gameMode.getGameModeForPlayer() == net.minecraft.world.level.GameType.SURVIVAL
                    && MomentoLugoServerManager.esParticipanteVivo(sp.getUUID())) {
                return MomentoLugoServerManager.puedeRomperParticipante(sp, pos, state);
            }
            return true;
        });

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClientSide() && world instanceof ServerLevel serverLevel) {
                FiebreDiamanteManager.manejarBloqueRoto(serverLevel, player instanceof ServerPlayer sp ? sp : null, pos, state);
                if (player instanceof ServerPlayer sp) {
                    MomentoOguhServerManager.registrarRuidoRomperBloque(sp, state);
                    MomentoLugoServerManager.manejarBloqueRoto(serverLevel.getServer(), sp, pos, state);
                }
                if (CursosActivos.isApocalipsisMinecraftTotal()) {
                    double radius = player.isShiftKeyDown() ? 10.0 : 24.0;
                    var nearby = serverLevel.getEntitiesOfClass(Zombie.class, new AABB(pos).inflate(radius), Entity::isAlive);
                    for (Zombie z : nearby) {
                        if (z.getTarget() == null || !z.getTarget().isAlive()) {
                            z.getNavigation().moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 1.25);
                        }
                    }
                }
                if (CursosActivos.isCreepersEscondidos()
                        && (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
                        || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN)
                        || state.is(Blocks.GRASS_BLOCK))) {
                    if (ThreadLocalRandom.current().nextFloat() < 0.20f) {
                        EntityType<?> creeperType = getCreeperType();
                        if (creeperType != null) {
                            Entity created = creeperType.create(serverLevel, EntitySpawnReason.EVENT);
                            if (created instanceof Creeper creeper) {
                                creeper.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                                        ThreadLocalRandom.current().nextFloat() * 360.0f, 0.0f);
                                configurarCreeperEscondido(creeper);
                                creeper.setTarget(player);
                                serverLevel.addFreshEntity(creeper);
                            }
                        }
                    }
                }
                // Minería Inestable (Nivel 2): 5% al romper mineral de provocar una explosión pequeña sin destruir bloques (con enfriamiento de 5s)
                if (CursosActivos.isMineriaInestable() && esBloqueMineral(state)) {
                    long now = serverLevel.getGameTime();
                    long lastExplosion = ULTIMA_EXPLOSION_MINERIA.getOrDefault(player.getUUID(), -1000L);
                    if (now - lastExplosion >= 100L && ThreadLocalRandom.current().nextFloat() < 0.05f) {
                        ULTIMA_EXPLOSION_MINERIA.put(player.getUUID(), now);
                        serverLevel.explode(
                                null,
                                pos.getX() + 0.5,
                                pos.getY() + 0.5,
                                pos.getZ() + 0.5,
                                2.0f,
                                false,
                                Level.ExplosionInteraction.NONE
                        );
                    }
                }
            }
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            CalizSangreManager.aplicarModificadorVida(newPlayer);
            limpiarSorderaYSombraJugador(newPlayer);
            AntiRelogManager.limpiarJugador(newPlayer, true);
            limpiarEstadosTemporalesRespawn(newPlayer);
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof ServerPlayer victima && MomentoLugoServerManager.estaEnMomentoLugo(victima.getUUID())) {
                if (source.getEntity() instanceof ServerPlayer atacante
                        && victima.level() instanceof ServerLevel sLvl
                        && MomentoLugoServerManager.esParticipanteVivo(victima.getUUID())
                        && MomentoLugoServerManager.esParticipanteVivo(atacante.getUUID())) {
                    MomentoLugoServerManager.manejarGolpeEntreParticipantes(sLvl.getServer(), atacante, victima);
                }
                return false;
            }
            return true;
        });

        // KA-BOOM (Nivel 5): los Shulkers explotan 3 segundos (60 ticks) después de morir
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (!blocked
                    && CursosActivos.isPhantomsRaptores()
                    && entity instanceof ServerPlayer sp
                    && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()
                    && source.getEntity() instanceof Phantom phantom
                    && phantom.isAlive()
                    && phantom.entityTags().contains("phantom_raptor")
                    && !phantom.entityTags().contains("phantom_alfa")
                    && !RAPTOS_PHANTOM.containsKey(sp.getUUID())
                    && sp.level() instanceof ServerLevel sLvl) {
                long expiry = sLvl.getServer().getTickCount() + 65L;
                RAPTOS_PHANTOM.put(sp.getUUID(), new RaptoPhantom(phantom.getUUID(), sp.getY() + 13.0, expiry));
                sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                        SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.5f, 0.75f);
            }
            if (entity instanceof Stray stray && stray.isAlive()
                    && stray.entityTags().contains("nigromante_criptas")
                    && stray.getHealth() <= stray.getMaxHealth() * 0.40F
                    && stray.level() instanceof ServerLevel sLvl
                    && sLvl.getServer() != null) {
                Player target = sLvl.getNearestPlayer(stray.getX(), stray.getY(), stray.getZ(), 20.0,
                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
                if (target != null) {
                    conjurarAnilloHieloNigromante(stray, target, sLvl, sLvl.getServer().getTickCount());
                }
            }
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            procesarDropsResurreccion(entity, damageSource);
            if (entity instanceof ServerPlayer sp && (damageSource.getEntity() instanceof HombreRocaEntity || damageSource.getDirectEntity() instanceof RocaProyectilEntity)) {
                sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), HOMBRE_ROCA_KILL_SOUND, SoundSource.HOSTILE, 2.0F, 1.0F);
            }
            if (entity instanceof ServerPlayer sp && sp instanceof VidasJugadorAccessor accessor) {
                if (!accessor.ruleta$isVidasInicializadas()) {
                    accessor.ruleta$setVidas(CursosActivos.getVidasIniciales());
                    accessor.ruleta$setVidasInicializadas(true);
                }
                int vidasActuales = accessor.ruleta$getVidas();
                int nuevasVidas = Math.max(0, vidasActuales - 1);
                accessor.ruleta$setVidas(nuevasVidas);
                limpiarSorderaYSombraJugador(sp);
                AntiRelogManager.limpiarJugador(sp, true);
                sincronizarVidasJugador(sp);

                MinecraftServer srv = sp.level().getServer();
                if (srv != null) {
                    MomentoOguhServerManager.onPlayerDeath(sp, srv);
                    Component causaMuerte = accessor.ruleta$getUltimoMensajeMuerte();
                    if (causaMuerte == null) {
                        causaMuerte = damageSource.getLocalizedDeathMessage(sp);
                    }
                    MuerteFantasmaPayload muertePayload = new MuerteFantasmaPayload(
                            sp.getUUID(),
                            sp.getScoreboardName(),
                            causaMuerte,
                            nuevasVidas,
                            CursosActivos.getVidasIniciales(),
                            nuevasVidas <= 0
                    );
                    for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
                        ServerPlayNetworking.send(player, muertePayload);
                    }
                }
                if (nuevasVidas <= 0) {
                    sp.setGameMode(GameType.SPECTATOR);
                    sp.sendSystemMessage(Component.literal("§4§l[PermaRuleta] ☠ ¡Te has quedado sin vidas! Has sido eliminado y ahora estás en modo Espectador permanente."));
                    if (srv != null) {
                        srv.getPlayerList().broadcastSystemMessage(
                                Component.literal("§4§l☠ [PermaRuleta] §c" + sp.getScoreboardName() + " ha perdido su última vida y ha sido eliminado permanentemente."),
                                false
                        );
                    }
                } else {
                    sp.sendSystemMessage(Component.literal("§c§l[PermaRuleta] ♥ Has muerto. Te quedan §e§l" + nuevasVidas + " §cvidas."));
                    if (srv != null) {
                        srv.getPlayerList().broadcastSystemMessage(
                                Component.literal("§c[PermaRuleta] " + sp.getScoreboardName() + " perdió una vida. Vidas restantes: §e" + nuevasVidas),
                                false
                        );
                    }
                }
                if (srv != null && CursosActivos.isRuletaAutomatica()) {
                    long currentTick = srv.getTickCount();
                    // Anti-encimamiento: si ya hay un giro automático programado o en curso (p. ej. 2 muertes simultáneas), evitar duplicarlo
                    if (currentTick >= proximoTickGiroAutomaticoPermitido) {
                        long tickGiro = currentTick + 120L; // Esperar 6 segundos (120 ticks) tras la muerte
                        proximoTickGiroAutomaticoPermitido = tickGiro + 140L; // Bloquear duplicados durante espera + animación (7s extra)
                        programarTarea(tickGiro, () -> ejecutarGiroAleatorio(srv.createCommandSourceStack()));
                    }
                }
            }

            // Vaca Explosiva (Nivel 1): 1% de probabilidad de que una vaca explote al morir
            if (CursosActivos.isVacaExplosiva() && entity instanceof AbstractCow cow && cow.level() instanceof ServerLevel serverLevel) {
                if (ThreadLocalRandom.current().nextFloat() < 0.01f) {
                    serverLevel.explode(cow, cow.getX(), cow.getY() + 0.5, cow.getZ(), 4.0f, Level.ExplosionInteraction.MOB);
                }
            }

            // Refuerzos Podridos (Nivel 1): Al morir un zombi, 10% de probabilidad de invocar un zombi bebé
            if (CursosActivos.isRefuerzosPodridos() && entity instanceof Zombie zombie && !zombie.isBaby()
                    && zombie.level() instanceof ServerLevel serverLevel) {
                if (ThreadLocalRandom.current().nextFloat() < 0.10f) {
                    var created = zombie.getType().create(serverLevel, EntitySpawnReason.EVENT);
                    if (created instanceof Zombie baby) {
                        baby.snapTo(zombie.getX(), zombie.getY(), zombie.getZ(), zombie.getYRot(), 0.0f);
                        baby.setBaby(true);
                        if (zombie.getTarget() != null && zombie.getTarget().isAlive()) {
                            baby.setTarget(zombie.getTarget());
                        }
                        serverLevel.addFreshEntity(baby);
                        serverLevel.sendParticles(ParticleTypes.SOUL, zombie.getX(), zombie.getY() + 0.5, zombie.getZ(), 15, 0.3, 0.3, 0.3, 0.04);
                        serverLevel.playSound(null, zombie.getX(), zombie.getY(), zombie.getZ(), SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 1.2f, 1.3f);
                    }
                }
            }

            // Fragmentación Helada (Nivel 3): Al morir un Stray, transforma el suelo en hielo (4 bloques) e inflige Congelación Profunda
            if (CursosActivos.isFragmentacionHelada() && entity instanceof Stray stray && stray.level() instanceof ServerLevel serverLevel) {
                ejecutarFragmentacionHelada(stray, serverLevel);
            }

            // Colosal de Fusión (Nivel 4): Al morir un Magma Cube colosal, sus crías salen disparadas en arco en todas direcciones como proyectiles de mortero
            if (entity instanceof MagmaCube magma
                    && magma.entityTags().contains("colosal_fusion")
                    && magma.level() instanceof ServerLevel serverLevel) {
                dispararCriasMorteroColosal(magma, serverLevel);
            }

            if (CursosActivos.isKaBoom() && entity instanceof Shulker shulker && shulker.level() instanceof ServerLevel serverLevel) {
                double ex = shulker.getX();
                double ey = shulker.getY() + 0.5;
                double ez = shulker.getZ();

                serverLevel.playSound(null, ex, ey, ez, SoundEvents.TNT_PRIMED, SoundSource.HOSTILE, 1.2f, 1.0f);
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, ex, ey, ez, 20, 0.3, 0.3, 0.3, 0.05);

                MinecraftServer srv = serverLevel.getServer();
                if (srv != null) {
                    long baseTick = srv.getTickCount();
                    programarTarea(baseTick + 20, () -> serverLevel.sendParticles(ParticleTypes.FLAME, ex, ey, ez, 15, 0.25, 0.25, 0.25, 0.03));
                    programarTarea(baseTick + 40, () -> serverLevel.sendParticles(ParticleTypes.LAVA, ex, ey, ez, 15, 0.25, 0.25, 0.25, 0.05));
                    programarTarea(baseTick + 60, () -> {
                        serverLevel.explode(null, ex, ey, ez, 4.0f, Level.ExplosionInteraction.TNT);
                    });
                }
            }

            // Creeper Avispón (Nivel 3): Al morir o ser eliminado, apagar inmediatamente el audio de zumbido
            if (entity instanceof Creeper creeper && creeper.entityTags().contains("creeper_avispon")) {
                detenerSonidoCreeperAvispon(creeper, creeper.level());
            }

            // El Coloso de Ruina (Nivel 6): Al morir, estalla liberando esquirlas volcánicas y humo
            if (entity instanceof IronGolem golem && golem.entityTags().contains("coloso_ruina") && golem.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, golem.getX(), golem.getY() + 1.5, golem.getZ(), 2, 0.5, 0.5, 0.5, 0.0);
                serverLevel.sendParticles(ParticleTypes.LAVA, golem.getX(), golem.getY() + 1.5, golem.getZ(), 40, 1.0, 1.0, 1.0, 0.2);
                serverLevel.playSound(null, golem.getX(), golem.getY(), golem.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 0.5f);
            }

            // Bruja Reflejante (Nivel 2): liberar slot si muere un mob protegido, o remover los 3 escudos si muere la bruja
            ESCUDO_REFLEJANTE_BRUJA.remove(entity.getUUID());
            if (entity instanceof Witch witch && witch.level() instanceof ServerLevel serverLevel) {
                UUID witchId = witch.getUUID();
                ULTIMO_AURA_BRUJA_REFLEJANTE.remove(witchId);
                Iterator<Map.Entry<UUID, UUID>> sIt = ESCUDO_REFLEJANTE_BRUJA.entrySet().iterator();
                while (sIt.hasNext()) {
                    Map.Entry<UUID, UUID> entry = sIt.next();
                    if (witchId.equals(entry.getValue())) {
                        Entity protegido = serverLevel.getEntity(entry.getKey());
                        if (protegido != null && protegido.isAlive()) {
                            if (protegido instanceof com.luishugomod01.ruleta.EscudoReflejanteAccessor acc) {
                                acc.ruleta$setEscudoReflejante(false);
                            }
                            serverLevel.playSound(null, protegido.getX(), protegido.getY(), protegido.getZ(),
                                    SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2f, 1.25f);
                            OndaSueloPayload shatterWave = new OndaSueloPayload(
                                    serverLevel.dimension().identifier().toString(),
                                    protegido.getX(), protegido.getY(), protegido.getZ(),
                                    0.45f, 2.2f, 420, 0x18DCFF
                            );
                            for (ServerPlayer viewer : serverLevel.players()) {
                                if (viewer.distanceToSqr(protegido) <= 64.0 * 64.0) {
                                    ServerPlayNetworking.send(viewer, shatterWave);
                                }
                            }
                        }
                        sIt.remove();
                    }
                }
            }
        });

        // Protección de desconexión durante un Ritual de Revivir: si sale antes de aterrizar, finalizar en Survival
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            MomentoOguhServerManager.onPlayerDisconnect(player, server);
            MomentoLugoServerManager.onPlayerDisconnect(player, server);
            ControlledSpectatorServerManager.onPlayerDisconnect(player, server);
            UUID uuid = player.getUUID();
            boolean devoradoFrogzilla = FrogzillaEntity.liberarSiEstaDevorado(player);
            boolean poseidoParasito = ParasitoSculkEntity.liberarSiEstaPoseido(player);
            TICKS_AVISO_RAYO.remove(uuid);
            RAPTOS_PHANTOM.remove(uuid);
            ARRASTRES_PYKETE.remove(uuid);
            JUGADORES_SUELO_PREVIO.remove(uuid);
            ULTIMO_AVISO_ESCUDO_BLEAZE.remove(uuid);
            HISTORIAL_COHETES_CIELO_HOSTIL.remove(uuid);
            ULTIMA_EXPLOSION_MINERIA.remove(uuid);
            AntiRelogManager.onPlayerDisconnect(player, server, devoradoFrogzilla, poseidoParasito);
            if (BLOQUEO_ESCUDO_BLEAZE.containsKey(uuid)) {
                RuletaPersistencia.guardar(server);
            }
            RitualRevivirServidor pendiente = RITUALES_REVIVIR_ACTIVOS.remove(uuid);
            if (pendiente != null) {
                finalizarAterrizajeRitualRevivir(server, player, pendiente, false);
            }
        });

        // Notificación de bienvenida con las maldiciones activas al unirse al servidor
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            ServerPlayNetworking.send(player, new BloodMoonSyncPayload(
                    CursosActivos.isBloodMoonActive(),
                    CursosActivos.isEclipseActive(),
                    CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion(),
                    CursosActivos.isCuevasTenebrosas(),
                    CursosActivos.isMaresAcidos(),
                    CursosActivos.isGritoPrimal(),
                    CursosActivos.isSombraParpadeante(),
                    CursosActivos.isReyDeLoProfundo(),
                    AntiRelogManager.getSorderaRemainingTicks(player.getUUID())
            ));
            AntiRelogManager.onPlayerJoin(player, server);
            MomentoOguhServerManager.onPlayerJoin(player);
            CalizSangreManager.aplicarModificadorVida(player);
            MomentoLugoServerManager.onPlayerJoin(player, server);

            if (player instanceof VidasJugadorAccessor accessor) {
                if (!accessor.ruleta$isVidasInicializadas()) {
                    accessor.ruleta$setVidas(CursosActivos.getVidasIniciales());
                    accessor.ruleta$setVidasInicializadas(true);
                }
                if (accessor.ruleta$getVidas() <= 0) {
                    player.setGameMode(GameType.SPECTATOR);
                }
                sincronizarVidasJugador(player);
                ControlledSpectatorServerManager.onPlayerJoin(player, server);
                aplicarMochilaMaldita(player);
                int bleazeLockTicks = getTicksBloqueoEscudoBleaze(player.getUUID());
                if (bleazeLockTicks > 0) {
                    aplicarCooldownEscudoBleaze(player, bleazeLockTicks);
                }

                for (ServerPlayer existing : server.getPlayerList().getPlayers()) {
                    if (existing != player && existing instanceof VidasJugadorAccessor existingAccessor) {
                        ServerPlayNetworking.send(player, new VidasJugadorPayload(
                                existing.getUUID(),
                                existingAccessor.ruleta$getVidas(),
                                CursosActivos.getVidasIniciales()
                        ));
                    }
                }
            }

            if (!CursosActivos.isMundoConfigurado() && esAdministrador(player, server)) {
                programarTarea(server.getTickCount() + 10, () -> {
                    if (!CursosActivos.isMundoConfigurado() && player.connection != null) {
                        ServerPlayNetworking.send(player, crearAbrirMenuAdminPayload());
                    }
                });
            }

            if (CursosActivos.hayMaldicionesActivas()) {
                player.sendSystemMessage(Component.literal("§6§l[PermaRuleta] §c¡Atención! Este mundo tiene maldiciones activas:"));
                for (Component msg : CursosActivos.obtenerMensajesMaldicionesActivas()) {
                    player.sendSystemMessage(msg);
                }
            }
        });

        // Configuración y equipamiento al cargar entidades
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity.entityTags().contains("oguh_cazador")) {
                return;
            }
            // Detección directa por NBT tags (para comandos /summon vanilla, generadores o mods externos)
            if (entity instanceof Creeper creeper) {
                if (creeper.entityTags().contains("creeper_termonuclear")) {
                    configurarCreeperTermonuclear(creeper);
                } else if (creeper.entityTags().contains("creeper_antimateria")) {
                    configurarCreeperAntimateria(creeper);
                } else if (creeper.entityTags().contains("creeper_cosmico")) {
                    configurarCreeperCosmico(creeper);
                } else if (creeper.entityTags().contains("creeper_fantasma")) {
                    configurarCreeperFantasma(creeper);
                } else if (creeper.entityTags().contains("creeper_avispon")) {
                    configurarCreeperAvispon(creeper);
                } else if (creeper.entityTags().contains("creeper_escondido")) {
                    configurarCreeperEscondido(creeper);
                } else if (creeper.entityTags().contains("mini_multicreeper") || creeper.entityTags().contains("mini_creeper")) {
                    configurarMiniCreeper(creeper);
                }
            } else if (entity instanceof PiglinBrute brute && (brute.entityTags().contains("piglin_verdugo") || brute.entityTags().contains("el_verdugo"))) {
                configurarElVerdugo(brute, level);
            } else if (entity instanceof Hoglin hoglin && hoglin.entityTags().contains("mega_hoglin")) {
                configurarMegaHoglin(hoglin);
            } else if (entity instanceof Vindicator vindicator && (vindicator.entityTags().contains("berserker_equipado") || vindicator.entityTags().contains("berserker"))) {
                configurarBerserker(vindicator, level);
            } else if (entity instanceof Stray stray && (stray.entityTags().contains("nigromante_criptas") || stray.entityTags().contains("nigromante"))) {
                configurarNigromanteCriptas(stray, level);
            } else if (entity instanceof MagmaCube magmaCube && magmaCube.entityTags().contains("colosal_fusion")) {
                configurarColosalFusion(magmaCube);
            } else if (entity instanceof WitherSkeleton ws) {
                if (ws.entityTags().contains("cazador_igneo")) {
                    configurarCazadorIgneo(ws, level);
                } else if (ws.entityTags().contains("intruso_calaverico_equipado") || ws.entityTags().contains("intruso_calaverico")) {
                    configurarIntrusoCalaverico(ws, level);
                }
            } else if (entity instanceof Endermite endermite && endermite.entityTags().contains("giga_endermite")) {
                configurarGigaEndermite(endermite);
            } else if (entity instanceof Phantom phantom) {
                if (phantom.entityTags().contains("phantom_alfa")) {
                    configurarPhantomAlfa(phantom);
                } else if (phantom.entityTags().contains("phantom_raptor")) {
                    configurarPhantomRaptor(phantom);
                }
            } else if (entity instanceof Slime slime && !(entity instanceof MagmaCube) && (slime.entityTags().contains("slime_gigante_pantano") || slime.entityTags().contains("slime_gigante"))) {
                configurarSlimeGigante(slime);
            } else if (entity instanceof Chicken chicken && (chicken.entityTags().contains("cucco_salvaje_aplicado") || chicken.entityTags().contains("cucco_salvaje"))) {
                configurarCuccoSalvaje(chicken);
            } else if (entity instanceof Zombie zombie && (zombie.entityTags().contains("apoc_mutante") || zombie.entityTags().contains("apocalipsis_zombie"))) {
                configurarApocalipsisZombie(zombie);
            } else if (entity instanceof Drowned drowned && (drowned.entityTags().contains("pykete_arponero") || drowned.entityTags().contains("pykete"))) {
                configurarPykete(drowned);
            } else if (entity instanceof Enderman enderman && enderman.entityTags().contains("sombra_parpadeante")) {
                configurarSombraParpadeante(enderman);
            } else if (entity instanceof IronGolem golem && golem.entityTags().contains("coloso_ruina")) {
                configurarColosoRuina(golem);
            }

            if (entity instanceof Zombie zombie && !esEntidadCordura(zombie)) {
                if (CursosActivos.isApocalipsisZombie()) {
                    evaluarZombieApocalipsis(zombie);
                }
                if (CursosActivos.isFiloMortal() && zombie.getClass() == Zombie.class) {
                    equiparEspadaFiloMortal(zombie, level);
                }
                if (CursosActivos.isApocalipsisMinecraftTotal()) {
                    evaluarSpawnApocalipsisTotal(zombie, level);
                }
            }
            if (entity instanceof Drowned drowned) {
                if (CursosActivos.isArtesMaritimos()) {
                    equiparTridenteArtesMaritimos(drowned);
                }
                if (CursosActivos.isPykete()) {
                    configurarPykete(drowned);
                }
                if (CursosActivos.isEnergiaPoseica()) {
                    aplicarEnergiaPoseica(drowned, level);
                }
                if (CursosActivos.isMonturaAcuatica()) {
                    aplicarMonturaAcuatica(drowned, level);
                }
            }
            if (entity instanceof Chicken chicken && CursosActivos.isCuccosSalvajes()) {
                aplicarCuccoSalvaje(chicken);
            }
            if (entity instanceof Bat bat && CursosActivos.isSuperMurcielago()) {
                aplicarSuperMurcielago(bat);
            }
            if (entity instanceof Bee bee && CursosActivos.isAbejasAsesinas()) {
                aplicarAbejaAsesina(bee, level);
            }
            if (entity instanceof Ravager ravager && CursosActivos.isCargaPesada()) {
                aplicarCargaPesada(ravager);
            }
            if (entity instanceof Vex vex && CursosActivos.isVexGrandes()) {
                aplicarVexGrande(vex);
            }
            if (entity instanceof Vindicator vindicator) {
                if (CursosActivos.isResistenciaFisica()) {
                    aplicarResistenciaFisica(vindicator);
                }
                if (CursosActivos.isBerserker()) {
                    prepararBerserker(vindicator, level);
                }
            }
            if (entity instanceof Pillager pillager && CursosActivos.isEscopeta()) {
                equiparEscopetaPillager(pillager, level);
            }
            if (entity instanceof IronGolem golem) {
                if (CursosActivos.isColosoRuina() && !golem.entityTags().contains("coloso_ruina_evaluado")) {
                    evaluarColosoRuina(golem);
                }
                if (CursosActivos.isFallaMecanica() && !golem.entityTags().contains("coloso_ruina")) {
                    aplicarFallaMecanica(golem, level);
                }
            }
            if (entity instanceof Illusioner illusioner && CursosActivos.isAdivinaQuien()) {
                prepararIllusioner(illusioner, level);
            }
            if (entity instanceof Raider raider && !(entity instanceof Illusioner) && !(entity instanceof Witch) && CursosActivos.isAdivinaQuien()) {
                evaluarSpawnIllusionerAcompaniante(raider, level);
            }
            if (entity instanceof PiglinBrute brute && CursosActivos.isElVerdugo()) {
                evaluarVerdugo(brute, level);
            }
            if (entity instanceof Phantom phantom) {
                if (CursosActivos.isPhantomAlfa()) {
                    evaluarPhantomAlfa(phantom);
                }
                if (CursosActivos.isPhantomsRaptores()
                        && !phantom.entityTags().contains("phantom_alfa")
                        && !phantom.entityTags().contains("phantom_raptor_evaluado")) {
                    evaluarPhantomRaptor(phantom);
                }
            }
            if (entity instanceof ElderGuardian elderGuardian && CursosActivos.isReyDeLoProfundo()) {
                aplicarReyDeLoProfundo(elderGuardian);
            }
            if (entity instanceof WitherSkeleton witherSkeleton) {
                if (CursosActivos.isCazadorIgneo()) {
                    evaluarCazadorIgneo(witherSkeleton, level);
                }
                if (CursosActivos.isIntrusosCalavericos() && !witherSkeleton.entityTags().contains("cazador_igneo")) {
                    prepararIntrusoCalaverico(witherSkeleton, level);
                }
            }
            if (entity instanceof MagmaCube magmaCube && CursosActivos.isColosalFusion()) {
                evaluarColosalFusion(magmaCube, level);
            }
            if (entity instanceof Stray stray && CursosActivos.isNigromanteCriptas()
                    && !stray.entityTags().contains("eclipse_inmune_sol") && !stray.isPassenger()) {
                evaluarNigromanteCriptas(stray, level);
            }
            if (entity instanceof Spider spider && CursosActivos.isSpiderman()) {
                aplicarSpiderman(spider);
            }
            if (entity instanceof Ghast ghast && CursosActivos.isEnderGhast()) {
                prepararEnderGhast(ghast, level);
            }
            if (entity instanceof Slime slime && !(entity instanceof MagmaCube) && CursosActivos.isAtaqueSlimes()) {
                evaluarSlimePantano(slime, level);
            }
            if (entity instanceof Endermite endermite && CursosActivos.isGigaEndermite()) {
                evaluarGigaEndermite(endermite, level);
            }
            if (CursosActivos.isGigaEndermite() && entity.getType() == getEndermanType()) {
                evaluarSpawnNaturalGigaEndermiteEnEnd(entity, level);
            }
            if (entity instanceof Hoglin hoglin && CursosActivos.isMegaHoglin()) {
                evaluarMegaHoglin(hoglin, level);
            }
            if (CursosActivos.isCreeperCosmico() && level.dimension().equals(Level.END)
                    && (entity instanceof Shulker || entity.getType() == getEndermanType())) {
                evaluarSpawnCreeperCosmico(entity, level);
            }
            if (entity instanceof Creeper creeper) {
                if (CursosActivos.isCreeperAntimateria()) {
                    evaluarCreeperAntimateria(creeper);
                }
                if (CursosActivos.isCreeperFantasma()) {
                    evaluarCreeperFantasma(creeper);
                }
                if (CursosActivos.isCreeperTermonuclear()) {
                    evaluarCreeperTermonuclear(creeper);
                }
                if (CursosActivos.isCreeperAvispon()) {
                    evaluarCreeperAvispon(creeper);
                }
            }
            if (entity instanceof Monster monster && CursosActivos.isBloodMoonActive() && level.dimension().equals(Level.OVERWORLD)) {
                aplicarBuffsLunaDeSangre(monster);
            }
            if (entity instanceof Creaking creaking && CursosActivos.isEclipseActive() && level.dimension().equals(Level.OVERWORLD)) {
                creaking.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 1));
            }
        });

        // Bucle de actualización periódica en el servidor
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long currentTick = server.getTickCount();
            MomentoOguhServerManager.tick(server);
            BunkerOguhManager.tick(server);
            MomentoLugoServerManager.tick(server);
            ControlledSpectatorServerManager.tick(server);
            AntiRelogManager.tick(server, currentTick);
            if (CursosActivos.isMochilaMaldita() && currentTick % 20 == 0) {
                aplicarMochilaMalditaATodos(server);
            }
            if (!BLOQUEO_ESCUDO_BLEAZE.isEmpty()) {
                var it = BLOQUEO_ESCUDO_BLEAZE.entrySet().iterator();
                while (it.hasNext()) {
                    var entry = it.next();
                    ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
                    if (sp == null || sp.hasDisconnected()) {
                        continue;
                    }
                    int rem = entry.getValue() - 1;
                    if (rem <= 0) {
                        it.remove();
                        if (sp.level() instanceof ServerLevel sLvl) {
                            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.6F, 1.35F);
                        }
                        continue;
                    }
                    entry.setValue(rem);
                    if (sp.isUsingItem() && esEscudo(sp.getUseItem())) {
                        sp.stopUsingItem();
                    }
                    if (!sp.getCooldowns().isOnCooldown(Items.SHIELD.getDefaultInstance()) || rem % 20 == 0) {
                        aplicarCooldownEscudoBleaze(sp, rem);
                    }
                }
            }
            if (!BLOQUEO_ELYTRA_CIELO_HOSTIL.isEmpty()) {
                var itElytra = BLOQUEO_ELYTRA_CIELO_HOSTIL.entrySet().iterator();
                while (itElytra.hasNext()) {
                    var entry = itElytra.next();
                    ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
                    if (sp == null || sp.hasDisconnected()) {
                        continue;
                    }
                    int rem = entry.getValue() - 1;
                    if (rem <= 0) {
                        itElytra.remove();
                        if (sp.level() instanceof ServerLevel sLvl) {
                            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.55F, 1.35F);
                        }
                        continue;
                    }
                    entry.setValue(rem);
                    if (sp.isFallFlying()) {
                        sp.stopFallFlying();
                    }
                    if (rem % 8 == 0 && sp.level() instanceof ServerLevel sLvl) {
                        sLvl.sendParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 1.0, sp.getZ(), 2, 0.2, 0.2, 0.2, 0.01);
                    }
                }
            }
            if (CursosActivos.isBleaze() && currentTick % 160 == 0) {
                for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                    if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    if (sLvl.dimension().equals(Level.END) && sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        if (sp.getX() * sp.getX() + sp.getZ() * sp.getZ() > 700.0 * 700.0) {
                            intentarSpawnBleaze(sLvl, sp);
                        }
                    }
                }
            }
            if (CursosActivos.isDelfinesTorpedo() && currentTick % 140 == 0) {
                for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                    if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    if (sLvl.dimension().equals(Level.OVERWORLD) && sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        intentarSpawnDelfinTorpedo(sLvl, sp);
                    }
                }
            }

            // Tareas programadas (animaciones y eventos diferidos)
            if (!TAREAS_PROGRAMADAS.isEmpty()) {
                List<RunnableTask> snapshot = new ArrayList<>(TAREAS_PROGRAMADAS);
                TAREAS_PROGRAMADAS.removeIf(task -> currentTick >= task.tickEjecucion());
                for (RunnableTask task : snapshot) {
                    if (currentTick >= task.tickEjecucion()) {
                        try {
                            task.accion().run();
                        } catch (Exception e) {
                            LOGGER.error("Error al ejecutar tarea programada de la ruleta", e);
                        }
                    }
                }
            }

            // Rituales de Revivir activos: mantener anclado en espectador durante el descenso y spawnear en Survival al aterrizar (7.0s = 140 ticks)
            if (!RITUALES_REVIVIR_ACTIVOS.isEmpty()) {
                for (var entry : new ArrayList<>(RITUALES_REVIVIR_ACTIVOS.entrySet())) {
                    RitualRevivirServidor ritual = entry.getValue();
                    ServerPlayer sp = server.getPlayerList().getPlayer(ritual.jugadorUuid());
                    if (sp == null || sp.hasDisconnected()) {
                        RITUALES_REVIVIR_ACTIVOS.remove(ritual.jugadorUuid());
                        continue;
                    }
                    if (currentTick < ritual.tickAterrizaje()) {
                        if (sp.distanceToSqr(ritual.destX(), ritual.destY(), ritual.destZ()) > 0.04) {
                            sp.teleportTo(ritual.destX(), ritual.destY(), ritual.destZ());
                        }
                        sp.setDeltaMovement(Vec3.ZERO);
                    } else {
                        RITUALES_REVIVIR_ACTIVOS.remove(ritual.jugadorUuid());
                        finalizarAterrizajeRitualRevivir(server, sp, ritual, true);
                    }
                }
            }

            // Cadáveres Pisados (Nivel 1): Pisar arena de almas otorga Debilidad I
            if (CursosActivos.isCadaveresPisados() && currentTick % 10 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    BlockPos posAt = player.blockPosition();
                    BlockPos posBelow = player.getBlockPosBelowThatAffectsMyMovement();
                    if (sLvl.getBlockState(posAt).is(Blocks.SOUL_SAND) || sLvl.getBlockState(posBelow).is(Blocks.SOUL_SAND)) {
                        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, true, true));
                    }
                }
            }

            // Invasión Azul (Nivel 2): Los Breeze pueden spawnear de día en todos los biomas del Overworld (15% probabilidad, máx. 3 en 32 bloques)
            if (CursosActivos.isInvasionAzul() && currentTick % 80 == 0) {
                EntityType<?> breezeType = getBreezeType();
                if (breezeType != null) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                        if (!player.level().dimension().equals(Level.OVERWORLD)) continue;
                        ServerLevel sLvl = (ServerLevel) player.level();
                        if (!sLvl.isBrightOutside() || sLvl.getDifficulty() == Difficulty.PEACEFUL) continue;

                        var nearbyBreezes = sLvl.getEntitiesOfClass(Breeze.class, player.getBoundingBox().inflate(32.0), Entity::isAlive);
                        if (nearbyBreezes.size() >= 3) continue;

                        if (ThreadLocalRandom.current().nextFloat() < 0.15f) {
                            intentarSpawnearBreezeDia(sLvl, player, breezeType);
                        }
                    }
                }
            }

            // Hombre Roca (Nivel 3): Spawnea en cualquier bioma día o noche para atormentar jugadores con sus rocas
            if (CursosActivos.isHombreRoca() && currentTick % 120 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
                    if (player.level() instanceof ServerLevel sLvl && sLvl.dimension() == Level.OVERWORLD) {
                        if (sLvl.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
                            List<HombreRocaEntity> cercanos = sLvl.getEntitiesOfClass(
                                    HombreRocaEntity.class,
                                    player.getBoundingBox().inflate(48.0),
                                    HombreRocaEntity::isAlive
                            );
                            if (cercanos.size() < 2 && sLvl.getRandom().nextFloat() < 0.15f) {
                                intentarSpawnearHombreRoca(sLvl, player);
                            }
                        }
                    }
                }
            }

            // Frogzilla (Nivel 4): Spawnea en cualquier bioma del Overworld día o noche (probabilidad baja)
            if (CursosActivos.isFrogzilla() && currentTick % 160 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
                    if (player.level() instanceof ServerLevel sLvl && sLvl.dimension() == Level.OVERWORLD) {
                        if (sLvl.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
                            List<FrogzillaEntity> cercanos = sLvl.getEntitiesOfClass(
                                    FrogzillaEntity.class,
                                    player.getBoundingBox().inflate(56.0),
                                    FrogzillaEntity::isAlive
                            );
                            if (cercanos.isEmpty() && sLvl.getRandom().nextFloat() < 0.12f) {
                                intentarSpawnearFrogzilla(sLvl, player);
                            }
                        }
                    }
                }
            }

            // Travesuras Ránicas (Nivel 4): Ranas agresivas en todo el Overworld (no afecta a Frogzilla)
            if (CursosActivos.isTravesurasRanicas()) {
                if (currentTick % 120 == 0) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
                        if (player.level() instanceof ServerLevel sLvl && sLvl.dimension() == Level.OVERWORLD) {
                            if (sLvl.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
                                List<net.minecraft.world.entity.animal.frog.Frog> cercanas = sLvl.getEntitiesOfClass(
                                        net.minecraft.world.entity.animal.frog.Frog.class,
                                        player.getBoundingBox().inflate(28.0),
                                        net.minecraft.world.entity.animal.frog.Frog::isAlive
                                );
                                if (cercanas.size() < 3 && sLvl.getRandom().nextFloat() < 0.28f) {
                                    intentarSpawnearRanaTraviesa(sLvl, player);
                                }
                            }
                        }
                    }
                }
                actualizarAtaquesRanasTraviesas(server, currentTick);
                if (currentTick % 4 == 0) {
                    procesarTravesurasRanicas(server, currentTick);
                }
            }

            // Cuevas Tenebrosas (Nivel 1): Oscuridad por debajo de la capa 0.
            // Portar cualquier farol (en mano principal o secundaria) anula la oscuridad.
            // Portar cualquier antorcha solo atenúa parcialmente (se ve mucho menos que con farol).
            if (CursosActivos.isCuevasTenebrosas() && currentTick % 10 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (player.getY() < 0.0) {
                        ItemStack main = player.getMainHandItem();
                        ItemStack off = player.getOffhandItem();
                        boolean tieneFarol = esFarol(main) || esFarol(off);
                        boolean tieneAntorcha = esAntorcha(main) || esAntorcha(off);

                        if (tieneFarol || tieneAntorcha) {
                            // Farol anula la oscuridad por completo; Antorcha evita los pulsos cegadores
                            // pero mantiene niebla oscura cerrada en el cliente (alcance corto vs farol)
                            if (player.hasEffect(MobEffects.DARKNESS) && !player.hasEffect(MobEffects.BLINDNESS)) {
                                player.removeEffect(MobEffects.DARKNESS);
                            }
                        } else {
                            // Sin fuentes de luz en mano: Oscuridad continua
                            if (currentTick % 40 == 0) {
                                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, true));
                            }
                        }
                    }
                }
            }

            // Infestación Minera (Nivel 3): Bloques infestados en las paredes de las Mineshafts
            if (CursosActivos.isInfestacionMinera() && currentTick % 40 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (!player.level().dimension().equals(Level.OVERWORLD)) continue;
                    if (player.getY() > 55.0) continue;
                    infestarParedesMineshaft((ServerLevel) player.level(), player.blockPosition());
                }
            }

            // Magma al Contacto (Nivel 3): Tocar directamente cualquier cara de un bloque de magma hace 1x10^9 de daño
            if (CursosActivos.isMagmaContacto() && currentTick % 5 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (estaTocandoMagmaDirectamente(sLvl, player.getBoundingBox())) {
                        player.sendOverlayMessage(Component.literal("§6🔥 Magma al Contacto: §c¡el magma es letal!"));
                        player.hurtServer(sLvl, sLvl.damageSources().hotFloor(), 1.0E9f);
                    }
                }
            }

            // ¿Contaminación? (Nivel 4): Sobre la capa Y=160, humo/niebla verde y Veneno V (se pausa durante Miasma Abisal de Oguh)
            if (CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion() && currentTick % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (!player.level().dimension().equals(Level.OVERWORLD)) continue;
                    if (player.getY() > 160.0) {
                        player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 4, false, true, true));
                    }
                }
            }

            // Desierto Abrasador (Nivel 3): Quedarse en el desierto durante 15s (300 ticks) acumula Insolación (1 corazón cada 2s y partículas de agua)
            // Se reinicia al entrar en contacto con el agua o beber agua. Se anula con casco puesto (gastando durabilidad).
            if (CursosActivos.isDesiertoAbrasador() && currentTick % 10 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                        TICKS_INSOLACION_DESIERTO.remove(player.getUUID());
                        continue;
                    }
                    if (BunkerOguhManager.estaProtegidoEnBunker(player)) {
                        int cur = TICKS_INSOLACION_DESIERTO.getOrDefault(player.getUUID(), 0);
                        TICKS_INSOLACION_DESIERTO.put(player.getUUID(), Math.max(0, cur - 60));
                        continue;
                    }
                    ServerLevel sLvl = (ServerLevel) player.level();
                    BlockPos pos = player.blockPosition();
                    boolean enDesierto = sLvl.getBiome(pos).is(Biomes.DESERT);
                    boolean enContactoAgua = player.isInWater() || player.isInWaterOrRain() || player.isUnderWater() || player.isInShallowWater();
                    ItemStack casco = player.getItemBySlot(EquipmentSlot.HEAD);
                    boolean tieneCasco = !casco.isEmpty();

                    if (enContactoAgua) {
                        TICKS_INSOLACION_DESIERTO.put(player.getUUID(), 0);
                        continue;
                    }

                    if (tieneCasco) {
                        TICKS_INSOLACION_DESIERTO.put(player.getUUID(), 0);
                        // El casco protege por completo de la insolación, pero desgasta su durabilidad en el desierto
                        if (enDesierto && currentTick % 40 == 0 && casco.isDamageableItem()) {
                            casco.hurtAndBreak(1, player, EquipmentSlot.HEAD);
                        }
                        continue;
                    }

                    int acumulados = TICKS_INSOLACION_DESIERTO.getOrDefault(player.getUUID(), 0);
                    if (enDesierto) {
                        acumulados = Math.min(2400, acumulados + 10);
                    } else {
                        acumulados = Math.max(0, acumulados - 20);
                    }
                    TICKS_INSOLACION_DESIERTO.put(player.getUUID(), acumulados);

                    if (acumulados >= 300) {
                        // Partículas de agua cayendo del personaje
                        sLvl.sendParticles(
                                ParticleTypes.FALLING_WATER,
                                player.getX(), player.getY() + 1.1, player.getZ(),
                                6, 0.28, 0.35, 0.28, 0.0
                        );
                        // Quemaduras leves de 1 corazón (2.0f) cada 2 segundos (40 ticks)
                        if (currentTick % 40 == 0) {
                            player.hurtServer(sLvl, sLvl.damageSources().dryOut(), 2.0f);
                        }
                    }
                }
            }

            // Congelación Profunda (Nivel 4): Biomas nevados >15s sin fuente de calor -> mitad de velocidad y daño por congelación
            if (CursosActivos.isCongelacionProfunda() && currentTick % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                        TICKS_EXPOSICION_NIEVE.remove(player.getUUID());
                        continue;
                    }
                    if (BunkerOguhManager.estaProtegidoEnBunker(player)) {
                        int cur = TICKS_EXPOSICION_NIEVE.getOrDefault(player.getUUID(), 0);
                        TICKS_EXPOSICION_NIEVE.put(player.getUUID(), Math.max(0, cur - 100));
                        if (player.getTicksFrozen() > 0) {
                            player.setTicksFrozen(0);
                        }
                        continue;
                    }
                    ServerLevel sLvl = (ServerLevel) player.level();
                    BlockPos pos = player.blockPosition();
                    boolean biomaNevado = sLvl.getBiome(pos).value().coldEnoughToSnow(pos, sLvl.getSeaLevel());
                    boolean cercaCalor = tieneFuenteDeCalorCercana(sLvl, pos, 6);

                    int acumulados = TICKS_EXPOSICION_NIEVE.getOrDefault(player.getUUID(), 0);
                    if (biomaNevado && !cercaCalor) {
                        acumulados = Math.min(2400, acumulados + 20);
                    } else {
                        acumulados = Math.max(0, acumulados - 40);
                    }
                    TICKS_EXPOSICION_NIEVE.put(player.getUUID(), acumulados);

                    if (acumulados >= 300) {
                        // Más de 15 segundos (300 ticks): reduce velocidad a la mitad y aplica congelación progresiva
                        player.setTicksFrozen(Math.max(player.getTicksFrozen(), 200));
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 2, false, false, true));
                        float freezeDmg = 1.0f + Math.min(6.0f, (acumulados - 300) / 120.0f);
                        player.hurtServer(sLvl, sLvl.damageSources().freeze(), freezeDmg);
                    }
                }
            }

            // Paranoia Nocturna (Nivel 1): Nivel de luz 0 por >15s -> pasos/siseos a la espalda y Ceguera I por 2s cada 40s
            if (CursosActivos.isParanoiaNocturna() && currentTick % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                        TICKS_OSCURIDAD_PARANOIA.remove(player.getUUID());
                        continue;
                    }
                    ServerLevel sLvl = (ServerLevel) player.level();
                    BlockPos pos = player.blockPosition();
                    int blockLight = sLvl.getBrightness(LightLayer.BLOCK, pos);
                    int skyLight = Math.max(0, sLvl.getBrightness(LightLayer.SKY, pos) - sLvl.getSkyDarken());
                    int totalLight = Math.max(blockLight, skyLight);

                    int acumulados = TICKS_OSCURIDAD_PARANOIA.getOrDefault(player.getUUID(), 0);
                    if (totalLight == 0) {
                        acumulados = Math.min(2400, acumulados + 20);
                    } else {
                        acumulados = Math.max(0, acumulados - 40);
                    }
                    TICKS_OSCURIDAD_PARANOIA.put(player.getUUID(), acumulados);

                    if (acumulados >= 300) {
                        long lastTrigger = ULTIMA_PARANOIA_NOTIFICACION.getOrDefault(player.getUUID(), -1000L);
                        if (sLvl.getGameTime() - lastTrigger >= 800L) {
                            ULTIMA_PARANOIA_NOTIFICACION.put(player.getUUID(), sLvl.getGameTime());
                            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, true));

                            Vec3 look = player.getLookAngle();
                            double sx = player.getX() - look.x * 2.5;
                            double sy = player.getY();
                            double sz = player.getZ() - look.z * 2.5;
                            if (ThreadLocalRandom.current().nextBoolean()) {
                                sLvl.playSound(null, sx, sy, sz, SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, 1.3f, 0.95f);
                            } else {
                                sLvl.playSound(null, sx, sy, sz, SoundEvents.ZOMBIE_STEP, SoundSource.HOSTILE, 1.5f, 0.8f);
                            }
                        }
                    }
                }
            }

            // Mares Ácidos (Nivel 6): Agua corrosiva en Overworld (2 corazones/s y desgaste x3 de armadura)
            if (CursosActivos.isMaresAcidos() && currentTick % 20 == 0) {
                EquipmentSlot[] armorSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (player.level().dimension().equals(Level.OVERWORLD) && (player.isInWater() || player.isUnderWater())) {
                        ServerLevel sLvl = (ServerLevel) player.level();
                        player.hurtServer(sLvl, sLvl.damageSources().magic(), 4.0f);
                        for (EquipmentSlot slot : armorSlots) {
                            ItemStack piece = player.getItemBySlot(slot);
                            if (!piece.isEmpty() && piece.isDamageableItem()) {
                                piece.hurtAndBreak(3, player, slot);
                            }
                        }
                        sLvl.sendParticles(ParticleTypes.ITEM_SLIME, player.getX(), player.getY() + 0.6, player.getZ(), 14, 0.35, 0.45, 0.35, 0.05);
                        sLvl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, 0.65f, 1.3f);
                    } else if (player.level().dimension().equals(Level.OVERWORLD)
                            && player.getVehicle() instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat boat
                            && boat.isInWater()) {
                        ServerLevel sLvl = (ServerLevel) player.level();
                        int boatId = boat.getId();
                        int segs = BARCOS_ACIDOS_SEGUNDOS.getOrDefault(boatId, 0) + 1;
                        sLvl.sendParticles(ParticleTypes.ITEM_SLIME, boat.getX(), boat.getY() + 0.3, boat.getZ(), 10, 0.5, 0.15, 0.5, 0.04);
                        sLvl.sendParticles(ParticleTypes.SMOKE, boat.getX(), boat.getY() + 0.4, boat.getZ(), 5, 0.4, 0.1, 0.4, 0.02);
                        sLvl.playSound(null, boat.getX(), boat.getY(), boat.getZ(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5f, 1.4f);
                        if (segs >= 11) {
                            BARCOS_ACIDOS_SEGUNDOS.remove(boatId);
                            sLvl.playSound(null, boat.getX(), boat.getY(), boat.getZ(), SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1.4f, 0.7f);
                            boat.discard();
                            player.sendOverlayMessage(Component.literal("§2☠ ¡El mar ácido ha corroído y destruido tu barco!"));
                        } else {
                            BARCOS_ACIDOS_SEGUNDOS.put(boatId, segs);
                        }
                    }
                }
            }

            // Tensión Muscular (Nivel 4): tensar arco o ballesta >3s (60 ticks) fatiga los brazos
            if (CursosActivos.isTensionMuscular() && currentTick % 2 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (player.isUsingItem()) {
                        ItemStack using = player.getUseItem();
                        if (using.is(Items.BOW) || using.is(Items.CROSSBOW)) {
                            int ticks = player.getTicksUsingItem();
                            if (ticks >= 60) {
                                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, false, false, true));
                                player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 1, false, false, true));

                                if (currentTick % 4 == 0) {
                                    player.sendSystemMessage(Component.literal("§c💪 ¡Tus brazos tiemblan de fatiga por tensar demasiado el arma!"), true);
                                    ServerLevel sLvl = (ServerLevel) player.level();
                                    sLvl.sendParticles(ParticleTypes.CRIT, player.getX(), player.getEyeY(), player.getZ(), 2, 0.15, 0.15, 0.15, 0.05);
                                    float jitterPitch = (ThreadLocalRandom.current().nextFloat() - 0.5f) * 3.5f;
                                    float jitterYaw = (ThreadLocalRandom.current().nextFloat() - 0.5f) * 4.5f;
                                    player.connection.teleport(
                                            new PositionMoveRotation(Vec3.ZERO, Vec3.ZERO, jitterYaw, jitterPitch),
                                            Set.of(Relative.X, Relative.Y, Relative.Z, Relative.Y_ROT, Relative.X_ROT,
                                                    Relative.DELTA_X, Relative.DELTA_Y, Relative.DELTA_Z));
                                }

                                if (ticks >= 120) {
                                    player.stopUsingItem();
                                    player.getCooldowns().addCooldown(using, 40);
                                    player.sendSystemMessage(Component.literal("§4💪 ¡Tus brazos han colapsado por el cansancio!"), true);
                                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_BREAK, SoundSource.PLAYERS, 1.0f, 1.5f);
                                }
                            }
                        }
                    }
                }
            }

            // Anomalía Gravitacional (Nivel 6): saltar en el End deja flotando en caída lenta durante 3 segundos
            if (CursosActivos.isAnomaliaGravitacional()) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (player.level().dimension().equals(Level.END)) {
                        boolean wasOnGround = JUGADORES_SUELO_PREVIO.getOrDefault(player.getUUID(), true);
                        boolean nowOnGround = player.onGround();
                        JUGADORES_SUELO_PREVIO.put(player.getUUID(), nowOnGround);
                        if (wasOnGround && !nowOnGround && player.getDeltaMovement().y > 0.18
                                && !player.isInWater() && !player.isPassenger() && !player.isFallFlying()) {
                            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, false, false, true));
                        }
                    }
                }
            }

            // Procesar raptos aéreos activos de Phantoms Raptores (subir hasta +8 bloques y soltar)
            if (!RAPTOS_PHANTOM.isEmpty()) {
                procesarRaptosPhantom(server, currentTick);
            }
            if (!ARRASTRES_PYKETE.isEmpty()) {
                procesarArrastresPykete(server);
            }

            // Esqueletos con Espada (Nivel 1), Bruja Reflejante (Nivel 2) y Brujas Nigromantes (Nivel 3)
            if ((CursosActivos.isEsqueletosConEspada() || CursosActivos.isBrujaReflejante() || CursosActivos.isBrujasNigromantes()) && currentTick % 5 == 0) {
                procesarEsqueletosYBrujas(server, currentTick);
            }

            // Parece que va´ llover (Nivel 6): Tormentas frecuentes y rayos atraídos por armadura y herramientas metálicas
            if (CursosActivos.isPareceQueVaALlover()) {
                ServerLevel overworld = server.overworld();
                // Aumentar la frecuencia de tormentas eléctricas si está despejado
                if (currentTick % 900 == 0 && !overworld.isThundering()) {
                    if (ThreadLocalRandom.current().nextFloat() < 0.20f) {
                        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "weather thunder 6000");
                        server.getPlayerList().broadcastSystemMessage(
                                Component.literal("§8⚡ El cielo se oscurece con truenos retumbantes... Parece que va´ llover..."), false);
                    }
                }

                // Durante tormenta eléctrica en el Overworld
                if (overworld.isThundering()) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                            TICKS_AVISO_RAYO.remove(player.getUUID());
                            continue;
                        }
                        if (!player.level().dimension().equals(Level.OVERWORLD)) continue;

                        UUID pid = player.getUUID();
                        ServerLevel sLvl = (ServerLevel) player.level();
                        boolean bajoTecho = !sLvl.canSeeSky(player.blockPosition())
                                || sLvl.getHeight(Heightmap.Types.MOTION_BLOCKING, player.getBlockX(), player.getBlockZ()) > player.getBlockY() + 1;
                        boolean tieneMetal = tieneConductorEquipado(player);

                        if (TICKS_AVISO_RAYO.containsKey(pid)) {
                            // Si se refugió bajo techo, el rayo se cancela
                            if (bajoTecho) {
                                TICKS_AVISO_RAYO.remove(pid);
                                player.sendSystemMessage(Component.literal("§a⚡ El techo bloquea la atracción del rayo..."), true);
                                sLvl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
                                continue;
                            }
                            // Si se despojó completamente de la armadura y no sostiene metales, se cancela el rayo
                            if (!tieneMetal) {
                                TICKS_AVISO_RAYO.remove(pid);
                                player.sendSystemMessage(Component.literal("§a⚡ La carga eléctrica se ha disipado a tierra..."), true);
                                sLvl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
                                continue;
                            }

                            // Contador de aviso previo con partículas de estática
                            int remaining = TICKS_AVISO_RAYO.get(pid);
                            remaining--;
                            if (remaining > 0) {
                                TICKS_AVISO_RAYO.put(pid, remaining);
                                if (currentTick % 2 == 0) {
                                    sLvl.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                                            player.getX(), player.getY() + 1.0, player.getZ(),
                                            6, 0.35, 0.55, 0.35, 0.05);
                                }
                                if (remaining % 20 == 0) {
                                    int segs = remaining / 20;
                                    player.sendSystemMessage(
                                            Component.literal("§c⚡ ¡Rayo inminente en " + segs + "s! ¡Busca techo o suelta metales!"), true);
                                    sLvl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.7f, 0.5f);
                                }
                            } else {
                                // Expiró el tiempo de aviso y sigue expuesto: impacto fulminante
                                TICKS_AVISO_RAYO.remove(pid);
                                EntityType<?> boltType = getLightningBoltType();
                                if (boltType != null) {
                                    Entity bolt = boltType.create(sLvl, EntitySpawnReason.EVENT);
                                    if (bolt != null) {
                                        bolt.setPos(player.getX(), player.getY(), player.getZ());
                                        sLvl.addFreshEntity(bolt);
                                    }
                                }
                                // Daño directo de 5 corazones completos (10.0f)
                                player.hurtServer(sLvl, sLvl.damageSources().lightningBolt(), 10.0f);

                                int previos = RAYOS_IMPACTADOS.getOrDefault(pid, 0);
                                RAYOS_IMPACTADOS.put(pid, previos + 1);
                            }
                        } else {
                            // Si está bajo techo, no entra en la probabilidad de que le caiga un rayo
                            if (bajoTecho || !tieneMetal) {
                                continue;
                            }

                            // Evaluación periódica de selección cada 200 ticks (10s)
                            if (currentTick % 200 == 0) {
                                int previos = RAYOS_IMPACTADOS.getOrDefault(pid, 0);
                                float prob;
                                if (previos == 0) {
                                    prob = 0.15f; // 15% base
                                } else if (previos == 1) {
                                    prob = 0.45f; // +30% tras el primer impacto
                                } else {
                                    prob = Math.min(0.95f, 0.45f + (previos - 1) * 0.05f); // +5% acumulativo adicional
                                }

                                if (ThreadLocalRandom.current().nextFloat() < prob) {
                                    // Primer rayo: 10s (200 ticks). A partir del segundo disminuye 5s -> 5s (100 ticks)
                                    int avisoTicks = (previos == 0) ? 200 : 100;
                                    TICKS_AVISO_RAYO.put(pid, avisoTicks);
                                    int segsInicial = avisoTicks / 20;
                                    player.sendSystemMessage(
                                            Component.literal("§e⚡ ¡La estática eriza tu piel! ¡Rayo en " + segsInicial + "s! ¡Busca techo o suelta metales!"), true);
                                    sLvl.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, 0.4f, 1.8f);
                                }
                            }
                        }
                    }
                } else {
                    TICKS_AVISO_RAYO.clear();
                }
            }

            // Intrusos Calavéricos: spawn nocturno de Wither Skeletons en Overworld
            if (CursosActivos.isIntrusosCalavericos() && currentTick % 60 == 0) {
                EntityType<?> wsType = getWitherSkeletonType();
                if (wsType != null) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (!player.isAlive()) continue;
                        if (!player.level().dimension().equals(Level.OVERWORLD)) continue;

                        ServerLevel serverLevel = (ServerLevel) player.level();
                        if (!serverLevel.isDarkOutside() || serverLevel.getDifficulty() == Difficulty.PEACEFUL) continue;

                        var nearbyWS = serverLevel.getEntities(
                                player,
                                player.getBoundingBox().inflate(64.0),
                                entity -> entity.getType() == wsType && entity.isAlive()
                        );
                        if (nearbyWS.size() >= 4) continue;

                        if (ThreadLocalRandom.current().nextFloat() >= 0.45f) continue;

                        intentarSpawnearWitherSkeletonNoche(serverLevel, player.blockPosition(), wsType);
                    }
                }
            }

            // Fuego Fatuo: daño continuo sin armadura completa en el Nether
            if (CursosActivos.isFuegoFatuo()) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (player.tickCount % 20 != 0) continue;
                    if (!player.level().dimension().equals(Level.NETHER)) continue;

                    if (!tieneArmorCompleta(player)) {
                        player.igniteForTicks(40);
                    }
                }
            }

            // Wardens: aparición en Deep Dark con tiempo de calma configurado
            if (CursosActivos.isWardensDeepDark()) {
                EntityType<?> wardenType = getWardenType();
                if (wardenType != null) {
                    if (currentTick % 40 == 0) {
                        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                            if (!player.isAlive()) continue;
                            if (!player.level().dimension().equals(Level.OVERWORLD)) continue;

                            ServerLevel serverLevel = (ServerLevel) player.level();
                            BlockPos playerPos = player.blockPosition();

                            boolean enDeepDark = serverLevel.getBiome(playerPos).is(Biomes.DEEP_DARK);
                            if (!enDeepDark && playerPos.getY() > 15) continue;

                            var nearbyWardens = serverLevel.getEntities(
                                    player,
                                    player.getBoundingBox().inflate(48.0),
                                    entity -> entity.getType() == wardenType && entity.isAlive()
                            );
                            if (!nearbyWardens.isEmpty()) continue;

                            if (ThreadLocalRandom.current().nextFloat() >= 0.35f) continue;

                            intentarSpawnearWarden(serverLevel, playerPos, wardenType, 40, 8, 26);
                        }
                    }
                }
            }

            // PERMADEATH: bloqueo continuo de regeneración pasiva
            if (CursosActivos.isPermadeath() && currentTick % 40 == 0) {
                for (ServerLevel lvl : server.getAllLevels()) {
                    if (lvl.getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION)) {
                        lvl.getGameRules().set(GameRules.NATURAL_HEALTH_REGENERATION, false, server);
                    }
                }
            }

            // ¡Apocalipsis Minecraft !!!! (Nivel 6): Rastrear sangre de jugadores heridos
            if (CursosActivos.isApocalipsisMinecraftTotal() && currentTick % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive()) continue;
                    if (player.getHealth() < player.getMaxHealth()) {
                        ServerLevel sLvl = (ServerLevel) player.level();
                        List<Zombie> zombies = sLvl.getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(48.0),
                                z -> z.isAlive() && !esEntidadCordura(z));
                        for (Zombie z : zombies) {
                            if (z.getTarget() == null || z.getTarget() != player) {
                                z.setTarget(player);
                            }
                            z.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 0, false, false, false));
                        }
                        if (currentTick % 40 == 0) {
                            sLvl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, player.getX(), player.getY() + 0.6, player.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
                        }
                    }
                }
            }

            // ¡Apocalipsis Minecraft !!!! (Nivel 6): Apilar zombies en torres si el jugador está elevado (Anti-Pilares)
            if (CursosActivos.isApocalipsisMinecraftTotal() && currentTick % 10 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    List<Zombie> nearbyZombies = sLvl.getEntitiesOfClass(Zombie.class, player.getBoundingBox().inflate(20.0, 10.0, 20.0),
                            z -> z.isAlive() && !esEntidadCordura(z));
                    if (nearbyZombies.isEmpty()) continue;

                    double pX = player.getX();
                    double pZ = player.getZ();

                    List<Zombie> groundZombies = new ArrayList<>();
                    for (Zombie z : nearbyZombies) {
                        if (!z.isPassenger()) {
                            groundZombies.add(z);
                        }
                    }
                    if (groundZombies.isEmpty()) continue;

                    groundZombies.sort(Comparator.comparingDouble(z -> z.distanceToSqr(pX, z.getY(), pZ)));
                    Zombie baseZombie = groundZombies.get(0);

                    if (player.getY() - baseZombie.getY() >= 1.8) {
                        for (Zombie z : groundZombies) {
                            if (z.getTarget() == null || z.getTarget() != player) {
                                z.setTarget(player);
                            }
                            double horizDistSq = z.distanceToSqr(pX, z.getY(), pZ);
                            if (horizDistSq > 4.0) {
                                z.getNavigation().moveTo(pX, baseZombie.getY(), pZ, 1.25);
                            }
                        }

                        double baseDistSq = baseZombie.distanceToSqr(pX, baseZombie.getY(), pZ);
                        if (baseDistSq <= 12.25) {
                            Zombie topZombie = baseZombie;
                            int towerHeight = 1;
                            while (!topZombie.getPassengers().isEmpty()) {
                                Entity rider = topZombie.getFirstPassenger();
                                if (rider instanceof Zombie rz && rz.isAlive()) {
                                    topZombie = rz;
                                    towerHeight++;
                                } else {
                                    break;
                                }
                            }

                            double heightDiff = player.getY() - topZombie.getY();
                            if (heightDiff >= 1.2 && towerHeight < 5) {
                                for (int i = 1; i < groundZombies.size(); i++) {
                                    Zombie climber = groundZombies.get(i);
                                    if (climber != baseZombie && !climber.isPassenger() && climber.getPassengers().isEmpty()) {
                                        double climberDistSq = climber.distanceToSqr(pX, climber.getY(), pZ);
                                        if (climberDistSq <= 20.25) {
                                            climber.setPos(topZombie.getX(), topZombie.getY() + 1.8, topZombie.getZ());
                                            boolean mounted = climber.startRiding(topZombie, true, true);
                                            if (mounted) {
                                                climber.setTarget(player);
                                                sLvl.getChunkSource().sendToTrackingPlayers(topZombie, new ClientboundSetPassengersPacket(topZombie));
                                                sLvl.getChunkSource().sendToTrackingPlayers(climber, new ClientboundSetPassengersPacket(climber));
                                                sLvl.playSound(null, topZombie.getX(), topZombie.getY(), topZombie.getZ(),
                                                        SoundEvents.ZOMBIE_AMBIENT, SoundSource.HOSTILE, 1.0f, 1.2f);
                                                sLvl.sendParticles(ParticleTypes.ANGRY_VILLAGER, topZombie.getX(), topZombie.getY() + 1.8, topZombie.getZ(), 5, 0.2, 0.2, 0.2, 0.0);
                                            }
                                            break;
                                        }
                                    }
                                }
                            }

                            if (topZombie.distanceToSqr(player) <= 9.0 && currentTick % 20 == 0) {
                                topZombie.doHurtTarget(sLvl, player);
                            }
                        }
                    }
                }
            }

            // Luna de Sangre (Nivel 6) y Eclipse Solar (Nivel 6): Ciclos diarios de probabilidad (5%)
            ServerLevel overworld = server.overworld();
            if (overworld != null) {
                long clockTime = overworld.getOverworldClockTime();
                long dayTime = ((clockTime % 24000L) + 24000L) % 24000L;
                long dayNumber = Math.floorDiv(clockTime, 24000L);

                if (dayTime >= 12000L && dayTime < 12500L && CursosActivos.getUltimoDiaBloodMoon() != dayNumber) {
                    CursosActivos.setUltimoDiaBloodMoon(dayNumber);
                    if (CursosActivos.isMaldicionLunaDeSangre() && !CursosActivos.isBloodMoonActive()) {
                        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
                            CursosActivos.setBloodMoonActive(true);
                            sincronizarLunaSangreClientes(server);
                            LOGGER.info("[PermaRuleta] ¡Luna de Sangre activada para la noche del día {}!", dayNumber);
                        }
                    }
                    RuletaPersistencia.guardar(server);
                }

                if (CursosActivos.isBloodMoonActive() && (dayTime >= 23000L || dayTime < 12000L)) {
                    CursosActivos.setBloodMoonActive(false);
                    RuletaPersistencia.guardar(server);
                    sincronizarLunaSangreClientes(server);
                    LOGGER.info("[PermaRuleta] La Luna de Sangre ha finalizado al llegar el amanecer.");
                }

                // Eclipse Solar (Nivel 6): 5% de probabilidad cada mañana (tick 500-1000) y fin al anochecer (tick 12000)
                if (dayTime >= 500L && dayTime < 1000L && CursosActivos.getUltimoDiaEclipse() != dayNumber) {
                    CursosActivos.setUltimoDiaEclipse(dayNumber);
                    if (CursosActivos.isEclipseSolar() && !CursosActivos.isEclipseActive()) {
                        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
                            CursosActivos.setEclipseActive(true);
                            sincronizarLunaSangreClientes(server);
                            LOGGER.info("[PermaRuleta] ¡Eclipse Solar activado para el día {}!", dayNumber);
                        }
                    }
                    RuletaPersistencia.guardar(server);
                }

                if (CursosActivos.isEclipseActive() && dayTime >= 12000L) {
                    CursosActivos.setEclipseActive(false);
                    RuletaPersistencia.guardar(server);
                    sincronizarLunaSangreClientes(server);
                    LOGGER.info("[PermaRuleta] El Eclipse Solar ha finalizado al llegar la noche.");
                }

                // Spawns y conducción aérea del Eclipse Solar (Strays con Lanza de Diamante Filo II en Phantoms y Brujas en Murciélagos)
                if (CursosActivos.isEclipseActive() && overworld.getDifficulty() != Difficulty.PEACEFUL) {
                    if (currentTick % 80 == 0) {
                        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                            if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                            if (!player.level().dimension().equals(Level.OVERWORLD)) continue;
                            intentarSpawnearJineteEclipse(overworld, player);
                        }
                    }
                    if (currentTick % 10 == 0) {
                        for (Entity entity : overworld.getAllEntities()) {
                            if (entity instanceof Bat bat && bat.isAlive() && bat.entityTags().contains("eclipse_bat")) {
                                bat.setResting(false);
                                Player nearest = overworld.getNearestPlayer(
                                        bat.getX(), bat.getY(), bat.getZ(),
                                        48.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                                );
                                if (nearest != null) {
                                    double dx = nearest.getX() - bat.getX();
                                    double dy = (nearest.getY() + 2.5) - bat.getY();
                                    double dz = nearest.getZ() - bat.getZ();
                                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                                    if (dist > 2.5) {
                                        bat.setDeltaMovement(
                                                (dx / dist) * 0.28,
                                                (dy / dist) * 0.20,
                                                (dz / dist) * 0.28
                                        );
                                    }
                                    if (bat.getFirstPassenger() instanceof Witch witch && witch.isAlive()) {
                                        witch.setTarget(nearest);
                                    }
                                }
                            } else if (entity instanceof Phantom phantom && phantom.isAlive() && phantom.entityTags().contains("eclipse_inmune_sol")) {
                                Player nearest = overworld.getNearestPlayer(
                                        phantom.getX(), phantom.getY(), phantom.getZ(),
                                        64.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                                );
                                if (nearest != null) {
                                    phantom.setTarget(nearest);
                                    if (phantom.getFirstPassenger() instanceof Stray stray && stray.isAlive()) {
                                        stray.setTarget(nearest);
                                        if (stray.distanceToSqr(nearest) <= 9.0 && currentTick % 20 == 0) {
                                            stray.doHurtTarget(overworld, nearest);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (CursosActivos.isBloodMoonActive() && currentTick % 10 == 0) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (player.isSleeping() && player.level().dimension().equals(Level.OVERWORLD)) {
                            player.stopSleepInBed(true, true);
                            player.sendOverlayMessage(
                                    Component.literal("No puedes descansar durante la Luna de Sangre...")
                                            .withStyle(ChatFormatting.RED)
                            );
                        }
                    }
                }

                // Luna de Sangre (Nivel 6): Aplicar efectos aleatorios a todos los monstruos de la noche
                if (CursosActivos.isBloodMoonActive() && currentTick % 40 == 0) {
                    for (Entity entity : overworld.getAllEntities()) {
                        if (entity instanceof Monster monster && monster.isAlive()
                                && !monster.entityTags().contains("bloodmoon_buff_evaluado")) {
                            aplicarBuffsLunaDeSangre(monster);
                        }
                    }
                }
            }

            // Inventario Pesado (Nivel 1): Impide correr si todos los huecos del inventario están ocupados
            if (CursosActivos.isInventarioPesado() && currentTick % 5 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    if (tieneInventarioLleno(player)) {
                        if (player.isSprinting()) {
                            player.setSprinting(false);
                        }
                        player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 15, 0, true, false, true));
                    }
                }
            }

            // Ojos en la Oscuridad (Nivel 1): Endermans se vuelven hostiles a menos de 3 bloques sin mirarlos
            if (CursosActivos.isOjosEnLaOscuridad() && currentTick % 10 == 0) {
                EntityType<?> endermanType = getEndermanType();
                if (endermanType != null) {
                    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                        ServerLevel sLvl = (ServerLevel) player.level();
                        List<Mob> nearbyEndermen = sLvl.getEntitiesOfClass(
                                Mob.class,
                                player.getBoundingBox().inflate(3.0),
                                e -> e.isAlive() && e.getType() == endermanType && e.distanceToSqr(player) <= 9.0
                        );
                        for (Mob enderman : nearbyEndermen) {
                            if (enderman.getTarget() != player) {
                                enderman.setTarget(player);
                                if (enderman instanceof NeutralMob neutral) {
                                    neutral.startPersistentAngerTimer();
                                }
                                sLvl.playSound(null, enderman.getX(), enderman.getY(), enderman.getZ(),
                                        SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 1.0f, 1.0f);
                            }
                        }
                    }
                }
            }

            // Procesamiento de Vórtices de Implosión Antimateria activos (2.5s = 50 ticks de succión + colapso letal)
            if (!VORTICES_ANTIMATERIA.isEmpty()) {
                var iter = VORTICES_ANTIMATERIA.iterator();
                while (iter.hasNext()) {
                    VorticeAntimateria v = iter.next();
                    ServerLevel lvl = v.level();
                    if (currentTick < v.tickFin()) {
                        lvl.sendParticles(ParticleTypes.REVERSE_PORTAL, v.x(), v.y() + 1.0, v.z(), 35, 1.8, 1.8, 1.8, 0.35);
                        lvl.sendParticles(ParticleTypes.PORTAL, v.x(), v.y() + 1.0, v.z(), 40, 2.5, 2.5, 2.5, 0.6);
                        lvl.sendParticles(ParticleTypes.SQUID_INK, v.x(), v.y() + 1.0, v.z(), 12, 0.6, 0.6, 0.6, 0.05);
                        if (currentTick % 5 == 0) {
                            lvl.playSound(null, v.x(), v.y(), v.z(), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 1.6f, 0.5f);
                        }

                        AABB area = new AABB(v.x() - 18.0, v.y() - 18.0, v.z() - 18.0, v.x() + 18.0, v.y() + 18.0, v.z() + 18.0);
                        List<Entity> succionados = lvl.getEntities((Entity) null, area,
                                e -> e.isAlive() && !e.isSpectator() && !(e instanceof Player p && p.isCreative()));
                        for (Entity target : succionados) {
                            double dx = v.x() - target.getX();
                            double dy = (v.y() + 0.5) - target.getY();
                            double dz = v.z() - target.getZ();
                            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                            if (dist <= 18.0 && dist > 0.25) {
                                boolean lineaLibre = tieneLineaFisicaRana(lvl, target,
                                        new Vec3(v.x(), v.y() + 0.8, v.z()),
                                        target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
                                double factorCobertura = lineaLibre ? 1.0 : 0.42;
                                double pull = (0.22 + (1.0 - (dist / 18.0)) * 0.28) * factorCobertura;
                                Vec3 nextVel = new Vec3(
                                        target.getDeltaMovement().x * 0.4 + (dx / dist) * pull,
                                        target.getDeltaMovement().y * 0.4 + (dy / dist) * pull,
                                        target.getDeltaMovement().z * 0.4 + (dz / dist) * pull
                                );
                                double speedSq = nextVel.lengthSqr();
                                if (speedSq > 0.9025) {
                                    nextVel = nextVel.scale(0.95 / Math.sqrt(speedSq));
                                }
                                target.setDeltaMovement(nextVel);
                                if (target instanceof ServerPlayer sp) {
                                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                                }
                            }
                        }
                    } else {
                        iter.remove();
                        lvl.sendParticles(ParticleTypes.SONIC_BOOM, v.x(), v.y() + 1.0, v.z(), 3, 0.5, 0.5, 0.5, 0.0);
                        lvl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, v.x(), v.y() + 1.0, v.z(), 4, 1.0, 1.0, 1.0, 0.0);
                        lvl.sendParticles(ParticleTypes.WITCH, v.x(), v.y() + 1.0, v.z(), 120, 2.5, 2.5, 2.5, 0.15);
                        lvl.playSound(null, v.x(), v.y(), v.z(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 2.5f, 0.6f);
                        lvl.playSound(null, v.x(), v.y(), v.z(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 0.5f);

                        AABB collapseArea = new AABB(v.x() - 12.0, v.y() - 12.0, v.z() - 12.0, v.x() + 12.0, v.y() + 12.0, v.z() + 12.0);
                        List<LivingEntity> victims = lvl.getEntitiesOfClass(LivingEntity.class, collapseArea,
                                e -> e.isAlive() && !e.isSpectator() && !(e instanceof Player p && p.isCreative()));
                        for (LivingEntity victim : victims) {
                            double dist = Math.sqrt(victim.distanceToSqr(v.x(), v.y(), v.z()));
                            if (dist <= 6.0) {
                                victim.hurtServer(lvl, lvl.damageSources().magic(), 150.0f);
                            } else if (dist <= 12.0) {
                                float dmg = (float) (45.0 * (1.0 - (dist - 6.0) / 6.0));
                                victim.hurtServer(lvl, lvl.damageSources().magic(), Math.max(10.0f, dmg));
                            }
                        }
                    }
                }
            }

            // Sombra Parpadeante (Nivel 5): Teletransporte a la espalda al mirarlos y pulso psíquico hacia sus ojos si miras al suelo
            if (CursosActivos.isSombraParpadeante() && currentTick % 4 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                        sincronizarSombraParpadeanteJugador(player, -1, false);
                        continue;
                    }
                    procesarSombraParpadeanteJugador(player, (ServerLevel) player.level(), currentTick);
                }
            } else if (!CursosActivos.isSombraParpadeante()
                    && (!SOMBRA_TARGET_SYNC_JUGADOR.isEmpty() || !SOMBRA_SILENCIO_SYNC_JUGADOR.isEmpty())) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    sincronizarSombraParpadeanteJugador(player, -1, false);
                }
                SOMBRA_TARGET_SYNC_JUGADOR.clear();
                SOMBRA_SILENCIO_SYNC_JUGADOR.clear();
                ULTIMO_PULSO_SOMBRA_JUGADOR.clear();
            }

            if (!HIELO_TEMPORAL_NIGROMANTE.isEmpty() && currentTick % 5 == 0) {
                Iterator<Map.Entry<net.minecraft.core.GlobalPos, HieloTemporal>> hIt = HIELO_TEMPORAL_NIGROMANTE.entrySet().iterator();
                while (hIt.hasNext()) {
                    HieloTemporal ht = hIt.next().getValue();
                    if (currentTick >= ht.expiryTick()) {
                        if (ht.level().isLoaded(ht.pos())) {
                            BlockState st = ht.level().getBlockState(ht.pos());
                            if (st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE)) {
                                BlockState restore = (ht.prevState().is(Blocks.PACKED_ICE) || ht.prevState().is(Blocks.BLUE_ICE))
                                        ? Blocks.AIR.defaultBlockState() : ht.prevState();
                                ht.level().setBlock(ht.pos(), restore, Block.UPDATE_ALL);
                                ht.level().sendParticles(ParticleTypes.SNOWFLAKE,
                                        ht.pos().getX() + 0.5, ht.pos().getY() + 0.5, ht.pos().getZ() + 0.5,
                                        3, 0.25, 0.25, 0.25, 0.02);
                            }
                            hIt.remove();
                        } else if (currentTick >= ht.expiryTick() + 12000L) {
                            hIt.remove();
                        }
                    }
                }
            }

            boolean tick2 = (currentTick % 2 == 0);
            boolean tick4 = (currentTick % 4 == 0);
            boolean tick5 = (currentTick % 5 == 0);
            boolean tick10 = (currentTick % 10 == 0);
            boolean tick15 = (currentTick % 15 == 0);
            boolean tick20 = (currentTick % 20 == 0);
            boolean tick30 = (currentTick % 30 == 0);
            boolean tick40 = (currentTick % 40 == 0);
            boolean tick60 = (currentTick % 60 == 0);

            for (ServerLevel lvl : server.getAllLevels()) {
                boolean isOverworld = lvl.dimension().equals(Level.OVERWORLD);
                boolean isNether = lvl.dimension().equals(Level.NETHER);
                List<Stray> nigromantes = tick5 ? new ArrayList<>() : List.of();
                List<Creeper> fantasmas = new ArrayList<>();
                List<Creeper> termonucleares = tick5 ? new ArrayList<>() : List.of();
                List<Creeper> avispones = tick2 ? new ArrayList<>() : List.of();
                List<Creeper> cosmicos = (tick2 && CursosActivos.isCreeperCosmico()) ? new ArrayList<>() : List.of();
                List<IronGolem> colosos = new ArrayList<>();
                List<Raider> raidersIllusioner = (tick40 && CursosActivos.isAdivinaQuien()) ? new ArrayList<>() : List.of();
                List<Drowned> drownedMonturas = (tick40 && CursosActivos.isMonturaAcuatica()) ? new ArrayList<>() : List.of();

                for (Entity entity : lvl.getAllEntities()) {
                    if (!entity.isAlive()) continue;

                    if (entity instanceof net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball sf
                            && sf.entityTags().contains("brasa_coloso")) {
                        lvl.sendParticles(ParticleTypes.FLAME, sf.getX(), sf.getY(), sf.getZ(), 3, 0.12, 0.12, 0.12, 0.02);
                        lvl.sendParticles(ParticleTypes.LAVA, sf.getX(), sf.getY(), sf.getZ(), 1, 0.05, 0.05, 0.05, 0.0);
                        continue;
                    }

                    if (entity.entityTags().contains("alucinacion_cordura")) {
                        if (entity instanceof Creeper c) {
                            c.setSwellDir(-1);
                        }
                        if (!CursosActivos.isCordura() || entity.tickCount > 400) {
                            lvl.sendParticles(ParticleTypes.LARGE_SMOKE, entity.getX(), entity.getY() + 0.9, entity.getZ(), 10, 0.3, 0.4, 0.3, 0.02);
                            entity.discard();
                            continue;
                        }
                        if (tick10 && entity instanceof Mob mob) {
                            if (mob.getTarget() instanceof ServerPlayer targetSp && !puedeVerAlucinacion(targetSp.getUUID())) {
                                mob.setTarget(null);
                            }
                            if (mob.getTarget() == null) {
                                Player nearestLow = lvl.getNearestPlayer(
                                        mob.getX(), mob.getY(), mob.getZ(),
                                        24.0,
                                        e -> e instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()
                                                && puedeVerAlucinacion(sp.getUUID())
                                );
                                if (nearestLow != null) {
                                    mob.setTarget(nearestLow);
                                }
                            }
                        }
                        continue;
                    }
                    if (entity.entityTags().contains("pesadilla_materializada")) {
                        if (!CursosActivos.isCordura() || entity.tickCount > 1200) {
                            lvl.sendParticles(ParticleTypes.SCULK_SOUL, entity.getX(), entity.getY() + 0.9, entity.getZ(), 8, 0.3, 0.4, 0.3, 0.03);
                            entity.discard();
                            continue;
                        }
                        if (tick10 && entity instanceof Mob mob) {
                            if (mob.getTarget() instanceof ServerPlayer targetSp && !estaEnCorduraMinima(targetSp.getUUID())) {
                                mob.setTarget(null);
                            }
                            if (mob.getTarget() == null) {
                                Player nearestMin = lvl.getNearestPlayer(
                                        mob.getX(), mob.getY(), mob.getZ(),
                                        28.0,
                                        e -> e instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()
                                                && estaEnCorduraMinima(sp.getUUID())
                                );
                                if (nearestMin != null) {
                                    mob.setTarget(nearestMin);
                                }
                            }
                        }
                        if (tick4) {
                            lvl.sendParticles(ParticleTypes.SCULK_SOUL, entity.getX(), entity.getY() + 1.0, entity.getZ(), 2, 0.25, 0.4, 0.25, 0.01);
                        }
                        continue;
                    }

                    if (entity instanceof Creeper creeper) {
                        if (tick40 && isOverworld && CursosActivos.isSpeedpers()
                                && !creeper.entityTags().contains("creeper_escondido")) {
                            creeper.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 1));
                        }
                        boolean esVolador = creeper.entityTags().contains("creeper_fantasma")
                                || creeper.entityTags().contains("creeper_avispon");
                        if (CursosActivos.isComoPedro() && !esVolador) {
                            procesarCreeperComoPedro(creeper, lvl, currentTick);
                        }
                        if (CursosActivos.isCreeperFantasma()
                                && !creeper.entityTags().contains("creeper_fantasma_evaluado")
                                && !creeper.entityTags().contains("creeper_avispon")) {
                            evaluarCreeperFantasma(creeper);
                        }
                        if (creeper.entityTags().contains("creeper_fantasma")) {
                            fantasmas.add(creeper);
                        }
                        if (tick2) {
                            if (CursosActivos.isCreeperCosmico() && creeper.entityTags().contains("creeper_cosmico")) {
                                cosmicos.add(creeper);
                            }
                            if (CursosActivos.isCreeperAvispon() && !creeper.entityTags().contains("creeper_avispon_evaluado")) {
                                evaluarCreeperAvispon(creeper);
                            }
                            if (creeper.entityTags().contains("creeper_avispon")) {
                                avispones.add(creeper);
                            }
                        }
                        if (tick4) {
                            if (CursosActivos.isCreeperAntimateria()
                                    && !creeper.entityTags().contains("creeper_antimateria_evaluado")
                                    && !creeper.entityTags().contains("creeper_avispon")) {
                                evaluarCreeperAntimateria(creeper);
                            }
                            if (creeper.entityTags().contains("creeper_antimateria")) {
                                lvl.sendParticles(ParticleTypes.PORTAL,
                                        creeper.getX(), creeper.getY() + 0.9, creeper.getZ(),
                                        10, 0.35, 0.6, 0.35, 0.15);
                                lvl.sendParticles(ParticleTypes.REVERSE_PORTAL,
                                        creeper.getX(), creeper.getY() + 0.9, creeper.getZ(),
                                        6, 0.3, 0.5, 0.3, 0.04);
                                lvl.sendParticles(ParticleTypes.WITCH,
                                        creeper.getX(), creeper.getY() + 0.5, creeper.getZ(),
                                        4, 0.25, 0.4, 0.25, 0.01);
                            }
                        }
                        if (tick5) {
                            if (CursosActivos.isCreeperTermonuclear()
                                    && !creeper.entityTags().contains("creeper_termonuclear_evaluado")
                                    && !creeper.entityTags().contains("creeper_avispon")) {
                                evaluarCreeperTermonuclear(creeper);
                            }
                            if (creeper.entityTags().contains("creeper_termonuclear")) {
                                termonucleares.add(creeper);
                            }
                        }
                    } else if (entity instanceof IronGolem golem) {
                        if (CursosActivos.isColosoRuina() && !golem.entityTags().contains("coloso_ruina_evaluado")) {
                            evaluarColosoRuina(golem);
                        }
                        if (golem.entityTags().contains("coloso_ruina")) {
                            colosos.add(golem);
                        } else if (tick20 && CursosActivos.isFallaMecanica()) {
                            aplicarFallaMecanica(golem, lvl);
                        }
                    } else if (entity instanceof Stray stray) {
                        if (tick40 && CursosActivos.isNigromanteCriptas()
                                && !stray.entityTags().contains("nigromante_evaluado")
                                && !stray.entityTags().contains("eclipse_inmune_sol")
                                && !stray.isPassenger()) {
                            evaluarNigromanteCriptas(stray, lvl);
                        }
                        if (tick5 && stray.entityTags().contains("nigromante_criptas")) {
                            nigromantes.add(stray);
                        }
                    } else if (entity instanceof Vindicator vindicator) {
                        if (tick40 && CursosActivos.isResistenciaFisica()) {
                            aplicarResistenciaFisica(vindicator);
                        }
                        if (tick2) {
                            if (CursosActivos.isBerserker() && !vindicator.entityTags().contains("berserker_equipado")) {
                                prepararBerserker(vindicator, lvl);
                            }
                            if (vindicator.entityTags().contains("berserker_equipado")) {
                                procesarCarreraFreneticaBerserker(vindicator, lvl, currentTick);
                            }
                        }
                        if (tick40 && CursosActivos.isAdivinaQuien() && !vindicator.entityTags().contains("illusioner_spawn_evaluado")) {
                            raidersIllusioner.add(vindicator);
                        }
                    } else if (entity instanceof Chicken chicken) {
                        if (CursosActivos.isCuccosSalvajes()) {
                            if (tick40 && !chicken.entityTags().contains("cucco_salvaje_aplicado")) {
                                aplicarCuccoSalvaje(chicken);
                            }
                            if (tick10 && chicken.entityTags().contains("cucco_enfurecido")) {
                                Player target = lvl.getNearestPlayer(
                                        chicken.getX(), chicken.getY(), chicken.getZ(),
                                        24.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                                );
                                if (target != null) {
                                    chicken.getNavigation().moveTo(target, 1.6);
                                    if (tick20 && chicken.distanceToSqr(target) <= 2.25
                                            && tieneLineaFisicaRana(lvl, chicken, chicken.getEyePosition(), target.position().add(0.0, target.getBbHeight() * 0.5, 0.0))) {
                                        target.hurtServer(lvl, lvl.damageSources().mobAttack(chicken), 2.0f);
                                    }
                                }
                            }
                        }
                    } else if (entity instanceof Camel camel) {
                        if (tick5 && CursosActivos.isCamellosFuriosos()) {
                            Player target = lvl.getNearestPlayer(
                                    camel.getX(), camel.getY(), camel.getZ(),
                                    24.0,
                                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator() && !camel.hasPassenger(p)
                            );
                            if (target != null) {
                                if (camel.isCamelSitting()) {
                                    camel.standUpInstantly();
                                }
                                camel.getLookControl().setLookAt(target, 30.0f, 30.0f);
                                camel.getNavigation().moveTo(target, 1.55);
                                if (tick20 && camel.distanceToSqr(target) <= 6.25
                                        && tieneLineaFisicaRana(lvl, camel, camel.getEyePosition(), target.position().add(0.0, target.getBbHeight() * 0.5, 0.0))) {
                                    target.hurtServer(lvl, lvl.damageSources().mobAttack(camel), 6.0f);
                                }
                            }
                        }
                    } else if (entity instanceof Rabbit rabbit) {
                        if (tick5 && (CursosActivos.isConejismo() || rabbit.entityTags().contains("conejo_conejismo"))) {
                            Player target = lvl.getNearestPlayer(
                                    rabbit.getX(), rabbit.getY(), rabbit.getZ(),
                                    20.0,
                                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                            );
                            if (target != null) {
                                rabbit.getLookControl().setLookAt(target, 30.0f, 30.0f);
                                rabbit.getNavigation().moveTo(target, 1.55);
                                if (tick20 && rabbit.distanceToSqr(target) <= 2.4
                                        && tieneLineaFisicaRana(lvl, rabbit, rabbit.getEyePosition(), target.position().add(0.0, target.getBbHeight() * 0.5, 0.0))) {
                                    target.hurtServer(lvl, lvl.damageSources().mobAttack(rabbit), 1.0f);
                                }
                            }
                        }
                    } else if (entity instanceof Ghast ghast && ghast.entityTags().contains("ghast_demoniaco")) {
                        if (ghast.getY() < 105.0) {
                            Vec3 v = ghast.getDeltaMovement();
                            ghast.setDeltaMovement(v.x, Math.max(v.y, 0.12) + 0.04, v.z);
                        } else if (ghast.getY() > 175.0) {
                            Vec3 v = ghast.getDeltaMovement();
                            ghast.setDeltaMovement(v.x, Math.min(v.y, -0.08) - 0.03, v.z);
                        }
                        if (tick10) {
                            lvl.sendParticles(ParticleTypes.DRIPPING_LAVA,
                                    ghast.getX(), ghast.getY() - 0.6, ghast.getZ(),
                                    4, 1.8, 0.6, 1.8, 0.02);
                            lvl.sendParticles(ParticleTypes.FLAME,
                                    ghast.getX(), ghast.getY() - 1.1, ghast.getZ(),
                                    2, 1.5, 0.5, 1.5, 0.01);
                            LivingEntity curTarget = ghast.getTarget();
                            if (curTarget != null && (!curTarget.isAlive() || curTarget.getY() < 95.0)) {
                                ghast.setTarget(null);
                            }
                            if (ghast.getTarget() == null) {
                                Player highTarget = lvl.getNearestPlayer(
                                        ghast.getX(), ghast.getY(), ghast.getZ(),
                                        96.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator() && p.getY() >= 95.0
                                );
                                if (highTarget != null) {
                                    ghast.setTarget(highTarget);
                                }
                            }
                        }
                    } else if (entity instanceof Bat bat) {
                        if (CursosActivos.isSuperMurcielago()) {
                            if (tick40 && !bat.entityTags().contains("super_murcielago_aplicado")) {
                                aplicarSuperMurcielago(bat);
                            }
                            if (tick2) {
                                Player target = lvl.getNearestPlayer(
                                        bat.getX(), bat.getY(), bat.getZ(),
                                        24.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                                );
                                if (target != null && tieneLineaFisicaRana(lvl, bat, bat.position(), target.getEyePosition())) {
                                    if (bat.isResting()) {
                                        bat.setResting(false);
                                    }
                                    Vec3 dir = target.getEyePosition().subtract(bat.position());
                                    if (dir.lengthSqr() > 0.01) {
                                        Vec3 vel = dir.normalize().scale(0.32);
                                        bat.setDeltaMovement(vel);
                                        float yaw = (float) (Math.atan2(vel.z, vel.x) * (180.0 / Math.PI)) - 90.0f;
                                        bat.setYRot(yaw);
                                        bat.yBodyRot = yaw;
                                        bat.yHeadRot = yaw;
                                    }
                                    if (tick20 && bat.position().distanceToSqr(target.getEyePosition()) <= 3.6) {
                                        target.hurtServer(lvl, lvl.damageSources().mobAttack(bat), 4.0f);
                                    }
                                    if (tick10 && bat.distanceToSqr(target) <= 42.25) {
                                        long lastScreech = ULTIMO_CHILLIDO_MURCIELAGO.getOrDefault(bat.getUUID(), -300L);
                                        if (currentTick - lastScreech >= 200L) {
                                            ULTIMO_CHILLIDO_MURCIELAGO.put(bat.getUUID(), currentTick);
                                            target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 40, 0));
                                            lvl.playSound(null, bat.getX(), bat.getY(), bat.getZ(),
                                                    SoundEvents.BAT_AMBIENT, SoundSource.HOSTILE, 1.3f, 1.85f);
                                            for (Bat otro : lvl.getEntitiesOfClass(Bat.class, bat.getBoundingBox().inflate(16.0), Entity::isAlive)) {
                                                if (otro.isResting()) otro.setResting(false);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else if (tick20 && CursosActivos.isAbejasAsesinas() && entity instanceof Bee bee) {
                        aplicarAbejaAsesina(bee, lvl);
                    } else if (entity instanceof Ravager ravager) {
                        if (tick40) {
                            if (CursosActivos.isCargaPesada()) {
                                aplicarCargaPesada(ravager);
                            }
                            if (CursosActivos.isAdivinaQuien() && !ravager.entityTags().contains("illusioner_spawn_evaluado")) {
                                raidersIllusioner.add(ravager);
                            }
                        }
                        if (tick10 && CursosActivos.isCargaPesada()) {
                            long lastStomp = ULTIMO_PISOTON_RAVAGER.getOrDefault(ravager.getUUID(), -200L);
                            if (currentTick - lastStomp >= 160L) {
                                Player cercano = lvl.getNearestPlayer(ravager.getX(), ravager.getY(), ravager.getZ(), 6.0,
                                        e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
                                if (cercano != null) {
                                    ULTIMO_PISOTON_RAVAGER.put(ravager.getUUID(), currentTick);
                                    lvl.playSound(null, ravager.getX(), ravager.getY(), ravager.getZ(),
                                            SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 1.8f, 0.7f);
                                    lvl.sendParticles(ParticleTypes.CLOUD, ravager.getX(), ravager.getY() + 0.3, ravager.getZ(),
                                            26, 2.5, 0.3, 2.5, 0.08);
                                    for (ServerPlayer sp : lvl.getEntitiesOfClass(ServerPlayer.class, ravager.getBoundingBox().inflate(6.0),
                                            p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                                        Vec3 push = sp.position().subtract(ravager.position()).multiply(1.0, 0.0, 1.0);
                                        push = push.lengthSqr() > 1.0E-4 ? push.normalize().scale(1.15) : new Vec3(1.0, 0.0, 0.0);
                                        sp.setDeltaMovement(push.x, 0.38, push.z);
                                        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                                        if (sp.isBlocking()) {
                                            sp.getCooldowns().addCooldown(sp.getUseItem(), 40);
                                            sp.stopUsingItem();
                                            lvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                                    SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1.1f, 0.9f);
                                        }
                                    }
                                }
                            }
                        }
                    } else if (tick40 && CursosActivos.isVexGrandes() && entity instanceof Vex vex && !vex.entityTags().contains("vex_grande_aplicado")) {
                        aplicarVexGrande(vex);
                    } else if (entity instanceof Drowned drowned) {
                        if (tick40) {
                            if (CursosActivos.isArtesMaritimos()) equiparTridenteArtesMaritimos(drowned);
                            if (CursosActivos.isPykete()) configurarPykete(drowned);
                            if (CursosActivos.isEnergiaPoseica()) aplicarEnergiaPoseica(drowned, lvl);
                            if (CursosActivos.isMonturaAcuatica()) drownedMonturas.add(drowned);
                        }
                        if (tick5 && (CursosActivos.isPykete() || drowned.entityTags().contains("pykete_arponero"))) {
                            procesarPykete(drowned, lvl, currentTick);
                        }
                        if (tick15 && CursosActivos.isMonturaAcuatica() && drowned.isPassenger()) {
                            Entity vehicle = drowned.getVehicle();
                            LivingEntity target = drowned.getTarget();
                            if (vehicle instanceof Mob mount && mount.isAlive() && target != null && target.isAlive()) {
                                mount.getNavigation().moveTo(target, 1.35);
                            }
                        }
                    } else if (tick40 && entity instanceof Zombie zombie && !esEntidadCordura(zombie)) {
                        if (CursosActivos.isApocalipsisZombie() && !zombie.entityTags().contains("apoc_evaluado")) {
                            evaluarZombieApocalipsis(zombie);
                        }
                        if (CursosActivos.isFiloMortal() && zombie.getClass() == Zombie.class && !zombie.entityTags().contains("filo_mortal_equipado")) {
                            equiparEspadaFiloMortal(zombie, lvl);
                        }
                    } else if (entity instanceof ElderGuardian elder) {
                        if (tick40 && CursosActivos.isReyDeLoProfundo() && !elder.entityTags().contains("rey_profundo_aplicado")) {
                            aplicarReyDeLoProfundo(elder);
                        }
                        if (CursosActivos.isReyDeLoProfundo() || elder.entityTags().contains("rey_profundo_aplicado")) {
                            if (tick2) {
                                List<ServerPlayer> victimasAgua = lvl.getEntitiesOfClass(ServerPlayer.class, elder.getBoundingBox().inflate(16.0),
                                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && (p.isInWater() || p.isUnderWater() || p.isPassenger()));
                                if (!victimasAgua.isEmpty()) {
                                    // Anillos espirales visibles del remolino acuático alrededor del Rey de lo Profundo
                                    double baseAng = (currentTick * 0.22) % (Math.PI * 2.0);
                                    double[] radii = {3.2, 6.5, 10.5};
                                    for (int ri = 0; ri < radii.length; ri++) {
                                        double r = radii[ri];
                                        for (int arm = 0; arm < 3; arm++) {
                                            double a = baseAng * (1.3 - ri * 0.2) + (Math.PI * 2.0 * arm) / 3.0;
                                            double px = elder.getX() + Math.cos(a) * r;
                                            double pz = elder.getZ() + Math.sin(a) * r;
                                            lvl.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, px, elder.getY() + 0.5, pz, 1, 0.12, 0.35, 0.12, 0.02);
                                            if (tick4) {
                                                lvl.sendParticles(ParticleTypes.NAUTILUS, px, elder.getY() + 0.9, pz, 1, 0.08, 0.15, 0.08, 0.02);
                                            }
                                        }
                                    }
                                    if (tick30) {
                                        lvl.playSound(null, elder.getX(), elder.getY(), elder.getZ(),
                                                SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.HOSTILE, 1.8f, 0.65f);
                                    }
                                    for (ServerPlayer sp : victimasAgua) {
                                        Vec3 toElder = elder.position().subtract(sp.position());
                                        double d = toElder.length();
                                        if (d > 2.2 && d <= 16.0) {
                                            Vec3 inward = toElder.scale(1.0 / d);
                                            Vec3 tangent = new Vec3(-inward.z, 0.0, inward.x);
                                            double factor = 0.65 + 0.35 * (1.0 - Math.min(1.0, d / 16.0));
                                            Vec3 vel = sp.getDeltaMovement().add(
                                                    inward.x * 0.095 * factor + tangent.x * 0.075 * factor,
                                                    inward.y * 0.055 * factor,
                                                    inward.z * 0.095 * factor + tangent.z * 0.075 * factor
                                            );
                                            if (vel.lengthSqr() > 0.42) {
                                                vel = vel.normalize().scale(0.64);
                                            }
                                            sp.setDeltaMovement(vel);
                                            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                                            lvl.sendParticles(ParticleTypes.BUBBLE, sp.getX(), sp.getY() + 0.8, sp.getZ(), 4, 0.35, 0.35, 0.35, 0.05);
                                        }
                                    }
                                }
                            }
                            if (tick20 && elder.getHealth() <= elder.getMaxHealth() * 0.5F && !elder.entityTags().contains("rey_profundo_escoltas")) {
                                elder.addTag("rey_profundo_escoltas");
                                EntityType<?> gType = BuiltInRegistries.ENTITY_TYPE
                                        .getOptional(Identifier.fromNamespaceAndPath("minecraft", "guardian")).orElse(null);
                                if (gType != null) {
                                    for (int i = 0; i < 2; i++) {
                                        Entity g = gType.create(lvl, EntitySpawnReason.MOB_SUMMONED);
                                        if (g != null) {
                                            double ang = i * Math.PI;
                                            g.setPos(elder.getX() + Math.cos(ang) * 2.2, elder.getY(), elder.getZ() + Math.sin(ang) * 2.2);
                                            lvl.addFreshEntity(g);
                                        }
                                    }
                                    lvl.playSound(null, elder.getX(), elder.getY(), elder.getZ(),
                                            SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 1.4f, 0.8f);
                                }
                            }
                        }
                    } else if (tick40 && entity instanceof Pillager pillager) {
                        if (CursosActivos.isEscopeta() && !pillager.entityTags().contains("escopeta_equipada")) {
                            equiparEscopetaPillager(pillager, lvl);
                        }
                        if (CursosActivos.isAdivinaQuien() && !pillager.entityTags().contains("illusioner_spawn_evaluado")) {
                            raidersIllusioner.add(pillager);
                        }
                    } else if (tick40 && CursosActivos.isAdivinaQuien() && entity instanceof Illusioner illusioner && !illusioner.entityTags().contains("illusioner_equipado")) {
                        prepararIllusioner(illusioner, lvl);
                    } else if (tick40 && CursosActivos.isAdivinaQuien() && entity instanceof Raider raider && !(entity instanceof Witch) && !raider.entityTags().contains("illusioner_spawn_evaluado")) {
                        raidersIllusioner.add(raider);
                    } else if (entity instanceof PiglinBrute brute) {
                        if (tick40 && CursosActivos.isElVerdugo() && !brute.entityTags().contains("piglin_verdugo_evaluado")) {
                            evaluarVerdugo(brute, lvl);
                        }
                        if (brute.entityTags().contains("piglin_verdugo") && brute.getHealth() <= brute.getMaxHealth() * 0.5F) {
                            procesarGiroVerdugo(brute, lvl, currentTick);
                        }
                    } else if (tick10 && entity instanceof Phantom phantom) {
                        if (CursosActivos.isPhantomAlfa() && !phantom.entityTags().contains("phantom_alfa_evaluado")) {
                            evaluarPhantomAlfa(phantom);
                        }
                        if (phantom.entityTags().contains("phantom_alfa")) {
                            ejecutarOndaPhantomAlfa(phantom, lvl, currentTick);
                        }
                        if (CursosActivos.isPhantomsRaptores()
                                && !phantom.entityTags().contains("phantom_alfa")
                                && !phantom.entityTags().contains("phantom_raptor_evaluado")) {
                            evaluarPhantomRaptor(phantom);
                        }
                    } else if (tick40 && CursosActivos.isSpiderman() && entity instanceof Spider spider && !spider.entityTags().contains("spiderman_aplicado")) {
                        aplicarSpiderman(spider);
                    } else if (tick30 && CursosActivos.isEnderGhast() && entity instanceof Ghast ghast) {
                        prepararEnderGhast(ghast, lvl);
                    } else if (entity instanceof Hoglin hoglin && hoglin.entityTags().contains("mega_hoglin")) {
                        if (tick60) hoglin.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 0));
                        if (tick4) romperBloquesMegaHoglin(hoglin, lvl);
                        if (tick20) ejecutarEmbestidaMegaHoglin(hoglin, lvl, currentTick);
                    } else if (tick20 && entity instanceof Endermite endermite && endermite.entityTags().contains("giga_endermite")) {
                        ejecutarAtaqueGigaEndermite(endermite, lvl, currentTick);
                    } else if (tick10 && CursosActivos.isGritoPrimal() && entity instanceof Enderman enderman
                            && enderman.getTarget() instanceof ServerPlayer sp
                            && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                        long lastScream = ULTIMO_GRITO_ENDERMAN.getOrDefault(enderman.getUUID(), -2000L);
                        if (currentTick - lastScream >= 1200L) {
                            ULTIMO_GRITO_ENDERMAN.put(enderman.getUUID(), currentTick);
                            aplicarGritoPrimal(sp, lvl);
                        }
                    } else if (entity instanceof MagmaCube mc) {
                        if (tick40 && isNether && CursosActivos.isColosalFusion() && !mc.entityTags().contains("colosal_fusion_evaluado")) {
                            evaluarColosalFusion(mc, lvl);
                        }
                        if (tick2 && mc.entityTags().contains("colosal_fusion")) {
                            procesarSaltoYCraterColosalFusion(mc, lvl, currentTick);
                        }
                    } else if (tick40 && entity instanceof WitherSkeleton ws) {
                        if (CursosActivos.isCazadorIgneo() && !ws.entityTags().contains("cazador_igneo_evaluado")) {
                            evaluarCazadorIgneo(ws, lvl);
                        }
                        if (CursosActivos.isIntrusosCalavericos()
                                && !ws.entityTags().contains("intruso_calaverico_equipado")
                                && !ws.entityTags().contains("cazador_igneo")) {
                            prepararIntrusoCalaverico(ws, lvl);
                        }
                    } else if (entity instanceof Slime slime
                            && (slime.entityTags().contains("slime_gigante_pantano") || slime.entityTags().contains("slime_gigante"))) {
                        UUID sid = slime.getUUID();
                        boolean estabaEnAire = SLIME_GIGANTE_EN_AIRE.getOrDefault(sid, false);
                        if (!slime.onGround()) {
                            SLIME_GIGANTE_EN_AIRE.put(sid, true);
                        } else if (estabaEnAire) {
                            SLIME_GIGANTE_EN_AIRE.put(sid, false);
                            long lastWave = ULTIMA_ONDA_SLIME_GIGANTE.getOrDefault(sid, -100L);
                            if (currentTick - lastWave >= 18L) {
                                ULTIMA_ONDA_SLIME_GIGANTE.put(sid, currentTick);
                                double lx = slime.getX();
                                double ly = slime.getY();
                                if (lvl.getFluidState(slime.blockPosition()).is(net.minecraft.tags.FluidTags.WATER)
                                        && lvl.getBlockState(slime.blockPosition().above()).isAir()) {
                                    ly = slime.getBlockY() + 0.88;
                                }
                                double lz = slime.getZ();
                                lvl.sendParticles(ParticleTypes.ITEM_SLIME, lx, ly + 0.4, lz, 55, 3.2, 0.35, 3.2, 0.22);
                                lvl.playSound(null, lx, ly, lz, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 2.4f, 0.45f);

                                // Onda circular 3D tipo Ritual de Revivir expandiéndose de 2.8 a 12.5 bloques y desvaneciéndose
                                final double radioOnda = 12.5;
                                OndaSueloPayload ondaPayload = new OndaSueloPayload(
                                        lvl.dimension().identifier().toString(),
                                        lx, ly, lz,
                                        2.8f, (float) radioOnda,
                                        1150,
                                        0x3CFF4A
                                );
                                for (ServerPlayer viewer : lvl.players()) {
                                    if (viewer.distanceToSqr(lx, ly, lz) <= 96.0 * 96.0) {
                                        ServerPlayNetworking.send(viewer, ondaPayload);
                                    }
                                }

                                AABB waveBox = new AABB(
                                        lx - radioOnda, slime.getY() - 3.5, lz - radioOnda,
                                        lx + radioOnda, slime.getY() + 4.5, lz + radioOnda
                                );
                                for (ServerPlayer sp : lvl.getEntitiesOfClass(ServerPlayer.class, waveBox,
                                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                                    double dx = sp.getX() - lx;
                                    double dz = sp.getZ() - lz;
                                    if (dx * dx + dz * dz <= radioOnda * radioOnda) {
                                        sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2));
                                    }
                                }
                            }
                        }
                        if (tick60 && slime.onGround()) {
                            Player nearest = lvl.getNearestPlayer(
                                    slime.getX(), slime.getY(), slime.getZ(),
                                    32.0,
                                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                            );
                            double vx = slime.getDeltaMovement().x;
                            double vz = slime.getDeltaMovement().z;
                            if (nearest != null) {
                                double dx = nearest.getX() - slime.getX();
                                double dz = nearest.getZ() - slime.getZ();
                                double horiz = Math.sqrt(dx * dx + dz * dz);
                                if (horiz > 0.01) {
                                    vx = (dx / horiz) * 0.95;
                                    vz = (dz / horiz) * 0.95;
                                }
                            }
                            slime.setDeltaMovement(vx, 1.45, vz);
                            SLIME_GIGANTE_EN_AIRE.put(sid, true);
                            lvl.getChunkSource().sendToTrackingPlayers(slime, new ClientboundSetEntityMotionPacket(slime));
                            lvl.playSound(null, slime.getX(), slime.getY(), slime.getZ(),
                                    SoundEvents.SLIME_JUMP, SoundSource.HOSTILE, 2.0f, 0.5f);
                            lvl.sendParticles(ParticleTypes.ITEM_SLIME,
                                    slime.getX(), slime.getY() + 0.5, slime.getZ(),
                                    35, 1.5, 0.4, 1.5, 0.15);
                        }
                    }
                }

                for (Creeper creeper : cosmicos) {
                    lvl.sendParticles(ParticleTypes.PORTAL,
                            creeper.getX(), creeper.getY() + 1.0, creeper.getZ(),
                            8, 0.6, 0.8, 0.6, 0.2);
                    List<Entity> pulled = lvl.getEntities(
                            creeper,
                            creeper.getBoundingBox().inflate(30.0),
                            e -> e.isAlive() && !e.isSpectator()
                                    && !(e instanceof Player p && p.isCreative())
                                    && !(e instanceof Creeper c && c.entityTags().contains("creeper_cosmico"))
                                    && e.distanceToSqr(creeper) <= 900.0
                    );
                    for (Entity target : pulled) {
                        double dx = creeper.getX() - target.getX();
                        double dy = (creeper.getY() + 0.5) - target.getY();
                        double dz = creeper.getZ() - target.getZ();
                        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        if (dist > 0.5) {
                            boolean lineaLibre = tieneLineaFisicaRana(lvl, target,
                                    creeper.position().add(0.0, 0.9, 0.0),
                                    target.position().add(0.0, target.getBbHeight() * 0.5, 0.0));
                            double factorCobertura = lineaLibre ? 1.0 : 0.42;
                            double strength = (0.08 + (1.0 - Math.min(1.0, dist / 30.0)) * 0.10) * factorCobertura;
                            Vec3 nextVel = target.getDeltaMovement().add(
                                    (dx / dist) * strength,
                                    (dy / dist) * (strength * 0.5),
                                    (dz / dist) * strength
                            );
                            double speedSq = nextVel.lengthSqr();
                            if (speedSq > 0.81) {
                                nextVel = nextVel.scale(0.90 / Math.sqrt(speedSq));
                            }
                            target.setDeltaMovement(nextVel);
                            if (target instanceof ServerPlayer sp) {
                                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                            }
                        }
                    }
                }
                for (Stray nigromante : nigromantes) {
                    procesarNigromanteCriptas(nigromante, lvl, currentTick);
                }
                for (Creeper creeper : fantasmas) {
                    procesarCreeperFantasma(creeper, lvl, currentTick);
                }
                for (Creeper creeper : termonucleares) {
                    procesarCreeperTermonuclear(creeper, lvl, currentTick);
                }
                for (Creeper creeper : avispones) {
                    procesarCreeperAvispon(creeper, lvl, currentTick);
                }
                for (IronGolem coloso : colosos) {
                    procesarColosoRuina(coloso, lvl, currentTick);
                }
                for (Raider raider : raidersIllusioner) {
                    evaluarSpawnIllusionerAcompaniante(raider, lvl);
                }
                for (Drowned drowned : drownedMonturas) {
                    aplicarMonturaAcuatica(drowned, lvl);
                }
            }

            if (currentTick % 600 == 0) {
                purgarMapasEntidadesMuertas(server);
            }

            // BossBars por proximidad (<32 bloques) para Coloso de Ruina y Rey de lo Profundo
            if (currentTick % 5 == 0) {
                actualizarBossBarsServidor(server);
            }

            // Cordura (Nivel 4): Medidor de cordura (0-100) que disminuye en oscuridad, dimensiones hostiles o cerca de monstruos
            if (CursosActivos.isCordura() && currentTick % 20 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    procesarCorduraJugador(player, (ServerLevel) player.level(), currentTick);
                }
            }

            if (CursosActivos.isConejismo() && currentTick % 120 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.dimension().equals(Level.OVERWORLD) && sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        intentarSpawnConejoConejismo(sLvl, player);
                    }
                }
            }

            if (CursosActivos.isTechocidio() && currentTick % 100 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.dimension().equals(Level.NETHER) && sLvl.getDifficulty() != Difficulty.PEACEFUL && player.getY() >= 124.0) {
                        intentarSpawnCreeperAtomicoTecho(sLvl, player);
                    }
                }
            }

            if (CursosActivos.isPlagaFungica() && currentTick % 60 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.dimension().equals(Level.OVERWORLD)
                            && sLvl.getDifficulty() != Difficulty.PEACEFUL
                            && sLvl.getBiome(player.blockPosition()).is(Biomes.MUSHROOM_FIELDS)) {
                        spawnMobPlagaFungica(sLvl, player);
                    }
                }
            }

            if (CursosActivos.isImpuestoDeSangre() && currentTick % 200 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.dimension().equals(Level.OVERWORLD) && sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        intentarSpawnImpuestoDeSangre(sLvl, player, currentTick);
                    }
                }
            }

            if (CursosActivos.isGhastsDemoniacos() && currentTick % 140 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.dimension().equals(Level.OVERWORLD) && sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        intentarSpawnGhastDemoniaco(sLvl, player);
                    }
                }
            }

            // Mimic (Nivel 5): Reemplazo de cofres naturales sin abrir (en cualquier dimensión) o aparición en cuevas
            if (CursosActivos.isMimic() && currentTick % 40 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (!player.isAlive() || player.isCreative() || player.isSpectator()) continue;
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.getDifficulty() == Difficulty.PEACEFUL) continue;
                    List<MimicEntity> nearbyMimics = sLvl.getEntitiesOfClass(
                            MimicEntity.class,
                            player.getBoundingBox().inflate(48.0),
                            Entity::isAlive
                    );
                    if (!nearbyMimics.isEmpty()) continue;
                    intentarSpawnearMimicSubterraneo(sLvl, player.blockPosition());
                }
            }

            if (!BLOQUEO_SPRINT_SOMNIFERO.isEmpty()) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    Long expiry = BLOQUEO_SPRINT_SOMNIFERO.get(player.getUUID());
                    if (expiry != null) {
                        if (player.level().getGameTime() < expiry) {
                            if (player.isSprinting()) {
                                player.setSprinting(false);
                            }
                        } else {
                            BLOQUEO_SPRINT_SOMNIFERO.remove(player.getUUID());
                        }
                    }
                }
            }

            if (CursosActivos.isPesadillas()) {
                procesarPesadillasServidor(server, currentTick);
            }

            // Sincronización periódica de indicadores de peligro del HUD (Insolación, Congelación, Cordura, Aviso de Rayo)
            if (currentTick % 10 == 0) {
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    sincronizarEstadoPeligrosJugador(player);
                }
            }
        });
    }

    public static void sincronizarLunaSangreClientes(MinecraftServer server) {
        if (server == null) return;
        BloodMoonSyncPayload payload = new BloodMoonSyncPayload(
                CursosActivos.isBloodMoonActive(),
                CursosActivos.isEclipseActive(),
                CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion(),
                CursosActivos.isCuevasTenebrosas(),
                CursosActivos.isMaresAcidos(),
                CursosActivos.isGritoPrimal(),
                CursosActivos.isSombraParpadeante(),
                CursosActivos.isReyDeLoProfundo(),
                0
        );
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static void sincronizarVidasJugador(ServerPlayer player) {
        if (player instanceof VidasJugadorAccessor accessor) {
            MinecraftServer server = player.level().getServer();
            if (server == null) return;
            int restantes = accessor.ruleta$getVidas();
            int maximas = Math.max(CursosActivos.getVidasIniciales(), restantes);

            // Sincronizar el HUD personal del jugador
            sincronizarEstadoPeligrosJugador(player);

            // Transmitir a los demás jugadores para el indicador overhead
            VidasJugadorPayload broadcastPayload = new VidasJugadorPayload(player.getUUID(), restantes, maximas);
            for (ServerPlayer other : server.getPlayerList().getPlayers()) {
                if (other != player) {
                    ServerPlayNetworking.send(other, broadcastPayload);
                }
            }
        }
    }

    public static void sincronizarEstadoPeligrosJugador(ServerPlayer player) {
        if (!(player instanceof VidasJugadorAccessor accessor)) return;
        UUID id = player.getUUID();
        int restantes = accessor.ruleta$getVidas();
        int maximas = Math.max(CursosActivos.getVidasIniciales(), restantes);

        int insolacionTicks = CursosActivos.isDesiertoAbrasador() ? TICKS_INSOLACION_DESIERTO.getOrDefault(id, 0) : 0;
        int insolacionPct = Math.clamp((int) Math.round((insolacionTicks / 40.0) * 100.0), 0, 100);

        int congelacionTicks = CursosActivos.isCongelacionProfunda() ? TICKS_EXPOSICION_NIEVE.getOrDefault(id, 0) : 0;
        int congelacionPct = Math.clamp((int) Math.round((congelacionTicks / 300.0) * 100.0), 0, 100);

        int corduraPct = CursosActivos.isCordura() ? CORDURA_JUGADOR.getOrDefault(id, 100) : -1;

        int avisoRayoTicks = CursosActivos.isPareceQueVaALlover() ? TICKS_AVISO_RAYO.getOrDefault(id, -1) : -1;
        int avisoRayoSeg = avisoRayoTicks > 0 ? Math.max(1, (int) Math.ceil(avisoRayoTicks / 20.0)) : 0;

        int descansoPct = getDescansoPct(id);

        ServerPlayNetworking.send(player, new VidasSyncPayload(
                restantes,
                maximas,
                insolacionPct,
                congelacionPct,
                corduraPct,
                avisoRayoSeg,
                descansoPct
        ));
    }

    public static boolean puedeVerAlucinacion(UUID playerId) {
        return CursosActivos.isCordura() && CORDURA_JUGADOR.getOrDefault(playerId, 100) <= 50;
    }

    public static boolean estaEnCorduraMinima(UUID playerId) {
        return CursosActivos.isCordura() && CORDURA_JUGADOR.getOrDefault(playerId, 100) <= 0;
    }

    public static void restablecerCordura(ServerPlayer player, int cantidad) {
        if (player == null) return;
        UUID id = player.getUUID();
        int actual = CORDURA_JUGADOR.getOrDefault(id, 100);
        CORDURA_JUGADOR.put(id, Math.clamp(actual + cantidad, 0, 100));
        ULTIMA_BAJADA_CORDURA.put(id, player.level().getGameTime());
        sincronizarEstadoPeligrosJugador(player);
    }

    private static int ejecutarSetCordura(CommandSourceStack source, ServerPlayer target, int porcentaje) {
        UUID id = target.getUUID();
        int clamped = Math.clamp(porcentaje, 0, 100);
        CORDURA_JUGADOR.put(id, clamped);
        ULTIMA_BAJADA_CORDURA.put(id, target.level().getGameTime());
        ULTIMA_ALUCINACION_CORDURA.remove(id);
        ULTIMO_SONIDO_CORDURA.remove(id);
        sincronizarEstadoPeligrosJugador(target);

        String extra = CursosActivos.isCordura()
                ? ""
                : " §7(Nota: la dificultad Cordura no está activa aún; usa /ruleta activar cordura)";
        source.sendSuccess(() -> Component.literal(
                "§d[PermaRuleta] Cordura de §f" + target.getScoreboardName() + " §dajustada a §f" + clamped + "%§d." + extra),
                true);
        return 1;
    }

    private static int ejecutarSetDescanso(CommandSourceStack source, ServerPlayer target, int porcentaje) {
        UUID id = target.getUUID();
        int clamped = Math.clamp(porcentaje, 0, 100);
        int ticks = Math.round((clamped / 100.0F) * DESCANSO_MAX_TICKS);
        DESCANSO_PESADILLAS.put(id, ticks);
        TICKS_CAMA_PESADILLAS.remove(id);
        if (clamped > 50) {
            AVISO_50_PESADILLAS.remove(id);
        } else {
            AVISO_50_PESADILLAS.add(id);
        }
        if (clamped > 0) {
            AVISO_0_PESADILLAS.remove(id);
            COOLDOWN_OLEADA_PESADILLAS.remove(id);
        } else {
            AVISO_0_PESADILLAS.remove(id);
            COOLDOWN_OLEADA_PESADILLAS.put(id, 0);
        }
        sincronizarEstadoPeligrosJugador(target);

        String extra = CursosActivos.isPesadillas()
                ? ""
                : " §7(Nota: la dificultad Pesadillas no está activa aún; usa /ruleta activar pesadillas)";
        source.sendSuccess(() -> Component.literal(
                "§5[PermaRuleta] Descanso de §f" + target.getScoreboardName() + " §5ajustado a §f" + clamped + "%§5." + extra),
                true);
        return 1;
    }

    private static void procesarPesadillasServidor(MinecraftServer server, long currentTick) {
        ServerLevel overworld = server.overworld();
        if (overworld.getGameRules().get(GameRules.PLAYERS_SLEEPING_PERCENTAGE) != 101) {
            overworld.getGameRules().set(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101, server);
        }

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isAlive()) {
                continue;
            }
            GameType gm = player.gameMode.getGameModeForPlayer();
            if (gm != GameType.SURVIVAL && gm != GameType.ADVENTURE) {
                continue;
            }
            UUID id = player.getUUID();
            if (player.isSleeping()) {
                int camaTicks = TICKS_CAMA_PESADILLAS.getOrDefault(id, 0) + 1;
                if (camaTicks >= 60) {
                    DESCANSO_PESADILLAS.put(id, DESCANSO_MAX_TICKS);
                    TICKS_CAMA_PESADILLAS.remove(id);
                    AVISO_50_PESADILLAS.remove(id);
                    AVISO_0_PESADILLAS.remove(id);
                    COOLDOWN_OLEADA_PESADILLAS.remove(id);
                    sincronizarEstadoPeligrosJugador(player);
                    player.stopSleepInBed(false, true);
                    ServerLevel sLvl = (ServerLevel) player.level();
                    sLvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.15F);
                    player.sendSystemMessage(Component.literal("§b☾ Has descansado lo suficiente. Las pesadillas se desvanecen (100%)."));
                    List<PhantomPesadillaEntity> propias = sLvl.getEntitiesOfClass(
                            PhantomPesadillaEntity.class,
                            player.getBoundingBox().inflate(56.0),
                            p -> p.isAlive() && id.equals(p.getOwnerUuid())
                    );
                    for (PhantomPesadillaEntity phantom : propias) {
                        sLvl.sendParticles(ParticleTypes.LARGE_SMOKE, phantom.getX(), phantom.getY() + 0.35, phantom.getZ(), 12, 0.35, 0.25, 0.35, 0.03);
                        phantom.discard();
                    }
                } else {
                    TICKS_CAMA_PESADILLAS.put(id, camaTicks);
                }
                continue;
            }

            TICKS_CAMA_PESADILLAS.remove(id);
            int descansoTicks = DESCANSO_PESADILLAS.computeIfAbsent(id, k -> DESCANSO_MAX_TICKS);
            if (descansoTicks > 0) {
                descansoTicks = Math.max(0, descansoTicks - 1);
                DESCANSO_PESADILLAS.put(id, descansoTicks);
            }

            int pct = Math.round((descansoTicks * 100.0F) / (float) DESCANSO_MAX_TICKS);
            if (pct <= 50 && !AVISO_50_PESADILLAS.contains(id)) {
                AVISO_50_PESADILLAS.add(id);
                player.sendSystemMessage(Component.literal("§5☾ Tus párpados pesan... ve a descansar en una cama (50%)."));
                notificarOtrosJugadoresPesadillas(server, player, "§5☾ A §d" + player.getName().getString() + " §5se le están acercando las pesadillas (50%)...");
                ServerLevel sLvl = (ServerLevel) player.level();
                sLvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.PHANTOM_AMBIENT, SoundSource.HOSTILE, 0.6F, 0.7F);
            }

            if (descansoTicks == 0) {
                if (!AVISO_0_PESADILLAS.contains(id)) {
                    AVISO_0_PESADILLAS.add(id);
                    COOLDOWN_OLEADA_PESADILLAS.put(id, 0);
                    player.sendSystemMessage(Component.literal("§5§l⚠ ¡Tus pesadillas se han manifestado! Ve a descansar en una cama."));
                    notificarOtrosJugadoresPesadillas(server, player, "§5§l⚠ ¡A §d§l" + player.getName().getString() + " §5§lse le han manifestado las pesadillas!");
                    ServerLevel sLvl = (ServerLevel) player.level();
                    sLvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.0F, 0.75F);
                    sLvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.0F, 0.6F);
                }

                int cooldown = COOLDOWN_OLEADA_PESADILLAS.getOrDefault(id, 0);
                if (cooldown <= 0) {
                    COOLDOWN_OLEADA_PESADILLAS.put(id, 1800);
                    ServerLevel sLvl = (ServerLevel) player.level();
                    if (sLvl.getDifficulty() != Difficulty.PEACEFUL) {
                        List<PhantomPesadillaEntity> vivos = sLvl.getEntitiesOfClass(
                                PhantomPesadillaEntity.class,
                                player.getBoundingBox().inflate(56.0),
                                p -> p.isAlive() && id.equals(p.getOwnerUuid())
                        );
                        if (vivos.size() < 3) {
                            Set<Integer> tiposVivos = new HashSet<>();
                            for (PhantomPesadillaEntity vivo : vivos) {
                                tiposVivos.add(vivo.getTipoPesadilla());
                            }
                            List<Integer> faltantes = new ArrayList<>();
                            if (!tiposVivos.contains(PhantomPesadillaEntity.TIPO_OSCURO)) {
                                faltantes.add(PhantomPesadillaEntity.TIPO_OSCURO);
                            }
                            if (!tiposVivos.contains(PhantomPesadillaEntity.TIPO_EXPLOSIVO)) {
                                faltantes.add(PhantomPesadillaEntity.TIPO_EXPLOSIVO);
                            }
                            if (!tiposVivos.contains(PhantomPesadillaEntity.TIPO_SOMNIFERO)) {
                                faltantes.add(PhantomPesadillaEntity.TIPO_SOMNIFERO);
                            }
                            int limite = Math.min(faltantes.size(), 3 - vivos.size());
                            if (limite > 0) {
                                invocarOleadaPesadillas(sLvl, player, faltantes.subList(0, limite));
                            }
                        }
                    }
                } else {
                    COOLDOWN_OLEADA_PESADILLAS.put(id, cooldown - 1);
                }
            }
        }
    }

    private static void notificarOtrosJugadoresPesadillas(MinecraftServer server, ServerPlayer afectado, String mensaje) {
        if (server == null || afectado == null) {
            return;
        }
        UUID afectadoId = afectado.getUUID();
        Component comp = Component.literal(mensaje);
        for (ServerPlayer otro : server.getPlayerList().getPlayers()) {
            if (!otro.getUUID().equals(afectadoId)) {
                otro.sendSystemMessage(comp);
            }
        }
    }

    private static void invocarOleadaPesadillas(ServerLevel level, ServerPlayer player, List<Integer> tipos) {
        for (int tipo : tipos) {
            PhantomPesadillaEntity phantom = PHANTOM_PESADILLA.create(level, EntitySpawnReason.EVENT);
            if (phantom == null) {
                continue;
            }
            phantom.setTipoPesadilla(tipo);
            phantom.setOwnerUuid(player.getUUID());
            phantom.setTarget(player);
            Vec3 spawnPos = buscarPosicionSpawnPesadilla(level, player);
            phantom.snapTo(spawnPos.x, spawnPos.y, spawnPos.z, ThreadLocalRandom.current().nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(phantom);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, spawnPos.x, spawnPos.y + 0.35, spawnPos.z, 10, 0.35, 0.25, 0.35, 0.02);
        }
    }

    private static Vec3 buscarPosicionSpawnPesadilla(ServerLevel level, ServerPlayer player) {
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double dist = 10.0 + ThreadLocalRandom.current().nextDouble() * 8.0;
            double dy = 8.0 + ThreadLocalRandom.current().nextDouble() * 7.0;
            double x = player.getX() + Math.cos(angle) * dist;
            double y = Math.min(level.getMaxY() - 2, player.getY() + dy);
            double z = player.getZ() + Math.sin(angle) * dist;
            BlockPos pos = BlockPos.containing(x, y, z);
            if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())) {
                return new Vec3(x, y, z);
            }
        }
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double dist = 4.0 + ThreadLocalRandom.current().nextDouble() * 2.0;
            double dy = 1.5 + ThreadLocalRandom.current().nextDouble() * 3.0;
            double x = player.getX() + Math.cos(angle) * dist;
            double y = Math.clamp(player.getY() + dy, level.getMinY() + 2, level.getMaxY() - 2);
            double z = player.getZ() + Math.sin(angle) * dist;
            BlockPos pos = BlockPos.containing(x, y, z);
            if (level.isEmptyBlock(pos)) {
                return new Vec3(x, y, z);
            }
        }
        return new Vec3(player.getX(), Math.min(level.getMaxY() - 2, player.getY() + 3.0), player.getZ());
    }

    private static AbrirMenuAdminPayload crearAbrirMenuAdminPayload() {
        return new AbrirMenuAdminPayload(
                CursosActivos.isRuletaAutomatica(),
                CursosActivos.getVidasIniciales(),
                CursosActivos.isMundoConfigurado(),
                CursosActivos.isBloodMoonActive(),
                CursosActivos.isEclipseActive()
        );
    }

    private static void aplicarConfiguracionAdmin(
            MinecraftServer srv,
            boolean ruletaAutomatica,
            int vidasIniciales,
            boolean aplicarAJugadoresActuales
    ) {
        if (srv == null) {
            return;
        }
        boolean eraConfigurado = CursosActivos.isMundoConfigurado();
        CursosActivos.setRuletaAutomatica(ruletaAutomatica);
        CursosActivos.setVidasIniciales(Math.clamp(vidasIniciales, 1, 20));
        CursosActivos.setMundoConfigurado(true);

        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            if (p instanceof VidasJugadorAccessor accessor) {
                if (!eraConfigurado || aplicarAJugadoresActuales || !accessor.ruleta$isVidasInicializadas()) {
                    accessor.ruleta$setVidas(CursosActivos.getVidasIniciales());
                    accessor.ruleta$setVidasInicializadas(true);
                }
                sincronizarVidasJugador(p);
            }
        }
        RuletaPersistencia.guardar(srv);

        String modoStr = CursosActivos.isRuletaAutomatica() ? "§aAUTOMÁTICO" : "§eMANUAL";
        String extra = aplicarAJugadoresActuales && eraConfigurado ? " §7(aplicadas a conectados)" : "";
        srv.getPlayerList().broadcastSystemMessage(
                Component.literal("§6§l[PermaRuleta] §fConfiguración guardada: Giro " + modoStr
                        + " §7| §c♥ Vidas Iniciales: §f§l" + CursosActivos.getVidasIniciales() + extra),
                false
        );
    }

    private static int ejecutarAgregarVidas(CommandSourceStack source, ServerPlayer target, int delta) {
        if (!(target instanceof VidasJugadorAccessor accessor)) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No se pudo acceder a las vidas del jugador."));
            return 0;
        }
        int anteriores = accessor.ruleta$getVidas();
        int nuevas = Math.clamp(anteriores + delta, 0, 20);
        return aplicarCambioVidas(source, target, accessor, anteriores, nuevas);
    }

    private static int aplicarCambioVidas(
            CommandSourceStack source,
            ServerPlayer target,
            VidasJugadorAccessor accessor,
            int anteriores,
            int nuevas
    ) {
        accessor.ruleta$setVidas(nuevas);
        accessor.ruleta$setVidasInicializadas(true);

        boolean revivioDesdeEliminado = (anteriores <= 0 && nuevas > 0 && target.isSpectator());
        if (revivioDesdeEliminado) {
            dispararRitualRevivir(target, nuevas, true);
        } else if (nuevas > anteriores) {
            target.sendSystemMessage(Component.literal("§a§l♥ [PermaRuleta] ¡Recibiste +" + (nuevas - anteriores) + " vida(s) permanente(s)! Total: §e§l" + nuevas));
        } else if (nuevas < anteriores) {
            target.sendSystemMessage(Component.literal("§c[PermaRuleta] Tus vidas permanentes fueron ajustadas a §e§l" + nuevas + "§c."));
        }

        if (!revivioDesdeEliminado && target.level() instanceof ServerLevel sLvl) {
            sLvl.playSound(null, target.getX(), target.getY(), target.getZ(),
                    nuevas >= anteriores ? SoundEvents.PLAYER_LEVELUP : SoundEvents.WITHER_HURT,
                    SoundSource.PLAYERS, 1.0F, 1.1F);
        }

        sincronizarVidasJugador(target);
        source.sendSuccess(() -> Component.literal(
                "§6[PermaRuleta] Vidas permanentes de §f" + target.getScoreboardName() + " §6actualizadas: §e" + anteriores + " §7→ §a§l" + nuevas + " ♥"),
                true);
        return 1;
    }

    private record RitualRevivirServidor(
            UUID jugadorUuid,
            ServerLevel destinoNivel,
            double destX,
            double destY,
            double destZ,
            float facingYaw,
            int vidasNuevas,
            long tickAterrizaje
    ) {}

    private static final java.util.Map<UUID, RitualRevivirServidor> RITUALES_REVIVIR_ACTIVOS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final int RITUAL_REVIVIR_TICKS_ATERRIZAJE = 140; // 7.0s sincronizado con CHAIN_SHATTER_MS
    private static long proximoTickGiroAutomaticoPermitido = 0L;

    public static void programarGiroAutomaticoTrasMuerte(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        long currentTick = srv.getTickCount();
        if (currentTick >= proximoTickGiroAutomaticoPermitido) {
            long tickGiro = currentTick + 120L;
            proximoTickGiroAutomaticoPermitido = tickGiro + 140L;
            programarTarea(tickGiro, () -> ejecutarGiroAleatorio(srv.createCommandSourceStack()));
        }
    }

    private static int ejecutarRitualRevivirComando(CommandSourceStack source, ServerPlayer target, int vidas) {
        if (target == null || target.hasDisconnected()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] El jugador debe estar en línea para iniciar el Ritual de Revivir."));
            return 0;
        }
        if (!(target instanceof VidasJugadorAccessor accessor)) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No se pudo acceder a las vidas del jugador."));
            return 0;
        }
        int nuevas = Math.clamp(Math.max(vidas, accessor.ruleta$getVidas()), 1, 20);
        accessor.ruleta$setVidas(nuevas);
        accessor.ruleta$setVidasInicializadas(true);
        dispararRitualRevivir(target, nuevas, true);
        sincronizarVidasJugador(target);
        source.sendSuccess(() -> Component.literal(
                "§6[PermaRuleta] ¡Ritual de Revivir §eCELESTIAL §6iniciado para §f" + target.getScoreboardName() + " §7(" + nuevas + " ♥)!"),
                true);
        return 1;
    }

    private static int ejecutarTestRitualRevivir(CommandSourceStack source) {
        ServerPlayer sp = source.getPlayer();
        if (sp == null || sp.hasDisconnected()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] Este comando de prueba debe ejecutarlo un jugador en línea."));
            return 0;
        }
        int vidasActuales = (sp instanceof VidasJugadorAccessor acc) ? Math.max(1, acc.ruleta$getVidas()) : 1;
        dispararRitualRevivir(sp, vidasActuales, false);
        source.sendSuccess(() -> Component.literal(
                "§a[PermaRuleta] Cinemática de prueba del Ritual de Revivir (§6CELESTIAL§a) activada."),
                false);
        return 1;
    }

    private static void dispararRitualRevivir(ServerPlayer target, int vidasNuevas, boolean cambiarASurvival) {
        if (target == null || target.hasDisconnected() || !(target.level() instanceof ServerLevel sLvl)) {
            return;
        }
        double destX = target.getX();
        double destY = target.getY();
        double destZ = target.getZ();

        if (target.isSpectator() || !target.onGround()) {
            BlockPos safeGround = buscarSueloSeguroDebajo(sLvl, target.blockPosition());
            if (safeGround != null) {
                destX = safeGround.getX() + 0.5;
                destY = safeGround.getY();
                destZ = safeGround.getZ() + 0.5;
            }
        }
        dispararRitualRevivirEnPosicion(target, sLvl, destX, destY, destZ, target.getYRot(), vidasNuevas, cambiarASurvival);
    }

    private static void dispararRitualRevivirEnPosicion(
            ServerPlayer target,
            ServerLevel destinoNivel,
            double destX,
            double destY,
            double destZ,
            float facingYaw,
            int vidasNuevas,
            boolean cambiarASurvival
    ) {
        if (target == null || target.hasDisconnected() || destinoNivel == null) {
            return;
        }
        MinecraftServer srv = destinoNivel.getServer();

        if (cambiarASurvival) {
            ControlledSpectatorServerManager.salirDeEspectadorControlado(target);
            if (!target.isSpectator()) {
                target.setGameMode(GameType.SPECTATOR);
            }
            target.teleportTo(destinoNivel, destX, destY, destZ, java.util.Set.of(), facingYaw, 0.0f, true);
            target.setDeltaMovement(Vec3.ZERO);
            RITUALES_REVIVIR_ACTIVOS.put(
                    target.getUUID(),
                    new RitualRevivirServidor(
                            target.getUUID(),
                            destinoNivel,
                            destX,
                            destY,
                            destZ,
                            facingYaw,
                            vidasNuevas,
                            srv.getTickCount() + RITUAL_REVIVIR_TICKS_ATERRIZAJE
                    )
            );
        } else {
            target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 250, 4, false, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 250, 0, false, false, false));
            target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 250, 0, false, false, false));
        }

        String dimId = destinoNivel.dimension().identifier().toString();
        RitualRevivirPayload payload = new RitualRevivirPayload(
                target.getUUID(),
                target.getScoreboardName(),
                dimId,
                destX,
                destY,
                destZ,
                vidasNuevas
        );

        for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
    }

    public static boolean intentarAbrirMenuRevivir(ServerPlayer invocador, boolean manoPrincipal) {
        if (invocador == null || invocador.hasDisconnected() || !(invocador.level() instanceof ServerLevel sLvl)) {
            return false;
        }
        MinecraftServer srv = sLvl.getServer();
        if (srv == null) {
            return false;
        }
        if (!sLvl.dimension().equals(Level.OVERWORLD)) {
            invocador.sendOverlayMessage(Component.literal(
                    "§c✦ Solo puedes revivir jugadores en la superficie del Overworld."));
            return false;
        }
        if (buscarPuntoSuperficieFrontal(sLvl, invocador) == null) {
            invocador.sendOverlayMessage(Component.literal(
                    "§c✦ Debes estar al aire libre en la superficie (sin techo ni cuevas) para realizar el ritual."));
            return false;
        }

        List<AbrirMenuRevivirPayload.JugadorEliminado> eliminados = new ArrayList<>();
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.getUUID().equals(invocador.getUUID()) || sp.hasDisconnected()) {
                continue;
            }
            if (RITUALES_REVIVIR_ACTIVOS.containsKey(sp.getUUID())) {
                continue;
            }
            if (sp instanceof VidasJugadorAccessor acc && acc.ruleta$getVidas() <= 0) {
                eliminados.add(new AbrirMenuRevivirPayload.JugadorEliminado(sp.getUUID(), sp.getScoreboardName()));
            }
        }

        if (eliminados.isEmpty()) {
            invocador.sendOverlayMessage(Component.literal(
                    "§e✦ No hay jugadores eliminados (0 ♥) conectados en este momento."));
            return false;
        }

        ServerPlayNetworking.send(invocador, new AbrirMenuRevivirPayload(manoPrincipal, eliminados));
        return true;
    }

    private static void procesarSolicitudRevivirJugador(ServerPlayer invocador, UUID objetivoUuid, boolean manoPrincipal) {
        if (invocador == null || invocador.hasDisconnected() || !(invocador.level() instanceof ServerLevel sLvl)) {
            return;
        }
        MinecraftServer srv = sLvl.getServer();
        if (srv == null) {
            return;
        }

        InteractionHand hand = manoPrincipal ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        ItemStack stack = invocador.getItemInHand(hand);
        if (!stack.is(CORAZON_DORADO)) {
            return;
        }

        if (!sLvl.dimension().equals(Level.OVERWORLD)) {
            invocador.sendOverlayMessage(Component.literal(
                    "§c✦ Solo puedes revivir jugadores en la superficie del Overworld."));
            return;
        }

        BlockPos puntoRitual = buscarPuntoSuperficieFrontal(sLvl, invocador);
        if (puntoRitual == null) {
            invocador.sendOverlayMessage(Component.literal(
                    "§c✦ Debes estar al aire libre en la superficie (sin techo ni cuevas) para realizar el ritual."));
            return;
        }

        ServerPlayer objetivo = srv.getPlayerList().getPlayer(objetivoUuid);
        if (objetivo == null || objetivo.hasDisconnected()) {
            invocador.sendOverlayMessage(Component.literal(
                    "§c✦ Ese jugador ya no está conectado."));
            return;
        }
        if (RITUALES_REVIVIR_ACTIVOS.containsKey(objetivo.getUUID())) {
            invocador.sendOverlayMessage(Component.literal(
                    "§e✦ Ese jugador ya está siendo revivido."));
            return;
        }
        if (!(objetivo instanceof VidasJugadorAccessor acc) || acc.ruleta$getVidas() > 0) {
            invocador.sendOverlayMessage(Component.literal(
                    "§e✦ Ese jugador ya tiene vidas activas."));
            return;
        }

        stack.consume(1, invocador);
        invocador.getCooldowns().addCooldown(CORAZON_DORADO.getDefaultInstance(), 40);

        acc.ruleta$setVidas(1);
        acc.ruleta$setVidasInicializadas(true);
        sincronizarVidasJugador(objetivo);

        double destX = puntoRitual.getX() + 0.5;
        double destY = puntoRitual.getY();
        double destZ = puntoRitual.getZ() + 0.5;
        double dx = invocador.getX() - destX;
        double dz = invocador.getZ() - destZ;
        float facingYaw = (float) (Math.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;

        dispararRitualRevivirEnPosicion(objetivo, sLvl, destX, destY, destZ, facingYaw, 1, true);
    }

    private static BlockPos buscarPuntoSuperficieFrontal(ServerLevel overworld, ServerPlayer invocador) {
        if (!overworld.canSeeSky(invocador.blockPosition().above())) {
            return null;
        }
        Vec3 look = invocador.getLookAngle();
        double horizLen = Math.hypot(look.x, look.z);
        double dirX = horizLen > 0.001 ? look.x / horizLen : -Math.sin(Math.toRadians(invocador.getYRot()));
        double dirZ = horizLen > 0.001 ? look.z / horizLen : Math.cos(Math.toRadians(invocador.getYRot()));

        double[] distancias = { 4.2, 3.2, 2.4, 5.2 };
        for (double dist : distancias) {
            int bx = (int) Math.floor(invocador.getX() + dirX * dist);
            int bz = (int) Math.floor(invocador.getZ() + dirZ * dist);
            int surfY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            if (Math.abs(surfY - invocador.getBlockY()) > 6) {
                continue;
            }
            BlockPos candidato = new BlockPos(bx, surfY, bz);
            BlockPos abajo = candidato.below();
            if (overworld.canSeeSky(candidato)
                    && overworld.getBlockState(candidato).isAir()
                    && overworld.getBlockState(candidato.above()).isAir()
                    && !overworld.getBlockState(abajo).getCollisionShape(overworld, abajo).isEmpty()
                    && overworld.getFluidState(abajo).isEmpty()
                    && overworld.getFluidState(candidato).isEmpty()) {
                return candidato;
            }
        }
        return null;
    }

    private static void procesarDropsResurreccion(LivingEntity entity, DamageSource damageSource) {
        if (entity == null || !(entity.level() instanceof ServerLevel sLvl)) {
            return;
        }
        if (!(damageSource.getEntity() instanceof ServerPlayer) && !(damageSource.getDirectEntity() instanceof ServerPlayer)) {
            return;
        }

        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        if (entity instanceof net.minecraft.world.entity.monster.warden.Warden) {
            entity.spawnAtLocation(sLvl, new ItemStack(CORAZON_WARDEN, 1));
            return;
        }

        if (entity instanceof Slime slime && !(entity instanceof MagmaCube)) {
            boolean esGigante = slime.entityTags().contains("slime_gigante_pantano")
                    || slime.entityTags().contains("slime_gigante");
            if (esGigante) {
                entity.spawnAtLocation(sLvl, new ItemStack(NUCLEO_SLIME, rnd.nextInt(1, 3)));
            } else if (slime.getSize() >= 4 && rnd.nextFloat() < 0.08f) {
                entity.spawnAtLocation(sLvl, new ItemStack(NUCLEO_SLIME, 1));
            }
            return;
        }

        if (entity instanceof Hoglin hoglin) {
            if (hoglin.entityTags().contains("mega_hoglin")) {
                entity.spawnAtLocation(sLvl, new ItemStack(COLMILLO_HOGLIN, rnd.nextInt(1, 3)));
            } else if (!hoglin.isBaby() && rnd.nextFloat() < 0.10f) {
                entity.spawnAtLocation(sLvl, new ItemStack(COLMILLO_HOGLIN, 1));
            }
            return;
        }

        if (entity instanceof Endermite endermite) {
            if (endermite.entityTags().contains("giga_endermite")) {
                entity.spawnAtLocation(sLvl, new ItemStack(ESENCIA_ENDERMITE, rnd.nextInt(1, 3)));
            } else if (rnd.nextFloat() < 0.15f) {
                entity.spawnAtLocation(sLvl, new ItemStack(ESENCIA_ENDERMITE, 1));
            }
            return;
        }

        if (entity instanceof ElderGuardian elder) {
            if (elder.entityTags().contains("rey_profundo_aplicado")) {
                entity.spawnAtLocation(sLvl, new ItemStack(CRISTAL_ENERGIA, rnd.nextInt(1, 3)));
            } else if (rnd.nextFloat() < 0.25f) {
                entity.spawnAtLocation(sLvl, new ItemStack(CRISTAL_ENERGIA, 1));
            }
            return;
        }

        if (entity instanceof net.minecraft.world.entity.monster.breeze.Breeze) {
            if (rnd.nextFloat() < 0.20f) {
                entity.spawnAtLocation(sLvl, new ItemStack(CRISTAL_ENERGIA, 1));
            }
        }
    }

    private static void finalizarAterrizajeRitualRevivir(
            MinecraftServer server,
            ServerPlayer target,
            RitualRevivirServidor ritual,
            boolean anunciar
    ) {
        ControlledSpectatorServerManager.salirDeEspectadorControlado(target);
        target.teleportTo(ritual.destinoNivel(), ritual.destX(), ritual.destY(), ritual.destZ(), java.util.Set.of(), ritual.facingYaw(), 0.0f, true);
        target.setDeltaMovement(Vec3.ZERO);
        target.fallDistance = 0.0f;
        target.setGameMode(GameType.SURVIVAL);
        target.setHealth(target.getMaxHealth());
        target.getFoodData().setFoodLevel(20);
        target.getFoodData().setSaturation(12.0f);

        // Protección breve post-aterrizaje (5s) para que termine de acomodarse la cámara sin recibir daño injusto
        target.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 100, 4, false, false, false));
        target.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 100, 0, false, false, false));

        // Onda expansiva física: empuja suavemente a los mobs hostiles cercanos (radio 6.5 bloques) para despejar el punto de aterrizaje
        if (target.level() instanceof ServerLevel sLvl) {
            AABB area = new AABB(
                    ritual.destX() - 6.5, ritual.destY() - 3.0, ritual.destZ() - 6.5,
                    ritual.destX() + 6.5, ritual.destY() + 4.5, ritual.destZ() + 6.5
            );
            for (Monster mob : sLvl.getEntitiesOfClass(Monster.class, area, Entity::isAlive)) {
                double dx = mob.getX() - ritual.destX();
                double dz = mob.getZ() - ritual.destZ();
                double distSq = dx * dx + dz * dz;
                if (distSq > 6.5 * 6.5) {
                    continue;
                }
                double dist = Math.max(0.25, Math.sqrt(distSq));
                double strength = 0.75 + 0.45 * (1.0 - dist / 6.5);
                mob.setDeltaMovement(
                        mob.getDeltaMovement().x + (dx / dist) * strength,
                        Math.max(mob.getDeltaMovement().y, 0.34),
                        mob.getDeltaMovement().z + (dz / dist) * strength
                );
            }
        }

        if (anunciar) {
            target.sendSystemMessage(Component.literal(
                    "§6§l✦ [PermaRuleta] ¡Los cielos te han devuelto la vida con §e§l" + ritual.vidasNuevas() + " §6vida(s) permanente(s)!"
            ));
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§6§l✦ §e" + target.getScoreboardName() + " HA REGRESADO §7(" + ritual.vidasNuevas() + " ♥)"),
                    false
            );
        }
    }

    private static BlockPos buscarSueloSeguroDebajo(ServerLevel level, BlockPos start) {
        int minY = level.getMinY() + 1;
        BlockPos.MutableBlockPos cursor = start.mutable();
        for (int i = 0; i < 64 && cursor.getY() > minY; i++) {
            BlockPos below = cursor.below();
            if (!level.getBlockState(below).isAir()
                    && !level.getBlockState(below).getCollisionShape(level, below).isEmpty()
                    && level.getBlockState(cursor).isAir()
                    && level.getBlockState(cursor.above()).isAir()) {
                return cursor.immutable();
            }
            cursor.move(0, -1, 0);
        }
        return null;
    }

    private static void procesarCorduraJugador(ServerPlayer player, ServerLevel level, long currentTick) {
        UUID id = player.getUUID();
        int cordura = CORDURA_JUGADOR.computeIfAbsent(id, k -> 100);
        long lastDecay = ULTIMA_BAJADA_CORDURA.computeIfAbsent(id, k -> currentTick);

        // Caída estricta: 1 punto de cordura cada 2 minutos (2400 ticks)
        if (currentTick - lastDecay >= 2400L) {
            ULTIMA_BAJADA_CORDURA.put(id, currentTick);
            if (cordura > 0) {
                cordura--;
                CORDURA_JUGADOR.put(id, cordura);
            }
        }

        // Sonidos psicológicos variados detrás del jugador con cooldown estricto de 15 segundos (300 ticks)
        if (cordura <= 75) {
            long lastSound = ULTIMO_SONIDO_CORDURA.getOrDefault(id, -400L);
            if (currentTick - lastSound >= 300L && ThreadLocalRandom.current().nextFloat() < 0.35f) {
                ULTIMO_SONIDO_CORDURA.put(id, currentTick);
                reproducirSonidoCorduraDetras(player, level);
            }
        }

        // Partículas sutiles al tener cordura muy baja (la visibilidad se reduce mediante niebla espesa en el cliente)
        if (cordura <= 25 && (currentTick % 40 == 0)) {
            level.sendParticles(ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 1.0, player.getZ(), 3, 1.4, 0.8, 1.4, 0.02);
        }

        // Fase 1 (cordura > 0 y <= 50): Alucinaciones ilusorias que se desvanecen al atacarlas
        // Fase 2 (cordura == 0): Pesadillas materializadas reales solo para jugadores en 0% de cordura
        if (cordura <= 50) {
            long lastSpawn = ULTIMA_ALUCINACION_CORDURA.getOrDefault(id, -400L);
            if (currentTick - lastSpawn >= 240L) {
                boolean materializada = (cordura <= 0);
                String tagTipo = materializada ? "pesadilla_materializada" : "alucinacion_cordura";
                int maxCercanas = materializada ? 4 : 3;
                List<Mob> cercanas = level.getEntitiesOfClass(
                        Mob.class,
                        player.getBoundingBox().inflate(24.0),
                        e -> e.isAlive() && e.entityTags().contains(tagTipo)
                );
                if (cercanas.size() < maxCercanas && ThreadLocalRandom.current().nextFloat() < (materializada ? 0.65f : 0.45f)) {
                    ULTIMA_ALUCINACION_CORDURA.put(id, currentTick);
                    spawnearEntidadCordura(player, level, materializada);
                }
            }
        }

        if (cordura == 0 && (currentTick % 100 == 0)) {
            player.sendOverlayMessage(Component.literal("§4§lTus pesadillas se han materializado...").withStyle(ChatFormatting.DARK_RED));
        }
    }

    private static void reproducirSonidoCorduraDetras(ServerPlayer player, ServerLevel level) {
        var rng = ThreadLocalRandom.current();
        double yawRad = Math.toRadians(player.getYRot());
        double side = (rng.nextDouble() - 0.5) * 2.4;
        double dist = 2.2 + rng.nextDouble() * 2.5;
        // Detrás del jugador: (+sin(yaw), -cos(yaw))
        double sx = player.getX() + Math.sin(yawRad) * dist + Math.cos(yawRad) * side;
        double sy = player.getY() + 0.3 + rng.nextDouble() * 1.1;
        double sz = player.getZ() - Math.cos(yawRad) * dist + Math.sin(yawRad) * side;

        int tipo = rng.nextInt(5);
        switch (tipo) {
            case 0 -> {
                // Pisadas rápidas acercándose por la espalda
                SoundEvent[] pasos = {SoundEvents.STONE_STEP, SoundEvents.GRAVEL_STEP, SoundEvents.GRASS_STEP, SoundEvents.WOOD_STEP};
                SoundEvent paso = pasos[rng.nextInt(pasos.length)];
                level.playSound(null, sx, player.getY(), sz, paso, SoundSource.AMBIENT, 0.95f, 0.78f + rng.nextFloat() * 0.15f);
            }
            case 1 -> // Susurro tipo "shh" sutil
                    level.playSound(null, sx, sy, sz, SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT, 0.22f, 1.80f);
            case 2 -> // Crujido o puerta abriéndose suavemente detrás
                    level.playSound(null, sx, sy, sz, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.AMBIENT, 0.45f, 0.50f);
            case 3 -> // Chasquido/eco inquietante
                    level.playSound(null, sx, sy, sz, SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.AMBIENT, 0.85f, 0.70f);
            default -> // Latido/sonido ambiental profundo
                    level.playSound(null, sx, sy, sz, SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 0.90f, 0.75f);
        }
    }

    private static void spawnearEntidadCordura(ServerPlayer player, ServerLevel level, boolean materializada) {
        var rng = ThreadLocalRandom.current();
        String[] opciones = {"zombie", "spider", "creeper"};
        String elegido = opciones[rng.nextInt(opciones.length)];
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", elegido))
                .orElse(null);
        if (type == null) return;

        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double dist = 6.0 + rng.nextDouble() * 5.0;
            int bx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int bz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            int by = (int) Math.floor(player.getY());
            for (int dy = -2; dy <= 3; dy++) {
                BlockPos pos = new BlockPos(bx, by + dy, bz);
                if (level.getBlockState(pos).isAir()
                        && level.getBlockState(pos.above()).isAir()
                        && level.getBlockState(pos.below()).isSolidRender()) {
                    Entity created = type.create(level, EntitySpawnReason.EVENT);
                    if (created instanceof Mob mob) {
                        mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                        mob.addTag(materializada ? "pesadilla_materializada" : "alucinacion_cordura");
                        mob.addTag("cordura_dueno_" + player.getUUID());
                        mob.setSilent(!materializada);
                        mob.setTarget(player);
                        level.addFreshEntity(mob);
                    }
                    return;
                }
            }
        }
    }

    private static void intentarSpawnearMimicSubterraneo(ServerLevel level, BlockPos center) {
        var rng = ThreadLocalRandom.current();

        int centerChunkX = center.getX() >> 4;
        int centerChunkZ = center.getZ() >> 4;
        for (int cx = centerChunkX - 2; cx <= centerChunkX + 2; cx++) {
            for (int cz = centerChunkZ - 2; cz <= centerChunkZ + 2; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
                    if (!(be instanceof ChestBlockEntity chest)) continue;
                    if (chest.getLootTable() == null) continue;
                    BlockPos pos = be.getBlockPos();
                    double distSq = pos.distSqr(center);
                    if (distSq < 49.0 || distSq > 1444.0) continue;
                    if (level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 7.0, false) != null) continue;
                    BlockState state = level.getBlockState(pos);
                    if (!(state.getBlock() instanceof ChestBlock)) continue;
                    if (!state.hasProperty(ChestBlock.TYPE) || state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) continue;

                    GlobalPos key = GlobalPos.of(level.dimension(), pos.immutable());
                    if (COFRES_MIMIC_EVALUADOS.contains(key)) continue;
                    if (COFRES_MIMIC_EVALUADOS.size() >= MAX_COFRES_MIMIC_EVALUADOS) {
                        COFRES_MIMIC_EVALUADOS.clear();
                    }
                    COFRES_MIMIC_EVALUADOS.add(key);
                    if (rng.nextFloat() >= 0.28F) continue;

                    ResourceKey<LootTable> lootTable = chest.getLootTable();
                    long lootSeed = chest.getLootTableSeed();
                    Direction facing = state.hasProperty(ChestBlock.FACING) ? state.getValue(ChestBlock.FACING) : Direction.NORTH;
                    float yaw = facing.toYRot();

                    chest.setLootTable(null);
                    chest.setLootTableSeed(0L);
                    chest.clearContent();
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);

                    MimicEntity mimic = MIMIC.create(level, EntitySpawnReason.NATURAL);
                    if (mimic != null) {
                        mimic.setSavedLootTable(lootTable, lootSeed);
                        mimic.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yaw, 0.0f);
                        mimic.setYHeadRot(yaw);
                        mimic.setYBodyRot(yaw);
                        mimic.setPersistenceRequired();
                        level.addFreshEntity(mimic);
                        return;
                    }
                }
            }
        }
    }

    private static void actualizarBossBarsServidor(MinecraftServer server) {
        Set<UUID> vivos = new HashSet<>();
        for (ServerLevel lvl : server.getAllLevels()) {
            for (Entity entity : lvl.getAllEntities()) {
                if (!entity.isAlive()) continue;
                if (entity instanceof IronGolem golem && golem.entityTags().contains("coloso_ruina")) {
                    vivos.add(golem.getUUID());
                    actualizarBossBarProximidad(
                            golem, lvl,
                            Component.literal("§4§lColoso de Ruina"),
                            BossEvent.BossBarColor.RED,
                            BossEvent.BossBarOverlay.NOTCHED_10
                    );
                } else if (entity instanceof ElderGuardian elder && CursosActivos.isReyDeLoProfundo()) {
                    vivos.add(elder.getUUID());
                    actualizarBossBarProximidad(
                            elder, lvl,
                            Component.literal("§3§lRey de lo Profundo"),
                            BossEvent.BossBarColor.BLUE,
                            BossEvent.BossBarOverlay.NOTCHED_6
                    );
                }
            }
        }
        Iterator<Map.Entry<UUID, ServerBossEvent>> it = BOSS_BARS_ACTIVOS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ServerBossEvent> entry = it.next();
            if (!vivos.contains(entry.getKey())) {
                entry.getValue().removeAllPlayers();
                it.remove();
            }
        }
    }

    private static void actualizarBossBarProximidad(
            LivingEntity boss,
            ServerLevel level,
            Component titulo,
            BossEvent.BossBarColor color,
            BossEvent.BossBarOverlay overlay
    ) {
        UUID bossId = boss.getUUID();
        ServerBossEvent bar = BOSS_BARS_ACTIVOS.computeIfAbsent(
                bossId,
                id -> new ServerBossEvent(UUID.randomUUID(), titulo, color, overlay)
        );
        float progress = Math.clamp(boss.getHealth() / Math.max(1.0F, boss.getMaxHealth()), 0.0F, 1.0F);
        bar.setProgress(progress);

        Set<ServerPlayer> cercanos = new HashSet<>();
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(boss) <= 1024.0) { // 32 bloques
                cercanos.add(player);
                if (!bar.getPlayers().contains(player)) {
                    bar.addPlayer(player);
                }
            }
        }
        List<ServerPlayer> aRemover = new ArrayList<>();
        for (ServerPlayer tracked : bar.getPlayers()) {
            if (!cercanos.contains(tracked)) {
                aRemover.add(tracked);
            }
        }
        for (ServerPlayer p : aRemover) {
            bar.removePlayer(p);
        }
    }

    private static void limpiarBossBars() {
        for (ServerBossEvent bar : BOSS_BARS_ACTIVOS.values()) {
            bar.removeAllPlayers();
        }
        BOSS_BARS_ACTIVOS.clear();
    }

    public static void evaluarPhantomRaptor(Phantom phantom) {
        if (!CursosActivos.isPhantomsRaptores()) return;
        if (phantom.entityTags().contains("phantom_alfa") || phantom.entityTags().contains("phantom_raptor")) return;
        if (phantom.entityTags().contains("phantom_raptor_evaluado")) return;
        phantom.addTag("phantom_raptor_evaluado");

        // 35% de probabilidad de aparecer como Phantom Raptor, manteniendo Phantoms normales y sin bloquear Phantom Alfa
        if (ThreadLocalRandom.current().nextFloat() < 0.35f) {
            configurarPhantomRaptor(phantom);
        }
    }

    public static void configurarPhantomRaptor(Phantom phantom) {
        phantom.addTag("phantom_raptor_evaluado");
        phantom.addTag("phantom_raptor");
        if (phantom instanceof PhantomRaptorAccessor accessor) {
            accessor.ruleta$setPhantomRaptor(true);
        }
        if (phantom.entityTags().contains("ruleta_stats_init")) return;
        phantom.addTag("ruleta_stats_init");
        AttributeInstance scaleAttr = phantom.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.35);
        }
        AttributeInstance hpAttr = phantom.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(30.0);
            phantom.setHealth(30.0f);
        }
    }

    private static void procesarRaptosPhantom(MinecraftServer server, long currentTick) {
        Iterator<Map.Entry<UUID, RaptoPhantom>> it = RAPTOS_PHANTOM.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, RaptoPhantom> entry = it.next();
            ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
            RaptoPhantom rapto = entry.getValue();
            if (sp == null || !sp.isAlive() || sp.isCreative() || sp.isSpectator() || !(sp.level() instanceof ServerLevel sLvl)) {
                it.remove();
                continue;
            }
            Entity phantomEnt = sLvl.getEntity(rapto.phantomId());
            if (!(phantomEnt instanceof Phantom phantom) || !phantom.isAlive()) {
                it.remove();
                continue;
            }

            if (sp.getY() >= rapto.targetY() || currentTick >= rapto.expiryTick()
                    || !tieneLineaFisicaRana(sLvl, sp, sp.getEyePosition(), sp.getEyePosition().add(0.0, 1.1, 0.0))) {
                sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                        SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.3f, 0.7f);
                sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1));
                sp.setDeltaMovement(0.0, -0.15, 0.0);
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                it.remove();
                continue;
            }

            // Elevar suavemente al Phantom y al jugador debajo de sus garras
            phantom.setDeltaMovement(phantom.getDeltaMovement().x * 0.5, 0.30, phantom.getDeltaMovement().z * 0.5);
            double dx = (phantom.getX() - sp.getX()) * 0.35;
            double dz = (phantom.getZ() - sp.getZ()) * 0.35;
            sp.setDeltaMovement(dx, 0.30, dz);
            sp.resetFallDistance();
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
            if (currentTick % 4 == 0) {
                sLvl.sendParticles(ParticleTypes.CRIMSON_SPORE, sp.getX(), sp.getY() + 1.5, sp.getZ(), 4, 0.3, 0.2, 0.3, 0.02);
            }
        }
    }

    private static void procesarEsqueletosYBrujas(MinecraftServer server, long currentTick) {
        for (ServerLevel lvl : server.getAllLevels()) {
            List<Witch> brujasAInvocar = new ArrayList<>();
            for (Entity entity : lvl.getAllEntities()) {
                if (!entity.isAlive()) continue;

                // Esqueletos con Espada (Nivel 1)
                if (CursosActivos.isEsqueletosConEspada() && entity instanceof Skeleton skeleton) {
                    UUID id = skeleton.getUUID();
                    Player nearest = lvl.getNearestPlayer(
                            skeleton.getX(), skeleton.getY(), skeleton.getZ(),
                            12.0,
                            e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                    );
                    if (nearest != null && skeleton.distanceToSqr(nearest) <= 9.0) { // <= 3 bloques
                        if (!ESQUELETO_EVALUADO_MELEE.contains(id) && skeleton.getMainHandItem().is(Items.BOW)) {
                            ESQUELETO_EVALUADO_MELEE.add(id);
                            if (ThreadLocalRandom.current().nextFloat() < 0.20f) {
                                ESQUELETO_ARCO_ORIGINAL.put(id, skeleton.getMainHandItem().copy());
                                skeleton.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
                                skeleton.reassessWeaponGoal();
                                Vec3 lunge = nearest.position().subtract(skeleton.position()).multiply(1.0, 0.0, 1.0);
                                if (lunge.lengthSqr() > 1.0E-4) {
                                    lunge = lunge.normalize().scale(0.62);
                                    skeleton.setDeltaMovement(lunge.x, 0.22, lunge.z);
                                }
                                lvl.playSound(null, skeleton.getX(), skeleton.getY(), skeleton.getZ(),
                                        SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.HOSTILE, 0.9f, 1.2f);
                            }
                        }
                    } else if (nearest == null || skeleton.distanceToSqr(nearest) > 16.0) { // > 4 bloques
                        ESQUELETO_EVALUADO_MELEE.remove(id);
                        ItemStack arcoOriginal = ESQUELETO_ARCO_ORIGINAL.remove(id);
                        if (arcoOriginal != null) {
                            skeleton.setItemSlot(EquipmentSlot.MAINHAND, arcoOriginal);
                            skeleton.reassessWeaponGoal();
                        }
                    }
                }

                // Bruja Reflejante (Nivel 2): Support mágico con domo permanente que comparte hasta a 3 mobs cercanos (reasignando al morir alguno)
                if (CursosActivos.isBrujaReflejante() && currentTick % 10 == 0 && entity instanceof Witch witch) {
                    if (witch instanceof com.luishugomod01.ruleta.EscudoReflejanteAccessor wAcc && !wAcc.ruleta$hasEscudoReflejante()) {
                        wAcc.ruleta$setEscudoReflejante(true);
                    }
                    UUID witchId = witch.getUUID();
                    int actuales = 0;
                    Iterator<Map.Entry<UUID, UUID>> checkIt = ESCUDO_REFLEJANTE_BRUJA.entrySet().iterator();
                    while (checkIt.hasNext()) {
                        Map.Entry<UUID, UUID> e = checkIt.next();
                        if (witchId.equals(e.getValue())) {
                            Entity prot = lvl.getEntity(e.getKey());
                            if (prot instanceof Mob m && m instanceof net.minecraft.world.entity.monster.Enemy
                                    && m.isAlive() && witch.distanceToSqr(m) <= 24.0 * 24.0) {
                                if (m instanceof com.luishugomod01.ruleta.EscudoReflejanteAccessor mAcc && !mAcc.ruleta$hasEscudoReflejante()) {
                                    mAcc.ruleta$setEscudoReflejante(true);
                                }
                                actuales++;
                            } else {
                                if (prot instanceof com.luishugomod01.ruleta.EscudoReflejanteAccessor mAcc) {
                                    mAcc.ruleta$setEscudoReflejante(false);
                                }
                                checkIt.remove();
                            }
                        }
                    }
                    if (actuales < 3) {
                        List<Mob> aliados = lvl.getEntitiesOfClass(
                                Mob.class,
                                witch.getBoundingBox().inflate(14.0),
                                m -> m instanceof net.minecraft.world.entity.monster.Enemy
                                        && !(m instanceof Witch) && m.isAlive() && !tieneEscudoReflejante(m, lvl)
                        );
                        if (!aliados.isEmpty()) {
                            aliados.sort(Comparator.comparingDouble(witch::distanceToSqr));
                            int nuevos = 0;
                            for (Mob aliado : aliados) {
                                if (actuales + nuevos >= 3) break;
                                ESCUDO_REFLEJANTE_BRUJA.put(aliado.getUUID(), witchId);
                                if (aliado instanceof com.luishugomod01.ruleta.EscudoReflejanteAccessor mAcc) {
                                    mAcc.ruleta$setEscudoReflejante(true);
                                }
                                nuevos++;
                            }
                            if (nuevos > 0) {
                                lvl.playSound(null, witch.getX(), witch.getY(), witch.getZ(),
                                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.2f, 1.25f);
                            }
                        }
                    }
                }

                // Brujas Nigromantes (Nivel 3)
                if (CursosActivos.isBrujasNigromantes() && currentTick % 10 == 0 && entity instanceof Witch witch) {
                    LivingEntity target = witch.getTarget();
                    if (target instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
                            && witch.distanceToSqr(p) <= 400.0) {
                        long lastSummon = ULTIMA_INVOCACION_BRUJA.getOrDefault(witch.getUUID(), -500L);
                        if (currentTick - lastSummon >= 400L) { // 20 segundos
                            ULTIMA_INVOCACION_BRUJA.put(witch.getUUID(), currentTick);
                            brujasAInvocar.add(witch);
                        }
                    }
                }
            }

            if (!brujasAInvocar.isEmpty()) {
                EntityType<?> zombieType = BuiltInRegistries.ENTITY_TYPE
                        .getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie"))
                        .orElse(null);
                if (zombieType != null) {
                    for (Witch witch : brujasAInvocar) {
                        LivingEntity target = witch.getTarget();
                        lvl.playSound(null, witch.getX(), witch.getY(), witch.getZ(),
                                SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.3f, 0.9f);
                        lvl.sendParticles(ParticleTypes.WITCH, witch.getX(), witch.getY() + 1.0, witch.getZ(), 24, 0.6, 0.5, 0.6, 0.06);
                        lvl.sendParticles(ParticleTypes.SOUL, witch.getX(), witch.getY() + 0.8, witch.getZ(), 12, 0.5, 0.3, 0.5, 0.03);
                        for (int i = 0; i < 3; i++) {
                            double ang = (Math.PI * 2.0 * i) / 3.0;
                            double zx = witch.getX() + Math.cos(ang) * 1.4;
                            double zz = witch.getZ() + Math.sin(ang) * 1.4;
                            Entity created = zombieType.create(lvl, EntitySpawnReason.MOB_SUMMONED);
                            if (created instanceof Zombie baby) {
                                baby.setBaby(true);
                                baby.snapTo(zx, witch.getY(), zz, witch.getYRot(), 0.0f);
                                AttributeInstance hp = baby.getAttribute(Attributes.MAX_HEALTH);
                                if (hp != null) {
                                    hp.setBaseValue(10.0); // Mitad de vida (10 HP = 5 corazones)
                                }
                                baby.setHealth(10.0f);
                                if (target != null && target.isAlive()) {
                                    baby.setTarget(target);
                                }
                                lvl.addFreshEntity(baby);
                            }
                        }
                    }
                }
            }
        }
    }

    public static boolean esAdministrador(ServerPlayer player, MinecraftServer server) {
        if (player == null || server == null) return false;
        return player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
                || server.isSingleplayerOwner(player.nameAndId());
    }

    public static void aplicarCuccoSalvaje(Chicken chicken) {
        if (chicken.entityTags().contains("cucco_salvaje_aplicado")) return;
        configurarCuccoSalvaje(chicken);
    }

    public static void configurarCuccoSalvaje(Chicken chicken) {
        chicken.addTag("cucco_salvaje_aplicado");
        AttributeInstance healthAttr = chicken.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(15.0);
            chicken.setHealth(15.0f);
        }
    }

    public static void aplicarSuperMurcielago(Bat bat) {
        if (bat.entityTags().contains("super_murcielago_aplicado")) return;
        bat.addTag("super_murcielago_aplicado");
        AttributeInstance scaleAttr = bat.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(2.0);
        }
        AttributeInstance healthAttr = bat.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(10.0);
            bat.setHealth(10.0f);
        }
    }

    public static void aplicarAbejaAsesina(Bee bee, ServerLevel level) {
        if (bee.getTarget() instanceof Player targetPlayer && targetPlayer.isAlive()
                && !targetPlayer.isCreative() && !targetPlayer.isSpectator()) {
            return;
        }
        Player nearest = level.getNearestPlayer(
                bee.getX(), bee.getY(), bee.getZ(),
                32.0,
                entity -> entity instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
        );
        if (nearest != null) {
            bee.setTarget(nearest);
            bee.startPersistentAngerTimer();
        }
    }

    public static void aplicarCargaPesada(Ravager ravager) {
        if (!ravager.entityTags().contains("carga_pesada_aplicada")) {
            ravager.addTag("carga_pesada_aplicada");
            AttributeInstance healthAttr = ravager.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                healthAttr.setBaseValue(300.0);
                ravager.setHealth(300.0f);
            }
            AttributeInstance dmgAttr = ravager.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmgAttr != null) {
                dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 1.5);
            }
        }
        ravager.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 1));
    }

    public static void aplicarVexGrande(Vex vex) {
        if (vex.entityTags().contains("vex_grande_aplicado")) return;
        vex.addTag("vex_grande_aplicado");
        AttributeInstance scaleAttr = vex.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(2.0);
        }
        AttributeInstance dmgAttr = vex.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 2.0);
        }
    }

    public static void aplicarResistenciaFisica(Vindicator vindicator) {
        vindicator.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 0));
        vindicator.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0));
    }

    public static void aplicarReyDeLoProfundo(ElderGuardian elderGuardian) {
        if (elderGuardian.entityTags().contains("rey_profundo_aplicado")) return;
        elderGuardian.addTag("rey_profundo_aplicado");
        AttributeInstance healthAttr = elderGuardian.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(170.0);
            elderGuardian.setHealth(170.0f);
        }
    }

    public static void equiparEscopetaPillager(Pillager pillager, ServerLevel level) {
        if (pillager.entityTags().contains("escopeta_equipada")) return;
        pillager.addTag("escopeta_equipada");

        ItemStack crossbow = new ItemStack(Items.CROSSBOW);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.MULTISHOT).ifPresent(h -> crossbow.enchant(h, 6));
            reg.get(Enchantments.QUICK_CHARGE).ifPresent(h -> crossbow.enchant(h, 2));
            reg.get(Enchantments.PIERCING).ifPresent(h -> crossbow.enchant(h, 5));
        });
        pillager.setItemSlot(EquipmentSlot.MAINHAND, crossbow);
        pillager.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
    }

    public static void aplicarFallaMecanica(IronGolem golem, ServerLevel level) {
        if (golem.entityTags().contains("coloso_ruina")) {
            return;
        }
        if (golem.isPlayerCreated()) {
            golem.setPlayerCreated(false);
        }
        if (!golem.entityTags().contains("falla_mecanica_escala")) {
            golem.addTag("falla_mecanica_escala");
            AttributeInstance scaleAttr = golem.getAttribute(Attributes.SCALE);
            if (scaleAttr != null) {
                scaleAttr.setBaseValue(1.8);
            }
        }

        // Por cada deterioro recibido aumenta en +1 sus efectos (base Fuerza I y Velocidad I = amplificador 0)
        int bonusDeterioro = switch (golem.getCrackiness()) {
            case NONE -> 0;
            case LOW -> 1;
            case MEDIUM -> 2;
            case HIGH -> 3;
        };
        golem.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 60, bonusDeterioro, false, false, true));
        golem.addEffect(new MobEffectInstance(MobEffects.SPEED, 60, bonusDeterioro, false, false, true));

        boolean menosDe25Vida = golem.getHealth() < (golem.getMaxHealth() * 0.25f);
        if (menosDe25Vida) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, golem.getX(), golem.getY() + 1.5, golem.getZ(), 8, 0.5, 0.6, 0.5, 0.06);
            LivingEntity currentTarget = golem.getTarget();
            if (currentTarget != null && currentTarget.isAlive() && currentTarget != golem
                    && !(currentTarget instanceof Player p && (p.isCreative() || p.isSpectator()))) {
                double dy = currentTarget.getY() - golem.getY();
                if (dy >= 1.5 && dy <= 4.0 && golem.distanceToSqr(currentTarget) <= 16.0 && golem.onGround()) {
                    BlockPos basePilar = currentTarget.blockPosition().below();
                    for (int yOff = 0; yOff >= -2; yOff--) {
                        BlockPos bp = basePilar.offset(0, yOff, 0);
                        BlockState bs = level.getBlockState(bp);
                        if (!bs.isAir() && bs.getDestroySpeed(level, bp) >= 0.0F && bs.getDestroySpeed(level, bp) < 20.0F) {
                            level.destroyBlock(bp, true);
                        }
                    }
                    Vec3 leap = currentTarget.position().subtract(golem.position()).multiply(1.0, 0.0, 1.0);
                    leap = leap.lengthSqr() > 1.0E-4 ? leap.normalize().scale(0.45) : Vec3.ZERO;
                    golem.setDeltaMovement(leap.x, 0.52, leap.z);
                    level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                            SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.4f, 0.65f);
                }
                return;
            }
            List<LivingEntity> cercanos = level.getEntitiesOfClass(
                    LivingEntity.class,
                    golem.getBoundingBox().inflate(24.0),
                    e -> e != golem && e.isAlive() && !(e instanceof IronGolem)
                            && !(e instanceof Player p && (p.isCreative() || p.isSpectator()))
            );
            cercanos.sort(Comparator.comparingDouble(golem::distanceToSqr));
            if (!cercanos.isEmpty()) {
                golem.setTarget(cercanos.get(0));
                golem.startPersistentAngerTimer();
            }
        } else {
            if (golem.getTarget() instanceof Player targetPlayer && targetPlayer.isAlive()
                    && !targetPlayer.isCreative() && !targetPlayer.isSpectator()) {
                return;
            }
            Player nearest = level.getNearestPlayer(
                    golem.getX(), golem.getY(), golem.getZ(),
                    32.0,
                    entity -> entity instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (nearest != null) {
                golem.setTarget(nearest);
                golem.startPersistentAngerTimer();
            }
        }
    }

    public static void prepararIllusioner(Illusioner illusioner, ServerLevel level) {
        if (!illusioner.entityTags().contains("illusioner_equipado")) {
            illusioner.addTag("illusioner_equipado");
            ItemStack bow = new ItemStack(Items.BOW);
            level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
                reg.get(Enchantments.PUNCH).ifPresent(h -> bow.enchant(h, 10));
                reg.get(Enchantments.POWER).ifPresent(h -> bow.enchant(h, 3));
            });
            illusioner.setItemSlot(EquipmentSlot.MAINHAND, bow);
            illusioner.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
        }
        illusioner.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, MobEffectInstance.INFINITE_DURATION, 2));
    }

    public static void evaluarSpawnIllusionerAcompaniante(Raider raider, ServerLevel level) {
        if (!CursosActivos.isAdivinaQuien()) return;
        if (raider.entityTags().contains("illusioner_spawn_evaluado")) return;
        raider.addTag("illusioner_spawn_evaluado");

        boolean enRaid = raider.hasActiveRaid();
        boolean enPatrulla = raider.isPatrolLeader() || raider.hasPatrolTarget();
        boolean enOutpost = level.structureManager().getStructureWithPieceAt(
                raider.blockPosition(),
                holder -> holder.is(BuiltinStructures.PILLAGER_OUTPOST)
        ).isValid();

        if (!enRaid && !enPatrulla && !enOutpost) return;

        var nearbyIllusioners = level.getEntitiesOfClass(Illusioner.class, raider.getBoundingBox().inflate(32.0), Entity::isAlive);
        if (nearbyIllusioners.size() >= 2) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.25f) {
            EntityType<?> illusionerType = getIllusionerType();
            if (illusionerType != null) {
                Entity created = illusionerType.create(level, EntitySpawnReason.EVENT);
                if (created instanceof Illusioner illusioner) {
                    illusioner.snapTo(raider.getX(), raider.getY(), raider.getZ(), raider.getYRot(), 0.0f);
                    illusioner.addTag("illusioner_spawn_evaluado");
                    prepararIllusioner(illusioner, level);
                    if (enRaid && raider.getCurrentRaid() != null) {
                        raider.getCurrentRaid().addWaveMob(level, raider.getWave(), illusioner, false);
                    } else if (enPatrulla && raider.getPatrolTarget() != null) {
                        illusioner.setPatrolTarget(raider.getPatrolTarget());
                    }
                    level.addFreshEntity(illusioner);
                }
            }
        }
    }

    private static boolean estaTocandoMagmaDirectamente(ServerLevel level, AABB playerBox) {
        // Comprobación axial por caras (X, Y, Z por separado) encogiendo ligeramente los otros 2 ejes
        // para evitar falsos positivos diagonales cuando el bloque de magma está tapado por bloques adyacentes
        AABB[] axialBoxes = new AABB[] {
                playerBox.inflate(0.03, -0.02, -0.02),
                playerBox.inflate(-0.02, 0.03, -0.02),
                playerBox.inflate(-0.02, -0.02, 0.03)
        };
        for (AABB box : axialBoxes) {
            for (BlockPos bp : BlockPos.betweenClosed(
                    (int) Math.floor(box.minX), (int) Math.floor(box.minY), (int) Math.floor(box.minZ),
                    (int) Math.floor(box.maxX), (int) Math.floor(box.maxY), (int) Math.floor(box.maxZ))) {
                if (level.getBlockState(bp).is(Blocks.MAGMA_BLOCK)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void equiparTridenteArtesMaritimos(Drowned drowned) {
        if (drowned.entityTags().contains("artes_maritimos_equipado")) {
            return;
        }
        drowned.addTag("artes_maritimos_equipado");
        if (!drowned.getMainHandItem().is(Items.TRIDENT)) {
            drowned.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
            drowned.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
        }
    }

    public static void configurarPykete(Drowned drowned) {
        if (drowned.entityTags().contains("pykete_arponero")) {
            return;
        }
        drowned.addTag("artes_maritimos_equipado");
        drowned.addTag("pykete_arponero");
        if (!drowned.getMainHandItem().is(Items.TRIDENT)) {
            drowned.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
            drowned.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
        }
        ItemStack helmet = drowned.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()) {
            drowned.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TURTLE_HELMET));
            drowned.setDropChance(EquipmentSlot.HEAD, 0.0f);
        }
    }

    public static void procesarPykete(Drowned drowned, ServerLevel level, long currentTick) {
        if (!drowned.isAlive()) return;

        // Búsqueda de objetivo: jugador de supervivencia más cercano en 24 bloques
        LivingEntity target = drowned.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = level.getNearestPlayer(
                    drowned.getX(), drowned.getY(), drowned.getZ(),
                    24.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (target != null) {
                drowned.setTarget(target);
            }
        }

        if (target != null && target.isAlive()) {
            drowned.getLookControl().setLookAt(target, 35.0f, 35.0f);
            double distSqr = drowned.distanceToSqr(target);

            // Si está entre 3.0 y 24.0 bloques y tiene línea de visión, arrojar tridente periódicamente
            if (distSqr >= 9.0 && distSqr <= 576.0 && drowned.hasLineOfSight(target)) {
                long seed = Math.abs(drowned.getUUID().getMostSignificantBits());
                if ((currentTick + seed) % 45 == 0) {
                    ItemStack tridenteMano = drowned.getMainHandItem().is(Items.TRIDENT)
                            ? drowned.getMainHandItem().copy()
                            : new ItemStack(Items.TRIDENT);
                    ThrownTrident trident = new ThrownTrident(level, drowned, tridenteMano);
                    trident.addTag("tridente_pykete");
                    double dx = target.getX() - drowned.getX();
                    double dy = (target.getY() + target.getEyeHeight() * 0.5) - (drowned.getY() + 1.2);
                    double dz = target.getZ() - drowned.getZ();
                    double horizDist = Math.sqrt(dx * dx + dz * dz);
                    trident.shoot(dx, dy + horizDist * 0.12, dz, 1.6f, 1.0f);

                    level.playSound(null, drowned.getX(), drowned.getY(), drowned.getZ(),
                            SoundEvents.DROWNED_SHOOT, SoundSource.HOSTILE, 1.2f, 1.0f / (ThreadLocalRandom.current().nextFloat() * 0.4f + 0.8f));
                    drowned.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
                    level.addFreshEntity(trident);
                }
            }
        }
    }

    public static void iniciarArrastrePykete(ServerPlayer player, Drowned drowned) {
        if (player == null || drowned == null || !(player.level() instanceof ServerLevel sLvl)) {
            return;
        }
        if (player.level() != drowned.level()) {
            return;
        }

        double dx = drowned.getX() - player.getX();
        double dy = drowned.getY() - player.getY();
        double dz = drowned.getZ() - player.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 1.2) {
            return;
        }

        if (player.isPassenger()) {
            player.stopRiding();
        }

        double pullDist = Math.min(8.0, Math.max(0.0, dist - 1.1));
        double nx = dx / dist;
        double ny = dy / dist;
        double nz = dz / dist;

        double destX = player.getX() + nx * pullDist;
        double destY = player.getY() + ny * pullDist;
        double destZ = player.getZ() + nz * pullDist;

        trazarCuerdaAlgas(sLvl, player, drowned);
        sLvl.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 0.9, player.getZ(), 18, 0.35, 0.4, 0.35, 0.12);
        sLvl.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.HOSTILE, 1.8f, 0.55f);

        double initialLift = drowned.isInWater() && player.isInWater() ? -0.08 : 0.34;
        player.setDeltaMovement(nx * 1.15, ny * 0.45 + initialLift, nz * 1.15);
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));

        ARRASTRES_PYKETE.put(player.getUUID(), new ArrastrePykete(drowned.getUUID(), destX, destY, destZ, 7));
    }

    private static void procesarArrastresPykete(MinecraftServer server) {
        Iterator<Map.Entry<UUID, ArrastrePykete>> it = ARRASTRES_PYKETE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ArrastrePykete> entry = it.next();
            ServerPlayer sp = server.getPlayerList().getPlayer(entry.getKey());
            ArrastrePykete arrastre = entry.getValue();

            if (sp == null || !sp.isAlive() || sp.isCreative() || sp.isSpectator()
                    || !(sp.level() instanceof ServerLevel sLvl)) {
                it.remove();
                continue;
            }

            if (arrastre.ticksRestantes() <= 0 || sp.horizontalCollision) {
                it.remove();
                continue;
            }

            double dx = arrastre.destinoX() - sp.getX();
            double dy = arrastre.destinoY() - sp.getY();
            double dz = arrastre.destinoZ() - sp.getZ();
            double distHoriz = Math.hypot(dx, dz);
            double distTotal = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distTotal < 0.85) {
                sp.setDeltaMovement(sp.getDeltaMovement().scale(0.35));
                sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
                it.remove();
                continue;
            }

            Entity owner = sLvl.getEntity(arrastre.drownedId());
            if (owner instanceof Drowned drowned && drowned.isAlive()) {
                trazarCuerdaAlgas(sLvl, sp, drowned);
            }

            double stepSpeed = Math.min(1.18, Math.max(0.55, distHoriz / Math.max(1, arrastre.ticksRestantes())));
            double vx = (dx / distTotal) * stepSpeed;
            double vz = (dz / distTotal) * stepSpeed;
            double vy = (dy / distTotal) * (stepSpeed * 0.55);
            if (!sp.isInWater() && sp.onGround()) {
                vy = Math.max(vy, 0.24);
            } else if (owner instanceof Drowned d && d.isInWater() && sp.isInWater()) {
                vy = Math.min(vy, -0.06);
            }

            Vec3 spCenter = sp.position().add(0.0, sp.getBbHeight() * 0.5, 0.0);
            if (!tieneLineaFisicaRana(sLvl, sp, spCenter, spCenter.add(vx, vy, vz))) {
                it.remove();
                continue;
            }

            sp.setDeltaMovement(vx, vy, vz);
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));

            entry.setValue(new ArrastrePykete(
                    arrastre.drownedId(),
                    arrastre.destinoX(),
                    arrastre.destinoY(),
                    arrastre.destinoZ(),
                    arrastre.ticksRestantes() - 1
            ));
        }
    }

    private static void trazarCuerdaAlgas(ServerLevel sLvl, ServerPlayer player, Drowned drowned) {
        double dx = drowned.getX() - player.getX();
        double dy = (drowned.getY() + 1.1) - (player.getY() + 0.9);
        double dz = drowned.getZ() - player.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int steps = Math.min(28, Math.max(6, (int) (dist * 2.0)));
        for (int i = 1; i < steps; i++) {
            double t = (double) i / steps;
            sLvl.sendParticles(
                    ParticleTypes.COMPOSTER,
                    player.getX() + dx * t,
                    player.getY() + 0.9 + dy * t,
                    player.getZ() + dz * t,
                    1, 0.02, 0.02, 0.02, 0.0
            );
        }
    }

    public static void aplicarEnergiaPoseica(Drowned drowned, ServerLevel level) {
        if (drowned.entityTags().contains("energia_poseica_aplicada")) return;
        drowned.addTag("energia_poseica_aplicada");

        ItemStack current = drowned.getMainHandItem();
        if (!current.is(Items.TRIDENT)) {
            if (!CursosActivos.isArtesMaritimos() && !CursosActivos.isMonturaAcuatica()
                    && ThreadLocalRandom.current().nextFloat() >= 0.35f) {
                return;
            }
            current = new ItemStack(Items.TRIDENT);
        }

        final ItemStack trident = current.copy();
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.IMPALING).ifPresent(h -> trident.enchant(h, 5));
            reg.get(Enchantments.CHANNELING).ifPresent(h -> trident.enchant(h, 1));
        });
        drowned.setItemSlot(EquipmentSlot.MAINHAND, trident);
        drowned.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
    }

    public static void aplicarMonturaAcuatica(Drowned drowned, ServerLevel level) {
        if (drowned.entityTags().contains("montura_acuatica_evaluada")) return;
        drowned.addTag("montura_acuatica_evaluada");

        if (drowned.isPassenger() || drowned.isBaby()) return;

        // 10% de probabilidad de aparecer montado en un Nautilo o Delfín
        if (ThreadLocalRandom.current().nextFloat() < 0.10f) {
            boolean usarDelfin = ThreadLocalRandom.current().nextBoolean();
            EntityType<?> mountType = usarDelfin ? getDolphinType() : getZombieNautilusType();
            if (mountType == null) {
                mountType = getZombieNautilusType();
            }
            if (mountType != null) {
                Entity created = mountType.create(level, EntitySpawnReason.JOCKEY);
                if (created instanceof Mob mount) {
                    if (mountType == getDolphinType()) {
                        mount.addTag("montura_acuatica_delfin");
                    }
                    mount.snapTo(drowned.getX(), drowned.getY(), drowned.getZ(), drowned.getYRot(), 0.0f);
                    mount.finalizeSpawn(level, level.getCurrentDifficultyAt(drowned.blockPosition()), EntitySpawnReason.JOCKEY, null);
                    level.addFreshEntity(mount);
                    drowned.startRiding(mount, true, true);
                    level.getChunkSource().sendToTrackingPlayers(mount, new ClientboundSetPassengersPacket(mount));
                }
            }
        }
    }

    private static void infestarParedesMineshaft(ServerLevel level, BlockPos center) {
        boolean enMineshaft = false;
        for (int dx = -8; dx <= 8 && !enMineshaft; dx += 2) {
            for (int dy = -3; dy <= 3 && !enMineshaft; dy += 2) {
                for (int dz = -8; dz <= 8 && !enMineshaft; dz += 2) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!level.isLoaded(p)) continue;
                    BlockState s = level.getBlockState(p);
                    if (s.is(Blocks.OAK_PLANKS) || s.is(Blocks.DARK_OAK_PLANKS)
                            || s.is(Blocks.OAK_FENCE) || s.is(Blocks.DARK_OAK_FENCE)
                            || s.is(Blocks.RAIL) || s.is(Blocks.COBWEB)) {
                        enMineshaft = true;
                    }
                }
            }
        }
        if (!enMineshaft) return;

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < 12; i++) {
            int dx = rng.nextInt(-10, 11);
            int dy = rng.nextInt(-3, 4);
            int dz = rng.nextInt(-10, 11);
            BlockPos targetPos = center.offset(dx, dy, dz);
            if (!level.isLoaded(targetPos)) continue;

            BlockState state = level.getBlockState(targetPos);
            boolean expuestaEnPared = false;
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BlockState adj = level.getBlockState(targetPos.relative(dir));
                if (adj.isAir() || adj.is(Blocks.COBWEB) || adj.is(Blocks.OAK_FENCE) || adj.is(Blocks.DARK_OAK_FENCE)) {
                    expuestaEnPared = true;
                    break;
                }
            }
            if (!expuestaEnPared) continue;

            if (state.is(Blocks.STONE)) {
                level.setBlock(targetPos, Blocks.INFESTED_STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            } else if (state.is(Blocks.DEEPSLATE)) {
                level.setBlock(targetPos, Blocks.INFESTED_DEEPSLATE.defaultBlockState(), Block.UPDATE_CLIENTS);
            } else if (state.is(Blocks.COBBLESTONE)) {
                level.setBlock(targetPos, Blocks.INFESTED_COBBLESTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    private static boolean tieneFuenteDeCalorCercana(ServerLevel level, BlockPos center, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    BlockPos p = center.offset(dx, dy, dz);
                    if (!level.isLoaded(p)) continue;
                    BlockState s = level.getBlockState(p);
                    if (s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH)
                            || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH)
                            || s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN)
                            || s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE)
                            || s.is(Blocks.FIRE) || s.is(Blocks.SOUL_FIRE)
                            || s.is(Blocks.LAVA) || s.is(Blocks.MAGMA_BLOCK)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static void intentarSpawnearJineteEclipse(ServerLevel level, ServerPlayer player) {
        var nearbyEclipseMobs = level.getEntities(
                player,
                player.getBoundingBox().inflate(48.0),
                e -> e.isAlive() && (e.entityTags().contains("eclipse_inmune_sol") || e.entityTags().contains("eclipse_bat"))
        );
        if (nearbyEclipseMobs.size() >= 8) return;

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double angle = rng.nextDouble() * Math.PI * 2.0;
        double dist = 16.0 + rng.nextDouble() * 16.0;
        double sx = player.getX() + Math.cos(angle) * dist;
        double sz = player.getZ() + Math.sin(angle) * dist;
        BlockPos col = BlockPos.containing(sx, player.getY(), sz);
        if (!level.isLoaded(col)) return;

        BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col);
        int branch = rng.nextInt(3);

        if (branch == 2) {
            // Creaking con Velocidad II en el suelo durante el Eclipse Solar
            EntityType<?> creakingType = getCreakingType();
            BlockPos floorPos = ground.below();
            if (creakingType != null && level.isLoaded(floorPos)
                    && level.getBlockState(floorPos).isFaceSturdy(level, floorPos, Direction.UP)
                    && level.getBlockState(ground).getCollisionShape(level, ground).isEmpty()) {
                Entity cEnt = creakingType.create(level, EntitySpawnReason.EVENT);
                if (cEnt instanceof Creaking creaking) {
                    creaking.snapTo(ground.getX() + 0.5, ground.getY(), ground.getZ() + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                    creaking.addTag("eclipse_inmune_sol");
                    creaking.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 1));
                    creaking.setTarget(player);
                    level.addFreshEntity(creaking);
                    return;
                }
            }
        }

        double sy = Math.max(player.getY() + 8.0, ground.getY() + 8.0);
        BlockPos airPos = BlockPos.containing(sx, sy, sz);
        if (!level.getBlockState(airPos).isAir()) return;

        if (branch == 0) {
            // Stray con Lanza de Diamante Filo II montando un Phantom
            EntityType<?> phantomType = getPhantomType();
            EntityType<?> strayType = getStrayType();
            if (phantomType != null && strayType != null) {
                Entity pEnt = phantomType.create(level, EntitySpawnReason.EVENT);
                Entity sEnt = strayType.create(level, EntitySpawnReason.JOCKEY);
                if (pEnt instanceof Phantom phantom && sEnt instanceof Stray stray) {
                    phantom.snapTo(sx, sy, sz, rng.nextFloat() * 360.0f, 0.0f);
                    phantom.addTag("eclipse_inmune_sol");
                    phantom.setTarget(player);

                    stray.snapTo(sx, sy, sz, rng.nextFloat() * 360.0f, 0.0f);
                    stray.addTag("eclipse_inmune_sol");

                    ItemStack spear = new ItemStack(Items.DIAMOND_SPEAR);
                    level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
                        reg.get(Enchantments.SHARPNESS).ifPresent(h -> spear.enchant(h, 2));
                    });
                    stray.setItemSlot(EquipmentSlot.MAINHAND, spear);
                    stray.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
                    stray.setTarget(player);

                    level.addFreshEntity(phantom);
                    level.addFreshEntity(stray);
                    stray.startRiding(phantom, true, true);
                    level.getChunkSource().sendToTrackingPlayers(phantom, new ClientboundSetPassengersPacket(phantom));
                }
            }
        } else {
            // Bruja montando un Murciélago
            EntityType<?> batType = getBatType();
            EntityType<?> witchType = getWitchType();
            if (batType != null && witchType != null) {
                Entity bEnt = batType.create(level, EntitySpawnReason.EVENT);
                Entity wEnt = witchType.create(level, EntitySpawnReason.JOCKEY);
                if (bEnt instanceof Bat bat && wEnt instanceof Witch witch) {
                    bat.snapTo(sx, sy - 3.0, sz, rng.nextFloat() * 360.0f, 0.0f);
                    bat.setResting(false);
                    bat.addTag("eclipse_bat");
                    AttributeInstance batHp = bat.getAttribute(Attributes.MAX_HEALTH);
                    if (batHp != null) {
                        batHp.setBaseValue(24.0);
                        bat.setHealth(24.0f);
                    }

                    witch.snapTo(sx, sy - 3.0, sz, rng.nextFloat() * 360.0f, 0.0f);
                    witch.setTarget(player);

                    level.addFreshEntity(bat);
                    level.addFreshEntity(witch);
                    witch.startRiding(bat, true, true);
                    level.getChunkSource().sendToTrackingPlayers(bat, new ClientboundSetPassengersPacket(bat));
                }
            }
        }
    }

    public static void evaluarVerdugo(PiglinBrute brute, ServerLevel level) {
        if (!CursosActivos.isElVerdugo()) return;
        if (brute.entityTags().contains("piglin_verdugo_evaluado")) return;
        brute.addTag("piglin_verdugo_evaluado");

        if (ThreadLocalRandom.current().nextFloat() < 0.15f) {
            configurarElVerdugo(brute, level);
        }
    }

    public static void configurarElVerdugo(PiglinBrute brute, ServerLevel level) {
        brute.addTag("piglin_verdugo_evaluado");
        brute.addTag("piglin_verdugo");

        AttributeInstance scaleAttr = brute.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.5);
        }
        AttributeInstance hpAttr = brute.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(160.0);
            brute.setHealth(160.0f);
        }

        ItemStack axe = new ItemStack(Items.NETHERITE_AXE);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.SHARPNESS).ifPresent(sharpnessHolder -> {
                axe.enchant(sharpnessHolder, 6);
            });
        });
        brute.setItemSlot(EquipmentSlot.MAINHAND, axe);
        brute.setDropChance(EquipmentSlot.MAINHAND, 0.08f);
    }

    private static void procesarGiroVerdugo(PiglinBrute brute, ServerLevel level, long currentTick) {
        UUID id = brute.getUUID();
        int windup = VERDUGO_GIRO_WINDUP.getOrDefault(id, 0);
        if (windup > 0) {
            windup--;
            VERDUGO_GIRO_WINDUP.put(id, windup);
            brute.getNavigation().stop();
            brute.setYRot(brute.getYRot() + 32.0F);
            brute.yBodyRot = brute.getYRot();
            double ang = (windup * 0.65);
            level.sendParticles(ParticleTypes.CRIT,
                    brute.getX() + Math.cos(ang) * 2.2, brute.getY() + 1.1, brute.getZ() + Math.sin(ang) * 2.2,
                    4, 0.15, 0.15, 0.15, 0.05);
            if (windup == 0) {
                VERDUGO_GIRO_WINDUP.remove(id);
                ULTIMO_GIRO_VERDUGO.put(id, currentTick);
                level.playSound(null, brute.getX(), brute.getY(), brute.getZ(),
                        SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 2.0f, 0.55f);
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, brute.getX(), brute.getY() + 1.1, brute.getZ(), 10, 2.2, 0.2, 2.2, 0.0);
                for (ServerPlayer sp : level.getEntitiesOfClass(ServerPlayer.class, brute.getBoundingBox().inflate(4.5),
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                    if (sp.distanceToSqr(brute) <= 20.25) {
                        if (sp.isBlocking()) {
                            sp.getCooldowns().addCooldown(sp.getUseItem(), 100);
                            sp.stopUsingItem();
                            level.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.SHIELD_BREAK.value(), SoundSource.PLAYERS, 1.3f, 0.8f);
                        }
                        sp.hurtServer(level, level.damageSources().mobAttack(brute), 10.0F);
                        Vec3 push = sp.position().subtract(brute.position()).multiply(1.0, 0.0, 1.0);
                        push = push.lengthSqr() > 1.0E-4 ? push.normalize().scale(1.35) : new Vec3(1.0, 0.0, 0.0);
                        sp.setDeltaMovement(push.x, 0.42, push.z);
                        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                    }
                }
            }
            return;
        }

        long lastSpin = ULTIMO_GIRO_VERDUGO.getOrDefault(id, -300L);
        if (currentTick - lastSpin >= 180L) {
            Player cercano = level.getNearestPlayer(brute.getX(), brute.getY(), brute.getZ(), 4.5,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
            if (cercano != null) {
                VERDUGO_GIRO_WINDUP.put(id, 20);
                level.playSound(null, brute.getX(), brute.getY(), brute.getZ(),
                        SoundEvents.PIGLIN_BRUTE_ANGRY, SoundSource.HOSTILE, 1.8f, 0.55f);
            }
        }
    }

    public static void evaluarPhantomAlfa(Phantom phantom) {
        if (!CursosActivos.isPhantomAlfa()) return;
        if (phantom.entityTags().contains("phantom_alfa_evaluado") || phantom.entityTags().contains("phantom_raptor")) return;
        phantom.addTag("phantom_alfa_evaluado");
        if (CursosActivos.isPhantomsRaptores()) {
            float roll = ThreadLocalRandom.current().nextFloat();
            if (roll < 0.35f) {
                configurarPhantomRaptor(phantom);
                return;
            } else if (roll < 0.60f) {
                phantom.addTag("phantom_raptor_evaluado");
                return;
            }
        }
        configurarPhantomAlfa(phantom);
    }

    public static void configurarPhantomAlfa(Phantom phantom) {
        phantom.addTag("phantom_alfa_evaluado");
        phantom.addTag("phantom_raptor_evaluado");
        phantom.addTag("phantom_alfa");
        phantom.addTag("eclipse_inmune_sol");
        if (phantom.entityTags().contains("ruleta_stats_init")) return;
        phantom.addTag("ruleta_stats_init");

        AttributeInstance scaleAttr = phantom.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(2.5);
        }
        AttributeInstance hpAttr = phantom.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(60.0);
            phantom.setHealth(60.0f);
        }
    }

    public static void ejecutarOndaPhantomAlfa(Phantom phantom, ServerLevel level, long currentTick) {
        if (phantom.getDeltaMovement().y > -0.05) return;
        long lastWave = ULTIMA_ONDA_PHANTOM_ALFA.getOrDefault(phantom.getUUID(), -1000L);
        if (currentTick - lastWave < 100L) return;

        List<Player> targets = level.getEntitiesOfClass(
                Player.class,
                phantom.getBoundingBox().inflate(12.0),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
        );
        if (targets.isEmpty()) return;

        ULTIMA_ONDA_PHANTOM_ALFA.put(phantom.getUUID(), currentTick);
        level.sendParticles(ParticleTypes.SONIC_BOOM, phantom.getX(), phantom.getY(), phantom.getZ(), 1, 0, 0, 0, 0);
        level.playSound(null, phantom.getX(), phantom.getY(), phantom.getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.5f, 1.0f);

        for (Player target : targets) {
            target.hurtServer(level, level.damageSources().sonicBoom(phantom), 6.0f);
        }
    }

    public static void prepararEnderGhast(Ghast ghast, ServerLevel level) {
        if (!ghast.entityTags().contains("ender_ghast_aplicado")) {
            ghast.addTag("ender_ghast_aplicado");
            AttributeInstance followRange = ghast.getAttribute(Attributes.FOLLOW_RANGE);
            if (followRange != null && followRange.getBaseValue() < 100.0) {
                followRange.setBaseValue(100.0);
            }
        }
        if (ghast.getTarget() == null || !ghast.getTarget().isAlive()) {
            Player nearest = level.getNearestPlayer(
                    ghast.getX(), ghast.getY(), ghast.getZ(),
                    100.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (nearest != null) {
                ghast.setTarget(nearest);
            }
        }
        if (ghast.getTarget() instanceof Player target && target.isAlive()) {
            // Acercamiento agresivo hacia el jugador
            double dx = target.getX() - ghast.getX();
            double dy = (target.getY() + 6.0) - ghast.getY();
            double dz = target.getZ() - ghast.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist > 18.0) {
                Vec3 vel = ghast.getDeltaMovement();
                ghast.setDeltaMovement(
                        vel.x + (dx / dist) * 0.04,
                        vel.y + (dy / dist) * 0.04,
                        vel.z + (dz / dist) * 0.04
                );
            }
        }
    }

    public static boolean tieneConductorEquipado(ServerPlayer player) {
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!player.getItemBySlot(slot).isEmpty()) {
                return true;
            }
        }
        return esHerramientaConductora(player.getMainHandItem()) || esHerramientaConductora(player.getOffhandItem());
    }

    public static boolean esHerramientaConductora(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return path.startsWith("iron_") || path.startsWith("golden_") || path.startsWith("gold_")
                || path.startsWith("diamond_") || path.startsWith("netherite_")
                || path.contains("shears") || path.contains("trident") || path.contains("mace")
                || path.contains("shield");
    }

    public static void evaluarSlimePantano(Slime slime, ServerLevel level) {
        // Si es un hijo producto de división de un Slime Gigante, restaurar su escala normal
        if (slime.entityTags().contains("slime_gigante_pantano") && slime.getSize() < 4) {
            slime.removeTag("slime_gigante_pantano");
            AttributeInstance scaleAttr = slime.getAttribute(Attributes.SCALE);
            if (scaleAttr != null) {
                scaleAttr.setBaseValue(1.0);
            }
            return;
        }

        if (!CursosActivos.isAtaqueSlimes()) return;
        if (slime.entityTags().contains("slime_pantano_evaluado")) return;
        slime.addTag("slime_pantano_evaluado");

        var biome = level.getBiome(slime.blockPosition());
        if (!biome.is(Biomes.SWAMP) && !biome.is(Biomes.MANGROVE_SWAMP)) {
            return;
        }

        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
            configurarSlimeGigante(slime);
        }
    }

    public static void configurarSlimeGigante(Slime slime) {
        slime.addTag("slime_pantano_evaluado");
        slime.addTag("slime_gigante_pantano");
        slime.setSize(4, true);

        AttributeInstance scaleAttr = slime.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(4.5);
        }
        AttributeInstance healthAttr = slime.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(100.0);
            slime.setHealth(100.0f);
        }
        AttributeInstance dmgAttr = slime.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            // Slime grande (tamaño 4) hace 4.0 de daño -> x2.5 = 10.0 de daño
            dmgAttr.setBaseValue(10.0);
        }
    }

    public static void evaluarGigaEndermite(Endermite endermite, ServerLevel level) {
        if (!CursosActivos.isGigaEndermite()) return;
        if (endermite.entityTags().contains("giga_endermite_evaluado")) return;
        endermite.addTag("giga_endermite_evaluado");

        if (!level.dimension().equals(Level.END)) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
            configurarGigaEndermite(endermite);
        }
    }

    public static void evaluarSpawnNaturalGigaEndermiteEnEnd(Entity enderman, ServerLevel level) {
        if (!CursosActivos.isGigaEndermite()) return;
        if (enderman.entityTags().contains("giga_endermite_enderman_check")) return;
        enderman.addTag("giga_endermite_enderman_check");

        if (!level.dimension().equals(Level.END)) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
            EntityType<?> endermiteType = getEndermiteType();
            if (endermiteType != null) {
                Entity created = endermiteType.create(level, EntitySpawnReason.NATURAL);
                if (created instanceof Endermite endermite) {
                    endermite.setPos(enderman.getX(), enderman.getY(), enderman.getZ());
                    endermite.addTag("giga_endermite_evaluado");
                    configurarGigaEndermite(endermite);
                    level.addFreshEntity(endermite);
                }
            }
        }
    }

    public static void configurarGigaEndermite(Endermite endermite) {
        endermite.addTag("giga_endermite_evaluado");
        endermite.addTag("giga_endermite");

        AttributeInstance scaleAttr = endermite.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(6.0);
        }
        AttributeInstance healthAttr = endermite.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(250.0);
            endermite.setHealth(250.0f);
        }
        AttributeInstance dmgAttr = endermite.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 2.0);
        }
        AttributeInstance kbAttr = endermite.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(1.0);
        }
    }

    public static void ejecutarAtaqueGigaEndermite(Endermite endermite, ServerLevel level, long currentTick) {
        LivingEntity target = endermite.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = level.getNearestPlayer(
                    endermite.getX(), endermite.getY(), endermite.getZ(),
                    28.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (target != null) {
                endermite.setTarget(target);
            }
        }
        if (target == null) return;

        double dx = target.getX() - endermite.getX();
        double dy = target.getY() - endermite.getY();
        double dz = target.getZ() - endermite.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist < 2.5 || dist > 20.0) return;

        // Parpadeo corto tipo Enderman (cada ~6s) ÚNICAMENTE cuando el jugador realmente está huyendo
        if (dist >= 8.0 && dist <= 22.0) {
            long lastBlink = ULTIMO_PARPADEO_ENDERMITE.getOrDefault(endermite.getUUID(), -200L);
            if (currentTick - lastBlink >= 120L) {
                Vec3 known = target.getKnownMovement();
                Vec3 horizMove = new Vec3(known.x, 0.0, known.z);
                double horizSpeed = horizMove.length();
                double horizDist = Math.sqrt(dx * dx + dz * dz);
                if (horizSpeed >= 0.11 && horizDist > 0.5) {
                    Vec3 fleeDir = horizMove.scale(1.0 / horizSpeed);
                    Vec3 awayFromMite = new Vec3(dx / horizDist, 0.0, dz / horizDist);
                    // Solo parpadea si el vector de movimiento del jugador se aleja claramente del Giga-Endermite
                    if (fleeDir.dot(awayFromMite) >= 0.55) {
                        double bx = target.getX() + fleeDir.x * 3.8;
                        double bz = target.getZ() + fleeDir.z * 3.8;
                        double moveDistSq = (bx - endermite.getX()) * (bx - endermite.getX())
                                + (bz - endermite.getZ()) * (bz - endermite.getZ());
                        if (moveDistSq >= 20.25) {
                            BlockPos baseDest = new BlockPos((int) Math.floor(bx), (int) Math.floor(target.getY()), (int) Math.floor(bz));
                            BlockPos validDest = null;
                            for (int oy = 1; oy >= -2; oy--) {
                                BlockPos cand = baseDest.offset(0, oy, 0);
                                if (level.getBlockState(cand.below()).isSolid()
                                        && !level.getBlockState(cand).isSolid()
                                        && !level.getBlockState(cand.above()).isSolid()) {
                                    validDest = cand;
                                    break;
                                }
                            }
                            if (validDest != null) {
                                ULTIMO_PARPADEO_ENDERMITE.put(endermite.getUUID(), currentTick);
                                level.sendParticles(ParticleTypes.PORTAL, endermite.getX(), endermite.getY() + 0.8, endermite.getZ(), 28, 0.6, 0.6, 0.6, 0.2);
                                endermite.teleportTo(bx, validDest.getY(), bz);
                                level.sendParticles(ParticleTypes.REVERSE_PORTAL, bx, validDest.getY() + 0.8, bz, 32, 0.6, 0.6, 0.6, 0.15);
                                level.playSound(null, bx, validDest.getY(), bz, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.4f, 0.65f);
                                return;
                            }
                        }
                    }
                }
            }
        }

        long phase = currentTick % 80;
        if (phase == 40) {
            // Fase de anuncio del ataque: partículas de energía del vacío y sonido de carga
            level.sendParticles(
                    ParticleTypes.REVERSE_PORTAL,
                    endermite.getX(), endermite.getY() + 1.0, endermite.getZ(),
                    35, 0.8, 0.8, 0.8, 0.15
            );
            level.playSound(
                    null, endermite.getX(), endermite.getY(), endermite.getZ(),
                    SoundEvents.ENDERMAN_SCREAM, SoundSource.HOSTILE, 1.4f, 0.55f
            );
        } else if (phase == 0) {
            // Fase de embestida / salto anunciado hacia el jugador
            double vx = (dx / dist) * 1.35;
            double vy = Math.max(0.42, Math.min(0.75, (dy / dist) * 0.6 + 0.45));
            double vz = (dz / dist) * 1.35;
            endermite.setDeltaMovement(vx, vy, vz);
            level.sendParticles(
                    ParticleTypes.PORTAL,
                    endermite.getX(), endermite.getY() + 0.8, endermite.getZ(),
                    40, 0.6, 0.6, 0.6, 0.25
            );
            level.playSound(
                    null, endermite.getX(), endermite.getY(), endermite.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.5f, 0.7f
            );
        }
    }

    private static boolean esBloqueMineral(BlockState state) {
        return state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE)
                || state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)
                || state.is(Blocks.COPPER_ORE) || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE) || state.is(Blocks.NETHER_GOLD_ORE)
                || state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)
                || state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE)
                || state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE)
                || state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)
                || state.is(Blocks.NETHER_QUARTZ_ORE)
                || state.is(Blocks.ANCIENT_DEBRIS);
    }

    public static void evaluarMegaHoglin(Hoglin hoglin, ServerLevel level) {
        if (!CursosActivos.isMegaHoglin()) return;
        if (hoglin.entityTags().contains("mega_hoglin_evaluado")) return;
        hoglin.addTag("mega_hoglin_evaluado");

        if (!level.dimension().equals(Level.NETHER)) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.05f) {
            configurarMegaHoglin(hoglin);
        }
    }

    public static void configurarMegaHoglin(Hoglin hoglin) {
        hoglin.addTag("mega_hoglin_evaluado");
        hoglin.addTag("mega_hoglin");
        if (hoglin.isBaby()) {
            hoglin.setAge(0);
        }

        AttributeInstance scaleAttr = hoglin.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(4.5);
        }
        AttributeInstance healthAttr = hoglin.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(300.0);
            hoglin.setHealth(300.0f);
        }
        AttributeInstance dmgAttr = hoglin.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 2.0);
        }
        hoglin.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, MobEffectInstance.INFINITE_DURATION, 0));
    }

    public static void romperBloquesMegaHoglin(Hoglin hoglin, ServerLevel lvl) {
        AABB box = hoglin.getBoundingBox().inflate(0.25, 0.0, 0.25);
        int minX = (int) Math.floor(box.minX);
        int maxX = (int) Math.floor(box.maxX);
        int minY = (int) Math.floor(hoglin.getY() + 0.1);
        int maxY = (int) Math.floor(box.maxY);
        int minZ = (int) Math.floor(box.minZ);
        int maxZ = (int) Math.floor(box.maxZ);

        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    mPos.set(x, y, z);
                    BlockState state = lvl.getBlockState(mPos);
                    if (!state.isAir() && !state.is(Blocks.BEDROCK) && !state.is(Blocks.NETHER_PORTAL)
                            && state.getDestroySpeed(lvl, mPos) >= 0.0f) {
                        lvl.destroyBlock(mPos, true, hoglin);
                    }
                }
            }
        }
    }

    public static void reiniciarInsolacion(UUID uuid) {
        TICKS_INSOLACION_DESIERTO.remove(uuid);
    }

    public static void ejecutarFallaDimensional(ServerPlayer player, ServerLevel level) {
        level.sendParticles(ParticleTypes.LAVA, player.getX(), player.getY() + 1.0, player.getZ(), 40, 1.0, 1.0, 1.0, 0.2);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PORTAL_TRAVEL, SoundSource.BLOCKS, 1.5f, 0.5f);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BLAZE_BURN, SoundSource.HOSTILE, 1.5f, 0.8f);

        EntityType<?> blazeType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "blaze")).orElse(null);
        if (blazeType != null) {
            for (int i = 0; i < 2; i++) {
                double ox = (ThreadLocalRandom.current().nextBoolean() ? 1 : -1) * (1.5 + ThreadLocalRandom.current().nextDouble() * 1.5);
                double oz = (ThreadLocalRandom.current().nextBoolean() ? 1 : -1) * (1.5 + ThreadLocalRandom.current().nextDouble() * 1.5);
                Entity b = blazeType.create(level, EntitySpawnReason.EVENT);
                if (b instanceof Blaze blaze) {
                    blaze.snapTo(player.getX() + ox, player.getY(), player.getZ() + oz, ThreadLocalRandom.current().nextFloat() * 360.0f, 0.0f);
                    blaze.setTarget(player);
                    level.addFreshEntity(blaze);
                }
            }
        }
        player.sendSystemMessage(Component.literal("§4🔥 ¡FALLA DIMENSIONAL! §c¡El portal ha sufrido una sobrecarga y ha atraído Blazes hostiles!"), true);
    }

    public static void evaluarSpawnCreeperCosmico(Entity refEntity, ServerLevel level) {
        if (!CursosActivos.isCreeperCosmico()) return;
        if (refEntity.entityTags().contains("creeper_cosmico_check")) return;
        refEntity.addTag("creeper_cosmico_check");

        if (!level.dimension().equals(Level.END)) return;

        var nearbyCosmicos = level.getEntitiesOfClass(
                Creeper.class,
                refEntity.getBoundingBox().inflate(48.0),
                c -> c.isAlive() && c.entityTags().contains("creeper_cosmico")
        );
        if (nearbyCosmicos.size() >= 2) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.15f) {
            EntityType<?> creeperType = getCreeperType();
            if (creeperType != null) {
                Entity created = creeperType.create(level, EntitySpawnReason.NATURAL);
                if (created instanceof Creeper creeper) {
                    creeper.snapTo(refEntity.getX(), refEntity.getY(), refEntity.getZ(), refEntity.getYRot(), 0.0f);
                    configurarCreeperCosmico(creeper);
                    level.addFreshEntity(creeper);
                }
            }
        }
    }

    public static void configurarCreeperCosmico(Creeper creeper) {
        creeper.addTag("creeper_cosmico");
        creeper.addTag("creeper_antimateria_evaluado");
        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            // Escala 1.14 detectada por CreeperRendererMixin para modelo y textura de nebulosa cósmica
            scaleAttr.setBaseValue(1.14);
        }
        AttributeInstance speedAttr = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            // Velocidad lentísima directa por atributo (sin MobEffects.SLOWNESS para no soltar nube infinita al morir)
            speedAttr.setBaseValue(0.02);
        }
        creeper.removeEffect(MobEffects.SLOWNESS);
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_COSMICO);
            accessor.ruleta$setPowered(true);
            // En Creeper#explodeCreeper, cuando isPowered() es true, el radio se multiplica por 2.0f -> 15 * 2 = 30 bloques
            accessor.ruleta$setExplosionRadius(15);
        }
    }

    public static void configurarCreeperEscondido(Creeper creeper) {
        creeper.addTag("creeper_escondido");
        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(0.35);
        }
        AttributeInstance speedAttr = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.38);
        }
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setExplosionRadius(2);
        }
    }

    public static boolean tieneInventarioLleno(Player player) {
        return player.getInventory().getFreeSlot() == -1;
    }

    public static void colocarTelaranaTemporal(ServerLevel level, BlockPos pos) {
        BlockState current = level.getBlockState(pos);
        if (!current.isAir() && !current.canBeReplaced()) {
            pos = pos.above();
            current = level.getBlockState(pos);
            if (!current.isAir() && !current.canBeReplaced()) {
                return;
            }
        }
        final BlockPos targetPos = pos.immutable();
        level.setBlock(targetPos, Blocks.COBWEB.defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.0f, 1.4f);
        MinecraftServer srv = level.getServer();
        if (srv != null) {
            programarReversionBloque(srv.getTickCount() + 50, () -> {
                if (level.isLoaded(targetPos) && level.getBlockState(targetPos).is(Blocks.COBWEB)) {
                    level.removeBlock(targetPos, false);
                    level.sendParticles(ParticleTypes.POOF,
                            targetPos.getX() + 0.5, targetPos.getY() + 0.5, targetPos.getZ() + 0.5,
                            8, 0.25, 0.25, 0.25, 0.02);
                }
            });
        }
    }

    public static void dividirMulticreeper(ServerLevel level, Creeper original, Player attacker) {
        EntityType<?> creeperType = getCreeperType();
        if (creeperType == null) return;

        level.sendParticles(ParticleTypes.SNEEZE,
                original.getX(), original.getY() + 0.8, original.getZ(),
                25, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, original.getX(), original.getY(), original.getZ(),
                SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.4f, 1.3f);

        for (int i = 0; i < 2; i++) {
            Entity created = creeperType.create(level, EntitySpawnReason.EVENT);
            if (created instanceof Creeper mini) {
                double angle = (i == 0 ? 0.0 : Math.PI) + ThreadLocalRandom.current().nextDouble() * 0.6;
                double ox = Math.cos(angle) * 0.65;
                double oz = Math.sin(angle) * 0.65;
                mini.snapTo(original.getX() + ox, original.getY(), original.getZ() + oz,
                        original.getYRot(), 0.0f);
                configurarMiniCreeper(mini);
                mini.setTarget(attacker);
                mini.ignite();
                mini.setDeltaMovement(ox * 0.35, 0.28, oz * 0.35);
                level.addFreshEntity(mini);
            }
        }
    }

    public static void configurarMiniCreeper(Creeper creeper) {
        creeper.addTag("mini_multicreeper");
        creeper.addTag("creeper_antimateria_evaluado");

        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(0.55);
        }
        AttributeInstance speedAttr = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.34);
        }
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setMaxSwell(20); // 1 segundo de mecha ultracorta
            accessor.ruleta$setExplosionRadius(2);
        }
    }

    public static void ejecutarFragmentacionHelada(Stray stray, ServerLevel level) {
        BlockPos center = stray.blockPosition();
        level.sendParticles(ParticleTypes.SNOWFLAKE,
                stray.getX(), stray.getY() + 1.0, stray.getZ(),
                80, 2.2, 0.8, 2.2, 0.15);
        level.playSound(null, stray.getX(), stray.getY(), stray.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.8f, 0.6f);
        level.playSound(null, stray.getX(), stray.getY(), stray.getZ(),
                SoundEvents.PLAYER_HURT_FREEZE, SoundSource.HOSTILE, 1.5f, 0.8f);

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                if (dx * dx + dz * dz > 16) continue;
                for (int dy = 2; dy >= -2; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.isLoaded(pos)) continue;
                    BlockState state = level.getBlockState(pos);
                    BlockState above = level.getBlockState(pos.above());
                    if (!state.isAir() && !esBloqueContenedorOEspecial(level, pos, state)
                            && state.isFaceSturdy(level, pos, Direction.UP)
                            && (above.isAir() || above.canBeReplaced())) {
                        level.setBlock(pos, Blocks.PACKED_ICE.defaultBlockState(), Block.UPDATE_CLIENTS);
                        break;
                    }
                }
            }
        }

        List<LivingEntity> nearby = level.getEntitiesOfClass(
                LivingEntity.class,
                stray.getBoundingBox().inflate(4.5),
                e -> e != stray && e.isAlive() && !e.isSpectator()
                        && !(e instanceof Stray)
                        && !(e instanceof Player p && p.isCreative())
                        && e.distanceToSqr(stray) <= 20.25
        );
        for (LivingEntity target : nearby) {
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), target.getTicksRequiredToFreeze() + 160));
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2));
            target.hurtServer(level, level.damageSources().freeze(), 4.0f);
        }
    }

    public static void evaluarCreeperAntimateria(Creeper creeper) {
        if (!CursosActivos.isCreeperAntimateria()) return;
        if (creeper.entityTags().contains("creeper_antimateria_evaluado")) return;
        creeper.addTag("creeper_antimateria_evaluado");

        if (creeper.entityTags().contains("creeper_cosmico")
                || creeper.entityTags().contains("creeper_escondido")
                || creeper.entityTags().contains("mini_multicreeper")
                || creeper.entityTags().contains("creeper_fantasma")
                || creeper.entityTags().contains("creeper_termonuclear")) {
            return;
        }

        // Probabilidad rara (8%) en cualquier bioma
        if (ThreadLocalRandom.current().nextFloat() < 0.08f) {
            configurarCreeperAntimateria(creeper);
        }
    }

    public static void configurarCreeperAntimateria(Creeper creeper) {
        creeper.addTag("creeper_antimateria_evaluado");
        creeper.addTag("creeper_antimateria");
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_ANTIMATERIA);
        }
        if (creeper.entityTags().contains("ruleta_stats_init")) return;
        creeper.addTag("ruleta_stats_init");
        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.08);
        }
        AttributeInstance healthAttr = creeper.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(40.0);
            creeper.setHealth(40.0f);
        }
    }

    public static void iniciarVorticeAntimateria(ServerLevel level, double x, double y, double z) {
        MinecraftServer srv = level.getServer();
        if (srv == null) return;
        long tickFin = srv.getTickCount() + 50; // 2.5 segundos (50 ticks) de succión violenta
        VORTICES_ANTIMATERIA.add(new VorticeAntimateria(level, x, y, z, tickFin));
        level.playSound(null, x, y, z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 2.0f, 0.5f);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 1.0, z, 80, 1.5, 1.5, 1.5, 0.4);
    }

    public static void aplicarBuffsLunaDeSangre(Monster monster) {
        if (monster.entityTags().contains("bloodmoon_buff_evaluado")) return;
        monster.addTag("bloodmoon_buff_evaluado");

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        float roll = rng.nextFloat();
        int cantidadEfectos = (roll < 0.05f) ? 3 : (roll < 0.20f) ? 2 : 1;

        List<MobEffectInstance> pool = new ArrayList<>(5);
        pool.add(new MobEffectInstance(MobEffects.STRENGTH, MobEffectInstance.INFINITE_DURATION, 9));
        pool.add(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 4));
        pool.add(new MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0));
        pool.add(new MobEffectInstance(MobEffects.RESISTANCE, MobEffectInstance.INFINITE_DURATION, 2));
        pool.add(new MobEffectInstance(MobEffects.REGENERATION, MobEffectInstance.INFINITE_DURATION, 2));

        for (int i = 0; i < cantidadEfectos && !pool.isEmpty(); i++) {
            int idx = rng.nextInt(pool.size());
            monster.addEffect(pool.remove(idx));
        }
    }

    public static boolean esEntidadCordura(Entity entity) {
        return entity != null && (entity.entityTags().contains("alucinacion_cordura")
                || entity.entityTags().contains("pesadilla_materializada"));
    }

    public static void evaluarSpawnApocalipsisTotal(Zombie zombie, ServerLevel level) {
        if (!CursosActivos.isApocalipsisMinecraftTotal() || esEntidadCordura(zombie)) return;
        if (zombie.entityTags().contains("apoc6_spawn_evaluado")) return;
        zombie.addTag("apoc6_spawn_evaluado");

        if (ThreadLocalRandom.current().nextFloat() < 0.15f && !zombie.isPassenger()) {
            var entity = zombie.getType().create(level, EntitySpawnReason.NATURAL);
            if (entity instanceof Zombie rider) {
                rider.setPos(zombie.getX(), zombie.getY(), zombie.getZ());
                rider.addTag("apoc6_spawn_evaluado");
                rider.startRiding(zombie, true, true);
                level.addFreshEntity(rider);
                level.getChunkSource().sendToTrackingPlayers(zombie, new ClientboundSetPassengersPacket(zombie));
            }
        }
    }

    public static void evaluarZombieApocalipsis(Zombie zombie) {
        if (!CursosActivos.isApocalipsisZombie() || esEntidadCordura(zombie)) return;
        if (zombie.entityTags().contains("apoc_evaluado")) return;
        zombie.addTag("apoc_evaluado");
        if (ThreadLocalRandom.current().nextFloat() < 0.50f) {
            configurarApocalipsisZombie(zombie);
        }
    }

    public static void configurarApocalipsisZombie(Zombie zombie) {
        zombie.addTag("apoc_evaluado");
        zombie.addTag("apoc_mutante");
        if (zombie instanceof WallClimberAccessor climber) {
            climber.ruleta$setWallClimberNavigation();
        }
    }

    public static void equiparEspadaFiloMortal(Zombie zombie, ServerLevel level) {
        if (zombie.entityTags().contains("filo_mortal_equipado")) return;
        zombie.addTag("filo_mortal_equipado");

        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.SHARPNESS).ifPresent(sharpnessHolder -> {
                sword.enchant(sharpnessHolder, 3);
            });
        });
        zombie.setItemSlot(EquipmentSlot.MAINHAND, sword);
        zombie.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
    }

    public static void prepararIntrusoCalaverico(WitherSkeleton ws, ServerLevel level) {
        if (ws.entityTags().contains("intruso_calaverico_equipado")) return;
        configurarIntrusoCalaverico(ws, level);
    }

    public static void configurarIntrusoCalaverico(WitherSkeleton ws, ServerLevel level) {
        ws.addTag("intruso_calaverico_equipado");

        ItemStack helmet = new ItemStack(Items.DIAMOND_HELMET);
        ItemStack chest  = new ItemStack(Items.DIAMOND_CHESTPLATE);
        ItemStack legs   = new ItemStack(Items.DIAMOND_LEGGINGS);
        ItemStack boots  = new ItemStack(Items.DIAMOND_BOOTS);
        ItemStack sword  = new ItemStack(Items.DIAMOND_SWORD);

        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.PROTECTION).ifPresent(protHolder -> {
                helmet.enchant(protHolder, 4);
                chest.enchant(protHolder, 4);
                legs.enchant(protHolder, 4);
                boots.enchant(protHolder, 4);
            });
            reg.get(Enchantments.SHARPNESS).ifPresent(sharpHolder -> {
                sword.enchant(sharpHolder, 5);
            });
        });

        ws.setItemSlot(EquipmentSlot.HEAD, helmet);
        ws.setItemSlot(EquipmentSlot.CHEST, chest);
        ws.setItemSlot(EquipmentSlot.LEGS, legs);
        ws.setItemSlot(EquipmentSlot.FEET, boots);
        ws.setItemSlot(EquipmentSlot.MAINHAND, sword);

        ws.setDropChance(EquipmentSlot.HEAD, 0.02f);
        ws.setDropChance(EquipmentSlot.CHEST, 0.02f);
        ws.setDropChance(EquipmentSlot.LEGS, 0.02f);
        ws.setDropChance(EquipmentSlot.FEET, 0.02f);
        ws.setDropChance(EquipmentSlot.MAINHAND, 0.02f);

        ws.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 0));
        ws.addEffect(new MobEffectInstance(MobEffects.STRENGTH, MobEffectInstance.INFINITE_DURATION, 1));
    }

    public static void aplicarSpiderman(Spider spider) {
        if (spider.entityTags().contains("spiderman_aplicado")) return;
        spider.addTag("spiderman_aplicado");

        spider.addEffect(new MobEffectInstance(MobEffects.STRENGTH, MobEffectInstance.INFINITE_DURATION, 1));
        spider.addEffect(new MobEffectInstance(MobEffects.SPEED, MobEffectInstance.INFINITE_DURATION, 1));
        spider.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, MobEffectInstance.INFINITE_DURATION, 0));
        spider.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, MobEffectInstance.INFINITE_DURATION, 1));
        spider.addEffect(new MobEffectInstance(MobEffects.REGENERATION, MobEffectInstance.INFINITE_DURATION, 1));
    }

    private static boolean intentarSpawnearWitherSkeletonNoche(ServerLevel serverLevel, BlockPos centerPos, EntityType<?> wsType) {
        for (int attempt = 0; attempt < 25; attempt++) {
            int dx = ThreadLocalRandom.current().nextInt(-40, 41);
            int dz = ThreadLocalRandom.current().nextInt(-40, 41);
            int distSq = dx * dx + dz * dz;
            if (distSq < 18 * 18 || distSq > 40 * 40) continue;

            int candidateX = centerPos.getX() + dx;
            int candidateZ = centerPos.getZ() + dz;
            BlockPos checkCol = new BlockPos(candidateX, centerPos.getY(), candidateZ);
            if (!serverLevel.isLoaded(checkCol)) continue;

            BlockPos spawnPos = serverLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, checkCol);
            BlockPos floorPos = spawnPos.below();
            if (!serverLevel.isLoaded(floorPos) || !serverLevel.isLoaded(spawnPos)) continue;

            if (serverLevel.getBrightness(LightLayer.BLOCK, spawnPos) > 0) continue;

            BlockState floorState = serverLevel.getBlockState(floorPos);
            if (!floorState.isFaceSturdy(serverLevel, floorPos, Direction.UP) || !floorState.getFluidState().isEmpty()) continue;

            BlockState spawnState = serverLevel.getBlockState(spawnPos);
            if (!spawnState.getCollisionShape(serverLevel, spawnPos).isEmpty() || !spawnState.getFluidState().isEmpty()) continue;

            double x = spawnPos.getX() + 0.5;
            double y = spawnPos.getY();
            double z = spawnPos.getZ() + 0.5;
            AABB box = new AABB(x - 0.35, y, z - 0.35, x + 0.35, y + 2.4, z + 0.35);

            if (serverLevel.noCollision(box)) {
                var entity = wsType.create(serverLevel, EntitySpawnReason.NATURAL);
                if (entity instanceof WitherSkeleton ws) {
                    ws.setPos(x, y, z);
                    prepararIntrusoCalaverico(ws, serverLevel);
                    serverLevel.addFreshEntity(ws);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean intentarSpawnearWarden(ServerLevel serverLevel, BlockPos centerPos, EntityType<?> wardenType, int maxIntentos, int minDist, int maxDist) {
        for (int attempt = 0; attempt < maxIntentos; attempt++) {
            int dx = ThreadLocalRandom.current().nextInt(-maxDist, maxDist + 1);
            int dz = ThreadLocalRandom.current().nextInt(-maxDist, maxDist + 1);
            if (dx * dx + dz * dz < minDist * minDist) continue;

            int candidateX = centerPos.getX() + dx;
            int candidateZ = centerPos.getZ() + dz;

            for (int dy = -12; dy <= 12; dy++) {
                BlockPos floorPos = new BlockPos(candidateX, centerPos.getY() + dy, candidateZ);
                if (!serverLevel.isLoaded(floorPos)) continue;

                BlockState floorState = serverLevel.getBlockState(floorPos);

                if (!floorState.isFaceSturdy(serverLevel, floorPos, Direction.UP) || !floorState.getFluidState().isEmpty()) continue;

                BlockPos spawnPos = floorPos.above();
                if (!serverLevel.isLoaded(spawnPos)) continue;

                if (!serverLevel.getBiome(spawnPos).is(Biomes.DEEP_DARK)) continue;

                BlockState spawnState = serverLevel.getBlockState(spawnPos);
                if (!spawnState.getCollisionShape(serverLevel, spawnPos).isEmpty() || !spawnState.getFluidState().isEmpty()) continue;

                double x = spawnPos.getX() + 0.5;
                double y = spawnPos.getY();
                double z = spawnPos.getZ() + 0.5;
                AABB box = new AABB(x - 0.45, y, z - 0.45, x + 0.45, y + 2.9, z + 0.45);

                if (serverLevel.noCollision(box)) {
                    var warden = wardenType.create(serverLevel, EntitySpawnReason.NATURAL);
                    if (warden instanceof LivingEntity living) {
                        living.setPos(x, y, z);
                        living.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 600L);
                        serverLevel.addFreshEntity(living);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static int ejecutarActivacionDirecta(CommandSourceStack source, String id) {
        var srv = source.getServer();
        var players = srv.getPlayerList().getPlayers();

        return CatalogoCastigos.activarYEliminarPorId(id).map(entrada -> {
            if (players.isEmpty()) {
                entrada.castigo().ejecutar(srv.overworld(), null);
                RuletaPersistencia.guardar(srv);
                sincronizarLunaSangreClientes(srv);
                source.sendSuccess(() -> Component.literal(
                        "§a[PermaRuleta] Maldición '§e" + entrada.nombre() + "§a' activada y retirada del catálogo de la ruleta."), true);
            } else {
                iniciarAnimacionYActivarEntrada(srv, entrada);
                source.sendSuccess(() -> Component.literal(
                        "§a[PermaRuleta] Girando ruleta (" + entrada.nivel().getNombreVisible() + ") para activar '§e" + entrada.nombre() + "§a'..."), true);
            }
            return 1;
        }).orElseGet(() -> {
            source.sendFailure(Component.literal(
                    "§c[PermaRuleta] La maldición '" + id + "' ya está activa o ya fue consumida de la ruleta."));
            return 0;
        });
    }

    private static int ejecutarGiroAleatorio(CommandSourceStack source) {
        var srv = source.getServer();
        var players = srv.getPlayerList().getPlayers();

        if (players.isEmpty()) {
            source.sendFailure(Component.literal("No hay jugadores conectados."));
            return 0;
        }

        NivelRuleta nivel = elegirNivel();
        if (nivel == null) {
            source.sendFailure(Component.literal("§c[PermaRuleta] Ya no quedan maldiciones disponibles en la ruleta."));
            return 0;
        }
        ejecutarGiroParaNivel(source, nivel);
        return 1;
    }

    private static int ejecutarGiroNivel(CommandSourceStack source, NivelRuleta nivel) {
        var srv = source.getServer();
        var players = srv.getPlayerList().getPlayers();

        if (players.isEmpty()) {
            source.sendFailure(Component.literal("No hay jugadores conectados."));
            return 0;
        }

        ejecutarGiroParaNivel(source, nivel);
        return 1;
    }

    private static final List<RunnableTask> TAREAS_PROGRAMADAS = new ArrayList<>();
    record RunnableTask(long tickEjecucion, Runnable accion, boolean reversionBloque) {}

    public static void programarTarea(long tickEjecucion, Runnable accion) {
        TAREAS_PROGRAMADAS.add(new RunnableTask(tickEjecucion, accion, false));
    }

    public static void programarReversionBloque(long tickEjecucion, Runnable accion) {
        TAREAS_PROGRAMADAS.add(new RunnableTask(tickEjecucion, accion, true));
    }

    private static void limpiarTareasProgramadas() {
        List<RunnableTask> pendientes = new ArrayList<>(TAREAS_PROGRAMADAS);
        TAREAS_PROGRAMADAS.clear();
        for (RunnableTask task : pendientes) {
            if (task.reversionBloque()) {
                task.accion().run();
            }
        }
    }

    private static void limpiarEstadosTemporalesRespawn(ServerPlayer player) {
        UUID uuid = player.getUUID();
        TICKS_EXPOSICION_NIEVE.remove(uuid);
        TICKS_INSOLACION_DESIERTO.remove(uuid);
        ULTIMA_EXPLOSION_MINERIA.remove(uuid);
        TICKS_OSCURIDAD_PARANOIA.remove(uuid);
        ULTIMA_PARANOIA_NOTIFICACION.remove(uuid);
        TICKS_AVISO_RAYO.remove(uuid);
        BLOQUEO_ESCUDO_BLEAZE.remove(uuid);
        ULTIMO_AVISO_ESCUDO_BLEAZE.remove(uuid);
        BLOQUEO_ELYTRA_CIELO_HOSTIL.remove(uuid);
        HISTORIAL_COHETES_CIELO_HOSTIL.remove(uuid);
        JUGADORES_SUELO_PREVIO.remove(uuid);
        DESESTABILIZACION_HOGLIN_EXPIRY.remove(uuid);
        RAPTOS_PHANTOM.remove(uuid);
        ARRASTRES_PYKETE.remove(uuid);
        BLOQUEO_SPRINT_SOMNIFERO.remove(uuid);
        ULTIMA_BAJADA_CORDURA.remove(uuid);
        ULTIMO_SONIDO_CORDURA.remove(uuid);
        ULTIMA_ALUCINACION_CORDURA.remove(uuid);
        ULTIMO_GRITO_PRIMAL_JUGADOR.remove(uuid);
        SOMBRA_TARGET_SYNC_JUGADOR.remove(uuid);
        SOMBRA_SILENCIO_SYNC_JUGADOR.remove(uuid);
        ULTIMO_PULSO_SOMBRA_JUGADOR.remove(uuid);
        ultimoAnguloCamaraRana.remove(uuid);
        if (CursosActivos.isCordura()) {
            CORDURA_JUGADOR.put(uuid, 100);
        } else {
            CORDURA_JUGADOR.remove(uuid);
        }
        sincronizarEstadoPeligrosJugador(player);
    }

    public static float calcularAnguloRuleta(NivelRuleta nivel) {
        float midAngle;
        float maxJitter = 22.0f;
        switch (nivel) {
            case NIVEL_1 -> midAngle = 30.0f;  // [0°, 60°] - Verde
            case NIVEL_2 -> midAngle = 90.0f;  // [60°, 120°] - Amarillo
            case NIVEL_3 -> midAngle = 150.0f; // [120°, 180°] - Naranja
            case NIVEL_4 -> midAngle = 210.0f; // [180°, 240°] - Salmón / Coral
            case NIVEL_5 -> midAngle = 270.0f; // [240°, 300°] - Magenta / Púrpura
            case NIVEL_6 -> midAngle = 330.0f; // [300°, 360°] - Rojo Carmesí
            default      -> midAngle = 30.0f;
        }
        float jitter = (ThreadLocalRandom.current().nextFloat() - 0.5f) * 2.0f * maxJitter;
        float targetOnWheel = (midAngle + jitter) % 360.0f;
        if (targetOnWheel < 0) targetOnWheel += 360.0f;

        float stopAngle = (360.0f - targetOnWheel) % 360.0f;
        if (stopAngle < 0) stopAngle += 360.0f;

        int fullSpins = 6 + ThreadLocalRandom.current().nextInt(2);
        return fullSpins * 360.0f + stopAngle;
    }

    private static void ejecutarGiroParaNivel(CommandSourceStack source, NivelRuleta nivel) {
        var srv = source.getServer();

        var optEntrada = CatalogoCastigos.elegirYEliminar(nivel);
        if (optEntrada.isEmpty()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No quedan castigos disponibles en " + nivel.getNombreVisible()));
            return;
        }

        iniciarAnimacionYActivarEntrada(srv, optEntrada.get());
    }

    private static void iniciarAnimacionYActivarEntrada(MinecraftServer srv, CatalogoCastigos.EntradaCastigo entrada) {
        var players = srv.getPlayerList().getPlayers();
        NivelRuleta nivel = entrada.nivel();
        float targetAngle = calcularAnguloRuleta(nivel);
        int duracionTicks = 100; // 5 segundos de animación

        RuletaAnimacionPayload payload = new RuletaAnimacionPayload(
                nivel.getNombreVisible(),
                entrada.nombre(),
                entrada.explicacion(),
                targetAngle,
                duracionTicks
        );

        for (ServerPlayer p : players) {
            ServerPlayNetworking.send(p, payload);
        }

        long tickFinal = srv.getTickCount() + duracionTicks;
        programarTarea(tickFinal, () -> {
            var currentPlayers = srv.getPlayerList().getPlayers();
            if (!currentPlayers.isEmpty()) {
                for (ServerPlayer p : currentPlayers) {
                    entrada.castigo().ejecutar((ServerLevel) p.level(), p);
                }
            } else {
                entrada.castigo().ejecutar(srv.overworld(), null);
            }
            RuletaPersistencia.guardar(srv);
            sincronizarLunaSangreClientes(srv);
        });
    }

    private static boolean tieneArmorCompleta(ServerPlayer player) {
        return !player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty()
            && !player.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> construirComandoRuletaSummon() {
        var ruletaSummon = Commands.literal("summon");
        for (String mob : MOBS_CUSTOM) {
            ruletaSummon.then(Commands.literal(mob)
                    .executes(ctx -> spawnMobCustom(ctx.getSource(), mob, ctx.getSource().getPosition()))
                    .then(Commands.argument("pos", Vec3Argument.vec3())
                            .executes(ctx -> spawnMobCustom(ctx.getSource(), mob, Vec3Argument.getVec3(ctx, "pos")))));
        }
        return ruletaSummon;
    }

    public static int spawnMobCustom(CommandSourceStack source, String tipo, Vec3 pos) {
        ServerLevel level = source.getLevel();
        Entity entity = null;
        String mobNombre = tipo;

        switch (tipo.toLowerCase()) {
            case "mimic" -> {
                MimicEntity mimic = MIMIC.create(level, EntitySpawnReason.COMMAND);
                if (mimic != null) {
                    mimic.setSavedLootTable(mimic.resolverTablaLootCofrePorUbicacion(level, BlockPos.containing(pos)), ThreadLocalRandom.current().nextLong());
                    entity = mimic;
                    mobNombre = "§6§l📦 Mimic";
                }
            }
            case "hombre_roca" -> {
                HombreRocaEntity hr = HOMBRE_ROCA.create(level, EntitySpawnReason.COMMAND);
                if (hr != null) {
                    hr.setPos(pos.x, pos.y, pos.z);
                    entity = hr;
                    mobNombre = "§9§l🪨 Hombre Roca";
                }
            }
            case "frogzilla" -> {
                FrogzillaEntity fz = FROGZILLA.create(level, EntitySpawnReason.COMMAND);
                if (fz != null) {
                    fz.setPos(pos.x, pos.y, pos.z);
                    entity = fz;
                    mobNombre = "§2§l👑 Frogzilla";
                }
            }
            case "coloso_ruina" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "iron_golem")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof IronGolem golem) {
                    configurarColosoRuina(golem);
                    entity = golem;
                    mobNombre = "§4§l☄ El Coloso de Ruina";
                }
            }
            case "creeper_termonuclear" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperTermonuclear(creeper);
                    entity = creeper;
                    mobNombre = "§4§l☢ Creeper Termonuclear";
                }
            }
            case "creeper_atomico" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperAtomico(creeper);
                    entity = creeper;
                    mobNombre = "§a§l☢ Creeper Atómico";
                }
            }
            case "ghast_demoniaco" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "ghast")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Ghast ghast) {
                    configurarGhastDemoniaco(ghast);
                    entity = ghast;
                    mobNombre = "§4§l🔥 Ghast Demoníaco";
                }
            }
            case "creeper_antimateria" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperAntimateria(creeper);
                    entity = creeper;
                    mobNombre = "§8§l✦ Creeper de Antimateria ✦";
                }
            }
            case "creeper_cosmico" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperCosmico(creeper);
                    entity = creeper;
                    mobNombre = "§5§l☄ Creeper Cósmico ☄";
                }
            }
            case "creeper_fantasma" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperFantasma(creeper);
                    entity = creeper;
                    mobNombre = "§b§l👻 Creeper Fantasma";
                }
            }
            case "creeper_avispon" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperAvispon(creeper);
                    entity = creeper;
                    mobNombre = "§e§l🐝 Creeper Avispón";
                }
            }
            case "creeper_escondido" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarCreeperEscondido(creeper);
                    entity = creeper;
                    mobNombre = "§2§l🔍 Creeper Mimetizado";
                }
            }
            case "mini_creeper" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Creeper creeper) {
                    configurarMiniCreeper(creeper);
                    entity = creeper;
                    mobNombre = "§a§l💥 Mini Creeper Fragmentado";
                }
            }
            case "el_verdugo" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "piglin_brute")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof PiglinBrute brute) {
                    configurarElVerdugo(brute, level);
                    entity = brute;
                    mobNombre = "§4§l☠ El Verdugo ☠";
                }
            }
            case "mega_hoglin" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "hoglin")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Hoglin hoglin) {
                    configurarMegaHoglin(hoglin);
                    entity = hoglin;
                    mobNombre = "§c§l🐗 Mega Hoglin Devastador";
                }
            }
            case "berserker" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "vindicator")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Vindicator vindicator) {
                    configurarBerserker(vindicator, level);
                    entity = vindicator;
                    mobNombre = "§c§l🪓 Berserker Frenético";
                }
            }
            case "nigromante_criptas" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "stray")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Stray stray) {
                    configurarNigromanteCriptas(stray, level);
                    entity = stray;
                    mobNombre = "§3§l❄ Nigromante de las Criptas ❄";
                }
            }
            case "colosal_fusion" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "magma_cube")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof MagmaCube magmaCube) {
                    configurarColosalFusion(magmaCube);
                    entity = magmaCube;
                    mobNombre = "§6§l🔥 Colosal de Fusión 🔥";
                }
            }
            case "cazador_igneo" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "wither_skeleton")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof WitherSkeleton ws) {
                    configurarCazadorIgneo(ws, level);
                    entity = ws;
                    mobNombre = "§e§l🏹 Cazador Ígneo 🏹";
                }
            }
            case "intruso_calaverico" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "wither_skeleton")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof WitherSkeleton ws) {
                    configurarIntrusoCalaverico(ws, level);
                    entity = ws;
                    mobNombre = "§8§l💀 Intruso Calavérico 💀";
                }
            }
            case "giga_endermite" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "endermite")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Endermite endermite) {
                    configurarGigaEndermite(endermite);
                    entity = endermite;
                    mobNombre = "§5§l👾 Giga Endermite 👾";
                }
            }
            case "phantom_alfa" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "phantom")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Phantom phantom) {
                    configurarPhantomAlfa(phantom);
                    entity = phantom;
                    mobNombre = "§9§l✦ Phantom Alfa ✦";
                }
            }
            case "phantom_raptor" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "phantom")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Phantom phantom) {
                    configurarPhantomRaptor(phantom);
                    entity = phantom;
                    mobNombre = "§4§l🦅 Phantom Raptor 🦅";
                }
            }
            case "slime_gigante" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "slime")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Slime slime) {
                    configurarSlimeGigante(slime);
                    entity = slime;
                    mobNombre = "§a§l🧪 Slime de Pantano Gigante";
                }
            }
            case "cucco_salvaje" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "chicken")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Chicken chicken) {
                    configurarCuccoSalvaje(chicken);
                    entity = chicken;
                    mobNombre = "§e§l🐔 Cucco Salvaje 🐔";
                }
            }
            case "apocalipsis_zombie" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarApocalipsisZombie(zombie);
                    entity = zombie;
                    mobNombre = "§2§l☣ Caminante del Apocalipsis ☣";
                }
            }
            case "pykete" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "drowned")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Drowned drowned) {
                    configurarPykete(drowned);
                    entity = drowned;
                    mobNombre = "§3§l🔱 Pykete Arponero 🔱";
                }
            }
            case "sombra_parpadeante" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "enderman")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Enderman enderman) {
                    configurarSombraParpadeante(enderman);
                    entity = enderman;
                    mobNombre = "§8§l👁 Sombra Parpadeante 👁";
                }
            }
            case "campeon_carmesi" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarCampeonCaos(zombie, (byte) 1);
                    entity = zombie;
                    mobNombre = "§4§l⚡ Campeón Carmesí";
                }
            }
            case "campeon_toxico" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarCampeonCaos(zombie, (byte) 2);
                    entity = zombie;
                    mobNombre = "§a§l☣ Campeón Tóxico";
                }
            }
            case "campeon_abisal" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarCampeonCaos(zombie, (byte) 3);
                    entity = zombie;
                    mobNombre = "§5§l✦ Campeón Abisal";
                }
            }
            case "campeon_dorado" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarCampeonCaos(zombie, (byte) 4);
                    entity = zombie;
                    mobNombre = "§6§l☀ Campeón Dorado";
                }
            }
            case "campeon_espectral" -> {
                EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie")).orElse(null);
                if (type != null && type.create(level, EntitySpawnReason.COMMAND) instanceof Zombie zombie) {
                    configurarCampeonCaos(zombie, (byte) 5);
                    entity = zombie;
                    mobNombre = "§b§l👻 Campeón Espectral";
                }
            }
            case "carcelero_cadenas" -> {
                CarceleroCadenasEntity carcelero = CARCELERO_CADENAS.create(level, EntitySpawnReason.COMMAND);
                if (carcelero != null) {
                    entity = carcelero;
                    mobNombre = "§8§l⛓ El Carcelero de Cadenas";
                }
            }
            case "bleaze" -> {
                BleazeEntity bleaze = BLEAZE.create(level, EntitySpawnReason.COMMAND);
                if (bleaze != null) {
                    bleaze.addTag("bleaze_comando");
                    entity = bleaze;
                    mobNombre = "§b§l👁 Bleaze";
                }
            }
            case "delfin_torpedo" -> {
                DelfinTorpedoEntity delfin = DELFIN_TORPEDO.create(level, EntitySpawnReason.COMMAND);
                if (delfin != null) {
                    entity = delfin;
                    mobNombre = "§c§l🐬 Delfín Torpedo";
                }
            }
            case "zoglin_demoledor" -> {
                ZoglinDemoledorEntity zoglin = ZOGLIN_DEMOLEDOR.create(level, EntitySpawnReason.COMMAND);
                if (zoglin != null) {
                    entity = zoglin;
                    mobNombre = "§4§l🐗 Zoglin Demoledor";
                }
            }
            case "phantom_oscuro" -> {
                PhantomPesadillaEntity phantom = PHANTOM_PESADILLA.create(level, EntitySpawnReason.COMMAND);
                if (phantom != null) {
                    phantom.setTipoPesadilla(PhantomPesadillaEntity.TIPO_OSCURO);
                    entity = phantom;
                    mobNombre = "§5§l👁 Phantom Oscuro";
                }
            }
            case "phantom_explosivo" -> {
                PhantomPesadillaEntity phantom = PHANTOM_PESADILLA.create(level, EntitySpawnReason.COMMAND);
                if (phantom != null) {
                    phantom.setTipoPesadilla(PhantomPesadillaEntity.TIPO_EXPLOSIVO);
                    entity = phantom;
                    mobNombre = "§c§l💣 Phantom Explosivo";
                }
            }
            case "phantom_somnifero" -> {
                PhantomPesadillaEntity phantom = PHANTOM_PESADILLA.create(level, EntitySpawnReason.COMMAND);
                if (phantom != null) {
                    phantom.setTipoPesadilla(PhantomPesadillaEntity.TIPO_SOMNIFERO);
                    entity = phantom;
                    mobNombre = "§b§l☾ Phantom Somnífero";
                }
            }
            case "parasito_sculk" -> {
                ParasitoSculkEntity parasito = PARASITO_SCULK.create(level, EntitySpawnReason.COMMAND);
                if (parasito != null) {
                    entity = parasito;
                    mobNombre = "§3§l🕷 Parásito de Sculk";
                }
            }
            default -> {
                source.sendFailure(Component.literal("§c[PermaRuleta] Tipo de mob desconocido: " + tipo));
                return 0;
            }
        }

        if (entity != null) {
            entity.snapTo(pos.x, pos.y, pos.z, source.getRotation().y, 0.0f);
            level.addFreshEntity(entity);
            level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 0.5, pos.z, 25, 0.4, 0.5, 0.4, 0.1);
            level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 1.2f, 1.2f);
            final String nombreFinal = mobNombre;
            source.sendSuccess(() -> Component.literal("§a[PermaRuleta] Se ha invocado a " + nombreFinal + " §aen §e"
                    + String.format(java.util.Locale.ROOT, "%.1f, %.1f, %.1f", pos.x, pos.y, pos.z)), true);
            return 1;
        } else {
            source.sendFailure(Component.literal("§c[PermaRuleta] No se pudo instanciar la entidad para el mob: " + tipo));
            return 0;
        }
    }

    private static EntityType<?> getCreeperType() {
        if (CREEPER_TYPE_CACHE == null) {
            CREEPER_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper"))
                    .orElse(null);
        }
        return CREEPER_TYPE_CACHE;
    }

    private static EntityType<?> getWardenType() {
        if (WARDEN_TYPE_CACHE == null) {
            WARDEN_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "warden"))
                    .orElse(null);
        }
        return WARDEN_TYPE_CACHE;
    }

    private static EntityType<?> getWitherSkeletonType() {
        if (WITHER_SKELETON_TYPE_CACHE == null) {
            WITHER_SKELETON_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "wither_skeleton"))
                    .orElse(null);
        }
        return WITHER_SKELETON_TYPE_CACHE;
    }

    private static EntityType<?> getZombieNautilusType() {
        if (ZOMBIE_NAUTILUS_TYPE_CACHE == null) {
            ZOMBIE_NAUTILUS_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "zombie_nautilus"))
                    .orElse(null);
        }
        return ZOMBIE_NAUTILUS_TYPE_CACHE;
    }

    private static EntityType<?> getDolphinType() {
        if (DOLPHIN_TYPE_CACHE == null) {
            DOLPHIN_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "dolphin"))
                    .orElse(null);
        }
        return DOLPHIN_TYPE_CACHE;
    }

    private static EntityType<?> getEndermiteType() {
        if (ENDERMITE_TYPE_CACHE == null) {
            ENDERMITE_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "endermite"))
                    .orElse(null);
        }
        return ENDERMITE_TYPE_CACHE;
    }

    private static EntityType<?> getEndermanType() {
        if (ENDERMAN_TYPE_CACHE == null) {
            ENDERMAN_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "enderman"))
                    .orElse(null);
        }
        return ENDERMAN_TYPE_CACHE;
    }

    private static EntityType<?> getPhantomType() {
        if (PHANTOM_TYPE_CACHE == null) {
            PHANTOM_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "phantom"))
                    .orElse(null);
        }
        return PHANTOM_TYPE_CACHE;
    }

    private static EntityType<?> getStrayType() {
        if (STRAY_TYPE_CACHE == null) {
            STRAY_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "stray"))
                    .orElse(null);
        }
        return STRAY_TYPE_CACHE;
    }

    private static EntityType<?> getWitchType() {
        if (WITCH_TYPE_CACHE == null) {
            WITCH_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "witch"))
                    .orElse(null);
        }
        return WITCH_TYPE_CACHE;
    }

    private static EntityType<?> getBatType() {
        if (BAT_TYPE_CACHE == null) {
            BAT_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "bat"))
                    .orElse(null);
        }
        return BAT_TYPE_CACHE;
    }

    private static EntityType<?> getBreezeType() {
        if (BREEZE_TYPE_CACHE == null) {
            BREEZE_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "breeze"))
                    .orElse(null);
        }
        return BREEZE_TYPE_CACHE;
    }

    private static EntityType<?> getIllusionerType() {
        if (ILLUSIONER_TYPE_CACHE == null) {
            ILLUSIONER_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "illusioner"))
                    .orElse(null);
        }
        return ILLUSIONER_TYPE_CACHE;
    }

    private static EntityType<?> getCreakingType() {
        if (CREAKING_TYPE_CACHE == null) {
            CREAKING_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "creaking"))
                    .orElse(null);
        }
        return CREAKING_TYPE_CACHE;
    }

    private static EntityType<?> getLightningBoltType() {
        if (LIGHTNING_BOLT_TYPE_CACHE == null) {
            LIGHTNING_BOLT_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "lightning_bolt"))
                    .orElse(null);
        }
        return LIGHTNING_BOLT_TYPE_CACHE;
    }

    private static EntityType<?> getMagmaCubeType() {
        if (MAGMA_CUBE_TYPE_CACHE == null) {
            MAGMA_CUBE_TYPE_CACHE = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(Identifier.fromNamespaceAndPath("minecraft", "magma_cube"))
                    .orElse(null);
        }
        return MAGMA_CUBE_TYPE_CACHE;
    }

    // --- GRITO PRIMAL (Nivel 2) ---
    public static void aplicarGritoPrimal(ServerPlayer sp, ServerLevel level) {
        long now = level.getGameTime();
        long last = ULTIMO_GRITO_PRIMAL_JUGADOR.getOrDefault(sp.getUUID(), -2000L);
        if (now - last < 900L) {
            return;
        }
        ULTIMO_GRITO_PRIMAL_JUGADOR.put(sp.getUUID(), now);

        sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 3));
        sp.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENDERMAN_SCREAM, SoundSource.MASTER, 1.3F, 0.55F);
        level.sendParticles(ParticleTypes.SONIC_BOOM, sp.getX(), sp.getY() + 1.2, sp.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.PORTAL, sp.getX(), sp.getY() + 1.0, sp.getZ(), 35, 0.4, 0.6, 0.4, 0.25);

        AntiRelogManager.registrarSordera(sp, 600);
        ServerPlayNetworking.send(sp, new BloodMoonSyncPayload(
                CursosActivos.isBloodMoonActive(),
                CursosActivos.isEclipseActive(),
                CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion(),
                CursosActivos.isCuevasTenebrosas(),
                CursosActivos.isMaresAcidos(),
                CursosActivos.isGritoPrimal(),
                CursosActivos.isSombraParpadeante(),
                CursosActivos.isReyDeLoProfundo(),
                600 // 30 segundos (600 ticks) de sordera total en el cliente
        ));
    }

    public static void sincronizarSombraParpadeanteJugador(ServerPlayer player, int targetEndermanId, boolean silencio) {
        UUID uuid = player.getUUID();
        int prevTarget = SOMBRA_TARGET_SYNC_JUGADOR.getOrDefault(uuid, -1);
        boolean prevSilencio = SOMBRA_SILENCIO_SYNC_JUGADOR.getOrDefault(uuid, false);
        if (prevTarget == targetEndermanId && prevSilencio == silencio) {
            return;
        }
        if (targetEndermanId == -1 && !silencio) {
            SOMBRA_TARGET_SYNC_JUGADOR.remove(uuid);
            SOMBRA_SILENCIO_SYNC_JUGADOR.remove(uuid);
        } else {
            SOMBRA_TARGET_SYNC_JUGADOR.put(uuid, targetEndermanId);
            SOMBRA_SILENCIO_SYNC_JUGADOR.put(uuid, silencio);
        }
        ServerPlayNetworking.send(player, new SombraParpadeanteSyncPayload(targetEndermanId, silencio));
    }

    public static void limpiarSorderaYSombraJugador(ServerPlayer player) {
        UUID uuid = player.getUUID();
        AntiRelogManager.limpiarSordera(uuid);
        ULTIMO_GRITO_PRIMAL_JUGADOR.remove(uuid);
        SOMBRA_TARGET_SYNC_JUGADOR.remove(uuid);
        SOMBRA_SILENCIO_SYNC_JUGADOR.remove(uuid);
        ULTIMO_PULSO_SOMBRA_JUGADOR.remove(uuid);
        ServerPlayNetworking.send(player, new BloodMoonSyncPayload(
                CursosActivos.isBloodMoonActive(),
                CursosActivos.isEclipseActive(),
                CursosActivos.isContaminacion() && !MomentoOguhServerManager.isPausandoContaminacion(),
                CursosActivos.isCuevasTenebrosas(),
                CursosActivos.isMaresAcidos(),
                CursosActivos.isGritoPrimal(),
                CursosActivos.isSombraParpadeante(),
                CursosActivos.isReyDeLoProfundo(),
                -1
        ));
        ServerPlayNetworking.send(player, new SombraParpadeanteSyncPayload(-1, false));
    }

    // --- COMO PEDRO (Nivel 3) ---
    public static void procesarCreeperComoPedro(Creeper creeper, ServerLevel level, long currentTick) {
        BlockPos pos = creeper.blockPosition();
        BlockPos below = pos.below();
        boolean aguaEnPies = level.getFluidState(pos).is(FluidTags.WATER);
        boolean aguaDebajo = level.getFluidState(below).is(FluidTags.WATER);

        if (aguaEnPies || aguaDebajo || creeper.isInWater()) {
            if (aguaEnPies) {
                creeper.setPos(creeper.getX(), pos.getY() + 0.92, creeper.getZ());
            }
            Vec3 vel = creeper.getDeltaMovement();
            double ny = Math.max(0.0, vel.y);
            double vx = vel.x;
            double vz = vel.z;

            if (creeper.getTarget() != null && creeper.getTarget().isAlive()) {
                double dx = creeper.getTarget().getX() - creeper.getX();
                double dz = creeper.getTarget().getZ() - creeper.getZ();
                double horiz = Math.sqrt(dx * dx + dz * dz);
                if (horiz > 0.2) {
                    // Velocidad multiplicada por 3 sobre el agua
                    double targetSpeed = 0.52;
                    vx = (dx / horiz) * targetSpeed;
                    vz = (dz / horiz) * targetSpeed;
                }
            } else {
                vx *= 1.35;
                vz *= 1.35;
            }

            creeper.setDeltaMovement(vx, ny, vz);
            creeper.setOnGround(true);
            creeper.addEffect(new MobEffectInstance(MobEffects.SPEED, 15, 2, false, false));

            if (currentTick % 3 == 0) {
                level.sendParticles(ParticleTypes.SPLASH,
                        creeper.getX(), creeper.getY() + 0.05, creeper.getZ(),
                        6, 0.25, 0.05, 0.25, 0.08);
            }
        }
    }

    // --- COLOSAL DE FUSIÓN (Nivel 4) ---
    public static void evaluarColosalFusion(MagmaCube magma, ServerLevel level) {
        if (!CursosActivos.isColosalFusion()) return;
        if (magma.entityTags().contains("colosal_fusion_evaluado")) return;
        magma.addTag("colosal_fusion_evaluado");

        if (!level.dimension().equals(Level.NETHER)) return;
        if (magma.entityTags().contains("cria_mortero_colosal")) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.08f) {
            configurarColosalFusion(magma);
        }
    }

    public static void configurarColosalFusion(MagmaCube magma) {
        magma.addTag("colosal_fusion_evaluado");
        magma.addTag("colosal_fusion");
        if (magma.entityTags().contains("ruleta_stats_init")) return;
        magma.addTag("ruleta_stats_init");
        int colosalSize = ThreadLocalRandom.current().nextBoolean() ? 7 : 8;
        magma.setSize(colosalSize, true);

        AttributeInstance hpAttr = magma.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(120.0);
            magma.setHealth(120.0f);
        }
        AttributeInstance dmgAttr = magma.getAttribute(Attributes.ATTACK_DAMAGE);
        if (dmgAttr != null) {
            dmgAttr.setBaseValue(14.0);
        }
        AttributeInstance kbAttr = magma.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(0.85);
        }
    }

    public static void procesarSaltoYCraterColosalFusion(MagmaCube magma, ServerLevel level, long currentTick) {
        UUID id = magma.getUUID();
        boolean wasOnGround = COLOSAL_SUELO_PREVIO.getOrDefault(id, true);
        boolean nowOnGround = magma.onGround();
        COLOSAL_SUELO_PREVIO.put(id, nowOnGround);

        // Detectar aterrizaje tras un salto para crear el cráter de magma hirviente (8s)
        if (!wasOnGround && nowOnGround) {
            crearCraterColosalFusion(magma, level);
        }

        // Mega salto periódico cada 60 ticks cuando está en el suelo
        if (nowOnGround && currentTick % 60 == 0) {
            Player nearest = level.getNearestPlayer(
                    magma.getX(), magma.getY(), magma.getZ(),
                    36.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            double vx = magma.getDeltaMovement().x;
            double vz = magma.getDeltaMovement().z;
            if (nearest != null) {
                double dx = nearest.getX() - magma.getX();
                double dz = nearest.getZ() - magma.getZ();
                double horiz = Math.sqrt(dx * dx + dz * dz);
                if (horiz > 0.05) {
                    vx = (dx / horiz) * 1.05;
                    vz = (dz / horiz) * 1.05;
                }
            }
            magma.setDeltaMovement(vx, 1.55, vz);
            level.getChunkSource().sendToTrackingPlayers(magma, new ClientboundSetEntityMotionPacket(magma));
            level.playSound(null, magma.getX(), magma.getY(), magma.getZ(),
                    SoundEvents.MAGMA_CUBE_JUMP, SoundSource.HOSTILE, 2.2f, 0.5f);
            level.sendParticles(ParticleTypes.LAVA, magma.getX(), magma.getY() + 0.5, magma.getZ(), 25, 1.5, 0.4, 1.5, 0.1);
        }
    }

    public static void crearCraterColosalFusion(MagmaCube magma, ServerLevel level) {
        BlockPos center = magma.blockPosition();
        level.sendParticles(ParticleTypes.LAVA, magma.getX(), magma.getY() + 0.3, magma.getZ(), 45, 2.2, 0.5, 2.2, 0.15);
        level.sendParticles(ParticleTypes.FLAME, magma.getX(), magma.getY() + 0.4, magma.getZ(), 60, 2.5, 0.4, 2.5, 0.08);
        level.playSound(null, magma.getX(), magma.getY(), magma.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.8f, 0.65f);

        Map<BlockPos, BlockState> bloquesOriginales = new HashMap<>();
        int radius = 3;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) continue;
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.isLoaded(pos)) continue;
                    BlockState state = level.getBlockState(pos);
                    BlockPos abovePos = pos.above();
                    BlockState above = level.getBlockState(abovePos);
                    if (!state.isAir() && !state.is(Blocks.BEDROCK) && !state.is(Blocks.MAGMA_BLOCK)
                            && !state.is(Blocks.NETHER_PORTAL) && !state.is(Blocks.END_PORTAL_FRAME)
                            && level.getBlockEntity(pos) == null
                            && state.isFaceSturdy(level, pos, Direction.UP)
                            && (above.isAir() || above.canBeReplaced())) {
                        bloquesOriginales.put(pos.immutable(), state);
                        level.setBlock(pos, Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
                        if (above.isAir() && ThreadLocalRandom.current().nextFloat() < 0.40f) {
                            level.setBlock(abovePos, Blocks.FIRE.defaultBlockState(), Block.UPDATE_ALL);
                        }
                        break;
                    }
                }
            }
        }

        MinecraftServer srv = level.getServer();
        if (srv != null && !bloquesOriginales.isEmpty()) {
            // Restaurar los bloques circundantes tras 8 segundos (160 ticks)
            programarReversionBloque(srv.getTickCount() + 160, () -> {
                for (var entry : bloquesOriginales.entrySet()) {
                    BlockPos pos = entry.getKey();
                    if (level.isLoaded(pos) && level.getBlockState(pos).is(Blocks.MAGMA_BLOCK)) {
                        level.setBlock(pos, entry.getValue(), Block.UPDATE_ALL);
                    }
                }
            });
        }
    }

    public static void dispararCriasMorteroColosal(MagmaCube colosal, ServerLevel level) {
        EntityType<?> mcType = getMagmaCubeType();
        if (mcType == null) return;

        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, colosal.getX(), colosal.getY() + 1.0, colosal.getZ(), 2, 0.5, 0.5, 0.5, 0.0);
        level.sendParticles(ParticleTypes.LAVA, colosal.getX(), colosal.getY() + 1.2, colosal.getZ(), 60, 1.5, 1.2, 1.5, 0.25);
        level.playSound(null, colosal.getX(), colosal.getY(), colosal.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.2f, 0.7f);

        int count = 8;
        for (int i = 0; i < count; i++) {
            Entity created = mcType.create(level, EntitySpawnReason.EVENT);
            if (created instanceof MagmaCube cria) {
                double angle = (Math.PI * 2.0 * i) / count + (ThreadLocalRandom.current().nextDouble() - 0.5) * 0.25;
                double speedHoriz = 0.75 + ThreadLocalRandom.current().nextDouble() * 0.35;
                double vy = 0.68 + ThreadLocalRandom.current().nextDouble() * 0.25;
                double vx = Math.cos(angle) * speedHoriz;
                double vz = Math.sin(angle) * speedHoriz;

                cria.snapTo(colosal.getX() + Math.cos(angle) * 0.8, colosal.getY() + 0.8, colosal.getZ() + Math.sin(angle) * 0.8,
                        (float) Math.toDegrees(angle), 0.0f);
                cria.addTag("colosal_fusion_evaluado");
                cria.addTag("cria_mortero_colosal");
                cria.setSize(2, true);
                cria.setDeltaMovement(vx, vy, vz);
                level.addFreshEntity(cria);
            }
        }
    }

    // --- CAZADOR ÍGNEO (Nivel 4) ---
    public static void evaluarCazadorIgneo(WitherSkeleton ws, ServerLevel level) {
        if (!CursosActivos.isCazadorIgneo()) return;
        if (ws.entityTags().contains("cazador_igneo_evaluado")) return;
        ws.addTag("cazador_igneo_evaluado");

        if (!level.dimension().equals(Level.NETHER)) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.15f) {
            configurarCazadorIgneo(ws, level);
        }
    }

    public static void configurarCazadorIgneo(WitherSkeleton ws, ServerLevel level) {
        ws.addTag("cazador_igneo_evaluado");
        ws.addTag("cazador_igneo");
        ItemStack bow = new ItemStack(Items.BOW);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.POWER).ifPresent(h -> bow.enchant(h, 2));
            reg.get(Enchantments.FLAME).ifPresent(h -> bow.enchant(h, 1));
        });
        ws.setItemSlot(EquipmentSlot.MAINHAND, bow);
        ws.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
    }

    // --- MEGA HOGLIN ACTUALIZADO (Nivel 5) ---
    public static boolean estaDesestabilizadoHoglin(UUID playerUuid, long currentGameTime) {
        return DESESTABILIZACION_HOGLIN_EXPIRY.getOrDefault(playerUuid, 0L) > currentGameTime;
    }

    public static void ejecutarEmbestidaMegaHoglin(Hoglin hoglin, ServerLevel level, long currentTick) {
        LivingEntity target = hoglin.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = level.getNearestPlayer(
                    hoglin.getX(), hoglin.getY(), hoglin.getZ(),
                    28.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (target != null) {
                hoglin.setTarget(target);
            }
        }
        if (target == null) return;

        double dx = target.getX() - hoglin.getX();
        double dz = target.getZ() - hoglin.getZ();
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        if (horizDist < 1.5 || horizDist > 22.0) return;

        if (currentTick % 80 == 0) {
            // Embestida en línea recta
            double chargeSpeed = 1.65;
            hoglin.setDeltaMovement((dx / horizDist) * chargeSpeed, 0.25, (dz / horizDist) * chargeSpeed);
            level.getChunkSource().sendToTrackingPlayers(hoglin, new ClientboundSetEntityMotionPacket(hoglin));
            level.playSound(null, hoglin.getX(), hoglin.getY(), hoglin.getZ(),
                    SoundEvents.HOGLIN_ANGRY, SoundSource.HOSTILE, 2.2f, 0.55f);
            level.sendParticles(ParticleTypes.FLAME, hoglin.getX(), hoglin.getY() + 1.2, hoglin.getZ(), 35, 1.2, 0.8, 1.2, 0.1);

            // Onda expansiva tras la embestida (15 ticks después) que desestabiliza e impide saltar o colocar bloques por 3s (60 ticks)
            MinecraftServer srv = level.getServer();
            if (srv != null) {
                programarTarea(srv.getTickCount() + 15, () -> {
                    if (!hoglin.isAlive()) return;
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, hoglin.getX(), hoglin.getY() + 0.5, hoglin.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, hoglin.getX(), hoglin.getY() + 0.3, hoglin.getZ(), 40, 2.8, 0.3, 2.8, 0.05);
                    level.playSound(null, hoglin.getX(), hoglin.getY(), hoglin.getZ(),
                            SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.8f, 0.6f);

                    List<ServerPlayer> hitPlayers = level.getEntitiesOfClass(
                            ServerPlayer.class,
                            hoglin.getBoundingBox().inflate(6.5),
                            p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
                    );
                    long expiry = level.getGameTime() + 60L; // 3 segundos
                    for (ServerPlayer sp : hitPlayers) {
                        DESESTABILIZACION_HOGLIN_EXPIRY.put(sp.getUUID(), expiry);
                        sp.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
                        sp.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 128, false, false, false));
                        Vec3 push = sp.position().subtract(hoglin.position()).normalize().scale(0.85);
                        sp.setDeltaMovement(push.x, 0.32, push.z);
                        sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                        sp.sendSystemMessage(Component.literal("§4🐗 ¡ONDA EXPANSIVA! §cEstás desestabilizado: no puedes saltar ni colocar bloques por 3 segundos."), true);
                    }
                });
            }
        }
    }

    // --- SOMBRA PARPADEANTE (Nivel 5) ---
    public static void teletransportarEndermanAEspalda(Enderman enderman, ServerPlayer player, ServerLevel level) {
        if (BunkerOguhManager.estaProtegidoEnBunker(player)
                || BunkerOguhManager.esPosicionProtegidaBunker(level, player.getX(), player.getY(), player.getZ())) {
            return;
        }
        Vec3 look = player.getLookAngle();
        Vec3 horizBack = new Vec3(-look.x, 0.0, -look.z);
        if (horizBack.lengthSqr() < 0.001) {
            horizBack = new Vec3(0.0, 0.0, -1.0);
        } else {
            horizBack = horizBack.normalize();
        }

        double[] angulos = { 0.0, 0.61, -0.61, 1.22, -1.22 };
        double[] distancias = { 1.65, 1.25 };
        Vec3 destinoSeguro = null;

        for (double dist : distancias) {
            for (double ang : angulos) {
                double cos = Math.cos(ang);
                double sin = Math.sin(ang);
                double dirX = horizBack.x * cos - horizBack.z * sin;
                double dirZ = horizBack.x * sin + horizBack.z * cos;
                double cx = player.getX() + dirX * dist;
                double cz = player.getZ() + dirZ * dist;
                int bx = (int) Math.floor(cx);
                int by = (int) Math.floor(player.getY());
                int bz = (int) Math.floor(cz);
                BlockPos base = new BlockPos(bx, by, bz);

                if (esPosicionSeguraEnderman(level, base)) {
                    destinoSeguro = new Vec3(cx, by, cz);
                    break;
                } else if (esPosicionSeguraEnderman(level, base.above())) {
                    destinoSeguro = new Vec3(cx, by + 1, cz);
                    break;
                } else if (esPosicionSeguraEnderman(level, base.below())) {
                    destinoSeguro = new Vec3(cx, by - 1, cz);
                    break;
                }
            }
            if (destinoSeguro != null) break;
        }

        if (destinoSeguro == null) {
            return;
        }

        level.sendParticles(ParticleTypes.PORTAL, enderman.getX(), enderman.getY() + 1.2, enderman.getZ(), 25, 0.35, 0.8, 0.35, 0.2);
        enderman.teleportTo(destinoSeguro.x, destinoSeguro.y, destinoSeguro.z);
        enderman.setYRot(player.getYRot());
        enderman.setTarget(player);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, destinoSeguro.x, destinoSeguro.y + 1.2, destinoSeguro.z, 30, 0.35, 0.8, 0.35, 0.15);
        level.playSound(null, destinoSeguro.x, destinoSeguro.y, destinoSeguro.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.3f, 0.7f);
    }

    private static boolean esPosicionSeguraEnderman(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos.below()).isSolid()
                && !level.getBlockState(pos).isSolid()
                && !level.getBlockState(pos.above()).isSolid()
                && !level.getBlockState(pos.above(2)).isSolid();
    }

    public static void procesarSombraParpadeanteJugador(ServerPlayer player, ServerLevel level, long currentTick) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
            sincronizarSombraParpadeanteJugador(player, -1, false);
            return;
        }
        List<Enderman> nearby = level.getEntitiesOfClass(
                Enderman.class,
                player.getBoundingBox().inflate(28.0),
                Entity::isAlive
        );
        if (nearby.isEmpty()) {
            sincronizarSombraParpadeanteJugador(player, -1, false);
            return;
        }

        Vec3 playerLook = player.getLookAngle().normalize();
        Vec3 playerEye = player.getEyePosition();
        boolean llevaCalabaza = player.getItemBySlot(EquipmentSlot.HEAD).is(Items.CARVED_PUMPKIN);
        boolean enCombateConEnderman = false;
        boolean silencioCombate = false;
        Enderman mejorPasivo = null;
        double mejorPasivoDistSq = 144.0001;
        double mejorPasivoDotEyes = -1.0;

        for (Enderman enderman : nearby) {
            if (!CursosActivos.isSombraParpadeante() && !enderman.entityTags().contains("sombra_parpadeante")) continue;
            double distSq = enderman.distanceToSqr(player);

            if (enderman.getTarget() == player) {
                enCombateConEnderman = true;
                if (distSq <= 144.0) {
                    silencioCombate = true;
                }
                Vec3 toEnderman = new Vec3(
                        enderman.getX() - playerEye.x,
                        (enderman.getY() + enderman.getBbHeight() * 0.65) - playerEye.y,
                        enderman.getZ() - playerEye.z
                );
                double dist = toEnderman.length();
                if (dist > 1.2 && dist <= 28.0) {
                    double dot = playerLook.dot(toEnderman.scale(1.0 / dist));
                    if (dot > 0.94 && player.hasLineOfSight(enderman)) {
                        long lastBlink = ULTIMO_PARPADEO_SOMBRA.getOrDefault(enderman.getUUID(), -100L);
                        if (currentTick - lastBlink >= 25L) {
                            ULTIMO_PARPADEO_SOMBRA.put(enderman.getUUID(), currentTick);
                            teletransportarEndermanAEspalda(enderman, player, level);
                        }
                    }
                }
            } else if (!llevaCalabaza && enderman.getTarget() == null && !enderman.isCreepy()) {
                if (distSq <= 144.0 && enderman.hasLineOfSight(player)) {
                    Vec3 toEyes = enderman.getEyePosition().subtract(playerEye);
                    double eyeDist = toEyes.length();
                    double dotEyes = eyeDist > 0.01 ? playerLook.dot(toEyes.scale(1.0 / eyeDist)) : -1.0;
                    Vec3 lookEnd = playerEye.add(player.getLookAngle().scale(13.5));
                    AABB headBox = AABB.ofSize(enderman.getEyePosition(), 0.62, 0.58, 0.62);
                    boolean mirandoOjos = headBox.clip(playerEye, lookEnd).isPresent() && enderman.hasLineOfSight(player);
                    if (mirandoOjos) {
                        enderman.setTarget(player);
                        enCombateConEnderman = true;
                        silencioCombate = true;
                    } else if (distSq < mejorPasivoDistSq) {
                        mejorPasivoDistSq = distSq;
                        mejorPasivo = enderman;
                        mejorPasivoDotEyes = dotEyes;
                    }
                }
            }
        }

        if (enCombateConEnderman) {
            mejorPasivo = null;
        }

        if (mejorPasivo != null) {
            mejorPasivo.getLookControl().setLookAt(player, 30.0F, 30.0F);
            mejorPasivo.getNavigation().stop();
            long lastPulse = ULTIMO_PULSO_SOMBRA_JUGADOR.getOrDefault(player.getUUID(), -100L);
            if (currentTick - lastPulse >= 40L) {
                ULTIMO_PULSO_SOMBRA_JUGADOR.put(player.getUUID(), currentTick);
                float align = (float) Math.clamp((mejorPasivoDotEyes + 1.0) * 0.5, 0.0, 1.0);
                float pitch = 0.85F + 0.30F * align;
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 0.55F, pitch);
                level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getEyeY(), player.getZ(), 5, 0.22, 0.22, 0.22, 0.03);
            }
        }

        int targetId = mejorPasivo != null ? mejorPasivo.getId() : -1;
        sincronizarSombraParpadeanteJugador(player, targetId, silencioCombate);
    }

    public static void configurarSombraParpadeante(Enderman enderman) {
        enderman.addTag("sombra_parpadeante");
        AttributeInstance speedAttr = enderman.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.35);
        }
    }

    // --- BERSERKER (Nivel 5) ---
    public static void prepararBerserker(Vindicator vindicator, ServerLevel level) {
        if (vindicator.entityTags().contains("berserker_equipado")) return;
        configurarBerserker(vindicator, level);
    }

    public static void configurarBerserker(Vindicator vindicator, ServerLevel level) {
        vindicator.addTag("berserker_equipado");

        ItemStack axe = new ItemStack(Items.NETHERITE_AXE);
        ItemStack helmet = new ItemStack(Items.NETHERITE_HELMET);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.SHARPNESS).ifPresent(h -> axe.enchant(h, 3));
            reg.get(Enchantments.PROTECTION).ifPresent(h -> helmet.enchant(h, 4));
            reg.get(Enchantments.UNBREAKING).ifPresent(h -> helmet.enchant(h, 3));
        });
        vindicator.setItemSlot(EquipmentSlot.MAINHAND, axe);
        vindicator.setItemSlot(EquipmentSlot.HEAD, helmet);
        vindicator.setDropChance(EquipmentSlot.MAINHAND, 0.03f);
        vindicator.setDropChance(EquipmentSlot.HEAD, 0.03f);
    }

    public static void procesarCarreraFreneticaBerserker(Vindicator vindicator, ServerLevel level, long currentTick) {
        Player nearest = level.getNearestPlayer(
                vindicator.getX(), vindicator.getY(), vindicator.getZ(),
                16.0,
                e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
        );
        UUID vid = vindicator.getUUID();
        if (nearest != null) {
            if (vindicator.getTarget() != nearest) {
                vindicator.setTarget(nearest);
            }
            // Mantener postura agresiva para que NUNCA esconda el hacha al fallar el pathfinding contra un pilar
            vindicator.setAggressive(true);

            double dy = nearest.getY() - vindicator.getY();
            double dx = nearest.getX() - vindicator.getX();
            double dz = nearest.getZ() - vindicator.getZ();
            double hDistSq = dx * dx + dz * dz;

            if (dy >= 1.4 && dy <= 4.2 && hDistSq <= 25.0 && vindicator.onGround()) {
                long lastLeap = ULTIMO_SALTO_BERSERKER.getOrDefault(vid, -200L);
                if (currentTick - lastLeap >= 65L) {
                    ULTIMO_SALTO_BERSERKER.put(vid, currentTick);
                    BERSERKER_SALTO_ACTIVO.put(vid, currentTick + 28L);
                    Vec3 dir = new Vec3(dx, 0.0, dz);
                    dir = dir.lengthSqr() > 1.0E-4 ? dir.normalize().scale(0.48) : Vec3.ZERO;
                    vindicator.lookAt(EntityAnchorArgument.Anchor.EYES, nearest.getEyePosition());
                    vindicator.setDeltaMovement(dir.x, 0.78, dir.z);
                    level.getChunkSource().sendToTrackingPlayers(vindicator, new ClientboundSetEntityMotionPacket(vindicator));
                    level.playSound(null, vindicator.getX(), vindicator.getY(), vindicator.getZ(),
                            SoundEvents.VINDICATOR_CELEBRATE, SoundSource.HOSTILE, 1.3f, 0.8f);
                }
            }

            // Golpe aéreo durante el salto anti-pilares para alcanzar y derribar jugadores sobre pilares de 3 bloques
            Long leapUntil = BERSERKER_SALTO_ACTIVO.get(vid);
            if (leapUntil != null) {
                if (currentTick > leapUntil || (vindicator.onGround() && currentTick > ULTIMO_SALTO_BERSERKER.getOrDefault(vid, 0L) + 6L)) {
                    BERSERKER_SALTO_ACTIVO.remove(vid);
                } else {
                    vindicator.lookAt(EntityAnchorArgument.Anchor.EYES, nearest.getEyePosition());
                    boolean enAlcanceAereo = vindicator.getBoundingBox().inflate(1.35, 1.15, 1.35).intersects(nearest.getBoundingBox());
                    if (enAlcanceAereo && tieneLineaFisicaRana(level, vindicator, vindicator.getEyePosition(), nearest.getEyePosition())) {
                        BERSERKER_SALTO_ACTIVO.remove(vid);
                        vindicator.swingForAttack(net.minecraft.world.InteractionHand.MAIN_HAND);
                        vindicator.doHurtTarget(level, nearest);
                        if (nearest instanceof ServerPlayer sp) {
                            Vec3 kb = new Vec3(dx, 0.0, dz);
                            kb = kb.lengthSqr() > 1.0E-4 ? kb.normalize().scale(0.75) : new Vec3(0.5, 0.0, 0.0);
                            sp.setDeltaMovement(kb.x, 0.36, kb.z);
                            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                        }
                    }
                }
            }

            if (currentTick % 10 == 0) {
                vindicator.addEffect(new MobEffectInstance(MobEffects.SPEED, 35, 2, false, false));
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER,
                        vindicator.getX(), vindicator.getY() + 1.8, vindicator.getZ(),
                        1, 0.2, 0.2, 0.2, 0.0);
            }
        } else {
            BERSERKER_SALTO_ACTIVO.remove(vid);
        }
    }

    // --- EL NIGROMANTE DE LAS CRIPTAS (Nivel 5) ---
    public static void evaluarNigromanteCriptas(Stray stray, ServerLevel level) {
        if (!CursosActivos.isNigromanteCriptas()) return;
        if (stray.entityTags().contains("nigromante_evaluado")) return;
        stray.addTag("nigromante_evaluado");

        if (stray.entityTags().contains("mini_stray_cripta")) return;

        if (ThreadLocalRandom.current().nextFloat() < 0.25f) {
            configurarNigromanteCriptas(stray, level);
        }
    }

    public static void configurarNigromanteCriptas(Stray stray, ServerLevel level) {
        stray.addTag("nigromante_evaluado");
        stray.addTag("nigromante_criptas");
        if (stray instanceof NigromanteAccessor accessor) {
            accessor.ruleta$setNigromante(true);
        }
        if (stray.entityTags().contains("ruleta_stats_init")) return;
        stray.addTag("ruleta_stats_init");

        AttributeInstance hpAttr = stray.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(80.0);
            stray.setHealth(80.0f);
        }
        AttributeInstance scaleAttr = stray.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.25);
        }

        ItemStack tunic = new ItemStack(Items.LEATHER_CHESTPLATE);
        ItemStack hood = new ItemStack(Items.LEATHER_HELMET);
        ItemStack staff = new ItemStack(Items.BLUE_ICE);
        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.PROTECTION).ifPresent(h -> {
                tunic.enchant(h, 4);
                hood.enchant(h, 4);
            });
            reg.get(Enchantments.KNOCKBACK).ifPresent(h -> staff.enchant(h, 2));
        });

        stray.setItemSlot(EquipmentSlot.HEAD, hood);
        stray.setItemSlot(EquipmentSlot.CHEST, tunic);
        stray.setItemSlot(EquipmentSlot.MAINHAND, staff);
        stray.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.PACKED_ICE));
        stray.setDropChance(EquipmentSlot.HEAD, 0.02f);
        stray.setDropChance(EquipmentSlot.CHEST, 0.02f);
        stray.setDropChance(EquipmentSlot.MAINHAND, 0.05f);
        stray.setDropChance(EquipmentSlot.OFFHAND, 0.05f);
    }

    public static void procesarNigromanteCriptas(Stray nigromante, ServerLevel level, long currentTick) {
        Player target = level.getNearestPlayer(
                nigromante.getX(), nigromante.getY(), nigromante.getZ(),
                20.0,
                e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
        );
        if (target == null) return;
        nigromante.setTarget(target);

        // 1. Canaliza un rayo gélido continuo que convierte el suelo bajo los pies del jugador en hielo resbaladizo
        double sx = nigromante.getX();
        double sy = nigromante.getY() + 1.4;
        double sz = nigromante.getZ();
        double tx = target.getX();
        double ty = target.getY() + 0.5;
        double tz = target.getZ();
        double dx = tx - sx;
        double dy = ty - sy;
        double dz = tz - sz;
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (dist <= 18.0 && dist > 0.5 && nigromante.hasLineOfSight(target)) {
            int steps = Math.min(24, Math.max(5, (int) (dist * 1.6)));
            for (int i = 1; i <= steps; i++) {
                double t = (double) i / steps;
                level.sendParticles(
                        ParticleTypes.SNOWFLAKE,
                        sx + dx * t, sy + dy * t, sz + dz * t,
                        1, 0.02, 0.02, 0.02, 0.0
                );
            }
            target.setTicksFrozen(Math.max(target.getTicksFrozen(), 100));

            long expiraSuelo = currentTick + 90L;
            for (int ox = -1; ox <= 1; ox++) {
                for (int oz = -1; oz <= 1; oz++) {
                    BlockPos floorPos = target.blockPosition().below().offset(ox, 0, oz);
                    if (!level.isLoaded(floorPos)) continue;
                    colocarHieloTemporalNigromante(level, floorPos, Blocks.BLUE_ICE.defaultBlockState(), expiraSuelo, true);
                }
            }
        }

        // 2. Por debajo del 40% de vida, conjura un anillo temporal de pilares de hielo (4s) alrededor del jugador
        if (nigromante.getHealth() <= nigromante.getMaxHealth() * 0.40F && dist <= 20.0) {
            conjurarAnilloHieloNigromante(nigromante, target, level, currentTick);
        }

        // 3. Invoca periódicamente mini-strays congelados armados con hachas de piedra (cada 6 segundos = 120 ticks)
        if (currentTick % 120 == 0) {
            List<Stray> minions = level.getEntitiesOfClass(
                    Stray.class,
                    nigromante.getBoundingBox().inflate(16.0),
                    s -> s.isAlive() && s.entityTags().contains("mini_stray_cripta")
            );
            if (minions.size() < 4) {
                EntityType<?> strayType = getStrayType();
                if (strayType != null) {
                    level.playSound(null, nigromante.getX(), nigromante.getY(), nigromante.getZ(),
                            SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.4f, 0.75f);
                    for (int i = 0; i < 2; i++) {
                        Entity created = strayType.create(level, EntitySpawnReason.MOB_SUMMONED);
                        if (created instanceof Stray mini) {
                            double angle = (i == 0 ? 0.0 : Math.PI) + ThreadLocalRandom.current().nextDouble() * 0.8;
                            double mx = nigromante.getX() + Math.cos(angle) * 1.5;
                            double mz = nigromante.getZ() + Math.sin(angle) * 1.5;
                            mini.snapTo(mx, nigromante.getY(), mz, nigromante.getYRot(), 0.0f);
                            mini.addTag("nigromante_evaluado");
                            mini.addTag("mini_stray_cripta");

                            AttributeInstance scaleAttr = mini.getAttribute(Attributes.SCALE);
                            if (scaleAttr != null) {
                                scaleAttr.setBaseValue(0.55);
                            }
                            AttributeInstance speedAttr = mini.getAttribute(Attributes.MOVEMENT_SPEED);
                            if (speedAttr != null) {
                                speedAttr.setBaseValue(0.32);
                            }
                            mini.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_AXE));
                            mini.setDropChance(EquipmentSlot.MAINHAND, 0.0f);
                            mini.setTarget(target);
                            level.addFreshEntity(mini);
                            level.sendParticles(ParticleTypes.SNOWFLAKE, mx, nigromante.getY() + 0.6, mz, 20, 0.3, 0.4, 0.3, 0.05);
                        }
                    }
                }
            }
        }
    }

    // --- CREEPER FANTASMA (Nivel 5) ---
    public static void evaluarCreeperFantasma(Creeper creeper) {
        if (!CursosActivos.isCreeperFantasma()) return;
        if (creeper.entityTags().contains("creeper_fantasma_evaluado")) return;
        creeper.addTag("creeper_fantasma_evaluado");

        if (creeper.entityTags().contains("creeper_cosmico")
                || creeper.entityTags().contains("creeper_escondido")
                || creeper.entityTags().contains("mini_multicreeper")
                || creeper.entityTags().contains("creeper_antimateria")
                || creeper.entityTags().contains("creeper_termonuclear")) {
            return;
        }

        if (ThreadLocalRandom.current().nextFloat() < 0.20f) {
            configurarCreeperFantasma(creeper);
        }
    }

    public static void configurarCreeperFantasma(Creeper creeper) {
        creeper.addTag("creeper_fantasma_evaluado");
        creeper.addTag("creeper_fantasma");
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_FANTASMA);
        }
        creeper.setNoGravity(true);
        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            // Escala 1.03 detectada por CreeperRendererMixin y CreeperMixin para renderizado y faseo espectral
            scaleAttr.setBaseValue(1.03);
        }
    }

    public static void procesarCreeperFantasma(Creeper creeper, ServerLevel level, long currentTick) {
        if (!creeper.isNoGravity()) {
            creeper.setNoGravity(true);
        }
        creeper.resetFallDistance();

        if (currentTick % 6 == 0) {
            level.sendParticles(ParticleTypes.SOUL,
                    creeper.getX(), creeper.getY() + 0.9, creeper.getZ(),
                    2, 0.25, 0.45, 0.25, 0.01);
        }

        // Busca jugadores cercanos incluso a través de paredes para acecharlos como un Vex
        Player target = level.getNearestPlayer(
                creeper.getX(), creeper.getY(), creeper.getZ(),
                24.0,
                e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
        );

        double phase = (currentTick + creeper.getId() * 11L);
        double bobY = Math.sin(phase * 0.16) * 0.022;

        if (target != null) {
            if (creeper.getTarget() != target) {
                creeper.setTarget(target);
            }
            creeper.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());

            Vec3 desired = new Vec3(target.getX(), target.getY() + 0.25, target.getZ());
            Vec3 diff = desired.subtract(creeper.position());
            double dist = diff.length();

            // Si ya está encendiendo la mecha y ve al jugador, frena suavemente flotando frente a él
            if (creeper.getSwellDir() > 0 && dist < 3.2) {
                Vec3 slow = creeper.getDeltaMovement().scale(0.65);
                creeper.setDeltaMovement(slow.x, slow.y * 0.5 + bobY * 0.5, slow.z);
            } else if (dist > 0.2) {
                double flySpeed = dist > 6.0 ? 0.175 : 0.145;
                Vec3 targetVel = diff.normalize().scale(flySpeed).add(0.0, bobY, 0.0);
                creeper.setDeltaMovement(creeper.getDeltaMovement().lerp(targetVel, 0.30));
            }
        } else {
            // Patrulla flotante suave alrededor de su altura actual sin hundirse bajo el suelo
            double patrolAngle = phase * 0.035;
            double driftX = Math.cos(patrolAngle) * 0.045;
            double driftZ = Math.sin(patrolAngle) * 0.045;
            double vertAdjust = bobY;

            BlockPos below = BlockPos.containing(creeper.getX(), creeper.getY() - 0.35, creeper.getZ());
            if (!level.getBlockState(below).isAir()) {
                vertAdjust += 0.035;
            } else {
                BlockPos farBelow = BlockPos.containing(creeper.getX(), creeper.getY() - 3.5, creeper.getZ());
                if (level.getBlockState(farBelow).isAir()) {
                    vertAdjust -= 0.018;
                }
            }

            Vec3 idleVel = new Vec3(driftX, vertAdjust, driftZ);
            creeper.setDeltaMovement(creeper.getDeltaMovement().lerp(idleVel, 0.20));
        }
    }

    // --- CREEPER TERMONUCLEAR (Nivel 6) ---
    public static void configurarCreeperAtomico(Creeper creeper) {
        creeper.addTag("creeper_atomico");
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_ATOMICO);
            accessor.ruleta$setExplosionRadius(4);
            accessor.ruleta$setMaxSwell(24);
        }
        if (creeper.entityTags().contains("ruleta_stats_init")) return;
        creeper.addTag("ruleta_stats_init");
        AttributeInstance healthAttr = creeper.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(30.0);
            creeper.setHealth(30.0f);
        }
        AttributeInstance speedAttr = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.31);
        }
    }

    public static void detonarCreeperAtomico(Creeper creeper, ServerLevel level) {
        double x = creeper.getX();
        double y = creeper.getY() + 0.5;
        double z = creeper.getZ();
        level.explode(creeper, x, y, z, 4.2f, Level.ExplosionInteraction.MOB);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 36, 2.4, 1.5, 2.4, 0.08);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, 28, 2.0, 1.2, 2.0, 0.08);
        AreaEffectCloud cloud = new AreaEffectCloud(level, x, creeper.getY(), z);
        cloud.setOwner(creeper);
        cloud.setRadius(4.5f);
        cloud.setRadiusOnUse(-0.5f);
        cloud.setWaitTime(10);
        cloud.setDuration(140);
        cloud.setRadiusPerTick(-cloud.getRadius() / (float) cloud.getDuration());
        cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        cloud.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0));
        level.addFreshEntity(cloud);
    }

    public static void configurarGhastDemoniaco(Ghast ghast) {
        ghast.addTag("ghast_demoniaco");
        if (ghast instanceof GhastDemoniacoAccessor acc) {
            acc.ruleta$setGhastDemoniaco(true);
        }
        if (ghast.entityTags().contains("ruleta_stats_init")) return;
        ghast.addTag("ruleta_stats_init");
        AttributeInstance scaleAttr = ghast.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.4);
        }
        AttributeInstance healthAttr = ghast.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            healthAttr.setBaseValue(40.0);
            ghast.setHealth(40.0f);
        }
        AttributeInstance followAttr = ghast.getAttribute(Attributes.FOLLOW_RANGE);
        if (followAttr != null) {
            followAttr.setBaseValue(96.0);
        }
    }

    private static void intentarSpawnConejoConejismo(ServerLevel level, ServerPlayer player) {
        List<Rabbit> nearby = level.getEntitiesOfClass(Rabbit.class, player.getBoundingBox().inflate(32.0),
                r -> r.isAlive() && r.entityTags().contains("conejo_conejismo"));
        if (nearby.size() >= 3) return;
        var rng = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = 10.0 + rng.nextDouble() * 14.0;
            int bx = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
            int bz = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
            int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            BlockPos pos = new BlockPos(bx, by, bz);
            if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolidRender()) {
                EntityType<?> rabbitType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "rabbit")).orElse(null);
                Entity created = rabbitType != null ? rabbitType.create(level, EntitySpawnReason.EVENT) : null;
                if (created instanceof Rabbit rabbit) {
                    rabbit.snapTo(bx + 0.5, by, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                    rabbit.addTag("conejo_conejismo");
                    level.addFreshEntity(rabbit);
                }
                return;
            }
        }
    }

    private static void intentarSpawnCreeperAtomicoTecho(ServerLevel level, ServerPlayer player) {
        List<Creeper> nearby = level.getEntitiesOfClass(Creeper.class, player.getBoundingBox().inflate(48.0),
                c -> c.isAlive() && c.entityTags().contains("creeper_atomico"));
        if (nearby.size() >= 4) return;
        var rng = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 10; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = 12.0 + rng.nextDouble() * 18.0;
            int bx = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
            int bz = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
            for (int y = 128; y <= 132; y++) {
                BlockPos pos = new BlockPos(bx, y, bz);
                if (level.getBlockState(pos).isAir()
                        && level.getBlockState(pos.above()).isAir()
                        && level.getBlockState(pos.below()).isSolidRender()) {
                    EntityType<?> creeperType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "creeper")).orElse(null);
                    Entity created = creeperType != null ? creeperType.create(level, EntitySpawnReason.EVENT) : null;
                    if (created instanceof Creeper creeper) {
                        creeper.snapTo(bx + 0.5, y, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                        configurarCreeperAtomico(creeper);
                        level.addFreshEntity(creeper);
                    }
                    return;
                }
            }
        }
    }

    private static void spawnMobPlagaFungica(ServerLevel level, ServerPlayer player) {
        List<Monster> nearby = level.getEntitiesOfClass(Monster.class, player.getBoundingBox().inflate(40.0),
                Entity::isAlive);
        if (nearby.size() >= 10) return;
        var rng = ThreadLocalRandom.current();
        String[] opciones = {"zombie", "skeleton", "spider", "creeper", "enderman", "witch"};
        String elegido = opciones[rng.nextInt(opciones.length)];
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", elegido))
                .orElse(null);
        if (type == null) return;

        for (int attempt = 0; attempt < 10; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = 14.0 + rng.nextDouble() * 14.0;
            int bx = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
            int bz = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
            int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            BlockPos pos = new BlockPos(bx, by, bz);
            if (!level.getBiome(pos).is(Biomes.MUSHROOM_FIELDS)) continue;
            if (level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()
                    && level.getBlockState(pos.below()).isSolidRender()) {
                Entity created = type.create(level, EntitySpawnReason.EVENT);
                if (created instanceof Mob mob) {
                    mob.snapTo(bx + 0.5, by, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                    mob.addTag("plaga_fungica");
                    MobEffectInstance efecto = switch (rng.nextInt(5)) {
                        case 0 -> new MobEffectInstance(MobEffects.STRENGTH, Integer.MAX_VALUE, 4);
                        case 1 -> new MobEffectInstance(MobEffects.SPEED, Integer.MAX_VALUE, 2);
                        case 2 -> new MobEffectInstance(MobEffects.INVISIBILITY, Integer.MAX_VALUE, 0);
                        case 3 -> new MobEffectInstance(MobEffects.RESISTANCE, Integer.MAX_VALUE, 2);
                        default -> new MobEffectInstance(MobEffects.REGENERATION, Integer.MAX_VALUE, 1);
                    };
                    mob.addEffect(efecto);
                    level.addFreshEntity(mob);
                }
                return;
            }
        }
    }

    private static void intentarSpawnImpuestoDeSangre(ServerLevel level, ServerPlayer player, long currentTick) {
        List<Villager> cercanos = level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(32.0), Entity::isAlive);
        if (cercanos.size() < 4) return;
        for (Villager centro : cercanos) {
            List<Villager> grupo = level.getEntitiesOfClass(Villager.class, centro.getBoundingBox().inflate(24.0),
                    v -> v.isAlive() && v.distanceToSqr(centro) <= 24.0 * 24.0);
            if (grupo.size() < 4) continue;

            List<Mob> patrullaActiva = level.getEntitiesOfClass(Mob.class, centro.getBoundingBox().inflate(48.0),
                    m -> m.isAlive() && m.entityTags().contains("impuesto_sangre"));
            if (!patrullaActiva.isEmpty()) return;

            BlockPos key = new BlockPos(
                    Math.floorDiv(centro.getBlockX(), 32),
                    0,
                    Math.floorDiv(centro.getBlockZ(), 32)
            );
            long last = ULTIMO_IMPUESTO_SANGRE.getOrDefault(key, -4000L);
            if (currentTick - last < 3600L) continue;

            var rng = ThreadLocalRandom.current();
            for (int attempt = 0; attempt < 12; attempt++) {
                double ang = rng.nextDouble() * Math.PI * 2.0;
                double dist = 20.0 + rng.nextDouble() * 10.0;
                int bx = (int) Math.floor(centro.getX() + Math.cos(ang) * dist);
                int bz = (int) Math.floor(centro.getZ() + Math.sin(ang) * dist);
                int by = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
                BlockPos spawnPos = new BlockPos(bx, by, bz);
                if (!level.getBlockState(spawnPos).isAir() || !level.getBlockState(spawnPos.below()).isSolidRender()) {
                    continue;
                }
                ULTIMO_IMPUESTO_SANGRE.put(key, currentTick);
                EntityType<?> pillagerType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "pillager")).orElse(null);
                EntityType<?> illusionerType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "illusioner")).orElse(null);
                EntityType<?> ravagerType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "ravager")).orElse(null);
                for (int i = 0; i < 3; i++) {
                    Entity ep = pillagerType != null ? pillagerType.create(level, EntitySpawnReason.PATROL) : null;
                    if (ep instanceof Pillager pillager) {
                        pillager.snapTo(bx + 0.5 + (i - 1) * 1.2, by, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                        pillager.addTag("impuesto_sangre");
                        equiparEscopetaPillager(pillager, level);
                        pillager.setTarget(centro);
                        level.addFreshEntity(pillager);
                    }
                }
                Entity ei = illusionerType != null ? illusionerType.create(level, EntitySpawnReason.PATROL) : null;
                if (ei instanceof Illusioner illusioner) {
                    illusioner.snapTo(bx + 0.5, by, bz + 1.5, rng.nextFloat() * 360.0f, 0.0f);
                    illusioner.addTag("impuesto_sangre");
                    illusioner.setTarget(centro);
                    level.addFreshEntity(illusioner);
                }
                Entity er = ravagerType != null ? ravagerType.create(level, EntitySpawnReason.PATROL) : null;
                if (er instanceof Ravager ravager) {
                    ravager.snapTo(bx + 1.5, by, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                    ravager.addTag("impuesto_sangre");
                    ravager.setTarget(centro);
                    level.addFreshEntity(ravager);
                }
                level.playSound(null, centro.getX(), centro.getY(), centro.getZ(),
                        SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 2.5f, 0.9f);
                for (ServerPlayer sp : level.players()) {
                    if (sp.distanceToSqr(centro) <= 64.0 * 64.0) {
                        sp.sendOverlayMessage(Component.literal("§4§l⚔ ¡Impuesto de Sangre! Una patrulla asalta a los aldeanos cercanos."));
                    }
                }
                return;
            }
        }
    }

    private static void intentarSpawnGhastDemoniaco(ServerLevel level, ServerPlayer player) {
        List<Ghast> nearby = level.getEntitiesOfClass(Ghast.class, player.getBoundingBox().inflate(96.0),
                g -> g.isAlive() && g.entityTags().contains("ghast_demoniaco"));
        if (nearby.size() >= 3) return;
        var rng = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 8; attempt++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double dist = 28.0 + rng.nextDouble() * 36.0;
            int bx = (int) Math.floor(player.getX() + Math.cos(ang) * dist);
            int bz = (int) Math.floor(player.getZ() + Math.sin(ang) * dist);
            int by = 115 + rng.nextInt(52);
            int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            if (by < surfaceY + 18) {
                continue;
            }
            BlockPos pos = new BlockPos(bx, by, bz);
            if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above(3)).isAir()) {
                EntityType<?> ghastType = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath("minecraft", "ghast")).orElse(null);
                Entity created = ghastType != null ? ghastType.create(level, EntitySpawnReason.EVENT) : null;
                if (created instanceof Ghast ghast) {
                    ghast.snapTo(bx + 0.5, by, bz + 0.5, rng.nextFloat() * 360.0f, 0.0f);
                    configurarGhastDemoniaco(ghast);
                    level.addFreshEntity(ghast);
                }
                return;
            }
        }
    }

    public static void evaluarCreeperTermonuclear(Creeper creeper) {
        if (!CursosActivos.isCreeperTermonuclear()) return;
        if (creeper.entityTags().contains("creeper_termonuclear_evaluado")) return;
        creeper.addTag("creeper_termonuclear_evaluado");

        if (creeper.entityTags().contains("creeper_cosmico")
                || creeper.entityTags().contains("creeper_escondido")
                || creeper.entityTags().contains("mini_multicreeper")
                || creeper.entityTags().contains("creeper_antimateria")
                || creeper.entityTags().contains("creeper_fantasma")) {
            return;
        }

        if (ThreadLocalRandom.current().nextFloat() < 0.12f) {
            configurarCreeperTermonuclear(creeper);
        }
    }

    public static void configurarCreeperTermonuclear(Creeper creeper) {
        creeper.addTag("creeper_termonuclear_evaluado");
        creeper.addTag("creeper_termonuclear");
        int tempActual = TEMPERATURA_CREEPER_TERMONUCLEAR.computeIfAbsent(creeper.getUUID(), k -> 0);

        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_TERMONUCLEAR);
            accessor.ruleta$setTemperaturaTermonuclear(tempActual);
            accessor.ruleta$setMaxSwell(Integer.MAX_VALUE);
        }
        if (creeper.entityTags().contains("ruleta_stats_init")) return;
        creeper.addTag("ruleta_stats_init");

        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            // Escala 1.22 detectada por CreeperRendererMixin para textura volcánica
            scaleAttr.setBaseValue(1.22);
        }
        AttributeInstance hpAttr = creeper.getAttribute(Attributes.MAX_HEALTH);
        if (hpAttr != null) {
            hpAttr.setBaseValue(60.0);
            creeper.setHealth(60.0f);
        }
        AttributeInstance armorAttr = creeper.getAttribute(Attributes.ARMOR);
        if (armorAttr != null) {
            armorAttr.setBaseValue(12.0);
        }
        AttributeInstance kbAttr = creeper.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(0.8);
        }
        creeper.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
    }

    public static void enfriarCreeperTermonuclear(Creeper creeper, ServerLevel level, int reduccion) {
        UUID id = creeper.getUUID();
        int actual = TEMPERATURA_CREEPER_TERMONUCLEAR.getOrDefault(id, 0);
        int nueva = Math.max(0, actual - reduccion);
        TEMPERATURA_CREEPER_TERMONUCLEAR.put(id, nueva);
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTemperaturaTermonuclear(nueva);
        }

        level.sendParticles(ParticleTypes.CLOUD, creeper.getX(), creeper.getY() + 1.0, creeper.getZ(), 20, 0.35, 0.5, 0.35, 0.05);
        level.sendParticles(ParticleTypes.SNOWFLAKE, creeper.getX(), creeper.getY() + 1.0, creeper.getZ(), 15, 0.35, 0.5, 0.35, 0.04);
        level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 1.2f, 1.1f);
    }

    public static void procesarCreeperTermonuclear(Creeper creeper, ServerLevel level, long currentTick) {
        UUID id = creeper.getUUID();
        int prevTemp = TEMPERATURA_CREEPER_TERMONUCLEAR.getOrDefault(id, 0);
        int temp = prevTemp;

        // Enfriamiento por contacto con agua, lluvia o proyectiles fríos cercanos
        if (creeper.isInWaterOrRain()) {
            enfriarCreeperTermonuclear(creeper, level, 12);
            return;
        }
        List<Snowball> snowballs = level.getEntitiesOfClass(Snowball.class, creeper.getBoundingBox().inflate(1.8), Entity::isAlive);
        if (!snowballs.isEmpty()) {
            for (Snowball sb : snowballs) {
                sb.discard();
            }
            enfriarCreeperTermonuclear(creeper, level, 35);
            return;
        }
        List<AbstractThrownPotion> potions = level.getEntitiesOfClass(AbstractThrownPotion.class, creeper.getBoundingBox().inflate(2.2), Entity::isAlive);
        if (!potions.isEmpty()) {
            enfriarCreeperTermonuclear(creeper, level, 45);
            return;
        }

        // Búsqueda de jugador objetivo
        LivingEntity target = creeper.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            target = level.getNearestPlayer(
                    creeper.getX(), creeper.getY(), creeper.getZ(),
                    24.0,
                    e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            if (target != null) {
                creeper.setTarget(target);
            }
        }

        // Mecánica de distanciamiento táctico:
        // Cerca (< 7 bloques): la caldera se calienta (+3 cada 5 ticks)
        // Muy cerca (< 3.5 bloques): sobrecalentamiento rápido (+5 cada 5 ticks)
        // Lejos (> 8 bloques): se enfría (-2 cada 5 ticks, o -3 si > 14 bloques)
        if (target != null) {
            double distSqr = creeper.distanceToSqr(target);
            if (distSqr <= 12.25) { // < 3.5 bloques
                temp = Math.min(100, temp + 5);
            } else if (distSqr <= 49.0) { // < 7.0 bloques
                temp = Math.min(100, temp + 3);
            } else if (distSqr > 196.0) { // > 14 bloques
                temp = Math.max(0, temp - 3);
            } else { // 7 a 14 bloques
                temp = Math.max(0, temp - 2);
            }
        } else {
            temp = Math.max(0, temp - 2);
        }
        TEMPERATURA_CREEPER_TERMONUCLEAR.put(id, temp);
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTemperaturaTermonuclear(temp);
        }

        double bellyX = creeper.getX();
        double bellyY = creeper.getY() + 0.65;
        if (temp >= 70) {
            level.sendParticles(ParticleTypes.FLAME, bellyX, creeper.getY() + 1.85, creeper.getZ(), 6, 0.35, 0.25, 0.35, 0.06);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, bellyX, creeper.getY() + 1.95, creeper.getZ(), 3, 0.25, 0.15, 0.25, 0.04);
        }
        if (temp >= 85 && currentTick % 10 == 0) {
            float pitch = 1.0F + ((temp - 85) / 15.0F) * 0.9F;
            level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                    SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 1.3F, pitch);
            level.sendParticles(ParticleTypes.LAVA, bellyX, creeper.getY() + 1.2, creeper.getZ(), 5, 0.4, 0.4, 0.4, 0.08);
        }
        double bellyZ = creeper.getZ();
        double headY = creeper.getY() + 1.6;

        // Efecto visual brillante de carga en el estómago / caldera volcánica
        if (temp > 0 && temp < 35) {
            // Carga baja: brasas tenues en el estómago y humo leve en el cráter de la cabeza
            level.sendParticles(ParticleTypes.SMALL_FLAME, bellyX, bellyY, bellyZ, 2, 0.12, 0.15, 0.12, 0.01);
            if (currentTick % 10 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, bellyX, headY, bellyZ, 1, 0.08, 0.1, 0.08, 0.02);
            }
        } else if (temp >= 35 && temp < 70) {
            // Carga media: núcleo del estómago ardiendo al rojo vivo, gotas de magma y humo denso
            level.sendParticles(ParticleTypes.FLAME, bellyX, bellyY, bellyZ, 5, 0.18, 0.2, 0.18, 0.02);
            level.sendParticles(ParticleTypes.LAVA, bellyX, bellyY, bellyZ, 1, 0.12, 0.15, 0.12, 0.02);
            if (currentTick % 6 == 0) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, bellyX, headY, bellyZ, 2, 0.1, 0.15, 0.1, 0.03);
                level.playSound(null, bellyX, bellyY, bellyZ, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.HOSTILE, 0.8f, 1.2f);
            }
        } else if (temp >= 70 && temp < 100) {
            // Carga crítica (>70%): sobrecalentamiento volcánico, columna de humo y quemadura en 4 bloques
            level.sendParticles(ParticleTypes.FLAME, bellyX, bellyY, bellyZ, 14, 0.22, 0.28, 0.22, 0.04);
            level.sendParticles(ParticleTypes.LAVA, bellyX, bellyY, bellyZ, 4, 0.2, 0.25, 0.2, 0.03);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, bellyX, headY, bellyZ, 3, 0.1, 0.2, 0.1, 0.05);

            if (prevTemp < 70) {
                level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                        SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.8f, 1.6f);
            }
            if (currentTick % 10 == 0) {
                float pitch = 0.6f + ((temp - 70) / 30.0f) * 1.1f;
                level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                        SoundEvents.BLAZE_BURN, SoundSource.HOSTILE, 1.3f, 0.55f);
                level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                        SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.HOSTILE, 1.1f, pitch);
            }

            List<Player> burnedPlayers = level.getEntitiesOfClass(
                    Player.class,
                    creeper.getBoundingBox().inflate(4.0),
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(creeper) <= 16.0
            );
            for (Player p : burnedPlayers) {
                p.igniteForTicks(60);
                p.hurtServer(level, level.damageSources().onFire(), 2.0f);
            }
        }

        // Solamente explota al cargarse al 100%: MEGA EXPLOSIÓN VOLCÁNICA
        if (temp >= 100) {
            TEMPERATURA_CREEPER_TERMONUCLEAR.remove(id);
            double cx = creeper.getX();
            double cy = creeper.getY() + 0.5;
            double cz = creeper.getZ();
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, cx, cy, cz, 5, 2.0, 2.0, 2.0, 0.0);
            level.sendParticles(ParticleTypes.LAVA, cx, cy, cz, 120, 3.0, 2.5, 3.0, 0.35);
            level.playSound(null, cx, cy, cz, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3.0f, 0.5f);
            level.explode(creeper, cx, cy, cz, 9.0f, true, Level.ExplosionInteraction.MOB);
            creeper.discard();
        }
    }

    // --- CREEPER AVISPÓN (Nivel 3) ---
    public static void evaluarCreeperAvispon(Creeper creeper) {
        if (!CursosActivos.isCreeperAvispon()) return;
        if (creeper.entityTags().contains("creeper_avispon_evaluado")) return;
        creeper.addTag("creeper_avispon_evaluado");

        if (creeper.entityTags().contains("creeper_cosmico")
                || creeper.entityTags().contains("creeper_escondido")
                || creeper.entityTags().contains("mini_multicreeper")
                || creeper.entityTags().contains("creeper_antimateria")
                || creeper.entityTags().contains("creeper_fantasma")
                || creeper.entityTags().contains("creeper_termonuclear")) {
            return;
        }

        // 20% de probabilidad al aparecer en el Overworld
        if (creeper.level().dimension().equals(Level.OVERWORLD) && ThreadLocalRandom.current().nextFloat() < 0.20f) {
            configurarCreeperAvispon(creeper);
        }
    }

    public static void configurarCreeperAvispon(Creeper creeper) {
        creeper.addTag("creeper_avispon_evaluado");
        creeper.addTag("creeper_avispon");
        if (creeper instanceof CreeperCustomAccessor accessor) {
            accessor.ruleta$setTipoCreeper(CreeperCustomAccessor.TIPO_AVISPON);
        }

        // Tamaño de una abeja bebé (escala 0.28)
        AttributeInstance scaleAttr = creeper.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(0.28);
        }
        AttributeInstance speedAttr = creeper.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.35);
        }
        AttributeInstance maxHealth = creeper.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(10.0);
        }
        creeper.setHealth(10.0f);
        creeper.setNoGravity(true);
    }

    public static void procesarCreeperAvispon(Creeper creeper, ServerLevel level, long currentTick) {
        if (!creeper.isAlive() || creeper.isRemoved()) {
            detenerSonidoCreeperAvispon(creeper, level);
            return;
        }

        // Mantener vuelo sin gravedad
        if (!creeper.isNoGravity()) {
            creeper.setNoGravity(true);
        }

        // Sonido de zumbido agudo tipo abeja
        if (currentTick % 20 == 0) {
            level.playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(),
                    SoundEvents.BEE_LOOP, SoundSource.HOSTILE, 1.1f, 1.7f);
        }

        // Buscar jugador más cercano en un radio de 20 bloques
        Player target = level.getNearestPlayer(creeper, 20.0);
        if (target != null && target.isAlive() && !target.isCreative() && !target.isSpectator()) {
            double targetX = target.getX();
            double targetY = target.getY() + target.getEyeHeight() * 0.7;
            double targetZ = target.getZ();

            Vec3 diff = new Vec3(targetX - creeper.getX(), targetY - creeper.getY(), targetZ - creeper.getZ());
            double dist = diff.length();

            // Revoloteo sinusoidal
            double bob = Math.sin((currentTick + creeper.getId() * 11) * 0.35) * 0.06;
            Vec3 dir = dist > 0.1 ? diff.normalize() : Vec3.ZERO;
            double flySpeed = 0.22;
            creeper.setDeltaMovement(new Vec3(dir.x * flySpeed, dir.y * flySpeed + bob, dir.z * flySpeed));

            // Mirar hacia el objetivo
            creeper.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());

            // Si está muy cerca, encender mecha
            if (dist <= 2.2) {
                creeper.ignite();
            }
        } else {
            // Vuelo suave de patrulla
            double idleBob = Math.sin((currentTick + creeper.getId() * 13) * 0.25) * 0.04;
            Vec3 currentMotion = creeper.getDeltaMovement();
            creeper.setDeltaMovement(new Vec3(currentMotion.x * 0.8, idleBob, currentMotion.z * 0.8));
        }
    }

    public static void detenerSonidoCreeperAvispon(Entity creeper, Level level) {
        if (level instanceof ServerLevel sl && sl.getServer() != null) {
            sl.getServer().getPlayerList().broadcast(
                    null,
                    creeper.getX(),
                    creeper.getY(),
                    creeper.getZ(),
                    48.0,
                    sl.dimension(),
                    new ClientboundStopSoundPacket(SoundEvents.BEE_LOOP.location(), SoundSource.HOSTILE)
            );
        }
    }

    public static void detonarCreeperAvispon(Creeper creeper, ServerLevel level) {
        detenerSonidoCreeperAvispon(creeper, level);
        double cx = creeper.getX();
        double cy = creeper.getY() + 0.2;
        double cz = creeper.getZ();

        // Efectos visuales y de sonido: Cero rotura de bloques
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, cx, cy, cz, 1, 0.0, 0.0, 0.0, 0.0);
        level.sendParticles(ParticleTypes.POOF, cx, cy, cz, 20, 0.35, 0.35, 0.35, 0.05);
        level.playSound(null, cx, cy, cz, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 1.4f);

        // Mismo radio que un creeper vanilla (6.0 bloques de distancia de explosión)
        // Inflige 2/3 del daño vanilla en el epicentro (~45.0f * 2/3 = 30.0f) escalando con la distancia
        AABB box = creeper.getBoundingBox().inflate(6.0);
        List<LivingEntity> victimas = level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && e != creeper);
        for (LivingEntity victima : victimas) {
            double dist = victima.distanceTo(creeper);
            if (dist <= 6.0) {
                float factor = (float) (1.0 - (dist / 6.0));
                float damage = factor * 30.0f;
                if (damage > 0.5f) {
                    victima.hurtServer(level, level.damageSources().explosion(creeper, creeper), damage);
                    Vec3 empuje = victima.position().subtract(creeper.position()).normalize();
                    victima.push(empuje.x * factor * 0.8, factor * 0.35 + 0.1, empuje.z * factor * 0.8);
                }
            }
        }
    }

    private static void intentarSpawnearBreezeDia(ServerLevel level, ServerPlayer player, EntityType<?> breezeType) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < 15; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double dist = 18.0 + rng.nextDouble() * 18.0;
            int sx = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int sz = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
            BlockPos col = new BlockPos(sx, player.blockPosition().getY(), sz);
            if (!level.isLoaded(col)) continue;

            BlockPos spawnPos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, col);
            BlockPos floorPos = spawnPos.below();
            if (!level.isLoaded(floorPos) || !level.isLoaded(spawnPos)) continue;

            BlockState floorState = level.getBlockState(floorPos);
            if (!floorState.isFaceSturdy(level, floorPos, Direction.UP) || !floorState.getFluidState().isEmpty()) continue;

            BlockState spawnState = level.getBlockState(spawnPos);
            if (!spawnState.getCollisionShape(level, spawnPos).isEmpty() || !spawnState.getFluidState().isEmpty()) continue;

            double x = spawnPos.getX() + 0.5;
            double y = spawnPos.getY();
            double z = spawnPos.getZ() + 0.5;
            AABB box = new AABB(x - 0.4, y, z - 0.4, x + 0.4, y + 1.8, z + 0.4);
            if (level.noCollision(box)) {
                Entity entity = breezeType.create(level, EntitySpawnReason.NATURAL);
                if (entity instanceof Breeze breeze) {
                    breeze.snapTo(x, y, z, rng.nextFloat() * 360.0f, 0.0f);
                    breeze.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, player);
                    level.addFreshEntity(breeze);
                    return;
                }
            }
        }
    }

    private static void intentarSpawnearHombreRoca(ServerLevel level, ServerPlayer player) {
        for (int intento = 0; intento < 6; intento++) {
            double angulo = level.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = 16.0 + level.getRandom().nextDouble() * 14.0;
            int x = (int) Math.floor(player.getX() + Math.cos(angulo) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(angulo) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos spawnPos = new BlockPos(x, y, z);
            BlockPos below = spawnPos.below();
            if (level.getBlockState(below).isSolid()
                    && level.getBlockState(spawnPos).isAir()
                    && level.getBlockState(spawnPos.above()).isAir()
                    && level.getBlockState(spawnPos.above(2)).isAir()) {
                HombreRocaEntity hr = HOMBRE_ROCA.create(level, EntitySpawnReason.EVENT);
                if (hr != null) {
                    hr.setPos(x + 0.5, y, z + 0.5);
                    hr.setTarget(player);
                    level.addFreshEntity(hr);
                    return;
                }
            }
        }
    }

    private static void intentarSpawnearFrogzilla(ServerLevel level, ServerPlayer player) {
        for (int intento = 0; intento < 6; intento++) {
            double angulo = level.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = 18.0 + level.getRandom().nextDouble() * 14.0;
            int x = (int) Math.floor(player.getX() + Math.cos(angulo) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(angulo) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos spawnPos = new BlockPos(x, y, z);
            BlockPos below = spawnPos.below();
            if (level.getBlockState(below).isSolid()
                    && level.getBlockState(spawnPos).isAir()
                    && level.getBlockState(spawnPos.above()).isAir()
                    && level.getBlockState(spawnPos.above(2)).isAir()) {
                FrogzillaEntity fz = FROGZILLA.create(level, EntitySpawnReason.EVENT);
                if (fz != null) {
                    fz.setPos(x + 0.5, y, z + 0.5);
                    fz.setTarget(player);
                    level.addFreshEntity(fz);
                    return;
                }
            }
        }
    }

    // --- TRAVESURAS RÁNICAS (Nivel 4) ---
    private static final class RanaAtaqueEstado {
        final ServerLevel level;
        final int frogId;
        final UUID objetivoInicial;
        Vec3 dir;
        float yaw;
        double length = 0.0;
        int ticks = 0;
        boolean impacted = false;

        RanaAtaqueEstado(ServerLevel level, int frogId, UUID objetivoInicial, Vec3 dir, float yaw) {
            this.level = level;
            this.frogId = frogId;
            this.objetivoInicial = objetivoInicial;
            this.dir = dir;
            this.yaw = yaw;
        }
    }

    private static final Map<Integer, Long> ranaTraviesaCooldowns = new HashMap<>();
    private static final Map<Integer, RanaAtaqueEstado> ranaTraviesaAtaques = new HashMap<>();
    private static final Map<UUID, Float> ultimoAnguloCamaraRana = new HashMap<>();
    private static final float[] ANGULOS_CAMARA_RANA = new float[] { 90.0F, 180.0F, -90.0F };

    private static void limpiarEstadoEnMemoria() {
        CursosActivos.limpiar();
        CatalogoCastigos.reiniciar();
        MomentoOguhServerManager.limpiarEstadoEnMemoria();
        BunkerOguhManager.limpiarEstadoEnMemoria();
        CalizSangreManager.limpiarEstadoEnMemoria();
        TornadosAbismoManager.limpiarEstadoEnMemoria();
        MomentoLugoServerManager.limpiarEstadoEnMemoria();
        MomentoLugoSavedData.limpiarMemoria();
        ControlledSpectatorServerManager.limpiarEstadoEnMemoria();
        CarceleroCadenasEntity.limpiarEncadenados();
        AntiRelogManager.limpiarMemoria();
        limpiarBossBars();
        proximoTickGiroAutomaticoPermitido = 0L;
        TICKS_EXPOSICION_NIEVE.clear();
        TICKS_INSOLACION_DESIERTO.clear();
        ULTIMA_EXPLOSION_MINERIA.clear();
        TICKS_OSCURIDAD_PARANOIA.clear();
        ULTIMA_PARANOIA_NOTIFICACION.clear();
        ULTIMA_ONDA_PHANTOM_ALFA.clear();
        TICKS_AVISO_RAYO.clear();
        RAYOS_IMPACTADOS.clear();
        BLOQUEO_ESCUDO_BLEAZE.clear();
        ULTIMO_AVISO_ESCUDO_BLEAZE.clear();
        BLOQUEO_ELYTRA_CIELO_HOSTIL.clear();
        HISTORIAL_COHETES_CIELO_HOSTIL.clear();
        JUGADORES_SUELO_PREVIO.clear();
        DESESTABILIZACION_HOGLIN_EXPIRY.clear();
        COLOSAL_SUELO_PREVIO.clear();
        TEMPERATURA_CREEPER_TERMONUCLEAR.clear();
        ESQUELETO_ARCO_ORIGINAL.clear();
        ESQUELETO_EVALUADO_MELEE.clear();
        ULTIMA_INVOCACION_BRUJA.clear();
        RAPTOS_PHANTOM.clear();
        ARRASTRES_PYKETE.clear();
        ULTIMO_GRITO_ENDERMAN.clear();
        ULTIMO_PARPADEO_SOMBRA.clear();
        ULTIMO_GRITO_PRIMAL_JUGADOR.clear();
        SOMBRA_TARGET_SYNC_JUGADOR.clear();
        SOMBRA_SILENCIO_SYNC_JUGADOR.clear();
        ULTIMO_PULSO_SOMBRA_JUGADOR.clear();
        COFRES_MIMIC_EVALUADOS.clear();
        CORDURA_JUGADOR.clear();
        ULTIMA_BAJADA_CORDURA.clear();
        ULTIMO_SONIDO_CORDURA.clear();
        ULTIMA_ALUCINACION_CORDURA.clear();
        VORTICES_ANTIMATERIA.clear();
        ranaTraviesaCooldowns.clear();
        ranaTraviesaAtaques.clear();
        ultimoAnguloCamaraRana.clear();
        colosoSlamCooldowns.clear();
        colosoSlamWindups.clear();
        colosoAntiTowerCooldowns.clear();
        COLOSO_SEGUNDO_PULSO.clear();
        ESCUDO_REFLEJANTE_BRUJA.clear();
        ULTIMO_AURA_BRUJA_REFLEJANTE.clear();
        ULTIMO_PISOTON_RAVAGER.clear();
        ULTIMO_CHILLIDO_MURCIELAGO.clear();
        SLIME_GIGANTE_EN_AIRE.clear();
        ULTIMA_ONDA_SLIME_GIGANTE.clear();
        BARCOS_ACIDOS_SEGUNDOS.clear();
        ULTIMO_GIRO_VERDUGO.clear();
        VERDUGO_GIRO_WINDUP.clear();
        ULTIMO_ANILLO_NIGROMANTE.clear();
        ULTIMO_PARPADEO_ENDERMITE.clear();
        ULTIMO_SALTO_BERSERKER.clear();
        BERSERKER_SALTO_ACTIVO.clear();
        ULTIMO_IMPUESTO_SANGRE.clear();
        HIELO_TEMPORAL_NIGROMANTE.clear();
        EVOKER_TOTEM_CHUNK_COOLDOWN.clear();
        DESCANSO_PESADILLAS.clear();
        TICKS_CAMA_PESADILLAS.clear();
        AVISO_50_PESADILLAS.clear();
        AVISO_0_PESADILLAS.clear();
        COOLDOWN_OLEADA_PESADILLAS.clear();
        BLOQUEO_SPRINT_SOMNIFERO.clear();
        ParasitoSculkEntity.limpiarEstadoEnMemoria();
        RITUALES_REVIVIR_ACTIVOS.clear();
    }

    private static boolean esBloqueContenedorOEspecial(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.hasBlockEntity() || level.getBlockEntity(pos) != null) return true;
        if (state.getBlock() instanceof net.minecraft.world.level.block.EntityBlock) return true;
        if (state.getDestroySpeed(level, pos) < 0.0F) return true;
        return state.is(Blocks.BEDROCK)
                || state.is(BlockTags.DRAGON_IMMUNE)
                || state.is(BlockTags.WITHER_IMMUNE)
                || state.is(BlockTags.SHULKER_BOXES)
                || state.is(BlockTags.DOORS)
                || state.is(BlockTags.TRAPDOORS)
                || state.is(BlockTags.BEDS)
                || state.is(BlockTags.PORTALS)
                || state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST)
                || state.is(Blocks.ENDER_CHEST)
                || state.is(Blocks.BARREL)
                || state.is(Blocks.HOPPER)
                || state.is(Blocks.DISPENSER)
                || state.is(Blocks.DROPPER)
                || state.is(Blocks.SPAWNER)
                || state.is(Blocks.TRIAL_SPAWNER)
                || state.is(Blocks.VAULT);
    }

    private static boolean colocarHieloTemporalNigromante(
            ServerLevel level,
            BlockPos pos,
            BlockState iceState,
            long expiryTick,
            boolean requiereSueloSolido
    ) {
        BlockPos immPos = pos.immutable();
        net.minecraft.core.GlobalPos gp = net.minecraft.core.GlobalPos.of(level.dimension(), immPos);
        BlockState current = level.getBlockState(immPos);

        HieloTemporal existing = HIELO_TEMPORAL_NIGROMANTE.get(gp);
        if (existing != null) {
            if (current.is(Blocks.BLUE_ICE) || current.is(Blocks.PACKED_ICE)) {
                HIELO_TEMPORAL_NIGROMANTE.put(gp, new HieloTemporal(
                        existing.level(),
                        immPos,
                        existing.prevState(),
                        Math.max(existing.expiryTick(), expiryTick)
                ));
                return false;
            } else {
                HIELO_TEMPORAL_NIGROMANTE.remove(gp);
            }
        }

        if (esBloqueContenedorOEspecial(level, immPos, current)) {
            return false;
        }
        if (current.is(Blocks.BLUE_ICE) || current.is(Blocks.PACKED_ICE) || current.is(Blocks.ICE) || current.is(Blocks.FROSTED_ICE)) {
            return false;
        }
        if (requiereSueloSolido) {
            if (current.isAir() || !current.isFaceSturdy(level, immPos, Direction.UP)) {
                return false;
            }
        } else {
            if (!current.isAir() && !current.canBeReplaced()) {
                return false;
            }
        }

        level.setBlock(immPos, iceState, Block.UPDATE_ALL);
        HIELO_TEMPORAL_NIGROMANTE.put(gp, new HieloTemporal(level, immPos, current, expiryTick));
        return true;
    }

    private static void restaurarTodoHieloTemporal() {
        for (HieloTemporal ht : HIELO_TEMPORAL_NIGROMANTE.values()) {
            if (ht.level().isLoaded(ht.pos())) {
                BlockState st = ht.level().getBlockState(ht.pos());
                if (st.is(Blocks.PACKED_ICE) || st.is(Blocks.BLUE_ICE)) {
                    BlockState restore = (ht.prevState().is(Blocks.PACKED_ICE) || ht.prevState().is(Blocks.BLUE_ICE))
                            ? Blocks.AIR.defaultBlockState() : ht.prevState();
                    ht.level().setBlock(ht.pos(), restore, Block.UPDATE_ALL);
                }
            }
        }
        HIELO_TEMPORAL_NIGROMANTE.clear();
    }

    private static void conjurarAnilloHieloNigromante(Stray nigromante, Player target, ServerLevel level, long currentTick) {
        long lastRing = ULTIMO_ANILLO_NIGROMANTE.getOrDefault(nigromante.getUUID(), -400L);
        if (currentTick - lastRing < 180L) return;
        ULTIMO_ANILLO_NIGROMANTE.put(nigromante.getUUID(), currentTick);

        BlockPos center = target.blockPosition();
        long expira = currentTick + 80L;
        int[][] offsets = {
                {2, 0}, {-2, 0}, {0, 2}, {0, -2},
                {2, 1}, {2, -1}, {-2, 1}, {-2, -1},
                {1, 2}, {-1, 2}, {1, -2}, {-1, -2}
        };
        int colocados = 0;
        for (int[] off : offsets) {
            BlockPos baseCol = center.offset(off[0], 0, off[1]);
            BlockPos groundBase = null;
            for (int dy = 1; dy >= -2; dy--) {
                BlockPos cand = baseCol.offset(0, dy, 0);
                BlockState below = level.getBlockState(cand.below());
                BlockState cur = level.getBlockState(cand);
                if (level.isLoaded(cand) && !below.isAir() && below.isSolid()
                        && (cur.isAir() || cur.canBeReplaced())
                        && !esBloqueContenedorOEspecial(level, cand, cur)) {
                    groundBase = cand;
                    break;
                }
            }
            if (groundBase == null) continue;
            for (int h = 0; h < 3; h++) {
                BlockPos bp = groundBase.above(h);
                if (!level.isLoaded(bp)) continue;
                BlockState iceBlock = (h == 2) ? Blocks.BLUE_ICE.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState();
                if (colocarHieloTemporalNigromante(level, bp, iceBlock, expira, false)) {
                    colocados++;
                }
            }
        }
        if (colocados > 0) {
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.GLASS_PLACE, SoundSource.HOSTILE, 1.8f, 0.6f);
            level.playSound(null, target.getX(), target.getY(), target.getZ(),
                    SoundEvents.EVOKER_CAST_SPELL, SoundSource.HOSTILE, 1.5f, 1.35f);
            level.sendParticles(ParticleTypes.SNOWFLAKE, target.getX(), target.getY() + 1.2, target.getZ(), 48, 2.2, 1.2, 2.2, 0.06);
        }
    }

    public static boolean tieneEscudoReflejante(LivingEntity entity, ServerLevel level) {
        UUID witchId = ESCUDO_REFLEJANTE_BRUJA.get(entity.getUUID());
        if (witchId == null) return false;
        Entity witchEnt = level.getEntity(witchId);
        if (witchEnt instanceof Witch witch && witch.isAlive()) {
            return true;
        }
        ESCUDO_REFLEJANTE_BRUJA.remove(entity.getUUID());
        return false;
    }

    public static void emitirDestelloEscudoMagico(ServerLevel level, LivingEntity defender, Vec3 impactPos) {
        level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.4f, 1.35f);
        level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.35f, 1.35f);

        Vec3 center = new Vec3(defender.getX(), defender.getY() + defender.getBbHeight() * 0.52, defender.getZ());
        Vec3 hitDir = impactPos.subtract(center);
        if (hitDir.lengthSqr() < 1.0E-4) {
            hitDir = defender.getViewVector(1.0F);
        } else {
            hitDir = hitDir.normalize();
        }

        int sourceWitchEntityId = -1;
        UUID wUuid = ESCUDO_REFLEJANTE_BRUJA.get(defender.getUUID());
        if (wUuid != null && level.getEntity(wUuid) instanceof Witch w && w.isAlive()) {
            sourceWitchEntityId = w.getId();
        }

        ImpactoEscudoPayload shieldImpact = new ImpactoEscudoPayload(
                defender.getId(),
                sourceWitchEntityId,
                (float) hitDir.x,
                (float) hitDir.y,
                (float) hitDir.z
        );
        OndaSueloPayload deflectWave = new OndaSueloPayload(
                level.dimension().identifier().toString(),
                defender.getX(), defender.getY(), defender.getZ(),
                0.45f, Math.max(1.75f, defender.getBbWidth() * 1.7f), 360, 0x18DCFF
        );
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(defender) <= 72.0 * 72.0) {
                ServerPlayNetworking.send(viewer, shieldImpact);
                ServerPlayNetworking.send(viewer, deflectWave);
            }
        }
    }

    private static void lanzarBrasasColoso(IronGolem golem, LivingEntity target, ServerLevel level) {
        double sx = golem.getX();
        double sy = golem.getY() + 2.1;
        double sz = golem.getZ();

        Vec3 baseHoriz;
        double targetGroundY;
        if (target != null && target.isAlive()) {
            Vec3 toTgt = new Vec3(target.getX() - sx, 0.0, target.getZ() - sz);
            baseHoriz = toTgt.lengthSqr() > 1.0E-4 ? toTgt.normalize() : golem.getViewVector(1.0F).multiply(1.0, 0.0, 1.0).normalize();
            targetGroundY = target.getY() + 0.35;
        } else {
            Vec3 v = golem.getViewVector(1.0F);
            baseHoriz = new Vec3(v.x, 0.0, v.z).lengthSqr() > 1.0E-4 ? new Vec3(v.x, 0.0, v.z).normalize() : new Vec3(1.0, 0.0, 0.0);
            targetGroundY = golem.getY() + 0.2;
        }

        double horizDist = (target != null) ? Math.max(4.0, Math.min(9.0, Math.sqrt((target.getX() - sx) * (target.getX() - sx) + (target.getZ() - sz) * (target.getZ() - sz)))) : 5.5;
        level.playSound(null, sx, sy, sz, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0f, 0.55f);
        level.sendParticles(ParticleTypes.LAVA, sx, sy, sz, 18, 0.6, 0.4, 0.6, 0.12);

        double[] fanDegs = {-28.0, 0.0, 28.0};
        for (double deg : fanDegs) {
            double rad = Math.toRadians(deg);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double rx = baseHoriz.x * cos - baseHoriz.z * sin;
            double rz = baseHoriz.x * sin + baseHoriz.z * cos;

            // Apuntar hacia el suelo en abanico frontal para que las 3 brasas estallen visiblemente en el campo de batalla
            double aimX = sx + rx * horizDist;
            double aimZ = sz + rz * horizDist;
            Vec3 dir = new Vec3(aimX - sx, targetGroundY - sy, aimZ - sz).normalize();

            net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball ember =
                    new net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball(level, golem, dir);
            ember.addTag("brasa_coloso");
            ember.setPos(sx + rx * 1.35, sy, sz + rz * 1.35);
            level.addFreshEntity(ember);
        }
    }

    private static void purgarMapasEntidadesMuertas(MinecraftServer server) {
        Set<Integer> idsVivos = new HashSet<>();
        Set<UUID> uuidsVivos = new HashSet<>();
        for (ServerLevel lvl : server.getAllLevels()) {
            for (Entity e : lvl.getAllEntities()) {
                if (e.isAlive()) {
                    idsVivos.add(e.getId());
                    uuidsVivos.add(e.getUUID());
                }
            }
        }
        colosoSlamCooldowns.keySet().retainAll(idsVivos);
        colosoSlamWindups.keySet().retainAll(idsVivos);
        colosoAntiTowerCooldowns.keySet().retainAll(idsVivos);
        COLOSO_SEGUNDO_PULSO.keySet().retainAll(idsVivos);
        BARCOS_ACIDOS_SEGUNDOS.keySet().retainAll(idsVivos);
        ESCUDO_REFLEJANTE_BRUJA.entrySet().removeIf(e -> !uuidsVivos.contains(e.getKey()) || !uuidsVivos.contains(e.getValue()));
        ULTIMO_AURA_BRUJA_REFLEJANTE.keySet().retainAll(uuidsVivos);
        ULTIMO_PISOTON_RAVAGER.keySet().retainAll(uuidsVivos);
        ULTIMO_CHILLIDO_MURCIELAGO.keySet().retainAll(uuidsVivos);
        SLIME_GIGANTE_EN_AIRE.keySet().retainAll(uuidsVivos);
        ULTIMA_ONDA_SLIME_GIGANTE.keySet().retainAll(uuidsVivos);
        ULTIMO_GIRO_VERDUGO.keySet().retainAll(uuidsVivos);
        VERDUGO_GIRO_WINDUP.keySet().retainAll(uuidsVivos);
        ULTIMO_ANILLO_NIGROMANTE.keySet().retainAll(uuidsVivos);
        ULTIMO_PARPADEO_ENDERMITE.keySet().retainAll(uuidsVivos);
        ULTIMO_SALTO_BERSERKER.keySet().retainAll(uuidsVivos);
        BERSERKER_SALTO_ACTIVO.keySet().retainAll(uuidsVivos);
        ULTIMA_INVOCACION_BRUJA.keySet().retainAll(uuidsVivos);
        ESQUELETO_ARCO_ORIGINAL.keySet().retainAll(uuidsVivos);
        ESQUELETO_EVALUADO_MELEE.retainAll(uuidsVivos);
        TEMPERATURA_CREEPER_TERMONUCLEAR.keySet().retainAll(uuidsVivos);
        COLOSAL_SUELO_PREVIO.keySet().retainAll(uuidsVivos);
        ULTIMO_GRITO_ENDERMAN.keySet().retainAll(uuidsVivos);
        ULTIMO_PARPADEO_SOMBRA.keySet().retainAll(uuidsVivos);
        ULTIMA_ONDA_PHANTOM_ALFA.keySet().retainAll(uuidsVivos);
    }

    private static boolean tieneLineaFisicaRana(ServerLevel level, Entity frog, Vec3 from, Vec3 to) {
        net.minecraft.world.phys.HitResult hit = level.clip(new net.minecraft.world.level.ClipContext(
                from, to,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE,
                frog));
        return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private static void intentarSpawnearRanaTraviesa(ServerLevel level, ServerPlayer player) {
        EntityType<?> frogType = BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.fromNamespaceAndPath("minecraft", "frog"))
                .orElse(null);
        if (frogType == null) return;

        for (int intento = 0; intento < 6; intento++) {
            double angulo = level.getRandom().nextDouble() * Math.PI * 2.0;
            double dist = 10.0 + level.getRandom().nextDouble() * 10.0;
            int x = (int) Math.floor(player.getX() + Math.cos(angulo) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(angulo) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos spawnPos = new BlockPos(x, y, z);
            if (level.getBlockState(spawnPos.below()).isSolid()
                    && level.getBlockState(spawnPos).isAir()) {
                Entity created = frogType.create(level, EntitySpawnReason.EVENT);
                if (created instanceof net.minecraft.world.entity.animal.frog.Frog frog) {
                    frog.setPos(x + 0.5, y, z + 0.5);
                    level.addFreshEntity(frog);
                    return;
                }
            }
        }
    }

    private static void actualizarAtaquesRanasTraviesas(MinecraftServer server, long currentTick) {
        if (ranaTraviesaAtaques.isEmpty()) return;

        Iterator<Map.Entry<Integer, RanaAtaqueEstado>> it = ranaTraviesaAtaques.entrySet().iterator();
        while (it.hasNext()) {
            RanaAtaqueEstado st = it.next().getValue();
            Entity ent = st.level.getEntity(st.frogId);
            if (!(ent instanceof net.minecraft.world.entity.animal.frog.Frog frog) || !frog.isAlive()) {
                it.remove();
                continue;
            }

            st.ticks++;
            frog.getNavigation().stop();
            frog.setYRot(st.yaw);
            frog.yRotO = st.yaw;
            frog.yBodyRot = st.yaw;
            frog.yBodyRotO = st.yaw;
            frog.yHeadRot = st.yaw;
            frog.yHeadRotO = st.yaw;

            Vec3 origin = new Vec3(frog.getX(), frog.getY() + 0.35, frog.getZ());

            // Ticks 1..2: breve preparación mirando al jugador; en tick 3 congela dirección y dispara proyectil
            if (st.ticks == 3) {
                Entity tgt = st.level.getEntity(st.objetivoInicial);
                if (tgt instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                    Vec3 aim = sp.position().add(0.0, sp.getBbHeight() * 0.55, 0.0).subtract(origin);
                    if (aim.lengthSqr() > 1.0E-4) {
                        st.dir = aim.normalize();
                        st.yaw = (float) (Math.atan2(st.dir.z, st.dir.x) * (180.0 / Math.PI)) - 90.0F;
                        frog.setYRot(st.yaw);
                        frog.yBodyRot = st.yaw;
                        frog.yHeadRot = st.yaw;
                    }
                }
                st.level.playSound(null, frog.getX(), frog.getY(), frog.getZ(),
                        SoundEvents.FROG_TONGUE, SoundSource.HOSTILE, 1.2F, 1.05F);
            }

            // Ticks 3..7: avance del proyectil de lengua hasta 4.0 bloques respetando colisiones con bloques sólidos
            if (st.ticks >= 3 && st.ticks <= 7 && !st.impacted) {
                double prevLen = st.length;
                double nextLen = Math.min(4.0, st.length + 0.95);
                Vec3 prevTip = origin.add(st.dir.scale(prevLen));
                Vec3 nextTip = origin.add(st.dir.scale(nextLen));

                net.minecraft.world.phys.HitResult blockHit = st.level.clip(new net.minecraft.world.level.ClipContext(
                        prevTip, nextTip,
                        net.minecraft.world.level.ClipContext.Block.COLLIDER,
                        net.minecraft.world.level.ClipContext.Fluid.NONE,
                        frog));
                boolean hitBlock = blockHit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
                Vec3 endTip = hitBlock ? blockHit.getLocation() : nextTip;
                st.length = origin.distanceTo(endTip);

                net.minecraft.core.particles.DustParticleOptions lenguaRosa =
                        new net.minecraft.core.particles.DustParticleOptions(0xE05A78, 0.85F);
                for (int s = 1; s <= 4; s++) {
                    double frac = s / 4.0;
                    double px = prevTip.x + (endTip.x - prevTip.x) * frac;
                    double py = prevTip.y + (endTip.y - prevTip.y) * frac;
                    double pz = prevTip.z + (endTip.z - prevTip.z) * frac;
                    st.level.sendParticles(lenguaRosa, px, py, pz, 1, 0.01, 0.01, 0.01, 0.0);
                }

                AABB segBox = new AABB(prevTip, endTip).inflate(0.24);
                List<ServerPlayer> candidatos = st.level.getEntitiesOfClass(
                        ServerPlayer.class,
                        segBox,
                        p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && !FrogzillaEntity.estaDevorado(p.getUUID())
                );

                ServerPlayer impactado = null;
                for (ServerPlayer p : candidatos) {
                    AABB pBox = p.getBoundingBox().inflate(0.20);
                    if (pBox.clip(prevTip, endTip).isPresent() || pBox.contains(endTip)) {
                        impactado = p;
                        break;
                    }
                }

                if (impactado != null) {
                    st.impacted = true;
                    st.level.sendParticles(ParticleTypes.ITEM_SLIME,
                            impactado.getX(), impactado.getY() + 1.0, impactado.getZ(),
                            10, 0.28, 0.28, 0.28, 0.07);
                    st.level.playSound(null, impactado.getX(), impactado.getY(), impactado.getZ(),
                            SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 1.1F, 1.1F);

                    desacomodarHotbarYOffhand(impactado);

                    float prevAngle = ultimoAnguloCamaraRana.getOrDefault(impactado.getUUID(), 0.0F);
                    float nextAngle = elegirAnguloCamaraRana(st.level.getRandom(), prevAngle);
                    ultimoAnguloCamaraRana.put(impactado.getUUID(), nextAngle);
                    AntiRelogManager.registrarRanaRoll(impactado, nextAngle, 200);
                } else if (hitBlock) {
                    st.impacted = true;
                    st.level.sendParticles(ParticleTypes.ITEM_SLIME,
                            endTip.x, endTip.y, endTip.z, 5, 0.1, 0.1, 0.1, 0.03);
                }
            }

            if (st.ticks >= 10) {
                frog.eraseTongueTarget();
                if (frog.getPose() == net.minecraft.world.entity.Pose.USING_TONGUE) {
                    frog.setPose(net.minecraft.world.entity.Pose.STANDING);
                }
                it.remove();
            }
        }
    }

    private static void procesarTravesurasRanicas(MinecraftServer server, long currentTick) {
        if (currentTick % 200 == 0) {
            ranaTraviesaCooldowns.entrySet().removeIf(e -> e.getValue() <= currentTick);
        }

        Set<Integer> procesadas = new HashSet<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isAlive() || player.isSpectator() || player.isCreative()) continue;
            if (FrogzillaEntity.estaDevorado(player.getUUID())) continue;
            if (!(player.level() instanceof ServerLevel sLvl) || sLvl.dimension() != Level.OVERWORLD) continue;

            List<net.minecraft.world.entity.animal.frog.Frog> ranas = sLvl.getEntitiesOfClass(
                    net.minecraft.world.entity.animal.frog.Frog.class,
                    player.getBoundingBox().inflate(16.0),
                    net.minecraft.world.entity.animal.frog.Frog::isAlive
            );

            for (net.minecraft.world.entity.animal.frog.Frog frog : ranas) {
                int fid = frog.getId();
                if (!procesadas.add(fid)) continue;
                if (ranaTraviesaAtaques.containsKey(fid)) continue;

                // Buscar el jugador objetivo más cercano en 16 bloques
                ServerPlayer objetivo = null;
                double mejorDistSq = 16.0 * 16.0;
                for (ServerPlayer cand : sLvl.players()) {
                    if (!cand.isAlive() || cand.isSpectator() || cand.isCreative()) continue;
                    if (FrogzillaEntity.estaDevorado(cand.getUUID())) continue;
                    double dSq = frog.distanceToSqr(cand);
                    if (dSq < mejorDistSq) {
                        mejorDistSq = dSq;
                        objetivo = cand;
                    }
                }
                if (objetivo == null) continue;

                frog.getLookControl().setLookAt(objetivo, 45.0F, 45.0F);
                double dist = Math.sqrt(mejorDistSq);
                if (dist > 2.2) {
                    frog.getNavigation().moveTo(objetivo, 1.35);
                    if (frog.onGround() && dist > 3.2 && sLvl.getRandom().nextFloat() < 0.25f) {
                        Vec3 dir = objetivo.position().subtract(frog.position()).normalize();
                        frog.setDeltaMovement(dir.x * 0.36, 0.36, dir.z * 0.36);
                    }
                }

                long readyAt = ranaTraviesaCooldowns.getOrDefault(fid, 0L);
                Vec3 origin = new Vec3(frog.getX(), frog.getY() + 0.35, frog.getZ());
                Vec3 aimTarget = objetivo.position().add(0.0, objetivo.getBbHeight() * 0.55, 0.0);

                // Solo dispara si la rana ya mira hacia el jugador y no hay bloques bloqueando la línea física
                Vec3 dir = aimTarget.subtract(origin).normalize();
                Vec3 frogForward = Vec3.directionFromRotation(0.0F, frog.yBodyRot).normalize();
                Vec3 dirHoriz = new Vec3(dir.x, 0.0, dir.z);
                boolean mirandoAlJugador = dirHoriz.lengthSqr() < 1.0E-4 || frogForward.dot(dirHoriz.normalize()) > 0.72;
                if (dist <= 3.8 && currentTick >= readyAt && mirandoAlJugador && tieneLineaFisicaRana(sLvl, frog, origin, aimTarget)) {
                    float yaw = (float) (Math.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
                    ranaTraviesaCooldowns.put(fid, currentTick + 75L);
                    ranaTraviesaAtaques.put(fid, new RanaAtaqueEstado(sLvl, fid, objetivo.getUUID(), dir, yaw));

                    frog.getNavigation().stop();
                    frog.setYRot(yaw);
                    frog.yBodyRot = yaw;
                    frog.yHeadRot = yaw;
                    frog.setTongueTarget(objetivo);
                    frog.setPose(net.minecraft.world.entity.Pose.USING_TONGUE);
                }
            }
        }
    }

    private static float elegirAnguloCamaraRana(net.minecraft.util.RandomSource rng, float prevAngle) {
        List<Float> opciones = new ArrayList<>(3);
        for (float ang : ANGULOS_CAMARA_RANA) {
            if (Math.abs(ang - prevAngle) > 1.0F) {
                opciones.add(ang);
            }
        }
        return opciones.get(rng.nextInt(opciones.size()));
    }

    private static void desacomodarHotbarYOffhand(ServerPlayer player) {
        ItemStack[] slots = new ItemStack[10];
        for (int i = 0; i < 9; i++) {
            slots[i] = player.getInventory().getItem(i).copy();
        }
        slots[9] = player.getItemBySlot(EquipmentSlot.OFFHAND).copy();

        net.minecraft.util.RandomSource rng = player.level().getRandom();
        for (int i = slots.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            ItemStack tmp = slots[i];
            slots[i] = slots[j];
            slots[j] = tmp;
        }

        for (int i = 0; i < 9; i++) {
            player.getInventory().setItem(i, slots[i]);
        }
        player.setItemSlot(EquipmentSlot.OFFHAND, slots[9]);
        player.inventoryMenu.broadcastChanges();
    }

    // --- EL COLOSO DE RUINA (Nivel 6) ---
    private static final Map<Integer, Integer> colosoSlamCooldowns = new HashMap<>();
    private static final Map<Integer, Integer> colosoSlamWindups = new HashMap<>();
    private static final Map<Integer, Integer> colosoAntiTowerCooldowns = new HashMap<>();

    public static void evaluarColosoRuina(IronGolem golem) {
        if (!CursosActivos.isColosoRuina()) return;
        if (golem.entityTags().contains("coloso_ruina_evaluado")) return;
        golem.addTag("coloso_ruina_evaluado");

        // 20% de probabilidad al aparecer en el mundo
        if (ThreadLocalRandom.current().nextFloat() < 0.20f) {
            configurarColosoRuina(golem);
        }
    }

    public static void configurarColosoRuina(IronGolem golem) {
        golem.addTag("coloso_ruina_evaluado");
        golem.addTag("coloso_ruina");
        if (golem instanceof ColosoRuinaAccessor accessor) {
            accessor.ruleta$setColosoRuina(true);
        }
        if (golem.entityTags().contains("ruleta_stats_init")) return;
        golem.addTag("ruleta_stats_init");

        AttributeInstance scaleAttr = golem.getAttribute(Attributes.SCALE);
        if (scaleAttr != null) {
            scaleAttr.setBaseValue(1.45);
        }
        // Vida masiva de 300 HP
        AttributeInstance maxHealth = golem.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(300.0);
        }
        golem.setHealth(300.0f);

        // Inmune al empuje (Knockback Resistance 1.0)
        AttributeInstance kbAttr = golem.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.setBaseValue(1.0);
        }

        // Daño aumentado
        AttributeInstance attackAttr = golem.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            attackAttr.setBaseValue(21.0);
        }

        // Velocidad pesada y constante
        AttributeInstance speedAttr = golem.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.setBaseValue(0.28);
        }
    }

    public static void procesarColosoRuina(IronGolem golem, ServerLevel level, long currentTick) {
        if (!golem.isAlive()) {
            colosoSlamCooldowns.remove(golem.getId());
            colosoSlamWindups.remove(golem.getId());
            colosoAntiTowerCooldowns.remove(golem.getId());
            return;
        }

        int golemId = golem.getId();
        int slamCooldown = colosoSlamCooldowns.getOrDefault(golemId, 120);
        int slamWindup = colosoSlamWindups.getOrDefault(golemId, 0);
        int antiTowerCooldown = colosoAntiTowerCooldowns.getOrDefault(golemId, 40);

        // Buscar jugador objetivo en un radio de 28 bloques si no tiene o murió
        LivingEntity target = golem.getTarget();
        if (target == null || !target.isAlive() || (target instanceof Player p && (p.isCreative() || p.isSpectator()))) {
            Player nearest = level.getNearestPlayer(golem, 28.0);
            if (nearest != null && nearest.isAlive() && !nearest.isCreative() && !nearest.isSpectator()) {
                golem.setTarget(nearest);
                target = nearest;
            }
        }

        // Partículas sutiles de brasas volcánicas desde sus fisuras dorsales
        if (currentTick % 10 == 0) {
            Vec3 facing = golem.getViewVector(1.0f);
            level.sendParticles(ParticleTypes.FLAME,
                    golem.getX() - facing.x * 0.7, golem.getY() + 1.8, golem.getZ() - facing.z * 0.7,
                    2, 0.2, 0.2, 0.2, 0.02);
            level.sendParticles(ParticleTypes.LAVA,
                    golem.getX() - facing.x * 0.7, golem.getY() + 1.5, golem.getZ() - facing.z * 0.7,
                    1, 0.1, 0.1, 0.1, 0.0);
        }

        // --- FASE 1: WIND-UP Y EJECUCIÓN DEL GOLPE SÍSMICO RADIAL ---
        if (slamWindup > 0) {
            slamWindup--;
            colosoSlamWindups.put(golemId, slamWindup);

            // Inmovilizar traslación mientras canaliza el golpe
            Vec3 mot = golem.getDeltaMovement();
            golem.setDeltaMovement(new Vec3(0, mot.y, 0));

            // Mirar hacia el objetivo
            if (target != null) {
                golem.lookAt(EntityAnchorArgument.Anchor.EYES, target.getEyePosition());
            }

            // Brasas y humo en los pies mientras levanta los brazos
            level.sendParticles(ParticleTypes.LAVA, golem.getX(), golem.getY() + 0.1, golem.getZ(), 3, 0.5, 0.1, 0.5, 0.05);

            if (slamWindup == 0) {
                ejecutarImpactoSismicoColoso(golem, level);
                if (golem.getHealth() <= golem.getMaxHealth() * 0.40F) {
                    COLOSO_SEGUNDO_PULSO.put(golemId, 22);
                    lanzarBrasasColoso(golem, target, level);
                }
                colosoSlamCooldowns.put(golemId, 180);
            }
            return;
        }

        int segundoPulso = COLOSO_SEGUNDO_PULSO.getOrDefault(golemId, 0);
        if (segundoPulso > 0) {
            segundoPulso--;
            if (segundoPulso == 0) {
                COLOSO_SEGUNDO_PULSO.remove(golemId);
                ejecutarImpactoSismicoColoso(golem, level);
            } else {
                COLOSO_SEGUNDO_PULSO.put(golemId, segundoPulso);
                if (segundoPulso % 4 == 0) {
                    level.sendParticles(ParticleTypes.FLAME, golem.getX(), golem.getY() + 0.25, golem.getZ(), 10, 1.2, 0.15, 1.2, 0.05);
                }
            }
        }

        if (slamCooldown > 0) {
            slamCooldown--;
            colosoSlamCooldowns.put(golemId, slamCooldown);
        }

        // Si el objetivo está en rango de combate terrestre (<= 9.0 bloques) y el golpe sísmico está listo
        if (target != null && slamCooldown <= 0) {
            double dist = golem.distanceTo(target);
            if (dist <= 9.0) {
                colosoSlamWindups.put(golemId, 25);
                level.broadcastEntityEvent(golem, (byte) 66); // Desencadena animación de slam en clientes
                level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                        SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.4f, 0.65f);
                return;
            }
        }

        // --- FASE 2: ANTI-CAMPING / DESTRUCTOR DE TORRES ---
        if (target != null && target.isAlive()) {
            double dx = target.getX() - golem.getX();
            double dz = target.getZ() - golem.getZ();
            double horizontalDistSq = dx * dx + dz * dz;
            double verticalDist = target.getY() - golem.getY();

            // Si el jugador está subido a una torre o pilar alto (>= 2.2 bloques más alto y a menos de 7 bloques)
            if (verticalDist >= 2.2 && horizontalDistSq <= 49.0) {
                if (antiTowerCooldown > 0) {
                    antiTowerCooldown--;
                    colosoAntiTowerCooldowns.put(golemId, antiTowerCooldown);
                } else {
                    colosoAntiTowerCooldowns.put(golemId, 45); // cada 2.25 segundos
                    demolerTorreCampista(golem, target, level);
                }
            }
        }
    }

    private static void ejecutarImpactoSismicoColoso(IronGolem golem, ServerLevel level) {
        double gx = golem.getX();
        double gy = golem.getY();
        double gz = golem.getZ();

        // Sonidos colosales de impacto sísmico
        level.playSound(null, gx, gy, gz, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2.5f, 0.55f);
        level.playSound(null, gx, gy, gz, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0f, 0.5f);

        // Onda expansiva radial visible con humo denso y fragmentos de lava
        for (int deg = 0; deg < 360; deg += 20) {
            double rad = Math.toRadians(deg);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            for (double r = 1.5; r <= 8.5; r += 1.4) {
                double px = gx + cos * r;
                double pz = gz + sin * r;
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, gy + 0.15, pz, 1, 0.0, 0.06, 0.0, 0.02);
                level.sendParticles(ParticleTypes.LAVA, px, gy + 0.15, pz, 1, 0.08, 0.04, 0.08, 0.04);
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BASALT.defaultBlockState()),
                        px, gy + 0.2, pz, 2, 0.15, 0.12, 0.15, 0.12);
            }
        }

        // Dañar entidades en un radio de 8.5 bloques
        AABB box = golem.getBoundingBox().inflate(8.5);
        List<LivingEntity> victimas = level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && !(e instanceof IronGolem));
        for (LivingEntity victima : victimas) {
            double dist = victima.distanceTo(golem);
            if (dist <= 8.5) {
                boolean enSuelo = victima.onGround();
                if (enSuelo) {
                    float factor = (float) (1.0 - (dist / 8.5) * 0.45);
                    float damage = 22.0f * factor;
                    victima.hurtServer(level, level.damageSources().mobAttack(golem), damage);
                    victima.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 70, 3)); // Lentitud IV
                    victima.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 70, 0));

                    Vec3 push = victima.position().subtract(golem.position()).normalize();
                    victima.push(push.x * 0.45, 0.58, push.z * 0.45);
                } else {
                    // ¡Esquivó la onda sísmica saltando en el aire! (feedback sonoro)
                    level.playSound(null, victima.getX(), victima.getY(), victima.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.2f, 1.4f);
                }
            }
        }
    }

    private static void demolerTorreCampista(IronGolem golem, LivingEntity target, ServerLevel level) {
        level.broadcastEntityEvent(golem, (byte) 4); // Animación vanilla de golpe de brazo
        level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.6f, 0.7f);
        level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.2f, 1.6f);

        BlockPos targetPos = target.blockPosition();
        BlockPos basePos = golem.blockPosition();

        int minY = Math.max(level.getMinY(), basePos.getY() - 1);
        int maxY = targetPos.getY() - 1;

        boolean demolido = false;
        for (int y = maxY; y >= minY; y--) {
            BlockPos checkPos = new BlockPos(targetPos.getX(), y, targetPos.getZ());
            BlockState state = level.getBlockState(checkPos);
            if (!state.isAir() && !state.is(BlockTags.DRAGON_IMMUNE) && !state.is(BlockTags.WITHER_IMMUNE)) {
                level.destroyBlock(checkPos, true, golem, 512);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.05);
                demolido = true;
            }
        }

        if (demolido && target instanceof ServerPlayer sp) {
            sp.sendSystemMessage(Component.literal("§4§l¡El Coloso de Ruina ha demolido tu estructura!"));
        }
    }

    public static float procesarDanoColosoRuina(IronGolem golem, ServerLevel level, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker != null) {
            Vec3 colosoFacing = golem.getViewVector(1.0f);
            Vec3 dirToAttacker = attacker.position().subtract(golem.position()).normalize();
            double dot = colosoFacing.x * dirToAttacker.x + colosoFacing.z * dirToAttacker.z;

            if (dot > 0.0) {
                // Golpe frontal: armadura de basalto mitiga el 60% del daño
                level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                        SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.4f, 1.6f);
                level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                        SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.5f, 0.8f);

                double fx = golem.getX() + colosoFacing.x * 0.8;
                double fy = golem.getY() + 1.8;
                double fz = golem.getZ() + colosoFacing.z * 0.8;
                level.sendParticles(ParticleTypes.CRIT, fx, fy, fz, 12, 0.3, 0.3, 0.3, 0.2);
                level.sendParticles(ParticleTypes.LAVA, fx, fy, fz, 5, 0.2, 0.2, 0.2, 0.1);
                if (attacker instanceof ServerPlayer sp) {
                    sp.sendOverlayMessage(Component.literal("§7🛡 Armadura frontal (-60% daño) — ¡Ataca su fisura dorsal!"));
                }

                return amount * 0.40f;
            } else {
                // Golpe trasero: impacto en la fisura dorsal de magma expuesta (punto débil)
                level.playSound(null, golem.getX(), golem.getY(), golem.getZ(),
                        SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.8f, 0.7f);

                double bx = golem.getX() - colosoFacing.x * 0.8;
                double by = golem.getY() + 1.8;
                double bz = golem.getZ() - colosoFacing.z * 0.8;
                level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, bx, by, bz, 8, 0.2, 0.2, 0.2, 0.1);
                level.sendParticles(ParticleTypes.FLAME, bx, by, bz, 15, 0.3, 0.3, 0.3, 0.05);

                return amount;
            }
        }
        return amount;
    }

    private static NivelRuleta elegirNivel() {
        float totalDisponible = 0f;
        NivelRuleta ultimoDisponible = null;
        for (NivelRuleta nivel : NivelRuleta.values()) {
            if (CatalogoCastigos.hayDisponibles(nivel)) {
                totalDisponible += nivel.getProbabilidad();
                ultimoDisponible = nivel;
            }
        }
        if (ultimoDisponible == null || totalDisponible <= 0f) {
            return null;
        }

        float r = ThreadLocalRandom.current().nextFloat() * totalDisponible;
        float acumulado = 0f;
        for (NivelRuleta nivel : NivelRuleta.values()) {
            if (!CatalogoCastigos.hayDisponibles(nivel)) continue;
            acumulado += nivel.getProbabilidad();
            if (r < acumulado) return nivel;
        }
        return ultimoDisponible;
    }

    public static boolean esFarol(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        if (stack.is(Items.LANTERN) || stack.is(Items.SOUL_LANTERN)) return true;
        return stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof LanternBlock;
    }

    public static boolean esAntorcha(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return stack.is(Items.TORCH)
                || stack.is(Items.SOUL_TORCH)
                || stack.is(Items.REDSTONE_TORCH)
                || stack.is(Items.COPPER_TORCH);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> construirSubcomandoActivarMomentoOguh(String literalName) {
        var nodo = Commands.literal(literalName)
                .executes(ctx -> ejecutarMomentoOguhAleatorio(ctx.getSource()));

        for (TipoMomentoOguh tipo : TipoMomentoOguh.values()) {
            var tipoNode = Commands.literal(tipo.getId())
                    .executes(ctx -> ejecutarMomentoOguhEspecifico(ctx.getSource(), tipo.getId()));
            if (tipo == TipoMomentoOguh.CALIZ_SANGRE) {
                tipoNode.then(CalizSangreManager.construirSubcomandoLimpiarCorazones());
            }
            nodo.then(tipoNode);
        }

        nodo.then(BunkerOguhManager.construirSubcomandoBunker());
        nodo.then(Commands.literal("detener")
                .executes(ctx -> {
                    MomentoOguhServerManager.detenerYLimpiar(ctx.getSource().getServer(), true);
                    ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Cerrando y deteniendo el Momento Oguh activo."), true);
                    return 1;
                }));

        // Soporte adicional por si el administrador escribe el nombre con '#' delante (ej. #miasma_abisal)
        nodo.then(Commands.argument("nombre_reto", StringArgumentType.greedyString())
                .executes(ctx -> ejecutarMomentoOguhEspecifico(
                        ctx.getSource(),
                        StringArgumentType.getString(ctx, "nombre_reto")
                )));

        return nodo;
    }

    private static int ejecutarMomentoOguhAleatorio(CommandSourceStack source) {
        MinecraftServer srv = source.getServer();
        if (srv.getPlayerList().getPlayers().isEmpty()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No hay jugadores conectados para iniciar el Momento Oguh."));
            return 0;
        }
        MomentoOguhServerManager.iniciarAleatorio(srv);
        return 1;
    }

    private static int ejecutarMomentoOguhEspecifico(CommandSourceStack source, String rawId) {
        MinecraftServer srv = source.getServer();
        if (srv.getPlayerList().getPlayers().isEmpty()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No hay jugadores conectados para iniciar el Momento Oguh."));
            return 0;
        }
        return TipoMomentoOguh.porId(rawId).map(tipo -> {
            MomentoOguhServerManager.iniciarEspecifico(srv, tipo);
            return 1;
        }).orElseGet(() -> {
            StringBuilder disp = new StringBuilder();
            for (TipoMomentoOguh t : TipoMomentoOguh.values()) {
                if (!disp.isEmpty()) disp.append(", ");
                disp.append(t.getId());
            }
            source.sendFailure(Component.literal(
                    "§c[PermaRuleta] Momento Oguh desconocido: '" + rawId + "'. Disponibles: §e" + disp));
            return 0;
        });
    }

    private static int enviarAccionMomentoOguh(CommandSourceStack source, String accion, String mensajeConfirmacion) {
        MinecraftServer srv = source.getServer();
        MomentoOguhPayload payload = new MomentoOguhPayload(accion);
        for (ServerPlayer player : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(player, payload);
        }
        source.sendSuccess(() -> Component.literal(mensajeConfirmacion), false);
        return 1;
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> construirSubcomandoActivarMomentoLugo(String literalName) {
        var nodo = Commands.literal(literalName)
                .executes(ctx -> ejecutarMomentoLugoSorpresa(ctx.getSource()));

        for (TipoMomentoLugo tipo : TipoMomentoLugo.values()) {
            if (!tipo.isImplementado()) {
                continue;
            }
            nodo.then(Commands.literal(tipo.getId())
                    .executes(ctx -> ejecutarMomentoLugoEspecifico(ctx.getSource(), tipo.getId())));
        }

        nodo.then(Commands.literal("iniciar")
                .executes(ctx -> {
                    MinecraftServer srv = ctx.getSource().getServer();
                    int res = MomentoLugoServerManager.validarForzarInicio(srv);
                    if (res == 1) {
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[PermaRuleta] Adelantando convocatoria -> pasando a la Sala de Briefing..."), true);
                        MomentoLugoServerManager.forzarInicioConvocatoria(srv);
                        return 1;
                    }
                    if (res == 2) {
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[PermaRuleta] Saltando Briefing -> iniciando el minijuego..."), true);
                        MomentoLugoServerManager.forzarSaltarBriefing(srv);
                        return 1;
                    }
                    if (res == 3) {
                        ctx.getSource().sendSuccess(() -> Component.literal("§a[PermaRuleta] Saltando animación de anuncio -> abriendo convocatoria..."), true);
                        MomentoLugoServerManager.forzarSaltarAnuncio(srv);
                        return 1;
                    }
                    if (res == -1) {
                        ctx.getSource().sendFailure(Component.literal("§c[PermaRuleta] No hay ningún jugador inscrito aún para iniciar."));
                        return 0;
                    }
                    ctx.getSource().sendFailure(Component.literal("§c[PermaRuleta] No hay ninguna convocatoria ni briefing de Momento Lugo activo."));
                    return 0;
                }));

        nodo.then(Commands.literal("probar_premio")
                .then(Commands.argument("puesto", IntegerArgumentType.integer(1, 3))
                        .executes(ctx -> PremiosLugoManager.probarPremio(
                                ctx.getSource().getPlayerOrException(),
                                ctx.getSource().getServer(),
                                IntegerArgumentType.getInteger(ctx, "puesto")
                        ))));

        nodo.then(Commands.literal("detener")
                .executes(ctx -> {
                    MomentoLugoServerManager.detenerYRestaurarSeguro(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal("§e[PermaRuleta] Deteniendo y restaurando el Momento Lugo activo."), true);
                    return 1;
                }));

        nodo.then(Commands.argument("nombre_minijuego", StringArgumentType.greedyString())
                .executes(ctx -> ejecutarMomentoLugoEspecifico(
                        ctx.getSource(),
                        StringArgumentType.getString(ctx, "nombre_minijuego")
                )));

        return nodo;
    }

    private static int ejecutarMomentoLugoSorpresa(CommandSourceStack source) {
        MinecraftServer srv = source.getServer();
        if (srv.getPlayerList().getPlayers().isEmpty()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No hay jugadores conectados para iniciar el Momento Lugo."));
            return 0;
        }
        if (!MomentoLugoServerManager.iniciarConvocatoriaSorpresa(srv)) {
            source.sendFailure(Component.literal("§c[PermaRuleta] Ya hay un Momento Lugo en curso."));
            return 0;
        }
        return 1;
    }

    private static int ejecutarMomentoLugoEspecifico(CommandSourceStack source, String rawId) {
        MinecraftServer srv = source.getServer();
        if (srv.getPlayerList().getPlayers().isEmpty()) {
            source.sendFailure(Component.literal("§c[PermaRuleta] No hay jugadores conectados para iniciar el Momento Lugo."));
            return 0;
        }
        return TipoMomentoLugo.porId(rawId).map(tipo -> {
            if (!tipo.isImplementado()) {
                source.sendFailure(Component.literal("§c[PermaRuleta] El minijuego §e" + tipo.getNombreVisible() + " §caún no está implementado."));
                return 0;
            }
            if (!MomentoLugoServerManager.iniciarConvocatoriaEspecifica(srv, tipo)) {
                source.sendFailure(Component.literal("§c[PermaRuleta] Ya hay un Momento Lugo en curso."));
                return 0;
            }
            return 1;
        }).orElseGet(() -> {
            StringBuilder disp = new StringBuilder();
            for (TipoMomentoLugo t : TipoMomentoLugo.values()) {
                if (t.isImplementado()) {
                    if (!disp.isEmpty()) disp.append(", ");
                    disp.append(t.getId());
                }
            }
            source.sendFailure(Component.literal("§c[PermaRuleta] Minijuego Momento Lugo desconocido: '" + rawId + "'. Disponibles: §e" + disp));
            return 0;
        });
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
