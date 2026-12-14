package org.leodreamer.sftcore.common.item.mekterminal;

import org.leodreamer.sftcore.common.data.SFTDataComponents;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IMekMultiblockBuilder;
import org.leodreamer.sftcore.common.item.mekterminal.builder.impl.*;
import org.leodreamer.sftcore.common.item.mekterminal.gui.MekTerminalTab;
import org.leodreamer.sftcore.common.item.mekterminal.gui.impl.*;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.value.sync.PanelSyncManager;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MekBuilderRegistry {

    /**
     * Builder's id -> Registry entry
     */
    private static final Map<ResourceLocation, Entry<?>> ENTRIES = new LinkedHashMap<>();

    // spotless:off
    @SuppressWarnings("unused")
    public static final Entry<?>
        THERMAL_EVAPORATION = register(ThermalEvaporationBuilder::new, ThermalEvaporationTab::new),
        INDUCTION_MATRIX = register(InductionMatrixBuilder::new, InductionMatrixTab::new),
        THERMAL_BOILER = register(ThermalBoilerBuilder::new, ThermalBoilerTab::new),
        FISSION_REACTOR = register(FissionReactorBuilder::new, FissionReactorTab::new),
        INDUSTRIAL_TURBINE = register(IndustrialTurbineBuilder::new, IndustrialTurbineTab::new),
        FUSION_REACTOR = register(FusionReactorBuilder::new, FusionReactorTab::new),
        SUPERCRITICAL_PHASE_SHIFTER = register(SPSBuilder::new, SPSTab::new);
    // spotless:on

    public static <T extends IMekMultiblockBuilder> Entry<T> register(
        Supplier<T> builderSupplier,
        TabFactory<T> tabFactory
    ) {
        var builder = builderSupplier.get();
        var entry = new Entry<>(builder, tabFactory);
        ENTRIES.put(builder.id(), entry);
        return entry;
    }

    public static Collection<Entry<?>> entries() {
        return ENTRIES.values();
    }

    public static void setSelected(ItemStack terminal, IMekMultiblockBuilder builder) {
        terminal.set(SFTDataComponents.MEK_SELECTED_BUILDER, builder.id());
    }

    public static Entry<?> selected(ItemStack terminal) {
        return ENTRIES.getOrDefault(terminal.get(SFTDataComponents.MEK_SELECTED_BUILDER), INDUCTION_MATRIX);
    }

    @FunctionalInterface
    public interface TabFactory<T extends IMekMultiblockBuilder> {

        MekTerminalTab<T> create(T builder, ItemStack terminal, PanelSyncManager syncManager);
    }

    public record Entry<T extends IMekMultiblockBuilder>(T builder, TabFactory<T> tabFactory) {

        public ResourceLocation id() {
            return builder.id();
        }

        public MekTerminalTab<T> createTab(ItemStack terminal, PanelSyncManager syncManager) {
            return tabFactory.create(builder, terminal, syncManager);
        }
    }
}
