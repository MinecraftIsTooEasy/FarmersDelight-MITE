package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockPlant;
import net.minecraft.DamageSource;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.EnumBlockFX;
import net.minecraft.IBlockAccess;
import net.minecraft.Item;
import net.minecraft.ItemKnife;
import net.minecraft.ItemStack;
import net.minecraft.World;
import net.minecraft.Entity;

import java.util.Random;

public final class MushroomColonyBlock extends BlockPlant {

    private final Block mushroom;

    public MushroomColonyBlock(int id, Block mushroom) {
        super(id);
        this.mushroom = mushroom;
        setHardness(0.2F);
        setStepSound(Block.soundGrassFootstep);
        setTickRandomly(true);
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        return below == FDBlocks.get("rich_soil") || below == Block.mycelium;
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random random) {
        Block below = world.getBlock(x, y - 1, z);
        if (!world.isRemote
                && (below == FDBlocks.get("rich_soil") || below == Block.mycelium)
                && (world.getBlockMetadata(x, y, z) & 3) < 3
                && random.nextInt(4) == 0) {
            return world.setBlockMetadataWithNotify(x, y, z,
                    (world.getBlockMetadata(x, y, z) & 3) + 1, 2);
        }
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float a, float b, float c) {
        int age = world.getBlockMetadata(x, y, z) & 3;
        ItemStack held = player.getHeldItemStack();
        if (held != null && held.getItem() == Item.manure) {
            if (age >= 3) return false;
            if (!world.isRemote) {
                int growth = Math.min(3, age + 1 + world.rand.nextInt(2));
                world.setBlockMetadataWithNotify(x, y, z, growth, 2);
                world.blockFX(EnumBlockFX.manure, x, y, z);
                if (!player.inCreativeMode()) player.convertOneOfHeldItem(null);
            }
            return true;
        }
        if (age <= 0 || held == null
                || (!(held.getItem() instanceof ItemKnife) && held.getItem() != Item.shears)) {
            return false;
        }
        if (!world.isRemote) {
            int count = held.getItem() instanceof ItemKnife ? age : 1;
            for (int i = 0; i < count; i++) {
                dropBlockAsEntityItem(new BlockBreakInfo(world, x, y, z), mushroom.blockID, 0, 1, 1F);
            }
            world.setBlockMetadataWithNotify(x, y, z, Math.max(0, age - count), 2);
            held.tryDamageItem(DamageSource.generic, 1, player);
            String sound = held.getItem() == Item.shears
                    ? "mob.sheep.shear" : stepSound.getBreakSound();
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1.0F, 1.0F);
        }
        return true;
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 4;
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return 3;
    }

    @Override
    public void setBlockBoundsBasedOnStateAndNeighbors(IBlockAccess world, int x, int y, int z) {
        int age = world.getBlockMetadata(x, y, z) & 3;
        double min = (4 - age) / 16.0D;
        double max = 1.0D - min;
        double height = (8 + age * 2) / 16.0D;
        setBlockBoundsForCurrentThread(min, 0.0D, min, max, height, max);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        int age = info.getMetadata() & 3;
        if (age == 3 && info.getHarvesterItem() == Item.shears) {
            return dropBlockAsEntityItem(info, blockID, 0, 1, 1F);
        }
        return dropBlockAsEntityItem(info, mushroom.blockID, 0, age + 2, 1F);
    }
}
