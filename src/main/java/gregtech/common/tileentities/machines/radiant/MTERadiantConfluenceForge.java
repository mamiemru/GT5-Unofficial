package gregtech.common.tileentities.machines.radiant;

import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_TELEPORTER_ACTIVE_GLOW;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.ToIntFunction;

import javax.annotation.Nonnull;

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
import gregtech.api.enums.HatchElement;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.IGTHatchAdder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.api.util.shutdown.SimpleShutDownReason;
import gregtech.common.gui.modularui.multiblock.MTERadiantConfluenceForgeGui;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.misc.GTStructureChannels;

/**
 * Starts a recipe by consuming its ingredients, then waits for the exact set of radiant charges it needs. The charges
 * are taken all at once from every open chamber when the trigger hatch receives a redstone pulse.
 */
public class MTERadiantConfluenceForge extends MTEExtendedPowerMultiBlockBase<MTERadiantConfluenceForge>
    implements ISurvivalConstructable {

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final Casings CASING = Casings.RadiantNaquadahAlloyCasing;
    /** Distance between the controller, in the bottom center of the front, and the sides. */
    private static final int RADIUS = 5;
    private static final int HEIGHT = 12;
    private static final int DEPTH = 15;
    private static final int READY_CHECK_INTERVAL = 10;
    private static final ShutDownReason WRONG_DELIVERY = SimpleShutDownReason.ofCritical("wrong_radiant_delivery");

    private static final ShutDownReason RECIPE_DUMPED = SimpleShutDownReason.ofNormal("radiant_recipe_dumped");

    private static final CheckRecipeResult TIER_TOO_LOW = SimpleCheckRecipeResult.ofFailure("radiant_tier_too_low");

    private static final IStructureDefinition<MTERadiantConfluenceForge> STRUCTURE_DEFINITION = StructureDefinition
        .<MTERadiantConfluenceForge>builder()
        // spotless:off
        .addShape(
            STRUCTURE_PIECE_MAIN,
            new String[][] {
                { "           ", "           ", "    CCC    ", "   CCCCC   ", "  CCCCCCC  ", "  CCCCCCC  ", "  CCCCCCC  ", "   CCCCC   ", "    CCC    ", "           ", "           ", "     ~     " },
                { "           ", "    CCC    ", "   CCCCC   ", "  CCC-CCC  ", " CCC---CCC ", " CC-----CC ", " CCC---CCC ", "  CCC-CCC  ", "   CCCCC   ", "    CCC    ", "           ", "     F     " },
                { "    SSS    ", "  SSSSSSS  ", " SSS---SSS ", " SS-----SS ", "SS-------SS", "SS-------SS", "SS-------SS", " SS-----SS ", " SSS---SSS ", "  SSSSSSS  ", "    SSS    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", " FF CCC FF ", " FFFFFFFFF " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", "    CCC    ", "     F     " },
                { "    SSS    ", "  SSGGGSS  ", " SGG---GGS ", " SG-----GS ", "SG-------GS", "SG-------GS", "SG-------GS", " SG-----GS ", " SGG---GGS ", "  SSGGGSS  ", "    SSS    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", "    CCC    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", "    CCC    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", "    CCC    ", "     F     " },
                { "    SSS    ", "  SSGGGSS  ", " SGG---GGS ", " SG-----GS ", "SG-------GS", "SG-------GS", "SG-------GS", " SG-----GS ", " SGG---GGS ", "  SSGGGSS  ", "    SSS    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", "    CCC    ", "     F     " },
                { "    WWW    ", "  CC---CC  ", " CGG---GGC ", " CG-----GC ", "CG-------GC", "CG-------GC", "CG-------GC", " CG-----GC ", " CGG---GGC ", "  CCGGGCC  ", " FF CCC FF ", " FFFFFFFFF " },
                { "    SSS    ", "  SSSSSSS  ", " SSS---SSS ", " SS-----SS ", "SS-------SS", "SS-------SS", "SS-------SS", " SS-----SS ", " SSS---SSS ", "  SSSSSSS  ", "    SSS    ", "           " },
                { "           ", "    CCC    ", "   CCCCC   ", "  CCC-CCC  ", " CCC---CCC ", " CC-----CC ", " CCC---CCC ", "  CCC-CCC  ", "   CCCCC   ", "    CCC    ", "           ", "           " },
                { "           ", "           ", "    CCC    ", "   CCCCC   ", "  CCIIICC  ", "  CCIIICC  ", "  CCIIICC  ", "   CCCCC   ", "    CCC    ", "           ", "           ", "           " } })
        // spotless:on
        .addElement(
            'C',
            buildHatchAdder(MTERadiantConfluenceForge.class)
                .atLeast(
                    InputBus,
                    InputHatch,
                    OutputBus,
                    OutputHatch,
                    Energy.or(ExoticEnergy),
                    ForgeHatch.Trigger,
                    ForgeHatch.Sensor)
                .casingIndex(CASING.getTextureId())
                .hint(1)
                .buildAndChain(CASING.asElement()))
        .addElement(
            'I',
            buildHatchAdder(MTERadiantConfluenceForge.class).atLeast(ForgeHatch.Intake)
                .casingIndex(CASING.getTextureId())
                .hint(2)
                .buildAndChain(CASING.asElement()))
        .addElement(
            'S',
            GTStructureChannels.RADIANT_COIL.use(
                RadiantStructures.ofTiered(
                    RadiantTier::ofCoil,
                    tier -> tier.coil,
                    (forge, tier) -> forge.tier = tier,
                    forge -> forge.tier)))
        .addElement('G', Casings.RadiantHohlraumLining.asElement())
        .addElement('F', Casings.RadiantSupportFrame.asElement())
        .addElement('W', Casings.RadiantViewportGlass.asElement())
        .build();

    private final List<MTEHatchRadiantIntake> intakes = new ArrayList<>();
    private final List<MTEHatchConfluenceTrigger> triggers = new ArrayList<>();
    private final List<MTEHatchRadiantSensor> sensors = new ArrayList<>();

    /** Null until the structure has been checked */
    private RadiantTier tier;
    /** Charges needed by the recipe that is being started */
    private RadiantDemand recipeDemand;
    /** Charges the forge is waiting for, or null if it isn't paused */
    private RadiantDemand awaited;
    /** Radiance of the random beam of the current recipe, 0 if it has none */
    private int randomRadiance;
    private boolean triggerPowered;
    /** Demand and content of the delivery that turned the machine off, otherwise null */
    private RadiantDemand failedDemand;
    private RadiantDemand failedDelivery;

    private String readyCharges;
    private long lastReadyCheck;

    public MTERadiantConfluenceForge(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    private MTERadiantConfluenceForge(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTERadiantConfluenceForge(mName);
    }

    // region structure

    private boolean addIntake(IGregTechTileEntity tile, int casingIndex) {
        if (tile == null || !(tile.getMetaTileEntity() instanceof MTEHatchRadiantIntake intake)) return false;
        intake.updateTexture(casingIndex);
        return intakes.add(intake);
    }

    private boolean addTrigger(IGregTechTileEntity tile, int casingIndex) {
        if (tile == null || !(tile.getMetaTileEntity() instanceof MTEHatchConfluenceTrigger trigger)) return false;
        trigger.updateTexture(casingIndex);
        return triggers.add(trigger);
    }

    private boolean addSensor(IGregTechTileEntity tile, int casingIndex) {
        if (tile == null || !(tile.getMetaTileEntity() instanceof MTEHatchRadiantSensor sensor)) return false;
        sensor.updateTexture(casingIndex);
        return sensors.add(sensor);
    }

    private enum ForgeHatch implements IHatchElement<MTERadiantConfluenceForge> {

        Intake("gt.blockmachines.radiant.hatch.intake.name", MTERadiantConfluenceForge::addIntake,
            MTEHatchRadiantIntake.class) {

            @Override
            public long count(MTERadiantConfluenceForge forge) {
                return forge.intakes.size();
            }
        },
        Trigger("gt.blockmachines.radiant.hatch.trigger.name", MTERadiantConfluenceForge::addTrigger,
            MTEHatchConfluenceTrigger.class) {

            @Override
            public long count(MTERadiantConfluenceForge forge) {
                return forge.triggers.size();
            }
        },
        Sensor("gt.blockmachines.radiant.hatch.sensor.name", MTERadiantConfluenceForge::addSensor,
            MTEHatchRadiantSensor.class) {

            @Override
            public long count(MTERadiantConfluenceForge forge) {
                return forge.sensors.size();
            }
        };

        private final String langKey;
        private final IGTHatchAdder<MTERadiantConfluenceForge> adder;
        private final List<Class<? extends IMetaTileEntity>> classes;

        ForgeHatch(String langKey, IGTHatchAdder<MTERadiantConfluenceForge> adder,
            Class<? extends IMetaTileEntity> hatchClass) {
            this.langKey = langKey;
            this.adder = adder;
            this.classes = Collections.singletonList(hatchClass);
        }

        @Override
        public List<? extends Class<? extends IMetaTileEntity>> mteClasses() {
            return classes;
        }

        @Override
        public IGTHatchAdder<? super MTERadiantConfluenceForge> adder() {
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
        intakes.clear();
        triggers.clear();
        sensors.clear();
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        // always upright, isFullyLoaded relies on it
        return (direction, rotation, flip) -> direction.offsetY == 0 && rotation.isNotRotated()
            && !flip.isVerticallyFliped();
    }

    @Override
    public IStructureDefinition<MTERadiantConfluenceForge> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        tier = null;
        if (!checkPiece(STRUCTURE_PIECE_MAIN, RADIUS, HEIGHT - 1, 0, errors)) return;
        if (InputBus.count(this) + InputHatch.count(this) == 0) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_any_input"));
        }
        if (OutputBus.count(this) + OutputHatch.count(this) == 0) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_any_output"));
        }
        if (Energy.count(this) + ExoticEnergy.count(this) == 0) {
            errors.add(StructureErrors.missingHatch(HatchElement.Energy));
        }
        final StructureError energyError = RadiantStructures.checkEnergyTier(getExoticAndNormalEnergyHatchList(), tier);
        if (energyError != null) errors.add(energyError);
        if (intakes.isEmpty()) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_radiant_intake"));
        }
        if (triggers.size() != 1) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_exactly_one_confluence_trigger"));
        }
        if (sensors.size() != 1) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_exactly_one_radiant_sensor"));
        }
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(STRUCTURE_PIECE_MAIN, stackSize, hintsOnly, RADIUS, HEIGHT - 1, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            STRUCTURE_PIECE_MAIN,
            stackSize,
            RADIUS,
            HEIGHT - 1,
            0,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        final String anyCasing = StatCollector.translateToLocal("gt.blockmachines.radiant.chamber.tooltip.any_casing");
        final MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal("gt.blockmachines.radiant.forge.machinetype"));
        for (int i = 1; i <= 9; i++) {
            tt.addInfo(StatCollector.translateToLocal("gt.blockmachines.radiant.forge.tooltip." + i));
        }
        tt.addInfo(
            StatCollector.translateToLocalFormatted(
                "gt.blockmachines.radiant.forge.tooltip.overclock",
                RadiantOverclock.BASE_PARALLEL,
                RadiantOverclock.MIN_DURATION / 20))
            .beginStructureBlock(2 * RADIUS + 1, HEIGHT, DEPTH, true)
            .addController(StatCollector.translateToLocal("gt.mbtt.structure.front_bottom_center"))
            .addCasing("0-337", CASING.getLocalizedName(), false)
            .addCasing("160", Casings.RadiantFocusingCoilUHV.getLocalizedName(), false)
            .addCasing("195", Casings.RadiantHohlraumLining.getLocalizedName(), false)
            .addCasing("35", Casings.RadiantSupportFrame.getLocalizedName(), false)
            .addCasing("21", Casings.RadiantViewportGlass.getLocalizedName(), false)
            .addMiscHatch(
                "1-9",
                StatCollector.translateToLocal("gt.blockmachines.radiant.hatch.intake.name"),
                StatCollector.translateToLocal("gt.blockmachines.radiant.forge.tooltip.intake_position"),
                2)
            .addMiscHatch(
                "1",
                StatCollector.translateToLocal("gt.blockmachines.radiant.hatch.trigger.name"),
                anyCasing,
                1)
            .addMiscHatch(
                "1",
                StatCollector.translateToLocal("gt.blockmachines.radiant.hatch.sensor.name"),
                anyCasing,
                1)
            .addInputAny("1+", anyCasing, 1)
            .addOutputAny("1+", anyCasing, 1)
            .addEnergyHatch("1+", anyCasing, 1)
            .addSubChannelUsage(GTStructureChannels.RADIANT_COIL)
            .toolTipFinisher();
        return tt;
    }

    // endregion

    // region logic

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.radiantConfluenceRecipes;
    }

    @Override
    public int getMaxParallelRecipes() {
        // more are possible with enough energy, see createProcessingLogic
        return RadiantOverclock.BASE_PARALLEL;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @Nonnull
            @Override
            protected CheckRecipeResult validateRecipe(@Nonnull GTRecipe recipe) {
                final RadiantTier required = RadiantTier.ofRecipe(recipe.mEUt);
                if (tier == null || required == null || tier.compareTo(required) < 0) return TIER_TOO_LOW;
                setSpeedBonus(tier.durationModifier);
                // easier recipes cost as much energy as those of the forge's own tier, and don't get more parallels
                final long tierEUt = Math.max(recipe.mEUt, GTValues.VP[tier.voltage]);
                final double tierCost = (double) tierEUt / recipe.mEUt;
                setEuModifier(tierCost);
                maxParallel = getTrueParallel();
                // a lower limit was set by the player
                if (maxParallel >= RadiantOverclock.BASE_PARALLEL) {
                    final int powered = RadiantOverclock
                        .getMaxParallel(recipe.mDuration, tierEUt, availableVoltage * availableAmperage);
                    // the cost depends on the parallels that really run
                    final int supplied = (int) recipe.maxParallelCalculatedByInputs(powered, inputFluids, inputItems);
                    maxParallel = Math.max(RadiantOverclock.BASE_PARALLEL, supplied);
                    setEuModifier(tierCost * RadiantOverclock.getEUtModifier(maxParallel));
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @Nonnull
            @Override
            protected OverclockCalculator createOverclockCalculator(@Nonnull GTRecipe recipe) {
                return super.createOverclockCalculator(recipe)
                    .setMaxOverclocks(RadiantOverclock.getMaxOverclocks(recipe.mDuration));
            }

            @Nonnull
            @Override
            protected CheckRecipeResult onRecipeStart(@Nonnull GTRecipe recipe) {
                final RadiantBeams beams = recipe.getMetadata(RecipeMaps.RADIANT_BEAMS);
                if (beams == null) return CheckRecipeResultRegistry.SUCCESSFUL;
                randomRadiance = beams.roll(getBaseMetaTileEntity().getWorld().rand);
                recipeDemand = randomRadiance > 0 ? beams.getFixed()
                    .plusCharge(randomRadiance) : beams.getFixed();
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        recipeDemand = null;
        randomRadiance = 0;
        final CheckRecipeResult result = super.checkProcessing();
        awaited = result.wasSuccessful() ? recipeDemand : null;
        return result;
    }

    @Override
    protected void incrementProgressTime() {
        // energy is still used during the pause
        if (awaited == null) super.incrementProgressTime();
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        if (!baseMetaTileEntity.isServerSide()) {
            super.onPostTick(baseMetaTileEntity, tick);
            return;
        }
        // Pause instead of failing the structure check, which would void the recipe
        if (!RadiantStructures.isFullyLoaded(baseMetaTileEntity, RADIUS, DEPTH)) return;

        // a pulse sent before the pause has started must not count
        final RadiantDemand awaitedBefore = awaited;
        super.onPostTick(baseMetaTileEntity, tick);
        if (mStartUpCheck >= 0 || !mMachine || triggers.isEmpty()) return;

        final boolean powered = triggers.get(0)
            .isPowered();
        final boolean pulse = powered && !triggerPowered;
        triggerPowered = powered;
        if (pulse && awaited != null && awaited == awaitedBefore) receiveDelivery();

        final int signal = getAwaitedRandomRadiance();
        sensors.forEach(sensor -> sensor.setRadiance(signal));
    }

    private void receiveDelivery() {
        final RadiantDemand delivery = collectCharges(MTEHatchRadiantIntake::takeCharge);
        if (delivery.equals(awaited)) {
            awaited = null;
        } else {
            failedDemand = awaited;
            failedDelivery = delivery;
            // the ingredients are already gone
            stopMachine(WRONG_DELIVERY);
        }
        markDirty();
    }

    private RadiantDemand collectCharges(ToIntFunction<MTEHatchRadiantIntake> getter) {
        return RadiantDemand.ofCharges(
            intakes.stream()
                .mapToInt(getter)
                .filter(radiance -> radiance > 0)
                .toArray());
    }

    /** The result of a failed delivery stays visible until the machine is turned on again. */
    @Override
    public void onEnableWorking() {
        super.onEnableWorking();
        failedDemand = null;
        failedDelivery = null;
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        awaited = null;
        super.stopMachine(reason);
    }

    /**
     * Voids the current recipe with its ingredients. The forge turns off instead of consuming the same ones again, and
     * the
     * charges stay in their chambers.
     */
    public void dumpRecipe() {
        if (mMaxProgresstime <= 0) return;
        stopMachine(RECIPE_DUMPED);
        markDirty();
    }

    /** @return ordinal of the {@link RadiantTier}, -1 if the forge isn't formed */
    public int getTierOrdinal() {
        return mMachine && tier != null ? tier.ordinal() : -1;
    }

    /** @return charges the forge is waiting for, empty if it isn't waiting */
    public String getAwaitedCharges() {
        return awaited == null ? "" : RadiantChecklist.encode(awaited);
    }

    /**
     * Follows every conduit, so only to be used while the GUI is open.
     *
     * @return charges the forge would receive if it was triggered now, empty if there are none or if it isn't waiting
     */
    public String getReadyCharges() {
        final IGregTechTileEntity base = getBaseMetaTileEntity();
        if (awaited == null || base == null || !base.isServerSide()) return "";
        final long time = base.getWorld()
            .getTotalWorldTime();
        if (readyCharges == null || Math.abs(time - lastReadyCheck) >= READY_CHECK_INTERVAL) {
            lastReadyCheck = time;
            readyCharges = RadiantChecklist.encode(collectCharges(MTEHatchRadiantIntake::peekCharge));
        }
        return readyCharges;
    }

    /** @return radiance of the random beam the forge is waiting for, 0 if there is none */
    public int getAwaitedRandomRadiance() {
        return awaited == null ? 0 : randomRadiance;
    }

    /** @return charges needed by the last delivery, empty if it didn't fail */
    public String getFailedDemand() {
        return failedDemand == null ? "" : RadiantChecklist.encode(failedDemand);
    }

    /** @return charges received by the last delivery if it failed, empty if there were none */
    public String getFailedDelivery() {
        return failedDelivery == null ? "" : RadiantChecklist.encode(failedDelivery);
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setBoolean("triggerPowered", triggerPowered);
        saveCharges(nbt, "awaitedCharges", awaited);
        nbt.setInteger("randomRadiance", randomRadiance);
        saveCharges(nbt, "failedDemand", failedDemand);
        saveCharges(nbt, "failedDelivery", failedDelivery);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        triggerPowered = nbt.getBoolean("triggerPowered");
        awaited = loadCharges(nbt, "awaitedCharges");
        randomRadiance = nbt.getInteger("randomRadiance");
        failedDemand = loadCharges(nbt, "failedDemand");
        failedDelivery = loadCharges(nbt, "failedDelivery");
    }

    private static void saveCharges(NBTTagCompound nbt, String key, RadiantDemand charges) {
        if (charges != null) nbt.setIntArray(key, charges.toArray());
    }

    private static RadiantDemand loadCharges(NBTTagCompound nbt, String key) {
        return nbt.hasKey(key) ? RadiantDemand.ofCharges(nbt.getIntArray(key)) : null;
    }

    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    // endregion

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTERadiantConfluenceForgeGui(this);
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
