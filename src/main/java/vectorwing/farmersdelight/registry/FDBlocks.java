package vectorwing.farmersdelight.registry;

import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.block.*;
import vectorwing.farmersdelight.creativetab.FDCreativeTabs;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.ItemBlock;
import net.minecraft.Material;
import net.xiaoyu233.fml.api.block.IBlock;
import net.xiaoyu233.fml.reload.event.BlockRegistryEvent;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import vectorwing.farmersdelight.item.CanvasSignItemBlock;
import vectorwing.farmersdelight.item.CookingPotItemBlock;
import vectorwing.farmersdelight.item.FDFuelItemBlock;
import vectorwing.farmersdelight.item.FDItemBlock;
import vectorwing.farmersdelight.item.SkilletItemBlock;
import vectorwing.farmersdelight.mixin.accessor.BlockFireAccessor;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockDefinition;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockRegistry;

public final class FDBlocks {

    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    private static final Map<String, ItemBlock> BLOCK_ITEMS = new LinkedHashMap<>();

    public static final Block APPLE_PIE = block("apple_pie");
    public static final Block BEETROOT_CRATE = block("beetroot_crate");
    public static final Block BIRCH_CABINET = block("birch_cabinet");
    public static final Block BLACK_CANVAS_SIGN = block("black_canvas_sign");
    public static final Block BLACK_CANVAS_WALL_SIGN = block("black_canvas_wall_sign");
    public static final Block BLACK_HANGING_CANVAS_SIGN = block("black_hanging_canvas_sign");
    public static final Block BLACK_WALL_HANGING_CANVAS_SIGN = block("black_wall_hanging_canvas_sign");
    public static final Block BLUE_CANVAS_SIGN = block("blue_canvas_sign");
    public static final Block BLUE_CANVAS_WALL_SIGN = block("blue_canvas_wall_sign");
    public static final Block BLUE_HANGING_CANVAS_SIGN = block("blue_hanging_canvas_sign");
    public static final Block BLUE_WALL_HANGING_CANVAS_SIGN = block("blue_wall_hanging_canvas_sign");
    public static final Block BROWN_CANVAS_SIGN = block("brown_canvas_sign");
    public static final Block BROWN_CANVAS_WALL_SIGN = block("brown_canvas_wall_sign");
    public static final Block BROWN_HANGING_CANVAS_SIGN = block("brown_hanging_canvas_sign");
    public static final Block BROWN_MUSHROOM_COLONY = block("brown_mushroom_colony");
    public static final Block BROWN_WALL_HANGING_CANVAS_SIGN = block("brown_wall_hanging_canvas_sign");
    public static final Block BUDDING_TOMATOES = block("budding_tomatoes");
    public static final Block CABBAGE_CRATE = block("cabbage_crate");
    public static final Block CABBAGES = block("cabbages");
    public static final Block CANVAS_RUG = block("canvas_rug");
    public static final Block CANVAS_SIGN = block("canvas_sign");
    public static final Block CANVAS_WALL_SIGN = block("canvas_wall_sign");
    public static final Block CARROT_CRATE = block("carrot_crate");
    public static final Block CHOCOLATE_PIE = block("chocolate_pie");
    public static final Block COOKING_POT = block("cooking_pot");
    public static final Block CUTTING_BOARD = block("cutting_board");
    public static final Block CYAN_CANVAS_SIGN = block("cyan_canvas_sign");
    public static final Block CYAN_CANVAS_WALL_SIGN = block("cyan_canvas_wall_sign");
    public static final Block CYAN_HANGING_CANVAS_SIGN = block("cyan_hanging_canvas_sign");
    public static final Block CYAN_WALL_HANGING_CANVAS_SIGN = block("cyan_wall_hanging_canvas_sign");
    public static final Block FULL_TATAMI_MAT = block("full_tatami_mat");
    public static final Block GLEAMING_SALAD_BLOCK = block("gleaming_salad_block");
    public static final Block GRAY_CANVAS_SIGN = block("gray_canvas_sign");
    public static final Block GRAY_CANVAS_WALL_SIGN = block("gray_canvas_wall_sign");
    public static final Block GRAY_HANGING_CANVAS_SIGN = block("gray_hanging_canvas_sign");
    public static final Block GRAY_WALL_HANGING_CANVAS_SIGN = block("gray_wall_hanging_canvas_sign");
    public static final Block GREEN_CANVAS_SIGN = block("green_canvas_sign");
    public static final Block GREEN_CANVAS_WALL_SIGN = block("green_canvas_wall_sign");
    public static final Block GREEN_HANGING_CANVAS_SIGN = block("green_hanging_canvas_sign");
    public static final Block GREEN_WALL_HANGING_CANVAS_SIGN = block("green_wall_hanging_canvas_sign");
    public static final Block HALF_TATAMI_MAT = block("half_tatami_mat");
    public static final Block HANGING_CANVAS_SIGN = block("hanging_canvas_sign");
    public static final Block HONEY_GLAZED_HAM_BLOCK = block("honey_glazed_ham_block");
    public static final Block JUNGLE_CABINET = block("jungle_cabinet");
    public static final Block LIGHT_BLUE_CANVAS_SIGN = block("light_blue_canvas_sign");
    public static final Block LIGHT_BLUE_CANVAS_WALL_SIGN = block("light_blue_canvas_wall_sign");
    public static final Block LIGHT_BLUE_HANGING_CANVAS_SIGN = block("light_blue_hanging_canvas_sign");
    public static final Block LIGHT_BLUE_WALL_HANGING_CANVAS_SIGN = block("light_blue_wall_hanging_canvas_sign");
    public static final Block LIGHT_GRAY_CANVAS_SIGN = block("light_gray_canvas_sign");
    public static final Block LIGHT_GRAY_CANVAS_WALL_SIGN = block("light_gray_canvas_wall_sign");
    public static final Block LIGHT_GRAY_HANGING_CANVAS_SIGN = block("light_gray_hanging_canvas_sign");
    public static final Block LIGHT_GRAY_WALL_HANGING_CANVAS_SIGN = block("light_gray_wall_hanging_canvas_sign");
    public static final Block LIME_CANVAS_SIGN = block("lime_canvas_sign");
    public static final Block LIME_CANVAS_WALL_SIGN = block("lime_canvas_wall_sign");
    public static final Block LIME_HANGING_CANVAS_SIGN = block("lime_hanging_canvas_sign");
    public static final Block LIME_WALL_HANGING_CANVAS_SIGN = block("lime_wall_hanging_canvas_sign");
    public static final Block MAGENTA_CANVAS_SIGN = block("magenta_canvas_sign");
    public static final Block MAGENTA_CANVAS_WALL_SIGN = block("magenta_canvas_wall_sign");
    public static final Block MAGENTA_HANGING_CANVAS_SIGN = block("magenta_hanging_canvas_sign");
    public static final Block MAGENTA_WALL_HANGING_CANVAS_SIGN = block("magenta_wall_hanging_canvas_sign");
    public static final Block OAK_CABINET = block("oak_cabinet");
    public static final Block ONION_CRATE = block("onion_crate");
    public static final Block ONIONS = block("onions");
    public static final Block ORANGE_CANVAS_SIGN = block("orange_canvas_sign");
    public static final Block ORANGE_CANVAS_WALL_SIGN = block("orange_canvas_wall_sign");
    public static final Block ORANGE_HANGING_CANVAS_SIGN = block("orange_hanging_canvas_sign");
    public static final Block ORANGE_WALL_HANGING_CANVAS_SIGN = block("orange_wall_hanging_canvas_sign");
    public static final Block ORGANIC_COMPOST = block("organic_compost");
    public static final Block PINK_CANVAS_SIGN = block("pink_canvas_sign");
    public static final Block PINK_CANVAS_WALL_SIGN = block("pink_canvas_wall_sign");
    public static final Block PINK_HANGING_CANVAS_SIGN = block("pink_hanging_canvas_sign");
    public static final Block PINK_WALL_HANGING_CANVAS_SIGN = block("pink_wall_hanging_canvas_sign");
    public static final Block POTATO_CRATE = block("potato_crate");
    public static final Block PUMPKIN_PIE = block("pumpkin_pie");
    public static final Block PURPLE_CANVAS_SIGN = block("purple_canvas_sign");
    public static final Block PURPLE_CANVAS_WALL_SIGN = block("purple_canvas_wall_sign");
    public static final Block PURPLE_HANGING_CANVAS_SIGN = block("purple_hanging_canvas_sign");
    public static final Block PURPLE_WALL_HANGING_CANVAS_SIGN = block("purple_wall_hanging_canvas_sign");
    public static final Block RED_CANVAS_SIGN = block("red_canvas_sign");
    public static final Block RED_CANVAS_WALL_SIGN = block("red_canvas_wall_sign");
    public static final Block RED_HANGING_CANVAS_SIGN = block("red_hanging_canvas_sign");
    public static final Block RED_MUSHROOM_COLONY = block("red_mushroom_colony");
    public static final Block RED_WALL_HANGING_CANVAS_SIGN = block("red_wall_hanging_canvas_sign");
    public static final Block RICE = block("rice");
    public static final Block RICE_BAG = block("rice_bag");
    public static final Block RICE_BALE = block("rice_bale");
    public static final Block RICE_PANICLES = block("rice_panicles");
    public static final Block RICE_ROLL_MEDLEY_BLOCK = block("rice_roll_medley_block");
    public static final Block RICH_SOIL = block("rich_soil");
    public static final Block RICH_SOIL_FARMLAND = block("rich_soil_farmland");
    public static final Block ROAST_CHICKEN_BLOCK = block("roast_chicken_block");
    public static final Block ROPE = block("rope");
    public static final Block ROPE_FENCE = block("rope_fence");
    public static final Block ROPE_FENCE_GATE = block("rope_fence_gate");
    public static final Block SAFETY_NET = block("safety_net");
    public static final Block SANDY_SHRUB = block("sandy_shrub");
    public static final Block SHEPHERDS_PIE_BLOCK = block("shepherds_pie_block");
    public static final Block SKILLET = block("skillet");
    public static final Block SPRUCE_CABINET = block("spruce_cabinet");
    public static final Block STOVE = block("stove");
    public static final Block STRAW_BALE = block("straw_bale");
    public static final Block STUFFED_PUMPKIN_BLOCK = block("stuffed_pumpkin_block");
    public static final Block SWEET_BERRY_CHEESECAKE = block("sweet_berry_cheesecake");
    public static final Block TATAMI = block("tatami");
    public static final Block TOMATO_CRATE = block("tomato_crate");
    public static final Block TOMATOES = block("tomatoes");
    public static final Block TOMATOES_ON_ROPE = block("tomatoes_on_rope");
    public static final Block WALL_HANGING_CANVAS_SIGN = block("wall_hanging_canvas_sign");
    public static final Block WHITE_CANVAS_SIGN = block("white_canvas_sign");
    public static final Block WHITE_CANVAS_WALL_SIGN = block("white_canvas_wall_sign");
    public static final Block WHITE_HANGING_CANVAS_SIGN = block("white_hanging_canvas_sign");
    public static final Block WHITE_WALL_HANGING_CANVAS_SIGN = block("white_wall_hanging_canvas_sign");
    public static final Block WILD_BEETROOTS = block("wild_beetroots");
    public static final Block WILD_CABBAGES = block("wild_cabbages");
    public static final Block WILD_CARROTS = block("wild_carrots");
    public static final Block WILD_ONIONS = block("wild_onions");
    public static final Block WILD_POTATOES = block("wild_potatoes");
    public static final Block WILD_RICE = block("wild_rice");
    public static final Block WILD_TOMATOES = block("wild_tomatoes");
    public static final Block WOODEN_BASKET = block("wooden_basket");
    public static final Block YELLOW_CANVAS_SIGN = block("yellow_canvas_sign");
    public static final Block YELLOW_CANVAS_WALL_SIGN = block("yellow_canvas_wall_sign");
    public static final Block YELLOW_HANGING_CANVAS_SIGN = block("yellow_hanging_canvas_sign");
    public static final Block YELLOW_WALL_HANGING_CANVAS_SIGN = block("yellow_wall_hanging_canvas_sign");

