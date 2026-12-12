package vectorwing.farmersdelight.entity;

import vectorwing.farmersdelight.advancement.FDAdvancements;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Damage;
import net.minecraft.DamageSource;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityThrowable;
import net.minecraft.EntityWitch;
import net.minecraft.EnumParticle;
import net.minecraft.Item;
import net.minecraft.RaycastCollision;
import net.minecraft.World;

public final class EntityRottenTomato extends EntityThrowable {

    public EntityRottenTomato(World world) {
        super(world);
    }

    public EntityRottenTomato(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    public EntityRottenTomato(World world, double x, double y, double z) {
        super(world, x, y, z);
    }

    @Override
    protected void onImpact(RaycastCollision collision) {
        if (!worldObj.isRemote && collision.isEntity()) {
            Entity hit = collision.getEntityHit();
            hit.attackEntityFrom(new Damage(DamageSource.causeThrownDamage(this, getThrower()), 0.0F));
            if (hit instanceof EntityWitch && getThrower() instanceof EntityPlayer player) {
                FDAdvancements.trigger(FDAdvancements.HIT_RAIDER_WITH_ROTTEN_TOMATO, player);
            }
        }

        Item model = getModelItem();
        for (int i = 0; i < 12; i++) {
            worldObj.spawnParticleEx(EnumParticle.iconcrack, model.itemID, 0,
                    posX, posY, posZ,
                    (rand.nextDouble() * 2.0D - 1.0D) * 0.1D,
                    (rand.nextDouble() * 2.0D - 1.0D) * 0.1D + 0.1D,
                    (rand.nextDouble() * 2.0D - 1.0D) * 0.1D);
        }
        if (!worldObj.isRemote) {
            worldObj.playSoundAtEntity(this, FDSounds.ROTTEN_TOMATO_HIT.toString(), 1.0F,
                    (rand.nextFloat() - rand.nextFloat()) * 0.2F + 1.0F);
            setDead();
        }
    }

    @Override
    public Item getModelItem() {
        return FDItems.get("rotten_tomato");
    }
}
