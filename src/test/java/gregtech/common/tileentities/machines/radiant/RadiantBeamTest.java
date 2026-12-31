package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.util.ForgeDirection;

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

    @Test
    void mirrorOnlyAcceptsOneBeamAtARightAngle() {
        final RadiantSignal beam = RadiantSignal.source(5, 1L);
        final Map<ForgeDirection, RadiantSignal> inputs = new EnumMap<>(ForgeDirection.class);
        assertNull(RadiantBeam.reflect(inputs::get, ForgeDirection.NORTH));

        inputs.put(ForgeDirection.SOUTH, beam);
        assertNull(RadiantBeam.reflect(inputs::get, ForgeDirection.NORTH), "straight through");

        inputs.put(ForgeDirection.UP, beam);
        assertSame(beam, RadiantBeam.reflect(inputs::get, ForgeDirection.NORTH));

        inputs.put(ForgeDirection.EAST, beam);
        assertNull(RadiantBeam.reflect(inputs::get, ForgeDirection.NORTH), "two beams");
    }

    @Test
    void signalRemembersItsPath() {
        final RadiantSignal source = RadiantSignal.source(5, 1L);
        final RadiantSignal relayed = source.relay(2L);
        assertEquals(5, relayed.radiance());
        assertTrue(relayed.passedThrough(1L));
        assertTrue(relayed.passedThrough(2L));
        assertFalse(relayed.passedThrough(3L));
        assertFalse(source.passedThrough(2L));
    }

    @Test
    void combinerAddsUpToTwoBeams() {
        final Map<ForgeDirection, RadiantSignal> inputs = new EnumMap<>(ForgeDirection.class);
        inputs.put(ForgeDirection.NORTH, RadiantSignal.source(100, 9L));
        assertNull(RadiantBeam.combine(inputs::get, ForgeDirection.NORTH), "front is not an input");

        inputs.put(ForgeDirection.SOUTH, RadiantSignal.source(3, 1L));
        assertEquals(
            3,
            RadiantBeam.combine(inputs::get, ForgeDirection.NORTH)
                .radiance());

        inputs.put(ForgeDirection.UP, RadiantSignal.source(24, 2L));
        final RadiantSignal sum = RadiantBeam.combine(inputs::get, ForgeDirection.NORTH);
        assertEquals(27, sum.radiance());
        assertArrayEquals(new long[] { 1L, 2L }, sum.path());

        inputs.put(ForgeDirection.EAST, RadiantSignal.source(1, 3L));
        assertNull(RadiantBeam.combine(inputs::get, ForgeDirection.NORTH), "three beams");
    }

    @Test
    void combinedRadianceDoesNotOverflow() {
        final RadiantSignal huge = RadiantSignal.source(Integer.MAX_VALUE, 1L);
        assertEquals(
            Integer.MAX_VALUE,
            huge.combine(huge)
                .radiance());
    }

    @Test
    void pathHasNoDuplicates() {
        final RadiantSignal source = RadiantSignal.source(6, 5L);
        final RadiantSignal combined = source.relay(-3L)
            .combine(source.relay(8L));
        assertArrayEquals(new long[] { -3L, 5L, 8L }, combined.path());
    }

    @Test
    void splitterRoundsMainOutputUp() {
        assertEquals(14, RadiantBeam.getMainHalf(27));
        assertEquals(5, RadiantBeam.getMainHalf(10));
        assertEquals(1, RadiantBeam.getMainHalf(1));
        assertEquals(1 << 30, RadiantBeam.getMainHalf(Integer.MAX_VALUE));
    }

    @Test
    void splitterSecondarySideIsAlwaysAtARightAngle() {
        for (ForgeDirection front : ForgeDirection.VALID_DIRECTIONS) {
            final Set<ForgeDirection> visited = EnumSet.noneOf(ForgeDirection.class);
            ForgeDirection side = RadiantBeam.getSecondarySide(front, front);
            for (int i = 0; i < 4; i++) {
                assertEquals(side, RadiantBeam.getSecondarySide(front, side));
                visited.add(side);
                side = RadiantBeam.getNextSecondarySide(front, side);
            }
            assertEquals(4, visited.size());
            assertFalse(visited.contains(front));
            assertFalse(visited.contains(front.getOpposite()));
        }
    }
}
