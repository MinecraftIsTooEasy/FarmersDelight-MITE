package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.BlockCake;
import net.minecraft.DamageSource;
import net.minecraft.EntityItem;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.ItemKnife;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockCake.class)
public abstract class BlockCakeMixin {

    @Inject(method = "onBlockActivated", at = @At("HEAD"), cancellable = true)
    private void farmersdelight$cutCakeSlice(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        ItemStack knife = player.getHeldItemStack();
        if (knife == null || !(knife.getItem() instanceof ItemKnife) || FDItems.get("cake_slice") == null) {
            return;
        }

        if (!world.isRemote) {
            ItemStack slice = new ItemStack(FDItems.get("cake_slice"));
            if (!player.inventory.addItemStackToInventory(slice)) {
                world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.3D, z + 0.5D, slice));
            }
            knife.tryDamageItem(DamageSource.generic, 1, player);
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    FDSounds.FOOD_SLICE.toString(), 0.8F, 0.8F);

            int slicesConsumed = world.getBlockMetadata(x, y, z) + 1;
            if (slicesConsumed >= BlockCake.getMaxSlices()) {
                world.setBlockToAir(x, y, z);
            } else {
                world.setBlockMetadataWithNotify(x, y, z, slicesConsumed, 2);
            }
        }
        cir.setReturnValue(true);
    }
}
