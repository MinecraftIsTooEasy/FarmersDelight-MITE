package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public class FeastBlock extends Block {

    private final String servingName;
    private final int maxServings;
    private final boolean leftovers;

    public FeastBlock(int id, String servingName, int maxServings, boolean leftovers) {
        super(id, Material.cake, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        this.servingName = servingName;
        this.maxServings = maxServings;
        this.leftovers = leftovers;
        setHardness(0.5F);
        setStepSound(FDBlockSounds.WOOD);
        setBlockBoundsForAllThreads(0.125D, 0.0D, 0.125D, 0.875D, 0.5D, 0.875D);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        int taken = world.getBlockMetadata(x, y, z);
        if (taken >= maxServings) {
            if (!world.isRemote) {
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                        Block.soundWoodFootstep.getBreakSound(), 0.8F, 0.8F);
                world.setBlockToAir(x, y, z);
            }
            return true;
        }
        Item servingItem = FDItems.get(getServingName(taken));
        if (servingItem == null) return false;
        Item required = servingItem.getContainerItem();
        ItemStack held = player.getHeldItemStack();
        if (required != null && (held == null || held.getItem() != required)) return false;
        if (!world.isRemote) {
            if (required != null && !player.inCreativeMode() && --held.stackSize <= 0) player.setHeldItemStack(null);
            ItemStack serving = new ItemStack(servingItem);
            if (!player.inventory.addItemStackToInventory(serving)) world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.4D, z + 0.5D, serving));
            int next = taken + 1;
            if (next >= maxServings && !leftovers) world.setBlockToAir(x, y, z);
            else world.setBlockMetadataWithNotify(x, y, z, next, 3);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    FDSounds.FOOD_TAKE_PORTION.toString(), 1.0F, 1.0F);
        }
        return true;
    }

    public int servingsLeft(int metadata) {
        return Math.max(0, maxServings - metadata);
    }

    protected String getServingName(int taken) {
        return servingName;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return servingsLeft(world.getBlockMetadata(x, y, z));
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata <= maxServings;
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
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below != null && below.isTopFlatAndSolid(belowMetadata);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return info.getMetadata() == 0 ? dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F) : 0;
    }
}
