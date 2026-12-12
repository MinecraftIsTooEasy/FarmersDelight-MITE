package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class StrawBaleBlock extends Block {

    public StrawBaleBlock(int id) {
        super(id, Material.plants, new BlockConstants());
        setHardness(0.5F);
        setCushioning(0.4F);
        setStepSound(Block.soundGrassFootstep);
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata == 0 || metadata == 4 || metadata == 8;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return (metadata & 4) != 0 ? EnumDirection.WEST
                : (metadata & 8) != 0 ? EnumDirection.NORTH : EnumDirection.DOWN;
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        if (direction == EnumDirection.EAST || direction == EnumDirection.WEST) return 4;
        if (direction == EnumDirection.NORTH || direction == EnumDirection.SOUTH) return 8;
        return 0;
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return face.isEastOrWest() ? 4 : face.isNorthOrSouth() ? 8 : 0;
    }
}
