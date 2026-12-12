package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.item.FDKnifeItem;
import net.minecraft.EnchantmentButchering;
import net.minecraft.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentButchering.class)
public abstract class EnchantmentButcheringMixin {

    @Inject(method = "canEnchantItem", at = @At("HEAD"), cancellable = true)
    private void allowFarmersDelightKnives(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (item instanceof FDKnifeItem) {
            cir.setReturnValue(true);
        }
    }
}
