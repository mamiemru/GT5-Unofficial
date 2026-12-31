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

    /**
     * Follows the conduit and empties the chamber at the other end, if it is open.
     *
     * @return radiance of the charge, 0 if there is none available
     */
    int takeCharge() {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        final RadiantConduitPath.Result end = RadiantConduitPath
            .trace(base.getWorld(), base.getXCoord(), base.getYCoord(), base.getZCoord(), base.getFrontFacing());
        if (end.status() != RadiantConduitPath.Status.CONNECTED) return 0;
        return base.getIGregTechTileEntity(end.x(), end.y(), end.z())
            .getMetaTileEntity() instanceof MTEHatchRadiantRelease release ? release.takeCharge() : 0;
    }
}
