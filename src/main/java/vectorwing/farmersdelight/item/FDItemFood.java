package vectorwing.farmersdelight.item;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemFood;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

import vectorwing.farmersdelight.registry.FDFoodEffects;
import vectorwing.farmersdelight.registry.FDNutrition;

public class FDItemFood extends ItemFood {

    private final String foodId;
    private final FDNutrition.Food food;

    public FDItemFood(int id, String texture, FDNutrition.Food food) {
        super(id, Material.bread, food.satiation(), food.nutrition(), food.sugarContent(),
                food.protein() > 0, food.essentialFats() > 0, food.phytonutrients() > 0, texture);
        this.foodId = texture;
        this.food = food;

        if (food.source().isPlantProduct()) {
            setPlantProduct();
        }

        if (food.source().isAnimalProduct()) {
            setAnimalProduct();
        }
    }

    @Override
    protected void onEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onEaten(stack, world, player);
        FDFoodEffects.apply(foodId, stack, world, player);
    }

    public String getFoodId() {
        return foodId;
    }

    @Override
    public int getPhytonutrients() {
        return food.phytonutrients();
    }

    @Override
    public int getProtein() {
        return food.protein();
    }

    @Override
    public int getEssentialFats() {
        return food.essentialFats();
    }

    @Override
    public int getInsulinResponse() {
        return food.insulinResponse();
    }
}
