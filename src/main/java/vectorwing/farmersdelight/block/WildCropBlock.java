package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.recipe.FDItemResolver;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockPlant;
import net.minecraft.EnumBlockFX;
import net.minecraft.EnumFace;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.World;

public final class WildCropBlock extends BlockPlant {

    private static final float CROP_DROP_CHANCE = 0.2F;
    private static final int WILD_CROP_LIMIT = 10;

    private final String crop;
    private final String seeds;

    public WildCropBlock(int id, String crop) {
        this(id, crop, null);
    }

    public WildCropBlock(int id, String crop, String seeds) {
        super(id);
        this.crop = crop;
        this.seeds = seeds;
        setHardness(0.0F);
        setStepSound(Block.soundGrassFootstep);
        setBlockBoundsForAllThreads(0.125D, 0.0D, 0.125D, 0.875D, 0.8125D, 0.875D);
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below == Block.grass || below == Block.dirt || below == Block.sand
                || below == Block.tilledField;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItemStack();
        if (held == null || held.getItem() != Item.manure) return false;
        if (!world.isRemote) {
            if (world.rand.nextFloat() < 0.8F) spread(world, x, y, z);
            world.blockFX(EnumBlockFX.manure, x, y, z);
            if (!player.inCreativeMode()) player.convertOneOfHeldItem(null);
        }
        return true;
    }

    private void spread(World world, int x, int y, int z) {
        int remaining = WILD_CROP_LIMIT;
        for (int nearbyX = x - 4; nearbyX <= x + 4; nearbyX++) {
            for (int nearbyY = y - 1; nearbyY <= y + 1; nearbyY++) {
                for (int nearbyZ = z - 4; nearbyZ <= z + 4; nearbyZ++) {
                    if (world.getBlock(nearbyX, nearbyY, nearbyZ) == this && --remaining <= 0) {
                        return;
                    }
                }
            }
        }

        int originX = x;
        int originY = y;
        int originZ = z;
        for (int attempt = 0; attempt < 4; attempt++) {
            int targetX = originX + world.rand.nextInt(3) - 1;
            int targetY = originY + world.rand.nextInt(2) - world.rand.nextInt(2);
            int targetZ = originZ + world.rand.nextInt(3) - 1;
            if (world.isAirBlock(targetX, targetY, targetZ)
                    && canBePlacedAt(world, targetX, targetY, targetZ, 0)) {
                originX = targetX;
                originY = targetY;
                originZ = targetZ;
            }
        }

        int targetX = originX + world.rand.nextInt(3) - 1;
        int targetY = originY + world.rand.nextInt(2) - world.rand.nextInt(2);
        int targetZ = originZ + world.rand.nextInt(3) - 1;
        if (world.isAirBlock(targetX, targetY, targetZ)
                && canBePlacedAt(world, targetX, targetY, targetZ, 0)) {
            world.setBlock(targetX, targetY, targetZ, blockID, 0, 2);
        }
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        if (info.getHarvesterItem() == Item.shears) {
            return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
        }

        int fortune = Math.max(0, info.getHarvesterFortune());
        if (seeds == null) {
            return dropResolved(info, crop, 1 + info.world.rand.nextInt(fortune * 2 + 1), 1.0F);
        }

        int dropped = dropResolved(info, crop, 1, CROP_DROP_CHANCE);
        int seedQuantity = 1 + info.world.rand.nextInt(fortune * 2 + 1);
        return dropped + dropResolved(info, seeds, seedQuantity, 1.0F);
    }

    private int dropResolved(BlockBreakInfo info, String name, int quantity, float chance) {
        ItemStack stack = FDItemResolver.resolve(name);
        return stack == null ? 0 : dropBlockAsEntityItem(info, stack.itemID,
                stack.getItemSubtype(), stack.stackSize * quantity, chance);
    }
}
