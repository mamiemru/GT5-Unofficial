package gregtech.common.tileentities.machines.radiant;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Charges needed by a recipe, or delivered to it. Only the radiance and the amount of charges matter, not their order.
 */
public final class RadiantDemand {

    public static final int MAX_RADIANCE = 100;
    public static final int MAX_AMOUNT = 4;

    /** Radiance of each charge, sorted */
    private final int[] charges;

    private RadiantDemand(int[] charges) {
        this.charges = charges;
        Arrays.sort(charges);
    }

    /** Recipe asking for a single type of beam. */
    public static RadiantDemand of(int radiance, int amount) {
        return new RadiantDemand(repeat(radiance, amount));
    }

    /** Recipe asking for two types of beam. */
    public static RadiantDemand of(int radianceA, int amountA, int radianceB, int amountB) {
        if (radianceA == radianceB) throw new IllegalArgumentException("Both beams have the same radiance");
        return new RadiantDemand(
            IntStream.concat(Arrays.stream(repeat(radianceA, amountA)), Arrays.stream(repeat(radianceB, amountB)))
                .toArray());
    }

    private static int[] repeat(int radiance, int amount) {
        if (radiance < 1 || radiance > MAX_RADIANCE) throw new IllegalArgumentException("Invalid radiance " + radiance);
        if (amount < 1 || amount > MAX_AMOUNT) throw new IllegalArgumentException("Invalid amount " + amount);
        final int[] charges = new int[amount];
        Arrays.fill(charges, radiance);
        return charges;
    }

    /** Any set of charges, without the limits that apply to recipes. */
    static RadiantDemand ofCharges(int... charges) {
        return new RadiantDemand(charges.clone());
    }

    int[] toArray() {
        return charges.clone();
    }

    /** @return amount of charges by radiance, highest radiance first */
    public Map<Integer, Integer> getAmounts() {
        final Map<Integer, Integer> amounts = new TreeMap<>(Collections.reverseOrder());
        for (int charge : charges) amounts.merge(charge, 1, Integer::sum);
        return amounts;
    }

    /** @return language independent description, like {@code 60 ×4, 5 ×1} */
    @Override
    public String toString() {
        return getAmounts().entrySet()
            .stream()
            .map(entry -> entry.getKey() + " ×" + entry.getValue())
            .collect(Collectors.joining(", "));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RadiantDemand demand && Arrays.equals(charges, demand.charges);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(charges);
    }
}
