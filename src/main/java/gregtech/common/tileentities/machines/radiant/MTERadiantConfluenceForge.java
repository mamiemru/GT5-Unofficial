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
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.structure.error.StructureErrors;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.IGTHatchAdder;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.common.gui.modularui.multiblock.MTERadiantConfluenceForgeGui;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;

/**
 * Starts a recipe by consuming its ingredients, then waits for the exact set of radiant charges it needs. The charges
 * are taken all at once from every open chamber when the trigger hatch receives a redstone pulse.
 */
public class MTERadiantConfluenceForge extends MTEExtendedPowerMultiBlockBase<MTERadiantConfluenceForge>
    implements ISurvivalConstructable {

    private static final String STRUCTURE_PIECE_MAIN = "main";
    private static final Casings CASING = Casings.RadiantNaquadahAlloyCasing;
    /** Distance between the controller, in the bottom center of the front, and the sides. */
    private static final int RADIUS = 3;
    private static final int HEIGHT = 7;
    private static final int DEPTH = 7;

    private static final IStructureDefinition<MTERadiantConfluenceForge> STRUCTURE_DEFINITION = StructureDefinition
        .<MTERadiantConfluenceForge>builder()
        // spotless:off
        .addShape(
            STRUCTURE_PIECE_MAIN,
            new String[][] {
                { "CCCCCCC", "CCCCCCC", "CCCCCCC", "CCCCCCC", "CCCCCCC", "CCCCCCC", "CCC~CCC" },
                { "CCCCCCC", "C-----C", "C-----C", "C-----C", "C-----C", "C-----C", "CCCCCCC" },
                { "CCCCCCC", "C-----C", "C-----C", "C-----C", "C-----C", "C-----C", "CCCCCCC" },
                { "CCCCCCC", "C-----C", "C-----C", "C-----C", "C-----C", "C-----C", "CCCCCCC" },
                { "CCCCCCC", "C-----C", "C-----C", "C-----C", "C-----C", "C-----C", "CCCCCCC" },
                { "CCCCCCC", "C-----C", "C-----C", "C-----C", "C-----C", "C-----C", "CCCCCCC" },
                { "CCCCCCC", "CCCCCCC", "CCIIICC", "CCIIICC", "CCIIICC", "CCCCCCC", "CCCCCCC" } })
        // spotless:on
        .addElement(
            'C',
            buildHatchAdder(MTERadiantConfluenceForge.class)
                .atLeast(InputBus, InputHatch, OutputBus, OutputHatch, Energy.or(ExoticEnergy), ForgeHatch.Trigger)
                .casingIndex(CASING.getTextureId())
                .hint(1)
                .buildAndChain(CASING.asElement()))
        .addElement(
            'I',
            buildHatchAdder(MTERadiantConfluenceForge.class).atLeast(ForgeHatch.Intake)
                .casingIndex(CASING.getTextureId())
                .hint(2)
                .buildAndChain(CASING.asElement()))
        .build();

    private final List<MTEHatchRadiantIntake> intakes = new ArrayList<>();
    private final List<MTEHatchConfluenceTrigger> triggers = new ArrayList<>();

    /** Charges needed by the recipe that is being started */
    private RadiantDemand recipeDemand;
    /** Charges the forge is waiting for, or null if it isn't paused */
    private RadiantDemand awaited;
    private boolean triggerPowered;
    /** Demand and content of the last delivery if it failed, otherwise null */
    private RadiantDemand failedDemand;
    private RadiantDemand failedDelivery;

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
        if (intakes.isEmpty()) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_radiant_intake"));
        }
        if (triggers.size() != 1) {
            errors.add(StructureErrors.of("GT5U.gui.text.structure_error.need_exactly_one_confluence_trigger"));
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
        for (int i = 1; i <= 5; i++) {
            tt.addInfo(StatCollector.translateToLocal("gt.blockmachines.radiant.forge.tooltip." + i));
        }
        tt.beginStructureBlock(7, 7, 7, true)
            .addController(StatCollector.translateToLocal("gt.mbtt.structure.front_bottom_center"))
            .addCasing("0-212", CASING.getLocalizedName(), false)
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
            .addInputAny("1+", anyCasing, 1)
            .addOutputAny("1+", anyCasing, 1)
            .addEnergyHatch("1+", anyCasing, 1)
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
        return Integer.MAX_VALUE;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @Nonnull
            @Override
            protected CheckRecipeResult onRecipeStart(@Nonnull GTRecipe recipe) {
                recipeDemand = recipe.getMetadata(RecipeMaps.RADIANT_DEMAND);
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @NotNull
    @Override
    public CheckRecipeResult checkProcessing() {
        recipeDemand = null;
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
    }

    private void receiveDelivery() {
        final RadiantDemand delivery = RadiantDemand.ofCharges(
            intakes.stream()
                .mapToInt(MTEHatchRadiantIntake::takeCharge)
                .filter(radiance -> radiance > 0)
                .toArray());
        if (delivery.equals(awaited)) {
            failedDemand = null;
            failedDelivery = null;
            awaited = null;
        } else {
            failedDemand = awaited;
            failedDelivery = delivery;
            voidRecipe();
        }
        markDirty();
    }

    /** Drops the current recipe without turning the machine off. Its ingredients are already gone. */
    private void voidRecipe() {
        awaited = null;
        mOutputItems = null;
        mOutputFluids = null;
        lEUt = 0;
        mProgresstime = 0;
        mMaxProgresstime = 0;
        mEfficiencyIncrease = 0;
        scheduleRecipeCheckImmediate();
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        awaited = null;
        super.stopMachine(reason);
    }

    /** @return charges the forge is waiting for, empty if it isn't waiting */
    public String getAwaitedText() {
        return awaited == null ? "" : awaited.toString();
    }

    /** @return charges needed by the last delivery, empty if it didn't fail */
    public String getFailedDemandText() {
        return failedDemand == null ? "" : failedDemand.toString();
    }

    /** @return charges received by the last delivery if it failed, empty if there were none */
    public String getFailedDeliveryText() {
        return failedDelivery == null ? "" : failedDelivery.toString();
    }

    @Override
    public void saveNBTData(NBTTagCompound nbt) {
        super.saveNBTData(nbt);
        nbt.setBoolean("triggerPowered", triggerPowered);
        saveCharges(nbt, "awaitedCharges", awaited);
        saveCharges(nbt, "failedDemand", failedDemand);
        saveCharges(nbt, "failedDelivery", failedDelivery);
    }

    @Override
    public void loadNBTData(NBTTagCompound nbt) {
        super.loadNBTData(nbt);
        triggerPowered = nbt.getBoolean("triggerPowered");
        awaited = loadCharges(nbt, "awaitedCharges");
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
