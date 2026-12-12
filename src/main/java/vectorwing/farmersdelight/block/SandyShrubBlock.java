package vectorwing.farmersdelight.block;

import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockPlant;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumBlockFX;
import net.minecraft.EnumFace;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;
import vectorwing.farmersdelight.item.FDKnifeItem;
import vectorwing.farmersdelight.recipe.FDItemResolver;
import vectorwing.farmersdelight.registry.FDItems;

public final class SandyShrubBlock extends BlockPlant {

    public SandyShrubBlock(int id) {
        super(id);
        setHardness(0.0F);
        setStepSound(Block.soundGrassFootstep);
        setBlockBoundsForAllThreads(0.125D, 0.0D, 0.125D, 0.875D, 0.8125D, 0.875D);
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below == Block.sand;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != Item.manure) return false;
        if (!world.isRemote) {
            spread(world, x, y, z);
            world.blockFX(EnumBlockFX.manure, x, y, z);
            if (!player.inCreativeMode()) player.convertOneOfHeldItem(null);
        }
        return true;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        Item tool = info.getHarvesterItem();
        if (tool == Item.shears) {
            return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
        }

        int dropped = 0;
        ItemStack seeds = FDItemResolver.resolve("minecraft:beetroot_seeds");
        if (seeds != null && info.world.rand.nextFloat() < 0.125F) {
            int fortune = Math.max(0, info.getHarvesterFortune());
            int quantity = seeds.stackSize + info.world.rand.nextInt(fortune * 2 + 1);
            dropped += dropBlockAsEntityItem(info, seeds.itemID, seeds.getItemSubtype(), quantity, 1.0F);
        }

        if (tool instanceof FDKnifeItem) {
            dropped += dropBlockAsEntityItem(info, FDItems.STRAW.itemID, 0, 1, 0.3F);
        }
        return dropped;
    }

    private void spread(World world, int x, int y, int z) {
        for (int attempt = 0; attempt < 32; attempt++) {
            int targetX = x + world.rand.nextInt(3) - world.rand.nextInt(3);
            int targetY = y + 1 + world.rand.nextInt(4) - world.rand.nextInt(4);
            int targetZ = z + world.rand.nextInt(3) - world.rand.nextInt(3);
            if (world.isAirBlock(targetX, targetY, targetZ)
                    && canBePlacedAt(world, targetX, targetY, targetZ, 0)) {
                world.setBlock(targetX, targetY, targetZ, blockID, 0, 2);
            }
        }
    }
}
