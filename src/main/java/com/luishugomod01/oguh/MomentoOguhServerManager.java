package com.luishugomod01.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.entity.FrogzillaEntity;
import com.luishugomod01.entity.HombreRocaEntity;
import com.luishugomod01.entity.MimicEntity;
import com.luishugomod01.network.MomentoOguhPayload;
import com.luishugomod01.network.MomentoOguhRetoSyncPayload;
import com.luishugomod01.network.OguhDestierroPayload;
import com.luishugomod01.network.OguhMeteoroPayload;
import com.luishugomod01.network.OguhSilencioSyncPayload;
import com.luishugomod01.network.CalizSangreSyncPayload;
import com.luishugomod01.network.ForjaOguhSyncPayload;
import com.luishugomod01.network.SupernovaOguhSyncPayload;
import com.luishugomod01.network.TornadosAbismoSyncPayload;
import com.luishugomod01.oguh.bunker.BunkerOguhManager;
import com.luishugomod01.oguh.caliz.CalizSangreManager;
import com.luishugomod01.oguh.caliz.CalizSangreSavedData;
import com.luishugomod01.oguh.diamante.FiebreDiamanteManager;
import com.luishugomod01.oguh.forja.ForjaOguhManager;
import com.luishugomod01.oguh.tornados.TornadosAbismoManager;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import com.luishugomod01.vidas.VidasJugadorAccessor;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class MomentoOguhServerManager {

    /** 22.1 segundos (442 ticks): momento exacto en que se abre la grieta de Oguh en el cielo. */
    private static final long TICKS_INTRO_HASTA_GRIETA = 442L;
    public static final float SANTUARIO_RADIO = 8.5f;
    private static final double DISTANCIA_VINCULO_ESPACIAL = 12.0;

    private static final List<TipoMomentoOguh> BOLSA_ALEATORIA = new ArrayList<>();

    private static volatile boolean secuenciaActiva = false;
    private static volatile boolean retoAbierto = false;
    private static volatile TipoMomentoOguh retoActual = null;
    private static boolean huboSupervivientesEnReto = false;

    private static long tickInicioSecuencia = 0L;
    private static long tickAperturaGrieta = 0L;
    private static long tickCambioFase = 0L;
    private static long tickFinReto = 0L;
    private static int duracionFase1Ticks = 0;
    private static int duracionFase2Ticks = 0;

    // Registro para evitar que un jugador pierda más de 1 vida en un mismo Momento Oguh tras reaparecer
    private static final Set<UUID> JUGADORES_YA_CASTIGADOS = new HashSet<>();
    private static final Set<UUID> JUGADORES_CON_CASTIGO_PENDIENTE = new HashSet<>();
    private static final Set<UUID> PARTICIPANTES_INICIALES = new HashSet<>();
    private static final Map<UUID, Integer> TICKS_DESCONECTADO_EVENTO = new HashMap<>();
    private static boolean fugitivosEvaluados = false;
    private static final Map<UUID, Integer> TICKS_FUERA_AGUA_GRACIA = new HashMap<>();
    private static final Map<UUID, Vec3> ULTIMA_POS_SEGURA_OVERWORLD = new HashMap<>();

    // Santuario Efímero
    private static double santuarioX = 0.0;
    private static double santuarioY = 64.0;
    private static double santuarioZ = 0.0;
    private static final Map<BlockPos, BlockState> BLOQUES_TEMPORALES_SANTUARIO = new HashMap<>();

    // Ruleta Espacial
    private static final Map<UUID, UUID> PAREJA_OBJETIVO = new HashMap<>();
    private static boolean modoEcoUnJugador = false;
    private static double ecoSolitarioX = 0.0;
    private static double ecoSolitarioY = 64.0;
    private static double ecoSolitarioZ = 0.0;
    private static String ecoSolitarioNombre = "";
    private static UUID ecoSolitarioSkinUuid = new UUID(0L, 0L);
    private static double centroEspacialX = 0.0;
    private static double centroEspacialZ = 0.0;
    private static int tpsConfusionEjecutados = 0;

    // El Portador de la Marca
    private static UUID portadorMarcaUuid = null;
    private static String portadorMarcaNombre = "";
    private static boolean portadorFalloDisparado = false;
    private static int oleadasMarcaLanzadas = 0;

    // Carne Expuesta / Mirada Prohibida
    private static int oleadasSecundariasLanzadas = 0;
    private static long ultimoCabezazoEmpujeTick = 0L;

    // Lluvia Carmesí
    private record MeteoroPendiente(ServerLevel level, double startX, double startY, double startZ,
                                    double impactX, double impactY, double impactZ, float radius, long tickImpacto) {}
    private record ZonaFuegoMorado(ServerLevel level, double x, double y, double z, float radius, long tickExpiracion) {}
    private static final List<MeteoroPendiente> METEOROS_PENDIENTES = new ArrayList<>();
    private static final List<ZonaFuegoMorado> ZONAS_FUEGO_MORADO = new ArrayList<>();
    private static final Map<UUID, Vec3> ULTIMA_POS_LLUVIA = new HashMap<>();
    private static long proximoTickMeteoro = 0L;
    private static long proximoCabezazoLluviaTick = 0L;

    // Ritual de Silencio y Destierro
    private static final int DURACION_DESTIERRO_TICKS = 112;
    private static final Map<UUID, Float> RUIDO_JUGADOR = new HashMap<>();
    private static final Map<UUID, Vec3> ULTIMA_POS_RUIDO = new HashMap<>();
    private static final Map<UUID, Boolean> ESTABA_EN_SUELO_RUIDO = new HashMap<>();
    private static final Map<UUID, String> ULTIMO_MOTIVO_RUIDO = new HashMap<>();
    private static final Map<UUID, Long> ULTIMO_TICK_RUIDO_SUBIO = new HashMap<>();
    private static final Map<UUID, Long> DEBOUNCE_ACCION_RUIDO = new HashMap<>();
    private record DestierroServidor(ServerLevel level, double anchorX, double anchorY, double anchorZ,
                                     float yaw, long startTick, long endTick, boolean esPrueba) {}
    private static final Map<UUID, DestierroServidor> DESTIERROS_ACTIVOS = new HashMap<>();

    private static double supernovaStarX = 0.0;
    private static double supernovaStarY = 230.0;
    private static double supernovaStarZ = 0.0;
    private static int supernovaUltimaAlarmaSeg = -1;
    private static int supernovaUltimaFilaCompuerta = 4;
    private static boolean supernovaDetonacionSonido = false;
    private static boolean supernovaReplica1Sonido = false;
    private static boolean supernovaReplica2Sonido = false;
    private static boolean supernovaCompuertaReabierta = false;
    private static boolean supernovaImplosionSonido = false;
    private static int supernovaUltimaFaseEnviada = -1;
    private static long ultimoTickServidor = 0L;
    private static final Set<UUID> SUPERNOVA_EN_BUNKER_PREVIO = new HashSet<>();

    private MomentoOguhServerManager() {}

    public static boolean isSecuenciaActiva() {
        return secuenciaActiva;
    }

    public static TipoMomentoOguh getRetoActual() {
        return retoActual;
    }

    public static boolean isPausandoContaminacion() {
        return secuenciaActiva && retoActual == TipoMomentoOguh.MIASMA_ABISAL;
    }

    public static boolean eventoAlteraCieloActivo() {
        return secuenciaActiva
                && retoAbierto
                && retoActual == TipoMomentoOguh.SUPERNOVA_OGUH
                && (ultimoTickServidor - tickAperturaGrieta) >= 90L;
    }

    public static boolean estaEnDestierroOguh(Entity entity) {
        return entity != null && DESTIERROS_ACTIVOS.containsKey(entity.getUUID());
    }

    public static boolean estaProtegidoEnSantuario(Entity entity) {
        if (!secuenciaActiva || !retoAbierto || retoActual != TipoMomentoOguh.SANTUARIO_EFIMERO || entity == null) {
            return false;
        }
        if (!entity.level().dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        return esPosicionDentroDeSantuario(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 0.35);
    }

    public static boolean esPosicionDentroDeSantuario(Level level, double x, double y, double z, double margenExtra) {
        if (!secuenciaActiva || !retoAbierto || retoActual != TipoMomentoOguh.SANTUARIO_EFIMERO || level == null) {
            return false;
        }
        if (!level.dimension().equals(Level.OVERWORLD)) {
            return false;
        }
        double dx = x - santuarioX;
        double dz = z - santuarioZ;
        double r = SANTUARIO_RADIO + margenExtra;
        return (dx * dx + dz * dz) <= (r * r) && Math.abs(y - santuarioY) <= 9.0;
    }

    public static TipoMomentoOguh iniciarAleatorio(MinecraftServer srv) {
        if (BOLSA_ALEATORIA.isEmpty()) {
            Collections.addAll(BOLSA_ALEATORIA, TipoMomentoOguh.values());
            Collections.shuffle(BOLSA_ALEATORIA, ThreadLocalRandom.current());
        }
        TipoMomentoOguh elegido = BOLSA_ALEATORIA.removeFirst();
        iniciarEspecifico(srv, elegido);
        return elegido;
    }

    public static void iniciarEspecifico(MinecraftServer srv, TipoMomentoOguh tipo) {
        if (secuenciaActiva) {
            detenerYLimpiar(srv, false);
        }

        long nowTick = srv.getTickCount();
        ultimoTickServidor = nowTick;
        secuenciaActiva = true;
        retoAbierto = false;
        retoActual = tipo;
        huboSupervivientesEnReto = false;
        tickInicioSecuencia = nowTick;
        tickAperturaGrieta = nowTick + TICKS_INTRO_HASTA_GRIETA;

        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
        PARTICIPANTES_INICIALES.clear();
        TICKS_DESCONECTADO_EVENTO.clear();
        fugitivosEvaluados = false;
        TICKS_FUERA_AGUA_GRACIA.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        PAREJA_OBJETIVO.clear();
        modoEcoUnJugador = false;
        tpsConfusionEjecutados = 0;
        portadorMarcaUuid = null;
        portadorMarcaNombre = "";
        portadorFalloDisparado = false;
        oleadasMarcaLanzadas = 0;
        oleadasSecundariasLanzadas = 0;
        ultimoCabezazoEmpujeTick = 0L;
        METEOROS_PENDIENTES.clear();
        ZONAS_FUEGO_MORADO.clear();
        ULTIMA_POS_LLUVIA.clear();
        proximoTickMeteoro = 0L;
        proximoCabezazoLluviaTick = 0L;
        RUIDO_JUGADOR.clear();
        ULTIMA_POS_RUIDO.clear();
        ESTABA_EN_SUELO_RUIDO.clear();
        ULTIMO_MOTIVO_RUIDO.clear();
        ULTIMO_TICK_RUIDO_SUBIO.clear();
        DEBOUNCE_ACCION_RUIDO.clear();
        DESTIERROS_ACTIVOS.clear();
        supernovaStarX = 0.0;
        supernovaStarY = 230.0;
        supernovaStarZ = 0.0;
        supernovaUltimaAlarmaSeg = -1;
        supernovaUltimaFilaCompuerta = 4;
        supernovaDetonacionSonido = false;
        supernovaReplica1Sonido = false;
        supernovaReplica2Sonido = false;
        supernovaCompuertaReabierta = false;
        supernovaImplosionSonido = false;
        supernovaUltimaFaseEnviada = -1;
        SUPERNOVA_EN_BUNKER_PREVIO.clear();

        MomentoOguhPayload iniciarVisual = new MomentoOguhPayload("mantener");
        MomentoOguhRetoSyncPayload limpiarHud = MomentoOguhRetoSyncPayload.inactivo();
        OguhMeteoroPayload limpiarMeteoros = OguhMeteoroPayload.limpiar();
        OguhSilencioSyncPayload limpiarSilencio = OguhSilencioSyncPayload.inactivo();
        SupernovaOguhSyncPayload limpiarSupernova = SupernovaOguhSyncPayload.inactivo();
        CalizSangreSyncPayload limpiarCaliz = CalizSangreSyncPayload.inactivo();
        TornadosAbismoSyncPayload limpiarTornados = TornadosAbismoSyncPayload.inactivo();
        ForjaOguhSyncPayload limpiarForja = ForjaOguhSyncPayload.inactivo();
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, limpiarHud);
            ServerPlayNetworking.send(p, limpiarMeteoros);
            ServerPlayNetworking.send(p, limpiarSilencio);
            ServerPlayNetworking.send(p, limpiarSupernova);
            ServerPlayNetworking.send(p, limpiarCaliz);
            ServerPlayNetworking.send(p, limpiarTornados);
            ServerPlayNetworking.send(p, limpiarForja);
            ServerPlayNetworking.send(p, iniciarVisual);
        }

        if (tipo == TipoMomentoOguh.MIASMA_ABISAL) {
            Ruleta_Hardcore.sincronizarLunaSangreClientes(srv);
        }
    }

    public static void detenerYLimpiar(MinecraftServer srv, boolean cierreSuave) {
        boolean pausabaContaminacion = isPausandoContaminacion();
        boolean eraSupernova = retoActual == TipoMomentoOguh.SUPERNOVA_OGUH;
        boolean eraCaliz = retoActual == TipoMomentoOguh.CALIZ_SANGRE;
        boolean eraTornados = retoActual == TipoMomentoOguh.TORNADOS_ABISMO;
        boolean eraFiebreDiamante = retoActual == TipoMomentoOguh.FIEBRE_DIAMANTE;
        boolean eraForjaOguh = retoActual == TipoMomentoOguh.FORJA_OGUH;

        limpiarMobsTemporalesOguh(srv);
        restaurarBloquesSantuario(srv);
        if (eraCaliz) {
            CalizSangreManager.detener(srv);
        }
        if (eraTornados) {
            TornadosAbismoManager.detener(srv);
        }
        if (eraFiebreDiamante) {
            FiebreDiamanteManager.detener();
        }
        if (eraForjaOguh) {
            ForjaOguhManager.detener(srv);
        }
        if (eraSupernova) {
            BunkerOguhManager.setEventoRefugioActivo(false);
            if (BunkerOguhManager.esPuertaCerrada(srv.overworld())) {
                BunkerOguhManager.abrirCompuerta(srv);
            }
            BunkerOguhManager.programarExpiracionUnDia(srv);
        }

        secuenciaActiva = false;
        retoAbierto = false;
        retoActual = null;
        huboSupervivientesEnReto = false;
        ControlledSpectatorServerManager.alFinalizarMomentoOguh(srv);
        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
        PARTICIPANTES_INICIALES.clear();
        TICKS_DESCONECTADO_EVENTO.clear();
        fugitivosEvaluados = false;
        TICKS_FUERA_AGUA_GRACIA.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        PAREJA_OBJETIVO.clear();
        portadorMarcaUuid = null;
        portadorMarcaNombre = "";
        portadorFalloDisparado = false;
        METEOROS_PENDIENTES.clear();
        ZONAS_FUEGO_MORADO.clear();
        ULTIMA_POS_LLUVIA.clear();
        RUIDO_JUGADOR.clear();
        ULTIMA_POS_RUIDO.clear();
        ESTABA_EN_SUELO_RUIDO.clear();
        ULTIMO_MOTIVO_RUIDO.clear();
        ULTIMO_TICK_RUIDO_SUBIO.clear();
        DEBOUNCE_ACCION_RUIDO.clear();
        DESTIERROS_ACTIVOS.clear();
        supernovaUltimaAlarmaSeg = -1;
        supernovaUltimaFilaCompuerta = 4;
        supernovaDetonacionSonido = false;
        supernovaReplica1Sonido = false;
        supernovaReplica2Sonido = false;
        supernovaCompuertaReabierta = false;
        supernovaImplosionSonido = false;
        supernovaUltimaFaseEnviada = -1;
        SUPERNOVA_EN_BUNKER_PREVIO.clear();

        MomentoOguhRetoSyncPayload inactivo = MomentoOguhRetoSyncPayload.inactivo();
        OguhMeteoroPayload limpiarMeteoros = OguhMeteoroPayload.limpiar();
        OguhSilencioSyncPayload limpiarSilencio = OguhSilencioSyncPayload.inactivo();
        SupernovaOguhSyncPayload limpiarSupernova = SupernovaOguhSyncPayload.inactivo();
        CalizSangreSyncPayload limpiarCaliz = CalizSangreSyncPayload.inactivo();
        TornadosAbismoSyncPayload limpiarTornados = TornadosAbismoSyncPayload.inactivo();
        ForjaOguhSyncPayload limpiarForja = ForjaOguhSyncPayload.inactivo();
        MomentoOguhPayload accionVisual = new MomentoOguhPayload((cierreSuave && !eraSupernova && !eraTornados) ? "cerrar" : "reset");
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, inactivo);
            ServerPlayNetworking.send(p, limpiarMeteoros);
            ServerPlayNetworking.send(p, limpiarSilencio);
            ServerPlayNetworking.send(p, limpiarSupernova);
            ServerPlayNetworking.send(p, limpiarCaliz);
            ServerPlayNetworking.send(p, limpiarTornados);
            ServerPlayNetworking.send(p, limpiarForja);
            ServerPlayNetworking.send(p, accionVisual);
        }

        if (pausabaContaminacion) {
            Ruleta_Hardcore.sincronizarLunaSangreClientes(srv);
        }
    }

    public static void limpiarEstadoEnMemoria() {
        CalizSangreManager.limpiarEstadoEnMemoria();
        TornadosAbismoManager.limpiarEstadoEnMemoria();
        FiebreDiamanteManager.limpiarEstadoEnMemoria();
        ForjaOguhManager.limpiarEstadoEnMemoria();
        secuenciaActiva = false;
        retoAbierto = false;
        retoActual = null;
        huboSupervivientesEnReto = false;
        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
        PARTICIPANTES_INICIALES.clear();
        TICKS_DESCONECTADO_EVENTO.clear();
        fugitivosEvaluados = false;
        TICKS_FUERA_AGUA_GRACIA.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        BLOQUES_TEMPORALES_SANTUARIO.clear();
        PAREJA_OBJETIVO.clear();
        portadorMarcaUuid = null;
        portadorMarcaNombre = "";
        portadorFalloDisparado = false;
        METEOROS_PENDIENTES.clear();
        ZONAS_FUEGO_MORADO.clear();
        ULTIMA_POS_LLUVIA.clear();
        RUIDO_JUGADOR.clear();
        ULTIMA_POS_RUIDO.clear();
        ESTABA_EN_SUELO_RUIDO.clear();
        ULTIMO_MOTIVO_RUIDO.clear();
        ULTIMO_TICK_RUIDO_SUBIO.clear();
        DEBOUNCE_ACCION_RUIDO.clear();
        DESTIERROS_ACTIVOS.clear();
        supernovaUltimaAlarmaSeg = -1;
        supernovaUltimaFilaCompuerta = 4;
        supernovaDetonacionSonido = false;
        supernovaReplica1Sonido = false;
        supernovaReplica2Sonido = false;
        supernovaCompuertaReabierta = false;
        supernovaImplosionSonido = false;
        supernovaUltimaFaseEnviada = -1;
        SUPERNOVA_EN_BUNKER_PREVIO.clear();
    }

    public static void onPlayerJoin(ServerPlayer player) {
        if (player == null) {
            return;
        }
        MinecraftServer srv = player.level().getServer();
        if (srv != null && OguhPendientesSavedData.get(srv.overworld()).tiene(player.getUUID())) {
            UUID pendingUuid = player.getUUID();
            Ruleta_Hardcore.programarTarea(srv.getTickCount() + 20L, () -> ejecutarCastigoPendienteAlReconectar(srv, pendingUuid));
        }
        if (!secuenciaActiva) {
            return;
        }
        if (retoAbierto && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
            PARTICIPANTES_INICIALES.add(player.getUUID());
        }
        ServerPlayNetworking.send(player, new MomentoOguhPayload("mantener"));
        if (retoAbierto && retoActual == TipoMomentoOguh.SUPERNOVA_OGUH && srv != null) {
            ServerPlayNetworking.send(player, construirPayloadSupernova(srv, player, srv.getTickCount()));
        }
        if (retoAbierto && retoActual == TipoMomentoOguh.CALIZ_SANGRE) {
            CalizSangreManager.sincronizarJugador(player);
        }
        if (retoAbierto && retoActual == TipoMomentoOguh.TORNADOS_ABISMO) {
            TornadosAbismoManager.sincronizarJugador(player);
        }
        if (retoAbierto && retoActual == TipoMomentoOguh.FORJA_OGUH) {
            ForjaOguhManager.onPlayerJoin(srv, player);
        }
        if (retoAbierto && retoActual == TipoMomentoOguh.RITUAL_DE_SILENCIO && srv != null) {
            UUID id = player.getUUID();
            long now = srv.getTickCount();
            if (now < tickCambioFase) {
                ServerPlayNetworking.send(player, new OguhSilencioSyncPayload(true, 0.0f, false, true, "Prepárate para guardar silencio"));
            } else if (DESTIERROS_ACTIVOS.containsKey(id)) {
                ServerPlayNetworking.send(player, new OguhSilencioSyncPayload(true, 100.0f, true, false, "¡DESATADO EL DESTIERRO!"));
            } else if (JUGADORES_YA_CASTIGADOS.contains(id)) {
                ServerPlayNetworking.send(player, OguhSilencioSyncPayload.inactivo());
            } else {
                float ruido = RUIDO_JUGADOR.getOrDefault(id, 0.0f);
                boolean enSilencio = estaSobreLana(player) || player.isShiftKeyDown();
                String motivo = ULTIMO_MOTIVO_RUIDO.getOrDefault(id, enSilencio ? "En silencio" : "");
                ServerPlayNetworking.send(player, new OguhSilencioSyncPayload(true, ruido, false, enSilencio, motivo));
            }
        }
        if (retoAbierto && retoActual != null && srv != null) {
            sincronizarHudJugadorInmediato(srv, player);
        }
    }

    public static void onServerStarted(MinecraftServer srv) {
        if (srv == null || secuenciaActiva) {
            return;
        }
        SantuarioOguhSavedData data = SantuarioOguhSavedData.get(srv.overworld());
        if (data.isEmpty()) {
            return;
        }
        for (SantuarioOguhSavedData.BloqueSnapshot snap : data.getBloques()) {
            Identifier dimId = Identifier.tryParse(snap.dimensionId());
            ServerLevel lvl = dimId != null
                    ? srv.getLevel(ResourceKey.create(Registries.DIMENSION, dimId))
                    : srv.overworld();
            if (lvl == null) {
                lvl = srv.overworld();
            }
            lvl.setBlockAndUpdate(snap.pos(), snap.state());
        }
        data.limpiar();
    }

    public static void onServerStopping(MinecraftServer srv) {
        if (srv != null) {
            OguhPendientesSavedData.get(srv.overworld()).forzarGuardado();
            SantuarioOguhSavedData.get(srv.overworld()).forzarGuardado();
        }
        limpiarEstadoEnMemoria();
    }

    public static void limpiarPendientesPersistentes(MinecraftServer srv) {
        if (srv == null) {
            return;
        }
        OguhPendientesSavedData.get(srv.overworld()).limpiarTodos();
    }

    public static void marcarCastigadoLegalmente(UUID uuid) {
        if (uuid != null) {
            JUGADORES_YA_CASTIGADOS.add(uuid);
        }
    }

    public static void registrarCastigoPendienteOguh(MinecraftServer srv, UUID uuid, String tipoCastigo, String tituloCorto, String causaMuerte) {
        if (srv == null || uuid == null || JUGADORES_YA_CASTIGADOS.contains(uuid)) {
            return;
        }
        JUGADORES_YA_CASTIGADOS.add(uuid);
        OguhPendientesSavedData.get(srv.overworld()).registrar(uuid, tipoCastigo, tituloCorto, causaMuerte);
    }

    private static void ejecutarCastigoPendienteAlReconectar(MinecraftServer srv, UUID uuid) {
        if (srv == null || uuid == null) {
            return;
        }
        ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
        if (sp == null || sp.hasDisconnected() || sp.connection == null || !sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        OguhPendientesSavedData.CastigoPendiente pending = OguhPendientesSavedData.get(srv.overworld()).consumir(uuid);
        if (pending == null) {
            return;
        }
        String titulo = !pending.tituloCorto().isBlank() ? pending.tituloCorto() : "Momento Oguh";
        String causa = !pending.causaMuerte().isBlank()
                ? pending.causaMuerte()
                : sp.getScoreboardName() + " huyo de " + titulo + " desconectandose";
        if (OguhPendientesSavedData.TIPO_CORAZON_CALIZ.equals(pending.tipoCastigo())) {
            CalizSangreSavedData.get(srv.overworld()).incrementarCorazonPerdido(uuid);
            CalizSangreManager.aplicarModificadorVida(sp);
            sp.sendOverlayMessage(Component.literal("§4-1 CORAZON DE VIDA MAXIMA"));
            sp.sendSystemMessage(Component.literal("§c[Momento Oguh] §7Castigo pendiente aplicado (" + titulo + "): pierdes 1 corazon de vida maxima."));
            return;
        }
        sp.sendSystemMessage(Component.literal("§c[Momento Oguh] §7Castigo pendiente aplicado (" + titulo + "): huyendo del evento no evitas la sentencia."));
        if (sp instanceof VidasJugadorAccessor accessor) {
            accessor.ruleta$setMensajeMuerteOverride(Component.literal(causa));
        }
        if (sp.level() instanceof ServerLevel sLvl) {
            sp.hurtServer(sLvl, sLvl.damageSources().fellOutOfWorld(), 1.0E6f);
        }
    }

    private static void evaluarFugitivosOguh(MinecraftServer srv) {
        if (fugitivosEvaluados || srv == null || retoActual == null) {
            return;
        }
        fugitivosEvaluados = true;
        String titulo = retoActual.getNombreVisible();
        for (UUID uuid : new ArrayList<>(PARTICIPANTES_INICIALES)) {
            if (JUGADORES_YA_CASTIGADOS.contains(uuid)) {
                continue;
            }
            ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
            boolean offline = (sp == null || sp.hasDisconnected());
            int ticksOffline = TICKS_DESCONECTADO_EVENTO.getOrDefault(uuid, 0);
            switch (retoActual) {
                case FORJA_OGUH -> {
                    if (offline && !ForjaOguhManager.esJugadorSalvado(uuid)) {
                        registrarCastigoPendienteOguh(srv, uuid, OguhPendientesSavedData.TIPO_VIDA, titulo,
                                "Castigo pendiente de " + titulo + " por desconexion");
                    }
                }
                case FIEBRE_DIAMANTE -> {
                    if (offline && !FiebreDiamanteManager.esJugadorSalvado(uuid)) {
                        registrarCastigoPendienteOguh(srv, uuid, OguhPendientesSavedData.TIPO_VIDA, titulo,
                                "Castigo pendiente de " + titulo + " por desconexion");
                    }
                }
                case CALIZ_SANGRE -> {
                    if (offline && CalizSangreManager.debeCastigarAlFinal(uuid)) {
                        registrarCastigoPendienteOguh(srv, uuid, OguhPendientesSavedData.TIPO_CORAZON_CALIZ, titulo,
                                "Deuda pendiente de " + titulo + " por desconexion");
                    }
                }
                case MIASMA_ABISAL, ENTIERRO_EN_VIDA, AHOGO_RITUAL, SANTUARIO_EFIMERO,
                     RULETA_ESPACIAL, SUPERNOVA_OGUH, TORNADOS_ABISMO -> {
                    if (offline) {
                        registrarCastigoPendienteOguh(srv, uuid, OguhPendientesSavedData.TIPO_VIDA, titulo,
                                "Castigo pendiente de " + titulo + " por desconexion");
                    }
                }
                case MIRADA_PROHIBIDA, EL_SUELO_TE_RECLAMA, CARNE_EXPUESTA,
                     LLUVIA_CARMESI, RITUAL_DE_SILENCIO, PORTADOR_DE_LA_MARCA -> {
                    if (offline) {
                        registrarCastigoPendienteOguh(srv, uuid, OguhPendientesSavedData.TIPO_VIDA, titulo,
                                "Castigo pendiente de " + titulo + " por desconexion");
                    } else if (ticksOffline > 400 && sp != null && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                        aplicarCastigoFatalOguh(sp, "§cEVASION DE MOMENTO OGUH (-1 VIDA)",
                                Component.literal(sp.getScoreboardName() + " intento evadir " + titulo + " desconectandose"));
                    }
                }
            }
        }
    }

    public static void onPlayerDisconnect(ServerPlayer player, MinecraftServer srv) {
        if (player == null) {
            return;
        }
        UUID id = player.getUUID();
        ULTIMA_POS_LLUVIA.remove(id);
        ULTIMA_POS_RUIDO.remove(id);
        ESTABA_EN_SUELO_RUIDO.remove(id);
        DEBOUNCE_ACCION_RUIDO.remove(id);

        DestierroServidor destierro = DESTIERROS_ACTIVOS.remove(id);
        if (destierro != null && !destierro.esPrueba() && player.isAlive() && !player.isSpectator() && !player.isCreative()) {
            JUGADORES_YA_CASTIGADOS.add(id);
            if (player instanceof VidasJugadorAccessor accessor) {
                accessor.ruleta$setMensajeMuerteOverride(Component.literal(
                        player.getScoreboardName() + " quebró el silencio y fue arrastrado al abismo por Oguh"
                ));
            }
            player.hurtServer(destierro.level(), destierro.level().damageSources().fellOutOfWorld(), 1.0E6f);
        }

        if (secuenciaActiva && retoAbierto && retoActual == TipoMomentoOguh.PORTADOR_DE_LA_MARCA
                && !portadorFalloDisparado && id.equals(portadorMarcaUuid) && srv != null) {
            registrarCastigoPendienteOguh(
                    srv,
                    id,
                    OguhPendientesSavedData.TIPO_VIDA,
                    "El Portador de la Marca",
                    player.getScoreboardName() + " deserto siendo el Portador de la Marca"
            );
            srv.getPlayerList().broadcastSystemMessage(
                    Component.literal("§c[Momento Oguh] §e" + player.getScoreboardName()
                            + " §cdeserto siendo el Portador de la Marca y recibira su castigo al reconectar. La marca pasa a otro superviviente."),
                    false
            );
            List<ServerPlayer> otrosVivos = new ArrayList<>();
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (!sp.getUUID().equals(id)) {
                    otrosVivos.add(sp);
                }
            }
            elegirPortadorDeLaMarca(otrosVivos);
        }
    }

    public static void onPlayerDeath(ServerPlayer deadPlayer, MinecraftServer srv) {
        if (!secuenciaActiva || deadPlayer == null) {
            return;
        }
        UUID deadId = deadPlayer.getUUID();
        huboSupervivientesEnReto = true;
        JUGADORES_YA_CASTIGADOS.add(deadId);
        JUGADORES_CON_CASTIGO_PENDIENTE.remove(deadId);

        if (retoAbierto && retoActual == TipoMomentoOguh.PORTADOR_DE_LA_MARCA
                && deadId.equals(portadorMarcaUuid) && !portadorFalloDisparado) {
            portadorFalloDisparado = true;
            srv.getPlayerList().broadcastSystemMessage(
                    anuncioOguh("¡El Portador de la Marca ha muerto!",
                            deadPlayer.getScoreboardName(),
                            "Oguh reclama 1 vida de todos los supervivientes..."),
                    false
            );
            enviarCabezazoClientes(srv);
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (!sp.getUUID().equals(deadId) && !JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) {
                    JUGADORES_CON_CASTIGO_PENDIENTE.add(sp.getUUID());
                }
            }
            // Dar 6 segundos para ejecutar la sentencia y cerrar la grieta
            long nuevoFin = srv.getTickCount() + 120L;
            if (nuevoFin < tickFinReto) {
                tickFinReto = nuevoFin;
            }
        }
    }

    public static void onPlayerChangeDimension(ServerPlayer player, ServerLevel origin, ServerLevel destination) {
        if (!secuenciaActiva || !retoAbierto) {
            return;
        }
        boolean bloquearSalida = retoActual == TipoMomentoOguh.SANTUARIO_EFIMERO
                || (retoActual == TipoMomentoOguh.SUPERNOVA_OGUH && !supernovaCompuertaReabierta)
                || (retoActual == TipoMomentoOguh.TORNADOS_ABISMO && TornadosAbismoManager.isPortalBloqueado());
        if (!bloquearSalida) {
            return;
        }
        // Permitir volver al Overworld si alguien estaba en otra dimensión, pero bloquear huir del Overworld
        if (origin.dimension().equals(Level.OVERWORLD) && !destination.dimension().equals(Level.OVERWORLD)) {
            boolean usaBunker = retoActual == TipoMomentoOguh.SUPERNOVA_OGUH
                    || retoActual == TipoMomentoOguh.TORNADOS_ABISMO;
            BlockPos fallbackPos = usaBunker
                    ? BunkerOguhManager.getBunkerOrigin(origin.getServer())
                    : BlockPos.containing(santuarioX, santuarioY, santuarioZ);
            Vec3 back = ULTIMA_POS_SEGURA_OVERWORLD.getOrDefault(player.getUUID(),
                    new Vec3(fallbackPos.getX() + 0.5, fallbackPos.getY() + 1.0, fallbackPos.getZ() + 0.5));
            String msg = retoActual == TipoMomentoOguh.SUPERNOVA_OGUH
                    ? "§cPortales sellados durante la Supernova de Oguh."
                    : "§c§l⛩ ¡Los portales desde el Overworld están sellados durante el Santuario Efímero!";
            String msgFinal = retoActual == TipoMomentoOguh.TORNADOS_ABISMO
                    ? "§cPortales sellados durante los Tornados del Abismo."
                    : msg;
            MinecraftServer srv = origin.getServer();
            if (srv != null) {
                Ruleta_Hardcore.programarTarea(srv.getTickCount() + 1L, () -> {
                    if (player.isAlive() && !player.hasDisconnected()) {
                        BunkerOguhManager.ejecutarConBypassTeletransporte(player.getUUID(), () ->
                                player.teleportTo(origin, back.x, back.y, back.z, Set.of(), player.getYRot(), player.getXRot(), true));
                        player.sendOverlayMessage(Component.literal(msgFinal));
                        origin.playSound(null, back.x, back.y, back.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 1.0f, 0.7f);
                    }
                });
            }
        }
    }

    public static void tick(MinecraftServer srv) {
        long currentTick = srv.getTickCount();
        ultimoTickServidor = currentTick;
        procesarDestierrosActivos(srv, currentTick);

        if (!secuenciaActiva || retoActual == null) {
            return;
        }

        // Esperar a que la animación abra la grieta en el cielo (22.1s)
        if (!retoAbierto) {
            if (currentTick >= tickAperturaGrieta) {
                inicializarFaseJugable(srv, currentTick);
            }
            return;
        }

        for (UUID uuid : PARTICIPANTES_INICIALES) {
            if (JUGADORES_YA_CASTIGADOS.contains(uuid)) {
                continue;
            }
            ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
            if (sp == null || sp.hasDisconnected()) {
                TICKS_DESCONECTADO_EVENTO.put(uuid, TICKS_DESCONECTADO_EVENTO.getOrDefault(uuid, 0) + 1);
            }
        }

        // Procesar castigos letales pendientes (p.ej. caída del Portador de la Marca)
        if (!JUGADORES_CON_CASTIGO_PENDIENTE.isEmpty() && currentTick % 8 == 0) {
            for (UUID uuid : new ArrayList<>(JUGADORES_CON_CASTIGO_PENDIENTE)) {
                ServerPlayer sp = srv.getPlayerList().getPlayer(uuid);
                if (sp == null || sp.hasDisconnected() || !sp.isAlive() || sp.isSpectator() || sp.isCreative()) {
                    JUGADORES_CON_CASTIGO_PENDIENTE.remove(uuid);
                    continue;
                }
                aplicarGolpeAbisalOguh(sp, 8.0f, "§c§l☠ ¡SENTENCIA DE OGUH!");
            }
        }

        switch (retoActual) {
            case MIASMA_ABISAL -> tickMiasmaAbisal(srv, currentTick);
            case ENTIERRO_EN_VIDA -> tickEntierroEnVida(srv, currentTick);
            case AHOGO_RITUAL -> tickAhogoRitual(srv, currentTick);
            case SANTUARIO_EFIMERO -> tickSantuarioEfimero(srv, currentTick);
            case MIRADA_PROHIBIDA -> tickMiradaProhibida(srv, currentTick);
            case RULETA_ESPACIAL -> tickRuletaEspacial(srv, currentTick);
            case EL_SUELO_TE_RECLAMA -> tickElSueloTeReclama(srv, currentTick);
            case PORTADOR_DE_LA_MARCA -> tickPortadorDeLaMarca(srv, currentTick);
            case CARNE_EXPUESTA -> tickCarneExpuesta(srv, currentTick);
            case LLUVIA_CARMESI -> tickLluviaCarmesi(srv, currentTick);
            case RITUAL_DE_SILENCIO -> tickRitualDeSilencio(srv, currentTick);
            case SUPERNOVA_OGUH -> tickSupernovaOguh(srv, currentTick);
            case CALIZ_SANGRE -> {
                boolean terminarCaliz = CalizSangreManager.tick(srv, currentTick);
                tickCambioFase = CalizSangreManager.getTickFin();
                tickFinReto = terminarCaliz ? currentTick : CalizSangreManager.getTickFin() + 40L;
            }
            case TORNADOS_ABISMO -> {
                boolean terminarTornados = TornadosAbismoManager.tick(srv, currentTick);
                tickCambioFase = TornadosAbismoManager.getTickCambioFase();
                tickFinReto = terminarTornados ? currentTick : TornadosAbismoManager.getTickFin();
            }
            case FIEBRE_DIAMANTE -> {
                boolean terminarFiebre = FiebreDiamanteManager.tick(srv, currentTick);
                tickCambioFase = FiebreDiamanteManager.getTickFin();
                tickFinReto = terminarFiebre ? currentTick : FiebreDiamanteManager.getTickFin();
            }
            case FORJA_OGUH -> {
                boolean terminarForja = ForjaOguhManager.tick(srv, currentTick);
                tickCambioFase = ForjaOguhManager.getTickFin();
                tickFinReto = terminarForja ? currentTick : ForjaOguhManager.getTickFin();
            }
        }

        if (currentTick % 4 == 0) {
            sincronizarHudJugadores(srv, currentTick);
        }

        if (retoActual != TipoMomentoOguh.SUPERNOVA_OGUH
                && retoActual != TipoMomentoOguh.TORNADOS_ABISMO
                && huboSupervivientesEnReto && !hayJugadoresNoEspectadores(srv) && DESTIERROS_ACTIVOS.isEmpty()) {
            tickFinReto = Math.min(tickFinReto, currentTick + 102L);
        }

        if (currentTick >= tickFinReto) {
            evaluarFugitivosOguh(srv);
            enviarCierreNarrativoOguh(srv, retoActual);
            detenerYLimpiar(srv, true);
        }
    }

    private static void inicializarFaseJugable(MinecraftServer srv, long currentTick) {
        retoAbierto = true;
        List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);
        huboSupervivientesEnReto = !vivos.isEmpty();
        PARTICIPANTES_INICIALES.clear();
        TICKS_DESCONECTADO_EVENTO.clear();
        fugitivosEvaluados = false;
        for (ServerPlayer sp : vivos) {
            PARTICIPANTES_INICIALES.add(sp.getUUID());
        }

        switch (retoActual) {
            case MIASMA_ABISAL -> {
                duracionFase1Ticks = 180 * 20; // 3:00 min para subir
                duracionFase2Ticks = 15 * 20;  // 15 seg resistiendo arriba
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
                Ruleta_Hardcore.sincronizarLunaSangreClientes(srv);
            }
            case ENTIERRO_EN_VIDA -> {
                duracionFase1Ticks = 180 * 20; // 3:00 min para bajar a Y <= -10
                duracionFase2Ticks = 10 * 20;  // 10 seg de descarga letal desde la grieta
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
            }
            case AHOGO_RITUAL -> {
                duracionFase1Ticks = 150 * 20; // 2:30 min para hallar agua
                duracionFase2Ticks = 20 * 20;  // 20 seg sumergido por completo
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
            }
            case SANTUARIO_EFIMERO -> {
                duracionFase1Ticks = 180 * 20; // 3:00 min para llegar al Santuario
                duracionFase2Ticks = 8 * 20;   // 8 seg de cataclismo fuera del Santuario
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
                generarUbicacionSantuario(srv, vivos);
            }
            case MIRADA_PROHIBIDA -> {
                duracionFase1Ticks = 5 * 20;   // 5 seg de pre-aviso
                duracionFase2Ticks = 90 * 20;  // 1:30 min sin mirar arriba
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
            }
            case RULETA_ESPACIAL -> {
                duracionFase1Ticks = 150 * 20; // 2:30 min para encontrarse tras los TPs
                duracionFase2Ticks = 8 * 20;   // 8 seg de ejecución a quienes no se reunieron
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
                prepararParejasYCentroEspacial(srv, vivos);
                ejecutarPulsoTeleportConfusion(srv, 0);
                tpsConfusionEjecutados = 1;
            }
            case EL_SUELO_TE_RECLAMA -> {
                duracionFase1Ticks = 30 * 20;  // 30 seg de aviso
                duracionFase2Ticks = 60 * 20;  // 1:00 min el suelo natural quema 3 corazones/s
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
            }
            case PORTADOR_DE_LA_MARCA -> {
                duracionFase1Ticks = 90 * 20;  // 1:30 min protegiendo al Portador
                duracionFase2Ticks = 0;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase;
                elegirPortadorDeLaMarca(vivos);
            }
            case CARNE_EXPUESTA -> {
                duracionFase1Ticks = 20 * 20;  // 20 seg para quitarse las 4 piezas
                duracionFase2Ticks = 60 * 20;  // 60 seg sin ninguna pieza de armadura
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
            }
            case LLUVIA_CARMESI -> {
                duracionFase1Ticks = 120 * 20;
                duracionFase2Ticks = 0;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase;
                proximoTickMeteoro = currentTick + 10L;
                proximoCabezazoLluviaTick = currentTick + 140L;
            }
            case RITUAL_DE_SILENCIO -> {
                duracionFase1Ticks = 4 * 20;
                duracionFase2Ticks = 105 * 20;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + duracionFase2Ticks;
                for (ServerPlayer p : vivos) {
                    RUIDO_JUGADOR.put(p.getUUID(), 0.0f);
                    ULTIMA_POS_RUIDO.put(p.getUUID(), p.position());
                    ESTABA_EN_SUELO_RUIDO.put(p.getUUID(), p.onGround());
                    ULTIMO_MOTIVO_RUIDO.put(p.getUUID(), "Silencio inicial");
                }
            }
            case SUPERNOVA_OGUH -> {
                inicializarSupernovaOguh(srv, vivos, currentTick);
            }
            case CALIZ_SANGRE -> {
                duracionFase1Ticks = CalizSangreManager.DURATION_TICKS;
                duracionFase2Ticks = 0;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase + 200L;
                CalizSangreManager.iniciar(srv, vivos, currentTick);
            }
            case TORNADOS_ABISMO -> {
                TornadosAbismoManager.iniciar(srv, vivos, currentTick);
                duracionFase1Ticks = TornadosAbismoManager.getDuracionFase1Ticks();
                duracionFase2Ticks = TornadosAbismoManager.getDuracionMegaCiclonTicks();
                tickCambioFase = TornadosAbismoManager.getTickCambioFase();
                tickFinReto = TornadosAbismoManager.getTickFin();
            }
            case FIEBRE_DIAMANTE -> {
                duracionFase1Ticks = FiebreDiamanteManager.DURATION_TICKS;
                duracionFase2Ticks = 0;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase;
                FiebreDiamanteManager.iniciar(srv, vivos, currentTick);
            }
            case FORJA_OGUH -> {
                duracionFase1Ticks = ForjaOguhManager.DURATION_TICKS;
                duracionFase2Ticks = 0;
                tickCambioFase = currentTick + duracionFase1Ticks;
                tickFinReto = tickCambioFase;
                ForjaOguhManager.iniciar(srv, vivos, currentTick);
            }
        }

        enviarAnuncioNarrativoOguh(srv, retoActual);
        if (retoActual == TipoMomentoOguh.FORJA_OGUH) {
            ForjaOguhManager.enviarAvisosPrivadosIniciales(srv);
        }
        sincronizarHudJugadores(srv, currentTick);
    }

    private static void enviarAnuncioNarrativoOguh(MinecraftServer srv, TipoMomentoOguh reto) {
        if (srv == null || reto == null) {
            return;
        }
        MutableComponent header = Component.literal("☠ MOMENTO OGUH")
                .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xD938FF)));
        String descripcionAnuncio = reto == TipoMomentoOguh.FORJA_OGUH
                ? ForjaOguhManager.getDescripcionHud()
                : reto.getDescripcionHud();
        MutableComponent body = Component.literal("¡El Momento Oguh ha descendido sobre el mundo! Las fuerzas del abismo han desatado el reto ")
                .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2)))
                .append(Component.literal(reto.getNombreVisible())
                        .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFF6B8B))))
                .append(Component.literal(". " + descripcionAnuncio + " ¡Resistan la prueba hasta el final!")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2))));
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        srv.getPlayerList().broadcastSystemMessage(header, false);
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        srv.getPlayerList().broadcastSystemMessage(body, false);
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
    }

    private static void enviarCierreNarrativoOguh(MinecraftServer srv, TipoMomentoOguh reto) {
        if (srv == null || reto == null) {
            return;
        }
        MutableComponent header = Component.literal("✦ MOMENTO OGUH FINALIZADO")
                .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xD938FF)));
        MutableComponent body = Component.literal("La grieta se cierra en el firmamento. El reto ")
                .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2)))
                .append(Component.literal(reto.getNombreVisible())
                        .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFF6B8B))))
                .append(Component.literal(" ha terminado.")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2))));
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        srv.getPlayerList().broadcastSystemMessage(header, false);
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        srv.getPlayerList().broadcastSystemMessage(body, false);
        srv.getPlayerList().broadcastSystemMessage(Component.empty(), false);
    }

    // =========================================================================
    // 1. MIASMA ABISAL (Y >= 220 + 15s resistiendo cabezazos)
    // =========================================================================
    private static void tickMiasmaAbisal(MinecraftServer srv, long currentTick) {
        if (currentTick < tickCambioFase) {
            if (currentTick % 20 == 0) {
                for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                    if (sp.getY() < 220.0) {
                        ((ServerLevel) sp.level()).sendParticles(ParticleTypes.CRIMSON_SPORE,
                                sp.getX(), sp.getY() + 0.3, sp.getZ(), 8, 1.8, 0.4, 1.8, 0.02);
                    }
                }
            }
            return;
        }

        // Fase de resistencia de 15s: cabezazos que empujan ligeramente + daño letal si Y < 220
        if (currentTick == tickCambioFase || (currentTick - tickCambioFase) % 90 == 0) {
            if (currentTick - ultimoCabezazoEmpujeTick >= 60) {
                ultimoCabezazoEmpujeTick = currentTick;
                enviarCabezazoClientes(srv);
                for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                    float ang = ThreadLocalRandom.current().nextFloat() * ((float) Math.PI * 2.0f);
                    Vec3 vel = sp.getDeltaMovement();
                    sp.setDeltaMovement(vel.x + Math.cos(ang) * 0.20, Math.max(vel.y, 0.06), vel.z + Math.sin(ang) * 0.20);
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                }
            }
        }

        if (currentTick % 8 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                boolean aSalvo = sp.level().dimension().equals(Level.OVERWORLD)
                        ? sp.getY() >= 220.0
                        : sp.getY() >= 220.0;
                if (!aSalvo) {
                    aplicarGolpeAbisalOguh(sp, 7.0f, "§c§l☠ ¡EL MIASMA ABISAL TE CONSUME! (Debías estar en Y >= 220)");
                }
            }
        }
    }

    // =========================================================================
    // 2. ENTIERRO EN VIDA (Y <= -10 en Overworld)
    // =========================================================================
    private static void tickEntierroEnVida(MinecraftServer srv, long currentTick) {
        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }
        if (currentTick >= tickCambioFase && currentTick % 8 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                boolean aSalvo = sp.level().dimension().equals(Level.OVERWORLD) && sp.getY() <= -10.0;
                if (!aSalvo) {
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    sLvl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.2, sp.getZ(), 18, 0.35, 0.8, 0.35, 0.04);
                    sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.9f, 0.8f);
                    aplicarGolpeAbisalOguh(sp, 8.0f, "§c§l⚡ ¡RAYO CARMESÍ DE LA GRIETA! (Debías estar en Y <= -10)");
                }
            }
        }
    }

    // =========================================================================
    // 3. AHOGO RITUAL (2:30 búsqueda + 20s cuerpo entero sumergido en agua)
    // =========================================================================
    private static void tickAhogoRitual(MinecraftServer srv, long currentTick) {
        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }
        if (currentTick < tickCambioFase) {
            return;
        }

        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
            boolean sumergidoCompleto = sp.isInWater() && sp.isUnderWater();
            if (sumergidoCompleto) {
                TICKS_FUERA_AGUA_GRACIA.put(sp.getUUID(), 0);
            } else {
                int fuera = TICKS_FUERA_AGUA_GRACIA.getOrDefault(sp.getUUID(), 0) + 1;
                TICKS_FUERA_AGUA_GRACIA.put(sp.getUUID(), fuera);
                if (fuera == 4) {
                    sp.sendOverlayMessage(Component.literal("§c§l⚠ ¡SUMERGE LA CABEZA BAJO EL AGUA INMEDIATAMENTE!"));
                }
                if (fuera >= 10 && currentTick % 8 == 0) {
                    aplicarGolpeAbisalOguh(sp, 7.5f, "§c§l⚠ ¡FALLASTE EL AHOGO RITUAL! Debías mantener todo el cuerpo sumergido.");
                }
            }
        }
    }

    // =========================================================================
    // 4. SANTUARIO EFÍMERO (Coordenadas X/Y/Z + Safe Zone total dentro del círculo)
    // =========================================================================
    private static void generarUbicacionSantuario(MinecraftServer srv, List<ServerPlayer> vivos) {
        ServerLevel overworld = srv.overworld();
        double sumX = 0.0;
        double sumZ = 0.0;
        int count = 0;
        for (ServerPlayer p : vivos) {
            if (p.level().dimension().equals(Level.OVERWORLD)) {
                sumX += p.getX();
                sumZ += p.getZ();
                count++;
            }
        }
        if (count > 0) {
            sumX /= count;
            sumZ /= count;
        } else {
            BlockPos sp = overworld.getRespawnData().pos();
            sumX = sp.getX();
            sumZ = sp.getZ();
        }

        int bestX = (int) Math.round(sumX + 280);
        int bestZ = (int) Math.round(sumZ);
        int bestY = 64;
        boolean halloTierraSeca = false;

        for (int intento = 0; intento < 14; intento++) {
            double ang = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double dist = 255.0 + ThreadLocalRandom.current().nextDouble() * 115.0; // 255..370 bloques
            int cx = (int) Math.round(sumX + Math.cos(ang) * dist);
            int cz = (int) Math.round(sumZ + Math.sin(ang) * dist);
            overworld.getChunk(cx >> 4, cz >> 4);
            int topY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
            BlockState ground = overworld.getBlockState(new BlockPos(cx, topY - 1, cz));
            bestX = cx;
            bestZ = cz;
            bestY = topY;
            if (ground.getFluidState().isEmpty() && !ground.is(Blocks.LAVA) && !ground.is(Blocks.CACTUS) && !ground.is(Blocks.MAGMA_BLOCK)) {
                halloTierraSeca = true;
                break;
            }
        }

        santuarioX = bestX + 0.5;
        santuarioY = bestY;
        santuarioZ = bestZ + 0.5;

        // Si cayó sobre océano/agua, levantar una plataforma ritual temporal de obsidiana llorosa para pelear/refugiarse
        if (!halloTierraSeca) {
            int rPlat = (int) Math.ceil(SANTUARIO_RADIO);
            int py = Math.max(overworld.getSeaLevel(), bestY) - 1;
            santuarioY = py + 1;
            for (int dx = -rPlat; dx <= rPlat; dx++) {
                for (int dz = -rPlat; dz <= rPlat; dz++) {
                    if (dx * dx + dz * dz <= rPlat * rPlat) {
                        BlockPos bp = new BlockPos(bestX + dx, py, bestZ + dz);
                        BlockState prev = overworld.getBlockState(bp);
                        if (!prev.is(Blocks.BEDROCK)) {
                            BLOQUES_TEMPORALES_SANTUARIO.put(bp, prev);
                            overworld.setBlockAndUpdate(bp, (dx * dx + dz * dz >= (rPlat - 1) * (rPlat - 1))
                                    ? Blocks.CRYING_OBSIDIAN.defaultBlockState()
                                    : Blocks.OBSIDIAN.defaultBlockState());
                        }
                    }
                }
            }
            if (!BLOQUES_TEMPORALES_SANTUARIO.isEmpty()) {
                SantuarioOguhSavedData.get(overworld).guardarBloques(
                        overworld.dimension().identifier().toString(),
                        BLOQUES_TEMPORALES_SANTUARIO
                );
            }
        }
    }

    private static void restaurarBloquesSantuario(MinecraftServer srv) {
        if (BLOQUES_TEMPORALES_SANTUARIO.isEmpty()) {
            SantuarioOguhSavedData.get(srv.overworld()).limpiar();
            return;
        }
        ServerLevel overworld = srv.overworld();
        for (Map.Entry<BlockPos, BlockState> e : BLOQUES_TEMPORALES_SANTUARIO.entrySet()) {
            overworld.setBlockAndUpdate(e.getKey(), e.getValue());
        }
        BLOQUES_TEMPORALES_SANTUARIO.clear();
        SantuarioOguhSavedData.get(overworld).limpiar();
    }

    private static void tickSantuarioEfimero(MinecraftServer srv, long currentTick) {
        ServerLevel overworld = srv.overworld();

        // Registrar última posición fuera de portal en Overworld y bloquear entrada a portales
        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            if (sp.level().dimension().equals(Level.OVERWORLD)) {
                BlockState at = sp.level().getBlockState(sp.blockPosition());
                if (at.is(Blocks.NETHER_PORTAL) || at.is(Blocks.END_PORTAL)) {
                    sp.setPortalCooldown(80);
                    Vec3 safe = ULTIMA_POS_SEGURA_OVERWORLD.get(sp.getUUID());
                    if (safe != null) {
                        sp.teleportTo(overworld, safe.x, safe.y, safe.z, Set.of(), sp.getYRot(), sp.getXRot(), true);
                    }
                    sp.sendOverlayMessage(Component.literal("§c§l⛩ ¡Portales bloqueados durante el Santuario Efímero!"));
                } else if (currentTick % 10 == 0) {
                    ULTIMA_POS_SEGURA_OVERWORLD.put(sp.getUUID(), sp.position());
                }
            }
        }

        // Partículas del Círculo Ritual (anillo perimetral + pilares verticales visibles de lejos)
        if (currentTick % 4 == 0) {
            int puntos = 36;
            double rot = (currentTick * 0.035) % (Math.PI * 2.0);
            for (int i = 0; i < puntos; i++) {
                double a = rot + (Math.PI * 2.0 * i) / puntos;
                double px = santuarioX + Math.cos(a) * SANTUARIO_RADIO;
                double pz = santuarioZ + Math.sin(a) * SANTUARIO_RADIO;
                overworld.sendParticles(i % 2 == 0 ? ParticleTypes.WITCH : ParticleTypes.FLAME,
                        px, santuarioY + 0.25, pz, 1, 0.05, 0.12, 0.05, 0.0);
                if (i % 6 == 0) {
                    for (int h = 1; h <= 14; h += 2) {
                        overworld.sendParticles(ParticleTypes.END_ROD, px, santuarioY + h, pz, 1, 0.02, 0.15, 0.02, 0.0);
                    }
                }
            }
        }

        // SAFE ZONE ACTIVA: repeler todos los mobs enemigos y desintegrar proyectiles externos
        if (currentTick % 2 == 0) {
            double scanR = SANTUARIO_RADIO + 2.4;
            AABB zoneBox = new AABB(
                    santuarioX - scanR, santuarioY - 5.0, santuarioZ - scanR,
                    santuarioX + scanR, santuarioY + 10.0, santuarioZ + scanR
            );

            for (Entity ent : overworld.getEntities((Entity) null, zoneBox, Entity::isAlive)) {
                if (ent instanceof Mob mob && esMobHostilParaSafeZone(mob)) {
                    if (mob.getTarget() instanceof Player targetPlayer && estaProtegidoEnSantuario(targetPlayer)) {
                        mob.setTarget(null);
                    }
                    double dx = mob.getX() - santuarioX;
                    double dz = mob.getZ() - santuarioZ;
                    double dist = Math.sqrt(dx * dx + dz * dz);
                    if (dist < SANTUARIO_RADIO + 1.35) {
                        double nx = dist > 0.001 ? (dx / dist) : 1.0;
                        double nz = dist > 0.001 ? (dz / dist) : 0.0;
                        double targetX = santuarioX + nx * (SANTUARIO_RADIO + 1.55);
                        double targetZ = santuarioZ + nz * (SANTUARIO_RADIO + 1.55);
                        mob.setPos(targetX, mob.getY(), targetZ);
                        mob.setDeltaMovement(nx * 0.45, 0.12, nz * 0.45);
                        mob.getNavigation().stop();
                        overworld.sendParticles(ParticleTypes.WITCH, mob.getX(), mob.getY() + 1.0, mob.getZ(), 5, 0.2, 0.3, 0.2, 0.02);
                    }
                } else if (ent instanceof Projectile proj && !(proj instanceof ThrownEnderpearl)) {
                    Entity owner = proj.getOwner();
                    boolean ownerDentro = owner instanceof ServerPlayer ownerSp && estaProtegidoEnSantuario(ownerSp);
                    if (!ownerDentro && esPosicionDentroDeSantuario(overworld, proj.getX(), proj.getY(), proj.getZ(), 0.9)) {
                        overworld.sendParticles(ParticleTypes.WITCH, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15, 0.15, 0.15, 0.02);
                        overworld.playSound(null, proj.getX(), proj.getY(), proj.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.65f, 1.5f);
                        proj.discard();
                    }
                }
            }
        }

        // Castigo letal al terminar el contador para todo jugador fuera de la Safe Zone
        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }
        if (currentTick >= tickCambioFase && currentTick % 8 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                if (!estaProtegidoEnSantuario(sp)) {
                    aplicarGolpeAbisalOguh(sp, 8.5f, "§c§l☠ ¡QUEDASTE FUERA DEL SANTUARIO EFÍMERO!");
                }
            }
        }
    }

    private static boolean esMobHostilParaSafeZone(Mob mob) {
        if (mob instanceof Enemy || mob instanceof HombreRocaEntity || mob instanceof FrogzillaEntity || mob instanceof MimicEntity) {
            return true;
        }
        if (mob instanceof NeutralMob neutral && neutral.isAngry()) {
            return true;
        }
        return mob.getTarget() instanceof Player;
    }

    // =========================================================================
    // 5. MIRADA PROHIBIDA (No mirar por encima del horizonte: pitch < -15°)
    // =========================================================================
    private static void tickMiradaProhibida(MinecraftServer srv, long currentTick) {
        if (currentTick < tickCambioFase) {
            return;
        }

        // Sonidos falsos en lo alto y Phantoms temporales para tentar a levantar la vista
        if ((currentTick - tickCambioFase) % 360 == 20) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                ServerLevel sLvl = (ServerLevel) sp.level();
                sLvl.playSound(null, sp.getX(), sp.getY() + 18.0, sp.getZ(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 1.4f, 0.8f);
                if (sLvl.dimension().equals(Level.OVERWORLD) && sLvl.canSeeSky(sp.blockPosition())) {
                    Entity createdPh = crearEntidadVanilla(sLvl, "phantom");
                    if (createdPh instanceof Phantom ph) {
                        ph.snapTo(sp.getX() + ThreadLocalRandom.current().nextDouble(-8, 8),
                                sp.getY() + 20.0,
                                sp.getZ() + ThreadLocalRandom.current().nextDouble(-8, 8),
                                ThreadLocalRandom.current().nextFloat() * 360.0f, 0.0f);
                        ph.addTag("oguh_temp_mob");
                        ph.addTag("oguh_cazador");
                        ph.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2400, 0, false, false));
                        ph.setTarget(sp);
                        sLvl.addFreshEntity(ph);
                    }
                }
            }
        }

        if (currentTick % 5 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                if (sp.getXRot() < -15.0f) {
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.ENDERMAN_STARE, SoundSource.HOSTILE, 0.65f, 1.35f);
                    aplicarGolpeAbisalOguh(sp, 3.5f, "§c§l⚠ ¡NO MIRES AL CIELO! ¡BAJA LA CÁMARA YA!");
                }
            }
        }
    }

    // =========================================================================
    // 6. RULETA ESPACIAL (TPs múltiples + HUD con cabeza/nombre/coords exactas)
    // =========================================================================
    private static void prepararParejasYCentroEspacial(MinecraftServer srv, List<ServerPlayer> vivos) {
        ServerLevel overworld = srv.overworld();
        double sx = 0.0;
        double sz = 0.0;
        int c = 0;
        for (ServerPlayer p : vivos) {
            if (p.level().dimension().equals(Level.OVERWORLD)) {
                sx += p.getX();
                sz += p.getZ();
                c++;
            }
        }
        if (c > 0) {
            centroEspacialX = sx / c;
            centroEspacialZ = sz / c;
        } else {
            BlockPos spawn = overworld.getRespawnData().pos();
            centroEspacialX = spawn.getX();
            centroEspacialZ = spawn.getZ();
        }

        List<ServerPlayer> barajados = new ArrayList<>(vivos);
        Collections.shuffle(barajados, ThreadLocalRandom.current());

        if (barajados.size() >= 2) {
            modoEcoUnJugador = false;
            for (int i = 0; i + 1 < barajados.size(); i += 2) {
                ServerPlayer a = barajados.get(i);
                ServerPlayer b = barajados.get(i + 1);
                PAREJA_OBJETIVO.put(a.getUUID(), b.getUUID());
                PAREJA_OBJETIVO.put(b.getUUID(), a.getUUID());
            }
            if (barajados.size() % 2 == 1) {
                ServerPlayer impar = barajados.getLast();
                ServerPlayer primero = barajados.getFirst();
                PAREJA_OBJETIVO.put(impar.getUUID(), primero.getUUID());
            }
        } else if (barajados.size() == 1) {
            modoEcoUnJugador = true;
            ServerPlayer unico = barajados.getFirst();
            ecoSolitarioSkinUuid = unico.getUUID();
            ecoSolitarioNombre = unico.getScoreboardName() + " (Eco)";
            Vec3 posEco = buscarPuntoSuperficieSeguro(overworld, centroEspacialX, centroEspacialZ, 135.0, 175.0);
            ecoSolitarioX = posEco.x;
            ecoSolitarioY = posEco.y;
            ecoSolitarioZ = posEco.z;
        }
    }

    private static void ejecutarPulsoTeleportConfusion(MinecraftServer srv, int indicePulso) {
        ServerLevel overworld = srv.overworld();
        List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);
        int n = vivos.size();
        if (n == 0) return;

        double baseAngle = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < n; i++) {
            ServerPlayer sp = vivos.get(i);
            if (BunkerOguhManager.estaProtegidoEnBunker(sp)) {
                BunkerOguhManager.notificarTeletransporteBloqueado(sp);
                continue;
            }
            // Distribuir en ángulos opuestos en el último pulso para garantizar que deban buscarse
            double ang = baseAngle + (Math.PI * 2.0 * i) / Math.max(1, n)
                    + ThreadLocalRandom.current().nextDouble(-0.35, 0.35);
            double minR = (indicePulso == 3) ? 95.0 : 65.0;
            double maxR = (indicePulso == 3) ? 145.0 : 130.0;
            Vec3 dest = buscarPuntoSuperficieSeguro(overworld,
                    modoEcoUnJugador ? ecoSolitarioX : centroEspacialX,
                    modoEcoUnJugador ? ecoSolitarioZ : centroEspacialZ,
                    modoEcoUnJugador ? 135.0 : minR,
                    modoEcoUnJugador ? 175.0 : maxR);

            float randomYaw = ThreadLocalRandom.current().nextFloat() * 360.0f;
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false, true));
            sp.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 50, 3, false, false, false));
            sp.teleportTo(overworld, dest.x, dest.y, dest.z, Set.of(), randomYaw, 0.0f, true);
            overworld.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 1.0, dest.z, 35, 0.4, 0.8, 0.4, 0.25);
            overworld.playSound(null, dest.x, dest.y, dest.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1.1f, 0.75f + 0.1f * indicePulso);
            sp.sendOverlayMessage(Component.literal("✦ ¡Desorientación espacial de Oguh (" + (indicePulso + 1) + "/4)!").withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(0xF0ABFC).withBold(true)));
        }
    }

    private static Vec3 buscarPuntoSuperficieSeguro(ServerLevel overworld, double cx, double cz, double minDist, double maxDist) {
        int fallbackX = (int) Math.round(cx + minDist);
        int fallbackZ = (int) Math.round(cz);
        int fallbackY = 64;

        for (int intento = 0; intento < 12; intento++) {
            double ang = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
            double r = minDist + ThreadLocalRandom.current().nextDouble() * Math.max(5.0, maxDist - minDist);
            int bx = (int) Math.round(cx + Math.cos(ang) * r);
            int bz = (int) Math.round(cz + Math.sin(ang) * r);
            overworld.getChunk(bx >> 4, bz >> 4);
            int topY = overworld.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
            BlockState ground = overworld.getBlockState(new BlockPos(bx, topY - 1, bz));
            fallbackX = bx;
            fallbackZ = bz;
            fallbackY = topY;
            if (!ground.is(Blocks.LAVA) && !ground.is(Blocks.CACTUS) && !ground.is(Blocks.MAGMA_BLOCK) && ground.getFluidState().isEmpty()) {
                return new Vec3(bx + 0.5, topY + 0.1, bz + 0.5);
            }
        }
        return new Vec3(fallbackX + 0.5, fallbackY + 0.1, fallbackZ + 0.5);
    }

    private static void tickRuletaEspacial(MinecraftServer srv, long currentTick) {
        long elapsed = currentTick - tickAperturaGrieta;
        // 4 teletransportes desorientadores en los primeros ~10.5 segundos (ticks 0, 70, 140, 210)
        if (tpsConfusionEjecutados < 4 && elapsed >= tpsConfusionEjecutados * 70L) {
            ejecutarPulsoTeleportConfusion(srv, tpsConfusionEjecutados);
            tpsConfusionEjecutados++;
        }

        // En modo un solo jugador, mostrar columna de partículas en las coordenadas del Eco objetivo
        if (modoEcoUnJugador && currentTick % 5 == 0) {
            ServerLevel ow = srv.overworld();
            for (int h = 0; h <= 10; h += 2) {
                ow.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, ecoSolitarioX, ecoSolitarioY + 0.4 + h, ecoSolitarioZ, 2, 0.25, 0.2, 0.25, 0.01);
            }
            ow.sendParticles(ParticleTypes.END_ROD, ecoSolitarioX, ecoSolitarioY + 1.2, ecoSolitarioZ, 4, 0.4, 0.6, 0.4, 0.02);
        }

        // Reasignar objetivo si algún compañero se desconectó a mitad del reto
        if (!modoEcoUnJugador && currentTick % 20 == 0) {
            List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);
            for (ServerPlayer sp : vivos) {
                UUID targetId = PAREJA_OBJETIVO.get(sp.getUUID());
                ServerPlayer target = targetId != null ? srv.getPlayerList().getPlayer(targetId) : null;
                if (target == null || target.hasDisconnected() || target.isSpectator()) {
                    for (ServerPlayer candidato : vivos) {
                        if (!candidato.getUUID().equals(sp.getUUID())) {
                            PAREJA_OBJETIVO.put(sp.getUUID(), candidato.getUUID());
                            break;
                        }
                    }
                }
            }
        }

        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }
        if (currentTick >= tickCambioFase && currentTick % 8 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                if (!cumpleDistanciaRuletaEspacial(srv, sp)) {
                    aplicarGolpeAbisalOguh(sp, 8.5f, "§c§l☠ ¡NO LOGRASTE REUNIRTE CON TU OBJETIVO A TIEMPO!");
                }
            }
        }
    }

    private static boolean cumpleDistanciaRuletaEspacial(MinecraftServer srv, ServerPlayer sp) {
        if (modoEcoUnJugador) {
            if (!sp.level().dimension().equals(Level.OVERWORLD)) return false;
            return sp.position().distanceTo(new Vec3(ecoSolitarioX, ecoSolitarioY, ecoSolitarioZ)) <= DISTANCIA_VINCULO_ESPACIAL;
        }
        UUID targetId = PAREJA_OBJETIVO.get(sp.getUUID());
        if (targetId == null) return true;
        ServerPlayer target = srv.getPlayerList().getPlayer(targetId);
        if (target == null || target.hasDisconnected() || target.isSpectator()) {
            return true;
        }
        if (!sp.level().dimension().equals(target.level().dimension())) {
            return false;
        }
        return sp.distanceTo(target) <= DISTANCIA_VINCULO_ESPACIAL;
    }

    // =========================================================================
    // 7. EL SUELO TE RECLAMA (30s aviso + 60s terreno natural quema 3 corazones/s)
    // =========================================================================
    private static void tickElSueloTeReclama(MinecraftServer srv, long currentTick) {
        if (currentTick < tickCambioFase) {
            if (tickCambioFase - currentTick <= 100L && currentTick % 6 == 0) {
                for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                    ((ServerLevel) sp.level()).sendParticles(ParticleTypes.LAVA,
                            sp.getX(), sp.getY() + 0.05, sp.getZ(), 3, 1.4, 0.05, 1.4, 0.0);
                }
            }
            return;
        }

        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }

        // 3.0 de daño cada 10 ticks = 6.0 de daño por segundo (exactamente 3 corazones/segundo ignorando armadura)
        if (currentTick % 10 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                if (estaPisandoSueloNaturalPeligroso(sp)) {
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    sLvl.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 0.1, sp.getZ(), 14, 0.3, 0.1, 0.3, 0.03);
                    sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.65f, 0.85f);
                    aplicarGolpeAbisalOguh(sp, 3.0f, "§c§l⚠ ¡EL SUELO NATURAL TE QUEMA! ¡Sube a bloques procesados o barco!");
                }
            }
        }
    }

    private static boolean estaPisandoSueloNaturalPeligroso(ServerPlayer sp) {
        if (sp.getVehicle() != null || sp.isInWater() || sp.onClimbable() || !sp.onGround()) {
            return false;
        }
        BlockPos below = sp.getBlockPosBelowThatAffectsMyMovement();
        BlockState state = sp.level().getBlockState(below);
        return esBloqueNaturalReclamado(state);
    }

    private static boolean esBloqueNaturalReclamado(BlockState s) {
        if (s.isAir()) return false;
        // Bloques procesados/seguros explícitos
        if (s.is(BlockTags.PLANKS) || s.is(BlockTags.SLABS) || s.is(BlockTags.STAIRS)
                || s.is(BlockTags.WOOL) || s.is(BlockTags.WOOL_CARPETS) || s.is(BlockTags.LEAVES)
                || s.is(BlockTags.STONE_BRICKS) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCES)
                || s.is(Blocks.COBBLESTONE) || s.is(Blocks.COBBLED_DEEPSLATE) || s.is(Blocks.BRICKS)
                || s.is(Blocks.NETHER_BRICKS) || s.is(Blocks.SCAFFOLDING)) {
            return false;
        }
        return s.is(BlockTags.DIRT)
                || s.is(BlockTags.SAND)
                || s.is(BlockTags.TERRACOTTA)
                || s.is(BlockTags.BASE_STONE_OVERWORLD)
                || s.is(BlockTags.BASE_STONE_NETHER)
                || s.is(BlockTags.NYLIUM)
                || s.is(BlockTags.ICE)
                || s.is(BlockTags.SNOW)
                || esBloqueMineralNatural(s)
                || s.is(Blocks.DIRT_PATH) || s.is(Blocks.FARMLAND) || s.is(Blocks.GRAVEL)
                || s.is(Blocks.CLAY) || s.is(Blocks.SANDSTONE) || s.is(Blocks.RED_SANDSTONE)
                || s.is(Blocks.CALCITE) || s.is(Blocks.DRIPSTONE_BLOCK)
                || s.is(Blocks.SOUL_SAND) || s.is(Blocks.SOUL_SOIL)
                || s.is(Blocks.END_STONE) || s.is(Blocks.BEDROCK);
    }

    // =========================================================================
    // 8. EL PORTADOR DE LA MARCA (Mobs vanilla modificados y balanceados)
    // =========================================================================
    private static void elegirPortadorDeLaMarca(List<ServerPlayer> vivos) {
        if (vivos.isEmpty()) {
            portadorMarcaUuid = null;
            portadorMarcaNombre = "Nadie";
            return;
        }
        ServerPlayer elegido = vivos.get(ThreadLocalRandom.current().nextInt(vivos.size()));
        portadorMarcaUuid = elegido.getUUID();
        portadorMarcaNombre = elegido.getScoreboardName();
        elegido.addEffect(new MobEffectInstance(MobEffects.GLOWING, 90 * 20 + 40, 0, false, true, true));
        elegido.sendOverlayMessage(Component.literal("§c§l☠ ¡ERES EL PORTADOR DE LA MARCA! §e¡Sobrevive 1:30 min!"));
    }

    private static void tickPortadorDeLaMarca(MinecraftServer srv, long currentTick) {
        if (portadorFalloDisparado) {
            return;
        }

        ServerPlayer portador = portadorMarcaUuid != null ? srv.getPlayerList().getPlayer(portadorMarcaUuid) : null;
        if (portador == null || portador.hasDisconnected() || portador.isSpectator()) {
            List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);
            if (!vivos.isEmpty()) {
                elegirPortadorDeLaMarca(vivos);
                portador = srv.getPlayerList().getPlayer(portadorMarcaUuid);
            } else {
                return;
            }
        }

        if (portador == null) return;
        ServerLevel sLvl = (ServerLevel) portador.level();

        if (currentTick % 5 == 0) {
            sLvl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, portador.getX(), portador.getY() + 2.35, portador.getZ(), 5, 0.25, 0.15, 0.25, 0.01);
            sLvl.sendParticles(ParticleTypes.CRIMSON_SPORE, portador.getX(), portador.getY() + 1.1, portador.getZ(), 6, 0.4, 0.6, 0.4, 0.02);
        }

        // 3 oleadas balanceadas en los segundos 3s, 30s y 58s
        long elapsed = currentTick - tickAperturaGrieta;
        long[] ticksOleadas = { 60L, 600L, 1160L };
        if (oleadasMarcaLanzadas < ticksOleadas.length && elapsed >= ticksOleadas[oleadasMarcaLanzadas]) {
            invocarOleadaCazadoresBalanceada(sLvl, portador, oleadasMarcaLanzadas, obtenerJugadoresSupervivenciaVivos(srv).size());
            oleadasMarcaLanzadas++;
        }
    }

    private static void invocarOleadaCazadoresBalanceada(ServerLevel sLvl, ServerPlayer objetivo, int numOleada, int totalJugadores) {
        List<Mob> activosCerca = sLvl.getEntitiesOfClass(Mob.class, objetivo.getBoundingBox().inflate(40.0),
                m -> m.isAlive() && m.entityTags().contains("oguh_cazador"));
        if (activosCerca.size() >= 8) {
            return;
        }

        int cantidad = Math.min(8 - activosCerca.size(), (totalJugadores <= 1) ? 3 : 5);
        sLvl.playSound(null, objetivo.getX(), objetivo.getY(), objetivo.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.65f, 1.35f);

        for (int i = 0; i < cantidad; i++) {
            double ang = (Math.PI * 2.0 * i) / cantidad + ThreadLocalRandom.current().nextDouble(-0.35, 0.35);
            double dist = 11.0 + ThreadLocalRandom.current().nextDouble() * 6.0;
            int sx = (int) Math.round(objetivo.getX() + Math.cos(ang) * dist);
            int sz = (int) Math.round(objetivo.getZ() + Math.sin(ang) * dist);
            int sy = encontrarYSpawnCercano(sLvl, sx, (int) Math.round(objetivo.getY()), sz);

            Mob cazador = null;
            if (i % 3 == 1) {
                Entity createdSk = crearEntidadVanilla(sLvl, numOleada >= 2 ? "stray" : "skeleton");
                if (createdSk instanceof Mob sk) {
                    equiparArqueroOguh(sk, sLvl, numOleada);
                    cazador = sk;
                }
            } else if (i == cantidad - 1 && numOleada >= 1 && totalJugadores >= 2) {
                Entity createdWs = crearEntidadVanilla(sLvl, "wither_skeleton");
                if (createdWs instanceof WitherSkeleton ws) {
                    equiparGuardiaWitherBalanceado(ws, sLvl);
                    cazador = ws;
                }
            } else {
                Entity createdZ = crearEntidadVanilla(sLvl, "zombie");
                if (createdZ instanceof Zombie z) {
                    z.setBaby(false);
                    equiparGuerreroZombieOguh(z, sLvl, numOleada);
                    cazador = z;
                }
            }
            if (cazador == null) continue;

            // Etiquetas antes de addFreshEntity para no heredar buffs rotos de Nivel 5/6
            cazador.addTag("oguh_temp_mob");
            cazador.addTag("oguh_cazador");
            cazador.snapTo(sx + 0.5, sy, sz + 0.5, ThreadLocalRandom.current().nextFloat() * 360.0f, 0.0f);
            cazador.setTarget(objetivo);
            sLvl.addFreshEntity(cazador);
            sLvl.sendParticles(ParticleTypes.FLAME, sx + 0.5, sy + 1.0, sz + 0.5, 16, 0.3, 0.6, 0.3, 0.03);
        }
    }

    private static void equiparGuerreroZombieOguh(Mob z, ServerLevel level, int oleada) {
        ItemStack helmet = new ItemStack(oleada >= 1 ? Items.IRON_HELMET : Items.CHAINMAIL_HELMET);
        ItemStack chest = new ItemStack(oleada >= 2 ? Items.IRON_CHESTPLATE : Items.CHAINMAIL_CHESTPLATE);
        ItemStack legs = new ItemStack(Items.CHAINMAIL_LEGGINGS);
        ItemStack boots = new ItemStack(Items.IRON_BOOTS);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);

        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.PROTECTION).ifPresent(prot -> {
                helmet.enchant(prot, 2);
                chest.enchant(prot, oleada >= 2 ? 2 : 1);
            });
            reg.get(Enchantments.SHARPNESS).ifPresent(sharp -> sword.enchant(sharp, 2));
            if (oleada >= 1) {
                reg.get(Enchantments.FIRE_ASPECT).ifPresent(fire -> sword.enchant(fire, 1));
            }
        });

        z.setItemSlot(EquipmentSlot.HEAD, helmet);
        z.setItemSlot(EquipmentSlot.CHEST, chest);
        z.setItemSlot(EquipmentSlot.LEGS, legs);
        z.setItemSlot(EquipmentSlot.FEET, boots);
        z.setItemSlot(EquipmentSlot.MAINHAND, sword);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            z.setDropChance(slot, 0.0f);
        }
        z.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 0, false, true));
        z.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2400, 0, false, false));
        if (oleada >= 2) {
            z.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 2400, 0, false, true));
        }
    }

    private static void equiparArqueroOguh(Mob sk, ServerLevel level, int oleada) {
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        ItemStack chest = new ItemStack(Items.CHAINMAIL_CHESTPLATE);
        ItemStack bow = new ItemStack(Items.BOW);

        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.PROTECTION).ifPresent(prot -> {
                helmet.enchant(prot, 2);
                chest.enchant(prot, 1);
            });
            reg.get(Enchantments.POWER).ifPresent(pow -> bow.enchant(pow, oleada >= 1 ? 2 : 1));
            reg.get(Enchantments.PUNCH).ifPresent(punch -> bow.enchant(punch, 1));
        });

        sk.setItemSlot(EquipmentSlot.HEAD, helmet);
        sk.setItemSlot(EquipmentSlot.CHEST, chest);
        sk.setItemSlot(EquipmentSlot.MAINHAND, bow);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            sk.setDropChance(slot, 0.0f);
        }
        sk.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 0, false, true));
        sk.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 2400, 0, false, false));
    }

    private static void equiparGuardiaWitherBalanceado(WitherSkeleton ws, ServerLevel level) {
        ItemStack helmet = new ItemStack(Items.CHAINMAIL_HELMET);
        ItemStack chest = new ItemStack(Items.IRON_CHESTPLATE);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);

        level.registryAccess().lookup(Registries.ENCHANTMENT).ifPresent(reg -> {
            reg.get(Enchantments.PROTECTION).ifPresent(prot -> chest.enchant(prot, 2));
            reg.get(Enchantments.SHARPNESS).ifPresent(sharp -> sword.enchant(sharp, 2));
        });

        ws.setItemSlot(EquipmentSlot.HEAD, helmet);
        ws.setItemSlot(EquipmentSlot.CHEST, chest);
        ws.setItemSlot(EquipmentSlot.MAINHAND, sword);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ws.setDropChance(slot, 0.0f);
        }
        ws.addEffect(new MobEffectInstance(MobEffects.SPEED, 2400, 0, false, true));
    }

    // =========================================================================
    // 9. CARNE EXPUESTA (20s para quitarse las 4 armaduras + 60s sin ninguna)
    // =========================================================================
    private static void tickCarneExpuesta(MinecraftServer srv, long currentTick) {
        if (currentTick < tickCambioFase) {
            if (currentTick % 10 == 0) {
                for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                    int piezas = contarPiezasArmadura(sp);
                    if (piezas > 0) {
                        ServerLevel sLvl = (ServerLevel) sp.level();
                        sLvl.sendParticles(ParticleTypes.ELECTRIC_SPARK, sp.getX(), sp.getY() + 1.0, sp.getZ(), 10, 0.35, 0.5, 0.35, 0.05);
                        sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.7f, 1.6f);
                    }
                }
            }
            return;
        }

        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }

        // Invocar pequeños grupos de hostiles básicos en los segundos 2s y 28s de la fase activa
        long activeElapsed = currentTick - tickCambioFase;
        if ((oleadasSecundariasLanzadas == 0 && activeElapsed >= 40L)
                || (oleadasSecundariasLanzadas == 1 && activeElapsed >= 560L)) {
            oleadasSecundariasLanzadas++;
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                ServerLevel sLvl = (ServerLevel) sp.level();
                for (int i = 0; i < 2; i++) {
                    double ang = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
                    int sx = (int) Math.round(sp.getX() + Math.cos(ang) * 14.0);
                    int sz = (int) Math.round(sp.getZ() + Math.sin(ang) * 14.0);
                    int sy = encontrarYSpawnCercano(sLvl, sx, (int) Math.round(sp.getY()), sz);
                    Entity createdMob = crearEntidadVanilla(sLvl, i == 0 ? "zombie" : "spider");
                    if (createdMob instanceof Mob m) {
                        m.addTag("oguh_temp_mob");
                        m.addTag("oguh_cazador");
                        if (m instanceof Zombie z) {
                            z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
                            z.setDropChance(EquipmentSlot.HEAD, 0.0f);
                        }
                        m.addEffect(new MobEffectInstance(MobEffects.SPEED, 1400, 0, false, false));
                        m.snapTo(sx + 0.5, sy, sz + 0.5, 0.0f, 0.0f);
                        m.setTarget(sp);
                        sLvl.addFreshEntity(m);
                    }
                }
            }
        }

        if (currentTick % 6 == 0) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) continue;
                if (contarPiezasArmadura(sp) > 0) {
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    sLvl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, sp.getX(), sp.getY() + 1.0, sp.getZ(), 20, 0.35, 0.6, 0.35, 0.08);
                    sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.75f, 1.25f);
                    aplicarGolpeAbisalOguh(sp, 8.0f, "§c§l☠ ¡CARNE EXPUESTA! ¡Llevar armadura equipada es letal!");
                }
            }
        }
    }

    private static int contarPiezasArmadura(ServerPlayer sp) {
        int count = 0;
        if (!sp.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) count++;
        if (!sp.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) count++;
        if (!sp.getItemBySlot(EquipmentSlot.LEGS).isEmpty()) count++;
        if (!sp.getItemBySlot(EquipmentSlot.FEET).isEmpty()) count++;
        return count;
    }

    // =========================================================================
    // 10. LLUVIA CARMESÍ (2:00 min meteoros rastreadores + círculo 2s + fuego morado)
    // =========================================================================
    private static void tickLluviaCarmesi(MinecraftServer srv, long currentTick) {
        long elapsed = currentTick - tickAperturaGrieta;
        if (currentTick >= proximoCabezazoLluviaTick) {
            proximoCabezazoLluviaTick = currentTick + 160L;
            enviarCabezazoClientes(srv);
        }

        if (currentTick >= proximoTickMeteoro) {
            long intervalo = elapsed < 900L ? 28L : (elapsed < 1800L ? 22L : 18L);
            proximoTickMeteoro = currentTick + intervalo;

            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) {
                    continue;
                }
                ServerLevel sLvl = (ServerLevel) sp.level();
                int activosCerca = 0;
                for (MeteoroPendiente mp : METEOROS_PENDIENTES) {
                    if (mp.level() == sLvl) {
                        double dx = mp.impactX() - sp.getX();
                        double dz = mp.impactZ() - sp.getZ();
                        if (dx * dx + dz * dz <= 256.0) {
                            activosCerca++;
                        }
                    }
                }
                if (activosCerca >= 9) {
                    continue;
                }

                Vec3 prevPos = ULTIMA_POS_LLUVIA.getOrDefault(sp.getUUID(), sp.position());
                double vx = sp.getX() - prevPos.x;
                double vz = sp.getZ() - prevPos.z;
                double leadX = Mth.clamp(vx * 6.0, -3.2, 3.2);
                double leadZ = Mth.clamp(vz * 6.0, -3.2, 3.2);
                double targetX = sp.getX() + leadX + ThreadLocalRandom.current().nextDouble(-0.9, 0.9);
                double targetZ = sp.getZ() + leadZ + ThreadLocalRandom.current().nextDouble(-0.9, 0.9);
                lanzarMeteoroEn(srv, sLvl, targetX, sp.getY(), targetZ, currentTick);

                int laterales = elapsed < 900L ? 1 : (elapsed < 1800L ? (ThreadLocalRandom.current().nextBoolean() ? 2 : 1) : 2);
                for (int i = 0; i < laterales; i++) {
                    double ang = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
                    double dist = 3.2 + ThreadLocalRandom.current().nextDouble() * 4.6;
                    double lx = sp.getX() + Math.cos(ang) * dist;
                    double lz = sp.getZ() + Math.sin(ang) * dist;
                    lanzarMeteoroEn(srv, sLvl, lx, sp.getY(), lz, currentTick);
                }
            }
        }

        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            ULTIMA_POS_LLUVIA.put(sp.getUUID(), sp.position());
        }

        var mit = METEOROS_PENDIENTES.iterator();
        while (mit.hasNext()) {
            MeteoroPendiente m = mit.next();
            if (currentTick < m.tickImpacto()) {
                continue;
            }
            mit.remove();
            ServerLevel sLvl = m.level();
            sLvl.playSound(null, m.impactX(), m.impactY(), m.impactZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.85f, 1.18f);
            sLvl.playSound(null, m.impactX(), m.impactY(), m.impactZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 0.95f, 0.65f);
            sLvl.sendParticles(ParticleTypes.EXPLOSION, m.impactX(), m.impactY() + 0.4, m.impactZ(), 2, 0.35, 0.25, 0.35, 0.02);
            sLvl.sendParticles(ParticleTypes.WITCH, m.impactX(), m.impactY() + 0.5, m.impactZ(), 26, 1.1, 0.6, 1.1, 0.06);
            sLvl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.impactX(), m.impactY() + 0.4, m.impactZ(), 18, 0.9, 0.45, 0.9, 0.05);

            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (sp.level() != sLvl || JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) {
                    continue;
                }
                double dx = sp.getX() - m.impactX();
                double dz = sp.getZ() - m.impactZ();
                double distXZ = Math.sqrt(dx * dx + dz * dz);
                if (distXZ <= m.radius() && Math.abs(sp.getY() - m.impactY()) <= 3.2) {
                    float dano = distXZ <= 1.5 ? 7.0f : 5.0f;
                    aplicarGolpeAbisalConCausa(
                            sp,
                            dano,
                            "§c§l☄ ¡IMPACTO DE METEORO CARMESÍ!",
                            Component.literal(sp.getScoreboardName() + " fue pulverizado por un meteoro de la Lluvia Carmesí")
                    );
                    double nx = distXZ > 0.05 ? dx / distXZ : 0.0;
                    double nz = distXZ > 0.05 ? dz / distXZ : 0.0;
                    Vec3 vel = sp.getDeltaMovement();
                    sp.setDeltaMovement(vel.x + nx * 0.38, Math.max(vel.y, 0.22), vel.z + nz * 0.38);
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                }
            }

            ZONAS_FUEGO_MORADO.add(new ZonaFuegoMorado(sLvl, m.impactX(), m.impactY(), m.impactZ(), 2.35f, currentTick + 100L));
        }

        var zit = ZONAS_FUEGO_MORADO.iterator();
        while (zit.hasNext()) {
            ZonaFuegoMorado z = zit.next();
            if (currentTick >= z.tickExpiracion()) {
                zit.remove();
            }
        }

        if (currentTick % 10 == 0 && !ZONAS_FUEGO_MORADO.isEmpty()) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) {
                    continue;
                }
                if (estaEnZonaFuegoMorado(sp)) {
                    ServerLevel sLvl = (ServerLevel) sp.level();
                    sp.igniteForTicks(25);
                    sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.55f, 1.15f);
                    aplicarGolpeAbisalConCausa(
                            sp,
                            2.0f,
                            "§5§l⚠ ¡FUEGO MORADO DE OGUH! ¡Sal del área quemada!",
                            Component.literal(sp.getScoreboardName() + " se consumió en el fuego morado de Oguh")
                    );
                }
            }
        }
    }

    private static void lanzarMeteoroEn(MinecraftServer srv, ServerLevel sLvl, double targetX, double refY, double targetZ, long currentTick) {
        int bx = (int) Math.floor(targetX);
        int bz = (int) Math.floor(targetZ);
        double impactY = encontrarSuperficieMeteoro(sLvl, bx, (int) Math.floor(refY), bz);
        double startX = targetX + ThreadLocalRandom.current().nextDouble(-7.0, 7.0);
        double startY = impactY + 34.0;
        double startZ = targetZ + ThreadLocalRandom.current().nextDouble(-7.0, 7.0);
        float radius = 2.75f;

        METEOROS_PENDIENTES.add(new MeteoroPendiente(sLvl, startX, startY, startZ, targetX, impactY, targetZ, radius, currentTick + 40L));
        sLvl.playSound(null, targetX, impactY, targetZ, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 0.45f, 1.75f);

        String dimId = sLvl.dimension().identifier().toString();
        OguhMeteoroPayload payload = new OguhMeteoroPayload(false, dimId, startX, startY, startZ, targetX, impactY, targetZ, radius, 2000, 5000);
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            if (p.level() == sLvl && p.distanceToSqr(targetX, impactY, targetZ) <= 110.0 * 110.0) {
                ServerPlayNetworking.send(p, payload);
            }
        }
    }

    private static double encontrarSuperficieMeteoro(ServerLevel level, int bx, int refY, int bz) {
        level.getChunk(bx >> 4, bz >> 4);
        int maxY = Math.min(level.getMaxY() - 2, refY + 6);
        int minY = Math.max(level.getMinY() + 1, refY - 12);
        for (int y = maxY; y >= minY; y--) {
            BlockPos pos = new BlockPos(bx, y, bz);
            BlockState below = level.getBlockState(pos.below());
            BlockState at = level.getBlockState(pos);
            boolean sueloValido = !below.isAir() || !below.getFluidState().isEmpty();
            boolean espacioLibre = at.isAir() || !at.getFluidState().isEmpty();
            if (sueloValido && espacioLibre) {
                return y;
            }
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
    }

    private static boolean estaEnCirculoMeteoro(ServerPlayer sp) {
        for (MeteoroPendiente m : METEOROS_PENDIENTES) {
            if (m.level() == sp.level()) {
                double dx = sp.getX() - m.impactX();
                double dz = sp.getZ() - m.impactZ();
                if (dx * dx + dz * dz <= m.radius() * m.radius() && Math.abs(sp.getY() - m.impactY()) <= 3.2) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean estaEnZonaFuegoMorado(ServerPlayer sp) {
        for (ZonaFuegoMorado z : ZONAS_FUEGO_MORADO) {
            if (z.level() == sp.level()) {
                double dx = sp.getX() - z.x();
                double dz = sp.getZ() - z.z();
                if (dx * dx + dz * dz <= z.radius() * z.radius() && sp.getY() >= z.y() - 0.8 && sp.getY() <= z.y() + 1.8) {
                    return true;
                }
            }
        }
        return false;
    }

    // =========================================================================
    // 11. RITUAL DE SILENCIO + ANIMACIÓN DE DESTIERRO
    // =========================================================================
    private static void tickRitualDeSilencio(MinecraftServer srv, long currentTick) {
        if (currentTick == tickCambioFase) {
            enviarCabezazoClientes(srv);
        }

        if (currentTick < tickCambioFase) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                ULTIMA_POS_RUIDO.put(sp.getUUID(), sp.position());
                ESTABA_EN_SUELO_RUIDO.put(sp.getUUID(), sp.onGround());
                if (currentTick % 2 == 0) {
                    ServerPlayNetworking.send(sp, new OguhSilencioSyncPayload(true, 0.0f, false, true, "Prepárate para guardar silencio"));
                }
            }
            return;
        }

        for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
            UUID id = sp.getUUID();
            if (DESTIERROS_ACTIVOS.containsKey(id)) {
                RUIDO_JUGADOR.put(id, 100.0f);
                if (currentTick % 2 == 0) {
                    ServerPlayNetworking.send(sp, new OguhSilencioSyncPayload(true, 100.0f, true, false, "¡DESATADO EL DESTIERRO!"));
                }
                continue;
            }
            if (JUGADORES_YA_CASTIGADOS.contains(id)) {
                RUIDO_JUGADOR.put(id, 0.0f);
                if (currentTick % 10 == 0) {
                    ServerPlayNetworking.send(sp, OguhSilencioSyncPayload.inactivo());
                }
                continue;
            }

            Vec3 prev = ULTIMA_POS_RUIDO.getOrDefault(id, sp.position());
            boolean wasOnGround = ESTABA_EN_SUELO_RUIDO.getOrDefault(id, sp.onGround());
            double dx = sp.getX() - prev.x;
            double dy = sp.getY() - prev.y;
            double dz = sp.getZ() - prev.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);

            ULTIMA_POS_RUIDO.put(id, sp.position());
            ESTABA_EN_SUELO_RUIDO.put(id, sp.onGround());

            boolean sobreLana = estaSobreLana(sp);
            boolean agachado = sp.isShiftKeyDown() || sp.isCrouching();
            boolean haciendoRuido = false;
            String motivo = sobreLana ? "En silencio sobre lana" : (agachado ? "En silencio (agachado)" : "En silencio");

            float ruido = RUIDO_JUGADOR.getOrDefault(id, 0.0f);
            float incremento = 0.0f;

            if (horiz <= 3.5) {
                if (wasOnGround && !sp.onGround() && dy > 0.11 && !sobreLana && !sp.isInWater()) {
                    incremento += 15.0f;
                    motivo = "¡Saltar hace ruido!";
                    haciendoRuido = true;
                    ((ServerLevel) sp.level()).sendParticles(ParticleTypes.SCULK_CHARGE_POP, sp.getX(), sp.getY() + 0.15, sp.getZ(), 5, 0.2, 0.05, 0.2, 0.02);
                } else if (!wasOnGround && sp.onGround() && !sobreLana && sp.fallDistance > 1.6f) {
                    incremento += 10.0f;
                    motivo = "¡Caída ruidosa!";
                    haciendoRuido = true;
                }

                if (horiz > 0.035) {
                    if (!sobreLana && !agachado) {
                        if (sp.isSprinting()) {
                            incremento += 1.35f;
                            motivo = "¡Correr alerta a Oguh!";
                            haciendoRuido = true;
                        } else {
                            incremento += 0.55f;
                            motivo = "¡Camina con Shift o sobre lana!";
                            haciendoRuido = true;
                        }
                    }
                }
            }

            if (incremento > 0.0f) {
                ruido = Math.min(100.0f, ruido + incremento);
                ULTIMO_TICK_RUIDO_SUBIO.put(id, currentTick);
                ULTIMO_MOTIVO_RUIDO.put(id, motivo);
            } else {
                long ultimoSubio = ULTIMO_TICK_RUIDO_SUBIO.getOrDefault(id, 0L);
                if (currentTick - ultimoSubio <= 12L) {
                    haciendoRuido = true;
                    motivo = ULTIMO_MOTIVO_RUIDO.getOrDefault(id, motivo);
                } else {
                    float decaimiento = (horiz <= 0.035) ? 0.34f : 0.30f;
                    ruido = Math.max(0.0f, ruido - decaimiento);
                }
            }

            RUIDO_JUGADOR.put(id, ruido);

            if (currentTick % 16 == 0) {
                if (ruido >= 75.0f) {
                    sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 0.85f, 1.15f);
                } else if (ruido >= 45.0f && haciendoRuido) {
                    sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SCULK_CLICKING, SoundSource.HOSTILE, 0.60f, 1.20f);
                }
            }

            if (ruido >= 100.0f) {
                iniciarDestierroJugador(srv, sp, false);
                if (currentTick % 2 == 0) {
                    ServerPlayNetworking.send(sp, new OguhSilencioSyncPayload(true, 100.0f, true, false, "¡DESATADO EL DESTIERRO!"));
                }
            } else if (currentTick % 2 == 0) {
                ServerPlayNetworking.send(sp, new OguhSilencioSyncPayload(true, ruido, haciendoRuido, sobreLana || agachado, motivo));
            }
        }
    }

    private static boolean estaSobreLana(ServerPlayer sp) {
        BlockState at = sp.level().getBlockState(sp.blockPosition());
        BlockState below = sp.level().getBlockState(sp.getBlockPosBelowThatAffectsMyMovement());
        return at.is(BlockTags.WOOL) || at.is(BlockTags.WOOL_CARPETS)
                || below.is(BlockTags.WOOL) || below.is(BlockTags.WOOL_CARPETS);
    }

    private static void sumarRuidoAccion(ServerPlayer sp, float delta, String motivo) {
        if (sp == null || !secuenciaActiva || !retoAbierto || retoActual != TipoMomentoOguh.RITUAL_DE_SILENCIO) {
            return;
        }
        if (sp.isCreative() || sp.isSpectator() || !sp.isAlive()) {
            return;
        }
        MinecraftServer srv = sp.level().getServer();
        if (srv == null) {
            return;
        }
        long currentTick = srv.getTickCount();
        if (currentTick < tickCambioFase) {
            return;
        }
        UUID id = sp.getUUID();
        if (DESTIERROS_ACTIVOS.containsKey(id) || JUGADORES_YA_CASTIGADOS.contains(id)) {
            return;
        }
        long ultimo = DEBOUNCE_ACCION_RUIDO.getOrDefault(id, -100L);
        if (currentTick - ultimo < 5L) {
            return;
        }
        DEBOUNCE_ACCION_RUIDO.put(id, currentTick);

        float nuevo = Math.min(100.0f, RUIDO_JUGADOR.getOrDefault(id, 0.0f) + delta);
        RUIDO_JUGADOR.put(id, nuevo);
        ULTIMO_TICK_RUIDO_SUBIO.put(id, currentTick);
        ULTIMO_MOTIVO_RUIDO.put(id, motivo);

        ServerLevel sLvl = (ServerLevel) sp.level();
        sLvl.sendParticles(ParticleTypes.SCULK_CHARGE_POP, sp.getX(), sp.getY() + 0.9, sp.getZ(), 8, 0.35, 0.35, 0.35, 0.03);
        sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.HOSTILE, 0.35f, 1.45f);

        if (nuevo >= 100.0f) {
            iniciarDestierroJugador(srv, sp, false);
        } else {
            ServerPlayNetworking.send(sp, new OguhSilencioSyncPayload(true, nuevo, true, false, motivo));
        }
    }

    public static void registrarRuidoRomperBloque(ServerPlayer sp, BlockState brokenState) {
        if (brokenState != null && (brokenState.is(BlockTags.WOOL) || brokenState.is(BlockTags.WOOL_CARPETS))) {
            sumarRuidoAccion(sp, 3.5f, "Rompiste lana con poco ruido");
        } else {
            sumarRuidoAccion(sp, 22.0f, "¡Picar bloques resuena!");
        }
    }

    public static void registrarRuidoUsarBloque(ServerPlayer sp, InteractionHand hand, BlockPos pos, BlockState hitState) {
        if (sp == null || hitState == null) {
            return;
        }
        if (!secuenciaActiva || !retoAbierto || retoActual != TipoMomentoOguh.RITUAL_DE_SILENCIO) {
            return;
        }
        boolean bloqueInteractivo = hitState.getBlock() instanceof ChestBlock
                || hitState.is(Blocks.ENDER_CHEST)
                || hitState.is(Blocks.BARREL)
                || hitState.is(BlockTags.SHULKER_BOXES)
                || sp.level().getBlockEntity(pos) instanceof Container
                || hitState.getMenuProvider(sp.level(), pos) != null;

        if (bloqueInteractivo && !(sp.isSecondaryUseActive() && !sp.getItemInHand(hand).isEmpty())) {
            sumarRuidoAccion(sp, 26.0f, "¡Abrir contenedores alerta a Oguh!");
            return;
        }
        if (hitState.is(BlockTags.DOORS) || hitState.is(BlockTags.TRAPDOORS) || hitState.is(BlockTags.FENCE_GATES)
                || hitState.is(Blocks.BELL) || hitState.is(Blocks.ANVIL)
                || hitState.is(Blocks.CHIPPED_ANVIL) || hitState.is(Blocks.DAMAGED_ANVIL)) {
            if (!(sp.isSecondaryUseActive() && !sp.getItemInHand(hand).isEmpty())) {
                sumarRuidoAccion(sp, 18.0f, "¡Mecanismo ruidoso!");
                return;
            }
        }
        ItemStack stack = sp.getItemInHand(hand);
        if (stack.getItem() instanceof BlockItem bi) {
            BlockState placed = bi.getBlock().defaultBlockState();
            if (!placed.is(BlockTags.WOOL) && !placed.is(BlockTags.WOOL_CARPETS)) {
                sumarRuidoAccion(sp, 9.0f, "¡Colocar bloques hace ruido!");
            }
        }
    }

    public static void registrarRuidoAtaque(ServerPlayer sp) {
        sumarRuidoAccion(sp, 20.0f, "¡Atacar quebranta el silencio!");
    }

    public static void iniciarDestierroPrueba(ServerPlayer sp, MinecraftServer srv) {
        if (sp == null || srv == null) {
            return;
        }
        iniciarDestierroJugador(srv, sp, true);
    }

    private static void iniciarDestierroJugador(MinecraftServer srv, ServerPlayer sp, boolean esPrueba) {
        UUID id = sp.getUUID();
        if (DESTIERROS_ACTIVOS.containsKey(id)) {
            return;
        }
        long currentTick = srv.getTickCount();
        ServerLevel sLvl = (ServerLevel) sp.level();
        if (!esPrueba) {
            JUGADORES_YA_CASTIGADOS.add(id);
        }
        sp.closeContainer();

        DestierroServidor d = new DestierroServidor(
                sLvl,
                sp.getX(),
                sp.getY(),
                sp.getZ(),
                sp.getYRot(),
                currentTick,
                currentTick + DURACION_DESTIERRO_TICKS,
                esPrueba
        );
        DESTIERROS_ACTIVOS.put(id, d);

        if (!esPrueba && secuenciaActiva && tickFinReto < currentTick + DURACION_DESTIERRO_TICKS + 25L) {
            tickFinReto = currentTick + DURACION_DESTIERRO_TICKS + 25L;
        }

        if (!esPrueba) {
            srv.getPlayerList().broadcastSystemMessage(
                    anuncioOguh("¡SILENCIO QUEBRADO!",
                            sp.getScoreboardName(),
                            "Oguh abre el abismo bajo sus pies y lo arrastra a las profundidades..."),
                    false
            );
        }

        OguhDestierroPayload payload = new OguhDestierroPayload(
                id,
                sp.getScoreboardName(),
                sLvl.dimension().identifier().toString(),
                d.anchorX(),
                d.anchorY(),
                d.anchorZ(),
                DURACION_DESTIERRO_TICKS * 50,
                false
        );
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, payload);
        }
        enviarCabezazoClientes(srv);
    }

    private static void procesarDestierrosActivos(MinecraftServer srv, long currentTick) {
        if (DESTIERROS_ACTIVOS.isEmpty()) {
            return;
        }
        var it = DESTIERROS_ACTIVOS.entrySet().iterator();
        while (it.hasNext()) {
            var entry = it.next();
            UUID id = entry.getKey();
            DestierroServidor d = entry.getValue();
            ServerPlayer sp = srv.getPlayerList().getPlayer(id);
            if (sp == null || sp.hasDisconnected()) {
                it.remove();
                continue;
            }
            if (currentTick < d.endTick()) {
                sp.fallDistance = 0.0f;
                sp.setDeltaMovement(Vec3.ZERO);
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                if (sp.level() != d.level() || sp.position().distanceToSqr(d.anchorX(), d.anchorY(), d.anchorZ()) > 0.09) {
                    sp.teleportTo(d.level(), d.anchorX(), d.anchorY(), d.anchorZ(), Set.of(), d.yaw(), 0.0f, true);
                }
            } else {
                it.remove();
                if (!d.esPrueba() && sp.isAlive() && !sp.isSpectator() && !sp.isCreative()) {
                    sp.teleportTo(d.level(), d.anchorX(), d.anchorY(), d.anchorZ(), Set.of(), d.yaw(), 0.0f, true);
                    if (sp instanceof VidasJugadorAccessor accessor) {
                        accessor.ruleta$setMensajeMuerteOverride(Component.literal(
                                sp.getScoreboardName() + " quebró el silencio y fue arrastrado al abismo por Oguh"
                        ));
                    }
                    sp.hurtServer(d.level(), d.level().damageSources().fellOutOfWorld(), 1.0E6f);

                    if (secuenciaActiva && retoActual == TipoMomentoOguh.RITUAL_DE_SILENCIO) {
                        if (!hayJugadoresNoEspectadores(srv) && DESTIERROS_ACTIVOS.isEmpty() && tickFinReto > currentTick + 50L) {
                            tickFinReto = currentTick + 50L;
                        }
                    }
                }
            }
        }
    }

    // =========================================================================
    // SINCRONIZACIÓN HUD EN TIEMPO REAL POR JUGADOR
    // =========================================================================
    private static void sincronizarHudJugadores(MinecraftServer srv, long currentTick) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            MomentoOguhRetoSyncPayload payload = construirPayloadParaJugador(srv, sp, currentTick);
            ServerPlayNetworking.send(sp, payload);
        }
    }

    public static void sincronizarHudJugadorInmediato(MinecraftServer srv, ServerPlayer sp) {
        if (!secuenciaActiva || !retoAbierto || retoActual == null || srv == null || sp == null) {
            return;
        }
        if (sp.hasDisconnected() || sp.connection == null) {
            return;
        }
        ServerPlayNetworking.send(sp, construirPayloadParaJugador(srv, sp, srv.getTickCount()));
    }

    private static MomentoOguhRetoSyncPayload construirPayloadParaJugador(MinecraftServer srv, ServerPlayer sp, long currentTick) {
        boolean enFase1 = currentTick < tickCambioFase;
        int segRest = (int) Math.max(0L, ((enFase1 ? (tickCambioFase - currentTick) : (tickFinReto - currentTick)) + 19L) / 20L);
        int segTot = Math.max(1, (enFase1 ? duracionFase1Ticks : duracionFase2Ticks) / 20);

        String faseTxt = "TIEMPO LÍMITE";
        boolean cumpliendo = false;
        String estado = "";

        boolean mostrarTarjeta = false;
        String etiquetaTarjeta = "";
        UUID objUuid = new UUID(0L, 0L);
        String objNombre = "";
        int ox = 0, oy = 0, oz = 0;

        boolean tieneZona = false;

        switch (retoActual) {
            case MIASMA_ABISAL -> {
                faseTxt = enFase1 ? "SUBE A Y >= 220" : "¡RESISTE ARRIBA!";
                int py = (int) Math.floor(sp.getY());
                cumpliendo = sp.getY() >= 220.0;
                estado = cumpliendo
                        ? "✔ A salvo en altura (Y: " + py + " / 220)"
                        : "⚠ Sube " + (220 - py) + " bloques (Y actual: " + py + ")";
            }
            case ENTIERRO_EN_VIDA -> {
                faseTxt = enFase1 ? "EXCAVA A Y <= -10" : "¡DESCARGA MORTAL!";
                int py = (int) Math.floor(sp.getY());
                boolean enOw = sp.level().dimension().equals(Level.OVERWORLD);
                cumpliendo = enOw && sp.getY() <= -10.0;
                estado = !enOw
                        ? "⚠ ¡Regresa al Overworld y baja a Y <= -10!"
                        : (cumpliendo
                                ? "✔ Bajo tierra seguro (Y: " + py + ")"
                                : "⚠ Excava " + (py - (-10)) + " bloques más (Y: " + py + ")");
            }
            case AHOGO_RITUAL -> {
                faseTxt = enFase1 ? "BUSCA AGUA PROFUNDA" : "¡MANTENTE SUMERGIDO!";
                cumpliendo = sp.isInWater() && sp.isUnderWater();
                estado = cumpliendo
                        ? "✔ Cuerpo entero sumergido"
                        : "⚠ ¡Sumerge pies y cabeza bajo el agua!";
            }
            case SANTUARIO_EFIMERO -> {
                faseTxt = enFase1 ? "CORRE AL SANTUARIO" : "¡IMPACTO DE OGUH!";
                tieneZona = true;
                cumpliendo = estaProtegidoEnSantuario(sp);
                int sx = (int) Math.floor(santuarioX);
                int sy = (int) Math.floor(santuarioY);
                int sz = (int) Math.floor(santuarioZ);
                if (!sp.level().dimension().equals(Level.OVERWORLD)) {
                    estado = "⚠ Vuelve al Overworld -> X:" + sx + " Y:" + sy + " Z:" + sz;
                } else if (cumpliendo) {
                    estado = "✔ ZONA SEGURA (Protección total activa)";
                } else {
                    int dist = (int) Math.round(Math.sqrt(sp.distanceToSqr(santuarioX, santuarioY, santuarioZ)));
                    estado = "⚠ Santuario X:" + sx + " Y:" + sy + " Z:" + sz + " (" + dist + "m)";
                }
            }
            case MIRADA_PROHIBIDA -> {
                faseTxt = enFase1 ? "¡BAJA LA VISTA YA!" : "PROHIBIDO MIRAR ARRIBA";
                cumpliendo = sp.getXRot() >= -15.0f;
                estado = cumpliendo
                        ? "✔ Mirada segura (bajo el horizonte)"
                        : "☠ ¡PELIGRO! ¡Baja la cámara de inmediato!";
            }
            case RULETA_ESPACIAL -> {
                faseTxt = enFase1 ? "BUSCA A TU OBJETIVO" : "¡VÍNCULO CERRÁNDOSE!";
                mostrarTarjeta = true;
                etiquetaTarjeta = "BUSCAR A:";
                cumpliendo = cumpleDistanciaRuletaEspacial(srv, sp);
                if (modoEcoUnJugador) {
                    objUuid = ecoSolitarioSkinUuid;
                    objNombre = ecoSolitarioNombre;
                    ox = (int) Math.floor(ecoSolitarioX);
                    oy = (int) Math.floor(ecoSolitarioY);
                    oz = (int) Math.floor(ecoSolitarioZ);
                    int dist = sp.level().dimension().equals(Level.OVERWORLD)
                            ? (int) Math.round(sp.position().distanceTo(new Vec3(ecoSolitarioX, ecoSolitarioY, ecoSolitarioZ)))
                            : 999;
                    estado = cumpliendo
                            ? "✔ ¡Junto a tu objetivo! (" + dist + "m <= 12m)"
                            : "⚠ Acércate a <= 12 bloques (Dist: " + dist + "m)";
                } else {
                    UUID targetId = PAREJA_OBJETIVO.get(sp.getUUID());
                    ServerPlayer target = targetId != null ? srv.getPlayerList().getPlayer(targetId) : null;
                    if (target != null) {
                        objUuid = target.getUUID();
                        objNombre = target.getScoreboardName();
                        ox = target.getBlockX();
                        oy = target.getBlockY();
                        oz = target.getBlockZ();
                        int dist = sp.level().dimension().equals(target.level().dimension())
                                ? (int) Math.round(sp.distanceTo(target))
                                : 999;
                        estado = cumpliendo
                                ? "✔ ¡Reunidos a salvo! (" + dist + "m <= 12m)"
                                : "⚠ Reúnete a <= 12 bloques (Dist: " + dist + "m)";
                    } else {
                        cumpliendo = true;
                        objUuid = sp.getUUID();
                        objNombre = sp.getScoreboardName();
                        ox = sp.getBlockX();
                        oy = sp.getBlockY();
                        oz = sp.getBlockZ();
                        estado = "✔ Vínculo completado";
                    }
                }
            }
            case EL_SUELO_TE_RECLAMA -> {
                faseTxt = enFase1 ? "PREPARA BLOQUES / BARCO" : "¡EL SUELO NATURAL QUEMA!";
                cumpliendo = !estaPisandoSueloNaturalPeligroso(sp);
                estado = cumpliendo
                        ? "✔ Superficie segura (procesado / montura / agua)"
                        : (enFase1 ? "⚠ Estás sobre suelo natural (arderá en 00:00)" : "☠ ¡SUELO NATURAL! (-3 ♥/seg)");
            }
            case PORTADOR_DE_LA_MARCA -> {
                faseTxt = portadorFalloDisparado ? "¡EL PORTADOR CAYÓ!" : "PROTEGE AL PORTADOR";
                segTot = Math.max(1, duracionFase1Ticks / 20);
                segRest = (int) Math.max(0L, (tickFinReto - currentTick + 19L) / 20L);
                ServerPlayer portador = portadorMarcaUuid != null ? srv.getPlayerList().getPlayer(portadorMarcaUuid) : null;
                cumpliendo = !portadorFalloDisparado;
                if (portador != null) {
                    mostrarTarjeta = true;
                    etiquetaTarjeta = portador.getUUID().equals(sp.getUUID()) ? "¡ERES EL PORTADOR!" : "DEFENDER A:";
                    objUuid = portador.getUUID();
                    objNombre = portador.getScoreboardName();
                    ox = portador.getBlockX();
                    oy = portador.getBlockY();
                    oz = portador.getBlockZ();
                    int hp = (int) Math.ceil(portador.getHealth());
                    estado = portador.getUUID().equals(sp.getUUID())
                            ? "⚔ ¡Resiste la emboscada! (Vida: " + hp + " HP)"
                            : "✦ Protege a " + objNombre + " (" + hp + " HP)";
                } else {
                    estado = portadorFalloDisparado ? "☠ ¡El Portador ha caído!" : "✦ Sobrevive a la marca";
                }
            }
            case CARNE_EXPUESTA -> {
                faseTxt = enFase1 ? "¡QUÍTATE LA ARMADURA!" : "SIN ARMADURA EQUIPADA";
                int piezas = contarPiezasArmadura(sp);
                cumpliendo = piezas == 0;
                estado = cumpliendo
                        ? "✔ Armadura vacía (0/4 piezas)"
                        : "☠ ¡Quítate " + piezas + " pieza(s) de armadura ya!";
            }
            case LLUVIA_CARMESI -> {
                boolean enCirculo = estaEnCirculoMeteoro(sp);
                boolean enFuego = estaEnZonaFuegoMorado(sp);
                cumpliendo = !enCirculo && !enFuego;
                faseTxt = enCirculo
                        ? "¡SAL DEL CÍRCULO ROJO!"
                        : (enFuego ? "¡FUEGO MORADO!" : "ESQUIVA LOS METEOROS");
                estado = enCirculo
                        ? "☠ ¡IMPACTO INMINENTE BAJO TUS PIES!"
                        : (enFuego
                                ? "⚠ ¡Sal del fuego morado temporal!"
                                : "✔ Fuera de trayectoria — sigue moviéndote");
            }
            case RITUAL_DE_SILENCIO -> {
                float ruido = RUIDO_JUGADOR.getOrDefault(sp.getUUID(), 0.0f);
                boolean enDestierro = DESTIERROS_ACTIVOS.containsKey(sp.getUUID());
                boolean seguro = estaSobreLana(sp) || sp.isShiftKeyDown() || sp.isCrouching();
                cumpliendo = !enDestierro && ruido < 70.0f;
                faseTxt = enFase1 ? "¡GUARDA SILENCIO PRONTO!" : (enDestierro ? "¡DESTIERRO DE OGUH!" : "NO HAGAS RUIDO");
                if (enFase1) {
                    estado = "⚠ Prepárate: agáchate (Shift) o busca lana";
                } else if (enDestierro) {
                    estado = "☠ ¡Oguh te arrastra al abismo!";
                } else {
                    int pct = Math.round(ruido);
                    estado = seguro
                            ? "✔ Silencio seguro — Ruido: " + pct + "%"
                            : (ruido >= 70.0f
                                    ? "☠ ¡RUIDO CRÍTICO (" + pct + "%)! ¡AGÁCHATE!"
                                    : "⚠ Medidor de Ruido: " + pct + "% (Shift o lana)");
                }
            }
            case SUPERNOVA_OGUH -> {
                BlockPos bunkerOrigin = BunkerOguhManager.getBunkerOrigin(srv);
                int bx = bunkerOrigin.getX();
                int by = bunkerOrigin.getY();
                int bz = bunkerOrigin.getZ();
                boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
                boolean enDetonacion = currentTick >= tickCambioFase && currentTick < (tickCambioFase + duracionFase2Ticks);
                boolean enDisipacion = currentTick >= (tickCambioFase + duracionFase2Ticks);
                if (enDisipacion) {
                    segTot = 3;
                    segRest = (int) Math.max(0L, ((tickFinReto - currentTick) + 19L) / 20L);
                    faseTxt = "SUPERNOVA DISIPADA";
                    cumpliendo = true;
                    estado = "Compuerta abierta - Bunker libre";
                } else if (enDetonacion) {
                    segTot = 15;
                    segRest = (int) Math.max(0L, ((tickCambioFase + duracionFase2Ticks - currentTick) + 19L) / 20L);
                    faseTxt = enBunker ? "REFUGIADO - DETONACION" : "DETONACION SUPERNOVA";
                    cumpliendo = enBunker;
                    estado = enBunker
                            ? "DENTRO DEL BUNKER - PROTEGIDO"
                            : "RADIACION LETAL FUERA DEL BUNKER";
                } else {
                    long remTicks = Math.max(0L, tickCambioFase - currentTick);
                    faseTxt = remTicks <= 160L ? "COMPUERTA SELLANDOSE" : "CORRE AL BUNKER";
                    cumpliendo = enBunker;
                    if (!sp.level().dimension().equals(Level.OVERWORLD)) {
                        if (sp.level().dimension().equals(Level.NETHER)) {
                            estado = "Vuelve al Overworld! Nether X:" + Math.floorDiv(bx, 8) + " Z:" + Math.floorDiv(bz, 8);
                        } else {
                            estado = "Vuelve al Overworld -> X:" + bx + " Y:" + by + " Z:" + bz;
                        }
                    } else if (enBunker) {
                        estado = "DENTRO DEL BUNKER - PROTEGIDO";
                    } else {
                        int dist = (int) Math.round(Math.sqrt(sp.distanceToSqr(bx + 0.5, by + 1.0, bz + 0.5)));
                        estado = "Bunker X:" + bx + " Y:" + by + " Z:" + bz + " (" + dist + "m)";
                    }
                }
            }
            case CALIZ_SANGRE -> {
                segTot = CalizSangreManager.DURATION_TICKS / 20;
                segRest = CalizSangreManager.getSegundosRestantes(currentTick);
                float aporte = CalizSangreManager.getAporteJugador(sp.getUUID());
                float minPers = CalizSangreManager.getMinimoPersonal();
                boolean selladoCaliz = CalizSangreManager.isSellado();
                boolean quebradoCaliz = CalizSangreManager.isQuebrado();
                boolean cumplePers = aporte >= minPers - 0.001f;
                if (quebradoCaliz) {
                    faseTxt = "CALIZ QUEBRADO";
                    cumpliendo = false;
                } else if (selladoCaliz) {
                    faseTxt = cumplePers ? "CALIZ SELLADO" : "DEUDA PERSONAL";
                    cumpliendo = cumplePers;
                } else {
                    faseTxt = CalizSangreManager.isEvaporando() ? "DRENANDO SANGRE" : "LLENA EL CALIZ";
                    cumpliendo = cumplePers;
                }
                estado = "";
            }
            case TORNADOS_ABISMO -> {
                BlockPos bunkerOrigin = BunkerOguhManager.getBunkerOrigin(srv);
                int bx = bunkerOrigin.getX();
                int bz = bunkerOrigin.getZ();
                boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
                boolean enMega = currentTick >= tickCambioFase && currentTick < (tickCambioFase + duracionFase2Ticks);
                boolean disipando = currentTick >= (tickCambioFase + duracionFase2Ticks);
                if (disipando) {
                    segTot = 1;
                    segRest = 0;
                    faseTxt = "TORMENTA DISIPADA";
                    cumpliendo = true;
                    estado = "Compuerta abierta - Bunker libre";
                } else if (enMega) {
                    segTot = Math.max(1, duracionFase2Ticks / 20);
                    segRest = 0;
                    faseTxt = enBunker ? "REFUGIADO - MEGA-CICLON" : "MEGA-CICLON";
                    cumpliendo = enBunker;
                    estado = enBunker
                            ? "DENTRO DEL BUNKER - PROTEGIDO"
                            : "QUEDASTE FUERA DEL BUNKER";
                } else {
                    long remTicks = Math.max(0L, tickCambioFase - currentTick);
                    faseTxt = remTicks <= 160L ? "COMPUERTA SELLANDOSE" : "CORRE AL BUNKER";
                    cumpliendo = enBunker;
                    if (!sp.level().dimension().equals(Level.OVERWORLD)) {
                        if (sp.level().dimension().equals(Level.NETHER)) {
                            estado = "Vuelve al Overworld! Nether X:" + Math.floorDiv(bx, 8) + " Z:" + Math.floorDiv(bz, 8);
                        } else {
                            estado = "Bunker: X " + bx + " Z " + bz;
                        }
                    } else if (enBunker) {
                        estado = "DENTRO DEL BUNKER - PROTEGIDO";
                    } else {
                        int dist = (int) Math.round(Math.hypot(sp.getX() - (bx + 0.5), sp.getZ() - (bz + 0.5)));
                        estado = "Bunker: X " + bx + " Z " + bz + " (" + dist + "m)";
                    }
                }
            }
            case FIEBRE_DIAMANTE -> {
                boolean salvado = FiebreDiamanteManager.esJugadorSalvado(sp.getUUID());
                boolean cierre = FiebreDiamanteManager.isCierreAnticipado();
                segRest = (int) Math.max(0L, ((FiebreDiamanteManager.getTickFin() - currentTick) + 19L) / 20L);
                segTot = Math.max(1, FiebreDiamanteManager.DURATION_TICKS / 20);
                faseTxt = cierre ? "RETO SUPERADO" : (salvado ? "A SALVO" : "PICA 1 DIAMANTE");
                cumpliendo = salvado;
                estado = salvado
                        ? "A salvo: diamante natural picado"
                        : "Pendiente: pica 1 mena de diamante natural";
            }
            case FORJA_OGUH -> {
                boolean salvado = ForjaOguhManager.esJugadorSalvado(sp.getUUID());
                boolean cierre = ForjaOguhManager.isCierreAnticipado();
                segRest = (int) Math.max(0L, ((ForjaOguhManager.getTickFin() - currentTick) + 19L) / 20L);
                segTot = Math.max(1, ForjaOguhManager.DURATION_TICKS / 20);
                faseTxt = cierre ? "RETO SUPERADO" : (salvado ? "A SALVO" : "CRAFTEA EL OBJETIVO");
                cumpliendo = salvado;
                estado = ForjaOguhManager.getEstadoHud(sp.getUUID());
            }
        }

        String descripcionHud = retoActual == TipoMomentoOguh.FORJA_OGUH
                ? ForjaOguhManager.getDescripcionHud()
                : retoActual.getDescripcionHud();

        return new MomentoOguhRetoSyncPayload(
                true,
                retoActual.getId(),
                retoActual.getNombreVisible(),
                descripcionHud,
                faseTxt,
                segRest,
                segTot,
                cumpliendo,
                estado,
                mostrarTarjeta,
                etiquetaTarjeta,
                objUuid,
                objNombre,
                ox, oy, oz,
                tieneZona,
                santuarioX, santuarioY, santuarioZ, SANTUARIO_RADIO
        );
    }

    private static void inicializarSupernovaOguh(MinecraftServer srv, List<ServerPlayer> vivos, long currentTick) {
        ServerLevel overworld = srv.overworld();
        List<Double> xs = new ArrayList<>();
        List<Double> zs = new ArrayList<>();
        List<ServerPlayer> ovPlayers = new ArrayList<>();
        boolean hayEnNether = false;
        for (ServerPlayer sp : vivos) {
            if (sp.level().dimension().equals(Level.OVERWORLD)) {
                xs.add(sp.getX());
                zs.add(sp.getZ());
                ovPlayers.add(sp);
            } else if (sp.level().dimension().equals(Level.NETHER)) {
                hayEnNether = true;
            }
        }
        if (!ovPlayers.isEmpty()) {
            supernovaStarX = BunkerOguhManager.calcularMediana(xs);
            supernovaStarZ = BunkerOguhManager.calcularMediana(zs);
        } else {
            BlockPos spawn = overworld.getRespawnData().pos();
            supernovaStarX = spawn.getX() + 0.5;
            supernovaStarZ = spawn.getZ() + 0.5;
        }
        supernovaStarY = 230.0;
        supernovaUltimaAlarmaSeg = -1;
        supernovaUltimaFilaCompuerta = 4;
        supernovaDetonacionSonido = false;
        supernovaReplica1Sonido = false;
        supernovaReplica2Sonido = false;
        supernovaCompuertaReabierta = false;
        supernovaImplosionSonido = false;
        supernovaUltimaFaseEnviada = -1;
        SUPERNOVA_EN_BUNKER_PREVIO.clear();

        BlockPos bunkerPos = BunkerOguhManager.generarBunkerNuevo(srv, vivos, true);

        int duracionSeg;
        if (ovPlayers.isEmpty()) {
            duracionSeg = 270;
        } else {
            List<Double> dists = new ArrayList<>(ovPlayers.size());
            double bx = bunkerPos.getX() + 0.5;
            double bz = bunkerPos.getZ() + 0.5;
            for (ServerPlayer sp : ovPlayers) {
                dists.add(Math.hypot(sp.getX() - bx, sp.getZ() - bz));
            }
            dists.sort(Double::compareTo);
            int n = dists.size();
            double refDist = (n <= 4)
                    ? dists.get(n - 1)
                    : dists.get(Math.min(n - 1, (int) Math.floor(n * 0.88)));
            if (refDist <= 650.0) {
                duracionSeg = 180;
            } else {
                double raw = refDist / 4.8D + 25.0D;
                int rounded15 = ((int) Math.ceil(raw / 15.0D)) * 15;
                duracionSeg = Math.clamp(rounded15, 180, 300);
            }
            if (hayEnNether && duracionSeg < 240) {
                duracionSeg = 240;
            }
        }

        duracionFase1Ticks = duracionSeg * 20;
        duracionFase2Ticks = 15 * 20;
        tickCambioFase = currentTick + duracionFase1Ticks;
        tickFinReto = tickCambioFase + duracionFase2Ticks + 60L;

        int nx = Math.floorDiv(bunkerPos.getX(), 8);
        int nz = Math.floorDiv(bunkerPos.getZ(), 8);
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            if (sp.level().dimension().equals(Level.NETHER)) {
                sp.sendSystemMessage(Component.literal(
                        "§e[Supernova] Vuelve al Overworld! Coordenadas aprox. en Nether -> X:" + nx
                                + " Z:" + nz + " (Bunker Overworld X:" + bunkerPos.getX()
                                + " Y:" + bunkerPos.getY() + " Z:" + bunkerPos.getZ() + ")."
                ));
            }
        }
        sincronizarSupernovaClientes(srv, currentTick);
    }

    private static void tickSupernovaOguh(MinecraftServer srv, long currentTick) {
        ServerLevel overworld = srv.overworld();
        long detonationEndTick = tickCambioFase + duracionFase2Ticks;

        if (!supernovaCompuertaReabierta) {
            for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                if (sp.level().dimension().equals(Level.OVERWORLD)) {
                    BlockState at = sp.level().getBlockState(sp.blockPosition());
                    if (at.is(Blocks.NETHER_PORTAL) || at.is(Blocks.END_PORTAL)) {
                        sp.setPortalCooldown(80);
                        Vec3 safe = ULTIMA_POS_SEGURA_OVERWORLD.get(sp.getUUID());
                        if (safe != null) {
                            BunkerOguhManager.ejecutarConBypassTeletransporte(sp.getUUID(), () ->
                                    sp.teleportTo(overworld, safe.x, safe.y, safe.z, Set.of(), sp.getYRot(), sp.getXRot(), true));
                        }
                        sp.sendOverlayMessage(Component.literal("§cPortales sellados durante la Supernova de Oguh."));
                    } else if (currentTick % 10 == 0) {
                        ULTIMA_POS_SEGURA_OVERWORLD.put(sp.getUUID(), sp.position());
                    }
                }
            }
        }

        if (currentTick < detonationEndTick) {
            BlockPos bPos = BunkerOguhManager.getBunkerOrigin(srv);
            int nx = Math.floorDiv(bPos.getX(), 8);
            int nz = Math.floorDiv(bPos.getZ(), 8);
            for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
                boolean estaba = SUPERNOVA_EN_BUNKER_PREVIO.contains(sp.getUUID());
                if (enBunker) {
                    if (currentTick < tickCambioFase) {
                        BunkerOguhManager.registrarLlegadaBunkerEvento(srv, sp);
                    }
                    if (!estaba || currentTick % 20 == 0) {
                        sp.sendOverlayMessage(Component.literal("§aDENTRO DEL BUNKER - PROTEGIDO"));
                    }
                    SUPERNOVA_EN_BUNKER_PREVIO.add(sp.getUUID());
                } else {
                    if (estaba) {
                        SUPERNOVA_EN_BUNKER_PREVIO.remove(sp.getUUID());
                    }
                    if (currentTick < tickCambioFase && currentTick % 20 == 0
                            && sp.level().dimension().equals(Level.NETHER)) {
                        sp.sendOverlayMessage(Component.literal(
                                "§eVuelve al Overworld! Nether aprox. X:" + nx + " Z:" + nz
                                        + " | Bunker X:" + bPos.getX() + " Z:" + bPos.getZ()
                        ));
                    }
                }
            }
        }

        int faseActual;
        if (currentTick < tickCambioFase) {
            long remTicks = tickCambioFase - currentTick;
            faseActual = remTicks <= 160L
                    ? SupernovaOguhSyncPayload.FASE_SELLANDO
                    : SupernovaOguhSyncPayload.FASE_CRECIENDO;

            if (remTicks <= 900L) {
                if (remTicks >= 200L && currentTick % 120 == 0) {
                    float prog = 1.0F - Mth.clamp((remTicks - 200L) / 700.0F, 0.0F, 1.0F);
                    float amethystPitch = Mth.lerp(prog, 0.50F, 0.85F);
                    for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                        if (sp.level() == overworld) {
                            float volScale = BunkerOguhManager.estaProtegidoEnBunker(sp) ? 0.45F : 1.0F;
                            overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.80F * volScale, 0.55F);
                            overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.85F * volScale, amethystPitch);
                            overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, 0.55F * volScale, 0.50F);
                        }
                    }
                }
                if (currentTick % 16 == 0) {
                    for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                        if (sp.level() == overworld && !BunkerOguhManager.estaProtegidoEnBunker(sp)
                                && overworld.canSeeSky(sp.blockPosition())) {
                            overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                    SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.55F, 0.72F);
                            double angAsh = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
                            double distAsh = 7.0 + ThreadLocalRandom.current().nextDouble() * 6.0;
                            overworld.sendParticles(ParticleTypes.ASH,
                                    sp.getX() + Math.cos(angAsh) * distAsh,
                                    sp.getY() + 3.5 + ThreadLocalRandom.current().nextDouble() * 2.5,
                                    sp.getZ() + Math.sin(angAsh) * distAsh,
                                    4, 1.0, 0.8, 1.0, 0.01);
                            double angFl = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
                            double distFl = 7.5 + ThreadLocalRandom.current().nextDouble() * 6.0;
                            overworld.sendParticles(ParticleTypes.FLAME,
                                    sp.getX() + Math.cos(angFl) * distFl,
                                    sp.getY() + 3.0 + ThreadLocalRandom.current().nextDouble() * 2.0,
                                    sp.getZ() + Math.sin(angFl) * distFl,
                                    2, 0.9, 0.7, 0.9, 0.01);
                        }
                    }
                }
            }

            if (remTicks <= 160L) {
                int seg = (int) ((remTicks + 19L) / 20L);
                if (seg != supernovaUltimaAlarmaSeg && seg > 0) {
                    supernovaUltimaAlarmaSeg = seg;
                    BlockPos bOrigin = BunkerOguhManager.getBunkerOrigin(srv);
                    for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                        overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1.0F, 0.55F + (8 - seg) * 0.06F);
                    }
                    overworld.playSound(null, bOrigin, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 2.4F, 0.6F);
                }
                if (remTicks <= 40L && !supernovaImplosionSonido) {
                    supernovaImplosionSonido = true;
                    for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                        overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.HOSTILE, 1.6F, 0.55F);
                        overworld.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                                SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.6F, 0.45F);
                    }
                }
                int targetFilas = remTicks <= 40L ? 1 : (remTicks <= 80L ? 2 : (remTicks <= 120L ? 3 : 4));
                if (targetFilas < supernovaUltimaFilaCompuerta) {
                    supernovaUltimaFilaCompuerta = targetFilas;
                    BunkerOguhManager.actualizarCompuertaPorFilas(overworld, targetFilas);
                }
            }
        } else if (currentTick < detonationEndTick) {
            faseActual = SupernovaOguhSyncPayload.FASE_DETONACION;
            long detElapsed = currentTick - tickCambioFase;
            if (!supernovaDetonacionSonido) {
                supernovaDetonacionSonido = true;
                supernovaUltimaFilaCompuerta = 0;
                BunkerOguhManager.actualizarCompuertaPorFilas(overworld, 0);
                reproducirEstruendoSupernova(srv, overworld, 4.0F, 3.8F);
            } else if (!supernovaReplica1Sonido && detElapsed >= 80L) {
                supernovaReplica1Sonido = true;
                reproducirEstruendoSupernova(srv, overworld, 3.6F, 3.5F);
            } else if (!supernovaReplica2Sonido && detElapsed >= 180L) {
                supernovaReplica2Sonido = true;
                reproducirEstruendoSupernova(srv, overworld, 3.5F, 3.5F);
            }

            if (detElapsed >= 30L && currentTick % 6 == 0) {
                for (ServerPlayer sp : obtenerJugadoresSupervivenciaVivos(srv)) {
                    if (JUGADORES_YA_CASTIGADOS.contains(sp.getUUID())) {
                        continue;
                    }
                    if (!BunkerOguhManager.estaProtegidoEnBunker(sp)) {
                        ServerLevel sLvl = (ServerLevel) sp.level();
                        sp.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, false));
                        double angDet = ThreadLocalRandom.current().nextDouble() * Math.PI * 2.0;
                        double distDet = 5.5 + ThreadLocalRandom.current().nextDouble() * 2.0;
                        double pxDet = sp.getX() + Math.cos(angDet) * distDet;
                        double pzDet = sp.getZ() + Math.sin(angDet) * distDet;
                        sLvl.sendParticles(ParticleTypes.FLAME, pxDet, sp.getY() + 1.0, pzDet, 18, 0.5, 0.6, 0.5, 0.08);
                        sLvl.sendParticles(ParticleTypes.EXPLOSION, pxDet, sp.getY() + 1.1, pzDet, 2, 0.5, 0.6, 0.5, 0.02);
                        aplicarGolpeAbisalConCausa(
                                sp,
                                9.0f,
                                "§cRADIACION SUPERNOVA LETAL - QUEDASTE FUERA DEL BUNKER",
                                Component.literal(sp.getScoreboardName() + " fue calcinado por la Supernova de Oguh")
                        );
                    }
                }
            }
        } else {
            faseActual = SupernovaOguhSyncPayload.FASE_DISIPANDO;
            if (!supernovaCompuertaReabierta) {
                supernovaCompuertaReabierta = true;
                supernovaUltimaFilaCompuerta = 4;
                BunkerOguhManager.abrirCompuerta(srv);
                BunkerOguhManager.programarExpiracionUnDia(srv);
                BunkerOguhManager.setEventoRefugioActivo(false);
                MomentoOguhPayload resetVisual = new MomentoOguhPayload("reset");
                for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
                    ServerPlayNetworking.send(sp, resetVisual);
                }
                srv.getPlayerList().broadcastSystemMessage(
                        Component.literal("§eLa supernova se ha disipado. La compuerta del bunker esta abierta."),
                        false
                );
            }
        }

        if (faseActual != supernovaUltimaFaseEnviada || currentTick % 4 == 0) {
            supernovaUltimaFaseEnviada = faseActual;
            sincronizarSupernovaClientes(srv, currentTick);
        }
    }

    private static void reproducirEstruendoSupernova(MinecraftServer srv, ServerLevel overworld, float volExp, float volBoom) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
            float scale = enBunker ? 0.55F : 1.0F;
            float pitchScale = enBunker ? 0.65F : 0.82F;
            ServerLevel sLvl = (ServerLevel) sp.level();
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, Math.max(3.5F * scale, volExp * scale), pitchScale);
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, Math.max(3.5F * scale, volExp * scale), pitchScale * 0.9F);
            sLvl.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                    SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, Math.max(3.5F * scale, volBoom * scale), pitchScale * 0.8F);
        }
    }

    private static void sincronizarSupernovaClientes(MinecraftServer srv, long currentTick) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, construirPayloadSupernova(srv, sp, currentTick));
        }
    }

    private static SupernovaOguhSyncPayload construirPayloadSupernova(MinecraftServer srv, ServerPlayer sp, long currentTick) {
        long detonationEndTick = tickCambioFase + duracionFase2Ticks;
        int fase;
        int remTicks;
        int totTicks;
        float intensidad;
        if (currentTick < tickCambioFase) {
            remTicks = (int) Math.max(0L, tickCambioFase - currentTick);
            totTicks = Math.max(1, duracionFase1Ticks);
            fase = remTicks <= 160L
                    ? SupernovaOguhSyncPayload.FASE_SELLANDO
                    : SupernovaOguhSyncPayload.FASE_CRECIENDO;
            intensidad = Mth.clamp(1.0F - ((float) remTicks / (float) totTicks), 0.0F, 1.0F);
        } else if (currentTick < detonationEndTick) {
            remTicks = (int) Math.max(0L, detonationEndTick - currentTick);
            totTicks = Math.max(1, duracionFase2Ticks);
            fase = SupernovaOguhSyncPayload.FASE_DETONACION;
            intensidad = 1.0F;
        } else {
            remTicks = (int) Math.max(0L, tickFinReto - currentTick);
            totTicks = 60;
            fase = SupernovaOguhSyncPayload.FASE_DISIPANDO;
            intensidad = Mth.clamp((float) remTicks / 60.0F, 0.0F, 1.0F);
        }

        Vec3 beaconPos = BunkerOguhManager.getBunkerBeaconPos(srv);
        boolean enBunker = BunkerOguhManager.estaProtegidoEnBunker(sp);
        boolean cerrada = BunkerOguhManager.esPuertaCerrada(srv.overworld());
        return new SupernovaOguhSyncPayload(
                true,
                Level.OVERWORLD.identifier().toString(),
                supernovaStarX,
                supernovaStarY,
                supernovaStarZ,
                beaconPos.x,
                beaconPos.y,
                beaconPos.z,
                fase,
                remTicks,
                totTicks,
                intensidad,
                enBunker,
                cerrada
        );
    }

    // =========================================================================
    // UTILIDADES AUXILIARES
    // =========================================================================
    private static final int CHAT_SEP = 0x6B7280;
    private static final int CHAT_TITULO = 0xFF3B5C;
    private static final int CHAT_NOMBRE = 0xFFD166;
    private static final int CHAT_TEXTO = 0xF3F4F6;

    /** Anuncio de chat legible: separadores sutiles, titulo carmesi brillante, nombre dorado y descripcion clara. */
    private static Component anuncioOguh(String titulo, String nombre, String descripcion) {
        net.minecraft.network.chat.Style sep = net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_SEP).withStrikethrough(true);
        net.minecraft.network.chat.MutableComponent out = Component.empty();
        out.append(Component.literal("                                        ").withStyle(sep));
        out.append(Component.literal("\n"));
        out.append(Component.literal("\u2620 ").withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_TITULO).withBold(true)));
        out.append(Component.literal(titulo.replaceAll("\u00A7.", "")).withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_TITULO).withBold(true)));
        if (nombre != null && !nombre.isEmpty()) {
            out.append(Component.literal("  \u00BB  ").withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_SEP)));
            out.append(Component.literal(nombre.replaceAll("\u00A7.", "")).withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_NOMBRE).withBold(true)));
        }
        if (descripcion != null && !descripcion.isEmpty()) {
            out.append(Component.literal("\n"));
            out.append(Component.literal(descripcion.replaceAll("\u00A7.", "")).withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(CHAT_TEXTO)));
        }
        out.append(Component.literal("\n"));
        out.append(Component.literal("                                        ").withStyle(sep));
        return out;
    }

    public static void aplicarCastigoFatalOguh(ServerPlayer sp, String mensajeOverlay, Component causaMuerte) {
        if (sp == null || !sp.isAlive() || sp.isCreative() || sp.isSpectator() || sp.hasDisconnected()) {
            return;
        }
        if (!JUGADORES_YA_CASTIGADOS.add(sp.getUUID())) {
            return;
        }
        aplicarGolpeAbisalConCausa(sp, 1.0E6f, mensajeOverlay, causaMuerte);
    }

    private static void aplicarGolpeAbisalOguh(ServerPlayer sp, float dano, String mensajeOverlay) {
        aplicarGolpeAbisalConCausa(sp, dano, mensajeOverlay, null);
    }

    private static void aplicarGolpeAbisalConCausa(ServerPlayer sp, float dano, String mensajeOverlay, Component causaMuerte) {
        if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        ServerLevel sLvl = (ServerLevel) sp.level();
        sp.sendOverlayMessage(Component.literal(mensajeOverlay));
        if (retoActual != TipoMomentoOguh.SUPERNOVA_OGUH) {
            sLvl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, sp.getX(), sp.getY() + 1.0, sp.getZ(), 6, 0.25, 0.35, 0.25, 0.1);
        }
        if (causaMuerte != null && sp instanceof VidasJugadorAccessor accessor && sp.getHealth() - dano <= 0.0f) {
            accessor.ruleta$setMensajeMuerteOverride(causaMuerte);
        }
        // fellOutOfWorld tiene BYPASSES_INVULNERABILITY y BYPASSES_ARMOR: ignora armadura, resistencia y Tótem
        sp.hurtServer(sLvl, sLvl.damageSources().fellOutOfWorld(), dano);
    }

    private static void enviarCabezazoClientes(MinecraftServer srv) {
        if (eventoAlteraCieloActivo()) {
            return;
        }
        MomentoOguhPayload p = new MomentoOguhPayload("cabezazo");
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, p);
        }
    }

    private static List<ServerPlayer> obtenerJugadoresSupervivenciaVivos(MinecraftServer srv) {
        List<ServerPlayer> res = new ArrayList<>();
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            if (p.isAlive() && !p.isSpectator() && !p.isCreative() && !p.hasDisconnected()) {
                res.add(p);
            }
        }
        return res;
    }

    private static boolean hayJugadoresNoEspectadores(MinecraftServer srv) {
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            if (!p.isSpectator() && !p.isCreative() && !p.hasDisconnected()) {
                return true;
            }
        }
        return false;
    }

    private static int encontrarYSpawnCercano(ServerLevel level, int x, int refY, int z) {
        level.getChunk(x >> 4, z >> 4);
        for (int dy = 4; dy >= -5; dy--) {
            BlockPos pos = new BlockPos(x, refY + dy, z);
            BlockPos below = pos.below();
            if (!level.getBlockState(below).isAir()
                    && level.getBlockState(below).getFluidState().isEmpty()
                    && level.getBlockState(pos).isAir()
                    && level.getBlockState(pos.above()).isAir()) {
                return pos.getY();
            }
        }
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static Entity crearEntidadVanilla(ServerLevel level, String path) {
        return BuiltInRegistries.ENTITY_TYPE
                .getOptional(Identifier.withDefaultNamespace(path))
                .map(type -> type.create(level, EntitySpawnReason.EVENT))
                .orElse(null);
    }

    private static boolean esBloqueMineralNatural(BlockState state) {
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

    private static void limpiarMobsTemporalesOguh(MinecraftServer srv) {
        for (ServerLevel lvl : srv.getAllLevels()) {
            List<Entity> paraBorrar = new ArrayList<>();
            for (Entity ent : lvl.getAllEntities()) {
                if (ent != null && ent.entityTags().contains("oguh_temp_mob")) {
                    paraBorrar.add(ent);
                }
            }
            for (Entity ent : paraBorrar) {
                lvl.sendParticles(ParticleTypes.LARGE_SMOKE, ent.getX(), ent.getY() + 0.8, ent.getZ(), 10, 0.25, 0.4, 0.25, 0.02);
                ent.discard();
            }
        }
    }
}
