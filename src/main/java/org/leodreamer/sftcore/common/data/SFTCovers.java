package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.cover.AccelerateCover;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;

import com.tterrag.registrate.util.entry.RegistryEntry;

import java.util.Arrays;
import java.util.List;

public final class SFTCovers {

    public static final List<RegistryEntry<CoverDefinition, CoverDefinition>> ACCELERATE_COVERS = Arrays
        .stream(AccelerateCover.TIERS)
        .mapToObj(
            tier -> SFTCore.REGISTRATE.cover(
                GTValues.VN[tier].toLowerCase() + "_accelerate_cover",
                (a, b, c) -> new AccelerateCover(a, b, c, tier)
            )
        )
        .toList();

    public static void init() {}
}
