package gregtech.common.tileentities.machines.radiant;

import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

final class RadiantStructures {

    private RadiantStructures() {}

    /**
     * Checks that no part of an upright multiblock is in an unloaded chunk.
     *
     * @param base   controller, horizontally centered on the front
     * @param radius distance between the controller and the sides
     */
    static boolean isFullyLoaded(IGregTechTileEntity base, int radius, int depth) {
        final ForgeDirection back = base.getBackFacing();
        final int x = base.getXCoord() + back.offsetX * (depth - 1);
        final int z = base.getZCoord() + back.offsetZ * (depth - 1);
        final int marginX = back.offsetX == 0 ? radius : 0;
        final int marginZ = back.offsetZ == 0 ? radius : 0;
        final int y = base.getYCoord();
        return base.getWorld()
            .checkChunksExist(
                Math.min(base.getXCoord(), x) - marginX,
                y,
                Math.min(base.getZCoord(), z) - marginZ,
                Math.max(base.getXCoord(), x) + marginX,
                y,
                Math.max(base.getZCoord(), z) + marginZ);
    }
}
