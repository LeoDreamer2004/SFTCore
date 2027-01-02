package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalDevice;
import org.leodreamer.sftcore.common.optics.OpticalNetwork;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.TieredIOPartMachine;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.utils.ExtendedUseOnContext;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@DataGenScanned
public final class OpticalPortMachine extends TieredIOPartMachine {

    @RegisterLanguage("Shutter open")
    public static final String OPEN = "sftcore.optics.shutter.open";
    @RegisterLanguage("Shutter closed")
    public static final String CLOSED = "sftcore.optics.shutter.closed";

    public enum Mode implements StringRepresentable {

        CLOSED,
        OPEN,
        IR,
        G,
        UV;

        public static Mode lit(OpticalBand band) {
            return switch (band) {
                case IR -> IR;
                case VIS -> G;
                default -> UV;
            };
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public String suffix() {
            return this == CLOSED ? "" : "_" + getSerializedName();
        }
    }

    public static final EnumProperty<Mode> PORT_MODE = EnumProperty.create("port_mode", Mode.class);

    private void refreshShutter() {
        if (isRemote()) {
            return;
        }
        var mode = !isWorkingEnabled() ? Mode.CLOSED : flux == 0 ? Mode.OPEN : Mode.lit(band);
        var state = getRenderState();
        if (state.getValue(PORT_MODE) != mode) {
            setRenderState(state.setValue(PORT_MODE, mode));
        }
    }

    private final LightHandler optical;
    private @Nullable OpticalBeam beam;
    @SyncToClient
    @Getter
    private OpticalBand band = OpticalBand.IR;
    @SyncToClient
    @Getter
    private int flux;

    public OpticalPortMachine(BlockEntityCreationInfo info, IO io) {
        super(info, definitionOf(info).getTier(), io);
        optical = attachTrait(new LightHandler());
    }

    public boolean isInput() {
        return io == IO.IN;
    }

    public @Nullable OpticalBeam beam() {
        return beam;
    }

    @Override
    public boolean canShared(MultiblockControllerMachine controller, String substructureName) {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        refreshShutter();
        changed(getFrontFacing());
    }

    @Override
    public void onUnload() {
        changed(getFrontFacing());
        super.onUnload();
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        super.removedFromController(controller);
        if (!isInput()) {
            emit(null);
        }
        changed(getFrontFacing());
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String substructureName) {
        super.addedToController(controller, substructureName);
        changed(getFrontFacing());
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        changed(oldFacing);
        changed(newFacing);
        if (!isRemote() && !isInput()) {
            update(null);
            controllerChanged(false);
        }
    }

    private void changed(Direction facing) {
        OpticalNetwork.changed(getLevel(), getBlockPos(), facing.getAxis());
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        if (enabled == isWorkingEnabled()) {
            return;
        }
        super.setWorkingEnabled(enabled);
        refreshShutter();
        setChanged();
        if (isRemote()) {
            return;
        }
        if (isInput()) {
            if (!enabled) {
                receive(null);
            }
        } else {
            if (!enabled) {
                update(null);
            }
            optical.notifyListeners();
            controllerChanged(false);
        }
        changed(getFrontFacing());
    }

    @Override
    protected InteractionResult onScrewdriverClick(ExtendedUseOnContext context) {
        if (!isRemote()) {
            setWorkingEnabled(!isWorkingEnabled());
            context.getPlayer().displayClientMessage(Component.translatable(isWorkingEnabled() ? OPEN : CLOSED), true);
        }
        return InteractionResult.sidedSuccess(isRemote());
    }

    public void receive(@Nullable OpticalBeam incoming) {
        var previous = beam;
        if (update(isWorkingEnabled() ? incoming : null)) {
            boolean supplyChanged = previous == null || beam == null || !previous.light().equals(beam.light());
            if (supplyChanged) {
                optical.notifyListeners();
            }
            controllerChanged(supplyChanged);
        }
    }

    public void emit(@Nullable OpticalBeam outgoing) {
        if (update(isWorkingEnabled() ? outgoing : null)) {
            changed(getFrontFacing());
        }
    }

    private void controllerChanged(boolean supplyChanged) {
        for (var controller : getControllers()) {
            if (controller instanceof OpticalDevice device && controller.isFormed()) {
                if (supplyChanged) {
                    device.supplyChanged();
                } else {
                    device.opticsChanged();
                }
            }
        }
    }

    private boolean update(@Nullable OpticalBeam next) {
        if (Objects.equals(beam, next)) {
            return false;
        }
        beam = next;
        if (next != null && band != next.light().band()) {
            band = next.light().band();
            syncDataHolder.markClientSyncFieldDirty("band");
        }
        int amount = next == null ? 0 : next.light().flux();
        if (flux != amount) {
            flux = amount;
            syncDataHolder.markClientSyncFieldDirty("flux");
        }
        refreshShutter();
        return true;
    }

    private final class LightHandler extends NotifiableRecipeHandlerTrait<OpticalFlux> {

        private static final Comparator<OpticalFlux> PRIORITY = Comparator.comparing(OpticalFlux::minimum)
            .thenComparing(OpticalFlux::band, Comparator.reverseOrder());

        @Override
        public IO getHandlerIO() {
            return io;
        }

        // Light is a rate. Only the controller publishes output after a successful working tick.
        @Override
        public List<OpticalFlux> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<OpticalFlux> left,
            boolean simulate
        ) {
            if (io != getHandlerIO() || !isWorkingEnabled() || left.isEmpty()) {
                return left;
            }
            if (io == IO.OUT) {
                return left.size() == 1 ? List.of() : left;
            }
            var beam = beam();
            if (beam != null) {
                supply(beam.light(), left);
            }
            return left;
        }

        // GT provides a private, mutable copy. Exact requests only compete with minimum-band requests.
        private static void supply(OpticalFlux light, List<OpticalFlux> left) {
            if (left.size() > 1) {
                for (var demand : left) {
                    if (demand.minimum()) {
                        left.sort(PRIORITY);
                        break;
                    }
                }
            }
            int available = light.flux();
            for (int i = 0; i < left.size() && available > 0;) {
                var required = left.get(i);
                if (!required.accepts(light.band())) {
                    i++;
                } else if (available < required.flux()) {
                    left.set(i, required.withFlux(required.flux() - available));
                    return;
                } else {
                    available -= required.flux();
                    left.remove(i);
                }
            }
        }

        @Override
        public List<Object> getContents() {
            var beam = beam();
            return beam == null ? List.of() : List.of(beam.light());
        }

        @Override
        public double getTotalContentAmount() {
            var beam = beam();
            return beam == null ? 0 : beam.light().flux();
        }

        @Override
        public RecipeCapability<OpticalFlux> getCapability() {
            return OpticalRecipeCapability.CAP;
        }
    }
}
