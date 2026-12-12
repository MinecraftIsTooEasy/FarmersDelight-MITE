package vectorwing.farmersdelight.integration.emi;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.registry.FDBlocks;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;

import static vectorwing.farmersdelight.registry.FDBlocks.getItem;

public final class FDRecipeCategories {

    private static final ResourceLocation SIMPLIFIED_TEXTURES = new ResourceLocation(FarmersDelightMod.MOD_ID, "textures/gui/emi/simplified.png");

    public static final EmiRecipeCategory COOKING = new EmiRecipeCategory(new ResourceLocation(FarmersDelightMod.MOD_ID, "cooking"), cookingPotIcon(), new EmiTexture(SIMPLIFIED_TEXTURES, 0, 0, 16, 16, 16, 16, 48, 16));
    public static final EmiRecipeCategory CUTTING = new EmiRecipeCategory(new ResourceLocation(FarmersDelightMod.MOD_ID, "cutting"), EmiStack.of(new ItemStack(FDBlocks.CUTTING_BOARD)), new EmiTexture(SIMPLIFIED_TEXTURES, 16, 0, 16, 16, 16, 16, 48, 16));

    private static EmiStack cookingPotIcon() {
        ItemBlock cookingPot = getItem("cooking_pot");
        return cookingPot == null ? EmiStack.EMPTY : EmiStack.of(cookingPot);
    }
}
