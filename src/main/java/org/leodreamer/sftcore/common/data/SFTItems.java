package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.registry.SFTItemBuilder;
import org.leodreamer.sftcore.common.cover.*;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.item.*;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternBehavior;
import org.leodreamer.sftcore.integration.Integrations;
import org.leodreamer.sftcore.integration.ae2.item.SuperUpgradeCardBehavior;
import org.leodreamer.sftcore.integration.create.SequencedAssemblyProgress;
import org.leodreamer.sftcore.integration.mek.SuperUpgradeBehavior;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.ItemFluidContainer;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluids;

import appeng.api.stacks.AEFluidKey;
import appeng.items.storage.BasicStorageCell;
import com.glodblock.github.extendedae.common.items.ItemInfinityCell;
import com.tterrag.registrate.util.entry.ItemEntry;
import mekanism.api.Upgrade;

import java.util.Arrays;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.cover.WirelessTransferCover.TRANSFER_FLUID;
import static org.leodreamer.sftcore.common.cover.WirelessTransferCover.TRANSFER_ITEM;
import static org.leodreamer.sftcore.common.data.ItemUtilities.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@SuppressWarnings("unused")
public final class SFTItems {

    public static final TagKey<Item> PHOTOMASKS = ItemTags.create(SFTCore.id("photomasks"));
    public static final TagKey<Item> CIRCUIT_MASTERS = ItemTags.create(SFTCore.id("circuit_masters"));

