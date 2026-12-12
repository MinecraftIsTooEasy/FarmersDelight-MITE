package vectorwing.farmersdelight.registry;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.creativetab.FDCreativeTabs;
import vectorwing.farmersdelight.item.FDItemFood;
import vectorwing.farmersdelight.item.FDSimpleItem;
import vectorwing.farmersdelight.item.FDKnifeItem;
import vectorwing.farmersdelight.item.FDPlantableFood;
import vectorwing.farmersdelight.item.FDPlantableItem;
import vectorwing.farmersdelight.item.FDDrinkItem;
import vectorwing.farmersdelight.item.FDSlowFoodItem;
import vectorwing.farmersdelight.item.DogFoodItem;
import vectorwing.farmersdelight.item.HorseFeedItem;
import vectorwing.farmersdelight.item.RottenTomatoItem;
import vectorwing.farmersdelight.item.RiceItem;
import net.minecraft.Item;
import net.minecraft.Material;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class FDItems {

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item APPLE_CIDER = item("apple_cider");
    public static final Item APPLE_PIE_SLICE = item("apple_pie_slice");
    public static final Item BACON = item("bacon");
    public static final Item BACON_AND_EGGS = item("bacon_and_eggs");
    public static final Item BACON_SANDWICH = item("bacon_sandwich");
    public static final Item BAKED_COD_STEW = item("baked_cod_stew");
    public static final Item BARBECUE_STICK = item("barbecue_stick");
    public static final Item BEEF_PATTY = item("beef_patty");
    public static final Item BEEF_STEW = item("beef_stew");
    public static final Item BONE_BROTH = item("bone_broth");
    public static final Item CABBAGE = item("cabbage");
    public static final Item CABBAGE_LEAF = item("cabbage_leaf");
    public static final Item CABBAGE_ROLLS = item("cabbage_rolls");
    public static final Item CABBAGE_SEEDS = item("cabbage_seeds");
    public static final Item CAKE_SLICE = item("cake_slice");
    public static final Item CANVAS = item("canvas");
    public static final Item CHICKEN_CUTS = item("chicken_cuts");
    public static final Item CHICKEN_SANDWICH = item("chicken_sandwich");
    public static final Item CHICKEN_SOUP = item("chicken_soup");
    public static final Item CHOCOLATE_PIE_SLICE = item("chocolate_pie_slice");
    public static final Item COD_ROLL = item("cod_roll");
    public static final Item COD_SLICE = item("cod_slice");
    public static final Item COOKED_BACON = item("cooked_bacon");
    public static final Item COOKED_CHICKEN_CUTS = item("cooked_chicken_cuts");
    public static final Item COOKED_COD_SLICE = item("cooked_cod_slice");
    public static final Item COOKED_MUTTON_CHOPS = item("cooked_mutton_chops");
    public static final Item COOKED_RICE = item("cooked_rice");
    public static final Item COOKED_SALMON_SLICE = item("cooked_salmon_slice");
    public static final Item ADAMANTIUM_KNIFE = item("adamantium_knife");
    public static final Item ANCIENT_METAL_KNIFE = item("ancient_metal_knife");
    public static final Item COPPER_KNIFE = item("copper_knife");
    public static final Item DEBUG_PUMPKIN_PIE = item("debug_pumpkin_pie");
    public static final Item DOG_FOOD = item("dog_food");
    public static final Item DUMPLINGS = item("dumplings");
    public static final Item EGG_SANDWICH = item("egg_sandwich");
    public static final Item FISH_STEW = item("fish_stew");
    public static final Item FLINT_KNIFE = item("flint_knife");
    public static final Item FRIED_EGG = item("fried_egg");
    public static final Item FRIED_RICE = item("fried_rice");
    public static final Item FRUIT_SALAD = item("fruit_salad");
    public static final Item GLEAMING_SALAD = item("gleaming_salad");
    public static final Item GLOW_BERRY_CUSTARD = item("glow_berry_custard");
    public static final Item GOLDEN_KNIFE = item("golden_knife");
    public static final Item GRILLED_SALMON = item("grilled_salmon");
    public static final Item HAM = item("ham");
    public static final Item HAMBURGER = item("hamburger");
    public static final Item HONEY_COOKIE = item("honey_cookie");
    public static final Item HONEY_GLAZED_HAM = item("honey_glazed_ham");
    public static final Item HORSE_FEED = item("horse_feed");
    public static final Item HOT_COCOA = item("hot_cocoa");
    public static final Item IRON_KNIFE = item("iron_knife");
    public static final Item KELP_ROLL = item("kelp_roll");
    public static final Item KELP_ROLL_SLICE = item("kelp_roll_slice");
    public static final Item MELON_JUICE = item("melon_juice");
    public static final Item MELON_POPSICLE = item("melon_popsicle");
    public static final Item MILK_BOTTLE = item("milk_bottle");
    public static final Item MINCED_BEEF = item("minced_beef");
    public static final Item MITHRIL_KNIFE = item("mithril_knife");
    public static final Item MIXED_SALAD = item("mixed_salad");
    public static final Item MUSHROOM_RICE = item("mushroom_rice");
    public static final Item MUTTON_CHOPS = item("mutton_chops");
    public static final Item MUTTON_WRAP = item("mutton_wrap");
    public static final Item NETHER_SALAD = item("nether_salad");
    public static final Item NOODLE_SOUP = item("noodle_soup");
    public static final Item ONION = item("onion");
    public static final Item ONION_SOUP = item("onion_soup");
    public static final Item PASTA_WITH_MEATBALLS = item("pasta_with_meatballs");
    public static final Item PASTA_WITH_MUTTON_CHOP = item("pasta_with_mutton_chop");
    public static final Item PIE_CRUST = item("pie_crust");
    public static final Item PUMPKIN_PIE_SLICE = item("pumpkin_pie_slice");
    public static final Item PUMPKIN_SLICE = item("pumpkin_slice");
    public static final Item PUMPKIN_SOUP = item("pumpkin_soup");
    public static final Item RATATOUILLE = item("ratatouille");
    public static final Item RAW_PASTA = item("raw_pasta");
    public static final Item RICE = item("rice");
    public static final Item RICE_PANICLE = item("rice_panicle");
    public static final Item ROAST_CHICKEN = item("roast_chicken");
    public static final Item ROASTED_MUTTON_CHOPS = item("roasted_mutton_chops");
    public static final Item ROTTEN_TOMATO = item("rotten_tomato");
    public static final Item SALMON_ROLL = item("salmon_roll");
    public static final Item SALMON_SLICE = item("salmon_slice");
    public static final Item SHEPHERDS_PIE = item("shepherds_pie");
    public static final Item SILVER_KNIFE = item("silver_knife");
    public static final Item SMOKED_HAM = item("smoked_ham");
    public static final Item SQUID_INK_PASTA = item("squid_ink_pasta");
    public static final Item STEAK_AND_POTATOES = item("steak_and_potatoes");
    public static final Item STRAW = item("straw");
    public static final Item STUFFED_POTATO = item("stuffed_potato");
    public static final Item STUFFED_PUMPKIN = item("stuffed_pumpkin");
    public static final Item SWEET_BERRY_CHEESECAKE_SLICE = item("sweet_berry_cheesecake_slice");
    public static final Item SWEET_BERRY_COOKIE = item("sweet_berry_cookie");
    public static final Item TOMATO = item("tomato");
    public static final Item TOMATO_SAUCE = item("tomato_sauce");
    public static final Item TOMATO_SEEDS = item("tomato_seeds");
    public static final Item TREE_BARK = item("tree_bark");
    public static final Item VEGETABLE_NOODLES = item("vegetable_noodles");
    public static final Item VEGETABLE_SOUP = item("vegetable_soup");
    public static final Item WHEAT_DOUGH = item("wheat_dough");

    public static void register(ItemRegistryEvent event) {
        ITEMS.forEach((name, item) ->
            event.register(FarmersDelightMod.MOD_ID, FarmersDelightMod.MOD_ID + ":" + name,
                    name, item, name.equals("debug_pumpkin_pie") ? null : FDCreativeTabs.ITEMS));
    }

    private static Item item(String name) {
        FDNutrition.Food food = FDNutrition.get(name);
        Item item;
        if (name.equals("cabbage_seeds")) {
            item = new FDPlantableItem(IdUtil.getNextItemID(), name, "cabbages");
        } else if (name.equals("tomato_seeds")) {
            item = new FDPlantableItem(IdUtil.getNextItemID(), name, "budding_tomatoes");
        } else if (name.equals("rice")) {
            item = new RiceItem(IdUtil.getNextItemID(), name);
        } else if (name.equals("onion") && food != null) {
            item = new FDPlantableFood(IdUtil.getNextItemID(), name, "onions", food);
        } else if (name.endsWith("_knife")) {
            item = new FDKnifeItem(IdUtil.getNextItemID(), knifeMaterial(name));
        } else if (name.equals("dog_food") && food != null) {
            item = new DogFoodItem(IdUtil.getNextItemID(), name, food);
        } else if (name.equals("horse_feed")) {
            item = new HorseFeedItem(IdUtil.getNextItemID(), name);
        } else if (name.equals("rotten_tomato")) {
            item = new RottenTomatoItem(IdUtil.getNextItemID(), name);
        } else if (food != null && Set.of("milk_bottle", "hot_cocoa", "apple_cider", "melon_juice",
                "bone_broth").contains(name)) {
            item = new FDDrinkItem(IdUtil.getNextItemID(), name, food);
        } else if (food != null && name.equals("kelp_roll")) {
            item = new FDSlowFoodItem(IdUtil.getNextItemID(), name, food);
        } else if (food != null) {
            item = new FDItemFood(IdUtil.getNextItemID(), name, food);
        } else {
            item = new FDSimpleItem(IdUtil.getNextItemID(), name);
        }
        if (name.equals("horse_feed")) item.setMaxStackSize(16);
        configureContainer(name, item);
        if (item instanceof FDItemFood foodItem && FDFoodEffects.shouldAlwaysEat(name)) {
            foodItem.setAlwaysEdible();
        }
        ITEMS.put(name, item);
        return item;
    }

    private static void configureContainer(String name, Item item) {
        if (Set.of("milk_bottle", "hot_cocoa", "apple_cider", "melon_juice", "glow_berry_custard").contains(name)) {
            item.setContainerItem(Item.glassBottle);
            // MITE filled glass bottles are unstackable, as with water and potions.
            item.setMaxStackSize(1);
            return;
        }
        if (Set.of("tomato_sauce", "fruit_salad", "mixed_salad", "nether_salad", "cooked_rice",
                "bone_broth", "beef_stew", "chicken_soup", "vegetable_soup", "fish_stew", "fried_rice",
                "pumpkin_soup", "baked_cod_stew", "noodle_soup", "onion_soup", "bacon_and_eggs",
                "pasta_with_meatballs", "pasta_with_mutton_chop", "mushroom_rice", "roasted_mutton_chops",
                "vegetable_noodles", "steak_and_potatoes", "ratatouille", "squid_ink_pasta", "grilled_salmon",
                "roast_chicken", "stuffed_pumpkin", "honey_glazed_ham", "shepherds_pie", "gleaming_salad",
                "dog_food").contains(name)) {
            item.setContainerItem(Item.bowlEmpty);
            // MITE ItemBowl allows 4 filled bowls; empty bowls retain their own limit of 16.
            item.setMaxStackSize(4);
        }
    }

    public static Item get(String name) {
        return ITEMS.get(name);
    }

    public static Map<String, Item> all() {
        return Collections.unmodifiableMap(ITEMS);
    }

    private static Material knifeMaterial(String name) {
        if (name.startsWith("flint")) return Material.flint;
        if (name.startsWith("golden")) return Material.gold;
        if (name.startsWith("copper")) return Material.copper;
        if (name.startsWith("silver")) return Material.silver;
        if (name.startsWith("ancient_metal")) return Material.ancient_metal;
        if (name.startsWith("mithril")) return Material.mithril;
        if (name.startsWith("adamantium")) return Material.adamantium;
        return Material.iron;
    }

}
