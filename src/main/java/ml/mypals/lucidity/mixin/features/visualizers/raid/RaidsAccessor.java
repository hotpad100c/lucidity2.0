package ml.mypals.lucidity.mixin.features.visualizers.raid;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Raids.class)
public interface RaidsAccessor {
    @Accessor("raidMap")
    Int2ObjectMap<Raid> lucidity$getRaidMap();
}
