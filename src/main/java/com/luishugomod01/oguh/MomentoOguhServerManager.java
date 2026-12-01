package com.luishugomod01.oguh;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.entity.FrogzillaEntity;
import com.luishugomod01.entity.HombreRocaEntity;
import com.luishugomod01.entity.MimicEntity;
import com.luishugomod01.network.MomentoOguhPayload;
import com.luishugomod01.network.MomentoOguhRetoSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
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

    private static long tickInicioSecuencia = 0L;
    private static long tickAperturaGrieta = 0L;
    private static long tickCambioFase = 0L;
    private static long tickFinReto = 0L;
    private static int duracionFase1Ticks = 0;
    private static int duracionFase2Ticks = 0;

    // Registro para evitar que un jugador pierda más de 1 vida en un mismo Momento Oguh tras reaparecer
    private static final Set<UUID> JUGADORES_YA_CASTIGADOS = new HashSet<>();
    private static final Set<UUID> JUGADORES_CON_CASTIGO_PENDIENTE = new HashSet<>();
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
        secuenciaActiva = true;
        retoAbierto = false;
        retoActual = tipo;
        tickInicioSecuencia = nowTick;
        tickAperturaGrieta = nowTick + TICKS_INTRO_HASTA_GRIETA;

        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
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

        MomentoOguhPayload iniciarVisual = new MomentoOguhPayload("mantener");
        MomentoOguhRetoSyncPayload limpiarHud = MomentoOguhRetoSyncPayload.inactivo();
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, limpiarHud);
            ServerPlayNetworking.send(p, iniciarVisual);
        }

        if (tipo == TipoMomentoOguh.MIASMA_ABISAL) {
            Ruleta_Hardcore.sincronizarLunaSangreClientes(srv);
        }
    }

    public static void detenerYLimpiar(MinecraftServer srv, boolean cierreSuave) {
        boolean pausabaContaminacion = isPausandoContaminacion();

        limpiarMobsTemporalesOguh(srv);
        restaurarBloquesSantuario(srv);

        secuenciaActiva = false;
        retoAbierto = false;
        retoActual = null;
        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
        TICKS_FUERA_AGUA_GRACIA.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        PAREJA_OBJETIVO.clear();
        portadorMarcaUuid = null;
        portadorMarcaNombre = "";
        portadorFalloDisparado = false;

        MomentoOguhRetoSyncPayload inactivo = MomentoOguhRetoSyncPayload.inactivo();
        MomentoOguhPayload accionVisual = new MomentoOguhPayload(cierreSuave ? "cerrar" : "reset");
        for (ServerPlayer p : srv.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(p, inactivo);
            ServerPlayNetworking.send(p, accionVisual);
        }

        if (pausabaContaminacion) {
            Ruleta_Hardcore.sincronizarLunaSangreClientes(srv);
        }
    }

    public static void limpiarEstadoEnMemoria() {
        secuenciaActiva = false;
        retoAbierto = false;
        retoActual = null;
        JUGADORES_YA_CASTIGADOS.clear();
        JUGADORES_CON_CASTIGO_PENDIENTE.clear();
        TICKS_FUERA_AGUA_GRACIA.clear();
        ULTIMA_POS_SEGURA_OVERWORLD.clear();
        BLOQUES_TEMPORALES_SANTUARIO.clear();
        PAREJA_OBJETIVO.clear();
        portadorMarcaUuid = null;
        portadorMarcaNombre = "";
        portadorFalloDisparado = false;
    }

    public static void onPlayerJoin(ServerPlayer player) {
        if (!secuenciaActiva) {
            return;
        }
        ServerPlayNetworking.send(player, new MomentoOguhPayload("mantener"));
    }

    public static void onPlayerDeath(ServerPlayer deadPlayer, MinecraftServer srv) {
        if (!secuenciaActiva || deadPlayer == null) {
            return;
        }
        UUID deadId = deadPlayer.getUUID();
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
        if (!secuenciaActiva || !retoAbierto || retoActual != TipoMomentoOguh.SANTUARIO_EFIMERO) {
            return;
        }
        // Permitir volver al Overworld si alguien estaba en otra dimensión, pero bloquear huir del Overworld
        if (origin.dimension().equals(Level.OVERWORLD) && !destination.dimension().equals(Level.OVERWORLD)) {
            Vec3 back = ULTIMA_POS_SEGURA_OVERWORLD.getOrDefault(player.getUUID(), new Vec3(santuarioX, santuarioY + 1.0, santuarioZ));
            MinecraftServer srv = origin.getServer();
            if (srv != null) {
                Ruleta_Hardcore.programarTarea(srv.getTickCount() + 1L, () -> {
                    if (player.isAlive() && !player.hasDisconnected()) {
                        player.teleportTo(origin, back.x, back.y, back.z, Set.of(), player.getYRot(), player.getXRot(), true);
                        player.sendOverlayMessage(Component.literal("§c§l⛩ ¡Los portales desde el Overworld están sellados durante el Santuario Efímero!"));
                        origin.playSound(null, back.x, back.y, back.z, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 1.0f, 0.7f);
                    }
                });
            }
        }
    }

    public static void tick(MinecraftServer srv) {
        if (!secuenciaActiva || retoActual == null) {
            return;
        }

        long currentTick = srv.getTickCount();

        // Esperar a que la animación abra la grieta en el cielo (22.1s)
        if (!retoAbierto) {
            if (currentTick >= tickAperturaGrieta) {
                inicializarFaseJugable(srv, currentTick);
            }
            return;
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
        }

        if (currentTick % 4 == 0) {
            sincronizarHudJugadores(srv, currentTick);
        }

        if (currentTick >= tickFinReto) {
            srv.getPlayerList().broadcastSystemMessage(
                    anuncioOguh("La grieta se cierra en el firmamento",
                            retoActual.getNombreVisible(),
                            "El reto ha terminado."),
                    false
            );
            detenerYLimpiar(srv, true);
        }
    }

    private static void inicializarFaseJugable(MinecraftServer srv, long currentTick) {
        retoAbierto = true;
        List<ServerPlayer> vivos = obtenerJugadoresSupervivenciaVivos(srv);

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
        }

        srv.getPlayerList().broadcastSystemMessage(
                anuncioOguh("MOMENTO OGUH", retoActual.getNombreVisible().toUpperCase(), retoActual.getDescripcionHud()),
                false
        );
        sincronizarHudJugadores(srv, currentTick);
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
                    sp.sendOverlayMessage(Component.literal("§c§l🌊 ¡SUMERGE LA CABEZA BAJO EL AGUA INMEDIATAMENTE!"));
                }
                if (fuera >= 10 && currentTick % 8 == 0) {
                    aplicarGolpeAbisalOguh(sp, 7.5f, "§c§l🌊 ¡FALLASTE EL AHOGO RITUAL! Debías mantener todo el cuerpo sumergido.");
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
        }
    }

    private static void restaurarBloquesSantuario(MinecraftServer srv) {
        if (BLOQUES_TEMPORALES_SANTUARIO.isEmpty()) {
            return;
        }
        ServerLevel overworld = srv.overworld();
        for (Map.Entry<BlockPos, BlockState> e : BLOQUES_TEMPORALES_SANTUARIO.entrySet()) {
            overworld.setBlockAndUpdate(e.getKey(), e.getValue());
        }
        BLOQUES_TEMPORALES_SANTUARIO.clear();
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
                    aplicarGolpeAbisalOguh(sp, 3.5f, "§c§l👁 ¡NO MIRES AL CIELO! ¡BAJA LA CÁMARA YA!");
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
            sp.sendOverlayMessage(Component.literal("🌀 ¡Desorientación espacial de Oguh (" + (indicePulso + 1) + "/4)!").withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(0xF0ABFC).withBold(true)));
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
                    aplicarGolpeAbisalOguh(sp, 3.0f, "§c§l🔥 ¡EL SUELO NATURAL TE QUEMA! ¡Sube a bloques procesados o barco!");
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
                    aplicarGolpeAbisalOguh(sp, 8.0f, "§c§l💥 ¡CARNE EXPUESTA! ¡Llevar armadura equipada es letal!");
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
    // SINCRONIZACIÓN HUD EN TIEMPO REAL POR JUGADOR
    // =========================================================================
    private static void sincronizarHudJugadores(MinecraftServer srv, long currentTick) {
        for (ServerPlayer sp : srv.getPlayerList().getPlayers()) {
            MomentoOguhRetoSyncPayload payload = construirPayloadParaJugador(srv, sp, currentTick);
            ServerPlayNetworking.send(sp, payload);
        }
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
                            : "🛡 Protege a " + objNombre + " (" + hp + " HP)";
                } else {
                    estado = portadorFalloDisparado ? "☠ ¡El Portador ha caído!" : "🛡 Sobrevive a la marca";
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
        }

        return new MomentoOguhRetoSyncPayload(
                true,
                retoActual.getId(),
                retoActual.getNombreVisible(),
                retoActual.getDescripcionHud(),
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

    private static void aplicarGolpeAbisalOguh(ServerPlayer sp, float dano, String mensajeOverlay) {
        if (!sp.isAlive() || sp.isCreative() || sp.isSpectator()) {
            return;
        }
        ServerLevel sLvl = (ServerLevel) sp.level();
        sp.sendOverlayMessage(Component.literal(mensajeOverlay));
        sLvl.sendParticles(ParticleTypes.DAMAGE_INDICATOR, sp.getX(), sp.getY() + 1.0, sp.getZ(), 6, 0.25, 0.35, 0.25, 0.1);
        // fellOutOfWorld tiene BYPASSES_INVULNERABILITY y BYPASSES_ARMOR: ignora armadura, resistencia y Tótem
        sp.hurtServer(sLvl, sLvl.damageSources().fellOutOfWorld(), dano);
    }

    private static void enviarCabezazoClientes(MinecraftServer srv) {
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
