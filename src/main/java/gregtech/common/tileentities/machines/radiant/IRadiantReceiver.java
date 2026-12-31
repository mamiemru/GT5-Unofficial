package gregtech.common.tileentities.machines.radiant;

import net.minecraftforge.common.util.ForgeDirection;

/** Implemented by MetaTileEntities that react to a free Radiant Beam hitting them. */
public interface IRadiantReceiver {

    /**
     * Called on the server every tick while the beam is hitting this machine.
     *
     * @param side side hit by the beam
     * @param time total world time
     */
    void receiveRadiantBeam(ForgeDirection side, RadiantSignal signal, long time);
}
