package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.registry.FDTileEntities;
import net.minecraft.Block;
import net.minecraft.ItemBlock;
import net.minecraft.ItemKnife;
import net.minecraft.ItemTool;
import net.minecraft.ItemStack;
import net.minecraft.ItemShears;
import net.minecraft.NBTTagCompound;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;

public final class TileEntityCuttingBoard extends TileEntity {

    private ItemStack stored;
    private boolean itemCarvingBoard;

    public ItemStack getStored() {
        return stored;
    }

    public boolean canInsert(ItemStack incoming) {
        if (incoming == null || incoming.getItem() == null) return false;
        if (itemCarvingBoard) return false;
        if (stored == null) return incoming.stackSize > 0;
        return ItemStack.areItemStacksEqual(stored, incoming, true)
                && stored.stackSize < stored.getMaxStackSize();
    }

    public ItemStack insert(ItemStack incoming) {
        if (!canInsert(incoming)) return incoming;
        int capacity = stored == null ? incoming.getMaxStackSize()
                : stored.getMaxStackSize() - stored.stackSize;
        int moved = Math.min(incoming.stackSize, capacity);
        if (stored == null) {
            stored = incoming.copy();
            stored.stackSize = moved;
        } else {
            stored.stackSize += moved;
        }
        ItemStack remainder = incoming.copy();
        remainder.stackSize -= moved;
        contentsChanged();
        return remainder.stackSize > 0 ? remainder : null;
    }

    public void removeOne() {
        if (stored == null || itemCarvingBoard) return;
        stored.splitStack(1);
        if (stored.stackSize <= 0) stored = null;
        contentsChanged();
    }

    public ItemStack removeStored() {
        ItemStack result = stored;
        stored = null;
        itemCarvingBoard = false;
        contentsChanged();
        return result;
    }

    public boolean carveToolOnBoard(ItemStack toolStack) {
        if (stored != null || itemCarvingBoard || toolStack == null || toolStack.getItem() == null) {
            return false;
        }
        if (!(toolStack.getItem() instanceof ItemTool) && !(toolStack.getItem() instanceof ItemShears)) {
            return false;
        }
        stored = toolStack.copy();
        stored.stackSize = 1;
        itemCarvingBoard = true;
        contentsChanged();
        return true;
    }

    public boolean isItemCarvingBoard() {
        return itemCarvingBoard;
    }

    public void playProcessingSound(String soundEventId, ItemStack tool, ItemStack boardItem) {
        if (worldObj == null) return;
        if (soundEventId != null && !soundEventId.isEmpty()) {
            String sound = stripMinecraftNamespace(soundEventId);
            if (sound.equals("item.axe.strip")) {
                float pitch = worldObj.rand.nextBoolean() ? 1.0F : 0.85F;
                playSound(FDSounds.AXE_STRIP.toString(), 0.9F, pitch);
            } else {
                playSound(sound, 1.0F, 1.0F);
            }
            return;
        }
        if (tool.getItem() instanceof ItemShears) {
            playSound("mob.sheep.shear", 1.0F, 1.0F);
        } else if (tool.getItem() instanceof ItemKnife) {
            playSound(FDSounds.CUTTING_BOARD_KNIFE.toString(), 0.8F, 1.0F);
        } else if (boardItem.getItem() instanceof ItemBlock itemBlock) {
            Block block = itemBlock.getBlock();
            playSound(block.stepSound.getBreakSound(), 1.0F, 0.8F);
        } else {
            playSound(Block.soundWoodFootstep.getBreakSound(), 1.0F, 0.8F);
        }
    }

    private void playSound(String sound, float volume, float pitch) {
        worldObj.playSoundEffect(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D,
                sound, volume, pitch);
    }

    private static String stripMinecraftNamespace(String sound) {
        return sound.startsWith("minecraft:") ? sound.substring("minecraft:".length()) : sound;
    }

    private void contentsChanged() {
        onInventoryChanged();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        stored = nbt.hasKey("StoredItem")
                ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("StoredItem")) : null;
        itemCarvingBoard = nbt.getBoolean("IsItemCarved");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        if (stored != null) {
            NBTTagCompound item = new NBTTagCompound();
            stored.writeToNBT(item);
            nbt.setCompoundTag("StoredItem", item);
        }
        nbt.setBoolean("IsItemCarved", itemCarvingBoard);
    }

    @Override
    public Packet getDescriptionPacket() {
        if (FDTileEntities.CUTTING_BOARD_DATA_TYPE < 0) return null;
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new Packet132TileEntityData(xCoord, yCoord, zCoord, FDTileEntities.CUTTING_BOARD_DATA_TYPE, nbt);
    }
}
