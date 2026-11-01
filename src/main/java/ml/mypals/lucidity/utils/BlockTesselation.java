package ml.mypals.lucidity.utils;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
//? if >=26.1 {
/*import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
*///?} else {
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
//?}

import java.util.ArrayList;
import java.util.List;

public final class BlockTesselation {
    private BlockTesselation() {}

    public static void tesselate(BlockAndTintGetter level, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.1 {
        /*new ModelBlockRenderer(false, true, minecraft.getBlockColors()).tesselateBlock(
                (x, y, z, quad, instance) -> {
                    poseStack.pushPose();
                    poseStack.translate(x, y, z);
                    consumer.putBakedQuad(poseStack.last(), quad, instance);
                    poseStack.popPose();
                },
                0.0F, 0.0F, 0.0F, level, pos, state,
                minecraft.getModelManager().getBlockStateModelSet().get(state),
                state.getSeed(pos));
        *///?} else {
        BlockRenderDispatcher dispatcher = minecraft.getBlockRenderer();
        dispatcher.getModelRenderer().tesselateBlock(level, dispatcher.getBlockModel(state).collectParts(RandomSource.create(state.getSeed(pos))),
                state, pos, poseStack, consumer, true, LightTexture.FULL_BLOCK);
        //?}
    }

    //? if >=26.1 {
    /*public static List<BlockStateModelPart> parts(BlockState state, RandomSource random) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state).collectParts(random, parts);
        return parts;
    }
    *///?} else {
    public static List<BlockModelPart> parts(BlockState state, RandomSource random) {
        return new ArrayList<>(Minecraft.getInstance().getBlockRenderer().getBlockModel(state).collectParts(random));
    }
    //?}
}
