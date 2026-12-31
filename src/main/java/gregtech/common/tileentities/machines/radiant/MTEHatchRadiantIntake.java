package gregtech.common.tileentities.machines.radiant;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Connects a containment chamber to the Radiant Confluence Forge. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEHatchRadiantIntake extends MTEHatchRadiantBase implements IRadiantConduitEnd {

    public MTEHatchRadiantIntake(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTEHatchRadiantIntake(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEHatchRadiantIntake(mName, mTier, mDescriptionArray, mTextures);
    }
}
