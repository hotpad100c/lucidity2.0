package ml.mypals.lucidity.mixin.features.visualizers.itemMergRange;

import ml.mypals.ryansrenderingkit.builders.shapeBuilders.ShapeGenerator;
import ml.mypals.ryansrenderingkit.shape.RenderHint;
import ml.mypals.ryansrenderingkit.shape.box.BoxFaceShape;
import ml.mypals.lucidity.utils.ClientShapes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.LucidityModInfo.MOD_ID;
import static ml.mypals.lucidity.config.VisualizerColors.ITEM_MERG_RANGE_COLOR;
import static ml.mypals.lucidity.config.FeatureToggle.ITEM_MERG_RANGE_VISUALIZE;
import static ml.mypals.lucidity.utils.LucidityColorHelper.c4f2C;
import static ml.mypals.lucidity.utils.LucidityMiscHelpers.shouldProcessEntityIfSinglePlayerOrOnlyClientSide;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Unique
    private BoxFaceShape mergeRangeBox;

    @Inject(method = "tick", at = @At("HEAD"))
    private void lucidity_itemMergRange$tick(CallbackInfo ci) {
        ItemEntity self = (ItemEntity) (Object) this;
        boolean enabled = ITEM_MERG_RANGE_VISUALIZE.getBooleanValue();
        if (!enabled) {
            if (mergeRangeBox != null && mergeRangeBox.enabled()) {
                mergeRangeBox.disable();
            }
            return;
        }

        if (shouldProcessEntityIfSinglePlayerOrOnlyClientSide(self)) {
            if (mergeRangeBox != null) {
                updateMergeRangeBox(mergeRangeBox, self);
            } else {
                mergeRangeBox = ShapeGenerator.generateBoxFace()
                        .color(0)
                        .transform(boxTransformer -> {
                            if (self.isRemoved()) {
                                boxTransformer.getShape().discard();
                            }
                        })
                        .build(RenderHint.DYNAMIC);
                ClientShapes.add(
                        Identifier.fromNamespaceAndPath(MOD_ID, "item_merge_range_box_" + self.getStringUUID().toLowerCase()),
                        mergeRangeBox
                );
            }
        }
    }

    @Unique
    private static void updateMergeRangeBox(BoxFaceShape shape, ItemEntity self) {
        AABB box = getMergeRangeBox(self);
        ClientShapes.run(() -> {
            shape.enable();
            shape.setBaseColor(c4f2C(ITEM_MERG_RANGE_COLOR.getColor()));
            shape.forceSetCorners(box.getMinPosition(), box.getMaxPosition());
        });
    }

    @Unique
    private static AABB getMergeRangeBox(ItemEntity self) {
        float bbw = self.getBbWidth();
        float bbh = self.getBbHeight();
        Vec3 pos = self.position();
        return new AABB(
                pos.x - bbw / 2, pos.y, pos.z - bbw / 2,
                pos.x + bbw / 2, pos.y + bbh, pos.z + bbw / 2
        ).inflate(0.5F, 0.0F, 0.5F);
    }
}
