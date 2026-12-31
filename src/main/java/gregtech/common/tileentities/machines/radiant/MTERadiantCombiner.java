package gregtech.common.tileentities.machines.radiant;

import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/**
 * Adds up to two beams hitting any side but the front, and emits the sum through the front.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantCombiner extends MTERadiantBase {

    public MTERadiantCombiner(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTERadiantCombiner(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantCombiner(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected String getTooltip() {
        return StatCollector.translateToLocal("gt.blockmachines.radiant.combiner.tooltip");
    }

    @Override
    protected void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs) {
        final ForgeDirection front = baseMetaTileEntity.getFrontFacing();
        final RadiantSignal sum = RadiantBeam.combine(this::getInput, front);
        if (sum != null) outputs[front.ordinal()] = sum.relay(getPackedPosition());
    }
}
