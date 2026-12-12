package vectorwing.farmersdelight.compat;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.FishModLoader;
import net.xiaoyu233.fml.api.item.IItem;

import java.util.HashMap;
import java.util.Map;

public final class FutureMITECompat {

    private static final Map<String, String> ITEM_NAMES = Map.ofEntries(
            Map.entry("rabbit", "rabbitRaw"),
            Map.entry("cooked_rabbit", "rabbitCooked"),
            Map.entry("rabbit_hide", "rabbitHide"),
            Map.entry("rabbit_stew", "rabbit_stew"),
            Map.entry("amethyst_block", "amethyst_block"),
            Map.entry("amethyst_shard", "amethystShard"),
            Map.entry("bamboo", "futuremite.bamboo"),
            Map.entry("campfire", "campfire"),
            Map.entry("chain", "iron_chain"),
            Map.entry("mud", "mud"),
            Map.entry("packed_mud", "packed_mud"),
            Map.entry("scaffolding", "scaffolding"),
            Map.entry("acacia_planks", "planks.acacia"),
            Map.entry("acacia_slab", "acacia"),
            Map.entry("acacia_trapdoor", "trapdoors.acacia"),
            Map.entry("acacia_door", "doors.acacia"),
            Map.entry("acacia_fence", "fences.acacia"),
            Map.entry("acacia_fence_gate", "fence_gates.acacia"),
            Map.entry("acacia_log", "log.acacia_log"),
            Map.entry("acacia_wood", "acacia_wood"),
            Map.entry("stripped_acacia_log", "log.stripped_acacia_log"),
            Map.entry("stripped_acacia_wood", "log.stripped_acacia_wood"),
            Map.entry("dark_oak_log", "log.dark_oak_log"),
            Map.entry("dark_oak_wood", "dark_oak_wood"),
            Map.entry("dark_oak_planks", "planks.dark_oak"),
            Map.entry("dark_oak_slab", "dark_oak"),
            Map.entry("dark_oak_trapdoor", "trapdoors.dark_oak"),
            Map.entry("dark_oak_door", "doors.dark_oak"),
            Map.entry("dark_oak_fence", "fences.dark_oak"),
            Map.entry("dark_oak_fence_gate", "fence_gates.dark_oak"),
            Map.entry("stripped_dark_oak_log", "log.stripped_dark_oak_log"),
            Map.entry("stripped_dark_oak_wood", "log.stripped_dark_oak_wood"),
            Map.entry("cherry_log", "log.cherry_log"),
            Map.entry("cherry_wood", "cherry_wood"),
            Map.entry("cherry_planks", "planks.cherry"),
            Map.entry("cherry_slab", "cherry"),
            Map.entry("cherry_trapdoor", "trapdoors.cherry"),
            Map.entry("cherry_door", "doors.cherry"),
            Map.entry("cherry_fence", "fences.cherry"),
            Map.entry("cherry_fence_gate", "fence_gates.cherry"),
            Map.entry("stripped_cherry_log", "log.stripped_cherry_log"),
            Map.entry("stripped_cherry_wood", "log.stripped_cherry_wood"),
            Map.entry("mangrove_log", "log.mangrove_log"),
            Map.entry("mangrove_wood", "mangrove_wood"),
            Map.entry("mangrove_planks", "planks.mangrove"),
            Map.entry("mangrove_slab", "mangrove"),
            Map.entry("mangrove_trapdoor", "trapdoors.mangrove"),
            Map.entry("mangrove_door", "doors.mangrove"),
            Map.entry("mangrove_fence", "fences.mangrove"),
            Map.entry("mangrove_fence_gate", "fence_gates.mangrove"),
            Map.entry("stripped_mangrove_log", "log.stripped_mangrove_log"),
            Map.entry("stripped_mangrove_wood", "log.stripped_mangrove_wood"),
            Map.entry("oak_wood", "oak_wood"),
            Map.entry("birch_wood", "birch_wood"),
            Map.entry("jungle_wood", "jungle_wood"),
            Map.entry("spruce_wood", "spruce_wood"),
            Map.entry("stripped_oak_log", "stripped_oak_log"),
            Map.entry("stripped_birch_log", "stripped_birch_log"),
            Map.entry("stripped_jungle_log", "stripped_jungle_log"),
            Map.entry("stripped_spruce_log", "stripped_spruce_log"),
            Map.entry("stripped_oak_wood", "log.stripped_oak_wood"),
            Map.entry("stripped_birch_wood", "log.stripped_birch_wood"),
            Map.entry("stripped_jungle_wood", "log.stripped_jungle_wood"),
            Map.entry("stripped_spruce_wood", "log.stripped_spruce_wood"),
            Map.entry("crimson_stem", "crimson_stem"),
            Map.entry("crimson_hyphae", "crimson_hyphae"),
            Map.entry("stripped_crimson_stem", "stripped_crimson_stem"),
            Map.entry("stripped_crimson_hyphae", "stripped_crimson_hyphae"),
            Map.entry("warped_stem", "warped_stem"),
            Map.entry("warped_hyphae", "warped_hyphae"),
            Map.entry("stripped_warped_stem", "stripped_warped_stem"),
            Map.entry("stripped_warped_hyphae", "stripped_warped_hyphae"),
            Map.entry("bamboo_planks", "planks.bamboo"),
            Map.entry("crimson_planks", "crimson_planks"),
            Map.entry("warped_planks", "warped_planks"),
            Map.entry("deepslate", "deepslate"),
            Map.entry("cobbled_deepslate", "cobbled_deepslate"),
            Map.entry("birch_boat", "birch_boat"),
            Map.entry("jungle_boat", "jungle_boat"),
            Map.entry("spruce_boat", "spruce_boat"),
            Map.entry("cherry_boat", "cherry_boat"),
            Map.entry("dark_oak_boat", "dark_oak_boat"),
            Map.entry("acacia_boat", "acacia_boat"),
            Map.entry("oak_chest_boat", "oak_chest_boat"),
            Map.entry("birch_chest_boat", "birch_chest_boat"),
            Map.entry("jungle_chest_boat", "jungle_chest_boat"),
            Map.entry("spruce_chest_boat", "spruce_chest_boat"),
            Map.entry("cherry_chest_boat", "cherry_chest_boat"),
            Map.entry("dark_oak_chest_boat", "dark_oak_chest_boat"),
            Map.entry("acacia_chest_boat", "acacia_chest_boat"),
            Map.entry("birch_door", "doors.birch"),
            Map.entry("jungle_door", "doors.jungle"),
            Map.entry("spruce_door", "doors.spruce"),
            Map.entry("birch_trapdoor", "trapdoors.birch"),
            Map.entry("jungle_trapdoor", "trapdoors.jungle"),
            Map.entry("spruce_trapdoor", "trapdoors.spruce"),
            Map.entry("birch_fence", "fences.birch"),
            Map.entry("jungle_fence", "fences.jungle"),
            Map.entry("spruce_fence", "fences.spruce"),
            Map.entry("birch_fence_gate", "fence_gates.birch"),
            Map.entry("jungle_fence_gate", "fence_gates.jungle"),
            Map.entry("spruce_fence_gate", "fence_gates.spruce"),
            Map.entry("birch_button", "birch_button"),
            Map.entry("jungle_button", "jungle_button"),
            Map.entry("spruce_button", "spruce_button"),
            Map.entry("birch_pressure_plate", "birch_pressure_plate"),
            Map.entry("jungle_pressure_plate", "jungle_pressure_plate"),
            Map.entry("spruce_pressure_plate", "spruce_pressure_plate"),
            Map.entry("tropical_fish", "tropical_fish"),
            Map.entry("pufferfish", "pufferfish"),
            Map.entry("sweet_berries", "sweetberries"),
            Map.entry("beetroot", "beetroot"),
            Map.entry("beetroot_seeds", "beetroot_seeds"),
            Map.entry("beetroot_soup", "beetroot_soup"),
            Map.entry("hanging_roots", "hanging_roots"),
            Map.entry("kelp", "kelp"),
            Map.entry("dried_kelp", "dried_kelp"),
            Map.entry("glow_berries", "glow_berries"),
            Map.entry("glow_lichen", "glow_lichen"),
            Map.entry("honey_bottle", "honey_bottle"),
            Map.entry("honeycomb", "honeycomb"),
            Map.entry("crimson_fungus", "crimson_fungus"),
            Map.entry("warped_fungus", "warped_fungus"),
            Map.entry("allium", "allium"),
            Map.entry("azure_bluet", "azure_bluet"),
            Map.entry("blue_orchid", "blue_orchid"),
            Map.entry("cornflower", "cornflower"),
            Map.entry("lily_of_the_valley", "lily_of_the_valley"),
            Map.entry("orange_tulip", "orange_tulip"),
            Map.entry("oxeye_daisy", "oxeye_daisy"),
            Map.entry("pink_tulip", "pink_tulip"),
            Map.entry("red_tulip", "red_tulip"),
            Map.entry("torchflower", "torchflower"),
            Map.entry("white_tulip", "white_tulip"),
            Map.entry("wither_rose", "wither_rose"),
            Map.entry("leather_horse_armor", "leather_horse_armor"),
            Map.entry("birch_sign", "birch_sign"),
            Map.entry("jungle_sign", "jungle_sign"),
            Map.entry("spruce_sign", "spruce_sign"),
            Map.entry("oak_hanging_sign", "oak_hanging_sign"),
            Map.entry("birch_hanging_sign", "birch_hanging_sign"),
            Map.entry("jungle_hanging_sign", "jungle_hanging_sign"),
            Map.entry("spruce_hanging_sign", "spruce_hanging_sign"),
            Map.entry("shulker_shell", "shulker_shell")
    );
    private static volatile Map<String, Item> futureItemsByName;

