package vectorwing.farmersdelight.client.renderer;

import vectorwing.farmersdelight.block.entity.TileEntityCuttingBoard;
import vectorwing.farmersdelight.block.entity.TileEntitySkillet;
import vectorwing.farmersdelight.block.entity.TileEntityStove;
import moddedmite.rustedironcore.api.model.JsonBlockModel;
import moddedmite.rustedironcore.api.model.JsonBlockModelManager;
import moddedmite.rustedironcore.api.model.JsonBlockModelRenderer;
import moddedmite.rustedironcore.api.model.JsonModelRenderContext;
import moddedmite.rustedironcore.api.model.JsonModelDisplayContext;
import huix.glacier.util.Identifier;
import net.minecraft.EntityItem;
import net.minecraft.ItemBlock;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import net.minecraft.RenderBlocks;
import net.minecraft.RenderItem;
import net.minecraft.RenderManager;
import net.minecraft.TileEntity;
import net.minecraft.TileEntitySpecialRenderer;
import net.minecraft.ItemHoe;
import net.minecraft.ItemPickaxe;
import org.lwjgl.opengl.GL11;

import java.io.StringReader;
import java.util.Optional;
import java.util.Random;

public final class StoredItemRenderer extends TileEntitySpecialRenderer {

    private static final JsonBlockModel LEGACY_GENERATED_ITEM_MODEL = JsonBlockModel.fromJson(
            new Identifier("farmersdelight", "item/cutting_board_legacy_generated"),
            new StringReader("{\"parent\":\"item/generated\"}"), JsonBlockModelManager.INSTANCE);

