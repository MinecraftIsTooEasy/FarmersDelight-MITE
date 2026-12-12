package vectorwing.farmersdelight.mixin.compat;

import vectorwing.farmersdelight.compat.OcelotSliceTemptAccess;
import net.minecraft.EntityAITempt;
import net.minecraft.EntityOcelot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityOcelot.class)
public abstract class EntityOcelotVanillaTamingMixin {

    @Redirect(method = "onEntityRightClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/EntityAITempt;isRunning()Z"))
    private boolean farmersdelight$allowSliceTemptForTaming(EntityAITempt vanillaTempt) {
        return vanillaTempt.isRunning()
                || ((OcelotSliceTemptAccess) this).farmersdelight$isFishSliceTemptRunning();
    }
}
