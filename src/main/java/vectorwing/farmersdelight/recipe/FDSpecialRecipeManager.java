package vectorwing.farmersdelight.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import moddedmite.rustedironcore.api.event.Handlers;
import net.minecraft.BlockBreakInfo;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.ItemTool;
import net.minecraft.NBTTagCompound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class FDSpecialRecipeManager {

    public static final String NON_SACRIFICIAL_TAG = "farmersdelight:non_sacrificial";

    public record CookingRecipe(String id, List<FDIngredient> ingredients, ItemStack result, ItemStack container, int cookingTime, float experience, String tab) {
    }

    public record CuttingResult(ItemStack stack, float chance) {
    }

    public record CuttingRecipe(String id, FDIngredient ingredient, List<CuttingResult> results, CuttingTool tool, String sound) {
        public boolean rejectsTool(ItemStack stack) {
            return stack == null || tool.rejects(stack);
        }

        public List<ItemStack> rollResults(Random random, int fortuneLevel) {
            List<ItemStack> rolled = new ArrayList<>();
            float fortuneBonus = 0.1F * fortuneLevel;
            for (CuttingResult result : results) {
                int count = 0;
                int max = Math.max(0, result.stack().stackSize);
                float chance = Math.min(1.0F, result.chance() + fortuneBonus);
                for (int i = 0; i < max; i++) {
                    if (random.nextFloat() <= chance) count++;
                }
                if (count > 0) {
                    ItemStack stack = result.stack().copy();
                    stack.stackSize = count;
                    rolled.add(stack);
                }
            }
            return rolled;
        }
    }

    private static final List<CookingRecipe> COOKING = new ArrayList<>();
    private static final List<CuttingRecipe> CUTTING = new ArrayList<>();

    public static void init() {
        Handlers.Sacrifice.registerNonSacrificialTag(NON_SACRIFICIAL_TAG);
    }

    public static void load() {
        COOKING.clear();
        CUTTING.clear();
        int expectedCooking = 0;
        int expectedCutting = 0;
        List<String> skipped = new ArrayList<>();
        for (String path : FDJsonRecipeLoader.readIndex()) {
            if (path.contains("/integration/")) continue;
            JsonObject root = FDJsonRecipeLoader.readObject(path);
            if (root == null || !root.has("type")) continue;
            String type = root.get("type").getAsString();
            if (type.equals("farmersdelight:cooking")) {
                expectedCooking++;
                int before = COOKING.size();
                readCooking(path, root);
                if (COOKING.size() == before) skipped.add(path);
            } else if (type.equals("farmersdelight:cutting")) {
                expectedCutting++;
                int before = CUTTING.size();
                readCutting(path, root);
                if (CUTTING.size() == before) skipped.add(path);
            }
        }
        System.out.println("[FarmersDelight] Special JSON: cooking=" + COOKING.size() + "/" + expectedCooking
                + ", cutting=" + CUTTING.size() + "/" + expectedCutting + ", skipped=" + skipped);
    }

    private static void readCooking(String path, JsonObject root) {
        List<FDIngredient> ingredients = readIngredients(root.getAsJsonArray("ingredients"));
        ItemStack result = readStack(root.get("result"));
        if (ingredients.isEmpty() || result == null) return;
        ItemStack container = root.has("container") ? readStack(root.get("container")) : null;
        int time = root.has("cookingtime") ? root.get("cookingtime").getAsInt() : 200;
        float experience = root.has("experience") ? root.get("experience").getAsFloat() : 0.0F;
        String tab = root.has("recipe_book_tab") ? root.get("recipe_book_tab").getAsString() : "misc";
        COOKING.add(new CookingRecipe(idFromPath(path), ingredients, result, container, time, experience, tab));
    }

    private static void readCutting(String path, JsonObject root) {
        List<FDIngredient> ingredients = readIngredients(root.getAsJsonArray("ingredients"));
        JsonArray output = root.getAsJsonArray("result");
        CuttingTool tool = readCuttingTool(root.get("tool"));
        if (ingredients.isEmpty() || output == null || tool == null) return;
        List<CuttingResult> results = new ArrayList<>();
        for (JsonElement element : output) {
            ItemStack stack = readStack(element);
            if (stack == null) return;
            float chance = element.isJsonObject() && element.getAsJsonObject().has("chance")
                    ? element.getAsJsonObject().get("chance").getAsFloat() : 1.0F;
            results.add(new CuttingResult(stack, chance));
        }
        if (!results.isEmpty()) {
            String sound = root.has("sound") ? root.get("sound").getAsString() : "";
            CUTTING.add(new CuttingRecipe(idFromPath(path), ingredients.get(0), results, tool, sound));
        }
    }

    private static CuttingTool readCuttingTool(JsonElement element) {
        if (element == null) return null;
        if (element.isJsonArray()) {
            for (JsonElement alternative : element.getAsJsonArray()) {
                CuttingTool tool = readCuttingTool(alternative);
                if (tool != null) return tool;
            }
            return null;
        }
        if (!element.isJsonObject()) return null;
        JsonObject object = element.getAsJsonObject();
        String value = object.has("action") ? object.get("action").getAsString()
                : object.has("tag") ? object.get("tag").getAsString() : "";
        value = value.toLowerCase(Locale.ROOT);
        if (value.contains("knife")) return CuttingTool.KNIFE;
        if (value.contains("pickaxe") || value.contains("pickaxes")) return CuttingTool.PICKAXE;
        if (value.contains("axe")) return CuttingTool.AXE;
        if (value.contains("shovel")) return CuttingTool.SHOVEL;
        if (value.contains("hoe") || value.contains("hoes")) return CuttingTool.HOE;
        if (value.contains("shear")) return CuttingTool.SHEARS;
        return null;
    }

    private static List<FDIngredient> readIngredients(JsonArray array) {
        List<FDIngredient> result = new ArrayList<>();
        if (array == null) return result;
        for (JsonElement element : array) {
            List<ItemStack> candidates = new ArrayList<>();
            if (element.isJsonArray()) {
                for (JsonElement alternative : element.getAsJsonArray()) {
                    candidates.addAll(FDItemResolver.resolveIngredientCandidates(alternative.getAsJsonObject()));
                }
            } else {
                candidates.addAll(FDItemResolver.resolveIngredientCandidates(element.getAsJsonObject()));
            }
            FDIngredient ingredient = new FDIngredient(candidates);
            if (ingredient.isEmpty()) return Collections.emptyList();
            result.add(ingredient);
        }
        return result;
    }

    private static ItemStack readStack(JsonElement element) {
        if (element == null) return null;
        if (element.isJsonPrimitive()) return FDItemResolver.resolve(element.getAsString());
        JsonObject object = element.getAsJsonObject();
        String id = object.has("item") ? object.get("item").getAsString()
                : object.has("id") ? object.get("id").getAsString() : null;
        ItemStack stack = FDItemResolver.resolve(id);
        if (stack != null) {
            if (object.has("count")) stack.stackSize = object.get("count").getAsInt();
            if (object.has("nbt")) applyScalarNbt(stack, object.getAsJsonObject("nbt"));
        }
        return stack;
    }

    private static void applyScalarNbt(ItemStack stack, JsonObject values) {
        NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
        for (var entry : values.entrySet()) {
            JsonElement value = entry.getValue();
            if (!value.isJsonPrimitive()) continue;
            JsonPrimitive primitive = value.getAsJsonPrimitive();
            if (primitive.isBoolean()) {
                tag.setBoolean(entry.getKey(), primitive.getAsBoolean());
            } else if (primitive.isString()) {
                tag.setString(entry.getKey(), primitive.getAsString());
            } else if (primitive.isNumber()) {
                tag.setInteger(entry.getKey(), primitive.getAsInt());
            }
        }
        stack.setTagCompound(tag);
    }

    public static CookingRecipe findCooking(List<ItemStack> inputs) {
        for (CookingRecipe recipe : COOKING) {
            if (matchesUnordered(recipe.ingredients(), inputs)) return recipe;
        }
        return null;
    }

    public static CookingRecipe findCookingById(String id) {
        for (CookingRecipe recipe : COOKING) if (recipe.id().equals(id)) return recipe;
        return null;
    }

    public static CookingRecipe findCookingByResult(ItemStack result) {
        if (result == null) return null;
        for (CookingRecipe recipe : COOKING) if (matches(recipe.result(), result)) return recipe;
        return null;
    }

    public static CuttingRecipe findCutting(ItemStack input) {
        if (input == null) return null;
        for (CuttingRecipe recipe : CUTTING) {
            if (recipe.ingredient().matches(input)) return recipe;
        }
        return null;
    }

    /**
     * Mirrors MITE's block-breaking decay for block inputs. Food and other
     * non-block ingredients retain Farmer's Delight's one-point tool cost.
     */
    public static int getCuttingToolDamage(ItemStack tool, ItemStack input) {
        if (!(tool.getItem() instanceof ItemTool itemTool)
                || !(input.getItem() instanceof ItemBlock inputBlock)) {
            return 1;
        }
        return itemTool.getToolDecayFromBreakingBlock(
                new BlockBreakInfo(inputBlock.getBlockID(), input.getItemSubtype()));
    }

    private static boolean matchesUnordered(List<FDIngredient> expected, List<ItemStack> actual) {
        if (expected.size() != actual.size()) return false;
        List<ItemStack> remaining = new ArrayList<>();
        for (ItemStack stack : actual) remaining.add(stack.copy());
        for (FDIngredient wanted : expected) {
            int index = -1;
            for (int i = 0; i < remaining.size(); i++) {
                if (wanted.matches(remaining.get(i))) {
                    index = i;
                    break;
                }
            }
            if (index < 0) return false;
            remaining.remove(index);
        }
        return true;
    }

    private static boolean matches(ItemStack expected, ItemStack actual) {
        return expected != null && actual != null && expected.itemID == actual.itemID
                && (expected.getItemSubtype() == 32767 || expected.getItemSubtype() == actual.getItemSubtype());
    }

    private static String idFromPath(String path) {
        String prefix = "data/farmersdelight/recipes/";
        String value = path.startsWith(prefix) ? path.substring(prefix.length()) : path;
        return "farmersdelight:" + value.substring(0, value.length() - ".json".length());
    }

    public static List<CookingRecipe> cookingRecipes() {
        return Collections.unmodifiableList(COOKING);
    }

    public static List<CuttingRecipe> cuttingRecipes() {
        return Collections.unmodifiableList(CUTTING);
    }

}
