package vectorwing.farmersdelight.network;

import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemDye;
import net.minecraft.ResourceLocation;
import vectorwing.farmersdelight.FarmersDelightMod;

public final class S2CRichSoilBoostPacket implements Packet {

    public static final ResourceLocation CHANNEL = new ResourceLocation(FarmersDelightMod.MOD_ID, "rich_soil_boost");
    private final int x;
    private final int y;
    private final int z;

    public S2CRichSoilBoostPacket(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public S2CRichSoilBoostPacket(PacketByteBuf buffer) {
        this(buffer.readInt(), buffer.readInt(), buffer.readInt());
    }

    @Override
    public void write(PacketByteBuf buffer) {
        buffer.writeInt(this.x);
        buffer.writeInt(this.y);
        buffer.writeInt(this.z);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void apply(EntityPlayer player) {
        // The original payload uses the vanilla bone-meal particles, with a count of 15.
        ItemDye.func_96603_a(player.worldObj, this.x, this.y, this.z, 15);
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }
}
