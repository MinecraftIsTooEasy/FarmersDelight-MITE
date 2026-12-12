package vectorwing.farmersdelight.item;

import net.minecraft.Block;
import net.minecraft.BlockCrops;
import net.minecraft.BlockStem;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemStack;
import net.minecraft.RaycastCollision;
import net.minecraft.Skill;
import moddedmite.rustedironcore.api.event.Handlers;

import vectorwing.farmersdelight.registry.FDBlocks;
import vectorwing.farmersdelight.registry.FDNutrition;

public final class FDPlantableFood extends FDItemFood {

    private final String cropName;

    public FDPlantableFood(int id, String texture, String cropName, FDNutrition.Food food) {
        super(id, texture, food);
        this.cropName = cropName;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        RaycastCollision hit = player.getSelectedObject(partialTick, false);
        if (hit != null && hit.isBlock()) {
            if (player.worldObj.areSkillsEnabled() && !player.hasSkill(Skill.FARMING)) {
                return super.onItemRightClick(player, partialTick, ctrlDown);
            }
            Block soil = hit.getBlockHit();
            int metadata = player.worldObj.getBlockMetadata(hit.block_hit_x, hit.block_hit_y, hit.block_hit_z);
            Block crop = FDBlocks.get(cropName);
            if (crop != null && hit.face_hit.isTop() && hit.isNeighborAirBlock()
                    && crop.isLegalOn(0, soil, metadata)) {
                return player.tryPlaceHeldItemAsBlock(hit, crop);
            }
            if (soil instanceof BlockCrops || soil instanceof BlockStem
                    || hit.face_hit.isTop() && Handlers.Plant.isFarmland(soil, metadata)) {
                player.cancelRightClick();
                return true;
            }
        }
        return super.onItemRightClick(player, partialTick, ctrlDown);
    }

    @Override
    public boolean hasIngestionPriority(ItemStack stack, boolean ctrlDown) {
        // Like MITE's carrots and potatoes, onions are planted before attempting to eat them.
        return false;
    }
}
