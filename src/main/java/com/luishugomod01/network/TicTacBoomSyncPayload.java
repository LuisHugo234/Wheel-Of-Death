package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TicTacBoomSyncPayload(
        boolean active,
        String dimensionId,
        double bombX,
        double bombY,
        double bombZ,
        float bombFacingYaw,
        int estado,
        int colorActivoRgb,
        double cableStartX,
        double cableStartY,
        double cableStartZ,
        int duracionEstadoMs,
        boolean enfocarCamara,
        int consolasMask,
        int hoverIndex
) implements CustomPacketPayload {

    public static final int ESTADO_IDLE = 0;
    public static final int ESTADO_CHISPA_CABLE = 1;
    public static final int ESTADO_PAUSA_MORTAL = 2;
    public static final int ESTADO_FAKEOUT_SEGURO = 3;
    public static final int ESTADO_SEGURO = 4;
    public static final int ESTADO_SOBRECARGA = 5;
    public static final int ESTADO_DETONACION = 6;
    public static final int ESTADO_RECONSTRUYENDO = 7;

    public static final CustomPacketPayload.Type<TicTacBoomSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("tic_tac_boom_sync"));

    public static final StreamCodec<ByteBuf, TicTacBoomSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.dimensionId() == null ? "" : payload.dimensionId());
                buf.writeDouble(payload.bombX());
                buf.writeDouble(payload.bombY());
                buf.writeDouble(payload.bombZ());
                buf.writeFloat(payload.bombFacingYaw());
                ByteBufCodecs.VAR_INT.encode(buf, payload.estado());
                ByteBufCodecs.VAR_INT.encode(buf, payload.colorActivoRgb());
                buf.writeDouble(payload.cableStartX());
                buf.writeDouble(payload.cableStartY());
                buf.writeDouble(payload.cableStartZ());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionEstadoMs());
                buf.writeBoolean(payload.enfocarCamara());
                ByteBufCodecs.VAR_INT.encode(buf, payload.consolasMask());
                ByteBufCodecs.VAR_INT.encode(buf, payload.hoverIndex());
            },
            buf -> new TicTacBoomSyncPayload(
                    buf.readBoolean(),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readFloat(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    buf.readBoolean(),
                    ByteBufCodecs.VAR_INT.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf)
            )
    );

    public static TicTacBoomSyncPayload inactivo() {
        return new TicTacBoomSyncPayload(false, "", 0.0D, 0.0D, 0.0D, 0.0F, ESTADO_IDLE, 0xFFFFFF, 0.0D, 0.0D, 0.0D, 0, false, 0, -1);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
