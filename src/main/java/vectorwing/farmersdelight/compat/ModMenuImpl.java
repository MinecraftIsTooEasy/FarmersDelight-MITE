package vectorwing.farmersdelight.compat;

import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import vectorwing.farmersdelight.config.FDConfig;

public final class ModMenuImpl implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> FDConfig.INSTANCE.getConfigScreen(parent);
    }
}
