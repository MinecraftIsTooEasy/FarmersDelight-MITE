package vectorwing.farmersdelight.integration.emi;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import dev.emi.emi.EmiPort;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import shims.java.net.minecraft.client.gui.tooltip.TooltipComponent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class CookingPotEmiRecipe implements EmiRecipe {

    private static final ResourceLocation BACKGROUND = new ResourceLocation(FarmersDelightMod.MOD_ID, "textures/gui/jei/cooking_pot.png");
    private static final ResourceLocation WIDGETS = new ResourceLocation(FarmersDelightMod.MOD_ID, "textures/gui/cooking_pot.png");

    private final ResourceLocation id;
    private final List<EmiIngredient> inputs;
    private final EmiStack output;
    private final EmiStack container;
    private final int cookingTime;
    private final float experience;

    public CookingPotEmiRecipe(ResourceLocation id, List<EmiIngredient> inputs, EmiStack output, EmiStack container, int cookingTime, float experience) {
        this.id = id;
        this.inputs = List.copyOf(inputs);
        this.output = output;
        this.container = container;
        this.cookingTime = cookingTime;
        this.experience = experience;
    }

    public static CookingPotEmiRecipe from(FDSpecialRecipeManager.CookingRecipe recipe) {
        List<EmiIngredient> ingredients = new ArrayList<>();
        for (var ingredient : recipe.ingredients()) {
            List<EmiIngredient> choices = ingredient.candidates().stream()
                    .map(stack -> (EmiIngredient) EmiStack.of(stack))
                    .toList();
            ingredients.add(EmiIngredient.of(choices));
        }
        return new CookingPotEmiRecipe(parseId(recipe.id()), ingredients, EmiStack.of(recipe.result()), recipe.container() == null ? EmiStack.EMPTY : EmiStack.of(recipe.container()), recipe.cookingTime(), recipe.experience());
    }

    private static ResourceLocation parseId(String id) {
        String[] parts = id.split(":", 2);
        return parts.length == 2
                ? new ResourceLocation(parts[0], parts[1])
                : new ResourceLocation(FarmersDelightMod.MOD_ID, id);
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return FDRecipeCategories.COOKING;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiIngredient> getCatalysts() {
        return container.isEmpty() ? Collections.emptyList() : List.of(container);
    }

    @Override
    public List<EmiStack> getOutputs() {
        return List.of(output);
    }

    @Override
    public int getDisplayWidth() {
        return 116;
    }

    @Override
    public int getDisplayHeight() {
        return 56;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(BACKGROUND, 0, 0, 116, 56, 0, 0);

        for (int index = 0; index < Math.min(inputs.size(), 6); index++) {
            int x = (index % 3) * 18;
            int y = (index / 3) * 18;
            addSlot(widgets, inputs.get(index), x, y);
        }

        addSlot(widgets, output, 94, 9);
        addSlot(widgets, container, 62, 38);
        addSlot(widgets, output, 94, 38).recipeContext(this);

        int animationTime = Math.max(1, cookingTime) * 50;
        widgets.addAnimatedTexture(WIDGETS, 60, 9, 24, 17, 176, 15, animationTime, true, false, false);
        widgets.addTexture(WIDGETS, 18, 39, 17, 15, 176, 0);
        widgets.addTexture(WIDGETS, 64, 2, 8, 11, 176, 32);
        if (experience > 0.0F) {
            widgets.addTexture(WIDGETS, 63, 21, 9, 9, 176, 43);
        }

        widgets.add(widgets.addTooltip((mouseX, mouseY) -> {
            if (mouseX < 60 || mouseX >= 82 || mouseY < 2 || mouseY >= 30) {
                return List.of();
            }
            List<TooltipComponent> tooltip = new ArrayList<>();
            if (cookingTime > 0) {
                tooltip.add(TooltipComponent.of(EmiPort.ordered(
                        EmiPort.translatable("emi.cooking.time", cookingTime / 20))));
            }
            if (experience > 0.0F) {
                tooltip.add(TooltipComponent.of(EmiPort.ordered(
                        EmiPort.translatable("emi.cooking.experience", experience))));
            }
            return tooltip;
        }, 0, 0, 116, 56));
    }

    private static SlotWidget addSlot(WidgetHolder widgets, EmiIngredient ingredient, int x, int y) {
        return widgets.addSlot(ingredient, x, y).drawBack(false);
    }
}
