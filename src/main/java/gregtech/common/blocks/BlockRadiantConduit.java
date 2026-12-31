package gregtech.common.blocks;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.enums.Dyes;
import gregtech.common.tileentities.machines.radiant.RadiantConduitPath;

/**
 * Links a containment chamber to the Radiant Confluence Forge. Has no tile entity. The metadata is the dye index, which
 * leaves no room for the uncolored conduit: that one is a second block, and connects to nothing.
 */
public class BlockRadiantConduit extends Block {

    public static final float MIN = 5 / 16F;
    public static final float MAX = 11 / 16F;

    /** Set on the client only */
    public static int renderType;

    private final boolean colored;

    public BlockRadiantConduit(String name, boolean colored) {
        // a material that doesn't need a tool, isn't washed away and isn't broken by pistons
        super(Material.sponge);
        this.colored = colored;
        setBlockName(name);
        setHardness(1.0F);
        setResistance(10.0F);
        setStepSound(soundTypeMetal);
        setCreativeTab(GregTechAPI.TAB_GREGTECH);
        GameRegistry.registerBlock(this, ItemRadiantConduit.class, name);
    }

    public boolean isColored() {
        return colored;
    }

    /** @param dyeIndex see {@link Dyes#mIndex} */
    public static boolean setColor(World world, int x, int y, int z, int dyeIndex) {
        final Block block = GregTechAPI.sBlockRadiantConduitColored;
        if (world.getBlock(x, y, z) == block && world.getBlockMetadata(x, y, z) == dyeIndex) return false;
        return world.setBlock(x, y, z, block, dyeIndex, 3);
    }

    public static boolean removeColor(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z) == GregTechAPI.sBlockRadiantConduit) return false;
        return world.setBlock(x, y, z, GregTechAPI.sBlockRadiantConduit, 0, 3);
    }

    @Override
    public boolean recolourBlock(World world, int x, int y, int z, ForgeDirection side, int colour) {
        // wool metadata goes the other way around
        return setColor(world, x, y, z, Dyes.transformDyeIndex(colour));
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (int meta = 0; meta < (colored ? 16 : 1); meta++) {
            list.add(new ItemStack(item, 1, meta));
        }
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setBlockBounds(
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.WEST) ? 0 : MIN,
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.DOWN) ? 0 : MIN,
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.NORTH) ? 0 : MIN,
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.EAST) ? 1 : MAX,
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.UP) ? 1 : MAX,
            RadiantConduitPath.connects(world, x, y, z, ForgeDirection.SOUTH) ? 1 : MAX);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return renderType;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        // placeholder texture
        blockIcon = register.registerIcon("iron_block");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int meta) {
        return colored ? Dyes.get(meta).rgb : 0xFFFFFF;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return getRenderColor(world.getBlockMetadata(x, y, z));
    }
}
