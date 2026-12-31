package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RadiantChargeTest {

    private static void tick(RadiantCharge charge, int beam, int times) {
        for (int i = 0; i < times; i++) charge.tick(beam);
    }

    @Test
    void stableBeamFillsTheChamber() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, RadiantCharge.FILL_TIME - 1);
        assertEquals(0, charge.getRadiance());
        tick(charge, 14, 1);
        assertEquals(14, charge.getRadiance());
    }

    @Test
    void changingBeamRestartsFilling() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, RadiantCharge.FILL_TIME - 1);
        tick(charge, 13, 1);
        assertEquals(1, charge.getFillPercentage());
        tick(charge, 0, 1);
        assertEquals(0, charge.getFillPercentage());
    }

    @Test
    void fullChamberIgnoresBeams() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, RadiantCharge.FILL_TIME);
        tick(charge, 80, 2 * RadiantCharge.FILL_TIME);
        assertEquals(14, charge.getRadiance());
        charge.clear();
        assertEquals(0, charge.getRadiance());
        tick(charge, 80, RadiantCharge.FILL_TIME);
        assertEquals(80, charge.getRadiance());
    }
}
