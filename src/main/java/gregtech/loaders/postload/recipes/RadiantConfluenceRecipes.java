package gregtech.loaders.postload.recipes;

import static gregtech.api.enums.Mods.OpenComputers;
import static gregtech.api.recipe.RecipeMaps.RADIANT_BEAMS;
import static gregtech.api.recipe.RecipeMaps.radiantConfluenceRecipes;
import static gregtech.api.util.GTModHandler.getModItem;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraftforge.fluids.FluidStack;

import goodgenerator.items.GGMaterial;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTOreDictUnificator;
import gregtech.api.util.GTRecipeBuilder;
import gregtech.common.tileentities.machines.radiant.RadiantBeams;
import gregtech.common.tileentities.machines.radiant.RadiantDemand;
import gregtech.common.tileentities.machines.radiant.RadiantTier;
import gtPlusPlus.core.material.MaterialMisc;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import tectech.thing.CustomItemList;

/**
 * Components of optical circuits. Each tier gives more per circuit board, chip or memory than the regular recipes:
 * about
 * 25% at UHV, 50% at UEV, 75% at UIV and 100% at UMV. Higher tiers use higher tier materials, which also
 * tells the recipes apart. UXV has no recipes, its forge runs the others faster.
 * <p>
 * UHV asks for two charges, UEV three, UIV four and UMV six. One of them is random from UIV on, between values that are
 * close to each other at UMV. The recipes of an item never share a radiance, and those of UMV are the longest to make,
 * cheaper with splitters than with combiners alone.
 */
public class RadiantConfluenceRecipes implements Runnable {

    @Override
    public void run() {
        rawOpticalChips();
        containmentHousings();
        perfectedCpus();
        compatibleMemories();
    }

