package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.api.machine.modular.ModularUnitMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableFluidTank;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.SECONDS;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Helium3;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Hydrogen;

@DataGenScanned
public final class SolarWindSailMachine extends ModularUnitMachine implements SpaceNetwork.Member {

    @RegisterLanguage("%s: %s mB/s")
    private static final String COLLECTION = "gui.sftcore.station.collection";
    @RegisterLanguage("Fluid outputs full")
    private static final String FULL = "gui.sftcore.station.full";

    private static final int HEAT = 4;
    private static final int HYDROGEN_RATE = 1_000;
    private static final int HELIUM_RATE = 10;
    private List<NotifiableFluidTank> outputs = List.of();
    private @Nullable TickableSubscription collectionTick;
    private int hydrogen;
    private int helium;
    private boolean waiting;
    private boolean full;
    private boolean heliumFirst;

    public SolarWindSailMachine(BlockEntityCreationInfo info) {
        super(info, SpaceNetwork.ORBIT.link());
    }

    @Override
    public void onNetworkChanged(ModularNetwork network) {
        if (network.enabled()) {
            outputs = getTraitsFromParts(NotifiableFluidTank.class);
            collectionTick = subscribeServerTick(collectionTick, this::collect);
        } else {
            unsubscribe(collectionTick);
            collectionTick = null;
            outputs = List.of();
            hydrogen = helium = 0;
            waiting = full = false;
        }
        SpaceNetwork.setActive(this, hydrogen + helium > 0);
    }

    @Override
    public void onPartUnload() {
        super.onPartUnload();
        outputs = getTraitsFromParts(NotifiableFluidTank.class);
    }

    private void collect() {
        if (getOffsetTimer() % SECONDS != 0) {
            return;
        }
        // The streams are independent: a full hydrogen buffer must not stop isotope collection.
        full = fill(Hydrogen.getFluid(HYDROGEN_RATE), FluidAction.SIMULATE) == 0 &&
            fill(Helium3.getFluid(HELIUM_RATE), FluidAction.SIMULATE) == 0;
        waiting = !full && !StationHeat.request(this, HEAT);
        if (full || waiting) {
            hydrogen = helium = 0;
        } else {
            // A single, regularly drained hatch should collect both streams, not always hydrogen.
            if (heliumFirst) {
                helium = fill(Helium3.getFluid(HELIUM_RATE), FluidAction.EXECUTE);
            }
            hydrogen = fill(Hydrogen.getFluid(HYDROGEN_RATE), FluidAction.EXECUTE);
            if (!heliumFirst) {
                helium = fill(Helium3.getFluid(HELIUM_RATE), FluidAction.EXECUTE);
            }
            heliumFirst = hydrogen > 0 && helium == 0;
        }
        SpaceNetwork.setActive(this, hydrogen + helium > 0);
    }

    private int fill(FluidStack stack, FluidAction action) {
        int total = stack.getAmount();
        for (var output : outputs) {
            stack.shrink(output.fillInternal(stack, action));
            if (stack.isEmpty()) {
                break;
            }
        }
        return total - stack.getAmount();
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = new ArrayList<>(super.getWidgetsForDisplay(syncManager));
        var h2 = new IntSyncValue(() -> hydrogen);
        var he3 = new IntSyncValue(() -> helium);
        var limited = new BooleanSyncValue(() -> waiting);
        var blocked = new BooleanSyncValue(() -> full);
        syncManager.syncValue("sailHydrogen", h2);
        syncManager.syncValue("sailHelium", he3);
        syncManager.syncValue("sailWaiting", limited);
        syncManager.syncValue("sailFull", blocked);
        widgets.add(collection(Hydrogen.getFluid(1), h2));
        widgets.add(collection(Helium3.getFluid(1), he3));
        widgets.add(
            Text.lang(StationHeat.OVERLOAD).withStyle(ChatFormatting.YELLOW).asWidget()
                .setEnabledIf(widget -> limited.getBoolValue())
        );
        widgets.add(
            Text.lang(FULL).withStyle(ChatFormatting.YELLOW).asWidget().setEnabledIf(widget -> blocked.getBoolValue())
        );
        return widgets;
    }

    private static IWidget collection(FluidStack sample, IntSyncValue rate) {
        return Text.dynamic(() -> Component.translatable(COLLECTION, sample.getHoverName(), rate.getIntValue()))
            .asWidget().setEnabledIf(widget -> rate.getIntValue() > 0);
    }
}
