package vectorwing.farmersdelight.world;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.World;
import net.minecraft.WorldGenerator;

import java.util.Random;

public final class WorldGenMushroomColony extends WorldGenerator {

    private final String colonyName;
    private final Block mushroom;

    public WorldGenMushroomColony(String colonyName, Block mushroom) {
        this.colonyName = colonyName;
        this.mushroom = mushroom;
    }

    @Override
    public boolean generate(World world, Random random, int originX, int originY, int originZ) {
        Block colony = FDBlocks.get(colonyName);
        if (colony == null) return false;

        // The original feature runs one patch for the colony and one for the
        // vanilla mushroom. Keeping these passes separate preserves its
        // density instead of making every attempt choose one half of the
        // feature at random.
        int placed = generatePatch(world, random, originX, originY, originZ, colony, true);
        placed += generatePatch(world, random, originX, originY, originZ, mushroom, false);
        return placed > 0;
    }

    private int generatePatch(World world, Random random, int originX, int originY, int originZ,
                              Block block, boolean colonyPatch) {
        int placed = 0;
        for (int attempt = 0; attempt < 64; attempt++) {
            int x = originX + random.nextInt(13) - 6;
            int y = originY + random.nextInt(7) - 3;
            int z = originZ + random.nextInt(13) - 6;
            if (y <= 0 || y >= 255 || !world.isAirBlock(x, y, z)
                    || world.getBlock(x, y - 1, z) != Block.mycelium) {
                continue;
            }

            int metadata = colonyPatch ? random.nextInt(4) : 0;
            if (world.setBlock(x, y, z, block.blockID, metadata, 2)) placed++;
        }
        return placed;
    }
}
