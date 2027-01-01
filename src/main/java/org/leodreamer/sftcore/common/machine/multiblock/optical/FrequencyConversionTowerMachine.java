package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.block.TunedCrystalBlock;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.common.mui.GTByteBufAdapters;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.GTValues.ZPM;

public final class FrequencyConversionTowerMachine extends PoweredOpticalRouterMachine {

    /** The smallest integral exchange that preserves optical power in either direction. */
    private record Conversion(OpticalFlux input, OpticalFlux output, Component label) {

        static Conversion between(OpticalBand from, OpticalBand to) {
            long watts = Math.max(from.wattsPerFlux(), to.wattsPerFlux());
            var input = new OpticalFlux(from, Math.toIntExact(watts / from.wattsPerFlux()));
            var output = new OpticalFlux(to, Math.toIntExact(watts / to.wattsPerFlux()));
            var label = Component.literal(input.flux() + "Φ ").append(from.label())
                .append(" → " + output.flux() + "Φ ").append(to.label());
            return new Conversion(input, output, label);
        }
    }

    private @Nullable Conversion conversion;

    public FrequencyConversionTowerMachine(BlockEntityCreationInfo info) {
        super(info, V[ZPM]);
    }

    @Override
    protected void connect() {
        super.connect();
        conversion = null;
        var ports = getOpticalPorts();
        if (!ports.canRoute()) {
            return;
        }
        var input = ports.getInputs().getFirst();
        var output = ports.getOutputs().getFirst();
        var front = getFrontFacing();
        input.setFrontFacing(front);
        output.setFrontFacing(front.getOpposite());
        // The pattern has already checked the entire column directly behind each window.
        var from = getLevel().getBlockState(input.getBlockPos().relative(front.getOpposite()));
        var to = getLevel().getBlockState(output.getBlockPos().relative(front));
        if (from.getBlock() instanceof TunedCrystalBlock a && to.getBlock() instanceof TunedCrystalBlock b) {
            conversion = Conversion.between(a.getBand(), b.getBand());
        }
    }

    @Override
    protected void disconnect() {
        conversion = null;
        super.disconnect();
    }

    @Override
    protected void route() {
        var beam = getOpticalPorts().getInputs().getFirst().beam();
        var output = getOpticalPorts().getOutputs().getFirst();
        if (
            conversion == null || beam == null || !output.isWorkingEnabled() ||
                beam.light().band() != conversion.input().band() || beam.visited().contains(getBlockPos())
        ) {
            stopRouting();
            return;
        }

        int incoming = beam.light().flux() / conversion.input().flux();
        int outgoing = Integer.MAX_VALUE / conversion.output().flux();
        int parallel = (int) poweredGroups(Math.min(incoming, outgoing), conversion.input().watts());
        var light = conversion.output();
        output.emit(
            parallel == 0 ? null :
                beam.reemit(getBlockPos(), output.getFrontFacing(), light.withFlux(parallel * light.flux()))
        );
    }

    public Component getConversionLabel() {
        return conversion == null ? CommonComponents.EMPTY : conversion.label();
    }

    private int parallel() {
        var outputs = getOpticalPorts().getOutputs();
        return conversion == null || outputs.isEmpty() ? 0 : outputs.getFirst().getFlux() / conversion.output().flux();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        // GT's JSON comparator expects an object, but an unformed tower sends an empty string.
        var label = GenericSyncValue.<FriendlyByteBuf, Component>builder(Component.class)
            .adapter(GTByteBufAdapters.COMPONENT)
            .getter(this::getConversionLabel)
            .copyImmutable().equalsDefault().build();
        var count = new IntSyncValue(this::parallel);
        syncManager.syncValue("conversion", label);
        syncManager.syncValue("parallel", count);
        widgets.addFirst(
            Text.dynamic(
                () -> count.getIntValue() > 1 ?
                    label.getValue().copy().append(" × " + count.getIntValue()) : label.getValue()
            ).asWidget()
        );
        return widgets;
    }
}
