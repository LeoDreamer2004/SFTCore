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
import net.minecraft.util.FastColor;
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

    public static void init() {}

    public record Catalyst(ItemEntry<ComponentItem> active, ItemEntry<ComponentItem> spent) {}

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

    public static final ItemEntry<ComponentItem> SPEED_SUPER_UPGRADE = superUpgrade(Upgrade.SPEED);
    public static final ItemEntry<ComponentItem> ENERGY_SUPER_UPGRADE = superUpgrade(Upgrade.ENERGY);
    public static final ItemEntry<ComponentItem> FILTER_SUPER_UPGRADE = superUpgrade(Upgrade.FILTER);
    public static final ItemEntry<ComponentItem> CHEMICAL_SUPER_UPGRADE = superUpgrade(Upgrade.CHEMICAL);
    public static final ItemEntry<ComponentItem> MUFFLING_SUPER_UPGRADE = superUpgrade(Upgrade.MUFFLING);
    public static final ItemEntry<ComponentItem> ANCHOR_SUPER_UPGRADE = superUpgrade(Upgrade.ANCHOR);
    public static final ItemEntry<ComponentItem> STONE_GENERATOR_SUPER_UPGRADE = superUpgrade(Upgrade.STONE_GENERATOR);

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

    public static final ItemEntry<ComponentItem> UU_MATTER = general(
        "uu_matter", "UU Matter", SFTTooltipsBuilder.of().textureComeFrom(Integrations.IC2_NAME)
    );

    public static final ItemEntry<ComponentItem> INCOMPLETE_UU_MATTER = general(
        "incomplete_uu_matter", "Incomplete UU Matter", SFTTooltipsBuilder.of().textureComeFrom(Integrations.IC2_NAME)
    );

    public static final ItemEntry<ComponentItem>[] COVER_ACCELERATES = accelerateCovers();

    public static final List<ItemEntry<ComponentItem>> UNIVERSAL_CIRCUITS = Arrays
        .stream(GTValues.tiersBetween(GTValues.ULV, GTValues.UEV))
        .mapToObj(ItemUtilities::universalCircuit)
        .toList();

    public static final ItemEntry<ComponentItem> PIEZOELECTRIC_FILM = general(
        "piezoelectric_film", "Piezoelectric Film", "Piezoelectric Functional Film"
    );
    public static final ItemEntry<ComponentItem> ARAMID_FIBER = general(
        "aramid_fiber", "Aramid Fiber", "High-Strength Synthetic Fiber"
    );

    public static final ItemEntry<ComponentItem> VOLTAGE_COIL_UHV = general(
        "uhv_voltage_coil", "UHV Voltage Coil", "Ultra Coil"
    );

    public static final ItemEntry<ComponentItem> CATALYST_CARTRIDGE = general(
        "catalyst_cartridge", "Empty Catalyst Cartridge", "Fixed-Bed Catalyst Housing"
    );
    public static final Catalyst ZEOLITE_CATALYST = catalyst(
        "zeolite_catalyst", "Acidic Zeolite Catalyst Cartridge", "Solid Acid Catalyst"
    );
    public static final Catalyst PALLADIUM_CATALYST = catalyst(
        "palladium_catalyst", "Supported Palladium Catalyst Cartridge", "Coupling Catalyst"
    );
    public static final Catalyst TITANIUM_MAGNESIUM_CATALYST = catalyst(
        "titanium_magnesium_catalyst", "Titanium-Magnesium Catalyst Cartridge", "Polymerization Catalyst"
    );
    public static final Catalyst VANADIUM_MOLYBDENUM_CATALYST = catalyst(
        "vanadium_molybdenum_catalyst", "Vanadium-Molybdenum Catalyst Cartridge", "Oxidation Catalyst"
    );

    public static final ItemEntry<ComponentItem> FLEXIBLE_CIRCUIT_BOARD = general(
        "flexible_circuit_board", "Flexible Circuit Board", "Flexible Board"
    );
    public static final ItemEntry<ComponentItem> FLEXIBLE_PRINTED_CIRCUIT_BOARD = general(
        "flexible_printed_circuit_board", "Flexible Printed Circuit Board", "Flexible Circuit Board"
    );
    public static final ItemEntry<ComponentItem> FERROELECTRIC_MEMORY = general(
        "ferroelectric_memory", "Ferroelectric Memory Array", "Non-Volatile Memory Array"
    );

    public static final ItemEntry<ComponentItem> ORGANIC_SEMICONDUCTOR_WAFER = general(
        "organic_semiconductor_wafer", "Organic Semiconductor Wafer", "Raw Organic Circuit"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_CPU_WAFER = general(
        "molecular_cpu_wafer", "Molecular CPU Wafer", "Raw Molecular CPU"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_CPU_CHIP = general(
        "molecular_cpu_chip", "Molecular CPU Chip", "Molecular Processing Unit"
    );
    public static final ItemEntry<ComponentItem> MEMORY_CONTROLLER_WAFER = general(
        "memory_controller_wafer", "Memory Controller Wafer", "Raw Memory Controller"
    );
    public static final ItemEntry<ComponentItem> MEMORY_CONTROLLER_CHIP = general(
        "memory_controller_chip", "Memory Controller Chip", "Memory Controller IC"
    );
    public static final ItemEntry<ComponentItem> OPTICAL_INTERCONNECT_WAFER = general(
        "optical_interconnect_wafer", "Optical Interconnect Wafer", "Raw Optical Interconnect"
    );
    public static final ItemEntry<ComponentItem> OPTICAL_INTERCONNECT_CHIP = general(
        "optical_interconnect_chip", "Optical Interconnect Chip", "Optical Interconnect IC"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_CPU_PHOTOMASK = photomask(
        "molecular_cpu_photomask", "Molecular CPU Photomask"
    );
    public static final ItemEntry<ComponentItem> MEMORY_CONTROLLER_PHOTOMASK = photomask("memory_controller_photomask");
    public static final ItemEntry<ComponentItem> OPTICAL_INTERCONNECT_PHOTOMASK = photomask(
        "optical_interconnect_photomask"
    );

    public static final ItemEntry<ComponentItem> PRINTED_SMD_RESISTOR = printedSmd("resistor");
    public static final ItemEntry<ComponentItem> PRINTED_SMD_CAPACITOR = printedSmd("capacitor");
    public static final ItemEntry<ComponentItem> PRINTED_SMD_INDUCTOR = printedSmd("inductor");
    public static final ItemEntry<ComponentItem> PRINTED_SMD_DIODE = printedSmd("diode");
    public static final ItemEntry<ComponentItem> PRINTED_SMD_TRANSISTOR = printedSmd("transistor");

    public static final ItemEntry<ComponentItem> MOLECULAR_ARRAY_PLATE = general(
        "molecular_array_plate", "Molecular Array Printing Plate", "Reusable Printing Plate"
    );

    public static final ItemEntry<ComponentItem> MOLECULAR_PROCESSOR = circuit(
        "molecular_processor", GTValues.ZPM, "Electrons Leaping Across Carbon Chains"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_PROCESSOR_ASSEMBLY = circuit(
        "molecular_processor_assembly", GTValues.UV, "Like a Folded Miniature Star Chart"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_SUPERCOMPUTER = circuit(
        "molecular_supercomputer", "Molecular Processor Supercomputer", GTValues.UHV,
        "A Symphony of Silicon and Molecules"
    );
    public static final ItemEntry<ComponentItem> MOLECULAR_MAINFRAME = circuit(
        "molecular_mainframe", "Molecular Processor Mainframe", GTValues.UEV,
        "The Ultimate Fusion of Chemistry and Information!"
    );

    public static final ItemEntry<ComponentItem> MEK_TERMINAL = item("mek_terminal")
        .lang("Mekanism Terminal")
        .stacksTo(1)
        .attach(new MekTerminalBehavior())
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ITEM_TRANSFER_COVER = transferCover(TRANSFER_ITEM, false);
    public static final ItemEntry<ComponentItem> WIRELESS_FLUID_TRANSFER_COVER = transferCover(TRANSFER_FLUID, false);
    public static final ItemEntry<ComponentItem> ADVANCED_WIRELESS_ITEM_TRANSFER_COVER = transferCover(
        TRANSFER_ITEM, true
    );
    public static final ItemEntry<ComponentItem> ADVANCED_WIRELESS_FLUID_TRANSFER_COVER = transferCover(
        TRANSFER_FLUID, true
    );

    public static final ItemEntry<ComponentItem> ADVANCED_TERMINAL = item("advanced_terminal")
        .lang("§bAdvanced Terminal")
        .stacksTo(1)
        .attach(new AdvancedTerminalBehavior())
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_TERMINAL = item("wireless_energy_terminal")
        .stacksTo(1)
        .attach(new WirelessEnergyTerminalBehavior(), new WirelessEnergyBindingToolBehavior())
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_BINDING_TOOL = item("wireless_energy_binding_tool")
        .stacksTo(1)
        .attach(new WirelessEnergyBindingToolBehavior())
        .register();

    public static final ItemEntry<ComponentItem>[] WIRELESS_ENERGY_RECEIVE_COVERS = wirelessEnergyCovers(1);

    public static final ItemEntry<ComponentItem>[] WIRELESS_ENERGY_RECEIVE_COVERS_4A = wirelessEnergyCovers(4);

    public static final ItemEntry<VirtualItemProviderCellItem> VIRTUAL_ITEM_PROVIDER_CELL = REGISTRATE
        .item("virtual_item_provider_cell", VirtualItemProviderCellItem::new)
        .register();

    public static final ItemEntry<ComponentItem> VIRTUAL_ITEM_PROVIDER = item("virtual_item_provider")
        .stacksTo(1)
        .renderer(() -> VirtualItemProviderBehavior.Renderer::new)
        .attach(VirtualItemProviderBehavior.INSTANCE)
        .register();

    public static final ItemEntry<ComponentItem> PROGRAMMABLE_COVER = item("programmable_cover")
        .cover(SFTCovers.PROGRAMMABLE_COVER)
        .tooltips(ProgrammableCover.getTooltips())
        .register();

    public static final ItemEntry<ComponentItem> CREATIVE_ENERGY_COVER = item("creative_energy_cover")
        .cover(SFTCovers.CREATIVE_ENERGY)
        .tooltips(CreativeEnergyCover.getTooltips())
        .register();

    public static final ItemEntry<ComponentItem> CREATIVE_FLUID_CELL = item("creative_fluid_cell")
        .existingModel()
        .color(() -> GTItems::cellColor)
        .attach(GTItems.cellName(), new CreativeFluidBehavior(), new ItemFluidContainer())
        .register();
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

    static ItemEntry<ComponentItem> photomask(String id) {
        return item(id).tooltips(tips -> tips.description(PHOTOMASK_INTRO)).register();
    }

    static ItemEntry<ComponentItem> photomask(String id, String name) {
        return item(id).lang(name).tooltips(tips -> tips.description(PHOTOMASK_INTRO)).register();
    }

    static ItemEntry<ComponentItem> superUpgrade(Upgrade upgrade) {
        String name = upgrade.getSerializedName();
        return item("super_upgrade_" + name)
            .stacksTo(1)
            .rarity(Rarity.RARE)
            .attach(new SuperUpgradeBehavior(upgrade))
            .texture(ResourceLocation.fromNamespaceAndPath(Integrations.MEK, "item/upgrade_" + name))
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

    private static SFTItemBuilder.Component circuit(String id, int tier) {
        return item(id)
            .tag(CustomTags.CIRCUITS_ARRAY[tier])
            .overlay(SFTCore.id("item/overlay/circuit_voltage/" + GTValues.VNL[tier]));
    }

    static ItemEntry<ComponentItem> circuit(String id, int tier, String intro) {
        return circuit(id, tier)
            .tooltips(tips -> tips.intro(intro).circuitTier(tier))
            .register();
    }

    static ItemEntry<ComponentItem> circuit(String id, String name, int tier, String intro) {
        return circuit(id, tier)
            .lang(name)
            .tooltips(tips -> tips.intro(intro).circuitTier(tier))
            .register();
    }

    static ItemEntry<ComponentItem> universalCircuit(int tier) {
        return circuit(GTValues.VNL[tier] + "_universal_circuit", tier)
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
