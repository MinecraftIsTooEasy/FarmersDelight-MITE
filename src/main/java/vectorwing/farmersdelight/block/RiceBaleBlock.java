package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class RiceBaleBlock extends Block {

    public RiceBaleBlock(int id) {
        super(id, Material.plants, new BlockConstants());
        setHardness(0.5F);
        setCushioning(0.4F);
        setStepSound(Block.soundGrassFootstep);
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
}
