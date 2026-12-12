package vectorwing.farmersdelight.world.structure;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.ComponentVillageStartPiece;
import net.minecraft.NBTTagCompound;
import net.minecraft.StructureBoundingBox;
import net.minecraft.StructureComponent;
import net.minecraft.World;

import java.util.List;
import java.util.Random;

/** Procedural MITE equivalent of Farmer's Delight's village compost-heap template. */
public final class ComponentVillageCompostPile extends StructureComponent {

    private int groundLevel = -1;

    private ComponentVillageCompostPile(ComponentVillageStartPiece start, int componentType, StructureBoundingBox box, int direction) {
        super(componentType);
        this.coordBaseMode = direction;
        this.boundingBox = box;
    }

    public static StructureComponent create(ComponentVillageStartPiece start, List pieces, Random random, int x, int y, int z, int direction, int componentType) {
        StructureBoundingBox box = StructureBoundingBox.getComponentToAddBoundingBox(x, y, z, 0, 0, 0, 7, 4, 7, direction);
        return canVillageGoDeeper(box) && StructureComponent.findIntersecting(pieces, box) == null ? new ComponentVillageCompostPile(start, componentType, box, direction) : null;
    }

    @Override
    protected void func_143012_a(NBTTagCompound nbt) {
        nbt.setInteger("HPos", groundLevel);
    }

    @Override
    protected void func_143011_b(NBTTagCompound nbt) {
        groundLevel = nbt.getInteger("HPos");
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox generationBox) {
        if (groundLevel < 0) {
            groundLevel = getAverageGroundLevel(world);
            if (groundLevel < 0) return true;
            boundingBox.offset(0, groundLevel - boundingBox.maxY + 3, 0);
        }

        for (int z = 0; z < 7; z++) {
            for (int x = 0; x < 7; x++) {
                clearCurrentPositionBlocksUpwards(world, x, 1, z, generationBox);
                fillCurrentPositionBlocksDownwards(world, Block.dirt.blockID, 0, x, -1, z, generationBox);
            }
        }

        fillWithBlocks(world, generationBox, 0, 0, 0, 6, 0, 6,
                Block.grass.blockID, Block.grass.blockID, false);
        for (int i = 0; i < 7; i++) {
            placeBlockAtCurrentPosition(world, Block.fence.blockID, 0, i, 1, 0, generationBox);
            placeBlockAtCurrentPosition(world, Block.fence.blockID, 0, i, 1, 6, generationBox);
        }
        for (int i = 1; i < 6; i++) {
            placeBlockAtCurrentPosition(world, Block.fence.blockID, 0, 0, 1, i, generationBox);
            placeBlockAtCurrentPosition(world, Block.fence.blockID, 0, 6, 1, i, generationBox);
        }

        Block compost = FDBlocks.get("organic_compost");
        Block richSoil = FDBlocks.get("rich_soil");
        Block strawBale = FDBlocks.get("straw_bale");
        for (int x = 2; x <= 4; x++) for (int z = 2; z <= 4; z++) {
            placeBlockAtCurrentPosition(world, compost.blockID, 2 + random.nextInt(4), x, 1, z, generationBox);
        }
        placeBlockAtCurrentPosition(world, compost.blockID, 1 + random.nextInt(4), 3, 2, 3, generationBox);
        placeBlockAtCurrentPosition(world, richSoil.blockID, 0, 1, 0, 2, generationBox);
        placeBlockAtCurrentPosition(world, richSoil.blockID, 0, 1, 0, 3, generationBox);
        placeBlockAtCurrentPosition(world, Block.mushroomBrown.blockID, 0, 1, 1, 2, generationBox);
        placeBlockAtCurrentPosition(world, Block.mushroomRed.blockID, 0, 1, 1, 3, generationBox);
        placeBlockAtCurrentPosition(world, strawBale.blockID, 0, 5, 1, 2, generationBox);
        placeBlockAtCurrentPosition(world, strawBale.blockID, 0, 5, 1, 3, generationBox);
        placeBlockAtCurrentPosition(world, Block.waterStill.blockID, 0, 1, 0, 5, generationBox);
        return true;
    }

    private static boolean canVillageGoDeeper(StructureBoundingBox box) {
        return box != null && box.minY > 10;
    }

    private int getAverageGroundLevel(World world) {
        int total = 0;
        int count = 0;
        for (int z = boundingBox.minZ; z <= boundingBox.maxZ; z++) {
            for (int x = boundingBox.minX; x <= boundingBox.maxX; x++) {
                if (boundingBox.isVecInside(x, 64, z)) {
                    total += Math.max(world.getTopSolidOrLiquidBlock(x, z), world.provider.getAverageGroundLevel());
                    count++;
                }
            }
        }
        return count == 0 ? -1 : total / count;
    }
}
