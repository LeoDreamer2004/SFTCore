package org.leodreamer.sftcore.integration.ponder.scene.mek;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import mekanism.common.registries.MekanismItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.createmod.ponder.api.scene.SelectionUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;

import javax.annotation.ParametersAreNonnullByDefault;

/** Partition the saved structure when compiling the storyboard. Playback only reveals finished sections. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MekStructure {

    private static final int READ_TICKS = 80;
    private static final int SLIDE_TICKS = 16;

    private final SFTSceneBuilder scene;
    private final SelectionUtil select;
    private final Map<BlockPos, BlockState> hidden = new HashMap<>();

    MekStructure(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        select = util.select();
        // Ponder also compiles the text without a world during language generation.
        var world = scene.getScene().getWorld();
        if (world != null) {
            world.getBlockMap().forEach((pos, state) -> {
                if (pos.getY() > 0 && !state.isAir()) {
                    hidden.put(pos, state);
                }
            });
        }
        scene.addInstruction(ponder -> {
            var bounds = ponder.getBounds();
            var window = Minecraft.getInstance().getWindow();
            // At Ponder's default angle, a block projects to 42 px across and at most 25 px
            // vertically per axis. Reserve space for the captions and playback controls.
            int side = bounds.getXSpan();
            int height = bounds.getYSpan();
            float horizontal = window.getGuiScaledWidth() * 0.45f / (42 * side);
            float vertical = (window.getGuiScaledHeight() - 112f) / (25 * (side + height));
            scene.scaleSceneView(Math.min(1, Math.min(horizontal, vertical)));
            scene.setSceneOffsetY(1 - height / 2f);
        });
        scene.showBasePlate();
        scene.idle(SLIDE_TICKS);
    }

    Selection show(Block block) {
        return reveal((pos, state) -> state.is(block));
    }

    Selection show(Selection area) {
        return reveal((pos, state) -> area.test(pos));
    }

    void shell(Block casing, Block glass) {
        // Connected glass can look like an open hole. Outline just the near window, excluding ports.
        int front = hidden.entrySet().stream()
            .filter(entry -> entry.getValue().is(glass))
            .mapToInt(entry -> entry.getKey().getZ())
            .min().orElse(0);
        var window = matching((pos, state) -> pos.getZ() == front && state.is(glass));
        reveal((pos, state) -> state.is(casing) || state.is(glass));
        scene.overlay().showOutline(PonderPalette.INPUT, window, window, READ_TICKS);
    }

    private Selection matching(BiPredicate<BlockPos, BlockState> match) {
        // Ponder has no empty selection factory. Start with an empty compound, including during datagen.
        var origin = select.position(BlockPos.ZERO);
        var section = origin.substract(origin);
        for (var entry : hidden.entrySet()) {
            if (match.test(entry.getKey(), entry.getValue())) {
                section = section.add(select.position(entry.getKey()));
            }
        }
        return section;
    }

    private Selection reveal(BiPredicate<BlockPos, BlockState> match) {
        var section = matching(match);
        section.forEach(hidden::remove);
        scene.world().showSection(section, Direction.DOWN);
        scene.idle(SLIDE_TICKS);
        return section;
    }

    void explain(String text) {
        scene.text(READ_TICKS, text);
        scene.idle(READ_TICKS + 5);
    }

    void highlight(Selection part, PonderPalette color, String text) {
        scene.overlay().showOutlineWithText(part, READ_TICKS).colored(color).text(text);
        scene.idle(READ_TICKS + 5);
    }

    void ports(Selection inputs, Selection outputs, String text) {
        scene.overlay().showOutline(PonderPalette.INPUT, inputs, inputs, READ_TICKS);
        scene.overlay().showOutline(PonderPalette.OUTPUT, outputs, outputs, READ_TICKS);
        explain(text);
    }

    void configure(BlockPos port) {
        scene.overlay().showControls(port.getCenter(), Pointing.RIGHT, 40)
            .rightClick().whileSneaking().withItem(MekanismItems.CONFIGURATOR.asStack());
        scene.idle(45);
    }

    void use(BlockPos target, ItemStack item) {
        scene.overlay().showControls(target.getCenter(), Pointing.RIGHT, 40)
            .rightClick().withItem(item);
        scene.idle(45);
    }
}
