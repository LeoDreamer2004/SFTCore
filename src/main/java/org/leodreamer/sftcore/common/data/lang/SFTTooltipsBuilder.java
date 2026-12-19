package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.part.ConfigurableAutoMaintenanceHatchPartMachine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SFTTooltipsBuilder {

    public static final String BULLET = "• ";
    public static final String POINT = "§6" + BULLET + "§7";
    // Plain-text fallback. The tooltip renderer reserves the same column for both prefixes.
    public static final String INDENT = "\u2009 ";
    public static final String DETAIL = "§7" + INDENT;

    private final List<Component> tooltips;
    private int nextLine;
    @Nullable
    private final ResourceLocation id;

    public static final Object2ObjectArrayMap<String, String> LANG = new Object2ObjectArrayMap<>();
    static final Map<String, TooltipEntry> ENTRIES = new HashMap<>();

    SFTTooltipsBuilder(@Nullable ResourceLocation id) {
        tooltips = new ArrayList<>();
        this.id = id;
    }

    public static SFTTooltipsBuilder of() {
        return new SFTTooltipsBuilder(null);
    }

    public static SFTTooltipsBuilder machine(ResourceLocation id) {
        return new SFTTooltipsBuilder(id);
    }

    public static MutableComponent bullet(Component text) {
        return Component.empty().withStyle(ChatFormatting.GRAY)
            .append(Component.literal(BULLET).withStyle(ChatFormatting.GOLD))
            .append(text);
    }

    public SFTTooltipsBuilder component(String translateKey, Object... args) {
        return insert(Component.translatable(translateKey, args));
    }

    public SFTTooltipsBuilder description(String translateKey, Object... args) {
        return insert(Component.translatable(translateKey, args).withStyle(ChatFormatting.GRAY));
    }

    public SFTTooltipsBuilder insert(Component component) {
        tooltips.add(component);
        return this;
    }

    public List<Component> list() {
        return tooltips;
    }

    public void addTo(List<Component> components) {
        components.addAll(tooltips);
    }

    public void addTo(MachineDefinition.Properties properties) {
        for (var tooltip : tooltips) {
            properties.tooltips().add(() -> tooltip);
        }
    }

    public Component[] array() {
        return tooltips.toArray(new Component[0]);
    }

    public SFTTooltipsBuilder tip(String tooltip) {
        if (this.id == null) {
            throw new IllegalStateException("Cannot insert a tip without an id");
        }
        var key = id.getNamespace() + ".machine." + id.getPath() + ".tooltip";
        LANG.put(key, tooltip); // the tooltip is auto-shown

        return this;
    }

    public SFTTooltipsBuilder entry(TooltipEntry accent, String text, Object... args) {
        if (id == null) {
            throw new IllegalStateException("Cannot insert a tooltip line without a machine");
        }
        String key = id.getNamespace() + ".machine." + id.getPath() + ".tooltip." + nextLine++;
        LANG.put(key, text);
        ENTRIES.put(key, accent);
        return component(key, args);
    }

    @Accent(ROSE)
    @RegisterLanguage("Creative mode only")
    private static final String CREATIVE_ONLY = "sftcore.tooltip.creative_only";

    public SFTTooltipsBuilder creativeOnly() {
        return component(CREATIVE_ONLY);
    }

    public SFTTooltipsBuilder ebf() {
        return this.component(GTMRewriteTooltips.EBF_TEMPERATURE)
            .component(GTMRewriteTooltips.EBF_DISCOUNT)
            .component(GTMRewriteTooltips.EBF_OVERCLOCK);
    }

    public SFTTooltipsBuilder parallelizable() {
        return this.component(GTMRewriteTooltips.PARALLELIZABLE);
    }

    @Accent(ROSE)
    @RegisterLanguage("Parallel limit: Total input SU ÷ recipe SU, rounded down")
    private static final String STRESS_PARALLEL = "sftcore.multiblock.stress_parallel.tooltip";

    public SFTTooltipsBuilder stressParallel() {
        return component(STRESS_PARALLEL);
    }

    @Accent(ROSE)
    @RegisterLanguage("Parallel limit: %s")
    private static final String PARALLEL_LIMIT = "sftcore.multiblock.parallel_limit.tooltip";

    public SFTTooltipsBuilder infiniteParallel() {
        return component(PARALLEL_LIMIT, FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    @Accent(TEAL)
    @RegisterLanguage("Minimum speed: %s RPM")
    private static final String MIN_SPEED = "sftcore.multiblock.minimum_speed.tooltip";

    public SFTTooltipsBuilder minimumSpeed(float rpm) {
        return component(MIN_SPEED, KineticRecipeHelper.format(rpm));
    }

    @Accent(SAND)
    @RegisterLanguage("Enabled kinetic input boxes draw stress even when the machine is idle")
    private static final String IDLE_STRESS = "sftcore.machine.kinetic_input_box.idle_stress";

    public SFTTooltipsBuilder idleStress() {
        return component(IDLE_STRESS);
    }

    @Accent(SAND)
    @RegisterLanguage("With a data stick, right-click to link to your network or left-click to unlink")
    private static final String WIRELESS_BINDING = "sftcore.machine.wireless.binding";

    public SFTTooltipsBuilder wirelessBinding() {
        return component(WIRELESS_BINDING);
    }

    @Accent(SKY)
    @RegisterLanguage("Adjustable duration multiplier: %1$s–%2$s")
    private static final String DURATION_RANGE = "sftcore.machine.maintenance_hatch.duration_range";

    public SFTTooltipsBuilder autoMaintenance() {
        return component("gtceu.machine.auto_maintenance_hatch.tooltip")
            .component(
                DURATION_RANGE,
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MIN_DURATION_MULTIPLIER),
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MAX_DURATION_MULTIPLIER)
            );
    }

    @Accent(PEACH)
    @RegisterLanguage("Items per slot: %s")
    private static final String SLOT_CAPACITY = "sftcore.machine.huge_item_bus.slot_capacity";

    public SFTTooltipsBuilder hugeItemSlots(int slots) {
        return component("gtceu.universal.tooltip.item_storage_capacity", slots)
            .component(SLOT_CAPACITY, FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    @Accent(SKY)
    @RegisterLanguage("Chemical capacity: %s mB")
    private static final String CHEMICAL_CAPACITY = "sftcore.tooltip.chemical_storage_capacity";

    @Accent(SKY)
    @RegisterLanguage("Chemical capacity: %1$s tanks of %2$s mB")
    private static final String CHEMICAL_CAPACITY_MULTI = "sftcore.tooltip.chemical_storage_capacity_multi";

    public SFTTooltipsBuilder chemicalCapacity(int slots, long capacity) {
        String amount = FormattingUtil.formatNumbers(capacity);
        return slots == 1 ? component(CHEMICAL_CAPACITY, amount) : component(CHEMICAL_CAPACITY_MULTI, slots, amount);
    }

    @Accent(LILAC)
    @RegisterLanguage("Catalyst slots supply only ingredients that recipes do not consume")
    private static final String CATALYST_SLOTS = "sftcore.machine.huge_item_bus.catalyst_slots";

    public SFTTooltipsBuilder catalystSlots() {
        return component(CATALYST_SLOTS);
    }

    @Accent(LILAC)
    @RegisterLanguage("The circuit slot accepts virtual catalysts")
    private static final String VIRTUAL_CATALYSTS = "sftcore.machine.programmable_hatch.virtual_catalysts";

    public SFTTooltipsBuilder virtualCatalysts() {
        return component(VIRTUAL_CATALYSTS);
    }

    public SFTTooltipsBuilder enableSharing() {
        return this.component(GTMRewriteTooltips.ENABLE_SHARING);
    }

    public SFTTooltipsBuilder disableSharing() {
        return this.component(GTMRewriteTooltips.DISABLE_SHARING);
    }

    @Accent(MINT)
    @RegisterLanguage("Power multiplier: %s")
    static final String ENERGY_MULTIPLIER = "sftcore.multiblock.energy_multiplier.tooltip";

    public SFTTooltipsBuilder energyMultiplier(double multiplier) {
        return this.component(ENERGY_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    @Accent(SKY)
    @RegisterLanguage("Duration multiplier: %s")
    static final String TIME_MULTIPLIER = "sftcore.multiblock.time_multiplier.tooltip";

    public SFTTooltipsBuilder timeMultiplier(double multiplier) {
        return this.component(TIME_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    public SFTTooltipsBuilder perfectOverlock() {
        return this.component(GTMRewriteTooltips.PERFECT_OVERCLOCK)
            .component(GTMRewriteTooltips.PERFECT_OVERCLOCK_DETAILS);
    }

    public SFTTooltipsBuilder halfPerfectOverlock() {
        return this.component(GTMRewriteTooltips.HALF_PERFECT_OVERCLOCK)
            .component(GTMRewriteTooltips.HALF_PERFECT_OVERCLOCK_DETAILS);
    }

    public SFTTooltipsBuilder allowLaser() {
        return this.component(GTMRewriteTooltips.ALLOW_LASER)
            .component(GTMRewriteTooltips.ALLOW_LASER_DETAILS);
    }

    public SFTTooltipsBuilder gcymReduce() {
        return this.energyMultiplier(SFTRecipeModifiers.GCYM_EUT_MULTIPLIER)
            .timeMultiplier(SFTRecipeModifiers.GCYM_DURATION_MULTIPLIER);
    }

    @Accent(ROSE)
    @RegisterLanguage("Coil discount")
    static final String MEGA_REDUCE_WITH_COIL = "sftcore.multiblock.mega_reduce_with_coil";

    @Accent(NOTE)
    @RegisterLanguage("Every %1$s K of coil temperature multiplies power by %2$s and duration by %3$s")
    static final String MEGA_REDUCE_WITH_COIL_1 = "sftcore.multiblock.mega_reduce_with_coil.1";

    public SFTTooltipsBuilder megaReduceWithCoil() {
        return this.component(MEGA_REDUCE_WITH_COIL)
            .component(
                MEGA_REDUCE_WITH_COIL_1,
                FormattingUtil.formatNumbers(SFTRecipeModifiers.MEGA_COIL_TEMP_LEVEL),
                FormattingUtil.formatNumbers(SFTRecipeModifiers.MEGA_COIL_EUT_MULTIPLIER),
                FormattingUtil.formatNumbers(SFTRecipeModifiers.MEGA_COIL_DURATION_MULTIPLIER)
            );
    }

    public SFTTooltipsBuilder availableTypes(GTRecipeTypeEntry... recipeTypes) {
        int number = recipeTypes.length;
        if (number == 0) {
            return this;
        }
        return this.component(
            GTMRewriteTooltips.recipeTypes(number),
            Arrays.stream(recipeTypes)
                .map(GTRecipeTypeEntry::getName)
                .toArray()
        );
    }

    @RegisterLanguage("This is a universal circuit")
    static final String UNIVERSAL_CIRCUIT_INTRO = "item.sftcore.universal_circuit.tooltip.0";

    @Accent(LILAC)
    @RegisterLanguage("Circuit tier: %s")
    static final String UNIVERSAL_CIRCUIT_TIER = "item.sftcore.universal_circuit.tooltip.1";

    public SFTTooltipsBuilder universalCircuit(int tier) {
        return description(UNIVERSAL_CIRCUIT_INTRO)
            .component(UNIVERSAL_CIRCUIT_TIER, GTValues.VN[tier]);
    }

    @RegisterLanguage("Textures come from: %s")
    static final String TEXTURE_COME_FROM = "sftcore.texture_come_from";

    public SFTTooltipsBuilder textureComeFrom(String where) {
        return description(TEXTURE_COME_FROM, where);
    }

    @RegisterLanguage("Structures come from: %s")
    static final String STRUCTURE_COME_FROM = "sftcore.structure_come_from";

    public SFTTooltipsBuilder structureComeFrom(String where) {
        return description(STRUCTURE_COME_FROM, where);
    }

    @RegisterLanguage("Modified By SFT")
    public static final String MODIFIED_BY_SFT = "sftcore.modified_by_sft";

    public SFTTooltipsBuilder modifiedBySFT() {
        return this.component(MODIFIED_BY_SFT);
    }
}
