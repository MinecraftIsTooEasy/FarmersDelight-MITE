package vectorwing.farmersdelight.world;

import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.events.BiomeDecorationRegisterEvent;
import moddedmite.rustedironcore.api.event.handler.BiomeDecorationHandler;
import moddedmite.rustedironcore.api.world.Dimension;
import net.minecraft.Block;

public final class FDWorldGeneration {

    public static void init() {
        Handlers.BiomeDecoration.register(FDWorldGeneration::registerMushroomColonies);
    }

    private static void registerMushroomColonies(BiomeDecorationRegisterEvent event) {
        registerColonies(event, Dimension.OVERWORLD, BiomeDecorationHandler.HeightSupplier.SURFACE);
        registerColonies(event, Dimension.UNDERWORLD,
                (context, randomX, randomZ) -> context.world().underworld_y_offset + context.rand().nextInt(128));
    }

    private static void registerColonies(BiomeDecorationRegisterEvent event, Dimension dimension,
                                         BiomeDecorationHandler.HeightSupplier heightSupplier) {
        event.register(dimension, new WorldGenMushroomColony("brown_mushroom_colony", Block.mushroomBrown))
                .setChance(15)
                .setHeightSupplier(heightSupplier);
        event.register(dimension, new WorldGenMushroomColony("red_mushroom_colony", Block.mushroomRed))
                .setChance(15)
                .setHeightSupplier(heightSupplier);
    }
}
