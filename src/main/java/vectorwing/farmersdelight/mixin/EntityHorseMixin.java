package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.EntityAITempt;
import net.minecraft.EntityAnimal;
import net.minecraft.EntityHorse;
import net.minecraft.Item;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHorse.class)
public abstract class EntityHorseMixin extends EntityAnimal {

    protected EntityHorseMixin(World world) {
        super(world);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void farmersdelight$addHorseFeedTemptGoal(World world, CallbackInfo ci) {
        Item horseFeed = FDItems.get("horse_feed");
        if (horseFeed != null) tasks.addTask(3, new EntityAITempt(this, 1.25D, horseFeed.itemID, false));
    }
}
