package vectorwing.farmersdelight.item;

import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityWolf;
import net.minecraft.EnumParticle;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Potion;
import net.minecraft.PotionEffect;

import vectorwing.farmersdelight.registry.FDNutrition;

public final class DogFoodItem extends FDItemFood {

    public DogFoodItem(int id, String texture, FDNutrition.Food food) {
        super(id, texture, food);
    }

    @Override
    public boolean tryEntityInteraction(Entity entity, EntityPlayer player, ItemStack stack) {
        if (!(entity instanceof EntityWolf wolf) || !wolf.isEntityAlive() || !wolf.isTamed()) {
            return false;
        }
        if (player.onClient()) {
            return true;
        }

        wolf.heal(wolf.getMaxHealth());
        wolf.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 6000, 0));
        wolf.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 6000, 0));
        wolf.addPotionEffect(new PotionEffect(Potion.resistance.id, 6000, 0));
        wolf.worldObj.playSoundAtEntity(wolf, "random.eat", 0.8F, 0.8F);
        for (int i = 0; i < 5; i++) {
            wolf.worldObj.spawnParticle(EnumParticle.happyVillager,
                    wolf.posX + (itemRand.nextDouble() - 0.5D) * wolf.width,
                    wolf.posY + itemRand.nextDouble() * wolf.height,
                    wolf.posZ + (itemRand.nextDouble() - 0.5D) * wolf.width,
                    itemRand.nextGaussian() * 0.02D,
                    itemRand.nextGaussian() * 0.02D,
                    itemRand.nextGaussian() * 0.02D);
        }
        if (!player.inCreativeMode()) {
            player.convertOneOfHeldItem(new ItemStack(Item.bowlEmpty));
        }
        return true;
    }
}
