package gregtech.common.tileentities.machines.radiant;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Makes the charge of a containment chamber available while receiving a redstone signal. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEHatchRadiantRelease extends MTEHatchRadiantBase implements IRadiantConduitEnd {

    public MTEHatchRadiantRelease(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTEHatchRadiantRelease(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEHatchRadiantRelease(mName, mTier, mDescriptionArray, mTextures);
    }

    public boolean isOpen() {
        return getBaseMetaTileEntity().getStrongestRedstone() > 0;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (baseMetaTileEntity.isServerSide()) baseMetaTileEntity.setActive(isOpen());
    }
}
