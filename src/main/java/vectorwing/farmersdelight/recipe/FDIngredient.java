package vectorwing.farmersdelight.recipe;

import net.minecraft.ItemStack;

import java.util.List;

public record FDIngredient(List<ItemStack> candidates) {

    public FDIngredient {
        candidates = List.copyOf(candidates);
    }

    public boolean matches(ItemStack actual) {
        if (actual == null) return false;
        for (ItemStack candidate : candidates) {
            if (candidate.itemID == actual.itemID
                    && (candidate.getItemSubtype() == 32767
                    || candidate.getItemSubtype() == actual.getItemSubtype())) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmpty() {
        return candidates.isEmpty();
    }
}
