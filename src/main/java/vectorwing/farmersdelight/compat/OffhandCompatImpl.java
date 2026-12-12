package vectorwing.farmersdelight.compat;

import moddedmite.offhand.api.core.IOffhandPlayer;
import moddedmite.offhand.api.core.OffhandUtils;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;

/** Direct Offhand API calls, loaded only when Offhand is present. */
final class OffhandCompatImpl {

    static ItemStack getOtherHandItem(EntityPlayer player) {
        int offhandSlot = OffhandUtils.getOffhandSlot(player);
        if (player.inventory.currentItem == offhandSlot) {
            return ((IOffhandPlayer) player).getMainhandItem();
        }
        return OffhandUtils.getOffhandItem(player);
    }

    static boolean consumeOneFromOtherHand(EntityPlayer player, ItemStack expected) {
        if (expected == null) return false;

        ItemStack remaining = expected.copy();
        if (--remaining.stackSize <= 0) remaining = null;

        int offhandSlot = OffhandUtils.getOffhandSlot(player);
        if (player.inventory.currentItem != offhandSlot) {
            OffhandUtils.setPlayerOffhandItem(player, remaining);
            return true;
        }

        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++) {
            if (player.inventory.mainInventory[slot] == expected) {
                player.inventory.mainInventory[slot] = remaining;
                return true;
            }
        }
        return false;
    }
}
