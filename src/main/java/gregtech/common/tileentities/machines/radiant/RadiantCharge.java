package gregtech.common.tileentities.machines.radiant;

import net.minecraft.nbt.NBTTagCompound;

/** Content of a containment chamber: either empty, filling up from a stable beam, or holding exactly one charge. */
final class RadiantCharge {

    private int radiance;
    private int fillRadiance;
    private int fillTicks;

    /**
     * @param beam     radiance of the beam entering the chamber, 0 if there is none
     * @param fillTime how long the beam has to stay the same, in ticks
     */
    void tick(int beam, int fillTime) {
        if (radiance > 0) return;
        if (beam != fillRadiance) {
            fillRadiance = beam;
            fillTicks = 0;
        }
        if (beam <= 0) return;
        if (++fillTicks >= fillTime) {
            clear();
            radiance = beam;
        }
    }

    void clear() {
        radiance = 0;
        fillRadiance = 0;
        fillTicks = 0;
    }

    /** @return radiance of the stored charge, 0 if there is none */
    int getRadiance() {
        return radiance;
    }

    int getFillPercentage(int fillTime) {
        return radiance > 0 ? 100 : Math.min(100, fillTicks * 100 / fillTime);
    }

    void save(NBTTagCompound nbt) {
        nbt.setInteger("charge", radiance);
        nbt.setInteger("fillRadiance", fillRadiance);
        nbt.setInteger("fillTicks", fillTicks);
    }

    void load(NBTTagCompound nbt) {
        radiance = nbt.getInteger("charge");
        fillRadiance = nbt.getInteger("fillRadiance");
        fillTicks = nbt.getInteger("fillTicks");
    }
}
