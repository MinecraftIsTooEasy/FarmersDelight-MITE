package vectorwing.farmersdelight.block;

import net.minecraft.AxisAlignedBB;
import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EntityItem;
import net.minecraft.Material;
import net.minecraft.World;

public final class CanvasRugBlock extends Block {

    public CanvasRugBlock(int id) {
        super(id, Material.materialCarpet, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.2F);
        setStepSound(Block.soundGrassFootstep);
        setLightOpacity(0);
        setBlockBoundsForAllThreads(0.0D, 0.0D, 0.0D, 1.0D, 0.0625D, 1.0D);
    }

    @Override
    public Object getCollisionBounds(World world, int x, int y, int z, Entity entity) {
        return entity instanceof EntityItem ? getStandardFormBoundingBoxFromPool(x, y, z).setMaxY(y + 0.0625D) : null;
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below != null && below.isTopFlatAndSolid(belowMetadata);
    }

    @Override
    public boolean isSolid(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean blocksPrecipitation(boolean[] flags, int metadata) {
        return true;
    }
}
