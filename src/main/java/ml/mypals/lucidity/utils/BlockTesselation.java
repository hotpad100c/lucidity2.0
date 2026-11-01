package ml.mypals.lucidity.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;

import java.util.ArrayList;
import java.util.List;

public final class BlockTesselation {
    private BlockTesselation() {}

    public static void tesselate(BlockAndTintGetter level, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer) {
        Minecraft minecraft = Minecraft.getInstance();
        new ModelBlockRenderer(false, true, minecraft.getBlockColors()).tesselateBlock(
                (x, y, z, quad, instance) -> {
                    poseStack.pushPose();
                    poseStack.translate(x, y, z);
                    consumer.putBakedQuad(poseStack.last(), quad, instance);
                    poseStack.popPose();
                },
                0.0F, 0.0F, 0.0F, level, pos, state,
                minecraft.getModelManager().getBlockStateModelSet().get(state),
                state.getSeed(pos));
    }

    public static List<BlockStateModelPart> parts(BlockState state, RandomSource random) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(random, parts);
        return parts;
    }
}
