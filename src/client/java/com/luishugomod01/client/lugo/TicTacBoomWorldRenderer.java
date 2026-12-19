package com.luishugomod01.client.lugo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.luishugomod01.network.TicTacBoomSyncPayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TicTacBoomWorldRenderer {

    private static final int FULL_BRIGHT = 15728880;
    private static final int BODY_LIGHT = 14680288;
    private static final float BASE_SCALE = 3.2F;
    private static final float BB_UNIT = 1.0F / 16.0F;
    private static final float BASE_RADIUS = 12.5F * BB_UNIT * BASE_SCALE;

    private static final Identifier MODEL_ID = Identifier.fromNamespaceAndPath("ruleta_hardcore", "models/lugo/tic_tac_boom_bomba.bbmodel");
    private static final Identifier BASE_TEX = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/tic_tac_boom_bomba.png");
    private static final Identifier EYES_TEX = Identifier.fromNamespaceAndPath("ruleta_hardcore", "textures/entity/tic_tac_boom_bomba_ojos.png");
    private static final Identifier WHITE_TEX = Identifier.withDefaultNamespace("textures/block/white_concrete.png");

    private static final int[] CONSOLE_COLORS = new int[] { 0xE53935, 0x29B6F6, 0xF5F7FA, 0x66BB6A, 0xAB47BC };
    private static final int[] DETONADOR_X = new int[] { -4, -2, 0, 2, 4 };

    private enum FaceDir {
        NORTH("north", 0.0F, 0.0F, -1.0F),
        EAST("east", 1.0F, 0.0F, 0.0F),
        SOUTH("south", 0.0F, 0.0F, 1.0F),
        WEST("west", -1.0F, 0.0F, 0.0F),
        UP("up", 0.0F, 1.0F, 0.0F),
        DOWN("down", 0.0F, -1.0F, 0.0F);

        final String key;
        final float nx, ny, nz;

        FaceDir(String key, float nx, float ny, float nz) {
            this.key = key;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }
    }

    private record CubeData(String name, float[] from, float[] to, float[] origin, float[] rotation, Map<FaceDir, float[]> uvs) {
    }

    private static final class BoneNode {
        final String name;
        final float[] origin;
        final float[] rotation;
        final List<CubeData> cubes = new ArrayList<>();
        final List<BoneNode> children = new ArrayList<>();

        BoneNode(String name, float[] origin, float[] rotation) {
            this.name = name;
            this.origin = origin;
            this.rotation = rotation;
        }
    }

    private static List<BoneNode> cachedRoots = null;
    private static boolean loadAttempted = false;

    private TicTacBoomWorldRenderer() {
    }

    private static void ensureLoaded() {
        if (loadAttempted) {
            return;
        }
        loadAttempted = true;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        Optional<Resource> resOpt = mc.getResourceManager().getResource(MODEL_ID);
        if (resOpt.isEmpty()) {
            return;
        }
        try (InputStreamReader reader = new InputStreamReader(resOpt.get().open(), StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            float tw = 64.0F;
            float th = 64.0F;
            if (root.has("resolution") && root.get("resolution").isJsonObject()) {
                JsonObject res = root.getAsJsonObject("resolution");
                if (res.has("width")) {
                    tw = Math.max(1.0F, res.get("width").getAsFloat());
                }
                if (res.has("height")) {
                    th = Math.max(1.0F, res.get("height").getAsFloat());
                }
            }
            Map<String, CubeData> cubes = new HashMap<>();
            if (root.has("elements") && root.get("elements").isJsonArray()) {
                for (JsonElement el : root.getAsJsonArray("elements")) {
                    if (!el.isJsonObject()) {
                        continue;
                    }
                    JsonObject obj = el.getAsJsonObject();
                    String uuid = obj.get("uuid").getAsString();
                    String name = obj.has("name") ? obj.get("name").getAsString() : "";
                    float[] from = readVec3(obj, "from");
                    float[] to = readVec3(obj, "to");
                    float[] origin = readVec3(obj, "origin");
                    float[] rot = readVec3(obj, "rotation");
                    Map<FaceDir, float[]> uvs = new EnumMap<>(FaceDir.class);
                    if (obj.has("faces") && obj.get("faces").isJsonObject()) {
                        JsonObject fo = obj.getAsJsonObject("faces");
                        for (FaceDir dir : FaceDir.values()) {
                            if (fo.has(dir.key) && fo.get(dir.key).isJsonObject()) {
                                JsonArray uv = fo.getAsJsonObject(dir.key).getAsJsonArray("uv");
                                if (uv != null && uv.size() >= 4) {
                                    uvs.put(dir, new float[] {
                                            uv.get(0).getAsFloat() / tw,
                                            uv.get(1).getAsFloat() / th,
                                            uv.get(2).getAsFloat() / tw,
                                            uv.get(3).getAsFloat() / th
                                    });
                                }
                            }
                        }
                    }
                    cubes.put(uuid, new CubeData(name, from, to, origin, rot, uvs));
                }
            }
            List<BoneNode> roots = new ArrayList<>();
            if (root.has("outliner") && root.get("outliner").isJsonArray()) {
                for (JsonElement el : root.getAsJsonArray("outliner")) {
                    if (el.isJsonObject()) {
                        roots.add(parseBone(el.getAsJsonObject(), cubes));
                    }
                }
            }
            cachedRoots = roots;
        } catch (Exception ignored) {
            cachedRoots = null;
        }
    }

    private static BoneNode parseBone(JsonObject obj, Map<String, CubeData> cubes) {
        String name = obj.has("name") ? obj.get("name").getAsString() : "";
        BoneNode node = new BoneNode(name, readVec3(obj, "origin"), readVec3(obj, "rotation"));
        if (obj.has("children") && obj.get("children").isJsonArray()) {
            for (JsonElement child : obj.getAsJsonArray("children")) {
                if (child.isJsonPrimitive()) {
                    CubeData cd = cubes.get(child.getAsString());
                    if (cd != null) {
                        node.cubes.add(cd);
                    }
                } else if (child.isJsonObject()) {
                    node.children.add(parseBone(child.getAsJsonObject(), cubes));
                }
            }
        }
        return node;
    }

    private static float[] readVec3(JsonObject obj, String key) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return new float[] { 0.0F, 0.0F, 0.0F };
        }
        JsonArray arr = obj.getAsJsonArray(key);
        return new float[] {
                arr.size() > 0 ? arr.get(0).getAsFloat() : 0.0F,
                arr.size() > 1 ? arr.get(1).getAsFloat() : 0.0F,
                arr.size() > 2 ? arr.get(2).getAsFloat() : 0.0F
        };
    }

    public static void submit(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        TicTacBoomSyncPayload p = TicTacBoomClientManager.getPayload();
        if (p == null || !p.active()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.level == null) {
            return;
        }
        String currentDim = mc.level.dimension().identifier().toString();
        if (!currentDim.equals(p.dimensionId())) {
            return;
        }

        Vec3 camPos = cameraState.pos;
        double dx = p.bombX() - camPos.x;
        double dy = p.bombY() - camPos.y;
        double dz = p.bombZ() - camPos.z;
        if (dx * dx + dz * dz > 160.0D * 160.0D) {
            return;
        }

        long elapsed = TicTacBoomClientManager.getElapsedMs();
        float progress = TicTacBoomClientManager.getProgress();
        int estado = p.estado();

        if (estado == TicTacBoomSyncPayload.ESTADO_CHISPA_CABLE) {
            renderSparkArc(poseStack, collector, p, camPos, progress, elapsed);
        }

        renderConsolasVoxel(poseStack, collector, p, camPos, elapsed);

        if (estado == TicTacBoomSyncPayload.ESTADO_DETONACION) {
            renderDetonationVoxel(poseStack, collector, dx, dy, dz, elapsed);
            return;
        }

        ensureLoaded();
        if (cachedRoots == null || cachedRoots.isEmpty()) {
            return;
        }

        float scaleX = 1.0F;
        float scaleY = 1.0F;
        float scaleZ = 1.0F;
        float dropOffset = 0.0F;
        float jitterX = 0.0F;
        float jitterY = 0.0F;
        float jitterZ = 0.0F;
        boolean whiteFlash = false;
        boolean magmaFlash = false;
        float browDeg = 14.0F;
        float stacheDeg = 0.0F;
        float keySpinDeg = (elapsed * 0.06F) % 360.0F;
        float fuseSwayDeg = Mth.sin(elapsed * 0.005F) * 5.0F;
        int eyeRgb = 0xFFCC44;
        int tintRgb = 0xFFFFFF;

        switch (estado) {
            case TicTacBoomSyncPayload.ESTADO_IDLE -> {
                float breath = Mth.sin(elapsed * 0.0038F) * 0.028F;
                scaleX = 1.0F + breath;
                scaleZ = 1.0F + breath;
                scaleY = 1.0F - breath * 0.75F;
                stacheDeg = Mth.sin(elapsed * 0.0048F) * 4.0F;
            }
            case TicTacBoomSyncPayload.ESTADO_CHISPA_CABLE -> {
                float breath = Mth.sin(elapsed * 0.012F) * 0.032F;
                scaleX = 1.0F + breath;
                scaleZ = 1.0F + breath;
                scaleY = 1.0F - breath * 0.6F;
                eyeRgb = 0xFFE680;
                browDeg = 20.0F;
                stacheDeg = Mth.sin(elapsed * 0.032F) * 4.5F;
                keySpinDeg = (elapsed * 0.14F) % 360.0F;
            }
            case TicTacBoomSyncPayload.ESTADO_PAUSA_MORTAL -> {
                float pulse = 0.0F;
                if (elapsed >= 160L && elapsed <= 320L) {
                    pulse = 0.045F * (1.0F - Math.abs(elapsed - 240L) / 80.0F);
                } else if (elapsed >= 680L && elapsed <= 840L) {
                    pulse = 0.05F * (1.0F - Math.abs(elapsed - 760L) / 80.0F);
                }
                scaleX = 1.0F + pulse;
                scaleY = 1.0F + pulse;
                scaleZ = 1.0F + pulse;
                eyeRgb = 0xFFA726;
                browDeg = 26.0F;
                stacheDeg = Mth.sin(elapsed * 0.042F) * 3.5F + pulse * 140.0F;
                keySpinDeg = 0.0F;
                fuseSwayDeg = 0.0F;
            }
            case TicTacBoomSyncPayload.ESTADO_FAKEOUT_SEGURO -> {
                float s = Mth.lerp(TicTacBoomClientManager.easeOutCubic(progress), 1.0F, 1.10F);
                scaleX = s;
                scaleY = s;
                scaleZ = s;
                eyeRgb = 0xFF7043;
                browDeg = 28.0F;
                stacheDeg = Mth.lerp(progress, 0.0F, 12.0F);
                keySpinDeg = (elapsed * 0.25F) % 360.0F;
            }
            case TicTacBoomSyncPayload.ESTADO_SEGURO -> {
                float settle = TicTacBoomClientManager.easeOutBack(Math.min(1.0F, progress * 3.0F));
                float s = Mth.lerp(settle, 1.08F, 1.0F);
                scaleX = s;
                scaleY = 1.0F / s;
                scaleZ = s;
                eyeRgb = 0x2EE66B;
                browDeg = -8.0F;
                stacheDeg = Mth.lerp(TicTacBoomClientManager.easeOutCubic(Math.min(1.0F, progress * 2.2F)), 14.0F, 8.0F);
                renderSteamJets(poseStack, collector, dx, dy, dz, p.bombFacingYaw(), progress);
            }
            case TicTacBoomSyncPayload.ESTADO_SOBRECARGA -> {
                int durMs = Math.max(1, p.duracionEstadoMs());
                long remainMs = Math.max(0L, durMs - elapsed);
                boolean hitstop = remainMs <= 150L;
                float s = hitstop ? 1.35F : Mth.lerp(progress * progress, 1.0F, 1.35F);
                scaleX = s;
                scaleY = s;
                scaleZ = s;
                eyeRgb = 0xFF2222;
                browDeg = 34.0F;
                stacheDeg = hitstop ? 22.0F : Mth.sin(elapsed * (0.045F + 0.035F * progress)) * (16.0F + 6.0F * progress);
                keySpinDeg = (elapsed * (0.45F + 1.15F * progress)) % 360.0F;
                if (!hitstop) {
                    float vib = 0.022F + 0.085F * progress;
                    double nt = System.nanoTime() * 0.00000009D;
                    jitterX = (float) Math.sin(nt * 37.0D) * vib;
                    jitterY = (float) Math.cos(nt * 43.0D) * vib * 0.55F;
                    jitterZ = (float) Math.sin(nt * 31.0D) * vib;
                }
                if (hitstop) {
                    whiteFlash = true;
                    tintRgb = 0xFFF6D6;
                } else if (remainMs <= 900L) {
                    long period = remainMs <= 350L ? 55L : 110L;
                    boolean w = ((elapsed / period) % 2L) == 0L;
                    whiteFlash = w;
                    magmaFlash = !w;
                    tintRgb = w ? 0xFFF6D6 : 0xFF4B36;
                } else {
                    magmaFlash = ((elapsed / 180L) % 2L) == 0L;
                    tintRgb = magmaFlash ? 0xFF7A5E : 0xFFFFFF;
                }
                renderElectricArcs(poseStack, collector, dx + jitterX, dy + (s - 1.0F) * BASE_RADIUS + jitterY, dz + jitterZ, BASE_RADIUS * s, elapsed);
            }
            case TicTacBoomSyncPayload.ESTADO_RECONSTRUYENDO -> {
                float eased = TicTacBoomClientManager.easeOutBack(progress);
                float s = Math.max(0.01F, eased);
                scaleX = s;
                scaleY = s;
                scaleZ = s;
                dropOffset = (1.0F - TicTacBoomClientManager.easeOutCubic(progress)) * 4.5F;
            }
            default -> {
            }
        }

        float tr = ((tintRgb >> 16) & 0xFF) / 255.0F;
        float tg = ((tintRgb >> 8) & 0xFF) / 255.0F;
        float tb = (tintRgb & 0xFF) / 255.0F;
        float er = ((eyeRgb >> 16) & 0xFF) / 255.0F;
        float eg = ((eyeRgb >> 8) & 0xFF) / 255.0F;
        float eb = (eyeRgb & 0xFF) / 255.0F;
        int light = (whiteFlash || magmaFlash) ? FULL_BRIGHT : BODY_LIGHT;
        float inflateLift = (scaleY - 1.0F) * BASE_RADIUS;

        poseStack.pushPose();
        poseStack.translate(dx + jitterX, dy + dropOffset + inflateLift + jitterY, dz + jitterZ);
        poseStack.rotateDegrees(Axis.YP, -p.bombFacingYaw());
        poseStack.scale(scaleX * BASE_SCALE, scaleY * BASE_SCALE, scaleZ * BASE_SCALE);

        for (BoneNode root : cachedRoots) {
            renderBone(poseStack, collector, root, BASE_TEX, tr, tg, tb, light, keySpinDeg, browDeg, stacheDeg, fuseSwayDeg, false, 1.0F, 1.0F, 1.0F);
        }
        if (whiteFlash) {
            for (BoneNode root : cachedRoots) {
                renderBone(poseStack, collector, root, EYES_TEX, 1.0F, 0.96F, 0.84F, FULL_BRIGHT, keySpinDeg, browDeg, stacheDeg, fuseSwayDeg, true, 1.0F, 0.96F, 0.84F);
            }
        } else {
            for (BoneNode root : cachedRoots) {
                renderBone(poseStack, collector, root, EYES_TEX, er, eg, eb, FULL_BRIGHT, keySpinDeg, browDeg, stacheDeg, fuseSwayDeg, true, er, eg, eb);
            }
        }

        float sparkPulse = 0.08F + 0.03F * Mth.sin(elapsed * 0.038F);
        poseStack.pushPose();
        poseStack.translate(0.21F, 1.14F, 0.0F);
        poseStack.rotateDegrees(Axis.ZP, fuseSwayDeg * 0.35F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            drawGlowBox(vc, mat, -sparkPulse, -sparkPulse, -sparkPulse, sparkPulse, sparkPulse, sparkPulse, 1.0F, 0.78F, 0.18F, 0.92F);
            float core = sparkPulse * 0.50F;
            drawGlowBox(vc, mat, -core, -core, -core, core, core, core, 1.0F, 1.0F, 0.92F, 1.0F);
        });
        poseStack.popPose();

        poseStack.popPose();
    }

    private static void renderBone(
            PoseStack poseStack,
            SubmitNodeCollector collector,
            BoneNode bone,
            Identifier tex,
            float cr, float cg, float cb,
            int light,
            float keySpinDeg,
            float browDeg,
            float stacheDeg,
            float fuseSwayDeg,
            boolean eyesOnly,
            float er, float eg, float eb
    ) {
        poseStack.pushPose();
        poseStack.translate(bone.origin[0] * BB_UNIT, bone.origin[1] * BB_UNIT, bone.origin[2] * BB_UNIT);

        if ("llave_cuerda".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, keySpinDeg);
        } else if ("ceja_izq".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, -browDeg);
        } else if ("ceja_der".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, browDeg);
        } else if ("bigote_izq".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, -stacheDeg);
        } else if ("bigote_der".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, stacheDeg);
        } else if ("collar_y_mecha".equals(bone.name)) {
            poseStack.rotateDegrees(Axis.ZP, fuseSwayDeg * 0.35F);
        }

        poseStack.translate(-bone.origin[0] * BB_UNIT, -bone.origin[1] * BB_UNIT, -bone.origin[2] * BB_UNIT);

        if (!bone.cubes.isEmpty()) {
            List<CubeData> toDraw = new ArrayList<>();
            for (CubeData cube : bone.cubes) {
                boolean isEye = cube.name.startsWith("ojo_");
                if (eyesOnly == isEye || (!eyesOnly && !isEye)) {
                    toDraw.add(cube);
                }
            }
            if (!toDraw.isEmpty()) {
                float fr = eyesOnly ? er : cr;
                float fg = eyesOnly ? eg : cg;
                float fb = eyesOnly ? eb : cb;
                collector.submitCustomGeometry(poseStack, eyesOnly ? RenderTypes.eyes(tex) : RenderTypes.entitySolid(tex), (pose, vc) -> {
                    for (CubeData cube : toDraw) {
                        PoseStack.Pose local = pose;
                        drawCubeWithUv(vc, local.pose(), cube, fr, fg, fb, light);
                    }
                });
            }
        }

        for (BoneNode child : bone.children) {
            renderBone(poseStack, collector, child, tex, cr, cg, cb, light, keySpinDeg, browDeg, stacheDeg, fuseSwayDeg, eyesOnly, er, eg, eb);
        }
        poseStack.popPose();
    }

    private static void drawCubeWithUv(VertexConsumer vc, Matrix4f mat, CubeData c, float cr, float cg, float cb, int light) {
        float x0 = c.from[0] * BB_UNIT;
        float y0 = c.from[1] * BB_UNIT;
        float z0 = c.from[2] * BB_UNIT;
        float x1 = c.to[0] * BB_UNIT;
        float y1 = c.to[1] * BB_UNIT;
        float z1 = c.to[2] * BB_UNIT;

        float[] nUv = c.uvs.getOrDefault(FaceDir.NORTH, new float[] { 0, 0, 1, 1 });
        float[] sUv = c.uvs.getOrDefault(FaceDir.SOUTH, new float[] { 0, 0, 1, 1 });
        float[] wUv = c.uvs.getOrDefault(FaceDir.WEST, new float[] { 0, 0, 1, 1 });
        float[] eUv = c.uvs.getOrDefault(FaceDir.EAST, new float[] { 0, 0, 1, 1 });
        float[] uUv = c.uvs.getOrDefault(FaceDir.UP, new float[] { 0, 0, 1, 1 });
        float[] dUv = c.uvs.getOrDefault(FaceDir.DOWN, new float[] { 0, 0, 1, 1 });

        drawTexturedQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0, 0, 1, sUv, cr, cg, cb, light);
        drawTexturedQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0, 0, -1, nUv, cr, cg, cb, light);
        drawTexturedQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1, 0, 0, wUv, cr * 0.90F, cg * 0.90F, cb * 0.90F, light);
        drawTexturedQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1, 0, 0, eUv, cr * 0.90F, cg * 0.90F, cb * 0.90F, light);
        drawTexturedQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, uUv, Math.min(1.0F, cr * 1.12F), Math.min(1.0F, cg * 1.12F), Math.min(1.0F, cb * 1.12F), light);
        drawTexturedQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, dUv, cr * 0.78F, cg * 0.78F, cb * 0.78F, light);
    }

    private static void drawTexturedQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            float[] uv,
            float cr, float cg, float cb,
            int light
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(cr, cg, cb, 1.0F).setUv(uv[0], uv[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(cr, cg, cb, 1.0F).setUv(uv[2], uv[3]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x2, y2, z2).setColor(cr, cg, cb, 1.0F).setUv(uv[2], uv[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x3, y3, z3).setColor(cr, cg, cb, 1.0F).setUv(uv[0], uv[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }

    private static void renderConsolasVoxel(PoseStack poseStack, SubmitNodeCollector collector, TicTacBoomSyncPayload p, Vec3 camPos, long elapsed) {
        double baseY = p.bombY() - 3.2D;
        double consZ = p.bombZ() + 6.5D;
        int mask = p.consolasMask();
        int hover = p.hoverIndex();

        for (int i = 0; i < 5; i++) {
            boolean activa = (mask & (1 << i)) != 0;
            boolean esHover = hover == i && activa && p.estado() == TicTacBoomSyncPayload.ESTADO_IDLE;
            double cx = p.bombX() + DETONADOR_X[i] - camPos.x;
            double cy = baseY - camPos.y;
            double cz = consZ - camPos.z;
            int rgb = activa ? CONSOLE_COLORS[i] : 0x4E535E;
            float cr = ((rgb >> 16) & 0xFF) / 255.0F;
            float cg = ((rgb >> 8) & 0xFF) / 255.0F;
            float cb = (rgb & 0xFF) / 255.0F;
            float hoverLift = esHover ? (0.08F + 0.025F * Mth.sin(elapsed * 0.012F)) : 0.0F;

            poseStack.pushPose();
            poseStack.translate(cx, cy, cz);
            collector.submitCustomGeometry(poseStack, RenderTypes.entitySolid(WHITE_TEX), (pose, vc) -> {
                Matrix4f mat = pose.pose();
                drawShadedBox(vc, mat, -0.44F, 0.0F, -0.44F, 0.44F, 0.07F, 0.44F, 0.24F, 0.26F, 0.31F, BODY_LIGHT);
                if (activa) {
                    drawShadedBox(vc, mat, -0.09F, 0.07F, -0.09F, 0.09F, 0.38F + hoverLift, 0.09F, 0.56F, 0.60F, 0.66F, BODY_LIGHT);
                    drawShadedBox(vc, mat, -0.36F, 0.36F + hoverLift, -0.15F, 0.36F, 0.56F + hoverLift, 0.15F, cr, cg, cb, BODY_LIGHT);
                } else {
                    drawShadedBox(vc, mat, -0.34F, 0.07F, -0.14F, 0.34F, 0.14F, 0.14F, cr, cg, cb, BODY_LIGHT);
                }
            });
            if (esHover) {
                float pulse = 0.52F + 0.04F * Mth.sin(elapsed * 0.014F);
                collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                    Matrix4f mat = pose.pose();
                    drawSquareFrame(vc, mat, pulse, pulse + 0.09F, 0.09F, cr, cg, cb, 0.96F);
                    drawSquareFrame(vc, mat, pulse + 0.02F, pulse + 0.07F, 0.10F, 1.0F, 1.0F, 1.0F, 0.72F);
                });
            }
            poseStack.popPose();
        }
    }

    private static void renderSparkArc(PoseStack poseStack, SubmitNodeCollector collector, TicTacBoomSyncPayload p, Vec3 camPos, float progress, long elapsed) {
        int rgb = p.colorActivoRgb();
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;

        Vec3 start = new Vec3(p.cableStartX() - camPos.x, p.cableStartY() - camPos.y, p.cableStartZ() - camPos.z);
        double radYaw = Math.toRadians(p.bombFacingYaw());
        Vec3 end = new Vec3(
                (p.bombX() - Math.sin(radYaw) * (BASE_RADIUS * 0.85D)) - camPos.x,
                (p.bombY() - 0.1D) - camPos.y,
                (p.bombZ() + Math.cos(radYaw) * (BASE_RADIUS * 0.85D)) - camPos.z
        );
        Vec3 ctrl = new Vec3((start.x + end.x) * 0.5D, Math.max(start.y, end.y) + 2.6D, (start.z + end.z) * 0.5D);

        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int steps = 20;
            for (int i = 0; i < steps; i++) {
                float t0 = (float) i / (float) steps;
                float t1 = (float) (i + 1) / (float) steps;
                if (t0 > progress) {
                    break;
                }
                float ct1 = Math.min(t1, progress);
                Vec3 a = evalQuadBezier(start, ctrl, end, t0);
                Vec3 c = evalQuadBezier(start, ctrl, end, ct1);
                float trailAlpha = Mth.clamp(1.0F - (progress - t0) * 1.4F, 0.12F, 0.95F);
                drawBeam(vc, mat, a, c, 0.14F, r, g, b, trailAlpha);
            }
            Vec3 head = evalQuadBezier(start, ctrl, end, progress);
            float hs = 0.30F + 0.08F * Mth.sin(elapsed * 0.04F);
            drawGlowBox(vc, mat, (float) head.x - hs, (float) head.y - hs, (float) head.z - hs,
                    (float) head.x + hs, (float) head.y + hs, (float) head.z + hs, r, g, b, 0.95F);
            float cs = hs * 0.55F;
            drawGlowBox(vc, mat, (float) head.x - cs, (float) head.y - cs, (float) head.z - cs,
                    (float) head.x + cs, (float) head.y + cs, (float) head.z + cs, 1.0F, 1.0F, 0.95F, 1.0F);
        });
    }

    private static Vec3 evalQuadBezier(Vec3 p0, Vec3 p1, Vec3 p2, float t) {
        float u = 1.0F - t;
        return new Vec3(
                u * u * p0.x + 2.0F * u * t * p1.x + t * t * p2.x,
                u * u * p0.y + 2.0F * u * t * p1.y + t * t * p2.y,
                u * u * p0.z + 2.0F * u * t * p1.z + t * t * p2.z
        );
    }

    private static void renderSteamJets(PoseStack poseStack, SubmitNodeCollector collector, double dx, double dy, double dz, float facingYaw, float progress) {
        float alpha = Mth.clamp(1.0F - progress * 1.15F, 0.0F, 0.78F);
        if (alpha <= 0.01F) {
            return;
        }
        float spread = Mth.lerp(TicTacBoomClientManager.easeOutCubic(progress), 2.1F, 4.8F);
        float size = Mth.lerp(progress, 0.25F, 0.65F);
        poseStack.pushPose();
        poseStack.translate(dx, dy + 0.35F, dz);
        poseStack.rotateDegrees(Axis.YP, -facingYaw);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            for (int k = 0; k < 3; k++) {
                float dist = spread + k * 0.55F;
                float s = size * (1.0F - k * 0.18F);
                drawGlowBox(vc, mat, -dist - s, -s, -s, -dist + s, s, s, 0.92F, 0.99F, 0.95F, alpha);
                drawGlowBox(vc, mat, dist - s, -s, -s, dist + s, s, s, 0.92F, 0.99F, 0.95F, alpha);
            }
        });
        poseStack.popPose();
    }

    private static void renderElectricArcs(PoseStack poseStack, SubmitNodeCollector collector, double dx, double dy, double dz, float radius, long elapsed) {
        poseStack.pushPose();
        poseStack.translate(dx, dy, dz);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int arcs = 4;
            int segs = 10;
            for (int a = 0; a < arcs; a++) {
                float baseAngle = (float) (elapsed * 0.0065F + a * (Math.PI * 2.0D / arcs));
                Vec3 prev = null;
                for (int s = 0; s <= segs; s++) {
                    float f = (float) s / (float) segs;
                    float theta = baseAngle + f * 1.45F;
                    float phi = (f - 0.5F) * 2.2F;
                    float jitter = s == 0 || s == segs ? 0.0F : Mth.sin(elapsed * 0.12F + a * 9.0F + s * 17.0F) * 0.42F;
                    float rr = radius + 0.25F + jitter;
                    Vec3 cur = new Vec3(Mth.cos(theta) * Mth.cos(phi) * rr, Mth.sin(phi) * rr, Mth.sin(theta) * Mth.cos(phi) * rr);
                    if (prev != null) {
                        drawBeam(vc, mat, prev, cur, 0.06F, 0.35F, 0.90F, 1.0F, 0.92F);
                        drawBeam(vc, mat, prev, cur, 0.028F, 1.0F, 1.0F, 1.0F, 1.0F);
                    }
                    prev = cur;
                }
            }
        });
        poseStack.popPose();
    }

    private static void renderDetonationVoxel(PoseStack poseStack, SubmitNodeCollector collector, double dx, double dy, double dz, long elapsed) {
        if (elapsed > 920L) {
            return;
        }
        float sec = elapsed / 1000.0F;

        poseStack.pushPose();
        poseStack.translate(dx, dy, dz);

        if (elapsed <= 200L) {
            float ft = elapsed / 200.0F;
            float fs = Mth.lerp(ft, 1.8F, 3.6F);
            float fa = 1.0F - ft * ft;
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                drawGlowBox(vc, pose.pose(), -fs, -fs, -fs, fs, fs, fs, 1.0F, 0.96F, 0.80F, fa * 0.92F);
            });
        }

        if (elapsed <= 520L) {
            float rt = elapsed / 520.0F;
            float re = TicTacBoomClientManager.easeOutCubic(rt);
            float rIn = Mth.lerp(re, 1.2F, 9.8F);
            float rOut = rIn + 0.65F;
            float ra = Mth.clamp(1.0F - rt * rt, 0.0F, 0.92F);

            poseStack.pushPose();
            poseStack.translate(0.0F, -1.6F, 0.0F);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                drawHorizRing(vc, pose.pose(), rIn, rOut, 28, 1.0F, 0.82F, 0.35F, ra);
            });
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.rotateDegrees(Axis.ZP, 32.0F);
            poseStack.rotateDegrees(Axis.YP, 24.0F);
            collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
                drawHorizRing(vc, pose.pose(), rIn * 0.78F, rIn * 0.78F + 0.48F, 24, 1.0F, 0.46F, 0.18F, ra * 0.85F);
            });
            poseStack.popPose();
        }

        float debrisFade = Mth.clamp(1.0F - (sec / 0.92F), 0.0F, 1.0F);
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, vc) -> {
            Matrix4f mat = pose.pose();
            int count = 16;
            for (int i = 0; i < count; i++) {
                float angle = (float) (i * (Math.PI * 2.0D / count) + (i % 3) * 0.18F);
                float speedH = 6.5F + (i % 4) * 2.1F;
                float speedV = 4.2F + (i % 3) * 2.4F;
                float px = Mth.cos(angle) * speedH * sec;
                float pz = Mth.sin(angle) * speedH * sec;
                float py = speedV * sec - 9.8F * sec * sec;
                float s = (0.28F + (i % 3) * 0.08F) * (0.45F + 0.55F * debrisFade);
                boolean hot = (i & 1) == 0;
                float cr = hot ? 1.0F : 0.95F;
                float cg = hot ? 0.72F : 0.32F;
                float cb = hot ? 0.22F : 0.12F;
                drawGlowBox(vc, mat, px - s, py - s, pz - s, px + s, py + s, pz + s, cr, cg, cb, debrisFade);
            }
        });

        poseStack.popPose();
    }

    private static void drawShadedBox(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float cr, float cg, float cb,
            int light
    ) {
        float topR = Math.min(1.0F, cr * 1.18F), topG = Math.min(1.0F, cg * 1.18F), topB = Math.min(1.0F, cb * 1.18F);
        float sideR = cr * 0.88F, sideG = cg * 0.88F, sideB = cb * 0.88F;
        float botR = cr * 0.78F, botG = cg * 0.78F, botB = cb * 0.78F;

        drawSolidQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, 0.0F, 0.0F, 1.0F, cr, cg, cb, light);
        drawSolidQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, 0.0F, 0.0F, -1.0F, cr, cg, cb, light);
        drawSolidQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, -1.0F, 0.0F, 0.0F, sideR, sideG, sideB, light);
        drawSolidQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, 1.0F, 0.0F, 0.0F, sideR, sideG, sideB, light);
        drawSolidQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0.0F, 1.0F, 0.0F, topR, topG, topB, light);
        drawSolidQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0.0F, -1.0F, 0.0F, botR, botG, botB, light);
    }

    private static void drawSolidQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float nx, float ny, float nz,
            float cr, float cg, float cb,
            int light
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(cr, cg, cb, 1.0F).setUv(0.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x1, y1, z1).setColor(cr, cg, cb, 1.0F).setUv(1.0F, 0.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x2, y2, z2).setColor(cr, cg, cb, 1.0F).setUv(1.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(mat, x3, y3, z3).setColor(cr, cg, cb, 1.0F).setUv(0.0F, 1.0F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }

    private static void drawGlowBox(VertexConsumer vc, Matrix4f mat, float x0, float y0, float z0, float x1, float y1, float z1, float cr, float cg, float cb, float ca) {
        drawGlowQuad(vc, mat, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, cr, cg, cb, ca);
    }

    private static void drawGlowQuad(
            VertexConsumer vc, Matrix4f mat,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float cr, float cg, float cb, float ca
    ) {
        vc.addVertex(mat, x0, y0, z0).setColor(cr, cg, cb, ca);
        vc.addVertex(mat, x1, y1, z1).setColor(cr, cg, cb, ca);
        vc.addVertex(mat, x2, y2, z2).setColor(cr, cg, cb, ca);
        vc.addVertex(mat, x3, y3, z3).setColor(cr, cg, cb, ca);
    }

    private static void drawSquareFrame(VertexConsumer vc, Matrix4f mat, float inner, float outer, float y, float cr, float cg, float cb, float ca) {
        drawGlowQuad(vc, mat, -outer, y, -outer, outer, y, -outer, outer, y, -inner, -outer, y, -inner, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, -outer, y, inner, outer, y, inner, outer, y, outer, -outer, y, outer, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, -outer, y, -inner, -inner, y, -inner, -inner, y, inner, -outer, y, inner, cr, cg, cb, ca);
        drawGlowQuad(vc, mat, inner, y, -inner, outer, y, -inner, outer, y, inner, inner, y, inner, cr, cg, cb, ca);
    }

    private static void drawHorizRing(VertexConsumer vc, Matrix4f mat, float rIn, float rOut, int segs, float cr, float cg, float cb, float ca) {
        for (int i = 0; i < segs; i++) {
            float a0 = (float) (Math.PI * 2.0D * i / segs);
            float a1 = (float) (Math.PI * 2.0D * (i + 1) / segs);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0);
            float c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            drawGlowQuad(vc, mat, c0 * rIn, 0.0F, s0 * rIn, c0 * rOut, 0.0F, s0 * rOut, c1 * rOut, 0.0F, s1 * rOut, c1 * rIn, 0.0F, s1 * rIn, cr, cg, cb, ca);
            drawGlowQuad(vc, mat, c1 * rIn, 0.0F, s1 * rIn, c1 * rOut, 0.0F, s1 * rOut, c0 * rOut, 0.0F, s0 * rOut, c0 * rIn, 0.0F, s0 * rIn, cr, cg, cb, ca);
        }
    }

    private static void drawBeam(VertexConsumer vc, Matrix4f mat, Vec3 a, Vec3 b, float halfW, float cr, float cg, float cb, float ca) {
        Vector3f dir = new Vector3f((float) (b.x - a.x), (float) (b.y - a.y), (float) (b.z - a.z));
        if (dir.lengthSquared() < 1.0E-6F) {
            return;
        }
        dir.normalize();
        Vector3f up = Math.abs(dir.y) > 0.9F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
        Vector3f side = new Vector3f(dir).cross(up).normalize().mul(halfW);
        Vector3f perp = new Vector3f(dir).cross(side).normalize().mul(halfW);

        drawGlowQuad(vc, mat,
                (float) a.x - side.x, (float) a.y - side.y, (float) a.z - side.z,
                (float) a.x + side.x, (float) a.y + side.y, (float) a.z + side.z,
                (float) b.x + side.x, (float) b.y + side.y, (float) b.z + side.z,
                (float) b.x - side.x, (float) b.y - side.y, (float) b.z - side.z,
                cr, cg, cb, ca);
        drawGlowQuad(vc, mat,
                (float) a.x - perp.x, (float) a.y - perp.y, (float) a.z - perp.z,
                (float) a.x + perp.x, (float) a.y + perp.y, (float) a.z + perp.z,
                (float) b.x + perp.x, (float) b.y + perp.y, (float) b.z + perp.z,
                (float) b.x - perp.x, (float) b.y - perp.y, (float) b.z - perp.z,
                cr, cg, cb, ca);
    }
}
