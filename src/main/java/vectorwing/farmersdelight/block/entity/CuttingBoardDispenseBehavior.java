package vectorwing.farmersdelight.block.entity;

import vectorwing.farmersdelight.recipe.FDSpecialRecipeManager;
import vectorwing.farmersdelight.registry.FDBlocks;
import net.minecraft.BehaviorDefaultDispenseItem;
import net.minecraft.BlockDispenser;
import net.minecraft.DamageSource;
import net.minecraft.Enchantment;
import net.minecraft.EnchantmentHelper;
import net.minecraft.EntityItem;
import net.minecraft.EnumFacing;
import net.minecraft.EnumParticle;
import net.minecraft.IBlockSource;
import net.minecraft.ItemDamageResult;
import net.minecraft.ItemStack;
import net.minecraft.TileEntity;
import net.minecraft.World;

public final class CuttingBoardDispenseBehavior extends BehaviorDefaultDispenseItem {

    private CuttingBoardDispenseBehavior() {}

    public static final CuttingBoardDispenseBehavior INSTANCE = new CuttingBoardDispenseBehavior();
    private boolean successful = true;

    @Override
    protected ItemStack dispenseStack(IBlockSource source, ItemStack tool) {
        successful = true;
        World world = source.getWorld();
        EnumFacing facing = BlockDispenser.getFacing(source.getBlockMetadata());
        int x = source.getXInt() + facing.getFrontOffsetX();
        int y = source.getYInt() + facing.getFrontOffsetY();
        int z = source.getZInt() + facing.getFrontOffsetZ();
        if (world.getBlock(x, y, z) != FDBlocks.get("cutting_board")) {
            return super.dispenseStack(source, tool);
        }

        successful = false;
        TileEntity tile = world.getBlockTileEntity(x, y, z);
        if (!(tile instanceof TileEntityCuttingBoard board) || board.getStored() == null) {
            return tool;
        }
        FDSpecialRecipeManager.CuttingRecipe recipe = FDSpecialRecipeManager.findCutting(board.getStored());
        if (recipe == null || recipe.rejectsTool(tool)) return tool;

        ItemStack particleStack = board.getStored().copy();
        board.removeOne();
        int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantment.fortune, tool);
        int toolDamage = FDSpecialRecipeManager.getCuttingToolDamage(tool, particleStack);
        for (ItemStack result : recipe.rollResults(world.rand, fortune)) {
            world.spawnEntityInWorld(new EntityItem(world, x + 0.5D, y + 0.35D, z + 0.5D, result.copy()));
        }
        ItemDamageResult damage = tool.tryDamageItem(world, toolDamage, false);
        if (damage != null && damage.itemWasDestroyed()) tool.stackSize = 0;
        board.playProcessingSound(recipe.sound(), tool, particleStack);
        for (int particle = 0; particle < 5; particle++) {
            world.spawnParticleEx(EnumParticle.iconcrack,
                    particleStack.itemID, particleStack.getItemSubtype(),
                    x + 0.5D, y + 0.2D, z + 0.5D, 0.0D, 0.1D, 0.0D);
        }
        successful = true;
        return tool;
    }

    @Override
    protected void playDispenseSound(IBlockSource source) {
        source.getWorld().playAuxSFX(successful ? 1000 : 1001,
                source.getXInt(), source.getYInt(), source.getZInt(), 0);
    }
}
