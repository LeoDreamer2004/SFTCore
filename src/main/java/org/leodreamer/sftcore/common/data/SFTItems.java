package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.cover.*;
import org.leodreamer.sftcore.common.data.lang.SFTItemTooltips;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.item.*;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternBehavior;
import org.leodreamer.sftcore.integration.IntegrateMods;
import org.leodreamer.sftcore.integration.ae2.item.SuperUpgradeCardItem;
import org.leodreamer.sftcore.integration.mek.SuperUpgradeItem;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.ComponentItem;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.component.ICustomDescriptionId;
import com.gregtechceu.gtceu.client.model.item.CustomItemRendererWrapperModel;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.behavior.CoverPlaceBehavior;
import com.gregtechceu.gtceu.common.item.behavior.ItemFluidContainer;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.Fluids;

import appeng.api.stacks.AEFluidKey;
import appeng.core.definitions.AEItems;
import appeng.items.storage.BasicStorageCell;
import com.glodblock.github.extendedae.common.items.ItemInfinityCell;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import mekanism.api.Upgrade;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.common.data.GTItems.attach;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;
import static org.leodreamer.sftcore.common.data.ItemUtilities.*;
import static org.leodreamer.sftcore.common.data.SFTCovers.WIRELESS_ENERGY_RECEIVE;
import static org.leodreamer.sftcore.common.data.SFTCovers.WIRELESS_ENERGY_RECEIVE_4A;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTItems {

    public static void init() {}

    public static final ItemEntry<ItemInfinityCell> INFINITY_LAVA_CELL = REGISTRATE
        .item("infinity_lava_cell", properties -> new ItemInfinityCell(() -> AEFluidKey.of(Fluids.LAVA), properties))
        .lang("Infinite Lava Cell")
        .model(
            generatedModel(
                SFTCore.id("item/infinity_lava_cell"),
                ResourceLocation.fromNamespaceAndPath(IntegrateMods.AE, "item/storage_cell_led")
            )
        )
        .color(() -> () -> (stack, layer) -> FastColor.ARGB32.opaque(BasicStorageCell.getColor(stack, layer)))
        .register();

    public static final ItemEntry<ComponentItem> SELECT_STICK = REGISTRATE.item("select_stick", ComponentItem::new)
        .lang("Select Stick")
        .model(generatedModel(ResourceLocation.withDefaultNamespace("item/stick")))
        .onRegister(attach(new SelectStickBehavior()))
        .onRegister(tooltip(SFTItemTooltips.selectStick()))
        .register();

    public static final ItemEntry<ComponentItem> TIME_BOTTLE = REGISTRATE
        .item("time_bottle", ComponentItem::new)
        .lang("Time Bottle")
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new TimeBottleBehavior()))
        .register();

    public static final ItemEntry<ComponentItem> ORDER = REGISTRATE
        .item("order", ComponentItem::new)
        .lang("%sOrder")
        .properties(p -> p.stacksTo(1))
        .clientExtension(() -> OrderBehavior.Renderer::new)
        .model(
            (ctx, prov) -> prov.generated(ctx::getEntry, SFTCore.id("item/order"))
                .customLoader(CustomItemRendererWrapperModel.Builder::begin)
        )
        .onRegister(attach(new OrderBehavior()))
        .register();

    public static final ItemEntry<SuperUpgradeItem> SPEED_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.SPEED);
    public static final ItemEntry<SuperUpgradeItem> ENERGY_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.ENERGY);
    public static final ItemEntry<SuperUpgradeItem> FILTER_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.FILTER);
    public static final ItemEntry<SuperUpgradeItem> CHEMICAL_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.CHEMICAL);
    public static final ItemEntry<SuperUpgradeItem> MUFFLING_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.MUFFLING);
    public static final ItemEntry<SuperUpgradeItem> ANCHOR_SUPER_UPGRADE = registerSuperUpgrade(Upgrade.ANCHOR);
    public static final ItemEntry<SuperUpgradeItem> STONE_GENERATOR_SUPER_UPGRADE = registerSuperUpgrade(
        Upgrade.STONE_GENERATOR
    );

    public static final ItemEntry<SuperUpgradeCardItem> SUPER_SPEED_CARD = REGISTRATE
        .item("super_speed_card", p -> new SuperUpgradeCardItem(AEItems.SPEED_CARD.asItem(), p))
        .lang("Super Acceleration Card")
        .model(
            generatedModel(
                ResourceLocation.fromNamespaceAndPath(IntegrateMods.AE, "item/card_speed"),
                SFTCore.id("item/overlay/super_upgrade")
            )
        )
        .register();

    public static final ItemEntry<ComponentItem> WILDCARD_PATTERN = REGISTRATE
        .item("wildcard_pattern", ComponentItem::new)
        .lang("Wildcard Pattern")
        .model(generatedModel(SFTCore.id("item/wildcard_pattern")))
        .properties(p -> p.stacksTo(16))
        .onRegister(attach(new WildcardPatternBehavior()))
        .register();

    public static final ItemEntry<ComponentItem> CREATE_ENCAPSULATION_PATTERN = REGISTRATE
        .item("create_encapsulation_pattern", ComponentItem::new)
        .lang("Create Encapsulation Pattern")
        .model(generatedModel(SFTCore.id("item/create_encapsulation_pattern")))
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new CEPatternBehavior()))
        .register();

    public static final ItemEntry<SequencedAssemblyItem> INCOMPLETE_CREATE_ENCAPSULATION_PATTERN = REGISTRATE
        .item("incomplete_create_encapsulation_pattern", ItemUtilities::incompletePattern)
        .lang("Incomplete Create Encapsulation Pattern")
        .model(generatedModel(SFTCore.id("item/create_encapsulation_pattern")))
        .register();

    public static final ItemEntry<ComponentItem> UU_MATTER = REGISTRATE.item("uu_matter", ComponentItem::new)
        .lang("UU Matter")
        .onRegister(tooltip(SFTItemTooltips.uuMatter()))
        .register();

    public static final ItemEntry<ComponentItem> INCOMPLETE_UU_MATTER = REGISTRATE
        .item("incomplete_uu_matter", ComponentItem::new)
        .onRegister(tooltip(SFTItemTooltips.intermediate(UU_MATTER.getId()).textureComeFrom("Industrial Craft 2")))
        .lang("Incomplete UU Matter").register();

    public static final ItemEntry<ComponentItem>[] COVER_ACCELERATES = registerAccelerateCovers();

    public static final List<ItemEntry<ComponentItem>> UNIVERSAL_CIRCUITS = Arrays
        .stream(GTValues.tiersBetween(GTValues.ULV, GTValues.UHV))
        .mapToObj(ItemUtilities::registerUniversalCircuit)
        .toList();

    public static final ItemEntry<ComponentItem> MEK_TERMINAL = REGISTRATE
        .item("mek_terminal", ComponentItem::new)
        .lang("Mekanism Terminal")
        .model(generatedModel(SFTCore.id("item/mek_terminal")))
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new MekTerminalBehavior()))
        .onRegister(tooltip(SFTItemTooltips.mekTerminal()))
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ITEM_TRANSFER_COVER = REGISTRATE
        .item("wireless_item_transfer_cover", ComponentItem::new)
        .lang("Wireless Item Transfer Cover")
        .onRegister(tooltip(WirelessTransferCover.getTooltips(WirelessTransferCover.TRANSFER_ITEM)))
        .onRegister(attach(new WirelessTransferCoverBehavior(WirelessTransferCover.TRANSFER_ITEM)))
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.WIRELESS_ITEM_TRANSFER)))
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_FLUID_TRANSFER_COVER = REGISTRATE
        .item("wireless_fluid_transfer_cover", ComponentItem::new)
        .lang("Wireless Fluid Transfer Cover")
        .onRegister(tooltip(WirelessTransferCover.getTooltips(WirelessTransferCover.TRANSFER_FLUID)))
        .onRegister(attach(new WirelessTransferCoverBehavior(WirelessTransferCover.TRANSFER_FLUID)))
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.WIRELESS_FLUID_TRANSFER)))
        .register();

    public static final ItemEntry<ComponentItem> ADVANCED_WIRELESS_ITEM_TRANSFER_COVER = REGISTRATE
        .item("advanced_wireless_item_transfer_cover", ComponentItem::new)
        .lang("§bAdvanced Wireless Item Transfer Cover")
        .onRegister(tooltip(AdvancedWirelessTransferCover.getTooltips(WirelessTransferCover.TRANSFER_ITEM)))
        .onRegister(attach(new WirelessTransferCoverBehavior(WirelessTransferCover.TRANSFER_ITEM)))
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.ADVANCED_WIRELESS_ITEM_TRANSFER)))
        .register();

    public static final ItemEntry<ComponentItem> ADVANCED_WIRELESS_FLUID_TRANSFER_COVER = REGISTRATE
        .item("advanced_wireless_fluid_transfer_cover", ComponentItem::new)
        .lang("§bAdvanced Wireless Fluid Transfer Cover")
        .onRegister(tooltip(AdvancedWirelessTransferCover.getTooltips(WirelessTransferCover.TRANSFER_FLUID)))
        .onRegister(attach(new WirelessTransferCoverBehavior(WirelessTransferCover.TRANSFER_FLUID)))
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.ADVANCED_WIRELESS_FLUID_TRANSFER)))
        .register();

    public static final ItemEntry<ComponentItem> ADVANCED_TERMINAL = REGISTRATE
        .item("advanced_terminal", ComponentItem::new)
        .lang("§bAdvanced Terminal")
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new AdvancedTerminalBehavior()))
        .onRegister(tooltip(SFTItemTooltips.advancedTerminal()))
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_TERMINAL = REGISTRATE
        .item("wireless_energy_terminal", ComponentItem::new)
        .lang("Wireless Energy Terminal")
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new WirelessEnergyTerminalBehavior()))
        .onRegister(tooltip(SFTItemTooltips.wirelessTerminal()))
        .onRegister(attach(new WirelessEnergyBindingToolBehavior()))
        .register();

    public static final ItemEntry<ComponentItem> WIRELESS_ENERGY_BINDING_TOOL = REGISTRATE
        .item("wireless_energy_binding_tool", ComponentItem::new)
        .lang("Wireless Energy Binding Tool")
        .onRegister(tooltip(SFTItemTooltips.bindingTool()))
        .properties(p -> p.stacksTo(1))
        .onRegister(attach(new WirelessEnergyBindingToolBehavior()))
        .register();

    public static final ItemEntry<ComponentItem>[] WIRELESS_ENERGY_RECEIVE_COVERS = registerWirelessEnergyCovers(1);

    public static final ItemEntry<ComponentItem>[] WIRELESS_ENERGY_RECEIVE_COVERS_4A = registerWirelessEnergyCovers(4);

    public static final ItemEntry<VirtualItemProviderCellItem> VIRTUAL_ITEM_PROVIDER_CELL = REGISTRATE
        .item("virtual_item_provider_cell", VirtualItemProviderCellItem::new)
        .register();

    public static final ItemEntry<ComponentItem> VIRTUAL_ITEM_PROVIDER = REGISTRATE
        .item("virtual_item_provider", ComponentItem::new)
        .properties(p -> p.stacksTo(1))
        .clientExtension(() -> VirtualItemProviderBehavior.Renderer::new)
        .model(
            (ctx, prov) -> prov.generated(ctx::getEntry, SFTCore.id("item/virtual_item_provider"))
                .customLoader(CustomItemRendererWrapperModel.Builder::begin)
        )
        .onRegister(attach(VirtualItemProviderBehavior.INSTANCE))
        .register();

    public static final ItemEntry<ComponentItem> PROGRAMMABLE_COVER = REGISTRATE
        .item("programmable_cover", ComponentItem::new)
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.PROGRAMMABLE_COVER)))
        .onRegister(tooltip(ProgrammableCover.getTooltips()))
        .register();

    public static final ItemEntry<ComponentItem> CREATIVE_ENERGY_COVER = REGISTRATE
        .item("creative_energy_cover", ComponentItem::new)
        .lang("Creative Energy Cover")
        .onRegister(attach(new CoverPlaceBehavior(SFTCovers.CREATIVE_ENERGY)))
        .onRegister(tooltip(CreativeEnergyCover.getTooltips()))
        .register();

    public static final ItemEntry<ComponentItem> CREATIVE_FLUID_CELL = REGISTRATE
        .item("creative_fluid_cell", ComponentItem::new)
        .lang("Creative Fluid Cell")
        .color(() -> GTItems::cellColor)
        .setData(ProviderType.ITEM_MODEL, NonNullBiConsumer.noop())
        .onRegister(attach(cellName(), new CreativeFluidBehavior(), new ItemFluidContainer()))
        .register();
}

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class ItemUtilities {

    private ItemUtilities() {}

    static <T extends IComponentItem> NonNullConsumer<T> tooltip(SFTTooltipsBuilder tooltips) {
        return attach(new TooltipBehavior(tooltips::addTo));
    }

    static SequencedAssemblyItem incompletePattern(Item.Properties properties) {
        var tooltips = SFTItemTooltips.intermediate(SFTItems.CREATE_ENCAPSULATION_PATTERN.getId());
        return new SequencedAssemblyItem(properties) {

            @Override
            public void appendHoverText(
                ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag
            ) {
                super.appendHoverText(stack, context, lines, flag);
                tooltips.addTo(lines);
            }
        };
    }

    static <
        T extends Item> NonNullBiConsumer<DataGenContext<Item, T>, RegistrateItemModelProvider> generatedModel(
            ResourceLocation... layers
        ) {
        return (ctx, prov) -> prov.generated(ctx::getEntry, layers);
    }

    static ItemEntry<SuperUpgradeItem> registerSuperUpgrade(Upgrade upgrade) {
        return REGISTRATE
            .item("super_upgrade_" + upgrade.getSerializedName(), (p) -> new SuperUpgradeItem(p, upgrade))
            .model(
                generatedModel(
                    ResourceLocation
                        .fromNamespaceAndPath(IntegrateMods.MEK, "item/upgrade_" + upgrade.getSerializedName())
                )
            )
            .register();
    }

    static ItemEntry<ComponentItem>[] registerAccelerateCovers() {
        @SuppressWarnings("unchecked")
        var entries = (ItemEntry<ComponentItem>[]) new ItemEntry<?>[GTValues.TIER_COUNT];

        for (int index = 0; index < AccelerateCover.TIERS.length; index++) {
            int tier = AccelerateCover.TIERS[index];
            var cover = SFTCovers.ACCELERATE_COVERS.get(index);
            entries[tier] = REGISTRATE
                .item(
                    "%s_accelerate_cover".formatted(GTValues.VN[tier].toLowerCase()),
                    ComponentItem::new
                )
                .lang("%s §rAccelerate Cover".formatted(GTValues.VNF[tier]))
                .onRegister(attach(new CoverPlaceBehavior(cover)))
                .onRegister(tooltip(AccelerateCover.getTooltips(tier)))
                .register();
        }

        return entries;
    }

    static ItemEntry<ComponentItem> registerUniversalCircuit(int tier) {
        String name = GTValues.VN[tier].toLowerCase(Locale.ROOT);
        String id = name + "_universal_circuit";
        var tooltips = SFTTooltipsBuilder.of().universalCircuit(tier).textureComeFrom("GregTech Odyssey");
        return REGISTRATE
            .item(id, ComponentItem::new)
            .lang("%s §rUniversal Circuit".formatted(GTValues.VNF[tier]))
            .tag(CustomTags.CIRCUITS_ARRAY[tier])
            .model(generatedModel(SFTCore.id("item/" + id), SFTCore.id("item/overlay/circuit_voltage/" + name)))
            .onRegister(tooltip(tooltips))
            .register();
    }

    private static ItemEntry<ComponentItem> registerTieredCover(int tier, int amperage) {
        return REGISTRATE
            .item(
                GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_" + (amperage == 1 ? "" : amperage + "a_") +
                    "wireless_energy_receive_cover",
                ComponentItem::new
            )
            .lang(GTValues.VNF[tier] + " " + "Wireless Energy Receive Cover")
            .onRegister(
                attach(
                    new CoverPlaceBehavior(
                        amperage == 1 ? WIRELESS_ENERGY_RECEIVE[tier - 1] : WIRELESS_ENERGY_RECEIVE_4A[tier - 1]
                    )
                )
            )
            .onRegister(tooltip(WirelessEnergyReceiveCover.getTooltips(tier, amperage)))
            .register();
    }

    static ICustomDescriptionId cellName() {
        return new ICustomDescriptionId() {

            @Override
            public Component getItemName(ItemStack stack) {
                var prefix = FluidUtil.getFluidContained(stack).map(FluidStack::getHoverName)
                    .orElse(Component.translatable("gtceu.fluid.empty"));
                return Component.translatable(stack.getDescriptionId(), prefix);
            }
        };
    }

    @SuppressWarnings("unchecked")
    static ItemEntry<ComponentItem>[] registerWirelessEnergyCovers(int amperage) {
        var entries = (ItemEntry<ComponentItem>[]) new ItemEntry<?>[GTValues.UV + 1];
        for (int tier = GTValues.LV; tier <= GTValues.UV; tier++) {
            entries[tier] = registerTieredCover(tier, amperage);
        }
        return entries;
    }
}
