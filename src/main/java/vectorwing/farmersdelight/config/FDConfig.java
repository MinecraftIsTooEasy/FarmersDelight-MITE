package vectorwing.farmersdelight.config;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.SimpleConfigs;
import fi.dy.masa.malilib.config.options.ConfigDouble;

import java.util.List;

public final class FDConfig extends SimpleConfigs {

    public static final ConfigDouble RICH_SOIL_BOOST_CHANCE = new ConfigDouble(
            "farmersdelight.richSoilBoostChance",
            0.2D, 0.0D, 1.0D,
            "config.comment.farmersdelight.richSoilBoostChance");
    public static final FDConfig INSTANCE = new FDConfig();

    public FDConfig() {
        super("FarmersDelight", null, List.of(RICH_SOIL_BOOST_CHANCE));
    }

    public static void initialize() {
        INSTANCE.load();
        ConfigManager.getInstance().registerConfig(INSTANCE);
    }
}
