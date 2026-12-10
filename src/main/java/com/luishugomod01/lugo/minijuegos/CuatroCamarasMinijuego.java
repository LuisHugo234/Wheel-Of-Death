package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class CuatroCamarasMinijuego implements MinijuegoLugo {

    private enum Fase {
        VISIBLE,
        SECRETA,
        SELLADO,
        SORTEO,
        AVISO_ROTURA,
        CAIDA,
        RECONSTRUCCION
    }

    private static final int RONDAS_BASE = 4;
    private static final int TICKS_VISIBLE = 100;
    private static final int TICKS_SECRETA = 120;
    private static final int TICKS_SELLADO = 36;
    private static final int TICKS_SORTEO = 50;
    private static final int TICKS_AVISO_ROTURA = 14;
    private static final int TICKS_CAIDA = 56;
    private static final int TICKS_RECONSTRUCCION = 40;

    private static final int COLOR_VISIBLE = 0x4CE07A;
    private static final int COLOR_OCULTOS = 0xB266FF;
    private static final int COLOR_SELLADO = 0xF5B82E;
    private static final int COLOR_ALERTA = 0xFF4757;

    private static final String[] NOMBRES_CAMARA = new String[] {
            "§c§lCámara Roja",
            "§9§lCámara Azul",
            "§a§lCámara Verde",
            "§e§lCámara Amarilla"
    };

    private static final String[] NOMBRES_CORTOS = new String[] {
            "§c§lROJA",
            "§9§lAZUL",
            "§a§lVERDE",
            "§e§lAMARILLA"
    };

    private static final Block[] PISOS_CAMARA = new Block[] {
            Blocks.CONCRETE.red(),
            Blocks.CONCRETE.blue(),
            Blocks.CONCRETE.green(),
            Blocks.CONCRETE.yellow()
    };

    private static final Block[] TERRACOTA_CAMARA = new Block[] {
            Blocks.DYED_TERRACOTTA.red(),
            Blocks.DYED_TERRACOTTA.blue(),
            Blocks.DYED_TERRACOTTA.green(),
            Blocks.DYED_TERRACOTTA.yellow()
    };

    private static final Block[] CRISTAL_CAMARA = new Block[] {
            Blocks.STAINED_GLASS.red(),
            Blocks.STAINED_GLASS.blue(),
            Blocks.STAINED_GLASS.green(),
            Blocks.STAINED_GLASS.yellow()
    };

    private final RandomSource random = RandomSource.create();
    private Fase fase = Fase.VISIBLE;
    private int faseTicks = 0;
    private int ronda = 1;
    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int ruletaCursor = 0;
    private final List<Integer> camarasCondenadas = new ArrayList<>();
    private final List<UUID> sobrevivientesInicioRonda = new ArrayList<>();

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.CUATRO_CAMARAS;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                boolean borde = Math.abs(dx) == 4 || Math.abs(dz) == 4;
                boolean esquina = Math.abs(dx) == 4 && Math.abs(dz) == 4;
                boolean linterna = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                boolean centro = dx == 0 && dz == 0;
                boolean cruzCentro = (Math.abs(dx) == 1 && dz == 0) || (dx == 0 && Math.abs(dz) == 1);

                Block piso;
                if (centro) {
                    piso = Blocks.GOLD_BLOCK;
                } else if (cruzCentro) {
                    piso = Blocks.CRYING_OBSIDIAN;
                } else if (linterna) {
                    piso = Blocks.SEA_LANTERN;
                } else if (borde) {
                    piso = Blocks.POLISHED_DEEPSLATE;
                } else {
                    piso = Blocks.DEEPSLATE_TILES;
                }

                level.setBlock(new BlockPos(ox + dx, oy, oz + dz), piso.defaultBlockState(), 3);
                level.setBlock(new BlockPos(ox + dx, oy + 5, oz + dz),
                        (borde ? Blocks.POLISHED_DEEPSLATE : Blocks.TINTED_GLASS).defaultBlockState(), 3);

                if (borde) {
                    boolean esPuerta = Math.abs(dx) <= 1 || Math.abs(dz) <= 1;
                    for (int dy = 1; dy <= 4; dy++) {
                        if (esquina) {
                            level.setBlock(new BlockPos(ox + dx, oy + dy, oz + dz), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 3);
                        } else if (!esPuerta || dy == 4) {
                            level.setBlock(new BlockPos(ox + dx, oy + dy, oz + dz),
                                    (dy == 4 ? Blocks.POLISHED_DEEPSLATE : Blocks.TINTED_GLASS).defaultBlockState(), 3);
                        }
                    }
                }
            }
        }

        for (int c = 0; c < 4; c++) {
            construirCamara(level, origen, c);
        }
        setPuertas(level, origen, true, false);
    }

    private void construirCamara(ServerLevel level, BlockPos origen, int idx) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        Block piso = PISOS_CAMARA[idx];
        Block terracota = TERRACOTA_CAMARA[idx];
        Block cristal = CRISTAL_CAMARA[idx];

        int minX = (idx == 2) ? 5 : (idx == 3 ? -13 : -4);
        int maxX = (idx == 2) ? 13 : (idx == 3 ? -5 : 4);
        int minZ = (idx == 0) ? -13 : (idx == 1 ? 5 : -4);
        int maxZ = (idx == 0) ? -5 : (idx == 1 ? 13 : 4);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean bordeX = (x == minX || x == maxX);
                boolean bordeZ = (z == minZ || z == maxZ);
                boolean esPared = bordeX || bordeZ;
                boolean esColumna = bordeX && bordeZ;

                if (!esPared) {
                    boolean esEsquinaTecho = (x == minX + 1 || x == maxX - 1) && (z == minZ + 1 || z == maxZ - 1);
                    boolean esBordeInterior = (x == minX + 1 || x == maxX - 1 || z == minZ + 1 || z == maxZ - 1);
                    if (esBordeInterior) {
                        level.setBlock(new BlockPos(ox + x, oy, oz + z), piso.defaultBlockState(), 3);
                    } else {
                        boolean ajedrez = ((x + z) & 1) == 0;
                        level.setBlock(new BlockPos(ox + x, oy, oz + z), (ajedrez ? piso : terracota).defaultBlockState(), 3);
                    }
                    level.setBlock(new BlockPos(ox + x, oy + 5, oz + z),
                            (esEsquinaTecho ? Blocks.SEA_LANTERN : cristal).defaultBlockState(), 3);
                } else {
                    boolean esEntradaPlaza = esBloqueEntrada(idx, x, z);
                    level.setBlock(new BlockPos(ox + x, oy, oz + z), (esColumna ? Blocks.POLISHED_DEEPSLATE : piso).defaultBlockState(), 3);
                    level.setBlock(new BlockPos(ox + x, oy + 5, oz + z), (esColumna ? Blocks.POLISHED_DEEPSLATE : cristal).defaultBlockState(), 3);
                    for (int dy = 1; dy <= 4; dy++) {
                        if (esEntradaPlaza && dy <= 3) {
                            continue;
                        }
                        Block pared = esColumna ? Blocks.POLISHED_DEEPSLATE : ((dy == 1 || dy == 4) ? piso : cristal);
                        level.setBlock(new BlockPos(ox + x, oy + dy, oz + z), pared.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    private boolean esBloqueEntrada(int idx, int x, int z) {
        return switch (idx) {
            case 0 -> z == -5 && Math.abs(x) <= 1;
            case 1 -> z == 5 && Math.abs(x) <= 1;
            case 2 -> x == 5 && Math.abs(z) <= 1;
            default -> x == -5 && Math.abs(z) <= 1;
        };
    }

    private void setPuertas(ServerLevel level, BlockPos origen, boolean abrir, boolean reproducirSonido) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int i = -1; i <= 1; i++) {
            for (int dy = 1; dy <= 3; dy++) {
                boolean marco = (dy == 3 || Math.abs(i) == 1);
                Block plazaBlock = abrir ? Blocks.AIR : (marco ? Blocks.IRON_BARS : Blocks.AIR);

                level.setBlock(new BlockPos(ox + i, oy + dy, oz - 5), (abrir ? Blocks.AIR : CRISTAL_CAMARA[0]).defaultBlockState(), 3);
                level.setBlock(new BlockPos(ox + i, oy + dy, oz - 4), plazaBlock.defaultBlockState(), 3);

                level.setBlock(new BlockPos(ox + i, oy + dy, oz + 5), (abrir ? Blocks.AIR : CRISTAL_CAMARA[1]).defaultBlockState(), 3);
                level.setBlock(new BlockPos(ox + i, oy + dy, oz + 4), plazaBlock.defaultBlockState(), 3);

                level.setBlock(new BlockPos(ox + 5, oy + dy, oz + i), (abrir ? Blocks.AIR : CRISTAL_CAMARA[2]).defaultBlockState(), 3);
                level.setBlock(new BlockPos(ox + 4, oy + dy, oz + i), plazaBlock.defaultBlockState(), 3);

                level.setBlock(new BlockPos(ox - 5, oy + dy, oz + i), (abrir ? Blocks.AIR : CRISTAL_CAMARA[3]).defaultBlockState(), 3);
                level.setBlock(new BlockPos(ox - 4, oy + dy, oz + i), plazaBlock.defaultBlockState(), 3);
            }
        }
        if (reproducirSonido) {
            for (ServerPlayer sp : level.getServer().getPlayerList().getPlayers()) {
                if (sp.level() == level) {
                    if (abrir) {
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.PISTON_CONTRACT, SoundSource.MASTER, 0.75F, 1.05F);
                    } else {
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.MASTER, 0.9F, 0.85F);
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.MASTER, 0.75F, 0.9F);
                    }
                }
            }
        }
    }

    private void destruirPisoCamara(ServerLevel level, BlockPos origen, int idx) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int minX = (idx == 2) ? 6 : (idx == 3 ? -12 : -3);
        int maxX = (idx == 2) ? 12 : (idx == 3 ? -6 : 3);
        int minZ = (idx == 0) ? -12 : (idx == 1 ? 6 : -3);
        int maxZ = (idx == 0) ? -6 : (idx == 1 ? 12 : 3);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                level.setBlock(new BlockPos(ox + x, oy, oz + z), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    private void restaurarPisoCamara(ServerLevel level, BlockPos origen, int idx) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        Block piso = PISOS_CAMARA[idx];
        Block terracota = TERRACOTA_CAMARA[idx];
        int minX = (idx == 2) ? 6 : (idx == 3 ? -12 : -3);
        int maxX = (idx == 2) ? 12 : (idx == 3 ? -6 : 3);
        int minZ = (idx == 0) ? -12 : (idx == 1 ? 6 : -3);
        int maxZ = (idx == 0) ? -6 : (idx == 1 ? 12 : 3);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                boolean esBordeInterior = (x == minX || x == maxX || z == minZ || z == maxZ);
                if (esBordeInterior) {
                    level.setBlock(new BlockPos(ox + x, oy, oz + z), piso.defaultBlockState(), 3);
                } else {
                    boolean ajedrez = ((x + z) & 1) == 0;
                    level.setBlock(new BlockPos(ox + x, oy, oz + z), (ajedrez ? piso : terracota).defaultBlockState(), 3);
                }
            }
        }
    }

    private void emitirParticulasAdvertencia(ServerLevel level, BlockPos origen, int idx) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int minX = (idx == 2) ? 6 : (idx == 3 ? -12 : -3);
        int maxX = (idx == 2) ? 12 : (idx == 3 ? -6 : 3);
        int minZ = (idx == 0) ? -12 : (idx == 1 ? 6 : -3);
        int maxZ = (idx == 0) ? -6 : (idx == 1 ? 12 : 3);
        double cx = ox + (minX + maxX) / 2.0D + 0.5D;
        double cz = oz + (minZ + maxZ) / 2.0D + 0.5D;
        level.sendParticles(ParticleTypes.FLAME, cx, oy + 1.1D, cz, 12, 2.2D, 0.2D, 2.2D, 0.02D);
        level.sendParticles(ParticleTypes.SMOKE, cx, oy + 1.2D, cz, 10, 2.2D, 0.2D, 2.2D, 0.02D);
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                for (int dy = -2; dy <= 6; dy++) {
                    BlockPos pos = new BlockPos(ox + x, oy + dy, oz + z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.inicialJugadores = Math.max(1, participantes.size());
        this.ronda = 1;
        this.camarasCondenadas.clear();
        iniciarFaseVisible(server, participantes);
    }

    private void iniciarFaseVisible(MinecraftServer server, List<ServerPlayer> vivos) {
        this.fase = Fase.VISIBLE;
        this.faseTicks = TICKS_VISIBLE;
        this.sobrevivientesInicioRonda.clear();
        for (ServerPlayer sp : vivos) {
            this.sobrevivientesInicioRonda.add(sp.getUUID());
            sp.removeEffect(MobEffects.INVISIBILITY);
            sp.sendOverlayMessage(Component.empty());
        }
        actualizarHud(server, "RONDA " + textoRonda() + " • VISIBLE", TICKS_VISIBLE, COLOR_VISIBLE);
    }

    private String textoRonda() {
        return this.ronda <= RONDAS_BASE ? (this.ronda + "/" + RONDAS_BASE) : String.valueOf(this.ronda);
    }

    private void actualizarHud(MinecraftServer server, String subtitulo, int segTotalesTicks, int acentoRgb) {
        int seg = Math.max(0, (this.faseTicks + 19) / 20);
        int tot = Math.max(1, (segTotalesTicks + 19) / 20);
        MomentoLugoServerManager.enviarHudPersonalizado(server, subtitulo, seg, tot, acentoRgb);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        if (this.fase == Fase.CAIDA) {
            for (ServerPlayer sp : new ArrayList<>(vivos)) {
                if (sp.getY() < origen.getY() - 6.0D) {
                    MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío");
                }
            }
            vivos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (vivos.isEmpty()) {
                manejarCeroVivos(server, level, origen);
                return;
            }
        }

        this.faseTicks--;
        if (this.fase == Fase.VISIBLE) {
            int seg = Math.max(1, (this.faseTicks + 19) / 20);
            enviarActionBar(vivos, "§eRonda " + textoRonda() + " §8| §aVisible: §f" + seg + "s");
            if (this.faseTicks % 20 == 0) {
                actualizarHud(server, "RONDA " + textoRonda() + " • VISIBLE", TICKS_VISIBLE, COLOR_VISIBLE);
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.SECRETA;
                this.faseTicks = TICKS_SECRETA;
                actualizarHud(server, "RONDA " + textoRonda() + " • ¡OCULTOS!", TICKS_SECRETA, COLOR_OCULTOS);
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§5§l¡TODOS INVISIBLES!", 2, 20, 6);
                for (ServerPlayer sp : vivos) {
                    sp.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, TICKS_SECRETA + 10, 0, false, false, false));
                    sp.level().playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BELL_BLOCK, SoundSource.MASTER, 0.9F, 1.25F);
                }
            }
        } else if (this.fase == Fase.SECRETA) {
            int seg = Math.max(1, (this.faseTicks + 19) / 20);
            enviarActionBar(vivos, "§eRonda " + textoRonda() + " §8| §5Ocultos: §f" + seg + "s");
            if (this.faseTicks % 20 == 0) {
                actualizarHud(server, "RONDA " + textoRonda() + " • ¡OCULTOS!", TICKS_SECRETA, COLOR_OCULTOS);
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.SELLADO;
                this.faseTicks = TICKS_SELLADO;
                limpiarActionBar(vivos);
                actualizarHud(server, "RONDA " + textoRonda() + " • PUERTAS SELLADAS", TICKS_SELLADO, COLOR_SELLADO);
                setPuertas(level, origen, false, true);
                MomentoLugoServerManager.enviarTituloGlobal(server, "", "§e§l¡PUERTAS SELLADAS!", 2, 22, 6);
                for (ServerPlayer sp : new ArrayList<>(vivos)) {
                    sp.removeEffect(MobEffects.INVISIBILITY);
                    if (detectarCamara(sp, origen) < 0) {
                        MomentoLugoServerManager.eliminarParticipante(server, sp, "no entró a ninguna cámara a tiempo");
                    }
                }
            }
        } else if (this.fase == Fase.SELLADO) {
            if (this.faseTicks <= 0) {
                this.fase = Fase.SORTEO;
                this.faseTicks = TICKS_SORTEO;
                this.ruletaCursor = this.random.nextInt(4);
                actualizarHud(server, "RONDA " + textoRonda() + " • RULETA GIRANDO...", TICKS_SORTEO, COLOR_ALERTA);
            }
        } else if (this.fase == Fase.SORTEO) {
            if (this.faseTicks % 20 == 0) {
                actualizarHud(server, "RONDA " + textoRonda() + " • RULETA GIRANDO...", TICKS_SORTEO, COLOR_ALERTA);
            }
            int transcurrido = TICKS_SORTEO - this.faseTicks;
            int intervalo = transcurrido < 22 ? 3 : (transcurrido < 38 ? 5 : 8);
            if (transcurrido % intervalo == 0) {
                this.ruletaCursor = (this.ruletaCursor + 1) % 4;
                MomentoLugoServerManager.enviarTituloGlobal(server, "", NOMBRES_CAMARA[this.ruletaCursor], 0, 12, 4);
                for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                    if (sp.level() == level) {
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.7F, 1.1F + this.ruletaCursor * 0.08F);
                    }
                }
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.AVISO_ROTURA;
                this.faseTicks = TICKS_AVISO_ROTURA;
                this.camarasCondenadas.clear();
                int cantidad = (this.ronda > RONDAS_BASE && vivos.size() > this.cupoGanadores + 1) ? 2 : 1;
                List<Integer> pool = new ArrayList<>(List.of(0, 1, 2, 3));
                for (int i = 0; i < cantidad && !pool.isEmpty(); i++) {
                    int picked = pool.remove(this.random.nextInt(pool.size()));
                    this.camarasCondenadas.add(picked);
                }
                StringBuilder sub = new StringBuilder("§c§l¡CÁMARA ");
                for (int i = 0; i < this.camarasCondenadas.size(); i++) {
                    if (i > 0) sub.append(" §7y ");
                    sub.append(NOMBRES_CORTOS[this.camarasCondenadas.get(i)]);
                }
                sub.append(" §c§lCONDENADA!");
                actualizarHud(server, "RONDA " + textoRonda() + " • ¡CÁMARA CONDENADA!", TICKS_AVISO_ROTURA + TICKS_CAIDA, COLOR_ALERTA);
                MomentoLugoServerManager.enviarTituloGlobal(server, "", sub.toString(), 1, 26, 6);
                for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                    if (sp.level() == level) {
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.BELL_RESONATE, SoundSource.MASTER, 0.85F, 0.75F);
                    }
                }
            }
        } else if (this.fase == Fase.AVISO_ROTURA) {
            if (this.faseTicks % 3 == 0) {
                for (int idx : this.camarasCondenadas) {
                    emitirParticulasAdvertencia(level, origen, idx);
                }
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.CAIDA;
                this.faseTicks = TICKS_CAIDA;
                StringBuilder msg = new StringBuilder("§c§l¡PISO DESTRUIDO EN ");
                for (int i = 0; i < this.camarasCondenadas.size(); i++) {
                    int idx = this.camarasCondenadas.get(i);
                    destruirPisoCamara(level, origen, idx);
                    if (i > 0) msg.append(" §7y ");
                    msg.append(NOMBRES_CAMARA[idx]);
                }
                msg.append("§c§l!");
                for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
                    sp.sendSystemMessage(Component.literal(msg.toString()));
                    if (sp.level() == level) {
                        level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.7F, 0.9F);
                    }
                }
            }
        } else if (this.fase == Fase.CAIDA) {
            if (this.faseTicks % 20 == 0) {
                actualizarHud(server, "RONDA " + textoRonda() + " • ¡CÁMARA CONDENADA!", TICKS_AVISO_ROTURA + TICKS_CAIDA, COLOR_ALERTA);
            }
            if (this.faseTicks <= 0) {
                this.fase = Fase.RECONSTRUCCION;
                this.faseTicks = TICKS_RECONSTRUCCION;
                actualizarHud(server, "RONDA " + textoRonda() + " • RECONSTRUYENDO", TICKS_RECONSTRUCCION, COLOR_SELLADO);
                for (int idx : this.camarasCondenadas) {
                    restaurarPisoCamara(level, origen, idx);
                }
                setPuertas(level, origen, true, true);
                for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                    sp.setDeltaMovement(Vec3.ZERO);
                    sp.fallDistance = 0.0F;
                    sp.teleportTo(level, origen.getX() + 0.5D, origen.getY() + 1.0D, origen.getZ() + 0.5D,
                            Set.of(), sp.getYRot(), sp.getXRot(), true);
                }
            }
        } else if (this.fase == Fase.RECONSTRUCCION) {
            if (this.faseTicks <= 0) {
                List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
                if (restantes.isEmpty()) {
                    manejarCeroVivos(server, level, origen);
                    return;
                }
                boolean finPorCupo = this.inicialJugadores >= 3 && restantes.size() <= this.cupoGanadores;
                boolean finPorRondas = this.inicialJugadores <= 2 && this.ronda >= RONDAS_BASE;
                if (finPorCupo || finPorRondas) {
                    List<UUID> ganadores = new ArrayList<>();
                    for (ServerPlayer sp : restantes) {
                        ganadores.add(sp.getUUID());
                    }
                    MomentoLugoServerManager.finalizarConGanadores(server, ganadores);
                    return;
                }
                this.ronda++;
                iniciarFaseVisible(server, restantes);
            }
        }
    }

    private void manejarCeroVivos(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.inicialJugadores <= 2) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (!this.sobrevivientesInicioRonda.isEmpty()) {
            for (int idx : this.camarasCondenadas) {
                restaurarPisoCamara(level, origen, idx);
            }
            setPuertas(level, origen, true, true);
            server.getPlayerList().broadcastSystemMessage(
                    Component.literal("§e§l¡EMPATE TOTAL! §7Todos estaban en la cámara condenada — Repitiendo ronda..."),
                    false
            );
            MomentoLugoServerManager.revivirEmpateRonda(server, this.sobrevivientesInicioRonda, level, origen);
            List<ServerPlayer> revividos = MomentoLugoServerManager.getParticipantesVivos(server);
            if (!revividos.isEmpty()) {
                MomentoLugoServerManager.enviarTituloGlobal(server, "§e§l¡EMPATE TOTAL!", "§7Repitiendo ronda " + this.ronda, 2, 28, 6);
                iniciarFaseVisible(server, revividos);
                return;
            }
        }
        MomentoLugoServerManager.finalizarSinGanadores(server);
    }

    private int detectarCamara(ServerPlayer sp, BlockPos origen) {
        double dx = sp.getX() - (origen.getX() + 0.5D);
        double dz = sp.getZ() - (origen.getZ() + 0.5D);
        if (dz <= -5.0D && dz >= -13.0D && Math.abs(dx) <= 4.0D) {
            return 0;
        }
        if (dz >= 5.0D && dz <= 13.0D && Math.abs(dx) <= 4.0D) {
            return 1;
        }
        if (dx >= 5.0D && dx <= 13.0D && Math.abs(dz) <= 4.0D) {
            return 2;
        }
        if (dx <= -5.0D && dx >= -13.0D && Math.abs(dz) <= 4.0D) {
            return 3;
        }
        return -1;
    }

    private void enviarActionBar(List<ServerPlayer> jugadores, String msg) {
        Component comp = Component.literal(msg);
        for (ServerPlayer sp : jugadores) {
            sp.sendOverlayMessage(comp);
        }
    }

    private void limpiarActionBar(List<ServerPlayer> jugadores) {
        for (ServerPlayer sp : jugadores) {
            sp.sendOverlayMessage(Component.empty());
        }
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player != null) {
            player.removeEffect(MobEffects.INVISIBILITY);
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        for (ServerPlayer sp : server.getPlayerList().getPlayers()) {
            sp.removeEffect(MobEffects.INVISIBILITY);
        }
    }
}
