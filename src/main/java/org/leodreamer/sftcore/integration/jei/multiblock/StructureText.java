package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.data.lang.StructureLabels;

import com.gregtechceu.gtceu.api.multiblock.predicates.SettingsHolder;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import org.jetbrains.annotations.Nullable;

import java.util.List;

@DataGenScanned
final class StructureText {

    @RegisterLanguage("At least %s")
    static final String MIN = "gui.sftcore.structure.minimum";
    @RegisterLanguage("At most %s")
    static final String MAX = "gui.sftcore.structure.maximum";
    @RegisterLanguage("Exactly %s")
    static final String EXACT = "gui.sftcore.structure.exact";
    @RegisterLanguage("%s in total")
    static final String TOGETHER = "gui.sftcore.structure.combined";
    @RegisterLanguage("%s per layer")
    static final String EACH_LAYER = "gui.sftcore.structure.per_layer";
    @RegisterLanguage("%s, %s")
    static final String JOIN = "gui.sftcore.structure.join";
    @RegisterLanguage("Height")
    static final String HEIGHT = "gui.sftcore.structure.height";
    @RegisterLanguage("Length")
    static final String LENGTH = "gui.sftcore.structure.length";
    @RegisterLanguage("Top")
    static final String UP = "gui.sftcore.structure.up";
    @RegisterLanguage("Bottom")
    static final String DOWN = "gui.sftcore.structure.down";
    @RegisterLanguage("Left")
    static final String LEFT = "gui.sftcore.structure.left";
    @RegisterLanguage("Right")
    static final String RIGHT = "gui.sftcore.structure.right";
    @RegisterLanguage("Front")
    static final String FRONT = "gui.sftcore.structure.front";
    @RegisterLanguage("Back")
    static final String BACK = "gui.sftcore.structure.back";
    @RegisterLanguage("%s %s (%s–%s)")
    static final String PARAMETER = "gui.sftcore.structure.dimension";
    @RegisterLanguage("Increase %s")
    static final String MORE = "gui.sftcore.structure.increase";
    @RegisterLanguage("Decrease %s")
    static final String LESS = "gui.sftcore.structure.decrease";
    @RegisterLanguage("Layer %s of %s")
    static final String LAYER = "gui.sftcore.structure.layer";
    @RegisterLanguage("All %s layers")
    static final String ALL = "gui.sftcore.structure.all_layers";
    @RegisterLanguage("Module tier %s")
    static final String TIER = "gui.sftcore.structure.tier";
    @RegisterLanguage("Base structure")
    static final String BASE = "gui.sftcore.structure.base";
    @RegisterLanguage("Order added blocks only")
    static final String ORDER_ADDED = "gui.sftcore.structure.order_added";
    @RegisterLanguage("Reset view")
    static final String RESET = "gui.sftcore.structure.reset";
    @RegisterLanguage("No structure preview available")
    static final String NO_PREVIEW = "gui.sftcore.structure.unavailable";
    @RegisterLanguage("Previous page")
    static final String PREVIOUS = "gui.sftcore.structure.previous";
    @RegisterLanguage("Next page")
    static final String NEXT = "gui.sftcore.structure.next";
    @RegisterLanguage("Single Fluid Output Hatch")
    static final String SINGLE_FLUID_OUT = "gui.sftcore.structure.single_output";
    @RegisterLanguage("Single Fluid Input Hatch")
    static final String SINGLE_FLUID_IN = "gui.sftcore.structure.single_input";
    @RegisterLanguage("Frames")
    static final String FRAMES = "gui.sftcore.structure.frames";
    @RegisterLanguage("Framed Pipes")
    static final String PIPES = "gui.sftcore.structure.framed_pipes";

    private StructureText() {}

    static Component dimension(StructurePlan.Parameter parameter, boolean span) {
        if (span) {
            return Component.translatable(parameter.axis() == Direction.Axis.Y ? HEIGHT : LENGTH);
        }
        return Component.translatable(switch (parameter.direction()) {
            case UP -> UP;
            case DOWN -> DOWN;
            case LEFT -> LEFT;
            case RIGHT -> RIGHT;
            case FRONT -> FRONT;
            case BACK -> BACK;
        });
    }

    static Component group(String family, Component fallback) {
        String key = switch (family) {
            case "HeatingCoils" -> StructureLabels.COILS;
            case "CleanroomFilters" -> StructureLabels.FILTERS;
            case "RotorHolder" -> StructureLabels.ROTOR;
            case "PSS-Batteries" -> StructureLabels.BATTERIES;
            case "Frames" -> FRAMES;
            case "FramedPipes" -> PIPES;
            case "maintenance" -> "machine.gtceu.maintenance_hatch";
            case "muffler" -> StructureLabels.MUFFLER;
            case "export_fluids_1x" -> SINGLE_FLUID_OUT;
            case "import_fluids_1x" -> SINGLE_FLUID_IN;
            default -> "sftcore.jade.structure." + family;
        };
        return I18n.exists(key) ? Component.translatable(key) : fallback;
    }

    record Limit(int min, int max, boolean shared, boolean perLayer) {

        static void collect(List<Limit> limits, SettingsHolder<?> rule, boolean shared) {
            add(limits, rule.getMinCount(), rule.getMaxCount(), shared, false);
            add(limits, rule.getMinSliceCount(), rule.getMaxSliceCount(), shared, true);
        }

        private static void add(List<Limit> limits, int min, int max, boolean shared, boolean perLayer) {
            if (min > 0 || max >= 0) {
                var limit = new Limit(min, max, shared, perLayer);
                if (!limits.contains(limit)) {
                    limits.add(limit);
                }
            }
        }

        Component text() {
            Component phrase;
            if (min == max) {
                phrase = Component.translatable(EXACT, min);
            } else if (min <= 0) {
                phrase = Component.translatable(MAX, max);
            } else if (max < 0) {
                phrase = Component.translatable(MIN, min);
            } else {
                phrase = Component
                    .translatable(JOIN, Component.translatable(MIN, min), Component.translatable(MAX, max));
            }
            if (shared) {
                phrase = Component.translatable(TOGETHER, phrase);
            }
            return perLayer ? Component.translatable(EACH_LAYER, phrase) : phrase;
        }
    }

    @Nullable
    static Component limits(List<Limit> limits) {
        return limits.stream().map(Limit::text)
            .reduce((a, b) -> Component.translatable(JOIN, a, b)).orElse(null);
    }
}
