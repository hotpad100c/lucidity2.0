package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;

import static ml.mypals.lucidity.config.LucidityConfigs.Generic.WORLD_EATER_MINE_HELPER_HEIGHT;
import static ml.mypals.lucidity.config.FeatureToggle.WORLD_EATER_MINE_HELPER;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {
    @WrapMethod(method = "submit")
    public void tesselate(BlockEntityRenderState blockEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, Operation<Void> original) {
        original.call(blockEntityRenderState, poseStack, submitNodeCollector, cameraRenderState);

        BlockState blockState = net.minecraft.client.Minecraft.getInstance().level == null ? null : net.minecraft.client.Minecraft.getInstance().level.getBlockState(blockEntityRenderState.blockPos);
        BlockPos blockPos = blockEntityRenderState.blockPos;
        if (blockState != null && WORLD_EATER_MINE_HELPER.getBooleanValue() && WorldEaterHelperManager.shouldRender(blockState, blockPos)) {
            float height = WORLD_EATER_MINE_HELPER_HEIGHT.getFloatValue();
            poseStack.pushPose();

            poseStack.translate(0.5, height+0.5, 0.5);
            Quaternionf rotation = new Quaternionf().rotationTo(new Vector3f(1, 1, 1).normalize(), new Vector3f(0, 1, 0));
            poseStack.mulPose(rotation);
            poseStack.mulPose(Axis.YP.rotationDegrees(45f));

            poseStack.translate(-0.5, -0.5, -0.5);

            int lightCoords = blockEntityRenderState.lightCoords;
            blockEntityRenderState.lightCoords = LightCoordsUtil.FULL_BRIGHT;
            original.call(blockEntityRenderState, poseStack, submitNodeCollector, cameraRenderState);
            blockEntityRenderState.lightCoords = lightCoords;

            poseStack.popPose();
        }

    }
}
