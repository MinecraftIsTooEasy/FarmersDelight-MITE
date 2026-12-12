package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Material;
import vectorwing.farmersdelight.sound.FDBlockSounds;

public class FDBlock extends Block {

    public FDBlock(int id, Material material) {
        super(id, material, new BlockConstants());
        setHardness(material == Material.iron ? 3.0F : 1.0F);
        setResistance(3.0F);
        setStepSound(material == Material.iron ? soundMetalFootstep : FDBlockSounds.WOOD);
    }
}
