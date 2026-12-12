package vectorwing.farmersdelight.mixin.accessor;

import net.minecraft.BlockFire;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockFire.class)
public interface BlockFireAccessor {

    @Accessor("chanceToEncourageFire") int[] farmersdelight$getChanceToEncourageFire();

    @Accessor("abilityToCatchFire") int[] farmersdelight$getAbilityToCatchFire();
}
