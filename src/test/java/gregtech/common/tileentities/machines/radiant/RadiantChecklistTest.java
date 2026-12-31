package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

import gregtech.common.tileentities.machines.radiant.RadiantChecklist.Entry;

class RadiantChecklistTest {

    private static final String NEEDED = RadiantChecklist.encode(RadiantDemand.of(6, 1, 5, 2));

    @Test
    void encodesHighestRadianceFirst() {
        assertEquals("6,5,5", NEEDED);
        assertEquals("", RadiantChecklist.encode(RadiantDemand.ofCharges()));
    }

    @Test
    void missingAndExtraChargesAreTold() {
        final RadiantChecklist checklist = new RadiantChecklist(NEEDED, "7,6,5", 0);
        assertEquals(
            Arrays.asList(new Entry(6, true, false), new Entry(5, true, false), new Entry(5, false, false)),
            checklist.getNeeded());
        assertEquals(Arrays.asList(7), checklist.getExtra());
        assertFalse(checklist.isExact());
    }

    @Test
    void sameChargesAreExact() {
        assertTrue(new RadiantChecklist(NEEDED, "6,5,5", 0).isExact());
        assertFalse(new RadiantChecklist(NEEDED, "", 0).isExact());
        assertFalse(new RadiantChecklist(NEEDED, "6,5,5,5", 0).isExact());
    }

    @Test
    void randomBeamComesLast() {
        assertEquals(
            Arrays.asList(new Entry(3, true, false), new Entry(3, false, false), new Entry(13, true, true)),
            new RadiantChecklist("13,3,3", "13,3", 13).getNeeded());
    }

    @Test
    void nothingInCommon() {
        final RadiantChecklist checklist = new RadiantChecklist("25,25,25,25,13,13", "50,50,50,50,50,38,38,38,38", 0);
        assertEquals(
            6,
            checklist.getNeeded()
                .size());
        assertEquals(
            9,
            checklist.getExtra()
                .size());
        assertFalse(checklist.isExact());
    }
}
