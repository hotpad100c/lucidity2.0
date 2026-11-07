package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import net.caffeinemc.mods.sodium.client.world.LevelSlice;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = LevelSlice.class, remap = false)
public class LevelSliceMixin {
    @WrapOperation(method = "prepare", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/chunk/LevelChunkSection;hasOnlyAir()Z"), remap = false)
    private static boolean lucidity$buildSectionWithProjections(LevelChunkSection section, Operation<Boolean> original, @Local LevelChunk chunk, @Local(argsOnly = true) SectionPos pos) {
        return original.call(section) && !WorldEaterHelperManager.hasProjectionSource(chunk, pos.getY());
    }

    @ModifyVariable(method = "prepare", at = @At("STORE"), remap = false)
    private static BoundingBox lucidity$includeProjectionSources(BoundingBox box) {
        int reach = WorldEaterHelperManager.sliceReach();
        return reach == 0 ? box : new BoundingBox(box.minX(), box.minY() - reach, box.minZ(), box.maxX(), box.maxY(), box.maxZ());
    }
}
