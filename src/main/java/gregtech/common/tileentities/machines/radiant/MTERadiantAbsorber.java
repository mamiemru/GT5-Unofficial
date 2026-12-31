package gregtech.common.tileentities.machines.radiant;

import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/**
 * Lets a beam through from back to front, or voids it while receiving a redstone signal.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantAbsorber extends MTERadiantBase {

    public MTERadiantAbsorber(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTERadiantAbsorber(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantAbsorber(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected String getTooltip() {
        return StatCollector.translateToLocal("gt.blockmachines.radiant.absorber.tooltip");
    }

    @Override
    protected void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs) {
        if (baseMetaTileEntity.getStrongestRedstone() > 0) return;
        final ForgeDirection front = baseMetaTileEntity.getFrontFacing();
        final RadiantSignal input = getInput(front.getOpposite());
        if (input != null) outputs[front.ordinal()] = input.relay(getPackedPosition());
    }
}
