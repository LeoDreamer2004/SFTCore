package org.leodreamer.sftcore.common.item.wildcard.io;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ae2.item.GenericGTTag;

import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class TagTranslation {

    @RegisterLanguage("Empty")
    private static final String EMPTY = "tag.sftcore.empty";

    @RegisterLanguage("Ore")
    private static final String STONE = "tag.sftcore.item.stone";

    @RegisterLanguage("Granite Ore")
    private static final String GRANITE = "tag.sftcore.item.granite";

    @RegisterLanguage("Diorite Ore")
    private static final String DIORITE = "tag.sftcore.item.diorite";

    @RegisterLanguage("Andesite Ore")
    private static final String ANDESITE = "tag.sftcore.item.andesite";

    @RegisterLanguage("Red Granite Ore")
    private static final String RED_GRANITE = "tag.sftcore.item.red_granite";

    @RegisterLanguage("Marble Ore")
    private static final String MARBLE = "tag.sftcore.item.marble";

    @RegisterLanguage("Deepslate Ore")
    private static final String DEEPSLATE = "tag.sftcore.item.deepslate";

    @RegisterLanguage("Tuff Ore")
    private static final String TUFF = "tag.sftcore.item.tuff";

    @RegisterLanguage("Sand Ore")
    private static final String SAND = "tag.sftcore.item.sand";

    @RegisterLanguage("Red Sand Ore")
    private static final String RED_SAND = "tag.sftcore.item.red_sand";

    @RegisterLanguage("Gravel Ore")
    private static final String GRAVEL = "tag.sftcore.item.gravel";

    @RegisterLanguage("Basalt Ore")
    private static final String BASALT = "tag.sftcore.item.basalt";

    @RegisterLanguage("Nether Ore")
    private static final String NETHERRACK = "tag.sftcore.item.netherrack";

    @RegisterLanguage("Blackstone Ore")
    private static final String BLACKSTONE = "tag.sftcore.item.blackstone";

    @RegisterLanguage("End Ore")
    private static final String ENDSTONE = "tag.sftcore.item.endstone";

    @RegisterLanguage("Raw Ore")
    private static final String RAW = "tag.sftcore.item.raw";

    @RegisterLanguage("Raw Ore Block")
    private static final String RAW_ORE_BLOCK = "tag.sftcore.item.raw_ore_block";

    @RegisterLanguage("Refined Ore")
    private static final String REFINED_ORE = "tag.sftcore.item.refined_ore";

    @RegisterLanguage("Purified Ore")
    private static final String PURIFIED_ORE = "tag.sftcore.item.purified_ore";

    @RegisterLanguage("Crushed Ore")
    private static final String CRUSHED_ORE = "tag.sftcore.item.crushed_ore";

    @RegisterLanguage("Hot Ingot")
    private static final String HOT_INGOT = "tag.sftcore.item.hot_ingot";

    @RegisterLanguage("Ingot")
    private static final String INGOT = "tag.sftcore.item.ingot";

    @RegisterLanguage("Gem")
    private static final String GEM = "tag.sftcore.item.gem";

    @RegisterLanguage("Chipped Gem")
    private static final String CHIPPED_GEM = "tag.sftcore.item.chipped_gem";

    @RegisterLanguage("Flawed Gem")
    private static final String FLAWED_GEM = "tag.sftcore.item.flawed_gem";

    @RegisterLanguage("Flawless Gem")
    private static final String FLAWLESS_GEM = "tag.sftcore.item.flawless_gem";

    @RegisterLanguage("Exquisite Gem")
    private static final String EXQUISITE_GEM = "tag.sftcore.item.exquisite_gem";

    @RegisterLanguage("Small Pile of Dust")
    private static final String SMALL_DUST = "tag.sftcore.item.small_dust";

    @RegisterLanguage("Tiny Pile of Dust")
    private static final String TINY_DUST = "tag.sftcore.item.tiny_dust";

    @RegisterLanguage("Impure Pile of Dust")
    private static final String IMPURE_DUST = "tag.sftcore.item.impure_dust";

    @RegisterLanguage("Purified Pile of Dust")
    private static final String PURE_DUST = "tag.sftcore.item.pure_dust";

    @RegisterLanguage("Dust")
    private static final String DUST = "tag.sftcore.item.dust";

    @RegisterLanguage("Nugget")
    private static final String NUGGET = "tag.sftcore.item.nugget";

    @RegisterLanguage("Dense Plate")
    private static final String DENSE_PLATE = "tag.sftcore.item.dense_plate";

    @RegisterLanguage("Double Plate")
    private static final String DOUBLE_PLATE = "tag.sftcore.item.double_plate";

    @RegisterLanguage("Plate")
    private static final String PLATE = "tag.sftcore.item.plate";

    @RegisterLanguage("Round")
    private static final String ROUND = "tag.sftcore.item.round";

    @RegisterLanguage("Foil")
    private static final String FOIL = "tag.sftcore.item.foil";

    @RegisterLanguage("Long Rod")
    private static final String LONG_ROD = "tag.sftcore.item.long_rod";

    @RegisterLanguage("Rod")
    private static final String ROD = "tag.sftcore.item.rod";

    @RegisterLanguage("Bolt")
    private static final String BOLT = "tag.sftcore.item.bolt";

    @RegisterLanguage("Screw")
    private static final String SCREW = "tag.sftcore.item.screw";

    @RegisterLanguage("Ring")
    private static final String RING = "tag.sftcore.item.ring";

    @RegisterLanguage("Small Spring")
    private static final String SMALL_SPRING = "tag.sftcore.item.small_spring";

    @RegisterLanguage("Spring")
    private static final String SPRING = "tag.sftcore.item.spring";

    @RegisterLanguage("Fine Wire")
    private static final String FINE_WIRE = "tag.sftcore.item.fine_wire";

    @RegisterLanguage("Rotor")
    private static final String ROTOR = "tag.sftcore.item.rotor";

    @RegisterLanguage("Small Gear")
    private static final String SMALL_GEAR = "tag.sftcore.item.small_gear";

    @RegisterLanguage("Gear")
    private static final String GEAR = "tag.sftcore.item.gear";

    @RegisterLanguage("Lens")
    private static final String LENS = "tag.sftcore.item.lens";

    @RegisterLanguage("Dye")
    private static final String DYE = "tag.sftcore.item.dye";

    @RegisterLanguage("Buzzsaw Blade")
    private static final String BUZZSAW_BLADE = "tag.sftcore.item.buzzsaw_blade";

    @RegisterLanguage("Screwdriver Tip")
    private static final String SCREWDRIVER_TIP = "tag.sftcore.item.screwdriver_tip";

    @RegisterLanguage("Drill Head")
    private static final String DRILL_HEAD = "tag.sftcore.item.drill_head";

    @RegisterLanguage("Chainsaw Head")
    private static final String CHAINSAW_HEAD = "tag.sftcore.item.chainsaw_head";

    @RegisterLanguage("Wrench Tip")
    private static final String WRENCH_TIP = "tag.sftcore.item.wrench_tip";

    @RegisterLanguage("Wire Cutter Head")
    private static final String WIRE_CUTTER_HEAD = "tag.sftcore.item.wire_cutter_head";

    @RegisterLanguage("Turbine Blade")
    private static final String TURBINE_BLADE = "tag.sftcore.item.turbine_blade";

    @RegisterLanguage("Block")
    private static final String BLOCK = "tag.sftcore.item.block";

    @RegisterLanguage("Log")
    private static final String LOG = "tag.sftcore.item.log";

    @RegisterLanguage("Planks")
    private static final String PLANKS = "tag.sftcore.item.planks";

    @RegisterLanguage("Slab")
    private static final String SLAB = "tag.sftcore.item.slab";

    @RegisterLanguage("Stairs")
    private static final String STAIRS = "tag.sftcore.item.stairs";

    @RegisterLanguage("Fence")
    private static final String FENCE = "tag.sftcore.item.fence";

    @RegisterLanguage("Fence Gate")
    private static final String FENCE_GATE = "tag.sftcore.item.fence_gate";

    @RegisterLanguage("Door")
    private static final String DOOR = "tag.sftcore.item.door";

    @RegisterLanguage("Rock")
    private static final String ROCK = "tag.sftcore.item.rock";

    @RegisterLanguage("Frame")
    private static final String FRAME = "tag.sftcore.item.frame";

    @RegisterLanguage("Tiny Fluid Pipe")
    private static final String PIPE_TINY_FLUID = "tag.sftcore.item.pipe_tiny_fluid";

    @RegisterLanguage("Small Fluid Pipe")
    private static final String PIPE_SMALL_FLUID = "tag.sftcore.item.pipe_small_fluid";

    @RegisterLanguage("Normal Fluid Pipe")
    private static final String PIPE_NORMAL_FLUID = "tag.sftcore.item.pipe_normal_fluid";

    @RegisterLanguage("Large Fluid Pipe")
    private static final String PIPE_LARGE_FLUID = "tag.sftcore.item.pipe_large_fluid";

    @RegisterLanguage("Huge Fluid Pipe")
    private static final String PIPE_HUGE_FLUID = "tag.sftcore.item.pipe_huge_fluid";

    @RegisterLanguage("Quadruple Fluid Pipe")
    private static final String PIPE_QUADRUPLE_FLUID = "tag.sftcore.item.pipe_quadruple_fluid";

    @RegisterLanguage("Nonuple Fluid Pipe")
    private static final String PIPE_NONUPLE_FLUID = "tag.sftcore.item.pipe_nonuple_fluid";

    @RegisterLanguage("Small Item Pipe")
    private static final String PIPE_SMALL_ITEM = "tag.sftcore.item.pipe_small_item";

    @RegisterLanguage("Normal Item Pipe")
    private static final String PIPE_NORMAL_ITEM = "tag.sftcore.item.pipe_normal_item";

    @RegisterLanguage("Large Item Pipe")
    private static final String PIPE_LARGE_ITEM = "tag.sftcore.item.pipe_large_item";

    @RegisterLanguage("Huge Item Pipe")
    private static final String PIPE_HUGE_ITEM = "tag.sftcore.item.pipe_huge_item";

    @RegisterLanguage("Small Restrictive Item Pipe")
    private static final String PIPE_SMALL_RESTRICTIVE = "tag.sftcore.item.pipe_small_restrictive";

    @RegisterLanguage("Normal Restrictive Item Pipe")
    private static final String PIPE_NORMAL_RESTRICTIVE = "tag.sftcore.item.pipe_normal_restrictive";

    @RegisterLanguage("Large Restrictive Item Pipe")
    private static final String PIPE_LARGE_RESTRICTIVE = "tag.sftcore.item.pipe_large_restrictive";

    @RegisterLanguage("Huge Restrictive Item Pipe")
    private static final String PIPE_HUGE_RESTRICTIVE = "tag.sftcore.item.pipe_huge_restrictive";

    @RegisterLanguage("16x Wire")
    private static final String WIRE_GT_HEX = "tag.sftcore.item.wire_gt_hex";

    @RegisterLanguage("8x Wire")
    private static final String WIRE_GT_OCTAL = "tag.sftcore.item.wire_gt_octal";

    @RegisterLanguage("4x Wire")
    private static final String WIRE_GT_QUADRUPLE = "tag.sftcore.item.wire_gt_quadruple";

    @RegisterLanguage("2x Wire")
    private static final String WIRE_GT_DOUBLE = "tag.sftcore.item.wire_gt_double";

    @RegisterLanguage("1x Wire")
    private static final String WIRE_GT_SINGLE = "tag.sftcore.item.wire_gt_single";

    @RegisterLanguage("16x Cable")
    private static final String CABLE_GT_HEX = "tag.sftcore.item.cable_gt_hex";

    @RegisterLanguage("8x Cable")
    private static final String CABLE_GT_OCTAL = "tag.sftcore.item.cable_gt_octal";

    @RegisterLanguage("4x Cable")
    private static final String CABLE_GT_QUADRUPLE = "tag.sftcore.item.cable_gt_quadruple";

    @RegisterLanguage("2x Cable")
    private static final String CABLE_GT_DOUBLE = "tag.sftcore.item.cable_gt_double";

    @RegisterLanguage("1x Cable")
    private static final String CABLE_GT_SINGLE = "tag.sftcore.item.cable_gt_single";

    @RegisterLanguage("Surface Rock")
    private static final String SURFACE_ROCK = "tag.sftcore.item.surface_rock";

    @RegisterLanguage("Liquid")
    private static final String LIQUID = "tag.sftcore.fluid.gtceu.liquid";

    @RegisterLanguage("Gas")
    private static final String GAS = "tag.sftcore.fluid.gtceu.gas";

    @RegisterLanguage("Plasma")
    private static final String PLASMA = "tag.sftcore.fluid.gtceu.plasma";

    @RegisterLanguage("Molten Fluid")
    private static final String MOLTEN = "tag.sftcore.fluid.gtceu.molten";

    private TagTranslation() {}

    public static MutableComponent translate(GenericGTTag tag) {
        if (tag.equals(GenericGTTag.EMPTY)) {
            return Component.translatable(EMPTY);
        }
        String key = switch (tag.type()) {
            case ITEM -> "tag.sftcore.item." + tag.value();
            case FLUID -> "tag.sftcore.fluid." + tag.value().replace(':', '.');
        };
        return Component.translatableWithFallback(key, FormattingUtil.toEnglishName(tag.name()));
    }
}
