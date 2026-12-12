package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.block.entity.TileEntityCanvasSign;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockConstants;
import net.minecraft.BlockContainer;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.EnumFace;
import net.minecraft.Item;
import net.minecraft.ItemStack;
import net.minecraft.IBlockAccess;
import net.minecraft.Material;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class CanvasSignBlock extends BlockContainer {

    private final boolean wall;
    private final boolean hanging;
    private final String itemName;

    public CanvasSignBlock(int id, String name) {
        super(id, Material.cloth, new BlockConstants().setNeverHidesAdjacentFaces().setNotAlwaysLegal());
        wall = name.contains("wall");
        hanging = name.contains("hanging");
        itemName = itemName(name);
        setHardness(0.2F);
        setStepSound(hanging ? FDBlockSounds.HANGING_SIGN : FDBlockSounds.WOOD);
        if (wall) setBlockBoundsForAllThreads(0.0D, 0.25D, 0.0D, 1.0D, 0.8125D, 1.0D);
        else setBlockBoundsForAllThreads(0.125D, hanging ? 0.25D : 0.0D, 0.4375D, 0.875D, hanging ? 0.875D : 1.0D, 0.5625D);
    }

    @Override
    public TileEntity createNewTileEntity(World world) {
        return new TileEntityCanvasSign();
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean isStandardFormCube(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isSolid(boolean[] flags, int metadata) {
        return false;
    }

    @Override
    public boolean isValidMetadata(int metadata) {
        return wall ? metadata >= 2 && metadata <= 5 : metadata >= 0 && metadata < 16;
    }

    @Override
    public void setBlockBoundsBasedOnStateAndNeighbors(IBlockAccess world, int x, int y, int z) {
        if (!wall) {
            if (hanging) setBlockBoundsForCurrentThread(0.0625D, 0.0D, 0.4375D, 0.9375D, 1.0D, 0.5625D);
            else setBlockBoundsForCurrentThread(0.125D, 0.0D, 0.4375D, 0.875D, 1.0D, 0.5625D);
            return;
        }

        int metadata = world.getBlockMetadata(x, y, z);
        if (hanging) {
            // The wall-hanging model occupies the block center; it is not offset against the clicked wall.
            if (metadata == 2 || metadata == 3) {
                setBlockBoundsForCurrentThread(0.0D, 0.0D, 0.375D, 1.0D, 1.0D, 0.625D);
            } else {
                setBlockBoundsForCurrentThread(0.375D, 0.0D, 0.0D, 0.625D, 1.0D, 1.0D);
            }
            return;
        }

        double minY = 0.28125D;
        double maxY = 0.78125D;
        double thickness = 0.125D;
        if (metadata == 2) setBlockBoundsForCurrentThread(0.0D, minY, 1.0D - thickness, 1.0D, maxY, 1.0D);
        else if (metadata == 3) setBlockBoundsForCurrentThread(0.0D, minY, 0.0D, 1.0D, maxY, thickness);
        else if (metadata == 4) setBlockBoundsForCurrentThread(1.0D - thickness, minY, 0.0D, 1.0D, maxY, 1.0D);
        else setBlockBoundsForCurrentThread(0.0D, minY, 0.0D, thickness, maxY, 1.0D);
    }

    @Override
    public int getMetadataForPlacement(World world, int x, int y, int z, ItemStack stack, Entity placer, EnumFace face, float offsetX, float offsetY, float offsetZ) {
        return wall ? face.ordinal() : (placer.getRotationYawAsSixteenths() + 8 & 15);
    }

    @Override
    public boolean onBlockPlacedMITE(World world, int x, int y, int z, int metadata, Entity placer, boolean testOnly) {
        if (!testOnly && placer instanceof EntityPlayer player && player.onServer()
                && world.getBlockTileEntity(x, y, z) instanceof TileEntityCanvasSign sign) {
            player.displayGUIEditSign(sign);
        }
        return true;
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        Item item = FDBlocks.getItem(itemName);
        return item == null ? 0 : dropBlockAsEntityItem(info, item.itemID, 0, 1, info.wasExploded() ? 0.5F : 1.0F);
    }

    public boolean isWallSign() {
        return wall;
    }

    public boolean isHangingSign() {
        return hanging;
    }

    public String getCanvasColorName() {
        if (itemName.equals("canvas_sign") || itemName.equals("hanging_canvas_sign")) return "";
        return itemName.replace("_hanging_canvas_sign", "").replace("_canvas_sign", "");
    }

    private static String itemName(String name) {
        if (name.equals("wall_hanging_canvas_sign")) return "hanging_canvas_sign";
        if (name.contains("_wall_hanging_canvas_sign")) return name.replace("_wall_hanging_canvas_sign", "_hanging_canvas_sign");
        if (name.equals("canvas_wall_sign")) return "canvas_sign";
        return name.replace("_canvas_wall_sign", "_canvas_sign");
    }
}
