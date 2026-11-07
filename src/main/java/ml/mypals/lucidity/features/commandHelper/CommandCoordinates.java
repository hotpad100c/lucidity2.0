package ml.mypals.lucidity.features.commandHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CommandCoordinates {
    public static @Nullable BlockPos blockPos(String[] tokens, int start, Entity source) {
        Vec3 pos = parse(tokens, start, source, true, false);
        return pos == null ? null : BlockPos.containing(pos);
    }

    public static @Nullable Vec3 vec3(String[] tokens, int start, Entity source, boolean centerCorrect) {
        return parse(tokens, start, source, false, centerCorrect);
    }

    private static @Nullable Vec3 parse(String[] tokens, int start, Entity source, boolean integer, boolean centerCorrect) {
        if (tokens.length < start + 3) return null;
        String x = tokens[start];
        String y = tokens[start + 1];
        String z = tokens[start + 2];
        try {
            int local = (x.startsWith("^") ? 1 : 0) + (y.startsWith("^") ? 1 : 0) + (z.startsWith("^") ? 1 : 0);
            if (local == 3) {
                return local(source, offset(x), offset(y), offset(z));
            }
            if (local != 0) return null;
            Vec3 base = source.position();
            Vec3 pos = new Vec3(
                    axis(x, base.x, integer, centerCorrect),
                    axis(y, base.y, integer, false),
                    axis(z, base.z, integer, centerCorrect));
            return Double.isFinite(pos.x) && Double.isFinite(pos.y) && Double.isFinite(pos.z) ? pos : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double axis(String token, double base, boolean integer, boolean centerCorrect) {
        if (token.startsWith("~")) return base + offset(token);
        if (integer) return Integer.parseInt(token);
        double value = Double.parseDouble(token);
        return centerCorrect && !token.contains(".") ? value + 0.5 : value;
    }

    private static double offset(String token) {
        return token.length() == 1 ? 0 : Double.parseDouble(token.substring(1));
    }

    private static Vec3 local(Entity source, double left, double up, double forwards) {
        float yaw = (source.getYRot() + 90.0F) * Mth.DEG_TO_RAD;
        float pitch = -source.getXRot() * Mth.DEG_TO_RAD;
        float pitchUp = (-source.getXRot() + 90.0F) * Mth.DEG_TO_RAD;
        Vec3 forwardDir = new Vec3(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch));
        Vec3 upDir = new Vec3(Mth.cos(yaw) * Mth.cos(pitchUp), Mth.sin(pitchUp), Mth.sin(yaw) * Mth.cos(pitchUp));
        Vec3 leftDir = forwardDir.cross(upDir).scale(-1.0);
        return source.position()
                .add(forwardDir.scale(forwards))
                .add(upDir.scale(up))
                .add(leftDir.scale(left));
    }
}
