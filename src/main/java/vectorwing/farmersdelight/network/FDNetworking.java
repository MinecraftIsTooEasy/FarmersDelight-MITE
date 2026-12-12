package vectorwing.farmersdelight.network;

import moddedmite.rustedironcore.api.hud.HotbarHint;
import moddedmite.rustedironcore.network.PacketReader;
import net.minecraft.ResourceLocation;
import vectorwing.farmersdelight.FarmersDelightMod;

public final class FDNetworking {

    public static final HotbarHint HOTBAR_HINT = HotbarHint.register(new ResourceLocation(FarmersDelightMod.MOD_ID, "hint"));

    public static void init() {
        PacketReader.registerServerPacketReader(C2SFlipSkilletPacket.CHANNEL, C2SFlipSkilletPacket::new);
        PacketReader.registerClientPacketReader(S2COpenCookingPotPacket.CHANNEL, S2COpenCookingPotPacket::new);
        PacketReader.registerClientPacketReader(S2CRichSoilBoostPacket.CHANNEL, S2CRichSoilBoostPacket::new);
    }
}
