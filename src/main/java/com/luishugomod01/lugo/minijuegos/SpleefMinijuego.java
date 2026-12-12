package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.advancements.predicates.BlockPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SpleefMinijuego implements MinijuegoLugo {

    private static final int[] ALTURAS_PISO = new int[] { 0, 7, 14 };
    private static final int TICKS_INICIO_COLAPSO_P3 = 600;
    private static final int TICKS_FIN_COLAPSO_P3 = 1000;
    private static final int TICKS_INICIO_COLAPSO_P2 = 1200;
    private static final int TICKS_FIN_COLAPSO_P2 = 1600;
    private static final int TICKS_INICIO_ENCOGER_P1 = 1800;
    private static final int TICKS_VICTORIA_SOLO = 3000;

    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final List<UUID> sobrevivientesTickAnterior = new ArrayList<>();
    private final Map<UUID, Integer> bloquesRotosJugador = new HashMap<>();
    private final Map<UUID, Vec3> ultimaPosQuieto = new HashMap<>();
    private final Map<UUID, Integer> ticksQuietoBloque = new HashMap<>();
    private int radioInicial = 10;
    private int radioPiso3 = 10;
    private int radioPiso2 = 10;
    private int radioPiso1 = 10;
    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int ticksTranscurridos = 0;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.SPLEEF;
    }

    @Override
    public void configurarParticipantes(int totalParticipantes) {
        if (totalParticipantes <= 4) {
            this.radioInicial = 10;
        } else if (totalParticipantes <= 10) {
            this.radioInicial = 13;
        } else {
            this.radioInicial = 15;
        }
        this.radioPiso3 = this.radioInicial;
        this.radioPiso2 = this.radioInicial;
        this.radioPiso1 = this.radioInicial;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double y = origen.getY() + 15.0D;
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, origen.getZ() + 0.5D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = Math.min(4.5D, Math.max(2.0D, this.radioInicial - 3.0D));
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, y, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    @Override
    public void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
        double safeR = Math.max(2.0D, this.radioInicial - 1.5D);
        double minY = origen.getY() + 14.5D;
        double cx = origen.getX() + 0.5D;
        double cz = origen.getZ() + 0.5D;
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            double dx = sp.getX() - cx;
            double dz = sp.getZ() - cz;
            if (sp.getY() < minY || (dx * dx + dz * dz) > (safeR * safeR)) {
                sp.setDeltaMovement(Vec3.ZERO);
                sp.fallDistance = 0.0F;
                sp.teleportTo(level, cx, origen.getY() + 15.0D, cz, Set.of(), sp.getYRot(), sp.getXRot(), true);
            }
        }
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    private boolean esDentroDisco(int dx, int dz, int r) {
        return dx * dx + dz * dz <= r * r;
    }

    private boolean esParedExterior(int dx, int dz) {
        if (esDentroDisco(dx, dz, this.radioInicial)) {
            return false;
        }
        for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
                if (esDentroDisco(dx + ox, dz + oz, this.radioInicial)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int scan = this.radioInicial + 2;

        for (int dx = -scan; dx <= scan; dx++) {
            for (int dz = -scan; dz <= scan; dz++) {
                if (esDentroDisco(dx, dz, this.radioInicial)) {
                    for (int lvl = 0; lvl < 3; lvl++) {
                        colocarBloque(level, new BlockPos(ox + dx, oy + ALTURAS_PISO[lvl], oz + dz), Blocks.SNOW_BLOCK.defaultBlockState());
                    }
                    colocarBloque(level, new BlockPos(ox + dx, oy + 21, oz + dz), Blocks.BARRIER.defaultBlockState());
                } else if (esParedExterior(dx, dz)) {
                    boolean esColumna = Math.abs(dx) <= 1 || Math.abs(dz) <= 1 || Math.abs(Math.abs(dx) - Math.abs(dz)) <= 1;
                    for (int dy = -2; dy <= 20; dy++) {
                        boolean esLuz = esColumna && (dy == 4 || dy == 11 || dy == 18);
                        Block b;
                        if (esLuz) {
                            b = Blocks.SEA_LANTERN;
                        } else if (esColumna || dy == 20) {
                            b = Blocks.POLISHED_DEEPSLATE;
                        } else {
                            b = Blocks.STAINED_GLASS.gray();
                        }
                        colocarBloque(level, new BlockPos(ox + dx, oy + dy, oz + dz), b.defaultBlockState());
                    }
                    colocarBloque(level, new BlockPos(ox + dx, oy + 21, oz + dz), Blocks.BARRIER.defaultBlockState());
                }
            }
        }
    }

    @Override
    public void limpiarArena(ServerLevel level, BlockPos origen) {
        for (BlockPos pos : this.bloquesConstruidos) {
            if (!level.getBlockState(pos).isAir()) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
        this.bloquesConstruidos.clear();
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int clear = this.radioInicial + 4;
        for (int x = -clear; x <= clear; x++) {
            for (int z = -clear; z <= clear; z++) {
                for (int dy = -3; dy <= 23; dy++) {
                    BlockPos pos = new BlockPos(ox + x, oy + dy, oz + z);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
    }

    @Override
    public void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores) {
        this.cupoGanadores = Math.max(1, cupoGanadores);
        this.inicialJugadores = Math.max(1, participantes.size());
        this.radioPiso3 = this.radioInicial;
        this.radioPiso2 = this.radioInicial;
        this.radioPiso1 = this.radioInicial;
        this.ticksTranscurridos = 0;
        this.bloquesRotosJugador.clear();
        this.ultimaPosQuieto.clear();
        this.ticksQuietoBloque.clear();

        ItemStack palaBase = crearPalaSpleef(server);
        for (ServerPlayer sp : participantes) {
            sp.getInventory().setItem(0, palaBase.copy());
            sp.inventoryMenu.broadcastChanges();
        }
        MomentoLugoServerManager.enviarTituloGlobal(server, "", "§b§l¡A ROMPER NIEVE!", 2, 22, 6);
    }

    @Override
    public void alRomperBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.SNOW_BLOCK)) {
            return;
        }
        UUID uuid = player.getUUID();
        int totalRotos = this.bloquesRotosJugador.getOrDefault(uuid, 0) + 1;
        this.bloquesRotosJugador.put(uuid, totalRotos);
        if (totalRotos % 2 != 0) {
            return;
        }
        Inventory inv = player.getInventory();
        int bolasActuales = player.getOffhandItem().is(Items.SNOWBALL) ? player.getOffhandItem().getCount() : 0;
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(Items.SNOWBALL)) {
                bolasActuales += st.getCount();
            }
        }
        if (bolasActuales >= 8) {
            return;
        }
        ItemStack bola = new ItemStack(Items.SNOWBALL, 1);
        bola.set(DataComponents.CUSTOM_NAME, Component.literal("§f§lBola Rompe-Nieve"));
        for (int i = 0; i < 36; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(Items.SNOWBALL) && st.getCount() < st.getMaxStackSize()) {
                st.grow(1);
                player.inventoryMenu.broadcastChanges();
                return;
            }
        }
        for (int i = 1; i < 36; i++) {
            if (inv.getItem(i).isEmpty()) {
                inv.setItem(i, bola);
                player.inventoryMenu.broadcastChanges();
                return;
            }
        }
    }

    @Override
    public void alImpactarBolaNieveBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.SNOW_BLOCK)) {
            return;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        level.playSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 0.85F, 1.0F);
        level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D,
                8, 0.25D, 0.25D, 0.25D, 0.04D);
    }

    @Override
    public void alImpactarBolaNieveJugador(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, ServerPlayer victima, Vec3 velocidadProyectil) {
        if (lanzador != null && lanzador.getUUID().equals(victima.getUUID())) {
            return;
        }
        double hx = 0.0D;
        double hz = 0.0D;
        double hLen = Math.sqrt(velocidadProyectil.x * velocidadProyectil.x + velocidadProyectil.z * velocidadProyectil.z);
        if (hLen > 0.001D) {
            hx = velocidadProyectil.x / hLen;
            hz = velocidadProyectil.z / hLen;
        }
        victima.setDeltaMovement(victima.getDeltaMovement().add(hx * 0.35D, 0.15D, hz * 0.35D));
        victima.needsSync = true;
        level.playSound(null, victima.getX(), victima.getY() + 1.0D, victima.getZ(),
                SoundEvents.SNOW_BREAK, SoundSource.PLAYERS, 0.85F, 1.15F);
        level.sendParticles(ParticleTypes.SNOWFLAKE, victima.getX(), victima.getY() + 1.0D, victima.getZ(),
                10, 0.3D, 0.3D, 0.3D, 0.05D);
    }

    private ItemStack crearPalaSpleef(MinecraftServer server) {
        HolderLookup.RegistryLookup<Enchantment> enchReg = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        HolderLookup.RegistryLookup<Block> blockReg = server.registryAccess().lookupOrThrow(Registries.BLOCK);

        ItemStack shovel = new ItemStack(Items.DIAMOND_SHOVEL, 1);
        shovel.set(DataComponents.CUSTOM_NAME, Component.literal("§b§lPala de Spleef"));
        shovel.enchant(enchReg.getOrThrow(Enchantments.EFFICIENCY), 5);
        shovel.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
        BlockPredicate snowPred = BlockPredicate.Builder.block().of(blockReg, Blocks.SNOW_BLOCK, Blocks.SNOW).build();
        shovel.set(DataComponents.CAN_BREAK, new AdventureModePredicate(List.of(snowPred)));
        return shovel;
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        this.sobrevivientesTickAnterior.clear();
        for (ServerPlayer sp : vivos) {
            UUID uuid = sp.getUUID();
            this.sobrevivientesTickAnterior.add(uuid);
            asegurarPalaUnica(server, sp);

            int floorY = Mth.floor(sp.getY() - 0.1D);
            double px = sp.getX();
            double pz = sp.getZ();
            Set<BlockPos> bloquesPies = new HashSet<>();
            double[] oxOffsets = new double[] { 0.0D, -0.30D, -0.30D, 0.30D, 0.30D };
            double[] ozOffsets = new double[] { 0.0D, -0.30D, 0.30D, -0.30D, 0.30D };
            for (int k = 0; k < 5; k++) {
                BlockPos sample = BlockPos.containing(px + oxOffsets[k], floorY, pz + ozOffsets[k]);
                if (level.getBlockState(sample).is(Blocks.SNOW_BLOCK)) {
                    bloquesPies.add(sample.immutable());
                }
            }

            if (bloquesPies.isEmpty()) {
                this.ultimaPosQuieto.remove(uuid);
                this.ticksQuietoBloque.remove(uuid);
            } else {
                Vec3 posActual = sp.position();
                Vec3 prev = this.ultimaPosQuieto.get(uuid);
                if (prev != null && prev.distanceToSqr(posActual) < (0.15D * 0.15D)) {
                    int quieto = this.ticksQuietoBloque.getOrDefault(uuid, 0) + 1;
                    this.ticksQuietoBloque.put(uuid, quieto);
                    if (quieto == 50) {
                        level.playSound(null, px, sp.getY(), pz,
                                SoundEvents.SNOW_STEP, SoundSource.BLOCKS, 0.85F, 0.7F);
                        level.sendParticles(ParticleTypes.SNOWFLAKE, px, floorY + 1.05D, pz,
                                6, 0.25D, 0.05D, 0.25D, 0.02D);
                    } else if (quieto >= 70) {
                        for (BlockPos bPos : bloquesPies) {
                            level.setBlock(bPos, Blocks.AIR.defaultBlockState(), 2);
                            level.playSound(null, bPos.getX() + 0.5D, bPos.getY() + 0.5D, bPos.getZ() + 0.5D,
                                    SoundEvents.SNOW_BREAK, SoundSource.BLOCKS, 0.9F, 0.95F);
                            level.sendParticles(ParticleTypes.SNOWFLAKE, bPos.getX() + 0.5D, bPos.getY() + 0.5D, bPos.getZ() + 0.5D,
                                    10, 0.25D, 0.25D, 0.25D, 0.04D);
                        }
                        this.ticksQuietoBloque.put(uuid, 0);
                        this.ultimaPosQuieto.put(uuid, posActual);
                    }
                } else {
                    this.ultimaPosQuieto.put(uuid, posActual);
                    this.ticksQuietoBloque.put(uuid, 1);
                }
            }
        }

        AABB box = new AABB(
                origen.getX() - 20.0D, origen.getY() - 10.0D, origen.getZ() - 20.0D,
                origen.getX() + 20.0D, origen.getY() + 24.0D, origen.getZ() + 20.0D
        );
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            item.discard();
        }

        this.ticksTranscurridos++;
        if (this.ticksTranscurridos == TICKS_INICIO_COLAPSO_P3) {
            MomentoLugoServerManager.enviarTituloGlobal(server, "", "§e§l¡PISO 3 COLAPSANDO — BAJEN!", 2, 32, 8);
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.55F, 1.1F);
        } else if (this.ticksTranscurridos == TICKS_INICIO_COLAPSO_P2) {
            MomentoLugoServerManager.enviarTituloGlobal(server, "", "§6§l¡PISO 2 COLAPSANDO — DUELO FINAL!", 2, 32, 8);
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.65F, 1.15F);
        } else if (this.ticksTranscurridos == TICKS_INICIO_ENCOGER_P1) {
            MomentoLugoServerManager.enviarTituloGlobal(server, "", "§c§l¡PISO FINAL ENCOGIENDO!", 2, 32, 8);
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.ENDER_DRAGON_GROWL, 0.7F, 1.2F);
        }

        if (this.ticksTranscurridos >= TICKS_INICIO_COLAPSO_P3 && this.ticksTranscurridos <= TICKS_FIN_COLAPSO_P3
                && (this.ticksTranscurridos - TICKS_INICIO_COLAPSO_P3) % 40 == 0) {
            int step = (this.ticksTranscurridos - TICKS_INICIO_COLAPSO_P3) / 40;
            int nuevoR = this.ticksTranscurridos >= TICKS_FIN_COLAPSO_P3
                    ? -1
                    : Math.max(0, (int) Math.ceil(this.radioInicial * (1.0D - step / 10.0D)));
            if (nuevoR < this.radioPiso3) {
                this.radioPiso3 = nuevoR;
                encogerPisoUnico(level, origen, ALTURAS_PISO[2], this.radioPiso3);
            }
        }

        if (this.ticksTranscurridos >= TICKS_INICIO_COLAPSO_P2 && this.ticksTranscurridos <= TICKS_FIN_COLAPSO_P2
                && (this.ticksTranscurridos - TICKS_INICIO_COLAPSO_P2) % 40 == 0) {
            int step = (this.ticksTranscurridos - TICKS_INICIO_COLAPSO_P2) / 40;
            int nuevoR = this.ticksTranscurridos >= TICKS_FIN_COLAPSO_P2
                    ? -1
                    : Math.max(0, (int) Math.ceil(this.radioInicial * (1.0D - step / 10.0D)));
            if (nuevoR < this.radioPiso2) {
                this.radioPiso2 = nuevoR;
                encogerPisoUnico(level, origen, ALTURAS_PISO[1], this.radioPiso2);
            }
        }

        if (this.ticksTranscurridos > TICKS_INICIO_ENCOGER_P1
                && this.radioPiso1 > -1
                && (this.ticksTranscurridos - TICKS_INICIO_ENCOGER_P1) % 40 == 0) {
            this.radioPiso1--;
            encogerPisoUnico(level, origen, ALTURAS_PISO[0], this.radioPiso1);
        }

        int oy = origen.getY();
        for (ServerPlayer sp : new ArrayList<>(vivos)) {
            if (sp.getY() < oy - 6.0D) {
                MomentoLugoServerManager.eliminarParticipante(server, sp, "cayó al vacío en Spleef");
            }
        }

        List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
        if (restantes.isEmpty()) {
            manejarCeroVivos(server, level, origen);
            return;
        }

        if (this.inicialJugadores == 1) {
            if (this.ticksTranscurridos >= TICKS_VICTORIA_SOLO) {
                MomentoLugoServerManager.finalizarConGanadores(server, List.of(restantes.getFirst().getUUID()), true);
                return;
            }
        } else if (restantes.size() == 1) {
            MomentoLugoServerManager.finalizarConGanadores(server, List.of(restantes.getFirst().getUUID()), true);
            return;
        }

        String timerTxt;
        if (this.ticksTranscurridos < TICKS_INICIO_COLAPSO_P3) {
            timerTxt = "§eColapso P3: §f" + formatearTiempo(TICKS_INICIO_COLAPSO_P3 - this.ticksTranscurridos);
        } else if (this.ticksTranscurridos < TICKS_FIN_COLAPSO_P3) {
            timerTxt = "§eColapso P3: §c" + formatearTiempo(TICKS_FIN_COLAPSO_P3 - this.ticksTranscurridos);
        } else if (this.ticksTranscurridos < TICKS_INICIO_COLAPSO_P2) {
            timerTxt = "§6Colapso P2: §f" + formatearTiempo(TICKS_INICIO_COLAPSO_P2 - this.ticksTranscurridos);
        } else if (this.ticksTranscurridos < TICKS_FIN_COLAPSO_P2) {
            timerTxt = "§6Colapso P2: §c" + formatearTiempo(TICKS_FIN_COLAPSO_P2 - this.ticksTranscurridos);
        } else if (this.ticksTranscurridos < TICKS_INICIO_ENCOGER_P1) {
            timerTxt = "§cEncogimiento: §f" + formatearTiempo(TICKS_INICIO_ENCOGER_P1 - this.ticksTranscurridos);
        } else {
            timerTxt = "§c§lENCOGIENDO";
        }
        for (ServerPlayer sp : restantes) {
            int nivel = sp.getY() >= oy + 12.0D ? 3 : (sp.getY() >= oy + 5.0D ? 2 : 1);
            sp.sendOverlayMessage(Component.literal("§bSpleef §8| §aVivos: §f" + restantes.size()
                    + " §8| §7Nivel " + nivel + "/3 §8| " + timerTxt));
        }
    }

    private void asegurarPalaUnica(MinecraftServer server, ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        boolean encontrada = false;
        boolean changed = false;
        for (int s = 0; s < 36; s++) {
            if (inv.getItem(s).is(Items.DIAMOND_SHOVEL)) {
                if (!encontrada) {
                    encontrada = true;
                } else {
                    inv.setItem(s, ItemStack.EMPTY);
                    changed = true;
                }
            }
        }
        if (sp.getOffhandItem().is(Items.DIAMOND_SHOVEL)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu.getCarried().is(Items.DIAMOND_SHOVEL)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.containerMenu.setCarried(ItemStack.EMPTY);
                changed = true;
            }
        }
        if (!encontrada) {
            inv.setItem(0, crearPalaSpleef(server));
            changed = true;
        }
        if (changed) {
            sp.inventoryMenu.broadcastChanges();
            sp.inventoryMenu.sendAllDataToRemote();
            if (sp.containerMenu != sp.inventoryMenu) {
                sp.containerMenu.sendAllDataToRemote();
            }
        }
    }

    private String formatearTiempo(int ticks) {
        int seg = Math.max(0, (ticks + 19) / 20);
        return String.format("%02d:%02d", seg / 60, seg % 60);
    }

    private void encogerPisoUnico(ServerLevel level, BlockPos origen, int alturaRelativa, int nuevoRadio) {
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();
        int rSq = nuevoRadio < 0 ? -1 : nuevoRadio * nuevoRadio;
        for (int dx = -this.radioInicial; dx <= this.radioInicial; dx++) {
            for (int dz = -this.radioInicial; dz <= this.radioInicial; dz++) {
                if (esDentroDisco(dx, dz, this.radioInicial) && (rSq < 0 || (dx * dx + dz * dz) > rSq)) {
                    BlockPos pos = new BlockPos(ox + dx, oy + alturaRelativa, oz + dz);
                    if (!level.getBlockState(pos).isAir()) {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                        if ((dx + dz) % 3 == 0) {
                            level.sendParticles(ParticleTypes.SNOWFLAKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 1, 0.2D, 0.1D, 0.2D, 0.01D);
                        }
                    }
                }
            }
        }
        MomentoLugoServerManager.reproducirSonidoGlobal(level.getServer(), SoundEvents.SNOW_BREAK, 0.65F, 0.9F);
    }

    private void manejarCeroVivos(MinecraftServer server, ServerLevel level, BlockPos origen) {
        if (this.inicialJugadores <= 1) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }
        if (!this.sobrevivientesTickAnterior.isEmpty()) {
            int ox = origen.getX();
            int oy = origen.getY();
            int oz = origen.getZ();
            int radioEmpate = Math.min(this.radioInicial, 6);
            this.radioPiso1 = radioEmpate;
            for (int dx = -radioEmpate; dx <= radioEmpate; dx++) {
                for (int dz = -radioEmpate; dz <= radioEmpate; dz++) {
                    if (esDentroDisco(dx, dz, radioEmpate)) {
                        colocarBloque(level, new BlockPos(ox + dx, oy + ALTURAS_PISO[0], oz + dz), Blocks.SNOW_BLOCK.defaultBlockState());
                    }
                }
            }
            MomentoLugoServerManager.broadcast(server, "§e§l¡EMPATE TOTAL! §7Repitiendo desempate en Piso 1...");
            MomentoLugoServerManager.revivirEmpateRonda(server, this.sobrevivientesTickAnterior, level,
                    new BlockPos(ox, oy + ALTURAS_PISO[0], oz));
            ItemStack palaBase = crearPalaSpleef(server);
            for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
                sp.getInventory().setItem(0, palaBase.copy());
                sp.inventoryMenu.broadcastChanges();
            }
            return;
        }
        MomentoLugoServerManager.finalizarSinGanadores(server);
    }

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player != null) {
            UUID uuid = player.getUUID();
            this.bloquesRotosJugador.remove(uuid);
            this.ultimaPosQuieto.remove(uuid);
            this.ticksQuietoBloque.remove(uuid);
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastChanges();
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            sp.getInventory().clearContent();
            sp.inventoryMenu.broadcastChanges();
        }
    }
}