    public static void register(BlockRegistryEvent event) {
        BLOCKS.forEach((name, block) -> {
            event.registerBlock(FarmersDelightMod.MOD_ID, name, block);
            ((IBlock) block).setBlockTextureName(
                    FarmersDelightMod.MOD_ID + ":" + fallbackTexture(name));
        });
        BLOCKS.forEach((name, block) -> {
            ItemBlock item = createBlockItem(name, block);
            Item.itemsList[block.blockID] = item;
            item.setCraftingDifficultyAsComponent(25.0F);
            item.setMaxStackSize(stackSizeFor(name));
            if (FDContent.BLOCK_ITEMS.contains(name)) BLOCK_ITEMS.put(name, item);
        });
        registerWaterloggedBlocks();
        registerFlammability();
    }

    private static Block block(String name) {
        Block block = createBlock(IdUtil.getNextBlockID(), name);
        block.setMaxStackSize(stackSizeFor(name));
        block.setCreativeTab(FDContent.BLOCK_ITEMS.contains(name) ? FDCreativeTabs.BLOCKS : null);
        BLOCKS.put(name, block);
        return block;
    }

    private static void registerWaterloggedBlocks() {
        WaterloggedBlockRegistry.register(BLOCKS.get("rice"),
                WaterloggedBlockDefinition.fixedSource(metadata -> (metadata & ~3) == 0));
        WaterloggedBlockRegistry.register(BLOCKS.get("wild_rice"),
                WaterloggedBlockDefinition.fixedSource(metadata -> metadata == WildRiceBlock.LOWER));
    }

