package gregtech.common.gui.modularui.multiblock;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.value.sync.StringSyncValue;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.tileentities.machines.radiant.MTERadiantConfluenceForge;

public class MTERadiantConfluenceForgeGui extends MTEMultiBlockBaseGui<MTERadiantConfluenceForge> {

    public MTERadiantConfluenceForgeGui(MTERadiantConfluenceForge multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        final StringSyncValue awaited = new StringSyncValue(multiblock::getAwaitedText);
        final StringSyncValue failedDemand = new StringSyncValue(multiblock::getFailedDemandText);
        final StringSyncValue failedDelivery = new StringSyncValue(multiblock::getFailedDeliveryText);
        syncManager.syncValue("radiantAwaited", awaited);
        syncManager.syncValue("radiantFailedDemand", failedDemand);
        syncManager.syncValue("radiantFailedDelivery", failedDelivery);

        final BooleanSupplier isWaiting = () -> !awaited.getStringValue()
            .isEmpty();
        final BooleanSupplier hasFailed = () -> !failedDemand.getStringValue()
            .isEmpty();

        final ListWidget<IWidget, ?> list = super.createTerminalTextWidget(syncManager, parent);
        list.child(line(isWaiting, () -> StatCollector.translateToLocal("GT5U.gui.text.radiant.waiting")));
        list.child(line(isWaiting, () -> format("GT5U.gui.text.radiant.required", awaited)));
        list.child(line(hasFailed, () -> StatCollector.translateToLocal("GT5U.gui.text.radiant.failed")));
        list.child(line(hasFailed, () -> format("GT5U.gui.text.radiant.required", failedDemand)));
        list.child(line(hasFailed, () -> format("GT5U.gui.text.radiant.received", failedDelivery)));
        return list;
    }

    private static String format(String key, StringSyncValue charges) {
        final String text = charges.getStringValue();
        return StatCollector.translateToLocalFormatted(
            key,
            text.isEmpty() ? StatCollector.translateToLocal("GT5U.gui.text.radiant.none") : text);
    }

    private static IWidget line(BooleanSupplier visible, Supplier<String> text) {
        return IKey.dynamic(text)
            .asWidget()
            .setEnabledIf(widget -> visible.getAsBoolean())
            .marginBottom(2)
            .fullWidth();
    }
}
