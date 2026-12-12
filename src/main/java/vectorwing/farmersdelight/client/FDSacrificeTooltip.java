package vectorwing.farmersdelight.client;

import moddedmite.rustedironcore.api.event.listener.ITooltipListener;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumChatFormatting;
import net.minecraft.I18n;
import net.minecraft.ItemStack;
import net.minecraft.Slot;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;

import java.util.List;

public final class FDSacrificeTooltip implements ITooltipListener {

    @Override
    public void onTooltipTail(ItemStack stack, List<String> tooltip, EntityPlayer player, boolean detailed, Slot slot) {
        if (stack.hasTagCompound()
                && stack.getTagCompound().getBoolean(FDSpecialRecipeManager.NON_SACRIFICIAL_TAG)) {
            tooltip.add(EnumChatFormatting.RED + I18n.getString("tooltip.farmersdelight.non_sacrificial"));
        }
    }
}
