package vectorwing.farmersdelight.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.compat.FutureMITECompat;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemStack;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class FDItemResolver {

    public static ItemStack resolve(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        if (id.startsWith("#")) {
            List<ItemStack> candidates = resolveTagCandidates(id.substring(1), new HashSet<>());
            return candidates.isEmpty() ? null : candidates.get(0).copy();
        }

        String[] parts = id.split(":", 2);
        String namespace = parts.length == 2 ? parts[0] : "minecraft";
        String path = parts.length == 2 ? parts[1] : parts[0];
        if (namespace.equals("farmersdelight")) {
            Item item = FDItems.get(path);
            if (item == null) {
                item = FDBlocks.getItem(path);
            }
            return item == null ? null : new ItemStack(item);
        }
        if (!namespace.equals("minecraft")) {
            return null;
        }

        if (FutureMITECompat.hasMappedPath(path)) {
            return FutureMITECompat.resolve(path);
        }

        return switch (path) {
            case "apple" -> stack(Item.appleRed);
            case "beef" -> stack(Item.beefRaw);
            case "mutton" -> stack(Item.lambchopRaw);
            case "porkchop" -> stack(Item.porkRaw);
            case "cooked_beef" -> stack(Item.beefCooked);
            case "cooked_mutton" -> stack(Item.lambchopCooked);
            case "cooked_porkchop" -> stack(Item.porkCooked);
            case "chicken" -> stack(Item.chickenRaw);
            case "cooked_chicken" -> stack(Item.chickenCooked);
            case "cod" -> stack(Item.fishRaw);
            case "cooked_cod" -> stack(Item.fishCooked);
            case "salmon" -> stack(Item.fishLargeRaw);
            case "cooked_salmon" -> stack(Item.fishLargeCooked);
            case "oak_log" -> new ItemStack(Block.wood, 1, 0);
            case "spruce_log" -> new ItemStack(Block.wood, 1, 1);
            case "birch_log" -> new ItemStack(Block.wood, 1, 2);
            case "jungle_log" -> new ItemStack(Block.wood, 1, 3);
            case "oak_planks" -> new ItemStack(Block.planks, 1, 0);
            case "spruce_planks" -> new ItemStack(Block.planks, 1, 1);
            case "birch_planks" -> new ItemStack(Block.planks, 1, 2);
            case "jungle_planks" -> new ItemStack(Block.planks, 1, 3);
            case "oak_slab" -> new ItemStack(Block.woodSingleSlab, 1, 0);
            case "spruce_slab" -> new ItemStack(Block.woodSingleSlab, 1, 1);
            case "birch_slab" -> new ItemStack(Block.woodSingleSlab, 1, 2);
            case "jungle_slab" -> new ItemStack(Block.woodSingleSlab, 1, 3);
            case "oak_door" -> stack(Item.doorWood);
            case "oak_trapdoor" -> new ItemStack(Block.trapdoor);
            case "oak_sign" -> stack(Item.sign);
            case "oak_fence" -> new ItemStack(Block.fence);
            case "oak_fence_gate" -> new ItemStack(Block.fenceGate);
            case "oak_pressure_plate" -> new ItemStack(Block.pressurePlatePlanks);
            case "oak_button" -> new ItemStack(Block.woodenButton);
            case "oak_boat" -> stack(Item.boat);
            case "bone_meal" -> new ItemStack(Item.dyePowder, 1, 15);
            case "book" -> stack(Item.book);
            case "bowl" -> stack(Item.bowlEmpty);
            case "bucket" -> stack(Item.bucketIronEmpty);
            case "water_bucket" -> stack(Item.bucketIronWater);
            case "cake" -> stack(Item.cake);
            case "carrot" -> stack(Item.carrot);
            case "diamond" -> stack(Item.diamond);
            case "egg" -> stack(Item.egg);
            case "flint" -> stack(Item.flint);
            case "glass_bottle" -> stack(Item.glassBottle);
            case "gold_ingot" -> stack(Item.ingotGold);
            case "copper_ingot" -> stack(Item.ingotCopper);
            case "silver_ingot" -> stack(Item.ingotSilver);
            case "mithril_ingot" -> stack(Item.ingotMithril);
            case "adamantium_ingot" -> stack(Item.ingotAdamantium);
            case "ancient_metal_ingot" -> stack(Item.ingotAncientMetal);
            case "golden_carrot" -> stack(Item.goldenCarrot);
            case "lead" -> stack(Item.leash);
            case "melon_slice" -> stack(Item.melon);
            case "milk_bucket" -> stack(Item.bucketIronMilk);
            case "painting" -> stack(Item.painting);
            case "paper" -> stack(Item.paper);
            case "potato" -> stack(Item.potato);
            case "pumpkin_pie" -> stack(Item.pumpkinPie);
            case "pumpkin_seeds" -> stack(Item.pumpkinSeeds);
            case "rotten_flesh" -> stack(Item.rottenFlesh);
            case "stick" -> stack(Item.stick);
            case "sugar" -> stack(Item.sugar);
            case "wheat" -> stack(Item.wheat);
            case "dirt" -> new ItemStack(Block.dirt);
            case "hay_block" -> new ItemStack(Block.hay);
            case "ice" -> new ItemStack(Block.ice);
            case "pumpkin" -> new ItemStack(Block.pumpkin);
            case "iron_nugget" -> stack(Item.ironNugget);
            case "gold_nugget" -> stack(Item.goldNugget);
            case "leather_helmet" -> stack(Item.helmetLeather);
            case "leather_chestplate" -> stack(Item.plateLeather);
            case "leather_leggings" -> stack(Item.legsLeather);
            case "leather_boots" -> stack(Item.bootsLeather);
            default -> resolveLegacyEquivalent(path);
        };
    }

    public static ItemStack resolveIngredient(JsonObject ingredient) {
        List<ItemStack> candidates = resolveIngredientCandidates(ingredient);
        return candidates.isEmpty() ? null : candidates.get(0).copy();
    }

    public static List<ItemStack> resolveIngredientCandidates(JsonObject ingredient) {
        if (ingredient == null) {
            return List.of();
        }
        if (ingredient.has("item")) {
            ItemStack stack = resolve(ingredient.get("item").getAsString());
            return stack == null ? List.of() : List.of(stack);
        }
        if (ingredient.has("tag")) {
            return resolveTagCandidates(ingredient.get("tag").getAsString(), new HashSet<>());
        }
        return List.of();
    }

    private static List<ItemStack> resolveTagCandidates(String tag, Set<String> visited) {
        if (!visited.add(tag)) {
            return List.of();
        }
        Map<String, ItemStack> resolved = new LinkedHashMap<>();
        String[] parts = tag.split(":", 2);
        if (parts.length != 2) {
            return List.of();
        }
        String resource = "data/" + parts[0] + "/tags/items/" + parts[1] + ".json";
        try (InputStream stream = FDItemResolver.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                addAll(resolved, fallbackTag(tag));
                return new ArrayList<>(resolved.values());
            }
            JsonObject root = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8))
                    .getAsJsonObject();
            JsonArray values = root.getAsJsonArray("values");
            if (values == null) {
                addAll(resolved, fallbackTag(tag));
                return new ArrayList<>(resolved.values());
            }
            for (JsonElement value : values) {
                String id = value.isJsonPrimitive() ? value.getAsString()
                        : value.getAsJsonObject().get("id").getAsString();
                if (id.startsWith("#")) {
                    addAll(resolved, resolveTagCandidates(id.substring(1), new HashSet<>(visited)));
                } else {
                    ItemStack stack = resolve(id);
                    if (stack != null) add(resolved, stack);
                }
            }
        } catch (Exception ignored) {
        }
        if (resolved.isEmpty()) addAll(resolved, fallbackTag(tag));
        return new ArrayList<>(resolved.values());
    }

    private static List<ItemStack> fallbackTag(String tag) {
        if (tag.equals("minecraft:planks")) {
            List<ItemStack> planks = new ArrayList<>(List.of(
                    new ItemStack(Block.planks, 1, 0), new ItemStack(Block.planks, 1, 1),
                    new ItemStack(Block.planks, 1, 2), new ItemStack(Block.planks, 1, 3)));
            addFutureMITEItems(planks, "acacia_planks", "dark_oak_planks", "cherry_planks",
                    "mangrove_planks", "bamboo_planks", "crimson_planks", "warped_planks");
            return planks;
        }
        if (tag.equals("minecraft:logs")) {
            List<ItemStack> logs = new ArrayList<>(List.of(
                    new ItemStack(Block.wood, 1, 0), new ItemStack(Block.wood, 1, 1),
                    new ItemStack(Block.wood, 1, 2), new ItemStack(Block.wood, 1, 3)));
            addFutureMITEItems(logs, "acacia_log", "acacia_wood", "stripped_acacia_log", "stripped_acacia_wood",
                    "dark_oak_log", "dark_oak_wood", "stripped_dark_oak_log", "stripped_dark_oak_wood",
                    "cherry_log", "cherry_wood", "stripped_cherry_log", "stripped_cherry_wood",
                    "mangrove_log", "mangrove_wood", "stripped_mangrove_log", "stripped_mangrove_wood",
                    "crimson_stem", "crimson_hyphae", "stripped_crimson_stem", "stripped_crimson_hyphae",
                    "warped_stem", "warped_hyphae", "stripped_warped_stem", "stripped_warped_hyphae");
            return logs;
        }
        if (tag.equals("forge:ingots/iron")) return List.of(stack(Item.ingotIron));
        if (tag.equals("forge:buckets/water")) return List.of(stack(Item.bucketIronWater));
        if (tag.startsWith("forge:dyes/")) {
            String color = tag.substring("forge:dyes/".length());
            ItemStack dye = dye(color + "_dye");
            return dye == null ? List.of() : List.of(dye);
        }
        if (tag.equals("forge:tools/knives")) {
            List<ItemStack> knives = new ArrayList<>();
            for (String name : List.of("flint_knife", "iron_knife", "golden_knife", "copper_knife", "silver_knife", "ancient_metal_knife", "mithril_knife", "adamantium_knife")) {
                if (FDItems.get(name) != null) knives.add(stack(FDItems.get(name)));
            }
            return knives;
        }
        return switch (tag) {
            case "forge:bones" -> List.of(stack(Item.bone));
            case "forge:mushrooms" -> List.of(new ItemStack(Block.mushroomBrown), new ItemStack(Block.mushroomRed));
            case "forge:raw_beef" -> List.of(stack(Item.beefRaw));
            case "forge:cooked_beef" -> List.of(stack(Item.beefCooked));
            case "forge:raw_chicken" -> List.of(stack(Item.chickenRaw));
            case "forge:cooked_chicken" -> List.of(stack(Item.chickenCooked));
            case "forge:raw_mutton" -> List.of(stack(Item.lambchopRaw));
            case "forge:cooked_mutton" -> List.of(stack(Item.lambchopCooked));
            case "forge:raw_pork" -> List.of(stack(Item.porkRaw));
            case "forge:cooked_pork" -> List.of(stack(Item.porkCooked));
            case "forge:raw_fishes" -> List.of(stack(Item.fishRaw), stack(Item.fishLargeRaw));
            case "forge:cooked_fishes" -> List.of(stack(Item.fishCooked), stack(Item.fishLargeCooked));
            case "forge:raw_fishes/cod" -> List.of(stack(Item.fishRaw));
            case "forge:raw_fishes/salmon" -> List.of(stack(Item.fishLargeRaw));
            case "forge:cooked_fishes/cod" -> List.of(stack(Item.fishCooked));
            case "forge:cooked_fishes/salmon" -> List.of(stack(Item.fishLargeCooked));
            case "forge:eggs" -> List.of(stack(Item.egg));
            case "forge:milk" -> List.of(stack(Item.bucketIronMilk));
            case "forge:crops/carrot" -> List.of(stack(Item.carrot));
            case "forge:crops/potato" -> List.of(stack(Item.potato));
            case "forge:crops/wheat", "forge:grain/wheat", "forge:bread/wheat" -> List.of(stack(Item.wheat));
            case "forge:bread" -> List.of(stack(Item.bread));
            default -> List.of();
        };
    }

    private static void addFutureMITEItems(List<ItemStack> target, String... paths) {
        for (String path : paths) {
            ItemStack stack = FutureMITECompat.resolve(path);
            if (stack != null) target.add(stack);
        }
    }

    private static void addAll(Map<String, ItemStack> target, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) add(target, stack);
    }

    private static void add(Map<String, ItemStack> target, ItemStack stack) {
        target.putIfAbsent(stack.itemID + ":" + stack.getItemSubtype(), stack.copy());
    }

    private static ItemStack stack(Item item) {
        return item == null ? null : new ItemStack(item);
    }

    private static ItemStack resolveLegacyEquivalent(String path) {
        if (path.endsWith("_dye")) return dye(path);
        return switch (path) {
            case "dandelion" -> new ItemStack(Block.plantYellow);
            case "poppy" -> new ItemStack(Block.plantRed);
            case "quartz_block" -> new ItemStack(Block.blockNetherQuartz);
            case "quartz" -> stack(Item.netherQuartz);
            case "baked_potato" -> stack(Item.bakedPotato);
            case "mushroom_stew" -> stack(Item.bowlMushroomStew);
            case "bone" -> stack(Item.bone);
            case "bread" -> stack(Item.bread);
            case "brick" -> stack(Item.brick);
            case "bricks" -> new ItemStack(Block.brick);
            case "brown_mushroom" -> new ItemStack(Block.mushroomBrown);
            case "furnace" -> new ItemStack(Block.furnaceIdle);
            case "chest" -> new ItemStack(Block.chest);
            case "chest_minecart" -> stack(Item.minecartCrate);
            case "clay", "clay_ball" -> stack(Item.clay);
            case "cobblestone" -> new ItemStack(Block.cobblestone);
            case "cocoa_beans" -> new ItemStack(Item.dyePowder, 1, 3);
            case "cookie" -> stack(Item.cookie);
            case "stone" -> new ItemStack(Block.stone);
            case "gravel" -> new ItemStack(Block.gravel);
            case "feather" -> stack(Item.feather);
            case "hopper" -> new ItemStack(Block.hopperBlock);
            case "hopper_minecart" -> stack(Item.minecartHopper);
            case "ink_sac" -> new ItemStack(Item.dyePowder, 1, 0);
            case "leather" -> stack(Item.leather);
            case "melon" -> new ItemStack(Block.melon);
            case "minecart" -> stack(Item.minecartEmpty);
            case "furnace_minecart" -> stack(Item.minecartPowered);
            case "nether_brick" -> stack(Item.netherrackBrick);
            case "nether_bricks" -> new ItemStack(Block.netherBrick);
            case "red_mushroom" -> new ItemStack(Block.mushroomRed);
            case "saddle" -> stack(Item.saddle);
            case "string" -> stack(Item.silk);
            case "tnt" -> new ItemStack(Block.tnt);
            case "tnt_minecart" -> stack(Item.minecartTnt);
            case "wooden_shovel" -> stack(Item.shovelWood);
            default -> null;
        };
    }

    private static ItemStack dye(String path) {
        int meta = switch (path) {
            case "black_dye" -> 0; case "red_dye" -> 1; case "green_dye" -> 2;
            case "brown_dye" -> 3; case "blue_dye" -> 4; case "purple_dye" -> 5;
            case "cyan_dye" -> 6; case "light_gray_dye" -> 7; case "gray_dye" -> 8;
            case "pink_dye" -> 9; case "lime_dye" -> 10; case "yellow_dye" -> 11;
            case "light_blue_dye" -> 12; case "magenta_dye" -> 13; case "orange_dye" -> 14;
            case "white_dye" -> 15;
            default -> -1;
        };
        return meta < 0 ? null : new ItemStack(Item.dyePowder, 1, meta);
    }

}
