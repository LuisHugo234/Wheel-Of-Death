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

public record PaginasMortalesSyncPayload(
        boolean active,
        String dimensionId,
        double spineX,
        double pageY,
        double pageCenterZ,
        int pageSize,
        int fase,
        int duracionMs,
        int ronda,
        int tier,
        int paginasSobrevividas,
        long mask0,
        long mask1,
        long mask2,
        long mask3,
        boolean mostrarGuiaSuelo,
        boolean jugadorAplastado,
        boolean enfocarCamara,
        List<Aplastado> aplastados
) implements CustomPacketPayload {

    public record Aplastado(UUID playerId, double x, double z) {
    }

    public static final int FASE_INACTIVO = 0;
    public static final int FASE_PREPARACION = 1;
    public static final int FASE_TELEGRAPH = 2;
    public static final int FASE_CAIDA = 3;
    public static final int FASE_IMPACTO = 4;
    public static final int FASE_PASAR_HOJA = 5;
    public static final int FASE_CELEBRACION = 6;

    public static final CustomPacketPayload.Type<PaginasMortalesSyncPayload> TYPE =
            new CustomPacketPayload.Type<>(Ruleta_Hardcore.id("paginas_mortales_sync"));

    public static final StreamCodec<ByteBuf, PaginasMortalesSyncPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBoolean(payload.active());
                ByteBufCodecs.STRING_UTF8.encode(buf, payload.dimensionId() == null ? "" : payload.dimensionId());
                buf.writeDouble(payload.spineX());
                buf.writeDouble(payload.pageY());
                buf.writeDouble(payload.pageCenterZ());
                ByteBufCodecs.VAR_INT.encode(buf, payload.pageSize());
                ByteBufCodecs.VAR_INT.encode(buf, payload.fase());
                ByteBufCodecs.VAR_INT.encode(buf, payload.duracionMs());
                ByteBufCodecs.VAR_INT.encode(buf, payload.ronda());
                ByteBufCodecs.VAR_INT.encode(buf, payload.tier());
                ByteBufCodecs.VAR_INT.encode(buf, payload.paginasSobrevividas());
                buf.writeLong(payload.mask0());
                buf.writeLong(payload.mask1());
                buf.writeLong(payload.mask2());
                buf.writeLong(payload.mask3());
                buf.writeBoolean(payload.mostrarGuiaSuelo());
                buf.writeBoolean(payload.jugadorAplastado());
                buf.writeBoolean(payload.enfocarCamara());
                List<Aplastado> list = payload.aplastados();
                int count = list == null ? 0 : Math.min(20, list.size());
                ByteBufCodecs.VAR_INT.encode(buf, count);
                for (int i = 0; i < count; i++) {
                    Aplastado a = list.get(i);
                    buf.writeLong(a.playerId().getMostSignificantBits());
                    buf.writeLong(a.playerId().getLeastSignificantBits());
                    buf.writeDouble(a.x());
                    buf.writeDouble(a.z());
                }
            },
            buf -> {
                boolean active = buf.readBoolean();
                String dimensionId = ByteBufCodecs.STRING_UTF8.decode(buf);
                double spineX = buf.readDouble();
                double pageY = buf.readDouble();
                double pageCenterZ = buf.readDouble();
                int rawSize = ByteBufCodecs.VAR_INT.decode(buf);
                int pageSize = Math.max(11, Math.min(15, rawSize));
                int fase = ByteBufCodecs.VAR_INT.decode(buf);
                int duracionMs = ByteBufCodecs.VAR_INT.decode(buf);
                int ronda = ByteBufCodecs.VAR_INT.decode(buf);
                int tier = ByteBufCodecs.VAR_INT.decode(buf);
                int paginasSobrevividas = ByteBufCodecs.VAR_INT.decode(buf);
                long mask0 = buf.readLong();
                long mask1 = buf.readLong();
                long mask2 = buf.readLong();
                long mask3 = buf.readLong();
                boolean mostrarGuiaSuelo = buf.readBoolean();
                boolean jugadorAplastado = buf.readBoolean();
                boolean enfocarCamara = buf.readBoolean();
                int count = Math.max(0, Math.min(20, ByteBufCodecs.VAR_INT.decode(buf)));
                List<Aplastado> list;
                if (count == 0) {
                    list = List.of();
                } else {
                    List<Aplastado> tmp = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        long msb = buf.readLong();
                        long lsb = buf.readLong();
                        double ax = buf.readDouble();
                        double az = buf.readDouble();
                        tmp.add(new Aplastado(new UUID(msb, lsb), ax, az));
                    }
                    list = Collections.unmodifiableList(tmp);
                }
                return new PaginasMortalesSyncPayload(
                        active,
                        dimensionId,
                        spineX,
                        pageY,
                        pageCenterZ,
                        pageSize,
                        fase,
                        duracionMs,
                        ronda,
                        tier,
                        paginasSobrevividas,
                        mask0,
                        mask1,
                        mask2,
                        mask3,
                        mostrarGuiaSuelo,
                        jugadorAplastado,
                        enfocarCamara,
                        list
                );
            }
    );

    public static PaginasMortalesSyncPayload inactivo() {
        return new PaginasMortalesSyncPayload(
                false, "", 0.0D, 0.0D, 0.0D, 11,
                FASE_INACTIVO, 0, 0, 1, 0,
                0L, 0L, 0L, 0L, false, false, false,
                List.of()
        );
    }

    public boolean isHole(int gx, int gz) {
        if (gx < 0 || gx >= this.pageSize || gz < 0 || gz >= this.pageSize) {
            return false;
        }
        int idx = gz * this.pageSize + gx;
        int word = idx >>> 6;
        int bit = idx & 63;
        return switch (word) {
            case 0 -> (this.mask0 & (1L << bit)) != 0L;
            case 1 -> (this.mask1 & (1L << bit)) != 0L;
            case 2 -> (this.mask2 & (1L << bit)) != 0L;
            case 3 -> (this.mask3 & (1L << bit)) != 0L;
            default -> false;
        };
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
