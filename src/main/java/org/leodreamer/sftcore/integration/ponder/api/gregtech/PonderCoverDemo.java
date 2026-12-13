package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.item.IComponentItem;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.cover.ConveyorCover;
import com.gregtechceu.gtceu.common.cover.FacadeCover;
import com.gregtechceu.gtceu.common.cover.PumpCover;
import com.gregtechceu.gtceu.common.cover.ender.AbstractEnderLinkCover;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.item.behavior.CoverPlaceBehavior;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widgets.TextWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

/** A small workbench shared by the cover lessons. All positions are local to the storyboard. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderCoverDemo {

    public final SFTSceneBuilder scene;
    public final BlockPos host;
    public final BlockPos adjacent;
    public final BlockPos remote;
    public final Vec3 face;
    public final ItemStack item;
    private final SceneBuildingUtil util;
    private final Direction side;

    public PonderCoverDemo(SFTSceneBuilder scene, SceneBuildingUtil util, ItemLike item) {
        this(scene, util, item, Direction.NORTH);
    }

    public PonderCoverDemo(SFTSceneBuilder scene, SceneBuildingUtil util, ItemLike item, Direction side) {
        this.scene = scene;
        this.util = util;
        this.item = new ItemStack(item);
        this.side = side;
        host = util.grid().at(3, 1, 3);
        adjacent = host.relative(side);
        remote = host.west(3);
        face = util.vector().blockSurface(host, side);
        scene.scaleSceneView(0.8f);
        scene.showBasePlate(7, 4);
    }

    public void machine(MachineEntry<MachineDefinition> machine) {
        machine(host, machine);
        scene.focus(Vec3.atCenterOf(host).add(0, 0.25, 0), 2.4f);
        scene.idle(8);
    }

    public void machine(BlockPos pos, MachineEntry<MachineDefinition> machine) {
        var block = machine.getBlock();
        var state = block.defaultBlockState();
        var rotation = block.getRotationState();
        if (rotation != RotationState.NONE && rotation.property.getPossibleValues().contains(Direction.WEST)) {
            state = state.setValue(rotation.property, Direction.WEST);
        }
        place(pos, state);
    }

    public void place(BlockPos pos, BlockState state) {
        scene.world().setBlock(pos, state);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
    }

    public void wide() {
        scene.focus(Vec3.atCenterOf(host).lerp(Vec3.atCenterOf(remote), 0.5), 1.75f);
    }

    public void highlight(BlockPos pos, PonderPalette color) {
        scene.overlay().showOutline(color, pos, util.select().position(pos), 45);
    }

    public void caption(String text) {
        scene.text(80, text);
    }

    public void install(String text) {
        caption(text);
        scene.overlay().showControls(face, side == Direction.UP ? Pointing.DOWN : Pointing.UP, 30)
            .rightClick().withItem(item);
        scene.idle(30);
        attach(host, item, IO.OUT);
        scene.effects().indicateSuccess(host);
        scene.idle(60);
        scene.addKeyframe();
    }

    public void attach(BlockPos pos, ItemStack stack, IO io) {
        attach(pos, stack, io, side);
    }

    public void attach(BlockPos pos, ItemStack stack, IO io, Direction side) {
        attach(scene, pos, stack, io, side);
    }

    public static void attach(SFTSceneBuilder scene, BlockPos pos, ItemStack stack, IO io, Direction side) {
        var definition = definition(stack);
        scene.addInstruction(ponder -> {
            var machine = MetaMachine.getMachine(ponder.getWorld(), pos);
            if (machine == null) {
                return;
            }
            var container = machine.getCoverContainer();
            // Render a client-side snapshot. Running server placement hooks here would bind real networks.
            var cover = definition.createCoverBehavior(container, side);
            switch (cover) {
                case ConveyorCover conveyor -> conveyor.setIo(io);
                case PumpCover pump -> pump.setIo(io);
                case AbstractEnderLinkCover<?> link -> link.setIo(io);
                case FacadeCover facade -> facade.setFacadeState(Blocks.BRICKS.defaultBlockState());
                default -> {}
            }
            container.setCoverAtSide(cover, side);
            ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
        });
    }

    private static CoverDefinition definition(ItemStack stack) {
        for (var component : ((IComponentItem) stack.getItem()).getComponents()) {
            if (component instanceof CoverPlaceBehavior(Holder<CoverDefinition> cover)) {
                return cover.value();
            }
        }
        throw new IllegalArgumentException("Missing cover behavior for " + stack);
    }

    public void remove() {
        scene.addInstruction(ponder -> {
            var machine = MetaMachine.getMachine(ponder.getWorld(), host);
            if (machine != null) {
                machine.getCoverContainer().setCoverAtSide(null, side);
                ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw);
            }
        });
    }

    public void direction(IO io) {
        attach(host, item, io);
        readout(face, Component.translatable(io.getTooltip()));
    }

    public void volume(BlockPos tank, int amount) {
        readout(util.vector().blockSurface(tank, Direction.UP), Component.literal(amount + " mB"));
    }

    private void readout(Vec3 anchor, Component label) {
        scene.mui(
            anchor, 35, (level, tick) -> new ModularPanel<>("cover_readout")
                .background(GTGuiTextures.BACKGROUND)
                .child(new TextWidget<>(() -> label).size(72, 16).textAlign(Alignment.Center))
                .coverChildren()
        );
    }

    public void tool(GTToolType type) {
        var material = type == GTToolType.SOFT_MALLET ? GTMaterials.Rubber : GTMaterials.Steel;
        scene.overlay().showControls(face, Pointing.DOWN, 35).rightClick().withItem(ToolHelper.get(type, material));
    }

    public void sample(BlockPos pos, ItemStack stack) {
        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.UP), Pointing.DOWN, 35)
            .showing(SFTSceneBuilder.countedItem(stack));
    }

    public PonderPipeFlow flow(BlockPos source, BlockPos target) {
        return new PonderPipeFlow(List.of(Vec3.atCenterOf(source), Vec3.atCenterOf(target)), 25);
    }

    public void lamp(boolean lit) {
        scene.world().setBlock(adjacent, Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, lit));
        if (lit) {
            scene.effects().indicateRedstone(adjacent);
        }
    }
}
