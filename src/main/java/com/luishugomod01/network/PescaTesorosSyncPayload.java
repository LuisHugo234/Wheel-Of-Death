package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public record PescaTesorosSyncPayload(
        boolean active,
        String dimensionId,
        double centerX,
        double waterY,
        double pierZ,
        int pierHalfWidth,
        int fase,
        int tiempoRestanteTicks,
        boolean oleadaDorada,
        int puntosLocal,
        int rachaLocal,
        int puestoLocal,
        int puntajeLider,
        String nombreLider,
        int estadoCanaLocal,
        int aturdidoTicksLocal,
        List<ObjetoLagunaEstado> objetos,
        List<LanzamientoEstado> lanzamientos,
        List<BotPescadorEstado> bots
) implements CustomPacketPayload {

    public record ObjetoLagunaEstado(
            int itemId,
            int tipo,
            int carril,
            double x,
            double z,
            double vx,
            boolean atrapado,
            int faseAnim
    ) {
    }

    public record LanzamientoEstado(
            int castId,
            UUID ownerId,
            int botId,
            double startX,
            double startY,
            double startZ,
            double targetX,
            double targetZ,
            float progress,
            int estado,
            int tipoCapturado
    ) {
    }

    public record BotPescadorEstado(
            int botId,
            double x,
            double z,
            float yawDeg,
            int colorRgb,
            int puntos,
            boolean cargando,
            boolean aturdido
    ) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_PREPARACION = 1;
    public static final int FASE_JUGANDO = 2;
    public static final int FASE_CELEBRACION = 3;

    public static final int CANA_LISTA = 0;
    public static final int CANA_LANZADO = 1;
    public static final int CANA_RECOGIENDO = 2;
    public static final int CANA_ATURDIDO = 3;

    public static final int TIPO_PEZ_TROPICAL = 0;
    public static final int TIPO_ESTRELLA_DORADA = 1;
    public static final int TIPO_COFRE_TESORO = 2;
    public static final int TIPO_COFRE_REAL = 3;
    public static final int TIPO_BOTA_VIEJA = 4;
    public static final int TIPO_PEZ_GLOBO = 5;

    public static final int CAST_VOLANDO = 0;
    public static final int CAST_EN_AGUA = 1;
    public static final int CAST_RECOGIENDO = 2;

    public static final double CARRIL_1_OFFSET = 6.0D;
    public static final double CARRIL_2_OFFSET = 12.0D;
    public static final double CARRIL_3_OFFSET = 18.0D;
    public static final double RADIO_CAPTURA = 1.85D;
    public static final double Z_DIST_MIN = 4.5D;
    public static final double Z_DIST_SPAN = 15.0D;
    public static final float MAX_AIM_YAW_OFFSET_DEG = 62.0F;

    private static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static double[] calcularObjetivoLanzamiento(
            double casterX,
            double casterZ,
            double centerX,
            double pierZ,
            int pierHalfWidth,
            float power01,
            float aimYawDeg
    ) {
        float p = Mth.clamp(Float.isFinite(power01) ? power01 : 0.0F, 0.0F, 1.0F);
        float safeYaw = Float.isFinite(aimYawDeg) ? aimYawDeg : 180.0F;
        float relYaw = Mth.clamp(Mth.wrapDegrees(safeYaw - 180.0F), -MAX_AIM_YAW_OFFSET_DEG, MAX_AIM_YAW_OFFSET_DEG);
        double targetZ = pierZ - (Z_DIST_MIN + p * Z_DIST_SPAN);
        double dz = Math.max(2.0D, casterZ - targetZ);
        double rawX = casterX + dz * Math.tan(Math.toRadians(relYaw));
        double lagoonHalfW = (pierHalfWidth <= 9) ? 16.0D : 22.0D;
        double maxReachX = lagoonHalfW - 0.8D;
        double targetX = Mth.clamp(rawX, centerX - maxReachX, centerX + maxReachX);
        return new double[] { targetX, targetZ };
    }

    public static final CustomPacketPayload.Type<PescaTesorosSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("pesca_tesoros_sync"));

    public static final StreamCodec<ByteBuf, PescaTesorosSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeBoolean(p.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.dimensionId() == null ? "" : p.dimensionId());
                buf.writeDouble(p.centerX());
                buf.writeDouble(p.waterY());
                buf.writeDouble(p.pierZ());
                ByteBufCodecs.VAR_INT.encode(buf, p.pierHalfWidth());
                ByteBufCodecs.VAR_INT.encode(buf, p.fase());
                ByteBufCodecs.VAR_INT.encode(buf, p.tiempoRestanteTicks());
                buf.writeBoolean(p.oleadaDorada());
                ByteBufCodecs.VAR_INT.encode(buf, p.puntosLocal());
                ByteBufCodecs.VAR_INT.encode(buf, p.rachaLocal());
                ByteBufCodecs.VAR_INT.encode(buf, p.puestoLocal());
                ByteBufCodecs.VAR_INT.encode(buf, p.puntajeLider());
                ByteBufCodecs.STRING_UTF8.encode(buf, p.nombreLider() == null ? "" : p.nombreLider());
                ByteBufCodecs.VAR_INT.encode(buf, p.estadoCanaLocal());
                ByteBufCodecs.VAR_INT.encode(buf, p.aturdidoTicksLocal());

                List<ObjetoLagunaEstado> oList = p.objetos();
                int oCount = oList == null ? 0 : Math.min(32, oList.size());
                ByteBufCodecs.VAR_INT.encode(buf, oCount);
                for (int i = 0; i < oCount; i++) {
                    ObjetoLagunaEstado o = oList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, o.itemId());
                    ByteBufCodecs.VAR_INT.encode(buf, o.tipo());
                    ByteBufCodecs.VAR_INT.encode(buf, o.carril());
                    buf.writeDouble(o.x());
                    buf.writeDouble(o.z());
                    buf.writeDouble(o.vx());
                    buf.writeBoolean(o.atrapado());
                    ByteBufCodecs.VAR_INT.encode(buf, o.faseAnim());
                }

                List<LanzamientoEstado> lList = p.lanzamientos();
                int lCount = lList == null ? 0 : Math.min(24, lList.size());
                ByteBufCodecs.VAR_INT.encode(buf, lCount);
                for (int i = 0; i < lCount; i++) {
                    LanzamientoEstado l = lList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, l.castId());
                    UUID uid = l.ownerId() != null ? l.ownerId() : EMPTY_UUID;
                    buf.writeLong(uid.getMostSignificantBits());
                    buf.writeLong(uid.getLeastSignificantBits());
                    ByteBufCodecs.VAR_INT.encode(buf, l.botId());
                    buf.writeDouble(l.startX());
                    buf.writeDouble(l.startY());
                    buf.writeDouble(l.startZ());
                    buf.writeDouble(l.targetX());
                    buf.writeDouble(l.targetZ());
                    buf.writeFloat(l.progress());
                    ByteBufCodecs.VAR_INT.encode(buf, l.estado());
                    ByteBufCodecs.VAR_INT.encode(buf, l.tipoCapturado());
                }

                List<BotPescadorEstado> bList = p.bots();
                int bCount = bList == null ? 0 : Math.min(6, bList.size());
                ByteBufCodecs.VAR_INT.encode(buf, bCount);
                for (int i = 0; i < bCount; i++) {
                    BotPescadorEstado b = bList.get(i);
                    ByteBufCodecs.VAR_INT.encode(buf, b.botId());
                    buf.writeDouble(b.x());
                    buf.writeDouble(b.z());
                    buf.writeFloat(b.yawDeg());
                    buf.writeInt(b.colorRgb());
                    ByteBufCodecs.VAR_INT.encode(buf, b.puntos());
                    buf.writeBoolean(b.cargando());
                    buf.writeBoolean(b.aturdido());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double centerX = buf.readDouble();
                double waterY = buf.readDouble();
                double pierZ = buf.readDouble();
                int pierHalfWidth = Math.max(9, Math.min(16, ByteBufCodecs.VAR_INT.decode(buf)));
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int tiempoRestanteTicks = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                boolean oleadaDorada = buf.readBoolean();
                int puntosLocal = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int rachaLocal = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                int puestoLocal = Math.max(1, ByteBufCodecs.VAR_INT.decode(buf));
                int puntajeLider = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                String nombreLider = ByteBufCodecs.STRING_UTF8.decode(buf);
                int estadoCanaLocal = ByteBufCodecs.VAR_INT.decode(buf);
                int aturdidoTicksLocal = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));

                int oCount = Math.max(0, Math.min(32, ByteBufCodecs.VAR_INT.decode(buf)));
                List<ObjetoLagunaEstado> oList;
                if (oCount == 0) {
                    oList = List.of();
                } else {
                    List<ObjetoLagunaEstado> tmpO = new ArrayList<>(oCount);
                    for (int i = 0; i < oCount; i++) {
                        int itemId = ByteBufCodecs.VAR_INT.decode(buf);
                        int tipo = ByteBufCodecs.VAR_INT.decode(buf);
                        int carril = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double z = buf.readDouble();
                        double vx = buf.readDouble();
                        boolean atrapado = buf.readBoolean();
                        int faseAnim = ByteBufCodecs.VAR_INT.decode(buf);
                        tmpO.add(new ObjetoLagunaEstado(itemId, tipo, carril, x, z, vx, atrapado, faseAnim));
                    }
                    oList = Collections.unmodifiableList(tmpO);
                }

                int lCount = Math.max(0, Math.min(24, ByteBufCodecs.VAR_INT.decode(buf)));
                List<LanzamientoEstado> lList;
                if (lCount == 0) {
                    lList = List.of();
                } else {
                    List<LanzamientoEstado> tmpL = new ArrayList<>(lCount);
                    for (int i = 0; i < lCount; i++) {
                        int castId = ByteBufCodecs.VAR_INT.decode(buf);
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        UUID ownerId = (msb == 0L && lsb == 0L) ? null : new UUID(msb, lsb);
                        int botId = ByteBufCodecs.VAR_INT.decode(buf);
                        double startX = buf.readDouble();
                        double startY = buf.readDouble();
                        double startZ = buf.readDouble();
                        double targetX = buf.readDouble();
                        double targetZ = buf.readDouble();
                        float progress = buf.readFloat();
                        int estado = ByteBufCodecs.VAR_INT.decode(buf);
                        int tipoCapturado = ByteBufCodecs.VAR_INT.decode(buf);
                        tmpL.add(new LanzamientoEstado(castId, ownerId, botId, startX, startY, startZ, targetX, targetZ, progress, estado, tipoCapturado));
                    }
                    lList = Collections.unmodifiableList(tmpL);
                }

                int bCount = Math.max(0, Math.min(6, ByteBufCodecs.VAR_INT.decode(buf)));
                List<BotPescadorEstado> bList;
                if (bCount == 0) {
                    bList = List.of();
                } else {
                    List<BotPescadorEstado> tmpB = new ArrayList<>(bCount);
                    for (int i = 0; i < bCount; i++) {
                        int botId = ByteBufCodecs.VAR_INT.decode(buf);
                        double x = buf.readDouble();
                        double z = buf.readDouble();
                        float yawDeg = buf.readFloat();
                        int colorRgb = buf.readInt();
                        int puntos = Math.max(0, ByteBufCodecs.VAR_INT.decode(buf));
                        boolean cargando = buf.readBoolean();
                        boolean aturdido = buf.readBoolean();
                        tmpB.add(new BotPescadorEstado(botId, x, z, yawDeg, colorRgb, puntos, cargando, aturdido));
                    }
                    bList = Collections.unmodifiableList(tmpB);
                }

                return new PescaTesorosSyncPayload(
                        active, dimensionId, centerX, waterY, pierZ, pierHalfWidth,
                        fase, tiempoRestanteTicks, oleadaDorada,
                        puntosLocal, rachaLocal, puestoLocal, puntajeLider, nombreLider,
                        estadoCanaLocal, aturdidoTicksLocal,
                        oList, lList, bList
                );
            }
    );

    public static PescaTesorosSyncPayload inactivo() {
        return new PescaTesorosSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D, 9,
                FASE_INACTIVO, 0, false,
                0, 0, 1, 0, "",
                CANA_LISTA, 0,
                List.of(), List.of(), List.of()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
