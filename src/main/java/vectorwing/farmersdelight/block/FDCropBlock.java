package vectorwing.farmersdelight.block;

import vectorwing.farmersdelight.advancement.FDAdvancements;
import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDItems;
import net.minecraft.Block;
import net.minecraft.BlockBreakInfo;
import net.minecraft.BlockCrops;
import net.minecraft.Item;
import net.minecraft.Icon;
import net.minecraft.IconRegister;
import net.minecraft.World;
import vectorwing.farmersdelight.item.FDKnifeItem;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockRegistry;
import vectorwing.farmersdelight.sound.FDBlockSounds;
import moddedmite.rustedironcore.api.event.Handlers;

import java.util.Random;

public class FDCropBlock extends BlockCrops {

    private final String seedName;
    private final String cropName;
    private final int maxGrowth;
    private final String growsInto;
    private final String legacyTextureName;

    public FDCropBlock(int id, String legacyTextureName, String seedName, String cropName, int stages) {
        this(id, legacyTextureName, seedName, cropName, stages, null);
    }

    public FDCropBlock(int id, String legacyTextureName, String seedName, String cropName,
                       int stages, String growsInto) {
        super(id, stages);
        this.legacyTextureName = legacyTextureName;
        this.seedName = seedName;
        this.cropName = cropName;
        this.maxGrowth = stages - 1;
        this.growsInto = growsInto;
        setStepSound(FDBlockSounds.CROP);
    }

    @Override
    public void registerIcons(IconRegister register) {
        this.iconArray = new Icon[this.num_growth_stages];
        if (chanceOfBlightPerRandomTick() > 0.0F) {
            this.iconArrayBlighted = new Icon[this.num_growth_stages];
        }
        int availableStages = "cabbages".equals(legacyTextureName) ? 8 : 4;
        for (int i = 0; i < this.num_growth_stages; i++) {
            int textureStage = i * availableStages / this.num_growth_stages;
            Icon icon = register.registerIcon("farmersdelight:" + legacyTextureName + "_stage" + textureStage);
            this.iconArray[i] = icon;
            if (this.iconArrayBlighted != null) this.iconArrayBlighted[i] = icon;
        }
    }

    @Override
    protected int getSeedItem() {
        Item item = FDItems.get(seedName);
        return item == null ? Item.seeds.itemID : item.itemID;
    }

    @Override
    protected int getCropItem() {
        Item item = FDItems.get(cropName);
        return item == null ? getSeedItem() : item.itemID;
    }

    @Override
    public int getGrowthBits() {
        return (Integer.highestOneBit(maxGrowth) << 1) - 1;
    }

    @Override
    public int getGrowth(int metadata) {
        // Accept older saves whose budding tomato used eight internal stages.
        return Math.min(super.getGrowth(metadata), maxGrowth);
    }

    @Override
    public int getMaxGrowth() {
        return maxGrowth;
    }

    @Override
    public boolean isLegalOn(int metadata, Block below, int belowMetadata) {
        if ((this == FDBlocks.TOMATOES || this == FDBlocks.TOMATOES_ON_ROPE)
                && below instanceof TomatoCropBlock) return true;
        if (cropName.equals("rice_panicle")) return below == FDBlocks.get("rice");
        if (isLowerRice()) return Handlers.Plant.supportsPlainsPlants(below, belowMetadata);
        return Handlers.Plant.canSustainPlant(this, metadata, below, belowMetadata, below == Block.tilledField);
    }

    @Override
    public boolean isLegalAt(World world, int x, int y, int z, int metadata) {
        if (!super.isLegalAt(world, x, y, z, metadata)) return false;
        return !isLowerRice() || WaterloggedBlockRegistry.isFullWaterBlock(world, x, y, z);
    }

    @Override
    public float chanceOfBlightPerRandomTick() {
        return isLowerRice() ? 0.0F : super.chanceOfBlightPerRandomTick();
    }

    @Override
    public boolean isBlighted(int metadata) {
        return !isLowerRice() && super.isBlighted(metadata);
    }

    @Override
    public int setBlighted(int metadata, boolean blighted) {
        return isLowerRice() ? metadata : super.setBlighted(metadata, blighted);
    }

