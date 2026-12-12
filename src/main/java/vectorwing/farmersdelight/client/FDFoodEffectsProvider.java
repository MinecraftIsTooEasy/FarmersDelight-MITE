package vectorwing.farmersdelight.client;

import moddedmite.rustedironcore.api.event.listener.IFoodEffectProvider;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.PotionEffect;
import vectorwing.farmersdelight.item.FDItemFood;
import vectorwing.farmersdelight.registry.FDEffects;
import vectorwing.farmersdelight.registry.FDFoodEffects;

import java.util.Collections;
import java.util.List;

public final class FDFoodEffectsProvider implements IFoodEffectProvider {

    @Override
    public List<PotionEffect> getEffects(ItemStack stack) {
        if (stack.getItem() instanceof FDItemFood food) {
            return FDFoodEffects.getEffects(food.getFoodId());
        }
        if (stack.getItem() == Item.bowlMushroomStew) {
            return List.of(new PotionEffect(FDEffects.NOURISHMENT.id, FDFoodEffects.MEDIUM));
        }
        return Collections.emptyList();
    }
}
