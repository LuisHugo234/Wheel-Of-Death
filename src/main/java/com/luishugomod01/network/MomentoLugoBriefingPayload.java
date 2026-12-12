package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record MomentoLugoBriefingPayload(
        boolean active,
        String nombreMinijuego,
        String objetivo,
        List<String> reglas,
        String infoPodio,
        int segundosRestantes,
        int segundosTotales
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MomentoLugoBriefingPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("momento_lugo_briefing"));

    public static final StreamCodec<ByteBuf, MomentoLugoBriefingPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.nombreMinijuego() == null ? "" : payload.nombreMinijuego());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.objetivo() == null ? "" : payload.objetivo());
                List<String> lista = payload.reglas() == null ? List.of() : payload.reglas();
                ByteBufCodecs.VAR_INT.encode(buf, lista.size());
                for (String regla : lista) {
                    ByteBufCodecs.STRING_UTF8.encode(buf, regla == null ? "" : regla);
                }
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.infoPodio() == null ? "" : payload.infoPodio());
                ByteBufCodecs.VAR_INT.encode(buf, payload.segundosRestantes());
                ByteBufCodecs.VAR_INT.encode(buf, payload.segundosTotales());
            },
            buf -> {
                boolean active = buf.readBoolean();
                String nombre = ByteBufCodecs.STRING_UTF8.decode(buf);
                String objetivo = ByteBufCodecs.STRING_UTF8.decode(buf);
                int count = ByteBufCodecs.VAR_INT.decode(buf);
                List<String> reglas = new ArrayList<>(Math.max(0, count));
                for (int i = 0; i < count; i++) {
                    reglas.add(ByteBufCodecs.STRING_UTF8.decode(buf));
                }
                String infoPodio = ByteBufCodecs.STRING_UTF8.decode(buf);
                int segRest = ByteBufCodecs.VAR_INT.decode(buf);
                int segTot = ByteBufCodecs.VAR_INT.decode(buf);
                return new MomentoLugoBriefingPayload(active, nombre, objetivo, reglas, infoPodio, segRest, segTot);
            }
    );

    public static MomentoLugoBriefingPayload inactivo() {
        return new MomentoLugoBriefingPayload(false, "", "", List.of(), "", 0, 40);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
