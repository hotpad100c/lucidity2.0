package ml.mypals.lucidity.mixin.features.visualizers.boatRestriction;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.line.LineShape;
import ml.mypals.ryansrenderingkit.shape.line.StripLineShape;
import ml.mypals.lucidity.utils.ClientShapes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.FeatureToggle.BOAT_VIEW_RESTRICTION;
import static ml.mypals.lucidity.utils.LucidityMiscHelpers.shouldProcessEntityIfSinglePlayerOrOnlyClientSide;

@Mixin(AbstractBoat.class)
public abstract class BoatMixin {
    @Unique
    private static final float RADIUS = 2.0F;
    @Unique
    private static final float LEFT_YAW = -90 - 105.0F;
    @Unique
    private static final float RIGHT_YAW = -90 + 105.0F;

    @Unique
    private StripLineShape restrictionArc;
    @Unique
    private LineShape leftLine;
    @Unique
    private LineShape rightLine;

    @Inject(method = "tick", at = @At("HEAD"))
    private void lucidity_boatRestriction$tick(CallbackInfo ci) {
        AbstractBoat self = (AbstractBoat) (Object) this;
        boolean enabled = BOAT_VIEW_RESTRICTION.getBooleanValue();
        if (!enabled) {
            if (restrictionArc != null && restrictionArc.enabled()) {
                restrictionArc.disable();
                leftLine.disable();
                rightLine.disable();
            }
            return;
        }

        if (shouldProcessEntityIfSinglePlayerOrOnlyClientSide(self)) {
            if (restrictionArc != null) {
                followBoat(self);
            } else {
                create(self);
            }
        }
    }

    @Unique
    private void create(AbstractBoat self) {
        Vec3 left = dirFromYaw(LEFT_YAW).scale(RADIUS);
        Vec3 right = dirFromYaw(RIGHT_YAW).scale(RADIUS);

        restrictionArc = ShapeGenerator.generateStripLine()
                .vertexes(generateArc(LEFT_YAW, RIGHT_YAW, RADIUS))
                .color(Color.WHITE)
                .transform(boatTransformer -> {
                    if (self.isRemoved()) {
                        boatTransformer.getShape().discard();
                    }
                })
                .build(RenderHint.DYNAMIC);
        ClientShapes.add(
                Identifier.fromNamespaceAndPath(MOD_ID, "boat_view_restriction_arc_" + self.getStringUUID().toLowerCase()),
                restrictionArc
        );

        leftLine = ShapeGenerator.generateLine()
                .start(Vec3.ZERO).end(left)
                .color(Color.RED)
                .transform(boatTransformer -> {
                    if (self.isRemoved()) {
                        boatTransformer.getShape().discard();
                    }
                })
                .build(RenderHint.DYNAMIC);
        ClientShapes.add(
                Identifier.fromNamespaceAndPath(MOD_ID, "boat_view_restriction_left_" + self.getStringUUID().toLowerCase()),
                leftLine
        );

        rightLine = ShapeGenerator.generateLine()
                .start(Vec3.ZERO).end(right)
                .color(Color.GREEN)
                .transform(boatTransformer -> {
                    if (self.isRemoved()) {
                        boatTransformer.getShape().discard();
                    }
                })
                .build(RenderHint.DYNAMIC);
        ClientShapes.add(
                Identifier.fromNamespaceAndPath(MOD_ID, "boat_view_restriction_right_" + self.getStringUUID().toLowerCase()),
                rightLine
        );

        followBoat(self);
    }

    @Unique
    private void followBoat(AbstractBoat self) {
        Vec3 pos = self.position();
        float rotationY = 180.0F - self.getYRot();

        ClientShapes.run(() -> {
            restrictionArc.enable();
            restrictionArc.getTransformer().setShapeWorldPivot(pos);
            restrictionArc.getTransformer().setShapeWorldRotationDegrees(0, rotationY, 0);

            leftLine.enable();
            leftLine.getTransformer().setShapeWorldPivot(pos);
            leftLine.getTransformer().setShapeWorldRotationDegrees(0, rotationY, 0);

            rightLine.enable();
            rightLine.getTransformer().setShapeWorldPivot(pos);
            rightLine.getTransformer().setShapeWorldRotationDegrees(0, rotationY, 0);
        });
    }

    @Unique
    private static List<Vec3> generateArc(float startYaw, float endYaw, double radius) {
        List<Vec3> points = new ArrayList<>();
        for (float yaw = startYaw; yaw <= endYaw; yaw += 5F) {
            points.add(dirFromYaw(yaw).scale(radius));
        }
        return points;
    }

    @Unique
    private static Vec3 dirFromYaw(float yawDeg) {
        double rad = Math.toRadians(yawDeg);
        return new Vec3(-Mth.sin((float) rad), 0.0, Mth.cos((float) rad));
    }
}
