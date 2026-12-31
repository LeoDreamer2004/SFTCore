package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTItems;

import com.gregtechceu.gtceu.data.recipe.event.CraftingComponentModificationEvent;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.UHV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Neutronium;
import static com.gregtechceu.gtceu.common.data.GTMaterials.SamariumMagnetic;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.ECLIPSE_STEEL;
import static org.leodreamer.sftcore.common.data.SFTMaterials.EVERBURN_ALLOY;
import static org.leodreamer.sftcore.common.data.SFTMaterials.STARWEAVE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTCraftingComponents {

    private SFTCraftingComponents() {}

    @SubscribeEvent
    public static void register(CraftingComponentModificationEvent ignored) {
        CABLE.add(UHV, cableGtSingle, STARWEAVE);
        CABLE_DOUBLE.add(UHV, cableGtDouble, STARWEAVE);
        CABLE_QUAD.add(UHV, cableGtQuadruple, STARWEAVE);
        CABLE_OCT.add(UHV, cableGtOctal, STARWEAVE);
        CABLE_HEX.add(UHV, cableGtHex, STARWEAVE);

        // Both windings of UHV transformers use the new conductor. UV transformers still use europium.
        CABLE_TIER_UP.add(UHV, cableGtSingle, STARWEAVE);
        CABLE_TIER_UP_DOUBLE.add(UHV, cableGtDouble, STARWEAVE);
        CABLE_TIER_UP_QUAD.add(UHV, cableGtQuadruple, STARWEAVE);
        CABLE_TIER_UP_OCT.add(UHV, cableGtOctal, STARWEAVE);
        SMALL_SPRING_TRANSFORMER.add(UHV, springSmall, STARWEAVE);
        SPRING_TRANSFORMER.add(UHV, spring, STARWEAVE);

        WIRE_ELECTRIC.add(UHV, wireGtSingle, STARWEAVE);
        WIRE_QUAD.add(UHV, wireGtQuadruple, STARWEAVE);
        WIRE_OCT.add(UHV, wireGtOctal, STARWEAVE);
        WIRE_HEX.add(UHV, wireGtHex, STARWEAVE);
        COIL_ELECTRIC.add(UHV, wireGtOctal, STARWEAVE);
        ROD_ELECTROMAGNETIC.add(UHV, rodLong, SamariumMagnetic);
        VOLTAGE_COIL.add(UHV, SFTItems.VOLTAGE_COIL_UHV.asStack());

        COIL_HEATING.add(UHV, wireGtDouble, EVERBURN_ALLOY);
        COIL_HEATING_DOUBLE.add(UHV, wireGtQuadruple, EVERBURN_ALLOY);
        ROD_DISTILLATION.add(UHV, spring, EVERBURN_ALLOY);

        FRAME.add(UHV, frameGt, ECLIPSE_STEEL);
        ROTOR.add(UHV, rotor, ECLIPSE_STEEL);
        PIPE_NORMAL.add(UHV, pipeNormalFluid, Neutronium);
        SAWBLADE.add(UHV, toolHeadBuzzSaw, Neutronium);
    }
}
