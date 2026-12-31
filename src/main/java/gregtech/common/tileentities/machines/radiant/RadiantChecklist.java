package gregtech.common.tileentities.machines.radiant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Compares needed charges with available ones, one entry per charge, to show them to the player. */
public final class RadiantChecklist {

    /** @param random whether this is the random beam of the recipe */
    public record Entry(int radiance, boolean ready, boolean random) {}

    private final List<Entry> needed = new ArrayList<>();
    private final List<Integer> extra;

    /**
     * @param neededCharges    charges as written by {@link #encode}
     * @param availableCharges charges as written by {@link #encode}
     * @param randomRadiance   radiance of the random beam among the needed ones, 0 if there is none
     */
    public RadiantChecklist(String neededCharges, String availableCharges, int randomRadiance) {
        final List<Integer> remaining = decode(availableCharges);
        final List<Integer> fixed = decode(neededCharges);
        // compared as an object, otherwise it would be used as an index
        final boolean hasRandom = randomRadiance > 0 && fixed.remove(Integer.valueOf(randomRadiance));
        for (Integer radiance : fixed) addNeeded(radiance, remaining, false);
        if (hasRandom) addNeeded(randomRadiance, remaining, true);
        extra = remaining;
    }

    private void addNeeded(Integer radiance, List<Integer> remaining, boolean random) {
        needed.add(new Entry(radiance, remaining.remove(radiance), random));
    }

    /** @return needed charges with the highest radiance first, then the random one */
    public List<Entry> getNeeded() {
        return needed;
    }

    /** @return radiance of the available charges that aren't needed, highest first */
    public List<Integer> getExtra() {
        return extra;
    }

    public boolean isExact() {
        return extra.isEmpty() && needed.stream()
            .allMatch(Entry::ready);
    }

    /** @return the charges with the highest radiance first, in a form that can be sent to the client */
    static String encode(RadiantDemand charges) {
        final StringBuilder result = new StringBuilder();
        for (int charge : charges.toArray()) {
            result.insert(0, result.length() == 0 ? charge : charge + ",");
        }
        return result.toString();
    }

    private static List<Integer> decode(String charges) {
        final List<Integer> result = new ArrayList<>();
        if (charges == null || charges.isEmpty()) return result;
        Arrays.stream(charges.split(","))
            .map(Integer::valueOf)
            .forEach(result::add);
        return result;
    }
}