    @Override
    public boolean updateTick(World world, int x, int y, int z, Random random) {
        boolean changed = super.updateTick(world, x, y, z, random);
        if (!world.isRemote && growsInto != null && isMature(world.getBlockMetadata(x, y, z))) {
            Block next = FDBlocks.get(growsInto);
            if (next != null && random.nextInt(4) == 0) {
                changed |= world.setBlock(x, y, z, next.blockID, 0, 3);
            }
        }
        if (!world.isRemote && seedName.equals("rice") && !cropName.equals("rice_panicle")
                && isMature(world.getBlockMetadata(x, y, z))
                && world.isAirBlock(x, y + 1, z)) {
            Block panicles = FDBlocks.get("rice_panicles");
            if (panicles != null) changed |= world.setBlock(x, y + 1, z, panicles.blockID, 0, 3);
        }
        if (!world.isRemote && (this == FDBlocks.get("tomatoes") || this == FDBlocks.get("tomatoes_on_rope"))
                && isMature(world.getBlockMetadata(x, y, z)) && random.nextFloat() < 0.3F
                && world.getBlock(x, y + 1, z) == FDBlocks.get("rope")) {
            int height = 1;
            while (height < 3 && world.getBlock(x, y - height, z) == FDBlocks.get("tomatoes_on_rope")) height++;
            Block climbing = FDBlocks.get("tomatoes_on_rope");
            if (height < 3 && climbing != null) {
                changed |= world.setBlock(x, y + 1, z, climbing.blockID, 0, 3);
            }
        }
        return changed;
    }

    public boolean growFromRichSoil(World world, int x, int y, int z, Random random) {
        int metadata = world.getBlockMetadata(x, y, z);
        if (isDead() || isBlighted(metadata)) return false;
        if (isLowerRice()) return growRiceFromRichSoil(world, x, y, z, random, metadata);
        if (this == FDBlocks.TOMATOES || this == FDBlocks.TOMATOES_ON_ROPE) {
            return growTomatoFromRichSoil(world, x, y, z, random, metadata);
        }
        if (isMature(metadata) && growsInto == null) return false;
        // Rice panicles use vanilla crop bone-meal growth divided by 3; budding tomatoes use 1-4.
        int increase = cropName.equals("rice_panicle") ? (2 + random.nextInt(4)) / 3
                : growsInto != null ? 1 + random.nextInt(4) : 2 + random.nextInt(4);
        int growth = Math.min(7, getGrowth(metadata) + increase);
        if (growsInto != null && growth > getMaxGrowth()) {
            return world.setBlock(x, y, z, FDBlocks.TOMATOES.blockID,
                    Math.min(3, growth - getMaxGrowth() - 1), 3);
        }
        world.setBlockMetadataWithNotify(x, y, z,
                metadata & ~getGrowthBits() | Math.min(getMaxGrowth(), growth), 2);
        return true;
    }

    private boolean growRiceFromRichSoil(World world, int x, int y, int z, Random random, int metadata) {
        Block upper = world.getBlock(x, y + 1, z);
        if (upper == FDBlocks.RICE_PANICLES && ((BlockCrops) upper).isMature(world.getBlockMetadata(x, y + 1, z))) {
            return false;
        }
        int growth = Math.min(getGrowth(metadata) + 1 + random.nextInt(4), 7);
        if (growth <= getMaxGrowth()) {
            world.setBlockMetadataWithNotify(x, y, z, growth, 2);
        } else if (upper == FDBlocks.RICE_PANICLES) {
            ((FDCropBlock) upper).growFromRichSoil(world, x, y + 1, z, random);
        } else if (world.isAirBlock(x, y + 1, z)
                && FDBlocks.RICE_PANICLES.canOccurAt(world, x, y + 1, z, growth - getMaxGrowth() - 1)) {
            world.setBlockMetadataWithNotify(x, y, z, getMaxGrowth(), 2);
            world.setBlock(x, y + 1, z, FDBlocks.RICE_PANICLES.blockID, growth - getMaxGrowth() - 1, 3);
        }
        return true;
    }

    private boolean growTomatoFromRichSoil(World world, int x, int y, int z, Random random, int metadata) {
        if (!canBoostTomato(world, x, y, z, metadata)) return false;
        // TomatoBlock#getBonemealAgeIncrease divides vanilla's 2-5 by 2 (integer division).
        int growth = getGrowth(metadata) + (2 + random.nextInt(4)) / 2;
        if (growth <= getMaxGrowth()) {
            world.setBlockMetadataWithNotify(x, y, z, metadata & ~getGrowthBits() | growth, 2);
            if (random.nextFloat() < 0.3F) climbRopeAbove(world, x, y, z);
            return true;
        }
        if (climbRopeAbove(world, x, y, z)) return true;
        Block upper = world.getBlock(x, y + 1, z);
        if (upper == FDBlocks.TOMATOES_ON_ROPE) {
            return ((FDCropBlock) upper).growFromRichSoil(world, x, y + 1, z, random);
        }
        // The original consumes a valid boost even if overflow has nowhere to climb.
        return true;
    }

    private boolean canBoostTomato(World world, int x, int y, int z, int metadata) {
        if (!isMature(metadata)) return true;
        for (int height = 1; height <= 2; height++) {
            Block upper = world.getBlock(x, y + height, z);
            if (upper == FDBlocks.ROPE) return true;
            if (upper != FDBlocks.TOMATOES_ON_ROPE) return false;
            if (!isMature(world.getBlockMetadata(x, y + height, z))) return true;
        }
        return false;
    }

