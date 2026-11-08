package ml.mypals.lucidity.mixin.features.blockPreview;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FlowingFluid.class)
public interface FlowingFluidInvoker {
	@Invoker("canPassThroughWall")
	static boolean lucidity$canPassThroughWall(Direction direction, BlockGetter level, BlockPos sourcePos, BlockState sourceState, BlockPos targetPos, BlockState targetState) {
		throw new AssertionError();
	}

	@Invoker("canHoldAnyFluid")
	static boolean lucidity$canHoldAnyFluid(BlockState state) {
		throw new AssertionError();
	}

	@Invoker("canHoldSpecificFluid")
	static boolean lucidity$canHoldSpecificFluid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
		throw new AssertionError();
	}

	@Invoker("getSlopeFindDistance")
	int lucidity$getSlopeFindDistance(LevelReader level);

	@Invoker("getDropOff")
	int lucidity$getDropOff(LevelReader level);

	@Invoker("canConvertToSource")
	boolean lucidity$canConvertToSource(ServerLevel level);
}
