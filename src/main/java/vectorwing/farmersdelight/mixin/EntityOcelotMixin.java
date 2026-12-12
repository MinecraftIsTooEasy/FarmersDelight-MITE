package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.compat.OcelotSliceTemptAccess;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.EntityAITempt;
import net.minecraft.EntityTameable;
import net.minecraft.EntityOcelot;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityOcelot.class)
public abstract class EntityOcelotMixin extends EntityTameable implements OcelotSliceTemptAccess {

    @Unique private EntityAITempt farmersdelight$codSliceTempt;

    @Unique private EntityAITempt farmersdelight$salmonSliceTempt;

    protected EntityOcelotMixin(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void farmersdelight$addFishSliceTemptGoals(World world, CallbackInfo ci) {
        farmersdelight$codSliceTempt = addTemptGoal("cod_slice");
        farmersdelight$salmonSliceTempt = addTemptGoal("salmon_slice");
    }

    @Inject(method = "isFoodItem", at = @At("HEAD"), cancellable = true)
    private void farmersdelight$acceptFishSlices(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (is(stack, "cod_slice") || is(stack, "salmon_slice")) cir.setReturnValue(true);
    }

    @Override
    public boolean farmersdelight$isFishSliceTemptRunning() {
        return farmersdelight$codSliceTempt != null && farmersdelight$codSliceTempt.isRunning()
                || farmersdelight$salmonSliceTempt != null && farmersdelight$salmonSliceTempt.isRunning();
    }

    @Unique
    private EntityAITempt addTemptGoal(String name) {
        Item item = FDItems.get(name);
        if (item == null) return null;
        EntityAITempt goal = new EntityAITempt(this, 0.6D, item.itemID, true);
        tasks.addTask(3, goal);
        return goal;
    }

    @Unique
    private static boolean is(ItemStack stack, String name) {
        return stack != null && stack.getItem() == FDItems.get(name);
    }
}
