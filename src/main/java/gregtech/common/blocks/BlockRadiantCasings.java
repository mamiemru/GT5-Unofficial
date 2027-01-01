package gregtech.common.blocks;

import static gregtech.api.enums.GTValues.VN;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Textures;
import gregtech.common.misc.GTStructureChannels;
import gregtech.common.tileentities.machines.radiant.RadiantTier;

/** Structural parts of the radiant multiblocks. Hatches can't replace them, so they have no casing texture. */
public class BlockRadiantCasings extends BlockCasingsAbstract {

    public BlockRadiantCasings() {
        super(ItemCasings.class, "gt.radiant_casings", MaterialCasings.INSTANCE);
        register(0, ItemList.Casing_Radiant_Lining);
        register(1, ItemList.Casing_Radiant_Coil_UHV);
        register(2, ItemList.Casing_Radiant_Frame);
        register(3, ItemList.Casing_Radiant_Cavity_UHV);
        register(4, ItemList.Casing_Radiant_Coil_UEV);
        register(5, ItemList.Casing_Radiant_Coil_UIV);
        register(6, ItemList.Casing_Radiant_Coil_UMV);
        register(7, ItemList.Casing_Radiant_Cavity_UEV);
        register(8, ItemList.Casing_Radiant_Cavity_UIV);
        register(9, ItemList.Casing_Radiant_Cavity_UMV);
        register(10, ItemList.Casing_Radiant_Coil_UXV);
        register(11, ItemList.Casing_Radiant_Cavity_UXV);

        for (RadiantTier tier : RadiantTier.values()) {
            final int value = tier.ordinal() + 1;
            GTStructureChannels.RADIANT_COIL
                .registerAsIndicator(new ItemStack(this, 1, tier.coil.getBlockMeta()), value);
            GTStructureChannels.RADIANT_SHELL
                .registerAsIndicator(new ItemStack(this, 1, tier.shell.getBlockMeta()), value);
        }
    }

    /** Keeps the tiers of a block together, their metadata isn't consecutive. */
    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> list) {
        for (RadiantTier tier : RadiantTier.values()) list.add(new ItemStack(item, 1, tier.coil.getBlockMeta()));
        for (RadiantTier tier : RadiantTier.values()) list.add(new ItemStack(item, 1, tier.shell.getBlockMeta()));
        list.add(ItemList.Casing_Radiant_Lining.get(1));
        list.add(ItemList.Casing_Radiant_Frame.get(1));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int ordinalSide, int meta) {
        return switch (meta) {
            case 1 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL_UHV.getIcon();
            case 2 -> Textures.BlockIcons.RADIANT_SUPPORT_FRAME.getIcon();
            case 3 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL_UHV.getIcon();
            case 4 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL_UEV.getIcon();
            case 5 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL_UIV.getIcon();
            case 6 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL_UMV.getIcon();
            case 7 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL_UEV.getIcon();
            case 8 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL_UIV.getIcon();
            case 9 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL_UMV.getIcon();
            case 10 -> Textures.BlockIcons.RADIANT_FOCUSING_COIL_UXV.getIcon();
            case 11 -> Textures.BlockIcons.RADIANT_CAVITY_SHELL_UXV.getIcon();
            default -> Textures.BlockIcons.RADIANT_HOHLRAUM_LINING.getIcon();
        };
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advancedTooltips) {
        super.addInformation(stack, player, tooltip, advancedTooltips);
        final int meta = stack.getItemDamage();
        for (RadiantTier tier : RadiantTier.values()) {
            if (tier.coil.getBlockMeta() == meta) {
                tooltip.add(
                    StatCollector.translateToLocalFormatted(
                        "gt.radiant_casings.tooltip.coil",
                        VN[tier.voltage],
                        Math.round(100 / tier.durationModifier)));
            } else if (tier.shell.getBlockMeta() == meta) {
                tooltip.add(
                    StatCollector.translateToLocalFormatted("gt.radiant_casings.tooltip.shell", tier.fillTime / 20));
            }
        }
    }

    @Override
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        // the default blue tint would dull the gold
        return 0xFFFFFF;
    }
}
