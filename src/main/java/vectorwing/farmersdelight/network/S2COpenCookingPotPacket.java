package vectorwing.farmersdelight.network;

import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import vectorwing.farmersdelight.client.GuiCookingPot;
import vectorwing.farmersdelight.inventory.ContainerCookingPot;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.EntityPlayer;
import net.minecraft.Minecraft;
import net.minecraft.ResourceLocation;
import net.minecraft.TileEntity;

public final class S2COpenCookingPotPacket implements Packet {

    public static final ResourceLocation CHANNEL = new ResourceLocation("farmersdelight", "open_cooking_pot");
    private final int windowId;
    private final int x;
    private final int y;
    private final int z;

    public S2COpenCookingPotPacket(int windowId, int x, int y, int z) {
        this.windowId = windowId;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public S2COpenCookingPotPacket(PacketByteBuf buf) {
        windowId = buf.readVarInt();
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeVarInt(windowId);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void apply(EntityPlayer player) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.thePlayer == null) return;
        TileEntity tile = minecraft.theWorld.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityCookingPot pot)) return;
        ContainerCookingPot container = new ContainerCookingPot(minecraft.thePlayer, pot);
        container.windowId = windowId;
        minecraft.thePlayer.openContainer = container;
        minecraft.displayGuiScreen(new GuiCookingPot(minecraft.thePlayer, pot, container));
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }
}
