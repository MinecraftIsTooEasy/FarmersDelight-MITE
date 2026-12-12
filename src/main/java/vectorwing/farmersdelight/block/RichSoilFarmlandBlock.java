package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockFarmland;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockFenceGate;
import net.minecraft.BlockPistonMoving;
import net.minecraft.EnumFace;
import net.minecraft.Entity;
import net.minecraft.Material;
import net.minecraft.World;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockRegistry;

import java.util.Random;

public final class RichSoilFarmlandBlock extends Block {

    public RichSoilFarmlandBlock(int id) {
        super(id, Material.dirt, new BlockConstants().setNotAlwaysLegal());
        setHardness(0.6F);
        setStepSound(Block.soundGravelFootstep);
        setTickRandomly(true);
        setLightOpacity(255);
        setCushioning(0.4F);
        setBlockBoundsForAllThreads(0.0D, 0.0D, 0.0D, 1.0D, 0.9375D, 1.0D);
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote) return false;
        if (super.updateTick(world, x, y, z, random)) return true;
        int metadata = world.getBlockMetadata(x, y, z);
        int moisture = BlockFarmland.getWetness(metadata);
        // Original behavior: rain/water hydrates fully; dry soil never reverts.
        if (isNearWater(world, x, y, z) || world.canLightningStrikeAt(x, y + 1, z)) {
            if (moisture < 7) return BlockFarmland.water(world, x, y, z);
            return RichSoilBlock.tryBoostingPlantsAboveAndBelow(world, x, y, z, random);
        }
        return moisture > 0 && world.setBlockMetadataWithNotify(x, y, z,
                BlockFarmland.setWetness(metadata, moisture - 1), 2);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote && (isNearWater(world, x, y, z)
                || world.canLightningStrikeAt(x, y + 1, z))) {
            BlockFarmland.water(world, x, y, z);
        }
    }

    @Override
    public boolean isLegalAt(World world, int x, int y, int z, int metadata) {
        Block above = world.getBlock(x, y + 1, z);
        // FarmBlock's non-solid/gate/moving-piston rule, plus Farmer's Delight's fruit exception.
        // Do not delegate to MITE farmland: it additionally rejects bushes and some flowers.
        return above == null || !above.isSolid(world, x, y + 1, z)
                || above instanceof BlockFenceGate || above instanceof BlockPistonMoving
                || above == Block.melon || above == Block.pumpkin;
    }

    @Override
    public boolean onNotLegal(World world, int x, int y, int z, int metadata) {
        for (Object value : world.getEntitiesWithinAABB(Entity.class,
                getBoundingBoxFromPool(x, y, z, 0.0D, 0.9375D, 0.0D, 1.0D, 1.0D, 1.0D))) {
            Entity entity = (Entity) value;
            double lift = y + 1.0D - entity.boundingBox.minY;
            if (lift > 0.0D) entity.setPosition(entity.posX, entity.posY + lift, entity.posZ);
        }
        return world.setBlock(x, y, z, FDBlocks.RICH_SOIL.blockID, 0, 3);
    }

    @Override
    public void onFallenUpon(World world, int x, int y, int z, Entity entity, float fallDistance) {
        // Entity handles normal fall damage; rich farmland never tramples plants or itself.
    }

    @Override
    public Object getCollisionBounds(World world, int x, int y, int z, Entity entity) {
        return getBoundingBoxFromPool(x, y, z, 0.0D, 0.0D, 0.0D, 1.0D, 0.9375D, 1.0D);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, FDBlocks.RICH_SOIL);
    }

    @Override
    public int idPicked(World world, int x, int y, int z) {
        return FDBlocks.RICH_SOIL.blockID;
    }

    @Override
    public boolean canBeCarried() {
        return false;
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        // MITE fertilizer uses bit 8, independent of moisture in bits 0-2.
        return metadata >= 0 && metadata < 16;
    }

    @Override
    public boolean blocksPrecipitation(boolean[] flags, int metadata) {
        return true;
    }

    @Override
    public boolean isFaceFlatAndSolid(int metadata, EnumFace face) {
        return face.isBottom();
    }

    private static boolean isNearWater(World world, int x, int y, int z) {
        // Retain MITE's snow/ice hydration and include actual source water inside waterlogged blocks.
        if (BlockFarmland.isWaterNearby(world, x, y, z)) return true;
        for (int dx = -4; dx <= 4; dx++) {
            for (int dy = 0; dy <= 1; dy++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (WaterloggedBlockRegistry.isFullWaterBlock(world, x + dx, y + dy, z + dz)) return true;
                }
            }
        }
        return false;
    }
}
