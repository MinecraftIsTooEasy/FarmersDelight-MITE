package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntitySkillet;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.EntityItem;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EnumDirection;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.Vec3;
import net.minecraft.World;

public final class SkilletBlock extends BlockContainer {

    public SkilletBlock(int id) {
        super(id, Material.iron, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.5F);
        setResistance(6.0F);
        setStepSound(FDBlockSounds.LANTERN);
        setBlockBoundsForAllThreads(0.0625D, 0.0D, 0.0625D, 0.9375D, 0.25D, 0.9375D);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntitySkillet();
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata, Entity placer, boolean testOnly) {
        if (!super.onBlockPlacedMITE(world, x, y, z, metadata, placer, testOnly)) return false;
        if (!testOnly && placer instanceof EntityLivingBase living
                && world.getBlockTileEntity(x, y, z) instanceof TileEntitySkillet skillet) {
            ItemStack held = living.getHeldItemStack();
            if (held != null) {
                ItemStack placed = held.copy();
                placed.stackSize = 1;
                skillet.setSkilletItem(placed);
            }
        }
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntitySkillet skillet)) return false;
        ItemStack held = player.getHeldItemStack();
        if (!world.isRemote) {
            if (held != null && skillet.canCook(held)
                    && (skillet.getStored() == null || (skillet.getStored().itemID == held.itemID
                    && skillet.getStored().getItemSubtype() == held.getItemSubtype()))) {
                boolean wasEmpty = skillet.getStored() == null;
                int capacity = skillet.getStored() == null ? held.getMaxStackSize()
                        : held.getMaxStackSize() - skillet.getStored().stackSize;
                int moved = Math.min(held.stackSize, Math.max(0, capacity));
                if (moved <= 0) return true;
                ItemStack inserted = held.copy();
                inserted.stackSize = moved;
                if (skillet.getStored() == null) skillet.setStored(inserted);
                else skillet.addStored(moved);
                if (wasEmpty && skillet.isHeated()) {
                    world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                            FDSounds.SKILLET_ADD_FOOD.toString(), 0.8F, 1.0F);
                }
                world.playSoundEffect(x + 0.5D, y + 0.25D, z + 0.5D, FDSounds.LANTERN_PLACE.toString(), 0.7F, 1.0F);
                if (!player.inCreativeMode()) {
                    held.stackSize -= moved;
                    if (held.stackSize <= 0) player.setHeldItemStack(null);
                }
            } else if (skillet.getStored() != null && held == null) {
                ItemStack result = skillet.removeStored();
                if (!player.inventory.addItemStackToInventory(result)) world.spawnEntityInWorld(
                        new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, result));
            }
        }
        return true;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntitySkillet skillet && skillet.getStored() != null) world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, skillet.getStored().copy()));
        }
        super.breakBlock(world, x, y, z, blockId, metadata);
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
        return below != null;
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
        return FDHorizontalFacing.placement(placer, false);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (!info.world.getGameRules().getGameRuleBooleanValue("doTileDrops")) return 0;
        ItemStack stack = info.tile_entity instanceof TileEntitySkillet skillet && skillet.getSkilletItem() != null
                ? skillet.getSkilletItem().copy() : new ItemStack(blockID, 1, 0);
        stack.stackSize = 1;
        EntityItem entityItem = info.createEntityItem(stack);
        entityItem.delayBeforeCanPickup = 10;
        if (info.wasPickedByPlayer()) {
            EntityPlayer player = info.getResponsiblePlayer();
            Vec3 center = player.getCenterPoint();
            entityItem.motionX = entityItem.motionY = entityItem.motionZ = 0.0D;
            entityItem.setPosition(center.xCoord, center.yCoord, center.zCoord);
            entityItem.delayBeforeCanPickup = 0;
        }
        if (info.wasExploded()) {
            info.world.addToSpawnPendingList(entityItem, info.world.getTotalWorldTime() + 1L);
            entityItem.applyExplosionMotion(info.explosion);
        } else {
            info.world.spawnEntityInWorld(entityItem);
        }
        return 1;
    }
}