    private boolean climbRopeAbove(World world, int x, int y, int z) {
        if (world.getBlock(x, y + 1, z) != FDBlocks.ROPE) return false;
        int height = 1;
        // Upstream counts consecutive blocks of this exact vine type, not every tomato block.
        for (int scanY = y - 1; world.getBlock(x, scanY, z) == this; scanY--) height++;
        return height < 3 && world.setBlock(x, y + 1, z, FDBlocks.TOMATOES_ON_ROPE.blockID, 0, 3);
    }

    @Override
    public int dropBlockAsEntityItem(BlockBreakInfo info) {
        int dropped;
        if (hasOriginalCropDrops()) {
            dropped = dropOriginalCropItems(info);
        } else {
            dropped = super.dropBlockAsEntityItem(info);
        }

        if (this == FDBlocks.get("tomatoes_on_rope") && isMature(info.getMetadata())) {
            FDAdvancements.trigger(FDAdvancements.HARVEST_ROPELOGGED_TOMATO, info.getResponsiblePlayer());
        }
        return dropped;
    }

    private boolean hasOriginalCropDrops() {
        return legacyTextureName.equals("cabbages")
                || legacyTextureName.equals("onions")
                || legacyTextureName.equals("budding_tomatoes")
                || legacyTextureName.equals("tomatoes")
                || legacyTextureName.equals("tomatoes_on_rope")
                || legacyTextureName.equals("rice")
                || legacyTextureName.equals("rice_panicles");
    }

    private int dropOriginalCropItems(BlockBreakInfo info) {
        if (!canDropCrop(info)) return 0;
        if (info.wasDrought()) BlockCrops.playCropPopSound(info);

        int dropped = switch (legacyTextureName) {
            case "cabbages" -> dropCabbage(info);
            case "onions" -> dropOnion(info);
            case "budding_tomatoes" -> dropItem(info, FDItems.TOMATO_SEEDS, 1);
            case "tomatoes", "tomatoes_on_rope" -> dropTomatoes(info);
            case "rice" -> dropItem(info, FDItems.RICE, 1);
            case "rice_panicles" -> dropRicePanicles(info);
            default -> 0;
        };

        if (info.wasSnowedUpon() && dropped > 0) BlockCrops.playCropPopSound(info);
        return dropped;
    }

    private boolean canDropCrop(BlockBreakInfo info) {
        return (info.wasHarvestedByPlayer() || info.wasDrought()
                || info.wasSnowedUpon() || info.wasSelfDropped())
                && !isBlighted(info.getMetadata());
    }

    private int dropCabbage(BlockBreakInfo info) {
        if (!isMature(info.getMetadata())) {
            return dropItem(info, FDItems.CABBAGE_SEEDS, 1);
        }
        int seedCount = binomialBonusCount(info, 1, 3, 4.0F / 7.0F);
        return dropItem(info, FDItems.CABBAGE, 1)
                + dropItem(info, FDItems.CABBAGE_SEEDS, seedCount);
    }

    private int dropOnion(BlockBreakInfo info) {
        int dropped = dropItem(info, FDItems.ONION, 1);
        if (isMature(info.getMetadata())) {
            int bonusCount = binomialBonusCount(info, 1, 3, 4.0F / 7.0F);
            dropped += dropItem(info, FDItems.ONION, bonusCount);
        }
        return dropped;
    }

    private int dropTomatoes(BlockBreakInfo info) {
        int dropped = legacyTextureName.equals("tomatoes")
                ? dropItem(info, FDItems.TOMATO_SEEDS, 1) : 0;
        if (!isMature(info.getMetadata())) return dropped;

        int tomatoCount = 1 + info.world.rand.nextInt(2)
                + info.world.rand.nextInt(Math.max(0, info.getHarvesterFortune()) + 1);
        dropped += dropItem(info, FDItems.TOMATO, tomatoCount);
        if (info.world.rand.nextFloat() < 0.05F) {
            dropped += dropItem(info, FDItems.ROTTEN_TOMATO, 1);
        }
        return dropped;
    }

    private int dropRicePanicles(BlockBreakInfo info) {
        if (!isMature(info.getMetadata())) return 0;
        if (info.getHarvesterItem() instanceof FDKnifeItem) {
            return dropItem(info, FDItems.RICE, 1) + dropItem(info, FDItems.STRAW, 1);
        }
        return dropItem(info, FDItems.RICE_PANICLE, 1);
    }

    private int binomialBonusCount(BlockBreakInfo info, int originalCount,
                                   int extraRounds, float probability) {
        int count = originalCount;
        int rounds = Math.max(0, info.getHarvesterFortune()) + extraRounds;
        for (int round = 0; round < rounds; round++) {
            if (info.world.rand.nextFloat() < probability) count++;
        }
        return count;
    }

    private int dropItem(BlockBreakInfo info, Item item, int quantity) {
        return dropBlockAsEntityItem(info, item.itemID, 0, quantity, 1.0F);
    }

    private boolean isLowerRice() {
        return seedName.equals("rice") && cropName.equals("rice");
    }
}
