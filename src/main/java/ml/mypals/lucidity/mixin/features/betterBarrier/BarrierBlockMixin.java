package ml.mypals.lucidity.mixin.features.betterBarrier;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import ml.mypals.lucidity.features.betterBarrier.BetterBarrier;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrierBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BarrierBlock.class)
public abstract class BarrierBlockMixin extends Block {
    public BarrierBlockMixin(Properties properties) {
        super(properties);
    }

    @ModifyReturnValue(method = "getRenderShape", at = @At("RETURN"))
    private RenderShape lucidity_betterBarrier$getRenderShape(RenderShape original) {
        return BetterBarrier.barrierInMesh() ? RenderShape.MODEL : original;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction direction) {
        return neighbor.is(this) || super.skipRendering(state, neighbor, direction);
    }
}
