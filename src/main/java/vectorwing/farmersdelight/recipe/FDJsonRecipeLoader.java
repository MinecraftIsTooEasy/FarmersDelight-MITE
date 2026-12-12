package vectorwing.farmersdelight.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.FurnaceRecipes;
import net.minecraft.ItemStack;
import net.minecraft.Item;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FDJsonRecipeLoader {

    private static final String INDEX = "data/farmersdelight/recipes/_index.txt";
    private static final Map<Integer, Integer> COOKING_TIMES = new HashMap<>();

    public static void init() {
    }

    public static void register(RecipeRegistryEvent event) {
        registerCraftingRecipes(event);
        registerSmeltingRecipes();
    }

    private static void registerCraftingRecipes(RecipeRegistryEvent event) {
        int jsonRecipes = 0;
        int variants = 0;
        int skipped = 0;
        List<String> skippedPaths = new ArrayList<>();
        for (String path : readIndex()) {
            if (isDeferredIntegration(path)) continue;
            JsonObject root = readObject(path);
            if (root == null || !root.has("type")) {
                continue;
            }
            root = resolveConditionalRecipe(root);
            if (root == null || !root.has("type")) continue;
            String type = root.get("type").getAsString();
            if (type.equals("minecraft:crafting_shaped")) {
                jsonRecipes++;
                int registered = registerShaped(event, root);
                variants += registered;
                if (registered == 0) {
                    skipped++;
                    skippedPaths.add(path);
                }
            } else if (type.equals("minecraft:crafting_shapeless")) {
                jsonRecipes++;
                int registered = registerShapeless(event, root);
                variants += registered;
                if (registered == 0) {
                    skipped++;
                    skippedPaths.add(path);
                }
            }
        }
        ItemStack dough = FDItemResolver.resolve("farmersdelight:wheat_dough");
        if (dough != null) event.registerShapelessRecipe(dough, true, Item.wheat, Item.bowlWater);
        System.out.println("[FarmersDelight] Crafting JSON: " + (jsonRecipes - skipped) + "/" + jsonRecipes
                + " recipes loaded as " + variants + " tag-expanded variants; skipped=" + skippedPaths);
    }

    private static void registerSmeltingRecipes() {
        COOKING_TIMES.clear();
        int jsonRecipes = 0;
        int variants = 0;
        int skipped = 0;
        for (String path : readIndex()) {
            if (isDeferredIntegration(path)) continue;
            JsonObject root = readObject(path);
            if (root == null || !root.has("type")) continue;
            String type = root.get("type").getAsString();
            if (!type.equals("minecraft:smelting") && !type.equals("minecraft:smoking")
                    && !type.equals("minecraft:campfire_cooking") && !type.equals("minecraft:blasting")) continue;
            jsonRecipes++;
            JsonElement ingredientElement = root.get("ingredient");
            List<ItemStack> inputs = ingredientElement == null ? List.of() : resolveIngredientCandidates(ingredientElement);
            ItemStack output = result(root);
            if (inputs.isEmpty() || output == null) {
                skipped++;
                continue;
            }
            for (ItemStack input : inputs) {
                FurnaceRecipes.smelting().addSmelting(input.itemID, output.copy());
                COOKING_TIMES.put(input.itemID, root.has("cookingtime")
                        ? root.get("cookingtime").getAsInt() : 200);
                variants++;
            }
        }
        System.out.println("[FarmersDelight] Furnace JSON: " + (jsonRecipes - skipped) + "/" + jsonRecipes
                + " recipes loaded as " + variants + " tag-expanded variants; skipped=" + skipped);
    }

    public static int getCookingTime(ItemStack input, int fallback) {
        if (input == null) return fallback;
        return COOKING_TIMES.getOrDefault(input.itemID, fallback);
    }

    private static int registerShaped(RecipeRegistryEvent event, JsonObject root) {
        ItemStack output = result(root);
        JsonArray pattern = root.getAsJsonArray("pattern");
        JsonObject key = root.getAsJsonObject("key");
        if (output == null || pattern == null || key == null) {
            return 0;
        }

        List<Object> patternRows = new ArrayList<>();
        for (JsonElement row : pattern) {
            patternRows.add(row.getAsString());
        }
        List<Character> symbols = new ArrayList<>();
        List<List<ItemStack>> choices = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : key.entrySet()) {
            List<ItemStack> candidates = resolveIngredientCandidates(entry.getValue());
            if (candidates.isEmpty()) return 0;
            symbols.add(entry.getKey().charAt(0));
            choices.add(candidates);
        }
        return registerShapedVariants(event, output, patternRows, symbols, choices, 0, new ArrayList<>());
    }

    private static int registerShapedVariants(RecipeRegistryEvent event, ItemStack output,
                                              List<Object> patternRows, List<Character> symbols,
                                              List<List<ItemStack>> choices, int index,
                                              List<ItemStack> selected) {
        if (index == choices.size()) {
            List<Object> inputs = new ArrayList<>(patternRows);
            for (int i = 0; i < symbols.size(); i++) {
                inputs.add(symbols.get(i));
                inputs.add(selected.get(i));
            }
            event.registerShapedRecipe(output.copy(), true, inputs.toArray());
            return 1;
        }
        int count = 0;
        for (ItemStack candidate : choices.get(index)) {
            selected.add(candidate);
            count += registerShapedVariants(event, output, patternRows, symbols, choices, index + 1, selected);
            selected.remove(selected.size() - 1);
        }
        return count;
    }

    private static int registerShapeless(RecipeRegistryEvent event, JsonObject root) {
        ItemStack output = result(root);
        JsonArray ingredients = root.getAsJsonArray("ingredients");
        if (output == null || ingredients == null) {
            return 0;
        }
        List<List<ItemStack>> choices = new ArrayList<>();
        for (JsonElement element : ingredients) {
            List<ItemStack> candidates = resolveIngredientCandidates(element);
            if (candidates.isEmpty()) return 0;
            choices.add(candidates);
        }
        return registerShapelessVariants(event, output, choices, 0, new ArrayList<>());
    }

    private static int registerShapelessVariants(RecipeRegistryEvent event, ItemStack output,
                                                 List<List<ItemStack>> choices, int index,
                                                 List<Object> selected) {
        if (index == choices.size()) {
            event.registerShapelessRecipe(output.copy(), true, selected.toArray());
            return 1;
        }
        int count = 0;
        for (ItemStack candidate : choices.get(index)) {
            selected.add(candidate);
            count += registerShapelessVariants(event, output, choices, index + 1, selected);
            selected.remove(selected.size() - 1);
        }
        return count;
    }

    private static List<ItemStack> resolveIngredientCandidates(JsonElement element) {
        if (element.isJsonArray()) {
            List<ItemStack> result = new ArrayList<>();
            for (JsonElement alternative : element.getAsJsonArray()) {
                result.addAll(resolveIngredientCandidates(alternative));
            }
            return result;
        }
        return FDItemResolver.resolveIngredientCandidates(element.getAsJsonObject());
    }

    private static ItemStack result(JsonObject root) {
        JsonElement element = root.get("result");
        if (element == null) {
            return null;
        }
        if (element.isJsonPrimitive()) {
            return FDItemResolver.resolve(element.getAsString());
        }
        JsonObject result = element.getAsJsonObject();
        String id = result.has("item") ? result.get("item").getAsString()
                : result.has("id") ? result.get("id").getAsString() : null;
        ItemStack stack = FDItemResolver.resolve(id);
        if (stack != null && result.has("count")) {
            stack.stackSize = result.get("count").getAsInt();
        }
        return stack;
    }

    static List<String> readIndex() {
        List<String> paths = new ArrayList<>();
        try (InputStream stream = FDJsonRecipeLoader.class.getClassLoader().getResourceAsStream(INDEX)) {
            if (stream == null) return paths;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) paths.add(line.trim());
                }
            }
        } catch (Exception ignored) {
        }
        return paths;
    }

    static JsonObject readObject(String path) {
        try (InputStream stream = FDJsonRecipeLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (stream == null) return null;
            return new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static JsonObject resolveConditionalRecipe(JsonObject root) {
        if (!"forge:conditional".equals(root.get("type").getAsString())) return root;
        JsonArray recipes = root.getAsJsonArray("recipes");
        if (recipes == null) return null;
        for (JsonElement element : recipes) {
            JsonObject entry = element.getAsJsonObject();
            if (!conditionsSupported(entry.getAsJsonArray("conditions"))) continue;
            JsonObject recipe = entry.getAsJsonObject("recipe");
            if (recipe != null) return recipe;
        }
        return null;
    }

    private static boolean conditionsSupported(JsonArray conditions) {
        if (conditions == null) return true;
        for (JsonElement element : conditions) {
            JsonObject condition = element.getAsJsonObject();
            String type = condition.has("type") ? condition.get("type").getAsString() : "";
            if (!"farmersdelight:vanilla_crates_enabled".equals(type)) return false;
        }
        return true;
    }

    private static boolean isDeferredIntegration(String path) {
        return path.contains("/integration/");
    }

}
