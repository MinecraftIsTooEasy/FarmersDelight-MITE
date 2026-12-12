package vectorwing.farmersdelight.sound;

import net.minecraft.Block;
import net.minecraft.StepSound;
import vectorwing.farmersdelight.client.FDSounds;

public final class FDBlockSounds {

    public static final StepSound WOOD = new ModernStepSound(
            Block.soundWoodFootstep.getBreakSound(),
            FDSounds.WOOD_STEP.toString(),
            Block.soundWoodFootstep.getPlaceSound(),
            1.0F, 1.0F);

    public static final StepSound LANTERN = new ModernStepSound(
            FDSounds.LANTERN_BREAK.toString(),
            FDSounds.LANTERN_STEP.toString(),
            FDSounds.LANTERN_PLACE.toString(),
            1.0F, 1.0F, 1.0F,
            1.0F, 1.0F, 1.1F, 1.1F);

    public static final StepSound CROP = new ModernStepSound(
            FDSounds.CROP_BREAK.toString(),
            Block.soundGrassFootstep.getStepSound(),
            FDSounds.CROP_PLACE.toString(),
            // MITE averages placement/break volume with 1.0; these values yield modern 0.9/0.45.
            0.8F, 1.0F, -0.1F,
            1.0F, 1.0F, 1.0F, 1.2F);

    public static final StepSound HANGING_SIGN = new ModernStepSound(
            FDSounds.HANGING_SIGN_BREAK.toString(),
            FDSounds.HANGING_SIGN_STEP.toString(),
            FDSounds.HANGING_SIGN_PLACE.toString(),
            1.0F, 1.0F);
}
