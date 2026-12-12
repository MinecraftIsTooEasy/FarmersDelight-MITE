package vectorwing.farmersdelight.item;

import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.Material;

import java.util.Map;

public class FDSimpleItem extends Item {

    private static final Map<String, Integer> BURN_TIMES = Map.of(
            "straw", 100,
            "canvas", 400,
            "tree_bark", 200);
    private final String contentName;

    public FDSimpleItem(int id, String texture) {
        super(id, Material.clay, texture);
        this.contentName = texture;
        setCraftingDifficultyAsComponent(25.0F);
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return BURN_TIMES.getOrDefault(contentName, 0);
    }

    @Override
    public int getHeatLevel(ItemStack stack) {
        return getBurnTime(stack) > 0 ? 1 : 0;
    }
}
