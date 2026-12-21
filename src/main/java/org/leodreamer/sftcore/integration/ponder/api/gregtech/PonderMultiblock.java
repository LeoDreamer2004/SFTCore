package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.part.KineticInputPartMachine;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.mui.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.simibubi.create.AllBlocks;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import lombok.Getter;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine.DEFAULT_STRUCTURE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_FORMED;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderMultiblock {

    // BlockPos sorts by height first, so supports are placed before attached blocks.
    private final Map<BlockPos, BlockState> shell = new TreeMap<>();
    private final BoundingBox bounds;
    private final Direction front;
    @Getter
    private final BlockPos controller;

    /** Place an exact build, including its ports, with offsets relative to the controller. */
    public PonderMultiblock(Map<BlockPos, BlockState> layout, BlockPos controller, Direction front) {
        this.controller = controller;
        this.front = front;
        layout.forEach((offset, state) -> shell.put(controller.offset(offset), state));
        bounds = BoundingBox.encapsulatingPositions(shell.keySet()).orElseThrow();
    }

    public PonderMultiblock(MultiblockMachineDefinition definition, BlockPos origin, Direction front, Block casing) {
        this.front = front;
        var pattern = (BlockPattern) definition.getStructurePatterns().get(DEFAULT_STRUCTURE).get();
        var repeats = new Int2IntArrayMap();
        for (int i = 0; i < pattern.getSlices().length; i++) {
            repeats.put(i, pattern.getSlices()[i].getMinRepeats());
        }

        // Use GTM's preview orientation, but leave the terminal's hatch positions for the scene to fill.
        var info = new MultiblockSchemaInfo(definition);
        info.setIgnorePreviewCount(true);
        var blocks = new HashMap<BlockPos, BlockInfo>();
        AbstractStructureHelper.blockPattern(repeats).populate(info, blocks, pattern, null, front, Direction.UP, false);
        blocks.forEach((pos, block) -> {
            if (block.nonAir()) {
                var state = block.getBlockState();
                if (state.getBlock() instanceof MetaMachineBlock && !state.is(definition.getBlock())) {
                    state = casing.defaultBlockState();
                }
                shell.put(pos.offset(origin), state);
            }
        });
        controller = shell.entrySet().stream().filter(entry -> entry.getValue().is(definition.getBlock()))
            .findFirst().orElseThrow().getKey();
        bounds = BoundingBox.encapsulatingPositions(shell.keySet()).orElseThrow();
    }

    public void placeController(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.world().setBlock(controller, shell.get(controller));
        scene.world().showSection(util.select().position(controller), Direction.DOWN);
    }

    public Selection getBody(SceneBuildingUtil util) {
        var body = util.select().position(controller);
        for (var pos : shell.keySet()) {
            body = body.add(util.select().position(pos));
        }
        return body;
    }

    public void preview(SFTSceneBuilder scene, SceneBuildingUtil util, int ticks) {
        var body = getBody(util).substract(util.select().position(controller));
        scene.world().setBlocks(body, Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
        scene.world().showSection(body, Direction.DOWN);
        scene.idle(ticks);
        scene.world().hideSection(body, Direction.UP);
        scene.idle(20);
    }

    public void placeBlocks(SFTSceneBuilder scene) {
        scene.addInstruction(ponder -> shell.forEach(ponder.getWorld()::setBlockAndUpdate));
    }

    public void build(SFTSceneBuilder scene, SceneBuildingUtil util, int layerTicks, BlockPos... placed) {
        placeBlocks(scene);
        var visible = util.select().position(controller);
        for (var pos : placed) {
            visible = visible.add(util.select().position(pos));
        }
        for (int y = bounds.minY(); y <= bounds.maxY(); y++) {
            var layer = util.select().fromTo(bounds.minX(), y, bounds.minZ(), bounds.maxX(), y, bounds.maxZ());
            scene.world().showSection(layer.substract(visible), Direction.DOWN);
            scene.idle(layerTicks);
        }
    }

    public void install(SFTSceneBuilder scene, Selection positions, MetaMachineBlock part) {
        scene.world().setBlocks(positions, part.defaultBlockState().setValue(part.getRotationState().property, front));
    }

    public void focus(SFTSceneBuilder scene, Selection ports) {
        scene.focus(ports.getCenter().relative(front, 0.5).add(0, 0.6, 0), 2.2f);
    }

    public void feed(
        SFTSceneBuilder scene, PonderGTRecipePanel panel, RecipeCapability<?> cap, int index,
        BlockPos port, Pointing direction, int ticks
    ) {
        showPort(scene, panel, IO.IN, cap, index, port, direction, ticks);
    }

    public void showPort(
        SFTSceneBuilder scene, PonderGTRecipePanel panel, IO io, RecipeCapability<?> cap, int index,
        BlockPos port, Pointing direction, int ticks
    ) {
        var target = Vec3.atCenterOf(port).relative(front, 0.5);
        var color = io == IO.IN ? PonderPalette.INPUT : PonderPalette.OUTPUT;
        scene.overlay().chaseBoundingBoxOutline(color, port, new AABB(port), ticks + 10);
        var bubble = scene.overlay().showControls(target, direction, ticks);
        scene.addInstruction(ponder -> panel.showContent(ponder.getWorld(), io, cap, index, bubble));
    }

    public Selection connectShaft(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos input) {
        var shafts = util.select().fromTo(input.relative(front), input.relative(front, 2));
        scene.world()
            .setBlocks(shafts, AllBlocks.SHAFT.getDefaultState().setValue(BlockStateProperties.AXIS, front.getAxis()));
        scene.world().showSection(shafts, front.getOpposite());
        scene.idle(15);
        return shafts;
    }

    public void drive(SFTSceneBuilder scene, BlockPos input, Selection shafts, int rpm) {
        scene.world().setKineticSpeed(shafts, rpm);
        scene.world().modifyBlockEntity(
            input, KineticInputPartMachine.class,
            hatch -> hatch.onKineticStatsChanged(rpm, rpm, false)
        );
        scene.effects().rotationSpeedIndicator(input.relative(front));
    }

    public void invalidate(SFTSceneBuilder scene) {
        scene.addInstruction(ponder -> {
            if (ponder.getWorld().getBlockEntity(controller) instanceof MultiblockControllerMachine machine) {
                machine.invalidateStructure();
                ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
            }
        });
    }

    public void form(SFTSceneBuilder scene) {
        form(scene, controller);
    }

    public static void form(SFTSceneBuilder scene, BlockPos controller) {
        scene.addInstruction(ponder -> {
            if (!(ponder.getWorld().getBlockEntity(controller) instanceof MultiblockControllerMachine machine)) {
                SFTCore.LOGGER.warn("Missing Ponder multiblock controller at {}", controller);
                return;
            }
            var pattern = machine.checkDefaultStructurePattern();
            if (pattern.getState().isValid() && !pattern.hasErrors()) {
                machine.formStructure(DEFAULT_STRUCTURE);
                // Ponder has no server sync to refresh the controller model after a rebuild.
                var state = machine.getRenderState();
                if (state.hasProperty(IS_FORMED)) {
                    machine.setRenderState(state.setValue(IS_FORMED, machine.isFormed()));
                }
                ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
            }
            if (!pattern.getState().isValid() || pattern.hasErrors() || !machine.isFormed()) {
                var errors = pattern.getErrors().stream().map(error -> {
                    String reason = error instanceof PatternStringError message ? message.getComponent().getString() :
                        error.getClass().getSimpleName();
                    return reason + " at " + error.pos();
                }).toList();
                SFTCore.LOGGER.warn(
                    "Could not form Ponder multiblock {} at {}: {} {}", machine.getDefinition().getId(),
                    controller, pattern.getState(), errors
                );
            }
        });
    }
}
