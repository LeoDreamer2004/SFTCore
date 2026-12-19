package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.client.molecule.MoleculeTooltipHandler;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.MaterialPipeBlock;
import com.gregtechceu.gtceu.api.capability.GTCapabilityHelper;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.fluids.attribute.FluidAttributes;
import com.gregtechceu.gtceu.api.fluids.attribute.IAttributedFluid;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.IGTTool;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.item.PipeBlockItem;
import com.gregtechceu.gtceu.api.item.component.ElectricStats;
import com.gregtechceu.gtceu.api.pipenet.longdistance.LongDistancePipeBlock;
import com.gregtechceu.gtceu.common.block.CableBlock;
import com.gregtechceu.gtceu.common.block.OpticalPipeBlock;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;
import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.material.Fluid;

import mekanism.api.chemical.ChemicalStack;
import mekanism.common.item.block.transmitter.ItemBlockMechanicalPipe;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.client.gui.tooltip.TooltipTheme.mix;

/** A per-hover snapshot. No stacks, capabilities or worlds are retained by the renderer. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record TooltipStyle(ResourceLocation id, @Nullable TooltipIcon icon, String tier, int accent, int tint) {

    TooltipTheme theme() {
        return TooltipTheme.of(id.getNamespace());
    }

    static TooltipStyle untiered(ResourceLocation id, @Nullable TooltipIcon icon, int materialTint) {
        var theme = TooltipTheme.of(id.getNamespace());
        int accent = theme == TooltipTheme.GREGTECH && icon != null && icon.tint != 0 ? icon.tint : theme.accent;
        return new TooltipStyle(id, icon, "", accent, materialTint != 0 ? materialTint : accent);
    }

    private static TooltipStyle tiered(ResourceLocation id, @Nullable TooltipIcon icon, String label, int color) {
        return new TooltipStyle(id, icon, label, 0xff000000 | color, mix(color, -1, .25f));
    }

    private static TooltipStyle plain(ResourceLocation id) {
        return untiered(id, null, 0);
    }

    private static TooltipStyle gregTech(ResourceLocation id, @Nullable TooltipIcon icon, int tier) {
        if (tier < 0 || tier >= GTValues.VN.length || tier >= GTValues.VCM.length) {
            return untiered(id, icon, 0);
        }
        return tiered(id, icon, GTValues.VN[tier], GTValues.VCM[tier]);
    }

    private static TooltipStyle tintedMaterial(ResourceLocation id, TooltipIcon icon, Material material) {
        return untiered(id, icon, mix(material.getMaterialRGB(), -1, .27f));
    }

    static TooltipStyle forItem(ItemStack stack) {
        var item = stack.getItem();
        var id = BuiltInRegistries.ITEM.getKey(item);
        // Only GTM and SFTCore use header icons. Other themes keep the full title width.
        var theme = TooltipTheme.of(id.getNamespace());
        if (theme != TooltipTheme.GREGTECH) {
            return theme == TooltipTheme.MEKANISM ? MekanismTooltips.style(id, item) : plain(id);
        }
        if (item instanceof MetaMachineItem machine) {
            var definition = machine.getDefinition();
            // Steam machines reuse tiers 0 and 1 for pressure. Untiered steam parts share the same themes.
            int tier = definition.getTier();
            if (tier == 0 && GTGuiTheme.BRONZE.getId().equals(definition.getThemeId())) {
                return tiered(id, TooltipIcon.MACHINE, "LP", GTValues.VC_LP_STEAM);
            }
            if (tier == 1 && GTGuiTheme.STEEL.getId().equals(definition.getThemeId())) {
                return tiered(id, TooltipIcon.MACHINE, "HP", GTValues.VC_HP_STEAM);
            }
            return gregTech(id, TooltipIcon.MACHINE, tier);
        }
        if (item instanceof PipeBlockItem pipe) {
            // CableBlock also extends MaterialPipeBlock. Its voltage determines the title color.
            return switch (pipe.getBlock()) {
                case CableBlock cable -> {
                    var properties = cable.createProperties(cable.defaultBlockState(), stack);
                    yield gregTech(id, TooltipIcon.WIRE, GTUtil.getTierByVoltage(properties.getVoltage()));
                }
                case OpticalPipeBlock ignored -> gregTech(id, TooltipIcon.WIRE, -1);
                case MaterialPipeBlock<?, ?, ?> materialPipe -> tintedMaterial(
                    id, TooltipIcon.PIPE, materialPipe.material
                );
                default -> gregTech(id, TooltipIcon.PIPE, -1);
            };
        }
        if (
            item instanceof ItemBlockMechanicalPipe ||
                item instanceof BlockItem blockItem && blockItem.getBlock() instanceof LongDistancePipeBlock
        ) {
            return gregTech(id, TooltipIcon.PIPE, -1);
        }
        if (item instanceof BucketItem bucket) {
            return forFluid(bucket.content, id);
        }
        var contents = stack.get(GTDataComponents.FLUID_CONTENT);
        if (contents != null && !contents.isEmpty()) {
            return forFluid(contents.getFluid(), id);
        }
        if (item instanceof IGTTool tool) {
            var icon = stack.is(ItemTags.SWORDS) ? TooltipIcon.EQUIPMENT : TooltipIcon.TOOL;
            return gregTech(id, icon, tool.isElectric() ? tool.getElectricTier() : -1);
        }
        if (item instanceof ArmorItem || item instanceof ProjectileWeaponItem || stack.is(ItemTags.SWORDS)) {
            var electric = GTCapabilityHelper.getElectricItem(stack);
            return gregTech(id, TooltipIcon.EQUIPMENT, electric != null ? electric.getTier() : GTUtil.getTier(item));
        }
        var entry = ChemicalHelper.getMaterialEntry(item);
        if (entry != null) {
            var material = entry.material();
            if (entry.tagPrefix() == TagPrefix.wireFine.value()) {
                return tintedMaterial(id, TooltipIcon.WIRE, material);
            }
            if (hasDiagram(material)) {
                return gregTech(id, TooltipIcon.ORGANIC, -1);
            }
            var icon = TagPrefix.ORES.containsKey(entry.tagPrefix()) ? TooltipIcon.ORE : TooltipIcon.INGOT;
            return tintedMaterial(id, icon, material);
        }
        if (item instanceof IComponentItem componentItem) {
            for (var part : componentItem.getComponents()) {
                if (part instanceof ElectricStats stats) {
                    var electric = GTCapabilityHelper.getElectricItem(stack);
                    if (electric != null && electric.getMaxCharge() > 0) {
                        return gregTech(id, stats.dischargeable ? TooltipIcon.BATTERY : null, electric.getTier());
                    }
                }
            }
        }
        int circuitTier = -1;
        for (int tier = 0; tier < CustomTags.CIRCUITS_ARRAY.length; tier++) {
            if (stack.is(CustomTags.CIRCUITS_ARRAY[tier])) {
                if (circuitTier >= 0) {
                    return gregTech(id, TooltipIcon.CIRCUIT, -1);
                }
                circuitTier = tier;
            }
        }
        return circuitTier >= 0 ? gregTech(id, TooltipIcon.CIRCUIT, circuitTier) :
            gregTech(id, null, GTUtil.getTier(item));
    }

    static TooltipStyle forFluid(FluidStack stack) {
        var fluid = stack.getFluid();
        return forFluid(fluid, BuiltInRegistries.FLUID.getKey(fluid));
    }

    @Nullable
    static TooltipStyle forIngredient(@Nullable Object ingredient) {
        return switch (ingredient) {
            case ItemStack stack when !stack.isEmpty() -> forItem(stack);
            case FluidStack fluid when !fluid.isEmpty() -> forFluid(fluid);
            case ChemicalStack chemical when !chemical.isEmpty() -> MekanismTooltips.chemical(chemical);
            case null, default -> null;
        };
    }

    private static TooltipStyle forFluid(Fluid fluid, ResourceLocation id) {
        var theme = TooltipTheme.of(id.getNamespace());
        if (theme != TooltipTheme.GREGTECH || !(fluid instanceof IAttributedFluid attributed)) {
            return plain(id);
        }
        if (attributed.getAttributes().contains(FluidAttributes.ACID)) {
            return gregTech(id, TooltipIcon.ACID, -1);
        }
        if (hasDiagram(ChemicalHelper.getMaterial(fluid))) {
            return gregTech(id, TooltipIcon.ORGANIC, -1);
        }
        var icon = switch (attributed.getState()) {
            case LIQUID -> TooltipIcon.LIQUID;
            case GAS -> TooltipIcon.GAS;
            case PLASMA -> TooltipIcon.PLASMA;
        };
        return gregTech(id, icon, -1);
    }

    private static boolean hasDiagram(@Nullable Material material) {
        return material != null && MoleculeTooltipHandler.hasStructure(material);
    }
}
