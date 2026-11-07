package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterTransformState;
import net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer;
import net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockRenderer.class,remap = false)
public abstract class BlockRendererMixin extends AbstractBlockRenderContext {

    @Inject(method = "processQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;bufferQuad(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;[FLnet/caffeinemc/mods/sodium/client/render/chunk/terrain/material/Material;)V"))
    private void lucidity$bakeCopyQuad(MutableQuadViewImpl quad, CallbackInfo ci) {
        Matrix4f transform = WorldEaterTransformState.transform();
        if (transform == null) {
            return;
        }

        Vector3f position = new Vector3f();
        for (int i = 0; i < 4; i++) {
            transform.transformPosition(position.set(quad.getX(i), quad.getY(i), quad.getZ(i)));
            quad.setPos(i, position.x, position.y, position.z);
            quad.setLight(i, LightCoordsUtil.FULL_BRIGHT);
            this.quadLightData.br[i] = 1.0f;
        }
    }
}
