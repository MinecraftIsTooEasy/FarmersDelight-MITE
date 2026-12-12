package vectorwing.farmersdelight.mixin;

import net.minecraft.ComponentVillageStartPiece;
import net.minecraft.MathHelper;
import net.minecraft.StructureComponent;
import net.minecraft.StructureVillagePieceWeight;
import net.minecraft.StructureVillagePieces;
import vectorwing.farmersdelight.world.structure.ComponentVillageCompostPile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Random;

@Mixin(StructureVillagePieces.class)
public abstract class StructureVillagePiecesMixin {

    @Inject(method = "getStructureVillageWeightedPieceList", at = @At("RETURN"))
    private static void farmersdelight$addCompostPileWeight(Random random, int size, CallbackInfoReturnable<List> cir) {
        cir.getReturnValue().add(new StructureVillagePieceWeight(ComponentVillageCompostPile.class, 4,
                MathHelper.getRandomIntegerInRange(random, 1, 2 + size)));
    }

    @Inject(method = "func_75083_a", at = @At("HEAD"), cancellable = true)
    private static void farmersdelight$createCompostPile(ComponentVillageStartPiece start, StructureVillagePieceWeight weight, List pieces, Random random, int x, int y, int z, int direction, int componentType, CallbackInfoReturnable<Object> cir) {
        if (weight.villagePieceClass == ComponentVillageCompostPile.class) {
            StructureComponent component = ComponentVillageCompostPile.create(start, pieces, random, x, y, z, direction, componentType);
            cir.setReturnValue(component);
        }
    }
}
