package vectorwing.farmersdelight.client.renderer;

import vectorwing.farmersdelight.block.CanvasSignBlock;
import vectorwing.farmersdelight.block.entity.TileEntityCanvasSign;
import net.minecraft.FontRenderer;
import net.minecraft.ModelSign;
import net.minecraft.ResourceLocation;
import net.minecraft.TileEntity;
import net.minecraft.TileEntitySpecialRenderer;
import org.lwjgl.opengl.GL11;

public final class CanvasSignTextRenderer extends TileEntitySpecialRenderer {

    private final ModelSign model = new ModelSign();
    private final HangingCanvasSignModel hangingModel = new HangingCanvasSignModel();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        if (!(tile instanceof TileEntityCanvasSign sign) || !(tile.getBlockType() instanceof CanvasSignBlock block)) return;

        GL11.glPushMatrix();
        float modelScale = 0.6666667F;
        GL11.glTranslatef((float) x + 0.5F, (float) y + (block.isHangingSign() ? 0.9375F : 0.5F), (float) z + 0.5F);
        if (block.isWallSign()) {
            int metadata = tile.getBlockMetadata();
            float rotation = metadata == 2 ? 180.0F : metadata == 4 ? 90.0F : metadata == 5 ? -90.0F : 0.0F;
            GL11.glRotatef(-rotation, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.3125F, block.isHangingSign() ? 0.0F : -0.4375F);
        } else {
            GL11.glRotatef(-(float) (tile.getBlockMetadata() * 360) / 16.0F, 0.0F, 1.0F, 0.0F);
            if (block.isHangingSign()) GL11.glTranslatef(0.0F, -0.3125F, 0.0F);
        }
        String canvasColor = block.getCanvasColorName();
        String texture = "textures/entity/signs/" + (block.isHangingSign() ? "hanging/" : "")
                + "canvas" + (canvasColor.isEmpty() ? "" : "_" + canvasColor) + ".png";
        bindTexture(new ResourceLocation("farmersdelight", texture));
        GL11.glPushMatrix();
        if (block.isHangingSign()) {
            // HangingSignModel uses entityCutoutNoCull in the original renderer.
            GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
            GL11.glDisable(GL11.GL_CULL_FACE);
            try {
                GL11.glScalef(1.0F, -1.0F, -1.0F);
                hangingModel.render(block.isWallSign());
            } finally {
                GL11.glPopAttrib();
            }
        } else {
            model.signStick.showModel = !block.isWallSign();
            GL11.glScalef(modelScale, -modelScale, -modelScale);
            model.renderSign();
        }
        GL11.glPopMatrix();

        FontRenderer font = getFontRenderer();
        float textScale = block.isHangingSign() ? 0.015625F * 0.8F : 0.016666668F * modelScale;
        // Hanging offsets and 0.8 text scale come directly from HangingCanvasSignRenderer.
        if (block.isHangingSign()) GL11.glTranslatef(0.0F, -0.32F, 0.073F);
        else GL11.glTranslatef(0.0F, 0.5F * modelScale, 0.07F * modelScale);
        GL11.glScalef(textScale, -textScale, textScale);
        GL11.glNormal3f(0.0F, 0.0F, -textScale);
        GL11.glDepthMask(false);
        int color = 0x202020;
        for (int i = 0; i < sign.signText.length; i++) {
            String text = sign.signText[i];
            if (i == sign.lineBeingEdited) text = "> " + text + " <";
            font.drawString(text, -font.getStringWidth(text) / 2,
                    i * 10 - sign.signText.length * 5, color);
        }
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }
}
