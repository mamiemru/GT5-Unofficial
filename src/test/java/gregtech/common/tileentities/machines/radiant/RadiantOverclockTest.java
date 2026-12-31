package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RadiantOverclockTest {

    private static final int DURATION = 400;
    private static final long EUT = 491_520;

    @Test
    void recipesStopAtFiveSeconds() {
        assertEquals(2, RadiantOverclock.getMaxOverclocks(DURATION));
        assertEquals(1, RadiantOverclock.getMaxOverclocks(399));
        assertEquals(1, RadiantOverclock.getMaxOverclocks(200));
        assertEquals(0, RadiantOverclock.getMaxOverclocks(199));
        assertEquals(0, RadiantOverclock.getMaxOverclocks(20));
    }

    @Test
    void energyGoesToSpeedBeforeExtraParallels() {
        // 256 parallels at full speed need 16 times the energy
        assertEquals(256, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT));
        assertEquals(256, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT * 256));
        assertEquals(256, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT * 256 * 16));
        assertEquals(512, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT * 512 * 16));
    }

    @Test
    void parallelsDoNotOverflow() {
        assertEquals(Integer.MAX_VALUE, RadiantOverclock.getMaxParallel(DURATION, 1, Long.MAX_VALUE));
    }
}
