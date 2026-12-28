package ml.mypals.lucidity.utils;

import ml.mypals.ryansrenderingkit.shape.Shape;
import ml.mypals.ryansrenderingkit.shapeManagers.ShapeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class ClientShapes {
    private ClientShapes() {
    }

    public static void add(Identifier id, Shape shape) {
        run(() -> ShapeRegistry.add(id, shape));
    }

    public static void run(Runnable change) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.isSameThread()) change.run();
        else minecraft.execute(change);
    }
}
