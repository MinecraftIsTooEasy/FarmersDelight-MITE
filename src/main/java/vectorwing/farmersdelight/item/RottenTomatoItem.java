package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.entity.EntityRottenTomato;
import vectorwing.farmersdelight.client.FDSounds;
import net.minecraft.BehaviorProjectileDispense;
import net.minecraft.EntityPlayer;
import net.minecraft.IBehaviorDispenseItem;
import net.minecraft.IPosition;
import net.minecraft.IProjectile;
import net.minecraft.World;
import net.minecraft.WorldServer;

public final class RottenTomatoItem extends FDSimpleItem {

    private static final IBehaviorDispenseItem DISPENSER_BEHAVIOR = new BehaviorProjectileDispense() {
        @Override
        protected IProjectile getProjectileEntity(World world, IPosition position) {
            return new EntityRottenTomato(world, position.getX(), position.getY(), position.getZ());
        }
    };

    public RottenTomatoItem(int id, String texture) {
        super(id, texture);
        setMaxStackSize(16);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        if (player.onClient()) {
            player.bobItem();
            return true;
        }
        if (!player.inCreativeMode()) {
            player.convertOneOfHeldItem(null);
        }
        WorldServer world = player.getWorldServer();
        world.playSoundAtEntity(player, FDSounds.ROTTEN_TOMATO_THROW.toString(), 0.5F,
                0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        world.spawnEntityInWorld(new EntityRottenTomato(world, player));
        return true;
    }

    @Override
    public IBehaviorDispenseItem getDispenserBehavior() {
        return DISPENSER_BEHAVIOR;
    }
}
