package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.EntityAITempt;
import net.minecraft.EntityLivestock;
import net.minecraft.EntityPig;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPig.class)
public abstract class EntityPigMixin extends EntityLivestock {

    protected EntityPigMixin(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void farmersdelight$addTemptGoals(World world, CallbackInfo ci) {
        addTemptGoal("cabbage");
        addTemptGoal("tomato");
    }

    @Inject(method = "isFoodItem", at = @At("HEAD"), cancellable = true)
    private void farmersdelight$acceptVegetables(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (is(stack, "cabbage") || is(stack, "tomato")) cir.setReturnValue(true);
    }

    @Unique
    private void addTemptGoal(String name) {
        Item item = FDItems.get(name);
        if (item != null) tasks.addTask(4, new EntityAITempt(this, 1.2D, item.itemID, false));
    }

    @Unique
    private static boolean is(ItemStack stack, String name) {
        return stack != null && stack.getItem() == FDItems.get(name);
    }
}
