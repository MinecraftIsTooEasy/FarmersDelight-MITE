package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.client.renderer.SkilletArmPoseContext;
import net.minecraft.AbstractClientPlayer;
import net.minecraft.RenderPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderPlayer.class)
public abstract class SkilletRenderPlayerMixin {

    @Inject(method = "func_130009_a", at = @At("HEAD"))
    private void farmersdelight$beginSkilletArmPose(AbstractClientPlayer player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        SkilletArmPoseContext.push(player, partialTicks);
    }

    @Inject(method = "func_130009_a", at = @At("RETURN"))
    private void farmersdelight$endSkilletArmPose(AbstractClientPlayer player, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        SkilletArmPoseContext.pop();
    }
}
