package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.mixin.gregtech.client.PatternPreviewRendererAccessor;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.lang.ref.WeakReference;

import javax.annotation.ParametersAreNonnullByDefault;

@OnlyIn(Dist.CLIENT)
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class TerminalPreview extends MutableSchema {

    private final WeakReference<ClientLevel> world = new WeakReference<>(Minecraft.getInstance().level);

    private TerminalPreview(Long2ReferenceMap<BlockState> blocks) {
        super(blocks);
    }

    public static void show(BlockPos origin, Long2ReferenceMap<BlockState> blocks) {
        var renderer = PatternPreviewRenderer.INSTANCE;
        var access = (PatternPreviewRendererAccessor) renderer;
        var schema = access.sftcore$schema();
        if (
            !(schema instanceof TerminalPreview current) || !current.world.refersTo(Minecraft.getInstance().level) ||
                !schema.getBlocks().equals(blocks)
        ) {
            schema = new TerminalPreview(blocks);
            // GTM cycles by origin alone. A different layout at the same origin must start on the whole model.
            access.sftcore$setControllerPos(null);
        }
        renderer.showPreviewCycleLevel(origin, schema, ConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
    }
}
