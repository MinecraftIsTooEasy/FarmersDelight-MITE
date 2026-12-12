package vectorwing.farmersdelight.sound;

import net.minecraft.StepSound;

import java.util.concurrent.ThreadLocalRandom;

public final class ModernStepSound extends StepSound {

    // Legacy StepSound exposes one volume and pitch; modern SoundType stores them per event.
    private final String breakSound;
    private final String stepSound;
    private final String placeSound;
    private final float breakVolume;
    private final float stepVolume;
    private final float placeVolume;
    private final float breakPitch;
    private final float stepPitch;
    private final float placePitch;
    private final float alternatePlacePitch;
    private final ThreadLocal<Float> activeVolume;
    private final ThreadLocal<Float> activePitch;

    public ModernStepSound(String breakSound, String stepSound, String placeSound,
                           float volume, float pitch) {
        this(breakSound, stepSound, placeSound,
                volume, volume, volume, pitch, pitch, pitch, pitch);
    }

    public ModernStepSound(String breakSound, String stepSound, String placeSound,
                           float breakVolume, float stepVolume, float placeVolume,
                           float breakPitch, float stepPitch, float placePitch,
                           float alternatePlacePitch) {
        super("farmersdelight", stepVolume, stepPitch);
        this.breakSound = breakSound;
        this.stepSound = stepSound;
        this.placeSound = placeSound;
        this.breakVolume = breakVolume;
        this.stepVolume = stepVolume;
        this.placeVolume = placeVolume;
        this.breakPitch = breakPitch;
        this.stepPitch = stepPitch;
        this.placePitch = placePitch;
        this.alternatePlacePitch = alternatePlacePitch;
        this.activeVolume = ThreadLocal.withInitial(() -> stepVolume);
        this.activePitch = ThreadLocal.withInitial(() -> stepPitch);
    }

    @Override
    public String getBreakSound() {
        select(breakVolume, breakPitch);
        return breakSound;
    }

    @Override
    public String getStepSound() {
        select(stepVolume, stepPitch);
        return stepSound;
    }

    @Override
    public String getPlaceSound() {
        float pitch = placePitch;
        if (alternatePlacePitch != placePitch && ThreadLocalRandom.current().nextBoolean()) {
            pitch = alternatePlacePitch;
        }
        select(placeVolume, pitch);
        return placeSound;
    }

    @Override
    public float getVolume() {
        return activeVolume.get();
    }

    @Override
    public float getPitch() {
        return activePitch.get();
    }

    private void select(float volume, float pitch) {
        activeVolume.set(volume);
        activePitch.set(pitch);
    }
}
