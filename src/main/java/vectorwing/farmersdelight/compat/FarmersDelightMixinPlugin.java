package vectorwing.farmersdelight.compat;

import net.xiaoyu233.fml.FishModLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class FarmersDelightMixinPlugin implements IMixinConfigPlugin {

    private static final String VANILLA_TAMING_MIXIN = "EntityOcelotVanillaTamingMixin";
    private static final String BEX_COMPAT_MIXIN = "EntityOcelotBEXCompatMixin";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        boolean hasBEX = FishModLoader.hasMod("bex");
        if (mixinClassName.endsWith(VANILLA_TAMING_MIXIN)) {
            return !hasBEX;
        }
        if (mixinClassName.endsWith(BEX_COMPAT_MIXIN)) {
            return hasBEX;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
