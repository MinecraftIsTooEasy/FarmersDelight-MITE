package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.block.StoveBlock;
import vectorwing.farmersdelight.registry.FDTileEntities;
import vectorwing.farmersdelight.recipe.FDJsonRecipeLoader;
import net.minecraft.EntityItem;
import net.minecraft.FurnaceRecipes;
import net.minecraft.ItemFood;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;

public final class TileEntityStove extends TileEntity {

    public static final int SLOT_COUNT = 6;
    private static final int COOKING_TIME = 200;
    private final ItemStack[] items = new ItemStack[SLOT_COUNT];
    private final int[] progress = new int[SLOT_COUNT];

    @Override
    public void updateEntity() {
        if (worldObj == null || worldObj.isRemote) return;
        if (!worldObj.isAirOrPassableBlock(xCoord, yCoord + 1, zCoord, false)) {
            dropAllItems();
            return;
        }
        boolean lit = StoveBlock.isLit(worldObj.getBlockMetadata(xCoord, yCoord, zCoord));
        boolean dirty = false;
        boolean displayChanged = false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            ItemStack input = items[slot];
            if (input == null) continue;
            if (!lit) {
                int cooled = Math.max(0, progress[slot] - 2);
                dirty |= cooled != progress[slot];
                progress[slot] = cooled;
                continue;
            }
            ItemStack result = getCookingResult(input);
            if (result == null) continue;
            dirty = true;
            int cookingTime = Math.max(1, FDJsonRecipeLoader.getCookingTime(input, COOKING_TIME));
            if (++progress[slot] < cookingTime) continue;
            EntityItem output = new EntityItem(worldObj, xCoord + 0.5D, yCoord + 1.05D, zCoord + 0.5D, result.copy());
            output.motionX = worldObj.rand.nextGaussian() * 0.01D;
            output.motionY = 0.1D;
            output.motionZ = worldObj.rand.nextGaussian() * 0.01D;
            worldObj.spawnEntityInWorld(output);
            items[slot] = null;
            progress[slot] = 0;
            displayChanged = true;
        }
        if (dirty) onInventoryChanged();
        if (displayChanged) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public boolean addFood(ItemStack held) {
        if (!canAddFood(held)) return false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (items[slot] != null) continue;
            ItemStack inserted = held.copy();
            inserted.stackSize = 1;
            items[slot] = inserted;
            progress[slot] = 0;
            sync();
            return true;
        }
        return false;
    }

    public boolean canAddFood(ItemStack held) {
        if (getCookingResult(held) == null) return false;
        for (ItemStack item : items) {
            if (item == null) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getStored(int slot) {
        return slot >= 0 && slot < SLOT_COUNT ? items[slot] : null;
    }

    public boolean isEmpty() {
        for (ItemStack item : items) {
            if (item != null) return false;
        }
        return true;
    }

    public void dropAllItems() {
        if (worldObj == null || worldObj.isRemote) return;
        boolean changed = false;
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (items[slot] == null) continue;
            worldObj.spawnEntityInWorld(new EntityItem(worldObj,
                    xCoord + 0.5D, yCoord + 1.0D, zCoord + 0.5D, items[slot].copy()));
            items[slot] = null;
            progress[slot] = 0;
            changed = true;
        }
        if (changed) sync();
    }

    private static ItemStack getCookingResult(ItemStack input) {
        ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(input, -1);
        return result != null && result.getItem() instanceof ItemFood ? result : null;
    }

    private void sync() {
        onInventoryChanged();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot >= SLOT_COUNT) continue;
            items[slot] = ItemStack.loadItemStackFromNBT(entry);
            progress[slot] = entry.getShort("CookTime");
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int slot = 0; slot < SLOT_COUNT; slot++) {
            if (items[slot] == null) continue;
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte("Slot", (byte) slot);
            items[slot].writeToNBT(entry);
            entry.setShort("CookTime", (short) progress[slot]);
            list.appendTag(entry);
        }
        nbt.setTag("Items", list);
    }

    @Override
    public Packet getDescriptionPacket() {
        if (FDTileEntities.STOVE_DATA_TYPE < 0) return null;
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new Packet132TileEntityData(xCoord, yCoord, zCoord, FDTileEntities.STOVE_DATA_TYPE, nbt);
    }
}
