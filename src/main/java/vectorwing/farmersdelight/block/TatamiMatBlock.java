package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.IBlockWithPartner;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class TatamiMatBlock extends Block implements IBlockWithPartner {

    private static final int HEAD_BIT = 8;

    public TatamiMatBlock(int id) {
        super(id, Material.cloth, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.3F);
        setCushioning(0.8F);
        setStepSound(Block.soundClothFootstep);
        setBlockBoundsForAllThreads(0.0D, 0.0D, 0.0D, 1.0D, 0.125D, 1.0D);
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 4 || metadata >= 8 && metadata < 12;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return FDHorizontalFacing.fromMetadata(metadata);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        return (metadata & HEAD_BIT) | FDHorizontalFacing.toMetadata(direction);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return FDHorizontalFacing.placement(placer, false);
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata, Entity placer, boolean testOnly) {
        if ((metadata & HEAD_BIT) != 0) return true;
        int partnerX = getPartnerOffsetX(metadata) + x;
        int partnerZ = getPartnerOffsetZ(metadata) + z;
        if (world.isAirBlock(partnerX, y - 1, partnerZ)) return false;
        return tryPlaceBlock(world, partnerX, y, partnerZ, EnumFace.TOP, metadata | HEAD_BIT,
                placer, true, true, testOnly);
    }

    @Override
    public boolean isLegalAt(World world, int x, int y, int z, int metadata) {
        if (!super.isLegalAt(world, x, y, z, metadata)) return false;
        return is_being_placed || !requiresPartner(metadata) || isPartnerPresent(world, x, y, z);
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below != null && below.isTopFlatAndSolid(belowMetadata);
    }

    @Override
    public int getPartnerOffsetX(int metadata) {
        EnumDirection direction = getDirectionFacing(metadata);
        int offset = direction.getNeighborX(0);
        return (metadata & HEAD_BIT) == 0 ? offset : -offset;
    }

    @Override
    public int getPartnerOffsetY(int metadata) {
        return 0;
    }

    @Override
    public int getPartnerOffsetZ(int metadata) {
        EnumDirection direction = getDirectionFacing(metadata);
        int offset = direction.getNeighborZ(0);
        return (metadata & HEAD_BIT) == 0 ? offset : -offset;
    }

    @Override
    public boolean requiresPartner(int metadata) {
        return true;
    }

    @Override
    public boolean isPartner(int metadata, Block neighbor, int neighborMetadata) {
        return neighbor == this && (neighborMetadata & HEAD_BIT) != (metadata & HEAD_BIT)
                && (neighborMetadata & 3) == (metadata & 3);
    }

    @Override
    public boolean partnerDropsAsItem(int metadata) {
        return (metadata & HEAD_BIT) != 0;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return (info.getMetadata() & HEAD_BIT) == 0
                ? dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F) : 0;
    }

    @Override
    public boolean isSolid(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }
}
