package vectorwing.farmersdelight.effect;

import moddedmite.rustedironcore.api.util.PotionExtend;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;

public final class NourishmentPotion extends PotionExtend {

    public NourishmentPotion(int id) {
        super(id, false, 0xF3B300,
                new ResourceLocation("farmersdelight", "textures/mob_effect/nourishment.png"));
        setPotionName("effect.farmersdelight.nourishment");
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (!(entity instanceof EntityPlayer player) || player.worldObj.isRemote) return;
        boolean healingWithSatiation = player.shouldHeal() && player.getSatiation() > 0;
        if (!healingWithSatiation) {
            player.getFoodStats().setHungerServerSide(0.0F);
        }
    }

    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }
}
