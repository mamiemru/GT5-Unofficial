package gregtech.common.gui.modularui.multiblock;

import static gregtech.api.metatileentity.BaseTileEntity.TOOLTIP_DELAY;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.network.NetworkUtils;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.InteractionSyncHandler;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widgets.ButtonWidget;
import com.cleanroommc.modularui.widgets.ListWidget;
import com.cleanroommc.modularui.widgets.layout.Flow;

import gregtech.api.modularui2.GTGuiTextures;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.gui.modularui.widget.RadiantChecklistDrawable;
import gregtech.common.tileentities.machines.radiant.MTERadiantConfluenceForge;
import gregtech.common.tileentities.machines.radiant.RadiantChecklist;
import gregtech.common.tileentities.machines.radiant.RadiantTier;

public class MTERadiantConfluenceForgeGui extends MTEMultiBlockBaseGui<MTERadiantConfluenceForge> {

    /** Same as in RadiantTileRenderer, which only exists on the client */
    private static final int NEEDED_TILE_HEIGHT = 21;
    private static final int EXTRA_TILE_HEIGHT = 12;

    public MTERadiantConfluenceForgeGui(MTERadiantConfluenceForge multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        final StringSyncValue awaited = new StringSyncValue(multiblock::getAwaitedCharges);
        final StringSyncValue failedDemand = new StringSyncValue(multiblock::getFailedDemand);
        final StringSyncValue failedDelivery = new StringSyncValue(multiblock::getFailedDelivery);
        final IntSyncValue random = new IntSyncValue(multiblock::getAwaitedRandomRadiance);
        final StringSyncValue ready = new StringSyncValue(multiblock::getReadyCharges);
        syncManager.syncValue("radiantAwaited", awaited);
        syncManager.syncValue("radiantReady", ready);
        syncManager.syncValue("radiantRandom", random);
        syncManager.syncValue("radiantFailedDemand", failedDemand);
        syncManager.syncValue("radiantFailedDelivery", failedDelivery);

        final BooleanSupplier isWaiting = () -> !awaited.getStringValue()
            .isEmpty();
        final BooleanSupplier hasFailed = () -> !failedDemand.getStringValue()
            .isEmpty();

        final IntSyncValue tier = new IntSyncValue(multiblock::getTierOrdinal);
        syncManager.syncValue("radiantTier", tier);

        final ListWidget<IWidget, ?> list = super.createTerminalTextWidget(syncManager, parent);
        list.child(line(() -> tier.getIntValue() >= 0, () -> RadiantTier.getText(tier.getIntValue())));
        final Supplier<RadiantChecklist> checklist = () -> new RadiantChecklist(
            awaited.getStringValue(),
            ready.getStringValue(),
            random.getIntValue());
        addChecklist(list, isWaiting, checklist);
        list.child(
            line(
                () -> isWaiting.getAsBoolean() && checklist.get()
                    .isExact(),
                () -> StatCollector.translateToLocal("GT5U.gui.text.radiant.ready")));

        final Supplier<RadiantChecklist> failed = () -> new RadiantChecklist(
            failedDemand.getStringValue(),
            failedDelivery.getStringValue(),
            0);
        // the reason of the shutdown is already displayed above
        addChecklist(list, hasFailed, failed);
        return list;
    }

    @Override
    protected Flow createRightPanelGapRow(ModularPanel parent, PanelSyncManager syncManager) {
        final InteractionSyncHandler dump = new InteractionSyncHandler()
            .setOnMousePressed(mouse -> { if (!NetworkUtils.isClient()) multiblock.dumpRecipe(); });
        return super.createRightPanelGapRow(parent, syncManager).child(
            new ButtonWidget<>().marginLeft(4)
                .syncHandler(dump)
                .overlay(GTGuiTextures.TT_OVERLAY_BUTTON_TRASH_CAN)
                .tooltipBuilder(tooltip -> {
                    tooltip.addLine(IKey.lang("GT5U.gui.button.radiant.dump_recipe"));
                    tooltip.addLine(IKey.lang("GT5U.gui.button.radiant.dump_recipe.info"));
                })
                .tooltipShowUpTimer(TOOLTIP_DELAY));
    }

    private static void addChecklist(ListWidget<IWidget, ?> list, BooleanSupplier visible,
        Supplier<RadiantChecklist> checklist) {
        final BooleanSupplier hasExtra = () -> visible.getAsBoolean() && !checklist.get()
            .getExtra()
            .isEmpty();
        list.child(tiles(visible, new RadiantChecklistDrawable(checklist, false), NEEDED_TILE_HEIGHT));
        list.child(line(hasExtra, () -> StatCollector.translateToLocal("GT5U.gui.text.radiant.extra")));
        list.child(tiles(hasExtra, new RadiantChecklistDrawable(checklist, true), EXTRA_TILE_HEIGHT));
    }

    private static IWidget tiles(BooleanSupplier visible, RadiantChecklistDrawable tiles, int height) {
        return tiles.asWidget()
            .setEnabledIf(widget -> visible.getAsBoolean())
            .marginBottom(2)
            .fullWidth()
            .height(height);
    }

    private static IWidget line(BooleanSupplier visible, Supplier<String> text) {
        return IKey.dynamic(text)
            .asWidget()
            .setEnabledIf(widget -> visible.getAsBoolean())
            .marginBottom(2)
            .fullWidth();
    }
}
