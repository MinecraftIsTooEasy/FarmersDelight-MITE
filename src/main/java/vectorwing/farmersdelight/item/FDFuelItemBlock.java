package vectorwing.farmersdelight.item;

import net.minecraft.Block;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;

public final class FDFuelItemBlock extends ItemBlock {

    private final int burnTime;

    public FDFuelItemBlock(Block block, int burnTime) {
        super(block);
        this.burnTime = burnTime;
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return burnTime;
    }

    @Override
    public int getHeatLevel(ItemStack stack) {
        return burnTime > 0 ? 1 : 0;
    }
}