    // spotless:off
    public static final ItemEntry<ComponentItem>
        UU_MATTER = general("uu_matter", "UU Matter", SFTTooltipsBuilder.of().textureComeFrom(Integrations.IC2_NAME)),
        INCOMPLETE_UU_MATTER = general("incomplete_uu_matter", "Incomplete UU Matter", SFTTooltipsBuilder.of().textureComeFrom(Integrations.IC2_NAME)),
        SOLAR_WIND_FOIL = general(
            "solar_wind_foil", "Solar Wind Implanted Foil",
            "Sneak-use multilayer insulating gold foil on the orbital landing floor after a crewed flight"
        ),
        PIEZOELECTRIC_FILM = general("piezoelectric_film", "Piezoelectric Film", "Piezoelectric Functional Film"),
        ARAMID_FIBER = general("aramid_fiber", "Aramid Fiber", "High-Strength Synthetic Fiber"),
        VOLTAGE_COIL_UHV = voltageCoil(GTValues.UHV, "Ultra Coil"),
        VOLTAGE_COIL_UEV = voltageCoil(GTValues.UEV, "Unreal Coil"),
        VOLTAGE_COIL_UIV = voltageCoil(GTValues.UIV, "Immense Coil"),
        CATALYST_CARTRIDGE = general("catalyst_cartridge", "Empty Catalyst Cartridge", "Fixed-Bed Catalyst Housing"),
        FLEXIBLE_CIRCUIT_BOARD = general("flexible_circuit_board", "Flexible Circuit Board", "Flexible Board"),
        FLEXIBLE_PRINTED_CIRCUIT_BOARD = general("flexible_printed_circuit_board", "Flexible Printed Circuit Board", "Flexible Circuit Board"),
        FERROELECTRIC_MEMORY = general("ferroelectric_memory", "Ferroelectric Memory Array", "Non-Volatile Memory Array"),
        ORGANIC_SEMICONDUCTOR_WAFER = general("organic_semiconductor_wafer", "Organic Semiconductor Wafer", "Raw Organic Circuit"),
        MOLECULAR_CPU_WAFER = general("molecular_cpu_wafer", "Molecular CPU Wafer", "Raw Molecular CPU"),
        MOLECULAR_CPU_CHIP = general("molecular_cpu_chip", "Molecular CPU Chip", "Molecular Processing Unit"),
        MEMORY_CONTROLLER_WAFER = general("memory_controller_wafer", "Memory Controller Wafer", "Raw Memory Controller"),
        MEMORY_CONTROLLER_CHIP = general("memory_controller_chip", "Memory Controller Chip", "Memory Controller IC"),
        OPTICAL_INTERCONNECT_WAFER = general("optical_interconnect_wafer", "Optical Interconnect Wafer", "Raw Optical Interconnect"),
        OPTICAL_INTERCONNECT_CHIP = general("optical_interconnect_chip", "Optical Interconnect Chip", "Optical Interconnect IC"),
        MOLECULAR_ARRAY_PLATE = general("molecular_array_plate", "Molecular Array Printing Plate", "Reusable Printing Plate"),
        SPINTRONIC_CIRCUIT_BOARD = general("spintronic_circuit_board", "Spintronic Circuit Board", "Magnetic Thin-Film Substrate"),
        SPINTRONIC_PRINTED_CIRCUIT_BOARD = general("spintronic_printed_circuit_board", "Spintronic Printed Circuit Board", "Patterned Spin Channels"),
        SPINTRONIC_CPU_WAFER = general("spintronic_cpu_wafer", "Spintronic CPU Wafer", "Raw Spintronic CPU"),
        SPINTRONIC_CPU_CHIP = general("spintronic_cpu_chip", "Spintronic CPU Chip", "Spintronic Processing Unit"),
        MAGNETIC_TUNNEL_JUNCTION_ARRAY = general("magnetic_tunnel_junction_array", "Magnetic Tunnel Junction Array", "Two magnetic films separated by a thin oxide barrier"),
        PHOTONIC_INTERPOSER = general("photonic_interposer", "Photonic Interposer", "Optical links between chiplets"),
        MICROCHANNEL_COLD_PLATE = general("microchannel_cold_plate", "Microchannel Cold Plate", "Serpentine channels carry heat away"),
        SPINTRONIC_ARRAY_PLATE = general("spintronic_array_plate", "Spintronic Array Printing Plate", "Reusable Printing Plate"),
        CERIA_FILTER_CAKE = general("ceria_filter_cake", "Ceria Filter Cake", "Centrifuge to recover polishing powder"),
        POLISHED_LANTHANUM_GLASS = general("polished_lanthanum_glass", "Polished Lanthanum Glass", "Substrate for interference lithography"),
        GRATING_COUPLER = general("grating_coupler", "Grating Coupler", "Couples light into the waveguide"),
        POLED_LITHIUM_NIOBATE_WAFER = general("poled_lithium_niobate_wafer", "Poled Lithium Niobate Wafer", "Periodic domains for frequency doubling"),
        PHASE_MATCHING_GRATING = general("phase_matching_grating", "Phase-Matching Grating", "Phase matching for third-harmonic generation"),
        ND_YAG_FEEDSTOCK = general("nd_yag_feedstock", "Nd:YAG Crystal Feedstock", "Neodymium-doped yttrium aluminum garnet"),
        GAIN_CHIP = general("gain_chip", "Optical Gain Chip", "Amplifies the guided light"),
        DETECTOR_FILM = general("detector_film", "Photodetector Film", "Converts light into an electrical signal"),
        PHOTONIC_WAFER_BLANK = general("photonic_wafer_blank", "Photonic Wafer Blank", "Direct writing or mask projection"),
        PATTERNED_PHOTONIC_WAFER = general("patterned_photonic_wafer", "Patterned Photonic Wafer", "Use the first wafer to make a reusable photomask"),
        ANNEALED_PHOTONIC_WAFER = general("annealed_photonic_wafer", "Annealed Photonic Wafer", "Ready for dicing at the Wafer Fabrication Center"),
        ACTIVE_PHOTONIC_CHIP = general("active_photonic_chip", "Active Photonic Chip", "Optical gain and detection on a single chip"),
        MOLECULAR_CPU_PHOTOMASK = photomask("molecular_cpu_photomask", "Molecular CPU Photomask"),
        SPINTRONIC_CPU_PHOTOMASK = photomask("spintronic_cpu_photomask", "Spintronic CPU Photomask"),
        MEMORY_CONTROLLER_PHOTOMASK = photomask("memory_controller_photomask", "Memory Controller Photomask"),
        OPTICAL_INTERCONNECT_PHOTOMASK = photomask("optical_interconnect_photomask", "Optical Interconnect Photomask"),
        PHOTONIC_CIRCUIT_PHOTOMASK = photomask("photonic_circuit_photomask", "Photonic Circuit Photomask"),

