package vectorwing.farmersdelight.effect;

import moddedmite.rustedironcore.api.util.PotionExtend;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.Potion;
import net.minecraft.ResourceLocation;

public final class ComfortPotion extends PotionExtend {

    public ComfortPotion(int id) {
        super(id, false, 0xA0E3E2,
                new ResourceLocation("farmersdelight", "textures/mob_effect/comfort.png"));
        setPotionName("effect.farmersdelight.comfort");
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (entity.isPotionActive(Potion.regeneration)) return;
        if (entity instanceof EntityPlayer player && player.getSatiation() > 0) return;
        if (!entity.hasFullHealth()) entity.heal(1.0F);
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return duration % 80 == 0;
    }
}
