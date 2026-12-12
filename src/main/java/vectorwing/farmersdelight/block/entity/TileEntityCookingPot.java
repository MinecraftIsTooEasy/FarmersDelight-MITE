package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.block.StoveBlock;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDTileEntities;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityXPOrb;
import net.minecraft.EntityItem;
import net.minecraft.EnumParticle;
import net.minecraft.IInventory;
import net.minecraft.Item;
import net.minecraft.ItemVessel;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.NBTTagList;
import net.minecraft.Packet;
import net.minecraft.Packet132TileEntityData;
import net.minecraft.TileEntity;

import java.util.ArrayList;
import java.util.List;

public final class TileEntityCookingPot extends TileEntity implements IInventory {

    public static final String ITEM_DATA_TAG = "BlockEntityTag";
    public static final int INPUT_COUNT = 6;
    public static final int MEAL_SLOT = 6;
    public static final int CONTAINER_SLOT = 7;
    public static final int OUTPUT_SLOT = 8;
    private ItemStack[] items = new ItemStack[9];
    public int cookTime;
    public int cookTimeTotal = 200;
    private float storedExperience;
    private String activeRecipe;

    @Override
    public void updateEntity() {
        if (worldObj == null) return;
        if (worldObj.isRemote) {
            if (isHeated() && worldObj.rand.nextInt(10) == 0) {
                String sound = (items[MEAL_SLOT] == null
                        ? FDSounds.COOKING_POT_BOIL : FDSounds.COOKING_POT_BOIL_SOUP).toString();
                worldObj.playSoundEffect(xCoord + 0.5D, yCoord, zCoord + 0.5D,
                        sound, 0.5F, worldObj.rand.nextFloat() * 0.2F + 0.9F);
            }
            if (isHeated() && worldObj.rand.nextFloat() < 0.20F) {
                worldObj.spawnParticle(EnumParticle.bubble,
                        xCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.6D,
                        yCoord + 0.68D,
                        zCoord + 0.5D + (worldObj.rand.nextDouble() - 0.5D) * 0.6D,
                        0.0D, 0.02D, 0.0D);
            }
            if (isHeated() && worldObj.rand.nextFloat() < 0.05F) {
                worldObj.spawnParticle(EnumParticle.largesmoke,
                        xCoord + 0.5D, yCoord + 0.7D, zCoord + 0.5D,
                        0.0D, 0.01D, 0.0D);
            }
            return;
        }
        boolean changed = serveMeal();
        List<ItemStack> inputs = inputs();
        FDSpecialRecipeManager.CookingRecipe recipe = isHeated()
                ? FDSpecialRecipeManager.findCooking(inputs) : null;
        if (recipe == null || cannotCookRecipe(recipe)) {
            if (cookTime > 0) {
                cookTime = Math.max(0, cookTime - 2);
                changed = true;
            }
            activeRecipe = null;
        } else {
            if (!recipe.id().equals(activeRecipe)) cookTime = 0;
            activeRecipe = recipe.id();
            cookTimeTotal = Math.max(1, recipe.cookingTime());
            cookTime++;
            if (cookTime >= cookTimeTotal) {
                cookTime = 0;
                cook(recipe);
                changed = true;
            }
        }
        if (changed) {
            onInventoryChanged();
            worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        }
    }

    public boolean isHeated() {
        if (worldObj == null) return false;
        Block below = worldObj.getBlock(xCoord, yCoord - 1, zCoord);
        return below == Block.fire || below == Block.lavaMoving || below == Block.lavaStill
                || below == Block.furnaceBurning || below == FDBlocks.get("stove")
                && StoveBlock.isLit(worldObj.getBlockMetadata(xCoord, yCoord - 1, zCoord));
    }

    public boolean useHeldContainer(EntityPlayer player) {
        if (worldObj == null || worldObj.isRemote || player == null) return false;
        ItemStack meal = items[MEAL_SLOT];
        ItemStack held = player.getHeldItemStack();
        if (meal == null || held == null) return false;
        FDSpecialRecipeManager.CookingRecipe recipe = activeRecipe == null
                ? FDSpecialRecipeManager.findCookingByResult(meal)
                : FDSpecialRecipeManager.findCookingById(activeRecipe);
        ItemStack required = getMealContainer(meal, recipe);
        if (required == null || !same(required, held)) return false;
        ItemStack serving = meal.copy();
        serving.stackSize = 1;
        if (!player.inCreativeMode() && --held.stackSize <= 0) player.setHeldItemStack(null);
        if (!player.inventory.addItemStackToInventory(serving)) {
            worldObj.spawnEntityInWorld(new EntityItem(worldObj, player.posX, player.posY, player.posZ, serving));
        }
        if (--meal.stackSize <= 0) items[MEAL_SLOT] = null;
        onInventoryChanged();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        return true;
    }

