package gregtech.common.tileentities.machines.radiant;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Collectors;

import org.apache.commons.lang3.ArrayUtils;

/**
 * Beams of a recipe: up to two fixed types, or a single fixed type and a random beam. The random beam is always a
 * single
 * charge, and its radiance fits in a redstone signal.
 */
public final class RadiantBeams {

    public static final int MAX_VARIATIONS = 3;
    public static final int MAX_RANDOM_RADIANCE = 15;

    private final RadiantDemand fixed;
    private final int[] variations;

    private RadiantBeams(RadiantDemand fixed, int[] variations) {
        this.fixed = fixed;
        this.variations = variations;
    }

    public static RadiantBeams fixed(RadiantDemand fixed) {
        return new RadiantBeams(fixed, new int[0]);
    }

    /** @param variations every radiance the random beam can have, all equally likely */
    public static RadiantBeams withRandom(RadiantDemand fixed, int... variations) {
        if (fixed.toArray().length >= RadiantDemand.MAX_CHARGES) {
            throw new IllegalArgumentException("No charge left for the random beam");
        }
        final int[] sorted = Arrays.stream(variations)
            .sorted()
            .distinct()
            .toArray();
        if (sorted.length != variations.length) throw new IllegalArgumentException("Duplicate variation");
        if (sorted.length < 2 || sorted.length > MAX_VARIATIONS) {
            throw new IllegalArgumentException("Invalid amount of variations " + sorted.length);
        }
        if (sorted[0] < 1 || sorted[sorted.length - 1] > MAX_RANDOM_RADIANCE) {
            throw new IllegalArgumentException("Random radiance doesn't fit in a redstone signal");
        }
        return new RadiantBeams(fixed, sorted);
    }

    /** @return radiance of every fixed charge, highest first */
    public int[] getFixedCharges() {
        final int[] charges = fixed.toArray();
        ArrayUtils.reverse(charges);
        return charges;
    }

    /** @return amount of charges for one run of the recipe */
    public int countCharges() {
        return fixed.toArray().length + (hasRandom() ? 1 : 0);
    }

    /** @return amount of chambers needed to be ready for every variation */
    public int countChambers() {
        return fixed.toArray().length + variations.length;
    }

    RadiantDemand getFixed() {
        return fixed;
    }

    public boolean hasRandom() {
        return variations.length > 0;
    }

    /** @return radiance of the random beam for one run of the recipe, 0 if it has none */
    int roll(Random random) {
        return hasRandom() ? variations[random.nextInt(variations.length)] : 0;
    }

    /** @return language independent list of the possible values, like {@code 5/7/9} */
    public String getVariationsText() {
        return Arrays.stream(variations)
            .mapToObj(Integer::toString)
            .collect(Collectors.joining("/"));
    }
}