        PRINTED_SMD_RESISTOR = printedSmd("resistor"),
        PRINTED_SMD_CAPACITOR = printedSmd("capacitor"),
        PRINTED_SMD_INDUCTOR = printedSmd("inductor"),
        PRINTED_SMD_DIODE = printedSmd("diode"),
        PRINTED_SMD_TRANSISTOR = printedSmd("transistor"),

        MOLECULAR_PROCESSOR = processor("molecular_processor", GTValues.ZPM, "Electrons Leaping Across Carbon Chains"),
        MOLECULAR_PROCESSOR_ASSEMBLY = processor("molecular_processor_assembly", GTValues.UV, "Like a Folded Miniature Star Chart"),
        MOLECULAR_SUPERCOMPUTER = processor("molecular_supercomputer", "Molecular Processor Supercomputer", GTValues.UHV, "A Symphony of Silicon and Molecules"),
        MOLECULAR_MAINFRAME = processor("molecular_mainframe", "Molecular Processor Mainframe", GTValues.UEV, "The Ultimate Fusion of Chemistry and Information!"),

        SPINTRONIC_PROCESSOR = processor("spintronic_processor", GTValues.UV, "A Spin Flipping Quietly in the Cold"),
        SPINTRONIC_PROCESSOR_ASSEMBLY = processor("spintronic_processor_assembly", GTValues.UHV, "Magnetic Moments Turning Like a Tide"),
        SPINTRONIC_SUPERCOMPUTER = processor("spintronic_supercomputer", "Spintronic Processor Supercomputer", GTValues.UEV, "Light Pulses Weaving Logic at Absolute Zero"),
        SPINTRONIC_MAINFRAME = processor("spintronic_mainframe", "Spintronic Processor Mainframe", GTValues.UIV, "An Era of Logic Beyond the Charge!"),

        BLANK_PROCESS_MASTER = item("blank_process_master").lang("Blank Circuit Master").register(),
        SPINTRONIC_ASSEMBLY_MASTER = circuitMaster(SPINTRONIC_PROCESSOR_ASSEMBLY, GTValues.UHV, "Spintronic Processor Assembly Master"),
        SPINTRONIC_SUPERCOMPUTER_MASTER = circuitMaster(SPINTRONIC_SUPERCOMPUTER, GTValues.UEV, "Spintronic Processor Supercomputer Master"),
        SPINTRONIC_MAINFRAME_MASTER = circuitMaster(SPINTRONIC_MAINFRAME, GTValues.UIV, "Spintronic Processor Mainframe Master"),

        SPEED_SUPER_UPGRADE = superUpgrade(Upgrade.SPEED),
        ENERGY_SUPER_UPGRADE = superUpgrade(Upgrade.ENERGY),
        FILTER_SUPER_UPGRADE = superUpgrade(Upgrade.FILTER),
        CHEMICAL_SUPER_UPGRADE = superUpgrade(Upgrade.CHEMICAL),
        MUFFLING_SUPER_UPGRADE = superUpgrade(Upgrade.MUFFLING),
        ANCHOR_SUPER_UPGRADE = superUpgrade(Upgrade.ANCHOR),
        STONE_GENERATOR_SUPER_UPGRADE = superUpgrade(Upgrade.STONE_GENERATOR),

        WIRELESS_ITEM_TRANSFER_COVER = transferCover(TRANSFER_ITEM, false),
        WIRELESS_FLUID_TRANSFER_COVER = transferCover(TRANSFER_FLUID, false),
        ADVANCED_WIRELESS_ITEM_TRANSFER_COVER = transferCover(TRANSFER_ITEM, true),
        ADVANCED_WIRELESS_FLUID_TRANSFER_COVER = transferCover(TRANSFER_FLUID, true),

        PROGRAMMABLE_COVER = item("programmable_cover").cover(SFTCovers.PROGRAMMABLE_COVER).tooltips(ProgrammableCover.getTooltips()).register(),
        CREATIVE_ENERGY_COVER = item("creative_energy_cover").cover(SFTCovers.CREATIVE_ENERGY).tooltips(CreativeEnergyCover.getTooltips()).register();