    private List<ItemStack> inputs() {
        List<ItemStack> result = new ArrayList<>();
        for (int i = 0; i < INPUT_COUNT; i++) {
            if (items[i] != null) {
                result.add(items[i]);
            }
        }
        return result;
    }

    private boolean cannotCookRecipe(FDSpecialRecipeManager.CookingRecipe recipe) {
        ItemStack result = recipe.result();
        ItemStack stored = items[MEAL_SLOT];
        // Unserved portions use the pot's capacity; serveMeal applies the finished item's stack limit.
        return stored != null && (!same(stored, result)
                || stored.stackSize + result.stackSize > getInventoryStackLimit());
    }

    private void cook(FDSpecialRecipeManager.CookingRecipe recipe) {
        for (int i = 0; i < INPUT_COUNT; i++) {
            ItemStack stack = items[i];
            if (stack == null) continue;
            Item container = getIngredientRemainder(stack);
            if (--stack.stackSize <= 0) items[i] = null;
            if (container != null) {
                worldObj.spawnEntityInWorld(new EntityItem(worldObj,
                        xCoord + 0.5D, yCoord + 0.65D, zCoord + 0.5D, new ItemStack(container)));
            }
        }
        ItemStack result = recipe.result().copy();
        if (items[MEAL_SLOT] == null) items[MEAL_SLOT] = result;
        else items[MEAL_SLOT].stackSize += result.stackSize;
        storedExperience += recipe.experience();
        serveMeal();
    }

    public void awardStoredExperience(EntityPlayer player) {
        if (storedExperience <= 0.0F || worldObj == null || worldObj.isRemote) return;
        int xp = (int) storedExperience;
        if (worldObj.rand.nextFloat() < storedExperience - xp) xp++;
        storedExperience = 0.0F;
        if (xp > 0) player.addExperience(xp);
        onInventoryChanged();
    }

    public void dropStoredExperience() {
        if (storedExperience <= 0.0F || worldObj == null || worldObj.isRemote) return;
        int xp = (int) storedExperience;
        if (worldObj.rand.nextFloat() < storedExperience - xp) xp++;
        storedExperience = 0.0F;
        if (xp > 0) {
            worldObj.spawnEntityInWorld(new EntityXPOrb(worldObj,
                    xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D, xp));
        }
    }

    public NBTTagCompound writeMealToItemTag() {
        ItemStack meal = items[MEAL_SLOT];
        if (meal == null) return null;
        NBTTagCompound data = new NBTTagCompound();
        NBTTagList list = new NBTTagList();
        NBTTagCompound entry = new NBTTagCompound();
        entry.setByte("Slot", (byte) MEAL_SLOT);
        meal.writeToNBT(entry);
        list.appendTag(entry);
        data.setTag("Items", list);
        if (activeRecipe != null) data.setString("ActiveRecipe", activeRecipe);
        return data;
    }

    public void readMealFromItemTag(NBTTagCompound data) {
        ItemStack meal = readMealStack(data);
        if (meal == null) return;
        items[MEAL_SLOT] = meal;
        activeRecipe = data.hasKey("ActiveRecipe") ? data.getString("ActiveRecipe") : null;
        onInventoryChanged();
    }

