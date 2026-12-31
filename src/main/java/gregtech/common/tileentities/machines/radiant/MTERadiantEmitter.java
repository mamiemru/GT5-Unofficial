package gregtech.common.tileentities.machines.radiant;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.api.enums.GTValues.V;
import static gregtech.api.enums.GTValues.VP;

import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;

/**
 * Turns EU into a continuous Radiant Beam, whose radiance only depends on the voltage tier.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantEmitter extends MTERadiantBase {

    /** Ticks of operation to buffer before (re)starting, so that a weak power supply doesn't make the beam flicker. */
    private static final int STARTUP_BUFFER = 20;
    private static final int BUFFER_SIZE = 64;

    private boolean running;

    public MTERadiantEmitter(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTERadiantEmitter(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantEmitter(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected String getTooltip() {
        return StatCollector.translateToLocalFormatted(
            "gt.blockmachines.radiant.emitter.tooltip",
            RadiantBeam.getEmitterRadiance(mTier),
            formatNumber(VP[mTier]),
            RadiantBeam.MAX_LENGTH);
    }

    @Override
    protected void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs) {
        running = consumeEnergy(baseMetaTileEntity);
        if (!running) return;
        outputs[baseMetaTileEntity.getFrontFacing()
            .ordinal()] = RadiantSignal.source(RadiantBeam.getEmitterRadiance(mTier), getPackedPosition());
    }

    private boolean consumeEnergy(IGregTechTileEntity baseMetaTileEntity) {
        if (!baseMetaTileEntity.isAllowedToWork()) return false;
        if (!running && !baseMetaTileEntity.isUniversalEnergyStored(VP[mTier] * STARTUP_BUFFER)) return false;
        return baseMetaTileEntity.decreaseStoredEnergyUnits(VP[mTier], false);
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setLong("storedEU", getBaseMetaTileEntity().getStoredEU());
        tag.setLong("usedEU", running ? VP[mTier] : 0);
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        final NBTTagCompound tag = accessor.getNBTData();
        currentTip.add(
            StatCollector.translateToLocalFormatted("GT5U.waila.radiant.usage", formatNumber(tag.getLong("usedEU"))));
        currentTip.add(
            StatCollector.translateToLocalFormatted(
                "GT5U.waila.radiant.stored",
                formatNumber(tag.getLong("storedEU")),
                formatNumber(maxEUStore())));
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
}
