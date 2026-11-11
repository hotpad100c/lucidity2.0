package ml.mypals.lucidity.mixin.features.blockStateItemModel;

import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(CuboidItemModelWrapper.class)
public interface CuboidItemModelWrapperAccessor {
    @Invoker("<init>")
    static CuboidItemModelWrapper lucidity$create(List<ItemTintSource> tints, QuadCollection quads, ModelRenderProperties properties, Matrix4fc transformation) {
        throw new AssertionError();
    }

    @Accessor("properties")
    ModelRenderProperties lucidity$getProperties();

    @Accessor("transformation")
    Matrix4fc lucidity$getTransformation();
}
