package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.client.FDSounds;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumDirection;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.TileEntity;

public final class TileEntityCabinet extends TileEntity implements IInventory {

    private ItemStack[] items = new ItemStack[27];
    private int viewers;

    @Override
    public int getSizeInventory() {
        return items.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return items[slot];
    }

    @Override
    public ItemStack decrStackSize(int slot, int count) {
        ItemStack stack = items[slot];
        if (stack == null) return null;
        ItemStack result;
        if (stack.stackSize <= count) {
            result = stack;
            items[slot] = null;
        } else {
            result = stack.splitStack(count);
            if (stack.stackSize <= 0) {
                items[slot] = null;
            }
        }
        onInventoryChanged();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int slot) {
        ItemStack result = items[slot];
        items[slot] = null;
        return result;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack stack) {
        items[slot] = stack;
        if (stack != null && stack.stackSize > getInventoryStackLimit()) stack.stackSize = getInventoryStackLimit();
        onInventoryChanged();
    }

    @Override
    public String getUnlocalizedInvName() {
        return "container.farmersdelight.cabinet";
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null && worldObj.getBlockTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openChest() {
        if (viewers < 0) viewers = 0;
        boolean wasClosed = viewers == 0;
        viewers++;
        if (worldObj != null) {
            if (!worldObj.isRemote && wasClosed) {
                playCabinetSound(true);
            }
            if (!worldObj.isRemote) {
                worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType().blockID, 1, viewers);
            }
        }
    }

    @Override
    public void closeChest() {
        boolean wasOpen = viewers > 0;
        if (viewers > 0) viewers--;
        if (worldObj != null) {
            if (!worldObj.isRemote && wasOpen && viewers == 0) {
                playCabinetSound(false);
            }
            if (!worldObj.isRemote) {
                worldObj.addBlockEvent(xCoord, yCoord, zCoord, getBlockType().blockID, 1, viewers);
            }
        }
    }

    @Override
    public boolean receiveClientEvent(int event, int value) {
        if (event == 1) {
            viewers = value;
            return true;
        }
        return super.receiveClientEvent(event, value);
    }

    private void playCabinetSound(boolean open) {
        Block block = getBlockType();
        EnumDirection facing = block.getDirectionFacing(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
        worldObj.playSoundEffect(xCoord + 0.5D + facing.getNeighborX(0) / 2.0D, yCoord + 0.5D,
                zCoord + 0.5D + facing.getNeighborZ(0) / 2.0D,
                (open ? FDSounds.CABINET_OPEN : FDSounds.CABINET_CLOSE).toString(),
                0.5F, worldObj.rand.nextFloat() * 0.1F + 0.9F);
    }

    public boolean isOpen() {
        return viewers > 0;
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public void destroyInventory() {
        items = new ItemStack[27];
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        items = new ItemStack[27];
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < items.length) items[slot] = ItemStack.loadItemStackFromNBT(entry);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                continue;
            }
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte("Slot", (byte) i);
            items[i].writeToNBT(entry);
            list.appendTag(entry);
        }
        nbt.setTag("Items", list);
    }
}
