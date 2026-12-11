package com.luishugomod01.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.lugo.minijuegos.AscensoLavaMinijuego;
import com.luishugomod01.lugo.minijuegos.CuatroCamarasMinijuego;
import com.luishugomod01.lugo.minijuegos.LluviaCieloMinijuego;
import com.luishugomod01.lugo.minijuegos.LuzRojaMinijuego;
import com.luishugomod01.lugo.minijuegos.PisoColoresMinijuego;
import com.luishugomod01.lugo.minijuegos.PuenteCristalMinijuego;
import com.luishugomod01.lugo.minijuegos.TntRunMinijuego;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import com.luishugomod01.vidas.VidasJugadorAccessor;
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundClearTitlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

public final class MomentoLugoServerManager {

    public enum Estado {
        INACTIVO,
        CONVOCATORIA,
        PREPARACION,
        EJECUCION,
        CIERRE
    }

    public static final ResourceKey<Level> DIM_MOMENTO_LUGO = ResourceKey.create(
            Registries.DIMENSION,
            Ruleta_Hardcore.id("momento_lugo")
    );

    private static final int TICKS_CONVOCATORIA = 6000;
    private static final int TICKS_PREPARACION = 100;
    private static final int TICKS_CIERRE = 60;
    private static final String SEPARADOR = "§8§m----------------------------------------";

    private static final Map<TipoMomentoLugo, Supplier<MinijuegoLugo>> REGISTRO = new EnumMap<>(TipoMomentoLugo.class);

    static {
        REGISTRO.put(TipoMomentoLugo.CUATRO_CAMARAS, CuatroCamarasMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.PISO_COLORES, PisoColoresMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.TNT_RUN, TntRunMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.LUZ_ROJA, LuzRojaMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.LLUVIA_CIELO, LluviaCieloMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.ASCENSO_LAVA, AscensoLavaMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.PUENTE_CRISTAL, PuenteCristalMinijuego::new);
    }

    private static Estado estado = Estado.INACTIVO;
    private static boolean modoSorpresa = true;
    private static TipoMomentoLugo tipoSeleccionado = null;
    private static MinijuegoLugo minijuegoActivo = null;
    private static int faseTicks = 0;
    private static int cupoGanadores = 1;
    private static boolean cierreConGanadores = false;
    private static final List<UUID> CIERRE_GANADORES = new ArrayList<>();
    private static final Set<UUID> INSCRITOS = new LinkedHashSet<>();
    private static final Set<UUID> ESPECTADORES_PREINSCRITOS = new LinkedHashSet<>();
    private static final Set<UUID> PARTICIPANTES_TOTALES = new LinkedHashSet<>();
    private static final List<UUID> PARTICIPANTES_VIVOS = new ArrayList<>();
    private static final List<UUID> ORDEN_ELIMINACION = new ArrayList<>();
    private static final RandomSource RANDOM = RandomSource.create();

    private MomentoLugoServerManager() {
    }

    public static boolean isActivo() {
        return estado != Estado.INACTIVO;
    }

    public static boolean isEnJuego() {
        return estado == Estado.PREPARACION || estado == Estado.EJECUCION || estado == Estado.CIERRE;
    }

    public static boolean estaEnMomentoLugo(UUID uuid) {
        if (uuid == null || estado == Estado.INACTIVO) {
            return false;
        }
        return PARTICIPANTES_TOTALES.contains(uuid)
                || ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(uuid);
    }

    public static boolean esParticipanteVivo(UUID uuid) {
        return uuid != null && PARTICIPANTES_VIVOS.contains(uuid);
    }

    public static int getTotalParticipantesIniciales() {
        return PARTICIPANTES_TOTALES.size();
    }