    public static boolean hasMappedPath(String path) {
        return ITEM_NAMES.containsKey(path);
    }

    public static ItemStack resolve(String path) {
        if (!FishModLoader.hasMod("futuremite")) {
            return null;
        }
        String unlocalizedName = ITEM_NAMES.get(path);
        if (unlocalizedName == null) {
            return null;
        }
        Map<String, Item> items = futureItemsByName;
        if (items == null) {
            items = indexFutureItems();
            futureItemsByName = items;
        }
        Item item = findItem(items, unlocalizedName);
        if (item == null) {
            items = indexFutureItems();
            futureItemsByName = items;
            item = findItem(items, unlocalizedName);
        }
        return item == null ? null : new ItemStack(item);
    }

    private static Item findItem(Map<String, Item> items, String unlocalizedName) {
        Item item = items.get("item." + unlocalizedName);
        return item != null ? item : items.get("tile." + unlocalizedName);
    }

    private static Map<String, Item> indexFutureItems() {
        Map<String, Item> items = new HashMap<>();
        for (Item item : Item.itemsList) {
            if (item instanceof IItem namespacedItem
                    && "futuremite".equalsIgnoreCase(namespacedItem.getNamespace())) {
                items.putIfAbsent(item.getUnlocalizedName(), item);
            }
        }
        return items;
    }
}
