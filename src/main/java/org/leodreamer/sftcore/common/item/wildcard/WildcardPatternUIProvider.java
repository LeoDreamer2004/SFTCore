package org.leodreamer.sftcore.common.item.wildcard;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.wildcard.impl.WildcardFilterPage;
import org.leodreamer.sftcore.common.item.wildcard.impl.WildcardIOPage;

import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.PageButton;
import brachy.modularui.widgets.PagedWidget;
import brachy.modularui.widgets.layout.Flow;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.function.Consumer;

@DataGenScanned
public class WildcardPatternUIProvider implements IItemUIHolder {

    public static final String PANEL_NAME = "wildcard_pattern";
    private static final String SAVE_ACTION = "wildcard_pattern_save";
    public static final int EDITOR_HEIGHT = 180;
    public static final int PAGE_WIDTH = 158;
    public static final int ROW_WIDTH = 156;

    private final ItemStack stack;
    private final Consumer<ItemStack> onSave;
    private final WildcardPatternLogic logic;
    private WildcardIOPage inputPage;
    private WildcardIOPage outputPage;
    private WildcardFilterPage filterPage;

    @RegisterLanguage("Save")
    public static final String SAVE_LABEL = "item.sftcore.wildcard_pattern.ui.save";

    @RegisterLanguage("P")
    public static final String INDEX_TAB_LABEL = "item.sftcore.wildcard_pattern.ui.tab.index";

    @RegisterLanguage("I")
    public static final String INPUT_TAB_LABEL = "item.sftcore.wildcard_pattern.ui.tab.input";

    @RegisterLanguage("O")
    public static final String OUTPUT_TAB_LABEL = "item.sftcore.wildcard_pattern.ui.tab.output";

    @RegisterLanguage("F")
    public static final String FILTER_TAB_LABEL = "item.sftcore.wildcard_pattern.ui.tab.filter";

    public WildcardPatternUIProvider(ItemStack stack, Consumer<ItemStack> onSave, HolderLookup.Provider registries) {
        this.stack = stack;
        this.onSave = onSave;
        this.logic = WildcardPatternLogic.on(stack, registries);
    }

    @Override
    public ModularPanel<?> buildUI(
        PlayerInventoryGuiData<?> guiData, PanelSyncManager syncManager, UISettings settings
    ) {
        syncManager.registerServerSyncedAction(SAVE_ACTION, packet -> save());
        var indexPage = new WildcardIndexPage(logic, guiData.getLevel());
        syncManager.syncValue(
            "wildcard_pattern_saved", GenericSyncValue.<RegistryFriendlyByteBuf, CompoundTag>builder(CompoundTag.class)
                .getter(logic::getData)
                .setter(tag -> {
                    logic.setData(tag);
                    indexPage.refresh(logic, guiData.getLevel());
                })
                .serializer((buf, tag) -> buf.writeNbt(tag)).deserializer(buf -> buf.readNbt())
                .copy(CompoundTag::copy).build()
        );
        this.inputPage = new WildcardIOPage(logic, WildcardPatternLogic.IO.IN, syncManager);
        this.outputPage = new WildcardIOPage(logic, WildcardPatternLogic.IO.OUT, syncManager);
        this.filterPage = new WildcardFilterPage(logic, syncManager);

        var tabController = new PagedWidget.Controller();
        Runnable saveAction = () -> syncManager.callSyncedAction(SAVE_ACTION);
        var editor = new PagedWidget<>()
            .size(PAGE_WIDTH, EDITOR_HEIGHT)
            .controller(tabController)
            .addPage(indexPage.createWidget())
            .addPage(inputPage.createWidget(saveAction))
            .addPage(outputPage.createWidget(saveAction))
            .addPage(filterPage.createWidget(saveAction));
        editor.onUpdateListener(widget -> {
            int height = tabController.getActivePageIndex() == 0 ? 120 : EDITOR_HEIGHT;
            if (widget.getArea().height != height) {
                widget.height(height);
                widget.scheduleResize();
            }
        });

        String[] titles = { WildcardIndexPage.TITLE, WildcardIOPage.INPUT_TITLE,
            WildcardIOPage.OUTPUT_TITLE, WildcardFilterPage.TITLE };

        var mainContent = Flow.column()
            .background(GTGuiTextures.BACKGROUND)
            .padding(5)
            .childPadding(4)
            .coverChildren()
            .child(
                Text.dynamic(
                    () -> Component.translatable(
                        titles[tabController.isInitialised() ?
                            tabController.getActivePageIndex() : 0]
                    )
                ).asWidget()
                    .size(PAGE_WIDTH, 16).textAlign(Alignment.Center)
            )
            .child(editor);
        var panel = new ModularPanel<>(PANEL_NAME)
            .background(IDrawable.EMPTY)
            .disableHoverBackground()
            .child(mainContent)
            .coverChildren();

        // tab column
        panel.child(
            Flow.column()
                .coverChildren()
                .child(createTabButton(0, -1, tabController, INDEX_TAB_LABEL, WildcardIndexPage.TITLE))
                .child(
                    createTabButton(
                        1, 0, tabController, INPUT_TAB_LABEL, WildcardIOPage.INPUT_TITLE
                    )
                )
                .child(
                    createTabButton(
                        2, 0, tabController, OUTPUT_TAB_LABEL, WildcardIOPage.OUTPUT_TITLE
                    )
                )
                .child(
                    createTabButton(
                        3, 1, tabController,
                        FILTER_TAB_LABEL,
                        WildcardFilterPage.TITLE
                    )
                )
                .relative(mainContent)
                .rightRel(1.0f)
                .top(0)
                .decoration()
        );
        return panel;
    }

    private PageButton createTabButton(
        int index,
        int location,
        PagedWidget.Controller tabController,
        String labelKey,
        String tooltipKey
    ) {
        return new PageButton(index, tabController)
            .tab(GuiTextures.TAB_LEFT, location)
            .overlay(Text.lang(labelKey))
            .tooltip(new RichTooltip().addLine(Text.lang(tooltipKey)));
    }

    public static ButtonWidget<?> createButton(int width, IDrawable label, Runnable action) {
        return new ButtonWidget<>()
            .size(width, 18)
            .background(GuiTextures.MC_BUTTON)
            .hoverBackground(GuiTextures.MC_BUTTON_HOVERED)
            .overlay(label)
            .onMousePressed((context, button) -> {
                if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                    action.run();
                    return true;
                }
                return false;
            });
    }

    private void save() {
        inputPage.saveDrafts();
        outputPage.saveDrafts();
        filterPage.saveDrafts();
        logic.setIOComponents(WildcardPatternLogic.IO.IN, inputPage.getComponents());
        logic.setIOComponents(WildcardPatternLogic.IO.OUT, outputPage.getComponents());
        logic.setFilterComponents(filterPage.getComponents());
        onSave.accept(stack);
    }
}
