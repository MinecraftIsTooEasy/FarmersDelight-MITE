package vectorwing.farmersdelight.creativetab;

import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import huix.glacier.api.extension.creativetab.GlacierCreativeTabs;
import net.minecraft.CreativeTabs;
import net.minecraft.Item;
import net.minecraft.ItemBlock;

public final class FDCreativeTabs {

    public static final CreativeTabs BLOCKS = new GlacierCreativeTabs("farmersdelight.blocks") {
        @Override
        public int getTabIconItemIndex() {
            ItemBlock stove = FDBlocks.getItem("stove");
            return stove == null ? 1 : stove.itemID;
        }
    };

    public static final CreativeTabs ITEMS = new GlacierCreativeTabs("farmersdelight.items") {
        @Override
        public int getTabIconItemIndex() {
            Item cabbage = FDItems.get("cabbage");
            return cabbage == null ? Item.appleRed.itemID : cabbage.itemID;
        }
    };

}
