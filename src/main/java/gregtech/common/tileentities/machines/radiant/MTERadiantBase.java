package gregtech.common.tileentities.machines.radiant;

import static gregtech.api.enums.Textures.BlockIcons.MACHINE_CASINGS;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_GLOW;

import java.util.Arrays;
import java.util.List;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import com.gtnewhorizon.gtnhlib.util.CoordinatePacker;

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
 * Common part of the single blocks that emit or relay free Radiant Beams. Every tick, each machine pushes its beams to
 * whatever they hit. An input that is no longer refreshed disappears, so a removed or unloaded machine needs no special
 * handling.
 */
@IMetaTileEntity.SkipGenerateDescription
public abstract class MTERadiantBase extends MTETieredMachineBlock implements IMTERenderer {

    private static final int SIDES = ForgeDirection.VALID_DIRECTIONS.length;
    /** How often the paths are checked for new or removed obstacles, in ticks. */
    private static final int TRACE_INTERVAL = 20;
    /** Age in ticks at which an input is considered gone. Leaves room for machines ticking in any order. */
    private static final int INPUT_TIMEOUT = 2;
    /** How long a machine stays off after being hit by its own beam, in ticks. */
    private static final int LOOP_COOLDOWN = 100;

    // Indexed by side. Inputs only exist on the server, outputs are synced through the description packet.
    private final RadiantSignal[] inputs = new RadiantSignal[SIDES];
    private final long[] inputTimes = new long[SIDES];
    private final int[] outputRadiance = new int[SIDES];
    private final int[] outputLength = new int[SIDES];
    private int loopCooldown;

