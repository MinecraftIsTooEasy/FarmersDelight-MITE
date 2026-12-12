package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntityBasket;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.AxisAlignedBB;
import net.minecraft.Container;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.EnumDirection;
import net.minecraft.Entity;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class BasketBlock extends BlockContainer {

    private static final AxisAlignedBB[][] COLLISION_BOUNDS = createCollisionBounds();

    public BasketBlock(int id, Material material) {
        super(id, material, new BlockConstants().setNeverHidesAdjacentFaces());
        setHardness(1.5F);
        setStepSound(FDBlockSounds.WOOD);
        setBlockBoundsForAllThreads(0.0625D, 0.0625D, 0.0625D, 0.9375D, 0.9375D, 0.9375D);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityBasket();
    }

    @Override
    public Object getCollisionBounds(World world, int x, int y, int z, Entity entity) {
        int metadata = world.getBlockMetadata(x, y, z);
        return COLLISION_BOUNDS[metadata >= 0 && metadata < COLLISION_BOUNDS.length ? metadata : 1];
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 6;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return switch (metadata) {
            case 0 -> EnumDirection.DOWN;
            case 1 -> EnumDirection.UP;
            case 2 -> EnumDirection.NORTH;
            case 3 -> EnumDirection.SOUTH;
            case 4 -> EnumDirection.WEST;
            default -> EnumDirection.EAST;
        };
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        if (direction == EnumDirection.DOWN) return 0;
        if (direction == EnumDirection.UP) return 1;
        if (direction == EnumDirection.NORTH) return 2;
        if (direction == EnumDirection.SOUTH) return 3;
        if (direction == EnumDirection.WEST) return 4;
        return 5;
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return face.ordinal();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float a, float b, float c) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityBasket basket) {
                player.displayGUIChest(x, y, z, basket);
            }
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
        return tile instanceof TileEntityBasket basket
                ? Container.calcRedstoneFromInventory(basket) : 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int id, int metadata) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityBasket basket) {
                for (int i = 0; i < basket.getSizeInventory(); i++) {
                    ItemStack stack = basket.getStackInSlot(i);
                    if (stack != null) {
                        world.spawnEntityInWorld(new EntityItem(world, x + .5D, y + .5D, z + .5D, stack.copy()));
                    }
                }
            }
        }
        super.breakBlock(world, x, y, z, id, metadata);
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1F);
    }

    private static AxisAlignedBB[][] createCollisionBounds() {
        AxisAlignedBB[][] result = new AxisAlignedBB[6][];
        for (int facing = 0; facing < result.length; facing++) {
            result[facing] = hollowBounds(facing);
        }
        return result;
    }

    private static AxisAlignedBB[] hollowBounds(int facing) {
        double edge = 2.0D / 16.0D;
        AxisAlignedBB[] bounds = new AxisAlignedBB[5];
        if (facing == 0 || facing == 1) {
            bounds[0] = AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, edge, 1.0D, 1.0D);
            bounds[1] = AxisAlignedBB.getBoundingBox(1.0D - edge, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            bounds[2] = AxisAlignedBB.getBoundingBox(edge, 0.0D, 0.0D, 1.0D - edge, 1.0D, edge);
            bounds[3] = AxisAlignedBB.getBoundingBox(edge, 0.0D, 1.0D - edge, 1.0D - edge, 1.0D, 1.0D);
            bounds[4] = AxisAlignedBB.getBoundingBox(0.0D, facing == 0 ? 1.0D - edge : 0.0D, 0.0D, 1.0D, facing == 0 ? 1.0D : edge, 1.0D);
        } else if (facing == 2 || facing == 3) {
            bounds[0] = AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, 1.0D, edge, 1.0D);
            bounds[1] = AxisAlignedBB.getBoundingBox(0.0D, 1.0D - edge, 0.0D, 1.0D, 1.0D, 1.0D);
            bounds[2] = AxisAlignedBB.getBoundingBox(0.0D, edge, 0.0D, edge, 1.0D - edge, 1.0D);
            bounds[3] = AxisAlignedBB.getBoundingBox(1.0D - edge, edge, 0.0D, 1.0D, 1.0D - edge, 1.0D);
            bounds[4] = AxisAlignedBB.getBoundingBox(0.0D, edge, facing == 2 ? 1.0D - edge : 0.0D, 1.0D, 1.0D - edge, facing == 2 ? 1.0D : edge);
        } else {
            bounds[0] = AxisAlignedBB.getBoundingBox(0.0D, 0.0D, 0.0D, edge, 1.0D, 1.0D);
            bounds[1] = AxisAlignedBB.getBoundingBox(1.0D - edge, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
            bounds[2] = AxisAlignedBB.getBoundingBox(edge, 0.0D, 0.0D, 1.0D - edge, edge, 1.0D);
            bounds[3] = AxisAlignedBB.getBoundingBox(edge, 1.0D - edge, 0.0D, 1.0D - edge, 1.0D, 1.0D);
            bounds[4] = AxisAlignedBB.getBoundingBox(facing == 4 ? 1.0D - edge : 0.0D, 0.0D, 0.0D, facing == 4 ? 1.0D : edge, 1.0D, 1.0D);
        }
        return bounds;
    }
}
