package com.luishugomod01.lugo;

import com.luishugomod01.network.OndaSueloPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

public final class LugoJuiceHelper {

    private static final float DEFAULT_PITCH_JITTER = 0.04F;
    private static final double MAX_ONDA_RANGE_SQR = 64.0D * 64.0D;

    private LugoJuiceHelper() {
    }

    public record CapaSonido(SoundEvent sound, SoundSource source, float volume, float pitch, float pitchJitter) {
        public CapaSonido(SoundEvent sound, float volume, float pitch) {
            this(sound, SoundSource.MASTER, volume, pitch, DEFAULT_PITCH_JITTER);
        }
    }

    public static void sonidoCapasGlobal(Collection<? extends ServerPlayer> players, CapaSonido... capas) {
        if (players == null || players.isEmpty() || capas == null || capas.length == 0) {
            return;
        }
        for (ServerPlayer player : players) {
            if (player == null) {
                continue;
            }
            for (CapaSonido capa : capas) {
                if (capa == null || capa.sound() == null) {
                    continue;
                }
                float pitch = pitchConVariacion(capa.pitch(), capa.pitchJitter());
                player.connection.send(new ClientboundSoundPacket(
                        BuiltInRegistries.SOUND_EVENT.wrapAsHolder(capa.sound()),
                        capa.source(),
                        player.getX(),
                        player.getY(),
                        player.getZ(),
                        capa.volume(),
                        pitch,
                        player.level().getRandom().nextLong()
                ));
            }
        }
    }

    public static void sonidoCapasGlobal(
            Collection<? extends ServerPlayer> players,
            SoundEvent primario,
            float volPrimario,
            float pitchPrimario,
            SoundEvent secundario,
            float volSecundario,
            float pitchSecundario
    ) {
        sonidoCapasGlobal(
                players,
                new CapaSonido(primario, SoundSource.MASTER, volPrimario, pitchPrimario, DEFAULT_PITCH_JITTER),
                new CapaSonido(secundario, SoundSource.MASTER, volSecundario, pitchSecundario, DEFAULT_PITCH_JITTER)
        );
    }

    public static void sonidoCapasGlobal(ServerLevel level, CapaSonido... capas) {
        if (level == null) {
            return;
        }
        sonidoCapasGlobal(level.players(), capas);
    }

    public static void sonidoCapasGlobal(
            ServerLevel level,
            SoundEvent primario,
            float volPrimario,
            float pitchPrimario,
            SoundEvent secundario,
            float volSecundario,
            float pitchSecundario
    ) {
        if (level == null) {
            return;
        }
        sonidoCapasGlobal(level.players(), primario, volPrimario, pitchPrimario, secundario, volSecundario, pitchSecundario);
    }

    public static void sonidoPosicional(
            ServerLevel level,
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            float pitchJitter
    ) {
        if (level == null || sound == null) {
            return;
        }
        float finalPitch = pitchConVariacion(pitch, pitchJitter);
        level.playSound(null, x, y, z, sound, source, volume, finalPitch);
    }

    public static void sonidoPosicional(
            ServerLevel level,
            double x,
            double y,
            double z,
            SoundEvent sound,
            float volume,
            float pitch
    ) {
        sonidoPosicional(level, x, y, z, sound, SoundSource.MASTER, volume, pitch, DEFAULT_PITCH_JITTER);
    }

    public static void sonidoPosicional(
            ServerLevel level,
            BlockPos pos,
            SoundEvent sound,
            float volume,
            float pitch
    ) {
        if (pos == null) {
            return;
        }
        sonidoPosicional(
                level,
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D,
                sound,
                SoundSource.MASTER,
                volume,
                pitch,
                DEFAULT_PITCH_JITTER
        );
    }

    public static void sonidoPosicionalCapas(
            ServerLevel level,
            double x,
            double y,
            double z,
            CapaSonido... capas
    ) {
        if (level == null || capas == null || capas.length == 0) {
            return;
        }
        for (CapaSonido capa : capas) {
            if (capa == null || capa.sound() == null) {
                continue;
            }
            sonidoPosicional(level, x, y, z, capa.sound(), capa.source(), capa.volume(), capa.pitch(), capa.pitchJitter());
        }
    }

    public static void telegraphBloque(ServerLevel level, BlockPos pos, int rgbColor, float intensidad) {
        telegraphBloque(level, pos, rgbColor, intensidad, true);
    }

    public static void telegraphBloque(ServerLevel level, BlockPos pos, int rgbColor, float intensidad, boolean conSonido) {
        if (level == null || pos == null) {
            return;
        }
        float clamped = Mth.clamp(intensidad, 0.0F, 1.0F);
        double cx = pos.getX() + 0.5D;
        double cy = pos.getY() + 1.05D;
        double cz = pos.getZ() + 0.5D;
        float scale = Mth.clamp(0.8F + clamped * 0.6F, 0.7F, 1.8F);
        int count = Mth.clamp(Math.round(4.0F + clamped * 5.0F), 4, 10);
        DustParticleOptions dust = new DustParticleOptions(rgbColor, scale);
        level.sendParticles(dust, cx, cy, cz, count, 0.28D, 0.08D, 0.28D, 0.01D);
        if (clamped >= 0.7F) {
            level.sendParticles(ParticleTypes.END_ROD, cx, cy + 0.1D, cz, 2, 0.18D, 0.05D, 0.18D, 0.01D);
        }
        if (conSonido) {
            float pitch = 0.85F + clamped * 0.55F;
            sonidoPosicional(level, cx, cy, cz, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.MASTER, 0.45F, pitch, 0.03F);
        }
    }

