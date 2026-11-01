package ml.mypals.lucidity.mixin.features.visualizers.explosion;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.monster.creeper.CreeperModel;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;

import net.minecraft.client.renderer.entity.state.CreeperRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

import static ml.mypals.lucidity.config.ExplosionVisualizerConfigs.EXPLOSION_TIMER;

@Mixin(CreeperRenderer.class)
public abstract class CreeperRendererMixin extends MobRenderer<Creeper, CreeperRenderState, CreeperModel> {

    public CreeperRendererMixin(EntityRendererProvider.Context context, CreeperModel entityModel, float f) {
        super(context, entityModel, f);
    }
    @Override
    public void submit(@NotNull CreeperRenderState creeperRenderState, @NotNull PoseStack poseStack, @NotNull SubmitNodeCollector submitNodeCollector, @NotNull CameraRenderState cameraRenderState) {
        super.submit(creeperRenderState, poseStack, submitNodeCollector, cameraRenderState);
        if (EXPLOSION_TIMER.getBooleanValue()) {
            float time = 1 - creeperRenderState.swelling;
            float rounded = Math.round(time * 10f) / 10f;
            if (rounded < 0.99) {
                Component component = Component.literal("" + rounded).withStyle(rounded <= 0.5 ? ChatFormatting.RED : ChatFormatting.WHITE);
                //? if >=26.2 {
                /*submitNodeCollector.submitNameTag(poseStack, new Vec3(0, creeperRenderState.eyeHeight, 0), 0, component, !creeperRenderState.isDiscrete, creeperRenderState.lightCoords, cameraRenderState);
                *///?} else {
                submitNodeCollector.submitNameTag(poseStack, new Vec3(0, creeperRenderState.eyeHeight, 0), 0, component, !creeperRenderState.isDiscrete, creeperRenderState.lightCoords, creeperRenderState.distanceToCameraSq, cameraRenderState);
                //?}
            }
        }
    }
}
