package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class RopeBlock extends Block {

    public RopeBlock(int id) {
        super(id, Material.cloth, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.2F);
        setStepSound(Block.soundClothFootstep);
        setBlockBoundsForAllThreads(0.375D, 0.0D, 0.375D, 0.625D, 1.0D, 0.625D);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != FDBlocks.getItem("rope")) return false;
        int bottom = y;
        while (bottom > 0 && world.getBlock(x, bottom - 1, z) == this) bottom--;
        if (!world.isAirBlock(x, bottom - 1, z)) return false;
        if (!world.isRemote) {
            world.setBlock(x, bottom - 1, z, blockID, 0, 3);
            if (!player.inCreativeMode() && --held.stackSize <= 0) player.setHeldItemStack(null);
        }
        return true;
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return true;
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
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
    }
}
