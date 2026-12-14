package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeModifiers;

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
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SFTTooltipsBuilder {

    private static final String TITLE_BULLET = "● ";

    private final List<Component> tooltips;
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
        return intro(UnaryOperator.identity(), contents);
    }

    public SFTTooltipsBuilder intro(UnaryOperator<MutableComponent> componentStyle, String... contents) {
        if (this.id == null) {
            throw new IllegalStateException("Cannot insert an intro tooltip without a machine");
        }

        var keys = new ArrayList<String>();

        for (int i = 0; i < contents.length; i++) {
            var key = id.getNamespace() + ".machine." + id.getPath() + ".tooltip." + i;
            LANG.put(key, contents[i]);
            keys.add(key);
        }
        tooltips.addAll(keys.stream().map(Component::translatable).map(componentStyle).toList());

        return this;
    }

    public SFTTooltipsBuilder creativeOnly() {
        GTMachines.CREATIVE_TOOLTIPS.accept(ItemStack.EMPTY, tooltips);
        return this;
    }

    @RegisterLanguage(
        "§2" + TITLE_BULLET +
            "§lBlast Furnace Coil Bonus: §7§oFor every voltage tier above §bMV§7§o, temperature is increased by §r100K"
    )
    static final String EBF_0 = "gtceu.machine.electric_blast_furnace.tooltip.0";

    @RegisterLanguage(
        "§7§o   For every §f900K§7§o above the recipe temperature, energy consumption is reduced by §f5%%§r"
    )
    static final String EBF_1 = "gtceu.machine.electric_blast_furnace.tooltip.1";

    @RegisterLanguage("§7§o   For every §f1800K§7§o above the recipe temperature, one perfect overclock is granted§r")
    static final String EBF_2 = "gtceu.machine.electric_blast_furnace.tooltip.2";

    public SFTTooltipsBuilder ebf() {
        return this.component(EBF_0)
            .component(EBF_1)
            .component(EBF_2);
    }

    @RegisterLanguage("§c" + TITLE_BULLET + "§lParallelizable§r")
    static final String PARALLELIZABLE = "gtceu.multiblock.parallelizable.tooltip";

    public SFTTooltipsBuilder parallelizable() {
        return this.component(PARALLELIZABLE);
    }

    @RegisterLanguage("Parallel limit: total input SU / recipe SU, rounded down")
    private static final String STRESS_PARALLEL = "sftcore.multiblock.stress_parallel.tooltip";

    public SFTTooltipsBuilder stressParallel() {
        return insert(bullet(Component.translatable(STRESS_PARALLEL)));
    }

    @RegisterLanguage("§e" + TITLE_BULLET + "Sharing: §a✔§r")
    static final String ENABLE_SHARING = "gtceu.part_sharing.enabled";

    public SFTTooltipsBuilder enableSharing() {
        return this.component(ENABLE_SHARING);
    }

    @RegisterLanguage("§e" + TITLE_BULLET + "Sharing: §4✘§r")
    static final String DISABLE_SHARING = "gtceu.part_sharing.disabled";

    public SFTTooltipsBuilder disableSharing() {
        return this.component(DISABLE_SHARING);
    }

    @RegisterLanguage("§a" + TITLE_BULLET + "§lEnergy Multiplier§r§a: %s§r")
    static final String ENERGY_MULTIPLIER = "sftcore.multiblock.energy_multiplier.tooltip";

    public SFTTooltipsBuilder energyMultiplier(double multiplier) {
        return this.component(ENERGY_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    @RegisterLanguage("§9" + TITLE_BULLET + "§lTime Multiplier§r§9: %s§r")
    static final String TIME_MULTIPLIER = "sftcore.multiblock.time_multiplier.tooltip";

    public SFTTooltipsBuilder timeMultiplier(double multiplier) {
        return this.component(TIME_MULTIPLIER, FormattingUtil.formatNumbers(multiplier));
    }

    @RegisterLanguage("§6" + TITLE_BULLET + "§lPerfect Overclock§r")
    static final String PERFECT_OVERLOCK = "sftcore.multiblock.perfect_overclock.tooltip";

    @RegisterLanguage("§7§o   Increase power casually without increasing total energy consumption§r")
    static final String PERFECT_OVERLOCK_1 = "sftcore.multiblock.perfect_overclock.tooltip.1";

    public SFTTooltipsBuilder perfectOverlock() {
        return this.component(PERFECT_OVERLOCK)
            .component(PERFECT_OVERLOCK_1);
    }

    @RegisterLanguage("§d" + TITLE_BULLET + "§lHalf Perfect Overclock§r")
    static final String HALF_PERFECT_OVERLOCK = "sftcore.multiblock.half_perfect_overclock.tooltip";

    @RegisterLanguage("§7§o   Process 3 times faster when overclocked with 4 times power§r")
    static final String HALF_PERFECT_OVERLOCK_1 = "sftcore.multiblock.half_perfect_overclock.tooltip.1";

    public SFTTooltipsBuilder halfPerfectOverlock() {
        return this.component(HALF_PERFECT_OVERLOCK)
            .component(HALF_PERFECT_OVERLOCK_1);
    }

    @RegisterLanguage("§e" + TITLE_BULLET + "§lLaser Hatch: §a✔§r")
    static final String ALLOW_LASER = "sftcore.multiblock.allow_laser";

    @RegisterLanguage(
        "§7§o   Laser hatch can provide huge energy, and must be used together with a normal energy hatch"
    )
    static final String ALLOW_LASER_1 = "sftcore.multiblock.allow_laser.1";

    public SFTTooltipsBuilder allowLaser() {
        return this.component(ALLOW_LASER)
            .component(ALLOW_LASER_1);
    }

    public SFTTooltipsBuilder gcymReduce() {
        return this.energyMultiplier(SFTRecipeModifiers.GCYM_EUT_MULTIPLIER)
            .timeMultiplier(SFTRecipeModifiers.GCYM_DURATION_MULTIPLIER);
    }

    @RegisterLanguage("§c" + TITLE_BULLET + "§lCoil Discount§r")
    static final String MEGA_REDUCE_WITH_COIL = "sftcore.multiblock.mega_reduce_with_coil";

    @RegisterLanguage(
        "§7   Every §d%1$s K§7 increase in coil temperature multiplies recipe power by §a%2$s§7 and duration by §9%3$s§r"
    )
    static final String MEGA_REDUCE_WITH_COIL_1 = "sftcore.multiblock.mega_reduce_with_coil.1";

    public SFTTooltipsBuilder megaReduceWithCoil() {
        return this.component(MEGA_REDUCE_WITH_COIL)
            .component(
                MEGA_REDUCE_WITH_COIL_1,
                SFTRecipeModifiers.MEGA_COIL_TEMP_LEVEL,
                FormattingUtil.formatNumbers(SFTRecipeModifiers.MEGA_COIL_EUT_MULTIPLIER),
                FormattingUtil.formatNumbers(SFTRecipeModifiers.MEGA_COIL_DURATION_MULTIPLIER)
            );
    }

    @RegisterLanguage("§5" + TITLE_BULLET + "§lRecipe Types: %s")
    static final String AVAILABLE_RECIPE_MAP_1 = "gtceu.machine.available_recipe_map_1.tooltip";

    @RegisterLanguage("§5" + TITLE_BULLET + "§lRecipe Types: %1$s, %2$s")
    static final String AVAILABLE_RECIPE_MAP_2 = "gtceu.machine.available_recipe_map_2.tooltip";

    @RegisterLanguage("§5" + TITLE_BULLET + "§lRecipe Types: %1$s, %2$s, %3$s")
    static final String AVAILABLE_RECIPE_MAP_3 = "gtceu.machine.available_recipe_map_3.tooltip";

    @RegisterLanguage("§5" + TITLE_BULLET + "§lRecipe Types: %1$s, %2$s, %3$s, %4$s")
    static final String AVAILABLE_RECIPE_MAP_4 = "gtceu.machine.available_recipe_map_4.tooltip";

    public SFTTooltipsBuilder availableTypes(GTRecipeTypeEntry... recipeTypes) {
        int number = recipeTypes.length;
        if (number == 0) {
            return this;
        }
        if (number > 4) {
            throw new IllegalArgumentException("Too many recipe types to generate a component");
        }
        return this.component(
            "gtceu.machine.available_recipe_map_" + number + ".tooltip",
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
    static final String MODIFIED_BY_SFT = "sftcore.modified_by_sft";

    public SFTTooltipsBuilder modifiedBySFT() {
        return this.insert(
            Component.translatable(MODIFIED_BY_SFT)
                .withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC, ChatFormatting.UNDERLINE)
        );
    }
}
