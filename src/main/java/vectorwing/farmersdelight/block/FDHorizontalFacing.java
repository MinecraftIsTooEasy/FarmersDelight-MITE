package vectorwing.farmersdelight.block;

import net.minecraft.Entity;
import net.minecraft.EnumDirection;

final class FDHorizontalFacing {

    static EnumDirection fromMetadata(int metadata) {
        return switch (metadata & 3) {
            case 1 -> EnumDirection.EAST;
            case 2 -> EnumDirection.SOUTH;
            case 3 -> EnumDirection.WEST;
            default -> EnumDirection.NORTH;
        };
    }

    static int toMetadata(EnumDirection direction) {
        if (direction == EnumDirection.EAST) return 1;
        if (direction == EnumDirection.SOUTH) return 2;
        if (direction == EnumDirection.WEST) return 3;
        return 0;
    }

    static int placement(Entity placer, boolean opposite) {
        EnumDirection direction = placer.getDirectionFromYaw();
        if (opposite) {
            direction = direction == EnumDirection.NORTH ? EnumDirection.SOUTH
                    : direction == EnumDirection.SOUTH ? EnumDirection.NORTH
                    : direction == EnumDirection.EAST ? EnumDirection.WEST : EnumDirection.EAST;
        }
        return toMetadata(direction);
    }
}
