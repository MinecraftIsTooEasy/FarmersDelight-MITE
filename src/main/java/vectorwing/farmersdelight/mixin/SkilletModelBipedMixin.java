package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.client.renderer.SkilletArmPoseContext;
import vectorwing.farmersdelight.item.SkilletItemBlock;
import net.minecraft.Entity;
import net.minecraft.ItemStack;
import net.minecraft.MathHelper;
import net.minecraft.ModelBiped;
import net.minecraft.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public abstract class SkilletModelBipedMixin {

    @Shadow
    public ModelRenderer bipedRightArm;

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void farmersdelight$applySkilletFlipPose(float limbSwing, float limbAmount, float age, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        SkilletArmPoseContext.State state = SkilletArmPoseContext.current();
        if (state == null || state.player() != entity) return;
        ItemStack stack = state.player().getHeldItemStack();
        if (stack == null || !(stack.getItem() instanceof SkilletItemBlock)
                || !stack.hasTagCompound() || !stack.getTagCompound().hasKey("FlipTimeStamp")) return;

        float elapsed = state.player().worldObj.getTotalWorldTime() - stack.getTagCompound().getLong("FlipTimeStamp") + state.partialTicks();
        float animation = MathHelper.clamp_float(elapsed / 12.0F, 0.0F, 1.0F);
        // Original SkilletItemRenderer.ArmPoseTransformer, converted degrees to radians.
        float degrees = -MathHelper.sin(animation * (float) Math.PI * 2.0F) * 15.0F - 20.0F;
        this.bipedRightArm.rotateAngleX = degrees * ((float) Math.PI / 180.0F);
    }
}
