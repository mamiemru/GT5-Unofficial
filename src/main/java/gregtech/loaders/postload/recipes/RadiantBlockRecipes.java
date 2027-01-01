package gregtech.loaders.postload.recipes;

import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.material.MaterialsAlloy;

/** Blocks of the radiant multiblocks. Same tier and solder as their Radiant Naquadah Alloy Casing. */
public class RadiantBlockRecipes implements Runnable {

    @Override
    public void run() {
        addRecipe(
            ItemList.Casing_Radiant_Lining,
            ItemList.RadiantNaquadahAlloyCasing.get(1),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Gold, 4),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 4));

        addRecipe(
            ItemList.Casing_Radiant_Coil,
            ItemList.RadiantNaquadahAlloyCasing.get(1),
            ItemList.Casing_Coil_Superconductor.get(2),
            GTOreDictUnificator.get(OrePrefixes.wireGt01, Materials.SuperconductorUV, 8));

        addRecipe(
            ItemList.Casing_Radiant_Frame,
            GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.PrismaticNaquadah, 1),
            GTOreDictUnificator.get(OrePrefixes.frameGt, Materials.NaquadahAlloy, 4),
            GTOreDictUnificator.get(OrePrefixes.stickLong, Materials.NaquadahAlloy, 8));

        addRecipe(
            ItemList.Casing_Radiant_Cavity,
            ItemList.RadiantNaquadahAlloyCasing.get(1),
            GTOreDictUnificator.get(OrePrefixes.plateDense, Materials.Niobium, 4),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 4));

        addRecipe(
            ItemList.Radiant_Glass,
            ItemList.GlassUVResistant.get(4),
            GTOreDictUnificator.get(OrePrefixes.plate, Materials.Gold, 8),
            GTOreDictUnificator.get(OrePrefixes.screw, Materials.PrismaticNaquadah, 4));
    }

    private static void addRecipe(ItemList output, ItemStack... inputs) {
        GTValues.RA.stdBuilder()
            .itemInputs(inputs)
            .itemOutputs(output.get(4))
            .fluidInputs(MaterialsAlloy.INDALLOY_140.getFluidStack(9 * INGOTS))
            .duration(10 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(assemblerRecipes);
    }
}
