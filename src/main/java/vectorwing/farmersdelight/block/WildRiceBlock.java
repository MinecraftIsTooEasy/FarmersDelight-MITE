package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockPlant;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumBlockFX;
import net.minecraft.EnumFace;
import net.minecraft.IBlockWithPartner;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockRegistry;

public final class WildRiceBlock extends BlockPlant implements IBlockWithPartner {

    public static final int LOWER = 0;
    public static final int UPPER = 8;

    public WildRiceBlock(int id) {
        super(id);
        setHardness(0.0F);
        setStepSound(Block.soundGrassFootstep);
        setBlockBoundsForAllThreads(0.1D, 0.0D, 0.1D, 0.9D, 1.0D, 0.9D);
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata == LOWER || metadata == UPPER;
    }

    @Override
    public int getBlockSubtypeUnchecked(int metadata) {
        return 0;
    }

    @Override
    public boolean isLegalAt(World world, int x, int y, int z, int metadata) {
        return super.isLegalAt(world, x, y, z, metadata)
                && (is_being_placed || isPartnerPresent(world, x, y, z));
    }

    @Override
    public boolean isLegalOn(int metadata, Block blockBelow, int blockBelowMetadata) {
        if (metadata == UPPER) {
            return blockBelow == this && blockBelowMetadata == LOWER;
        }
        return blockBelow == Block.grass || blockBelow == Block.dirt || blockBelow == Block.sand;
    }

    @Override
    public boolean canBePlacedAt(World world, int x, int y, int z, int metadata) {
        if (metadata == LOWER && !WaterloggedBlockRegistry.isFullWaterBlock(world, x, y, z)) {
            return false;
        }
        return super.canBePlacedAt(world, x, y, z, metadata);
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata,
                                     Entity placer, boolean testOnly) {
        if (metadata == UPPER) {
            return super.onBlockPlacedMITE(world, x, y, z, metadata, placer, testOnly);
        }
        if (!world.isAirBlock(x, y + 1, z)
                || !super.onBlockPlacedMITE(world, x, y, z, metadata, placer, testOnly)) {
            return false;
        }
        return tryPlaceBlock(world, x, y + 1, z, EnumFace.TOP, UPPER, placer,
                false, false, testOnly);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != Item.manure) return false;
        if (!world.isRemote) {
            if (world.rand.nextFloat() < 0.3F) {
                dropBlockAsEntityItem(new BlockBreakInfo(world, x, y, z).setOther(),
                        blockID, 0, 1, 1.0F);
            }
            world.blockFX(EnumBlockFX.manure, x, y, z);
            if (!player.inCreativeMode()) player.convertOneOfHeldItem(null);
        }
        return true;
    }

    @Override
    public void onBlockAboutToBeBroken(BlockBreakInfo info) {
        if (info.getMetadata() != UPPER || info.world.getBlock(info.x, info.y - 1, info.z) != this) {
            return;
        }
        if (info.isResponsiblePlayerInCreativeMode()) {
            info.world.setBlockToAir(info.x, info.y - 1, info.z);
        } else if (info.wasHarvested() && info.getHarvesterItem() == Item.shears) {
            info.world.setBlockToAir(info.x, info.y - 1, info.z);
        } else if (info.wasExploded()) {
            dropBlockAsEntityItem(new BlockBreakInfo(info.world, info.x, info.y - 1, info.z)
                    .setExploded(info.explosion));
            info.world.setBlockToAir(info.x, info.y - 1, info.z);
        }
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (info.getHarvesterItem() == Item.shears) {
            return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
        }
        if (info.getMetadata() != LOWER) return 0;
        return dropBlockAsEntityItem(info, FDItems.RICE.itemID, 0, 1, 1.0F);
    }

    @Override
    public int getPartnerOffsetX(int metadata) {
        return 0;
    }

    @Override
    public int getPartnerOffsetY(int metadata) {
        return metadata == UPPER ? -1 : 1;
    }

    @Override
    public int getPartnerOffsetZ(int metadata) {
        return 0;
    }

    @Override
    public boolean requiresPartner(int metadata) {
        return true;
    }

    @Override
    public boolean isPartner(int metadata, Block neighborBlock, int neighborMetadata) {
        return neighborBlock == this && neighborMetadata != metadata && isValidMetadata(neighborMetadata);
    }

    @Override
    public boolean partnerDropsAsItem(int metadata) {
        return metadata == UPPER;
    }

    @Override
    public boolean canBeReplacedBy(int metadata, Block otherBlock, int otherBlockMetadata) {
        return false;
    }

    @Override
    public String getMetadataNotes() {
        return "0=lower, 8=upper";
    }
}
