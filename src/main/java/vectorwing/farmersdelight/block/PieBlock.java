package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.client.FDSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.DamageSource;
import net.minecraft.EntityItem;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemFood;
import net.minecraft.ItemKnife;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.World;

public final class PieBlock extends Block {

    private final String sliceName;

    public PieBlock(int id, String sliceName) {
        super(id, Material.cake, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        this.sliceName = sliceName;
        setHardness(0.5F);
        setStepSound(Block.soundClothFootstep);
        setBlockBoundsForAllThreads(0.125D, 0.0D, 0.125D, 0.875D, 0.25D, 0.875D);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack slice = FDItems.get(sliceName) == null ? null : new ItemStack(FDItems.get(sliceName));
        if (slice == null) return false;
        ItemStack held = player.getHeldItemStack();
        if (held != null && held.getItem() instanceof ItemKnife) {
            if (!world.isRemote) {
                giveOrDrop(world, x, y, z, player, slice);
                held.tryDamageItem(DamageSource.generic, 1, player);
                consumeSlice(world, x, y, z);
                world.playSoundEffect(x + 0.5D, y + 0.25D, z + 0.5D,
                        FDSounds.FOOD_SLICE.toString(), 0.8F, 0.8F);
            }
            return true;
        }
        if (slice.getItem() instanceof ItemFood food && player.canIngest(food, slice.getItemSubtype())) {
            if (!world.isRemote) {
                player.addFoodValue(food);
                world.playSoundAtEntity(player, "random.eat", 0.8F, 0.8F);
                consumeSlice(world, x, y, z);
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        return 4 - (world.getBlockMetadata(x, y, z) & 3);
    }

    private static void consumeSlice(World world, int x, int y, int z) {
        int metadata = world.getBlockMetadata(x, y, z);
        int bites = (metadata & 3) + 1;
        if (bites >= 4) world.setBlockToAir(x, y, z);
        else world.setBlockMetadataWithNotify(x, y, z, (metadata & 12) | bites, 3);
    }

    private static void giveOrDrop(World world, int x, int y, int z, EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, stack));
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 16;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return FDHorizontalFacing.fromMetadata(metadata >> 2);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        return (metadata & 3) | (FDHorizontalFacing.toMetadata(direction) << 2);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return FDHorizontalFacing.placement(placer, false) << 2;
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
        return (info.getMetadata() & 3) == 0 ? dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F) : 0;
    }
}
