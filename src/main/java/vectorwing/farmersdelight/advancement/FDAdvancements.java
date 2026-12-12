package vectorwing.farmersdelight.advancement;

import com.google.gson.JsonObject;
import moddedmite.rustedironcore.api.advancement.Advancements;
import moddedmite.rustedironcore.api.advancement.CriterionCodec;
import moddedmite.rustedironcore.api.advancement.SimpleCriterionTrigger;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;
import net.xiaoyu233.fml.FishModLoader;
import vectorwing.farmersdelight.FarmersDelightMod;
import vectorwing.farmersdelight.compat.FutureMITEAdvancementCompat;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDEffects;
import vectorwing.farmersdelight.registry.FDItems;

public class FDAdvancements {

    public static final SimpleCriterionTrigger<JsonObject> USE_CUTTING_BOARD = register("use_cutting_board");
    public static final SimpleCriterionTrigger<JsonObject> HARVEST_ROPELOGGED_TOMATO = register("harvest_ropelogged_tomato");
    public static final SimpleCriterionTrigger<JsonObject> HIT_RAIDER_WITH_ROTTEN_TOMATO = register("hit_raider_with_rotten_tomato");

    public static void init() {
        Advancements.registerItemResolver(FarmersDelightMod.MOD_ID, id -> {
            String name = new ResourceLocation(id).getResourcePath();
            Item item = FDItems.get(name);
            if (item != null) return new ItemStack(item);
            Block block = FDBlocks.get(name);
            return block == null ? null : new ItemStack(block);
        });
        Advancements.registerEffect(new ResourceLocation(FarmersDelightMod.MOD_ID, "nourishment"), FDEffects.NOURISHMENT);
        Advancements.registerEffect(new ResourceLocation(FarmersDelightMod.MOD_ID, "comfort"), FDEffects.COMFORT);
        if (FishModLoader.hasMod("futuremite")) FutureMITEAdvancementCompat.init();
    }

    private static SimpleCriterionTrigger<JsonObject> register(String name) {
        return Advancements.registerTrigger(new ResourceLocation(FarmersDelightMod.MOD_ID, name),
                new SimpleCriterionTrigger<>(new CriterionCodec<>(json -> {
                    for (var entry : json.entrySet()) {
                        if (!entry.getKey().equals("player")) throw new IllegalArgumentException("Unsupported Farmer's Delight criterion condition: " + entry.getKey());
                    }
                    return json;
                }, json -> json)));
    }

    public static void trigger(SimpleCriterionTrigger<JsonObject> trigger, EntityPlayer player) {
        trigger.trigger(player, conditions -> true);
    }
}
