package gregtech.common.tileentities.machines.radiant;

import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_PIPE_OUT;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.render.TextureFactory;

/**
 * Splits a beam hitting the back in two halves. The front gets the bigger half, a configurable side gets the rest.
 */
@IMetaTileEntity.SkipGenerateDescription
public class MTERadiantSplitter extends MTERadiantBase {

    /** May be stale after the front was moved, use {@link #getSecondarySide}. */
    private ForgeDirection secondarySide = ForgeDirection.UNKNOWN;

    public MTERadiantSplitter(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    private MTERadiantSplitter(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantSplitter(mName, mTier, mDescriptionArray, mTextures);
    }

    @Override
    protected String getTooltip() {
        return StatCollector.translateToLocal("gt.blockmachines.radiant.splitter.tooltip");
    }

    private ForgeDirection getSecondarySide(ForgeDirection front) {
        return RadiantBeam.getSecondarySide(front, secondarySide);
    }

    @Override
    protected void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs) {
        final ForgeDirection front = baseMetaTileEntity.getFrontFacing();
        final RadiantSignal input = getInput(front.getOpposite());
        if (input == null) return;
        final RadiantSignal relayed = input.relay(getPackedPosition());
        final int main = RadiantBeam.getMainHalf(input.radiance());
        final int rest = input.radiance() - main;
        outputs[front.ordinal()] = relayed.withRadiance(main);
        if (rest > 0) outputs[getSecondarySide(front).ordinal()] = relayed.withRadiance(rest);
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        final ForgeDirection front = base.getFrontFacing();
        secondarySide = RadiantBeam.getNextSecondarySide(front, getSecondarySide(front));
        base.issueTileUpdate();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        final ITexture[] textures = super.getTexture(
            baseMetaTileEntity,
            side,
            facing,
            colorIndex,
            active,
            redstoneLevel);
        if (side != getSecondarySide(facing)) return textures;
        return new ITexture[] { textures[0], TextureFactory.of(OVERLAY_PIPE_OUT) };
    }

    @Override
    public NBTTagCompound getDescriptionData() {
        final NBTTagCompound data = super.getDescriptionData();
        data.setByte("secondarySide", (byte) secondarySide.ordinal());
        return data;
    }

    @Override
    public void onDescriptionPacket(NBTTagCompound data) {
        super.onDescriptionPacket(data);
        final ForgeDirection newSide = ForgeDirection.getOrientation(data.getByte("secondarySide"));
        if (newSide == secondarySide) return;
        secondarySide = newSide;
        getBaseMetaTileEntity().issueTextureUpdate();
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setByte("secondarySide", (byte) secondarySide.ordinal());
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        if (nbt.hasKey("secondarySide")) {
            secondarySide = ForgeDirection.getOrientation(nbt.getByte("secondarySide"));
        }
    }
}
