package com.luishugomod01.client.lugo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class LugoBbModel {

    private static final Identifier MODEL_ID = Identifier.fromNamespaceAndPath("ruleta_hardcore", "models/lugo/lugo_chibi.bbmodel");
    private static final float CENTER_Y_BB = 0.0F;

    private enum FaceDir {
        NORTH("north", 0.0F, 0.0F, -1.0F),
        EAST("east", 1.0F, 0.0F, 0.0F),
        SOUTH("south", 0.0F, 0.0F, 1.0F),
        WEST("west", -1.0F, 0.0F, 0.0F),
        UP("up", 0.0F, -1.0F, 0.0F),
        DOWN("down", 0.0F, 1.0F, 0.0F);

        final String key;
        final float nx;
        final float ny;
        final float nz;

        FaceDir(String key, float nx, float ny, float nz) {
            this.key = key;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }
    }

    private record CubeData(
            float[] from,
            float[] to,
            float[] origin,
            float[] rotation,
            float inflate,
            boolean overlay,
            Map<FaceDir, float[]> faceUvs
    ) {
    }

    private static final class BoneNode {
        final String uuid;
        final String name;
        final float[] origin;
        final float[] rotation;
        final List<CubeData> cubes = new ArrayList<>();
        final List<BoneNode> children = new ArrayList<>();

        BoneNode(String uuid, String name, float[] origin, float[] rotation) {
            this.uuid = uuid;
            this.name = name;
            this.origin = origin;
            this.rotation = rotation;
        }
    }

    private record Keyframe(float time, float x, float y, float z, boolean smooth) {
    }

    private static final class BoneTrack {
        final List<Keyframe> position = new ArrayList<>();
        final List<Keyframe> rotation = new ArrayList<>();
        final List<Keyframe> scale = new ArrayList<>();
    }

    private final float texWidth;
    private final float texHeight;
    private final List<BoneNode> roots;
    private final float animLength;
    private final boolean animLoop;
    private final Map<String, BoneTrack> tracksByBoneUuid;
    private final Map<String, BoneTrack> tracksByBoneName;

    private LugoBbModel(
            float texWidth,
            float texHeight,
            List<BoneNode> roots,
            float animLength,
            boolean animLoop,
            Map<String, BoneTrack> tracksByBoneUuid,
            Map<String, BoneTrack> tracksByBoneName
    ) {
        this.texWidth = texWidth;
        this.texHeight = texHeight;
        this.roots = roots;
        this.animLength = animLength;
        this.animLoop = animLoop;
        this.tracksByBoneUuid = tracksByBoneUuid;
        this.tracksByBoneName = tracksByBoneName;
    }

    public static LugoBbModel load() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return null;
        }
        Optional<Resource> resOpt = mc.getResourceManager().getResource(MODEL_ID);
        if (resOpt.isEmpty()) {
            return null;
        }
        try (InputStreamReader reader = new InputStreamReader(resOpt.get().open(), StandardCharsets.UTF_8)) {
            JsonObject rootJson = JsonParser.parseReader(reader).getAsJsonObject();
            float texW = 64.0F;
            float texH = 64.0F;
            if (rootJson.has("resolution") && rootJson.get("resolution").isJsonObject()) {
                JsonObject res = rootJson.getAsJsonObject("resolution");
                if (res.has("width")) {
                    texW = Math.max(1.0F, res.get("width").getAsFloat());
                }
                if (res.has("height")) {
                    texH = Math.max(1.0F, res.get("height").getAsFloat());
                }
            }

            Map<String, CubeData> cubesByUuid = new HashMap<>();
            if (rootJson.has("elements") && rootJson.get("elements").isJsonArray()) {
                for (JsonElement elem : rootJson.getAsJsonArray("elements")) {
                    if (!elem.isJsonObject()) {
                        continue;
                    }
                    JsonObject obj = elem.getAsJsonObject();
                    if (!obj.has("uuid")) {
                        continue;
                    }
                    String uuid = obj.get("uuid").getAsString();
                    String cubeName = obj.has("name") ? obj.get("name").getAsString().toLowerCase() : "";
                    boolean overlay = cubeName.contains("hat") || cubeName.contains("jacket")
                            || cubeName.contains("sleeve") || cubeName.contains("overlay")
                            || cubeName.contains("pants");
                    float[] from = readVec3(obj, "from", 0.0F);
                    float[] to = readVec3(obj, "to", 0.0F);
                    float[] origin = readVec3(obj, "origin", 0.0F);
                    float[] rotation = readVec3(obj, "rotation", 0.0F);
                    float inflate = obj.has("inflate") ? obj.get("inflate").getAsFloat() : 0.0F;

                    Map<FaceDir, float[]> uvs = new EnumMap<>(FaceDir.class);
                    if (obj.has("faces") && obj.get("faces").isJsonObject()) {
                        JsonObject facesObj = obj.getAsJsonObject("faces");
                        for (FaceDir dir : FaceDir.values()) {
                            if (facesObj.has(dir.key) && facesObj.get(dir.key).isJsonObject()) {
                                JsonObject face = facesObj.getAsJsonObject(dir.key);
                                if (face.has("uv") && face.get("uv").isJsonArray()) {
                                    JsonArray uvArr = face.getAsJsonArray("uv");
                                    if (uvArr.size() >= 4) {
                                        uvs.put(dir, new float[] {
                                                uvArr.get(0).getAsFloat() / texW,
                                                uvArr.get(1).getAsFloat() / texH,
                                                uvArr.get(2).getAsFloat() / texW,
                                                uvArr.get(3).getAsFloat() / texH
                                        });
                                    }
                                }
                            }
                        }
                    }
                    cubesByUuid.put(uuid, new CubeData(from, to, origin, rotation, inflate, overlay, uvs));
                }
            }

            List<BoneNode> parsedRoots = new ArrayList<>();
            if (rootJson.has("outliner") && rootJson.get("outliner").isJsonArray()) {
                for (JsonElement item : rootJson.getAsJsonArray("outliner")) {
                    if (item.isJsonObject()) {
                        parsedRoots.add(parseBone(item.getAsJsonObject(), cubesByUuid));
                    }
                }
            }

            float length = 1.6F;
            boolean loop = true;
            Map<String, BoneTrack> byUuid = new HashMap<>();
            Map<String, BoneTrack> byName = new HashMap<>();

            if (rootJson.has("animations") && rootJson.get("animations").isJsonArray()) {
                JsonArray anims = rootJson.getAsJsonArray("animations");
                JsonObject chosen = null;
                for (JsonElement elem : anims) {
                    if (!elem.isJsonObject()) {
                        continue;
                    }
                    JsonObject obj = elem.getAsJsonObject();
                    if (chosen == null) {
                        chosen = obj;
                    }
                    if (obj.has("name") && "baile".equalsIgnoreCase(obj.get("name").getAsString())) {
                        chosen = obj;
                        break;
                    }
                }
                if (chosen != null) {
                    if (chosen.has("length")) {
                        length = Math.max(0.05F, chosen.get("length").getAsFloat());
                    }
                    if (chosen.has("loop")) {
                        String loopStr = chosen.get("loop").getAsString();
                        loop = "loop".equalsIgnoreCase(loopStr);
                    }
                    if (chosen.has("animators") && chosen.get("animators").isJsonObject()) {
                        JsonObject animators = chosen.getAsJsonObject("animators");
                        for (Map.Entry<String, JsonElement> entry : animators.entrySet()) {
                            if (!entry.getValue().isJsonObject()) {
                                continue;
                            }
                            JsonObject animObj = entry.getValue().getAsJsonObject();
                            BoneTrack track = new BoneTrack();
                            if (animObj.has("keyframes") && animObj.get("keyframes").isJsonArray()) {
                                for (JsonElement kfElem : animObj.getAsJsonArray("keyframes")) {
                                    if (!kfElem.isJsonObject()) {
                                        continue;
                                    }
                                    JsonObject kf = kfElem.getAsJsonObject();
                                    String ch = kf.has("channel") ? kf.get("channel").getAsString() : "";
                                    float time = kf.has("time") ? kf.get("time").getAsFloat() : 0.0F;
                                    boolean smooth = kf.has("interpolation") && !"linear".equalsIgnoreCase(kf.get("interpolation").getAsString());
                                    float[] vals = readDataPoint(kf, "scale".equals(ch) ? 1.0F : 0.0F);
                                    Keyframe parsedKf = new Keyframe(time, vals[0], vals[1], vals[2], smooth);
                                    if ("position".equals(ch)) {
                                        track.position.add(parsedKf);
                                    } else if ("rotation".equals(ch)) {
                                        track.rotation.add(parsedKf);
                                    } else if ("scale".equals(ch)) {
                                        track.scale.add(parsedKf);
                                    }
                                }
                            }
                            track.position.sort(Comparator.comparingDouble(Keyframe::time));
                            track.rotation.sort(Comparator.comparingDouble(Keyframe::time));
                            track.scale.sort(Comparator.comparingDouble(Keyframe::time));
                            byUuid.put(entry.getKey(), track);
                            if (animObj.has("name")) {
                                byName.put(animObj.get("name").getAsString(), track);
                            }
                        }
                    }
                }
            }

            return new LugoBbModel(texW, texH, parsedRoots, length, loop, byUuid, byName);
        } catch (Exception ignored) {
            return null;
        }
    }

    private static BoneNode parseBone(JsonObject obj, Map<String, CubeData> cubesByUuid) {
        String uuid = obj.has("uuid") ? obj.get("uuid").getAsString() : "";
        String name = obj.has("name") ? obj.get("name").getAsString() : "";
        float[] origin = readVec3(obj, "origin", 0.0F);
        float[] rotation = readVec3(obj, "rotation", 0.0F);
        BoneNode node = new BoneNode(uuid, name, origin, rotation);
        if (obj.has("children") && obj.get("children").isJsonArray()) {
            for (JsonElement child : obj.getAsJsonArray("children")) {
                if (child.isJsonPrimitive()) {
                    CubeData cube = cubesByUuid.get(child.getAsString());
                    if (cube != null) {
                        node.cubes.add(cube);
                    }
                } else if (child.isJsonObject()) {
                    node.children.add(parseBone(child.getAsJsonObject(), cubesByUuid));
                }
            }
        }
        return node;
    }

    private static float[] readVec3(JsonObject obj, String key, float def) {
        if (!obj.has(key) || !obj.get(key).isJsonArray()) {
            return new float[] { def, def, def };
        }
        JsonArray arr = obj.getAsJsonArray(key);
        return new float[] {
                arr.size() > 0 ? arr.get(0).getAsFloat() : def,
                arr.size() > 1 ? arr.get(1).getAsFloat() : def,
                arr.size() > 2 ? arr.get(2).getAsFloat() : def
        };
    }

    private static float[] readDataPoint(JsonObject kf, float def) {
        if (!kf.has("data_points") || !kf.get("data_points").isJsonArray()) {
            return new float[] { def, def, def };
        }
        JsonArray pts = kf.getAsJsonArray("data_points");
        if (pts.isEmpty()) {
            return new float[] { def, def, def };
        }
        JsonElement first = pts.get(0);
        if (first.isJsonObject()) {
            JsonObject p = first.getAsJsonObject();
            return new float[] {
                    p.has("x") ? p.get("x").getAsFloat() : def,
                    p.has("y") ? p.get("y").getAsFloat() : def,
                    p.has("z") ? p.get("z").getAsFloat() : def
            };
        }
        if (first.isJsonArray()) {
            JsonArray p = first.getAsJsonArray();
            return new float[] {
                    p.size() > 0 ? p.get(0).getAsFloat() : def,
                    p.size() > 1 ? p.get(1).getAsFloat() : def,
                    p.size() > 2 ? p.get(2).getAsFloat() : def
            };
        }
        return new float[] { def, def, def };
    }

    public void render(
            PoseStack.Pose basePose,
            VertexConsumer vc,
            float animTimeSec,
            int argbTint,
            int packedLight,
            int packedOverlay
    ) {
        render(basePose, vc, animTimeSec, argbTint, packedLight, packedOverlay, false);
    }

    public void render(
            PoseStack.Pose basePose,
            VertexConsumer vc,
            float animTimeSec,
            int argbTint,
            int packedLight,
            int packedOverlay,
            boolean innerOnly
    ) {
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(basePose.pose());
        poseStack.last().normal().set(basePose.normal());

        float time = animLength > 0.0F
                ? (animLoop ? ((animTimeSec % animLength) + animLength) % animLength : Mth.clamp(animTimeSec, 0.0F, animLength))
                : 0.0F;

        for (BoneNode root : roots) {
            renderBone(root, 0.0F, CENTER_Y_BB, 0.0F, poseStack, vc, time, animTimeSec, argbTint, packedLight, packedOverlay, innerOnly);
        }
    }

    private void renderBone(
            BoneNode bone,
            float parentOx,
            float parentOy,
            float parentOz,
            PoseStack poseStack,
            VertexConsumer vc,
            float time,
            float animTimeSec,
            int argbTint,
            int packedLight,
            int packedOverlay,
            boolean innerOnly
    ) {
        poseStack.pushPose();

        float dx = (bone.origin[0] - parentOx) / 16.0F;
        float dy = -(bone.origin[1] - parentOy) / 16.0F;
        float dz = (bone.origin[2] - parentOz) / 16.0F;
        poseStack.translate(dx, dy, dz);

        BoneTrack track = tracksByBoneUuid.get(bone.uuid);
        if (track == null) {
            track = tracksByBoneName.get(bone.name);
        }

        float[] animPos = sampleTrack(track != null ? track.position : null, time, 0.0F);
        float[] animRot = sampleTrack(track != null ? track.rotation : null, time, 0.0F);
        float[] animScale = sampleTrack(track != null ? track.scale : null, time, 1.0F);

        float beat = MomentoLugoAnuncioClientManager.getBeatForSeconds(animTimeSec);
        float beatPhase = beat * (float) Math.PI * 2.0F;
        float swayPhase = beat * (float) Math.PI;
        float nodWave = Mth.sin(beatPhase);
        float rawSway = Mth.sin(swayPhase);
        float snap = Math.signum(rawSway) * (float) Math.pow(Math.abs(rawSway), 0.65D);
        float hitRaw = Math.abs(Mth.sin(beat * (float) Math.PI));
        float bounce = (float) Math.pow(hitRaw, 0.62D);
        float beatFrac = beat - (float) Math.floor(beat);
        float beatPunch = (float) Math.pow(Math.max(0.0F, 1.0F - beatFrac * 2.2F), 2.0D);

        float procPosX = 0.0F;
        float procPosY = 0.0F;
        float procRotX = 0.0F;
        float procRotY = 0.0F;
        float procRotZ = 0.0F;
        float procScaleX = 1.0F;
        float procScaleY = 1.0F;

        if ("body".equals(bone.name) || "root".equals(bone.name)) {
            procPosX = -snap * 1.1F;
            procPosY = bounce * 1.8F;
            procRotX = 5.0F + nodWave * 12.0F;
            procRotY = 20.0F + snap * 7.0F;
            procRotZ = snap * 16.0F;
            float zoom = 1.0F + 0.08F * beatPunch;
            float stretch = (bounce - 0.5F) * 0.08F;
            procScaleX = zoom * (1.0F - stretch * 0.65F);
            procScaleY = zoom * (1.0F + stretch);
        } else if ("head".equals(bone.name)) {
            float headNod = Mth.sin(beatPhase - 0.24F);
            float headRaw = Mth.sin(swayPhase - 0.24F);
            float headSnap = Math.signum(headRaw) * (float) Math.pow(Math.abs(headRaw), 0.65D);
            procRotX = 3.0F + headNod * 13.5F;
            procRotY = headSnap * 8.0F;
            procRotZ = headSnap * 12.0F;
        } else if ("right_arm".equals(bone.name)) {
            procRotX = nodWave * 23.0F;
            procRotZ = snap * 10.0F + bounce * 6.0F;
        } else if ("right_forearm".equals(bone.name)) {
            float handNod = Mth.sin(beatPhase - 0.26F);
            procRotX = handNod * 11.0F;
            procRotZ = snap * 7.5F;
        } else if ("left_arm".equals(bone.name)) {
            procRotX = nodWave * 23.0F;
            procRotZ = snap * 10.0F - bounce * 6.0F;
        } else if ("left_forearm".equals(bone.name)) {
            float handNod = Mth.sin(beatPhase - 0.26F);
            procRotX = handNod * 11.0F;
            procRotZ = snap * 7.5F;
        }

        float px = animPos[0] + procPosX;
        float py = animPos[1] + procPosY;
        float pz = animPos[2];
        if (px != 0.0F || py != 0.0F || pz != 0.0F) {
            poseStack.translate(px / 16.0F, -py / 16.0F, pz / 16.0F);
        }

        float rx = bone.rotation[0] + animRot[0] + procRotX;
        float ry = bone.rotation[1] + animRot[1] + procRotY;
        float rz = bone.rotation[2] + animRot[2] + procRotZ;
        if (rz != 0.0F) {
            poseStack.rotateDegrees(Axis.ZP, -rz);
        }
        if (ry != 0.0F) {
            poseStack.rotateDegrees(Axis.YP, -ry);
        }
        if (rx != 0.0F) {
            poseStack.rotateDegrees(Axis.XP, -rx);
        }

        float sx = animScale[0] * procScaleX;
        float sy = animScale[1] * procScaleY;
        float sz = animScale[2] * procScaleX;
        if (sx != 1.0F || sy != 1.0F || sz != 1.0F) {
            poseStack.scale(sx, sy, sz);
        }

        for (CubeData cube : bone.cubes) {
            if (innerOnly && cube.overlay()) {
                continue;
            }
            renderCube(cube, bone.origin, poseStack, vc, argbTint, packedLight, packedOverlay);
        }

        for (BoneNode child : bone.children) {
            renderBone(child, bone.origin[0], bone.origin[1], bone.origin[2], poseStack, vc, time, animTimeSec, argbTint, packedLight, packedOverlay, innerOnly);
        }

        poseStack.popPose();
    }

    private static float[] sampleTrack(List<Keyframe> keyframes, float time, float def) {
        if (keyframes == null || keyframes.isEmpty()) {
            return new float[] { def, def, def };
        }
        if (keyframes.size() == 1 || time <= keyframes.get(0).time()) {
            Keyframe first = keyframes.get(0);
            return new float[] { first.x(), first.y(), first.z() };
        }
        Keyframe last = keyframes.get(keyframes.size() - 1);
        if (time >= last.time()) {
            return new float[] { last.x(), last.y(), last.z() };
        }
        for (int i = 0; i < keyframes.size() - 1; i++) {
            Keyframe a = keyframes.get(i);
            Keyframe b = keyframes.get(i + 1);
            if (time >= a.time() && time <= b.time()) {
                float span = b.time() - a.time();
                float rawT = span <= 1.0E-5F ? 0.0F : (time - a.time()) / span;
                float t = a.smooth() ? rawT * rawT * (3.0F - 2.0F * rawT) : rawT;
                return new float[] {
                        Mth.lerp(t, a.x(), b.x()),
                        Mth.lerp(t, a.y(), b.y()),
                        Mth.lerp(t, a.z(), b.z())
                };
            }
        }
        return new float[] { last.x(), last.y(), last.z() };
    }

    private void renderCube(
            CubeData cube,
            float[] boneOrigin,
            PoseStack poseStack,
            VertexConsumer vc,
            int argbTint,
            int packedLight,
            int packedOverlay
    ) {
        boolean hasRot = cube.rotation[0] != 0.0F || cube.rotation[1] != 0.0F || cube.rotation[2] != 0.0F;
        float refX = boneOrigin[0];
        float refY = boneOrigin[1];
        float refZ = boneOrigin[2];

        if (hasRot) {
            poseStack.pushPose();
            poseStack.translate(
                    (cube.origin[0] - boneOrigin[0]) / 16.0F,
                    -(cube.origin[1] - boneOrigin[1]) / 16.0F,
                    (cube.origin[2] - boneOrigin[2]) / 16.0F
            );
            if (cube.rotation[2] != 0.0F) {
                poseStack.rotateDegrees(Axis.ZP, -cube.rotation[2]);
            }
            if (cube.rotation[1] != 0.0F) {
                poseStack.rotateDegrees(Axis.YP, -cube.rotation[1]);
            }
            if (cube.rotation[0] != 0.0F) {
                poseStack.rotateDegrees(Axis.XP, -cube.rotation[0]);
            }
            refX = cube.origin[0];
            refY = cube.origin[1];
            refZ = cube.origin[2];
        }

        float x0 = (cube.from[0] - cube.inflate - refX) / 16.0F;
        float x1 = (cube.to[0] + cube.inflate - refX) / 16.0F;
        float yTop = -(cube.to[1] + cube.inflate - refY) / 16.0F;
        float yBot = -(cube.from[1] - cube.inflate - refY) / 16.0F;
        float z0 = (cube.from[2] - cube.inflate - refZ) / 16.0F;
        float z1 = (cube.to[2] + cube.inflate - refZ) / 16.0F;

        PoseStack.Pose pose = poseStack.last();

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.NORTH), argbTint, packedLight, packedOverlay,
                FaceDir.NORTH,
                x0, yTop, z0,
                x1, yTop, z0,
                x1, yBot, z0,
                x0, yBot, z0);

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.EAST), argbTint, packedLight, packedOverlay,
                FaceDir.EAST,
                x1, yTop, z0,
                x1, yTop, z1,
                x1, yBot, z1,
                x1, yBot, z0);

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.SOUTH), argbTint, packedLight, packedOverlay,
                FaceDir.SOUTH,
                x1, yTop, z1,
                x0, yTop, z1,
                x0, yBot, z1,
                x1, yBot, z1);

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.WEST), argbTint, packedLight, packedOverlay,
                FaceDir.WEST,
                x0, yTop, z1,
                x0, yTop, z0,
                x0, yBot, z0,
                x0, yBot, z1);

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.UP), argbTint, packedLight, packedOverlay,
                FaceDir.UP,
                x0, yTop, z1,
                x1, yTop, z1,
                x1, yTop, z0,
                x0, yTop, z0);

        emitFace(vc, pose, cube.faceUvs.get(FaceDir.DOWN), argbTint, packedLight, packedOverlay,
                FaceDir.DOWN,
                x0, yBot, z0,
                x1, yBot, z0,
                x1, yBot, z1,
                x0, yBot, z1);

        if (hasRot) {
            poseStack.popPose();
        }
    }

    private static void emitFace(
            VertexConsumer vc,
            PoseStack.Pose pose,
            float[] uv,
            int argbTint,
            int packedLight,
            int packedOverlay,
            FaceDir dir,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3
    ) {
        if (uv == null) {
            return;
        }
        float u0 = uv[0];
        float v0 = uv[1];
        float u1 = uv[2];
        float v1 = uv[3];
        float shade = switch (dir) {
            case NORTH -> 1.00F;
            case UP -> 0.98F;
            case EAST, WEST -> 0.94F;
            case SOUTH -> 0.92F;
            case DOWN -> 0.90F;
        };
        int a = (argbTint >>> 24) & 0xFF;
        int r = Math.round(((argbTint >>> 16) & 0xFF) * shade);
        int g = Math.round(((argbTint >>> 8) & 0xFF) * shade);
        int b = Math.round((argbTint & 0xFF) * shade);

        vc.addVertex(pose, x0, y0, z0).setColor(r, g, b, a).setUv(u0, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(pose, x1, y1, z1).setColor(r, g, b, a).setUv(u1, v0).setOverlay(packedOverlay).setLight(packedLight).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(pose, x2, y2, z2).setColor(r, g, b, a).setUv(u1, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0.0F, -1.0F, 0.0F);
        vc.addVertex(pose, x3, y3, z3).setColor(r, g, b, a).setUv(u0, v1).setOverlay(packedOverlay).setLight(packedLight).setNormal(0.0F, -1.0F, 0.0F);
    }
}
