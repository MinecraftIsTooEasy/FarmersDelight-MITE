package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class TatamiBlock extends Block {

    private static final int PAIRED_BIT = 8;

    public TatamiBlock(int id) {
        super(id, Material.cloth, new BlockConstants());
        setHardness(0.8F);
        setCushioning(0.8F);
        setStepSound(Block.soundClothFootstep);
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        int facing = metadata & 7;
        return facing < 6 && (metadata == facing || metadata == (facing | PAIRED_BIT));
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return direction(metadata & 7);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        return (metadata & PAIRED_BIT) | directionMetadata(direction);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        int facing = face.getOpposite().ordinal();
        int neighborX = face.getOpposite().getNeighborX(x);
        int neighborY = face.getOpposite().getNeighborY(y);
        int neighborZ = face.getOpposite().getNeighborZ(z);
        boolean canPair = !(placer instanceof EntityPlayer player) || !player.isSneaking();
        if (canPair && world.getBlock(neighborX, neighborY, neighborZ) == this
                && (world.getBlockMetadata(neighborX, neighborY, neighborZ) & PAIRED_BIT) == 0) {
            return facing | PAIRED_BIT;
        }
        return facing;
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata, Entity placer, boolean testOnly) {
        if (testOnly || (metadata & PAIRED_BIT) == 0) return true;
        EnumDirection facing = getDirectionFacing(metadata);
        int neighborX = facing.getNeighborX(x);
        int neighborY = facing.getNeighborY(y);
        int neighborZ = facing.getNeighborZ(z);
        if (world.getBlock(neighborX, neighborY, neighborZ) == this) {
            int neighborMetadata = world.getBlockMetadata(neighborX, neighborY, neighborZ);
            if ((neighborMetadata & PAIRED_BIT) == 0) {
                world.setBlockMetadataWithNotify(neighborX, neighborY, neighborZ,
                        directionMetadata(opposite(facing)) | PAIRED_BIT, 3);
            }
        }
        return true;
    }

    @Override
    public boolean onNeighborBlockChange(World world, int x, int y, int z, int neighborBlockId) {
        int metadata = world.getBlockMetadata(x, y, z);
        if ((metadata & PAIRED_BIT) != 0) {
            EnumDirection facing = getDirectionFacing(metadata);
            Block neighbor = world.getBlock(facing.getNeighborX(x), facing.getNeighborY(y), facing.getNeighborZ(z));
            if (neighbor != this) world.setBlockMetadataWithNotify(x, y, z, metadata & 7, 3);
        }
        return super.onNeighborBlockChange(world, x, y, z, neighborBlockId);
    }

    private static EnumDirection direction(int metadata) {
        return switch (metadata) {
            case 0 -> EnumDirection.DOWN;
            case 1 -> EnumDirection.UP;
            case 2 -> EnumDirection.NORTH;
            case 3 -> EnumDirection.SOUTH;
            case 4 -> EnumDirection.WEST;
            default -> EnumDirection.EAST;
        };
    }

    private static int directionMetadata(EnumDirection direction) {
        if (direction == EnumDirection.DOWN) return 0;
        if (direction == EnumDirection.UP) return 1;
        if (direction == EnumDirection.NORTH) return 2;
        if (direction == EnumDirection.SOUTH) return 3;
        if (direction == EnumDirection.WEST) return 4;
        return 5;
    }

    private static EnumDirection opposite(EnumDirection direction) {
        if (direction == EnumDirection.DOWN) return EnumDirection.UP;
        if (direction == EnumDirection.UP) return EnumDirection.DOWN;
        if (direction == EnumDirection.NORTH) return EnumDirection.SOUTH;
        if (direction == EnumDirection.SOUTH) return EnumDirection.NORTH;
        if (direction == EnumDirection.WEST) return EnumDirection.EAST;
        return EnumDirection.WEST;
    }
}
