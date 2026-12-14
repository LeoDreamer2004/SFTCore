package org.leodreamer.sftcore.common.item.mekterminal.builder.impl;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildContext;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildDimensions;
import org.leodreamer.sftcore.common.item.mekterminal.api.PlacementCandidate;
import org.leodreamer.sftcore.common.item.mekterminal.api.RelativeBuildPos;
import org.leodreamer.sftcore.common.item.mekterminal.builder.IPatternShapedBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import mekanism.common.registries.MekanismBlocks;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class SPSBuilder implements IPatternShapedBuilder {

    private static final RelativeBuildPos ANCHOR = new RelativeBuildPos(3, 0, 0);

    private static final Pattern PATTERN = Pattern.start()
        // y = 0
        .layer(
            "  XXX  ",
            " XGGGX ",
            "XGGGGGX",
            "XGGGGGX",
            "XGGGGGX",
            " XGGGX ",
            "  XXX  "
        )
        // y = 1
        .layer(
            " XGGGX ",
            "X     X",
            "G     G",
            "G     G",
            "G     G",
            "X     X",
            " XGGGX "
        )
        // y = 2
        .layer(
            "XGGGGGX",
            "G     G",
            "G     G",
            "G     G",
            "G     G",
            "G     G",
            "XGGGGGX"
        )
        // y = 3
        .layer(
            "XGGPGGX",
            "G     G",
            "G     G",
            "P     G",
            "G     G",
            "G  C  G",
            "XGGPGGX"
        )
        // y = 4
        .layer(
            "XGGGGGX",
            "G     G",
            "G     G",
            "G     G",
            "G     G",
            "G     G",
            "XGGGGGX"
        )
        // y = 5
        .layer(
            " XGGGX ",
            "X     X",
            "G     G",
            "G     G",
            "G     G",
            "X     X",
            " XGGGX "
        )
        // y = 6
        .layer(
            "  XXX  ",
            " XGGGX ",
            "XGGGGGX",
            "XGGGGGX",
            "XGGGGGX",
            " XGGGX ",
            "  XXX  "
        )
        .where('X', PlacementCandidate.simple(MekanismBlocks.SPS_CASING))
        .where('G', PlacementCandidate.simple(MekanismBlocks.STRUCTURAL_GLASS))
        .where(
            'P',
            (inv, pos) -> PlacementCandidate
                .anyOf(inv, MekanismBlocks.SPS_PORT, MekanismBlocks.STRUCTURAL_GLASS)
        )
        .where('C', PlacementCandidate.simple(MekanismBlocks.SUPERCHARGED_COIL))
        .build();

    @Override
    public ResourceLocation id() {
        return SFTCore.id("sps");
    }

    @Override
    public Block clickAt() {
        return MekanismBlocks.SPS_CASING.get();
    }

    @Override
    public BlockPos origin(
        BuildContext ctx,
        MekTerminalData data,
        BuildDimensions dimensions
    ) {
        return ANCHOR.minusTo(ctx.clicked());
    }

    @Override
    public Pattern pattern(MekTerminalData data) {
        return PATTERN;
    }
}
