package vectorwing.farmersdelight.item;

import net.minecraft.Block;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;

public class FDItemBlock extends ItemBlock {

    public FDItemBlock(Block block) {
        super(block);
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return 0;
    }

    @Override
    public int getHeatLevel(ItemStack stack) {
        return 0;
    }
}
