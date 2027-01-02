package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;

import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.data.recipe.event.CraftingComponentModificationEvent;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Neutronium;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SamariumMagnetic;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTCraftingComponents {

    private SFTCraftingComponents() {}

    @SubscribeEvent
    public static void register(CraftingComponentModificationEvent ignored) {
        conductor(UHV, STARWEAVE, SCANDIUM_STARWEAVE);
        conductor(UEV, SCANDIUM_STARWEAVE, MAGNETARIUM_STARWEAVE);
        conductor(UIV, MAGNETARIUM_STARWEAVE, MAGNETARIUM_STARWEAVE);
        heating(UHV, EVERBURN_ALLOY);
        heating(UEV, HAFNIUM_DIBORIDE);
        heating(UIV, RHENIUM_HAFNIUM_DIBORIDE);

        for (int tier : tiersBetween(UHV, UIV)) {
            ROD_ELECTROMAGNETIC.add(tier, rodLong, SamariumMagnetic);
            PIPE_NORMAL.add(tier, pipeNormalFluid, Neutronium);
            SAWBLADE.add(tier, toolHeadBuzzSaw, Neutronium);
        }

        mechanical(UHV, ECLIPSE_STEEL);
        mechanical(UEV, HASTELLOY_E_20);
        mechanical(UIV, IRIDIUM_ECLIPSE_STEEL);

        VOLTAGE_COIL.add(UHV, SFTItems.VOLTAGE_COIL_UHV.asStack());
        VOLTAGE_COIL.add(UEV, SFTItems.VOLTAGE_COIL_UEV.asStack());
        VOLTAGE_COIL.add(UIV, SFTItems.VOLTAGE_COIL_UIV.asStack());

        PLATE.add(UEV, plate, DOPED_ASTERIUM);
        HULL_PLATE.add(UEV, plate, PEEK);
        PLATE.add(UIV, plate, IRIDIUM_ECLIPSE_STEEL);
        HULL_PLATE.add(UIV, plate, ZIRCONIA);

        for (int tier : tiersBetween(UEV, UIV)) {
            GLASS.add(tier, GTBlocks.FUSION_GLASS.asStack());
            GRINDER.add(tier, GTItems.COMPONENT_GRINDER_TUNGSTEN.asStack());
            ROD_MAGNETIC.add(tier, block, SamariumMagnetic);
            ROD_RADIOACTIVE.add(tier, rod, ECLIPSIUM);
            PIPE_REACTOR.add(tier, pipeLargeFluid, Neutronium);
            PIPE_LARGE.add(tier, pipeLargeFluid, Neutronium);
            PIPE_NONUPLE.add(tier, pipeNonupleFluid, Neutronium);
            CRATE.add(tier, GTMachines.SUPER_CHEST[HV].asStack());
            DRUM.add(tier, GTMachines.SUPER_TANK[HV].asStack());
            POWER_COMPONENT.add(tier, GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT.asStack());
        }
    }

    private static void mechanical(int tier, MaterialRegistryEntry material) {
        FRAME.add(tier, frameGt, material);
        ROTOR.add(tier, rotor, material);
    }

    private static void heating(int tier, MaterialRegistryEntry material) {
        COIL_HEATING.add(tier, wireGtDouble, material);
        COIL_HEATING_DOUBLE.add(tier, wireGtQuadruple, material);
        ROD_DISTILLATION.add(tier, spring, material);
    }

    private static void conductor(int tier, MaterialRegistryEntry metal, MaterialRegistryEntry secondary) {
        CABLE.add(tier, cableGtSingle, metal);
        CABLE_DOUBLE.add(tier, cableGtDouble, metal);
        CABLE_QUAD.add(tier, cableGtQuadruple, metal);
        CABLE_OCT.add(tier, cableGtOctal, metal);
        CABLE_HEX.add(tier, cableGtHex, metal);
        WIRE_ELECTRIC.add(tier, wireGtSingle, metal);
        WIRE_QUAD.add(tier, wireGtQuadruple, metal);
        WIRE_OCT.add(tier, wireGtOctal, metal);
        WIRE_HEX.add(tier, wireGtHex, metal);
        COIL_ELECTRIC.add(tier, wireGtOctal, metal);
        SPRING.add(tier, spring, metal);

        // The highest available transformer uses its own conductor on both sides.
        CABLE_TIER_UP.add(tier, cableGtSingle, secondary);
        CABLE_TIER_UP_DOUBLE.add(tier, cableGtDouble, secondary);
        CABLE_TIER_UP_QUAD.add(tier, cableGtQuadruple, secondary);
        CABLE_TIER_UP_OCT.add(tier, cableGtOctal, secondary);
        CABLE_TIER_UP_HEX.add(tier, cableGtHex, secondary);
        SMALL_SPRING_TRANSFORMER.add(tier, springSmall, metal);
        SPRING_TRANSFORMER.add(tier, spring, secondary);
    }
}
