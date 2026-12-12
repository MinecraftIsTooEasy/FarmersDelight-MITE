package vectorwing.farmersdelight.farming;

import net.minecraft.ServerPlayer;
import net.minecraft.World;
import moddedmite.rustedironcore.api.event.Handlers;
import vectorwing.farmersdelight.network.S2CRichSoilBoostPacket;
import moddedmite.rustedironcore.network.Network;

import java.util.Random;

/** Ports bone-meal operations rather than accelerating unrelated random-tick side effects. */
public final class RichSoilGrowth {

    public static boolean boostPlant(World world, int x, int y, int z, Random random) {
        if (!Handlers.Plant.performBonemeal(world, x, y, z, random)) return false;
        S2CRichSoilBoostPacket packet = new S2CRichSoilBoostPacket(x, y, z);
        for (Object value : world.playerEntities) {
            if (value instanceof ServerPlayer player
                    && player.getServerForPlayer().getPlayerManager().isPlayerWatchingChunk(player, x >> 4, z >> 4)) {
                Network.sendToClient(player, packet);
            }
        }
        return true;
    }
}
