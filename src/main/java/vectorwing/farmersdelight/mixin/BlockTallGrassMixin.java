package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.item.FDKnifeItem;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockTallGrass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockTallGrass.class)
public abstract class BlockTallGrassMixin {

    @Inject(method = "dropBlockAsEntityItem", at = @At("RETURN"), cancellable = true)
    private void farmersdelight$dropStrawFromGrass(BlockBreakInfo info, CallbackInfoReturnable<Integer> cir) {
        if (!info.wasHarvestedByPlayer() || !(info.getHarvesterItem() instanceof FDKnifeItem)) {
            return;
        }
        int extra = ((Block) (Object) this).dropBlockAsEntityItem(info, FDItems.get("straw").itemID, 0, 1, 0.2F);
        cir.setReturnValue(cir.getReturnValue() + extra);
    }
}
