package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

class RadiantBeamsTest {

    private static final RadiantDemand FIXED = RadiantDemand.of(40, 4);

    @Test
    void everyVariationIsRolled() {
        final RadiantBeams beams = RadiantBeams.withRandom(FIXED, 9, 5, 7);
        final Random random = new Random(0);
        final Set<Integer> rolled = new TreeSet<>();
        for (int i = 0; i < 200; i++) rolled.add(beams.roll(random));
        assertEquals("[5, 7, 9]", rolled.toString());
        assertEquals("5/7/9", beams.getVariationsText());
    }

    @Test
    void fixedRecipeRollsNothing() {
        assertEquals(
            0,
            RadiantBeams.fixed(FIXED)
                .roll(new Random(0)));
    }

    @Test
    void everyVariationNeedsItsOwnChamber() {
        final RadiantBeams beams = RadiantBeams.withRandom(FIXED, 5, 7, 9);
        assertEquals(5, beams.countCharges());
        assertEquals(7, beams.countChambers());
    }

    @Test
    void twoFixedTypesCanHaveARandomBeam() {
        final RadiantBeams beams = RadiantBeams.withRandom(RadiantDemand.of(48, 2, 39, 2), 3, 9, 15);
        assertEquals(5, beams.countCharges());
        assertEquals(7, beams.countChambers());
    }

    @Test
    void randomBeamAddsOneCharge() {
        assertEquals(RadiantDemand.ofCharges(40, 40, 40, 40, 7), FIXED.plusCharge(7));
        assertEquals(
            RadiantDemand.ofCharges(5, 5),
            RadiantDemand.of(5, 1)
                .plusCharge(5));
    }

    @Test
    void recipesAreLimited() {
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(FIXED, 5));
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(FIXED, 5, 5));
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(FIXED, 1, 2, 3, 4));
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(FIXED, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(FIXED, 15, 16));
        assertThrows(IllegalArgumentException.class, () -> RadiantBeams.withRandom(RadiantDemand.of(6, 4, 5, 2), 1, 2));
    }
}
