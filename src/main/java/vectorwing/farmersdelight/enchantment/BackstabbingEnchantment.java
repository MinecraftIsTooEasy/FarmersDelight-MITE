package vectorwing.farmersdelight.enchantment;

import vectorwing.farmersdelight.item.FDKnifeItem;
import vectorwing.farmersdelight.creativetab.FDCreativeTabs;
import net.minecraft.CreativeTabs;
import net.minecraft.Enchantment;
import net.minecraft.EnumRarity;
import net.minecraft.Item;

public final class BackstabbingEnchantment extends Enchantment {

    public BackstabbingEnchantment(int id) {
        super(id, EnumRarity.uncommon, 15);
    }

    @Override
    public String getNameSuffix() {
        return "farmersdelight.backstabbing";
    }

    @Override
    public boolean canEnchantItem(Item item) {
        return item instanceof FDKnifeItem;
    }

    @Override
    public boolean isOnCreativeTab(CreativeTabs tab) {
        return tab == FDCreativeTabs.ITEMS;
    }

    @Override
    public int getNumLevels() {
        return 3;
    }
}
