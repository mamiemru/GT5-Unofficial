package gregtech.common.tileentities.machines.radiant;

import java.util.Arrays;

/**
 * A free beam as seen by the machine it reaches.
 *
 * @param radiance value of the beam, always positive
 * @param path     packed positions of every machine that contributed to this beam, sorted and without duplicates. A
 *                 machine hit by a beam it already contributed to is part of a loop.
 */
public record RadiantSignal(int radiance, long[] path) {

    /** @return the beam created by a machine that isn't fed by another beam */
    public static RadiantSignal source(int radiance, long position) {
        return new RadiantSignal(radiance, new long[] { position });
    }

    /** @return this beam after leaving the machine at the given position */
    public RadiantSignal relay(long position) {
        return new RadiantSignal(radiance, union(path, new long[] { position }));
    }

    public RadiantSignal withRadiance(int newRadiance) {
        return new RadiantSignal(newRadiance, path);
    }

    /** @return the sum of both beams, capped to the int range */
    public RadiantSignal combine(RadiantSignal other) {
        final long sum = (long) radiance + other.radiance;
        return new RadiantSignal((int) Math.min(sum, Integer.MAX_VALUE), union(path, other.path));
    }

    public boolean passedThrough(long position) {
        return Arrays.binarySearch(path, position) >= 0;
    }

    private static long[] union(long[] a, long[] b) {
        final long[] result = new long[a.length + b.length];
        int i = 0, j = 0, size = 0;
        while (i < a.length || j < b.length) {
            final long next;
            if (j == b.length || (i < a.length && a[i] <= b[j])) {
                next = a[i++];
            } else {
                next = b[j++];
            }
            if (size == 0 || result[size - 1] != next) result[size++] = next;
        }
        return Arrays.copyOf(result, size);
    }
}
