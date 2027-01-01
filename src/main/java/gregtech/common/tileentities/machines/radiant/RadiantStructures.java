package gregtech.common.tileentities.machines.radiant;

import static com.gtnewhorizon.structurelib.structure.StructureUtility.lazy;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlocksTiered;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofChain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.annotation.Nullable;

import net.minecraftforge.common.util.ForgeDirection;

import org.apache.commons.lang3.tuple.Pair;

import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.ITierConverter;

import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.structure.error.TranslatableText;
import gregtech.api.util.GTUtility;

final class RadiantStructures {

    private RadiantStructures() {}

    /** Blocks that set the tier of a multiblock, which all have to be the same. */
    static <T> IStructureElement<T> ofTiered(ITierConverter<RadiantTier> converter,
        Function<RadiantTier, Casings> casing, BiConsumer<T, RadiantTier> setter, Function<T, RadiantTier> getter) {
        // the blocks may not exist yet when the structure is defined
        return lazy(
            () -> ofBlocksTiered(
                converter,
                Arrays.stream(RadiantTier.values())
                    .map(casing)
                    .map(block -> Pair.of(block.getBlock(), block.getBlockMeta()))
                    .collect(Collectors.toList()),
                null,
                setter,
                getter));
    }

    /** Coils of any tier, which can be mixed. */
    static <T> IStructureElement<T> ofAnyCoil() {
        final List<IStructureElement<T>> coils = new ArrayList<>();
        for (RadiantTier tier : RadiantTier.values()) coils.add(tier.coil.asElement());
        return ofChain(coils);
    }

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

    /** @return null if every hatch is of the voltage tier of the multiblock, neither lower nor higher */
    @Nullable
    static StructureError checkEnergyTier(Iterable<? extends MTEHatch> energyHatches, RadiantTier tier) {
        for (MTEHatch hatch : energyHatches) if (GTUtility.getTier(hatch.maxEUInput()) != tier.voltage) {
            return StructureErrors.of(
                "GT5U.gui.text.structure_error.radiant_energy_tier",
                TranslatableText.literal(GTValues.VN[tier.voltage]));
        }
        return null;
    }
}
