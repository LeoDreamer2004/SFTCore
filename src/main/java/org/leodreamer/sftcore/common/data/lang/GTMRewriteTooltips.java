package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DualHatchPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.DETAIL;
import static org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder.POINT;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

/**
 * Reuses GTM's tooltip keys so that its live values, modifier keys and component styles still work.
 * Groups are scanned independently. Keys declared together share a translation.
 * The numbered block aliases resolve on hover for machines that look up their keys before languages load.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class GTMRewriteTooltips {

    private GTMRewriteTooltips() {}

    public static void parallelHatch(MachineDefinition.Properties properties) {
        replace(properties, DISABLE_SHARING, ignored -> Component.translatable(ENABLE_SHARING));
        SFTTooltipsBuilder.of().modifiedBySFT().addTo(properties);
    }

    public static void dualHatch(MachineDefinition.Properties properties) {
        int tier = properties.tier();
        int slots = DualHatchPartMachine.getDualHatchInventorySize(tier);
        int tanks = (int) Math.sqrt(slots);
        int capacity = DualHatchPartMachine.getTankCapacity(DualHatchPartMachine.INITIAL_TANK_CAPACITY, tier);
        replace(properties, ITEM_SLOTS, ignored -> Component.translatable(ITEM_SLOTS, slots));
        replace(
            properties, FLUID_STORAGE_MULTIPLE,
            ignored -> Component.translatable(FLUID_STORAGE_MULTIPLE, tanks, capacity)
        );
        SFTTooltipsBuilder.of().modifiedBySFT().addTo(properties);
    }

    public static void steamMiner(MachineDefinition.Properties properties) {
        // GTM appends the mining interval to the steam cost, using 280 ticks instead of 320 for low pressure.
        replace(properties, MachineRatings.USES_PER_TICK_STEAM, Component::plainCopy);
        int ticksPerBlock = properties.tier() == 0 ? 320 : 240;
        SFTTooltipsBuilder.of().component(FieldMachines.MINING_INTERVAL, ticksPerBlock / 20).addTo(properties);
    }

    public static void patternBuffer(MachineDefinition.Properties properties) {
        SFTTooltipsBuilder.of()
            .component(PatternBuffers.AUTO_BATCH)
            .component(PatternBuffers.SLOT_CACHE)
            .component(PatternBuffers.WILDCARD)
            .modifiedBySFT()
            .addTo(properties);
    }

    // GTM registers these lines as static components. Replace them once, keeping the original order.
    private static void replace(MachineDefinition.Properties properties, String key, UnaryOperator<Component> update) {
        for (var it = properties.tooltips().listIterator(); it.hasNext();) {
            var line = it.next().get();
            if (line != null && line.getContents() instanceof TranslatableContents text && key.equals(text.getKey())) {
                var replacement = update.apply(line);
                it.set(() -> replacement);
                return;
            }
        }
    }

    static String recipeTypes(int count) {
        return switch (count) {
            case 1 -> RECIPE_TYPES_1;
            case 2 -> RECIPE_TYPES_2;
            case 3 -> RECIPE_TYPES_3;
            case 4 -> RECIPE_TYPES_4;
            default -> throw new IllegalArgumentException("Unsupported recipe type count: " + count);
        };
    }

    @Accent(MINT)
    @RegisterLanguage("Blast furnace coils: Each voltage tier above MV adds 100 K")
    static final String EBF_TEMPERATURE = "gtceu.machine.electric_blast_furnace.tooltip.0";

    @Accent(NOTE)
    @RegisterLanguage("For recipes requiring at least 900 K, each extra 900 K multiplies power by 0.95")
    static final String EBF_DISCOUNT = "gtceu.machine.electric_blast_furnace.tooltip.1";

    @Accent(NOTE)
    @RegisterLanguage("Every 1,800 K of excess heat makes one overclock lossless")
    static final String EBF_OVERCLOCK = "gtceu.machine.electric_blast_furnace.tooltip.2";

    @Accent(ROSE)
    @RegisterLanguage("Parallel processing")
    static final String PARALLELIZABLE = "gtceu.multiblock.parallelizable.tooltip";

    @Accent(SAND)
    @RegisterLanguage("Shareable: ✔")
    static final String ENABLE_SHARING = "gtceu.part_sharing.enabled";

    @Accent(SAND)
    @RegisterLanguage("Shareable: ✘")
    static final String DISABLE_SHARING = "gtceu.part_sharing.disabled";

    @Accent(PEACH)
    @RegisterLanguage("Perfect overclock")
    static final String PERFECT_OVERCLOCK = "sftcore.multiblock.perfect_overclock.tooltip";

    @Accent(NOTE)
    @RegisterLanguage("4× power for 4× speed, with no extra energy per recipe")
    static final String PERFECT_OVERCLOCK_DETAILS = "sftcore.multiblock.perfect_overclock.tooltip.1";

    @Accent(MAUVE)
    @RegisterLanguage("Low-loss overclock")
    static final String HALF_PERFECT_OVERCLOCK = "sftcore.multiblock.half_perfect_overclock.tooltip";

    @Accent(NOTE)
    @RegisterLanguage("4× power for about 3× speed")
    static final String HALF_PERFECT_OVERCLOCK_DETAILS = "sftcore.multiblock.half_perfect_overclock.tooltip.1";

    @Accent(SAND)
    @RegisterLanguage("Laser hatch: ✔")
    static final String ALLOW_LASER = "sftcore.multiblock.allow_laser";

    @Accent(NOTE)
    @RegisterLanguage("Pair a laser hatch with a standard energy hatch for more power")
    static final String ALLOW_LASER_DETAILS = "sftcore.multiblock.allow_laser.1";

    @Accent(SKY)
    @RegisterLanguage("Fluid capacity: %1$s tanks of %2$s mB")
    private static final String FLUID_STORAGE_MULTIPLE = "gtceu.universal.tooltip.fluid_storage_capacity_mult";

    @Accent(PEACH)
    @RegisterLanguage("Item slots: %d")
    private static final String ITEM_SLOTS = "gtceu.universal.tooltip.item_storage_capacity";

    @RegisterLanguage("Null")
    private static final String DUMMY = "gtceu.dummy";

    @Accent(LILAC)
    @RegisterLanguage("Recipe types: %s")
    private static final String RECIPE_TYPES_1 = "gtceu.machine.available_recipe_map_1.tooltip";

    @Accent(LILAC)
    @RegisterLanguage("Recipe types: %1$s, %2$s")
    private static final String RECIPE_TYPES_2 = "gtceu.machine.available_recipe_map_2.tooltip";

    @Accent(LILAC)
    @RegisterLanguage("Recipe types: %1$s, %2$s, %3$s")
    private static final String RECIPE_TYPES_3 = "gtceu.machine.available_recipe_map_3.tooltip";

    @Accent(LILAC)
    @RegisterLanguage("Recipe types: %1$s, %2$s, %3$s, %4$s")
    private static final String RECIPE_TYPES_4 = "gtceu.machine.available_recipe_map_4.tooltip";

    @DataGenScanned
    private static final class MachineRatings {

        @Accent(SAND)
        @RegisterLanguage("Input current: %d A")
        private static final String AMPERAGE_IN = "gtceu.universal.tooltip.amperage_in";

        @Accent(SAND)
        @RegisterLanguage("Input / output current: %d A")
        private static final String AMPERAGE_IN_OUT = "gtceu.universal.tooltip.amperage_in_out";

        @Accent(SAND)
        @RegisterLanguage("Max input / output current: %d A")
        private static final String AMPERAGE_IN_OUT_TILL = "gtceu.universal.tooltip.amperage_in_out_till";

        @Accent(SAND)
        @RegisterLanguage("Max input current: %d A")
        private static final String AMPERAGE_IN_TILL = "gtceu.universal.tooltip.amperage_in_till";

        @Accent(SAND)
        @RegisterLanguage("Output current: %d A")
        private static final String AMPERAGE_OUT = "gtceu.universal.tooltip.amperage_out";

        @Accent(SAND)
        @RegisterLanguage("Max output current: %d A")
        private static final String AMPERAGE_OUT_TILL = "gtceu.universal.tooltip.amperage_out_till";

        @Accent(SAND)
        @RegisterLanguage("Base output: %d EU/t")
        private static final String BASE_PRODUCTION_EUT = "gtceu.universal.tooltip.base_production_eut";

        @Accent(TEAL)
        @RegisterLanguage("Base output: %d mB/t")
        private static final String BASE_PRODUCTION_FLUID = "gtceu.universal.tooltip.base_production_fluid";

        @Accent(TEAL)
        @RegisterLanguage("Chunk mode: ")
        private static final String CHUNK_MODE = "gtceu.universal.tooltip.chunk_mode";

        @Accent(ROSE)
        @RegisterLanguage("Deprecated · Scheduled for removal")
        private static final String DEPRECATED = "gtceu.universal.tooltip.deprecated";

        @Accent(ROSE)
        @RegisterLanguage("Energy buffer: %d EU")
        private static final String ENERGY_STORAGE_CAPACITY = "gtceu.universal.tooltip.energy_storage_capacity";

        @Accent(MINT)
        @RegisterLanguage("Voltage range: %1$s – %2$s")
        private static final String ENERGY_TIER_RANGE = "gtceu.universal.tooltip.energy_tier_range";

        @Accent(SKY)
        @RegisterLanguage("Fluid capacity: %d mB")
        private static final String FLUID_STORAGE_CAPACITY = "gtceu.universal.tooltip.fluid_storage_capacity";

        @Accent(TEAL)
        @RegisterLanguage("Stored fluid: %1$s × %2$s mB")
        private static final String FLUID_STORED = "gtceu.universal.tooltip.fluid_stored";

        @Accent(TEAL)
        @RegisterLanguage("Flow rate: %d mB/t")
        private static final String FLUID_TRANSFER_RATE = "gtceu.universal.tooltip.fluid_transfer_rate";

        @Accent(PEACH)
        @RegisterLanguage("Item capacity: %d items")
        private static final String ITEM_STORAGE_TOTAL = "gtceu.universal.tooltip.item_storage_total";

        @Accent(MAUVE)
        @RegisterLanguage("Stored item: %1$s × %2$s")
        private static final String ITEM_STORED = "gtceu.universal.tooltip.item_stored";

        @Accent(TEAL)
        @RegisterLanguage("Transfer rate: %d items/s")
        private static final String ITEM_TRANSFER_RATE = "gtceu.universal.tooltip.item_transfer_rate";

        @Accent(TEAL)
        @RegisterLanguage("Transfer rate: %d stacks/s")
        private static final String ITEM_TRANSFER_RATE_STACKS = "gtceu.universal.tooltip.item_transfer_rate_stacks";

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: %d")
        private static final String PARALLEL = "gtceu.universal.tooltip.parallel";

        @Accent(TEAL)
        @RegisterLanguage("Production: %d mB/t")
        private static final String PRODUCES_FLUID = "gtceu.universal.tooltip.produces_fluid";

        @Accent(ROSE)
        @RegisterLanguage("Requires a redstone signal")
        private static final String REQUIRES_REDSTONE = "gtceu.universal.tooltip.requires_redstone";

        @Accent(TEAL)
        @RegisterLanguage("Silk Touch: ")
        private static final String SILK_TOUCH = "gtceu.universal.tooltip.silk_touch";

        @RegisterLanguage(POINT + "Safe to operate outdoors in bad weather")
        private static final String TERRAIN_RESIST = "gtceu.universal.tooltip.terrain_resist";

        @Accent(PEACH)
        @RegisterLanguage("Lubricant: %d mB/h while running")
        private static final String USES_PER_HOUR_LUBRICANT = "gtceu.universal.tooltip.uses_per_hour_lubricant";

        @Accent(SAND)
        @RegisterLanguage("Energy per operation: %d EU")
        private static final String USES_PER_OP = "gtceu.universal.tooltip.uses_per_op";

        @Accent(SAND)
        @RegisterLanguage("Running cost: %d EU/s")
        private static final String USES_PER_SECOND = "gtceu.universal.tooltip.uses_per_second";

        @Accent(SAND)
        @RegisterLanguage("Power draw: %d EU/t")
        private static final String USES_PER_TICK = "gtceu.universal.tooltip.uses_per_tick";

        @Accent(TEAL)
        @RegisterLanguage("Steam use: %d mB/t")
        private static final String USES_PER_TICK_STEAM = "gtceu.universal.tooltip.uses_per_tick_steam";

        @Accent(TEAL)
        @RegisterLanguage("Work area: %1$s × %2$s blocks")
        private static final String WORKING_AREA = "gtceu.universal.tooltip.working_area";

        @Accent(TEAL)
        @RegisterLanguage("Work area: %1$s × %2$s chunks")
        private static final String WORKING_AREA_CHUNKS = "gtceu.universal.tooltip.working_area_chunks";

        @Accent(TEAL)
        @RegisterLanguage("Max work area: %1$s × %2$s chunks")
        private static final String WORKING_AREA_CHUNKS_MAX = "gtceu.universal.tooltip.working_area_chunks_max";

        @Accent(TEAL)
        @RegisterLanguage("Max work area: %1$s × %2$s blocks")
        private static final String WORKING_AREA_MAX = "gtceu.universal.tooltip.working_area_max";

        @Accent(MINT)
        @RegisterLanguage("Max input voltage: %1$s EU/t (%2$s)")
        private static final String MAX_VOLTAGE_IN = "gtceu.universal.tooltip.max_voltage_in";

        @Accent(MINT)
        @RegisterLanguage("Input voltage: %1$s EU/t (%2$s)")
        private static final String VOLTAGE_IN = "gtceu.universal.tooltip.voltage_in";

        @Accent(MINT)
        @RegisterLanguage("Max input / output voltage: %1$s EU/t (%2$s)")
        private static final String MAX_VOLTAGE_IN_OUT = "gtceu.universal.tooltip.max_voltage_in_out";

        @Accent(MINT)
        @RegisterLanguage("Input / output voltage: %1$s EU/t (%2$s)")
        private static final String VOLTAGE_IN_OUT = "gtceu.universal.tooltip.voltage_in_out";

        @Accent(MINT)
        @RegisterLanguage("Max output voltage: %1$s EU/t (%2$s)")
        private static final String MAX_VOLTAGE_OUT = "gtceu.universal.tooltip.max_voltage_out";

        @Accent(MINT)
        @RegisterLanguage("Output voltage: %1$s EU/t (%2$s)")
        private static final String VOLTAGE_OUT = "gtceu.universal.tooltip.voltage_out";
    }

    @DataGenScanned
    private static final class Processing {

        // These controllers use unprefixed names instead of the recipe_type keys.
        @RegisterLanguage("Assembler")
        private static final String ASSEMBLER = "gtceu.assembler";

        @RegisterLanguage("Packer")
        private static final String PACKER = "gtceu.packer";

        @RegisterLanguage("Electric Furnace")
        private static final String ELECTRIC_FURNACE = "gtceu.electric_furnace";

        @RegisterLanguage("Alloy Smelter")
        private static final String ALLOY_SMELTER = "gtceu.alloy_smelter";

        @RegisterLanguage(POINT + "Ignite the logs beneath the controller to make §acharcoal")
        private static final String CHARCOAL_PILE_0 = "gtceu.machine.charcoal_pile.tooltip.0";

        @RegisterLanguage(POINT + "Right-click the controller with a fire starter")
        private static final String CHARCOAL_PILE_1 = "gtceu.machine.charcoal_pile.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Pit size: Up to 9 × 4 × 9 blocks")
        private static final String CHARCOAL_PILE_2 = "gtceu.machine.charcoal_pile.tooltip.2";

        @RegisterLanguage(POINT + "Seal every exposed side of the logs before starting")
        private static final String CHARCOAL_PILE_3 = "gtceu.machine.charcoal_pile.tooltip.3";

        @RegisterLanguage(POINT + "Connect pipes here to automate the coke oven")
        private static final String COKE_OVEN_HATCH = "gtceu.machine.coke_oven_hatch.tooltip";

        @RegisterLanguage(POINT + "Each coil tier above §6Cupronickel §7saves §f10%% §7of base power")
        private static final String CRACKER_1 = "gtceu.machine.cracker.tooltip.1";

        @RegisterLanguage(
            POINT + "§6Cupronickel§7 runs at §f75%%§7 speed, §bKanthal§7 at §f100%%§7, then §f+50%% §7per tier"
        )
        private static final String PYROLYSE_OVEN_1 = "gtceu.machine.pyrolyse_oven.tooltip.1";

        @RegisterLanguage(POINT + "Install exactly §f1 §7energy hatch")
        private static final String EXACT_HATCH_1 = "gtceu.multiblock.exact_hatch_1.tooltip";

        @RegisterLanguage(POINT + "Open the controller in §fJEI §7to view the structure")
        private static final String INVALID_STRUCTURE = "gtceu.multiblock.invalid_structure.tooltip";

        @RegisterLanguage(POINT + "Right-click the controller with a §fscrewdriver §7to switch recipe types")
        private static final String MULTIPLE_RECIPEMAPS = "gtceu.multiblock.multiple_recipemaps.tooltip";

        @Accent(LILAC)
        @RegisterLanguage("Machine mode: %s")
        private static final String MULTIPLE_RECIPEMAPS_RECIPES = "gtceu.multiblock.multiple_recipemaps_recipes.tooltip";

        @RegisterLanguage(POINT + "Leave §f1 block §7of air in front of the muffler")
        private static final String UNIVERSAL_MUFFLER_OBSTRUCTED = "gtceu.multiblock.universal.muffler_obstructed.tooltip";

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: %d")
        private static final String PARALLEL_LIMIT = "gtceu.machine.parallel_limit";

        @Accent(PEACH)
        @RegisterLanguage("Perfect overclock")
        private static final String PERFECT_OC = "gtceu.machine.perfect_oc";
    }

    @DataGenScanned
    private static final class Cleanrooms {

        @RegisterLanguage(POINT + "Place machines inside and match the filter to the recipe")
        private static final String CLEANROOM_0 = "gtceu.machine.cleanroom.tooltip.0";

        @Accent(SAND)
        @RegisterLanguage("Power draw: 30 EU/t while cleaning, 4 EU/t once clean")
        private static final String CLEANROOM_1 = "gtceu.machine.cleanroom.tooltip.1";

        @RegisterLanguage(POINT + "Overclocking removes more dust per cycle")
        private static final String CLEANROOM_2 = "gtceu.machine.cleanroom.tooltip.2";

        @Accent(TEAL)
        @RegisterLanguage("Room size: 5 × 4 × 5 to 15 × 15 × 15 (W × H × D)")
        private static final String CLEANROOM_3 = "gtceu.machine.cleanroom.tooltip.3";

        @RegisterLanguage(POINT + "Fill the ceiling inside the rim with §ffilter casings")
        private static final String CLEANROOM_4 = "gtceu.machine.cleanroom.tooltip.4";

        @RegisterLanguage(POINT + "Install up to §f4 doors §7without affecting cleanliness when open")
        private static final String CLEANROOM_5 = "gtceu.machine.cleanroom.tooltip.5";

        @RegisterLanguage(POINT + "Keep generators, mufflers, miners and primitive machines outside")
        private static final String CLEANROOM_6 = "gtceu.machine.cleanroom.tooltip.6";

        @RegisterLanguage(POINT + "Route power through §fhulls §7or §fdiodes §7in the walls")
        private static final String CLEANROOM_7 = "gtceu.machine.cleanroom.tooltip.7";

        @RegisterLanguage(POINT + "A wall-mounted hull carries up to §f8 ME channels")
        private static final String CLEANROOM_AE2_CHANNELS = "gtceu.machine.cleanroom.tooltip.ae2.channels";

        @RegisterLanguage(POINT + "Route an §fME network §7through a hull in the wall")
        private static final String CLEANROOM_AE2_NO_CHANNELS = "gtceu.machine.cleanroom.tooltip.ae2.no_channels";

        @RegisterLanguage(POINT + "Hold §eCtrl §7for construction details")
        private static final String CLEANROOM_HOLD_CTRL = "gtceu.machine.cleanroom.tooltip.hold_ctrl";

        @RegisterLanguage(POINT + "Provides a §acleanroom §7environment")
        private static final String BLOCK_FILTER_CASING = "block.gtceu.filter_casing.tooltip";

        @RegisterLanguage(POINT + "Provides only a §bsterile §7environment")
        private static final String BLOCK_STERILIZING_FILTER_CASING = "block.gtceu.sterilizing_filter_casing.tooltip";
    }

    @DataGenScanned
    private static final class ParallelHatches {

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: 16")
        private static final String PARALLEL_HATCH_MK5 = "gtceu.machine.parallel_hatch_mk5.tooltip";

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: 64")
        private static final String PARALLEL_HATCH_MK6 = "gtceu.machine.parallel_hatch_mk6.tooltip";

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: 256")
        private static final String PARALLEL_HATCH_MK7 = "gtceu.machine.parallel_hatch_mk7.tooltip";

        @Accent(MAUVE)
        @RegisterLanguage("Max parallel: 1024")
        private static final String PARALLEL_HATCH_MK8 = "gtceu.machine.parallel_hatch_mk8.tooltip";
    }

    @DataGenScanned
    private static final class PatternBuffers {

        @RegisterLanguage(POINT + "Provide §6ME patterns §7directly to a multiblock")
        private static final String BLOCK_PATTERN_BUFFER_DESC_0 = "block.gtceu.pattern_buffer.desc.0";

        @RegisterLanguage(POINT + "Slots keep ingredients separate and draw catalysts from §eshared storage")
        private static final String BLOCK_PATTERN_BUFFER_DESC_1 = "block.gtceu.pattern_buffer.desc.1";

        @RegisterLanguage(POINT + "Use a §bdata stick §7to link a pattern buffer proxy")
        private static final String BLOCK_PATTERN_BUFFER_DESC_2 = "block.gtceu.pattern_buffer.desc.2";

        @RegisterLanguage(POINT + "Connect another multiblock to the same §6ME pattern buffer")
        private static final String BLOCK_PATTERN_BUFFER_PROXY_DESC_0 = "block.gtceu.pattern_buffer_proxy.desc.0";

        @RegisterLanguage(POINT + "Linked machines can process the same set of patterns")
        private static final String BLOCK_PATTERN_BUFFER_PROXY_DESC_1 = "block.gtceu.pattern_buffer_proxy.desc.1";

        @RegisterLanguage(POINT + "Use a §bdata stick §7to copy the link from the original buffer")
        private static final String BLOCK_PATTERN_BUFFER_PROXY_DESC_2 = "block.gtceu.pattern_buffer_proxy.desc.2";

        @RegisterLanguage(POINT + "Automatically batch repeated crafts")
        private static final String AUTO_BATCH = "sftcore.mixin.ae2.pattern_buffer.tooltip.0";

        @RegisterLanguage(POINT + "Each slot caches its recipe and checks its own §bvirtual circuit")
        private static final String SLOT_CACHE = "sftcore.mixin.ae2.pattern_buffer.tooltip.1";

        @RegisterLanguage(POINT + "Use the §bWildcard ME Pattern Buffer §7for wildcard patterns")
        private static final String WILDCARD = "sftcore.mixin.ae2.pattern_buffer.tooltip.2";
    }

    @DataGenScanned
    private static final class Power {

        @RegisterLanguage(POINT + "Combine several energy inputs and distribute power across output hatches")
        private static final String ACTIVE_TRANSFORMER_1 = "gtceu.machine.active_transformer.tooltip.1";

        @RegisterLanguage(POINT + "Send power over long distances with")
        private static final String ACTIVE_TRANSFORMER_2 = "gtceu.machine.active_transformer.tooltip.2";

        @RegisterLanguage(" laser hatches")
        private static final String ACTIVE_TRANSFORMER_3 = "gtceu.machine.active_transformer.tooltip.3",
            POWER_SUBSTATION_6 = "gtceu.machine.power_substation.tooltip.6";

        @RegisterLanguage(POINT + "Starts at §f1 A§7, right-click with a §fsoft mallet §7to change it")
        private static final String DIODE_STARTS_AT = "gtceu.machine.diode.tooltip_starts_at";

        @RegisterLanguage(POINT + "Right-click with a §fsoft mallet §7to set the current limit")
        private static final String DIODE_TOOL_USAGE = "gtceu.machine.diode.tooltip_tool_usage";

        @Accent(MINT)
        @RegisterLanguage("EU to FE: %1$s A × %2$s EU (%3$s) → %4$s FE")
        private static final String ENERGY_CONVERTER_CONVERSION_EU = "gtceu.machine.energy_converter.tooltip_conversion_eu";

        @Accent(ROSE)
        @RegisterLanguage("FE to EU: %1$s FE → %2$s A × %3$s EU (%4$s)")
        private static final String ENERGY_CONVERTER_CONVERSION_NATIVE = "gtceu.machine.energy_converter.tooltip_conversion_native";

        @RegisterLanguage(POINT + "Outputs §cFE §7by default, right-click with a §fsoft mallet §7to reverse")
        private static final String ENERGY_CONVERTER_TOOL_USAGE = "gtceu.machine.energy_converter.tooltip_tool_usage";

        @RegisterLanguage(POINT + "Supply power to a multiblock")
        private static final String ENERGY_HATCH_INPUT = "gtceu.machine.energy_hatch.input.tooltip";

        @RegisterLanguage(POINT + "Supply high current to a multiblock")
        private static final String ENERGY_HATCH_INPUT_HI_AMP = "gtceu.machine.energy_hatch.input_hi_amp.tooltip";

        @RegisterLanguage(POINT + "Extract power from a multiblock")
        private static final String ENERGY_HATCH_OUTPUT = "gtceu.machine.energy_hatch.output.tooltip";

        @RegisterLanguage(POINT + "Extract high current from a multiblock")
        private static final String ENERGY_HATCH_OUTPUT_HI_AMP = "gtceu.machine.energy_hatch.output_hi_amp.tooltip";

        @Accent(ROSE)
        @RegisterLanguage("Run laser cables in a straight line")
        private static final String LASER_HATCH_BOTH = "gtceu.machine.laser_hatch.both.tooltip",
            LASER_SOURCE_HATCH_1 = "gtceu.machine.laser_source_hatch.tooltip.1",
            LASER_TARGET_HATCH_1 = "gtceu.machine.laser_target_hatch.tooltip.1";

        @RegisterLanguage(POINT + "Send power to a distant §flaser target hatch")
        private static final String LASER_HATCH_SOURCE = "gtceu.machine.laser_hatch.source.tooltip",
            LASER_SOURCE_HATCH_0 = "gtceu.machine.laser_source_hatch.tooltip.0";

        @RegisterLanguage(POINT + "Receive power from a distant §flaser source hatch")
        private static final String LASER_HATCH_TARGET = "gtceu.machine.laser_hatch.target.tooltip",
            LASER_TARGET_HATCH_0 = "gtceu.machine.laser_target_hatch.tooltip.0";

        @RegisterLanguage(POINT + "Mix capacitor tiers in the same substation")
        private static final String POWER_SUBSTATION_1 = "gtceu.machine.power_substation.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Capacitor layers: Up to %d")
        private static final String POWER_SUBSTATION_2 = "gtceu.machine.power_substation.tooltip.2";

        @Accent(ROSE)
        @RegisterLanguage("Passive loss: 1%% of total capacity every 24 h")
        private static final String POWER_SUBSTATION_3 = "gtceu.machine.power_substation.tooltip.3";

        @RegisterLanguage(DETAIL + "Capped at §f%d kEU/t §7per capacitor block")
        private static final String POWER_SUBSTATION_4 = "gtceu.machine.power_substation.tooltip.4";

        @RegisterLanguage(POINT + "Transfer power through")
        private static final String POWER_SUBSTATION_5 = "gtceu.machine.power_substation.tooltip.5";

        @RegisterLanguage(POINT + "Charge a power substation")
        private static final String SUBSTATION_HATCH_INPUT = "gtceu.machine.substation_hatch.input.tooltip";

        @RegisterLanguage(POINT + "Draw power from a power substation")
        private static final String SUBSTATION_HATCH_OUTPUT = "gtceu.machine.substation_hatch.output.tooltip";

        @RegisterLanguage(POINT + "Steps down by default, right-click with a §fscrewdriver §7to reverse")
        private static final String TRANSFORMER_TOOL_USAGE = "gtceu.machine.transformer.tooltip_tool_usage";

        @Accent(MINT)
        @RegisterLanguage("Step down: %1$s A × %2$s EU (%3$s) → %4$s A × %5$s EU (%6$s)")
        private static final String TRANSFORMER_TRANSFORM_DOWN = "gtceu.machine.transformer.tooltip_transform_down";

        @Accent(ROSE)
        @RegisterLanguage("Step up: %1$s A × %2$s EU (%3$s) → %4$s A × %5$s EU (%6$s)")
        private static final String TRANSFORMER_TRANSFORM_UP = "gtceu.machine.transformer.tooltip_transform_up";

        @Accent(TEAL)
        @RegisterLanguage("Standard: %s blocks · 1 A · each item once per second")
        private static final String WIRELESS_CHARGER_RANGE_STANDARD = "gtceu.machine.wireless_charger.range.standard";

        @Accent(PEACH)
        @RegisterLanguage("Turbo: %s blocks · 4 A · each item every 4 ticks")
        private static final String WIRELESS_CHARGER_RANGE_TURBO = "gtceu.machine.wireless_charger.range.turbo";

        @RegisterLanguage(POINT + "Right-click with a §fscrewdriver §7to switch charging modes")
        private static final String WIRELESS_CHARGER_TOGGLE = "gtceu.machine.wireless_charger.toggle";
    }

    @DataGenScanned
    private static final class Generators {

        @Accent(TEAL)
        @RegisterLanguage("Liquid oxygen boost: 80 mB/s and 2× fuel for %s EU/t")
        private static final String LARGE_COMBUSTION_ENGINE_BOOST_EXTREME = "gtceu.machine.large_combustion_engine.tooltip.boost_extreme";

        @Accent(TEAL)
        @RegisterLanguage("Oxygen boost: 20 mB/s and 2× fuel for %s EU/t")
        private static final String LARGE_COMBUSTION_ENGINE_BOOST_REGULAR = "gtceu.machine.large_combustion_engine.tooltip.boost_regular";

        @Accent(PEACH)
        @RegisterLanguage("At full heat: %1$s K → %2$s mB/t of steam")
        private static final String LARGE_BOILER_MAX_TEMPERATURE = "gtceu.multiblock.large_boiler.max_temperature";

        @Accent(ROSE)
        @RegisterLanguage("Supply water before fuel to avoid an explosion")
        private static final String LARGE_BOILER_EXPLOSION_TOOLTIP = "gtceu.multiblock.large_boiler.explosion_tooltip";

        @Accent(SAND)
        @RegisterLanguage("Warm-up time: %d s")
        private static final String LARGE_BOILER_HEAT_TIME_TOOLTIP = "gtceu.multiblock.large_boiler.heat_time_tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Steam per coal: %d L")
        private static final String LARGE_BOILER_RATE_TOOLTIP = "gtceu.multiblock.large_boiler.rate_tooltip";

        @RegisterLanguage(POINT + "Throttling cuts fuel use and steam output equally, with the same warm-up time")
        private static final String LARGE_BOILER_THROTTLE = "gtceu.multiblock.large_boiler.throttle.tooltip";

        @RegisterLanguage(POINT + "Each rotor holder tier above %s§7 adds §f10%% §7efficiency and doubles output")
        private static final String TURBINE_EFFICIENCY_TOOLTIP = "gtceu.multiblock.turbine.efficiency_tooltip";

        @Accent(SAND)
        @RegisterLanguage("Max energy buffer: %s MEU")
        private static final String FUSION_REACTOR_CAPACITY = "gtceu.machine.fusion_reactor.capacity";

        @RegisterLanguage(POINT + "Each overclock doubles power and halves processing time")
        private static final String FUSION_REACTOR_OVERCLOCKING = "gtceu.machine.fusion_reactor.overclocking";

        @Accent(TEAL)
        @RegisterLanguage("Energy hatches: LuV / ZPM / UV · +10 MEU each")
        private static final String LUV_FUSION_REACTOR_DESCRIPTION = "gtceu.multiblock.luv_fusion_reactor.description";

        @Accent(TEAL)
        @RegisterLanguage("Energy hatches: ZPM / UV · +20 MEU each")
        private static final String ZPM_FUSION_REACTOR_DESCRIPTION = "gtceu.multiblock.zpm_fusion_reactor.description";

        @Accent(TEAL)
        @RegisterLanguage("Energy hatches: UV · +40 MEU each")
        private static final String UV_FUSION_REACTOR_DESCRIPTION = "gtceu.multiblock.uv_fusion_reactor.description";
    }

    @DataGenScanned
    private static final class Logistics {

        @Accent(MINT)
        @RegisterLanguage("Outputs both items and fluids")
        private static final String DUAL_HATCH_EXPORT = "gtceu.machine.dual_hatch.export.tooltip";

        @Accent(SKY)
        @RegisterLanguage("Accepts both items and fluids")
        private static final String DUAL_HATCH_IMPORT = "gtceu.machine.dual_hatch.import.tooltip";

        @RegisterLanguage(POINT + "Link the two endpoints with matching §flong-distance pipes")
        private static final String ENDPOINT_0 = "gtceu.machine.endpoint.tooltip.0",
            BLOCK_LONG_DISTANCE_ITEM_PIPELINE_ENDPOINT_0 = "block.gtceu.long_distance_item_pipeline_endpoint.tooltip.0";

        @RegisterLanguage(POINT + "Use exactly §f1 input §7and §f1 output §7per pipeline")
        private static final String ENDPOINT_1 = "gtceu.machine.endpoint.tooltip.1",
            BLOCK_LONG_DISTANCE_ITEM_PIPELINE_ENDPOINT_1 = "block.gtceu.long_distance_item_pipeline_endpoint.tooltip.1";

        @RegisterLanguage(POINT + "Only the chunks at the two endpoints need to stay loaded")
        private static final String ENDPOINT_2 = "gtceu.machine.endpoint.tooltip.2",
            BLOCK_LONG_DISTANCE_ITEM_PIPELINE_ENDPOINT_2 = "block.gtceu.long_distance_item_pipeline_endpoint.tooltip.2";

        @Accent(TEAL)
        @RegisterLanguage("Min distance: %d blocks")
        private static final String ENDPOINT_MIN_LENGTH = "gtceu.machine.endpoint.tooltip.min_length";

        @RegisterLanguage(POINT + "Extract fluids from a multiblock")
        private static final String FLUID_HATCH_EXPORT = "gtceu.machine.fluid_hatch.export.tooltip";

        @RegisterLanguage(POINT + "Supply fluids to a multiblock")
        private static final String FLUID_HATCH_IMPORT = "gtceu.machine.fluid_hatch.import.tooltip";

        @Accent(MINT)
        @RegisterLanguage("Collects products from a multiblock")
        private static final String ITEM_BUS_EXPORT = "gtceu.machine.item_bus.export.tooltip";

        @Accent(SKY)
        @RegisterLanguage("Supplies ingredients to a multiblock")
        private static final String ITEM_BUS_IMPORT = "gtceu.machine.item_bus.import.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Collection area: %1$s × %2$s blocks")
        private static final String ITEM_COLLECTOR_GUI_COLLECT_RANGE = "gtceu.machine.item_collector.gui.collect_range";

        @RegisterLanguage(POINT + "Fill or drain through the controller or a §ftank valve")
        private static final String MULTIBLOCK_TANK = "gtceu.machine.multiblock.tank.tooltip";

        @RegisterLanguage(POINT + "Pass fluids through the wall to the opposite side")
        private static final String PASSTHROUGH_HATCH_FLUID = "gtceu.machine.passthrough_hatch_fluid.tooltip",
            LV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.lv_fluid_passthrough_hatch.tooltip",
            MV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.mv_fluid_passthrough_hatch.tooltip",
            HV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.hv_fluid_passthrough_hatch.tooltip",
            EV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.ev_fluid_passthrough_hatch.tooltip",
            IV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.iv_fluid_passthrough_hatch.tooltip",
            LUV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.luv_fluid_passthrough_hatch.tooltip",
            ZPM_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.zpm_fluid_passthrough_hatch.tooltip",
            UV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.uv_fluid_passthrough_hatch.tooltip",
            UHV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.uhv_fluid_passthrough_hatch.tooltip",
            UEV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.uev_fluid_passthrough_hatch.tooltip",
            UIV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.uiv_fluid_passthrough_hatch.tooltip",
            UXV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.uxv_fluid_passthrough_hatch.tooltip",
            OPV_FLUID_PASSTHROUGH_HATCH = "gtceu.machine.opv_fluid_passthrough_hatch.tooltip";

        @RegisterLanguage(POINT + "Pass items through the wall to the opposite side")
        private static final String PASSTHROUGH_HATCH_ITEM = "gtceu.machine.passthrough_hatch_item.tooltip",
            LV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.lv_item_passthrough_hatch.tooltip",
            MV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.mv_item_passthrough_hatch.tooltip",
            HV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.hv_item_passthrough_hatch.tooltip",
            EV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.ev_item_passthrough_hatch.tooltip",
            IV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.iv_item_passthrough_hatch.tooltip",
            LUV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.luv_item_passthrough_hatch.tooltip",
            ZPM_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.zpm_item_passthrough_hatch.tooltip",
            UV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.uv_item_passthrough_hatch.tooltip",
            UHV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.uhv_item_passthrough_hatch.tooltip",
            UEV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.uev_item_passthrough_hatch.tooltip",
            UIV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.uiv_item_passthrough_hatch.tooltip",
            UXV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.uxv_item_passthrough_hatch.tooltip",
            OPV_ITEM_PASSTHROUGH_HATCH = "gtceu.machine.opv_item_passthrough_hatch.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Accepted fluid: Steam")
        private static final String STEAM_STEAM_HATCH = "gtceu.machine.steam.steam_hatch.tooltip";

        @RegisterLanguage(POINT + "Fits §fsteam-powered multiblocks §7only")
        private static final String STEAM_BUS = "gtceu.machine.steam_bus.tooltip";

        @RegisterLanguage(POINT + "Access the tank through this valve, or face it down to drain automatically")
        private static final String TANK_VALVE = "gtceu.machine.tank_valve.tooltip";
    }

    @DataGenScanned
    private static final class Maintenance {

        @RegisterLanguage(POINT + "Holds the machines installed in a processing array")
        private static final String MACHINE_HATCH = "gtceu.machine.machine_hatch.tooltip";

        @RegisterLanguage(POINT + "Accepts only machine types supported by the §eprocessing array")
        private static final String MACHINE_HATCH_PROCESSING_ARRAY = "gtceu.machine.machine_hatch.processing_array";

        @RegisterLanguage(POINT + "Use tools or duct tape here to repair a multiblock")
        private static final String MAINTENANCE_HATCH = "gtceu.machine.maintenance_hatch.tooltip";

        @RegisterLanguage(POINT + "Automatically repair the machine and maintain a clean environment")
        private static final String MAINTENANCE_HATCH_CLEANROOM_AUTO_0 = "gtceu.machine.maintenance_hatch_cleanroom_auto.tooltip.0";

        @Accent(TEAL)
        @RegisterLanguage("Cleanroom type")
        private static final String MAINTENANCE_HATCH_CLEANROOM_AUTO_1 = "gtceu.machine.maintenance_hatch_cleanroom_auto.tooltip.1";

        @RegisterLanguage(POINT + "Adjust the trade-off between maintenance intervals and recipe duration")
        private static final String MAINTENANCE_HATCH_CONFIGURABLE_0 = "gtceu.machine.maintenance_hatch_configurable.tooltip.0",
            CONFIGURABLE_MAINTENANCE_HATCH = "gtceu.machine.configurable_maintenance_hatch.tooltip";

        @RegisterLanguage(POINT + "Starts fully maintained")
        private static final String MAINTENANCE_HATCH_CONFIGURABLE_1 = "gtceu.machine.maintenance_hatch_configurable.tooltip.1";

        @Accent(MINT)
        @RegisterLanguage("Automatically repairs machine faults")
        private static final String MAINTENANCE_HATCH_FULL_AUTO = "gtceu.machine.maintenance_hatch_full_auto.tooltip",
            AUTO_MAINTENANCE_HATCH = "gtceu.machine.auto_maintenance_hatch.tooltip";

        @RegisterLanguage(POINT + "Stock duct tape here to prevent maintenance problems")
        private static final String MAINTENANCE_HATCH_TAPE_SLOT = "gtceu.machine.maintenance_hatch_tape_slot.tooltip";

        @RegisterLanguage(POINT + "Keep the tools in your inventory and click this slot with an empty hand")
        private static final String MAINTENANCE_HATCH_TOOL_SLOT = "gtceu.machine.maintenance_hatch_tool_slot.tooltip";

        @RegisterLanguage(POINT + "Recover scrap from the machine's exhaust")
        private static final String MUFFLER_HATCH_0 = "gtceu.machine.muffler_hatch.tooltip.0";

        @Accent(TEAL)
        @RegisterLanguage("Recovery chance: %d%%")
        private static final String MUFFLER_RECOVERY_TOOLTIP = "gtceu.muffler.recovery_tooltip";

        @Accent(ROSE)
        @RegisterLanguage("Keep the exhaust clear")
        private static final String MUFFLER_HATCH_1 = "gtceu.machine.muffler_hatch.tooltip.1";
    }

    @DataGenScanned
    private static final class NetworkStorage {

        @RegisterLanguage(
            POINT + "§eShift + right-click §7with a data stick to copy settings, §eright-click §7to apply"
        )
        private static final String ME_COPY_PASTE = "gtceu.machine.me.copy_paste.tooltip";

        @RegisterLanguage(POINT + "Buffers outputs locally until the §bME network §7can accept them")
        private static final String ME_EXPORT = "gtceu.machine.me.export.tooltip";

        @RegisterLanguage(POINT + "Send fluid outputs directly to §bME storage")
        private static final String ME_FLUID_EXPORT = "gtceu.machine.me.fluid_export.tooltip";

        @RegisterLanguage(POINT + "Keep selected fluids stocked from the §bME network")
        private static final String ME_FLUID_IMPORT = "gtceu.machine.me.fluid_import.tooltip";

        @RegisterLanguage(POINT + "Send item outputs directly to §bME storage")
        private static final String ME_ITEM_EXPORT = "gtceu.machine.me.item_export.tooltip";

        @RegisterLanguage(POINT + "Keep selected items stocked from the §bME network")
        private static final String ME_ITEM_IMPORT = "gtceu.machine.me.item_import.tooltip";

        @RegisterLanguage(POINT + "Draw fluids directly from §bME storage §7as recipes need them")
        private static final String ME_STOCKING_FLUID_0 = "gtceu.machine.me.stocking_fluid.tooltip.0";

        @RegisterLanguage(POINT + "Auto-pull periodically selects the first §f16 §7fluid types in storage")
        private static final String ME_STOCKING_FLUID_1 = "gtceu.machine.me.stocking_fluid.tooltip.1";

        @RegisterLanguage(POINT + "Draw items directly from §bME storage §7as recipes need them")
        private static final String ME_STOCKING_ITEM_0 = "gtceu.machine.me.stocking_item.tooltip.0";

        @RegisterLanguage(POINT + "Auto-pull periodically selects the first §f16 §7item types in storage")
        private static final String ME_STOCKING_ITEM_1 = "gtceu.machine.me.stocking_item.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Fluid filters: 16 types")
        private static final String ME_IMPORT_FLUID_HATCH_CONFIGS = "gtceu.machine.me_import_fluid_hatch.configs.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Item filters: 16 types")
        private static final String ME_IMPORT_ITEM_HATCH_CONFIGS = "gtceu.machine.me_import_item_hatch.configs.tooltip";
    }

    @DataGenScanned
    private static final class FieldMachines {

        @Accent(MINT)
        @RegisterLanguage("Speed bonus: +%d%%")
        private static final String BLOCK_BREAKER_SPEED_BONUS = "gtceu.machine.block_breaker.speed_bonus";

        @Accent(TEAL)
        @RegisterLanguage("Water source area: %1$s × %2$s centered below the fisher")
        private static final String FISHER_REQUIREMENT = "gtceu.machine.fisher.requirement";

        @Accent(PEACH)
        @RegisterLanguage("Fishing interval: %d ticks")
        private static final String FISHER_SPEED = "gtceu.machine.fisher.speed";

        @RegisterLanguage(POINT + "Mine ores below the machine and keep the §etop vent §7clear")
        private static final String STEAM_MINER = "gtceu.machine.steam_miner.tooltip";

        @RegisterLanguage(POINT + "Mine ores below the machine in a starting area of §f%1$s × %2$s §7blocks")
        private static final String MINER = "gtceu.machine.miner.tooltip";

        @Accent(PEACH)
        @RegisterLanguage("Time per block: %d s")
        private static final String MINING_INTERVAL = "sftcore.machine.steam_miner.interval";

        @RegisterLanguage("§f%d s §7per block")
        private static final String MINER_PER_BLOCK = "gtceu.machine.miner.per_block";

        @Accent(TEAL)
        @RegisterLanguage("Fluid use: %1$s mB/t of %2$s, doubled per overclock")
        private static final String MINER_FLUID_USAGE = "gtceu.machine.miner.fluid_usage";

        @RegisterLanguage(POINT + "Toggle §eSilk Touch §7and §echunk alignment §7in the controller")
        private static final String MINER_MULTI_MODES = "gtceu.machine.miner.multi.modes";

        @RegisterLanguage(POINT + "Crushing yields §f3× §7as much crushed ore as a macerator")
        private static final String MINER_MULTI_PRODUCTION = "gtceu.machine.miner.multi.production";

        @Accent(ROSE)
        @RegisterLanguage("Depletion rate: %s%%")
        private static final String BEDROCK_ORE_MINER_DEPLETION = "gtceu.machine.bedrock_ore_miner.depletion",
            FLUID_DRILLING_RIG_DEPLETION = "gtceu.machine.fluid_drilling_rig.depletion";

        @Accent(MINT)
        @RegisterLanguage("Yield: %1$s× normally, %2$s× when overclocked")
        private static final String BEDROCK_ORE_MINER_PRODUCTION = "gtceu.machine.bedrock_ore_miner.production",
            FLUID_DRILLING_RIG_PRODUCTION = "gtceu.machine.fluid_drilling_rig.production";

        @Accent(TEAL)
        @RegisterLanguage("Pumping interval: %d ticks per bucket")
        private static final String PUMP_BUCKETS = "gtceu.machine.pump.tooltip_buckets";

        @RegisterLanguage(POINT + "Extract water from a primitive water pump")
        private static final String PUMP_HATCH = "gtceu.machine.pump_hatch.tooltip";

        @RegisterLanguage(POINT + "Supply an unlimited stream of §bwater §7to a multiblock")
        private static final String RESERVOIR_HATCH = "gtceu.machine.reservoir_hatch.tooltip";

        @RegisterLanguage(POINT + "Right-click with a §fscrewdriver §7to switch between block entity and random ticks")
        private static final String WORLD_ACCELERATOR_DESCRIPTION = "gtceu.machine.world_accelerator.description";

        @Accent(TEAL)
        @RegisterLanguage("Acceleration area")
        private static final String WORLD_ACCELERATOR_WORKING_AREA = "gtceu.machine.world_accelerator.working_area";

        @RegisterLanguage(DETAIL + "Random ticks: §f%d × %d §7blocks")
        private static final String WORLD_ACCELERATOR_WORKING_AREA_RANDOM = "gtceu.machine.world_accelerator.working_area_random";

        @RegisterLanguage(DETAIL + "Block entities: §fall adjacent blocks")
        private static final String WORLD_ACCELERATOR_WORKING_AREA_TILE = "gtceu.machine.world_accelerator.working_area_tile";

        @RegisterLanguage(POINT + "Store tools and materials here or pull items from adjacent inventories")
        private static final String WORKBENCH_1 = "gtceu.machine.workbench.tooltip.1";
    }

    @DataGenScanned
    private static final class Research {

        @RegisterLanguage(POINT + "Receive computation through an optical cable")
        private static final String COMPUTATION_RECEIVER_HATCH = "gtceu.machine.computation_receiver_hatch.tooltip";

        @RegisterLanguage(POINT + "Send computation through an optical cable")
        private static final String COMPUTATION_TRANSMITTER_HATCH = "gtceu.machine.computation_transmitter_hatch.tooltip";

        @RegisterLanguage(POINT + "Read stored research data for a multiblock")
        private static final String DATA_ACCESS_HATCH_0 = "gtceu.machine.data_access_hatch.tooltip.0";

        @Accent(TEAL)
        @RegisterLanguage("Data storage slots: %s")
        private static final String DATA_ACCESS_HATCH_1 = "gtceu.machine.data_access_hatch.tooltip.1";

        @RegisterLanguage(POINT + "Send the stored data to receivers over §boptical cables")
        private static final String DATA_BANK_1 = "gtceu.machine.data_bank.tooltip.1";

        @RegisterLanguage(POINT + "Chain data banks together to share their contents")
        private static final String DATA_BANK_2 = "gtceu.machine.data_bank.tooltip.2";

        @Accent(SAND)
        @RegisterLanguage("Per data or optical hatch: %s EU/t")
        private static final String DATA_BANK_3 = "gtceu.machine.data_bank.tooltip.3";

        @RegisterLanguage(DETAIL + "When chained: §f%s EU/t §7per hatch")
        private static final String DATA_BANK_4 = "gtceu.machine.data_bank.tooltip.4";

        @RegisterLanguage(POINT + "Receive research data from a data bank")
        private static final String DATA_RECEIVER_HATCH = "gtceu.machine.data_receiver_hatch.tooltip";

        @RegisterLanguage(POINT + "Transmit stored research data over an optical cable")
        private static final String DATA_TRANSMITTER_HATCH = "gtceu.machine.data_transmitter_hatch.tooltip";

        @RegisterLanguage("Just your average Supercomputer")
        private static final String HIGH_PERFORMANCE_COMPUTATION_ARRAY_INTRO = "block.gtceu.high_performance_computation_array.tooltip.0";

        @RegisterLanguage(POINT + "Computing generates heat, so balance processors with cooling")
        private static final String HIGH_PERFORMANCE_COMPUTATION_ARRAY_1 = "gtceu.machine.high_performance_computation_array.tooltip.1",
            BLOCK_HIGH_PERFORMANCE_COMPUTATION_ARRAY_1 = "block.gtceu.high_performance_computation_array.tooltip.1";

        @RegisterLanguage(POINT + "Install computation components to supply §fCWU/t")
        private static final String HIGH_PERFORMANCE_COMPUTATION_ARRAY_2 = "gtceu.machine.high_performance_computation_array.tooltip.2",
            BLOCK_HIGH_PERFORMANCE_COMPUTATION_ARRAY_2 = "block.gtceu.high_performance_computation_array.tooltip.2";

        @Accent(PEACH)
        @RegisterLanguage("Peak power: %d EU/t")
        private static final String HPCA_PART_COMPONENT_GENERAL_MAX_EUT = "gtceu.machine.hpca.component_general.max_eut";

        @Accent(SAND)
        @RegisterLanguage("Idle power: %d EU/t")
        private static final String HPCA_PART_COMPONENT_GENERAL_UPKEEP_EUT = "gtceu.machine.hpca.component_general.upkeep_eut";

        @RegisterLanguage(POINT + "Lets a §bnetwork switch §7share computation from this array")
        private static final String HPCA_PART_COMPONENT_TYPE_BRIDGE = "gtceu.machine.hpca.component_type.bridge";

        @Accent(ROSE)
        @RegisterLanguage("Max cooling demand: %d")
        private static final String HPCA_PART_COMPONENT_TYPE_COMPUTATION_COOLING = "gtceu.machine.hpca.component_type.computation_cooling";

        @Accent(SKY)
        @RegisterLanguage("Computation: %d CWU/t")
        private static final String HPCA_PART_COMPONENT_TYPE_COMPUTATION_CWUT = "gtceu.machine.hpca.component_type.computation_cwut";

        @Accent(TEAL)
        @RegisterLanguage("Cooling: Active")
        private static final String HPCA_PART_COMPONENT_TYPE_COOLER_ACTIVE = "gtceu.machine.hpca.component_type.cooler_active";

        @Accent(ROSE)
        @RegisterLanguage("Max coolant use: %1$s mB/t of %2$s")
        private static final String HPCA_PART_COMPONENT_TYPE_COOLER_ACTIVE_COOLANT = "gtceu.machine.hpca.component_type.cooler_active_coolant";

        @Accent(MINT)
        @RegisterLanguage("Cooling provided: %d")
        private static final String HPCA_PART_COMPONENT_TYPE_COOLER_COOLING = "gtceu.machine.hpca.component_type.cooler_cooling";

        @Accent(TEAL)
        @RegisterLanguage("Cooling: Passive")
        private static final String HPCA_PART_COMPONENT_TYPE_COOLER_PASSIVE = "gtceu.machine.hpca.component_type.cooler_passive";

        @Accent(ROSE)
        @RegisterLanguage("Overheating can damage this component")
        private static final String HPCA_PART_COMPONENT_TYPE_DAMAGED = "gtceu.machine.hpca.component_type.damaged";

        @RegisterLanguage(POINT + "Distribute §bcomputation §7from several arrays")
        private static final String NETWORK_SWITCH_1 = "gtceu.machine.network_switch.tooltip.1";

        @RegisterLanguage(POINT + "Use receiver hatches for inputs and transmitter hatches for outputs")
        private static final String NETWORK_SWITCH_2 = "gtceu.machine.network_switch.tooltip.2";

        @Accent(SAND)
        @RegisterLanguage("Per computation hatch: %s EU/t")
        private static final String NETWORK_SWITCH_3 = "gtceu.machine.network_switch.tooltip.3";

        @RegisterLanguage("More than just a Multiblock Scanner")
        private static final String RESEARCH_STATION_INTRO = "block.gtceu.research_station.tooltip.0";

        @RegisterLanguage(POINT + "Scan the sample and save the result to a §fdata orb §7or §fdata module")
        private static final String RESEARCH_STATION_1 = "gtceu.machine.research_station.tooltip.1",
            BLOCK_RESEARCH_STATION_1 = "block.gtceu.research_station.tooltip.1";

        @RegisterLanguage(POINT + "Supply computation through a §bcomputation receiver hatch")
        private static final String RESEARCH_STATION_2 = "gtceu.machine.research_station.tooltip.2",
            BLOCK_RESEARCH_STATION_2 = "block.gtceu.research_station.tooltip.2";

        @RegisterLanguage(POINT + "More available computation speeds up research")
        private static final String RESEARCH_STATION_3 = "gtceu.machine.research_station.tooltip.3",
            BLOCK_RESEARCH_STATION_3 = "block.gtceu.research_station.tooltip.3";
    }

    @DataGenScanned
    private static final class Monitors {

        @RegisterLanguage(POINT + "Join display panels into a group on the §fcentral monitor")
        private static final String MONITOR = "gtceu.machine.monitor.tooltip";

        @RegisterLanguage(POINT + "The front face accepts clicks for interactive §fmonitor modules")
        private static final String ADVANCED_MONITOR = "gtceu.machine.advanced_monitor.tooltip";

        @RegisterLanguage(POINT + "Show the target machine's interface on a monitor group")
        private static final String GUI_MODULE = "item.gtceu.gui_module.tooltip";

        @RegisterLanguage(POINT + "Display custom text on a monitor group")
        private static final String TEXT_MODULE = "item.gtceu.text_module.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Image URL: %s")
        private static final String ITEM_IMAGE_URL = "gtceu.item.tooltip.image_url";

        @RegisterLanguage(POINT + "Use monitor modules to display the status of connected machines")
        private static final String CENTRAL_MONITOR_0 = "gtceu.multiblock.central_monitor.tooltip.0";

        @Accent(TEAL)
        @RegisterLanguage("Screen size: 3 × 2 to %1$s × %2$s (W × H)")
        private static final String CENTRAL_MONITOR_1 = "gtceu.multiblock.central_monitor.tooltip.1";

        @RegisterLanguage(POINT + "Set the height before forming the structure, starting at §f3 §7blocks")
        private static final String CENTRAL_MONITOR_2 = "gtceu.multiblock.central_monitor.tooltip.2";

        @Accent(SAND)
        @RegisterLanguage("Per screen: %d EU/s")
        private static final String CENTRAL_MONITOR_3 = "gtceu.multiblock.central_monitor.tooltip.3";

        @RegisterLanguage(POINT + "Right-click with a §fscrewdriver §7to configure the screen")
        private static final String MONITOR_SCREEN_0 = "gtceu.multiblock.monitor_screen.tooltip.0";

        @RegisterLanguage(POINT + "In proxy mode, use the machine interface or connect pipes at the screen")
        private static final String MONITOR_SCREEN_1 = "gtceu.multiblock.monitor_screen.tooltip.1";

        @RegisterLanguage(POINT + "Install a plugin to add display functions")
        private static final String MONITOR_SCREEN_2 = "gtceu.multiblock.monitor_screen.tooltip.2";
    }

    @DataGenScanned
    private static final class Circuits {

        @RegisterLanguage("§7Integrated Manufacturing, Trustworthy and Reliable")
        private static final String ADVANCED_INTEGRATED_CIRCUIT_0 = "item.gtceu.advanced_integrated_circuit.tooltip.0";

        @RegisterLanguage("§7Cheaper Circuits")
        private static final String BASIC_INTEGRATED_CIRCUIT_0 = "item.gtceu.basic_integrated_circuit.tooltip.0";

        @RegisterLanguage("§7Taking Advantage of Crystal Engraving")
        private static final String CRYSTAL_PROCESSOR_0 = "item.gtceu.crystal_processor.tooltip.0";

        @RegisterLanguage("§7As If You Can Hear the Crystals Grow")
        private static final String CRYSTAL_PROCESSOR_ASSEMBLY_0 = "item.gtceu.crystal_processor_assembly.tooltip.0";

        @RegisterLanguage("§7Perfect Unit Cells")
        private static final String CRYSTAL_PROCESSOR_COMPUTER_0 = "item.gtceu.crystal_processor_computer.tooltip.0";

        @RegisterLanguage("§7The Strongest Inorganic Creation")
        private static final String CRYSTAL_PROCESSOR_MAINFRAME_0 = "item.gtceu.crystal_processor_mainframe.tooltip.0";

        @RegisterLanguage("§7Smaller and More Powerful")
        private static final String GOOD_INTEGRATED_CIRCUIT_0 = "item.gtceu.good_integrated_circuit.tooltip.0";

        @RegisterLanguage("§7Transistors Packed Tight")
        private static final String MICRO_PROCESSOR_0 = "item.gtceu.micro_processor.tooltip.0";

        @RegisterLanguage("§7Exquisitely Crafted")
        private static final String MICRO_PROCESSOR_ASSEMBLY_0 = "item.gtceu.micro_processor_assembly.tooltip.0";

        @RegisterLanguage("§7Intricately Interconnected Circuits")
        private static final String MICRO_PROCESSOR_COMPUTER_0 = "item.gtceu.micro_processor_computer.tooltip.0";

        @RegisterLanguage("§7Amazing Computation Speed!")
        private static final String MICRO_PROCESSOR_MAINFRAME_0 = "item.gtceu.micro_processor_mainframe.tooltip.0";

        @RegisterLanguage("§7Advanced Nanotechnology")
        private static final String NANO_PROCESSOR_0 = "item.gtceu.nano_processor.tooltip.0";

        @RegisterLanguage("§7Smaller than Ever")
        private static final String NANO_PROCESSOR_ASSEMBLY_0 = "item.gtceu.nano_processor_assembly.tooltip.0";

        @RegisterLanguage("§7Process Nearing Picometer")
        private static final String NANO_PROCESSOR_COMPUTER_0 = "item.gtceu.nano_processor_computer.tooltip.0";

        @RegisterLanguage("§7The Limit of Moore's Law")
        private static final String NANO_PROCESSOR_MAINFRAME_0 = "item.gtceu.nano_processor_mainframe.tooltip.0";

        @RegisterLanguage("§7Quantum Superposition")
        private static final String QUANTUM_PROCESSOR_0 = "item.gtceu.quantum_processor.tooltip.0";

        @RegisterLanguage("§7Around Thirty Thousand Hadamard Gates")
        private static final String QUANTUM_PROCESSOR_ASSEMBLY_0 = "item.gtceu.quantum_processor_assembly.tooltip.0";

        @RegisterLanguage("§7Error Rate Less Than One in a Billion")
        private static final String QUANTUM_PROCESSOR_COMPUTER_0 = "item.gtceu.quantum_processor_computer.tooltip.0";

        @RegisterLanguage("§7Quantum Computing Comes to Life!")
        private static final String QUANTUM_PROCESSOR_MAINFRAME_0 = "item.gtceu.quantum_processor_mainframe.tooltip.0";

        @Accent(PEACH)
        @RegisterLanguage("Circuit tier: HV")
        private static final String ADVANCED_INTEGRATED_CIRCUIT_1 = "item.gtceu.advanced_integrated_circuit.tooltip.1";

        @Accent(ROSE)
        @RegisterLanguage("Circuit tier: LV")
        private static final String BASIC_ELECTRONIC_CIRCUIT_1 = "item.gtceu.basic_electronic_circuit.tooltip.1";

        @Accent(PEACH)
        @RegisterLanguage("Circuit tier: LV")
        private static final String BASIC_INTEGRATED_CIRCUIT_1 = "item.gtceu.basic_integrated_circuit.tooltip.1";

        @Accent(SKY)
        @RegisterLanguage("Circuit tier: IV")
        private static final String CRYSTAL_PROCESSOR_1 = "item.gtceu.crystal_processor.tooltip.1";

        @Accent(SKY)
        @RegisterLanguage("Circuit tier: LuV")
        private static final String CRYSTAL_PROCESSOR_ASSEMBLY_1 = "item.gtceu.crystal_processor_assembly.tooltip.1";

        @Accent(SKY)
        @RegisterLanguage("Circuit tier: ZPM")
        private static final String CRYSTAL_PROCESSOR_COMPUTER_1 = "item.gtceu.crystal_processor_computer.tooltip.1";

        @Accent(SKY)
        @RegisterLanguage("Circuit tier: UV")
        private static final String CRYSTAL_PROCESSOR_MAINFRAME_1 = "item.gtceu.crystal_processor_mainframe.tooltip.1";

        @Accent(ROSE)
        @RegisterLanguage("Circuit tier: MV")
        private static final String GOOD_ELECTRONIC_CIRCUIT_1 = "item.gtceu.good_electronic_circuit.tooltip.1";

        @Accent(PEACH)
        @RegisterLanguage("Circuit tier: MV")
        private static final String GOOD_INTEGRATED_CIRCUIT_1 = "item.gtceu.good_integrated_circuit.tooltip.1";

        @Accent(SAND)
        @RegisterLanguage("Circuit tier: MV")
        private static final String MICRO_PROCESSOR_1 = "item.gtceu.micro_processor.tooltip.1";

        @Accent(SAND)
        @RegisterLanguage("Circuit tier: HV")
        private static final String MICRO_PROCESSOR_ASSEMBLY_1 = "item.gtceu.micro_processor_assembly.tooltip.1";

        @Accent(SAND)
        @RegisterLanguage("Circuit tier: EV")
        private static final String MICRO_PROCESSOR_COMPUTER_1 = "item.gtceu.micro_processor_computer.tooltip.1";

        @Accent(SAND)
        @RegisterLanguage("Circuit tier: IV")
        private static final String MICRO_PROCESSOR_MAINFRAME_1 = "item.gtceu.micro_processor_mainframe.tooltip.1";

        @Accent(SAND)
        @RegisterLanguage("Circuit tier: LV")
        private static final String MICROCHIP_PROCESSOR_1 = "item.gtceu.microchip_processor.tooltip.1";

        @Accent(PEACH)
        @RegisterLanguage("Circuit tier: ULV")
        private static final String NAND_CHIP_1 = "item.gtceu.nand_chip.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Circuit tier: HV")
        private static final String NANO_PROCESSOR_1 = "item.gtceu.nano_processor.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Circuit tier: EV")
        private static final String NANO_PROCESSOR_ASSEMBLY_1 = "item.gtceu.nano_processor_assembly.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Circuit tier: IV")
        private static final String NANO_PROCESSOR_COMPUTER_1 = "item.gtceu.nano_processor_computer.tooltip.1";

        @Accent(TEAL)
        @RegisterLanguage("Circuit tier: LuV")
        private static final String NANO_PROCESSOR_MAINFRAME_1 = "item.gtceu.nano_processor_mainframe.tooltip.1";

        @Accent(MINT)
        @RegisterLanguage("Circuit tier: EV")
        private static final String QUANTUM_PROCESSOR_1 = "item.gtceu.quantum_processor.tooltip.1";

        @Accent(MINT)
        @RegisterLanguage("Circuit tier: IV")
        private static final String QUANTUM_PROCESSOR_ASSEMBLY_1 = "item.gtceu.quantum_processor_assembly.tooltip.1";

        @Accent(MINT)
        @RegisterLanguage("Circuit tier: LuV")
        private static final String QUANTUM_PROCESSOR_COMPUTER_1 = "item.gtceu.quantum_processor_computer.tooltip.1";

        @Accent(MINT)
        @RegisterLanguage("Circuit tier: ZPM")
        private static final String QUANTUM_PROCESSOR_MAINFRAME_1 = "item.gtceu.quantum_processor_mainframe.tooltip.1";

        @Accent(ROSE)
        @RegisterLanguage("Circuit tier: ULV")
        private static final String VACUUM_TUBE_1 = "item.gtceu.vacuum_tube.tooltip.1";

        @Accent(CORAL)
        @RegisterLanguage("Circuit tier: LuV")
        private static final String WETWARE_PROCESSOR_1 = "item.gtceu.wetware_processor.tooltip.1";

        @Accent(CORAL)
        @RegisterLanguage("Circuit tier: ZPM")
        private static final String WETWARE_PROCESSOR_ASSEMBLY_1 = "item.gtceu.wetware_processor_assembly.tooltip.1";

        @Accent(CORAL)
        @RegisterLanguage("Circuit tier: UV")
        private static final String WETWARE_PROCESSOR_COMPUTER_1 = "item.gtceu.wetware_processor_computer.tooltip.1";

        @Accent(CORAL)
        @RegisterLanguage("Circuit tier: UHV")
        private static final String WETWARE_PROCESSOR_MAINFRAME_1 = "item.gtceu.wetware_processor_mainframe.tooltip.1";
    }

    @DataGenScanned
    private static final class ProgrammedCircuit {

        @RegisterLanguage(POINT + "§eRight-click §7to set the circuit number")
        private static final String PROGRAMMED_CIRCUIT_0 = "item.gtceu.programmed_circuit.tooltip.0";

        @Accent(TEAL)
        @RegisterLanguage("Number range: 0–32")
        private static final String PROGRAMMED_CIRCUIT_1 = "item.gtceu.programmed_circuit.tooltip.1";

        @RegisterLanguage(POINT + "§eShift + right-click §7a machine to copy the number to its circuit slot")
        private static final String PROGRAMMED_CIRCUIT_2 = "item.gtceu.programmed_circuit.tooltip.2";

        @RegisterLanguage(DETAIL + "The number selects a recipe without being consumed")
        private static final String PROGRAMMED_CIRCUIT_3 = "item.gtceu.programmed_circuit.tooltip.3";
    }

    @DataGenScanned
    private static final class DetectorCovers {

        @RegisterLanguage(POINT + "Mount on a maintenance hatch to emit §credstone §7when repairs are needed")
        private static final String MAINTENANCE_DETECTOR_COVER = "item.gtceu.maintenance_detector_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, emit §credstone §7while the machine is active")
        private static final String ACTIVITY_DETECTOR_COVER = "item.gtceu.activity_detector_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, output a §credstone §7level based on recipe progress")
        private static final String ADVANCED_ACTIVITY_DETECTOR_COVER = "item.gtceu.advanced_activity_detector_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, report stored §eenergy §7with a §credstone signal")
        private static final String ENERGY_DETECTOR_COVER = "item.gtceu.energy_detector_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, report the §bfluid level §7with a §credstone signal")
        private static final String FLUID_DETECTOR_COVER = "item.gtceu.fluid_detector_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, report the §6item count §7with a §credstone signal")
        private static final String ITEM_DETECTOR_COVER = "item.gtceu.item_detector_cover.tooltip";

        @RegisterLanguage(POINT + "Latch the §credstone output §7between two §eenergy §7thresholds")
        private static final String ADVANCED_ENERGY_DETECTOR_COVER = "item.gtceu.advanced_energy_detector_cover.tooltip";

        @RegisterLanguage(POINT + "Latch the §credstone output §7between two §bfluid §7thresholds")
        private static final String ADVANCED_FLUID_DETECTOR_COVER = "item.gtceu.advanced_fluid_detector_cover.tooltip";

        @RegisterLanguage(POINT + "Latch the §credstone output §7between two §6item §7thresholds")
        private static final String ADVANCED_ITEM_DETECTOR_COVER = "item.gtceu.advanced_item_detector_cover.tooltip";
    }

    @DataGenScanned
    private static final class Covers {

        @RegisterLanguage(POINT + "Add §f18 item slots§7, limited to one cover per machine")
        private static final String STORAGE_COVER = "item.gtceu.storage_cover.tooltip";

        @RegisterLanguage(POINT + "Right-click with a §fdata stick §7to link this face to a central monitor")
        private static final String WIRELESS_TRANSMITTER_COVER = "item.gtceu.wireless_transmitter_cover.tooltip";

        @RegisterLanguage(POINT + "Display machine data on the covered face")
        private static final String COMPUTER_MONITOR_COVER = "item.gtceu.computer_monitor_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, transfer §6items §7at the configured rate")
        private static final String CONVEYOR_MODULE = "item.gtceu.conveyor.module.tooltip";

        @RegisterLanguage(POINT + "As a cover, transfer §bfluids §7at the configured rate")
        private static final String ELECTRIC_PUMP = "item.gtceu.electric.pump.tooltip";

        @RegisterLanguage(POINT + "As a cover, control the exact amount of §bfluid §7transferred")
        private static final String FLUID_REGULATOR = "item.gtceu.fluid.regulator.tooltip";

        @RegisterLanguage(POINT + "As a cover, transfer exact batches or keep §6items §7in stock")
        private static final String ROBOT_ARM = "item.gtceu.robot.arm.tooltip";

        @RegisterLanguage(POINT + "Transfer §bfluids §7wirelessly over a shared §dEnder frequency")
        private static final String ENDER_FLUID_LINK_COVER = "item.gtceu.ender_fluid_link_cover.tooltip";

        @RegisterLanguage(POINT + "Disguise the covered face as another block")
        private static final String FACADE_COVER_0 = "item.gtceu.facade_cover.tooltip.0";

        @RegisterLanguage(POINT + "Craft with an §firon plate §7and the block to imitate")
        private static final String FACADE_COVER_1 = "item.gtceu.facade_cover.tooltip.1";

        @RegisterLanguage(POINT + "Continuously supply §bwater §7to the attached tank")
        private static final String INFINITE_WATER_COVER = "item.gtceu.infinite_water_cover.tooltip";

        @RegisterLanguage(POINT + "Use a §credstone signal §7to control the machine or another cover")
        private static final String MACHINE_CONTROLLER = "item.gtceu.machine_controller.tooltip",
            MACHINE_CONTROLLER_COVER = "item.gtceu.machine_controller_cover.tooltip";

        @RegisterLanguage(POINT + "Block transfers through the covered face")
        private static final String SHUTTER_MODULE_COVER = "item.gtceu.shutter_module_cover.tooltip";

        @RegisterLanguage(POINT + "As a cover, generate §eEU §7from sunlight")
        private static final String SOLAR_PANEL_1 = "item.gtceu.solar_panel.tooltip.1";

        @RegisterLanguage(POINT + "Void §bfluid §7above the amount you choose to keep")
        private static final String ADVANCED_FLUID_VOIDING_COVER_0 = "item.gtceu.advanced_fluid_voiding_cover.tooltip.0";

        @RegisterLanguage(POINT + "Void §6items §7above the amount you choose to keep")
        private static final String ADVANCED_ITEM_VOIDING_COVER_0 = "item.gtceu.advanced_item_voiding_cover.tooltip.0";

        @RegisterLanguage(POINT + "Void §bfluids §7from the attached tank")
        private static final String FLUID_VOIDING_COVER_0 = "item.gtceu.fluid_voiding_cover.tooltip.0";

        @RegisterLanguage(POINT + "Void §6items §7from the attached inventory")
        private static final String ITEM_VOIDING_COVER_0 = "item.gtceu.item_voiding_cover.tooltip.0";

        @RegisterLanguage(POINT + "After placing, right-click with a §fsoft mallet §7to activate")
        private static final String ADVANCED_FLUID_VOIDING_COVER_1 = "item.gtceu.advanced_fluid_voiding_cover.tooltip.1",
            ADVANCED_ITEM_VOIDING_COVER_1 = "item.gtceu.advanced_item_voiding_cover.tooltip.1",
            FLUID_VOIDING_COVER_1 = "item.gtceu.fluid_voiding_cover.tooltip.1",
            ITEM_VOIDING_COVER_1 = "item.gtceu.item_voiding_cover.tooltip.1";
    }

    @DataGenScanned
    private static final class Filters {

        @RegisterLanguage(POINT + "Combine up to §f9 §7item filters, allowing items that match any one of them")
        private static final String COMPOSITE_ITEM_FILTER = "item.gtceu.composite_item_filter.tooltip";

        @RegisterLanguage(POINT + "Combine up to §f9 §7fluid filters, allowing fluids that match any one of them")
        private static final String COMPOSITE_FLUID_FILTER = "item.gtceu.composite_fluid_filter.tooltip";

        @RegisterLanguage(POINT + "Filter §bfluid §7input and output on this face")
        private static final String FLUID_FILTER_0 = "item.gtceu.fluid_filter.tooltip.0";

        @RegisterLanguage(POINT + "Filter transfers by §bfluid tag")
        private static final String FLUID_TAG_FILTER_0 = "item.gtceu.fluid_tag_filter.tooltip.0";

        @RegisterLanguage(POINT + "Also fits §felectric pumps §7and §ffluid regulators")
        private static final String FLUID_FILTER_1 = "item.gtceu.fluid_filter.tooltip.1",
            FLUID_TAG_FILTER_1 = "item.gtceu.fluid_tag_filter.tooltip.1";

        @RegisterLanguage(POINT + "Filter §6item §7input and output on this face")
        private static final String ITEM_FILTER_0 = "item.gtceu.item_filter.tooltip.0";

        @RegisterLanguage(POINT + "Filter transfers by §6item tag")
        private static final String ITEM_TAG_FILTER_0 = "item.gtceu.item_tag_filter.tooltip.0",
            TAG_FILTER_0 = "item.gtceu.tag_filter.tooltip.0";

        @RegisterLanguage(POINT + "Filter §6items §7by the selected §fmachine recipe type")
        private static final String SMART_ITEM_FILTER_0 = "item.gtceu.smart_item_filter.tooltip.0";

        @RegisterLanguage(POINT + "Also fits §fconveyor modules §7and §frobot arms")
        private static final String ITEM_FILTER_1 = "item.gtceu.item_filter.tooltip.1",
            ITEM_TAG_FILTER_1 = "item.gtceu.item_tag_filter.tooltip.1",
            SMART_ITEM_FILTER_1 = "item.gtceu.smart_item_filter.tooltip.1",
            TAG_FILTER_1 = "item.gtceu.tag_filter.tooltip.1";
    }

    @DataGenScanned
    private static final class ElectricItems {

        @Accent(SAND)
        @RegisterLanguage("Charge: %1$s / %2$s EU (%3$s) · %4$s / %5$s %6$s of power")
        private static final String BATTERY_CHARGE_DETAILED = "item.gtceu.battery.charge_detailed";

        @Accent(MINT)
        @RegisterLanguage("Runtime: %1$s %2$s (%3$s)")
        private static final String BATTERY_CHARGE_TIME = "item.gtceu.battery.charge_time";

        @Accent(SAND)
        @RegisterLanguage("Charge: %1$s / %2$s EU (%3$s)")
        private static final String METAITEM_GENERIC_ELECTRIC_ITEM = "metaitem.generic.electric_item.tooltip";

        @RegisterLanguage(POINT + "§eShift + right-click §7to toggle discharge mode")
        private static final String METAITEM_ELECTRIC_DISCHARGE_MODE = "metaitem.electric.discharge_mode.tooltip";

        @RegisterLanguage(POINT + "Recharge in a §fcharger §7or §fbattery buffer")
        private static final String ENERGY_CLUSTER = "item.gtceu.energy_cluster.tooltip",
            ENERGY_CRYSTAL = "item.gtceu.energy_crystal.tooltip",
            ENERGY_MODULE = "item.gtceu.energy_module.tooltip",
            EV_VANADIUM_BATTERY = "item.gtceu.ev_vanadium_battery.tooltip",
            HV_CADMIUM_BATTERY = "item.gtceu.hv_cadmium_battery.tooltip",
            HV_LITHIUM_BATTERY = "item.gtceu.hv_lithium_battery.tooltip",
            HV_SODIUM_BATTERY = "item.gtceu.hv_sodium_battery.tooltip",
            IV_VANADIUM_BATTERY = "item.gtceu.iv_vanadium_battery.tooltip",
            LAPOTRON_CRYSTAL = "item.gtceu.lapotron_crystal.tooltip",
            LAPOTRONIC_ENERGY_ORB = "item.gtceu.lapotronic_energy_orb.tooltip",
            LAPOTRONIC_ENERGY_ORB_CLUSTER = "item.gtceu.lapotronic_energy_orb_cluster.tooltip",
            LUV_VANADIUM_BATTERY = "item.gtceu.luv_vanadium_battery.tooltip",
            LV_CADMIUM_BATTERY = "item.gtceu.lv_cadmium_battery.tooltip",
            LV_LITHIUM_BATTERY = "item.gtceu.lv_lithium_battery.tooltip",
            LV_SODIUM_BATTERY = "item.gtceu.lv_sodium_battery.tooltip",
            MV_CADMIUM_BATTERY = "item.gtceu.mv_cadmium_battery.tooltip",
            MV_LITHIUM_BATTERY = "item.gtceu.mv_lithium_battery.tooltip",
            MV_SODIUM_BATTERY = "item.gtceu.mv_sodium_battery.tooltip",
            ULV_TANTALUM_BATTERY = "item.gtceu.ulv_tantalum_battery.tooltip",
            UV_NAQUADRIA_BATTERY = "item.gtceu.uv_naquadria_battery.tooltip",
            ZPM_NAQUADRIA_BATTERY = "item.gtceu.zpm_naquadria_battery.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: ULV")
        private static final String ULV_VOLTAGE_COIL = "item.gtceu.ulv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: LV")
        private static final String LV_BATTERY_HULL = "item.gtceu.lv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: LV")
        private static final String LV_VOLTAGE_COIL = "item.gtceu.lv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: MV")
        private static final String MV_BATTERY_HULL = "item.gtceu.mv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: MV")
        private static final String MV_VOLTAGE_COIL = "item.gtceu.mv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: HV")
        private static final String HV_BATTERY_HULL = "item.gtceu.hv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: HV")
        private static final String HV_VOLTAGE_COIL = "item.gtceu.hv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: EV")
        private static final String EV_BATTERY_HULL = "item.gtceu.ev_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: EV")
        private static final String EV_VOLTAGE_COIL = "item.gtceu.ev_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: IV")
        private static final String IV_BATTERY_HULL = "item.gtceu.iv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: IV")
        private static final String IV_VOLTAGE_COIL = "item.gtceu.iv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: LuV")
        private static final String LUV_BATTERY_HULL = "item.gtceu.luv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: LuV")
        private static final String LUV_VOLTAGE_COIL = "item.gtceu.luv_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: ZPM")
        private static final String ZPM_BATTERY_HULL = "item.gtceu.zpm_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: ZPM")
        private static final String ZPM_VOLTAGE_COIL = "item.gtceu.zpm_voltage_coil.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Battery casing tier: UV")
        private static final String UV_BATTERY_HULL = "item.gtceu.uv_battery_hull.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: UV")
        private static final String UV_VOLTAGE_COIL = "item.gtceu.uv_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: UHV")
        private static final String UHV_VOLTAGE_COIL = "item.gtceu.uhv_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: UEV")
        private static final String UEV_VOLTAGE_COIL = "item.gtceu.uev_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: UIV")
        private static final String UIV_VOLTAGE_COIL = "item.gtceu.uiv_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: UXV")
        private static final String UXV_VOLTAGE_COIL = "item.gtceu.uxv_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: OpV")
        private static final String OPV_VOLTAGE_COIL = "item.gtceu.opv_voltage_coil.tooltip";

        @Accent(SAND)
        @RegisterLanguage("Coil voltage: MAX")
        private static final String MAX_VOLTAGE_COIL = "item.gtceu.max_voltage_coil.tooltip";
    }

    @DataGenScanned
    private static final class ToolRatings {

        @Accent(ROSE)
        @RegisterLanguage("Attack damage: %s")
        private static final String TOOL_ATTACK_DAMAGE = "item.gtceu.tool.tooltip.attack_damage";

        @Accent(SKY)
        @RegisterLanguage("Attack speed: %s")
        private static final String TOOL_ATTACK_SPEED = "item.gtceu.tool.tooltip.attack_speed";

        @Accent(MINT)
        @RegisterLanguage("Crafting uses left: %s")
        private static final String TOOL_CRAFTING_USES = "item.gtceu.tool.tooltip.crafting_uses";

        @Accent(TEAL)
        @RegisterLanguage("Uses left: %s")
        private static final String TOOL_GENERAL_USES = "item.gtceu.tool.tooltip.general_uses";

        @Accent(SAND)
        @RegisterLanguage("Harvest level: %s")
        private static final String TOOL_HARVEST_LEVEL = "item.gtceu.tool.tooltip.harvest_level";

        @Accent(SAND)
        @RegisterLanguage("Harvest level: %1$s (%2$s)")
        private static final String TOOL_HARVEST_LEVEL_EXTRA = "item.gtceu.tool.tooltip.harvest_level_extra";

        @Accent(LILAC)
        @RegisterLanguage("Innate enchantments")
        private static final String TOOL_INNATE_ENCHANTMENTS = "item.gtceu.tool.tooltip.innate_enchantments";

        @Accent(SAND)
        @RegisterLanguage("Max durability: %s")
        private static final String TOOL_MAX_USES = "item.gtceu.tool.tooltip.max_uses";

        @Accent(MAUVE)
        @RegisterLanguage("Mining speed: %s")
        private static final String TOOL_MINING_SPEED = "item.gtceu.tool.tooltip.mining_speed";

        @RegisterLanguage(POINT + "Hold §eShift §7to view repair materials")
        private static final String TOOL_REPAIR_INFO = "item.gtceu.tool.tooltip.repair_info";

        @Accent(MINT)
        @RegisterLanguage("Repair with: %s")
        private static final String TOOL_REPAIR_MATERIAL = "item.gtceu.tool.tooltip.repair_material";

        @RegisterLanguage(POINT + "Craft with a new §ftool head §7to replace the current one")
        private static final String TOOL_REPLACE_TOOL_HEAD = "item.gtceu.tool.replace_tool_head";

        @Accent(TEAL)
        @RegisterLanguage("Usable as: %s")
        private static final String TOOL_USABLE_AS = "item.gtceu.tool.usable_as";

        @Accent(TEAL)
        @RegisterLanguage("Circuit number: %d")
        private static final String METAITEM_INT_CIRCUIT_CONFIGURATION = "metaitem.int_circuit.configuration";

        @Accent(MINT)
        @RegisterLanguage("Configuration mode: %s")
        private static final String METAITEM_MACHINE_CONFIGURATION_MODE = "metaitem.machine_configuration.mode";
    }

    @DataGenScanned
    private static final class Tools {

        @RegisterLanguage(POINT + "Slow attack speed")
        private static final String TOOL_BUTCHERY_KNIFE = "item.gtceu.tool.butchery_knife.tooltip";

        @RegisterLanguage(POINT + "Intended for crafting, with limited use for harvesting blocks")
        private static final String TOOL_BUZZSAW = "item.gtceu.tool.buzzsaw.tooltip";

        @RegisterLanguage(POINT + "Remove covers from machines and pipes")
        private static final String TOOL_CROWBAR = "item.gtceu.tool.crowbar.tooltip";

        @RegisterLanguage(POINT + "Crush compatible blocks as you mine them")
        private static final String TOOL_HAMMER = "item.gtceu.tool.hammer.tooltip";

        @RegisterLanguage(POINT + "Right-click to configure machines and covers")
        private static final String TOOL_HV_SCREWDRIVER = "item.gtceu.tool.hv_screwdriver.tooltip",
            TOOL_IV_SCREWDRIVER = "item.gtceu.tool.iv_screwdriver.tooltip",
            TOOL_LV_SCREWDRIVER = "item.gtceu.tool.lv_screwdriver.tooltip",
            TOOL_SCREWDRIVER = "item.gtceu.tool.screwdriver.tooltip";

        @RegisterLanguage(POINT + "Hold §eleft mouse button §7to dismantle machines")
        private static final String TOOL_HV_WRENCH = "item.gtceu.tool.hv_wrench.tooltip",
            TOOL_IV_WRENCH = "item.gtceu.tool.iv_wrench.tooltip",
            TOOL_LV_WRENCH = "item.gtceu.tool.lv_wrench.tooltip",
            TOOL_WRENCH = "item.gtceu.tool.wrench.tooltip";

        @RegisterLanguage(POINT + "§eShift + right-click §7to pause after the current recipe")
        private static final String TOOL_MALLET_0 = "item.gtceu.tool.mallet.tooltip.0";

        @RegisterLanguage(POINT + "§eRight-click §7to start or stop a machine")
        private static final String TOOL_MALLET_1 = "item.gtceu.tool.mallet.tooltip.1";

        @RegisterLanguage(POINT + "Mine an area, or §esneak §7to break just one block")
        private static final String TOOL_MINING_HAMMER = "item.gtceu.tool.mining_hammer.tooltip",
            TOOL_SPADE = "item.gtceu.tool.spade.tooltip";

        @RegisterLanguage(POINT + "Remove fluid from a machine")
        private static final String TOOL_PLUNGER = "item.gtceu.tool.plunger.tooltip";

        @Accent(LILAC)
        @RegisterLanguage("Mining area: %1$s × %2$s × %3$s")
        private static final String TOOL_BEHAVIOR_AOE_MINING = "item.gtceu.tool.behavior.aoe_mining";

        @RegisterLanguage(POINT + "Rotate blocks")
        private static final String TOOL_BEHAVIOR_BLOCK_ROTATION = "item.gtceu.tool.behavior.block_rotation";

        @RegisterLanguage(POINT + "Harvest mature crops")
        private static final String TOOL_BEHAVIOR_CROP_HARVESTING = "item.gtceu.tool.behavior.crop_harvesting";

        @Accent(ROSE)
        @RegisterLanguage("Bonus damage against: %s")
        private static final String TOOL_BEHAVIOR_DAMAGE_BOOST = "item.gtceu.tool.behavior.damage_boost";

        @RegisterLanguage(POINT + "Extinguish campfires")
        private static final String TOOL_BEHAVIOR_DOWSE_CAMPFIRE = "item.gtceu.tool.behavior.dowse_campfire";

        @RegisterLanguage(POINT + "Flatten grass blocks into paths")
        private static final String TOOL_BEHAVIOR_GRASS_PATH = "item.gtceu.tool.behavior.grass_path";

        @RegisterLanguage(POINT + "Till soil into farmland")
        private static final String TOOL_BEHAVIOR_GROUND_TILLING = "item.gtceu.tool.behavior.ground_tilling";

        @RegisterLanguage(POINT + "Drain stored fluids")
        private static final String TOOL_BEHAVIOR_PLUNGER = "item.gtceu.tool.behavior.plunger";

        @RegisterLanguage(POINT + "Rotate rails")
        private static final String TOOL_BEHAVIOR_RAIL_ROTATION = "item.gtceu.tool.behavior.rail_rotation";

        @RegisterLanguage(POINT + "Collect mined blocks and mob drops directly into your inventory")
        private static final String TOOL_BEHAVIOR_RELOCATE_MINING = "item.gtceu.tool.behavior.relocate_mining";

        @RegisterLanguage(POINT + "Remove wax from copper blocks")
        private static final String TOOL_BEHAVIOR_REMOVE_WAX = "item.gtceu.tool.behavior.remove_wax";

        @RegisterLanguage(POINT + "Scrape oxidation off copper blocks")
        private static final String TOOL_BEHAVIOR_SCRAPE = "item.gtceu.tool.behavior.scrape";

        @RegisterLanguage(POINT + "Shear blocks and mobs")
        private static final String TOOL_BEHAVIOR_SHEARS = "item.gtceu.tool.behavior.shears";

        @RegisterLanguage(POINT + "Temporarily disable shields")
        private static final String TOOL_BEHAVIOR_SHIELD_DISABLE = "item.gtceu.tool.behavior.shield_disable";

        @RegisterLanguage(POINT + "Collect ice blocks intact")
        private static final String TOOL_BEHAVIOR_SILK_ICE = "item.gtceu.tool.behavior.silk_ice";

        @RegisterLanguage(POINT + "Strip bark from logs")
        private static final String TOOL_BEHAVIOR_STRIP_LOG = "item.gtceu.tool.behavior.strip_log";

        @RegisterLanguage(POINT + "Right-click to place a torch")
        private static final String TOOL_BEHAVIOR_TORCH_PLACE = "item.gtceu.tool.behavior.torch_place";

        @RegisterLanguage(POINT + "Fell connected logs together")
        private static final String TOOL_BEHAVIOR_TREE_FELLING = "item.gtceu.tool.behavior.tree_felling";
    }

    @DataGenScanned
    private static final class Rotors {

        @Accent(MINT)
        @RegisterLanguage("Durability: %1$s / %2$s")
        private static final String METAITEM_TOOL_DURABILITY = "metaitem.tool.tooltip.durability";

        @Accent(SAND)
        @RegisterLanguage("Material: %s")
        private static final String METAITEM_TOOL_PRIMARY_MATERIAL = "metaitem.tool.tooltip.primary_material";

        @Accent(TEAL)
        @RegisterLanguage("Turbine efficiency: %d%%")
        private static final String METAITEM_TOOL_ROTOR_EFFICIENCY = "metaitem.tool.tooltip.rotor.efficiency";

        @Accent(SKY)
        @RegisterLanguage("Turbine power: %d%%")
        private static final String METAITEM_TOOL_ROTOR_POWER = "metaitem.tool.tooltip.rotor.power";
    }

    @DataGenScanned
    private static final class ResearchMedia {

        @RegisterLanguage(POINT + "Store research data from a §bresearch station")
        private static final String DATA_ORB = "item.gtceu.data_orb.tooltip",
            DATA_MODULE = "item.gtceu.data_module.tooltip";

        @RegisterLanguage(POINT + "Record scanner data or copy settings between machines")
        private static final String DATA_STICK = "item.gtceu.data_stick.tooltip";
    }

    @DataGenScanned
    private static final class Materials {

        @RegisterLanguage(POINT + "Seal a crate to move it with its contents §8· §cCannot repair machines")
        private static final String BASIC_TAPE = "item.gtceu.basic_tape.tooltip";

        @RegisterLanguage(POINT + "Emits long-wave §dultraviolet light")
        private static final String BLACKLIGHT = "item.gtceu.blacklight.tooltip";

        @RegisterLanguage(POINT + "Fill with colored paint to make a spray can")
        private static final String EMPTY_SPRAY_CAN = "item.gtceu.empty_spray_can.tooltip";

        @RegisterLanguage(POINT + "Use heat-resistant bricks to build a §fprimitive blast furnace")
        private static final String FIREBRICK = "item.gtceu.firebrick.tooltip";

        @RegisterLanguage(POINT + "Apply §fconstruction foam §7to blocks and frames")
        private static final String FOAM_SPRAYER_0 = "item.gtceu.foam_sprayer.tooltip.0";

        @RegisterLanguage(POINT + "Right-click a frame to coat connected frames")
        private static final String FOAM_SPRAYER_1 = "item.gtceu.foam_sprayer.tooltip.1";

        @RegisterLanguage(POINT + "Dye the foam to change its color")
        private static final String FOAM_SPRAYER_2 = "item.gtceu.foam_sprayer.tooltip.2";

        @RegisterLanguage(POINT + "Used in explosive crafting recipes")
        private static final String GELLED_TOLUENE = "item.gtceu.gelled_toluene.tooltip";

        @RegisterLanguage(POINT + "Never loses durability")
        private static final String NEUTRON_REFLECTOR = "item.gtceu.neutron_reflector.tooltip";

        @RegisterLanguage(POINT + "§eShift + right-click §7a controller to build the multiblock")
        private static final String TERMINAL = "item.gtceu.terminal.tooltip";

        @RegisterLanguage(POINT + "Install in the §frotor holder §7of a large turbine")
        private static final String TURBINE_ROTOR = "item.gtceu.turbine_rotor.tooltip";

        @RegisterLanguage(POINT + "Harvest charcoal from the cooled charcoal pile")
        private static final String TILE_GTCEU_BRITTLE_CHARCOAL_0 = "tile.gtceu.brittle_charcoal.tooltip.0";

        @Accent(PEACH)
        @RegisterLanguage("Charcoal per block: 1–3")
        private static final String TILE_GTCEU_BRITTLE_CHARCOAL_1 = "tile.gtceu.brittle_charcoal.tooltip.1";
    }

    @DataGenScanned
    private static final class Molds {

        @RegisterLanguage(POINT + "Shape the blank into a §fcasting mold §7or §fextruder mold")
        private static final String EMPTY_MOLD = "item.gtceu.empty_mold.tooltip";

        @RegisterLanguage(POINT + "Rename the mold on an §fanvil§7, then use a §fforming press §7to name items")
        private static final String NAME_CASTING_MOLD = "item.gtceu.name_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fanvils §7in a fluid solidifier")
        private static final String ANVIL_CASTING_MOLD = "item.gtceu.anvil_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §faxe heads §7in an extruder")
        private static final String AXE_EXTRUDER_MOLD = "item.gtceu.axe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fballs §7in a fluid solidifier")
        private static final String BALL_CASTING_MOLD = "item.gtceu.ball_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fblocks §7in a fluid solidifier")
        private static final String BLOCK_CASTING_MOLD = "item.gtceu.block_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fblocks §7in an extruder")
        private static final String BLOCK_EXTRUDER_MOLD = "item.gtceu.block_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fbolts §7in an extruder")
        private static final String BOLT_EXTRUDER_MOLD = "item.gtceu.bolt_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fbottles §7in a fluid solidifier")
        private static final String BOTTLE_CASTING_MOLD = "item.gtceu.bottle_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fbottles §7in an extruder")
        private static final String BOTTLE_EXTRUDER_MOLD = "item.gtceu.bottle_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fitem casings §7in a fluid solidifier")
        private static final String CASING_CASTING_MOLD = "item.gtceu.casing_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fitem casings §7in an extruder")
        private static final String CASING_EXTRUDER_MOLD = "item.gtceu.casing_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fcells §7in an extruder")
        private static final String CELL_EXTRUDER_MOLD = "item.gtceu.cell_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fcylinders §7in a fluid solidifier")
        private static final String CYLINDER_CASTING_MOLD = "item.gtceu.cylinder_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §ffile heads §7in an extruder")
        private static final String FILE_EXTRUDER_MOLD = "item.gtceu.file_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fnon-metal foils §7in an extruder")
        private static final String FOIL_EXTRUDER_MOLD = "item.gtceu.foil_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fgears §7in a fluid solidifier")
        private static final String GEAR_CASTING_MOLD = "item.gtceu.gear_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fgears §7in an extruder")
        private static final String GEAR_EXTRUDER_MOLD = "item.gtceu.gear_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fhammer heads §7in an extruder")
        private static final String HAMMER_EXTRUDER_MOLD = "item.gtceu.hammer_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fhoe heads §7in an extruder")
        private static final String HOE_EXTRUDER_MOLD = "item.gtceu.hoe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fhuge pipes §7in a fluid solidifier")
        private static final String HUGE_PIPE_CASTING_MOLD = "item.gtceu.huge_pipe_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fhuge pipes §7in an extruder")
        private static final String HUGE_PIPE_EXTRUDER_MOLD = "item.gtceu.huge_pipe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fingots §7in a fluid solidifier")
        private static final String INGOT_CASTING_MOLD = "item.gtceu.ingot_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §flarge pipes §7in a fluid solidifier")
        private static final String LARGE_PIPE_CASTING_MOLD = "item.gtceu.large_pipe_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §flarge pipes §7in an extruder")
        private static final String LARGE_PIPE_EXTRUDER_MOLD = "item.gtceu.large_pipe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §flong rods §7in an extruder")
        private static final String LONG_ROD_EXTRUDER_MOLD = "item.gtceu.long_rod_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fnormal pipes §7in a fluid solidifier")
        private static final String NORMAL_PIPE_CASTING_MOLD = "item.gtceu.normal_pipe_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fnormal pipes §7in an extruder")
        private static final String NORMAL_PIPE_EXTRUDER_MOLD = "item.gtceu.normal_pipe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fnuggets §7in a fluid solidifier")
        private static final String NUGGET_CASTING_MOLD = "item.gtceu.nugget_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fpickaxe heads §7in an extruder")
        private static final String PICKAXE_EXTRUDER_MOLD = "item.gtceu.pickaxe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fplates §7in a fluid solidifier")
        private static final String PLATE_CASTING_MOLD = "item.gtceu.plate_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fplates §7in an extruder")
        private static final String PLATE_EXTRUDER_MOLD = "item.gtceu.plate_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §frings §7in an extruder")
        private static final String RING_EXTRUDER_MOLD = "item.gtceu.ring_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §frods §7in an extruder")
        private static final String ROD_EXTRUDER_MOLD = "item.gtceu.rod_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §frotors §7in a fluid solidifier")
        private static final String ROTOR_CASTING_MOLD = "item.gtceu.rotor_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §frotors §7in an extruder")
        private static final String ROTOR_EXTRUDER_MOLD = "item.gtceu.rotor_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fsaw blades §7in an extruder")
        private static final String SAW_EXTRUDER_MOLD = "item.gtceu.saw_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fshovel heads §7in an extruder")
        private static final String SHOVEL_EXTRUDER_MOLD = "item.gtceu.shovel_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fsmall gears §7in a fluid solidifier")
        private static final String SMALL_GEAR_CASTING_MOLD = "item.gtceu.small_gear_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fsmall gears §7in an extruder")
        private static final String SMALL_GEAR_EXTRUDER_MOLD = "item.gtceu.small_gear_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §fsmall pipes §7in a fluid solidifier")
        private static final String SMALL_PIPE_CASTING_MOLD = "item.gtceu.small_pipe_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fsmall pipes §7in an extruder")
        private static final String SMALL_PIPE_EXTRUDER_MOLD = "item.gtceu.small_pipe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fsword blades §7in an extruder")
        private static final String SWORD_EXTRUDER_MOLD = "item.gtceu.sword_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Cast §ftiny pipes §7in a fluid solidifier")
        private static final String TINY_PIPE_CASTING_MOLD = "item.gtceu.tiny_pipe_casting_mold.tooltip";

        @RegisterLanguage(POINT + "Form §ftiny pipes §7in an extruder")
        private static final String TINY_PIPE_EXTRUDER_MOLD = "item.gtceu.tiny_pipe_extruder_mold.tooltip";

        @RegisterLanguage(POINT + "Form §fwire §7in an extruder")
        private static final String WIRE_EXTRUDER_MOLD = "item.gtceu.wire_extruder_mold.tooltip";
    }

    @DataGenScanned
    private static final class Scanners {

        @Accent(MINT)
        @RegisterLanguage("Magnetic field: On")
        private static final String BEHAVIOR_ITEM_MAGNET_ENABLED = "behavior.item_magnet.enabled";

        @Accent(TEAL)
        @RegisterLanguage("Display mode: %s")
        private static final String BEHAVIOR_PORTABLE_SCANNER_MODE_CAPTION = "behavior.portable_scanner.mode.caption";

        @Accent(TEAL)
        @RegisterLanguage("Scan modes")
        private static final String BEHAVIOR_PROSPECTOR_MODES = "behavior.prospector.tooltip.modes";

        @Accent(TEAL)
        @RegisterLanguage("Scan radius: %s chunks")
        private static final String BEHAVIOR_PROSPECTOR_RADIUS = "behavior.prospector.tooltip.radius";

        @RegisterLanguage(POINT + "§eRight-click §7to switch modes")
        private static final String BEHAVIOR_TOGGLE_ENERGY_CONSUMER = "behavior.toggle_energy_consumer.tooltip";

        @RegisterLanguage(POINT + "§eShift + right-click §7to switch modes")
        private static final String METAITEM_BEHAVIOR_MODE_SWITCH = "metaitem.behavior.mode_switch.tooltip";
    }

    @DataGenScanned
    private static final class Supplies {

        @RegisterLanguage(POINT + "Fuel with §fbutane §7or §fpropane")
        private static final String BEHAVIOUR_LIGHTER_FLUID = "behaviour.lighter.fluid.tooltip";

        @RegisterLanguage(POINT + "Right-click to ignite a block")
        private static final String BEHAVIOUR_LIGHTER_DESCRIPTION = "behaviour.lighter.tooltip.description";

        @RegisterLanguage(POINT + "§eShift + right-click §7to open or close")
        private static final String BEHAVIOUR_LIGHTER_USAGE = "behaviour.lighter.tooltip.usage";

        @Accent(MINT)
        @RegisterLanguage("Uses left: %d")
        private static final String BEHAVIOUR_LIGHTER_USES = "behaviour.lighter.uses",
            BEHAVIOUR_PAINTSPRAY_USES = "behaviour.paintspray.uses";

        @RegisterLanguage(POINT + "Remove paint from a block")
        private static final String BEHAVIOUR_PAINTSPRAY_SOLVENT = "behaviour.paintspray.solvent.tooltip";

        @RegisterLanguage(POINT + "Right-click a water cauldron to wash the crushed ore")
        private static final String METAITEM_CRUSHED_PURIFY = "metaitem.crushed.tooltip.purify";

        @RegisterLanguage(POINT + "Right-click a water cauldron to purify the dust")
        private static final String METAITEM_DUST_PURIFY = "metaitem.dust.tooltip.purify";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Black")
        private static final String BEHAVIOUR_PAINTSPRAY_BLACK = "behaviour.paintspray.black.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Blue")
        private static final String BEHAVIOUR_PAINTSPRAY_BLUE = "behaviour.paintspray.blue.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Brown")
        private static final String BEHAVIOUR_PAINTSPRAY_BROWN = "behaviour.paintspray.brown.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Cyan")
        private static final String BEHAVIOUR_PAINTSPRAY_CYAN = "behaviour.paintspray.cyan.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Gray")
        private static final String BEHAVIOUR_PAINTSPRAY_GRAY = "behaviour.paintspray.gray.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Green")
        private static final String BEHAVIOUR_PAINTSPRAY_GREEN = "behaviour.paintspray.green.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Light Blue")
        private static final String BEHAVIOUR_PAINTSPRAY_LIGHT_BLUE = "behaviour.paintspray.light_blue.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Light Gray")
        private static final String BEHAVIOUR_PAINTSPRAY_LIGHT_GRAY = "behaviour.paintspray.light_gray.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Lime")
        private static final String BEHAVIOUR_PAINTSPRAY_LIME = "behaviour.paintspray.lime.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Magenta")
        private static final String BEHAVIOUR_PAINTSPRAY_MAGENTA = "behaviour.paintspray.magenta.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Orange")
        private static final String BEHAVIOUR_PAINTSPRAY_ORANGE = "behaviour.paintspray.orange.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Pink")
        private static final String BEHAVIOUR_PAINTSPRAY_PINK = "behaviour.paintspray.pink.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Purple")
        private static final String BEHAVIOUR_PAINTSPRAY_PURPLE = "behaviour.paintspray.purple.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Red")
        private static final String BEHAVIOUR_PAINTSPRAY_RED = "behaviour.paintspray.red.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: White")
        private static final String BEHAVIOUR_PAINTSPRAY_WHITE = "behaviour.paintspray.white.tooltip";

        @Accent(TEAL)
        @RegisterLanguage("Paint color: Yellow")
        private static final String BEHAVIOUR_PAINTSPRAY_YELLOW = "behaviour.paintspray.yellow.tooltip";
    }

    @DataGenScanned
    private static final class MemoryCards {

        @RegisterLanguage(
            POINT + "§eShift + right-click §7a machine or pipe to copy settings, or another block to clear"
        )
        private static final String BEHAVIOUR_MEMORY_CARD_COPY = "behaviour.memory_card.tooltip.copy";

        @Accent(PEACH)
        @RegisterLanguage("Items required to apply settings")
        private static final String BEHAVIOUR_MEMORY_CARD_ITEMS_TO_PASTE = "behaviour.memory_card.tooltip.items_to_paste";

        @RegisterLanguage(POINT + "§eRight-click §7to apply the stored settings")
        private static final String BEHAVIOUR_MEMORY_CARD_PASTE = "behaviour.memory_card.tooltip.paste";

        @RegisterLanguage(POINT + "Hold §eShift §7to inspect stored settings")
        private static final String BEHAVIOUR_MEMORY_CARD_VIEW_STORED = "behaviour.memory_card.tooltip.view_stored";

        @Accent(TEAL)
        @RegisterLanguage("Copied from: %s")
        private static final String BEHAVIOUR_MEMORY_CARD_COPY_TARGET = "behaviour.memory_card.copy_target";

        @RegisterLanguage("§aInput enabled")
        private static final String BEHAVIOUR_SETTING_ALLOW_INPUT = "behaviour.setting.tooltip.allow_input";

        @RegisterLanguage("§aAuto-output")
        private static final String BEHAVIOUR_SETTING_AUTO_OUTPUT = "behaviour.setting.tooltip.auto_output";

        @RegisterLanguage("§aAuto-output and input")
        private static final String BEHAVIOUR_SETTING_AUTO_OUTPUT_ALLOW_INPUT = "behaviour.setting.tooltip.auto_output_allow_input";

        @Accent(TEAL)
        @RegisterLanguage("Circuit number: ")
        private static final String BEHAVIOUR_SETTING_CIRCUIT_CONFIG = "behaviour.setting.tooltip.circuit_config";

        @Accent(SKY)
        @RegisterLanguage("Fluid output: %1$s (%2$s)")
        private static final String BEHAVIOUR_SETTING_FLUID_IO = "behaviour.setting.tooltip.fluid_io";

        @Accent(PEACH)
        @RegisterLanguage("Item output: %1$s (%2$s)")
        private static final String BEHAVIOUR_SETTING_ITEM_IO = "behaviour.setting.tooltip.item_io";

        @Accent(TEAL)
        @RegisterLanguage("Muffling: %s")
        private static final String BEHAVIOUR_SETTING_MUFFLED = "behaviour.setting.tooltip.muffled";

        @Accent(ROSE)
        @RegisterLanguage("Blocked pipe faces: %s")
        private static final String BEHAVIOUR_SETTING_PIPE_BLOCKED_CONNECTIONS = "behaviour.setting.tooltip.pipe_blocked_connections";

        @Accent(MINT)
        @RegisterLanguage("Connected pipe faces: %s")
        private static final String BEHAVIOUR_SETTING_PIPE_CONNECTIONS = "behaviour.setting.tooltip.pipe_connections";
    }

    @DataGenScanned
    private static final class Blocks {

        @RegisterLanguage(POINT + "§eSneak §7to collect the block, mining normally starts the countdown")
        private static final String BLOCK_EXPLOSIVE_BREAKING_TOOLTIP = "block.gtceu.explosive.breaking_tooltip";

        @RegisterLanguage(POINT + "Ignores redstone signals")
        private static final String BLOCK_EXPLOSIVE_LIGHTING_TOOLTIP = "block.gtceu.explosive.lighting_tooltip";

        @RegisterLanguage(POINT + "Larger blast area than TNT, with all broken blocks dropped as items")
        private static final String BLOCK_ITNT_DROPS_TOOLTIP = "block.gtceu.itnt.drops_tooltip";

        @RegisterLanguage(POINT + "Slightly larger blast area than TNT, with all broken blocks dropped as items")
        private static final String BLOCK_POWDERBARREL_DROPS_TOOLTIP = "block.gtceu.powderbarrel.drops_tooltip";

        @Accent(ROSE)
        @RegisterLanguage("Redstone control: Inverted")
        private static final String BLOCK_LAMP_INVERTED = "block.gtceu.lamp.tooltip.inverted";

        @Accent(TEAL)
        @RegisterLanguage("Bloom: ✘")
        private static final String BLOCK_LAMP_NO_BLOOM = "block.gtceu.lamp.tooltip.no_bloom";

        @Accent(SAND)
        @RegisterLanguage("Light emission: ✘")
        private static final String BLOCK_LAMP_NO_LIGHT = "block.gtceu.lamp.tooltip.no_light";

        @RegisterLanguage(POINT + "Fill unused capacitor positions in a power substation")
        private static final String BLOCK_SUBSTATION_CAPACITOR_EMPTY = "block.gtceu.substation_capacitor.tooltip_empty";

        @Accent(ROSE)
        @RegisterLanguage("Storage capacity: %d EU")
        private static final String BLOCK_SUBSTATION_CAPACITOR_FILLED = "block.gtceu.substation_capacitor.tooltip_filled";
    }

    @DataGenScanned
    private static final class HeatingCoils {

        @RegisterLanguage(POINT + "Hold §eShift §7to see coil bonuses by machine")
        private static final String BLOCK_WIRE_COIL_EXTENDED_INFO = "block.gtceu.wire_coil.tooltip_extended_info";

        @Accent(ROSE)
        @RegisterLanguage("Base temperature: %d K")
        private static final String BLOCK_WIRE_COIL_HEAT = "block.gtceu.wire_coil.tooltip_heat";

        @Accent(PEACH)
        @RegisterLanguage("Multi smelter")
        private static final String BLOCK_WIRE_COIL_SMELTER = "block.gtceu.wire_coil.tooltip_smelter";

        @RegisterLanguage(DETAIL + "Max parallel: §f%s")
        private static final String BLOCK_WIRE_COIL_PARALLEL_SMELTER = "block.gtceu.wire_coil.tooltip_parallel_smelter";

        @RegisterLanguage(DETAIL + "Reference power: §f%s EU/t")
        private static final String BLOCK_WIRE_COIL_ENERGY_SMELTER = "block.gtceu.wire_coil.tooltip_energy_smelter";

        @Accent(SAND)
        @RegisterLanguage("Pyrolyse oven")
        private static final String BLOCK_WIRE_COIL_PYRO = "block.gtceu.wire_coil.tooltip_pyro";

        @RegisterLanguage(DETAIL + "Processing speed: §f%s%%")
        private static final String BLOCK_WIRE_COIL_SPEED_PYRO = "block.gtceu.wire_coil.tooltip_speed_pyro";

        @Accent(TEAL)
        @RegisterLanguage("Cracking unit")
        private static final String BLOCK_WIRE_COIL_CRACKING = "block.gtceu.wire_coil.tooltip_cracking";

        @RegisterLanguage(DETAIL + "Power draw: §f%s%% §7of base power")
        private static final String BLOCK_WIRE_COIL_ENERGY_CRACKING = "block.gtceu.wire_coil.tooltip_energy_cracking";
    }

    @DataGenScanned
    private static final class CablesAndPipes {

        @Accent(SAND)
        @RegisterLanguage("Max current: %d A")
        private static final String CABLE_AMPERAGE = "gtceu.cable.amperage";

        @Accent(ROSE)
        @RegisterLanguage("Loss per block: %d EU per amp")
        private static final String CABLE_LOSS_PER_BLOCK = "gtceu.cable.loss_per_block";

        @Accent(MAUVE)
        @RegisterLanguage("Superconductor: %s")
        private static final String CABLE_SUPERCONDUCTOR = "gtceu.cable.superconductor";

        @Accent(MINT)
        @RegisterLanguage("Max voltage: %1$s EU/t (%2$s)")
        private static final String CABLE_VOLTAGE = "gtceu.cable.voltage";

        @Accent(TEAL)
        @RegisterLanguage("Air transfer rate: %s")
        private static final String DUCT_PIPE_TRANSFER_RATE = "gtceu.duct_pipe.transfer_rate";

        @Accent(SKY)
        @RegisterLanguage("Routing priority: %d")
        private static final String ITEM_PIPE_PRIORITY = "gtceu.item_pipe.priority";

        @RegisterLanguage(POINT + "Can carry §6acidic fluids")
        private static final String FLUID_PIPE_ACID_PROOF = "gtceu.fluid_pipe.acid_proof";

        @Accent(SKY)
        @RegisterLanguage("Pipe capacity: %d mB")
        private static final String FLUID_PIPE_CAPACITY = "gtceu.fluid_pipe.capacity";

        @Accent(SAND)
        @RegisterLanguage("Independent channels: %d")
        private static final String FLUID_PIPE_CHANNELS = "gtceu.fluid_pipe.channels";

        @RegisterLanguage(POINT + "Can carry §bcryogenic fluids")
        private static final String FLUID_PIPE_CRYO_PROOF = "gtceu.fluid_pipe.cryo_proof";

        @RegisterLanguage(POINT + "Can carry §agases §7without leaks")
        private static final String FLUID_PIPE_GAS_PROOF = "gtceu.fluid_pipe.gas_proof";

        @Accent(ROSE)
        @RegisterLanguage("Max temperature: %s")
        private static final String FLUID_PIPE_MAX_TEMPERATURE = "gtceu.fluid_pipe.max_temperature";

        @Accent(ROSE)
        @RegisterLanguage("May leak gases")
        private static final String FLUID_PIPE_NOT_GAS_PROOF = "gtceu.fluid_pipe.not_gas_proof";

        @RegisterLanguage(POINT + "Can carry §dplasma")
        private static final String FLUID_PIPE_PLASMA_PROOF = "gtceu.fluid_pipe.plasma_proof";

        @RegisterLanguage(POINT + "Transmit power §awithout loss§7 along a straight line")
        private static final String BLOCK_NORMAL_LASER_PIPE = "block.gtceu.normal_laser_pipe.tooltip";

        @RegisterLanguage(POINT + "Transmit §bcomputation §7or §eresearch data")
        private static final String BLOCK_NORMAL_OPTICAL_PIPE = "block.gtceu.normal_optical_pipe.tooltip";
    }

    @DataGenScanned
    private static final class ToolActions {

        @RegisterLanguage(POINT + "Hold §eShift §7to see which tools to use")
        private static final String TOOL_ACTION_SHOW_TOOLTIPS = "gtceu.tool_action.show_tooltips";

        @RegisterLanguage(POINT + "Hold §eShift §7to see supported fluid types")
        private static final String FLUID_PIPE_HOLD_SHIFT = "gtceu.tooltip.fluid_pipe_hold_shift";

        @RegisterLanguage(POINT + "Hold §eCtrl §7for details")
        private static final String HOLD_CTRL = "gtceu.tooltip.hold_ctrl";

        @RegisterLanguage(POINT + "Hold §eShift §7for details")
        private static final String HOLD_SHIFT = "gtceu.tooltip.hold_shift";

        @RegisterLanguage(POINT + "Hold §eShift §7for fluid limits and tool controls")
        private static final String TOOL_FLUID_HOLD_SHIFT = "gtceu.tooltip.tool_fluid_hold_shift";

        @RegisterLanguage(POINT + "Use a §fcrowbar §7to remove covers")
        private static final String TOOL_ACTION_CROWBAR = "gtceu.tool_action.crowbar";

        @RegisterLanguage(POINT + "Use a §fhard hammer §7to mute the machine")
        private static final String TOOL_ACTION_HAMMER = "gtceu.tool_action.hammer";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to configure covers")
        private static final String TOOL_ACTION_SCREWDRIVER_ACCESS_COVERS = "gtceu.tool_action.screwdriver.access_covers";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to toggle automatic stack merging")
        private static final String TOOL_ACTION_SCREWDRIVER_AUTO_COLLAPSE = "gtceu.tool_action.screwdriver.auto_collapse";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to toggle auto-output")
        private static final String TOOL_ACTION_SCREWDRIVER_AUTO_OUTPUT = "gtceu.tool_action.screwdriver.auto_output";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to allow input on the output face or configure covers")
        private static final String TOOL_ACTION_SCREWDRIVER_AUTO_OUTPUT_COVERS = "gtceu.tool_action.screwdriver.auto_output_covers";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to switch modes")
        private static final String TOOL_ACTION_SCREWDRIVER_TOGGLE_MODE = "gtceu.tool_action.screwdriver.toggle_mode";

        @RegisterLanguage(POINT + "Use a §fscrewdriver §7to switch modes or configure covers")
        private static final String TOOL_ACTION_SCREWDRIVER_TOGGLE_MODE_COVERS = "gtceu.tool_action.screwdriver.toggle_mode_covers";

        @RegisterLanguage(POINT + "Use a §fsoft mallet §7to start or stop the machine")
        private static final String TOOL_ACTION_SOFT_MALLET_RESET = "gtceu.tool_action.soft_mallet.reset";

        @RegisterLanguage(POINT + "Use a §fsoft mallet §7to switch modes")
        private static final String TOOL_ACTION_SOFT_MALLET_TOGGLE_MODE = "gtceu.tool_action.soft_mallet.toggle_mode";

        @RegisterLanguage(POINT + "Use §fduct tape §7to fix maintenance problems")
        private static final String TOOL_ACTION_TAPE = "gtceu.tool_action.tape";

        @RegisterLanguage(POINT + "Use §fwire cutters §7to connect or disconnect cables")
        private static final String TOOL_ACTION_WIRE_CUTTER_CONNECT = "gtceu.tool_action.wire_cutter.connect";

        @RegisterLanguage(POINT + "Use a §fwrench §7to toggle connections, §esneak §7to block input")
        private static final String TOOL_ACTION_WRENCH_CONNECT = "gtceu.tool_action.wrench.connect";

        @RegisterLanguage(POINT + "Use a §fwrench §7to change the facing")
        private static final String TOOL_ACTION_WRENCH_SET_FACING = "gtceu.tool_action.wrench.set_facing";
    }

    @DataGenScanned
    private static final class Fluids {

        @RegisterLanguage(POINT + "Requires metal freezing")
        private static final String FLUID_REQUIRES_METAL_FREEZING = "gtceu.fluid.requires_metal_freezing";

        @Accent(MINT)
        @RegisterLanguage("State: Gas")
        private static final String FLUID_STATE_GAS = "gtceu.fluid.state_gas";

        @Accent(MINT)
        @RegisterLanguage("State: Liquid")
        private static final String FLUID_STATE_LIQUID = "gtceu.fluid.state_liquid";

        @Accent(MINT)
        @RegisterLanguage("State: Plasma")
        private static final String FLUID_STATE_PLASMA = "gtceu.fluid.state_plasma";

        @Accent(ROSE)
        @RegisterLanguage("Temperature: %s")
        private static final String FLUID_TEMPERATURE = "gtceu.fluid.temperature";

        @Accent(TEAL)
        @RegisterLanguage("Cryogenic fluid")
        private static final String FLUID_TEMPERATURE_CRYOGENIC = "gtceu.fluid.temperature.cryogenic";

        @Accent(PEACH)
        @RegisterLanguage("Acidic fluid")
        private static final String FLUID_TYPE_ACID = "gtceu.fluid.type_acid.tooltip";

        @Accent(SKY)
        @RegisterLanguage("Contents: %1$s / %2$s L · %3$s")
        private static final String METAITEM_GENERIC_FLUID_CONTAINER = "metaitem.generic.fluid_container.tooltip";

        @Accent(SKY)
        @RegisterLanguage("Contents: %1$s / %2$s mB · %3$s")
        private static final String MODULE_GTCEU_FLUID_STORAGE_CURRENT_STORED = "module.gtceu.fluid_storage.current_stored";
    }

    @DataGenScanned
    private static final class Bindings {

        @RegisterLanguage(POINT + "Requires")
        private static final String CREATIVE_TOOLTIP_1 = "gtceu.creative_tooltip.1";

        @RegisterLanguage(" Creative Mode")
        private static final String CREATIVE_TOOLTIP_2 = "gtceu.creative_tooltip.2";

        @RegisterLanguage("§7 to operate")
        private static final String CREATIVE_TOOLTIP_3 = "gtceu.creative_tooltip.3";

        @RegisterLanguage(POINT + "Transfer §6items §7wirelessly over a shared §dEnder frequency")
        private static final String ENDER_ITEM_LINK_COVER = "gtceu.ender_item_link_cover.tooltip",
            ITEM_ENDER_ITEM_LINK_COVER = "item.gtceu.ender_item_link_cover.tooltip";

        @RegisterLanguage(POINT + "Transmit §credstone signals §7over a shared §dEnder frequency")
        private static final String ENDER_REDSTONE_LINK_COVER = "gtceu.ender_redstone_link_cover.tooltip",
            ITEM_ENDER_REDSTONE_LINK_COVER = "item.gtceu.ender_redstone_link_cover.tooltip";

        @RegisterLanguage(POINT + "Stores a computer monitor cover configuration")
        private static final String COMPUTER_MONITOR_CONFIG = "gtceu.tooltip.computer_monitor_config";

        @Accent(TEAL)
        @RegisterLanguage("Stored data: %s")
        private static final String COMPUTER_MONITOR_DATA = "gtceu.tooltip.computer_monitor_data";

        @Accent(TEAL)
        @RegisterLanguage("Created at overworld tick: %d")
        private static final String CREATION_TICK = "gtceu.tooltip.creation_tick";

        @Accent(SAND)
        @RegisterLanguage("Bound player: %s")
        private static final String PLAYER_BIND = "gtceu.tooltip.player_bind";

        @Accent(TEAL)
        @RegisterLanguage("Pattern buffer: %1$s, %2$s, %3$s")
        private static final String PROXY_BIND = "gtceu.tooltip.proxy_bind";

        @Accent(TEAL)
        @RegisterLanguage("Transmitter: %1$s, %2$s, %3$s · %4$s · %5$s")
        private static final String WIRELESS_TRANSMITTER_BIND = "gtceu.tooltip.wireless_transmitter_bind";

        @RegisterLanguage(
            POINT +
                "Write directly on the clipboard, §eright-click §7a wall to place it and §eShift + right-click §7to remove it"
        )
        private static final String METAITEM_CLIPBOARD = "metaitem.clipboard.tooltip";

        @RegisterLanguage(POINT + "Connect the covered machine to a §fcentral monitor §7through power cables")
        private static final String METAITEM_COVER_DIGITAL = "metaitem.cover.digital.tooltip";

        @RegisterLanguage(POINT + "Link the covered machine wirelessly to a §fcentral monitor")
        private static final String METAITEM_COVER_DIGITAL_WIRELESS_0 = "metaitem.cover.digital.wireless.tooltip.0";

        @RegisterLanguage(POINT + "§eRight-click §7the central monitor to bind")
        private static final String METAITEM_COVER_DIGITAL_WIRELESS_1 = "metaitem.cover.digital.wireless.tooltip.1";

        @RegisterLanguage(POINT + "§eShift + right-click §7to remove the link")
        private static final String METAITEM_COVER_DIGITAL_WIRELESS_2 = "metaitem.cover.digital.wireless.tooltip.2";

        @Accent(MINT)
        @RegisterLanguage("Linked to: %s")
        private static final String METAITEM_COVER_DIGITAL_WIRELESS_3 = "metaitem.cover.digital.wireless.tooltip.3";

        @RegisterLanguage(POINT + "Set the screen to §fproxy mode")
        private static final String METAITEM_PLUGIN_PROXY_S_1 = "metaitem.plugin.proxy.tooltips.1";

        @RegisterLanguage(POINT + "Install on a screen to add functions")
        private static final String METAITEM_PLUGIN_S_1 = "metaitem.plugin.tooltips.1";

        @Accent(TEAL)
        @RegisterLanguage("Creative mode")
        private static final String METAITEM_TERMINAL_CREATIVE = "metaitem.terminal.tooltip.creative";

        @Accent(MINT)
        @RegisterLanguage("Hardware: %d")
        private static final String METAITEM_TERMINAL_HARDWARE = "metaitem.terminal.tooltip.hardware";
    }

    @DataGenScanned
    private static final class Consumables {

        @Accent(PEACH)
        @RegisterLanguage("Effects on consumption")
        private static final String POTION_HEADER = "gtceu.tooltip.potion.header";

        @RegisterLanguage(DETAIL + "§f%s %s §7· §f%s §7ticks · §f%s%% §7chance")
        private static final String POTION_EACH = "gtceu.tooltip.potion.each";

        @Accent(SAND)
        @RegisterLanguage("Time until spoilage: %s")
        private static final String SPOIL_TIME_REMAINING = "gtceu.tooltip.spoil_time_remaining";

        @Accent(TEAL)
        @RegisterLanguage("Shelf life: %s")
        private static final String SPOIL_TIME_TOTAL = "gtceu.tooltip.spoil_time_total";

        @Accent(PEACH)
        @RegisterLanguage("Spoils into: %s")
        private static final String SPOILS_INTO = "gtceu.tooltip.spoils_into";
    }

    @DataGenScanned
    private static final class ModularArmor {

        @RegisterLanguage(POINT + "Press §e[%s] §7to configure equipped armor")
        private static final String GTCEU_CONFIGURE_MODULAR_ARMOR = "tooltip.gtceu.configure_modular_armor";

        @Accent(TEAL)
        @RegisterLanguage("Max module tier: %s")
        private static final String GUI_GTCEU_MAX_MODULE_TIER = "gui.gtceu.max_module_tier";

        @Accent(PEACH)
        @RegisterLanguage("Module slots")
        private static final String GUI_GTCEU_MODULE_SLOTS = "gui.gtceu.module_slots";

        @Accent(LILAC)
        @RegisterLanguage("Netherite plating: +2 module slots")
        private static final String GTCEU_NETHERITE_PLATED = "tooltip.gtceu.netherite_plated";

        @Accent(MINT)
        @RegisterLanguage("Built-in traits")
        private static final String GTCEU_ARMOR_BUILT_IN_TRAITS = "tooltip.gtceu.armor.built_in_traits";

        @RegisterLanguage("Reduce damage from hot ingots by §a%s%%")
        private static final String GTCEU_ARMOR_TRAIT_HEAT_PROTECTION = "tooltip.gtceu.armor.trait.heat_protection";

        @RegisterLanguage(POINT + "Extinguish flames on the wearer")
        private static final String METAARMOR_BURNING = "metaarmor.tooltip.burning";

        @RegisterLanguage(POINT + "Prevent freezing")
        private static final String METAARMOR_FREEZING = "metaarmor.tooltip.freezing";

        @RegisterLanguage(POINT + "Remove harmful status effects")
        private static final String METAARMOR_POTIONS = "metaarmor.tooltip.potions";
    }

    @DataGenScanned
    private static final class Hazards {

        @Accent(ROSE)
        @RegisterLanguage("Hazardous material · Hold Shift for details")
        private static final String GTCEU_MEDICAL_CONDITION_DESCRIPTION = "tooltip.gtceu.medical_condition.description";

        @Accent(ROSE)
        @RegisterLanguage("Hazard")
        private static final String GTCEU_MEDICAL_CONDITION_DESCRIPTION_SHIFT = "tooltip.gtceu.medical_condition.description_shift";

        @Accent(PEACH)
        @RegisterLanguage("Exposure route")
        private static final String GTCEU_HAZARD_TRIGGER = "tooltip.gtceu.hazard_trigger";

        @Accent(MINT)
        @RegisterLanguage("Protection against")
        private static final String GTCEU_HAZARD_TRIGGER_PROTECTION = "tooltip.gtceu.hazard_trigger.protection";

        @Accent(MINT)
        @RegisterLanguage("Antidote · Hold Shift for details")
        private static final String GTCEU_ANTIDOTE_DESCRIPTION = "tooltip.gtceu.antidote.description";

        @Accent(MINT)
        @RegisterLanguage("Treats")
        private static final String GTCEU_ANTIDOTE_DESCRIPTION_SHIFT = "tooltip.gtceu.antidote.description_shift";

        @RegisterLanguage(POINT + "Reduce the buildup of these conditions by §a%s%%")
        private static final String GTCEU_ANTIDOTE_DESCRIPTION_EFFECT_REMOVED = "tooltip.gtceu.antidote.description.effect_removed";

        @RegisterLanguage(POINT + "Clear all buildup of these conditions")
        private static final String GTCEU_ANTIDOTE_DESCRIPTION_EFFECT_REMOVED_ALL = "tooltip.gtceu.antidote.description.effect_removed.all";
    }
}
