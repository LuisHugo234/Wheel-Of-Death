package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ForjaOguhSyncPayload(
        boolean active,
        String itemId
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ForjaOguhSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("forja_oguh_sync"));

    public static final StreamCodec<ByteBuf, ForjaOguhSyncPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ForjaOguhSyncPayload decode(ByteBuf buf) {
            boolean active = buf.readBoolean();
            String itemId = ByteBufCodecs.STRING_UTF8.decode(buf);
            return new ForjaOguhSyncPayload(active, itemId);
        }

        @Override
        public void encode(ByteBuf buf, ForjaOguhSyncPayload value) {
            buf.writeBoolean(value.active());
            ByteBufCodecs.STRING_UTF8.encode(buf, value.itemId() == null ? "" : value.itemId());
        }
    };

    public static ForjaOguhSyncPayload inactivo() {
        return new ForjaOguhSyncPayload(false, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
