package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.integration.mek.PrismaticPipe;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import mekanism.client.render.transmitter.RenderMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public final class SFTBlockEntities {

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
