package vectorwing.farmersdelight.registry;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;
import net.minecraft.World;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FDFoodEffects {

    public static final int BRIEF = 600;
    public static final int SHORT = 1200;
    public static final int MEDIUM = 3600;
    public static final int LONG = 6000;

    private static final Map<String, Integer> NOURISHMENT = Map.ofEntries(
            Map.entry("cooked_rice", BRIEF),
            Map.entry("bone_broth", SHORT),
            Map.entry("bacon_and_eggs", SHORT),
            Map.entry("ratatouille", SHORT),
            Map.entry("beef_stew", MEDIUM),
            Map.entry("vegetable_soup", MEDIUM),
            Map.entry("fish_stew", MEDIUM),
            Map.entry("onion_soup", MEDIUM),
            Map.entry("chicken_soup", MEDIUM),
            Map.entry("fried_rice", MEDIUM),
            Map.entry("steak_and_potatoes", MEDIUM),
            Map.entry("pasta_with_meatballs", MEDIUM),
            Map.entry("pasta_with_mutton_chop", MEDIUM),
            Map.entry("mushroom_rice", MEDIUM),
            Map.entry("grilled_salmon", MEDIUM),
            Map.entry("pumpkin_soup", LONG),
            Map.entry("baked_cod_stew", LONG),
            Map.entry("noodle_soup", LONG),
            Map.entry("roasted_mutton_chops", LONG),
            Map.entry("vegetable_noodles", LONG),
            Map.entry("squid_ink_pasta", LONG),
            Map.entry("roast_chicken", LONG),
            Map.entry("stuffed_pumpkin", LONG),
            Map.entry("honey_glazed_ham", LONG),
            Map.entry("shepherds_pie", LONG),
            Map.entry("gleaming_salad", LONG)
    );
    private static final Set<String> RAW_HUNGER = Set.of("wheat_dough", "raw_pasta", "chicken_cuts");
    private static final Set<String> PIE_SPEED = Set.of("apple_pie_slice", "sweet_berry_cheesecake_slice",
            "chocolate_pie_slice", "pumpkin_pie_slice");

    public static void apply(String foodId, ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return;

        for (PotionEffect effect : getEffects(foodId)) {
            if (!isChanceEffect(foodId) || world.rand.nextFloat() < 0.3F) {
                player.addPotionEffect(effect);
            }
        }
        if (foodId.equals("melon_juice")) {
            player.heal(2.0F);
        } else if (foodId.equals("melon_popsicle")) {
            player.extinguish();
        } else if (foodId.equals("milk_bottle")) {
            removeRandomEffect(player, world, false);
        } else if (foodId.equals("hot_cocoa")) {
            removeRandomEffect(player, world, true);
        }
    }

    public static List<PotionEffect> getEffects(String foodId) {
        List<PotionEffect> effects = new ArrayList<>();
        Integer nourishment = NOURISHMENT.get(foodId);
        if (nourishment != null) {
            effects.add(new PotionEffect(FDEffects.NOURISHMENT.id, nourishment));
        }
        if (RAW_HUNGER.contains(foodId)) {
            effects.add(new PotionEffect(Potion.hunger.id, 600));
        } else if (foodId.equals("cake_slice")) {
            effects.add(new PotionEffect(Potion.moveSpeed.id, 400));
        } else if (PIE_SPEED.contains(foodId)) {
            effects.add(new PotionEffect(Potion.moveSpeed.id, 600));
        } else if (foodId.equals("fruit_salad") || foodId.equals("mixed_salad")) {
            effects.add(new PotionEffect(Potion.regeneration.id, 100));
        } else if (foodId.equals("nether_salad")) {
            effects.add(new PotionEffect(Potion.confusion.id, 240));
        } else if (foodId.equals("apple_cider")) {
            effects.add(new PotionEffect(Potion.field_76444_x.id, 1200));
        }
        return effects;
    }

    private static boolean isChanceEffect(String foodId) {
        return RAW_HUNGER.contains(foodId) || foodId.equals("nether_salad");
    }

    @SuppressWarnings("unchecked")
    private static void removeRandomEffect(EntityPlayer player, World world, boolean harmfulOnly) {
        Collection<PotionEffect> active = player.getActivePotionEffects();
        List<PotionEffect> eligible = new ArrayList<>();
        for (PotionEffect effect : active) {
            Potion potion = Potion.get(effect.getPotionID());
            if (potion != null && (!harmfulOnly || potion.isBadEffect())) eligible.add(effect);
        }
        if (!eligible.isEmpty()) {
            PotionEffect selected = eligible.get(world.rand.nextInt(eligible.size()));
            player.removePotionEffect(selected.getPotionID());
        }
    }

    public static boolean shouldAlwaysEat(String foodId) {
        return Set.of("milk_bottle", "hot_cocoa", "apple_cider", "melon_juice", "glow_berry_custard",
                "melon_popsicle").contains(foodId);
    }

}
