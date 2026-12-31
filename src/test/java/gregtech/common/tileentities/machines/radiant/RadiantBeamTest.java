package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import gregtech.api.enums.VoltageIndex;

class RadiantBeamTest {

    @Test
    void emitterRadianceFollowsSpec() {
        assertEquals(3, RadiantBeam.getEmitterRadiance(VoltageIndex.UV));
        assertEquals(7, RadiantBeam.getEmitterRadiance(VoltageIndex.UHV));
        assertEquals(13, RadiantBeam.getEmitterRadiance(VoltageIndex.UEV));
        assertEquals(24, RadiantBeam.getEmitterRadiance(VoltageIndex.UIV));
        assertEquals(45, RadiantBeam.getEmitterRadiance(VoltageIndex.UMV));
        assertEquals(80, RadiantBeam.getEmitterRadiance(VoltageIndex.UXV));
    }

    @Test
    void noEmitterOutsideOfTierRange() {
        assertEquals(0, RadiantBeam.getEmitterRadiance(VoltageIndex.ZPM));
        assertEquals(0, RadiantBeam.getEmitterRadiance(VoltageIndex.MAX));
    }

    @Test
    void beamStopsBeforeObstacle() {
        assertEquals(0, RadiantBeam.trace(distance -> distance == 1));
        assertEquals(4, RadiantBeam.trace(distance -> distance == 5));
    }

    @Test
    void beamIsLimitedInLength() {
        assertEquals(RadiantBeam.MAX_LENGTH, RadiantBeam.trace(distance -> false));
        assertEquals(RadiantBeam.MAX_LENGTH, RadiantBeam.trace(distance -> distance == RadiantBeam.MAX_LENGTH + 1));
    }
}
