package cn.aurorian.ers.api.hitbox;

import cn.aurorian.ers.util.GeoResourceCrypto;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.EasingType;
import software.bernie.geckolib.animation.keyframe.AnimationPoint;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.animation.keyframe.KeyframeStack;
import software.bernie.geckolib.loading.json.typeadapter.KeyFramesAdapter;
import software.bernie.geckolib.loading.math.MathParser;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.loading.math.value.Constant;
import software.bernie.geckolib.loading.object.BakedAnimations;

/** Samples named GeckoLib bones from packaged resources, independently of the renderer. */
public final class GeckoHitboxRig {
    private static final String ANIM_TIME = "ershitbox.anim_time";
    private static final String TURN = "ershitbox.turn";
    private static final String WATER_TURN = "ershitbox.water_turn";
    private static final String MOVE_TURN = "ershitbox.move_turn";
    private static final ThreadLocal<Queries> QUERIES = ThreadLocal.withInitial(() -> new Queries(0, 0, 0, 0));

    static {
        MathParser.setVariable(ANIM_TIME, () -> QUERIES.get().seconds());
        MathParser.setVariable(TURN, () -> QUERIES.get().turn());
        MathParser.setVariable(WATER_TURN, () -> QUERIES.get().waterTurn());
        MathParser.setVariable(MOVE_TURN, () -> QUERIES.get().moveTurn());
    }

    private final Map<String, Bone> bones;
    private final Map<String, Clip> clips;

    private GeckoHitboxRig(Map<String, Bone> bones, Map<String, Clip> clips) {
        this.bones = bones;
        this.clips = clips;
    }

    /** Resource paths are absolute classpath paths. Supports animation time and ERS turn variables. */
    public static GeckoHitboxRig load(Class<?> resourceOwner, String modelPath, String animationPath) throws IOException {
        JsonObject model = JsonParser.parseString(read(resourceOwner, modelPath)).getAsJsonObject()
                .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        Map<String, Bone> bones = new HashMap<>();
        for (JsonElement element : model.getAsJsonArray("bones")) {
            JsonObject json = element.getAsJsonObject();
            String name = json.get("name").getAsString();
            bones.put(name, new Bone(json.has("parent") ? json.get("parent").getAsString() : null,
                    modelPoint(vector(json, "pivot")), rotation(vector(json, "rotation")), cubeCorners(json)));
        }

        // Namespace the queries so an integrated server never changes the render thread's Molang values.
        String text = read(resourceOwner, animationPath)
                .replace("query.anim_time", ANIM_TIME).replace("q.anim_time", ANIM_TIME)
                .replace("v.turn", TURN).replace("v.w_turn", WATER_TURN).replace("v.move_turn", MOVE_TURN);
        JsonObject animations = JsonParser.parseString(text).getAsJsonObject().getAsJsonObject("animations");
        BakedAnimations baked = KeyFramesAdapter.GEO_GSON.fromJson(animations, BakedAnimations.class);
        Map<String, Clip> clips = new HashMap<>();
        for (String name : animations.keySet()) {
            Animation animation = baked.getAnimation(name);
            if (animation == null) continue;
            Map<String, BoneAnimation> channels = new HashMap<>();
            for (BoneAnimation channel : animation.boneAnimations()) channels.put(channel.boneName(), channel);
            clips.put(name, new Clip(animation.length(), channels));
        }
        return new GeckoHitboxRig(bones, clips);
    }

