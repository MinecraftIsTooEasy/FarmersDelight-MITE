package vectorwing.farmersdelight.item;

import net.minecraft.Block;
import net.minecraft.EntityPlayer;
import net.minecraft.ItemBlock;
import net.minecraft.RaycastCollision;

public final class CanvasSignItemBlock extends ItemBlock {

    private final Block standing;
    private final Block wall;
    private final boolean hanging;

    public CanvasSignItemBlock(Block standing, Block wall, boolean hanging) {
        super(standing);
        this.standing = standing;
        this.wall = wall;
        this.hanging = hanging;
        setMaxStackSize(16);
    }

    @Override
    public boolean onItemRightClick(EntityPlayer player, float partialTick, boolean ctrlDown) {
        RaycastCollision hit = player.getSelectedObject(partialTick, true);
        if (hit == null || !hit.isBlock()) return false;
        Block selected;
        if (hit.face_hit.isSide()) selected = wall;
        else if (hanging && hit.face_hit.isBottom()) selected = standing;
        else if (!hanging && hit.face_hit.isTop()) selected = standing;
        else return false;
        return selected != null && player.tryPlaceHeldItemAsBlock(hit, selected);
    }
}
