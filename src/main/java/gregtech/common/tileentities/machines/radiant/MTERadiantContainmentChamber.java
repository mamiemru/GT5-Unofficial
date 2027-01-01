package gregtech.common.tileentities.machines.radiant;

import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE_GLOW;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import gregtech.api.casing.Casings;
import gregtech.api.enums.GTValues;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEEnhancedMultiBlockBase;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.IGTHatchAdder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.common.gui.modularui.multiblock.MTERadiantContainmentChamberGui;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.misc.GTStructureChannels;

/**
 * Turns a stable free beam into a single sealed charge, which only survives as long as the chamber is running.
 */
public class MTERadiantContainmentChamber extends MTEEnhancedMultiBlockBase<MTERadiantContainmentChamber>
    implements ISurvivalConstructable {

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final Casings CASING = Casings.RadiantNaquadahAlloyCasing;
    /** The chamber runs in short cycles that only consume energy. */
    private static final int CYCLE_TIME = 20;
    private static final int LINK_CHECK_INTERVAL = 20;
    /** Distance between the controller, in the center of the front, and the sides. */
    private static final int RADIUS = 3;
    private static final int HEIGHT = 8;
    /** Distance between the controller and the top, the base is below it. */
    private static final int CONTROLLER_OFFSET = 5;
    private static final int DEPTH = 13;

    private static final IStructureDefinition<MTERadiantContainmentChamber> STRUCTURE_DEFINITION = StructureDefinition
        .<MTERadiantContainmentChamber>builder()
        // spotless:off
        .addShape(
            STRUCTURE_PIECE_MAIN,
            new String[][] {
                { "       ", "  CCC  ", " CCCCC ", " CCRCC ", " CCCCC ", "  C~C  ", "       ", "   F   " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "  WWW  ", " W---W ", "S-----S", "S-----S", "S-----S", " S---S ", "  SSS  ", " FFFFF " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "       ", "       ", "  FFF  ", "  F-F  ", "  FFF  ", "       ", "       ", "   F   " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "  WWW  ", " W---W ", "S-----S", "S-----S", "S-----S", " S---S ", "  SSS  ", "   F   " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "       ", "       ", "  FFF  ", "  F-F  ", "  FFF  ", "       ", "       ", "   F   " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "  WWW  ", " W---W ", "S-----S", "S-----S", "S-----S", " S---S ", "  SSS  ", " FFFFF " },
                { "       ", " MMMMM ", " M---M ", " M---M ", " M---M ", " MMMMM ", "       ", "   F   " },
                { "       ", "  CCC  ", " CCCCC ", " CCRCC ", " CCCCC ", "  CCC  ", "       ", "   F   " } })

        // spotless:on
        .addElement(
            'C',
            buildHatchAdder(MTERadiantContainmentChamber.class).atLeast(Energy)
                .casingIndex(CASING.getTextureId())
                .hint(1)
                .buildAndChain(CASING.asElement()))
        .addElement(
            'R',
            buildHatchAdder(MTERadiantContainmentChamber.class).atLeast(ChamberHatch.Receptor, ChamberHatch.Release)
                .casingIndex(CASING.getTextureId())
                .hint(2)
                .exclusive()
                .build())
        .addElement(
            'M',
            GTStructureChannels.RADIANT_SHELL.use(
                RadiantStructures.ofTiered(
                    RadiantTier::ofShell,
                    tier -> tier.shell,
                    (chamber, tier) -> chamber.tier = tier,
                    chamber -> chamber.tier)))
        // only the shells set the tier, coils of any tier can be reused
        .addElement('S', RadiantStructures.ofAnyCoil())
        .addElement('F', Casings.RadiantSupportFrame.asElement())
        .addElement('W', Casings.RadiantViewportGlass.asElement())
        .build();

    private final List<MTEHatchRadiantReceptor> receptors = new ArrayList<>();
    private final List<MTEHatchRadiantRelease> releases = new ArrayList<>();
    private final RadiantCharge charge = new RadiantCharge();

    /** Null until the structure has been checked */
    private RadiantTier tier;

    private RadiantConduitPath.Status linkStatus = RadiantConduitPath.Status.NOT_CONNECTED;
    private long lastLinkCheck = Long.MIN_VALUE;

    public MTERadiantContainmentChamber(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    private MTERadiantContainmentChamber(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantContainmentChamber(mName);
    }

    // region structure

    private boolean addReceptor(IGregTechTileEntity tile, int casingIndex) {
        if (tile == null || !(tile.getMetaTileEntity() instanceof MTEHatchRadiantReceptor receptor)) return false;
        receptor.updateTexture(casingIndex);
        return receptors.add(receptor);
    }

    private boolean addRelease(IGregTechTileEntity tile, int casingIndex) {
        if (tile == null || !(tile.getMetaTileEntity() instanceof MTEHatchRadiantRelease release)) return false;
        release.updateTexture(casingIndex);
        return releases.add(release);
    }

    private enum ChamberHatch implements IHatchElement<MTERadiantContainmentChamber> {

        Receptor("receptor", MTERadiantContainmentChamber::addReceptor, MTEHatchRadiantReceptor.class) {

            @Override
            public long count(MTERadiantContainmentChamber chamber) {
                return chamber.receptors.size();
            }
        },
        Release("release", MTERadiantContainmentChamber::addRelease, MTEHatchRadiantRelease.class) {

            @Override
            public long count(MTERadiantContainmentChamber chamber) {
                return chamber.releases.size();
            }
        };

        private final String langKey;
        private final IGTHatchAdder<MTERadiantContainmentChamber> adder;
        private final List<Class<? extends IMetaTileEntity>> classes;

        ChamberHatch(String key, IGTHatchAdder<MTERadiantContainmentChamber> adder,
            Class<? extends IMetaTileEntity> hatchClass) {
            this.langKey = "gt.blockmachines.radiant.hatch." + key + ".name";
            this.adder = adder;
            this.classes = Collections.singletonList(hatchClass);
        }

        @Override
        public List<? extends Class<? extends IMetaTileEntity>> mteClasses() {
            return classes;
        }

        @Override
        public IGTHatchAdder<? super MTERadiantContainmentChamber> adder() {
            return adder;
        }

        @Override
        public String getDisplayName() {
            return StatCollector.translateToLocal(langKey);
        }

        @Override
        public String getDescriptionLangKey() {
            return langKey;
        }
    }

    @Override
    public void clearHatches() {
        super.clearHatches();
        receptors.clear();
        releases.clear();
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        // always upright, isFullyLoaded relies on it
        return (direction, rotation, flip) -> direction.offsetY == 0 && rotation.isNotRotated()
            && !flip.isVerticallyFliped();
    }

    @Override
    public IStructureDefinition<MTERadiantContainmentChamber> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        tier = null;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, RADIUS, CONTROLLER_OFFSET, 0, errors)) return;
        checkHatchExact(errors, Energy, 1);
        final StructureError energyError = RadiantStructures.checkEnergyTier(getExoticAndNormalEnergyHatchList(), tier);
        if (energyError != null) errors.add(energyError);
        if (receptors.size() != 1) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_exactly_one_radiant_receptor"));
        }
        if (releases.size() != 1) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_exactly_one_radiant_release"));
        }
        if (errors.isEmpty()) {
            releases.get(0)
                .setChamber(this);
        }
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, RADIUS, CONTROLLER_OFFSET, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            RADIUS,
            CONTROLLER_OFFSET,
            0,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final String anyCasing = StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.tooltip.any_casing");
        final String radiantPosition = StatCollector
            .translateToLocal("gt.blockmachines.radiant.chamber.tooltip.radiant_position");
        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.machinetype"))
            .addInfo(StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.tooltip.1"))
            .addInfo(
                StatCollector.translateToLocalFormatted(
                    "gt.blockmachines.radiant.chamber.tooltip.2",
                    RadiantTier.UHV.fillTime / 20,
                    RadiantTier.UEV.fillTime / 20,
                    RadiantTier.UIV.fillTime / 20,
                    RadiantTier.UMV.fillTime / 20,
                    RadiantTier.UXV.fillTime / 20))
            .addInfo(StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.tooltip.3"))
            .addInfo(StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.tooltip.4"))
            .beginStructureBlock(2 * RADIUS + 1, HEIGHT, DEPTH, true)
            .addController(StatCollector.translateToLocal("gt.mbtt.structure.front_bottom_center"))
            .addCasing("38", CASING.getLocalizedName(), false)
            .addCasing("96", Casings.RadiantCavityShellUHV.getLocalizedName(), false)
            .addCasing("33", Casings.RadiantFocusingCoilUHV.getLocalizedName(), false)
            .addCasing("37", Casings.RadiantSupportFrame.getLocalizedName(), false)
            .addCasing("15", Casings.RadiantViewportGlass.getLocalizedName(), false)
            .addMiscHatch(
                "1",
                StatCollector.translateToLocal("gt.blockmachines.radiant.hatch.receptor.name"),
                radiantPosition,
                2)
            .addMiscHatch(
                "1",
                StatCollector.translateToLocal("gt.blockmachines.radiant.hatch.release.name"),
                radiantPosition,
                2)
            .addEnergyHatch("1", anyCasing, 1)
            .addSubChannelUsage(GTStructureChannels.RADIANT_SHELL)
            .toolTipFinisher();
        return tt;
    }

    // endregion

    // region logic

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        mMaxProgresstime = CYCLE_TIME;
        mEUt = (int) -GTValues.VP[tier.voltage];
        mEfficiency = 10_000;
        mEfficiencyIncrease = 10_000;
        return CheckRecipeResultRegistry.SUCCESSFUL;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        // Pause instead of failing the structure check, which would void the charge
        if (baseMetaTileEntity.isServerSide() && !RadiantStructures.isFullyLoaded(baseMetaTileEntity, RADIUS, DEPTH))
            return;
        super.onPostTick(baseMetaTileEntity, tick);
        // Nothing runs until the first structure check after loading, which must not count as being turned off
        if (!baseMetaTileEntity.isServerSide() || mStartUpCheck >= 0) return;
        if (mMachine && tier != null && mMaxProgresstime > 0 && !receptors.isEmpty()) {
            charge.tick(
                receptors.get(0)
                    .getRadiance(),
                tier.fillTime);
        } else {
            charge.clear();
        }
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        super.stopMachine(reason);
        charge.clear();
    }

    /** @return radiance of the stored charge, 0 if there is none */
    public int getCharge() {
        return charge.getRadiance();
    }

    /** @return whether the forge can take the charge */
    public boolean isOpen() {
        return mMachine && !releases.isEmpty()
            && releases.get(0)
                .isOpen();
    }

    public int getFillPercentage() {
        return tier == null ? 0 : charge.getFillPercentage(tier.fillTime);
    }

    /** @return ordinal of the {@link RadiantTier}, -1 if the chamber isn't formed */
    public int getTierOrdinal() {
        return mMachine && tier != null ? tier.ordinal() : -1;
    }

    boolean isReleasedBy(MTEHatchRadiantRelease release) {
        return isValid() && mMachine && releases.contains(release);
    }

    /** @return radiance of the charge that was stored, 0 if there was none */
    int takeCharge() {
        final int radiance = charge.getRadiance();
        if (radiance > 0) {
            charge.clear();
            markDirty();
        }
        return radiance;
    }

    /** Voids the stored charge, the chamber then fills again with the beam it receives. */
    public void dumpCharge() {
        charge.clear();
        markDirty();
    }

    /** Purely informative, the forge does its own check when it needs the charge. */
    public RadiantConduitPath.Status getLinkStatus() {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        if (base == null || !base.isServerSide()) return linkStatus;
        final long time = base.getWorld()
            .getTotalWorldTime();
        if (lastLinkCheck != Long.MIN_VALUE && Math.abs(time - lastLinkCheck) < LINK_CHECK_INTERVAL) return linkStatus;
        lastLinkCheck = time;
        linkStatus = findLinkStatus();
        return linkStatus;
    }

    private RadiantConduitPath.Status findLinkStatus() {
        if (!mMachine || releases.isEmpty()) return RadiantConduitPath.Status.NOT_CONNECTED;
        final IGregTechTileEntity release = releases.get(0)
            .getBaseMetaTileEntity();
        if (release == null) return RadiantConduitPath.Status.NOT_CONNECTED;
        final RadiantConduitPath.Result result = RadiantConduitPath.trace(
            release.getWorld(),
            release.getXCoord(),
            release.getYCoord(),
            release.getZCoord(),
            release.getFrontFacing());
        if (result.status() != RadiantConduitPath.Status.CONNECTED) return result.status();
        return release.getIGregTechTileEntity(result.x(), result.y(), result.z())
            .getMetaTileEntity() instanceof MTEHatchRadiantIntake ? RadiantConduitPath.Status.CONNECTED
                : RadiantConduitPath.Status.NOT_CONNECTED;
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        charge.save(nbt);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        charge.load(nbt);
    }

    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    @Override
    public boolean doRandomMaintenanceDamage() {
        return true;
    }

    // endregion

    @Override
    public boolean showRecipeTextInGUI() {
        return false;
    }

    @Override
    public boolean supportsPowerPanel() {
        return false;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTERadiantContainmentChamberGui(this);
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        final ITexture casing = CASING.getCasingTexture();
        if (side != facing) return new ITexture[] { casing };
        // placeholder overlays
        if (!active) return new ITexture[] { casing, TextureFactory.builder()
            .addIcon(OVERLAY_TELEPORTER)
            .extFacing()
            .build() };
        return new ITexture[] { casing, TextureFactory.builder()
            .addIcon(OVERLAY_TELEPORTER_ACTIVE)
            .extFacing()
            .build(),
            TextureFactory.builder()
                .addIcon(OVERLAY_TELEPORTER_ACTIVE_GLOW)
                .extFacing()
                .glow()
                .build() };
    }
}
