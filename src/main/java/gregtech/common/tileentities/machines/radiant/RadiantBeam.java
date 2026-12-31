package gregtech.common.tileentities.machines.radiant;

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