    public static ItemStack readMealStack(NBTTagCompound data) {
        if (data == null || !data.hasKey("Items")) return null;
        NBTTagList list = data.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
            if ((entry.getByte("Slot") & 255) == MEAL_SLOT) {
                return ItemStack.loadItemStackFromNBT(entry);
            }
        }
        return null;
    }

    private boolean serveMeal() {
        ItemStack meal = items[MEAL_SLOT];
        if (meal == null) return false;
        FDSpecialRecipeManager.CookingRecipe recipe = activeRecipe == null
                ? FDSpecialRecipeManager.findCookingByResult(meal) : FDSpecialRecipeManager.findCookingById(activeRecipe);
        ItemStack output = items[OUTPUT_SLOT];
        if (output != null && !same(output, meal)) return false;

        int capacity = output == null ? meal.getMaxStackSize()
                : output.getMaxStackSize() - output.stackSize;
        ItemStack required = getMealContainer(meal, recipe);
        ItemStack containers = items[CONTAINER_SLOT];
        if (required != null) {
            if (!same(required, containers)) return false;
            capacity = Math.min(capacity, containers.stackSize);
        }
        int amount = Math.min(meal.stackSize, capacity);
        if (amount <= 0) return false;

        if (output == null) {
            output = meal.copy();
            output.stackSize = amount;
            items[OUTPUT_SLOT] = output;
        } else {
            output.stackSize += amount;
        }
        meal.stackSize -= amount;
        if (meal.stackSize <= 0) items[MEAL_SLOT] = null;
        if (required != null) {
            containers.stackSize -= amount;
            if (containers.stackSize <= 0) items[CONTAINER_SLOT] = null;
        }
        return true;
    }

    private static ItemStack getMealContainer(ItemStack meal,
                                               FDSpecialRecipeManager.CookingRecipe recipe) {
        if (recipe != null && recipe.container() != null) return recipe.container();
        Item container = meal.getItem().getContainerItem();
        return container == null ? null : new ItemStack(container);
    }

    private static Item getIngredientRemainder(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Item.potion || item == Item.expBottle) return Item.glassBottle;
        if (item instanceof ItemVessel vessel && !vessel.isEmpty()) return vessel.getEmptyVessel();
        return item.getContainerItem();
    }

    private static boolean same(ItemStack a, ItemStack b) {
        return a != null && b != null && a.itemID == b.itemID
                && a.getItemSubtype() == b.getItemSubtype();
    }

    public int getCookProgressScaled(int pixels) {
        return cookTimeTotal <= 0 ? 0 : cookTime * pixels / cookTimeTotal;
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
    public ItemStack decrStackSize(int slot, int amount) {
        ItemStack stack = items[slot];
        if (stack == null) return null;
        ItemStack result;
        if (stack.stackSize <= amount) {
            result = stack;
            items[slot] = null;
        } else {
            result = stack.splitStack(amount);
            if (stack.stackSize <= 0) items[slot] = null;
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
        int limit = slot < INPUT_COUNT ? 1 : getInventoryStackLimit();
        if (stack != null && stack.stackSize > limit) stack.stackSize = limit;
        onInventoryChanged();
    }

    @Override
    public String getUnlocalizedInvName() {
        return "container.farmersdelight.cooking_pot";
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
    }

    @Override
    public void closeChest() {
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack stack) {
        return slot < INPUT_COUNT || slot == CONTAINER_SLOT;
    }

    @Override
    public void destroyInventory() {
        items = new ItemStack[9];
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        items = new ItemStack[9];
        NBTTagList list = nbt.getTagList("Items");
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = (NBTTagCompound) list.tagAt(i);
            int slot = entry.getByte("Slot") & 255;
            if (slot < items.length) setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(entry));
        }
        cookTime = nbt.getShort("CookTime");
        cookTimeTotal = nbt.getShort("CookTimeTotal");
        activeRecipe = nbt.hasKey("ActiveRecipe") ? nbt.getString("ActiveRecipe") : null;
        storedExperience = nbt.getFloat("StoredExperience");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        NBTTagList list = new NBTTagList();
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) continue;
            NBTTagCompound entry = new NBTTagCompound();
            entry.setByte("Slot", (byte) i);
            items[i].writeToNBT(entry);
            list.appendTag(entry);
        }
        nbt.setTag("Items", list);
        nbt.setShort("CookTime", (short) cookTime);
        nbt.setShort("CookTimeTotal", (short) cookTimeTotal);
        if (activeRecipe != null) nbt.setString("ActiveRecipe", activeRecipe);
        nbt.setFloat("StoredExperience", storedExperience);
    }

    @Override
    public Packet getDescriptionPacket() {
        if (FDTileEntities.COOKING_POT_DATA_TYPE < 0) return null;
        NBTTagCompound nbt = new NBTTagCompound();
        writeToNBT(nbt);
        return new Packet132TileEntityData(xCoord, yCoord, zCoord, FDTileEntities.COOKING_POT_DATA_TYPE, nbt);
    }
}
