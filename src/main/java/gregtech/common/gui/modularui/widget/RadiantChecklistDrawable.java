package gregtech.common.gui.modularui.widget;

import java.util.function.Supplier;

import com.cleanroommc.modularui.api.drawable.IDrawable;
import com.cleanroommc.modularui.screen.viewport.GuiContext;
import com.cleanroommc.modularui.theme.WidgetTheme;

import gregtech.common.render.RadiantTileRenderer;
import gregtech.common.tileentities.machines.radiant.RadiantChecklist;

/** Row of tiles showing either the needed charges, or the ones in excess. */
public class RadiantChecklistDrawable implements IDrawable {

    private final Supplier<RadiantChecklist> checklist;
    private final boolean extra;

    public RadiantChecklistDrawable(Supplier<RadiantChecklist> checklist, boolean extra) {
        this.checklist = checklist;
        this.extra = extra;
    }

    @Override
    public void draw(GuiContext context, int x, int y, int width, int height, WidgetTheme widgetTheme) {
        if (extra) {
            RadiantTileRenderer.drawExtra(checklist.get(), x, y, width);
        } else {
            RadiantTileRenderer.drawNeeded(checklist.get(), x, y);
        }
    }
}
