package com.luishugomod01.lugo;

import com.luishugomod01.Ruleta_Hardcore;
import com.luishugomod01.lugo.minijuegos.AscensoLavaMinijuego;
import com.luishugomod01.lugo.minijuegos.SillasLocasMinijuego;
import com.luishugomod01.lugo.minijuegos.PescaTesorosMinijuego;
import com.luishugomod01.lugo.minijuegos.BombLobbersMinijuego;
import com.luishugomod01.lugo.minijuegos.ConstruirMemoriaMinijuego;
import com.luishugomod01.lugo.minijuegos.CuatroCamarasMinijuego;
import com.luishugomod01.lugo.minijuegos.BarridoInfernalMinijuego;
import com.luishugomod01.lugo.minijuegos.ChoqueEsferasMinijuego;
import com.luishugomod01.lugo.minijuegos.LluviaCieloMinijuego;
import com.luishugomod01.lugo.minijuegos.LugoDiceMinijuego;
import com.luishugomod01.lugo.minijuegos.LuzRojaMinijuego;
import com.luishugomod01.lugo.minijuegos.PaginasMortalesMinijuego;
import com.luishugomod01.lugo.minijuegos.PapaCalienteMinijuego;
import com.luishugomod01.lugo.minijuegos.PisoColoresMinijuego;
import com.luishugomod01.lugo.minijuegos.PuenteCristalMinijuego;
import com.luishugomod01.lugo.minijuegos.ReyColinaMinijuego;
import com.luishugomod01.lugo.minijuegos.SplashToonMinijuego;
import com.luishugomod01.lugo.minijuegos.SpleefMinijuego;
import com.luishugomod01.lugo.minijuegos.TicTacBoomMinijuego;
import com.luishugomod01.lugo.minijuegos.TntRunMinijuego;
import com.luishugomod01.network.ConstruirMemoriaSyncPayload;
import com.luishugomod01.network.SillasLocasSyncPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import com.luishugomod01.network.BarridoInfernalSyncPayload;
import com.luishugomod01.network.ChoqueEsferasSyncPayload;
import com.luishugomod01.network.LugoDiceSyncPayload;
import com.luishugomod01.network.MomentoLugoAnuncioPayload;
import com.luishugomod01.network.PaginasMortalesSyncPayload;
import com.luishugomod01.network.SplashToonSyncPayload;
import com.luishugomod01.network.MomentoLugoBriefingPayload;
import com.luishugomod01.network.MomentoLugoHudPayload;
import com.luishugomod01.vidas.ControlledSpectatorServerManager;
import com.luishugomod01.vidas.VidasJugadorAccessor;
import it.unimi.dsi.fastutil.ints.IntList;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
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
        ANUNCIO,
        CONVOCATORIA,
        BRIEFING,
        PREPARACION,
        EJECUCION,
        CIERRE
    }

    public static final ResourceKey<Level> DIM_MOMENTO_LUGO = ResourceKey.create(
            Registries.DIMENSION,
            Ruleta_Hardcore.id("momento_lugo")
    );

    private static final int TICKS_RULETA_INTRO = 100;
    private static final int TICKS_ANUNCIO = 320;
    private static final int TICKS_CONVOCATORIA = 6000;
    private static final int TICKS_BRIEFING = 800;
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
        REGISTRO.put(TipoMomentoLugo.PAPA_CALIENTE, PapaCalienteMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.SPLEEF, SpleefMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.REY_COLINA, ReyColinaMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.GUERRA_BOMBAS, BombLobbersMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.TIC_TAC_BOOM, TicTacBoomMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.SPLASHTOON, SplashToonMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.CONSTRUIR_MEMORIA, ConstruirMemoriaMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.PAGINAS_MORTALES, PaginasMortalesMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.LUGO_DICE, LugoDiceMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.BARRIDO_INFERNAL, BarridoInfernalMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.CHOQUE_ESFERAS, ChoqueEsferasMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.SILLAS_LOCAS, SillasLocasMinijuego::new);
        REGISTRO.put(TipoMomentoLugo.PESCA_TESOROS, PescaTesorosMinijuego::new);
    }

    private static Estado estado = Estado.INACTIVO;
    private static boolean modoSorpresa = true;
    private static TipoMomentoLugo tipoSeleccionado = null;
    private static MinijuegoLugo minijuegoActivo = null;
    private static int faseTicks = 0;
    private static int cupoGanadores = 1;
    private static boolean cierreConGanadores = false;
    private static boolean cierrePorEquipo = false;
    private static final List<UUID> CIERRE_GANADORES = new ArrayList<>();
    private static final Set<UUID> INSCRITOS = new LinkedHashSet<>();
    private static final Set<UUID> ESPECTADORES_PREINSCRITOS = new LinkedHashSet<>();
    private static final Set<UUID> PARTICIPANTES_TOTALES = new LinkedHashSet<>();
    private static final List<UUID> PARTICIPANTES_VIVOS = new ArrayList<>();
    private static final List<UUID> ORDEN_ELIMINACION = new ArrayList<>();
    private static final Set<UUID> PARKOUR_BRIEFING_COMPLETADO = new HashSet<>();
    private static final RandomSource RANDOM = RandomSource.create();

    private MomentoLugoServerManager() {
    }

    public static boolean isActivo() {
        return estado != Estado.INACTIVO;
    }

    public static boolean isEnJuego() {
        return estado == Estado.BRIEFING || estado == Estado.PREPARACION || estado == Estado.EJECUCION || estado == Estado.CIERRE;
    }

    public static boolean estaEnBriefing(UUID uuid) {
        return estado == Estado.BRIEFING && estaEnMomentoLugo(uuid);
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

    public static BlockPos obtenerBriefingOrigen(MinecraftServer server) {
        return server.getLevel(DIM_MOMENTO_LUGO) != null
                ? new BlockPos(500, 100, 0)
                : new BlockPos(500, 240, 0);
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

    public static void enviarHudInactivoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        MomentoLugoHudPayload off = MomentoLugoHudPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    private static void enviarBriefingParticipantesYEspectadores(MinecraftServer server) {
        if (server == null || estado != Estado.BRIEFING || tipoSeleccionado == null) {
            return;
        }
        int seg = Math.max(0, (faseTicks + 19) / 20);
        String infoPodio = "Podio: Top " + cupoGanadores + " • Participantes: " + PARTICIPANTES_VIVOS.size();
        MomentoLugoBriefingPayload payload = new MomentoLugoBriefingPayload(
                true,
                tipoSeleccionado.getNombreVisible(),
                tipoSeleccionado.getObjetivo(),
                tipoSeleccionado.getReglas(),
                infoPodio,
                seg,
                40
        );
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (estaEnMomentoLugo(sp.getUUID())) {
                ServerPlayNetworking.send(sp, payload);
            }
        }
    }

    private static void enviarBriefingInactivoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        MomentoLugoBriefingPayload off = MomentoLugoBriefingPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, off);
        }
    }

    private static void enviarAnuncioInactivoATodos(MinecraftServer server) {
        if (server == null) {
            return;
        }
        MomentoLugoAnuncioPayload off = MomentoLugoAnuncioPayload.inactivo();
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
        estado = Estado.ANUNCIO;
        modoSorpresa = true;
        tipoSeleccionado = null;
        faseTicks = TICKS_RULETA_INTRO + TICKS_ANUNCIO;
        enviarAnuncioInicioATodos(server);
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
        estado = Estado.ANUNCIO;
        modoSorpresa = false;
        tipoSeleccionado = tipo;
        faseTicks = TICKS_RULETA_INTRO + TICKS_ANUNCIO;
        enviarAnuncioInicioATodos(server);
        return true;
    }

    private static void enviarAnuncioInicioATodos(MinecraftServer server) {
        List<UUID> pool = new ArrayList<>();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            pool.add(sp.getUUID());
        }
        long seed = RANDOM.nextLong();
        MomentoLugoAnuncioPayload payload = new MomentoLugoAnuncioPayload(true, TICKS_ANUNCIO, seed, pool);
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, payload);
        }
    }

    private static void abrirConvocatoriaDesdeAnuncio(MinecraftServer server) {
        enviarAnuncioInactivoATodos(server);
        estado = Estado.CONVOCATORIA;
        faseTicks = TICKS_CONVOCATORIA;
        enviarAnuncioNarrativoConvocatoria(server);
        enviarHudConvocatoriaATodos(server);
        reproducirSonidoGlobal(server, SoundEvents.BELL_BLOCK, 1.0F, 1.0F);
    }

    public static void enviarAnuncioNarrativoConvocatoria(MinecraftServer server) {
        if (server == null) {
            return;
        }
        MutableComponent header = Component.literal("✦ MOMENTO LUGO")
                .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFFBE2E)));

        MutableComponent body;
        if (modoSorpresa || tipoSeleccionado == null) {
            body = Component.literal("¡El Momento Lugo ha llegado! Se ha preparado un minijuego especial sorpresa sin riesgo de vidas para competir por jugosas recompensas en Cajas de Shulker. Al terminar el contador de 5 minutos, los participantes serán teletransportados a la Sala de Espera.")
                    .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2)));
        } else {
            body = Component.literal("¡El Momento Lugo ha llegado! Se ha preparado el desafío ")
                    .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2)))
                    .append(Component.literal(tipoSeleccionado.getNombreVisible())
                            .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFFE066))))
                    .append(Component.literal(" sin riesgo de vidas para competir por jugosas recompensas en Cajas de Shulker. Al terminar el contador de 5 minutos, los participantes serán teletransportados a la Sala de Espera.")
                            .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2))));
        }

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

        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(header, false);
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(body, false);
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(filaBotones, false);
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
    }

    public static int validarForzarInicio(MinecraftServer server) {
        if (server == null) {
            return 0;
        }
        if (estado == Estado.ANUNCIO) {
            return 3;
        }
        if (estado == Estado.BRIEFING) {
            return 2;
        }
        if (estado != Estado.CONVOCATORIA) {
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

    public static int forzarSaltarAnuncio(MinecraftServer server) {
        if (server == null || estado != Estado.ANUNCIO) {
            return 0;
        }
        abrirConvocatoriaDesdeAnuncio(server);
        return 1;
    }

    public static int forzarInicioConvocatoria(MinecraftServer server) {
        int res = validarForzarInicio(server);
        if (res != 1) {
            return res;
        }
        iniciarBriefing(server);
        return 1;
    }

    public static int forzarSaltarBriefing(MinecraftServer server) {
        if (server == null || estado != Estado.BRIEFING) {
            return 0;
        }
        iniciarPreparacionDesdeBriefing(server);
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
            ServerPlayNetworking.send(sp, MomentoLugoBriefingPayload.inactivo());
            ServerPlayNetworking.send(sp, ConstruirMemoriaSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, SplashToonSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, PaginasMortalesSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, LugoDiceSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, BarridoInfernalSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, ChoqueEsferasSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, SillasLocasSyncPayload.inactivo());
            ServerPlayNetworking.send(sp, PescaTesorosSyncPayload.inactivo());
            sp.sendSystemMessage(Component.literal("§7[Momento Lugo] Has salido del modo espectador."));
            return 1;
        }
        if (estado != Estado.BRIEFING && estado != Estado.PREPARACION && estado != Estado.EJECUCION && estado != Estado.CIERRE) {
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
        if (estado == Estado.BRIEFING && tipoSeleccionado != null) {
            int seg = Math.max(0, (faseTicks + 19) / 20);
            String infoPodio = "Podio: Top " + cupoGanadores + " • Participantes: " + PARTICIPANTES_VIVOS.size();
            ServerPlayNetworking.send(sp, new MomentoLugoBriefingPayload(
                    true,
                    tipoSeleccionado.getNombreVisible(),
                    tipoSeleccionado.getObjetivo(),
                    tipoSeleccionado.getReglas(),
                    infoPodio,
                    seg,
                    40
            ));
        }
        sp.sendSystemMessage(Component.literal("§b[Momento Lugo] Ahora estás especteando a los participantes. Usa §e/ruleta espectear §bde nuevo para salir."));
        return 1;
    }

    public static void tick(MinecraftServer server) {
        if (server == null || estado == Estado.INACTIVO) {
            return;
        }
        if (estado == Estado.ANUNCIO) {
            tickAnuncio(server);
        } else if (estado == Estado.CONVOCATORIA) {
            tickConvocatoria(server);
        } else if (estado == Estado.BRIEFING) {
            tickBriefing(server);
        } else if (estado == Estado.PREPARACION) {
            tickPreparacion(server);
        } else if (estado == Estado.EJECUCION) {
            tickEjecucion(server);
        } else if (estado == Estado.CIERRE) {
            tickCierre(server);
        }
    }

    private static void tickAnuncio(MinecraftServer server) {
        faseTicks--;
        if (faseTicks <= 0) {
            abrirConvocatoriaDesdeAnuncio(server);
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
            iniciarBriefing(server);
        }
    }

    private static boolean esDentroOctogono(int dx, int dz) {
        return Math.abs(dx) <= 11 && Math.abs(dz) <= 11 && (Math.abs(dx) + Math.abs(dz) <= 16);
    }

    private static boolean esParedOctogono(int dx, int dz) {
        return esDentroOctogono(dx, dz)
                && (Math.abs(dx) == 11 || Math.abs(dz) == 11 || (Math.abs(dx) + Math.abs(dz) == 16));
    }

    private static void construirSalaBriefing(ServerLevel level, BlockPos bOrigen) {
        limpiarSalaBriefing(level, bOrigen);
        int bx = bOrigen.getX();
        int by = bOrigen.getY();
        int bz = bOrigen.getZ();

        for (int dx = -11; dx <= 11; dx++) {
            for (int dz = -11; dz <= 11; dz++) {
                if (!esDentroOctogono(dx, dz)) {
                    continue;
                }
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                boolean esPared = esParedOctogono(dx, dz);

                Block piso;
                if (dx == 0 && dz == 0) {
                    piso = Blocks.GOLD_BLOCK;
                } else if (ax <= 2 && az <= 2) {
                    if (ax == 2 && az == 2) {
                        piso = Blocks.GOLD_BLOCK;
                    } else {
                        piso = Blocks.STAINED_GLASS.yellow();
                        level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                    }
                } else if ((ax <= 1 || az <= 1) && ax <= 9 && az <= 9) {
                    piso = Blocks.SMOOTH_QUARTZ;
                } else if (ax == 10 || az == 10 || (ax + az) == 15) {
                    piso = Blocks.POLISHED_DEEPSLATE;
                } else {
                    piso = Blocks.DEEPSLATE_TILES;
                }
                level.setBlock(new BlockPos(bx + dx, by, bz + dz), piso.defaultBlockState(), 2);

                boolean esTragaluz = ax <= 5 && az <= 5 && (ax + az) <= 7;
                boolean esMarcoTragaluz = !esTragaluz && ax <= 6 && az <= 6 && (ax + az) <= 9;
                Block techo;
                if (esTragaluz) {
                    techo = ((dx + dz) & 1) == 0 ? Blocks.TINTED_GLASS : Blocks.STAINED_GLASS.lightBlue();
                } else if (esMarcoTragaluz) {
                    techo = Blocks.GOLD_BLOCK;
                } else {
                    techo = Blocks.POLISHED_DEEPSLATE;
                }
                level.setBlock(new BlockPos(bx + dx, by + 12, bz + dz), techo.defaultBlockState(), 2);

                if (esPared) {
                    boolean esVertice = (ax == 11 && az == 5) || (ax == 5 && az == 11);
                    boolean esPilar = esVertice || dx == 0 || dz == 0;
                    for (int dy = 1; dy <= 11; dy++) {
                        Block muro;
                        if (esPilar) {
                            muro = (dy == 1 || dy == 11) ? Blocks.POLISHED_DEEPSLATE : Blocks.QUARTZ_PILLAR;
                        } else if (dy == 1 || dy == 11) {
                            muro = Blocks.POLISHED_DEEPSLATE;
                        } else if (dy == 6 || dy == 10) {
                            muro = (ax + az) % 2 == 0 ? Blocks.GILDED_BLACKSTONE : Blocks.GOLD_BLOCK;
                        } else {
                            muro = Blocks.DEEPSLATE_BRICKS;
                        }
                        level.setBlock(new BlockPos(bx + dx, by + dy, bz + dz), muro.defaultBlockState(), 2);
                    }
                }
            }
        }

        level.setBlock(new BlockPos(bx, by + 11, bz), Blocks.IRON_CHAIN.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 10, bz), Blocks.IRON_CHAIN.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 9, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 8, bz), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
        BlockState farolColgante = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        BlockState farolAlmaColgante = Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
        level.setBlock(new BlockPos(bx - 1, by + 8, bz), farolColgante, 2);
        level.setBlock(new BlockPos(bx + 1, by + 8, bz), farolColgante, 2);
        level.setBlock(new BlockPos(bx, by + 8, bz - 1), farolColgante, 2);
        level.setBlock(new BlockPos(bx, by + 8, bz + 1), farolColgante, 2);

        int[][] esquinasFaroles = new int[][] {
                { -9, -5 }, { -5, -9 }, { 5, -9 }, { 9, -5 },
                { 9, 5 }, { 5, 9 }, { -5, 9 }, { -9, 5 }
        };
        for (int i = 0; i < esquinasFaroles.length; i++) {
            int fx = bx + esquinasFaroles[i][0];
            int fz = bz + esquinasFaroles[i][1];
            level.setBlock(new BlockPos(fx, by + 11, fz), Blocks.IRON_CHAIN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(fx, by + 10, fz), Blocks.IRON_CHAIN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(fx, by + 9, fz), (i % 2 == 0 ? farolColgante : farolAlmaColgante), 2);
        }

        for (int px = -3; px <= 3; px++) {
            for (int pz = -9; pz <= -7; pz++) {
                level.setBlock(new BlockPos(bx + px, by, bz + pz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            }
        }
        level.setBlock(new BlockPos(bx, by + 1, bz - 8), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 2, bz - 8), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 3, bz - 8), Blocks.DYED_SHULKER_BOX.yellow().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx - 2, by + 1, bz - 8), Blocks.IRON_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx - 2, by + 2, bz - 8), Blocks.DYED_SHULKER_BOX.lightGray().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 2, by + 1, bz - 8), Blocks.COPPER_BLOCK.waxed().unaffected().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 2, by + 2, bz - 8), Blocks.DYED_SHULKER_BOX.orange().defaultBlockState(), 2);

        int[][] pasosParkour = new int[][] {
                { 8, -4, 1 },
                { 9, -2, 2 },
                { 8, 0, 3 },
                { 9, 2, 4 },
                { 8, 4, 5 },
                { 7, 6, 5 },
                { 9, 5, 6 }
        };
        for (int s = 0; s < pasosParkour.length; s++) {
            int ox = pasosParkour[s][0];
            int oz = pasosParkour[s][1];
            int oy = pasosParkour[s][2];
            boolean esMeta = (s == pasosParkour.length - 1);
            Block b = esMeta ? Blocks.EMERALD_BLOCK : (s % 2 == 0 ? Blocks.SMOOTH_QUARTZ : Blocks.GOLD_BLOCK);
            level.setBlock(new BlockPos(bx + ox, by + oy, bz + oz), b.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - ox, by + oy, bz + oz), b.defaultBlockState(), 2);
        }
        level.setBlock(new BlockPos(bx + 8, by + 6, bz + 5), Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 8, by + 6, bz + 6), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 9, by + 6, bz + 6), Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx - 8, by + 6, bz + 5), Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx - 8, by + 6, bz + 6), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx - 9, by + 6, bz + 6), Blocks.SMOOTH_QUARTZ.defaultBlockState(), 2);

        construirExhibicionBriefing(level, bOrigen);
    }

    private static void construirExhibicionBriefing(ServerLevel level, BlockPos bOrigen) {
        if (tipoSeleccionado == TipoMomentoLugo.PESCA_TESOROS) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    if (dz >= 1) {
                        BlockState pierBlock = (dz == 1)
                                ? Blocks.SPRUCE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP)
                                : Blocks.OAK_PLANKS.defaultBlockState();
                        level.setBlock(new BlockPos(bx + dx, by, bz + dz), pierBlock, 2);
                    } else {
                        level.setBlock(new BlockPos(bx + dx, by - 2, bz + dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                        level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), Blocks.STAINED_GLASS.cyan().defaultBlockState(), 2);
                        level.setBlock(new BlockPos(bx + dx, by, bz + dz), Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), 2);
                    }
                }
            }

            level.setBlock(new BlockPos(bx, by + 1, bz - 1), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz - 1), Blocks.CHEST.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 1, bz + 1), Blocks.BARREL.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 2, bz + 1), Blocks.LANTERN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 1, by + 1, bz + 1), Blocks.SPRUCE_FENCE.defaultBlockState(), 2);

            BlockState leaves = Blocks.JUNGLE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
            level.setBlock(new BlockPos(bx - 2, by + 1, bz + 1), Blocks.JUNGLE_LOG.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 2, bz + 1), Blocks.JUNGLE_LOG.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 3, bz + 1), Blocks.JUNGLE_LOG.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 4, bz + 1), leaves, 2);
            level.setBlock(new BlockPos(bx - 1, by + 4, bz + 1), leaves, 2);
            level.setBlock(new BlockPos(bx - 3, by + 4, bz + 1), leaves, 2);
            level.setBlock(new BlockPos(bx - 2, by + 4, bz), leaves, 2);
            level.setBlock(new BlockPos(bx - 2, by + 4, bz + 2), leaves, 2);
            return;
        }
        if (tipoSeleccionado == TipoMomentoLugo.SILLAS_LOCAS) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        continue;
                    }
                    Block piso;
                    boolean esquinaNeon = (Math.abs(dx) == 2 && dz == 0) || (dx == 0 && Math.abs(dz) == 2);
                    if (esquinaNeon) {
                        piso = (dx != 0) ? Blocks.CONCRETE.magenta() : Blocks.CONCRETE.cyan();
                    } else {
                        piso = Blocks.POLISHED_BLACKSTONE;
                    }
                    level.setBlock(new BlockPos(bx + dx, by, bz + dz), piso.defaultBlockState(), 2);
                }
            }
            level.setBlock(new BlockPos(bx, by - 1, bz), Blocks.OBSIDIAN.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 1, bz + 1), Blocks.CONCRETE.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz + 1), Blocks.GOLD_BLOCK.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx, by + 4, bz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 1, by + 4, bz), Blocks.TINTED_GLASS.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 1, by + 4, bz), Blocks.TINTED_GLASS.defaultBlockState(), 2);
            return;
        }
        if (tipoSeleccionado == TipoMomentoLugo.CHOQUE_ESFERAS) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz > 9) {
                        continue;
                    }
                    Block base = (Math.abs(dx) <= 1 && Math.abs(dz) <= 1) ? Blocks.SMOOTH_QUARTZ : Blocks.PACKED_ICE;
                    level.setBlock(new BlockPos(bx + dx, by, bz + dz), base.defaultBlockState(), 2);
                }
            }
            level.setBlock(new BlockPos(bx, by - 1, bz), Blocks.SEA_LANTERN.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx - 2, by + 1, bz), Blocks.PACKED_ICE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 2, bz), Blocks.CONCRETE.cyan().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 3, by + 2, bz), Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 2, bz - 1), Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 2, bz + 1), Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 3, bz), Blocks.CONCRETE.white().defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx + 2, by + 1, bz), Blocks.DYED_TERRACOTTA.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 2, bz), Blocks.CONCRETE.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 3, by + 2, bz), Blocks.STAINED_GLASS.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 2, bz - 1), Blocks.STAINED_GLASS.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 2, bz + 1), Blocks.STAINED_GLASS.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 3, bz), Blocks.CONCRETE.white().defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
            return;
        }
        if (tipoSeleccionado == TipoMomentoLugo.BARRIDO_INFERNAL) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) > 2) {
                        continue;
                    }
                    level.setBlock(new BlockPos(bx + dx, by, bz + dz), Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                }
            }
            level.setBlock(new BlockPos(bx, by - 1, bz), Blocks.SEA_LANTERN.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.OBSIDIAN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 3, bz), Blocks.OBSIDIAN.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 4, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx - 1, by + 1, bz), Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 1, bz), Blocks.STAINED_GLASS.orange().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 1, by + 1, bz), Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 1, bz), Blocks.STAINED_GLASS.orange().defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx, by + 2, bz - 1), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz - 2), Blocks.IRON_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz + 1), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz + 2), Blocks.IRON_BLOCK.defaultBlockState(), 2);
            return;
        }
        if (tipoSeleccionado == TipoMomentoLugo.LUGO_DICE) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean esEsquina = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                    boolean esCentro = dx == 0 && dz == 0;
                    Block base = esEsquina ? Blocks.GOLD_BLOCK : (esCentro ? Blocks.CRIMSON_PLANKS : Blocks.POLISHED_BLACKSTONE);
                    level.setBlock(new BlockPos(bx + dx, by, bz + dz), base.defaultBlockState(), 2);
                    if (esCentro) {
                        level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                    }
                }
            }

            level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 2, bz), Blocks.LECTERN.defaultBlockState(), 2);

            level.setBlock(new BlockPos(bx - 2, by, bz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 1, bz), Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 2, bz), Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 2, by + 3, bz), Blocks.WOOL.white().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx - 3, by + 3, bz), Blocks.WOOL.white().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by, bz), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 1, bz), Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 2, bz), Blocks.OAK_FENCE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 2, by + 3, bz), Blocks.WOOL.red().defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx + 3, by + 3, bz), Blocks.WOOL.red().defaultBlockState(), 2);
            return;
        }
        if (tipoSeleccionado == TipoMomentoLugo.PAGINAS_MORTALES) {
            int bx = bOrigen.getX();
            int by = bOrigen.getY();
            int bz = bOrigen.getZ() + 8;

            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    boolean esEsquina = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                    boolean esCentro = dx == 0 && dz == 0;
                    Block base = esEsquina ? Blocks.GOLD_BLOCK : (esCentro ? Blocks.POLISHED_BLACKSTONE : Blocks.RED_NETHER_BRICKS);
                    level.setBlock(new BlockPos(bx + dx, by, bz + dz), base.defaultBlockState(), 2);
                    if (esCentro) {
                        level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                    }
                }
            }

            level.setBlock(new BlockPos(bx, by + 1, bz - 1), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
            level.setBlock(new BlockPos(bx, by + 1, bz + 1), Blocks.POLISHED_BLACKSTONE.defaultBlockState(), 2);

            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(new BlockPos(bx - 1, by + 1, bz + dz), (dz == 0 ? Blocks.CONCRETE.white() : Blocks.SMOOTH_QUARTZ).defaultBlockState(), 2);
                level.setBlock(new BlockPos(bx + 1, by + 1, bz + dz), (dz == 0 ? Blocks.BONE_BLOCK : Blocks.SMOOTH_QUARTZ).defaultBlockState(), 2);
            }
            level.setBlock(new BlockPos(bx, by + 2, bz), Blocks.LECTERN.defaultBlockState(), 2);
            for (int side = -2; side <= 2; side += 4) {
                level.setBlock(new BlockPos(bx + side, by, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
                level.setBlock(new BlockPos(bx + side, by + 1, bz), Blocks.BONE_BLOCK.defaultBlockState(), 2);
                level.setBlock(new BlockPos(bx + side, by + 2, bz), Blocks.SHROOMLIGHT.defaultBlockState(), 2);
                level.setBlock(new BlockPos(bx + side, by + 3, bz), Blocks.LANTERN.defaultBlockState(), 2);
            }
            return;
        }
        if (tipoSeleccionado != TipoMomentoLugo.CONSTRUIR_MEMORIA) {
            return;
        }
        int bx = bOrigen.getX();
        int by = bOrigen.getY();
        int bz = bOrigen.getZ() + 8;

        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                boolean esEsquina = Math.abs(dx) == 1 && Math.abs(dz) == 1;
                boolean esCentro = dx == 0 && dz == 0;
                Block base = esEsquina ? Blocks.GOLD_BLOCK : (esCentro ? Blocks.SMOOTH_STONE : Blocks.POLISHED_DEEPSLATE);
                level.setBlock(new BlockPos(bx + dx, by, bz + dz), base.defaultBlockState(), 2);
                if (esCentro) {
                    level.setBlock(new BlockPos(bx + dx, by - 1, bz + dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
                }
            }
        }

        level.setBlock(new BlockPos(bx - 1, by + 1, bz), Blocks.CONCRETE.lime().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 1, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 1, by + 1, bz), Blocks.CONCRETE.red().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 1, bz - 1), Blocks.DIAMOND_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 1, bz + 1), Blocks.CONCRETE.lightBlue().defaultBlockState(), 2);

        level.setBlock(new BlockPos(bx - 1, by + 2, bz), Blocks.CONCRETE.lightBlue().defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 2, bz), Blocks.DIAMOND_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx + 1, by + 2, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);
        level.setBlock(new BlockPos(bx, by + 3, bz), Blocks.GOLD_BLOCK.defaultBlockState(), 2);

        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                for (int dy = 1; dy <= 3; dy++) {
                    level.setBlock(new BlockPos(bx + dx, by + dy, bz + dz), Blocks.STAINED_GLASS.lightBlue().defaultBlockState(), 2);
                }
            }
        }
        level.setBlock(new BlockPos(bx, by + 4, bz), Blocks.GLASS.defaultBlockState(), 2);
    }

    private static void limpiarSalaBriefing(ServerLevel level, BlockPos bOrigen) {
        if (level == null || bOrigen == null) {
            return;
        }
        int bx = bOrigen.getX();
        int by = bOrigen.getY();
        int bz = bOrigen.getZ();
        BlockState air = Blocks.AIR.defaultBlockState();
        for (int dx = -14; dx <= 14; dx++) {
            for (int dz = -14; dz <= 14; dz++) {
                for (int dy = -3; dy <= 15; dy++) {
                    BlockPos pos = new BlockPos(bx + dx, by + dy, bz + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, air, 2);
                    }
                }
            }
        }
    }

    private static void iniciarBriefing(MinecraftServer server) {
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
        BlockPos bOrigen = obtenerBriefingOrigen(server);
        construirSalaBriefing(arenaLevel, bOrigen);

        PARTICIPANTES_TOTALES.clear();
        PARTICIPANTES_VIVOS.clear();
        ORDEN_ELIMINACION.clear();
        PARKOUR_BRIEFING_COMPLETADO.clear();

        int totalValidos = validos.size();
        for (int i = 0; i < totalValidos; i++) {
            ServerPlayer sp = validos.get(i);
            MomentoLugoSavedData.guardarSnapshot(server, sp);
            Ruleta_Hardcore.removerCadenasVacio(sp);
            sp.getInventory().clearContent();
            sp.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            sp.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
            sp.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            sp.getInventory().setChanged();
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
            sp.removeAllEffects();
            sp.clearFire();
            sp.setTicksFrozen(0);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.fallDistance = 0.0F;
            sp.setHealth(sp.getMaxHealth());
            sp.getFoodData().setFoodLevel(20);
            sp.getFoodData().setSaturation(5.0F);
            sp.setGameMode(GameType.ADVENTURE);
            double bx = bOrigen.getX() + 0.5D;
            double bz = bOrigen.getZ() + 0.5D;
            if (totalValidos > 1) {
                double ang = (2.0D * Math.PI * i) / totalValidos;
                bx += Math.cos(ang) * 3.0D;
                bz += Math.sin(ang) * 3.0D;
            }
            float yaw = totalValidos > 1
                    ? (float) Math.toDegrees(Math.atan2((bOrigen.getZ() + 0.5D) - bz, (bOrigen.getX() + 0.5D) - bx)) - 90.0F
                    : 0.0F;
            sp.teleportTo(arenaLevel, bx, bOrigen.getY() + 1.0D, bz, Set.of(), yaw, 0.0F, true);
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

        BlockPos origen = obtenerArenaOrigen(server);
        limpiarVolumenGlobalDimension(arenaLevel, origen);
        minijuegoActivo.construirArena(arenaLevel, origen);

        estado = Estado.BRIEFING;
        faseTicks = TICKS_BRIEFING;

        enviarHudInactivoATodos(server);
        enviarBriefingParticipantesYEspectadores(server);
        MutableComponent briefHeader = Component.literal("✦ MOMENTO LUGO")
                .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFFBE2E)));
        MutableComponent briefBody = Component.literal("¡Briefing iniciado para ")
                .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2)))
                .append(Component.literal(elegido.getNombreVisible())
                        .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFFE066))))
                .append(Component.literal("! ")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2))))
                .append(Component.literal(validos.size() + (validos.size() == 1 ? " participante" : " participantes") + " • Top " + cupoGanadores + " • 40s para leer las reglas.")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xC8D0DC))));
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(briefHeader, false);
        server.getPlayerList().broadcastSystemMessage(briefBody, false);
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
    }

    private static void tickBriefing(MinecraftServer server) {
        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos bOrigen = obtenerBriefingOrigen(server);
        double bx = bOrigen.getX() + 0.5D;
        double by = bOrigen.getY();
        double bz = bOrigen.getZ() + 0.5D;

        for (ServerPlayer sp : getParticipantesVivos(server)) {
            if (sp.gameMode.getGameModeForPlayer() != GameType.ADVENTURE) {
                sp.setGameMode(GameType.ADVENTURE);
            }
            sp.getFoodData().setFoodLevel(20);
            sp.getFoodData().setSaturation(5.0F);
            sp.clearFire();
            if (sp.getHealth() < sp.getMaxHealth()) {
                sp.setHealth(sp.getMaxHealth());
            }
            double distSq = (sp.getX() - bx) * (sp.getX() - bx) + (sp.getZ() - bz) * (sp.getZ() - bz);
            if (distSq > (11.5D * 11.5D) || sp.getY() < by || sp.getY() > by + 12.0D) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(arenaLevel, bx, by + 1.0D, bz, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
            if (!PARKOUR_BRIEFING_COMPLETADO.contains(sp.getUUID())) {
                BlockPos under = BlockPos.containing(sp.getX(), sp.getY() - 0.2D, sp.getZ());
                if (arenaLevel.getBlockState(under).is(Blocks.EMERALD_BLOCK)) {
                    PARKOUR_BRIEFING_COMPLETADO.add(sp.getUUID());
                    arenaLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                            SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.85F, 1.3F);
                    arenaLevel.playSound(null, sp.getX(), sp.getY(), sp.getZ(),
                            SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.85F, 1.4F);
                    arenaLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, sp.getX(), sp.getY() + 1.0D, sp.getZ(),
                            14, 0.4D, 0.5D, 0.4D, 0.05D);
                    sp.sendOverlayMessage(Component.literal("§a✦ ¡Parkour del Lobby completado!"));
                }
            }
        }

        if (faseTicks % 6 == 0) {
            for (int p = 0; p < 2; p++) {
                double px = bx + (RANDOM.nextDouble() - 0.5D) * 16.0D;
                double py = by + 1.5D + RANDOM.nextDouble() * 7.5D;
                double pz = bz + (RANDOM.nextDouble() - 0.5D) * 16.0D;
                arenaLevel.sendParticles(p == 0 ? ParticleTypes.END_ROD : ParticleTypes.WAX_ON,
                        px, py, pz, 1, 0.1D, 0.1D, 0.1D, 0.005D);
            }
        }

        faseTicks--;
        if (faseTicks % 20 == 0) {
            enviarBriefingParticipantesYEspectadores(server);
        }
        if (faseTicks == 100 || faseTicks == 80 || faseTicks == 60 || faseTicks == 40 || faseTicks == 20) {
            reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_HAT.value(), 0.65F, 1.15F);
        }
        if (faseTicks <= 0) {
            iniciarPreparacionDesdeBriefing(server);
        }
    }

    private static void iniciarPreparacionDesdeBriefing(MinecraftServer server) {
        enviarBriefingInactivoATodos(server);
        List<ServerPlayer> vivos = getParticipantesVivos(server);
        if (vivos.isEmpty() || minijuegoActivo == null || tipoSeleccionado == null) {
            cerrarEventoYRestaurar(server);
            return;
        }

        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos origen = obtenerArenaOrigen(server);
        minijuegoActivo.prepararAntesDeSpawn(server, vivos);
        int totalVivos = vivos.size();
        for (int i = 0; i < totalVivos; i++) {
            ServerPlayer sp = vivos.get(i);
            sp.setDeltaMovement(Vec3.ZERO);
            sp.fallDistance = 0.0F;
            Vec3 spawnPos = minijuegoActivo.getSpawnInicial(sp, origen, i, totalVivos);
            float spawnYaw = minijuegoActivo.getSpawnYawInicial(i, totalVivos);
            sp.teleportTo(arenaLevel, spawnPos.x, spawnPos.y, spawnPos.z,
                    Set.of(), spawnYaw, 0.0F, true);
        }
        ControlledSpectatorServerManager.reasignarObservadoresMomentoLugo(server, null);

        estado = Estado.PREPARACION;
        faseTicks = TICKS_PREPARACION;

        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 2, obtenerTituloHud(), "Preparando partida...", 5, 5, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), 0xF5B82E
        ));
        enviarTituloGlobal(server, "§6§lMOMENTO LUGO", "§e" + tipoSeleccionado.getNombreVisible(), 4, 36, 6);
        reproducirSonidoGlobal(server, SoundEvents.PLAYER_LEVELUP, 1.0F, 1.0F);
    }

    private static void iniciarPreparacion(MinecraftServer server) {
        iniciarBriefing(server);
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
            if (minijuegoActivo.usaSonidoInicioDefault()) {
                reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.7F, 1.2F);
            }
        }
    }

    private static void tickEjecucion(MinecraftServer server) {
        if (minijuegoActivo == null) {
            detenerYRestaurarSeguro(server);
            return;
        }
        for (ServerPlayer sp : getParticipantesVivos(server)) {
            GameType modoEsperado = minijuegoActivo.usaModoSurvivalEnJuego() ? GameType.SURVIVAL : GameType.ADVENTURE;
            if (!minijuegoActivo.estaEnReaparicionTemporal(sp.getUUID())
                    && sp.gameMode.getGameModeForPlayer() != modoEsperado) {
                sp.setGameMode(modoEsperado);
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

    public static void manejarGolpeEntreParticipantes(MinecraftServer server, ServerPlayer atacante, ServerPlayer victima) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null
                || atacante == null || victima == null
                || atacante.getUUID().equals(victima.getUUID())
                || !esParticipanteVivo(atacante.getUUID())
                || !esParticipanteVivo(victima.getUUID())) {
            return;
        }
        minijuegoActivo.alGolpearParticipante(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), atacante, victima);
    }

    public static void manejarBloqueRoto(MinecraftServer server, ServerPlayer sp, BlockPos pos, BlockState state) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null || state == null) {
            return;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alRomperBloque(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), sp, pos, state);
    }

    public static InteractionResult manejarUseBlockEnJuego(ServerLevel serverLevel, ServerPlayer sp, InteractionHand hand, BlockHitResult hitResult) {
        if (serverLevel == null || sp == null || hand == null || hitResult == null) {
            return InteractionResult.PASS;
        }
        BlockPos hitPos = hitResult.getBlockPos();
        manejarInteractuarBloque(serverLevel.getServer(), sp, hitPos, serverLevel.getBlockState(hitPos));
        if (sp.getItemInHand(hand).getItem() instanceof BlockItem bi) {
            BlockPos placePos = hitPos.relative(hitResult.getDirection());
            if (puedeConstruirParticipante(sp, placePos)) {
                manejarColocarBloque(serverLevel.getServer(), sp, placePos, bi.getBlock().defaultBlockState());
                return InteractionResult.PASS;
            }
            sp.connection.send(new ClientboundBlockUpdatePacket(serverLevel, placePos));
            sp.inventoryMenu.sendAllDataToRemote();
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }

    public static void manejarColocarBloque(MinecraftServer server, ServerPlayer sp, BlockPos pos, BlockState state) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null || state == null) {
            return;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alColocarBloque(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), sp, pos, state);
    }

    public static void manejarUsarItem(MinecraftServer server, ServerPlayer sp, InteractionHand hand, ItemStack stack) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || hand == null || stack == null) {
            return;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alUsarItem(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), sp, hand, stack);
    }

    public static void manejarInteractuarBloque(MinecraftServer server, ServerPlayer sp, BlockPos pos, BlockState state) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null || state == null) {
            return;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alInteractuarBloque(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), sp, pos, state);
    }

    public static void manejarAtacarEnArena(MinecraftServer server, ServerPlayer sp, BlockPos pos) {
        if (server == null || estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null) {
            return;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alAtacarEnArena(server, obtenerArenaLevel(server), obtenerArenaOrigen(server), sp, pos);
    }

    public static boolean puedeConstruirParticipante(ServerPlayer sp, BlockPos pos) {
        if (estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null) {
            return false;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return false;
        }
        return minijuegoActivo.permiteConstruirEnArena(sp, pos);
    }

    public static boolean puedeRomperParticipante(ServerPlayer sp, BlockPos pos, BlockState state) {
        if (estado != Estado.EJECUCION || minijuegoActivo == null || sp == null || pos == null || state == null) {
            return false;
        }
        if (!esParticipanteVivo(sp.getUUID()) || !sp.level().dimension().equals(DIM_MOMENTO_LUGO)) {
            return false;
        }
        return minijuegoActivo.permiteRomperEnArena(sp, pos, state);
    }

    public static List<List<ServerPlayer>> dividirEnDosEquipos(List<ServerPlayer> participantes) {
        List<ServerPlayer> mezclados = new ArrayList<>();
        if (participantes != null) {
            for (ServerPlayer sp : participantes) {
                if (sp != null && !sp.hasDisconnected()) {
                    mezclados.add(sp);
                }
            }
        }
        Collections.shuffle(mezclados);
        int mitad = mezclados.size() / 2;
        return List.of(
                new ArrayList<>(mezclados.subList(0, mitad)),
                new ArrayList<>(mezclados.subList(mitad, mezclados.size()))
        );
    }

    public static void manejarImpactoBolaNieveBloque(MinecraftServer server, ServerLevel level, ServerPlayer lanzador, BlockPos pos, BlockState state) {
        if (server == null || level == null || estado != Estado.EJECUCION || minijuegoActivo == null || pos == null || state == null) {
            return;
        }
        if (!level.dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        minijuegoActivo.alImpactarBolaNieveBloque(server, level, obtenerArenaOrigen(server), lanzador, pos, state);
    }

    public static void manejarImpactoBolaNieveJugador(MinecraftServer server, ServerLevel level, ServerPlayer lanzador, ServerPlayer victima, Vec3 vel) {
        if (server == null || level == null || estado != Estado.EJECUCION || minijuegoActivo == null || victima == null) {
            return;
        }
        if (!level.dimension().equals(DIM_MOMENTO_LUGO) || !esParticipanteVivo(victima.getUUID())) {
            return;
        }
        minijuegoActivo.alImpactarBolaNieveJugador(server, level, obtenerArenaOrigen(server), lanzador, victima, vel);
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
        sp.stopRiding();
        sp.setNoGravity(false);
        sp.removeAllEffects();
        sp.clearFire();
        sp.setDeltaMovement(Vec3.ZERO);
        sp.resetFallDistance();
        sp.setHealth(sp.getMaxHealth());
        ServerPlayNetworking.send(sp, SplashToonSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, PaginasMortalesSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, LugoDiceSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, BarridoInfernalSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, ChoqueEsferasSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, SillasLocasSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, PescaTesorosSyncPayload.inactivo());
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
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("✦ MOMENTO LUGO — SIN GANADORES").withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFF5555))),
                false
        );
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("Nadie logró sobrevivir al minijuego. No se entregaron premios.").withStyle(s -> s.withColor(TextColor.fromRgb(0xF2F2F2))),
                false
        );
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);

        cierreConGanadores = false;
        cierrePorEquipo = false;
        CIERRE_GANADORES.clear();
        enviarTituloGlobal(server, "§c§lSIN GANADORES", "§7Nadie sobrevivió a la prueba", 4, 46, 10);
        if (tipoSeleccionado == TipoMomentoLugo.LUGO_DICE || tipoSeleccionado == TipoMomentoLugo.BARRIDO_INFERNAL || tipoSeleccionado == TipoMomentoLugo.CHOQUE_ESFERAS || tipoSeleccionado == TipoMomentoLugo.SILLAS_LOCAS || tipoSeleccionado == TipoMomentoLugo.PESCA_TESOROS) {
            reproducirSonidoGlobal(server, SoundEvents.VILLAGER_NO, 0.85F, 0.9F);
        } else {
            reproducirSonidoGlobal(server, SoundEvents.WITHER_DEATH, 0.55F, 0.85F);
        }

        estado = Estado.CIERRE;
        faseTicks = TICKS_CIERRE;
        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 4, obtenerTituloHud(), "Sin ganadores", 3, 3, 0, obtenerMaxCupoActual(), 0xFF4757
        ));
    }

    public static void finalizarConGanadores(MinecraftServer server, List<UUID> ganadoresOrdenados) {
        finalizarConGanadores(server, ganadoresOrdenados, true);
    }

    public static void finalizarConGanadores(MinecraftServer server, List<UUID> ganadoresOrdenados, boolean rellenarConEliminados) {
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
        if (rellenarConEliminados) {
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
        }

        int totalPodio = Math.min(cupoGanadores, podioFinal.size());
        if (totalPodio <= 0) {
            finalizarSinGanadores(server);
            return;
        }

        CIERRE_GANADORES.clear();
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("✦ MOMENTO LUGO — PODIO FINAL").withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(0xFFBE2E))),
                false
        );
        for (int i = 0; i < totalPodio; i++) {
            int puesto = i + 1;
            UUID ganadorId = podioFinal.get(i);
            CIERRE_GANADORES.add(ganadorId);
            ServerPlayer gp = server.getPlayerList().getPlayer(ganadorId);
            String nombre = gp != null ? gp.getScoreboardName() : ganadorId.toString();
            String prefijo = puesto == 1 ? "§6§l1.º" : (puesto == 2 ? "§f§l2.º" : "§c§l3.º");
            broadcast(server, "  " + prefijo + " §8— §e" + nombre);
        }
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);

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
        cierrePorEquipo = false;
        estado = Estado.CIERRE;
        faseTicks = TICKS_CIERRE;
        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 4, obtenerTituloHud(), "¡Podio definido!", 3, 3, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), 0xF5B82E
        ));
    }

    public static void finalizarConEquipoGanador(MinecraftServer server, String nombreEquipo, int colorEquipoRgb, List<UUID> ganadoresEquipo) {
        if (server == null || estado == Estado.INACTIVO || estado == Estado.CIERRE) {
            return;
        }
        limpiarActionBarParticipantesYEspectadores(server);

        List<UUID> equipoFinal = new ArrayList<>();
        Set<UUID> usados = new HashSet<>();
        if (ganadoresEquipo != null) {
            for (UUID id : ganadoresEquipo) {
                if (id != null && usados.add(id)) {
                    equipoFinal.add(id);
                }
            }
        }
        if (equipoFinal.isEmpty()) {
            finalizarSinGanadores(server);
            return;
        }

        CIERRE_GANADORES.clear();
        CIERRE_GANADORES.addAll(equipoFinal);
        String equipoTexto = (nombreEquipo == null || nombreEquipo.isBlank()) ? "EQUIPO GANADOR" : nombreEquipo;

        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("✦ MOMENTO LUGO — EQUIPO GANADOR: " + equipoTexto)
                        .withStyle(s -> s.withBold(true).withColor(TextColor.fromRgb(colorEquipoRgb))),
                false
        );
        for (UUID ganadorId : CIERRE_GANADORES) {
            ServerPlayer gp = server.getPlayerList().getPlayer(ganadorId);
            String nombre = gp != null ? gp.getScoreboardName() : ganadorId.toString();
            broadcast(server, "  §6★ §8— §e" + nombre);
        }
        server.getPlayerList().broadcastSystemMessage(Component.empty(), false);

        reproducirSonidoGlobal(server, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.9F, 1.0F);

        for (UUID uuid : PARTICIPANTES_TOTALES) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp == null) {
                continue;
            }
            if (CIERRE_GANADORES.contains(uuid)) {
                enviarTitulo(sp, "§6§l¡VICTORIA!", "§e" + equipoTexto + " — Premio de equipo", 4, 46, 10);
            } else {
                enviarTitulo(sp, "§c§lFIN DEL EVENTO", "§7Ganó " + equipoTexto, 4, 46, 10);
            }
        }
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            if (!PARTICIPANTES_TOTALES.contains(sp.getUUID())
                    && ControlledSpectatorServerManager.estaEspecteandoMomentoLugo(sp.getUUID())) {
                enviarTitulo(sp, "§6§l¡FIN DEL EVENTO!", "§eGanó " + equipoTexto, 4, 46, 10);
            }
        }

        cierreConGanadores = true;
        cierrePorEquipo = true;
        estado = Estado.CIERRE;
        faseTicks = TICKS_CIERRE;
        enviarHudParticipantesYEspectadores(server, new MomentoLugoHudPayload(
                true, 4, obtenerTituloHud(), "¡Ganó " + equipoTexto + "!", 3, 3, PARTICIPANTES_VIVOS.size(), obtenerMaxCupoActual(), colorEquipoRgb
        ));
    }

    public static void detenerYRestaurarSeguro(MinecraftServer server) {
        if (server == null || estado == Estado.INACTIVO) {
            return;
        }
        cierreConGanadores = false;
        cierrePorEquipo = false;
        CIERRE_GANADORES.clear();
        broadcast(server, "§e[Momento Lugo] Evento detenido. Restaurando participantes de forma segura...");
        cerrarEventoYRestaurar(server);
    }

    private static void cerrarEventoYRestaurar(MinecraftServer server) {
        boolean entregarPremios = cierreConGanadores && !CIERRE_GANADORES.isEmpty();
        boolean premiarComoEquipo = cierrePorEquipo;
        List<UUID> ganadoresParaPremiar = entregarPremios ? new ArrayList<>(CIERRE_GANADORES) : List.of();

        enviarHudInactivoATodos(server);
        enviarBriefingInactivoATodos(server);
        enviarAnuncioInactivoATodos(server);
        ConstruirMemoriaSyncPayload cmOff = ConstruirMemoriaSyncPayload.inactivo();
        SplashToonSyncPayload stOff = SplashToonSyncPayload.inactivo();
        PaginasMortalesSyncPayload pmOff = PaginasMortalesSyncPayload.inactivo();
        LugoDiceSyncPayload ldOff = LugoDiceSyncPayload.inactivo();
        BarridoInfernalSyncPayload biOff = BarridoInfernalSyncPayload.inactivo();
        ChoqueEsferasSyncPayload ceOff = ChoqueEsferasSyncPayload.inactivo();
        SillasLocasSyncPayload slOff = SillasLocasSyncPayload.inactivo();
        PescaTesorosSyncPayload ptOff = PescaTesorosSyncPayload.inactivo();
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(sp, cmOff);
            ServerPlayNetworking.send(sp, stOff);
            ServerPlayNetworking.send(sp, pmOff);
            ServerPlayNetworking.send(sp, ldOff);
            ServerPlayNetworking.send(sp, biOff);
            ServerPlayNetworking.send(sp, ceOff);
            ServerPlayNetworking.send(sp, slOff);
            ServerPlayNetworking.send(sp, ptOff);
        }
        ControlledSpectatorServerManager.finalizarTodosEspectadoresMomentoLugo(server);

        ServerLevel arenaLevel = obtenerArenaLevel(server);
        BlockPos origen = obtenerArenaOrigen(server);
        if (minijuegoActivo != null) {
            minijuegoActivo.finalizar(server, arenaLevel, origen);
        }

        for (UUID uuid : new ArrayList<>(PARTICIPANTES_TOTALES)) {
            ServerPlayer sp = server.getPlayerList().getPlayer(uuid);
            if (sp != null && !sp.hasDisconnected()) {
                ChoqueEsferasMinijuego.quitarModificadorVelocidad(sp);
                sp.stopRiding();
                MomentoLugoSavedData.consumirYRestaurarSnapshot(server, sp);
                sp.setNoGravity(false);
                sp.resetFallDistance();
                sp.setDeltaMovement(Vec3.ZERO);
                sp.needsSync = true;
                sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20, 0, false, false, false));
                limpiarTituloYActionBar(sp);
            }
        }

        if (minijuegoActivo != null) {
            minijuegoActivo.limpiarArena(arenaLevel, origen);
            limpiarVolumenGlobalDimension(arenaLevel, origen);
        }
        limpiarSalaBriefing(arenaLevel, obtenerBriefingOrigen(server));

        limpiarVariablesRonda();

        if (entregarPremios) {
            for (int i = 0; i < ganadoresParaPremiar.size(); i++) {
                MomentoLugoSavedData.encolarPremio(server, ganadoresParaPremiar.get(i), premiarComoEquipo ? 1 : i + 1);
            }
            MutableComponent btnReclamar = Component.literal("§6§l[★ RECLAMAR PREMIO]")
                    .withStyle(style -> style
                            .withClickEvent(new ClickEvent.RunCommand("/ruleta reclamar"))
                            .withHoverEvent(new HoverEvent.ShowText(Component.literal("§eHaz clic para abrir tu Caja de Shulker de premio"))));
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e¡Tus recompensas ya están listas en tu buzón! ")
                            .append(btnReclamar),
                    false
            );
        }
    }

    private static void limpiarVolumenGlobalDimension(ServerLevel arenaLevel, BlockPos origen) {
        if (arenaLevel == null || origen == null || !arenaLevel.dimension().equals(DIM_MOMENTO_LUGO)) {
            return;
        }
        int levelMinY = arenaLevel.getMinY();
        int minY = levelMinY;
        int maxY = arenaLevel.getMaxY() - 1;
        int baseCx = origen.getX() >> 4;
        int baseCz = origen.getZ() >> 4;
        BlockPos bOrigen = arenaLevel.getServer() != null ? obtenerBriefingOrigen(arenaLevel.getServer()) : null;
        BlockPos.MutableBlockPos mPos = new BlockPos.MutableBlockPos();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int pass = 0; pass < 2; pass++) {
            boolean soloFluidos = pass == 0;
            for (int cx = baseCx - 6; cx <= baseCx + 6; cx++) {
                for (int cz = baseCz - 6; cz <= baseCz + 10; cz++) {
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
                                int wx = baseX + lx;
                                for (int lz = 0; lz < 16; lz++) {
                                    int wz = baseZ + lz;
                                    if (bOrigen != null
                                            && wx >= bOrigen.getX() - 14 && wx <= bOrigen.getX() + 14
                                            && wy >= bOrigen.getY() - 3 && wy <= bOrigen.getY() + 15
                                            && wz >= bOrigen.getZ() - 14 && wz <= bOrigen.getZ() + 14) {
                                        continue;
                                    }
                                    BlockState state = sec.getBlockState(lx, ly, lz);
                                    boolean limpiar = soloFluidos ? !state.getFluidState().isEmpty() : !state.isAir();
                                    if (limpiar) {
                                        mPos.set(wx, wy, wz);
                                        arenaLevel.setBlock(mPos, air, Block.UPDATE_CLIENTS);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        AABB box = new AABB(
                origen.getX() - 96.0D, minY, origen.getZ() - 96.0D,
                origen.getX() + 112.0D, maxY + 1.0D, origen.getZ() + 180.0D
        );
        for (Entity e : arenaLevel.getEntitiesOfClass(Entity.class, box,
                ent -> ent instanceof AbstractArrow
                        || ent instanceof FallingBlockEntity
                        || ent instanceof ItemEntity
                        || ent instanceof Display
                        || ent instanceof FireworkRocketEntity
                        || (ent instanceof ArmorStand as && as.entityTags().contains(SillasLocasMinijuego.SEAT_TAG)))) {
            e.discard();
        }
    }

    public static void onPlayerJoin(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return;
        }
        if (!PARTICIPANTES_TOTALES.contains(sp.getUUID()) && MomentoLugoSavedData.tieneSnapshot(sp.getUUID())) {
            ChoqueEsferasMinijuego.quitarModificadorVelocidad(sp);
            MomentoLugoSavedData.consumirYRestaurarSnapshot(server, sp);
            sp.setNoGravity(false);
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
        ServerPlayNetworking.send(sp, MomentoLugoBriefingPayload.inactivo());
        ServerPlayNetworking.send(sp, MomentoLugoAnuncioPayload.inactivo());
        ServerPlayNetworking.send(sp, ConstruirMemoriaSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, SplashToonSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, PaginasMortalesSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, LugoDiceSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, BarridoInfernalSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, ChoqueEsferasSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, SillasLocasSyncPayload.inactivo());
        ServerPlayNetworking.send(sp, PescaTesorosSyncPayload.inactivo());
    }

    public static void manejarLanzamientoPescaTesoros(MinecraftServer server, ServerPlayer player, float power01, float aimYawDeg) {
        if (server == null || player == null || estado != Estado.EJECUCION) {
            return;
        }
        if (minijuegoActivo instanceof PescaTesorosMinijuego pesca) {
            ServerLevel level = obtenerArenaLevel(server);
            pesca.procesarLanzamiento(server, level, player, power01, aimYawDeg);
        }
    }

    public static void manejarSentarseSillasLocas(MinecraftServer server, ServerPlayer player) {
        if (server == null || player == null || estado != Estado.EJECUCION) {
            return;
        }
        if (minijuegoActivo instanceof SillasLocasMinijuego sillasLocas) {
            ServerLevel level = obtenerArenaLevel(server);
            sillasLocas.procesarSentarse(server, level, player);
        }
    }

    public static void manejarTurboChoqueEsferas(MinecraftServer server, ServerPlayer player, float dirX, float dirZ) {
        if (server == null || player == null || estado != Estado.EJECUCION) {
            return;
        }
        if (minijuegoActivo instanceof ChoqueEsferasMinijuego choque) {
            ServerLevel level = obtenerArenaLevel(server);
            choque.procesarTurbo(server, level, player, dirX, dirZ);
        }
    }

    public static void manejarAccionLugoDice(MinecraftServer server, ServerPlayer player, int bandera) {
        if (server == null || player == null || estado != Estado.EJECUCION) {
            return;
        }
        if (minijuegoActivo instanceof LugoDiceMinijuego lugoDice) {
            ServerLevel level = obtenerArenaLevel(server);
            lugoDice.procesarAccion(server, level, player, bandera);
        }
    }

    public static void onPlayerDisconnect(ServerPlayer sp, MinecraftServer server) {
        if (sp == null || server == null) {
            return;
        }
        UUID uuid = sp.getUUID();
        sp.stopRiding();
        if (estaEnMomentoLugo(uuid)) {
            sp.removeEffect(MobEffects.SPEED);
            sp.removeEffect(MobEffects.SLOWNESS);
        }
        ChoqueEsferasMinijuego.quitarModificadorVelocidad(sp);
        INSCRITOS.remove(uuid);
        ESPECTADORES_PREINSCRITOS.remove(uuid);
        if (estado == Estado.BRIEFING) {
            PARTICIPANTES_VIVOS.remove(uuid);
            PARTICIPANTES_TOTALES.remove(uuid);
        } else if (estado == Estado.EJECUCION) {
            if (PARTICIPANTES_VIVOS.contains(uuid)) {
                eliminarParticipante(server, sp, "desconexión");
            }
            PARTICIPANTES_TOTALES.remove(uuid);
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
        cierrePorEquipo = false;
        CIERRE_GANADORES.clear();
        INSCRITOS.clear();
        ESPECTADORES_PREINSCRITOS.clear();
        PARTICIPANTES_TOTALES.clear();
        PARTICIPANTES_VIVOS.clear();
        ORDEN_ELIMINACION.clear();
        PARKOUR_BRIEFING_COMPLETADO.clear();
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
        float effectiveVol = (tipoSeleccionado == TipoMomentoLugo.CHOQUE_ESFERAS) ? Math.max(vol, 4.5F) : vol;
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), sound, SoundSource.MASTER, effectiveVol, pitch);
        }
    }
}
