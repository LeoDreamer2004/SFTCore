package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;
import org.leodreamer.sftcore.common.block.VoidPortalBlockEntity;
import org.leodreamer.sftcore.integration.ftbquests.QuestDetectorBlockEntity;
import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import appeng.api.AECapabilities;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import mekanism.client.render.transmitter.RenderMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTBlockEntities {

    public static final BlockEntityEntry<OpticalFiberBlockEntity> OPTICAL_FIBER_PIPE = REGISTRATE
        .blockEntity(SFTBlocks.OPTICAL_FIBER_PIPE.getId().getPath(), OpticalFiberBlockEntity::new)
        .validBlock(SFTBlocks.OPTICAL_FIBER_PIPE)
        .register();

    public static final BlockEntityEntry<VoidPortalBlockEntity> VOID_PORTAL = REGISTRATE
        .blockEntity(SFTBlocks.VOID_PORTAL.getId().getPath(), VoidPortalBlockEntity::new)
        .validBlock(SFTBlocks.VOID_PORTAL)
        .register();

    public static final BlockEntityEntry<QuestDetectorBlockEntity> ME_QUEST_DETECTOR = REGISTRATE
        .blockEntity(SFTBlocks.ME_QUEST_DETECTOR.getId().getPath(), QuestDetectorBlockEntity::new)
        .validBlock(SFTBlocks.ME_QUEST_DETECTOR)
        .registerCapability(
            event -> event.registerBlockEntity(
                AECapabilities.IN_WORLD_GRID_NODE_HOST, SFTBlockEntities.ME_QUEST_DETECTOR.get(),
                (detector, side) -> detector
            )
        )
        .register();

    public static final BlockEntityEntry<TileEntityMechanicalPipe> PRISMATIC_MECHANICAL_PIPE = REGISTRATE
        .<TileEntityMechanicalPipe>blockEntity(
            SFTBlocks.PRISMATIC_MECHANICAL_PIPE.getId().getPath(),
            (type, pos, state) -> new TileEntityMechanicalPipe(SFTBlocks.PRISMATIC_MECHANICAL_PIPE, pos, state)
        )
        .validBlock(SFTBlocks.PRISMATIC_MECHANICAL_PIPE)
        .registerCapability(PrismaticPipe::registerCapabilities)
        .renderer(() -> RenderMechanicalPipe::new)
        .register();

    private SFTBlockEntities() {}

    public static void init() {}
}
