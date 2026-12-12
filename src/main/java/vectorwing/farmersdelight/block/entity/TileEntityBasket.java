package vectorwing.farmersdelight.block.entity;

import net.minecraft.AxisAlignedBB;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.IInventory;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.TileEntity;

public final class TileEntityBasket extends TileEntity implements IInventory {

    private ItemStack[] items = new ItemStack[27];
    private int transferCooldown;

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote || --transferCooldown > 0) return;
        transferCooldown = 8;
        if (worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord)) return;

        int facing = worldObj.getBlockMetadata(xCoord, yCoord, zCoord);
        double minX = xCoord, minY = yCoord, minZ = zCoord;
        double maxX = xCoord + 1.0D, maxY = yCoord + 1.0D, maxZ = zCoord + 1.0D;

        switch (facing) {
            case 0 -> minY--;
            case 1 -> maxY++;
            case 2 -> minZ--;
            case 3 -> maxZ++;
            case 4 -> minX--;
            case 5 -> maxX++;
            default -> {
                return;
            }
        }

        AxisAlignedBB area = AxisAlignedBB.getBoundingBoxFromPool(minX, minY, minZ, maxX, maxY, maxZ);
        for (Object candidate : worldObj.getEntitiesWithinAABB(EntityItem.class, area)) {
            EntityItem entity = (EntityItem) candidate;
            if (!entity.isEntityAlive()) continue;
            ItemStack remainder = insert(entity.getEntityItem().copy());
            if (remainder == null) entity.setDead();
            else entity.setEntityItemStack(remainder);
        }
    }

    private ItemStack insert(ItemStack incoming) {
        for (int i = 0; i < items.length && incoming.stackSize > 0; i++) {
            ItemStack stored = items[i];
            if (stored == null || stored.itemID != incoming.itemID
                    || stored.getItemSubtype() != incoming.getItemSubtype()
                    || !ItemStack.areItemStackTagsEqual(stored, incoming)) continue;
            int moved = Math.min(incoming.stackSize, stored.getMaxStackSize() - stored.stackSize);
            if (moved > 0) {
                stored.stackSize += moved;
                incoming.stackSize -= moved;
            }
        }
        for (int i = 0; i < items.length && incoming.stackSize > 0; i++) {
            if (items[i] != null) continue;
            int moved = Math.min(incoming.stackSize, Math.min(incoming.getMaxStackSize(), getInventoryStackLimit()));
            items[i] = incoming.copy();
            items[i].stackSize = moved;
            incoming.stackSize -= moved;
        }
        onInventoryChanged();
        return incoming.stackSize <= 0 ? null : incoming;
    }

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
        if (stack == null) {
            return null;
        }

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
        if (stack != null && stack.stackSize > 64) {
            stack.stackSize = 64;
        }
        onInventoryChanged();
    }

    @Override
    public String getUnlocalizedInvName() {
        return "container.farmersdelight.basket";
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer player) {
        return worldObj != null
                && worldObj.getBlockTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openChest() {
    }

    @Override
    public void closeChest() {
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
            if (slot < items.length) {
                items[slot] = ItemStack.loadItemStackFromNBT(entry);
            }
        }

        transferCooldown = nbt.getByte("TransferCooldown");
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
        nbt.setByte("TransferCooldown", (byte) transferCooldown);
    }
}