    private static void registerFlammability() {
        BlockFireAccessor fire = (BlockFireAccessor) Block.fire;
        int[] spread = fire.farmersdelight$getChanceToEncourageFire();
        int[] catchFire = fire.farmersdelight$getAbilityToCatchFire();
        BLOCKS.forEach((name, block) -> {
            int spreadChance = 0;
            int catchChance = 0;
            if (name.equals("straw_bale") || name.equals("rice_bale")) {
                spreadChance = 60;
                catchChance = 20;
            } else if (name.endsWith("_cabinet") || name.endsWith("_crate")
                    || name.endsWith("_basket") || name.equals("rope_fence") || name.equals("rope_fence_gate")) {
                spreadChance = 5;
                catchChance = 20;
            } else if (name.contains("canvas") || name.contains("tatami") || name.equals("rice_bag")
                    || name.equals("rope") || name.equals("safety_net")) {
                spreadChance = 30;
                catchChance = 60;
            }
            if (spreadChance > 0 && block.blockID < spread.length && block.blockID < catchFire.length) {
                spread[block.blockID] = spreadChance;
                catchFire[block.blockID] = catchChance;
            }
        });
    }

    private static ItemBlock createBlockItem(String name, Block block) {
        if (block instanceof CanvasSignBlock && FDContent.BLOCK_ITEMS.contains(name)) {
            boolean hanging = name.contains("hanging");
            String wallName = hanging
                    ? (name.equals("hanging_canvas_sign") ? "wall_hanging_canvas_sign"
                    : name.replace("_hanging_canvas_sign", "_wall_hanging_canvas_sign"))
                    : (name.equals("canvas_sign") ? "canvas_wall_sign"
                    : name.replace("_canvas_sign", "_canvas_wall_sign"));
            return new CanvasSignItemBlock(block, BLOCKS.get(wallName), hanging);
        }
        if (name.equals("skillet")) {
            return new SkilletItemBlock(block);
        }
        if (name.equals("cooking_pot")) {
            return new CookingPotItemBlock(block);
        }
        int burnTime = burnTime(name);
        if (burnTime > 0) {
            return new FDFuelItemBlock(block, burnTime);
        }
        return new FDItemBlock(block);
    }

