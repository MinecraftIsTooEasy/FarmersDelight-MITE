package vectorwing.farmersdelight.block;

import net.minecraft.EnumParticle;
import net.minecraft.World;

import java.util.Random;

public final class GleamingSaladBlock extends FeastBlock {

    public GleamingSaladBlock(int id) {
        super(id, "gleaming_salad", 4, true);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int servings = servingsLeft(world.getBlockMetadata(x, y, z));
        if (servings > 0 && random.nextFloat() < 0.05F * servings) {
            world.spawnParticle(EnumParticle.fireworkSpark,
                    x + 0.5D + random.nextDouble() * 0.5D - 0.25D, y + 0.5D,
                    z + 0.5D + random.nextDouble() * 0.5D - 0.25D, 0.0D, 0.0D, 0.0D);
        }
    }
}
