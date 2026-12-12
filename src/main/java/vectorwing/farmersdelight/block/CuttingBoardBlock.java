package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.advancement.FDAdvancements;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import vectorwing.farmersdelight.block.entity.TileEntityCuttingBoard;
import vectorwing.farmersdelight.network.FDNetworking;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.DamageSource;
import net.minecraft.EntityItem;
import net.minecraft.Entity;
import net.minecraft.EnumDirection;
import net.minecraft.EntityPlayer;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.EnumFace;
import net.minecraft.EnumParticle;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class CuttingBoardBlock extends BlockContainer {

    public CuttingBoardBlock(int id) {
        super(id, Material.wood, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(2.0F);
        setResistance(3.0F);
        setStepSound(FDBlockSounds.WOOD);
        setBlockBoundsForAllThreads(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityCuttingBoard();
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
    public boolean isLegalOn(int metadata, Block blockBelow, int blockBelowMetadata) {
        return blockBelow != null;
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
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityCuttingBoard board)) return false;
        if (world.isRemote) return true;

        ItemStack held = player.getHeldItemStack();
        ItemStack stored = board.getStored();
        if (held == null) {
            if (stored != null) {
                ItemStack removed = board.removeStored();
                if (!player.inCreativeMode()) giveOrDrop(world, x, y, z, player, removed);
                world.playSoundEffect(x + 0.5D, y + 0.2D, z + 0.5D,
                        FDSounds.CUTTING_BOARD_REMOVE.toString(), 0.25F, 0.5F);
            }
            return true;
        }

        if (player.isSneaking() && stored == null && board.carveToolOnBoard(held)) {
            if (!player.inCreativeMode() && --held.stackSize <= 0) player.setHeldItemStack(null);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, FDSounds.CUTTING_BOARD_CARVE.toString(), 1.0F, 0.8F);
            return true;
        }

        if (board.canInsert(held)) {
            ItemStack remainder = board.insert(held);
            if (!player.inCreativeMode()) player.setHeldItemStack(remainder);
            world.playSoundEffect(x + 0.5D, y + 0.2D, z + 0.5D, FDSounds.CUTTING_BOARD_PLACE.toString(), 1.0F, 0.8F);
            return true;
        }

        FDSpecialRecipeManager.CuttingRecipe recipe = FDSpecialRecipeManager.findCutting(stored);
        if (recipe == null) {
            FDNetworking.HOTBAR_HINT.showTranslated(player, "block.farmersdelight.cutting_board.invalid_item");
            return true;
        }
        if (recipe.rejectsTool(held)) {
            FDNetworking.HOTBAR_HINT.showTranslated(player, "block.farmersdelight.cutting_board.invalid_tool");
            return true;
        }

        ItemStack particleStack = stored.copy();
        board.removeOne();
        int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune, held);
        int toolDamage = FDSpecialRecipeManager.getCuttingToolDamage(held, particleStack);
        for (ItemStack result : recipe.rollResults(world.rand, fortune)) {
            giveOrDrop(world, x, y, z, player, result.copy());
        }
        FDAdvancements.trigger(FDAdvancements.USE_CUTTING_BOARD, player);
        held.tryDamageItem(DamageSource.generic, toolDamage, player);
        board.playProcessingSound(recipe.sound(), held, particleStack);
        for (int particle = 0; particle < 5; particle++) {
            world.spawnParticleEx(EnumParticle.iconcrack,
                    particleStack.itemID, particleStack.getItemSubtype(), x + 0.5D, y + 0.2D, z + 0.5D,
                    (world.rand.nextDouble() - 0.5D) * 0.1D, 0.1D,
                    (world.rand.nextDouble() - 0.5D) * 0.1D);
        }
        if (board.getStored() != null) {
            FDNetworking.HOTBAR_HINT.showTranslated(player, "block.farmersdelight.cutting_board.remaining_items",
                    board.getStored().stackSize);
        } else {
            FDNetworking.HOTBAR_HINT.clear(player);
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
        if (!(tile instanceof TileEntityCuttingBoard board) || board.getStored() == null) return 0;
        ItemStack stored = board.getStored();
        int capacity = Math.min(64, stored.getMaxStackSize());
        if (capacity <= 0) return 0;
        return (int) Math.floor((double) stored.stackSize / capacity * 14.0D) + 1;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityCuttingBoard board && board.getStored() != null) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.25D, z + 0.5D,
                        board.getStored().copy()));
            }
        }
        super.breakBlock(world, x, y, z, blockId, metadata);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
    }

    private static void giveOrDrop(World world, int x, int y, int z, EntityPlayer player, ItemStack stack) {
        if (stack == null) return;
        if (!player.inventory.addItemStackToInventory(stack)) {
            world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, stack));
        }
    }
}
