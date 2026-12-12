package vectorwing.farmersdelight.mixin.accessor;

import net.minecraft.Minecraft;
import net.minecraft.Timer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {

    @Accessor("timer")
    Timer farmersdelight$getTimer();
}
