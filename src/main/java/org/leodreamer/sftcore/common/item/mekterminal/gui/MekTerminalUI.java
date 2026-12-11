package org.leodreamer.sftcore.common.item.mekterminal.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.item.mekterminal.MekBuilderRegistry;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.client.gui.Icon;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.PageButton;
import brachy.modularui.widgets.PagedWidget;
import brachy.modularui.widgets.layout.Flow;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class MekTerminalUI {

    public static final int PAGE_WIDTH = 220;
    public static final int PAGE_HEIGHT = 160;
    public static final int PAGE_PADDING = 4;
    private static final String SELECT_TAB_ACTION = "mek_terminal_select_tab";

    @RegisterLanguage("Mekanism Structure Terminal")
    private static final String TITLE = "item.sftcore.mek_terminal.title";

    private final List<MekTerminalTab<?>> tabs = new ArrayList<>();
    private final PanelSyncManager syncManager;
    private int selectedPage;

    public MekTerminalUI(ItemStack terminal, PanelSyncManager syncManager) {
        this.syncManager = syncManager;
        var selected = MekBuilderRegistry.selected(terminal).id();
        for (var entry : MekBuilderRegistry.entries()) {
            if (entry.id().equals(selected)) {
                selectedPage = tabs.size();
            }
            tabs.add(entry.createTab(terminal, syncManager));
        }
    }

    public ModularPanel<?> buildUI() {
        syncManager.registerServerSyncedAction(SELECT_TAB_ACTION, packet -> {
            int index = packet.readVarInt();
            if (index >= 0 && index < tabs.size()) {
                selectedPage = index;
                tabs.get(index).select();
            }
        });

        var controller = new PagedWidget.Controller();
        var editor = new PagedWidget<>()
            .size(PAGE_WIDTH, PAGE_HEIGHT)
            .initialPage(selectedPage)
            .controller(controller)
            .onPageChange(this::onPageChanged);
        for (var tab : tabs) {
            editor.addPage(tab.createPage());
        }

        var content = Flow.column()
            .size(PAGE_WIDTH + 12, PAGE_HEIGHT + 30)
            .padding(6)
            .childPadding(4)
            .background(AEMuiStyle.PANEL)
            .child(
                Text.lang(TITLE).color(AEMuiStyle::textColor).shadow(false)
                    .asWidget().widthRel(1).height(14).textAlign(Alignment.Center)
            )
            .child(editor);
        var panel = new ModularPanel<>("mek_terminal")
            .background(IDrawable.EMPTY)
            .disableHoverBackground()
            .child(content)
            .coverChildren();
        panel.child(createTabColumn(controller).relative(content).rightRel(1).top(4).decoration());
        return panel;
    }

    private void onPageChanged(int index) {
        // PagedWidget also invokes this callback during initialization.
        if (index != selectedPage) {
            selectedPage = index;
            syncManager.callSyncedAction(SELECT_TAB_ACTION, packet -> packet.writeVarInt(index));
        }
    }

    private Flow createTabColumn(PagedWidget.Controller controller) {
        var column = Flow.column().coverChildren();
        for (int index = 0; index < tabs.size(); index++) {
            var tab = tabs.get(index);
            column.child(
                new PageButton(index, controller)
                    .size(24)
                    .background(true, AEMuiStyle.icon(Icon.TAB_BUTTON_BACKGROUND_FOCUS))
                    .background(false, AEMuiStyle.icon(Icon.TAB_BUTTON_BACKGROUND))
                    .padding(4)
                    .overlay(tab.tabIcon().asIcon().size(16))
                    .tooltip(new RichTooltip().addLine(Text.of(tab.title())))
            );
        }
        return column;
    }
}
