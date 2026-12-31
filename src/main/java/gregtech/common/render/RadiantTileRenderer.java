package gregtech.common.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.common.tileentities.machines.radiant.RadiantChecklist;

/** Draws charges as small tiles, one per chamber. */
@SideOnly(Side.CLIENT)
public final class RadiantTileRenderer {

    /** Wide enough for a random beam with two digits. Six of them fit in the terminal of a multiblock. */
    public static final int WIDTH = 24;
    /** In NEI, where a random beam has to fit next to four others */
    private static final int NEI_WIDTH = 22;
    public static final int GAP = 2;
    /** Height of a tile with a mark below the radiance */
    public static final int CHECKLIST_HEIGHT = 21;
    /** Height of a tile without a mark */
    public static final int HEIGHT = 12;

    private static final int WHITE = 0xFFFFFF;
    private static final int BORDER = 0xFF202020;
    private static final int NEUTRAL = 0xFF404040;
    // The beam colors include red, so they are only used where nothing has to be judged as right or wrong
    private static final int READY = 0xFF1F8A3B;
    private static final int READY_BORDER = 0xFF7CFF9B;
    private static final int MISSING = 0xFFB01E1E;
    private static final int MISSING_BORDER = 0xFFFF7070;
    private static final int EXTRA_BORDER = 0xFF808080;
    private static final int EXTRA_TEXT = 0xC0C0C0;

    private RadiantTileRenderer() {}

    public static void drawNeeded(RadiantChecklist checklist, int x, int y) {
        for (RadiantChecklist.Entry entry : checklist.getNeeded()) {
            final String text = (entry.random() ? "?" : "") + entry.radiance();
            if (entry.ready()) {
                drawTile(text, "\u2714", x, y, WIDTH, READY, READY_BORDER, WHITE);
            } else {
                drawTile(text, "\u2718", x, y, WIDTH, MISSING, MISSING_BORDER, WHITE);
            }
            x += WIDTH + GAP;
        }
    }

    /** @param width space available, the tiles are made narrower if they don't fit */
    public static void drawExtra(RadiantChecklist checklist, int x, int y, int width) {
        final int amount = checklist.getExtra()
            .size();
        if (amount == 0) return;
        final int tileWidth = Math.min(WIDTH, (width + GAP) / amount - GAP);
        for (int radiance : checklist.getExtra()) {
            drawTile(Integer.toString(radiance), null, x, y, tileWidth, NEUTRAL, EXTRA_BORDER, EXTRA_TEXT);
            x += tileWidth + GAP;
        }
    }

    /** @return x position after the tile and the gap */
    public static int drawBeam(int radiance, int x, int y) {
        drawTile(
            Integer.toString(radiance),
            null,
            x,
            y,
            NEI_WIDTH,
            darken(RadiantBeamRenderer.getColor(radiance), 0.75F),
            BORDER,
            WHITE);
        return x + NEI_WIDTH + GAP;
    }

    /** @param variations possible values of the beam */
    public static void drawRandomBeam(String variations, int x, int y) {
        final String text = "? " + variations;
        final int width = Minecraft.getMinecraft().fontRenderer.getStringWidth(text) + 6;
        drawTile(text, null, x, y, width, NEUTRAL, BORDER, WHITE);
    }

    private static void drawTile(String text, String mark, int x, int y, int width, int background, int border,
        int textColor) {
        final FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        final int height = mark == null ? HEIGHT : CHECKLIST_HEIGHT;
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        Gui.drawRect(x, y, x + width, y + height, border);
        Gui.drawRect(x + 1, y + 1, x + width - 1, y + height - 1, background);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        font.drawStringWithShadow(text, x + (width + 1 - font.getStringWidth(text)) / 2, y + 2, textColor);
        if (mark != null) {
            font.drawStringWithShadow(mark, x + (width + 1 - font.getStringWidth(mark)) / 2, y + 11, textColor);
        }
        GL11.glPopAttrib();
    }

    private static int darken(int color, float factor) {
        final int r = (int) ((color >> 16 & 255) * factor);
        final int g = (int) ((color >> 8 & 255) * factor);
        final int b = (int) ((color & 255) * factor);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}
