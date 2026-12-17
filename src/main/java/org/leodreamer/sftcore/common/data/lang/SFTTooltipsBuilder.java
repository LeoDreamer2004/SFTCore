package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.kinetics.KineticRecipeHelper;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.part.ConfigurableAutoMaintenanceHatchPartMachine;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SFTTooltipsBuilder {

    public static final String POINT = "§6• §7";

    private final List<Component> tooltips;
    private int nextLine;
    @Nullable
    private final ResourceLocation id;

    public static final Object2ObjectArrayMap<String, String> LANG = new Object2ObjectArrayMap<>();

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
            .append(Component.literal("• ").withStyle(ChatFormatting.GOLD))
            .append(text);
    }

    public SFTTooltipsBuilder component(String translateKey, Object... args) {
        return insert(Component.translatable(translateKey, args));
    }

    public SFTTooltipsBuilder insert(Component component) {
        tooltips.add(component);
        return this;
    }

    public SFTTooltipsBuilder insert(Component... component) {
        tooltips.addAll(Arrays.asList(component));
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

    public SFTTooltipsBuilder intro(String... contents) {
        for (String content : contents) {
            line(content);
        }
        return this;
    }

    public SFTTooltipsBuilder line(String text, Object... args) {
        if (id == null) {
            throw new IllegalStateException("Cannot insert a tooltip line without a machine");
        }
        String key = id.getNamespace() + ".machine." + id.getPath() + ".tooltip." + nextLine++;
        LANG.put(key, text);
        return component(key, args);
    }

    public SFTTooltipsBuilder creativeOnly() {
        GTMachines.CREATIVE_TOOLTIPS.accept(ItemStack.EMPTY, tooltips);
        return this;
    }

    public SFTTooltipsBuilder ebf() {
        return this.component(GTMRewriteTooltips.EBF_TEMPERATURE)
            .component(GTMRewriteTooltips.EBF_DISCOUNT)
            .component(GTMRewriteTooltips.EBF_OVERCLOCK);
    }

    public SFTTooltipsBuilder parallelizable() {
        return this.component(GTMRewriteTooltips.PARALLELIZABLE);
    }

    @RegisterLanguage("§c● §lParallel limit§r§c: §7Total input SU ÷ recipe SU, rounded down")
    private static final String STRESS_PARALLEL = "sftcore.multiblock.stress_parallel.tooltip";

    public SFTTooltipsBuilder stressParallel() {
        return component(STRESS_PARALLEL);
    }

    @RegisterLanguage("§c● §lParallel limit§r§c: §f%s")
    private static final String PARALLEL_LIMIT = "sftcore.multiblock.parallel_limit.tooltip";

    public SFTTooltipsBuilder infiniteParallel() {
        return component(PARALLEL_LIMIT, FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    @RegisterLanguage("§b● §lMinimum speed§r§b: §f%s RPM")
    private static final String MIN_SPEED = "sftcore.multiblock.minimum_speed.tooltip";

    public SFTTooltipsBuilder minimumSpeed(float rpm) {
        return component(MIN_SPEED, KineticRecipeHelper.format(rpm));
    }

    @RegisterLanguage(POINT + "Enabled kinetic input boxes draw §estress §7even when idle")
    private static final String IDLE_STRESS = "sftcore.machine.kinetic_input_box.idle_stress";

    public SFTTooltipsBuilder idleStress() {
        return component(IDLE_STRESS);
    }

    @RegisterLanguage(POINT + "Use a §bdata stick§7: §eright-click §7to bind to your network, §eleft-click §7to unbind")
    private static final String WIRELESS_BINDING = "sftcore.machine.wireless.binding";

    public SFTTooltipsBuilder wirelessBinding() {
        return component(WIRELESS_BINDING);
    }

    @RegisterLanguage("§9● §lAdjustable duration multiplier§r§9: §f%1$s–%2$s")
    private static final String DURATION_RANGE = "sftcore.machine.maintenance_hatch.duration_range";

    public SFTTooltipsBuilder autoMaintenance() {
        return component("gtceu.machine.auto_maintenance_hatch.tooltip")
            .component(
                DURATION_RANGE,
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MIN_DURATION_MULTIPLIER),
                FormattingUtil.formatNumbers(ConfigurableAutoMaintenanceHatchPartMachine.MAX_DURATION_MULTIPLIER)
            );
    }

    @RegisterLanguage("§6● §lItems per slot§r§6: §f%s")
    private static final String SLOT_CAPACITY = "sftcore.machine.huge_item_bus.slot_capacity";

    public SFTTooltipsBuilder hugeItemSlots(int slots) {
        return component("gtceu.universal.tooltip.item_storage_capacity", slots)
            .component(SLOT_CAPACITY, FormattingUtil.formatNumbers(Integer.MAX_VALUE));
    }

    @RegisterLanguage(POINT + "Catalyst slots only supply §enon-consumable §7ingredients")
    private static final String CATALYST_SLOTS = "sftcore.machine.huge_item_bus.catalyst_slots";

    public SFTTooltipsBuilder catalystSlots() {
        return component(CATALYST_SLOTS);
    }

    @RegisterLanguage(POINT + "Place §bvirtual catalysts §7in the circuit slot")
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

    @RegisterLanguage("§a● §lPower multiplier§r§a: §f%s")
    static final String ENERGY_MULTIPLIER = "sftcore.multiblock.energy_multiplier.tooltip";

    public SFTTooltipsBuilder energyMultiplier(double multiplier) {
        return this.component(ENERGY_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    @RegisterLanguage("§9● §lDuration multiplier§r§9: §f%s")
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

    @RegisterLanguage("§c● §lCoil discount§r")
    static final String MEGA_REDUCE_WITH_COIL = "sftcore.multiblock.mega_reduce_with_coil";

    @RegisterLanguage(
        "§7   Every §f%1$s K §7of coil temperature multiplies power by §f%2$s §7and duration by §f%3$s"
    )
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

    @RegisterLanguage("Textures come from: %s")
    static final String TEXTURE_COME_FROM = "sftcore.texture_come_from";

    public SFTTooltipsBuilder textureComeFrom(String where) {
        return this.insert(
            Component.translatable(TEXTURE_COME_FROM, where).withStyle(ChatFormatting.GRAY)
        );
    }

    @RegisterLanguage("Structures come from: %s")
    static final String STRUCTURE_COME_FROM = "sftcore.structure_come_from";

    public SFTTooltipsBuilder structureComeFrom(String where) {
        return this.insert(
            Component.translatable(STRUCTURE_COME_FROM, where).withStyle(ChatFormatting.GRAY)
        );
    }

    @RegisterLanguage("* Modified By SFT *")
    public static final String MODIFIED_BY_SFT = "sftcore.modified_by_sft";

    public SFTTooltipsBuilder modifiedBySFT() {
        return this.component(MODIFIED_BY_SFT);
    }
}
