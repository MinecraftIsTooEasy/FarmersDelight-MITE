package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.Material;
import net.minecraft.World;

public final class SafetyNetBlock extends Block {

    public SafetyNetBlock(int id) {
        super(id, Material.cloth, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.2F);
        setStepSound(Block.soundClothFootstep);
        setBlockBoundsForAllThreads(0.0D, 0.4375D, 0.0D, 1.0D, 0.5625D, 1.0D);
    }

    @Override
    public void onFallenUpon(World world, int x, int y, int z, Entity entity, float distance) {
        entity.fallDistance = 0.0F;
        if (entity.isSneaking() || entity.motionY >= 0.0D) return;
        double bounce = entity instanceof EntityLivingBase ? 0.6D : 0.8D;
        entity.motionY = -entity.motionY * bounce;
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isSolid(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
    }
}
