package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.ComponentVillageField;
import net.minecraft.ComponentVillageStartPiece;
import net.minecraft.StructureBoundingBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(ComponentVillageField.class)
public abstract class ComponentVillageFieldMixin {

    @Shadow private int cropTypeA;
    @Shadow private int cropTypeB;
    @Shadow private int cropTypeC;
    @Shadow private int cropTypeD;

    @Inject(method = "<init>(Lnet/minecraft/ComponentVillageStartPiece;ILjava/util/Random;Lnet/minecraft/StructureBoundingBox;I)V", at = @At("RETURN"))
    private void farmersdelight$addCrops(ComponentVillageStartPiece start, int type, Random random, StructureBoundingBox box, int direction, CallbackInfo ci) {
        cropTypeA = replacement(cropTypeA, start.inDesert, random);
        cropTypeB = replacement(cropTypeB, start.inDesert, random);
        cropTypeC = replacement(cropTypeC, start.inDesert, random);
        cropTypeD = replacement(cropTypeD, start.inDesert, random);
    }

    @Unique
    private static int replacement(int original, boolean arid, Random random) {
        if (random.nextFloat() >= 0.3F) return original;
        String[] crops = arid ? new String[]{"cabbages", "budding_tomatoes"}
                : new String[]{"cabbages", "budding_tomatoes", "onions"};
        Block crop = FDBlocks.get(crops[random.nextInt(crops.length)]);
        return crop == null ? original : crop.blockID;
    }
}
