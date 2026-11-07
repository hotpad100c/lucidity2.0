package ml.mypals.lucidity.mixin.features.betterBarrier;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import ml.mypals.lucidity.features.betterBarrier.BetterBarrier;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Set;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @WrapOperation(method = "getMarkerParticleTarget", at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private boolean lucidity_betterBarrier$hideBarrierParticles(Set<?> items, Object item, Operation<Boolean> original) {
        return !(item == Items.BARRIER && BetterBarrier.barrierVisible()) && original.call(items, item);
    }
}
