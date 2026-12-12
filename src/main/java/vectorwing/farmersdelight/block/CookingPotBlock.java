package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.inventory.ContainerCookingPot;
import vectorwing.farmersdelight.network.S2COpenCookingPotPacket;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import moddedmite.rustedironcore.network.Network;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.Container;
import net.minecraft.AxisAlignedBB;
import net.minecraft.EntityItem;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityXPOrb;
import net.minecraft.EnumFace;
import net.minecraft.EnumDirection;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.NBTTagCompound;
import net.minecraft.ServerPlayer;
import net.minecraft.TileEntity;
import net.minecraft.Vec3;
import net.minecraft.World;

public final class CookingPotBlock extends BlockContainer {

    public CookingPotBlock(int id) {
        super(id, Material.iron, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        setHardness(0.5F);
        setResistance(6.0F);
        setStepSound(FDBlockSounds.LANTERN);
        setBlockBoundsForAllThreads(0.125F, 0.0F, 0.125F, 0.875F, 0.625F, 0.875F);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityCookingPot();
    }

    @Override
    public Object getCollisionBounds(World world, int x, int y, int z, Entity entity) {
        return AxisAlignedBB.getAABBPool().getAABB(x + 0.125D, y, z + 0.125D, x + 0.875D, y + 0.625D, z + 0.875D);
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isSolid(boolean[] flags, int metadata) {
        return true;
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
        if (world.isRemote) return true;
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityCookingPot pot) || !(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        if (pot.useHeldContainer(serverPlayer)) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    FDSounds.FOOD_TAKE_PORTION.toString(), 1.0F, 1.0F);
            return true;
        }
        if (serverPlayer.openContainer != serverPlayer.inventoryContainer) serverPlayer.closeScreen();
        serverPlayer.currentWindowId = (serverPlayer.currentWindowId % 100) + 1;
        ContainerCookingPot container = new ContainerCookingPot(serverPlayer, pot);
        container.windowId = serverPlayer.currentWindowId;
        serverPlayer.openContainer = container;
        Network.sendToClient(serverPlayer, new S2COpenCookingPotPacket(container.windowId, x, y, z));
        container.addCraftingToCrafters(serverPlayer);
        return true;
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        return tile instanceof TileEntityCookingPot pot
                ? Container.calcRedstoneFromInventory(pot) : 0;
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int blockId, int metadata) {
        if (!world.isRemote) {
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (tile instanceof TileEntityCookingPot pot) {
                for (int slot = 0; slot < pot.getSizeInventory(); slot++) {
                    if (slot == TileEntityCookingPot.MEAL_SLOT) continue;
                    ItemStack stack = pot.getStackInSlot(slot);
                    if (stack != null) {
                        world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.4D, z + 0.5D, stack.copy()));
                    }
                }
                pot.dropStoredExperience();
            }
        }
        super.breakBlock(world, x, y, z, blockId, metadata);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (!info.world.getGameRules().getGameRuleBooleanValue("doTileDrops")) return 0;
        ItemStack stack = new ItemStack(blockID, 1, 0);
        if (info.tile_entity instanceof TileEntityCookingPot pot) {
            NBTTagCompound mealData = pot.writeMealToItemTag();
            if (mealData != null) {
                NBTTagCompound root = new NBTTagCompound();
                root.setCompoundTag(TileEntityCookingPot.ITEM_DATA_TAG, mealData);
                stack.setTagCompound(root);
            }
            if (pot.getCustomInvName() != null) stack.setItemName(pot.getCustomInvName());
        }

        EntityItem entityItem = info.createEntityItem(stack);
        entityItem.delayBeforeCanPickup = 10;
        if (info.wasPickedByPlayer()) {
            EntityPlayer player = info.getResponsiblePlayer();
            Vec3 center = player.getCenterPoint();
            entityItem.motionX = entityItem.motionY = entityItem.motionZ = 0.0D;
            entityItem.setPosition(center.xCoord, center.yCoord, center.zCoord);
            entityItem.delayBeforeCanPickup = 0;
        } else if (info.wasWindfall()) {
            entityItem.motionX = entityItem.motionY = entityItem.motionZ = 0.0D;
        }
        if (info.wasExploded()) {
            info.world.addToSpawnPendingList(entityItem, info.world.getTotalWorldTime() + 1L);
            entityItem.applyExplosionMotion(info.explosion);
        } else {
            info.world.spawnEntityInWorld(entityItem);
        }
        return 1;
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata, Entity placer, boolean testOnly) {
        if (!super.onBlockPlacedMITE(world, x, y, z, metadata, placer, testOnly)) return false;
        if (!testOnly && placer instanceof EntityLivingBase living) {
            ItemStack held = living.getHeldItemStack();
            TileEntity tile = world.getBlockTileEntity(x, y, z);
            if (held != null && held.hasTagCompound() && tile instanceof TileEntityCookingPot pot) {
                NBTTagCompound root = held.getTagCompound();
                if (root.hasKey(TileEntityCookingPot.ITEM_DATA_TAG)) {
                    pot.readMealFromItemTag(root.getCompoundTag(TileEntityCookingPot.ITEM_DATA_TAG));
                    world.markBlockForUpdate(x, y, z);
                }
            }
        }
        return true;
    }
}
