package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntityStove;
import vectorwing.farmersdelight.client.FDSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.DamageSource;
import net.minecraft.Damage;
import net.minecraft.Entity;
import net.minecraft.EntityLivingBase;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumDirection;
import net.minecraft.EnumFace;
import net.minecraft.EnumParticle;
import net.minecraft.Item;
import net.minecraft.ItemSpade;
import net.minecraft.ItemStack;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

import java.util.Random;

public final class StoveBlock extends BlockContainer {

    public StoveBlock(int id) {
        super(id, Material.stone, new BlockConstants().setNeverHidesAdjacentFaces());
        setHardness(2.0F);
        setResistance(6.0F);
        setLightValue(0.8F);
        setStepSound(Block.soundStoneFootstep);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityStove();
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return metadata >= 0 && metadata < 8;
    }

    @Override
    public EnumDirection getDirectionFacing(int metadata) {
        return FDHorizontalFacing.fromMetadata(metadata);
    }

    @Override
    public int getMetadataForDirectionFacing(int metadata, EnumDirection direction) {
        return (metadata & 4) | FDHorizontalFacing.toMetadata(direction);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return FDHorizontalFacing.placement(placer, true) | 4;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, EnumFace face, float hitX, float hitY, float hitZ) {
        ItemStack held = player.getHeldItemStack();
        int metadata = world.getBlockMetadata(x, y, z);
        boolean lit = isLit(metadata);
        if (held != null && (held.getItem() == Item.flintAndSteel || held.getItem() == Item.fireballCharge) && !lit) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, metadata | 4, 3);
                held.tryDamageItem(DamageSource.generic, 1, player);
                if (held.getItem() == Item.fireballCharge && !player.inCreativeMode()
                        && --held.stackSize <= 0) player.setHeldItemStack(null);
                String sound = held.getItem() == Item.fireballCharge
                        ? FDSounds.FIRECHARGE_USE.toString() : "fire.ignite";
                float pitch = held.getItem() == Item.fireballCharge
                        ? (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F + 1.0F
                        : world.rand.nextFloat() * 0.4F + 0.8F;
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, sound, 1.0F, pitch);
            }
            return true;
        }
        if (held != null && held.getItem() instanceof ItemSpade && lit) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, metadata & 3, 3);
                held.tryDamageItem(DamageSource.generic, 1, player);
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                        FDSounds.GENERIC_EXTINGUISH_FIRE.toString(), 1.0F, 1.0F);
            }
            return true;
        }
        if (held != null && held.getItem() == Item.bucketIronWater && lit) {
            if (!world.isRemote) {
                world.setBlockMetadataWithNotify(x, y, z, metadata & 3, 3);
                if (!player.inCreativeMode()) player.convertOneOfHeldItem(new ItemStack(Item.bucketIronEmpty));
                world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                        FDSounds.GENERIC_EXTINGUISH_FIRE.toString(), 1.0F, 1.0F);
            }
            return true;
        }
        if (held == null || !world.isAirOrPassableBlock(x, y + 1, z, false)) return false;
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityStove stove)) return false;
        if (!stove.canAddFood(held)) return false;
        if (world.isRemote) return true;
        stove.addFood(held);
        if (!player.inCreativeMode() && --held.stackSize <= 0) player.setHeldItemStack(null);
        world.playSoundEffect(x + 0.5D, y + 1.0D, z + 0.5D,
                FDSounds.LANTERN_PLACE.toString(), 0.5F, 1.0F);
        return true;
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote && isLit(world.getBlockMetadata(x, y, z))
                && entity instanceof EntityLivingBase) {
            entity.attackEntityFrom(new Damage(DamageSource.inFire, 1.0F));
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, int id, int metadata) {
        if (!world.isRemote && world.getBlockTileEntity(x, y, z) instanceof TileEntityStove stove) {
            stove.dropAllItems();
        }
        super.breakBlock(world, x, y, z, id, metadata);
    }

    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        int metadata = world.getBlockMetadata(x, y, z);
        if (!isLit(metadata)) return;
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityStove stove) || stove.isEmpty()) return;

        EnumDirection direction = getDirectionFacing(metadata);
        double horizontalOffset = random.nextDouble() * 0.6D - 0.3D;
        double xOffset = switch (direction) {
            case EAST -> 0.52D;
            case WEST -> -0.52D;
            default -> horizontalOffset;
        };
        double yOffset = random.nextDouble() * 6.0D / 16.0D;
        double zOffset = switch (direction) {
            case SOUTH -> 0.52D;
            case NORTH -> -0.52D;
            default -> horizontalOffset;
        };
        double particleX = x + 0.5D + xOffset;
        double particleY = y + yOffset;
        double particleZ = z + 0.5D + zOffset;

        world.spawnParticle(EnumParticle.smoke, particleX, particleY, particleZ, 0.0D, 0.0D, 0.0D);
        world.spawnParticle(EnumParticle.flame, particleX, particleY, particleZ, 0.0D, 0.0D, 0.0D);
        if (random.nextFloat() < 0.10F) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    FDSounds.STOVE_CRACKLE.toString(), 1.0F, 1.0F);
        }
    }

    public static boolean isLit(int metadata) {
        return (metadata & 4) != 0;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        return dropBlockAsEntityItem(info, blockID, 0, 1, 1.0F);
    }
}
