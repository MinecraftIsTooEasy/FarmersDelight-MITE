package vectorwing.farmersdelight.client;

import net.fabricmc.api.ClientModInitializer;
import net.xiaoyu233.fml.reload.event.MITEEvents;
import moddedmite.rustedironcore.api.event.Handlers;

public final class FarmersDelightClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        MITEEvents.MITE_EVENT_BUS.register(new FarmersDelightClientEvents());
        Handlers.Tooltip.register(new FDSacrificeTooltip());
        Handlers.FoodEffectTooltip.register(new FDFoodEffectsProvider());
        FDJsonModels.init();
    }
}
