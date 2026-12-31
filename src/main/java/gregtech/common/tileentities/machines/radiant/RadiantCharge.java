package gregtech.common.tileentities.machines.radiant;

import net.minecraft.nbt.NBTTagCompound;

/** Content of a containment chamber: either empty, filling up from a stable beam, or holding exactly one charge. */
final class RadiantCharge {

    /** How long a beam has to stay the same to fill the chamber, in ticks. */
    static final int FILL_TIME = 100;

    private int radiance;
    private int fillRadiance;
    private int fillTicks;

    /** @param beam radiance of the beam entering the chamber, 0 if there is none */
    void tick(int beam) {
        if (radiance > 0) return;
        if (beam != fillRadiance) {
            fillRadiance = beam;
            fillTicks = 0;
        }
        if (beam <= 0) return;
        if (++fillTicks >= FILL_TIME) {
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

    int getFillPercentage() {
        return radiance > 0 ? 100 : fillTicks * 100 / FILL_TIME;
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