    private static int burnTime(String name) {
        if (name.equals("straw_bale")) return 1000;
        if (name.equals("tatami")) return 400;
        if (name.equals("wooden_basket") || name.endsWith("_cabinet")) {
            return 300;
        }
        if (name.equals("half_tatami_mat")) return 100;
        if (name.equals("cutting_board") || name.equals("safety_net") || name.equals("full_tatami_mat")
                || name.equals("canvas_rug") || name.equals("rope_fence") || name.equals("rope_fence_gate")) {
            return 200;
        }
        return 0;
    }

    /** MITE-style limits for Farmer's Delight block items. */
    private static int stackSizeFor(String name) {
        if (name.contains("canvas_sign")) return 16;
        if (name.equals("cooking_pot") || name.equals("skillet") || name.equals("stove")
                || name.equals("cutting_board") || name.endsWith("_block")) return 1;
        if (name.endsWith("_pie") || name.equals("sweet_berry_cheesecake")
                || name.startsWith("wild_") || name.equals("rope_fence")
                || name.equals("rope_fence_gate")) return 8;
        return 4;
    }

    private static Block createBlock(int id, String name) {
        if (name.equals("cutting_board")) return new CuttingBoardBlock(id);
        if (name.contains("canvas_sign") || name.contains("canvas_wall_sign")) return new CanvasSignBlock(id, name);
        if (name.equals("cooking_pot")) return new CookingPotBlock(id);
        if (name.equals("stove")) return new StoveBlock(id);
        if (name.equals("skillet")) return new SkilletBlock(id);
        if (name.equals("wooden_basket")) return new BasketBlock(id, materialFor(name));
        if (name.endsWith("_cabinet")) return new CabinetBlock(id, materialFor(name));
        if (name.equals("cabbages")) return new FDCropBlock(id, name, "cabbage_seeds", "cabbage", 8);
        if (name.equals("onions")) return new FDCropBlock(id, name, "onion", "onion", 8);
        if (name.equals("budding_tomatoes")) {
            return new FDCropBlock(id, name, "tomato_seeds", "tomato", 5, "tomatoes");
        }
        if (name.equals("tomatoes") || name.equals("tomatoes_on_rope")) {
            return new TomatoCropBlock(id, name, "tomato_seeds", "tomato", 4);
        }
        if (name.equals("rice")) return new FDCropBlock(id, name, "rice", "rice", 4);
        if (name.equals("rice_panicles")) return new FDCropBlock(id, name, "rice", "rice_panicle", 4);
        if (name.equals("organic_compost")) return new OrganicCompostBlock(id);
        if (name.equals("rich_soil")) return new RichSoilBlock(id);
        if (name.equals("rich_soil_farmland")) return new RichSoilFarmlandBlock(id);
        if (name.equals("rope")) return new RopeBlock(id);
        if (name.equals("rope_fence")) return new RopeFenceBlock(id);
        if (name.equals("rope_fence_gate")) return new RopeFenceGateBlock(id);
        if (name.equals("safety_net")) return new SafetyNetBlock(id);
        if (name.equals("canvas_rug")) return new CanvasRugBlock(id);
        if (name.equals("tatami")) return new TatamiBlock(id);
        if (name.equals("full_tatami_mat")) return new TatamiMatBlock(id);
        if (name.equals("half_tatami_mat")) return new TatamiHalfMatBlock(id);
        if (name.equals("rice_bale")) return new RiceBaleBlock(id);
        if (name.equals("straw_bale")) return new StrawBaleBlock(id);
        if (name.equals("rice_bag")) return new FDStorageBlock(id, Material.cloth, 0.8F, 0.8F);
        if (name.endsWith("_crate")) return new FDStorageBlock(id, Material.wood, 2.0F, 3.0F);
        if (name.equals("brown_mushroom_colony")) return new MushroomColonyBlock(id, Block.mushroomBrown);
        if (name.equals("red_mushroom_colony")) return new MushroomColonyBlock(id, Block.mushroomRed);
        if (name.equals("sandy_shrub")) return new SandyShrubBlock(id);
        if (name.equals("wild_cabbages")) return new WildCropBlock(id, "farmersdelight:cabbage", "farmersdelight:cabbage_seeds");
        if (name.equals("wild_onions")) return new WildCropBlock(id, "farmersdelight:onion");
        if (name.equals("wild_tomatoes")) return new WildCropBlock(id, "farmersdelight:tomato", "farmersdelight:tomato_seeds");
        if (name.equals("wild_carrots")) return new WildCropBlock(id, "minecraft:carrot");
        if (name.equals("wild_potatoes")) return new WildCropBlock(id, "minecraft:potato");
        if (name.equals("wild_beetroots")) return new WildCropBlock(id, "minecraft:beetroot", "minecraft:beetroot_seeds");
        if (name.equals("wild_rice")) return new WildRiceBlock(id);
        if (name.equals("apple_pie")) return new PieBlock(id, "apple_pie_slice");
        if (name.equals("chocolate_pie")) return new PieBlock(id, "chocolate_pie_slice");
        if (name.equals("sweet_berry_cheesecake")) return new PieBlock(id, "sweet_berry_cheesecake_slice");
        if (name.equals("pumpkin_pie")) return new PieBlock(id, "pumpkin_pie_slice");
        return switch (name) {
            case "roast_chicken_block" -> new FeastBlock(id, "roast_chicken", 4, true);
            case "stuffed_pumpkin_block" -> new FeastBlock(id, "stuffed_pumpkin", 4, false);
            case "honey_glazed_ham_block" -> new FeastBlock(id, "honey_glazed_ham", 4, true);
            case "shepherds_pie_block" -> new FeastBlock(id, "shepherds_pie", 4, true);
            case "gleaming_salad_block" -> new GleamingSaladBlock(id);
            case "rice_roll_medley_block" -> new RiceRollMedleyBlock(id);
            default -> new FDBlock(id, materialFor(name));
        };
    }

