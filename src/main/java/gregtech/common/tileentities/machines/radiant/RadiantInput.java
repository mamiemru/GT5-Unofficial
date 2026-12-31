package gregtech.common.tileentities.machines.radiant;

/** Holds the beam hitting one side of a machine. It disappears on its own once it is no longer refreshed. */
final class RadiantInput {

    /** Age in ticks at which the beam is considered gone. Leaves room for machines ticking in any order. */
    private static final int TIMEOUT = 2;

    private RadiantSignal signal;
    private long lastUpdate;

    void set(RadiantSignal newSignal, long time) {
        signal = newSignal;
        lastUpdate = time;
    }

    void clear() {
        signal = null;
    }

    /** @return the current beam, or null */
    RadiantSignal get(long time) {
        final long age = time - lastUpdate;
        // the age is negative if the world time was set back
        if (age < 0 || age > TIMEOUT) signal = null;
        return signal;
    }
}
