package ml.mypals.lucidity.features.blockStateItemModel;

import com.mojang.blaze3d.platform.Transparency;
import ml.mypals.lucidity.config.FeatureToggle;
import ml.mypals.lucidity.mixin.features.blockStateItemModel.CuboidItemModelWrapperAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.Constant;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BlockStateItemModels {
    private static final int WATER_COLOR = 0xFF3F76E4;
    private static final float FLUID_INSET = 0.001F;
    private static final Map<Key, ItemModel> CACHE = new HashMap<>();
    private static BlockStateModelSet cachedFor;

    private record Key(ItemModel base, BlockState state) {
    }

    private BlockStateItemModels() {
    }

    public static ItemModel resolve(ModelManager modelManager, ItemModel base, ItemStack stack) {
        if (!FeatureToggle.BLOCK_STATE_ITEM_MODEL.getBooleanValue() || !(base instanceof CuboidItemModelWrapper)) {
            return base;
        }
        BlockItemStateProperties properties = stack.get(DataComponents.BLOCK_STATE);
        if (properties == null || properties.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
            return base;
        }
        CuboidItemModelWrapperAccessor wrapper = (CuboidItemModelWrapperAccessor) base;
        if (!wrapper.lucidity$getProperties().usesBlockLight()) {
            return base;
        }
        BlockState defaultState = blockItem.getBlock().defaultBlockState();
        BlockState state = properties.apply(defaultState);
        if (state == defaultState) {
            return base;
        }

        BlockStateModelSet models = modelManager.getBlockStateModelSet();
        if (models != cachedFor) {
            CACHE.clear();
            cachedFor = models;
        }
        return CACHE.computeIfAbsent(new Key(base, state), key -> build(modelManager, wrapper, state, base));
    }

    private static ItemModel build(ModelManager modelManager, CuboidItemModelWrapperAccessor wrapper, BlockState state, ItemModel fallback) {
        List<BlockStateModelPart> parts = new ArrayList<>();
        modelManager.getBlockStateModelSet().get(state).collectParts(RandomSource.create(42L), parts);
        QuadCollection.Builder quads = new QuadCollection.Builder();
        for (BlockStateModelPart part : parts) {
            part.getQuads(null).forEach(quads::addUnculledFace);
            for (Direction direction : Direction.values()) {
                part.getQuads(direction).forEach(quads::addUnculledFace);
            }
        }

        List<ItemTintSource> tints = new ArrayList<>();
        for (BlockTintSource tint : Minecraft.getInstance().getBlockColors().getTintSources(state)) {
            tints.add(new Constant(tint.color(state)));
        }

        FluidState fluid = state.getFluidState();
        if (!fluid.isEmpty()) {
            FluidModel fluidModel = modelManager.getFluidStateModelSet().get(fluid);
            int tintIndex = -1;
            if (fluidModel.tintSource() != null) {
                tintIndex = tints.size();
                tints.add(new Constant(WATER_COLOR));
            }
            addFluidBox(quads, fluidModel, tintIndex, fluid.getOwnHeight());
        }

        QuadCollection collection = quads.build();
        if (collection.getAll().isEmpty()) {
            return fallback;
        }
        return CuboidItemModelWrapperAccessor.lucidity$create(List.copyOf(tints), collection,
                wrapper.lucidity$getProperties(), wrapper.lucidity$getTransformation());
    }

    private static void addFluidBox(QuadCollection.Builder quads, FluidModel fluidModel, int tintIndex, float height) {
        TextureAtlasSprite sprite = fluidModel.stillMaterial().sprite();
        BakedQuad.MaterialInfo material = BakedQuad.MaterialInfo.of(fluidModel.stillMaterial(), Transparency.TRANSLUCENT, tintIndex,
                //? if >=26.3 {
                /*null,
                *///?} else {
                true,
                //?}
                0);
        Vector3fc from = new Vector3f(FLUID_INSET);
        Vector3fc to = new Vector3f(1.0F - FLUID_INSET, height - FLUID_INSET, 1.0F - FLUID_INSET);
        for (Direction direction : Direction.values()) {
            FaceInfo face = FaceInfo.fromFacing(direction);
            Vector3fc[] positions = new Vector3fc[4];
            long[] uvs = new long[4];
            for (int i = 0; i < 4; i++) {
                Vector3f position = face.getVertexInfo(i).select(from, to);
                positions[i] = position;
                float u = direction.getAxis() == Direction.Axis.X ? position.z() : position.x();
                float v = direction.getAxis() == Direction.Axis.Y ? position.z() : 1.0F - position.y();
                uvs[i] = UVPair.pack(sprite.getU(u), sprite.getV(v));
            }
            quads.addUnculledFace(new BakedQuad(positions[0], positions[1], positions[2], positions[3],
                    uvs[0], uvs[1], uvs[2], uvs[3], direction, material));
        }
    }
}
