package gregtech.loaders.postload.recipes;

import static gregtech.api.recipe.RecipeMaps.RADIANT_BEAMS;
import static gregtech.api.recipe.RecipeMaps.radiantConfluenceRecipes;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Materials;
import gregtech.api.enums.TierEU;
import gregtech.common.tileentities.machines.radiant.RadiantBeams;
import gregtech.common.tileentities.machines.radiant.RadiantDemand;

/** Placeholder recipes to try the machine out, what it makes is yet to be decided. */
public class RadiantConfluenceRecipes implements Runnable {

    @Override
    public void run() {
        // items only
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(Items.iron_ingot, 1))
            .itemOutputs(new ItemStack(Items.gold_ingot, 1))
            .metadata(RADIANT_BEAMS, RadiantBeams.fixed(RadiantDemand.of(6, 1, 5, 2)))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(radiantConfluenceRecipes);

        // fluids only
        GTValues.RA.stdBuilder()
            .fluidInputs(Materials.Water.getFluid(1000))
            .fluidOutputs(Materials.Lava.getFluid(1000))
            .metadata(RADIANT_BEAMS, RadiantBeams.fixed(RadiantDemand.of(3, 1)))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(radiantConfluenceRecipes);

        // both
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(Blocks.sand, 1))
            .itemOutputs(new ItemStack(Blocks.clay, 1))
            .fluidInputs(Materials.Lava.getFluid(1000))
            .fluidOutputs(Materials.Water.getFluid(1000))
            .metadata(RADIANT_BEAMS, RadiantBeams.fixed(RadiantDemand.of(3, 2)))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(radiantConfluenceRecipes);

        // random beam
        GTValues.RA.stdBuilder()
            .itemInputs(new ItemStack(Blocks.cobblestone, 1))
            .itemOutputs(new ItemStack(Blocks.obsidian, 1))
            .metadata(RADIANT_BEAMS, RadiantBeams.withRandom(RadiantDemand.of(3, 2), 6, 7, 13))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(radiantConfluenceRecipes);
    }
}
