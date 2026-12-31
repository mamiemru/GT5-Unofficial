package gregtech.common.tileentities.machines.radiant;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.Map;

import net.minecraftforge.common.util.ForgeDirection;

import org.junit.jupiter.api.Test;

import gregtech.common.tileentities.machines.radiant.RadiantConduitPath.Status;

class RadiantConduitPathTest {

    private static final int RED = 1;
    private static final int BLUE = 4;

    /** The line always starts from a hatch at the origin facing east. */
    private static class TestGrid implements RadiantConduitPath.Grid {

        private final Map<String, Integer> conduits = new HashMap<>();
        private final Map<String, ForgeDirection> ends = new HashMap<>();

        private static String key(int x, int y, int z) {
            return x + "," + y + "," + z;
        }

        TestGrid conduit(int x, int y, int z, int color) {
            conduits.put(key(x, y, z), color);
            return this;
        }

        TestGrid end(int x, int y, int z, ForgeDirection front) {
            ends.put(key(x, y, z), front);
            return this;
        }

        TestGrid line(int length, int color) {
            for (int x = 1; x <= length; x++) conduit(x, 0, 0, color);
            return this;
        }

        @Override
        public int getColor(int x, int y, int z) {
            return conduits.getOrDefault(key(x, y, z), RadiantConduitPath.NO_COLOR);
        }

        @Override
        public boolean isEnd(int x, int y, int z, ForgeDirection side) {
            return ends.get(key(x, y, z)) == side;
        }

        RadiantConduitPath.Result trace() {
            end(0, 0, 0, ForgeDirection.EAST);
            return RadiantConduitPath.trace(this, 0, 0, 0, ForgeDirection.EAST);
        }

        Status status() {
            return trace().status();
        }
    }

    @Test
    void straightLineConnects() {
        final RadiantConduitPath.Result result = new TestGrid().line(3, RED)
            .end(4, 0, 0, ForgeDirection.WEST)
            .trace();
        assertEquals(new RadiantConduitPath.Result(Status.CONNECTED, 4, 0, 0), result);
    }

    @Test
    void lineCanTurn() {
        assertEquals(
            Status.CONNECTED,
            new TestGrid().line(2, RED)
                .conduit(2, 1, 0, RED)
                .conduit(2, 1, 1, RED)
                .end(2, 1, 2, ForgeDirection.NORTH)
                .status());
    }

    @Test
    void hatchOnlyConnectsThroughItsFront() {
        assertEquals(
            Status.NOT_CONNECTED,
            new TestGrid().line(3, RED)
                .end(4, 0, 0, ForgeDirection.UP)
                .status());
    }

    @Test
    void sixtyFourConduitsIsTheLimit() {
        assertEquals(
            Status.CONNECTED,
            new TestGrid().line(64, RED)
                .end(65, 0, 0, ForgeDirection.WEST)
                .status());
        assertEquals(
            Status.TOO_FAR,
            new TestGrid().line(65, RED)
                .end(66, 0, 0, ForgeDirection.WEST)
                .status());
    }

    @Test
    void missingConduitOrOtherColorCutsTheLine() {
        assertEquals(Status.NOT_CONNECTED, new TestGrid().status());
        assertEquals(
            Status.NOT_CONNECTED,
            new TestGrid().line(3, RED)
                .status());
        assertEquals(
            Status.NOT_CONNECTED,
            new TestGrid().line(3, RED)
                .conduit(2, 0, 0, BLUE)
                .end(4, 0, 0, ForgeDirection.WEST)
                .status());
    }

    @Test
    void branchCutsTheLine() {
        assertEquals(
            Status.NOT_CONNECTED,
            new TestGrid().line(3, RED)
                .conduit(2, 1, 0, RED)
                .end(4, 0, 0, ForgeDirection.WEST)
                .status());
    }

    @Test
    void neighboringLineOfAnotherColorIsIgnored() {
        final TestGrid grid = new TestGrid().line(3, RED)
            .end(4, 0, 0, ForgeDirection.WEST);
        for (int x = 1; x <= 3; x++) grid.conduit(x, 1, 0, BLUE);
        assertEquals(Status.CONNECTED, grid.status());
    }

    @Test
    void ringEnds() {
        assertEquals(
            Status.NOT_CONNECTED,
            new TestGrid().line(2, RED)
                .conduit(1, 1, 0, RED)
                .conduit(2, 1, 0, RED)
                .status());
    }
}
