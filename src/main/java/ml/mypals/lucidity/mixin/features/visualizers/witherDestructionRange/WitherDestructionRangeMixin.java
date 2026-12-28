package ml.mypals.lucidity.mixin.features.visualizers.witherDestructionRange;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.box.BoxFaceShape;
import ml.mypals.lucidity.utils.ClientShapes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.VisualizerColors.WITHER_DESTRUCTION_RANGE_COLOR;
import static ml.mypals.lucidity.config.FeatureToggle.WITHER_DESTRUCTION_VISUALIZE;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;
import static ml.mypals.lucidity.utils.LucidityMiscHelpers.shouldProcessEntityIfSinglePlayerOrOnlyClientSide;

@Mixin(WitherBoss.class)
public abstract class WitherDestructionRangeMixin {
    @Unique
    private BoxFaceShape destructionBox;

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void lucidity_witherDestructionRange$aiStep(CallbackInfo ci) {
        WitherBoss self = (WitherBoss) (Object) this;
        boolean enabled = WITHER_DESTRUCTION_VISUALIZE.getBooleanValue();
        if (!enabled) {
            if (destructionBox != null && destructionBox.enabled()) {
                destructionBox.disable();
            }
            return;
        }

        if (shouldProcessEntityIfSinglePlayerOrOnlyClientSide(self)) {
            if (destructionBox != null) {
                updateDestructionBox(destructionBox, self);
            } else {
                destructionBox = ShapeGenerator.generateBoxFace()
                        .color(0)
                        .transform(boxTransformer -> {
                            if (self.isDeadOrDying() || self.isRemoved()) {
                                boxTransformer.getShape().discard();
                            }
                        })
                        .build(RenderHint.DYNAMIC);
                ClientShapes.add(
                        Identifier.fromNamespaceAndPath(MOD_ID, "wither_destruction_box_" + self.getStringUUID().toLowerCase()),
                        destructionBox
                );
            }
        }
    }

    @Unique
    private static void updateDestructionBox(BoxFaceShape shape, WitherBoss self) {
        AABB box = getDestructionBox(self);
        ClientShapes.run(() -> {
            shape.enable();
            shape.setBaseColor(c4f2C(WITHER_DESTRUCTION_RANGE_COLOR.getColor()));
            shape.forceSetCorners(box.getMinPosition(), box.getMaxPosition());
        });
    }

    @Unique
    private static AABB getDestructionBox(WitherBoss self) {
        float bbw = self.getBbWidth();
        float bbh = self.getBbHeight();
        int j = Mth.floor(bbw / 2.0F + 1.0F);
        int k = Mth.floor(bbh);

        int blockX = Mth.floor(self.getX());
        int blockY = Mth.floor(self.getY());
        int blockZ = Mth.floor(self.getZ());

        return new AABB(
                blockX - j, blockY, blockZ - j,
                blockX + j + 1, blockY + k + 1, blockZ + j + 1
        );
    }
}
