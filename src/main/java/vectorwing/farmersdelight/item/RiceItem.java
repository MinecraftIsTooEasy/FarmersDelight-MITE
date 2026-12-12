package vectorwing.farmersdelight.item;

import vectorwing.farmersdelight.registry.FDBlocks;
import com.inf1nlty.waterloggedblocks.api.WaterloggedBlockRegistry;
import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.RaycastCollision;
import net.minecraft.Skill;
import moddedmite.rustedironcore.api.event.Handlers;

public final class RiceItem extends FDSimpleItem {

    public RiceItem(int id, String texture) {
        super(id, texture);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        RaycastCollision hit = player.getSelectedObject(partialTick, false);
        if (hit == null || !hit.isBlock() || !hit.face_hit.isTop()) {
            return false;
        }
        if (player.worldObj.areSkillsEnabled() && !player.hasSkill(Skill.FARMING)) return false;

        Block soil = hit.getBlockHit();
        if (!Handlers.Plant.supportsPlainsPlants(soil,
                player.worldObj.getBlockMetadata(hit.block_hit_x, hit.block_hit_y, hit.block_hit_z))) {
            return false;
        }

        int x = hit.neighbor_block_x;
        int y = hit.neighbor_block_y;
        int z = hit.neighbor_block_z;
        Block rice = FDBlocks.get("rice");
        if (rice != null && WaterloggedBlockRegistry.isFullWaterBlock(player.worldObj, x, y, z)) {
            return player.tryPlaceHeldItemAsBlock(hit, rice);
        }

        player.addChatMessage("block.farmersdelight.rice.invalid_placement");
        player.cancelRightClick();
        return true;
    }

}
