package org.leodreamer.sftcore.api.gui.chemical;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.utils.MouseData;
import brachy.modularui.value.sync.ValueSyncHandler;
import com.mojang.blaze3d.platform.InputConstants;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Accessors(fluent = true, chain = true)
public class ChemicalSlotSyncHandler
    extends ValueSyncHandler<RegistryFriendlyByteBuf, ChemicalStack, ChemicalSlotSyncHandler> {

    public static final int SYNC_CLICK = 1;

    private @NotNull ChemicalStack cache = ChemicalStack.EMPTY;
    @Getter
    private final IChemicalHandler chemicalTank;
    @Getter
    private long lastCapacity;
    private final int tank;
    @Getter
    @Setter
    private boolean canFillSlot = true;
    @Getter
    @Setter
    private boolean canDrainSlot = true;

    public ChemicalSlotSyncHandler(IChemicalHandler chemicalTank, int tank) {
        this.chemicalTank = chemicalTank;
        this.tank = tank;
        allowC2S();
    }

    @Override
    public @Nullable ChemicalStack getValue() {
        return cache;
    }

    @Override
    public void setValue(ChemicalStack value, boolean setSource, boolean sync) {
        this.cache = value.isEmpty() ? ChemicalStack.EMPTY : value.copy();
        if (setSource) {
            chemicalTank.setChemicalInTank(tank, this.cache.copy());
        }
        onValueChanged();
        if (sync) {
            sync();
        }
    }

    @Override
    public boolean updateCacheFromSource(boolean isFirstSync) {
        var current = chemicalTank.getChemicalInTank(tank);
        if (isFirstSync || !sameChemicalStack(current, cache)) {
            setValue(current, false, false);
            return true;
        }
        return false;
    }

    @Override
    public Class<ChemicalStack> getValueType() {
        return ChemicalStack.class;
    }

    @Override
    public void notifyUpdate() {
        setValue(chemicalTank.getChemicalInTank(tank), false, true);
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
        ChemicalStack.OPTIONAL_STREAM_CODEC.encode(buffer, cache);
        buffer.writeVarLong(getCapacity());
    }

    public long getCapacity() {
        return lastCapacity > 0 ? lastCapacity : chemicalTank.getChemicalTankCapacity(tank);
    }

    @Override
    public void read(RegistryFriendlyByteBuf buffer) {
        this.cache = ChemicalStack.OPTIONAL_STREAM_CODEC.decode(buffer);
        this.lastCapacity = buffer.readVarLong();
        onValueChanged();
    }

    @Override
    public void readOnServer(int id, RegistryFriendlyByteBuf buf) {
        if (id == SYNC_VALUE) {
            read(buf);
        } else if (id == SYNC_CLICK) {
            tryClickContainer(MouseData.readPacket(buf));
        }
    }

    private void tryClickContainer(MouseData mouseData) {
        Player player = getSyncManager().getPlayer();
        ItemStack carried = player.containerMenu.getCarried();
        if (carried.isEmpty()) {
            return;
        }

        var itemHandler = carried.getCapability(Capabilities.CHEMICAL.item());
        if (itemHandler == null) {
            return;
        }

        int maxAttempts = mouseData.shift() ? Math.max(1, carried.getCount()) : 1;
        boolean changed = false;

        for (int i = 0; i < maxAttempts; i++) {
            boolean transferred = false;
            if (mouseData.mouseButton() == InputConstants.MOUSE_BUTTON_LEFT && canDrainSlot) {
                transferred = fillHeldChemicalContainer(itemHandler);
            }
            if (!transferred && canFillSlot) {
                transferred = drainHeldChemicalContainer(itemHandler);
            }
            if (!transferred) {
                break;
            }
            changed = true;
        }

        if (changed) {
            player.containerMenu.setCarried(carried);
            notifyUpdate();
        }
    }

    private boolean fillHeldChemicalContainer(IChemicalHandler itemHandler) {
        var stored = chemicalTank.getChemicalInTank(tank);
        if (stored.isEmpty()) {
            return false;
        }

        var simulatedRemainder = itemHandler.insertChemical(stored.copy(), Action.SIMULATE);
        long accepted = stored.getAmount() - simulatedRemainder.getAmount();
        if (accepted <= 0) {
            return false;
        }

        var extracted = extractFromTank(accepted);
        if (extracted.isEmpty()) {
            return false;
        }

        var remainder = itemHandler.insertChemical(extracted.copy(), Action.EXECUTE);
        long inserted = extracted.getAmount() - remainder.getAmount();
        if (!remainder.isEmpty()) {
            insertIntoTank(remainder, Action.EXECUTE);
        }
        return inserted > 0;
    }

    private boolean drainHeldChemicalContainer(IChemicalHandler itemHandler) {
        for (int itemTank = 0; itemTank < itemHandler.getChemicalTanks(); itemTank++) {
            var available = itemHandler.getChemicalInTank(itemTank);
            if (available.isEmpty()) {
                continue;
            }

            var remainder = insertIntoTank(available.copy(), Action.SIMULATE);
            long accepted = available.getAmount() - remainder.getAmount();
            if (accepted <= 0) {
                continue;
            }

            var drained = itemHandler.extractChemical(itemTank, accepted, Action.EXECUTE);
            if (drained.isEmpty()) {
                continue;
            }
            insertIntoTank(drained, Action.EXECUTE);
            return true;
        }
        return false;
    }

    private ChemicalStack extractFromTank(long amount) {
        var stored = chemicalTank.getChemicalInTank(tank);
        if (stored.isEmpty()) {
            return ChemicalStack.EMPTY;
        }

        long extractedAmount = Math.min(amount, stored.getAmount());
        var extracted = stored.copyWithAmount(extractedAmount);
        var remain = stored.copy();
        remain.shrink(extractedAmount);
        chemicalTank.setChemicalInTank(tank, remain.isEmpty() ? ChemicalStack.EMPTY : remain);
        return extracted;
    }

    private ChemicalStack insertIntoTank(ChemicalStack stack, Action action) {
        if (stack.isEmpty()) {
            return ChemicalStack.EMPTY;
        }

        var stored = chemicalTank.getChemicalInTank(tank);
        if (!stored.isEmpty() && !ChemicalStack.isSameChemical(stored, stack)) {
            return stack;
        }

        long capacity = chemicalTank.getChemicalTankCapacity(tank);
        long current = stored.isEmpty() ? 0 : stored.getAmount();
        long accepted = Math.min(stack.getAmount(), Math.max(0, capacity - current));
        if (accepted <= 0) {
            return stack;
        }

        if (action.execute()) {
            var inserted = stored.isEmpty() ? stack.copyWithAmount(accepted) : stored.copy();
            if (!stored.isEmpty()) {
                inserted.grow(accepted);
            }
            chemicalTank.setChemicalInTank(tank, inserted);
        }

        var remainder = stack.copy();
        remainder.shrink(accepted);
        return remainder.isEmpty() ? ChemicalStack.EMPTY : remainder;
    }

    private static boolean sameChemicalStack(@Nullable ChemicalStack a, @Nullable ChemicalStack b) {
        if (a == null || a.isEmpty()) {
            return b == null || b.isEmpty();
        }
        if (b == null || b.isEmpty()) {
            return false;
        }
        return ChemicalStack.isSameChemical(a, b) && a.getAmount() == b.getAmount();
    }
}
