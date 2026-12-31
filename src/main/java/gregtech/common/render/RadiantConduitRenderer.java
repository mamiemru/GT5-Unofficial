package gregtech.common.render;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import gregtech.common.blocks.BlockRadiantConduit;
import gregtech.common.tileentities.machines.radiant.RadiantConduitPath;

/** Draws a conduit as a small cube with an arm towards everything it is attached to. */
public class RadiantConduitRenderer implements ISimpleBlockRenderingHandler {

    private static final double MIN = BlockRadiantConduit.MIN;
    private static final double MAX = BlockRadiantConduit.MAX;

    public RadiantConduitRenderer() {
        BlockRadiantConduit.renderType = RenderingRegistry.getNextAvailableRenderId();
    }

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
        RenderBlocks renderer) {
        final boolean renderedAllFaces = renderer.renderAllFaces;
        renderer.renderAllFaces = true;
        renderer.setRenderBounds(MIN, MIN, MIN, MAX, MAX, MAX);
        renderer.renderStandardBlock(block, x, y, z);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (!RadiantConduitPath.connects(world, x, y, z, side)) continue;
            renderer.setRenderBounds(
                armStart(side.offsetX),
                armStart(side.offsetY),
                armStart(side.offsetZ),
                armEnd(side.offsetX),
                armEnd(side.offsetY),
                armEnd(side.offsetZ));
            renderer.renderStandardBlock(block, x, y, z);
        }
        renderer.renderAllFaces = renderedAllFaces;
        return true;
    }

    private static double armStart(int offset) {
        return offset < 0 ? 0 : offset > 0 ? MAX : MIN;
    }

    private static double armEnd(int offset) {
        return offset < 0 ? MIN : offset > 0 ? 1 : MAX;
    }

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        final int color = block.getRenderColor(metadata);
        final IIcon icon = block.getIcon(0, metadata);
        final Tessellator tessellator = Tessellator.instance;
        GL11.glPushMatrix();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);
        renderer.setRenderBounds(0, MIN, MIN, 1, MAX, MAX);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            tessellator.startDrawingQuads();
            tessellator.setNormal(side.offsetX, side.offsetY, side.offsetZ);
            switch (side) {
                case DOWN -> renderer.renderFaceYNeg(block, 0, 0, 0, icon);
                case UP -> renderer.renderFaceYPos(block, 0, 0, 0, icon);
                case NORTH -> renderer.renderFaceZNeg(block, 0, 0, 0, icon);
                case SOUTH -> renderer.renderFaceZPos(block, 0, 0, 0, icon);
                case WEST -> renderer.renderFaceXNeg(block, 0, 0, 0, icon);
                default -> renderer.renderFaceXPos(block, 0, 0, 0, icon);
            }
            tessellator.draw();
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopMatrix();
    }

    @Override
    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    @Override
    public int getRenderId() {
        return BlockRadiantConduit.renderType;
    }
}
