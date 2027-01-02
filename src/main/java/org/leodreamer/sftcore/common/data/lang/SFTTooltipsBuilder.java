package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.part.ConfigurableAutoMaintenanceHatchPartMachine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@DataGenScanned
public class SFTTooltipsBuilder {

    public static final String BULLET = "• ";
    public static final String POINT = "§6" + BULLET + "§7";
    // Plain-text fallback. The tooltip renderer reserves the same column for both prefixes.
    public static final String INDENT = "\u2009 ";
    public static final String DETAIL = "§7" + INDENT;

    private final List<Component> tooltips = new ArrayList<>();
    @Nullable
    private final String translationKey;
    private int nextLine;

    public static final Object2ObjectArrayMap<String, String> LANG = new Object2ObjectArrayMap<>();
    static final Map<String, TooltipEntry> ENTRIES = new HashMap<>();
    private static final Set<String> RAINBOW_KEYS = new HashSet<>();

    private SFTTooltipsBuilder(@Nullable String translationKey) {
        this.translationKey = translationKey;
    }

    public static SFTTooltipsBuilder of() {
        return new SFTTooltipsBuilder(null);
    }

    public static SFTTooltipsBuilder machine(ResourceLocation id) {
        return new SFTTooltipsBuilder(id.toLanguageKey("machine"));
    }

    public static SFTTooltipsBuilder block(ResourceLocation id) {
        return new SFTTooltipsBuilder(id.toLanguageKey("block"));
    }

    public static SFTTooltipsBuilder item(ResourceLocation id) {
        return new SFTTooltipsBuilder(id.toLanguageKey("item"));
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

    public void addTo(List<Component> components) {
        components.addAll(tooltips);
    }

    public void addTo(MachineDefinition.Properties properties) {
        properties.tooltip().tooltips(array());
    }

    public Component[] array() {
        return tooltips.toArray(new Component[0]);
    }

    private String registerTooltip(String suffix, String text) {
        if (translationKey == null) {
            throw new IllegalStateException("Inline tooltips require a registered item, block or machine");
        }
        String key = translationKey + "." + suffix;
        while (LANG.putIfAbsent(key, text) != null) {
            key = translationKey + ".tooltip." + nextLine++;
        }
        return key;
    }

    public SFTTooltipsBuilder intro(String text) {
        return description(registerTooltip("tooltip", text));
    }

    public SFTTooltipsBuilder lore(String text) {
        return insert(
            Component.translatable(registerTooltip("tooltip", text))
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)
        );
    }

    public SFTTooltipsBuilder tip(String text) {
        return component(registerTooltip("tooltip", text));
    }

    public SFTTooltipsBuilder rainbow(String text) {
        String key = registerTooltip("tooltip", text);
        RAINBOW_KEYS.add(key);
        return component(key);
    }

    public static boolean isRainbow(String key) {
        return RAINBOW_KEYS.contains(key);
    }

    public SFTTooltipsBuilder entry(TooltipEntry accent, String text, Object... args) {
        String key = registerTooltip("tooltip." + nextLine++, text);
        ENTRIES.put(key, accent);
        return component(key, args);
    }

    @Accent(TEAL)
    @RegisterLanguage("Requires an enabled %s")
    private static final String REQUIRES_CORE = "multiblock.sftcore.modular.requires_core";

    @Accent(TEAL)
    @RegisterLanguage("Requires an enabled %s, directly or via a junction")
    private static final String REQUIRES_CORE_VIA_JUNCTION = "multiblock.sftcore.modular.requires_core_via_junction";

    public SFTTooltipsBuilder requiresCore(MachineEntry<?> core) {
        return component(REQUIRES_CORE, Component.translatable(core.getId().toLanguageKey("machine")));
    }

    public SFTTooltipsBuilder requiresCoreViaJunction(MachineEntry<?> core) {
        return component(REQUIRES_CORE_VIA_JUNCTION, Component.translatable(core.getId().toLanguageKey("machine")));
    }

    @Accent(ROSE)
    @RegisterLanguage("Creative mode only")
    private static final String CREATIVE_ONLY = "sftcore.tooltip.creative_only";

