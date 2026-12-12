package vectorwing.farmersdelight.loot;

import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.ILootTableRegisterListener;
import net.minecraft.Block;
import net.minecraft.Item;
import net.minecraft.WeightedRandomChestContent;

import java.util.List;

public final class FDChestLoot {

    public static void init() {
        Handlers.LootTable.register(new ILootTableRegisterListener() {
            @Override
            public void onMineshaftRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDBlocks.COOKING_POT, 1, 1, 1);
                add(loot, FDBlocks.SKILLET, 1, 1, 1);
                add(loot, FDItems.TOMATO_SEEDS, 2, 4, 4);
                add(loot, FDItems.CABBAGE_SEEDS, 2, 4, 4);
                add(loot, FDItems.RICE, 2, 4, 4);
                add(loot, FDBlocks.ROPE, 2, 12, 6);
            }

            @Override
            public void onDungeonOverworldRegister(List<WeightedRandomChestContent> loot) {
                addWildCropSeeds(loot, 1, 3, 3);
                add(loot, FDBlocks.ROPE, 2, 12, 6);
            }

            @Override
            public void onDungeonUnderworldRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.GOLDEN_KNIFE, 1, 1, 1);
                add(loot, FDItems.SMOKED_HAM, 2, 5, 3);
                add(loot, FDBlocks.ROPE, 4, 12, 4);
            }

            @Override
            public void onBlackSmithRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.FLINT_KNIFE, 1, 1, 2);
                add(loot, FDItems.IRON_KNIFE, 1, 1, 1);
                add(loot, FDItems.HAM, 1, 2, 3);
                add(loot, FDItems.MINCED_BEEF, 2, 6, 3);
                add(loot, FDItems.BACON, 2, 6, 3);
                add(loot, FDItems.MUTTON_CHOPS, 2, 6, 3);
                add(loot, FDItems.ONION, 1, 3, 3);
                add(loot, FDItems.TOMATO_SEEDS, 1, 3, 3);
            }

            @Override
            public void onDesertPyramidRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.TOMATO_SEEDS, 1, 3, 4);
                add(loot, FDItems.RICE, 1, 3, 4);
                add(loot, FDItems.GOLDEN_KNIFE, 1, 1, 1);
            }

            @Override
            public void onJunglePyramidRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.CABBAGE_SEEDS, 1, 3, 4);
                add(loot, FDItems.RICE, 1, 3, 4);
                add(loot, FDBlocks.ROPE, 2, 8, 5);
            }

            @Override
            public void onFortressRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.GOLDEN_KNIFE, 1, 1, 2);
                add(loot, FDItems.MITHRIL_KNIFE, 1, 1, 1);
                add(loot, FDItems.HAM, 2, 5, 4);
                add(loot, FDItems.SMOKED_HAM, 2, 5, 2);
            }

            @Override
            public void onStrongholdCorridorRegister(List<WeightedRandomChestContent> loot) {
                addStrongholdKnives(loot);
            }

            @Override
            public void onStrongholdCrossingRegister(List<WeightedRandomChestContent> loot) {
                addStrongholdKnives(loot);
            }

            @Override
            public void onStrongholdLibraryRegister(List<WeightedRandomChestContent> loot) {
                addStrongholdKnives(loot);
            }

            @Override
            public void onSwampHutRegister(List<WeightedRandomChestContent> loot) {
                add(loot, FDItems.RICE, 1, 4, 4);
                add(loot, FDItems.CABBAGE_SEEDS, 1, 3, 2);
                add(loot, FDBlocks.ROPE, 2, 8, 3);
            }
        });
    }

    private static void addStrongholdKnives(List<WeightedRandomChestContent> loot) {
        add(loot, FDItems.IRON_KNIFE, 1, 1, 2);
        add(loot, FDItems.ANCIENT_METAL_KNIFE, 1, 1, 1);
    }

    private static void addWildCropSeeds(List<WeightedRandomChestContent> loot, int minimum, int maximum, int weight) {
        add(loot, FDItems.TOMATO_SEEDS, minimum, maximum, weight);
        add(loot, FDItems.CABBAGE_SEEDS, minimum, maximum, weight);
        add(loot, FDItems.RICE, minimum, maximum, weight);
        add(loot, FDItems.ONION, minimum, maximum, weight);
    }

    private static void add(List<WeightedRandomChestContent> loot, Block block, int minimum, int maximum, int weight) {
        loot.add(new WeightedRandomChestContent(block.blockID, 0, minimum, maximum, weight));
    }

    private static void add(List<WeightedRandomChestContent> loot, Item item, int minimum, int maximum, int weight) {
        loot.add(new WeightedRandomChestContent(item.itemID, 0, minimum, maximum, weight));
    }
}
