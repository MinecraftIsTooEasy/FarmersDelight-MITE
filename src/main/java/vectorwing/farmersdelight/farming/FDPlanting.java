package vectorwing.farmersdelight.farming;

import moddedmite.rustedironcore.api.event.Handlers;
import net.minecraft.Block;
import vectorwing.farmersdelight.block.FDCropBlock;
import vectorwing.farmersdelight.registry.FDBlocks;

public final class FDPlanting {

    public static void register() {
        Handlers.Plant.registerSoil(FDBlocks.RICH_SOIL, new FDSoilDefinition(false, true, true, true));
        Handlers.Plant.registerSoil(FDBlocks.RICH_SOIL_FARMLAND, new FDSoilDefinition(true, false, false, false));
        Handlers.Plant.registerSoil(FDBlocks.ORGANIC_COMPOST, new FDSoilDefinition(false, false, false, true));
        Handlers.Plant.registerTilling(FDBlocks.RICH_SOIL, (world, x, y, z) ->
                world.isAirBlock(x, y + 1, z) ? FDBlocks.RICH_SOIL_FARMLAND : null);
        for (Block block : new Block[]{FDBlocks.CABBAGES, FDBlocks.ONIONS, FDBlocks.BUDDING_TOMATOES,
                FDBlocks.TOMATOES, FDBlocks.TOMATOES_ON_ROPE, FDBlocks.RICE, FDBlocks.RICE_PANICLES}) {
            Handlers.Plant.registerBonemeal(block, ((FDCropBlock) block)::growFromRichSoil);
        }
    }
}
