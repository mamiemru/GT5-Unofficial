package gregtech.common.tileentities.machines.radiant;

import net.minecraft.block.Block;
import net.minecraft.util.StatCollector;

import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.util.GTUtility;

/** Tier of a radiant multiblock, set by the blocks it is built from. */
public enum RadiantTier {

    UHV(VoltageIndex.UHV, 2, 120, 1.0, Casings.RadiantFocusingCoilUHV, Casings.RadiantCavityShellUHV),
    UEV(VoltageIndex.UEV, 6, 80, 0.85, Casings.RadiantFocusingCoilUEV, Casings.RadiantCavityShellUEV),
    UIV(VoltageIndex.UIV, 6, 60, 0.7, Casings.RadiantFocusingCoilUIV, Casings.RadiantCavityShellUIV),
    UMV(VoltageIndex.UMV, 6, 40, 0.55, Casings.RadiantFocusingCoilUMV, Casings.RadiantCavityShellUMV),
    UXV(VoltageIndex.UXV, 6, 20, 0.35, Casings.RadiantFocusingCoilUXV, Casings.RadiantCavityShellUXV);

    /** Voltage tier of the hardest recipes the forge can run */
    public final int voltage;
    /** Maximum amount of charges of a recipe of this tier, including the random one */
    public final int maxCharges;
    /** How long a beam has to stay the same to fill a chamber, in ticks */
    public final int fillTime;
    /** Multiplier of the duration of every recipe in the forge */
    public final double durationModifier;
    public final Casings coil;
    public final Casings shell;

    RadiantTier(int voltage, int maxCharges, int fillTime, double durationModifier, Casings coil, Casings shell) {
        this.voltage = voltage;
        this.maxCharges = maxCharges;
        this.fillTime = fillTime;
        this.durationModifier = durationModifier;
        this.coil = coil;
        this.shell = shell;
    }

    /** @return lowest tier the forge needs for a recipe, null if none is high enough */
    public static RadiantTier ofRecipe(long eut) {
        final int voltage = GTUtility.getTier(eut);
        for (RadiantTier tier : values()) if (voltage <= tier.voltage) return tier;
        return null;
    }

    /**
     * @param ordinal of a tier, -1 for an unformed multiblock
     * @return localized line for the GUI
     */
    public static String getText(int ordinal) {
        if (ordinal < 0) return "";
        return StatCollector
            .translateToLocalFormatted("GT5U.gui.text.radiant.tier", GTValues.VN[values()[ordinal].voltage]);
    }

    /** @return tier of a coil, null if the block isn't one */
    static RadiantTier ofCoil(Block block, int meta) {
        for (RadiantTier tier : values()) if (tier.coil.getBlock() == block && tier.coil.getBlockMeta() == meta) {
            return tier;
        }
        return null;
    }

    /** @return tier of a cavity shell, null if the block isn't one */
    static RadiantTier ofShell(Block block, int meta) {
        for (RadiantTier tier : values()) if (tier.shell.getBlock() == block && tier.shell.getBlockMeta() == meta) {
            return tier;
        }
        return null;
    }
}
