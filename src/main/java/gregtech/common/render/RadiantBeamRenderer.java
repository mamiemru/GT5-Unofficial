package gregtech.common.render;

import java.awt.Color;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Draws a Radiant Beam as a bright core inside a translucent halo. Color and width depend on the radiance.
 */
@SideOnly(Side.CLIENT)
public final class RadiantBeamRenderer {

    private static final int MAX_DISPLAYED_RADIANCE = 50;

    private RadiantBeamRenderer() {}

    /**
     * From red for weak beams to violet for strong ones, through pink. The square root spreads out the low values,
     * which
     * are closer to each other.
     */
    public static int getColor(int radiance) {
        final float strength = Math.min(radiance, MAX_DISPLAYED_RADIANCE) / (float) MAX_DISPLAYED_RADIANCE;
        return Color.HSBtoRGB(1.0F - 0.25F * (float) Math.sqrt(strength), 0.9F, 1.0F);
    }

    /**
     * @param x      render position of the block the beam leaves from
     * @param length amount of blocks crossed, starting from the face of that block
     */
    public static void render(double x, double y, double z, ForgeDirection direction, int length, int radiance) {
        final float strength = Math.min(radiance, MAX_DISPLAYED_RADIANCE) / (float) MAX_DISPLAYED_RADIANCE;
        final int color = getColor(radiance);
        final double coreRadius = 0.03 + 0.04 * strength;

        final float lastBrightnessX = OpenGlHelper.lastBrightnessX;
        final float lastBrightnessY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
        GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);

        final Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(color & 0xFFFFFF, 90);
        addBeam(tessellator, direction, length, coreRadius * 2.5);
        tessellator.setColorRGBA_I(0xFFFFFF, 200);
        addBeam(tessellator, direction, length, coreRadius);
        tessellator.draw();

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastBrightnessX, lastBrightnessY);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    /** Adds the four long sides of a box going from the block face to the end of the beam. */
    private static void addBeam(Tessellator tessellator, ForgeDirection direction, int length, double radius) {
        final double start = 0.5;
        final double end = 0.5 + length;
        // two axes perpendicular to the beam
        final ForgeDirection u = direction.offsetY != 0 ? ForgeDirection.EAST : ForgeDirection.UP;
        final ForgeDirection v = direction.getRotation(u);
        final int[][] corners = { { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, 1 } };
        for (int i = 0; i < 4; i++) {
            final int[] a = corners[i];
            final int[] b = corners[(i + 1) % 4];
            addVertex(tessellator, direction, u, v, start, a[0] * radius, a[1] * radius);
            addVertex(tessellator, direction, u, v, start, b[0] * radius, b[1] * radius);
            addVertex(tessellator, direction, u, v, end, b[0] * radius, b[1] * radius);
            addVertex(tessellator, direction, u, v, end, a[0] * radius, a[1] * radius);
        }
    }

    private static void addVertex(Tessellator tessellator, ForgeDirection direction, ForgeDirection u, ForgeDirection v,
        double along, double alongU, double alongV) {
        tessellator.addVertex(
            direction.offsetX * along + u.offsetX * alongU + v.offsetX * alongV,
            direction.offsetY * along + u.offsetY * alongU + v.offsetY * alongV,
            direction.offsetZ * along + u.offsetZ * alongU + v.offsetZ * alongV);
    }
}
