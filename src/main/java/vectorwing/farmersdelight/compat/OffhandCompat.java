package vectorwing.farmersdelight.compat;

import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.xiaoyu233.fml.FishModLoader;

public final class OffhandCompat {

    public static final boolean HAS_OFFHAND = FishModLoader.hasMod("offhand");

    public static ItemStack getOtherHandItem(EntityPlayer player) {
        return HAS_OFFHAND ? OffhandCompatImpl.getOtherHandItem(player) : null;
    }

    public static boolean consumeOneFromOtherHand(EntityPlayer player, ItemStack expected) {
        return HAS_OFFHAND && OffhandCompatImpl.consumeOneFromOtherHand(player, expected);
    }
}
