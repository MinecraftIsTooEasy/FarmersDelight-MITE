package vectorwing.farmersdelight.client.renderer;

import net.minecraft.ModelBase;
import net.minecraft.ModelRenderer;

final class HangingCanvasSignModel extends ModelBase {

    private static final float PIXEL = 0.0625F;

    private final ModelRenderer board;
    private final ModelRenderer plank;
    private final ModelRenderer chainLeftFront;
    private final ModelRenderer chainLeftBack;
    private final ModelRenderer chainRightFront;
    private final ModelRenderer chainRightBack;

    HangingCanvasSignModel() {
        textureWidth = 64;
        textureHeight = 32;

        board = part(0, 12, -7.0F, 0.0F, -1.0F, 14, 10, 2);
        plank = part(0, 0, -8.0F, -6.0F, -2.0F, 16, 2, 4);
        chainLeftFront = chain(0, 6, -5.0F, -(float) Math.PI / 4.0F);
        chainLeftBack = chain(6, 6, -5.0F, (float) Math.PI / 4.0F);
        chainRightFront = chain(0, 6, 5.0F, -(float) Math.PI / 4.0F);
        chainRightBack = chain(6, 6, 5.0F, (float) Math.PI / 4.0F);
    }

    void render(boolean wall) {
        board.render(PIXEL);
        if (wall) plank.render(PIXEL);
        chainLeftFront.render(PIXEL);
        chainLeftBack.render(PIXEL);
        chainRightFront.render(PIXEL);
        chainRightBack.render(PIXEL);
    }

    private ModelRenderer part(int u, int v, float x, float y, float z, int width, int height, int depth) {
        ModelRenderer part = new ModelRenderer(this, u, v);
        part.addBox(x, y, z, width, height, depth, 0.0F);
        return part;
    }

    private ModelRenderer chain(int u, int v, float x, float rotationY) {
        ModelRenderer chain = part(u, v, -1.5F, 0.0F, 0.0F, 3, 6, 0);
        chain.setRotationPoint(x, -6.0F, 0.0F);
        chain.rotateAngleY = rotationY;
        return chain;
    }
}
