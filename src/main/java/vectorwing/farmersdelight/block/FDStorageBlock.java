package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockConstants;
import net.minecraft.Material;
import vectorwing.farmersdelight.sound.FDBlockSounds;

public final class FDStorageBlock extends Block {

    public FDStorageBlock(int id, Material material, float hardness, float resistance) {
        super(id, material, new BlockConstants());
        setHardness(hardness);
        setResistance(resistance);
        setStepSound(material == Material.cloth ? Block.soundClothFootstep : FDBlockSounds.WOOD);
        if (material == Material.cloth) setCushioning(0.8F);
    }
}
