package gregtech.common.tileentities.machines.radiant;

import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.common.blocks.BlockRadiantConduit;

/**
 * Follows a line of Radiant Conduits. Conduits have no tile entity and store nothing but their color, so everything is
 * derived from the blocks in the world at the time of the call.
 */
public final class RadiantConduitPath {

    /** Maximum amount of conduits in a line. This also bounds the search. */
    public static final int MAX_LENGTH = 64;
    public static final int NO_COLOR = -1;

    public enum Status {
        CONNECTED,
        TOO_FAR,
        NOT_CONNECTED
    }

    /** The coordinates are only meaningful if connected. */
    public record Result(Status status, int x, int y, int z) {

        private static final Result TOO_FAR = new Result(Status.TOO_FAR, 0, 0, 0);
        private static final Result NOT_CONNECTED = new Result(Status.NOT_CONNECTED, 0, 0, 0);
    }

    /** View of the world, as far as conduits are concerned. */
    interface Grid {

        /** @return color of the conduit, or {@link #NO_COLOR} if there is no colored conduit */
        int getColor(int x, int y, int z);

        /** @return whether there is a hatch that accepts a conduit on the given side */
        boolean isEnd(int x, int y, int z, ForgeDirection side);
    }

    private RadiantConduitPath() {}

    /** Follows the line attached to the front of the hatch at the given position. */
    public static Result trace(IBlockAccess world, int x, int y, int z, ForgeDirection front) {
        return trace(new WorldGrid(world), x, y, z, front);
    }

    static Result trace(Grid grid, int x, int y, int z, ForgeDirection front) {
        ForgeDirection direction = front;
        for (int length = 0;; length++) {
            x += direction.offsetX;
            y += direction.offsetY;
            z += direction.offsetZ;
            if (grid.isEnd(x, y, z, direction.getOpposite())) return new Result(Status.CONNECTED, x, y, z);
            if (grid.getColor(x, y, z) == NO_COLOR) return Result.NOT_CONNECTED;
            if (length == MAX_LENGTH) return Result.TOO_FAR;

            ForgeDirection next = null;
            for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
                if (side == direction.getOpposite() || !connects(grid, x, y, z, side)) continue;
                // lines can't split or merge
                if (next != null) return Result.NOT_CONNECTED;
                next = side;
            }
            if (next == null) return Result.NOT_CONNECTED;
            direction = next;
        }
    }

    /** @return whether the conduit at the given position is attached to whatever is on the given side */
    public static boolean connects(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        return connects(new WorldGrid(world), x, y, z, side);
    }

    private static boolean connects(Grid grid, int x, int y, int z, ForgeDirection side) {
        final int color = grid.getColor(x, y, z);
        if (color == NO_COLOR) return false;
        final int otherX = x + side.offsetX;
        final int otherY = y + side.offsetY;
        final int otherZ = z + side.offsetZ;
        return grid.getColor(otherX, otherY, otherZ) == color || grid.isEnd(otherX, otherY, otherZ, side.getOpposite());
    }

    private record WorldGrid(IBlockAccess world) implements Grid {

        private boolean isLoaded(int x, int y, int z) {
            return !(world instanceof World w) || w.blockExists(x, y, z);
        }

        @Override
        public int getColor(int x, int y, int z) {
            if (!isLoaded(x, y, z)) return NO_COLOR;
            return world.getBlock(x, y, z) instanceof BlockRadiantConduit conduit && conduit.isColored()
                ? world.getBlockMetadata(x, y, z)
                : NO_COLOR;
        }

        @Override
        public boolean isEnd(int x, int y, int z, ForgeDirection side) {
            return isLoaded(x, y, z) && world.getTileEntity(x, y, z) instanceof IGregTechTileEntity tile
                && tile.getMetaTileEntity() instanceof IRadiantConduitEnd
                && tile.getFrontFacing() == side;
        }
    }
}
