package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntityCabinet;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.Container;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class CabinetBlock extends BlockContainer {

    public CabinetBlock(int id, Material material) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
        setHardness(2.0F);
        setResistance(3.0F);
        setStepSound(FDBlockSounds.WOOD);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityCabinet();
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 4;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return FDHorizontalFacing.fromMetadata(metadata);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        return FDHorizontalFacing.toMetadata(direction);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return FDHorizontalFacing.placement(placer, true);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityCabinet cabinet) player.displayGUIChest(x, y, z, cabinet);
        }
        return true;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        return tile instanceof TileEntityCabinet cabinet
                ? Container.calcRedstoneFromInventory(cabinet) : 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityCabinet cabinet) {
                for (int i = 0; i < cabinet.getSizeInventory(); i++) {
                    ItemStack stack = cabinet.getStackInSlot(i);
                    if (stack != null) world.spawnEntityInWorld(new EntityItem(world,
                            x + 0.5D, y + 0.5D, z + 0.5D, stack.copy()));
                }
            }
        }
        super.breakBlock(world, x, y, z, blockId, metadata);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
    }
}
