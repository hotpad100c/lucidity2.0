package ml.mypals.lucidity.selectiverendering.mixin.region;

import ml.mypals.lucidity.selectiverendering.region.Region;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import ml.mypals.lucidity.selectiverendering.compat.Platform;
import ml.mypals.lucidity.selectiverendering.config.entrypoint.ModHotkeys;
import ml.mypals.lucidity.selectiverendering.interaction.OperationActions;
import ml.mypals.lucidity.selectiverendering.region.CameraRay;
import ml.mypals.lucidity.selectiverendering.region.RegionEditor;
import ml.mypals.lucidity.selectiverendering.region.RegionStore;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 处理魔杖的选点、选区编辑、规则切换和滚轮操作。 */
@Mixin(value = MouseHandler.class, priority = 2000)
public class MouseHandlerMixin {
	@Unique
    private static final int ACTION_PRESS = 1;
	@Unique
    private static final float STEEP_PITCH = 60.0F;

	@Unique
    private static final double MAX_TRACE_DISTANCE = 200.0;

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void selectiveRendering$onScroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
		if (ci.isCancelled()) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		RegionStore store = RegionStore.held();
		if (Platform.screen(minecraft) != null || store == null) {
			return;
		}

		if (yOffset == 0) {
			return;
		}

		int direction = yOffset > 0 ? 1 : -1;
		Window handle = minecraft.getWindow();

		if (Platform.isKeyDown(handle, InputConstants.KEY_LCONTROL)) {
			Region selected = store.selectedRegion();
			if (selected != null && store.scrollSelected(selected, lookingDirection(minecraft), direction)) {
				ci.cancel();
				return;
			}

			store.cycleMode(direction);
			ci.cancel();
			return;
		}

		if (Platform.isKeyDown(handle, InputConstants.KEY_LALT)) {
			store.editor.moveSelectedCorner(lookingDirection(minecraft), direction);
			ci.cancel();
		}
	}

	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void selectiveRendering$onButton(long window, MouseButtonInfo buttonInfo, int action, CallbackInfo ci) {
		if (ci.isCancelled()) {
			return;
		}

		if (action != ACTION_PRESS) {
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		RegionStore store = RegionStore.held();
		if (Platform.screen(minecraft) != null || minecraft.level == null || store == null) {
			return;
		}
		RegionEditor editor = store.editor;

		Entity camera = minecraft.getCameraEntity();
		if (camera == null) {
			return;
		}

		if (buttonInfo.button() == Platform.MOUSE_MIDDLE) {
			editor.selectAlongRay(rayStart(minecraft), rayEnd(minecraft));
			ci.cancel();
			return;
		}

		if (ModHotkeys.regionHeld()) {
			if (buttonInfo.button() == Platform.MOUSE_LEFT) {
				editor.toggleAreaAlongRay(rayStart(minecraft), rayEnd(minecraft));
				Platform.swingMainHand(minecraft);
				ci.cancel();
			}
			else if (buttonInfo.button() == Platform.MOUSE_RIGHT) {
				editor.clipRegions();
				Platform.swingMainHand(minecraft);
				ci.cancel();
			}
			return;
		}

        if (ModHotkeys.operationHeld()) {
        	int button = buttonInfo.button();
        	if ((button == Platform.MOUSE_LEFT || button == Platform.MOUSE_RIGHT) && OperationActions.operate(store, minecraft, camera, button == Platform.MOUSE_RIGHT)) {
        		Platform.swingMainHand(minecraft);
        		ci.cancel();
        	}
        	return;
        }

        Window handle = minecraft.getWindow();
        boolean shift = Platform.isKeyDown(handle, InputConstants.KEY_LSHIFT) || Platform.isKeyDown(handle, InputConstants.KEY_RSHIFT);
        if (shift && buttonInfo.button() == Platform.MOUSE_LEFT) {
            editor.clearCorners();
            Platform.swingMainHand(minecraft);
            ci.cancel();
            return;
        }

        BlockHitResult hit = CameraRay.pick(minecraft, camera, MAX_TRACE_DISTANCE);
        if (hit.getType() == HitResult.Type.MISS) {
			return;
		}


		if (buttonInfo.button() == Platform.MOUSE_LEFT) {
			editor.setCorner(0, hit.getBlockPos());
			Platform.swingMainHand(minecraft);
			ci.cancel();
		}
		else if (buttonInfo.button() == Platform.MOUSE_RIGHT) {
			editor.setCorner(1, hit.getBlockPos());
			Platform.swingMainHand(minecraft);
			ci.cancel();
		}
	}

	private static Vec3 rayStart(Minecraft minecraft) {
		return CameraRay.start(minecraft);
	}

	private static Vec3 rayEnd(Minecraft minecraft) {
		return CameraRay.end(minecraft, MAX_TRACE_DISTANCE);
	}

	private static Direction lookingDirection(Minecraft minecraft) {
		Camera camera = Platform.camera(minecraft);

		float pitch = camera.xRot();
		if (pitch > STEEP_PITCH) {
			return Direction.DOWN;
		}

		if (-pitch > STEEP_PITCH) {
			return Direction.UP;
		}

		return Direction.fromYRot(camera.yRot());
	}
}
