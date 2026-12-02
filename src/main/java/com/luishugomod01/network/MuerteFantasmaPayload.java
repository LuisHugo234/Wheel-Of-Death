package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record MuerteFantasmaPayload(
        UUID victimaUuid,
        String nombreVictima,
        Component causaMuerte,
        int vidasRestantes,
        int vidasMaximas,
        boolean esEliminado
) implements CustomPacketPayload {

    public static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static final CustomPacketPayload.Type<MuerteFantasmaPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("muerte_fantasma"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MuerteFantasmaPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public MuerteFantasmaPayload decode(RegistryFriendlyByteBuf buf) {
            UUID uuid = UUIDUtil.STREAM_CODEC.decode(buf);
            String nombre = ByteBufCodecs.STRING_UTF8.decode(buf);
            Component causa = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
            int vidasRestantes = ByteBufCodecs.VAR_INT.decode(buf);
            int vidasMaximas = ByteBufCodecs.VAR_INT.decode(buf);
            boolean esEliminado = ByteBufCodecs.BOOL.decode(buf);
            return new MuerteFantasmaPayload(uuid, nombre, causa, vidasRestantes, vidasMaximas, esEliminado);
        }

        @Override
        public void encode(RegistryFriendlyByteBuf buf, MuerteFantasmaPayload value) {
            UUIDUtil.STREAM_CODEC.encode(buf, value.victimaUuid() != null ? value.victimaUuid() : EMPTY_UUID);
            ByteBufCodecs.STRING_UTF8.encode(buf, value.nombreVictima() != null ? value.nombreVictima() : "");
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, value.causaMuerte() != null ? value.causaMuerte() : Component.empty());
            ByteBufCodecs.VAR_INT.encode(buf, value.vidasRestantes());
            ByteBufCodecs.VAR_INT.encode(buf, value.vidasMaximas());
            ByteBufCodecs.BOOL.encode(buf, value.esEliminado());
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
