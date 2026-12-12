package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.BlockBreakInfo;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.World;

public final class TomatoCropBlock extends FDCropBlock {

    public TomatoCropBlock(int id, String legacyTextureName, String seedName, String cropName, int stages) {
        super(id, legacyTextureName, seedName, cropName, stages);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    EnumFace face, float hitX, float hitY, float hitZ) {
        if (!isMature(world.getBlockMetadata(x, y, z))) return false;
        if (!world.isRemote) {
            int count = 1 + world.rand.nextInt(2);
            world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                    new ItemStack(FDItems.TOMATO, count)));
            if (world.rand.nextFloat() < 0.05F) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.5D, z + 0.5D,
                        new ItemStack(FDItems.ROTTEN_TOMATO)));
            }
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    FDSounds.TOMATO_PICK.toString(), 1.0F, 0.8F + world.rand.nextFloat() * 0.4F);
            world.setBlockMetadataWithNotify(x, y, z, 0, 3);
        }
        return true;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        int dropped = super.dropBlockAsEntityItem(info);
        if (!info.world.isRemote && this == FDBlocks.get("tomatoes_on_rope")
                && info.world.isAirBlock(info.x, info.y, info.z)) {
            info.world.setBlock(info.x, info.y, info.z, FDBlocks.ROPE.blockID, 0, 3);
        }
        return dropped;
    }
}
