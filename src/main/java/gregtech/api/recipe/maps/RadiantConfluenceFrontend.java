package gregtech.api.recipe.maps;

import net.minecraft.util.StatCollector;

import gregtech.api.recipe.BasicUIPropertiesBuilder;
import gregtech.api.recipe.NEIRecipePropertiesBuilder;
import gregtech.api.recipe.RecipeMapFrontend;
import gregtech.api.recipe.RecipeMaps;
import gregtech.common.render.RadiantTileRenderer;
import gregtech.common.tileentities.machines.radiant.RadiantBeams;
import gregtech.nei.RecipeDisplayInfo;

/** Shows one tile per chamber that has to be open to run the recipe. */
public class RadiantConfluenceFrontend extends RecipeMapFrontend {

    public RadiantConfluenceFrontend(BasicUIPropertiesBuilder uiPropertiesBuilder,
        NEIRecipePropertiesBuilder neiPropertiesBuilder) {
        super(uiPropertiesBuilder, neiPropertiesBuilder);
    }

    @Override
    protected void drawSpecialInfo(RecipeDisplayInfo recipeInfo) {
        super.drawSpecialInfo(recipeInfo);
        final RadiantBeams beams = recipeInfo.recipe.getMetadata(RecipeMaps.RADIANT_BEAMS);
        if (beams == null) return;

        final int open = beams.countCharges();
        final int total = beams.countChambers();
        recipeInfo.drawText(
            total == open ? StatCollector.translateToLocalFormatted("GT5U.nei.radiant.chambers", total)
                : StatCollector.translateToLocalFormatted("GT5U.nei.radiant.chambers.random", total, open));
        final int y = recipeInfo.reserveSpace(RadiantTileRenderer.HEIGHT + 2);
        int x = 5;
        for (int radiance : beams.getFixedCharges()) x = RadiantTileRenderer.drawBeam(radiance, x, y);
        if (beams.hasRandom()) RadiantTileRenderer.drawRandomBeam(beams.getVariationsText(), x, y);
    }
}