    public SFTTooltipsBuilder creativeOnly() {
        return component(CREATIVE_ONLY);
    }

    @Accent(SAND)
    @RegisterLanguage("Recommended for its optimized output buffering.")
    private static final String ME_OUTPUT_OPTIMIZATION = "sftcore.tooltip.me_output_optimization";

    public SFTTooltipsBuilder optimizedMEOutput() {
        return component(ME_OUTPUT_OPTIMIZATION).modifiedBySFT();
    }

    public SFTTooltipsBuilder ebf() {
        return this.component(GTMRewriteTooltips.EBF_TEMPERATURE)
            .component(GTMRewriteTooltips.EBF_DISCOUNT)
            .component(GTMRewriteTooltips.EBF_OVERCLOCK);
    }

    public SFTTooltipsBuilder parallelizable() {
        return insert(GTCommonComponents.CAN_PARALLEL);
    }

    @Accent(ROSE)
    @RegisterLanguage("Parallel limit: Total input SU ÷ recipe SU, rounded down")
    private static final String STRESS_PARALLEL = "multiblock.sftcore.stress_parallel.tooltip";

    public SFTTooltipsBuilder stressParallel() {
        return component(STRESS_PARALLEL);
    }

    @Accent(ROSE)
    @RegisterLanguage("Parallel limit: %s")
    private static final String PARALLEL_LIMIT = "multiblock.sftcore.parallel_limit.tooltip";

    public SFTTooltipsBuilder parallelLimit(Object limit) {
        return component(PARALLEL_LIMIT, limit);
    }

    public SFTTooltipsBuilder infiniteParallel() {
        return parallelLimit(FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    @Accent(TEAL)
    @RegisterLanguage("Minimum speed: %s RPM")
    private static final String MIN_SPEED = "multiblock.sftcore.minimum_speed.tooltip";

    public SFTTooltipsBuilder minimumSpeed(float rpm) {
        return component(MIN_SPEED, KineticRecipeHelper.format(rpm));
    }

    @Accent(PEACH)
    @RegisterLanguage("Required stress: %s")
    private static final String REQUIRED_STRESS = "multiblock.sftcore.required_stress.tooltip";

    public SFTTooltipsBuilder requiredStress(Object stress) {
        var value = stress instanceof Number number ? KineticRecipeHelper.format(number.floatValue()) + " SU" : stress;
        return component(REQUIRED_STRESS, value);
    }

    @Accent(SKY)
    @RegisterLanguage("Power source: Wireless grid")
    private static final String WIRELESS_INPUT = "machine.sftcore.wireless_energy_hatch.input";

    @Accent(MINT)
    @RegisterLanguage("Power destination: Wireless grid")
    private static final String WIRELESS_OUTPUT = "machine.sftcore.wireless_energy_hatch.output";

    public SFTTooltipsBuilder wirelessEnergy(IO io) {
        return component(io == IO.IN ? WIRELESS_INPUT : WIRELESS_OUTPUT);
    }

    @Accent(SAND)
    @RegisterLanguage("With a data stick, right-click to link to your network or left-click to unlink")
    private static final String WIRELESS_BINDING = "machine.sftcore.wireless.binding";

    public SFTTooltipsBuilder wirelessBinding() {
        return component(WIRELESS_BINDING);
    }

    @Accent(SKY)
    @RegisterLanguage("Adjustable duration multiplier: %1$s–%2$s")
    private static final String DURATION_RANGE = "machine.sftcore.maintenance_hatch.duration_range";

    public SFTTooltipsBuilder autoMaintenance() {
        return component("machine.gtceu.maintenance_hatch_full_auto.tooltip")
            .component(
                DURATION_RANGE,
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MIN_DURATION_MULTIPLIER),
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MAX_DURATION_MULTIPLIER)
            );
    }

    @Accent(PEACH)
    @RegisterLanguage("Items per slot: %s")
    private static final String SLOT_CAPACITY = "machine.sftcore.huge_item_bus.slot_capacity";

