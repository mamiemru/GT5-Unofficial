package gregtech.common.tileentities.machines.radiant;

import java.util.Arrays;
import java.util.stream.IntStream;

/**
 * Charges needed by a recipe, or delivered to it. Only the radiance and the amount of charges matter, not their order.
 */
public final class RadiantDemand {

    public static final int MAX_RADIANCE = 50;
    public static final int MAX_AMOUNT = 4;
    /** Maximum amount of charges of a recipe, including the random one */
    public static final int MAX_CHARGES = 6;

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
        if (amountA + amountB > MAX_CHARGES) throw new IllegalArgumentException("Too many charges");
        return new RadiantDemand(
            IntStream.concat(Arrays.stream(repeat(radianceA, amountA)), Arrays.stream(repeat(radianceB, amountB)))
                .toArray());
    }

    /** Recipe asking for one charge of each radiance, which can be repeated. */
    public static RadiantDemand ofEach(int... radiances) {
        if (radiances.length < 1 || radiances.length > MAX_CHARGES) {
            throw new IllegalArgumentException("Invalid amount of charges " + radiances.length);
        }
        for (int radiance : radiances) {
            final int amount = (int) Arrays.stream(radiances)
                .filter(other -> other == radiance)
                .count();
            checkLimits(radiance, amount);
        }
        return new RadiantDemand(radiances.clone());
    }

    private static int[] repeat(int radiance, int amount) {
        checkLimits(radiance, amount);
        final int[] charges = new int[amount];
        Arrays.fill(charges, radiance);
        return charges;
    }

    private static void checkLimits(int radiance, int amount) {
        if (radiance < 1 || radiance > MAX_RADIANCE) throw new IllegalArgumentException("Invalid radiance " + radiance);
        if (amount < 1 || amount > MAX_AMOUNT) throw new IllegalArgumentException("Invalid amount " + amount);
    }

    /** Any set of charges, without the limits that apply to recipes. */
    static RadiantDemand ofCharges(int... charges) {
        return new RadiantDemand(charges.clone());
    }

    /** @return these charges and another one */
    RadiantDemand plusCharge(int radiance) {
        final int[] result = Arrays.copyOf(charges, charges.length + 1);
        result[charges.length] = radiance;
        return new RadiantDemand(result);
    }

    int[] toArray() {
        return charges.clone();
    }

    @Override
    public String toString() {
        return Arrays.toString(charges);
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
