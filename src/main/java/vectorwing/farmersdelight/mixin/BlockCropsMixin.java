package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.item.FDKnifeItem;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockCrops;
import net.minecraft.BlockGrowingPlant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockCrops.class)
public abstract class BlockCropsMixin extends BlockGrowingPlant {

    protected BlockCropsMixin(int blockId) {
        super(blockId);
    }

    @Inject(method = "dropBlockAsEntityItem", at = @At("RETURN"), cancellable = true)
    private void farmersdelight$dropStrawFromWheat(BlockBreakInfo info, CallbackInfoReturnable<Integer> cir) {
        if (this != Block.crops || (info.getMetadata() & 7) != 7
                || !(info.getHarvesterItem() instanceof FDKnifeItem)) {
            return;
        }
        int extra = dropBlockAsEntityItem(info, FDItems.get("straw").itemID, 0, 1, 1.0F);
        cir.setReturnValue(cir.getReturnValue() + extra);
    }
}