    private static String read(Class<?> owner, String path) throws IOException {
        try (InputStream stream = owner.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing hitbox resource " + path);
            return GeoResourceCrypto.decryptIfNeeded(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public double duration(String animation) {
        Clip clip = clips.get(animation);
        return clip == null ? 0 : clip.length();
    }

    /** Evaluate a base animation and an optional one-shot overlay, in ticks. */
    public Pose sample(String base, double baseTick, String overlay, double overlayTick, float overlayWeight,
            double turn, float scale, float yaw, float pitch) {
        return sample(base, baseTick, overlay, overlayTick, overlayWeight, turn, 0, 0,
                scale, yaw, pitch, 0, 0);
    }

    /** Sample with ERS turning variables and a renderer pitch pivot in unscaled model-space blocks. */
    public Pose sample(String base, double baseTick, String overlay, double overlayTick, float overlayWeight,
            double turn, double waterTurn, double moveTurn, float scale, float yaw, float pitch,
            float pitchPivotY, float pitchPivotZ) {
        Matrix4f root = new Matrix4f().rotateY((float) Math.toRadians(180 - yaw)).scale(scale)
                .translate(0, pitchPivotY, pitchPivotZ).rotateX((float) Math.toRadians(pitch))
                .translate(0, -pitchPivotY, -pitchPivotZ).translate(0, 0.01F, 0);
        return new Pose(frame(base, baseTick, true), frame(overlay, overlayTick, false), overlayWeight,
                new Queries(0, turn, waterTurn, moveTurn), root);
    }

    private Frame frame(String name, double tick, boolean loop) {
        Clip clip = name == null ? null : clips.get(name);
        if (clip == null) return new Frame(Map.of(), 0);
        double time = Math.max(0, tick);
        if (clip.length() > 0 && Double.isFinite(clip.length())) {
            time = loop ? time % clip.length() : Math.min(time, clip.length());
        }
        return new Frame(clip.channels(), time);
    }

    public final class Pose {
        private final Frame base;
        private final Frame overlay;
        private final float weight;
        private final Queries queries;
        private final Matrix4f root;
        private final Map<String, Matrix4f> transforms = new HashMap<>();

        private Pose(Frame base, Frame overlay, float weight, Queries queries, Matrix4f root) {
            this.base = base;
            this.overlay = overlay;
            this.weight = weight;
            this.queries = queries;
            this.root = root;
        }

        /** World-axis bounds relative to the entity position, from cubes attached to the named joints. */
        public AABB bounds(List<String> names) {
            Bounds result = new Bounds();
            Queries prior = QUERIES.get();
            try {
                for (String name : names) {
                    Bone bone = bones.get(name);
                    if (bone != null && bone.corners().length != 0) {
                        result.include(bone.corners(), transform(name));
                    }
                }
            } finally {
                QUERIES.set(prior);
            }
            return result.box();
        }

        /** Fits separate world-axis boxes to three slices of the selected model geometry. */
        List<AABB> slicedBounds(List<String> names, List<String> armorNames) {
            List<float[]> cornerGroups = new ArrayList<>();
            Bounds total = new Bounds();
            Queries prior = QUERIES.get();
            try {
                collectCorners(names, cornerGroups, total);
                if (total.box() == null) return List.of();
                collectCorners(armorNames, cornerGroups, total);
            } finally {
                QUERIES.set(prior);
            }

            AABB box = total.box();
            if (box == null) return List.of();
            boolean alongX = box.getXsize() >= box.getZsize();
            double span = alongX ? box.getXsize() : box.getZsize();
            if (span == 0) return List.of(box);

            double min = alongX ? box.minX : box.minZ;
            double firstCut = min + span / 3;
            double secondCut = min + 2 * span / 3;
            Bounds[] slices = {new Bounds(), new Bounds(), new Bounds()};
            int axis = alongX ? 0 : 2;
            for (float[] corners : cornerGroups) {
                includeSlices(corners, axis, firstCut, secondCut, slices);
            }
            List<AABB> boxes = new ArrayList<>(slices.length);
            for (Bounds slice : slices) {
                AABB fitted = slice.box();
                if (fitted != null) boxes.add(fitted);
            }
            // Reuse a single box when all slices already fill the original bounds.
            if (boxes.size() == slices.length && boxes.stream().allMatch(slice ->
                    slice.getYsize() == box.getYsize()
                            && (alongX ? slice.getZsize() == box.getZsize() : slice.getXsize() == box.getXsize()))
                    && (alongX ? boxes.get(0).maxX == boxes.get(1).minX && boxes.get(1).maxX == boxes.get(2).minX
                            : boxes.get(0).maxZ == boxes.get(1).minZ && boxes.get(1).maxZ == boxes.get(2).minZ)) {
                return List.of(box);
            }
            return boxes;
        }

        private void collectCorners(List<String> names, List<float[]> groups, Bounds total) {
            Vector3f point = new Vector3f();
            for (String name : names) {
                Bone bone = bones.get(name);
                if (bone == null || bone.corners().length == 0) continue;
                Matrix4f matrix = transform(name);
                float[] corners = bone.corners().clone();
                for (int index = 0; index < corners.length; index += 3) {
                    point.set(corners[index], corners[index + 1], corners[index + 2]);
                    matrix.transformPosition(point);
                    corners[index] = point.x;
                    corners[index + 1] = point.y;
                    corners[index + 2] = point.z;
                    total.include(point);
                }
                groups.add(corners);
            }
        }

        private Matrix4f transform(String name) {
            Matrix4f cached = transforms.get(name);
            if (cached != null) return cached;
            Bone bone = bones.get(name);
            Matrix4f parent = bone.parent() == null ? root : transform(bone.parent());
            BoneAnimation primary = base.channels().get(name);
            BoneAnimation secondary = overlay.channels().get(name);
            QUERIES.set(queries.atTick(base.tick()));
            Vector3f position = channel(primary == null ? null : primary.positionKeyFrames(), base.tick(), 0, false);
            Vector3f angles = channel(primary == null ? null : primary.rotationKeyFrames(), base.tick(), 0, true);
            Vector3f scale = channel(primary == null ? null : primary.scaleKeyFrames(), base.tick(), 1, false);
            if (secondary != null && weight > 0) {
                QUERIES.set(queries.atTick(overlay.tick()));
                blend(position, secondary.positionKeyFrames(), false);
                blend(angles, secondary.rotationKeyFrames(), true);
                blend(scale, secondary.scaleKeyFrames(), false);
            }
            angles.add(bone.rotation());
            Matrix4f result = new Matrix4f(parent).translate(-position.x / 16, position.y / 16, position.z / 16)
                    .translate(bone.pivot()).rotateZYX(angles.z, angles.y, angles.x).scale(scale)
                    .translate(-bone.pivot().x, -bone.pivot().y, -bone.pivot().z);
            transforms.put(name, result);
            return result;
        }

        private void blend(Vector3f current, KeyframeStack<Keyframe<MathValue>> frames, boolean rotation) {
            if (!frames.xKeyframes().isEmpty()) current.lerp(channel(frames, overlay.tick(), 0, rotation), weight);
        }
    }

    private static void includeSlices(float[] corners, int axis, double firstCut, double secondCut, Bounds[] slices) {
        Vector3f point = new Vector3f();
        for (int cube = 0; cube < corners.length; cube += 8 * 3) {
            for (int corner = 0; corner < 8; corner++) {
                int from = cube + corner * 3;
                double coordinate = corners[from + axis];
                point.set(corners[from], corners[from + 1], corners[from + 2]);
                int slice = coordinate < firstCut ? 0 : coordinate < secondCut ? 1 : 2;
                slices[slice].include(point);
                if (coordinate == firstCut || coordinate == secondCut) slices[slice - 1].include(point);

                // Each bit describes one edge direction in the baked cube corner order.
                for (int edge = 1; edge < 8; edge <<= 1) {
                    if ((corner & edge) != 0) continue;
                    int to = cube + (corner | edge) * 3;
                    includeCut(corners, from, to, axis, firstCut, slices[0], slices[1], point);
                    includeCut(corners, from, to, axis, secondCut, slices[1], slices[2], point);
                }
            }
        }
    }

    private static void includeCut(float[] corners, int from, int to, int axis, double cut,
            Bounds lower, Bounds upper, Vector3f point) {
        double start = corners[from + axis];
        double end = corners[to + axis];
        if (cut <= Math.min(start, end) || cut >= Math.max(start, end)) return;
        double fraction = (cut - start) / (end - start);
        point.set((float) (corners[from] + fraction * (corners[to] - (double) corners[from])),
                (float) (corners[from + 1] + fraction * (corners[to + 1] - (double) corners[from + 1])),
                (float) (corners[from + 2] + fraction * (corners[to + 2] - (double) corners[from + 2])));
        lower.include(point);
        upper.include(point);
    }

    private static Vector3f channel(KeyframeStack<Keyframe<MathValue>> frames, double tick, float fallback,
            boolean rotation) {
        if (frames == null || frames.xKeyframes().isEmpty()) return new Vector3f(fallback);
        return new Vector3f(value(frames.xKeyframes(), tick, rotation ? -1 : 0),
                value(frames.yKeyframes(), tick, rotation ? -1 : 0),
                value(frames.zKeyframes(), tick, rotation ? 1 : 0));
    }

    private static float value(List<Keyframe<MathValue>> frames, double tick, int rotationSign) {
        double end = 0;
        for (Keyframe<MathValue> frame : frames) {
            double start = end;
            end += frame.length();
            if (tick < end) {
                return (float) EasingType.lerpWithOverride(new AnimationPoint(frame, tick - start, frame.length(),
                        value(frame.startValue(), rotationSign), value(frame.endValue(), rotationSign)), null);
            }
        }
        return (float) value(frames.getLast().endValue(), rotationSign);
    }

    private static double value(MathValue value, int rotationSign) {
        double result = value.get();
        return rotationSign == 0 || value instanceof Constant ? result : Math.toRadians(result) * rotationSign;
    }

    private static float[] cubeCorners(JsonObject bone) {
        if (!bone.has("cubes")) return new float[0];
        JsonArray cubes = bone.getAsJsonArray("cubes");
        float[] corners = new float[cubes.size() * 8 * 3];
        int index = 0;
        Vector3f vertex = new Vector3f();
        for (JsonElement element : cubes) {
            JsonObject cube = element.getAsJsonObject();
            Vector3f origin = modelPoint(vector(cube, "origin"));
            Vector3f size = vector(cube, "size").div(16);
            float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() / 16
                    : bone.has("inflate") ? bone.get("inflate").getAsFloat() / 16 : 0;
            Vector3f pivot = modelPoint(vector(cube, "pivot"));
            Vector3f angles = rotation(vector(cube, "rotation"));
            Matrix4f transform = new Matrix4f().translate(pivot).rotateZYX(angles.z, angles.y, angles.x)
                    .translate(-pivot.x, -pivot.y, -pivot.z);
            for (int corner = 0; corner < 8; corner++) {
                vertex.set((corner & 1) == 0 ? origin.x - size.x - inflate : origin.x + inflate,
                        (corner & 2) == 0 ? origin.y - inflate : origin.y + size.y + inflate,
                        (corner & 4) == 0 ? origin.z - inflate : origin.z + size.z + inflate);
                transform.transformPosition(vertex);
                corners[index++] = vertex.x;
                corners[index++] = vertex.y;
                corners[index++] = vertex.z;
            }
        }
        return corners;
    }

    private static Vector3f vector(JsonObject object, String key) {
        if (!object.has(key)) return new Vector3f();
        JsonArray array = object.getAsJsonArray(key);
        return new Vector3f(array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat());
    }

    private static Vector3f modelPoint(Vector3f point) {
        return point.mul(-1F / 16, 1F / 16, 1F / 16);
    }

    private static Vector3f rotation(Vector3f angles) {
        float radians = (float) (Math.PI / 180);
        return angles.mul(-radians, -radians, radians);
    }

    private record Bone(String parent, Vector3f pivot, Vector3f rotation, float[] corners) {}
    private record Clip(double length, Map<String, BoneAnimation> channels) {}
    private record Frame(Map<String, BoneAnimation> channels, double tick) {}
    private record Queries(double seconds, double turn, double waterTurn, double moveTurn) {
        private Queries atTick(double tick) {
            return new Queries(tick / 20, turn, waterTurn, moveTurn);
        }
    }

    private static final class Bounds {
        private final Vector3f min = new Vector3f(Float.POSITIVE_INFINITY);
        private final Vector3f max = new Vector3f(Float.NEGATIVE_INFINITY);
        private final Vector3f point = new Vector3f();

        private void include(float[] corners, Matrix4f matrix) {
            for (int index = 0; index < corners.length; index += 3) {
                point.set(corners[index], corners[index + 1], corners[index + 2]);
                matrix.transformPosition(point);
                include(point);
            }
        }

        private void include(Vector3f vertex) {
            min.min(vertex);
            max.max(vertex);
        }

        private AABB box() {
            return Float.isFinite(min.x) ? new AABB(min.x, min.y, min.z, max.x, max.y, max.z) : null;
        }
    }
}
