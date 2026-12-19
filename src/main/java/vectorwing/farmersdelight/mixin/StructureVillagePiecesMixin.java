package vectorwing.farmersdelight.mixin;

import net.minecraft.ComponentVillage;
import net.minecraft.ComponentVillageStartPiece;
import net.minecraft.MathHelper;
import net.minecraft.StructureComponent;
import net.minecraft.StructureVillagePieceWeight;
import net.minecraft.StructureVillagePieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.world.structure.ComponentVillageCompostPile;

import java.util.List;
import java.util.Random;

@Mixin(StructureVillagePieces.class)
public abstract class StructureVillagePiecesMixin {

    @Inject(method = "getStructureVillageWeightedPieceList", at = @At("RETURN"))
    private static void addCompostPileWeight(Random random, int size, CallbackInfoReturnable<List<StructureVillagePieceWeight>> cir) {
        cir.getReturnValue().add(new StructureVillagePieceWeight(ComponentVillageCompostPile.class, 4,
                MathHelper.getRandomIntegerInRange(random, 1, 2 + size)));
    }

    @Inject(method = "func_75083_a", at = @At("HEAD"), cancellable = true)
    private static void createCompostPile(ComponentVillageStartPiece start, StructureVillagePieceWeight weight,
                                          List<StructureComponent> pieces, Random random, int x, int y, int z,
                                          int direction, int componentType, CallbackInfoReturnable<ComponentVillage> cir) {
        if (weight.villagePieceClass == ComponentVillageCompostPile.class) {
            cir.setReturnValue(ComponentVillageCompostPile.create(start, pieces, x, y, z, direction, componentType));
        }
    }
}
