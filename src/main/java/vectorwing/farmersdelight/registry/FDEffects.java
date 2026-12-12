package vectorwing.farmersdelight.registry;

import vectorwing.farmersdelight.effect.ComfortPotion;
import vectorwing.farmersdelight.effect.NourishmentPotion;
import net.minecraft.Potion;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class FDEffects {

    public static Potion NOURISHMENT;
    public static Potion COMFORT;

    public static void init() {
        NOURISHMENT = new NourishmentPotion(IdUtil.getNextPotionId());
        COMFORT = new ComfortPotion(IdUtil.getNextPotionId());
    }
}
