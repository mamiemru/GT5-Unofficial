package gregtech.common.blocks;

import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Textures;

/** Structural parts of the radiant multiblocks. Hatches can't replace them, so they have no casing texture. */
public class BlockRadiantCasings extends BlockCasingsAbstract {

    public BlockRadiantCasings() {
        super(ItemCasings.class, "gt.radiant_casings", MaterialCasings.INSTANCE);
        register(0, ItemList.Casing_Radiant_Lining);
        register(1, ItemList.Casing_Radiant_Coil);
        register(2, ItemList.Casing_Radiant_Frame);
        register(3, ItemList.Casing_Radiant_Cavity);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int ordinalSide, int meta) {
        return switch (meta) {
            case 1 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL.getIcon();
            case 2 -> Textures.BlockIcons.RADIANT_SUPPORT_FRAME.getIcon();
            case 3 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL.getIcon();
            default -> Textures.BlockIcons.RADIANT_HOHLRAUM_LINING.getIcon();
        };
    }

    @Override
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        // the default blue tint would dull the gold
        return 0xFFFFFF;
    }
}
