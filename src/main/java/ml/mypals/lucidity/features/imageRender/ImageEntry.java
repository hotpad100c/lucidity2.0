package ml.mypals.lucidity.features.imageRender;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaterniond;
import org.joml.Vector3d;

import java.util.Arrays;

public record ImageEntry(String path, String name, double[] pos, double[] rotation, double[] scale) {

    public static ImageEntry create(String path, String name, double[] pos) {
        return new ImageEntry(path, name, pos, new double[]{0, 0, 0, 1}, new double[]{1, 1});
    }

    @Nullable
    public static ImageEntry parse(String raw) {
        String[] parts = raw.split(";");
        if (parts.length < 5) return null;
        try {
            return new ImageEntry(parts[0], parts[1], parseArray(parts[2], 3), parseArray(parts[3], 4), parseArray(parts[4], 2));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double[] parseArray(String arrayString, int expectCount) {
        String[] elements = arrayString.replaceAll("[\\[\\]]", "").split(",");
        return Arrays.copyOf(Arrays.stream(elements).mapToDouble(Double::parseDouble).toArray(), expectCount);
    }

    public String serialize() {
        return path + ";" + name + ";" + Arrays.toString(pos) + ";" + Arrays.toString(rotation) + ";" + Arrays.toString(scale);
    }

    public ImageEntry withPath(String newPath) {
        return new ImageEntry(newPath, name, pos, rotation, scale);
    }

    public ImageEntry withName(String newName) {
        return new ImageEntry(path, newName, pos, rotation, scale);
    }

    public ImageEntry withPos(double[] newPos) {
        return new ImageEntry(path, name, newPos, rotation, scale);
    }

    public ImageEntry withScale(double[] newScale) {
        return new ImageEntry(path, name, pos, rotation, newScale);
    }

    public double[] eulerDegrees() {
        Quaterniond quaternion = new Quaterniond(rotation[0], rotation[1], rotation[2], rotation[3]);
        if (quaternion.lengthSquared() < 1.0E-12) return new double[]{0, 0, 0};
        Vector3d euler = quaternion.normalize().getEulerAnglesXYZ(new Vector3d());
        return new double[]{Math.toDegrees(euler.x), Math.toDegrees(euler.y), Math.toDegrees(euler.z)};
    }

    public ImageEntry withEulerDegrees(double[] degrees) {
        Quaterniond quaternion = new Quaterniond().rotationXYZ(
                Math.toRadians(degrees[0]), Math.toRadians(degrees[1]), Math.toRadians(degrees[2]));
        return new ImageEntry(path, name, pos, new double[]{quaternion.x, quaternion.y, quaternion.z, quaternion.w}, scale);
    }
}
