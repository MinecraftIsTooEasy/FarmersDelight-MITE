package vectorwing.farmersdelight.recipe;

import net.minecraft.ItemAxe;
import net.minecraft.ItemHoe;
import net.minecraft.ItemKnife;
import net.minecraft.ItemPickaxe;
import net.minecraft.ItemShears;
import net.minecraft.ItemShovel;
import net.minecraft.ItemStack;

public enum CuttingTool {

    KNIFE,
    AXE,
    SHOVEL,
    PICKAXE,
    HOE,
    SHEARS;

    boolean rejects(ItemStack stack) {
        return switch (this) {
            case KNIFE -> !(stack.getItem() instanceof ItemKnife);
            case AXE -> !(stack.getItem() instanceof ItemAxe);
            case SHOVEL -> !(stack.getItem() instanceof ItemShovel);
            case PICKAXE -> !(stack.getItem() instanceof ItemPickaxe);
            case HOE -> !(stack.getItem() instanceof ItemHoe);
            case SHEARS -> !(stack.getItem() instanceof ItemShears);
        };
    }
}
