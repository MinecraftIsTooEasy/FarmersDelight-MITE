package vectorwing.farmersdelight.integration.emi;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.compat.FutureMITECompat;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import vectorwing.farmersdelight.recipe.CuttingTool;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiInfoRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static vectorwing.farmersdelight.registry.FDBlocks.getItem;

public final class FDEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(FDRecipeCategories.COOKING);
        registry.addCategory(FDRecipeCategories.CUTTING);

        ItemBlock cookingPot = getItem("cooking_pot");
        if (cookingPot != null) {
            registry.addWorkstation(FDRecipeCategories.COOKING, EmiStack.of(cookingPot));
        }
        registry.addWorkstation(FDRecipeCategories.CUTTING, EmiStack.of(new ItemStack(FDBlocks.CUTTING_BOARD)));

        for (FDSpecialRecipeManager.CookingRecipe recipe : FDSpecialRecipeManager.cookingRecipes()) {
            registry.addRecipe(CookingPotEmiRecipe.from(recipe));
        }

        Map<CuttingTool, EmiIngredient> tools = new EnumMap<>(CuttingTool.class);
        for (FDSpecialRecipeManager.CuttingRecipe recipe : FDSpecialRecipeManager.cuttingRecipes()) {
            EmiIngredient tool = tools.computeIfAbsent(recipe.tool(), ignored -> findTools(recipe));
            registry.addRecipe(CuttingEmiRecipe.from(recipe, tool));
        }

        registerInformation(registry);
    }

    private static void registerInformation(EmiRegistry registry) {
        addInformation(registry, "dough", FDItems.WHEAT_DOUGH);
        addInformation(registry, "straw", FDItems.STRAW);
        addInformation(registry, "ham", FDItems.HAM, FDItems.SMOKED_HAM);
        addInformation(registry, "knife", FDItems.FLINT_KNIFE, FDItems.IRON_KNIFE,
                FDItems.GOLDEN_KNIFE, FDItems.COPPER_KNIFE, FDItems.SILVER_KNIFE,
                FDItems.ANCIENT_METAL_KNIFE, FDItems.MITHRIL_KNIFE, FDItems.ADAMANTIUM_KNIFE);
        addInformation(registry, "wild_cabbages", FDBlocks.getItem("wild_cabbages"),
                FDItems.CABBAGE, FDItems.CABBAGE_LEAF);
        addInformation(registry, "wild_carrots", FDBlocks.getItem("wild_carrots"), Item.carrot);
        addInformation(registry, "wild_onions", FDBlocks.getItem("wild_onions"), FDItems.ONION);
        addInformation(registry, "wild_potatoes", FDBlocks.getItem("wild_potatoes"), Item.potato);
        addInformation(registry, "wild_tomatoes", FDBlocks.getItem("wild_tomatoes"), FDItems.TOMATO);
        addInformation(registry, "wild_rice", FDBlocks.getItem("wild_rice"), FDItems.RICE,
                FDItems.RICE_PANICLE);

        List<EmiIngredient> beetrootItems = new ArrayList<>();
        beetrootItems.add(stack(FDBlocks.getItem("wild_beetroots")));
        ItemStack beetroot = FutureMITECompat.resolve("beetroot");
        if (beetroot != null) {
            beetrootItems.add(EmiStack.of(beetroot));
        }
        addInformation(registry, "wild_beetroots", beetrootItems);
    }

    private static void addInformation(EmiRegistry registry, String id, Item... items) {
        List<EmiIngredient> ingredients = new ArrayList<>(items.length);
        for (Item item : items) {
            ingredients.add(stack(item));
        }
        addInformation(registry, id, ingredients);
    }

    private static void addInformation(EmiRegistry registry, String id, List<EmiIngredient> ingredients) {
        registry.addRecipe(new EmiInfoRecipe(ingredients,
                List.of(Text.translatable("jei.farmersdelight.info." + id)),
                new ResourceLocation(FarmersDelightMod.MOD_ID, "info/" + id)));
    }

    private static EmiIngredient stack(Item item) {
        return EmiStack.of(new ItemStack(item));
    }

    private static EmiIngredient findTools(FDSpecialRecipeManager.CuttingRecipe recipe) {
        List<EmiIngredient> tools = new ArrayList<>();
        for (Item item : Item.itemsList) {
            if (item == null) continue;
            ItemStack stack = new ItemStack(item);
            if (!recipe.rejectsTool(stack)) {
                tools.add(EmiStack.of(stack));
            }
        }
        return EmiIngredient.of(tools);
    }
}
