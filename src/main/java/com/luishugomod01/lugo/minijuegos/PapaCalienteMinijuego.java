package com.luishugomod01.lugo.minijuegos;

import com.luishugomod01.lugo.MinijuegoLugo;
import com.luishugomod01.lugo.MomentoLugoServerManager;
import com.luishugomod01.lugo.TipoMomentoLugo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class PapaCalienteMinijuego implements MinijuegoLugo {

    private static final int TICKS_MECHA = 400;
    private static final int TICKS_PAUSA_CICLO = 40;
    private static final int COOLDOWN_TRANSFERENCIA = 12;

    private final RandomSource random = RandomSource.create();
    private final Set<BlockPos> bloquesConstruidos = new HashSet<>();
    private final Set<UUID> portadoresTnt = new HashSet<>();
    private final Map<UUID, Integer> cooldownTransferencia = new HashMap<>();

    private int cupoGanadores = 1;
    private int inicialJugadores = 1;
    private int duracionMechaActual = TICKS_MECHA;
    private int cicloTicks = 0;
    private int pausaTicks = 0;
    private boolean enPausa = false;

    @Override
    public TipoMomentoLugo getTipo() {
        return TipoMomentoLugo.PAPA_CALIENTE;
    }

    @Override
    public Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        double y = origen.getY() + 1.0D;
        if (totalJugadores <= 1) {
            return new Vec3(origen.getX() + 0.5D, y, origen.getZ() + 0.5D);
        }
        double ang = (2.0D * Math.PI * indiceJugador) / totalJugadores;
        double r = 4.5D;
        return new Vec3(origen.getX() + 0.5D + Math.cos(ang) * r, y, origen.getZ() + 0.5D + Math.sin(ang) * r);
    }

    private void colocarBloque(ServerLevel level, BlockPos pos, BlockState state) {
        this.bloquesConstruidos.add(pos.immutable());
        level.setBlock(pos, state, 2);
    }

    @Override
    public void construirArena(ServerLevel level, BlockPos origen) {
        limpiarArena(level, origen);
        int ox = origen.getX();
        int oy = origen.getY();
        int oz = origen.getZ();

        for (int x = -17; x <= 17; x++) {
            for (int z = -17; z <= 17; z++) {
                boolean esMuro = Math.abs(x) == 17 || Math.abs(z) == 17;
                if (esMuro) {
                    boolean esColumna = (Math.abs(x) == 17 && Math.abs(z) == 17) || (x % 8 == 0) || (z % 8 == 0);
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + z), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
                    for (int dy = 1; dy <= 7; dy++) {
                        Block b;
                        if (dy == 7 && esColumna) {
                            b = Blocks.SEA_LANTERN;
                        } else if (dy == 7 || esColumna) {
                            b = Blocks.POLISHED_DEEPSLATE;
                        } else {
                            b = Blocks.STAINED_GLASS.gray();
                        }
                        colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + z), b.defaultBlockState());
                    }
                    for (int dy = 8; dy <= 11; dy++) {
                        colocarBloque(level, new BlockPos(ox + x, oy + dy, oz + z), Blocks.BARRIER.defaultBlockState());
                    }
                } else {
                    Block piso;
                    int ax = Math.abs(x);
                    int az = Math.abs(z);
                    if (ax <= 2 && az <= 2) {
                        piso = (ax == 2 && az == 2) ? Blocks.SEA_LANTERN : Blocks.DYED_TERRACOTTA.orange();
                    } else if (ax <= 1 || az <= 1 || (ax == 9 && az <= 12) || (az == 9 && ax <= 12)) {
                        piso = Blocks.SMOOTH_STONE;
                    } else if (((x + z) & 1) == 0) {
                        piso = Blocks.DEEPSLATE_TILES;
                    } else {
                        piso = Blocks.POLISHED_DEEPSLATE;
                    }
                    colocarBloque(level, new BlockPos(ox + x, oy, oz + z), piso.defaultBlockState());
                    colocarBloque(level, new BlockPos(ox + x, oy + 11, oz + z), Blocks.BARRIER.defaultBlockState());
                }
            }
        }

        int[][] signos = new int[][] { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };
        for (int[] s : signos) {
            int sx = s[0];
            int sz = s[1];
            construirEstructuraJuke(level, ox, oy, oz, sx, sz);
            for (int dy = 1; dy <= 4; dy++) {
                Block b = dy == 4 ? Blocks.SEA_LANTERN : Blocks.POLISHED_DEEPSLATE;
                colocarBloque(level, new BlockPos(ox + sx * 13, oy + dy, oz + sz * 13), b.defaultBlockState());
            }
        }
    }

    private void construirEstructuraJuke(ServerLevel level, int ox, int oy, int oz, int sx, int sz) {
        int bx = sx * 7;
        int bz = sz * 7;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                colocarBloque(level, new BlockPos(ox + bx + i, oy + 3, oz + bz + j), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
        colocarBloque(level, new BlockPos(ox + bx + sx * 2, oy + 2, oz + bz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        colocarBloque(level, new BlockPos(ox + bx + sx * 3, oy + 1, oz + bz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        colocarBloque(level, new BlockPos(ox + bx, oy + 2, oz + bz + sz * 2), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        colocarBloque(level, new BlockPos(ox + bx, oy + 1, oz + bz + sz * 3), Blocks.DEEPSLATE_BRICKS.defaultBlockState());

        for (int dy = 1; dy <= 2; dy++) {
            colocarBloque(level, new BlockPos(ox + bx - sx, oy + dy, oz + bz - sz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + bx + sx, oy + dy, oz + bz - sz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
            colocarBloque(level, new BlockPos(ox + bx - sx, oy + dy, oz + bz + sz), Blocks.DEEPSLATE_BRICKS.defaultBlockState());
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
        for (int x = -19; x <= 19; x++) {
            for (int z = -19; z <= 19; z++) {
                for (int dy = -2; dy <= 12; dy++) {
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
        this.portadoresTnt.clear();
        this.cooldownTransferencia.clear();
        iniciarNuevoCiclo(server, participantes);
    }

    private void iniciarNuevoCiclo(MinecraftServer server, List<ServerPlayer> vivos) {
        this.portadoresTnt.clear();
        this.cooldownTransferencia.clear();
        this.enPausa = false;
        this.duracionMechaActual = vivos.size() <= 3 ? 300 : TICKS_MECHA;
        this.cicloTicks = this.duracionMechaActual;

        List<ServerPlayer> barajados = new ArrayList<>(vivos);
        Collections.shuffle(barajados);
        int cantidadTnt = vivos.size() <= 2 ? 1 : Math.max(1, (int) Math.ceil(vivos.size() * 0.25D));

        for (int i = 0; i < barajados.size(); i++) {
            ServerPlayer sp = barajados.get(i);
            if (i < cantidadTnt) {
                asignarPortador(sp);
                MomentoLugoServerManager.enviarTitulo(sp, "§c§l¡TIENES LA TNT!", "§e§l¡PÁSALO GOLPEANDO!", 1, 24, 5);
            } else {
                asignarSano(sp);
                MomentoLugoServerManager.enviarTitulo(sp, "", "§a§l¡HUYE DE LA TNT!", 1, 24, 5);
            }
        }
        MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.TNT_PRIMED, 0.9F, 1.0F);
    }

    private void asignarPortador(ServerPlayer sp) {
        this.portadoresTnt.add(sp.getUUID());
        sp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TNT, 1));
        ItemStack mano = new ItemStack(Items.TNT, 1);
        mano.set(DataComponents.CUSTOM_NAME, Component.literal("§e§l¡PÁSALO GOLPEANDO!"));
        sp.getInventory().setItem(0, mano);
        sp.inventoryMenu.broadcastChanges();
        sp.setGlowingTag(true);
        sp.removeEffect(MobEffects.SPEED);
        sp.addEffect(new MobEffectInstance(MobEffects.SPEED, this.duracionMechaActual + 40, 1, false, false, false));
    }

    private void asignarSano(ServerPlayer sp) {
        this.portadoresTnt.remove(sp.getUUID());
        limpiarEquipoJugador(sp);
        sp.addEffect(new MobEffectInstance(MobEffects.SPEED, this.duracionMechaActual + 40, 0, false, false, false));
    }

    private void limpiarEquipoJugador(ServerPlayer sp) {
        sp.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        sp.getInventory().clearContent();
        sp.inventoryMenu.broadcastChanges();
        sp.setGlowingTag(false);
        sp.removeEffect(MobEffects.SPEED);
    }

    @Override
    public void alGolpearParticipante(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer atacante, ServerPlayer victima) {
        if (this.enPausa) {
            return;
        }
        UUID attId = atacante.getUUID();
        UUID vicId = victima.getUUID();
        if (!this.portadoresTnt.contains(attId) || this.portadoresTnt.contains(vicId)) {
            return;
        }
        if (this.cooldownTransferencia.getOrDefault(attId, 0) > 0 || this.cooldownTransferencia.getOrDefault(vicId, 0) > 0) {
            return;
        }

        this.cooldownTransferencia.put(attId, COOLDOWN_TRANSFERENCIA);
        this.cooldownTransferencia.put(vicId, COOLDOWN_TRANSFERENCIA);

        asignarSano(atacante);
        asignarPortador(victima);

        double dx = victima.getX() - atacante.getX();
        double dz = victima.getZ() - atacante.getZ();
        double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
        victima.setDeltaMovement(victima.getDeltaMovement().add((dx / len) * 0.65D, 0.28D, (dz / len) * 0.65D));
        victima.needsSync = true;

        level.playSound(null, victima.getX(), victima.getY() + 1.0D, victima.getZ(), SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.9F, 1.2F);
        level.sendParticles(ParticleTypes.FLAME, victima.getX(), victima.getY() + 1.2D, victima.getZ(), 14, 0.35D, 0.4D, 0.35D, 0.04D);

        MomentoLugoServerManager.enviarTitulo(atacante, "", "§a§l¡SE LA PASASTE!", 0, 18, 4);
        MomentoLugoServerManager.enviarTitulo(victima, "§c§l¡TIENES LA TNT!", "§e§l¡PÁSALO GOLPEANDO!", 0, 22, 4);
    }

    @Override
    public void tick(MinecraftServer server, ServerLevel level, BlockPos origen) {
        List<ServerPlayer> vivos = MomentoLugoServerManager.getParticipantesVivos(server);
        if (vivos.isEmpty()) {
            MomentoLugoServerManager.finalizarSinGanadores(server);
            return;
        }

        this.cooldownTransferencia.entrySet().removeIf(e -> {
            int rem = e.getValue() - 1;
            if (rem <= 0) {
                return true;
            }
            e.setValue(rem);
            return false;
        });

        if (this.enPausa) {
            this.pausaTicks--;
            MomentoLugoServerManager.enviarActionBarGlobal(server, "§ePapa Caliente §8| §7Siguiente ronda en breve...");
            if (this.pausaTicks <= 0) {
                iniciarNuevoCiclo(server, vivos);
            }
            return;
        }

        this.cicloTicks--;
        int seg = Math.max(0, (this.cicloTicks + 19) / 20);

        for (ServerPlayer sp : vivos) {
            if (this.portadoresTnt.contains(sp.getUUID())) {
                asegurarTntPortador(sp);
                if (this.cicloTicks % 4 == 0) {
                    level.sendParticles(ParticleTypes.SMOKE, sp.getX(), sp.getY() + 2.35D, sp.getZ(), 2, 0.15D, 0.1D, 0.15D, 0.02D);
                    level.sendParticles(ParticleTypes.FLAME, sp.getX(), sp.getY() + 2.35D, sp.getZ(), 1, 0.12D, 0.08D, 0.12D, 0.01D);
                }
                sp.sendOverlayMessage(Component.literal("§c§l¡TIENES LA TNT! §8| §eExplota en: §c" + seg + "s §8| §7Vivos: §f" + vivos.size()));
            } else {
                sp.sendOverlayMessage(Component.literal("§ePapa Caliente §8| §a¡HUYE! §8| §eExplosión: §f" + seg + "s §8| §7Vivos: §f" + vivos.size()));
            }
        }

        if (this.cicloTicks <= 100 && this.cicloTicks > 0 && this.cicloTicks % 10 == 0) {
            float pitch = this.cicloTicks <= 40 ? 1.5F : 1.15F;
            MomentoLugoServerManager.reproducirSonidoGlobal(server, SoundEvents.NOTE_BLOCK_HAT.value(), 0.75F, pitch);
        }

        if (this.cicloTicks <= 0) {
            for (ServerPlayer sp : new ArrayList<>(vivos)) {
                if (this.portadoresTnt.contains(sp.getUUID())) {
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, sp.getX(), sp.getY() + 1.0D, sp.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
                    level.playSound(null, sp.getX(), sp.getY() + 1.0D, sp.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.9F, 1.0F);
                    limpiarEquipoJugador(sp);
                    this.portadoresTnt.remove(sp.getUUID());
                    MomentoLugoServerManager.eliminarParticipante(server, sp, "explotó en Papa Caliente");
                }
            }

            List<ServerPlayer> restantes = MomentoLugoServerManager.getParticipantesVivos(server);
            if (restantes.isEmpty()) {
                MomentoLugoServerManager.finalizarSinGanadores(server);
                return;
            }
            if (this.inicialJugadores >= 2 && restantes.size() == 1) {
                limpiarEquipoJugador(restantes.getFirst());
                MomentoLugoServerManager.finalizarConGanadores(server, List.of(restantes.getFirst().getUUID()), true);
                return;
            }
            for (ServerPlayer sp : restantes) {
                limpiarEquipoJugador(sp);
            }
            this.enPausa = true;
            this.pausaTicks = TICKS_PAUSA_CICLO;
        }
    }

    private void asegurarTntPortador(ServerPlayer sp) {
        boolean changed = false;
        if (!sp.getItemBySlot(EquipmentSlot.HEAD).is(Items.TNT)) {
            sp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.TNT, 1));
            changed = true;
        }
        Inventory inv = sp.getInventory();
        boolean encontrada = false;
        for (int s = 0; s < 36; s++) {
            if (inv.getItem(s).is(Items.TNT)) {
                if (!encontrada) {
                    encontrada = true;
                } else {
                    inv.setItem(s, ItemStack.EMPTY);
                    changed = true;
                }
            }
        }
        if (sp.getOffhandItem().is(Items.TNT)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (sp.containerMenu.getCarried().is(Items.TNT)) {
            if (!encontrada) {
                encontrada = true;
            } else {
                sp.containerMenu.setCarried(ItemStack.EMPTY);
                changed = true;
            }
        }
        if (!encontrada) {
            ItemStack mano = new ItemStack(Items.TNT, 1);
            mano.set(DataComponents.CUSTOM_NAME, Component.literal("§e§l¡PÁSALO GOLPEANDO!"));
            inv.setItem(0, mano);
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

    @Override
    public void alEliminarJugador(ServerPlayer player) {
        if (player != null) {
            this.portadoresTnt.remove(player.getUUID());
            limpiarEquipoJugador(player);
        }
    }

    @Override
    public void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen) {
        this.portadoresTnt.clear();
        for (ServerPlayer sp : MomentoLugoServerManager.getParticipantesVivos(server)) {
            limpiarEquipoJugador(sp);
        }
    }
}
