package gregtech.common.tileentities.machines.radiant;

/**
 * Splits the energy of the Radiant Confluence Forge between speed and parallels. Deliveries
 * would become too frequent to automate if recipes were too short, so past that point energy increases parallels
 * instead, as efficiently as an overclock: four times the energy doubles them.
 */
final class RadiantOverclock {

    /** Overclocks never make a recipe shorter than this, in ticks. Comes before the speed bonus of the tier. */
    static final int MIN_DURATION = 100;
    /** Parallels reached before the first overclock. */
    static final int BASE_PARALLEL = 256;

    private RadiantOverclock() {}

    /** @return how many times the duration can be halved */
    static int getMaxOverclocks(int duration) {
        int overclocks = 0;
        while (duration / 2 >= MIN_DURATION) {
            duration /= 2;
            overclocks++;
        }
        return overclocks;
    }

    /**
     * @param power energy available per tick
     * @return parallel limit, which only exceeds the base once every overclock is used
     */
    static int getMaxParallel(int duration, long recipeEUt, long power) {
        // each overclock uses four times the energy
        final long fullyOverclocked = power / Math.max(1, recipeEUt) >> 2 * getMaxOverclocks(duration);
        if (fullyOverclocked <= BASE_PARALLEL) return BASE_PARALLEL;
        return (int) Math.min(Integer.MAX_VALUE, Math.sqrt((double) fullyOverclocked * BASE_PARALLEL));
    }

    /** @return multiplier of the energy used by each parallel, higher past the base */
    static double getEUtModifier(int parallel) {
        return Math.max(1.0, (double) parallel / BASE_PARALLEL);
    }
}
