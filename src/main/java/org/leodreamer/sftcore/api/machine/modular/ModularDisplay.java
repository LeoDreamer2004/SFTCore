package org.leodreamer.sftcore.api.machine.modular;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.mui.GTByteBufAdapters;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

@DataGenScanned
final class ModularDisplay {

    @RegisterLanguage("Connected modules: %s")
    private static final String MODULES = "gui.sftcore.modular.modules";
    @RegisterLanguage("Connected to %s")
    private static final String CONNECTED = "gui.sftcore.modular.connected";
    @RegisterLanguage("No control core connected")
    private static final String DISCONNECTED = "gui.sftcore.modular.disconnected";
    @RegisterLanguage("Conflict: multiple control cores")
    private static final String CONFLICT = "gui.sftcore.modular.conflict";
    @RegisterLanguage("Control core disabled")
    private static final String CORE_DISABLED = "gui.sftcore.modular.core_disabled";

    private final ModularLink link;
    private @Nullable ModularNetwork previous;
    private @Nullable GTRecipe previousFailure;
    private Component text = Component.empty();

    private ModularDisplay(ModularLink link) {
        this.link = link;
    }

    static IWidget connection(ModularLink link, PanelSyncManager syncManager) {
        var formed = syncManager.getOrCreateSyncHandler(
            "isFormed", BooleanSyncValue.class, () -> new BooleanSyncValue(link.getMachine()::isFormed)
        );
        var status = GenericSyncValue.<FriendlyByteBuf, Component>builder(Component.class)
            .adapter(GTByteBufAdapters.COMPONENT)
            .getter(new ModularDisplay(link)::getText)
            .copyImmutable()
            .build();
        syncManager.syncValue("modularConnection", status);
        return Text.dynamic(status::getValue).asWidget().widthRel(1).setEnabledIf(w -> formed.getBoolValue());
    }

    private Component getText() {
        var network = link.network();
        var failure = link.getMachine() instanceof ModularMultiblockMachine module ?
            module.getRecipeLogic().getBestFailureRecipe() : null;
        if (previous != network || previousFailure != failure) {
            previous = network;
            previousFailure = failure;
            text = describe(network, failure);
        }
        return text;
    }

    private Component describe(ModularNetwork network, @Nullable GTRecipe failure) {
        var unavailable = link.unavailableReason();
        if (unavailable != null) {
            return unavailable;
        }
        if (network.conflict()) {
            return Component.translatable(CONFLICT).withStyle(ChatFormatting.RED);
        }
        var core = network.core();
        if (core != null && core == link.getMachine()) {
            var modules = network.modules();
            int total = modules.values().stream().mapToInt(Integer::intValue).sum();
            var display = Component.translatable(MODULES, total).withStyle(ChatFormatting.AQUA);
            if (!network.enabled()) {
                display.append("\n").append(Component.translatable(CORE_DISABLED).withStyle(ChatFormatting.YELLOW));
            }
            modules.forEach(
                (module, count) -> display.append("\n")
                    .append(Component.translatable(module.getDescriptionId()).withStyle(ChatFormatting.WHITE))
                    .append(" ×" + count)
            );
            return display;
        }
        if (core == null) {
            return Component.translatable(DISCONNECTED).withStyle(ChatFormatting.YELLOW);
        }
        var status = network.enabled() ?
            Component.translatable(CONNECTED, Component.translatable(core.getDefinition().getDescriptionId()))
                .withStyle(ChatFormatting.GREEN) :
            Component.translatable(CORE_DISABLED).withStyle(ChatFormatting.YELLOW);
        status.append("\n")
            .append(Component.literal(core.getBlockPos().toShortString()).withStyle(ChatFormatting.WHITE));
        if (network.enabled() && failure != null && link.getMachine() instanceof ModularMultiblockMachine module) {
            module.appendModuleRequirements(status, failure);
        }
        return status;
    }
}
