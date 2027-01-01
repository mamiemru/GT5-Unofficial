package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RadiantDemandTest {

    /** Example of the spec: one charge of 6 and two of 5. */
    private static final RadiantDemand DEMAND = RadiantDemand.of(6, 1, 5, 2);

    @Test
    void orderOfChargesDoesNotMatter() {
        assertEquals(DEMAND, RadiantDemand.ofCharges(6, 5, 5));
        assertEquals(DEMAND, RadiantDemand.ofCharges(5, 6, 5));
        assertEquals(DEMAND, RadiantDemand.of(5, 2, 6, 1));
    }

    @Test
    void anyDifferenceIsAMismatch() {
        assertNotEquals(DEMAND, RadiantDemand.ofCharges());
        assertNotEquals(DEMAND, RadiantDemand.ofCharges(6, 5));
        assertNotEquals(DEMAND, RadiantDemand.ofCharges(6, 5, 5, 5));
        assertNotEquals(DEMAND, RadiantDemand.ofCharges(6, 5, 7));
        assertNotEquals(DEMAND, RadiantDemand.ofCharges(6, 6, 5));
    }

    @Test
    void survivesSaving() {
        assertEquals(DEMAND, RadiantDemand.ofCharges(DEMAND.toArray()));
    }

    @Test
    void recipesAreLimited() {
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(0, 1));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(51, 1));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(5, 0));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(5, 5));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(5, 1, 5, 1));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.of(5, 4, 6, 3));
    }

    @Test
    void everyChargeCanBeDifferent() {
        assertEquals(RadiantDemand.ofCharges(30, 37, 43, 49), RadiantDemand.ofEach(49, 43, 37, 30));
        assertEquals(RadiantDemand.of(34, 2, 46, 1), RadiantDemand.ofEach(46, 34, 34));
        assertThrows(IllegalArgumentException.class, RadiantDemand::ofEach);
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.ofEach(51));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.ofEach(5, 5, 5, 5, 5));
        assertThrows(IllegalArgumentException.class, () -> RadiantDemand.ofEach(1, 2, 3, 4, 5, 6, 7));
    }
}
