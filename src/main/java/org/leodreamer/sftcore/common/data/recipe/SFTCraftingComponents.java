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
        conductor(UHV, STARWEAVE);
        conductor(UEV, SCANDIUM_STARWEAVE);
        heating(UHV, EVERBURN_ALLOY);
        heating(UEV, HAFNIUM_DIBORIDE);

        for (int tier : tiersBetween(UHV, UEV)) {
            ROD_ELECTROMAGNETIC.add(tier, rodLong, SamariumMagnetic);
            PIPE_NORMAL.add(tier, pipeNormalFluid, Neutronium);
            SAWBLADE.add(tier, toolHeadBuzzSaw, Neutronium);
        }
        VOLTAGE_COIL.add(UHV, SFTItems.VOLTAGE_COIL_UHV.asStack());
        FRAME.add(UHV, frameGt, ECLIPSE_STEEL);
        ROTOR.add(UHV, rotor, ECLIPSE_STEEL);

        VOLTAGE_COIL.add(UEV, SFTItems.VOLTAGE_COIL_UEV.asStack());
        PLATE.add(UEV, plate, DOPED_ASTERIUM);
        HULL_PLATE.add(UEV, plate, PEEK);
        FRAME.add(UEV, frameGt, HASTELLOY_E_20);
        ROTOR.add(UEV, rotor, HASTELLOY_E_20);
        GLASS.add(UEV, GTBlocks.FUSION_GLASS.asStack());
        GRINDER.add(UEV, GTItems.COMPONENT_GRINDER_TUNGSTEN.asStack());
        ROD_MAGNETIC.add(UEV, block, SamariumMagnetic);
        ROD_RADIOACTIVE.add(UEV, rod, ECLIPSIUM);
        PIPE_REACTOR.add(UEV, pipeLargeFluid, Neutronium);
        PIPE_LARGE.add(UEV, pipeLargeFluid, Neutronium);
        PIPE_NONUPLE.add(UEV, pipeNonupleFluid, Neutronium);
        CRATE.add(UEV, GTMachines.SUPER_CHEST[HV].asStack());
        DRUM.add(UEV, GTMachines.SUPER_TANK[HV].asStack());
        POWER_COMPONENT.add(UEV, GTItems.ULTRA_HIGH_POWER_INTEGRATED_CIRCUIT.asStack());

        // GT's generic hull pattern otherwise falls back to iron, wood and red alloy.
        PLATE.add(UIV, plate, ECLIPSE_STEEL);
        HULL_PLATE.add(UIV, plate, ZIRCONIA);
        CABLE.add(UIV, cableGtDouble, SCANDIUM_STARWEAVE);
    }

    private static void heating(int tier, MaterialRegistryEntry material) {
        COIL_HEATING.add(tier, wireGtDouble, material);
        COIL_HEATING_DOUBLE.add(tier, wireGtQuadruple, material);
        ROD_DISTILLATION.add(tier, spring, material);
    }

    private static void conductor(int tier, MaterialRegistryEntry metal) {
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

        // The UHV transformer now has a distinct UEV winding. Keep UV transformers on europium.
        CABLE_TIER_UP.add(tier, cableGtSingle, SCANDIUM_STARWEAVE);
        CABLE_TIER_UP_DOUBLE.add(tier, cableGtDouble, SCANDIUM_STARWEAVE);
        CABLE_TIER_UP_QUAD.add(tier, cableGtQuadruple, SCANDIUM_STARWEAVE);
        CABLE_TIER_UP_OCT.add(tier, cableGtOctal, SCANDIUM_STARWEAVE);
        CABLE_TIER_UP_HEX.add(tier, cableGtHex, SCANDIUM_STARWEAVE);
        SMALL_SPRING_TRANSFORMER.add(tier, springSmall, metal);
        SPRING_TRANSFORMER.add(tier, spring, SCANDIUM_STARWEAVE);
    }
}
