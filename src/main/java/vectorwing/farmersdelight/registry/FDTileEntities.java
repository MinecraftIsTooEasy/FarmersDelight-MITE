package vectorwing.farmersdelight.registry;

import vectorwing.farmersdelight.block.entity.TileEntityCuttingBoard;
import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import vectorwing.farmersdelight.block.entity.TileEntityCabinet;
import vectorwing.farmersdelight.block.entity.TileEntityBasket;
import vectorwing.farmersdelight.block.entity.TileEntitySkillet;
import vectorwing.farmersdelight.block.entity.TileEntityCanvasSign;
import vectorwing.farmersdelight.block.entity.TileEntityStove;
import moddedmite.rustedironcore.api.event.Handlers;
import net.minecraft.TileEntity;

public final class FDTileEntities {

    public static int CUTTING_BOARD_DATA_TYPE = -1;
    public static int COOKING_POT_DATA_TYPE = -1;
    public static int SKILLET_DATA_TYPE = -1;
    public static int STOVE_DATA_TYPE = -1;

    public static void init() {
        TileEntity.addMapping(TileEntityCuttingBoard.class, "FarmersDelightCuttingBoard");
        TileEntity.addMapping(TileEntityCookingPot.class, "FarmersDelightCookingPot");
        TileEntity.addMapping(TileEntityCabinet.class, "FarmersDelightCabinet");
        TileEntity.addMapping(TileEntityBasket.class, "FarmersDelightBasket");
        TileEntity.addMapping(TileEntitySkillet.class, "FarmersDelightSkillet");
        TileEntity.addMapping(TileEntityCanvasSign.class, "FarmersDelightCanvasSign");
        TileEntity.addMapping(TileEntityStove.class, "FarmersDelightStove");
        Handlers.TileEntityData.register(event -> {
            CUTTING_BOARD_DATA_TYPE = event.register(TileEntityCuttingBoard.class);
            COOKING_POT_DATA_TYPE = event.register(TileEntityCookingPot.class);
            SKILLET_DATA_TYPE = event.register(TileEntitySkillet.class);
            STOVE_DATA_TYPE = event.register(TileEntityStove.class);
        });
    }

}
