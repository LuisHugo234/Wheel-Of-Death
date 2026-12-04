package com.luishugomod01.network;

import com.luishugomod01.Ruleta_Hardcore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.UUID;

public record SpectatorSyncPayload(
        boolean active,
        int mode,
        UUID targetUuid,
        String targetName,
        int aliveCount,
        double anchorX,
        double anchorY,
        double anchorZ,
        String dimensionId
) implements CustomPacketPayload {

    public static final UUID EMPTY_UUID = new UUID(0L, 0L);

    public static final CustomPacketPayload.Type<SpectatorSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("spectator_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpectatorSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, value) -> {
                buf.writeBoolean(value.active());
                buf.writeVarInt(value.mode());
                UUID uuid = value.targetUuid() != null ? value.targetUuid() : EMPTY_UUID;
                buf.writeLong(uuid.getMostSignificantBits());
                buf.writeLong(uuid.getLeastSignificantBits());
                buf.writeUtf(value.targetName() != null ? value.targetName() : "");
                buf.writeVarInt(value.aliveCount());
                buf.writeDouble(value.anchorX());
                buf.writeDouble(value.anchorY());
                buf.writeDouble(value.anchorZ());
                buf.writeUtf(value.dimensionId() != null ? value.dimensionId() : "");
            },
            buf -> {
                boolean active = buf.readBoolean();
                int mode = buf.readVarInt();
                UUID targetUuid = new UUID(buf.readLong(), buf.readLong());
                String targetName = buf.readUtf();
                int aliveCount = buf.readVarInt();
                double anchorX = buf.readDouble();
                double anchorY = buf.readDouble();
                double anchorZ = buf.readDouble();
                String dimensionId = buf.readUtf();
                return new SpectatorSyncPayload(active, mode, targetUuid, targetName, aliveCount, anchorX, anchorY, anchorZ, dimensionId);
            }
    );

    public static SpectatorSyncPayload inactivo() {
        return new SpectatorSyncPayload(false, 0, EMPTY_UUID, "", 0, 0.0, 0.0, 0.0, "");
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
