package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.modular.ModularPattern;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings.Option;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;

import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.*;

final class TerminalSession {

    private static final int WIDTH = 316;
    private static final int HEIGHT = 212;
    final ControllerInfo info;
    final StructurePlan plan;
    final Map<TierBlockCategory, List<Block>> choices;
    final Map<Option, BooleanSyncValue> switches = new EnumMap<>(Option.class);
    final List<IntSyncValue> dimensions = new ArrayList<>();
    final GenericSyncValue<FriendlyByteBuf, DockingStatus> docking;
    private final Map<TierBlockCategory, IntSyncValue> tiers = new EnumMap<>(TierBlockCategory.class);
    private final ItemStack stack;

    static ModularPanel<?> open(PlayerInventoryGuiData<?> data, PanelSyncManager sync) {
        var info = data.getUsedItemStack().get(GTDataComponents.TERMINAL_CONTROLLER_INFO);
        var plan = info == null ? null : StructurePlan.create(info.definition());
        var panel = ModularPanel.defaultPanel("terminal", WIDTH, HEIGHT);
        if (sync.isClient()) {
            panel.background(AEMuiStyle.PANEL);
        }
        if (plan == null) {
            return panel.child(Text.lang(TerminalText.UNSUPPORTED).asWidget().center());
        }
        var session = new TerminalSession(data, sync, info, plan);
        if (sync.isClient()) {
            panel.child(new TerminalWidget(session).size(WIDTH, HEIGHT));
        }
        return panel;
    }

    private TerminalSession(
        PlayerInventoryGuiData<?> data,
        PanelSyncManager sync,
        ControllerInfo info,
        StructurePlan plan
    ) {
        this.plan = plan;
        this.info = info;
        stack = data.getUsedItemStack();
        TerminalLayout.configure(plan, settings());
        var selector = new BlockSelector(settings(), info.facing(), info.upFace(), info.flipped());
        choices = selector.options(plan.pattern.getPredicates().values());
        for (var option : Option.values()) {
            var value = new BooleanSyncValue(
                () -> settings().enabled(option), v -> TerminalSettings.setEnabled(stack, option, v)
            ).allowC2S();
            switches.put(option, value);
            sync.syncValue(option.getSerializedName(), value);
        }
        choices.forEach((category, valid) -> {
            var value = new IntSyncValue(() -> {
                var block = settings().selected(category);
                return block == null ? 0 : valid.indexOf(block) + 1;
            }, index -> {
                if (index >= 0 && index <= valid.size()) {
                    int tier = index == 0 ? 0 : category.getBlocks().indexOf(valid.get(index - 1)) + 1;
                    TerminalSettings.setTier(stack, category, tier);
                }
            }).allowC2S();
            tiers.put(category, value);
            sync.syncValue(category.getId(), value);
        });
        if (plan.pattern instanceof ModularPattern modular) {
            dimensions
                .add(
                    new IntSyncValue(
                        () -> TerminalLayout.level(modular, settings()),
                        v -> TerminalSettings
                            .setDimensions(stack, List.of(Math.clamp(v, 1, modular.getModules().size())))
                    ).allowC2S()
                );
        } else {
            for (var parameter : plan.parameters) {
                dimensions.add(new IntSyncValue(() -> plan.value(parameter), v -> {
                    plan.adjust(parameter, Math.clamp(v, parameter.min(), parameter.max()) - plan.value(parameter));
                    TerminalSettings.setDimensions(stack, plan.parameters.stream().map(plan::value).toList());
                }).allowC2S());
            }
        }
        for (int i = 0; i < dimensions.size(); i++) {
            sync.syncValue("dimension", i, dimensions.get(i));
        }
        docking = GenericSyncValue.<FriendlyByteBuf, DockingStatus>builder(DockingStatus.class)
            .getter(() -> DockingStatus.read(data.getPlayer(), info))
            .serializer((buf, value) -> value.write(buf)).deserializer(DockingStatus::read)
            .copyImmutable().equalsDefault().build();
        sync.syncValue("docking", docking);
    }

    TerminalSettings settings() {
        return TerminalSettings.read(stack);
    }

    void cycle(TierBlockCategory category, int delta) {
        var tier = tiers.get(category);
        // A crystal column needs one explicit band. Automatic fallback could mix crystals from inventory.
        int first = category.getDefaultTier() == 0 ? 0 : 1;
        int size = choices.get(category).size() + 1 - first;
        tier.setIntValue(first + Math.floorMod(tier.getIntValue() - first + delta, size), true, true);
    }

    void resize(int index, int delta) {
        var value = dimensions.get(index);
        int next = value.getIntValue() + delta;
        if (plan.pattern instanceof ModularPattern modular) {
            next = Math.clamp(next, 1, modular.getModules().size());
        } else {
            var parameter = plan.parameters.get(index);
            next = Math.clamp(next, parameter.min(), parameter.max());
        }
        value.setIntValue(next, true, true);
    }
}
