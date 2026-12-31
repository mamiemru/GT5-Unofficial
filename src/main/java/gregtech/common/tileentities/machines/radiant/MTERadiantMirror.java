package gregtech.common.tileentities.machines.radiant;

import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/**
 * Turns a beam by 90 degrees: whatever hits one of the four sides next to the front leaves through the front.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantMirror extends MTERadiantBase {

    public MTERadiantMirror(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTERadiantMirror(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantMirror(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected String getTooltip() {
        return StatCollector.translateToLocal("gt.blockmachines.radiant.mirror.tooltip");
    }

    @Override
    protected void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs) {
        final ForgeDirection front = baseMetaTileEntity.getFrontFacing();
        final RadiantSignal input = RadiantBeam.reflect(this::getInput, front);
        if (input != null) outputs[front.ordinal()] = input.relay(getPackedPosition());
    }
}
