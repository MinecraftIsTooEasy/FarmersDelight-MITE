package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.Block;
import net.minecraft.BlockCrops;
import net.minecraft.BlockStem;
import net.minecraft.EntityPlayer;
import net.minecraft.RaycastCollision;
import net.minecraft.Skill;
import moddedmite.rustedironcore.api.event.Handlers;

public class FDPlantableItem extends FDSimpleItem {

    private final String cropName;

    public FDPlantableItem(int id, String texture, String cropName) {
        super(id, texture);
        this.cropName = cropName;
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        RaycastCollision hit = player.getSelectedObject(partialTick, false);
        if (hit == null || !hit.isBlock()) return false;
        if (player.worldObj.areSkillsEnabled() && !player.hasSkill(Skill.FARMING)) return false;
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
        return false;
    }
}
