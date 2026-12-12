package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.block.entity.CuttingBoardDispenseBehavior;
import net.minecraft.IBehaviorDispenseItem;
import net.minecraft.ItemKnife;
import net.minecraft.Material;

public final class FDKnifeItem extends ItemKnife {

    public FDKnifeItem(int id, Material material) {
        super(id, material);
    }

    @Override
    public IBehaviorDispenseItem getDispenserBehavior() {
        return CuttingBoardDispenseBehavior.INSTANCE;
    }
}
