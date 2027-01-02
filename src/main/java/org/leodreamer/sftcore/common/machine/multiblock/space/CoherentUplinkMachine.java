package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.rack.RackControllerMachine;
import org.leodreamer.sftcore.api.machine.wireless.energy.WirelessEnergyContainer;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import com.google.common.math.LongMath;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
public final class CoherentUplinkMachine extends RackControllerMachine {

    @RegisterLanguage("Installed gates: %s / 8")
    private static final String GATES = "gui.sftcore.space.link.gates";

    private final ModulationLink modulation = ModulationLink.attach(this);
    private @Nullable NotifiableEnergyContainer supply;

    public CoherentUplinkMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (isFormed() && getLevel() instanceof ServerLevel) {
            SpaceLayout.align(this);
            supply = getTraitFromParts(NotifiableEnergyContainer.class);
            SpaceNetwork.setActive(this, ready());
        }
    }

    @Override
    public void recipeLogicStatusChanged(RecipeLogic.Status oldStatus, RecipeLogic.Status newStatus) {
        super.recipeLogicStatusChanged(oldStatus, newStatus);
        if (newStatus == RecipeLogic.Status.SUSPEND) {
            modulation.stop();
        } else if (oldStatus == RecipeLogic.Status.SUSPEND) {
            scheduleForNextServerTick(() -> SpaceNetwork.setActive(this, ready()));
        }
    }

    @Override
    public void invalidateStructure(String name) {
        disconnect();
        super.invalidateStructure(name);
    }

    @Override
    public void onPartUnload() {
        disconnect();
        super.onPartUnload();
    }

    @Override
    public void onMachineDestroyed() {
        if (getLevel() instanceof ServerLevel level) {
            GateAddress.forget(level, getBlockPos());
        }
        super.onMachineDestroyed();
    }

    @Override
    public void onUnload() {
        disconnect();
        super.onUnload();
    }

    private void disconnect() {
        supply = null;
        modulation.stop();
    }

    boolean ready() {
        return supply != null && !supply.getMachine().isRemoved() && !isRemoved() && isFormed() &&
            isWorkingEnabled() && SpaceNetwork.isGround(getLevel());
    }

    boolean supports(int threshold) {
        return ready() && modulation.partner() instanceof MagnetoOpticModulatorMachine modulator &&
            modulator.strength() >= threshold;
    }

    @Nullable
    Signal signal() {
        if (!ready() || !(modulation.partner() instanceof MagnetoOpticModulatorMachine modulator)) {
            return null;
        }
        float strength = modulator.strength();
        if (strength < MagnetoOpticModulatorMachine.POWER) {
            return null;
        }
        boolean relay = strength >= MagnetoOpticModulatorMachine.LIGHT && modulator.input() != null;
        return new Signal(supply, relay ? modulator : null);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var gates = new IntSyncValue(() -> getModules().size());
        syncManager.syncValue("installedGates", gates);
        return List.of(
            modulation.display(syncManager),
            Text.dynamic(
                () -> SpaceNetwork.isGround(getLevel()) ?
                    Component.translatable(GATES, gates.getIntValue()).withStyle(ChatFormatting.AQUA) :
                    Component.translatable(SpaceNetwork.GROUND_ONLY).withStyle(ChatFormatting.RED)
            ).asWidget()
        );
    }

    record Signal(IEnergyContainer supply, @Nullable MagnetoOpticModulatorMachine source) {

        long available(WirelessEnergyContainer grid) {
            long rated = LongMath.saturatedMultiply(supply.getInputVoltage(), supply.getInputAmperage());
            return grid.limit(Math.min(supply.getEnergyStored(), rated));
        }

        long transfer(long requested, WirelessEnergyContainer grid, OrbitalReceiverMachine receiver) {
            if (requested <= 0) {
                return 0;
            }
            // Debit the physical hatch first. An interrupted or rate-limited deposit must not consume the excess.
            long reserved = supply.removeEnergy(requested);
            long accepted = 0;
            try {
                accepted = grid.addEnergy(reserved, receiver);
                return accepted;
            } finally {
                if (reserved > accepted) {
                    supply.addEnergy(reserved - accepted);
                }
            }
        }
    }
}