    protected MTERadiantBase(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier, 0, (String[]) null);
    }

    protected MTERadiantBase(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 0, description, textures);
    }

    /**
     * Server side, called every tick.
     *
     * @param outputs to be filled with the beams to emit, indexed by side
     */
    protected abstract void computeOutputs(IGregTechTileEntity baseMetaTileEntity, RadiantSignal[] outputs);

    protected abstract String getTooltip();

    @Override
    public String[] getDescription() {
        return GTUtility.breakLines(getTooltip());
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) return;

        final RadiantSignal[] outputs = new RadiantSignal[SIDES];
        if (loopCooldown > 0) {
            loopCooldown--;
        } else {
            computeOutputs(baseMetaTileEntity, outputs);
            // set while reading the inputs
            if (loopCooldown > 0) Arrays.fill(outputs, null);
        }

        boolean changed = false;
        boolean active = false;
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            final int i = side.ordinal();
            final RadiantSignal output = outputs[i];
            final int radiance = output == null ? 0 : output.radiance();
            int length = outputLength[i];
            if (output == null) {
                length = 0;
            } else if (outputRadiance[i] == 0 || tick % TRACE_INTERVAL == 0) {
                length = RadiantBeam.trace(
                    baseMetaTileEntity.getWorld(),
                    baseMetaTileEntity.getXCoord(),
                    baseMetaTileEntity.getYCoord(),
                    baseMetaTileEntity.getZCoord(),
                    side);
            }
            changed |= radiance != outputRadiance[i] || length != outputLength[i];
            outputRadiance[i] = radiance;
            outputLength[i] = length;
            if (output != null) {
                active = true;
                push(baseMetaTileEntity, side, length, output);
            }
        }

        if (changed) {
            baseMetaTileEntity.setActive(active);
            baseMetaTileEntity.issueTileUpdate();
        }
    }

    private static void push(IGregTechTileEntity from, ForgeDirection side, int length, RadiantSignal signal) {
        if (length >= RadiantBeam.MAX_LENGTH) return;
        final World world = from.getWorld();
        final int x = from.getXCoord() + side.offsetX * (length + 1);
        final int y = from.getYCoord() + side.offsetY * (length + 1);
        final int z = from.getZCoord() + side.offsetZ * (length + 1);
        if (!world.blockExists(x, y, z)) return;
        final TileEntity tile = world.getTileEntity(x, y, z);
        if (tile instanceof IGregTechTileEntity gtTile
            && gtTile.getMetaTileEntity() instanceof MTERadiantBase receiver) {
            receiver.receive(side.getOpposite(), signal, world.getTotalWorldTime());
        }
    }

    private void receive(ForgeDirection side, RadiantSignal signal, long time) {
        inputs[side.ordinal()] = signal;
        inputTimes[side.ordinal()] = time;
    }

    /** @return the beam currently hitting the given side, or null */
    protected final RadiantSignal getInput(ForgeDirection side) {
        final int i = side.ordinal();
        if (inputs[i] == null) return null;
        final long age = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime() - inputTimes[i];
        // the age is negative if the world time was set back
        if (age < 0 || age > INPUT_TIMEOUT) inputs[i] = null;
        if (inputs[i] != null && inputs[i].passedThrough(getPackedPosition())) {
            // Stay off for a while instead of only dropping the beam: machines feeding each other would flicker
            loopCooldown = LOOP_COOLDOWN;
            inputs[i] = null;
        }
        return inputs[i];
    }

    protected final long getPackedPosition() {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        return CoordinatePacker.pack(base.getXCoord(), base.getYCoord(), base.getZCoord());
    }

    /** @return the radiance leaving the given side, also available on the client */
    protected final int getOutputRadiance(ForgeDirection side) {
        return outputRadiance[side.ordinal()];
    }

    @Override
    public NBTTagCompound getDescriptionData() {
        final NBTTagCompound data = new NBTTagCompound();
        data.setIntArray("radiance", outputRadiance);
        data.setIntArray("length", outputLength);
        return data;
    }

    @Override
    public void onDescriptionPacket(NBTTagCompound data) {
        final int[] radiance = data.getIntArray("radiance");
        final int[] length = data.getIntArray("length");
        if (radiance.length != SIDES || length.length != SIDES) return;
        System.arraycopy(radiance, 0, outputRadiance, 0, SIDES);
        System.arraycopy(length, 0, outputLength, 0, SIDES);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            final int radiance = outputRadiance[side.ordinal()];
            final int length = outputLength[side.ordinal()];
            if (radiance > 0 && length > 0) RadiantBeamRenderer.render(x, y, z, side, length, radiance);
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        AxisAlignedBB box = IMTERenderer.super.getRenderBoundingBox(x, y, z);
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            final int length = outputLength[side.ordinal()];
            box = box.addCoord(side.offsetX * length, side.offsetY * length, side.offsetZ * length);
        }
        return box;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        // the distance is measured to the machine, but the far end of the beam may be next to the player
        return 128.0D * 128.0D;
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setBoolean("radiantLoop", loopCooldown > 0);
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> currentTip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, currentTip, accessor, config);
        final ForgeDirection front = getBaseMetaTileEntity().getFrontFacing();
        currentTip
            .add(StatCollector.translateToLocalFormatted("GT5U.waila.radiant.radiance", getOutputRadiance(front)));
        for (ForgeDirection side : ForgeDirection.VALID_DIRECTIONS) {
            if (side == front || getOutputRadiance(side) == 0) continue;
            currentTip.add(
                StatCollector.translateToLocalFormatted(
                    "GT5U.waila.radiant.radiance_side",
                    getFacingNameLocalized(side.ordinal()),
                    getOutputRadiance(side)));
        }
        if (accessor.getNBTData()
            .getBoolean("radiantLoop")) {
            currentTip.add(StatCollector.translateToLocal("GT5U.waila.radiant.loop"));
        }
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
    public boolean isTeleporterCompatible() {
        return false;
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

    // Beams are recomputed after loading
    @Override
    public void saveNBTData(NBTTagCompound nbt) {}

    @Override
    public void loadNBTData(NBTTagCompound nbt) {}
}
