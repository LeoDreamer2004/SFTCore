package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.common.machine.trait.chemical.ExportOnlyAEChemicalList;
import org.leodreamer.sftcore.common.machine.trait.chemical.NotifiableChemicalTank;
import org.leodreamer.sftcore.integration.ae2.gui.AEChemicalConfigWidget;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.feature.IDataStickInteractable;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import appeng.api.stacks.GenericStack;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;
import mekanism.api.chemical.ChemicalStack;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.machine.MEInputHatchPartMachine}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class MEChemicalInputHatchPartMachine extends MEChemicalHatchPartMachine implements IDataStickInteractable {

    @RegisterLanguage("ME Chemical Hatch Settings")
    private static final String DATA_STICK_NAME = "sftcore.machine.me.chemical_import.data_stick.name";

    @Getter
    protected ExportOnlyAEChemicalList chemicalHandler;

    public MEChemicalInputHatchPartMachine(BlockEntityCreationInfo info) {
        super(info, IO.IN);
    }

    @Override
    protected NotifiableChemicalTank createTank(long initialCapacity, int slots) {
        this.chemicalHandler = createChemicalHandler(slots);
        return chemicalHandler;
    }

    protected ExportOnlyAEChemicalList createChemicalHandler(int slots) {
        return new ExportOnlyAEChemicalList(slots);
    }

    @Override
    public void onMachineDestroyed() {
        super.onMachineDestroyed();
        flushInventory();
    }

    @Override
    protected void autoIO() {
        if (!isWorkingEnabled()) {
            updateTankSubscription();
            return;
        }

        if (!shouldSyncME()) {
            return;
        }

        if (updateMEStatus()) {
            syncME();
            updateTankSubscription();
        }
    }

    protected void syncME() {
        var grid = getMainNode().getGrid();
        if (grid == null) {
            return;
        }

        var network = grid.getStorageService().getInventory();
        chemicalHandler.syncFromME(network, actionSource);
    }

    protected void flushInventory() {
        var grid = getMainNode().getGrid();
        chemicalHandler.flushToME(
            grid == null ? null : grid.getStorageService().getInventory(),
            actionSource
        );
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        var isOnlineValue = new BooleanSyncValue(this::isOnline, this::setOnline);
        syncManager.syncValue("is_online", isOnlineValue);
        registerConfigActions(syncManager);

        var flow = Flow.col().coverChildren();
        flow.child(
            Text.dynamic(
                () -> isOnlineValue.getBoolValue() ?
                    Component.translatable("gtceu.gui.me_network.online") :
                    Component.translatable("gtceu.gui.me_network.offline")
            )
                .asWidget().marginTop(2).marginBottom(4)
        );
        flow.child(
            new AEChemicalConfigWidget(chemicalHandler, CONFIG_SIZE)
                .syncManager(syncManager)
                .size(8 * 18, 2 * (18 * 2 + 2))
        );

        mainWidget.child(flow.center());
    }

    protected void registerConfigActions(PanelSyncManager syncManager) {
        syncManager.registerServerSyncedAction("ae_config_set", packet -> {
            int index = packet.readVarInt();
            if (index < 0 || index >= CONFIG_SIZE) {
                return;
            }
            setConfig(
                index, ChemicalGuiHelper.getContainedChemical(syncManager.getPlayer().containerMenu.getCarried())
            );
        });
        syncManager.registerServerSyncedAction("ae_config_clear", packet -> {
            int index = packet.readVarInt();
            if (index < 0 || index >= CONFIG_SIZE) {
                return;
            }
            chemicalHandler.getInventory()[index].setConfig(null);
        });
        syncManager.registerServerSyncedAction("ae_config_amount", packet -> {
            int index = packet.readVarInt();
            long amount = packet.readVarLong();
            if (index < 0 || index >= CONFIG_SIZE) {
                return;
            }
            var slot = chemicalHandler.getInventory()[index];
            if (ChemicalGuiHelper.isChemical(slot.getConfig()) && amount > 0) {
                slot.setConfig(new GenericStack(slot.getConfig().what(), amount));
            }
        });
        syncManager.registerServerSyncedAction("ae_config_set_ghost", packet -> {
            int index = packet.readVarInt();
            if (index < 0 || index >= CONFIG_SIZE) {
                return;
            }
            setConfig(index, ChemicalStack.OPTIONAL_STREAM_CODEC.decode(packet));
        });
    }

    private void setConfig(int index, ChemicalStack chemical) {
        var key = ChemicalGuiHelper.getChemicalKey(chemical);
        if (key != null) {
            chemicalHandler.getInventory()[index].setConfig(new GenericStack(key, chemical.getAmount()));
        }
    }

    @Override
    public final InteractionResult onDataStickShiftUse(Player player, ItemStack dataStick) {
        if (!isRemote()) {
            var tag = new CompoundTag();
            tag.put("MEChemicalInputHatch", writeConfigToTag(player.registryAccess()));
            dataStick.set(GTDataComponents.DATA_COPY_TAG, CustomData.of(tag));
            dataStick.set(DataComponents.ITEM_NAME, Component.translatable(DATA_STICK_NAME));
            player.sendSystemMessage(Component.translatable("gtceu.machine.me.import_copy_settings"));
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public final InteractionResult onDataStickUse(Player player, ItemStack dataStick) {
        var tag = dataStick.get(GTDataComponents.DATA_COPY_TAG);

        if (tag == null || !tag.contains("MEChemicalInputHatch")) {
            return InteractionResult.PASS;
        }

        if (!isRemote()) {
            readConfigFromTag(player.registryAccess(), tag.copyTag().getCompound("MEChemicalInputHatch"));
            updateTankSubscription();
            player.sendSystemMessage(Component.translatable("gtceu.machine.me.import_paste_settings"));
        }

        return InteractionResult.sidedSuccess(isRemote());
    }

    protected CompoundTag writeConfigToTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        var configStacks = new CompoundTag();
        tag.put("ConfigStacks", configStacks);

        for (int i = 0; i < CONFIG_SIZE; i++) {
            var config = chemicalHandler.getInventory()[i].getConfig();
            if (ChemicalGuiHelper.isChemical(config)) {
                configStacks.put(Integer.toString(i), GenericStack.writeTag(registries, config));
            }
        }

        tag.putByte("GhostCircuit", (byte) circuitSlot.getCurrentCircuit());

        return tag;
    }

    protected void readConfigFromTag(HolderLookup.Provider registries, CompoundTag tag) {
        if (tag.contains("ConfigStacks")) {
            var configStacks = tag.getCompound("ConfigStacks");

            for (int i = 0; i < CONFIG_SIZE; i++) {
                String key = Integer.toString(i);

                if (configStacks.contains(key)) {
                    var config = GenericStack.readTag(registries, configStacks.getCompound(key));
                    chemicalHandler.getInventory()[i].setConfig(ChemicalGuiHelper.isChemical(config) ? config : null);
                } else {
                    chemicalHandler.getInventory()[i].setConfig(null);
                }

                chemicalHandler.getInventory()[i].setStock(null);
            }
        }

        if (tag.contains("GhostCircuit")) {
            circuitSlot.setCurrentCircuit(tag.getByte("GhostCircuit"));
        }
    }
}
