package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record SillasLocasSyncPayload(
        boolean active,
        String dimensionId,
        double centerX,
        double floorY,
        double centerZ,
        int arenaRadius,
        double danceRingMinR,
        int rondaActual,
        int fase,
        int sillasLibres,
        int sillasTotales,
        int tiempoFaseRestanteTicks,
        int tiempoFaseTotalTicks,
        int beatCounter,
        int alertaEvento,
        int modificadorRonda,
        int estadoRitmoLocal,
        boolean jugadorLocalSentado,
        boolean jugadorLocalEliminado,
        List<SillaEstado> sillas,
        List<EliminadoEstado> eliminados,
        List<PenalizadoEstado> penalizados,
        List<BotDiscoEstado> bots
) implements CustomPacketPayload {

    public record SillaEstado(
            int chairId,
            double x,
            double z,
            float yawDeg,
            boolean desbloqueada,
            boolean ocupada,
            boolean esUltimaDorada,
            int colorRgb
    ) {
    }

    public record EliminadoEstado(
            UUID playerId,
            double x,
            double y,
            double z
    ) {
    }

    public record PenalizadoEstado(
            UUID playerId,
            int nivel,
            double x,
            double y,
            double z
    ) {
    }

    public record BotDiscoEstado(
            int botId,
            double x,
            double y,
            double z,
            float yawDeg,
            int colorRgb,
            boolean sentado,
            boolean eliminado,
            boolean lanzando
    ) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_PREPARACION = 1;
    public static final int FASE_BAILE = 2;
    public static final int FASE_AMAGUE_PAUSA = 3;
    public static final int FASE_BUSCAR_SILLA = 4;
    public static final int FASE_VEREDICTO = 5;
    public static final int FASE_CELEBRACION = 6;

    public static final int ALERTA_NINGUNA = 0;
    public static final int ALERTA_A_BAILAR = 1;
    public static final int ALERTA_AMAGUE = 2;
    public static final int ALERTA_SIENTATE_YA = 3;
    public static final int ALERTA_ASEGURADO = 4;
    public static final int ALERTA_DESCALIFICADOS = 5;

    public static final int MOD_NORMAL = 0;
    public static final int MOD_SILLAS_GIRATORIAS = 1;
    public static final int MOD_HORA_LOCA = 2;
    public static final int MOD_APAGON_RELAMPAGO = 3;

    public static final int RITMO_NORMAL = 0;
    public static final int RITMO_ACTIVO = 1;
    public static final int RITMO_AVISO_CAMP = 2;
    public static final int RITMO_CANDADO = 3;

    public static final CustomPacketPayload.Type<SillasLocasSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("sillas_locas_sync"));

    public static final StreamCodec<ByteBuf, SillasLocasSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.dimensionId() == null ? "" : p.dimensionId());
                buf.writeDouble(p.centerX());
                buf.writeDouble(p.floorY());
                buf.writeDouble(p.centerZ());
                ByteBufCodecs.VAR_INT.encode(buf, p.arenaRadius());
                buf.writeDouble(p.danceRingMinR());
                ByteBufCodecs.VAR_INT.encode(buf, p.rondaActual());
                ByteBufCodecs.VAR_INT.encode(buf, p.fase());
                ByteBufCodecs.VAR_INT.encode(buf, p.sillasLibres());
                ByteBufCodecs.VAR_INT.encode(buf, p.sillasTotales());
                ByteBufCodecs.VAR_INT.encode(buf, p.tiempoFaseRestanteTicks());
                ByteBufCodecs.VAR_INT.encode(buf, p.tiempoFaseTotalTicks());
                ByteBufCodecs.VAR_INT.encode(buf, p.beatCounter());
                ByteBufCodecs.VAR_INT.encode(buf, p.alertaEvento());
                ByteBufCodecs.VAR_INT.encode(buf, p.modificadorRonda());
                ByteBufCodecs.VAR_INT.encode(buf, p.estadoRitmoLocal());
                buf.writeBoolean(p.jugadorLocalSentado());
                buf.writeBoolean(p.jugadorLocalEliminado());

                List<SillaEstado> sList = p.sillas();
                int sCount = sList == null ? 0 : Math.min(20, sList.size());
                ByteBufCodecs.VAR_INT.encode(buf, sCount);
                for (int i = 0; i < sCount; i++) {
                    SillaEstado se = sList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, se.chairId());
                    buf.writeDouble(se.x());
                    buf.writeDouble(se.z());
                    buf.writeFloat(se.yawDeg());
                    buf.writeBoolean(se.desbloqueada());
                    buf.writeBoolean(se.ocupada());
                    buf.writeBoolean(se.esUltimaDorada());
                    buf.writeInt(se.colorRgb());
                }

                List<EliminadoEstado> eList = p.eliminados();
                int eCount = eList == null ? 0 : Math.min(20, eList.size());
                ByteBufCodecs.VAR_INT.encode(buf, eCount);
                for (int i = 0; i < eCount; i++) {
                    EliminadoEstado ee = eList.get(i);
                    buf.writeLong(ee.playerId().getMostSignificantBits());
                    buf.writeLong(ee.playerId().getLeastSignificantBits());
                    buf.writeDouble(ee.x());
                    buf.writeDouble(ee.y());
                    buf.writeDouble(ee.z());
                }

                List<PenalizadoEstado> penList = p.penalizados();
                int penCount = penList == null ? 0 : Math.min(20, penList.size());
                ByteBufCodecs.VAR_INT.encode(buf, penCount);
                for (int i = 0; i < penCount; i++) {
                    PenalizadoEstado pe = penList.get(i);
                    buf.writeLong(pe.playerId().getMostSignificantBits());
                    buf.writeLong(pe.playerId().getLeastSignificantBits());
                    ByteBufCodecs.VAR_INT.encode(buf, pe.nivel());
                    buf.writeDouble(pe.x());
                    buf.writeDouble(pe.y());
                    buf.writeDouble(pe.z());
                }

                List<BotDiscoEstado> bList = p.bots();
                int bCount = bList == null ? 0 : Math.min(6, bList.size());
                ByteBufCodecs.VAR_INT.encode(buf, bCount);
                for (int i = 0; i < bCount; i++) {
                    BotDiscoEstado be = bList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, be.botId());
                    buf.writeDouble(be.x());
                    buf.writeDouble(be.y());
                    buf.writeDouble(be.z());
                    buf.writeFloat(be.yawDeg());
                    buf.writeInt(be.colorRgb());
                    buf.writeBoolean(be.sentado());
                    buf.writeBoolean(be.eliminado());
                    buf.writeBoolean(be.lanzando());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double centerX = buf.readDouble();
                double floorY = buf.readDouble();
                double centerZ = buf.readDouble();
                int arenaRadius = Math.max(8, Math.min(24, ByteBufCodecs.VAR_INT.decode(buf)));
                double danceRingMinR = buf.readDouble();
                int rondaActual = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int sillasLibres = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int sillasTotales = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int tiempoFaseRestanteTicks = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int tiempoFaseTotalTicks = Math.max(1, ByteBufCodecs.VAR_INT.decode(buf));
                int beatCounter = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int alertaEvento = ByteBufCodecs.VAR_INT.decode(buf);
                int modificadorRonda = ByteBufCodecs.VAR_INT.decode(buf);
                int estadoRitmoLocal = ByteBufCodecs.VAR_INT.decode(buf);
                boolean jugadorLocalSentado = buf.readBoolean();
                boolean jugadorLocalEliminado = buf.readBoolean();

                int sCount = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<SillaEstado> sList;
                if (sCount == 0) {
                    sList = List.of();
                } else {
                    List<SillaEstado> tmpS = new ArrayList<>(sCount);
                    for (int i = 0; i < sCount; i++) {
                        int chairId = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double z = buf.readDouble();
                        float yawDeg = buf.readFloat();
                        boolean desbloqueada = buf.readBoolean();
                        boolean ocupada = buf.readBoolean();
                        boolean esUltimaDorada = buf.readBoolean();
                        int colorRgb = buf.readInt();
                        tmpS.add(new SillaEstado(chairId, x, z, yawDeg, desbloqueada, ocupada, esUltimaDorada, colorRgb));
                    }
                    sList = Collections.unmodifiableList(tmpS);
                }

                int eCount = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<EliminadoEstado> eList;
                if (eCount == 0) {
                    eList = List.of();
                } else {
                    List<EliminadoEstado> tmpE = new ArrayList<>(eCount);
                    for (int i = 0; i < eCount; i++) {
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        tmpE.add(new EliminadoEstado(new UUID(msb, lsb), x, y, z));
                    }
                    eList = Collections.unmodifiableList(tmpE);
                }

                int penCount = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<PenalizadoEstado> penList;
                if (penCount == 0) {
                    penList = List.of();
                } else {
                    List<PenalizadoEstado> tmpPen = new ArrayList<>(penCount);
                    for (int i = 0; i < penCount; i++) {
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        int nivel = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        tmpPen.add(new PenalizadoEstado(new UUID(msb, lsb), nivel, x, y, z));
                    }
                    penList = Collections.unmodifiableList(tmpPen);
                }

                int bCount = Math.max(0, Math.min(6, ByteBufCodecs.VAR_INT.decode(buf)));
                List<BotDiscoEstado> bList;
                if (bCount == 0) {
                    bList = List.of();
                } else {
                    List<BotDiscoEstado> tmpB = new ArrayList<>(bCount);
                    for (int i = 0; i < bCount; i++) {
                        int botId = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double y = buf.readDouble();
                        double z = buf.readDouble();
                        float yawDeg = buf.readFloat();
                        int colorRgb = buf.readInt();
                        boolean sentado = buf.readBoolean();
                        boolean eliminado = buf.readBoolean();
                        boolean lanzando = buf.readBoolean();
                        tmpB.add(new BotDiscoEstado(botId, x, y, z, yawDeg, colorRgb, sentado, eliminado, lanzando));
                    }
                    bList = Collections.unmodifiableList(tmpB);
                }

                return new SillasLocasSyncPayload(
                        active, dimensionId, centerX, floorY, centerZ,
                        arenaRadius, danceRingMinR, rondaActual, fase,
                        sillasLibres, sillasTotales, tiempoFaseRestanteTicks, tiempoFaseTotalTicks,
                        beatCounter, alertaEvento, modificadorRonda, estadoRitmoLocal, jugadorLocalSentado, jugadorLocalEliminado,
                        sList, eList, penList, bList
                );
            }
    );

    public static SillasLocasSyncPayload inactivo() {
        return new SillasLocasSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D,
                13, 7.28D, 0, FASE_INACTIVO,
                0, 0, 0, 1,
                0, ALERTA_NINGUNA, MOD_NORMAL, RITMO_NORMAL, false, false,
                List.of(), List.of(), List.of(), List.of()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
