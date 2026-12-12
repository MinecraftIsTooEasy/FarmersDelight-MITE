package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.registry.FDEffects;
import vectorwing.farmersdelight.registry.FDFoodEffects;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemBowl;
import net.minecraft.ItemStack;
import net.minecraft.ItemVessel;
import net.minecraft.Material;
import net.minecraft.PotionEffect;
import net.minecraft.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemBowl.class)
public abstract class ItemBowlMixin extends ItemVessel {

    protected ItemBowlMixin(int id, Material vesselMaterial, Material contentsMaterial, int standardVolume, int maxEmptyStackSize, int maxFullStackSize, String texture) {
        super(id, vesselMaterial, contentsMaterial, standardVolume, maxEmptyStackSize, maxFullStackSize, texture);
    }

    @Inject(method = "onItemUseFinish", at = @At("RETURN"))
    private void farmersdelight$applyVanillaSoupEffect(ItemStack stack, World world, EntityPlayer player, CallbackInfo ci) {
        if (player.onServer() && contains(Material.mushroom_stew)) {
            player.addPotionEffect(new PotionEffect(FDEffects.NOURISHMENT.id, FDFoodEffects.MEDIUM));
        }
    }
}
