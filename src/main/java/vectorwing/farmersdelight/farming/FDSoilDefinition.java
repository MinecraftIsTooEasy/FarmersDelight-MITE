package vectorwing.farmersdelight.farming;

import moddedmite.rustedironcore.api.plant.PlantSupportResult;
import moddedmite.rustedironcore.api.plant.SoilDefinition;
import net.minecraft.Block;
import net.minecraft.BlockCrops;
import net.minecraft.BlockMushroom;
import net.minecraft.BlockPlant;
import net.minecraft.BlockStem;

/** Farmer's Delight's soil policy; RIC owns the native planting and tool hooks. */
public record FDSoilDefinition(boolean farmland, boolean plains, boolean trees, boolean mushrooms) implements SoilDefinition {

    @Override
    public PlantSupportResult canSustainPlant(Block plant, int plantMetadata, int soilMetadata) {
        if (plant instanceof BlockMushroom) {
            return mushrooms ? PlantSupportResult.ALLOW : PlantSupportResult.DEFAULT;
        }
        if (plant instanceof BlockCrops || plant instanceof BlockStem) {
            return farmland ? PlantSupportResult.ALLOW : PlantSupportResult.DEFAULT;
        }
        return plant instanceof BlockPlant && (plains || farmland)
                ? PlantSupportResult.ALLOW : PlantSupportResult.DEFAULT;
    }

    @Override
    public boolean isFarmland(int metadata) {
        return farmland;
    }

    @Override
    public boolean supportsPlainsPlants(int metadata) {
        return plains || farmland;
    }

    @Override
    public boolean supportsTrees(int metadata) {
        return trees;
    }

    @Override
    public boolean preservesTreeSoil(int metadata) {
        return trees;
    }

    @Override
    public boolean supportsMushroomsInDaylight(int metadata) {
        return mushrooms;
    }
}
