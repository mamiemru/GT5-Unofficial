package gregtech.loaders.postload.recipes;

import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.material.MaterialMisc;
import gtPlusPlus.core.material.MaterialsAlloy;

/** Blocks of the radiant multiblocks. Coils and cavity shells are upgraded from the ones of the previous tier. */
public class RadiantBlockRecipes implements Runnable {

    @Override
    public void run() {
        final FluidStack solder = MaterialsAlloy.INDALLOY_140.getFluidStack(16 * INGOTS);

        addRecipe(
            ItemList.Casing_Radiant_Lining.get(1),
            TierEU.RECIPE_UHV,
            solder,
            ItemList.RadiantNaquadahAlloyCasing.get(1),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Gold, 16),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 2),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 8));

        addRecipe(
            ItemList.Casing_Radiant_Frame.get(1),
            TierEU.RECIPE_UHV,
            solder,
            GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.PrismaticNaquadah, 2),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.NaquadahAlloy, 4),
            GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.NaquadahAlloy, 16));

        addRecipe(
            ItemList.Radiant_Glass.get(1),
            TierEU.RECIPE_UHV,
            solder,
            ItemList.GlassUVResistant.get(4),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Gold, 4),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 8));

        addRecipe(
            ItemList.Casing_Radiant_Coil_UHV.get(2),
            TierEU.RECIPE_UHV,
            solder,
            ItemList.RadiantNaquadahAlloyCasing.get(2),
            ItemList.Casing_Coil_Superconductor.get(4),
            ItemList.Field_Generator_UHV.get(1),
            new Object[] { OrePrefixes.circuit.get(Materials.UHV), 2 },
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 32),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 2));

        addRecipe(
            ItemList.Casing_Radiant_Cavity_UHV.get(2),
            TierEU.RECIPE_UHV,
            solder,
            ItemList.RadiantNaquadahAlloyCasing.get(2),
            ItemList.Sensor_UHV.get(1),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Niobium, 16),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.CosmicNeutronium, 4),
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUHV, 8),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 8));

        addUpgrades(
            TierEU.RECIPE_UEV,
            ItemList.Casing_Radiant_Coil_UHV,
            ItemList.Casing_Radiant_Coil_UEV,
            ItemList.Field_Generator_UEV,
            ItemList.Casing_Radiant_Cavity_UHV,
            ItemList.Casing_Radiant_Cavity_UEV,
            ItemList.Sensor_UEV,
            Materials.UEV,
            Materials.SuperconductorUEV,
            Materials.Infinity);
        addUpgrades(
            TierEU.RECIPE_UIV,
            ItemList.Casing_Radiant_Coil_UEV,
            ItemList.Casing_Radiant_Coil_UIV,
            ItemList.Field_Generator_UIV,
            ItemList.Casing_Radiant_Cavity_UEV,
            ItemList.Casing_Radiant_Cavity_UIV,
            ItemList.Sensor_UIV,
            Materials.UIV,
            Materials.SuperconductorUIV,
            Materials.TranscendentMetal);
        addUpgrades(
            TierEU.RECIPE_UMV,
            ItemList.Casing_Radiant_Coil_UIV,
            ItemList.Casing_Radiant_Coil_UMV,
            ItemList.Field_Generator_UMV,
            ItemList.Casing_Radiant_Cavity_UIV,
            ItemList.Casing_Radiant_Cavity_UMV,
            ItemList.Sensor_UMV,
            Materials.UMV,
            Materials.SuperconductorUMV,
            Materials.SpaceTime);
        addUpgrades(
            TierEU.RECIPE_UXV,
            ItemList.Casing_Radiant_Coil_UMV,
            ItemList.Casing_Radiant_Coil_UXV,
            ItemList.Field_Generator_UXV,
            ItemList.Casing_Radiant_Cavity_UMV,
            ItemList.Casing_Radiant_Cavity_UXV,
            ItemList.Sensor_UXV,
            Materials.UXV,
            Materials.SuperconductorUMV,
            Materials.MHDCSM);
    }

    private static void addUpgrades(long eut, ItemList previousCoil, ItemList coil, ItemList fieldGenerator,
        ItemList previousShell, ItemList shell, ItemList sensor, Materials circuit, Materials superconductor,
        Materials plate) {
        final FluidStack solder = MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack(16 * INGOTS);

        addRecipe(
            coil.get(2),
            eut,
            solder,
            previousCoil.get(2),
            fieldGenerator.get(1),
            new Object[] { OrePrefixes.circuit.get(circuit), 2 },
            GTOreDictUnificator.get(OrePrefixes.wireGt01, superconductor, 32),
            GTOreDictUnificator.get(OrePrefixes.plateDense, plate, 2));

        addRecipe(
            shell.get(2),
            eut,
            solder,
            previousShell.get(2),
            sensor.get(1),
            GTOreDictUnificator.get(OrePrefixes.wireGt01, superconductor, 8),
            GTOreDictUnificator.get(OrePrefixes.plateDense, plate, 4));
    }

    private static void addRecipe(ItemStack output, long eut, FluidStack solder, Object... inputs) {
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .itemOutputs(output)
            .fluidInputs(solder.copy())
            .duration(20 * SECONDS)
            .eut(eut)
            .addTo(assemblerRecipes);
    }
}
