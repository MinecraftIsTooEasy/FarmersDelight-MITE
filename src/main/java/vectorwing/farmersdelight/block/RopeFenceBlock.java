package vectorwing.farmersdelight.block;

import net.minecraft.BlockFence;
import net.minecraft.Material;
import vectorwing.farmersdelight.sound.FDBlockSounds;

public final class RopeFenceBlock extends BlockFence {

    public RopeFenceBlock(int id) {
        super(id, "farmersdelight:rope_fence", Material.wood);
        setHardness(1.0F);
        setResistance(2.0F);
        setStepSound(FDBlockSounds.WOOD);
    }
}