    public SFTTooltipsBuilder hugeItemSlots(int slots) {
        return insert(GTCommonComponents.Tooltips.itemSlots(slots))
            .component(SLOT_CAPACITY, FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    public SFTTooltipsBuilder dualHatchStorage(int tier) {
        int slots = DualHatchPartMachine.getDualHatchInventorySize(tier);
        int capacity = DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier);
        return insert(GTCommonComponents.Tooltips.itemSlots(slots))
            .insert(GTCommonComponents.Tooltips.fluidStorageCapacity(capacity, (int) Math.sqrt(slots)));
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
    @RegisterLanguage("Use a regular input bus, not a catalyst slot")
    private static final String ACTIVE_CATALYST = "sftcore.tooltip.active_catalyst";

    public SFTTooltipsBuilder activeCatalyst() {
        return component(ACTIVE_CATALYST);
    }

    @Accent(LILAC)
    @RegisterLanguage("Catalyst slots supply only ingredients that recipes do not consume")
    private static final String CATALYST_SLOTS = "machine.sftcore.huge_item_bus.catalyst_slots";

    public SFTTooltipsBuilder catalystSlots() {
        return component(CATALYST_SLOTS);
    }

    @Accent(LILAC)
    @RegisterLanguage("The circuit slot accepts virtual catalysts")
    private static final String VIRTUAL_CATALYSTS = "machine.sftcore.programmable_hatch.virtual_catalysts";

    public SFTTooltipsBuilder virtualCatalysts() {
        return component(VIRTUAL_CATALYSTS);
    }

    public SFTTooltipsBuilder enableSharing() {
        return insert(GTCommonComponents.PART_SHARING_ENABLED);
    }

    public SFTTooltipsBuilder disableSharing() {
        return insert(GTCommonComponents.PART_SHARING_DISABLED);
    }

    @Accent(MINT)
    @RegisterLanguage("Power multiplier: %s")
    static final String ENERGY_MULTIPLIER = "multiblock.sftcore.energy_multiplier.tooltip";

    public SFTTooltipsBuilder energyMultiplier(double multiplier) {
        return this.component(ENERGY_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    @Accent(SKY)
    @RegisterLanguage("Duration multiplier: %s")
    static final String TIME_MULTIPLIER = "multiblock.sftcore.time_multiplier.tooltip";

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
    static final String MEGA_REDUCE_WITH_COIL = "multiblock.sftcore.mega_reduce_with_coil";

    @Accent(NOTE)
    @RegisterLanguage("Every %1$s K of coil temperature multiplies power by %2$s and duration by %3$s")
    static final String MEGA_REDUCE_WITH_COIL_1 = "multiblock.sftcore.mega_reduce_with_coil.1";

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
        return recipeTypes.length == 0 ? this : insert(GTMachineUtils.availableRecipeTypesTooltip(recipeTypes));
    }

    @RegisterLanguage("Installs upgrades without being consumed")
    private static final String REUSABLE_UPGRADE = "item.sftcore.super_upgrade.tooltip.description";

    public SFTTooltipsBuilder reusableUpgrade() {
        return description(REUSABLE_UPGRADE);
    }

    @RegisterLanguage("This is a universal circuit")
    static final String UNIVERSAL_CIRCUIT_INTRO = "item.sftcore.universal_circuit.tooltip.0";

    @Accent(LILAC)
    @RegisterLanguage("Circuit tier: %s")
    static final String UNIVERSAL_CIRCUIT_TIER = "item.sftcore.universal_circuit.tooltip.1";

    public SFTTooltipsBuilder universalCircuit(int tier) {
        return description(UNIVERSAL_CIRCUIT_INTRO).circuitTier(tier);
    }

    public SFTTooltipsBuilder circuitTier(int tier) {
        return component(UNIVERSAL_CIRCUIT_TIER, GTValues.VN[tier]);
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
    private static final String MODIFIED_BY_SFT = "sftcore.modified_by_sft";

    static {
        RAINBOW_KEYS.add(MODIFIED_BY_SFT);
    }

    public SFTTooltipsBuilder modifiedBySFT() {
        return insert(Component.translatable(MODIFIED_BY_SFT).withStyle(ChatFormatting.BOLD));
    }
}
