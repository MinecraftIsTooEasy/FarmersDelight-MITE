package vectorwing.farmersdelight.loot;

import vectorwing.farmersdelight.registry.FDItems;
import vectorwing.farmersdelight.compat.FutureMITEEntityLootCompat;
import net.xiaoyu233.fml.FishModLoader;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.IEntityEventListener;
import net.minecraft.DamageSource;
import net.minecraft.EntityChicken;
import net.minecraft.EntityCaveSpider;
import net.minecraft.EntityCow;
import net.minecraft.EntityHorse;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPig;
import net.minecraft.EntityPlayer;
import net.minecraft.EntitySpider;
import net.minecraft.EntityZombie;
import net.minecraft.Item;
import net.minecraft.ItemKnife;
import net.minecraft.ItemStack;

public final class FDEntityDrops {

    public static void init() {
        Handlers.EntityEvent.register(new IEntityEventListener() {
            @Override
            public void onLoot(EntityLivingBase entity, DamageSource source) {
                if (!(source.getResponsibleEntity() instanceof EntityPlayer player)) {
                    return;
                }

                int looting = source.getLootingModifier();
                if (entity instanceof EntityZombie
                        && entity.worldObj.rand.nextFloat() < 0.02F + looting * 0.01F) {
                    entity.dropItem(FDItems.get("onion"), 1);
                }

                ItemStack held = player.getHeldItemStack();
                if (held == null || !(held.getItem() instanceof ItemKnife)) {
                    return;
                }
                boolean futureMiteLlama = false;
                if (FishModLoader.hasMod("futuremite")) {
                    FutureMITEEntityLootCompat.dropScavengedShell(entity);
                    FutureMITEEntityLootCompat.dropScavengedRabbitHide(entity);
                    FutureMITEEntityLootCompat.dropScavengedHoglinHam(entity);
                    futureMiteLlama = FutureMITEEntityLootCompat.isLlama(entity);
                    FutureMITEEntityLootCompat.dropScavengedLlamaLeather(entity);
                }
                if (entity instanceof EntityChicken) {
                    entity.dropItem(Item.feather, 1);
                } else if (entity instanceof EntityPig) {
                    if (entity.worldObj.rand.nextFloat() < 0.5F + looting * 0.01F) {
                        entity.dropItem(FDItems.get(entity.isBurning() ? "smoked_ham" : "ham"), 1);
                    }
                } else if (entity instanceof EntityCow
                        || entity instanceof EntityHorse horse
                        && (horse.isNormalHorse() || horse.isPackHorse()) && !futureMiteLlama) {
                    entity.dropItem(Item.leather, 1);
                } else if (entity instanceof EntitySpider || entity instanceof EntityCaveSpider) {
                    entity.dropItem(Item.silk, 1);
                }
            }
        });
    }

}
