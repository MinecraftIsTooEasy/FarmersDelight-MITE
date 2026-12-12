package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.block.StoveBlock;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDTileEntities;
import vectorwing.farmersdelight.recipe.FDJsonRecipeLoader;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Block;
import net.minecraft.EntityItem;
import net.minecraft.FurnaceRecipes;
import net.minecraft.ItemStack;
import net.minecraft.EnumParticle;
import net.minecraft.NBTTagCompound;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;

public final class TileEntitySkillet extends TileEntity {

    private ItemStack stored;
    private ItemStack skilletItem;
    private int cookingTime;
    private int cookingTimeTotal = 120;

    @Override
    public void updateEntity() {
        if (worldObj == null || stored == null) return;
        boolean heated = isHeated();
        ItemStack result = FurnaceRecipes.smelting().getSmeltingResult(stored, -1);
        if (worldObj.isRemote) {
            if (heated && result != null && worldObj.rand.nextInt(10) == 0) {
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord, zCoord + 0.5D,
                        FDSounds.SKILLET_SIZZLE.toString(), 0.4F,
                        worldObj.rand.nextFloat() * 0.2F + 0.9F);
            }
            if (heated && result != null && worldObj.rand.nextFloat() < 0.20F) {
                worldObj.spawnParticle(EnumParticle.largesmoke,
                        xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.4D,
                        yCoord + 0.28D,
                        zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.4D,
                        0.0D, 0.02D, 0.0D);
            }
            if (heated && result != null
                    && getFireAspectLevel() > 0
                    && worldObj.rand.nextFloat() < 0.10F) {
                worldObj.spawnParticle(EnumParticle.flame,
                        xCoord + 0.5D, yCoord + 0.28D, zCoord + 0.5D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.1D, 0.1D,
                        (worldObj.rand.nextDouble() - 0.5D) * 0.1D);
            }
            return;
        }
        if (!heated || result == null) {
            cookingTime = Math.max(0, cookingTime - 2);
            return;
        }
        int fireAspect = getFireAspectLevel();
        int baseTime = FDJsonRecipeLoader.getCookingTime(stored, 600);
        cookingTimeTotal = getSkilletCookingTime(baseTime, fireAspect);
        if (++cookingTime >= cookingTimeTotal) {
            ItemStack output = result.copy();
            stored.stackSize--;
            if (stored.stackSize <= 0) stored = null;
            cookingTime = 0;
            if (worldObj != null) worldObj.spawnEntityInWorld(new EntityItem(worldObj,
                    xCoord + 0.5D, yCoord + 0.3D, zCoord + 0.5D, output));
            onInventoryChanged();
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    public boolean canCook(ItemStack stack) {
        return FurnaceRecipes.smelting().getSmeltingResult(stack, -1) != null;
    }

    public ItemStack getStored() {
        return stored;
    }

    public ItemStack getSkilletItem() {
        return skilletItem;
    }

    public boolean isHeated() {
        if (worldObj == null) return false;
        Block below = worldObj.getBlock(xCoord, yCoord - 1, zCoord);
        return below == FDBlocks.get("stove")
                && StoveBlock.isLit(worldObj.getBlockMetadata(xCoord, yCoord - 1, zCoord))
                || below == Block.fire || below == Block.lavaStill
                || below == Block.lavaMoving || below == Block.furnaceBurning;
    }

    public void setSkilletItem(ItemStack stack) {
        skilletItem = stack;
        updateCookingTimeTotal();
        sync();
    }

    public void setStored(ItemStack stack) {
        stored = stack;
        cookingTime = 0;
        updateCookingTimeTotal();
        sync();
    }

    public void addStored(int amount) {
        if (stored != null && amount > 0) {
            stored.stackSize += amount;
            sync();
        }
    }

    public ItemStack removeStored() {
        ItemStack result = stored;
        stored = null;
        cookingTime = 0;
        updateCookingTimeTotal();
        sync();
        return result;
    }

    private void sync() {
        onInventoryChanged();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public static int getSkilletCookingTime(int originalCookingTime, int fireAspectLevel) {
        int cookingTime = originalCookingTime > 0 ? originalCookingTime : 600;
        int cookingSeconds = cookingTime / 20;
        float reduction = 0.2F;
        if (fireAspectLevel > 0) reduction -= fireAspectLevel * 0.05F;
        int result = (int) (cookingSeconds * reduction) * 20;
        return Math.max(60, Math.min(result, cookingTime));
    }

    private int getFireAspectLevel() {
        return skilletItem == null ? 0
                : EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect, skilletItem);
    }

    private void updateCookingTimeTotal() {
        int baseTime = FDJsonRecipeLoader.getCookingTime(stored, 600);
        cookingTimeTotal = getSkilletCookingTime(baseTime, getFireAspectLevel());
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        stored = nbt.hasKey("StoredItem") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("StoredItem")) : null;
        skilletItem = nbt.hasKey("SkilletItem") ? ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("SkilletItem")) : null;
        cookingTime = nbt.getShort("CookTime");
        cookingTimeTotal = nbt.hasKey("CookTimeTotal")
                ? Math.max(60, nbt.getShort("CookTimeTotal")) : 0;
        if (cookingTimeTotal <= 0) updateCookingTimeTotal();
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        if (stored != null) {
            NBTTagCompound item = new NBTTagCompound();
            stored.writeToNBT(item);
            nbt.setCompoundTag("StoredItem", item);
        }
        if (skilletItem != null) {
            NBTTagCompound item = new NBTTagCompound();
            skilletItem.writeToNBT(item);
            nbt.setCompoundTag("SkilletItem", item);
        }
        nbt.setShort("CookTime", (short) cookingTime);
        nbt.setShort("CookTimeTotal", (short) cookingTimeTotal);
    }

    @Override
    public Packet getDescriptionPacket() {
        if (FDTileEntities.SKILLET_DATA_TYPE < 0) return null;
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new Packet132TileEntityData(xCoord, yCoord, zCoord, FDTileEntities.SKILLET_DATA_TYPE, nbt);
    }
}
