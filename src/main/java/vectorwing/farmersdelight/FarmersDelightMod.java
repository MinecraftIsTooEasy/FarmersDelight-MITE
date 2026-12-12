package vectorwing.farmersdelight;

import vectorwing.farmersdelight.config.FDConfig;
import vectorwing.farmersdelight.farming.FDPlanting;
import vectorwing.farmersdelight.recipe.FDJsonRecipeLoader;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import vectorwing.farmersdelight.registry.FDTileEntities;
import vectorwing.farmersdelight.registry.FDEffects;
import vectorwing.farmersdelight.world.FDWorldGeneration;
import vectorwing.farmersdelight.network.FDNetworking;
import vectorwing.farmersdelight.entity.FDEntities;
import vectorwing.farmersdelight.loot.FDEntityDrops;
import vectorwing.farmersdelight.loot.FDChestLoot;
import vectorwing.farmersdelight.advancement.FDAdvancements;
import vectorwing.farmersdelight.registry.FDEnchantments;
import vectorwing.farmersdelight.world.structure.ComponentVillageCompostPile;
import vectorwing.farmersdelight.villager.FDVillagerTrades;
import net.fabricmc.api.ModInitializer;
import moddedmite.rustedironcore.api.event.Handlers;
import net.xiaoyu233.fml.ModResourceManager;
import net.xiaoyu233.fml.reload.event.MITEEvents;

public final class FarmersDelightMod implements ModInitializer {

    public static final String MOD_ID = "farmersdelight";
    public static final String MOD_NAME = "Farmer's Delight";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        FDConfig.initialize();
        Handlers.PropertiesRegistry.register(FDPlanting::register);
        Handlers.StructureNBT.register(event -> event.registerStructureComponent(ComponentVillageCompostPile.class, "FDCompost"));
        FDEffects.init();
        FDEntities.init();
        FDEntityDrops.init();
        FDChestLoot.init();
        FDVillagerTrades.init();
        FDAdvancements.init();
        FDEnchantments.init();
        FDWorldGeneration.init();
        MITEEvents.MITE_EVENT_BUS.register(new FarmersDelightEvents());
        FDTileEntities.init();
        FDNetworking.init();
        FDJsonRecipeLoader.init();
        FDSpecialRecipeManager.init();
    }
}
