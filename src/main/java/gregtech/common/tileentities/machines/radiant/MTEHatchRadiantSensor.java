package gregtech.common.tileentities.machines.radiant;

import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

/** Emits the radiance of the random beam the Radiant Confluence Forge is waiting for as a redstone signal. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEHatchRadiantSensor extends MTEHatchRadiantBase {

    /** Ticks without news from the forge after which the signal turns off. */
    private static final int TIMEOUT = 2;

    private int radiance;
    private long lastUpdate;

    public MTEHatchRadiantSensor(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTEHatchRadiantSensor(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEHatchRadiantSensor(mName, mTier, mDescriptionArray, mTextures);
    }

    /** Has to be called every tick to keep the signal on. */
    void setRadiance(int newRadiance) {
        radiance = newRadiance;
        lastUpdate = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    @Override
    public boolean allowGeneralRedstoneOutput() {
        return true;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) return;
        final long age = baseMetaTileEntity.getWorld()
            .getTotalWorldTime() - lastUpdate;
        if (age < 0 || age > TIMEOUT) radiance = 0;
        // only the front, a trigger hatch next to this one must not be powered
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            baseMetaTileEntity.setInternalOutputRedstoneSignal(
                side,
                (byte) (side == baseMetaTileEntity.getFrontFacing() ? radiance : 0));
        }
        baseMetaTileEntity.setActive(radiance > 0);
    }
}
