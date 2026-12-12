package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.EnumParticle;
import net.minecraft.Material;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.World;

import java.util.Random;

public final class OrganicCompostBlock extends Block {

    public OrganicCompostBlock(int id) {
        super(id, Material.dirt, new BlockConstants());
        setHardness(0.5F);
        setStepSound(FDBlockSounds.CROP);
        setTickRandomly(true);
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return false;
        float chance = world.canBlockSeeTheSky(x, y + 1, z) ? 0.10F : 0.05F;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            if (isCompostActivator(world.getBlock(x + dx, y + dy, z + dz))) chance += 0.02F;
        }
        boolean water = false;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -1; dz <= 1; dz++) {
            if (world.getBlockMaterial(x + dx, y + dy, z + dz) == Material.water) water = true;
        }
        if (water) chance += 0.10F;
        if (random.nextFloat() > chance) return false;
        int stage = world.getBlockMetadata(x, y, z) & 7;
        if (stage >= 7) {
            Block soil = FDBlocks.get("rich_soil");
            return soil != null && world.setBlock(x, y, z, soil.blockID, 0, 3);
        }
        return world.setBlockMetadataWithNotify(x, y, z, stage + 1, 3);
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata <= 7;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return 8 - (world.getBlockMetadata(x, y, z) & 7);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (random.nextInt(10) == 0) {
            world.spawnParticle(EnumParticle.townaura,
                    x + random.nextFloat(), y + 1.1D, z + random.nextFloat(),
                    0.0D, 0.0D, 0.0D);
        }
    }

    private static boolean isCompostActivator(Block block) {
        return block == Block.mushroomBrown || block == Block.mushroomRed
                || block == Block.mycelium || block == FDBlocks.get("organic_compost")
                || block == FDBlocks.get("rich_soil") || block == FDBlocks.get("rich_soil_farmland")
                || block instanceof MushroomColonyBlock;
    }
}
