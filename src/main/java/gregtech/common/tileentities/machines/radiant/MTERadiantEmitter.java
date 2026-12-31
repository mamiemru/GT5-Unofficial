package gregtech.common.tileentities.machines.radiant;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.api.enums.GTValues.V;
import static gregtech.api.enums.GTValues.VP;
import static gregtech.api.enums.Textures.BlockIcons.MACHINE_CASINGS;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_GLOW;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTETieredMachineBlock;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.GTUtility;
import gregtech.common.render.IMTERenderer;
import gregtech.common.render.RadiantBeamRenderer;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * Turns EU into a continuous Radiant Beam, whose radiance only depends on the voltage tier.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantEmitter extends MTETieredMachineBlock implements IMTERenderer {

    /** How often the path is checked for new or removed obstacles, in ticks. */
    private static final int TRACE_INTERVAL = 20;
    /** Ticks of operation to buffer before (re)starting, so that a weak power supply doesn't make the beam flicker. */
    private static final int STARTUP_BUFFER = 20;
    private static final int BUFFER_SIZE = 64;

    // Synced to the client through the description packet
    private int radiance;
    private int beamLength;

    private ForgeDirection tracedFacing = ForgeDirection.UNKNOWN;

    public MTERadiantEmitter(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier, 0, (String[]) null);
    }

    private MTERadiantEmitter(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 0, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantEmitter(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    public String[] getDescription() {
        return GTUtility.breakLines(
            StatCollector.translateToLocalFormatted(
                "gt.blockmachines.radiant.emitter.tooltip",
                RadiantBeam.getEmitterRadiance(mTier),
                formatNumber(VP[mTier]),
                RadiantBeam.MAX_LENGTH));
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) return;

        final int newRadiance = consumeEnergy(baseMetaTileEntity) ? RadiantBeam.getEmitterRadiance(mTier) : 0;
        final ForgeDirection facing = baseMetaTileEntity.getFrontFacing();
        int newLength = beamLength;
        if (newRadiance == 0) {
            newLength = 0;
        } else if (radiance == 0 || facing != tracedFacing || tick % TRACE_INTERVAL == 0) {
            newLength = RadiantBeam.trace(
                baseMetaTileEntity.getWorld(),
                baseMetaTileEntity.getXCoord(),
                baseMetaTileEntity.getYCoord(),
                baseMetaTileEntity.getZCoord(),
                facing);
            tracedFacing = facing;
        }

        if (newRadiance == radiance && newLength == beamLength) return;
        radiance = newRadiance;
        beamLength = newLength;
        baseMetaTileEntity.setActive(radiance > 0);
        baseMetaTileEntity.issueTileUpdate();
    }

    private boolean consumeEnergy(IGregTechTileEntity baseMetaTileEntity) {
        if (!baseMetaTileEntity.isAllowedToWork()) return false;
        if (radiance == 0 && !baseMetaTileEntity.isUniversalEnergyStored(VP[mTier] * STARTUP_BUFFER)) return false;
        return baseMetaTileEntity.decreaseStoredEnergyUnits(VP[mTier], false);
    }

    @Override
    public NBTTagCompound getDescriptionData() {
        final NBTTagCompound data = new NBTTagCompound();
        data.setInteger("radiance", radiance);
        data.setInteger("beamLength", beamLength);
        return data;
    }

    @Override
    public void onDescriptionPacket(NBTTagCompound data) {
        radiance = data.getInteger("radiance");
        beamLength = data.getInteger("beamLength");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base == null || radiance <= 0 || beamLength <= 0) return;
        RadiantBeamRenderer.render(x, y, z, base.getFrontFacing(), beamLength, radiance);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        final AxisAlignedBB box = IMTERenderer.super.getRenderBoundingBox(x, y, z);
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base == null || beamLength <= 0) return box;
        final ForgeDirection facing = base.getFrontFacing();
        return box.addCoord(facing.offsetX * beamLength, facing.offsetY * beamLength, facing.offsetZ * beamLength);
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        // the distance is measured to the emitter, but the far end of the beam may be next to the player
        return 128.0D * 128.0D;
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        currentTip.add(StatCollector.translateToLocalFormatted("GT5U.waila.radiant.radiance", radiance));
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        final ITexture casing = MACHINE_CASINGS[mTier][colorIndex + 1];
        if (side != facing) return new ITexture[] { casing };
        // placeholder overlays
        return new ITexture[] { casing, TextureFactory.of(active ? OVERLAY_TELEPORTER_ACTIVE : OVERLAY_TELEPORTER),
            TextureFactory.builder()
                .addIcon(active ? OVERLAY_TELEPORTER_ACTIVE_GLOW : OVERLAY_TELEPORTER_GLOW)
                .glow()
                .build() };
    }

    @Override
    public ITexture[][][] getTextureSet(ITexture[] textures) {
        return null;
    }

    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return true;
    }

    @Override
    public boolean isEnetInput() {
        return true;
    }

    @Override
    public boolean isInputFacing(ForgeDirection side) {
        return side != getBaseMetaTileEntity().getFrontFacing();
    }

    @Override
    public boolean isTeleporterCompatible() {
        return false;
    }

    @Override
    public long maxEUInput() {
        return V[mTier];
    }

    @Override
    public long maxAmperesIn() {
        return 1;
    }

    @Override
    public long maxEUStore() {
        return V[mTier] * BUFFER_SIZE;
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

    // The beam is recomputed from the stored energy after loading
    @Override
    public void saveNBTData(NBTTagCompound nbt) {}

    @Override
    public void loadNBTData(NBTTagCompound nbt) {}
}
