package gregtech.common.gui.modularui.multiblock;

import java.util.function.Supplier;

import net.minecraft.util.StatCollector;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.api.widget.IWidget;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.value.sync.BooleanSyncValue;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widgets.ListWidget;

import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.tileentities.machines.radiant.MTERadiantContainmentChamber;
import gregtech.common.tileentities.machines.radiant.RadiantConduitPath;
import gregtech.common.tileentities.machines.radiant.RadiantTier;

public class MTERadiantContainmentChamberGui extends MTEMultiBlockBaseGui<MTERadiantContainmentChamber> {

    public MTERadiantContainmentChamberGui(MTERadiantContainmentChamber multiblock) {
        super(multiblock);
    }

    @Override
    protected ListWidget<IWidget, ?> createTerminalTextWidget(PanelSyncManager syncManager, ModularPanel parent) {
        final IntSyncValue charge = new IntSyncValue(multiblock::getCharge);
        final IntSyncValue fill = new IntSyncValue(multiblock::getFillPercentage);
        final IntSyncValue link = new IntSyncValue(
            () -> multiblock.getLinkStatus()
                .ordinal());
        syncManager.syncValue("radiantCharge", charge);
        syncManager.syncValue("radiantFill", fill);
        final BooleanSyncValue open = new BooleanSyncValue(multiblock::isOpen);
        syncManager.syncValue("radiantLink", link);
        syncManager.syncValue("radiantOpen", open);

        final IntSyncValue tier = new IntSyncValue(multiblock::getTierOrdinal);
        syncManager.syncValue("radiantTier", tier);

        final ListWidget<IWidget, ?> list = super.createTerminalTextWidget(syncManager, parent);
        list.child(line(() -> RadiantTier.getText(tier.getIntValue())));
        list.child(line(() -> getChargeText(charge.getIntValue(), fill.getIntValue())));
        list.child(
            line(() -> StatCollector.translateToLocal(switch (RadiantConduitPath.Status.values()[link.getIntValue()]) {
            case CONNECTED -> "GT5U.gui.text.radiant.connected";
            case TOO_FAR -> "GT5U.gui.text.radiant.too_far";
            case NOT_CONNECTED -> "GT5U.gui.text.radiant.not_connected";
            })));
        list.child(
            line(
                () -> StatCollector.translateToLocal(
                    open.getBoolValue() ? "GT5U.gui.text.radiant.open" : "GT5U.gui.text.radiant.closed")));
        return list;
    }

    private static String getChargeText(int charge, int fill) {
        if (charge > 0) return StatCollector.translateToLocalFormatted("GT5U.gui.text.radiant.charge", charge);
        if (fill > 0) return StatCollector.translateToLocalFormatted("GT5U.gui.text.radiant.filling", fill);
        return StatCollector.translateToLocal("GT5U.gui.text.radiant.empty");
    }

    private static IWidget line(Supplier<String> text) {
        return IKey.dynamic(text)
            .asWidget()
            .marginBottom(2)
            .fullWidth();
    }
}
