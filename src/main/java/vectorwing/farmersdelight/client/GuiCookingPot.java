package vectorwing.farmersdelight.client;

import vectorwing.farmersdelight.block.entity.TileEntityCookingPot;
import vectorwing.farmersdelight.inventory.ContainerCookingPot;
import net.minecraft.EntityPlayer;
import net.minecraft.GuiContainer;
import net.minecraft.I18n;
import net.minecraft.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class GuiCookingPot extends GuiContainer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("farmersdelight", "textures/gui/cooking_pot.png");

    private final TileEntityCookingPot pot;

    public GuiCookingPot(EntityPlayer player, TileEntityCookingPot pot, ContainerCookingPot container) {
        super(container);
        this.pot = pot;
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = I18n.getString("container.farmersdelight.cooking_pot");
        fontRenderer.drawString(title, 28, 6, 0x404040);
        fontRenderer.drawString(I18n.getString("container.inventory"), 8, ySize - 96 + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        int left = (width - xSize) / 2;
        int top = (height - ySize) / 2;
        drawTexturedModalRect(left, top, 0, 0, xSize, ySize);
        if (pot.isHeated()) drawTexturedModalRect(left + 47, top + 55, 176, 0, 17, 15);
        int progress = pot.getCookProgressScaled(24);
        if (progress > 0) drawTexturedModalRect(left + 89, top + 25, 176, 15, progress + 1, 17);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (isPointInRegion(47, 55, 17, 15, mouseX, mouseY)) {
            String key = pot.isHeated()
                    ? "container.farmersdelight.cooking_pot.heated"
                    : "container.farmersdelight.cooking_pot.not_heated";
            drawCreativeTabHoveringText(I18n.getString(key), mouseX, mouseY);
        }
    }
}
