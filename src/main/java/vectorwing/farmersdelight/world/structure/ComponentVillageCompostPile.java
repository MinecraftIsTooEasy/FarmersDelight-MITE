package vectorwing.farmersdelight.world.structure;

import net.minecraft.Block;
import net.minecraft.ComponentVillage;
import net.minecraft.ComponentVillageStartPiece;
import net.minecraft.StructureBoundingBox;
import net.minecraft.StructureComponent;
import net.minecraft.World;
import vectorwing.farmersdelight.registry.FDBlocks;

import java.util.List;
import java.util.Random;

/** Procedural MITE equivalent of Farmer's Delight's village compost-heap template. */
public final class ComponentVillageCompostPile extends ComponentVillage {

    // MapGenStructureIO creates the piece before loading its saved NBT.
    public ComponentVillageCompostPile() {
    }

    private ComponentVillageCompostPile(ComponentVillageStartPiece start, int componentType, StructureBoundingBox box, int direction) {
        super(start, componentType);
        this.coordBaseMode = direction;
        this.boundingBox = box;
    }

    public static ComponentVillageCompostPile create(ComponentVillageStartPiece start, List<StructureComponent> pieces, int x, int y, int z, int direction, int componentType) {
        StructureBoundingBox box = StructureBoundingBox.getComponentToAddBoundingBox(x, y, z, 0, 0, 0, 7, 4, 7, direction);
        if (!canVillageGoDeeper(box) || StructureComponent.findIntersecting(pieces, box) != null) {
            return null;
        }
        return new ComponentVillageCompostPile(start, componentType, box, direction);
    }

    @Override
    public boolean addComponentParts(World world, Random random, StructureBoundingBox generationBox) {
        if (field_143015_k < 0) {
            field_143015_k = getAverageGroundLevel(world, generationBox);
            if (field_143015_k < 0) {
                return true;
            }
            boundingBox.offset(0, field_143015_k - boundingBox.maxY + 3, 0);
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
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                placeBlockAtCurrentPosition(world, compost.blockID, 2 + random.nextInt(4), x, 1, z, generationBox);
            }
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
}
