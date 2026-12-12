package vectorwing.farmersdelight.block;

import net.minecraft.BlockFenceGate;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.World;
import vectorwing.farmersdelight.client.FDSounds;
import vectorwing.farmersdelight.sound.FDBlockSounds;

public final class RopeFenceGateBlock extends BlockFenceGate {

    public RopeFenceGateBlock(int id) {
        super(id);
        setHardness(1.0F);
        setResistance(2.0F);
        setStepSound(FDBlockSounds.WOOD);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    EnumFace face, float offsetX, float offsetY, float offsetZ) {
        if (player.onServer()) {
            int metadata = world.getBlockMetadata(x, y, z);
            if (isFenceGateOpen(metadata)) {
                metadata &= -5;
            } else {
                float yaw = player.rotationYaw % 360.0F;
                if (yaw < 0.0F) yaw += 360.0F;
                if (metadata != 0 && metadata != 2) {
                    metadata = yaw < 180.0F ? 5 : 7;
                } else {
                    metadata = (yaw >= 90.0F && yaw < 270.0F) ? 6 : 4;
                }
                metadata |= 4;
            }
            world.setBlockMetadataWithNotify(x, y, z, metadata, 2);
            playOpenOrCloseSound(world, x, y, z, metadata);
        }
        return true;
    }

    @Override
    public boolean onNeighborBlockChange(World world, int x, int y, int z, int neighborBlockId) {
        int metadata = world.getBlockMetadata(x, y, z);
        boolean powered = world.isBlockIndirectlyGettingPowered(x, y, z);
        if (powered || neighborBlockId > 0 && Block.blocksList[neighborBlockId].canProvidePower()) {
            if (powered && !isFenceGateOpen(metadata)) {
                int openMetadata = metadata | 4;
                world.setBlockMetadataWithNotify(x, y, z, openMetadata, 2);
                playOpenOrCloseSound(world, x, y, z, openMetadata);
                return true;
            }
            if (!powered && isFenceGateOpen(metadata)) {
                int closedMetadata = metadata & -5;
                world.setBlockMetadataWithNotify(x, y, z, closedMetadata, 2);
                playOpenOrCloseSound(world, x, y, z, closedMetadata);
                return true;
            }
        }
        return false;
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.blockIcon = register.registerIcon("farmersdelight:rope_fence_gate");
    }

    @Override
    public Icon getIcon(int side, int metadata) {
        return this.blockIcon;
    }

    private static void playOpenOrCloseSound(World world, int x, int y, int z, int metadata) {
        String sound = (isFenceGateOpen(metadata)
                ? FDSounds.ROPE_FENCE_GATE_OPEN
                : FDSounds.ROPE_FENCE_GATE_CLOSE).toString();
        world.playSoundAtBlock(x, y, z, sound, 1.0F, world.rand.nextFloat() * 0.1F + 0.9F);
    }
}
