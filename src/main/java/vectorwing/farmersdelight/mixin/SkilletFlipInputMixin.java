package vectorwing.farmersdelight.mixin;

import vectorwing.farmersdelight.item.SkilletItemBlock;
import vectorwing.farmersdelight.network.C2SFlipSkilletPacket;
import moddedmite.rustedironcore.network.Network;
import net.minecraft.ItemStack;
import net.minecraft.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class SkilletFlipInputMixin {

    @Inject(method = "runTick", at = @At("HEAD"))
    private void farmersdelight$sendFlipInput(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.thePlayer == null || minecraft.gameSettings == null
                || minecraft.gameSettings.keyBindAttack.pressTime <= 0
                || !minecraft.thePlayer.isUsingItem()) return;
        ItemStack stack = minecraft.thePlayer.getItemInUse();
        if (stack == null || !(stack.getItem() instanceof SkilletItemBlock)
                || !stack.hasTagCompound() || !stack.getTagCompound().hasKey("Cooking")
                || stack.getTagCompound().hasKey("FlipTimeStamp")) return;
        Network.sendToServer(new C2SFlipSkilletPacket());
    }
}
