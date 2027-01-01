package org.leodreamer.sftcore.common.machine.multiblock.optical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.optics.OpticalBeam;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.EnumSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;

import java.util.Arrays;
import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.V;
import static com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection.*;

@DataGenScanned
public final class ActiveBeamSplitterMachine extends PoweredOpticalRouterMachine {

    @RegisterLanguage("Side")
    private static final String SIDE = "sftcore.optics.splitter.side";
    @RegisterLanguage("Port")
    private static final String PORT = "sftcore.optics.splitter.port";
    @RegisterLanguage("Flux")
    private static final String FLUX = "sftcore.optics.splitter.flux";
    @RegisterLanguage("Weight")
    private static final String WEIGHT = "sftcore.optics.splitter.weight";
    @RegisterLanguage("Closed")
    private static final String CLOSED = "sftcore.optics.splitter.closed";
    @RegisterLanguage("Input wavelengths differ")
    private static final String MISMATCH = "sftcore.optics.splitter.mismatch";

    private static final int MAX_WEIGHT = 9999;
    // Persist by physical side, independent of GT's part order and of which ports are currently outputs.
    private static final List<RelativeDirection> SIDES = List.of(FRONT, RIGHT, BACK, LEFT);
    @SaveField
    private int[] weights = { 1, 1, 1, 1 };
    private final OpticalPortMachine[] ports = new OpticalPortMachine[SIDES.size()];
    private boolean mismatch;

    public ActiveBeamSplitterMachine(BlockEntityCreationInfo info) {
        super(info, V[EV]);
    }

    @Override
    protected void connect() {
        super.connect();
        if (isRemote() || !isFormed()) {
            return;
        }
        var front = getFrontFacing();
        var up = getUpwardsFacing();
        var center = getBlockPos().relative(up, 2).relative(front, -1);
        for (int i = 0; i < SIDES.size(); i++) {
            var facing = SIDES.get(i).getRelativeFacing(front, up);
            var blockEntity = getLevel().getBlockEntity(center.relative(facing));
            ports[i] = blockEntity instanceof OpticalPortMachine port ? port : null;
            if (ports[i] != null) {
                ports[i].setFrontFacing(facing);
            }
        }
    }

    @Override
    protected void disconnect() {
        mismatch = false;
        Arrays.fill(ports, null);
        super.disconnect();
    }

    @Override
    protected void route() {
        mismatch = false;
        OpticalBeam beam = null;
        // The combined flux may exceed the capacity of a single beam before it is split.
        long flux = 0;
        for (var input : getOpticalPorts().getInputs()) {
            var next = input.beam();
            if (next == null) {
                continue;
            }
            beam = beam == null ? next : beam.merge(next);
            if (beam == null) {
                mismatch = true;
                break;
            }
            flux += next.light().flux();
        }
        int total = 0;
        int largest = 0;
        for (int i = 0; i < ports.length; i++) {
            var port = ports[i];
            if (port != null && !port.isInput() && port.isWorkingEnabled()) {
                total += weights[i];
                largest = Math.max(largest, weights[i]);
            }
        }
        if (beam == null || total == 0 || beam.visited().contains(getBlockPos())) {
            stopPower();
            getOpticalPorts().getOutputs().forEach(port -> port.emit(null));
            return;
        }

        // Bound the largest share before charging, even if several inputs exceed one port's capacity.
        long routable = Math.min(flux, (long) Integer.MAX_VALUE * total / largest);
        distribute(beam, poweredGroups(routable, beam.light().band().wattsPerFlux()), total);
    }

    private void distribute(OpticalBeam beam, long flux, int total) {
        // Round cumulative shares so indivisible flux is assigned exactly once.
        int cumulative = 0;
        long assigned = 0;
        for (int i = 0; i < ports.length; i++) {
            var port = ports[i];
            if (port == null || port.isInput() || !port.isWorkingEnabled()) {
                continue;
            }
            cumulative += weights[i];
            long target = (flux * cumulative + total / 2) / total;
            int share = Math.toIntExact(target - assigned);
            port.emit(beam.relay(getBlockPos(), port.getFrontFacing(), share));
            assigned = target;
        }
    }

