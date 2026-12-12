package vectorwing.farmersdelight.compat;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import tschipp.carryon.api.CarryOnPlugin;

/** CarryOn integration for Farmer's Delight's internal block states. */
public final class FDCarryOnPlugin implements CarryOnPlugin {

    @Override
    public boolean denyCarryBlock(EntityPlayer player, Block block, int metadata) {
        String name = FDBlocks.nameOf(block);
        return name != null && !FDBlocks.isCarriedBlock(block);
    }
}
