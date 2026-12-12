package vectorwing.farmersdelight.client.renderer;

import moddedmite.rustedironcore.api.model.BuiltInEntityRenderer;
import moddedmite.rustedironcore.api.model.JsonBlockModel;
import moddedmite.rustedironcore.api.model.JsonBlockModelManager;
import moddedmite.rustedironcore.api.model.JsonModelRenderContext;
import moddedmite.rustedironcore.api.model.JsonModelDisplayContext;
import net.minecraft.EntityLivingBase;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.Minecraft;
import net.minecraft.World;
import org.lwjgl.opengl.GL11;
import vectorwing.farmersdelight.mixin.accessor.MinecraftAccessor;
import vectorwing.farmersdelight.registry.FDBlocks;

/** Ports the original skillet's runtime ingredient and flip rendering. */
public final class SkilletItemRenderer implements BuiltInEntityRenderer {

    private static final float FLIP_TIME = 12.0F;

    @Override
    public void render(ItemStack stack, JsonModelDisplayContext context) {
        this.render(null, stack, context);
    }

    @Override
    public void render(EntityLivingBase entity, ItemStack stack, JsonModelDisplayContext context) {
        ItemStack ingredient = ItemStack.loadItemStackFromNBT(
                stack.getTagCompound().getCompoundTag("Cooking"));
        float animation = getFlipAnimation(stack, entity);

        if (ingredient != null && ingredient.getItem() != null
                && context != JsonModelDisplayContext.GUI) {
            renderIngredient(entity, stack, ingredient, animation);
        }

        GL11.glPushMatrix();
        if (animation != 0.0F && context.isFirstPerson()) {
            GL11.glTranslatef(0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-MathHelper.sin(animation * (float) Math.PI * 2.0F) * 6.0F,
                    1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, -1.0F);
            GL11.glTranslatef(0.0F, 0.0F,
                    -MathHelper.sin(animation * (float) Math.PI) * 0.2F);
        }
        JsonBlockModelManager.INSTANCE.renderBlockAsItemGeometry(FDBlocks.SKILLET, 0, 1.0F);
        GL11.glPopMatrix();
    }

    private static void renderIngredient(EntityLivingBase entity, ItemStack skillet,
                                         ItemStack ingredient, float animation) {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityLivingBase renderEntity = entity != null ? entity : minecraft.thePlayer;
        if (renderEntity == null) {
            return;
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.5F, 0.0625F, 0.5F);
        if (animation != 0.0F) {
            GL11.glTranslatef(0.0F, 0.4F * MathHelper.sin(animation * (float) Math.PI), 0.0F);
            float rotation = skillet.getTagCompound().getBoolean("Flipped")
                    ? animation + 1.0F : animation;
            GL11.glRotatef(180.0F * rotation, 1.0F, 0.0F, 0.0F);
        } else if (skillet.getTagCompound().getBoolean("Flipped")) {
            GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        }
        GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(0.5F, 0.5F, 0.5F);

        JsonModelRenderContext.push(JsonModelDisplayContext.FIXED);
        try {
            minecraft.entityRenderer.itemRenderer.renderItem(renderEntity, ingredient, 0);
        } finally {
            JsonModelRenderContext.pop();
            GL11.glPopMatrix();
        }
    }

    private static float getFlipAnimation(ItemStack stack, EntityLivingBase entity) {
        if (!stack.getTagCompound().hasKey("FlipTimeStamp")) {
            return 0.0F;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        World world = entity != null ? entity.worldObj : minecraft.theWorld;
        if (world == null) {
            return 0.0F;
        }

        long started = stack.getTagCompound().getLong("FlipTimeStamp");
        float partialTicks = minecraft.theWorld == world
                ? ((MinecraftAccessor) (Object) minecraft).farmersdelight$getTimer().renderPartialTicks
                : 0.0F;
        float elapsed = world.getTotalWorldTime() - started + partialTicks;
        return MathHelper.clamp_float(elapsed / FLIP_TIME, 0.0F, 1.0F);
    }
}