    private IO mode(int index) {
        var port = ports[index];
        return port == null ? IO.NONE : port.isInput() ? IO.IN : IO.OUT;
    }

    private void setWeight(int index, int value) {
        int weight = Mth.clamp(value, 0, MAX_WEIGHT);
        if (isRemote() || mode(index) != IO.OUT || weights[index] == weight) {
            return;
        }
        weights[index] = weight;
        setChanged();
        opticsChanged();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var formed = syncManager.getOrCreateSyncHandler(
            "isFormed", BooleanSyncValue.class,
            () -> new BooleanSyncValue(this::isFormed)
        );
        var conflict = new BooleanSyncValue(() -> mismatch);
        syncManager.syncValue("bandMismatch", conflict);
        var table = Flow.column().width(178).height(100).childPadding(2);
        table.child(
            Flow.row().height(14)
                .child(Text.lang(SIDE).withStyle(ChatFormatting.GRAY).asWidget().width(34))
                .child(Text.lang(PORT).withStyle(ChatFormatting.GRAY).asWidget().width(40))
                .child(Text.lang(FLUX).withStyle(ChatFormatting.GRAY).asWidget().expanded())
                .child(
                    Text.lang(WEIGHT).withStyle(ChatFormatting.GRAY).asWidget().width(40).textAlign(Alignment.Center)
                )
        );
        for (var side : SIDES) {
            table.child(portRow(syncManager, side));
        }
        widgets.add(table.setEnabledIf(widget -> formed.getBoolValue()));
        widgets.add(
            Text.lang(MISMATCH).withStyle(ChatFormatting.RED).asWidget()
                .setEnabledIf(widget -> conflict.getBoolValue())
        );
        return widgets;
    }

    private IWidget portRow(PanelSyncManager syncManager, RelativeDirection playerSide) {
        // The player faces the controller. Keep sync keys and saved weights on the physical port.
        int index = SIDES.indexOf(playerSide.getOpposite());
        var io = new EnumSyncValue<>(IO.class, () -> mode(index));
        var flux = new IntSyncValue(() -> {
            var port = ports[index];
            return port == null ? 0 : port.isWorkingEnabled() ? port.getFlux() : -1;
        });
        var weight = new IntSyncValue(() -> weights[index], value -> setWeight(index, value)).allowC2S();
        syncManager.syncValue("port" + index, io);
        syncManager.syncValue("flux" + index, flux);
        syncManager.syncValue("weight" + index, weight);
        return Flow.row().height(19)
            .child(Text.of(playerSide.getDescription()).asWidget().width(34).verticalCenter())
            .child(Text.dynamic(() -> io.getValue().getName().copy().withStyle(switch (io.getValue()) {
                case IN -> ChatFormatting.AQUA;
                case OUT -> ChatFormatting.GREEN;
                default -> ChatFormatting.DARK_GRAY;
            })).asWidget().width(40).verticalCenter())
            .child(Text.dynamic(() -> {
                if (io.getValue() == IO.NONE) {
                    return Component.empty();
                }
                int value = flux.getIntValue();
                if (value < 0) {
                    return Component.translatable(CLOSED).withStyle(ChatFormatting.GRAY);
                }
                String amount = value < 10_000_000 ? FormattingUtil.formatNumbers(value) :
                    FormattingUtil.formatNumberReadable(value);
                return Component.literal(amount + " Φ");
            }).asWidget().expanded().verticalCenter())
            .child(
                new TextFieldWidget().size(40, 18).value(weight).setNumbers(0, MAX_WEIGHT)
                    .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
                    .verticalCenter().setEnabledIf(widget -> io.getValue() == IO.OUT)
            );
    }
}
