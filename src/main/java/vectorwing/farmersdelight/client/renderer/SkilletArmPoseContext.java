package vectorwing.farmersdelight.client.renderer;

import net.minecraft.EntityPlayer;

public final class SkilletArmPoseContext {

    private static final ThreadLocal<State> ACTIVE = new ThreadLocal<>();

    public static void push(EntityPlayer player, float partialTicks) {
        ACTIVE.set(new State(player, partialTicks));
    }

    public static void pop() {
        ACTIVE.remove();
    }

    public static State current() {
        return ACTIVE.get();
    }

    public record State(EntityPlayer player, float partialTicks) {
    }
}
