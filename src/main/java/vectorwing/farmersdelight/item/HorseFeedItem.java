package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.client.FDSounds;
import net.minecraft.Entity;
import net.minecraft.EntityHorse;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumParticle;
import net.minecraft.ItemStack;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;

public final class HorseFeedItem extends FDSimpleItem {

    public HorseFeedItem(int id, String texture) {
        super(id, texture);
    }

    @Override
    public boolean tryEntityInteraction(Entity entity, EntityPlayer player, ItemStack stack) {
        if (!(entity instanceof EntityHorse horse) || !horse.isEntityAlive() || !horse.isTame()) {
            return false;
        }
        if (player.onClient()) {
            return true;
        }

        horse.heal(horse.getMaxHealth());
        horse.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 6000, 1));
        horse.addPotionEffect(new PotionEffect(Potion.jump.id, 6000, 0));
        horse.worldObj.playSoundAtEntity(horse, FDSounds.HORSE_EAT.toString(), 0.8F, 0.8F);
        for (int i = 0; i < 5; i++) {
            horse.worldObj.spawnParticle(EnumParticle.happyVillager,
                    horse.posX + (itemRand.nextDouble() - 0.5D) * horse.width,
                    horse.posY + itemRand.nextDouble() * horse.height,
                    horse.posZ + (itemRand.nextDouble() - 0.5D) * horse.width,
                    itemRand.nextGaussian() * 0.02D,
                    itemRand.nextGaussian() * 0.02D,
                    itemRand.nextGaussian() * 0.02D);
        }
        if (!player.inCreativeMode()) {
            player.convertOneOfHeldItem(null);
        }
        return true;
    }
}
