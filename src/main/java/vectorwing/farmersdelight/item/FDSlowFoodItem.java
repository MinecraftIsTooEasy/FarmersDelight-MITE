package vectorwing.farmersdelight.item;

import net.minecraft.ItemStack;

import vectorwing.farmersdelight.registry.FDNutrition;

public final class FDSlowFoodItem extends FDItemFood {

    public FDSlowFoodItem(int id, String texture, FDNutrition.Food food) {
        super(id, texture, food);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 64;
    }
}
