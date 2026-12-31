package cn.aurorian.ers.api.hitbox;

import java.util.List;
import java.util.Objects;
import net.minecraft.world.phys.Vec3;

/** Immutable, server-safe linear keyframe track. Time is measured in Minecraft ticks (20 per second). */
public final class HitboxPositionTrack {
    private final List<Keyframe> frames;

    public HitboxPositionTrack(Keyframe... frames) {
        this.frames = List.of(frames);
        if (this.frames.isEmpty() || this.frames.getFirst().tick() != 0) {
            throw new IllegalArgumentException("Track must start at tick zero");
        }
        for (int i = 1; i < this.frames.size(); i++) {
            if (this.frames.get(i).tick() <= this.frames.get(i - 1).tick()) {
                throw new IllegalArgumentException("Keyframe ticks must be strictly increasing");
            }
        }
    }

    public double duration() { return frames.getLast().tick(); }

    /** Non-looping tracks hold their last position; looping tracks wrap at duration(). */
    public Vec3 sample(double elapsedTicks, boolean loop) {
        if (!Double.isFinite(elapsedTicks)) throw new IllegalArgumentException("Time must be finite");
        double time = Math.max(0, elapsedTicks);
        if (loop && duration() > 0) time %= duration();
        for (int i = 1; i < frames.size(); i++) {
            Keyframe next = frames.get(i);
            if (time <= next.tick()) {
                Keyframe previous = frames.get(i - 1);
                return previous.offset().lerp(next.offset(),
                        (time - previous.tick()) / (next.tick() - previous.tick()));
            }
        }
        return frames.getLast().offset();
    }

    public record Keyframe(double tick, Vec3 offset) {
        public Keyframe {
            Objects.requireNonNull(offset);
            if (!Double.isFinite(tick) || tick < 0 || !Double.isFinite(offset.x)
                    || !Double.isFinite(offset.y) || !Double.isFinite(offset.z)) {
                throw new IllegalArgumentException("Keyframe time and position must be finite; time must be nonnegative");
            }
        }
    }
}
