package vectorwing.farmersdelight.villager;

import vectorwing.farmersdelight.registry.FDItems;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.events.TradingRegisterEvent;
import moddedmite.rustedironcore.api.event.handler.TradingHandler;
import net.minecraft.Item;

public final class FDVillagerTrades {

    public static void init() {
        Handlers.Trading.register(event -> {
            registerFarmerPurchase(event, "onion", 26, 0.45F);
            registerFarmerPurchase(event, "tomato", 26, 0.45F);
            registerFarmerPurchase(event, "cabbage", 16, 0.35F);
            registerFarmerPurchase(event, "rice", 20, 0.35F);

            // MITE has no wandering trader, so its seed offers are carried by farmers.
            registerFarmerSale(event, "cabbage_seeds", 0.25F);
            registerFarmerSale(event, "tomato_seeds", 0.25F);
            registerFarmerSale(event, "rice", 0.20F);
            registerFarmerSale(event, "onion", 0.20F);
        });
    }

    private static void registerFarmerPurchase(TradingRegisterEvent event, String itemName, int count, float probability) {
        Item item = FDItems.get(itemName);
        if (item == null) return;
        event.registerVillagerStock(item, count, count);
        TradingHandler.Farmer.buyEntry(item.itemID, probability);
    }

    private static void registerFarmerSale(TradingRegisterEvent event, String itemName, float probability) {
        Item item = FDItems.get(itemName);
        if (item == null) return;
        event.registerBlackSmithSelling(item, 1, 1);
        TradingHandler.Farmer.sellEntry(item.itemID, probability);
    }
}
