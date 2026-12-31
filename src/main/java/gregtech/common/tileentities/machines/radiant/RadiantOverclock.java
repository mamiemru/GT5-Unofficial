package gregtech.common.tileentities.machines.radiant;

/**
 * Splits the energy of the Radiant Confluence Forge between speed and parallels. Going faster than chambers can fill
 * up would be pointless, so past that point energy increases parallels instead.
 */
final class RadiantOverclock {

    /** Overclocks never make a recipe shorter than this, in ticks. */
    static final int MIN_DURATION = RadiantCharge.FILL_TIME;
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
        return (int) Math.min(Integer.MAX_VALUE, Math.max(BASE_PARALLEL, fullyOverclocked));
    }
}
