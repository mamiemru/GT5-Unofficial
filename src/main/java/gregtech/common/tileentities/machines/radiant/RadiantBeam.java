package gregtech.common.tileentities.machines.radiant;

import java.util.function.Function;
import java.util.function.IntPredicate;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.enums.VoltageIndex;
import gregtech.api.metatileentity.BaseMetaTileEntity;

/**
 * Rules shared by everything that emits or redirects a free Radiant Beam. See docs/specs/multi-double-faisceau.md.
 */
public final class RadiantBeam {

    /** Maximum amount of blocks a beam crosses before fading out. */
    public static final int MAX_LENGTH = 64;

    public static final int MIN_TIER = VoltageIndex.UV;
    public static final int MAX_TIER = VoltageIndex.UXV;

    private static final int[] EMITTER_RADIANCE = { 3, 7, 13, 24, 45, 80 };

    private RadiantBeam() {}

    /**
     * @return the radiance produced by an emitter of the given voltage tier, 0 if no such emitter exists
     */
    public static int getEmitterRadiance(int tier) {
        if (tier < MIN_TIER || tier > MAX_TIER) return 0;
        return EMITTER_RADIANCE[tier - MIN_TIER];
    }

    /**
     * @param isBlocked tells whether the block at the given distance (starting at 1) stops the beam
     * @return the amount of blocks crossed before the first obstacle, at most {@link #MAX_LENGTH}
     */
    static int trace(IntPredicate isBlocked) {
        for (int distance = 1; distance <= MAX_LENGTH; distance++) {
            if (isBlocked.test(distance)) return distance - 1;
        }
        return MAX_LENGTH;
    }

    /**
     * Follows a beam leaving the block at the given position. Never loads chunks.
     *
     * @return the amount of blocks crossed before the first obstacle, at most {@link #MAX_LENGTH}
     */
    public static int trace(World world, int x, int y, int z, ForgeDirection direction) {
        return trace(
            distance -> isObstacle(
                world,
                x + direction.offsetX * distance,
                y + direction.offsetY * distance,
                z + direction.offsetZ * distance));
    }

    /**
     * @param inputs gives the beam hitting a side, or null
     * @param front  side the mirror sends beams to
     * @return the only beam coming in at a right angle to the front, or null if there is none or more than one
     */
    static RadiantSignal reflect(Function<ForgeDirection, RadiantSignal> inputs, ForgeDirection front) {
        RadiantSignal result = null;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side == front || side == front.getOpposite()) continue;
            final RadiantSignal input = inputs.apply(side);
            if (input == null) continue;
            if (result != null) return null;
            result = input;
        }
        return result;
    }

    /**
     * @param inputs gives the beam hitting a side, or null
     * @param front  side the combiner emits from, never used as input
     * @return the sum of the incoming beams, or null if there is none or more than two
     */
    static RadiantSignal combine(Function<ForgeDirection, RadiantSignal> inputs, ForgeDirection front) {
        RadiantSignal result = null;
        int count = 0;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side == front) continue;
            final RadiantSignal input = inputs.apply(side);
            if (input == null) continue;
            if (++count > 2) return null;
            result = result == null ? input : result.combine(input);
        }
        return result;
    }

    /** @return the radiance leaving the main output of a splitter, rounded up */
    static int getMainHalf(int radiance) {
        return radiance / 2 + radiance % 2;
    }

    /** @return the configured side if it is at a right angle to the front, otherwise a default one */
    static ForgeDirection getSecondarySide(ForgeDirection front, ForgeDirection configured) {
        if (configured != ForgeDirection.UNKNOWN && configured != front && configured != front.getOpposite()) {
            return configured;
        }
        return front.offsetY != 0 ? ForgeDirection.NORTH : front.getRotation(ForgeDirection.UP);
    }

    /** @return the next side, going around the front */
    static ForgeDirection getNextSecondarySide(ForgeDirection front, ForgeDirection current) {
        return current.getRotation(front);
    }

    private static boolean isObstacle(World world, int x, int y, int z) {
        // also covers positions outside the world height
        if (!world.blockExists(x, y, z)) return true;
        if (world.getBlock(x, y, z)
            .isOpaqueCube()) return true;
        // GT machines are full blocks, but don't report themselves as opaque
        final TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof BaseMetaTileEntity;
    }
}
