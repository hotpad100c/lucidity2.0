package ml.mypals.lucidity.mixin.features.visualizers.explosion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.TntRenderer;

import net.minecraft.client.renderer.entity.state.TntRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static ml.mypals.lucidity.config.ExplosionVisualizerConfigs.EXPLOSION_TIMER;

@Mixin(TntRenderer.class)
public abstract class TNTRendererMixin extends EntityRenderer<PrimedTnt, TntRenderState> {
    protected TNTRendererMixin(EntityRendererProvider.Context context) {
        super(context);
    }
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/TntRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At("TAIL")
    )
    public void render(TntRenderState tntRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, CallbackInfo ci) {
        if (EXPLOSION_TIMER.getBooleanValue()) {
            float time = tntRenderState.fuseRemainingInTicks;
            float rounded = Math.round(time * 10f) / 10f;
            Component component = Component.literal("" + rounded).withStyle(time <= 20 ? ChatFormatting.RED : ChatFormatting.WHITE);
            //? if >=26.2 {
            /*submitNodeCollector.submitNameTag(poseStack, new Vec3(0, 0.6, 0), 0, component, !tntRenderState.isDiscrete, tntRenderState.lightCoords, cameraRenderState);
            *///?} else {
            submitNodeCollector.submitNameTag(poseStack, new Vec3(0, 0.6, 0), 0, component, !tntRenderState.isDiscrete, tntRenderState.lightCoords, tntRenderState.distanceToCameraSq, cameraRenderState);
            //?}
        }
    }
}