    private EntityItem renderedItem;
    private final Random random = new Random();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        if (tile instanceof TileEntityStove stove) {
            renderStoveItems(stove, x, y, z);
            return;
        }
        if (tile instanceof TileEntityCuttingBoard board) {
            renderCuttingBoardItem(board, x, y, z);
            return;
        }
        ItemStack stack;
        double height;
        float scale;
        if (tile instanceof TileEntitySkillet skillet) {
            stack = skillet.getStored();
            height = 0.24D;
            scale = 0.52F;
        } else {
            return;
        }
        renderStack(tile, stack, x + 0.5D, y + height, z + 0.5D, scale);
    }

    private void renderCuttingBoardItem(TileEntityCuttingBoard board, double x, double y, double z) {
        ItemStack stack = board.getStored();
        Minecraft minecraft = Minecraft.getMinecraft();
        if (stack == null || stack.getItem() == null || minecraft.thePlayer == null) return;

        if (board.isItemCarvingBoard()) {
            renderCarvedTool(board, stack, x, y, z, minecraft);
            return;
        }

        ItemStack display = stack.copy();
        display.stackSize = 1;
        Optional<JsonBlockModel> itemModel = JsonBlockModelManager.INSTANCE.getItemModel(display);
        boolean threeDimensional = itemModel
                .map(model -> !model.isGeneratedItem() && !model.getElements().isEmpty())
                .orElseGet(() -> display.getItem() instanceof ItemBlock blockItem
                        && RenderBlocks.renderItemIn3d(blockItem.getBlock().getRenderType()));
        int renderCount = getModelCount(stack);
        random.setSeed(stack.itemID + stack.getItemDamage());
        float facingRotation = -90.0F * (board.getBlockMetadata() & 3);

        for (int index = 0; index < renderCount; index++) {
            float xOffset = renderCount == 1 ? 0.0F
                    : (random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;
            float zOffset = renderCount == 1 ? 0.0F
                    : (random.nextFloat() * 2.0F - 1.0F) * 0.15F * 0.5F;

            GL11.glPushMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (threeDimensional) {
                GL11.glTranslated(x + 0.5D + xOffset,
                        y + 0.27D + 0.03D * (index + 1), z + 0.5D + zOffset);
                GL11.glRotatef(facingRotation, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(0.8F, 0.8F, 0.8F);
            } else {
                GL11.glTranslated(x + 0.5D + xOffset,
                        y + 0.08D + 0.03D * (index + 1), z + 0.5D + zOffset);
                GL11.glRotatef(facingRotation, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glScalef(0.6F, 0.6F, 0.6F);
            }
            JsonModelRenderContext.push(JsonModelDisplayContext.FIXED);
            try {
                if (!threeDimensional) {
                    JsonBlockModel flatModel = itemModel
                            .filter(JsonBlockModel::isGeneratedItem)
                            .orElse(LEGACY_GENERATED_ITEM_MODEL);
                    JsonBlockModelRenderer.renderItem(flatModel, display,
                            minecraft.thePlayer.getItemIcon(display, 0), JsonModelDisplayContext.FIXED);
                    if (display.getItem().requiresMultipleRenderPasses()) {
                        JsonBlockModelRenderer.renderItem(flatModel, display,
                                minecraft.thePlayer.getItemIcon(display, 1), JsonModelDisplayContext.FIXED);
                    }
                } else {
                    if (itemModel.isEmpty()) {
                        // Vanilla block/block FIXED display transform. Legacy RenderBlocks
                        // already centers the geometry, but does not apply this scale.
                        GL11.glScalef(0.5F, 0.5F, 0.5F);
                    }
                    RenderManager.instance.itemRenderer.renderItem(minecraft.thePlayer, display, 0);
                    if (display.getItem().requiresMultipleRenderPasses()) {
                        RenderManager.instance.itemRenderer.renderItem(minecraft.thePlayer, display, 1);
                    }
                }
            } finally {
                JsonModelRenderContext.pop();
                GL11.glPopMatrix();
            }
        }
    }

    private void renderCarvedTool(TileEntityCuttingBoard board, ItemStack stack, double x, double y, double z, Minecraft minecraft) {
        ItemStack display = stack.copy();
        display.stackSize = 1;
        float facingRotation = -90.0F * (board.getBlockMetadata() & 3) + 180.0F;
        float toolRotation = display.getItem() instanceof ItemPickaxe || display.getItem() instanceof ItemHoe
                ? 225.0F : 180.0F;
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslated(x + 0.5D, y + 0.23D, z + 0.5D);
        GL11.glRotatef(facingRotation, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(toolRotation, 0.0F, 0.0F, 1.0F);
        GL11.glScalef(0.6F, 0.6F, 0.6F);
        JsonModelRenderContext.push(JsonModelDisplayContext.FIXED);
        try {
            RenderManager.instance.itemRenderer.renderItem(minecraft.thePlayer, display, 0);
            if (display.getItem().requiresMultipleRenderPasses()) {
                RenderManager.instance.itemRenderer.renderItem(minecraft.thePlayer, display, 1);
            }
        } finally {
            JsonModelRenderContext.pop();
            GL11.glPopMatrix();
        }
    }

    private static int getModelCount(ItemStack stack) {
        if (stack.stackSize <= 1) return 1;
        return 1 + (int) Math.ceil((double) stack.stackSize / stack.getMaxStackSize() * 4.0D);
    }

    private void renderStoveItems(TileEntityStove stove, double x, double y, double z) {
        double[] xOffsets = {0.30D, 0.0D, -0.30D, 0.30D, 0.0D, -0.30D};
        double[] zOffsets = {0.20D, 0.20D, 0.20D, -0.20D, -0.20D, -0.20D};
        int facing = stove.getBlockMetadata() & 3;
        for (int slot = 0; slot < TileEntityStove.SLOT_COUNT; slot++) {
            double offsetX = xOffsets[slot];
            double offsetZ = zOffsets[slot];
            if (facing == 1) {
                double swap = offsetX; offsetX = -offsetZ; offsetZ = swap;
            } else if (facing == 2) {
                offsetX = -offsetX; offsetZ = -offsetZ;
            } else if (facing == 3) {
                double swap = offsetX; offsetX = offsetZ; offsetZ = -swap;
            }
            renderStack(stove, stove.getStored(slot), x + 0.5D + offsetX, y + 1.03D,
                    z + 0.5D + offsetZ, 0.36F);
        }
    }

    private void renderStack(TileEntity tile, ItemStack stack, double x, double y, double z, float scale) {
        if (stack == null || stack.getItem() == null) return;

        if (renderedItem == null) {
            renderedItem = new EntityItem(tile.getWorldObj());
            renderedItem.hoverStart = 0.0F;
        } else {
            renderedItem.setWorld(tile.getWorldObj());
        }
        ItemStack display = stack.copy();
        display.stackSize = 1;
        renderedItem.setEntityItemStack(display);

        boolean blockModel = display.getItem() instanceof ItemBlock blockItem
                && RenderBlocks.renderItemIn3d(blockItem.getBlock().getRenderType());
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glTranslated(x, y + (blockModel ? 0.12D : 0.0D), z);
        if (!blockModel) {
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        }
        GL11.glScalef(scale, scale, scale);
        RenderItem.renderInFrame = true;
        RenderManager.instance.renderEntityWithPosYaw(renderedItem, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F);
        RenderItem.renderInFrame = false;
        GL11.glPopMatrix();
    }
}
