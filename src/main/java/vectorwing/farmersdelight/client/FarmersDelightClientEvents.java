package vectorwing.farmersdelight.client;

import com.google.common.eventbus.Subscribe;
import vectorwing.farmersdelight.block.entity.TileEntityCuttingBoard;
import vectorwing.farmersdelight.block.entity.TileEntitySkillet;
import vectorwing.farmersdelight.block.entity.TileEntityStove;
import vectorwing.farmersdelight.entity.EntityRottenTomato;
import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.client.renderer.StoredItemRenderer;
import vectorwing.farmersdelight.block.entity.TileEntityCanvasSign;
import vectorwing.farmersdelight.client.renderer.CanvasSignTextRenderer;
import net.minecraft.RenderSnowball;
import net.xiaoyu233.fml.reload.event.EntityRendererRegistryEvent;
import net.xiaoyu233.fml.reload.event.TileEntityRendererRegisterEvent;

public final class FarmersDelightClientEvents {

    @Subscribe
    public void onEntityRendererRegister(EntityRendererRegistryEvent event) {
        event.register(EntityRottenTomato.class, new RenderSnowball(FDItems.get("rotten_tomato")));
    }

    @Subscribe
    public void onTileEntityRendererRegister(TileEntityRendererRegisterEvent event) {
        event.register(TileEntityCuttingBoard.class, new StoredItemRenderer());
        event.register(TileEntitySkillet.class, new StoredItemRenderer());
        event.register(TileEntityStove.class, new StoredItemRenderer());
        event.register(TileEntityCanvasSign.class, new CanvasSignTextRenderer());
    }
}
