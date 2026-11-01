package ml.mypals.lucidity.mixin.features.visualizers.explosion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.client.renderer.entity.state.MinecartTntRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

import static ml.mypals.lucidity.config.ExplosionVisualizerConfigs.EXPLOSION_TIMER;

@Mixin(TntMinecartRenderer.class)
public abstract class MinecartTNTRendererMixin extends AbstractMinecartRenderer<MinecartTNT, MinecartTntRenderState> {
    public MinecartTNTRendererMixin(EntityRendererProvider.Context context, ModelLayerLocation modelLayerLocation) {
        super(context, modelLayerLocation);
    }

    @Override
    public void submit(@NotNull MinecartTntRenderState tntRenderState, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, @NotNull CameraRenderState cameraRenderState) {
        super.submit(tntRenderState, poseStack, submitNodeCollector, cameraRenderState);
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
