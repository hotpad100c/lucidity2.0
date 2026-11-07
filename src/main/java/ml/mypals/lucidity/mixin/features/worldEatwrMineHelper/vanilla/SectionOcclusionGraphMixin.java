package ml.mypals.lucidity.mixin.features.worldEatwrMineHelper.vanilla;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import ml.mypals.lucidity.features.worldEaterHelper.WorldEaterHelperManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SectionOcclusionGraph;
import net.minecraft.core.SectionPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SectionOcclusionGraph.class)
public class SectionOcclusionGraphMixin {
    @WrapOperation(method = "runUpdates", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/LongOpenHashSet;contains(J)Z"))
    private boolean lucidity$buildSectionWithProjections(LongOpenHashSet emptySections, long sectionNode, Operation<Boolean> original) {
        if (!original.call(emptySections, sectionNode)) {
            return false;
        }

        ClientLevel level = Minecraft.getInstance().level;
        return level == null || !WorldEaterHelperManager.hasProjectionSource(level.getChunk(SectionPos.x(sectionNode), SectionPos.z(sectionNode)), SectionPos.y(sectionNode));
    }
}
