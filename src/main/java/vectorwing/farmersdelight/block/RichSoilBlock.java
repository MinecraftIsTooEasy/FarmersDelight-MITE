package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Material;
import net.minecraft.World;
import vectorwing.farmersdelight.config.FDConfig;
import vectorwing.farmersdelight.farming.RichSoilGrowth;
import moddedmite.rustedironcore.api.event.Handlers;

import java.util.Random;

public final class RichSoilBlock extends Block {

    public RichSoilBlock(int id) {
        super(id, Material.dirt, new BlockConstants());
        setHardness(0.5F);
        setStepSound(Block.soundGravelFootstep);
        setTickRandomly(true);
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return false;
        Block plant = world.getBlock(x, y + 1, z);
        if (plant == Block.mushroomBrown || plant == Block.mushroomRed) {
            Block colony = plant == Block.mushroomBrown
                    ? FDBlocks.BROWN_MUSHROOM_COLONY : FDBlocks.RED_MUSHROOM_COLONY;
            return world.setBlock(x, y + 1, z, colony.blockID, 0, 3);
        }
        return tryBoostingPlantsAboveAndBelow(world, x, y, z, random);
    }

    public static boolean tryBoostingPlantsAboveAndBelow(World world, int x, int y, int z, Random random) {
        double chance = FDConfig.RICH_SOIL_BOOST_CHANCE.getDoubleValue();
        if (chance == 0.0D || random.nextFloat() > chance) return false;
        if (!Handlers.Plant.isPlantedFromBelow(world.getBlock(x, y + 1, z))
                && RichSoilGrowth.boostPlant(world, x, y + 1, z, random)) return true;
        return Handlers.Plant.isPlantedFromBelow(world.getBlock(x, y - 1, z))
                && RichSoilGrowth.boostPlant(world, x, y - 1, z, random);
    }
}
