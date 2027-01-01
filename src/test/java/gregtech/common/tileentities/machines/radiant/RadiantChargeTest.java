package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RadiantChargeTest {

    private static final int FILL_TIME = 100;

    private static void tick(RadiantCharge charge, int beam, int times) {
        for (int i = 0; i < times; i++) charge.tick(beam, FILL_TIME);
    }

    @Test
    void stableBeamFillsTheChamber() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, FILL_TIME - 1);
        assertEquals(0, charge.getRadiance());
        tick(charge, 14, 1);
        assertEquals(14, charge.getRadiance());
    }

    @Test
    void changingBeamRestartsFilling() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, FILL_TIME - 1);
        tick(charge, 13, 1);
        assertEquals(1, charge.getFillPercentage(FILL_TIME));
        tick(charge, 0, 1);
        assertEquals(0, charge.getFillPercentage(FILL_TIME));
    }

    @Test
    void fullChamberIgnoresBeams() {
        final RadiantCharge charge = new RadiantCharge();
        tick(charge, 14, FILL_TIME);
        tick(charge, 80, 2 * FILL_TIME);
        assertEquals(14, charge.getRadiance());
        charge.clear();
        assertEquals(0, charge.getRadiance());
        tick(charge, 80, FILL_TIME);
        assertEquals(80, charge.getRadiance());
    }
}
