package org.leodreamer.sftcore.integration.ponder.scene.gregtech.steam;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderBoilerPanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.mekanism.PonderMechanicalPipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.steam.SimpleSteamMachine;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.registries.MekanismItems;
import net.blay09.mods.cookingforblockheads.block.ModBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.SMALL_BOILERS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.STEAM_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class GTSteamScenes {

    @PonderScene(groups = SMALL_BOILERS, file = "ponder_gt_base")
    public static void smallBoiler(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("small_boiler", "Keeping a Small Steam Boiler Supplied");
        var select = util.select();
        var boiler = util.grid().at(1, 1, 3);
        var sink = boiler.east(4);
        var pipe = new PonderMechanicalPipe(sink.west(), Direction.WEST, 3);
        var inlet = util.vector().blockSurface(pipe.start(), Direction.EAST);
        var top = util.vector().blockSurface(boiler, Direction.UP);
        var state = GTMachines.STEAM_SOLID_BOILER.left().getBlock().defaultBlockState();
        scene.setSceneOffsetY(-0.5f);
        scene.scaleSceneView(0.85f);
        scene.showBasePlate(7, 3);
        scene.world().setBlock(boiler, state);
        scene.world().showSection(select.position(boiler), Direction.DOWN);
        scene.idle(20);
        scene.world().setBlock(sink, ModBlocks.sink.defaultBlockState());
        scene.world().showSection(select.position(sink), Direction.DOWN);
        scene.idle(15);
        scene.text(70, "Start with water, not fuel. This sink provides an unlimited supply.")
            .pointAt(Vec3.atCenterOf(sink)).placeNearTarget();
        scene.idle(80);

        scene.addKeyframe();
        pipe.place(scene, util);
        scene.idle(20);
        scene.focus(inlet.add(0, 0.4, 0), 1.8f);
        scene.text(85, "Sneak and right-click the pipe end touching the sink with a Configurator until it says Pull.")
            .pointAt(inlet);
        for (var mode : new ConnectionType[] { ConnectionType.PUSH, ConnectionType.PULL }) {
            scene.overlay().showControls(inlet, Pointing.DOWN, 25).rightClick().whileSneaking()
                .withItem(MekanismItems.CONFIGURATOR.asStack());
            scene.idle(20);
            pipe.inlet(scene, mode);
            scene.idle(20);
        }
        scene.idle(15);
        scene.resetFocus();
        scene.text(65, "Check the intake at the sink and the water inside the mechanical pipes.")
            .colored(PonderPalette.BLUE).pointAt(inlet).placeNearTarget();
        for (int i = 1; i <= 10; i++) {
            pipe.waterLevel(scene, i / 10f);
            scene.idle(3);
        }
        scene.idle(45);

        scene.addKeyframe();
        scene.focus(top, 1.4f);
        scene.overlay().showControls(top, Pointing.DOWN, 35).rightClick().withItem(new ItemStack(Items.COAL));
        scene.text(45, "Once the boiler has water, add fuel.");
        scene.idle(55);
        scene.world().setMachineWorking(boiler, true);
        scene.mui(top, 80, PonderBoilerPanel.HEATING);
        scene.idle(14);
        scene.effects().emitParticles(
            top, scene.effects().simpleParticleEmitter(
                ParticleTypes.CLOUD,
                new Vec3(0, 0.04, 0)
            ), 0.2f, 65
        );
        scene.idle(76);
        scene.text(75, "At 100 degrees the boiler starts producing steam. More heat means more steam.")
            .pointAt(top).placeNearTarget();
        scene.idle(85);

        scene.addKeyframe();
        scene.resetFocus();
        pipe.inlet(scene, ConnectionType.NONE);
        pipe.waterLevel(scene, 0);
        scene.overlay().showOutline(PonderPalette.RED, pipe.start(), select.position(pipe.start()), 75);
        scene.text(75, "If the water supply stops, the boiler can run dry while still hot.")
            .colored(PonderPalette.RED);
        scene.mui(top, 70, PonderBoilerPanel.DRYING);
        scene.idle(85);
        scene.overlay().showOutlineWithText(select.position(boiler), 70).colored(PonderPalette.RED)
            .text("Do not refill a hot, dry boiler!");
        scene.idle(80);
        pipe.inlet(scene, ConnectionType.PULL);
        pipe.waterLevel(scene, 1);
        scene.idle(10);
        scene.world().destroyBlock(boiler);
        scene.effects().emitParticles(
            Vec3.atCenterOf(boiler),
            scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.EXPLOSION, Vec3.ZERO), 3, 4
        );
        scene.effects().emitParticles(
            top,
            scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.08, 0)), 2, 15
        );
        scene.idle(50);

        scene.addKeyframe();
        pipe.inlet(scene, ConnectionType.NONE);
        pipe.waterLevel(scene, 0);
        scene.world().setBlock(boiler, state);
        scene.focus(top, 1.4f);
        scene.text(80, "Instead, stop feeding fuel and wait for the boiler to cool below 100 degrees.");
        scene.mui(top, 75, PonderBoilerPanel.COOLING);
        scene.idle(90);
        scene.resetFocus();
        pipe.inlet(scene, ConnectionType.PULL);
        pipe.waterLevel(scene, 1);
        scene.effects().indicateSuccess(boiler);
        scene.text(65, "Restore water first. Only then restart the boiler.")
            .colored(PonderPalette.GREEN).pointAt(top).placeNearTarget();
        scene.idle(75);
        scene.markAsFinished();
    }

    @PonderScene(groups = STEAM_MACHINES, file = "ponder_gt_base")
    public static void steamExtractor(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("steam_extractor", "Running and Upgrading Steam Machines");
        var boiler = util.grid().at(3, 1, 3);
        var low = boiler.west(2);
        var extractor = GTMachines.STEAM_EXTRACTOR.left().getBlock();
        var top = util.vector().blockSurface(low, Direction.UP);
        var resin = GTItems.STICKY_RESIN.asStack();
        var recipe = new PonderGTRecipePanel(GTRecipeTypes.EXTRACTOR_RECIPES, GTCEu.id("raw_rubber_from_resin"));

        scene.setSceneOffsetY(-0.5f);
        scene.scaleSceneView(0.85f);
        scene.showBasePlate(7, 4);
        scene.world().setBlock(boiler, GTMachines.STEAM_SOLID_BOILER.left().getBlock().defaultBlockState());
        scene.world().showSection(util.select().position(boiler), Direction.DOWN);
        scene.idle(15);
        scene.world().setMachineWorking(boiler, true);
        var lowState = extractor.defaultBlockState().setValue(extractor.getRotationState().property, Direction.NORTH);
        scene.world().setBlock(low, lowState);
        scene.world().showSection(util.select().position(low), Direction.DOWN);
        scene.focus(Vec3.atCenterOf(boiler.west()), 1.45f);
        supplySteam(scene, util, boiler, Direction.WEST);
        scene.text(75, "Pipe steam from the boiler into a low-pressure steam extractor.")
            .pointAt(Vec3.atCenterOf(boiler.west())).placeNearTarget();
        scene.idle(85);

        scene.addKeyframe();
        scene.overlay().showControls(top, Pointing.DOWN, 40).withItem(resin);
        scene.text(70, "A steam extractor turns one sticky resin into three piles of raw rubber dust.");
        scene.idle(75);
        recipe.show(scene, top, 30);
        scene.idle(recipe.insertTicks());
        scene.world().setMachineWorking(low, true);
        scene.idle(recipe.workTicks());
        scene.world().setMachineWorking(low, false);
        ventSteam(scene, low, Direction.SOUTH);
        scene.idle(35);

        scene.addKeyframe();
        var rear = low.south();
        var vent = util.vector().blockSurface(low, Direction.SOUTH);
        scene.rotateCameraY(180);
        scene.focus(vent, 2);
        scene.idle(20);
        scene.overlay().showOutlineWithText(util.select().position(rear), 80).colored(PonderPalette.RED)
            .text("Each batch vents hot steam out the back. Anyone standing here gets burned.");
        scene.world().setMachineWorking(low, true);
        scene.idle(40);
        scene.world().setMachineWorking(low, false);
        ventSteam(scene, low, Direction.SOUTH);
        var damage = scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.DAMAGE_INDICATOR, Vec3.ZERO);
        scene.effects().emitParticles(Vec3.atCenterOf(rear), damage, 1, 4);
        scene.idle(50);

        scene.addKeyframe();
        scene.world().setMachineWorking(low, true);
        scene.world().setBlock(rear, Blocks.STONE.defaultBlockState());
        scene.world().showSection(util.select().position(rear), Direction.DOWN);
        scene.idle(35);
        scene.world().setMachineWorking(low, false);
        scene.overlay().showOutlineWithText(util.select().position(rear), 75).colored(PonderPalette.RED)
            .text("With the vent blocked, the machine finishes this batch but cannot start the next.");
        scene.idle(85);
        scene.overlay().showControls(top, Pointing.DOWN, 45).rightClick()
            .withItem(ToolHelper.get(GTToolType.WRENCH, GTMaterials.Bronze));
        scene.text(85, "Right-click a clear face with a wrench to move the vent. The front cannot be used.");
        scene.idle(45);
        scene.world().modifyBlockEntity(
            low, SimpleSteamMachine.class, machine -> machine.setOutputFacing(Direction.UP)
        );
        scene.addInstruction(ponder -> ponder.forEach(WorldSectionElement.class, WorldSectionElement::queueRedraw));
        ventSteam(scene, low, Direction.UP);
        scene.idle(15);
        scene.effects().indicateSuccess(low);
        scene.world().setMachineWorking(low, true);
        scene.idle(45);
        scene.world().setMachineWorking(low, false);
        ventSteam(scene, low, Direction.UP);
        scene.idle(20);
        scene.overlay().showControls(top, Pointing.DOWN, 55).withItem(GTMachines.STEAM_MINER.left().asStack());
        scene.text(65, "Steam miners always vent upwards. Keep the space above them clear.");
        scene.idle(75);
        scene.world().hideSection(util.select().position(rear), Direction.UP);
        scene.rotateCameraY(-180);
        scene.resetFocus();
        scene.idle(20);

        scene.addKeyframe();
        compareSteamExtractors(scene, util, boiler, low, recipe.workTicks());
        scene.markAsFinished();
    }

    private static void supplySteam(SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos boiler, Direction side) {
        var pipe = new PonderMechanicalPipe(boiler.relative(side), side, 1);
        pipe.place(scene, util);
        scene.idle(12);
        pipe.fluidLevel(scene, GTMaterials.Steam.getFluid(1), 1);
    }

    private static void ventSteam(SFTSceneBuilder scene, BlockPos machine, Direction face) {
        var outlet = Vec3.atCenterOf(machine).relative(face, 0.6);
        var jet = Vec3.atLowerCornerOf(face.getNormal()).scale(0.1);
        scene.effects().emitParticles(outlet, scene.effects().simpleParticleEmitter(ParticleTypes.CLOUD, jet), 2, 4);
    }

    private static void compareSteamExtractors(
        SFTSceneBuilder scene, SceneBuildingUtil util, BlockPos boiler, BlockPos low, int workTicks
    ) {
        var high = boiler.east(2);
        var upgrade = GTMachines.STEAM_EXTRACTOR.right().getBlock();
        var lowTop = util.vector().blockSurface(low, Direction.UP);
        var highTop = util.vector().blockSurface(high, Direction.UP);
        var highState = upgrade.defaultBlockState().setValue(upgrade.getRotationState().property, Direction.NORTH);
        scene.world().setBlock(high, highState);
        scene.world().showSection(util.select().position(high), Direction.DOWN);
        scene.idle(15);
        supplySteam(scene, util, boiler, Direction.EAST);
        scene.overlay().showOutlineWithText(util.select().position(high), 85).colored(PonderPalette.GREEN)
            .text("A high-pressure steam extractor works twice as fast and uses twice as much steam per tick.");
        scene.idle(95);
        scene.text(80, "Extracting resin takes 2 mB/t of steam at low pressure and 4 mB/t at high pressure.");
        var resin = GTItems.STICKY_RESIN.asStack(2);
        scene.overlay().showControls(lowTop, Pointing.DOWN, 45).showing(SFTSceneBuilder.countedItem(resin));
        scene.overlay().showControls(highTop, Pointing.DOWN, 45).showing(SFTSceneBuilder.countedItem(resin));
        scene.idle(55);

        var dust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.RawRubber, 3);
        int highPressureTicks = workTicks / 2;
        scene.world().setMachineWorking(low, true);
        scene.world().setMachineWorking(high, true);
        scene.idle(highPressureTicks);
        ventSteam(scene, high, Direction.SOUTH);
        scene.overlay().showControls(highTop, Pointing.DOWN, highPressureTicks)
            .showing(SFTSceneBuilder.countedItem(dust));
        scene.idle(highPressureTicks);
        scene.world().setMachineWorking(low, false);
        scene.world().setMachineWorking(high, false);
        ventSteam(scene, low, Direction.UP);
        ventSteam(scene, high, Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showControls(lowTop, Pointing.DOWN, 80).showing(SFTSceneBuilder.countedItem(dust));
        scene.overlay().showControls(highTop, Pointing.DOWN, 80)
            .showing(SFTSceneBuilder.countedItem(dust.copyWithCount(dust.getCount() * 2)));
        scene.text(80, "High pressure finishes two batches instead of one. Steam use per batch stays the same.")
            .colored(PonderPalette.GREEN);
        scene.idle(90);
    }
}
