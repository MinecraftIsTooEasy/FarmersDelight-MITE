package vectorwing.farmersdelight.registry;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FDNutrition {

    public enum FoodSource {
        PLANT(true, false),
        ANIMAL(false, true),
        MIXED(true, true);

        private final boolean plantProduct;
        private final boolean animalProduct;

        FoodSource(boolean plantProduct, boolean animalProduct) {
            this.plantProduct = plantProduct;
            this.animalProduct = animalProduct;
        }

        public boolean isPlantProduct() {
            return plantProduct;
        }

        public boolean isAnimalProduct() {
            return animalProduct;
        }
    }

    public record Food(int satiation, int nutrition, int sugarContent, int phytonutrients,
                       int protein, int essentialFats, int insulinResponse, FoodSource source) {
    }

    private static final Map<String, Food> FOODS = new LinkedHashMap<>();

    static {
        food("cabbage", 2, 2, 0, 8000, 0, 0, 0, FoodSource.PLANT);
        food("tomato", 1, 1, 0, 8000, 0, 0, 0, FoodSource.PLANT);
        food("onion", 2, 2, 0, 8000, 0, 0, 0, FoodSource.PLANT);
        food("fried_egg", 4, 4, 0, 0, 48000, 0, 0, FoodSource.ANIMAL);
        food("milk_bottle", 0, 0, 0, 0, 8000, 0, 0, FoodSource.ANIMAL);
        food("hot_cocoa", 0, 0, 1000, 0, 8000, 0, 4800, FoodSource.MIXED);
        food("apple_cider", 0, 0, 3000, 16000, 0, 0, 14400, FoodSource.PLANT);
        food("melon_juice", 0, 0, 5000, 32000, 0, 0, 24000, FoodSource.PLANT);
        food("tomato_sauce", 4, 4, 0, 16000, 0, 0, 0, FoodSource.PLANT);
        food("wheat_dough", 2, 2, 0, 0, 0, 0, 0, FoodSource.PLANT);
        food("raw_pasta", 2, 2, 0, 0, 0, 0, 0, FoodSource.PLANT);
        food("pumpkin_slice", 3, 3, 0, 4000, 0, 0, 0, FoodSource.PLANT);
        food("cabbage_leaf", 1, 1, 0, 4000, 0, 0, 0, FoodSource.PLANT);
        food("minced_beef", 2, 2, 0, 0, 20000, 0, 0, FoodSource.ANIMAL);
        food("beef_patty", 4, 4, 0, 0, 40000, 0, 0, FoodSource.ANIMAL);
        food("chicken_cuts", 1, 1, 0, 0, 12000, 0, 0, FoodSource.ANIMAL);
        food("cooked_chicken_cuts", 3, 3, 0, 0, 24000, 0, 0, FoodSource.ANIMAL);
        food("bacon", 2, 2, 0, 0, 16000, 0, 0, FoodSource.ANIMAL);
        food("cooked_bacon", 4, 4, 0, 0, 32000, 0, 0, FoodSource.ANIMAL);
        food("cod_slice", 1, 1, 0, 0, 12000, 12000, 0, FoodSource.ANIMAL);
        food("cooked_cod_slice", 3, 3, 0, 0, 24000, 24000, 0, FoodSource.ANIMAL);
        food("salmon_slice", 1, 1, 0, 0, 20000, 20000, 0, FoodSource.ANIMAL);
        food("cooked_salmon_slice", 3, 3, 0, 0, 40000, 40000, 0, FoodSource.ANIMAL);
        food("mutton_chops", 1, 1, 0, 0, 12000, 0, 0, FoodSource.ANIMAL);
        food("cooked_mutton_chops", 3, 3, 0, 0, 24000, 0, 0, FoodSource.ANIMAL);
        food("ham", 5, 5, 0, 0, 40000, 0, 0, FoodSource.ANIMAL);
        food("smoked_ham", 10, 10, 0, 0, 80000, 0, 0, FoodSource.ANIMAL);
        food("pie_crust", 2, 2, 0, 0, 8000, 0, 0, FoodSource.MIXED);
        food("cake_slice", 2, 2, 0, 0, 16000, 0, 0, FoodSource.MIXED);
        food("pumpkin_pie_slice", 3, 3, 250, 12000, 12000, 0, 1200, FoodSource.MIXED);
        food("apple_pie_slice", 3, 3, 1250, 6000, 2000, 0, 6000, FoodSource.MIXED);
        food("sweet_berry_cheesecake_slice", 3, 3, 1500, 12000, 6000, 0, 7200, FoodSource.MIXED);
        food("chocolate_pie_slice", 3, 3, 500, 0, 8000, 0, 2400, FoodSource.MIXED);
        food("sweet_berry_cookie", 2, 2, 125, 1000, 0, 0, 600, FoodSource.PLANT);
        food("honey_cookie", 2, 2, 125, 0, 0, 0, 600, FoodSource.PLANT);
        food("melon_popsicle", 3, 3, 4000, 32000, 0, 0, 19200, FoodSource.PLANT);
        food("glow_berry_custard", 7, 7, 2000, 8000, 32000, 0, 9600, FoodSource.MIXED);
        food("fruit_salad", 6, 6, 5000, 44000, 0, 0, 24000, FoodSource.PLANT);
        food("mixed_salad", 6, 6, 0, 32000, 0, 0, 0, FoodSource.PLANT);
        food("nether_salad", 5, 5, 0, 0, 0, 0, 0, FoodSource.PLANT);
        food("barbecue_stick", 8, 8, 0, 16000, 32000, 0, 0, FoodSource.MIXED);
        food("egg_sandwich", 8, 8, 0, 0, 96000, 0, 0, FoodSource.MIXED);
        food("chicken_sandwich", 10, 10, 0, 24000, 48000, 0, 0, FoodSource.MIXED);
        food("hamburger", 11, 11, 0, 24000, 40000, 0, 0, FoodSource.MIXED);
        food("bacon_sandwich", 10, 10, 0, 16000, 32000, 0, 0, FoodSource.MIXED);
        food("mutton_wrap", 10, 10, 0, 16000, 48000, 0, 0, FoodSource.MIXED);
        food("dumplings", 8, 8, 0, 16000, 32000, 0, 0, FoodSource.MIXED);
        food("stuffed_potato", 10, 10, 0, 0, 80000, 0, 0, FoodSource.MIXED);
        food("cabbage_rolls", 5, 5, 0, 8000, 32000, 0, 0, FoodSource.MIXED);
        food("salmon_roll", 7, 7, 0, 0, 20000, 20000, 0, FoodSource.MIXED);
        food("cod_roll", 7, 7, 0, 0, 12000, 12000, 0, FoodSource.MIXED);
        food("kelp_roll", 12, 12, 0, 16000, 0, 0, 0, FoodSource.PLANT);
        food("kelp_roll_slice", 6, 6, 0, 5333, 0, 0, 0, FoodSource.PLANT);
        food("cooked_rice", 6, 6, 0, 0, 0, 0, 0, FoodSource.PLANT);
        food("bone_broth", 8, 8, 0, 8000, 8000, 0, 0, FoodSource.MIXED);
        food("beef_stew", 12, 12, 0, 16000, 80000, 0, 0, FoodSource.MIXED);
        food("chicken_soup", 12, 12, 0, 40000, 48000, 0, 0, FoodSource.MIXED);
        food("vegetable_soup", 12, 12, 0, 40000, 0, 0, 0, FoodSource.PLANT);
        food("fish_stew", 12, 12, 0, 24000, 32000, 32000, 0, FoodSource.MIXED);
        food("onion_soup", 12, 12, 0, 16000, 8000, 0, 0, FoodSource.MIXED);
        food("fried_rice", 12, 12, 0, 24000, 24000, 0, 0, FoodSource.MIXED);
        food("pumpkin_soup", 14, 14, 0, 12000, 72000, 0, 0, FoodSource.MIXED);
        food("baked_cod_stew", 14, 14, 0, 8000, 80000, 48000, 0, FoodSource.MIXED);
        food("noodle_soup", 14, 14, 0, 8000, 112000, 0, 0, FoodSource.MIXED);
        food("bacon_and_eggs", 10, 10, 0, 0, 160000, 0, 0, FoodSource.ANIMAL);
        food("pasta_with_meatballs", 12, 12, 0, 16000, 40000, 0, 0, FoodSource.MIXED);
        food("pasta_with_mutton_chop", 12, 12, 0, 16000, 48000, 0, 0, FoodSource.MIXED);
        food("mushroom_rice", 12, 12, 0, 16000, 0, 0, 0, FoodSource.PLANT);
        food("roasted_mutton_chops", 14, 14, 0, 24000, 24000, 0, 0, FoodSource.MIXED);
        food("vegetable_noodles", 14, 14, 0, 40000, 0, 0, 0, FoodSource.PLANT);
        food("steak_and_potatoes", 12, 12, 0, 8000, 80000, 0, 0, FoodSource.MIXED);
        food("ratatouille", 10, 10, 0, 48000, 0, 0, 0, FoodSource.PLANT);
        food("squid_ink_pasta", 14, 14, 0, 8000, 48000, 32000, 0, FoodSource.MIXED);
        food("grilled_salmon", 14, 14, 0, 24000, 80000, 80000, 0, FoodSource.MIXED);
        food("roast_chicken", 14, 14, 0, 10000, 18000, 0, 0, FoodSource.MIXED);
        food("stuffed_pumpkin", 14, 14, 250, 12000, 0, 0, 1200, FoodSource.PLANT);
        food("honey_glazed_ham", 14, 14, 1250, 8000, 20000, 0, 6000, FoodSource.MIXED);
        food("shepherds_pie", 14, 14, 0, 4000, 44000, 0, 0, FoodSource.MIXED);
        food("gleaming_salad", 14, 14, 750, 18000, 0, 0, 3600, FoodSource.PLANT);
        food("dog_food", 4, 4, 116, 555, 555, 0, 555, FoodSource.MIXED);
    }

    private static void food(String id, int satiation, int nutrition, int sugarContent, int phytonutrients, int protein, int essentialFats, int insulinResponse, FoodSource source) {
        FOODS.put(id, new Food(satiation, nutrition, sugarContent, phytonutrients, protein, essentialFats, insulinResponse, source));
    }

    public static Food get(String id) {
        return FOODS.get(id);
    }
}
