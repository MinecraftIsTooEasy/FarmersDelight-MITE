package vectorwing.farmersdelight.compat;

import com.github.fly6ird.futuremite.blocks.Blocks;
import moddedmite.rustedironcore.api.advancement.Advancements;
import net.minecraft.Block;
import net.minecraft.ItemStack;
import net.minecraft.ResourceLocation;

public class FutureMITEAdvancementCompat {

    public static void init() {
        Advancements.registerItemResolver("minecraft", id -> {
            Block block = switch (new ResourceLocation(id).getResourcePath()) {
                case "campfire" -> Blocks.campfire;
                case "soul_campfire" -> Blocks.soulCampfire;
                case "beetroots" -> Blocks.beetrootCrop;
                case "sweet_berry_bush" -> Blocks.sweetBerryBush;
                case "kelp" -> Blocks.kelp;
                case "chorus_flower" -> Blocks.chorusFlower;
                case "cave_vines" -> Blocks.glowBerryVine;
                default -> null;
            };
            return block == null ? null : new ItemStack(block);
        });
    }
}
