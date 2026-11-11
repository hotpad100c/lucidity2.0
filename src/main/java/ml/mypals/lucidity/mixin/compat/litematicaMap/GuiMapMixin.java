package ml.mypals.lucidity.mixin.compat.litematicaMap;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.lucidity.config.LucidityConfigs.Generic;
import ml.mypals.lucidity.features.litematicaMap.LitematicaMapBoxes;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.MapProcessor;
import xaero.map.gui.GuiMap;
import xaero.map.world.MapDimension;

import java.util.List;

@Mixin(GuiMap.class)
public abstract class GuiMapMixin {
    @Shadow
    private double scale;
    @Shadow
    private MapProcessor mapProcessor;

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lxaero/lib/client/graphics/XaeroBufferProvider;endBatch()V"))
    private void lucidity$drawLitematicaBoxes(CallbackInfo ci,
                                              @Local(name = "matrixStack") PoseStack matrixStack,
                                              @Local(name = "flooredCameraX") int flooredCameraX,
                                              @Local(name = "flooredCameraZ") int flooredCameraZ,
                                              @Local(name = "overlayBuffer") VertexConsumer overlay) {
        MapDimension dimension = this.mapProcessor.getMapWorld().getCurrentDimension();
        if (!Generic.LITEMATICA_MAP_WORLD_MAP.getBooleanValue() || dimension == null
                || !LitematicaMapBoxes.isCurrentDimension(dimension.getDimId())) {
            LitematicaMapBoxes.lastWorldMapRects = List.of();
            return;
        }
        double lineWidth = Generic.LITEMATICA_MAP_LINE_WIDTH.getIntegerValue() * Minecraft.getInstance().getWindow().getGuiScale();
        LitematicaMapBoxes.lastWorldMapRects = LitematicaMapBoxes.draw(matrixStack.last().pose(), overlay,
                flooredCameraX, flooredCameraZ, this.scale, lineWidth);
    }
}