    public static void registerItems(ItemRegistryEvent event) {
        BLOCK_ITEMS.forEach((name, item) -> event.register(
                FarmersDelightMod.MOD_ID, FarmersDelightMod.MOD_ID + ":" + name,
                name, item, FDCreativeTabs.BLOCKS));
    }

    private static Material materialFor(String name) {
        if (name.equals("cooking_pot") || name.equals("skillet") || name.equals("stove")) {
            return Material.iron;
        }
        if (name.contains("soil") || name.contains("compost")) {
            return Material.dirt;
        }
        if (name.contains("crop") || name.contains("tomato") || name.contains("cabbage")
                || name.equals("onions") || name.startsWith("wild_") || name.startsWith("rice")) {
            return Material.plants;
        }
        if (name.contains("canvas") || name.contains("tatami") || name.equals("safety_net")) {
            return Material.cloth;
        }
        return Material.wood;
    }

    public static Block get(String name) {
        return BLOCKS.get(name);
    }

    public static ItemBlock getItem(String name) {
        return BLOCK_ITEMS.get(name);
    }

    public static Map<String, Block> all() {
        return Collections.unmodifiableMap(BLOCKS);
    }

    public static String nameOf(Block block) {
        for (Map.Entry<String, Block> entry : BLOCKS.entrySet()) {
            if (entry.getValue() == block) return entry.getKey();
        }
        return null;
    }

