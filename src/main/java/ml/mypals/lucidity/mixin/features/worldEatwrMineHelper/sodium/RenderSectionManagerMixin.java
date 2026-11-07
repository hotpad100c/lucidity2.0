package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RenderSectionManager.class, remap = false)
public class RenderSectionManagerMixin {
    @WrapOperation(method = "onSectionAdded", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;hasOnlyAir()Z"), remap = false)
    private boolean lucidity$buildSectionWithProjections(LevelChunkSection section, Operation<Boolean> original, @Local ChunkAccess chunk, @Local(argsOnly = true, ordinal = 1) int sectionY) {
        return original.call(section) && !WorldEaterHelperManager.hasProjectionSource(chunk, sectionY);
    }
}
