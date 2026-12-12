package vectorwing.farmersdelight.integration.emi;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ResourceLocation;

import java.util.List;

public final class CuttingEmiRecipe implements EmiRecipe {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(FarmersDelightMod.MOD_ID, "textures/gui/jei/cutting_board.png");
    private static final int OUTPUT_GRID_X = 69;
    private static final int OUTPUT_GRID_Y = 3;

    private final ResourceLocation id;
    private final EmiIngredient tool;
    private final EmiIngredient input;
    private final List<EmiStack> outputs;

    public CuttingEmiRecipe(ResourceLocation id, EmiIngredient tool, EmiIngredient input, List<EmiStack> outputs) {
        this.id = id;
        this.tool = tool;
        this.input = input;
        this.outputs = List.copyOf(outputs);
    }

    public static CuttingEmiRecipe from(FDSpecialRecipeManager.CuttingRecipe recipe, EmiIngredient tool) {
        List<EmiIngredient> candidates = recipe.ingredient().candidates().stream()
                .<EmiIngredient>map(EmiStack::of)
                .toList();
        List<EmiStack> outputs = recipe.results().stream()
                .map(result -> EmiStack.of(result.stack()).setChance(result.chance()))
                .toList();
        return new CuttingEmiRecipe(new ResourceLocation(recipe.id()), tool, EmiIngredient.of(candidates), outputs);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return FDRecipeCategories.CUTTING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return List.of(input);
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return List.of(tool);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public int getDisplayWidth() {
        return 107;
    }

    @Override
    public int getDisplayHeight() {
        return 44;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(BACKGROUND, 0, 0, 107, 44, 4, 7);
        widgets.addSlot(tool, 11, 0).drawBack(false);
        widgets.addSlot(input, 11, 19).drawBack(false);

        int size = outputs.size();
        int centerX = size > 1 ? 1 : 10;
        int centerY = size > 2 ? 1 : 10;
        for (int index = 0; index < size; index++) {
            int xOffset = centerX + (index % 2 == 0 ? 0 : 19);
            int yOffset = centerY + (index / 2) * 19;
            EmiStack output = outputs.get(index);
            widgets.addSlot(output, OUTPUT_GRID_X + xOffset, OUTPUT_GRID_Y + yOffset)
                    .backgroundTexture(BACKGROUND, output.getChance() < 1.0F ? 18 : 0, 58)
                    .recipeContext(this);
        }
    }
}
