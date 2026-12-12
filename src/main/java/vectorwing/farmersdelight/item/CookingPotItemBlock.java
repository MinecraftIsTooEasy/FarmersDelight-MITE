package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;

import java.util.List;

public final class CookingPotItemBlock extends FDItemBlock {

    public CookingPotItemBlock(Block block) {
        super(block);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List info, boolean extendedInfo, Slot slot) {
        super.addInformation(stack, player, info, extendedInfo, slot);
        ItemStack meal = getStoredMeal(stack);
        if (meal != null) {
            info.add(EnumChatFormatting.GRAY + meal.getDisplayName() + " x" + meal.stackSize);
        }
    }

    public static ItemStack getStoredMeal(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()) return null;
        NBTTagCompound root = stack.getTagCompound();
        if (!root.hasKey(TileEntityCookingPot.ITEM_DATA_TAG)) return null;
        return TileEntityCookingPot.readMealStack(root.getCompoundTag(TileEntityCookingPot.ITEM_DATA_TAG));
    }
}
