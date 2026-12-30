package org.leodreamer.sftcore.common.machine.multiblock.chemical;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.recipe.condition.ChemicalModulesCondition;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.mui.GTByteBufAdapters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.CHEMICAL_RESEARCH_MODULE;

@DataGenScanned
public final class ChemicalDisplay {

    @RegisterLanguage("Connected modules: %s")
    public static final String MODULES = "gui.sftcore.chemical.modules";
    @RegisterLanguage("Connected to %s")
    public static final String CONNECTED = "gui.sftcore.chemical.connected";
    @RegisterLanguage("No control core connected")
    public static final String DISCONNECTED = "gui.sftcore.chemical.disconnected";
    @RegisterLanguage("Connect a research module directly or via a junction")
    public static final String MISSING_RESEARCH = "gui.sftcore.chemical.missing_research";
    @RegisterLanguage("Conflict: multiple control cores")
    public static final String CONFLICT = "gui.sftcore.chemical.conflict";
    @RegisterLanguage("Missing: %s")
    private static final String MISSING_MODULE = "gui.sftcore.chemical.missing_module";
    @RegisterLanguage("Standalone operation")
    private static final String STANDALONE = "gui.sftcore.chemical.standalone";
    @RegisterLanguage("Linked: −25%% cycle time")
    private static final String LINKED_BONUS = "gui.sftcore.chemical.linked_bonus";

    private final ChemicalLink link;
    private @Nullable ChemicalNetwork previous;
    private @Nullable GTRecipe previousFailure;
    private boolean previousPower;
    private Component text = Component.empty();

    private ChemicalDisplay(ChemicalLink link) {
        this.link = link;
    }

    static IWidget connection(ChemicalLink link, PanelSyncManager syncManager) {
        var formed = syncManager.getOrCreateSyncHandler(
            "isFormed", BooleanSyncValue.class, () -> new BooleanSyncValue(link.getMachine()::isFormed)
        );
        var status = GenericSyncValue.<FriendlyByteBuf, Component>builder(Component.class)
            .adapter(GTByteBufAdapters.COMPONENT)
            .getter(new ChemicalDisplay(link)::getText)
            .copyImmutable()
            .build();
        syncManager.syncValue("chemicalConnection", status);
        return Text.dynamic(status::getValue).asWidget().widthRel(1).setEnabledIf(w -> formed.getBoolValue());
    }

    private Component getText() {
        var network = link.network();
        var failure = link.getMachine() instanceof ChemicalControlCoreMachine core ?
            core.getRecipeLogic().getBestFailureRecipe() : null;
        if (previous != network || previousFailure != failure || previousPower != network.powered()) {
            previous = network;
            previousFailure = failure;
            previousPower = network.powered();
            text = describe(network, failure);
        }
        return text;
    }

    private Component describe(ChemicalNetwork network, @Nullable GTRecipe failure) {
        if (network.conflict()) {
            return Component.translatable(CONFLICT).withStyle(ChatFormatting.RED);
        }
        if (link.getMachine() instanceof ChemicalControlCoreMachine) {
            var modules = network.modules();
            int total = modules.values().stream().mapToInt(Integer::intValue).sum();
            var display = Component.translatable(MODULES, total).withStyle(ChatFormatting.AQUA);
            if (!modules.containsKey(CHEMICAL_RESEARCH_MODULE.get())) {
                display.append("\n").append(Component.translatable(MISSING_RESEARCH).withStyle(ChatFormatting.YELLOW));
            }
            if (failure != null) {
                appendMissing(display, network, failure);
            }
            modules.forEach(
                (module, count) -> display.append("\n")
                    .append(Component.translatable(module.getDescriptionId()).withStyle(ChatFormatting.WHITE))
                    .append(" ×" + count)
            );
            return display;
        }
        var core = network.core();
        var display = core == null ? Component.translatable(DISCONNECTED).withStyle(ChatFormatting.YELLOW) :
            Component.translatable(CONNECTED, Component.translatable(core.getDefinition().getDescriptionId()))
                .withStyle(ChatFormatting.GREEN)
                .append("\n")
                .append(Component.literal(core.getBlockPos().toShortString()).withStyle(ChatFormatting.WHITE));
        if (link.getMachine() instanceof ChemicalProcessMachine) {
            display.append("\n").append(
                network.powered() ? Component.translatable(LINKED_BONUS).withStyle(ChatFormatting.AQUA) :
                    Component.translatable(STANDALONE).withStyle(ChatFormatting.GRAY)
            );
        }
        return display;
    }

    private static void appendMissing(MutableComponent display, ChemicalNetwork network, GTRecipe recipe) {
        for (var condition : recipe.conditions) {
            if (!(condition instanceof ChemicalModulesCondition required) || required.isReverse()) {
                continue;
            }
            for (var module : required.modules()) {
                if (!network.modules().containsKey(module)) {
                    var name = Component.translatable(module.getDescriptionId());
                    display.append("\n")
                        .append(Component.translatable(MISSING_MODULE, name).withStyle(ChatFormatting.RED));
                }
            }
        }
    }
}
