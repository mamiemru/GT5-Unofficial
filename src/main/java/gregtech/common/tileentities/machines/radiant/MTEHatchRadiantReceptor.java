package gregtech.common.tileentities.machines.radiant;

import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Lets a free beam enter a containment chamber through its front. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEHatchRadiantReceptor extends MTEHatchRadiantBase implements IRadiantReceiver {

    public MTEHatchRadiantReceptor(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTEHatchRadiantReceptor(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEHatchRadiantReceptor(mName, mTier, mDescriptionArray, mTextures);
    }

    private final RadiantInput input = new RadiantInput();

    @Override
    public void receiveRadiantBeam(ForgeDirection side, RadiantSignal signal, long time) {
        if (side == getBaseMetaTileEntity().getFrontFacing()) input.set(signal, time);
    }

    /** @return radiance of the incoming beam, 0 if there is none */
    public int getRadiance() {
        final RadiantSignal signal = input.get(
            getBaseMetaTileEntity().getWorld()
                .getTotalWorldTime());
        return signal == null ? 0 : signal.radiance();
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (baseMetaTileEntity.isServerSide()) baseMetaTileEntity.setActive(getRadiance() > 0);
    }
}