    public static final Catalyst
        ZEOLITE_CATALYST = catalyst("zeolite_catalyst", "Acidic Zeolite Catalyst Cartridge", "Solid Acid Catalyst"),
        PALLADIUM_CATALYST = catalyst("palladium_catalyst", "Supported Palladium Catalyst Cartridge", "Coupling Catalyst"),
        TITANIUM_MAGNESIUM_CATALYST = catalyst("titanium_magnesium_catalyst", "Titanium-Magnesium Catalyst Cartridge", "Polymerization Catalyst"),
        VANADIUM_MOLYBDENUM_CATALYST = catalyst("vanadium_molybdenum_catalyst", "Vanadium-Molybdenum Catalyst Cartridge", "Oxidation Catalyst");

    public static final List<Catalyst> CATALYSTS = List.of(
        ZEOLITE_CATALYST, PALLADIUM_CATALYST, TITANIUM_MAGNESIUM_CATALYST, VANADIUM_MOLYBDENUM_CATALYST
    );

    public static final ItemEntry<ComponentItem>[]
        COVER_ACCELERATES = accelerateCovers(),
        WIRELESS_ENERGY_RECEIVE_COVERS = wirelessEnergyCovers(1),
        WIRELESS_ENERGY_RECEIVE_COVERS_4A = wirelessEnergyCovers(4);
    // spotless:on

    public static final ItemEntry<VirtualItemProviderCellItem> VIRTUAL_ITEM_PROVIDER_CELL = REGISTRATE
        .item("virtual_item_provider_cell", VirtualItemProviderCellItem::new)
        .register();

    public static final ItemEntry<ItemInfinityCell> INFINITY_LAVA_CELL = REGISTRATE
        .item("infinity_lava_cell", properties -> new ItemInfinityCell(() -> AEFluidKey.of(Fluids.LAVA), properties))
        .lang("Infinite Lava Cell")
        .overlay(ResourceLocation.fromNamespaceAndPath(Integrations.AE, "item/storage_cell_led"))
        .color(() -> () -> (stack, layer) -> FastColor.ARGB32.opaque(BasicStorageCell.getColor(stack, layer)))
        .register();

    public static final ItemEntry<ComponentItem> SELECT_STICK = item("select_stick")
        .texture(ResourceLocation.withDefaultNamespace("item/stick"))
        .attach(new SelectStickBehavior())
        .register();

    public static final ItemEntry<ComponentItem> TIME_BOTTLE = item("time_bottle")
        .stacksTo(1)
        .attach(new TimeBottleBehavior())
        .register();

    public static final ItemEntry<ComponentItem> ORDER = item("order")
        .lang("%sOrder")
        .stacksTo(1)
        .renderer(() -> OrderBehavior.Renderer::new)
        .attach(new OrderBehavior())
        .register();

    public static final ItemEntry<ComponentItem> SUPER_SPEED_CARD = item("super_speed_card")
        .lang("Super Acceleration Card")
        .stacksTo(1)
        .rarity(Rarity.RARE)
        .attach(new SuperUpgradeCardBehavior())
        .texture(ResourceLocation.fromNamespaceAndPath(Integrations.AE, "item/card_speed"))
        .overlay(SFTCore.id("item/overlay/super_upgrade"))
        .register();

    public static final ItemEntry<ComponentItem> WILDCARD_PATTERN = item("wildcard_pattern")
        .stacksTo(16)
        .attach(new WildcardPatternBehavior())
        .register();

    public static final ItemEntry<ComponentItem> CREATE_ENCAPSULATION_PATTERN = item("create_encapsulation_pattern")
        .stacksTo(1)
        .attach(new CEPatternBehavior())
        .register();

    public static final ItemEntry<ComponentItem> INCOMPLETE_CREATE_ENCAPSULATION_PATTERN = item(
        "incomplete_create_encapsulation_pattern"
    )
        .stacksTo(1)
        .attach(new SequencedAssemblyProgress())
        .texture(CREATE_ENCAPSULATION_PATTERN.getId().withPrefix("item/"))
        .register();

    public static final List<ItemEntry<ComponentItem>> UNIVERSAL_CIRCUITS = Arrays.stream(GTValues.ALL_TIERS)
        .mapToObj(ItemUtilities::universalCircuit)
        .toList();

