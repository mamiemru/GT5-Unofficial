package gregtech.common.tileentities.machines.radiant;

import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE_GLOW;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTUtility;

/** Common part of the hatches of the radiant machines, which have neither slots nor tanks. */
@IMetaTileEntity.SkipGenerateDescription
public abstract class MTEHatchRadiantBase extends MTEHatch {

    protected MTEHatchRadiantBase(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier, 0, (String[]) null);
    }

    protected MTEHatchRadiantBase(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 0, description, textures);
    }

    @Override
    public String[] getDescription() {
        return GTUtility.breakLines(StatCollector.translateToLocal("gt.blockmachines." + mName + ".tooltip"));
    }

    @Override
    public ITexture[] getTexturesActive(ITexture baseTexture) {
        // placeholder overlays
        return new ITexture[] { baseTexture, TextureFactory.of(OVERLAY_TELEPORTER_ACTIVE), TextureFactory.builder()
            .addIcon(OVERLAY_TELEPORTER_ACTIVE_GLOW)
            .glow()
            .build() };
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture baseTexture) {
        return new ITexture[] { baseTexture, TextureFactory.of(OVERLAY_TELEPORTER) };
    }

    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return true;
    }

    @Override
    public boolean isValidSlot(int index) {
        return false;
    }

    @Override
    public boolean allowPullStack(IGregTechTileEntity baseMetaTileEntity, int index, ForgeDirection side,
        ItemStack stack) {
        return false;
    }

    @Override
    public boolean allowPutStack(IGregTechTileEntity baseMetaTileEntity, int index, ForgeDirection side,
        ItemStack stack) {
        return false;
    }
}
