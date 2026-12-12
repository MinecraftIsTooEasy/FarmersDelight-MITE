package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.registry.FDNutrition;

public final class FDDrinkItem extends FDItemFood {

    public FDDrinkItem(int id, String texture, FDNutrition.Food food) {
        super(id, texture, food);
    }

    @Override
    public boolean isEatable(int subtype) {
        return false;
    }

    @Override
    public boolean isDrinkable(int subtype) {
        return true;
    }
}
