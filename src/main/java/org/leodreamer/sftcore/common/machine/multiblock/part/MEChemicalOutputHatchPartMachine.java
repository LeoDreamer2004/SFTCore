package org.leodreamer.sftcore.common.machine.multiblock.part;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.common.machine.trait.chemical.NotifiableChemicalTank;
import org.leodreamer.sftcore.integration.ae2.gui.AEChemicalStackDisplayWidget;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.integration.ae2.gui.AEKeyStorageSyncHandler;
import com.gregtechceu.gtceu.integration.ae2.gui.ScrollPreservingGrid;
import com.gregtechceu.gtceu.integration.ae2.utils.KeyStorage;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widget.scroll.VerticalScrollData;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import mekanism.api.chemical.ChemicalStack;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.machine.MEOutputHatchPartMachine}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class MEChemicalOutputHatchPartMachine extends MEChemicalHatchPartMachine {

    @SaveField
    private KeyStorage internalBuffer;

    public MEChemicalOutputHatchPartMachine(BlockEntityCreationInfo info) {
        super(info, IO.OUT);
    }

    @Override
    protected NotifiableChemicalTank createTank(long initialCapacity, int slots) {
        this.internalBuffer = new KeyStorage();
        return new InaccessibleInfiniteChemicalTank();
    }

    @Override
    public void onMachineDestroyed() {
        super.onMachineDestroyed();
        var grid = getMainNode().getGrid();
        if (grid != null && !internalBuffer.isEmpty()) {
            internalBuffer.insertInventory(grid.getStorageService().getInventory(), actionSource);
        }
    }

    @Override
    protected boolean shouldSubscribe() {
        return super.shouldSubscribe() && !internalBuffer.isEmpty();
    }

    @Override
    protected void autoIO() {
        if (!shouldSyncME()) {
            return;
        }
        if (updateMEStatus()) {
            var grid = getMainNode().getGrid();
            if (grid != null && !internalBuffer.isEmpty()) {
                internalBuffer.insertInventory(grid.getStorageService().getInventory(), actionSource);
            }
            updateTankSubscription();
        }
    }

    @Override
    public void buildMainUI(
        ParentWidget<?> mainWidget, PosGuiData guiData, PanelSyncManager syncManager,
        UISettings settings
    ) {
        BooleanSyncValue isOnlineValue = new BooleanSyncValue(this::isOnline, this::setOnline);
        syncManager.syncValue("is_online", isOnlineValue);

        var flow = Flow.col().coverChildren();
        flow.child(
            Text.dynamic(
                () -> isOnlineValue.getBoolValue() ?
                    Component.translatable("gtceu.gui.me_network.online") :
                    Component.translatable("gtceu.gui.me_network.offline")
            )
                .asWidget().marginTop(2).marginBottom(4)
        );

        var storageSyncHandler = new AEKeyStorageSyncHandler(internalBuffer);
        syncManager.syncValue("ae_output_display", storageSyncHandler);

        int[] savedScroll = { 0 };
        var dynamicHandler = new DynamicLinkedSyncHandler<>(storageSyncHandler)
            .widgetProvider((sm, value) -> {
                var col = Flow.col().leftRel(0.5f).coverChildrenHeight();
                var list = value.getValue();
                if (list.isEmpty()) {
                    return col.child(Text.lang("gtceu.gui.waiting_list_empty").asWidget());
                }
                col.child(Text.lang("gtceu.gui.waiting_list").asWidget().margin(0, 2));
                col.child(
                    new ScrollPreservingGrid(savedScroll)
                        .size(167, 67)
                        .scrollable(new VerticalScrollData())
                        .gridOfSizeWidth(list.size(), 1, (x, y, index) -> {
                            var entry = list.get(index);
                            return Flow.row().coverChildrenHeight()
                                .child(new AEChemicalStackDisplayWidget(list, index))
                                .child(
                                    Text.comp(
                                        Component.translatable(
                                            "gtceu.universal.liters",
                                            FormattingUtil.formatNumbers(entry.amount())
                                        )
                                            .append(CommonComponents.SPACE)
                                            .append(entry.what().getDisplayName())
                                    )
                                        .asWidget().width(140).marginLeft(3)
                                );
                        })
                );
                return col;
            });

        flow.child(
            new DynamicWidget<>()
                .syncHandler(dynamicHandler)
                .size(167, 80)
        );

        mainWidget.child(flow);
    }

    private class InaccessibleInfiniteChemicalTank extends NotifiableChemicalTank {

        public InaccessibleInfiniteChemicalTank() {
            super(1, Long.MAX_VALUE, IO.OUT, IO.NONE);
            internalBuffer.setOnContentsChanged(this::onContentsChanged);
        }

        @Override
        public int getChemicalTanks() {
            return 128;
        }

        @Override
        public List<Object> getContents() {
            return Collections.emptyList();
        }

        @Override
        public double getTotalContentAmount() {
            return 0;
        }

        @Override
        public boolean shouldSearchContent() {
            return false;
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public ChemicalStack getChemicalInTank(int tank) {
            return ChemicalStack.EMPTY;
        }

        @Override
        public void setChemicalInTank(int tank, ChemicalStack stack) {}

        @Override
        public long getChemicalTankCapacity(int tank) {
            return Long.MAX_VALUE;
        }

        @Override
        public boolean isValid(int tank, ChemicalStack stack) {
            return true;
        }

        @Override
        public List<ChemicalStack> handleRecipeInner(
            IO io, @Nullable GTRecipe recipe, List<ChemicalStack> left, boolean simulate
        ) {
            if (io != IO.OUT) {
                return left;
            }

            for (var it = left.iterator(); it.hasNext();) {
                var chemical = it.next();

                if (chemical == null || chemical.isEmpty()) {
                    it.remove();
                    continue;
                }

                long accepted = insertChemical(chemical, simulate);
                if (accepted <= 0) {
                    continue;
                }

                long remaining = chemical.getAmount() - accepted;
                if (remaining <= 0) {
                    it.remove();
                } else {
                    chemical.setAmount(remaining);
                }
            }

            return left;
        }

        private long insertChemical(ChemicalStack chemical, boolean simulate) {
            var key = ChemicalGuiHelper.getChemicalKey(chemical);
            if (key == null) {
                return 0;
            }

            long amount = chemical.getAmount();
            if (amount <= 0) {
                return 0;
            }

            long oldAmount = internalBuffer.storage.getOrDefault(key, 0L);
            long accepted = Math.min(Long.MAX_VALUE - oldAmount, amount);

            if (accepted > 0 && !simulate) {
                internalBuffer.storage.put(key, oldAmount + accepted);
                internalBuffer.onChanged();
            }

            return accepted;
        }
    }
}
