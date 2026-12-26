package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.trait.MEInputBuffer;
import org.leodreamer.sftcore.integration.ae2.gui.MEInputUI;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.integration.ae2.machine.MEBusPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.multiblock.IMEStockingPart;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import appeng.api.networking.storage.IStorageService;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MEInputPartMachine extends MEBusPartMachine implements IDataStickInteractable {

    @RegisterLanguage("ME Input Buffer Settings")
    private static final String SETTINGS = "machine.sftcore.me_import_buffer.data_stick";

    // ItemBusPartMachine persists the buffer through its inventory field.
    protected final MEInputBuffer buffer;

    public MEInputPartMachine(BlockEntityCreationInfo info) {
        this(info, new MEInputBuffer());
    }

    private MEInputPartMachine(BlockEntityCreationInfo info, MEInputBuffer buffer) {
        super(info, IO.IN, buffer);
        this.buffer = buffer;
        attachTrait(buffer.fluidView());
        buffer.addChangedListener(() -> {
            if (!buffer.isStocking()) {
                setChanged();
            }
        });
    }

    @Override
    public int getTier() {
        return getDefinition().getTier();
    }

    public MEInputBuffer getSlotList() {
        return buffer;
    }

    public boolean isAutoPull() {
        return false;
    }

    @Override
    public void setOnline(boolean online) {
        if (online != isOnline()) {
            super.setOnline(online);
            if (!online && buffer.isStocking()) {
                for (var slot : buffer.getInventory()) {
                    slot.setStock(null);
                }
            }
        }
    }

    public void configure(int index, @Nullable GenericStack stack) {
        if (index < 0 || index >= MEInputBuffer.SIZE || isAutoPull()) {
            return;
        }
        if (stack != null) {
            if (
                !(stack.what() instanceof AEItemKey || stack.what() instanceof AEFluidKey) ||
                    stack.amount() < 1 || stack.amount() > Integer.MAX_VALUE
            ) {
                return;
            }
            if (buffer.isStocking()) {
                stack = new GenericStack(stack.what(), 1);
            }
        }
        buffer.getConfigurableSlot(index).setConfig(stack);
        if (buffer.isStocking()) {
            setChanged();
        }
    }

    @Override
    protected boolean shouldSubscribe() {
        return super.shouldSubscribe() && (isAutoPull() || buffer.needsSync());
    }

    @Override
    protected void updateInventorySubscription(Direction newFacing) {
        updateInventorySubscription();
    }

    @Override
    protected void autoIO() {
        if (!shouldSyncME() || !isWorkingEnabled()) {
            return;
        }
        var grid = getMainNode().getGrid();
        if (grid != null && updateMEStatus()) {
            syncME(grid.getStorageService());
        }
        updateInventorySubscription();
    }

    protected void syncME(IStorageService service) {
        buffer.restock(service.getInventory(), actionSource);
    }

    @Override
    public void onMachineDestroyed() {
        var grid = getMainNode().getGrid();
        if (!buffer.isStocking() && grid != null) {
            buffer.flush(grid.getStorageService().getInventory(), actionSource);
        }
        super.onMachineDestroyed();
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        mainWidget.child(MEInputUI.build(syncManager, this).center());
    }

    @Override
    public InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        if (!isRemote()) {
            var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            var settings = new Settings(
                isAutoPull() ? List.of() : buffer.copyConfig(),
                circuitSlot.getCurrentCircuit(), isDistinct(), isAutoPull(),
                this instanceof IMEStockingPart stocking ? stocking.getMinStackSize() : 1,
                this instanceof IMEStockingPart stocking ? stocking.getTicksPerCycle() :
                    ConfigHolder.INSTANCE.compat.ae2.updateIntervals
            );
            dataStick.set(
                GTDataComponents.DATA_COPY_TAG, CustomData.EMPTY.update(ops, Settings.CODEC, settings).getOrThrow()
            );
            dataStick.set(DataComponents.ITEM_NAME, Component.translatable(SETTINGS));
            player.sendSystemMessage(Component.translatable("machine.gtceu.me.import_copy_settings"));
        }
        return InteractionResult.sidedSuccess(isRemote());
    }

    @Override
    public InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        var data = dataStick.get(GTDataComponents.DATA_COPY_TAG);
        if (data == null || !data.contains(Settings.KEY)) {
            return InteractionResult.PASS;
        }
        if (!isRemote()) {
            var ops = player.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            var settings = data.read(ops, Settings.CODEC).result().orElse(null);
            if (settings == null || (settings.autoPull && !buffer.isStocking())) {
                return InteractionResult.PASS;
            }
            circuitSlot.setCurrentCircuit(settings.circuit);
            setDistinct(settings.distinct);
            if (this instanceof IMEStockingPart stocking) {
                stocking.setMinStackSize(settings.minimum);
                stocking.setTicksPerCycle(settings.interval);
                stocking.setAutoPull(settings.autoPull);
            }
            if (!isAutoPull()) {
                for (var slot : buffer.getInventory()) {
                    slot.setConfig(null);
                }
                for (int i = 0; i < Math.min(MEInputBuffer.SIZE, settings.slots.size()); i++) {
                    configure(i, settings.slots.get(i));
                }
            }
            updateInventorySubscription();
            player.sendSystemMessage(Component.translatable("machine.gtceu.me.import_paste_settings"));
        }
        return InteractionResult.sidedSuccess(isRemote());
    }

    private record Settings(
        List<@Nullable GenericStack> slots, int circuit, boolean distinct, boolean autoPull,
        int minimum, int interval
    ) {

        private static final String KEY = "MEInputBuffer";
        private static final MapCodec<Settings> CODEC = RecordCodecBuilder.<Settings>create(
            instance -> instance.group(
                GenericStack.FAULT_TOLERANT_NULLABLE_LIST_CODEC.fieldOf("slots").forGetter(Settings::slots),
                Codec.INT.fieldOf("circuit").forGetter(Settings::circuit),
                Codec.BOOL.fieldOf("distinct").forGetter(Settings::distinct),
                Codec.BOOL.fieldOf("autoPull").forGetter(Settings::autoPull),
                Codec.INT.fieldOf("minimum").forGetter(Settings::minimum),
                Codec.INT.fieldOf("interval").forGetter(Settings::interval)
            ).apply(instance, Settings::new)
        ).fieldOf(KEY);
    }
}
