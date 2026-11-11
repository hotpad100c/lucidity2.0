package ml.mypals.lucidity.mixin.compat.litematicaMap;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import ml.mypals.lucidity.features.litematicaMap.LitematicaMapBoxes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.minimap.render.MinimapFBORenderer;
import xaero.common.minimap.render.MinimapRenderer;

import java.util.List;

@Mixin(MinimapFBORenderer.class)
public abstract class MinimapFBORendererMixin {
    @Inject(method = "renderChunksToFBO", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lxaero/hud/minimap/common/config/option/MinimapProfiledConfigOptions;CHUNK_GRID:Lxaero/lib/common/config/option/RangeConfigOption;"))
    private void lucidity$drawLitematicaBoxes(CallbackInfo ci,
                                              @Local(argsOnly = true) PoseStack matrixStack,
                                              @Local(argsOnly = true) Vec3 renderPos,
                                              @Local(argsOnly = true) ResourceKey<Level> mapDimension,
                                              @Local(name = "overlayBufferBuilder") VertexConsumer overlay) {
        if (!LitematicaMapBoxes.isCurrentDimension(mapDimension)) {
            LitematicaMapBoxes.lastMinimapRects = List.of();
            return;
        }
        double zoom = ((MinimapRenderer) (Object) this).getZoom();
        int xFloored = Mth.floor(renderPos.x);
        int zFloored = Mth.floor(renderPos.z);
        if (zoom == 0.5) {
            xFloored = xFloored >> 1 << 1;
            zFloored = zFloored >> 1 << 1;
        }
        LitematicaMapBoxes.lastMinimapRects = LitematicaMapBoxes.draw(matrixStack.last().pose(), overlay, xFloored, zFloored, zoom);
    }
}
