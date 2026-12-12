package vectorwing.farmersdelight.entity;

import moddedmite.rustedironcore.api.event.Handlers;

public final class FDEntities {

    public static void init() {
        Handlers.EntityTracker.register(event -> {
            event.registerEntityTracker(entity -> entity instanceof EntityRottenTomato, 64, 10, true);
            event.registerEntityPacket(entity -> entity instanceof EntityRottenTomato,
                    (world, x, y, z, packet) -> new EntityRottenTomato(world, x, y, z));
        });
    }
}