    public static List<ServerPlayer> getParticipantesVivos(MinecraftServer server) {
        List<ServerPlayer> list = new ArrayList<>();
        if (server == null) {
            return list;
        }
        for (UUID uuid : PARTICIPANTES_VIVOS) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected() && sp.isAlive()) {
                list.add(sp);
            }
        }
        return list;
    }

    public static ServerLevel obtenerArenaLevel(MinecraftServer server) {
        ServerLevel custom = server.getLevel(DIM_MOMENTO_LUGO);
        return custom != null ? custom : server.overworld();
    }

    public static BlockPos obtenerArenaOrigen(MinecraftServer server) {
        return server.getLevel(DIM_MOMENTO_LUGO) != null
                ? new BlockPos(0, 100, 0)
                : new BlockPos(0, 240, 0);
    }

    public static void enviarTitulo(ServerPlayer sp, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        if (sp == null || sp.hasDisconnected() || sp.connection == null) {
            return;
        }
        sp.connection.send(new ClientboundSetTitlesAnimationPacket(fadeIn, stay, fadeOut));
        sp.connection.send(new ClientboundSetTitleTextPacket(title != null ? Component.literal(title) : Component.empty()));
        sp.connection.send(new ClientboundSetSubtitleTextPacket(subtitle != null ? Component.literal(subtitle) : Component.empty()));
    }

    public static void enviarTituloGlobal(MinecraftServer server, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        if (server == null) {
            return;
        }
        for (UUID uuid : PARTICIPANTES_TOTALES) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null) {
                enviarTitulo(sp, title, subtitle, fadeIn, stay, fadeOut);
            }
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!PARTICIPANTES_TOTALES.contains(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                enviarTitulo(sp, title, subtitle, fadeIn, stay, fadeOut);
            }
        }
    }

    public static void limpiarTituloYActionBar(ServerPlayer sp) {
        if (sp == null || sp.hasDisconnected() || sp.connection == null) {
            return;
        }
        sp.sendOverlayMessage(Component.empty());
        sp.connection.send(new ClientboundClearTitlesPacket(true));
    }

    private static void limpiarActionBarParticipantesYEspectadores(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (UUID uuid : PARTICIPANTES_TOTALES) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                sp.sendOverlayMessage(Component.empty());
            }
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!PARTICIPANTES_TOTALES.contains(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                sp.sendOverlayMessage(Component.empty());
            }
        }
    }

    private static String obtenerTituloHud() {
        if (modoSorpresa || tipoSeleccionado == null) {
            return "MOMENTO LUGO • Sorpresa";
        }
        return "MOMENTO LUGO • " + tipoSeleccionado.getNombreVisible();
    }

    private static int obtenerMaxCupoActual() {
        return (!modoSorpresa && tipoSeleccionado != null) ? tipoSeleccionado.getMaxJugadores() : 20;
    }

    private static void enviarHudConvocatoriaATodos(MinecraftServer server) {
        if (server == null || estado != Estado.CONVOCATORIA) {
            return;
        }
        int maxCupo = obtenerMaxCupoActual();
        int seg = Math.max(0, (faseTicks + 19) / 20);
        boolean lleno = INSCRITOS.size() >= maxCupo;
        String sub = lleno ? "CUPO LLENO • Usa /ruleta espectear" : "Usa /ruleta participo";
        MomentoLugoHudPayload payload = new MomentoLugoHudPayload(
                true,
                1,
                obtenerTituloHud(),
                sub,
                seg,
                300,
                INSCRITOS.size(),
                maxCupo,
                lleno ? 0xFF9F43 : 0xF5B82E
        );
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, payload);
        }
    }

    private static void enviarHudParticipantesYEspectadores(MinecraftServer server, MomentoLugoHudPayload payload) {
        if (server == null || payload == null) {
            return;
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (estaEnMomentoLugo(sp.getUUID())) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }

    private static void enviarHudInactivoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        MomentoLugoHudPayload off = MomentoLugoHudPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    public static void enviarHudPersonalizado(MinecraftServer server, String subtitulo, int segRestantes, int segTotales, int acentoRgb) {
        if (server == null || estado != Estado.EJECUCION) {
            return;
        }
        MomentoLugoHudPayload payload = new MomentoLugoHudPayload(
                true,
                3,
                obtenerTituloHud(),
                subtitulo,
                Math.max(0, segRestantes),
                Math.max(1, segTotales),
                PARTICIPANTES_VIVOS.size(),
                obtenerMaxCupoActual(),
                acentoRgb
        );
        enviarHudParticipantesYEspectadores(server, payload);
    }

    public static boolean iniciarConvocatoriaSorpresa(MinecraftServer server) {
        if (server == null || estado != Estado.INACTIVO) {
            return false;
        }
        limpiarVariablesRonda();
        estado = Estado.CONVOCATORIA;
        modoSorpresa = true;
        tipoSeleccionado = null;
        faseTicks = TICKS_CONVOCATORIA;

        enviarBannerConvocatoria(server, "Momento Lugo Sorpresa", 20);
        enviarHudConvocatoriaATodos(server);
        reproducirSonidoGlobal(server, SoundEvents.BELL_BLOCK, 1.0F, 1.0F);
        return true;
    }

    public static boolean iniciarConvocatoriaEspecifica(MinecraftServer server, TipoMomentoLugo tipo) {
        if (server == null || tipo == null || estado != Estado.INACTIVO) {
            return false;
        }
        if (!tipo.isImplementado() || !REGISTRO.containsKey(tipo)) {
            return false;
        }
        limpiarVariablesRonda();
        estado = Estado.CONVOCATORIA;
        modoSorpresa = false;
        tipoSeleccionado = tipo;
        faseTicks = TICKS_CONVOCATORIA;

        enviarBannerConvocatoria(server, tipo.getNombreVisible(), tipo.getMaxJugadores());
        enviarHudConvocatoriaATodos(server);
        reproducirSonidoGlobal(server, SoundEvents.BELL_BLOCK, 1.0F, 1.0F);
        return true;
    }

    private static void enviarBannerConvocatoria(MinecraftServer server, String nombreMinijuego, int maxCupo) {
        broadcast(server, SEPARADOR);
        broadcast(server, "§6§l✦ MOMENTO LUGO ✦ §e" + nombreMinijuego);
        broadcast(server, "§75 minutos para inscribirse §8• §7Cupo máx: §e" + maxCupo);
        broadcast(server, "§7Sin riesgo de vidas ni pérdida de objetos");

        MutableComponent btnParticipar = Component.literal("§a§l[✔ PARTICIPAR]")
                .withStyle(style -> style
                        .withClickEvent(new ClickEvent.RunCommand("/ruleta participo"))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal("§aHaz clic para entrar al minijuego sin riesgo"))));
        MutableComponent btnEspectear = Component.literal("§b§l[► ESPECTEAR]")
                .withStyle(style -> style
                        .withClickEvent(new ClickEvent.RunCommand("/ruleta espectear"))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal("§bHaz clic para observar a los participantes en vivo"))));
        MutableComponent filaBotones = Component.literal("  ")
                .append(btnParticipar)
                .append(Component.literal("  "))
                .append(btnEspectear);
        server.getPlayerList().broadcastSystemMessage(filaBotones, false);
        broadcast(server, SEPARADOR);
    }

    public static int validarForzarInicio(MinecraftServer server) {
        if (server == null || estado != Estado.CONVOCATORIA) {
            return 0;
        }
        for (UUID uuid : INSCRITOS) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected() && sp.isAlive()
                    && !ControlledSpectatorServerManager.estaEnEspectadorControlado(uuid)) {
                return 1;
            }
        }
        return -1;
    }

    public static int forzarInicioConvocatoria(MinecraftServer server) {
        int res = validarForzarInicio(server);
        if (res != 1) {
            return res;
        }
        iniciarPreparacion(server);
        return 1;
    }

    public static int inscribirJugador(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return 0;
        }
        if (estado != Estado.CONVOCATORIA) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] No hay ninguna convocatoria abierta en este momento."));
            return 0;
        }
        UUID uuid = sp.getUUID();
        if (sp instanceof VidasJugadorAccessor acc && acc.ruleta$isVidasInicializadas() && acc.ruleta$getVidas() <= 0) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] No puedes participar porque estás eliminado (0 vidas)."));
            return 0;
        }
        if (ControlledSpectatorServerManager.estaEnEspectadorControlado(uuid)) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] No puedes inscribirte mientras estás en modo espectador."));
            return 0;
        }
        if (INSCRITOS.contains(uuid)) {
            sp.sendSystemMessage(Component.literal("§e[Momento Lugo] Ya estás inscrito en esta convocatoria (§a" + INSCRITOS.size() + " §einscritos)."));
            return 1;
        }
        int maxCupo = obtenerMaxCupoActual();
        if (INSCRITOS.size() >= maxCupo) {
            sp.sendSystemMessage(Component.literal("§e[Momento Lugo] Cupo lleno (§c" + INSCRITOS.size() + "/" + maxCupo + "§e) — puedes usar §b/ruleta espectear§e."));
            return 0;
        }
        ESPECTADORES_PREINSCRITOS.remove(uuid);
        INSCRITOS.add(uuid);
        sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.8F, 1.2F);
        broadcast(server, "§d[Momento Lugo] §a" + sp.getScoreboardName() + " §7se ha inscrito (§e" + INSCRITOS.size() + "/" + maxCupo + "§7).");
        enviarHudConvocatoriaATodos(server);
        return 1;
    }

    public static int alternarEspecteo(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return 0;
        }
        UUID uuid = sp.getUUID();
        if (estado == Estado.CONVOCATORIA) {
            if (INSCRITOS.contains(uuid)) {
                sp.sendSystemMessage(Component.literal("§e[Momento Lugo] Ya estás inscrito como participante en esta convocatoria."));
                return 0;
            }
            if (ESPECTADORES_PREINSCRITOS.remove(uuid)) {
                sp.sendSystemMessage(Component.literal("§7[Momento Lugo] Has cancelado tu pre-inscripción para espectear."));
                return 1;
            }
            if (ControlledSpectatorServerManager.estaEnEspectadorControlado(uuid)) {
                sp.sendSystemMessage(Component.literal("§c[Momento Lugo] Ya te encuentras en modo espectador controlado."));
                return 0;
            }
            ESPECTADORES_PREINSCRITOS.add(uuid);
            sp.sendSystemMessage(Component.literal("§b[Momento Lugo] §7Quedaste anotado para espectear en cuanto inicie el minijuego. Usa §b/ruleta espectear §7de nuevo para cancelar."));
            return 1;
        }
        if (ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(uuid)) {
            ControlledSpectatorServerManager.salirEspecteoMomentoLugo(sp, server);
            ServerPlayNetworking.send(sp, MomentoLugoHudPayload.inactivo());
            sp.sendSystemMessage(Component.literal("§7[Momento Lugo] Has salido del modo espectador."));
            return 1;
        }
        if (estado != Estado.PREPARACION && estado != Estado.EJECUCION && estado != Estado.CIERRE) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] Solo puedes usar /ruleta espectear durante una convocatoria o minijuego en curso."));
            return 0;
        }
        if (PARTICIPANTES_VIVOS.contains(uuid)) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] Ya estás participando como jugador vivo en el minijuego."));
            return 0;
        }
        if (ControlledSpectatorServerManager.estaEnEspectadorControlado(uuid)) {
            sp.sendSystemMessage(Component.literal("§c[Momento Lugo] Ya te encuentras en modo espectador controlado."));
            return 0;
        }
        ControlledSpectatorServerManager.iniciarEspecteoMomentoLugo(sp, server);
        sp.sendSystemMessage(Component.literal("§b[Momento Lugo] Ahora estás especteando a los participantes. Usa §e/ruleta espectear §bde nuevo para salir."));
        return 1;
    }

    public static void tick(MinecraftServer server) {
        if (server == null || estado == Estado.INACTIVO) {
            return;
        }
        if (estado == Estado.CONVOCATORIA) {
            tickConvocatoria(server);
        } else if (estado == Estado.PREPARACION) {
            tickPreparacion(server);
        } else if (estado == Estado.EJECUCION) {
            tickEjecucion(server);
        } else if (estado == Estado.CIERRE) {
            tickCierre(server);
        }
    }

    private static void tickConvocatoria(MinecraftServer server) {
        faseTicks--;
        if (faseTicks % 20 == 0) {
            enviarHudConvocatoriaATodos(server);
        }
        if (faseTicks == 100 || faseTicks == 80 || faseTicks == 60 || faseTicks == 40 || faseTicks == 20) {
            reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_HAT.value(), 0.65F, 1.15F);
        }

        if (faseTicks <= 0) {
            iniciarPreparacion(server);
        }
    }

    private static void iniciarPreparacion(MinecraftServer server) {
        List<ServerPlayer> validos = new ArrayList<>();
        for (UUID uuid : INSCRITOS) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected() && sp.isAlive()
                    && !ControlledSpectatorServerManager.estaEnEspectadorControlado(uuid)) {
                validos.add(sp);
            }
        }
        if (validos.isEmpty()) {
            broadcast(server, "§7[Momento Lugo] Convocatoria cancelada por falta de participantes.");
            enviarHudInactivoATodos(server);
            limpiarVariablesRonda();
            return;
        }

        TipoMomentoLugo elegido = tipoSeleccionado;
        if (modoSorpresa || elegido == null) {
            Optional<TipoMomentoLugo> opt = TipoMomentoLugo.elegirAleatorioCompatible(validos.size(), RANDOM);
            if (opt.isEmpty()) {
                broadcast(server, "§c[Momento Lugo] No hay minijuegos compatibles para §e" + validos.size() + " §cjugadores.");
                enviarHudInactivoATodos(server);
                limpiarVariablesRonda();
                return;
            }
            elegido = opt.get();
        }
        if (validos.size() < elegido.getMinJugadores()) {
            broadcast(server, "§c[Momento Lugo] §e" + elegido.getNombreVisible() + " §crequiere al menos §e"
                    + elegido.getMinJugadores() + " §cjugadores.");
            enviarHudInactivoATodos(server);
            limpiarVariablesRonda();
            return;
        }

        Supplier<MinijuegoLugo> factory = REGISTRO.get(elegido);
        if (factory == null) {
            enviarHudInactivoATodos(server);
            limpiarVariablesRonda();
            return;
        }

        tipoSeleccionado = elegido;
        minijuegoActivo = factory.get();
        minijuegoActivo.configurarParticipantes(validos.size());
        cupoGanadores = validos.size() <= 3 ? 1 : (validos.size() <= 6 ? 2 : 3);

        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos origen = obtenerArenaOrigen(server);
        limpiarVolumenGlobalDimension(arenaLevel, origen);
        minijuegoActivo.construirArena(arenaLevel, origen);

        PARTICIPANTES_TOTALES.clear();
        PARTICIPANTES_VIVOS.clear();
        ORDEN_ELIMINACION.clear();

        float spawnYaw = minijuegoActivo.getSpawnYawInicial();
        int totalValidos = validos.size();
        for (int i = 0; i < totalValidos; i++) {
            ServerPlayer sp = validos.get(i);
            MomentoLugoSavedData.guardarSnapshot(server, sp);
            Ruleta_Hardcore.removerCadenasVacio(sp);
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setTicksFrozen(0);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.fallDistance = 0.0F;
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().setFoodLevel(20);
            sp.getFoodData().setSaturation(5.0F);
            sp.setGameMode(GameType.ADVENTURE);
            Vec3 spawnPos = minijuegoActivo.getSpawnInicial(origen, i, totalValidos);
            sp.teleportTo(arenaLevel, spawnPos.x, spawnPos.y, spawnPos.z,
                    Set.of(), spawnYaw, 0.0F, true);
            PARTICIPANTES_TOTALES.add(sp.getUUID());
            PARTICIPANTES_VIVOS.add(sp.getUUID());
        }

        for (UUID specUuid : ESPECTADORES_PREINSCRITOS) {
            if (PARTICIPANTES_TOTALES.contains(specUuid)) {
                continue;
            }
            ServerPlayer spec = server.getPlayerList().getPlayer(specUuid);
            if (spec != null && !spec.hasDisconnected()
                    && !ControlledSpectatorServerManager.estaEnEspectadorControlado(specUuid)) {
                ControlledSpectatorServerManager.iniciarEspecteoMomentoLugo(spec, server);
            }
        }
        ESPECTADORES_PREINSCRITOS.clear();

        MomentoLugoHudPayload off = MomentoLugoHudPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!estaEnMomentoLugo(sp.getUUID())) {
                ServerPlayNetworking.send(sp, off);
            }
        }

        estado = Estado.PREPARACION;
        faseTicks = TICKS_PREPARACION;

        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 2, obtenerTituloHud(), "Preparando partida...", 5, 5, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), 0xF5B82E
        ));
        broadcast(server, "§5§l✦ MOMENTO LUGO: " + elegido.getNombreVisible().toUpperCase() + " ✦ §eParticipantes: §f"
                + validos.size() + " §8| §ePodio: §fTop " + cupoGanadores + " §8| §7Inicia en 5s");
        enviarTituloGlobal(server, "§6§lMOMENTO LUGO", "§e" + elegido.getNombreVisible(), 4, 36, 6);
        reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
    }

    private static void tickPreparacion(MinecraftServer server) {
        if (minijuegoActivo != null) {
            minijuegoActivo.tickPreparacion(server, obtenerArenaLevel(server), obtenerArenaOrigen(server));
        }
        faseTicks--;
        if (faseTicks % 20 == 0 && faseTicks > 0) {
            int seg = faseTicks / 20;
            enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                    true, 2, obtenerTituloHud(), "Comenzando en breve...", seg, 5, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), 0xF5B82E
            ));
        }
        if (faseTicks == 60) {
            enviarTituloGlobal(server, "§e§l3", "", 2, 14, 4);
            reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, 0.9F);
        } else if (faseTicks == 40) {
            enviarTituloGlobal(server, "§6§l2", "", 2, 14, 4);
            reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, 1.05F);
        } else if (faseTicks == 20) {
            enviarTituloGlobal(server, "§c§l1", "", 2, 14, 4);
            reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, 1.2F);
        }

        if (faseTicks <= 0) {
            estado = Estado.EJECUCION;
            ServerLevel arenaLevel = obtenerArenaLevel(server);
            BlockPos origen = obtenerArenaOrigen(server);
            List<ServerPlayer> vivos = getParticipantesVivos(server);
            enviarTituloGlobal(server, "§a§l¡A JUGAR!", "", 2, 18, 6);
            minijuegoActivo.iniciar(server, arenaLevel, origen, vivos, cupoGanadores);
            reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.7F, 1.2F);
        }
    }

    private static void tickEjecucion(MinecraftServer server) {
        if (minijuegoActivo == null) {
            detenerYRestaurarSeguro(server);
            return;
        }
        for (ServerPlayer sp : getParticipantesVivos(server)) {
            if (sp.gameMode.getGameModeForPlayer() != GameType.ADVENTURE) {
                sp.setGameMode(GameType.ADVENTURE);
            }
            sp.getFoodData().setFoodLevel(20);
            sp.getFoodData().setSaturation(5.0F);
            sp.clearFire();
            sp.setAirSupply(sp.getMaxAirSupply());
            if (sp.getHealth() < sp.getMaxHealth()) {
                sp.setHealth(sp.getMaxHealth());
            }
        }
        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos origen = obtenerArenaOrigen(server);
        minijuegoActivo.tick(server, arenaLevel, origen);
    }

    private static void tickCierre(MinecraftServer server) {
        faseTicks--;
        if (cierreConGanadores && (faseTicks == 56 || faseTicks == 38 || faseTicks == 20)) {
            lanzarFuegoArtificialCosmetico(server);
        }
        if (faseTicks <= 0) {
            cerrarEventoYRestaurar(server);
        }
    }

    private static void lanzarFuegoArtificialCosmetico(MinecraftServer server) {
        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos origen = obtenerArenaOrigen(server);
        double fx = origen.getX() + 0.5D + (RANDOM.nextDouble() - 0.5D) * 6.0D;
        double fy = origen.getY() + 1.5D;
        double fz = origen.getZ() + 0.5D + (RANDOM.nextDouble() - 0.5D) * 6.0D;

        ItemStack stack = new ItemStack(Items.FIREWORK_ROCKET, 1);
        FireworkExplosion exp = new FireworkExplosion(
                FireworkExplosion.Shape.LARGE_BALL,
                IntList.of(0xFFD700, 0x00E8D8, 0xFF45D8),
                IntList.of(0xFFFFFF),
                true,
                true
        );
        stack.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(exp)));
        FireworkRocketEntity rocket = new FireworkRocketEntity(arenaLevel, fx, fy, fz, stack);
        arenaLevel.addFreshEntity(rocket);
    }

    public static void eliminarParticipante(MinecraftServer server, ServerPlayer sp, String motivo) {
        if (server == null || sp == null || estado != Estado.EJECUCION) {
            return;
        }
        UUID uuid = sp.getUUID();
        if (!PARTICIPANTES_VIVOS.remove(uuid)) {
            return;
        }
        if (!ORDEN_ELIMINACION.contains(uuid)) {
            ORDEN_ELIMINACION.add(uuid);
        }
        if (minijuegoActivo != null) {
            minijuegoActivo.alEliminarJugador(sp);
        }
        sp.removeAllEffects();
        sp.clearFire();
        sp.setDeltaMovement(Vec3.ZERO);
        sp.fallDistance = 0.0F;
        sp.setHealth(sp.getMaxHealth());
        enviarTitulo(sp, "§c§lELIMINADO", "§7" + motivo, 2, 32, 8);
        broadcast(server, "§c[Momento Lugo] §e" + sp.getScoreboardName() + " §cha sido eliminado (" + motivo + "). Quedan §e"
                + PARTICIPANTES_VIVOS.size() + " §cvivos.");
        ControlledSpectatorServerManager.iniciarEspecteoMomentoLugo(sp, server);
        ControlledSpectatorServerManager.reasignarObservadoresMomentoLugo(server, uuid);
    }

    public static void revivirEmpateRonda(MinecraftServer server, List<UUID> jugadores, ServerLevel arenaLevel, BlockPos origen) {
        if (server == null || jugadores == null || jugadores.isEmpty()) {
            return;
        }
        for (UUID uuid : jugadores) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null || sp.hasDisconnected()) {
                continue;
            }
            ORDEN_ELIMINACION.remove(uuid);
            if (!PARTICIPANTES_VIVOS.contains(uuid)) {
                PARTICIPANTES_VIVOS.add(uuid);
            }
            if (ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(uuid)) {
                ControlledSpectatorServerManager.salirEspecteoMomentoLugoSinTeleporte(sp);
            }
            sp.setCamera(sp);
            sp.setGameMode(GameType.ADVENTURE);
            sp.removeAllEffects();
            sp.clearFire();
            sp.setDeltaMovement(Vec3.ZERO);
            sp.fallDistance = 0.0F;
            sp.setHealth(sp.getMaxHealth());
            sp.teleportTo(arenaLevel, origen.getX() + 0.5D, origen.getY() + 1.0D, origen.getZ() + 0.5D,
                    Set.of(), sp.getYRot(), sp.getXRot(), true);
        }
        ControlledSpectatorServerManager.reasignarObservadoresMomentoLugo(server, null);
    }

    public static void finalizarSinGanadores(MinecraftServer server) {
        if (server == null || estado == Estado.INACTIVO || estado == Estado.CIERRE) {
            return;
        }
        limpiarActionBarParticipantesYEspectadores(server);
        broadcast(server, SEPARADOR);
        broadcast(server, "§c§l✦ MOMENTO LUGO — SIN GANADORES ✦");
        broadcast(server, "§7Nadie logró sobrevivir al minijuego. No se entregaron premios.");
        broadcast(server, SEPARADOR);

        cierreConGanadores = false;
        CIERRE_GANADORES.clear();
        enviarTituloGlobal(server, "§c§lSIN GANADORES", "§7Nadie sobrevivió a la prueba", 4, 46, 10);
        reproducirSonidoGlobal(server, SoundEvents.WITHER_DEATH, 0.55F, 0.85F);

        estado = Estado.CIERRE;
        faseTicks = TICKS_CIERRE;
        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 4, obtenerTituloHud(), "Sin ganadores", 3, 3, 0, obtenerMaxCupoActual(), 0xFF4757
        ));
    }

    public static void finalizarConGanadores(MinecraftServer server, List<UUID> ganadoresOrdenados) {
        if (server == null || estado == Estado.INACTIVO || estado == Estado.CIERRE) {
            return;
        }
        limpiarActionBarParticipantesYEspectadores(server);

        List<UUID> podioFinal = new ArrayList<>();
        Set<UUID> usados = new HashSet<>();
        if (ganadoresOrdenados != null) {
            for (UUID id : ganadoresOrdenados) {
                if (id != null && usados.add(id)) {
                    podioFinal.add(id);
                }
            }
        }
        for (UUID id : PARTICIPANTES_VIVOS) {
            if (usados.add(id)) {
                podioFinal.add(id);
            }
        }
        for (int i = ORDEN_ELIMINACION.size() - 1; i >= 0 && podioFinal.size() < cupoGanadores; i--) {
            UUID id = ORDEN_ELIMINACION.get(i);
            if (usados.add(id)) {
                podioFinal.add(id);
            }
        }

        int totalPodio = Math.min(cupoGanadores, podioFinal.size());
        if (totalPodio <= 0) {
            finalizarSinGanadores(server);
            return;
        }

        CIERRE_GANADORES.clear();
        broadcast(server, SEPARADOR);
        broadcast(server, "§6§l✦ MOMENTO LUGO — PODIO FINAL ✦");
        for (int i = 0; i < totalPodio; i++) {
            int puesto = i + 1;
            UUID ganadorId = podioFinal.get(i);
            CIERRE_GANADORES.add(ganadorId);
            MomentoLugoSavedData.encolarPremio(server, ganadorId, puesto);
            ServerPlayer gp = server.getPlayerList().getPlayer(ganadorId);
            String nombre = gp != null ? gp.getScoreboardName() : ganadorId.toString();
            String prefijo = puesto == 1 ? "§6§l1.º" : (puesto == 2 ? "§f§l2.º" : "§c§l3.º");
            broadcast(server, "  " + prefijo + " §8— §e" + nombre);
        }

        MutableComponent btnReclamar = Component.literal("§6§l[★ RECLAMAR PREMIO]")
                .withStyle(style -> style
                        .withClickEvent(new ClickEvent.RunCommand("/ruleta reclamar"))
                        .withHoverEvent(new HoverEvent.ShowText(Component.literal("§eHaz clic para abrir tu Caja de Shulker de premio"))));
        server.getPlayerList().broadcastSystemMessage(Component.literal("  ").append(btnReclamar), false);
        broadcast(server, SEPARADOR);

        reproducirSonidoGlobal(server, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.9F, 1.0F);

        for (UUID uuid : PARTICIPANTES_TOTALES) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null) {
                continue;
            }
            int idxPodio = CIERRE_GANADORES.indexOf(uuid);
            if (idxPodio >= 0) {
                int puesto = idxPodio + 1;
                String sub = puesto == 1 ? "§e1.er Lugar — Premio dorado" : (puesto == 2 ? "§f2.º Lugar — Premio plateado" : "§63.er Lugar — Premio bronce");
                enviarTitulo(sp, "§6§l¡VICTORIA!", sub, 4, 46, 10);
            } else {
                enviarTitulo(sp, "§c§lFIN DEL EVENTO", "§7Mejor suerte la próxima ronda", 4, 46, 10);
            }
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!PARTICIPANTES_TOTALES.contains(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                enviarTitulo(sp, "§6§l¡FIN DEL EVENTO!", "§ePodio definido", 4, 46, 10);
            }
        }

        cierreConGanadores = true;
        estado = Estado.CIERRE;
        faseTicks = TICKS_CIERRE;
        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 4, obtenerTituloHud(), "¡Podio definido!", 3, 3, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), 0xF5B82E
        ));
    }

    public static void detenerYRestaurarSeguro(MinecraftServer server) {
        if (server == null || estado == Estado.INACTIVO) {
            return;
        }
        broadcast(server, "§e[Momento Lugo] Evento detenido. Restaurando participantes de forma segura...");
        cerrarEventoYRestaurar(server);
    }

    private static void cerrarEventoYRestaurar(MinecraftServer server) {
        enviarHudInactivoATodos(server);
        ControlledSpectatorServerManager.finalizarTodosEspectadoresMomentoLugo(server);

        for (UUID uuid : new ArrayList<>(PARTICIPANTES_TOTALES)) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                MomentoLugoSavedData.consumirYRestaurarSnapshot(server, sp);
                limpiarTituloYActionBar(sp);
            }
        }

        if (minijuegoActivo != null) {
            ServerLevel arenaLevel = obtenerArenaLevel(server);
            BlockPos origen = obtenerArenaOrigen(server);
            minijuegoActivo.finalizar(server, arenaLevel, origen);
            minijuegoActivo.limpiarArena(arenaLevel, origen);
            limpiarVolumenGlobalDimension(arenaLevel, origen);
        }

        limpiarVariablesRonda();
    }

    private static void limpiarVolumenGlobalDimension(ServerLevel arenaLevel, BlockPos origen) {
        if (arenaLevel == null || origen == null || !arenaLevel.dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        int minY = origen.getY() - 40;
        int maxY = origen.getY() + 68;
        int levelMinY = arenaLevel.getMinY();
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int cx = -3; cx <= 3; cx++) {
            for (int cz = -3; cz <= 10; cz++) {
                LevelChunk chunk = arenaLevel.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                int baseX = cx << 4;
                int baseZ = cz << 4;
                for (int s = 0; s < sections.length; s++) {
                    LevelChunkSection sec = sections[s];
                    if (sec == null || sec.hasOnlyAir()) {
                        continue;
                    }
                    int secMinY = levelMinY + (s << 4);
                    int secMaxY = secMinY + 15;
                    if (secMaxY < minY || secMinY > maxY) {
                        continue;
                    }
                    int yStart = Math.max(minY, secMinY) - secMinY;
                    int yEnd = Math.min(maxY, secMaxY) - secMinY;
                    for (int ly = yStart; ly <= yEnd; ly++) {
                        int wy = secMinY + ly;
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                if (!sec.getBlockState(lx, ly, lz).isAir()) {
                                    mPos.set(baseX + lx, wy, baseZ + lz);
                                    arenaLevel.setBlock(mPos, air, 2);
                                }
                            }
                        }
                    }
                }
            }
        }

        AABB box = new AABB(
                origen.getX() - 64.0D, origen.getY() - 64.0D, origen.getZ() - 64.0D,
                origen.getX() + 64.0D, origen.getY() + 96.0D, origen.getZ() + 180.0D
        );
        for (Entity e : arenaLevel.getEntitiesOfClass(Entity.class, box,
                ent -> ent instanceof AbstractArrow
                        || ent instanceof FallingBlockEntity
                        || ent instanceof ItemEntity
                        || ent instanceof Display
                        || ent instanceof FireworkRocketEntity)) {
            e.discard();
        }
    }

    public static void onPlayerJoin(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return;
        }
        if (!PARTICIPANTES_TOTALES.contains(sp.getUUID()) && MomentoLugoSavedData.tieneSnapshot(sp.getUUID())) {
            MomentoLugoSavedData.consumirYRestaurarSnapshot(server, sp);
            sp.sendSystemMessage(Component.literal("§e[Momento Lugo] Tu inventario y ubicación originales han sido restaurados tras tu desconexión."));
        }
        if (estado == Estado.CONVOCATORIA) {
            int maxCupo = obtenerMaxCupoActual();
            int seg = Math.max(0, (faseTicks + 19) / 20);
            boolean lleno = INSCRITOS.size() >= maxCupo;
            ServerPlayNetworking.send(sp, new MomentoLugoHudPayload(
                    true,
                    1,
                    obtenerTituloHud(),
                    lleno ? "CUPO LLENO • Usa /ruleta espectear" : "Usa /ruleta participo",
                    seg,
                    300,
                    INSCRITOS.size(),
                    maxCupo,
                    lleno ? 0xFF9F43 : 0xF5B82E
            ));
        } else {
            ServerPlayNetworking.send(sp, MomentoLugoHudPayload.inactivo());
        }
    }

    public static void onPlayerDisconnect(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return;
        }
        UUID uuid = sp.getUUID();
        INSCRITOS.remove(uuid);
        ESPECTADORES_PREINSCRITOS.remove(uuid);
        if (estado == Estado.EJECUCION && PARTICIPANTES_VIVOS.contains(uuid)) {
            eliminarParticipante(server, sp, "desconexión");
        }
    }

    public static void limpiarEstadoEnMemoria() {
        limpiarVariablesRonda();
    }

    private static void limpiarVariablesRonda() {
        estado = Estado.INACTIVO;
        modoSorpresa = true;
        tipoSeleccionado = null;
        minijuegoActivo = null;
        faseTicks = 0;
        cupoGanadores = 1;
        cierreConGanadores = false;
        CIERRE_GANADORES.clear();
        INSCRITOS.clear();
        ESPECTADORES_PREINSCRITOS.clear();
        PARTICIPANTES_TOTALES.clear();
        PARTICIPANTES_VIVOS.clear();
        ORDEN_ELIMINACION.clear();
    }

    public static void broadcast(MinecraftServer server, String msg) {
        server.getPlayerList().broadcastSystemMessage(Component.literal(msg), false);
    }

    public static void enviarActionBarGlobal(MinecraftServer server, String msg) {
        if (server == null) {
            return;
        }
        Component comp = Component.literal(msg);
        for (UUID uuid : PARTICIPANTES_TOTALES) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                sp.sendOverlayMessage(comp);
            }
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!PARTICIPANTES_TOTALES.contains(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                sp.sendOverlayMessage(comp);
            }
        }
    }

    public static void reproducirSonidoGlobal(MinecraftServer server, net.minecraft.sounds.SoundEvent sound, float vol, float pitch) {
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), sound, SoundSource.MASTER, vol, pitch);
        }
    }
}
