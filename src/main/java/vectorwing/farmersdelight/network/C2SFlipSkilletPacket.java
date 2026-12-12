package vectorwing.farmersdelight.network;

import vectorwing.farmersdelight.item.SkilletItemBlock;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.ResourceLocation;

public final class C2SFlipSkilletPacket implements Packet {

    public static final ResourceLocation CHANNEL = new ResourceLocation("farmersdelight", "flip_skillet");

    public C2SFlipSkilletPacket() {}

    public C2SFlipSkilletPacket(PacketByteBuf ignored) {}

    @Override
    public void write(PacketByteBuf buf) {
    }

    @Override
    @Environment(EnvType.SERVER)
    public void apply(EntityPlayer player) {
        ItemStack stack = player.getItemInUse();
        if (stack == null || !(stack.getItem() instanceof SkilletItemBlock) || !stack.hasTagCompound()) return;
        NBTTagCompound tag = stack.getTagCompound();
        if (!tag.hasKey("Cooking") || tag.hasKey("FlipTimeStamp")) return;
        tag.setLong("FlipTimeStamp", player.worldObj.getTotalWorldTime());
        player.inventory.onInventoryChanged();
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }
}
