package vectorwing.farmersdelight;

import com.google.common.eventbus.Subscribe;
import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.registry.FDBlocks;
import net.xiaoyu233.fml.reload.event.BlockRegistryEvent;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.EnchantmentRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;
import vectorwing.farmersdelight.recipe.FDJsonRecipeLoader;
import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import vectorwing.farmersdelight.registry.FDEnchantments;
import vectorwing.farmersdelight.client.FDSounds;
import net.xiaoyu233.fml.reload.event.SoundsRegisterEvent;

public final class FarmersDelightEvents {

    @Subscribe
    public void onBlockRegister(BlockRegistryEvent event) {
        FDBlocks.register(event);
    }

    @Subscribe
    public void onItemRegister(ItemRegistryEvent event) {
        FDBlocks.registerItems(event);
        FDItems.register(event);
    }

    @Subscribe
    public void onRecipeRegister(RecipeRegistryEvent event) {
        FDJsonRecipeLoader.register(event);
        FDSpecialRecipeManager.load();
    }

    @Subscribe
    public void onEnchantmentRegister(EnchantmentRegistryEvent event) {
        FDEnchantments.register(event);
    }

    @Subscribe
    public void onSoundRegister(SoundsRegisterEvent event) {
        FDSounds.register(event);
    }
}
