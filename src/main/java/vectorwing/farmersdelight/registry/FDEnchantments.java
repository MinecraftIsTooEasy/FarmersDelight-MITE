package vectorwing.farmersdelight.registry;

import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.enchantment.BackstabbingEnchantment;
import moddedmite.rustedironcore.api.event.Handlers;
import moddedmite.rustedironcore.api.event.listener.ICombatListener;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.Vec3;
import net.xiaoyu233.fml.reload.event.EnchantmentRegistryEvent;
import net.xiaoyu233.fml.reload.utils.IdUtil;

public final class FDEnchantments {

    public static Enchantment BACKSTABBING;

    public static void init() {
        Handlers.Combat.register(new ICombatListener() {
            @Override
            public float onPlayerRawMeleeDamageModify(EntityPlayer player, Entity target, boolean critical,
                                                       boolean suspendedInLiquid, float damage) {
                ItemStack weapon = player.getHeldItemStack();
                if (BACKSTABBING == null || weapon == null || !(target instanceof EntityLivingBase living)) {
                    return damage;
                }
                int level = EnchantmentHelper.getEnchantmentLevel(BACKSTABBING, weapon);
                if (level <= 0 || !isBehind(living, player)) return damage;
                player.worldObj.playSoundAtEntity(player, FDSounds.PLAYER_ATTACK_CRIT.toString(),
                        0.7F, 1.0F);
                return damage * (1.2F + level * 0.2F);
            }
        });
    }

    public static void register(EnchantmentRegistryEvent event) {
        if (BACKSTABBING != null) return;
        BACKSTABBING = new BackstabbingEnchantment(IdUtil.getNextEnchantmentID());
        event.registerEnchantment(BACKSTABBING);
    }

    private static boolean isBehind(EntityLivingBase target, EntityPlayer attacker) {
        double dx = attacker.posX - target.posX;
        double dz = attacker.posZ - target.posZ;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 1.0E-4D) return false;
        Vec3 look = target.getLookVec();
        return dx / length * look.xCoord + dz / length * look.zCoord < -0.5D;
    }

}
