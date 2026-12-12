package vectorwing.farmersdelight.block;

public final class RiceRollMedleyBlock extends FeastBlock {

    private static final String[] SERVINGS = {
            "kelp_roll_slice", "kelp_roll_slice", "kelp_roll_slice",
            "salmon_roll", "salmon_roll", "salmon_roll", "cod_roll", "cod_roll"
    };

    public RiceRollMedleyBlock(int id) {
        super(id, "salmon_roll", 8, true);
    }

    @Override
    protected String getServingName(int taken) {
        return SERVINGS[Math.min(taken, SERVINGS.length - 1)];
    }
}
