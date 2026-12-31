package gregtech.common.tileentities.machines.radiant;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Tells the Radiant Confluence Forge that the chambers are ready. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEHatchConfluenceTrigger extends MTEHatchRadiantBase {

    public MTEHatchConfluenceTrigger(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTEHatchConfluenceTrigger(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEHatchConfluenceTrigger(mName, mTier, mDescriptionArray, mTextures);
    }

    public boolean isPowered() {
        return getBaseMetaTileEntity().getStrongestRedstone() > 0;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (baseMetaTileEntity.isServerSide()) baseMetaTileEntity.setActive(isPowered());
    }
}
