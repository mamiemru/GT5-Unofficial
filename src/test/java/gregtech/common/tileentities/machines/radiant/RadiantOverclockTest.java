package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.VoltageIndex;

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
    }

    @Test
    void extraParallelsAreAsEfficientAsOverclocks() {
        assertEquals(512, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT * 256 * 16 * 4));
        assertEquals(1024, RadiantOverclock.getMaxParallel(DURATION, EUT, EUT * 256 * 16 * 16));
        assertEquals(1.0, RadiantOverclock.getEUtModifier(1));
        assertEquals(1.0, RadiantOverclock.getEUtModifier(256));
        assertEquals(4.0, RadiantOverclock.getEUtModifier(1024));
    }

    @Test
    void extraParallelsNeverUseMoreThanAvailable() {
        for (long amperage = 4096; amperage <= 1 << 24; amperage = amperage * 3 / 2) {
            final long power = GTValues.V[VoltageIndex.UXV] * amperage;
            final long eut = GTValues.VP[VoltageIndex.UXV];
            final int parallel = RadiantOverclock.getMaxParallel(DURATION, eut, power);
            assertTrue(eut * parallel * RadiantOverclock.getEUtModifier(parallel) * 16 <= power);
        }
    }

    @Test
    void parallelsDoNotOverflow() {
        assertEquals(Integer.MAX_VALUE, RadiantOverclock.getMaxParallel(DURATION, 1, Long.MAX_VALUE));
    }

    @Test
    void recipesNeedTheirOwnVoltageTier() {
        assertEquals(RadiantTier.UHV, RadiantTier.ofRecipe(EUT));
        assertEquals(RadiantTier.UHV, RadiantTier.ofRecipe(EUT * 4));
        assertEquals(RadiantTier.UEV, RadiantTier.ofRecipe(EUT * 16));
        assertEquals(RadiantTier.UIV, RadiantTier.ofRecipe(EUT * 64));
        assertEquals(RadiantTier.UMV, RadiantTier.ofRecipe(EUT * 256));
        assertEquals(RadiantTier.UXV, RadiantTier.ofRecipe(EUT * 1024));
        assertNull(RadiantTier.ofRecipe(EUT * 4096));
    }

    @Test
    void higherTiersAreFasterAndNeverNeedFewerCharges() {
        for (int i = 1; i < RadiantTier.values().length; i++) {
            final RadiantTier previous = RadiantTier.values()[i - 1];
            final RadiantTier tier = RadiantTier.values()[i];
            assertTrue(tier.fillTime < previous.fillTime);
            assertTrue(tier.durationModifier < previous.durationModifier);
            assertTrue(tier.maxCharges >= previous.maxCharges);
        }
        assertEquals(RadiantDemand.MAX_CHARGES, RadiantTier.UXV.maxCharges);
    }
}
