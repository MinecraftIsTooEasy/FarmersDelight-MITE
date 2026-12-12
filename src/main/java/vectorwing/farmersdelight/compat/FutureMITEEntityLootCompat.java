package vectorwing.farmersdelight.compat;

import com.github.fly6ird.futuremite.entities.EntityShulker;
import com.github.fly6ird.futuremite.entities.EntityRabbit;
import com.github.fly6ird.futuremite.entities.EntityHoglin;
import com.github.fly6ird.futuremite.entities.EntityLlama;
import com.github.fly6ird.futuremite.items.Items;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Item;
import net.minecraft.EntityLivingBase;

/** Loaded only when Future-MITE is present; the caller already verifies the knife condition. */
public final class FutureMITEEntityLootCompat {

    public static void dropScavengedShell(EntityLivingBase entity) {
        if (entity instanceof EntityShulker) {
            // Original scavenging_shulker_shell loot modifier: one shell, with no random chance.
            entity.dropItem(Items.shulkerShell, 1);
        }
    }

    public static void dropScavengedRabbitHide(EntityLivingBase entity) {
        if (entity instanceof EntityRabbit) {
            // Original scavenging_rabbit_hide loot modifier adds one hide to the rabbit's normal drops.
            entity.dropItem(Items.rabbitHide, 1);
        }
    }

    public static void dropScavengedHoglinHam(EntityLivingBase entity) {
        if (entity instanceof EntityHoglin hoglin && !hoglin.isZoglin()) {
            entity.dropItem(FDItems.get(entity.isBurning() ? "smoked_ham" : "ham"), 1);
        }
    }

    public static boolean isLlama(EntityLivingBase entity) {
        return entity instanceof EntityLlama;
    }

    public static void dropScavengedLlamaLeather(EntityLivingBase entity) {
        if (isLlama(entity)) {
            entity.dropItem(Item.leather, 1);
        }
    }
}