    public static boolean isCarriedBlock(Block block) {
        String name = nameOf(block);
        return name == null || FDContent.BLOCK_ITEMS.contains(name);
    }

    public static String fallbackTexture(String name) {
        if (name == null) return null;
        if (name.startsWith("wild_") || name.equals("safety_net") || name.equals("sandy_shrub")
                || name.equals("canvas_rug") || name.equals("cutting_board") || name.equals("rope")) {
            return name;
        }
        if (name.equals("stove")) return "stove_side";
        if (name.equals("skillet")) return "skillet_side";
        if (name.equals("cooking_pot")) return "cooking_pot_side";
        if (name.endsWith("_cabinet")) return name + "_side";
        if (name.endsWith("_crate")) return name + "_side";
        if (name.endsWith("_basket")) return name + "_side";
        if (name.endsWith("_mushroom_colony")) return name + "_stage3";
        if (name.equals("rice_bag")) return "rice_bag_side";
        if (name.equals("rice_bale")) return "rice_bale_side";
        if (name.equals("straw_bale")) return "straw_bale_side";
        if (name.equals("rich_soil")) return "rich_soil";
        if (name.equals("rich_soil_farmland")) return "rich_soil_farmland";
        if (name.equals("organic_compost")) return "organic_compost_stage3";
        if (name.equals("rope_fence")) return "rope_fence";
        if (name.equals("rope_fence_gate")) return "rope_fence_gate";
        if (name.equals("tatami")) return "tatami";
        if (name.equals("full_tatami_mat") || name.equals("half_tatami_mat")) return "tatami_mat_even";
        if (name.endsWith("pie") || name.equals("sweet_berry_cheesecake")) return name + "_top";
        if (name.equals("roast_chicken_block")) return "roast_chicken";
        if (name.equals("stuffed_pumpkin_block")) return "stuffed_pumpkin_top";
        if (name.equals("honey_glazed_ham_block")) return "honey_glazed_ham";
        if (name.equals("shepherds_pie_block")) return "shepherds_pie_top";
        if (name.equals("gleaming_salad_block")) return "gleaming_salad";
        if (name.equals("rice_roll_medley_block")) return "rice_roll_medley";
        if (name.contains("canvas_sign")) return "canvas_rug";
        return "cutting_board";
    }

}
