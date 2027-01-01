package gregtech.api.recipe.maps;

import net.minecraft.util.StatCollector;

import gregtech.api.enums.GTValues;
import gregtech.api.recipe.BasicUIPropertiesBuilder;
import gregtech.api.recipe.NEIRecipePropertiesBuilder;
import gregtech.api.recipe.RecipeMapFrontend;
import gregtech.api.recipe.RecipeMaps;
import gregtech.common.render.RadiantTileRenderer;
import gregtech.common.tileentities.machines.radiant.RadiantBeams;
import gregtech.common.tileentities.machines.radiant.RadiantTier;
import gregtech.nei.RecipeDisplayInfo;

/** Shows one tile per chamber that has to be open to run the recipe. */
public class RadiantConfluenceFrontend extends RecipeMapFrontend {

    /** The random beam goes to its own line after more fixed ones */
    private static final int MAX_BEAMS_BEFORE_RANDOM = 4;

    public RadiantConfluenceFrontend(BasicUIPropertiesBuilder uiPropertiesBuilder,
        NEIRecipePropertiesBuilder neiPropertiesBuilder) {
        super(uiPropertiesBuilder, neiPropertiesBuilder);
    }

    @Override
    protected void drawSpecialInfo(RecipeDisplayInfo recipeInfo) {
        super.drawSpecialInfo(recipeInfo);
        final RadiantTier tier = RadiantTier.ofRecipe(recipeInfo.recipe.mEUt);
        if (tier != null) {
            recipeInfo
                .drawText(StatCollector.translateToLocalFormatted("GT5U.nei.radiant.coils", GTValues.VN[tier.voltage]));
        }
        final RadiantBeams beams = recipeInfo.recipe.getMetadata(RecipeMaps.RADIANT_BEAMS);
        if (beams == null) return;

        recipeInfo
            .drawText(StatCollector.translateToLocalFormatted("GT5U.nei.radiant.chambers", beams.countChambers()));
        final int y = recipeInfo.reserveSpace(RadiantTileRenderer.HEIGHT + 2);
        int x = 5;
        for (int radiance : beams.getFixedCharges()) x = RadiantTileRenderer.drawBeam(radiance, x, y);
        if (!beams.hasRandom()) return;
        if (beams.getFixedCharges().length <= MAX_BEAMS_BEFORE_RANDOM) {
            RadiantTileRenderer.drawRandomBeam(beams.getVariationsText(), x, y);
        } else {
            RadiantTileRenderer
                .drawRandomBeam(beams.getVariationsText(), 5, recipeInfo.reserveSpace(RadiantTileRenderer.HEIGHT + 2));
        }
    }
}
