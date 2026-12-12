package vectorwing.farmersdelight.mixin.compat;

import vectorwing.farmersdelight.compat.OcelotSliceTemptAccess;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.EntityOcelot;
import net.minecraft.EntityPlayer;
import net.minecraft.EntityTameable;
import net.minecraft.EnumEntityState;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityOcelot.class)
public abstract class EntityOcelotBEXCompatMixin extends EntityTameable {

    protected EntityOcelotBEXCompatMixin(World world) {
        super(world);
    }

    @Shadow
    protected abstract int getTamingOutcome(EntityPlayer player);

    @Shadow
    public abstract void setTameSkin(int skin);

    @Inject(method = "onEntityRightClicked", at = @At("HEAD"), cancellable = true)
    private void farmersdelight$tameWithFishSlices(EntityPlayer player, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (isTamed() || !isFishSlice(stack)
                || !((OcelotSliceTemptAccess) this).farmersdelight$isFishSliceTemptRunning()
                || player.getDistanceSqToEntity(this) >= 9.0D) {
            return;
        }

        if (player.onServer() && taming_cooldown == 0) {
            if (getTamingOutcome(player) <= 0) {
                playTameEffect(false);
                worldObj.setEntityState(this, EnumEntityState.tame_failure);
                taming_cooldown = 400;
            } else {
                setTamed(true);
                setTameSkin(1 + rand.nextInt(3));
                setOwner(player.getCommandSenderName());
                playTameEffect(true);
                aiSit.setSitting(true);
                worldObj.setEntityState(this, EnumEntityState.tame_success);
            }
            if (!player.inCreativeMode()) {
                player.convertOneOfHeldItem(null);
            }
        }
        cir.setReturnValue(true);
    }

    @Unique
    private static boolean isFishSlice(ItemStack stack) {
        return stack != null && (stack.getItem() == FDItems.get("cod_slice")
                || stack.getItem() == FDItems.get("salmon_slice"));
    }
}
