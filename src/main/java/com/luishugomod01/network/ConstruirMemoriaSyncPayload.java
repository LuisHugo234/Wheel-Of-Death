package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ConstruirMemoriaSyncPayload(
        boolean active,
        String dimensionId,
        int padMinX,
        int padMinY,
        int padMinZ,
        float facingYaw,
        int fase,
        int duracionMs,
        int ronda,
        int porcentajeFinal,
        int estadoResultado,
        boolean enfocarCamara,
        double judgeX,
        double judgeY,
        double judgeZ,
        int[] celdas,
        int[] elimTargets
) implements CustomPacketPayload {

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_MEMORIZAR = 1;
    public static final int FASE_DESINTEGRAR = 2;
    public static final int FASE_CONSTRUIR = 3;
    public static final int FASE_ESCANEO = 4;
    public static final int FASE_RESULTADO_RONDA = 5;
    public static final int FASE_CELEBRACION_FINAL = 6;

    public static final int RESULTADO_NORMAL = 0;
    public static final int RESULTADO_PERFECTO = 1;
    public static final int RESULTADO_APROBADO = 2;
    public static final int RESULTADO_ELIMINADO = 3;

    public static final int CELDA_VACIO_OK = 0;
    public static final int CELDA_CORRECTO = 1;
    public static final int CELDA_INCORRECTO = 2;
    public static final int CELDA_FALTANTE = 3;

    public static final CustomPacketPayload.Type<ConstruirMemoriaSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("construir_memoria_sync"));

    public static final StreamCodec<ByteBuf, ConstruirMemoriaSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.dimensionId() == null ? "" : payload.dimensionId());
                ByteBufCodecs.VAR_INT.encode(buf, payload.padMinX());
                ByteBufCodecs.VAR_INT.encode(buf, payload.padMinY());
                ByteBufCodecs.VAR_INT.encode(buf, payload.padMinZ());
                buf.writeFloat(payload.facingYaw());
                ByteBufCodecs.VAR_INT.encode(buf, payload.fase());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionMs());
                ByteBufCodecs.VAR_INT.encode(buf, payload.ronda());
                ByteBufCodecs.VAR_INT.encode(buf, payload.porcentajeFinal());
                ByteBufCodecs.VAR_INT.encode(buf, payload.estadoResultado());
                buf.writeBoolean(payload.enfocarCamara());
                buf.writeDouble(payload.judgeX());
                buf.writeDouble(payload.judgeY());
                buf.writeDouble(payload.judgeZ());
                int[] arr = payload.celdas();
                int len = arr == null ? 0 : Math.min(150, arr.length);
                ByteBufCodecs.VAR_INT.encode(buf, len);
                for (int i = 0; i < len; i++) {
                    buf.writeInt(arr[i]);
                }
                int[] elims = payload.elimTargets();
                int elimLen = elims == null ? 0 : Math.min(60, elims.length);
                ByteBufCodecs.VAR_INT.encode(buf, elimLen);
                for (int i = 0; i < elimLen; i++) {
                    ByteBufCodecs.VAR_INT.encode(buf, elims[i]);
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                int padMinX = ByteBufCodecs.VAR_INT.decode(buf);
                int padMinY = ByteBufCodecs.VAR_INT.decode(buf);
                int padMinZ = ByteBufCodecs.VAR_INT.decode(buf);
                float facingYaw = buf.readFloat();
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int duracionMs = ByteBufCodecs.VAR_INT.decode(buf);
                int ronda = ByteBufCodecs.VAR_INT.decode(buf);
                int porcentajeFinal = ByteBufCodecs.VAR_INT.decode(buf);
                int estadoResultado = ByteBufCodecs.VAR_INT.decode(buf);
                boolean enfocarCamara = buf.readBoolean();
                double judgeX = buf.readDouble();
                double judgeY = buf.readDouble();
                double judgeZ = buf.readDouble();
                int len = Math.max(0, Math.min(150, ByteBufCodecs.VAR_INT.decode(buf)));
                int[] arr = new int[len];
                for (int i = 0; i < len; i++) {
                    arr[i] = buf.readInt();
                }
                int elimLen = Math.max(0, Math.min(60, ByteBufCodecs.VAR_INT.decode(buf)));
                int[] elims = new int[elimLen];
                for (int i = 0; i < elimLen; i++) {
                    elims[i] = ByteBufCodecs.VAR_INT.decode(buf);
                }
                return new ConstruirMemoriaSyncPayload(
                        active,
                        dimensionId,
                        padMinX,
                        padMinY,
                        padMinZ,
                        facingYaw,
                        fase,
                        duracionMs,
                        ronda,
                        porcentajeFinal,
                        estadoResultado,
                        enfocarCamara,
                        judgeX,
                        judgeY,
                        judgeZ,
                        arr,
                        elims
                );
            }
    );

    public static ConstruirMemoriaSyncPayload inactivo() {
        return new ConstruirMemoriaSyncPayload(
                false, "", 0, 0, 0, 0.0F, FASE_INACTIVO, 0, 0, 0, RESULTADO_NORMAL, false,
                0.0D, 0.0D, 0.0D, new int[0], new int[0]
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