    private static void rawOpticalChips() {
        addRecipe(
            RadiantTier.UEV,
            RadiantBeams.fixed(RadiantDemand.of(16, 2, 10, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(ItemList.Circuit_Silicon_Wafer7.get(8))
                .itemOutputs(
                    ItemList.Circuit_Chip_Optical.get(64),
                    ItemList.Circuit_Chip_Optical.get(64),
                    ItemList.Circuit_Chip_Optical.get(16))
                .fluidInputs(Materials.Grade8PurifiedWater.getFluid(800)));
    }

    private static void containmentHousings() {
        addRecipe(
            RadiantTier.UEV,
            RadiantBeams.fixed(RadiantDemand.of(20, 2, 13, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Board_Optical.get(8),
                    MaterialsAlloy.BOTMIUM.getFoil(8),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.NickelZincFerrite, 8),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.NaquadahAlloy, 8),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.VibrantAlloy, 8),
                    GTOreDictUnificator.get(OrePrefixes.bolt, Materials.Bedrockium, 64))
                .itemOutputs(ItemList.Optical_Cpu_Containment_Housing.get(12)));
        addRecipe(
            RadiantTier.UIV,
            RadiantBeams.withRandom(RadiantDemand.of(28, 2, 16, 1), 3, 10),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Board_Optical.get(16),
                    MaterialsAlloy.BOTMIUM.getFoil(16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.NickelZincFerrite, 16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.NaquadahAlloy, 16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.Infinity, 16),
                    GTOreDictUnificator.get(OrePrefixes.bolt, Materials.CosmicNeutronium, 64))
                .itemOutputs(ItemList.Optical_Cpu_Containment_Housing.get(28)));
        addRecipe(
            RadiantTier.UMV,
            RadiantBeams.withRandom(RadiantDemand.ofEach(47, 44, 40, 36, 24), 11, 12, 14),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Board_Optical.get(16),
                    MaterialsAlloy.BOTMIUM.getFoil(16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.NickelZincFerrite, 16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.CosmicNeutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.foil, Materials.Infinity, 16),
                    GTOreDictUnificator.get(OrePrefixes.bolt, Materials.TranscendentMetal, 32))
                .itemOutputs(ItemList.Optical_Cpu_Containment_Housing.get(32)));
    }

    private static void perfectedCpus() {
        addRecipe(
            RadiantTier.UHV,
            RadiantBeams.fixed(RadiantDemand.of(10, 1, 7, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Chip_Optical.get(4),
                    ItemList.Optical_Cpu_Containment_Housing.get(4),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.InfinityCatalyst, 16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.CosmicNeutronium, 16),
                    GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Draconium, 16),
                    CustomItemList.DATApipe.get(4),
                    GGMaterial.atomicSeparationCatalyst.get(OrePrefixes.screw, 16),
                    GGMaterial.preciousMetalAlloy.get(OrePrefixes.screw, 16))
                .itemOutputs(ItemList.Optically_Perfected_CPU.get(5))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UEV,
            RadiantBeams.fixed(RadiantDemand.of(23, 2, 14, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Chip_Optical.get(8),
                    ItemList.Optical_Cpu_Containment_Housing.get(8),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.SuperconductorUHVBase, 16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.TengamAttuned, 16),
                    GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.DraconiumAwakened, 16),
                    CustomItemList.DATApipe.get(8),
                    GGMaterial.preciousMetalAlloy.get(OrePrefixes.screw, 16),
                    GGMaterial.enrichedNaquadahAlloy.get(OrePrefixes.screw, 16))
                .itemOutputs(ItemList.Optically_Perfected_CPU.get(12))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UIV,
            RadiantBeams.withRandom(RadiantDemand.ofEach(32, 27, 20), 5, 13),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Chip_Optical.get(16),
                    ItemList.Optical_Cpu_Containment_Housing.get(16),
                    MaterialsElements.STANDALONE.CELESTIAL_TUNGSTEN.getScrew(16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.SpaceTime, 16),
                    GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Tritanium, 16),
                    CustomItemList.DATApipe.get(16),
                    GGMaterial.enrichedNaquadahAlloy.get(OrePrefixes.screw, 16),
                    GGMaterial.shirabon.get(OrePrefixes.screw, 16))
                .itemOutputs(ItemList.Optically_Perfected_CPU.get(28))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UMV,
            RadiantBeams.withRandom(RadiantDemand.ofEach(49, 46, 43, 37, 30), 8, 9, 11),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    ItemList.Circuit_Chip_Optical.get(16),
                    ItemList.Optical_Cpu_Containment_Housing.get(16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.TranscendentMetal, 16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.SpaceTime, 16),
                    GTOreDictUnificator.get(OrePrefixes.wireFine, Materials.Tritanium, 32),
                    CustomItemList.DATApipe.get(16),
                    GGMaterial.shirabon.get(OrePrefixes.screw, 16))
                .itemOutputs(ItemList.Optically_Perfected_CPU.get(32))
                .fluidInputs(solder(8)));
    }

    /**
     * The Solar Light Splitters of the regular recipes aren't needed, the beams do their job. Item 39 is Memory (Tier
     * 3.5).
     */
    private static void compatibleMemories() {
        addRecipe(
            RadiantTier.UHV,
            RadiantBeams.fixed(RadiantDemand.of(7, 1, 3, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    getModItem(OpenComputers.ID, "item", 4, 39),
                    ItemList.Circuit_Chip_Optical.get(4),
                    CustomItemList.DATApipe.get(16),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUEV, 16),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.Infinity, 32))
                .itemOutputs(ItemList.Optically_Compatible_Memory.get(10))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UEV,
            RadiantBeams.fixed(RadiantDemand.of(26, 2, 17, 1)),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    getModItem(OpenComputers.ID, "item", 8, 39),
                    ItemList.Circuit_Chip_Optical.get(2),
                    CustomItemList.DATApipe.get(32),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUIV, 8),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.Infinity, 32))
                .itemOutputs(ItemList.Optically_Compatible_Memory.get(24))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UIV,
            RadiantBeams.withRandom(RadiantDemand.ofEach(38, 31, 28), 4, 10),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    getModItem(OpenComputers.ID, "item", 16, 39),
                    ItemList.Circuit_Chip_Optical.get(1),
                    CustomItemList.DATApipe.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUMV, 4),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.Infinity, 32))
                .itemOutputs(ItemList.Optically_Compatible_Memory.get(56))
                .fluidInputs(solder(8)));
        addRecipe(
            RadiantTier.UMV,
            RadiantBeams.withRandom(RadiantDemand.ofEach(46, 42, 34, 34, 21), 12, 13, 15),
            GTValues.RA.stdBuilder()
                .itemInputs(
                    getModItem(OpenComputers.ID, "item", 16, 39),
                    ItemList.Circuit_Chip_Optical.get(1),
                    CustomItemList.DATApipe.get(64),
                    GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUMV, 8),
                    GTOreDictUnificator.get(OrePrefixes.screw, Materials.SpaceTime, 32))
                .itemOutputs(ItemList.Optically_Compatible_Memory.get(64))
                .fluidInputs(solder(8)));
    }

    private static FluidStack solder(int ingots) {
        return MaterialMisc.MUTATED_LIVING_SOLDER.getFluidStack((int) (ingots * INGOTS));
    }

    private static void addRecipe(RadiantTier tier, RadiantBeams beams, GTRecipeBuilder builder) {
        if (beams.countCharges() > tier.maxCharges) throw new IllegalArgumentException("Too many charges for " + tier);
        builder.metadata(RADIANT_BEAMS, beams)
            .duration(20 * SECONDS)
            .eut(GTValues.VP[tier.voltage])
            .addTo(radiantConfluenceRecipes);
    }
}