    public static void anilloParticulas(
            ServerLevel level,
            double x,
            double y,
            double z,
            double radio,
            ParticleOptions particula,
            int puntos
    ) {
        if (level == null || particula == null || radio <= 0.05D) {
            return;
        }
        int safePuntos = Mth.clamp(puntos, 6, 28);
        double step = (Math.PI * 2.0D) / safePuntos;
        for (int i = 0; i < safePuntos; i++) {
            double angle = step * i;
            double px = x + Math.cos(angle) * radio;
            double pz = z + Math.sin(angle) * radio;
            level.sendParticles(particula, px, y, pz, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    public static void anilloParticulas(
            ServerLevel level,
            double x,
            double y,
            double z,
            double radio,
            int rgbColor,
            int puntos
    ) {
        anilloParticulas(level, x, y, z, radio, new DustParticleOptions(rgbColor, 1.1F), puntos);
    }

    public static void ondaSuelo(
            ServerLevel level,
            double x,
            double y,
            double z,
            float radioInicial,
            float radioMax,
            int duracionMs,
            int rgbColor
    ) {
        if (level == null) {
            return;
        }
        OndaSueloPayload payload = new OndaSueloPayload(
                level.dimension().identifier().toString(),
                x,
                y,
                z,
                Math.max(0.1F, radioInicial),
                Math.max(radioInicial, radioMax),
                Mth.clamp(duracionMs, 100, 3000),
                rgbColor
        );
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(x, y, z) <= MAX_ONDA_RANGE_SQR) {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }

    public static void efectoEliminacion(ServerPlayer player) {
        if (player == null || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        efectoEliminacion(level, player.getX(), player.getY() + 0.9D, player.getZ());
    }

    public static void efectoEliminacion(ServerLevel level, double x, double y, double z) {
        if (level == null) {
            return;
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 10, 0.35D, 0.45D, 0.35D, 0.06D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 6, 0.3D, 0.35D, 0.3D, 0.03D);
        level.sendParticles(ParticleTypes.CRIT, x, y, z, 8, 0.4D, 0.4D, 0.4D, 0.12D);
        sonidoPosicionalCapas(
                level,
                x,
                y,
                z,
                new CapaSonido(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.65F, 1.25F, 0.05F),
                new CapaSonido(SoundEvents.GLASS_BREAK, SoundSource.MASTER, 0.75F, 0.9F, 0.05F),
                new CapaSonido(SoundEvents.WITHER_HURT, SoundSource.MASTER, 0.45F, 1.4F, 0.04F)
        );
        ondaSuelo(level, x, y - 0.8D, z, 0.4F, 3.2F, 320, 0xFF3B30);
    }

    public static void efectoExplosionCosmetica(ServerLevel level, double x, double y, double z, float radio) {
        efectoExplosionCosmetica(level, x, y, z, radio, 0xFF7A1A);
    }

    public static void efectoExplosionCosmetica(ServerLevel level, double x, double y, double z, float radio, int rgbColor) {
        if (level == null) {
            return;
        }
        float safeRadio = Mth.clamp(radio, 1.0F, 8.0F);
        double spread = safeRadio * 0.25D;
        int explosionCount = Mth.clamp(Math.round(safeRadio * 0.4F), 1, 3);
        int flameCount = Mth.clamp(Math.round(safeRadio * 2.5F), 6, 16);
        int smokeCount = Mth.clamp(Math.round(safeRadio * 1.4F), 4, 10);
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, explosionCount, spread, spread * 0.5D, spread, 0.02D);
        level.sendParticles(ParticleTypes.FLAME, x, y, z, flameCount, spread, spread, spread, 0.08D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.2D, z, smokeCount, spread, spread * 0.6D, spread, 0.03D);
        sonidoPosicionalCapas(
                level,
                x,
                y,
                z,
                new CapaSonido(SoundEvents.GENERIC_EXPLODE.value(), SoundSource.MASTER, 0.9F, 0.95F, 0.06F),
                new CapaSonido(SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.MASTER, 0.7F, 0.85F, 0.05F)
        );
        ondaSuelo(level, x, y, z, 0.5F, safeRadio, 380, rgbColor);
    }

    public static void efectoVictoria(ServerPlayer winner) {
        if (winner == null || !(winner.level() instanceof ServerLevel level)) {
            return;
        }
        efectoVictoria(level, winner.getX(), winner.getY(), winner.getZ());
    }

    public static void efectoVictoria(ServerLevel level, double x, double y, double z) {
        if (level == null) {
            return;
        }
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1.0D, z, 16, 0.5D, 0.6D, 0.5D, 0.2D);
        level.sendParticles(ParticleTypes.FIREWORK, x, y + 1.2D, z, 10, 0.45D, 0.5D, 0.45D, 0.14D);
        level.sendParticles(ParticleTypes.END_ROD, x, y + 0.9D, z, 8, 0.4D, 0.5D, 0.4D, 0.08D);
        anilloParticulas(level, x, y + 0.15D, z, 2.2D, 0xFFD700, 16);
        sonidoCapasGlobal(
                level,
                new CapaSonido(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.MASTER, 0.85F, 1.05F, 0.03F),
                new CapaSonido(SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.MASTER, 0.8F, 1.15F, 0.04F),
                new CapaSonido(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.MASTER, 0.7F, 1.35F, 0.04F)
        );
        ondaSuelo(level, x, y + 0.05D, z, 0.4F, 4.5F, 450, 0xFFD700);
    }

    private static float pitchConVariacion(float basePitch, float jitter) {
        if (jitter <= 0.0F) {
            return Mth.clamp(basePitch, 0.5F, 2.0F);
        }
        float offset = (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * jitter;
        return Mth.clamp(basePitch + offset, 0.5F, 2.0F);
    }
}
