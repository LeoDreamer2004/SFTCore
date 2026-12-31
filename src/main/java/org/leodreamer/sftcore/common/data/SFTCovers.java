package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.cover.AccelerateCover;
import org.leodreamer.sftcore.common.cover.AdvancedWirelessTransferCover;
import org.leodreamer.sftcore.common.cover.CreativeEnergyCover;
import org.leodreamer.sftcore.common.cover.ProgrammableCover;
import org.leodreamer.sftcore.common.cover.WirelessEnergyReceiveCover;
import org.leodreamer.sftcore.common.cover.WirelessTransferCover;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.client.renderer.cover.SimpleCoverRenderer;

import net.minecraft.core.Holder;

import com.tterrag.registrate.util.entry.RegistryEntry;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTCovers {

    public static final List<RegistryEntry<CoverDefinition, CoverDefinition>> ACCELERATE_COVERS = Arrays
        .stream(AccelerateCover.TIERS)
        .mapToObj(
            tier -> SFTCore.REGISTRATE.cover(
                GTValues.VN[tier].toLowerCase() + "_accelerate_cover", (a, b, c) -> new AccelerateCover(a, b, c, tier)
            )
        ).toList();

    public static void init() {}

    public static final int[] WIRELESS_COVER_TIERS = GTValues.tiersBetween(GTValues.LV, GTValues.UHV);

    public static final Holder<CoverDefinition> CREATIVE_ENERGY = REGISTRATE.cover(
        "creative_energy", CreativeEnergyCover::new,
        () -> () -> new SimpleCoverRenderer(SFTCore.id("block/cover/overlay_creative_energy"))
    );

    public static final Holder<CoverDefinition> WIRELESS_ITEM_TRANSFER = REGISTRATE.cover(
        "wireless_item_transfer",
        (
            holder, coverable, side
        ) -> new WirelessTransferCover(holder, coverable, side, WirelessTransferCover.TRANSFER_ITEM),
        () -> () -> new SimpleCoverRenderer(SFTCore.id("block/cover/overlay_wireless_item_transfer"))
    );

    public static final Holder<CoverDefinition> WIRELESS_FLUID_TRANSFER = REGISTRATE.cover(
        "wireless_fluid_transfer",
        (
            holder, coverable, side
        ) -> new WirelessTransferCover(holder, coverable, side, WirelessTransferCover.TRANSFER_FLUID),
        () -> () -> new SimpleCoverRenderer(SFTCore.id("block/cover/overlay_wireless_fluid_transfer"))
    );

    public static final Holder<CoverDefinition> ADVANCED_WIRELESS_ITEM_TRANSFER = REGISTRATE.cover(
        "advanced_wireless_item_transfer",
        (
            holder, coverable, side
        ) -> new AdvancedWirelessTransferCover(holder, coverable, side, WirelessTransferCover.TRANSFER_ITEM),
        () -> () -> new SimpleCoverRenderer(SFTCore.id("block/cover/overlay_wireless_item_transfer"))
    );

    public static final Holder<CoverDefinition> ADVANCED_WIRELESS_FLUID_TRANSFER = REGISTRATE.cover(
        "advanced_wireless_fluid_transfer",
        (
            holder, coverable, side
        ) -> new AdvancedWirelessTransferCover(holder, coverable, side, WirelessTransferCover.TRANSFER_FLUID),
        () -> () -> new SimpleCoverRenderer(SFTCore.id("block/cover/overlay_wireless_fluid_transfer"))
    );

    public static final Holder<CoverDefinition>[] WIRELESS_ENERGY_RECEIVE = registerTieredWirelessCover(
        "wireless_energy_receive", 1, WIRELESS_COVER_TIERS
    );

    public static final Holder<CoverDefinition>[] WIRELESS_ENERGY_RECEIVE_4A = registerTieredWirelessCover(
        "4a_wireless_energy_receive", 4, WIRELESS_COVER_TIERS
    );

    @SuppressWarnings("unchecked")
    public static Holder<CoverDefinition>[] registerTieredWirelessCover(String id, int amperage, int[] tiers) {
        return Arrays.stream(tiers).mapToObj(tier -> {
            var name = id + "." + GTValues.VN[tier].toLowerCase(Locale.ROOT);
            return REGISTRATE.cover(
                name,
                (holder, coverable, side) -> new WirelessEnergyReceiveCover(holder, coverable, side, tier, amperage),
                () -> () -> new SimpleCoverRenderer(
                    SFTCore.id("block/cover/overlay_" + (amperage == 1 ? "" : "4a_") + "wireless_energy_receive")
                )
            );
        }).toArray(Holder[]::new);
    }

    public static final Holder<CoverDefinition> PROGRAMMABLE_COVER = REGISTRATE.cover(
        "programmable_cover", ProgrammableCover::new,
        () -> () -> new SimpleCoverRenderer(GTCEu.id("item/programmed_circuit/1"))
    );
}