    public static final ItemEntry<ComponentItem> MEK_TERMINAL = item("mek_terminal")
        .lang("Mekanism Terminal")
        .stacksTo(1)
        .attach(new MekTerminalBehavior())
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_TERMINAL = item("wireless_energy_terminal")
        .stacksTo(1)
        .attach(new WirelessEnergyTerminalBehavior(), new WirelessEnergyBindingToolBehavior())
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_BINDING_TOOL = item("wireless_energy_binding_tool")
        .stacksTo(1)
        .attach(new WirelessEnergyBindingToolBehavior())
        .register();

    public static final ItemEntry<ComponentItem> VIRTUAL_ITEM_PROVIDER = item("virtual_item_provider")
        .stacksTo(1)
        .renderer(() -> VirtualItemProviderBehavior.Renderer::new)
        .attach(VirtualItemProviderBehavior.INSTANCE)
        .register();

    public static final ItemEntry<ComponentItem> CREATIVE_FLUID_CELL = item("creative_fluid_cell")
        .existingModel()
        .color(() -> GTItems::cellColor)
        .attach(GTItems.cellName(), new CreativeFluidBehavior(), new ItemFluidContainer())
        .register();

    public static void init() {}

    public record Catalyst(ItemEntry<ComponentItem> active, ItemEntry<ComponentItem> spent) {}
}

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class ItemUtilities {

    @RegisterLanguage("Printed Electronic Component")
    private static final String PRINTED_SMD_INTRO = "sftcore.tooltip.printed_smd";

    @RegisterLanguage("Reusable Lithography Mask")
    private static final String PHOTOMASK_INTRO = "sftcore.tooltip.photomask";

    @RegisterLanguage("Spent Catalyst, Regenerable")
    private static final String SPENT_CATALYST_INTRO = "sftcore.tooltip.spent_catalyst";

    private ItemUtilities() {}

    static SFTItemBuilder.Component item(String id) {
        return REGISTRATE.item(id);
    }

    static ItemEntry<ComponentItem> general(String id, String name, String description) {
        return item(id).lang(name).tooltips(tips -> tips.intro(description)).register();
    }

    static ItemEntry<ComponentItem> general(String id, String name, SFTTooltipsBuilder tips) {
        return item(id).lang(name).tooltips(tips).register();
    }

    static ItemEntry<ComponentItem> voltageCoil(int tier, String tooltip) {
        return general(GTValues.VNL[tier] + "_voltage_coil", GTValues.VOLTAGE_NAMES[tier] + " Coil", tooltip);
    }

    static ItemEntry<ComponentItem> photomask(String id, String name) {
        return item(id).lang(name).tag(SFTItems.PHOTOMASKS).tooltips(tips -> tips.description(PHOTOMASK_INTRO))
            .register();
    }

    static ItemEntry<ComponentItem> circuitMaster(ItemEntry<ComponentItem> circuit, int tier, String name) {
        String id = circuit.getId().getPath();
        return item(id + "_master").lang(name).tag(SFTItems.CIRCUIT_MASTERS)
            .texture(SFTCore.id("item/spin_circuit_process_master"))
            .overlay(SFTCore.id("item/overlay/circuit_voltage/" + id + "_" + GTValues.VNL[tier]))
            .register();
    }

    static ItemEntry<ComponentItem> superUpgrade(Upgrade upgrade) {
        String name = upgrade.getSerializedName();
        return item("super_upgrade_" + name)
            .stacksTo(1)
            .rarity(Rarity.RARE)
            .attach(new SuperUpgradeBehavior(upgrade))
            .texture(ResourceLocation.fromNamespaceAndPath(Integrations.MEK, "item/upgrade_" + name))
            .overlay(SFTCore.id("item/overlay/super_mek_upgrade"))
            .register();
    }

    static ItemEntry<ComponentItem>[] accelerateCovers() {
        @SuppressWarnings("unchecked")
        var entries = (ItemEntry<ComponentItem>[]) new ItemEntry<?>[GTValues.TIER_COUNT];
        for (int index = 0; index < AccelerateCover.TIERS.length; index++) {
            int tier = AccelerateCover.TIERS[index];
            var cover = SFTCovers.ACCELERATE_COVERS.get(index);
            entries[tier] = item(cover.getId().getPath())
                .lang(GTValues.VNF[tier] + " §rAccelerate Cover")
                .cover(cover)
                .tooltips(AccelerateCover.getTooltips(tier))
                .register();
        }
        return entries;
    }

    static SFTItems.Catalyst catalyst(String id, String name, String intro) {
        return new SFTItems.Catalyst(
            item(id).lang(name).tooltips(tips -> tips.intro(intro).activeCatalyst()).register(),
            item("spent_" + id).lang("Spent " + name).tooltips(tips -> tips.description(SPENT_CATALYST_INTRO))
                .register()
        );
    }

    static ItemEntry<ComponentItem> printedSmd(String part) {
        return item("printed_smd_" + part)
            .lang("Printed SMD " + FormattingUtil.toEnglishName(part))
            .tooltips(tips -> tips.description(PRINTED_SMD_INTRO))
            .register();
    }

    private static SFTItemBuilder.Component circuit(String id, int tier, String overlay) {
        return item(id)
            .tag(CustomTags.CIRCUITS_ARRAY[tier])
            .overlay(SFTCore.id("item/overlay/circuit_voltage/" + overlay));
    }

    static ItemEntry<ComponentItem> processor(String id, int tier, String intro) {
        return processor(id, FormattingUtil.toEnglishName(id), tier, intro);
    }

    static ItemEntry<ComponentItem> processor(String id, String name, int tier, String intro) {
        return circuit(id, tier, id + "_" + GTValues.VNL[tier])
            .lang(name)
            .tooltips(tips -> tips.intro(intro).circuitTier(tier))
            .register();
    }

    static ItemEntry<ComponentItem> universalCircuit(int tier) {
        String voltage = GTValues.VNL[tier];
        return circuit(voltage + "_universal_circuit", tier, voltage)
            .lang(GTValues.VNF[tier] + " §rUniversal Circuit")
            .tooltips(tips -> tips.universalCircuit(tier).textureComeFrom(Integrations.GTO_NAME))
            .register();
    }

    static ItemEntry<ComponentItem> transferCover(int type, boolean advanced) {
        boolean items = type == TRANSFER_ITEM;
        String id = "wireless_" + (items ? "item" : "fluid") + "_transfer_cover";
        var builder = item(advanced ? "advanced_" + id : id);
        Holder<CoverDefinition> cover;
        if (advanced) {
            cover = items ? SFTCovers.ADVANCED_WIRELESS_ITEM_TRANSFER : SFTCovers.ADVANCED_WIRELESS_FLUID_TRANSFER;
            builder.lang("§bAdvanced " + FormattingUtil.toEnglishName(id))
                .tooltips(AdvancedWirelessTransferCover.getTooltips(type));
        } else {
            cover = items ? SFTCovers.WIRELESS_ITEM_TRANSFER : SFTCovers.WIRELESS_FLUID_TRANSFER;
            builder.tooltips(WirelessTransferCover.getTooltips(type));
        }
        return builder.attach(new WirelessTransferCoverBehavior(type)).cover(cover).register();
    }

    @SuppressWarnings("unchecked")
    static ItemEntry<ComponentItem>[] wirelessEnergyCovers(int amperage) {
        var entries = (ItemEntry<ComponentItem>[]) new ItemEntry<?>[GTValues.UHV + 1];
        var covers = amperage == 1 ? SFTCovers.WIRELESS_ENERGY_RECEIVE : SFTCovers.WIRELESS_ENERGY_RECEIVE_4A;
        String prefix = amperage == 1 ? "" : amperage + "a_";
        String label = amperage == 1 ? "" : amperage + "A ";
        for (int index = 0; index < SFTCovers.WIRELESS_COVER_TIERS.length; index++) {
            int tier = SFTCovers.WIRELESS_COVER_TIERS[index];
            entries[tier] = item(GTValues.VNL[tier] + "_" + prefix + "wireless_energy_receive_cover")
                .lang(label + GTValues.VNF[tier] + " §rWireless Energy Receive Cover")
                .cover(covers[index])
                .tooltips(WirelessEnergyReceiveCover.getTooltips(tier, amperage))
                .register();
        }
        return entries;
    }
}
