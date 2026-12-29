package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record OguhCompletadoFeedbackPayload(
        int colorRgb,
        int duracionTicks,
        boolean reproducirSonido
) implements CustomPacketPayload {

    public static final int DEFAULT_COLOR_RGB = 0x22EE66;
    public static final int DEFAULT_DURATION_TICKS = 42;

    public static final CustomPacketPayload.Type<OguhCompletadoFeedbackPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("oguh_completado_feedback"));

    public static final StreamCodec<ByteBuf, OguhCompletadoFeedbackPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public OguhCompletadoFeedbackPayload decode(ByteBuf buf) {
            int colorRgb = buf.readInt();
            int duracionTicks = ByteBufCodecs.VAR_INT.decode(buf);
            boolean reproducirSonido = buf.readBoolean();
            return new OguhCompletadoFeedbackPayload(colorRgb, duracionTicks, reproducirSonido);
        }

        @Override
        public void encode(ByteBuf buf, OguhCompletadoFeedbackPayload value) {
            buf.writeInt(value.colorRgb());
            ByteBufCodecs.VAR_INT.encode(buf, value.duracionTicks());
            buf.writeBoolean(value.reproducirSonido());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
