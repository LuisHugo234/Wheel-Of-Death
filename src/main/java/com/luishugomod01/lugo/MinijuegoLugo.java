package com.luishugomod01.lugo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public interface MinijuegoLugo {

    TipoMomentoLugo getTipo();

    void construirArena(ServerLevel level, BlockPos origen);

    void limpiarArena(ServerLevel level, BlockPos origen);

    void iniciar(MinecraftServer server, ServerLevel level, BlockPos origen, List<ServerPlayer> participantes, int cupoGanadores);

    void tick(MinecraftServer server, ServerLevel level, BlockPos origen);

    void alEliminarJugador(ServerPlayer player);

    void finalizar(MinecraftServer server, ServerLevel level, BlockPos origen);
}
