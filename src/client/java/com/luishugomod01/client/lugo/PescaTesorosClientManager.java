package com.luishugomod01.client.lugo;

import com.luishugomod01.client.ritual.ReviveRitualClientManager;
import com.luishugomod01.network.PescaTesorosLanzarPayload;
import com.luishugomod01.network.PescaTesorosSyncPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class PescaTesorosClientManager {

    private static final float CHARGE_CYCLE_MS = 1050.0F;
    private static final long CAMERA_BLEND_MS = 340L;
    private static final long SPLASH_RIPPLE_MS = 480L;
    private static final long GOLDEN_BURST_MS = 700L;
    private static final long CAST_WHIP_MS = 220L;
    private static final long CATCH_TUG_MS = 240L;
    private static final long STUN_SHAKE_MS = 340L;
    private static final int MAX_RIPPLES = 24;
    private static final int MAX_BURSTS = 12;

    public static final int AIM_WATER = 0;
    public static final int AIM_TREASURE = 1;
    public static final int AIM_HAZARD = 2;

    public static final class ItemVisualState {
        public final int itemId;
        public int tipo;
        public int carril;
        public double x;
        public double z;
        public double targetX;
        public double targetZ;
        public double vx;
        public boolean atrapado;
        public int faseAnim;
        public long lastSyncMs;
        public long lastFrameMs;

        ItemVisualState(PescaTesorosSyncPayload.ObjetoLagunaEstado o, long now) {
            this.itemId = o.itemId();
            this.tipo = o.tipo();
            this.carril = o.carril();
            this.x = o.x();
            this.z = o.z();
            this.targetX = o.x();
            this.targetZ = o.z();
            this.vx = o.vx();
            this.atrapado = o.atrapado();
            this.faseAnim = o.faseAnim();
            this.lastSyncMs = now;
            this.lastFrameMs = now;
        }
    }

    public static final class CastVisualState {
        public final int castId;
        public UUID ownerId;
        public int botId;
        public double startX;
        public double startY;
        public double startZ;
        public double targetX;
        public double targetZ;
        public float progress;
        public int estado;
        public int tipoCapturado;
        public long lastSyncMs;

        CastVisualState(PescaTesorosSyncPayload.LanzamientoEstado l, long now) {
            this.castId = l.castId();
            this.ownerId = l.ownerId();
            this.botId = l.botId();
            this.startX = l.startX();
            this.startY = l.startY();
            this.startZ = l.startZ();
            this.targetX = l.targetX();
            this.targetZ = l.targetZ();
            this.progress = l.progress();
            this.estado = l.estado();
            this.tipoCapturado = l.tipoCapturado();
            this.lastSyncMs = now;
        }
    }

    public static final class BotVisualState {
        public final int botId;
        public double x;
        public double z;
        public float yawDeg;
        public float targetYawDeg;
        public int colorRgb;
        public int puntos;
        public boolean cargando;
        public boolean aturdido;
        public long lastFrameMs;

        BotVisualState(PescaTesorosSyncPayload.BotPescadorEstado b, long now) {
            this.botId = b.botId();
            this.x = b.x();
            this.z = b.z();
            this.yawDeg = b.yawDeg();
            this.targetYawDeg = b.yawDeg();
            this.colorRgb = b.colorRgb();
            this.puntos = b.puntos();
            this.cargando = b.cargando();
            this.aturdido = b.aturdido();
            this.lastFrameMs = now;
        }
    }

    public static final class SplashRipple {
        public final double x;
        public final double z;
        public final long startMs;

        SplashRipple(double x, double z, long startMs) {
            this.x = x;
            this.z = z;
            this.startMs = startMs;
        }
    }

    public static final class GoldenBurst {
        public final double x;
        public final double z;
        public final long startMs;
        public final boolean royal;

        GoldenBurst(double x, double z, long startMs, boolean royal) {
            this.x = x;
            this.z = z;
            this.startMs = startMs;
            this.royal = royal;
        }
    }

    private static final Map<Integer, ItemVisualState> ITEMS = new HashMap<>();
    private static final Map<Integer, CastVisualState> CASTS = new HashMap<>();
    private static final Map<Integer, BotVisualState> BOTS = new HashMap<>();
    private static final List<SplashRipple> RIPPLES = new ArrayList<>();
    private static final List<GoldenBurst> GOLDEN_BURSTS = new ArrayList<>();

    private static PescaTesorosSyncPayload current = null;
    private static long lastSyncMs = 0L;
    private static boolean charging = false;
    private static boolean pressedViaMouse = false;
    private static long chargeStartMs = 0L;
    private static int lastChargeLane = 0;

    private static long castWhipStartMs = 0L;
    private static long catchTugStartMs = 0L;
    private static long stunShakeStartMs = 0L;
    private static int prevStunTicks = 0;

    private static boolean wasCelebrating = false;
    private static long camStartMs = 0L;
    private static long camEndMs = 0L;
    private static Vec3 lastCamPos = null;
    private static float lastCamYaw = 0.0F;
    private static float lastCamPitch = 0.0F;
    private static float lastCamFovDelta = 0.0F;

    private PescaTesorosClientManager() {
    }

    public static void updateFromPayload(PescaTesorosSyncPayload payload) {
        if (payload == null || !payload.active()) {
            reset();
            return;
        }
        long now = System.currentTimeMillis();
        Minecraft mc = Minecraft.getInstance();
        UUID localUuid = (mc != null && mc.player != null) ? mc.player.getUUID() : null;

        if (payload.aturdidoTicksLocal() > 0 && prevStunTicks <= 0) {
            stunShakeStartMs = now;
        }
        prevStunTicks = payload.aturdidoTicksLocal();

        boolean nowCeleb = payload.fase() == PescaTesorosSyncPayload.FASE_CELEBRACION;
        if (nowCeleb && !wasCelebrating) {
            camStartMs = now;
            charging = false;
            pressedViaMouse = false;
            lastChargeLane = 0;
        } else if (!nowCeleb && wasCelebrating) {
            camEndMs = now;
        }
        wasCelebrating = nowCeleb;

        if (payload.fase() != PescaTesorosSyncPayload.FASE_JUGANDO
                || payload.estadoCanaLocal() != PescaTesorosSyncPayload.CANA_LISTA
                || payload.aturdidoTicksLocal() > 0) {
            charging = false;
            pressedViaMouse = false;
            lastChargeLane = 0;
        }

        Set<Integer> seenItems = new HashSet<>();
        if (payload.objetos() != null) {
            for (PescaTesorosSyncPayload.ObjetoLagunaEstado o : payload.objetos()) {
                if (o == null) {
                    continue;
                }
                seenItems.add(o.itemId());
                ItemVisualState iv = ITEMS.get(o.itemId());
                if (iv == null) {
                    ITEMS.put(o.itemId(), new ItemVisualState(o, now));
                } else {
                    iv.tipo = o.tipo();
                    iv.carril = o.carril();
                    iv.targetX = o.x();
                    iv.targetZ = o.z();
                    iv.vx = o.vx();
                    iv.atrapado = o.atrapado();
                    iv.faseAnim = o.faseAnim();
                    iv.lastSyncMs = now;
                }
            }
        }
        ITEMS.keySet().removeIf(id -> !seenItems.contains(id));

        Set<Integer> seenCasts = new HashSet<>();
        if (payload.lanzamientos() != null) {
            for (PescaTesorosSyncPayload.LanzamientoEstado l : payload.lanzamientos()) {
                if (l == null) {
                    continue;
                }
                seenCasts.add(l.castId());
                CastVisualState cv = CASTS.get(l.castId());
                if (cv == null) {
                    CastVisualState created = new CastVisualState(l, now);
                    if (l.estado() == PescaTesorosSyncPayload.CAST_EN_AGUA) {
                        addRipple(l.targetX(), l.targetZ(), now);
                    } else if (l.estado() == PescaTesorosSyncPayload.CAST_RECOGIENDO && l.tipoCapturado() >= 0) {
                        onCastHooked(l, localUuid, now);
                    }
                    CASTS.put(l.castId(), created);
                } else {
                    if (cv.estado == PescaTesorosSyncPayload.CAST_VOLANDO
                            && l.estado() == PescaTesorosSyncPayload.CAST_EN_AGUA) {
                        addRipple(l.targetX(), l.targetZ(), now);
                    }
                    if (cv.estado != PescaTesorosSyncPayload.CAST_RECOGIENDO
                            && l.estado() == PescaTesorosSyncPayload.CAST_RECOGIENDO
                            && l.tipoCapturado() >= 0) {
                        onCastHooked(l, localUuid, now);
                    }
                    cv.ownerId = l.ownerId();
                    cv.botId = l.botId();
                    cv.startX = l.startX();
                    cv.startY = l.startY();
                    cv.startZ = l.startZ();
                    cv.targetX = l.targetX();
                    cv.targetZ = l.targetZ();
                    cv.progress = l.progress();
                    cv.estado = l.estado();
                    cv.tipoCapturado = l.tipoCapturado();
                    cv.lastSyncMs = now;
                }
            }
        }
        CASTS.keySet().removeIf(id -> !seenCasts.contains(id));

        Set<Integer> seenBots = new HashSet<>();
        if (payload.bots() != null) {
            for (PescaTesorosSyncPayload.BotPescadorEstado b : payload.bots()) {
                if (b == null) {
                    continue;
                }
                seenBots.add(b.botId());
                BotVisualState bv = BOTS.get(b.botId());
                if (bv == null) {
                    BOTS.put(b.botId(), new BotVisualState(b, now));
                } else {
                    bv.x = b.x();
                    bv.z = b.z();
                    bv.targetYawDeg = b.yawDeg();
                    bv.colorRgb = b.colorRgb();
                    bv.puntos = b.puntos();
                    bv.cargando = b.cargando();
                    bv.aturdido = b.aturdido();
                }
            }
        }
        BOTS.keySet().removeIf(id -> !seenBots.contains(id));

        current = payload;
        lastSyncMs = now;
    }

    private static void onCastHooked(PescaTesorosSyncPayload.LanzamientoEstado l, UUID localUuid, long now) {
        if (localUuid != null && localUuid.equals(l.ownerId())) {
            catchTugStartMs = now;
        }
        if (l.tipoCapturado() == PescaTesorosSyncPayload.TIPO_COFRE_TESORO
                || l.tipoCapturado() == PescaTesorosSyncPayload.TIPO_COFRE_REAL) {
            addGoldenBurst(l.targetX(), l.targetZ(), now, l.tipoCapturado() == PescaTesorosSyncPayload.TIPO_COFRE_REAL);
        }
    }

    private static void addRipple(double x, double z, long now) {
        if (RIPPLES.size() >= MAX_RIPPLES) {
            RIPPLES.remove(0);
        }
        RIPPLES.add(new SplashRipple(x, z, now));
    }

    private static void addGoldenBurst(double x, double z, long now, boolean royal) {
        if (GOLDEN_BURSTS.size() >= MAX_BURSTS) {
            GOLDEN_BURSTS.remove(0);
        }
        GOLDEN_BURSTS.add(new GoldenBurst(x, z, now, royal));
    }

    public static void tick(Minecraft client) {
        if (!isActive() || client == null) {
            return;
        }
        if (client.level == null) {
            reset();
            return;
        }
        if (charging) {
            boolean screenOpen = client.gui != null && client.gui.screen() != null;
            if (!isPlayingInputActive()
                    || !client.isWindowActive()
                    || !client.mouseHandler.isMouseGrabbed()
                    || screenOpen
                    || current.estadoCanaLocal() != PescaTesorosSyncPayload.CANA_LISTA
                    || getDisplayedStunTicks() > 0.0F) {
                charging = false;
                pressedViaMouse = false;
                lastChargeLane = 0;
                return;
            }
            if (!pressedViaMouse && !client.options.keyUse.isDown()) {
                onRightMouseRelease();
                return;
            }
            float p = getChargePower();
            int lane = p <= 0.33F ? 1 : (p <= 0.67F ? 2 : 3);
            if (lane != lastChargeLane) {
                lastChargeLane = lane;
                float pitch = lane == 1 ? 1.05F : (lane == 2 ? 1.32F : 1.62F);
                if (client.getSoundManager() != null) {
                    client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), pitch, 0.28F));
                }
            }
        }
    }

    public static void reset() {
        current = null;
        lastSyncMs = 0L;
        charging = false;
        pressedViaMouse = false;
        chargeStartMs = 0L;
        lastChargeLane = 0;
        castWhipStartMs = 0L;
        catchTugStartMs = 0L;
        stunShakeStartMs = 0L;
        prevStunTicks = 0;
        wasCelebrating = false;
        camStartMs = 0L;
        camEndMs = 0L;
        lastCamPos = null;
        lastCamYaw = 0.0F;
        lastCamPitch = 0.0F;
        lastCamFovDelta = 0.0F;
        ITEMS.clear();
        CASTS.clear();
        BOTS.clear();
        RIPPLES.clear();
        GOLDEN_BURSTS.clear();
    }

    public static boolean isActive() {
        return current != null && current.active();
    }

    public static PescaTesorosSyncPayload getPayload() {
        return current;
    }

    public static Collection<ItemVisualState> getItems() {
        return ITEMS.values();
    }

    public static Collection<CastVisualState> getCasts() {
        return CASTS.values();
    }

    public static Collection<BotVisualState> getBots() {
        return BOTS.values();
    }

    public static BotVisualState getBot(int botId) {
        return BOTS.get(botId);
    }

    public static List<SplashRipple> getAndPruneRipples(long nowMs) {
        Iterator<SplashRipple> it = RIPPLES.iterator();
        while (it.hasNext()) {
            if (nowMs - it.next().startMs >= SPLASH_RIPPLE_MS) {
                it.remove();
            }
        }
        return RIPPLES;
    }

    public static float getRippleProgress(SplashRipple r, long nowMs) {
        return Mth.clamp((float) (nowMs - r.startMs) / (float) SPLASH_RIPPLE_MS, 0.0F, 1.0F);
    }

    public static List<GoldenBurst> getAndPruneGoldenBursts(long nowMs) {
        Iterator<GoldenBurst> it = GOLDEN_BURSTS.iterator();
        while (it.hasNext()) {
            if (nowMs - it.next().startMs >= GOLDEN_BURST_MS) {
                it.remove();
            }
        }
        return GOLDEN_BURSTS;
    }

    public static float getGoldenBurstProgress(GoldenBurst gb, long nowMs) {
        return Mth.clamp((float) (nowMs - gb.startMs) / (float) GOLDEN_BURST_MS, 0.0F, 1.0F);
    }

    public static boolean isPreparing() {
        return current != null && current.active() && current.fase() == PescaTesorosSyncPayload.FASE_PREPARACION;
    }

    public static boolean isPlayingInputActive() {
        if (current == null || !current.active() || current.fase() != PescaTesorosSyncPayload.FASE_JUGANDO) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && !mc.player.isSpectator();
    }

    public static boolean isHudVisible() {
        return isPlayingInputActive();
    }

    public static boolean isLocalReeling() {
        return current != null && current.active()
                && current.estadoCanaLocal() == PescaTesorosSyncPayload.CANA_RECOGIENDO;
    }

    public static boolean isLocalLineOut() {
        return current != null && current.active()
                && current.estadoCanaLocal() == PescaTesorosSyncPayload.CANA_LANZADO;
    }

    public static boolean isCharging() {
        return charging && isPlayingInputActive();
    }

    public static float getChargePower() {
        if (!charging) {
            return 0.0F;
        }
        float cycle = Math.max(0.0F, (System.currentTimeMillis() - chargeStartMs) / CHARGE_CYCLE_MS);
        float mod2 = cycle % 2.0F;
        return mod2 <= 1.0F ? mod2 : (2.0F - mod2);
    }

    public static float getCastWhipProgress() {
        if (castWhipStartMs <= 0L || !isActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - castWhipStartMs;
        if (dt < 0L || dt >= CAST_WHIP_MS) {
            return 0.0F;
        }
        return (float) dt / (float) CAST_WHIP_MS;
    }

    public static float getCatchTugProgress() {
        if (catchTugStartMs <= 0L || !isActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - catchTugStartMs;
        if (dt < 0L || dt >= CATCH_TUG_MS) {
            return 0.0F;
        }
        return (float) dt / (float) CATCH_TUG_MS;
    }

    public static float getShakeYawOffset() {
        float amp = getStunShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.sin(t * 36.0D) * amp);
    }

    public static float getShakePitchOffset() {
        float amp = getStunShakeAmplitude();
        if (amp <= 0.001F) {
            return 0.0F;
        }
        double t = System.nanoTime() * 0.00000006D;
        return (float) (Math.cos(t * 43.0D) * amp * 0.72D);
    }

    private static float getStunShakeAmplitude() {
        if (stunShakeStartMs <= 0L || !isActive() || isCinematicActive()) {
            return 0.0F;
        }
        long dt = System.currentTimeMillis() - stunShakeStartMs;
        if (dt < 0L || dt >= STUN_SHAKE_MS) {
            return 0.0F;
        }
        float decay = 1.0F - (dt / (float) STUN_SHAKE_MS);
        return 3.2F * decay * decay;
    }

    public static float getDisplayedStunTicks() {
        if (current == null || !current.active() || current.aturdidoTicksLocal() <= 0) {
            return 0.0F;
        }
        float elapsedTicks = Math.max(0.0F, (System.currentTimeMillis() - lastSyncMs) / 50.0F);
        return Math.max(0.0F, current.aturdidoTicksLocal() - elapsedTicks);
    }

    public static void onRightMousePress() {
        iniciarCarga(true);
    }

    public static void onKeyUseFallbackPress() {
        iniciarCarga(false);
    }

    private static void iniciarCarga(boolean viaMouse) {
        if (!isPlayingInputActive() || current == null) {
            return;
        }
        if (current.estadoCanaLocal() != PescaTesorosSyncPayload.CANA_LISTA || getDisplayedStunTicks() > 0.0F) {
            return;
        }
        if (!charging) {
            charging = true;
            pressedViaMouse = viaMouse;
            chargeStartMs = System.currentTimeMillis();
            lastChargeLane = 1;
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getSoundManager() != null) {
                mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT.value(), 1.05F, 0.28F));
            }
        }
    }

    public static void onRightMouseRelease() {
        if (!charging) {
            return;
        }
        float power01 = getChargePower();
        charging = false;
        pressedViaMouse = false;
        lastChargeLane = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || !isPlayingInputActive()) {
            return;
        }
        if (mc.gui != null && mc.gui.screen() != null) {
            return;
        }
        castWhipStartMs = System.currentTimeMillis();
        float aimYawDeg = mc.player.getYRot();
        ClientPlayNetworking.send(new PescaTesorosLanzarPayload(power01, aimYawDeg));
    }

    public static void updateItemInterpolation(ItemVisualState iv, long nowMs) {
        double dtSec = iv.lastFrameMs > 0L ? Mth.clamp((nowMs - iv.lastFrameMs) / 1000.0D, 0.0D, 0.1D) : 0.016D;
        iv.lastFrameMs = nowMs;
        double alpha = 1.0D - Math.exp(-14.0D * dtSec);
        double dtTicks = Mth.clamp((nowMs - iv.lastSyncMs) / 50.0D, 0.0D, 3.5D);
        double predX = iv.atrapado ? iv.targetX : (iv.targetX + iv.vx * dtTicks);
        iv.x = Mth.lerp(alpha, iv.x, predX);
        iv.z = Mth.lerp(alpha, iv.z, iv.targetZ);
    }

    public static void updateBotInterpolation(BotVisualState bv, long nowMs) {
        double dtSec = bv.lastFrameMs > 0L ? Mth.clamp((nowMs - bv.lastFrameMs) / 1000.0D, 0.0D, 0.1D) : 0.016D;
        bv.lastFrameMs = nowMs;
        double alpha = 1.0D - Math.exp(-14.0D * dtSec);
        bv.yawDeg = Mth.rotLerp((float) alpha, bv.yawDeg, bv.targetYawDeg);
    }

    public static float getInterpolatedCastProgress(CastVisualState cv, long nowMs) {
        if (cv.estado == PescaTesorosSyncPayload.CAST_EN_AGUA) {
            return 1.0F;
        }
        float durTicks = (cv.estado == PescaTesorosSyncPayload.CAST_VOLANDO)
                ? 8.0F
                : (cv.tipoCapturado >= 0 ? 8.0F : 6.0F);
        float extraTicks = Mth.clamp((nowMs - cv.lastSyncMs) / 50.0F, 0.0F, 3.0F);
        return Mth.clamp(cv.progress + extraTicks / durTicks, 0.0F, 1.0F);
    }

    public static double[] computeLocalAimStart(LocalPlayer player, float partialTick) {
        Vec3 pos = player.getPosition(partialTick);
        float yawDeg = player.getViewYRot(partialTick);
        double yawRad = Math.toRadians(yawDeg);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double rightX = -fwdZ;
        double rightZ = fwdX;
        return new double[] {
                pos.x + rightX * 0.34D + fwdX * 0.48D,
                pos.y + 1.32D,
                pos.z + rightZ * 0.34D + fwdZ * 0.48D
        };
    }

    public static double[] computeLocalAimTarget(LocalPlayer player, float partialTick) {
        if (current == null || player == null) {
            return null;
        }
        Vec3 pos = player.getPosition(partialTick);
        return PescaTesorosSyncPayload.calcularObjetivoLanzamiento(
                pos.x, pos.z,
                current.centerX(), current.pierZ(), current.pierHalfWidth(),
                getChargePower(), player.getViewYRot(partialTick)
        );
    }

    public static int getAimTargetStatus(double tx, double tz) {
        double bestDistSq = PescaTesorosSyncPayload.RADIO_CAPTURA * PescaTesorosSyncPayload.RADIO_CAPTURA;
        int bestTipo = -1;
        for (ItemVisualState iv : ITEMS.values()) {
            if (iv.atrapado) {
                continue;
            }
            double dx = iv.x - tx;
            double dz = iv.z - tz;
            double dSq = dx * dx + dz * dz;
            if (dSq <= bestDistSq) {
                bestDistSq = dSq;
                bestTipo = iv.tipo;
            }
        }
        if (bestTipo < 0) {
            return AIM_WATER;
        }
        return bestTipo <= PescaTesorosSyncPayload.TIPO_COFRE_REAL ? AIM_TREASURE : AIM_HAZARD;
    }

    public static boolean isAimOverCatchableTreasure(double tx, double tz) {
        return getAimTargetStatus(tx, tz) == AIM_TREASURE;
    }

    public static boolean isCinematicActive() {
        if (current != null && current.active() && current.fase() == PescaTesorosSyncPayload.FASE_CELEBRACION) {
            return true;
        }
        if (lastCamPos != null && camEndMs > 0L) {
            long sinceEnd = System.currentTimeMillis() - camEndMs;
            return sinceEnd >= 0L && sinceEnd < CAMERA_BLEND_MS;
        }
        return false;
    }

    public static ReviveRitualClientManager.CameraPose computeCinematicCamera(LocalPlayer player, float partialTick) {
        if (player == null) {
            return null;
        }
        long now = System.currentTimeMillis();
        Vec3 eyePos = player.getEyePosition(partialTick);
        float eyeYaw = player.getViewYRot(partialTick);
        float eyePitch = player.getViewXRot(partialTick);

        if (current != null && current.active() && current.fase() == PescaTesorosSyncPayload.FASE_CELEBRACION) {
            double cx = current.centerX();
            double cy = current.waterY() + 1.5D;
            double cz = current.pierZ() - 12.0D;
            double radius = 15.5D;
            double camY = current.waterY() + 15.0D;
            double swing = Math.sin((now % 12000L) / 12000.0D * Math.PI * 2.0D);
            double orbitRad = (-0.50D + swing * 0.26D) * Math.PI;
            Vec3 targetPos = new Vec3(cx + Math.cos(orbitRad) * radius, camY, cz + Math.sin(orbitRad) * radius);

            double dx = cx - targetPos.x;
            double dy = cy - targetPos.y;
            double dz = cz - targetPos.z;
            double horiz = Math.sqrt(dx * dx + dz * dz);
            float targetYaw = (float) (Mth.atan2(-dx, dz) * (180.0D / Math.PI));
            float targetPitch = (float) (Mth.atan2(-dy, Math.max(0.001D, horiz)) * (180.0D / Math.PI));

            float enterT = easeOutCubic((float) (now - camStartMs) / (float) CAMERA_BLEND_MS);
            Vec3 blendedPos = eyePos.lerp(targetPos, enterT);
            float blendedYaw = Mth.rotLerp(enterT, eyeYaw, targetYaw);
            float blendedPitch = Mth.lerp(enterT, eyePitch, targetPitch);
            float blendedFov = Mth.lerp(enterT, 0.0F, -2.0F);

            lastCamPos = blendedPos;
            lastCamYaw = blendedYaw;
            lastCamPitch = blendedPitch;
            lastCamFovDelta = blendedFov;
            return new ReviveRitualClientManager.CameraPose(blendedPos, blendedYaw, blendedPitch, blendedFov);
        }

        if (lastCamPos != null && camEndMs > 0L) {
            long sinceEnd = now - camEndMs;
            if (sinceEnd >= 0L && sinceEnd < CAMERA_BLEND_MS) {
                float exitT = easeOutCubic((float) sinceEnd / (float) CAMERA_BLEND_MS);
                return new ReviveRitualClientManager.CameraPose(
                        lastCamPos.lerp(eyePos, exitT),
                        Mth.rotLerp(exitT, lastCamYaw, eyeYaw),
                        Mth.lerp(exitT, lastCamPitch, eyePitch),
                        Mth.lerp(exitT, lastCamFovDelta, 0.0F)
                );
            }
            lastCamPos = null;
        }
        return null;
    }

    private static float easeOutCubic(float t) {
        float u = 1.0F - Mth.clamp(t, 0.0F, 1.0F);
        return 1.0F - u * u * u;
    }
}
