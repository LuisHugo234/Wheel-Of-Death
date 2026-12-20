package com.luishugomod01.lugo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public interface MinijuegoLugo {

    TipoMomentoLugo getTipo();

    void construirArena(ServerLevel level, BlockPos origen);

    void limpiarArena(ServerLevel level, BlockPos origen);

    void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores);

    void tick(MinecraftServer server, ServerLevel level, BlockPos origen);

    void alEliminarJugador(ServerPlayer player);

    void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen);

    default Vec3 getSpawnInicial(BlockPos origen, int indiceJugador, int totalJugadores) {
        return new Vec3(origen.getX() + 0.5D, origen.getY() + 1.0D, origen.getZ() + 0.5D);
    }

    default boolean usaSonidoInicioDefault() {
        return true;
    }

    default boolean usaModoSurvivalEnJuego() {
        return false;
    }

    default float getSpawnYawInicial() {
        return 0.0F;
    }

    default float getSpawnYawInicial(int indiceJugador, int totalJugadores) {
        return getSpawnYawInicial();
    }

    default void prepararAntesDeSpawn(MinecraftServer server, List<ServerPlayer> participantes) {
    }

    default Vec3 getSpawnInicial(ServerPlayer player, BlockPos origen, int indiceJugador, int totalJugadores) {
        return getSpawnInicial(origen, indiceJugador, totalJugadores);
    }

    default float getSpawnYawInicial(ServerPlayer player) {
        return getSpawnYawInicial();
    }

    default void tickPreparacion(MinecraftServer server, ServerLevel level, BlockPos origen) {
    }

    default void configurarParticipantes(int totalParticipantes) {
    }

    default void alGolpearParticipante(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer atacante, ServerPlayer victima) {
    }

    default boolean estaEnReaparicionTemporal(UUID uuid) {
        return false;
    }

    default void alRomperBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
    }

    default void alImpactarBolaNieveBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, BlockPos pos, BlockState state) {
    }

    default void alImpactarBolaNieveJugador(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer lanzador, ServerPlayer victima, Vec3 velocidadProyectil) {
    }

    default boolean permiteConstruirEnArena(ServerPlayer player, BlockPos pos) {
        return false;
    }

    default boolean permiteRomperEnArena(ServerPlayer player, BlockPos pos, BlockState state) {
        return false;
    }

    default void alColocarBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
    }

    default void alUsarItem(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, InteractionHand hand, ItemStack stack) {
    }

    default void alInteractuarBloque(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos, BlockState state) {
    }

    default void alAtacarEnArena(MinecraftServer server, ServerLevel level, BlockPos origen, ServerPlayer player, BlockPos pos) {
    }
}
