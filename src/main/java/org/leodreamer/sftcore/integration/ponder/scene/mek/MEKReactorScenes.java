package org.leodreamer.sftcore.integration.ponder.scene.mek;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.mekanism.PonderMechanicalPipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.phys.Vec3;

import mekanism.common.registries.MekanismBlocks;
import mekanism.generators.common.registries.GeneratorsBlocks;
import mekanism.generators.common.registries.GeneratorsItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.MEK_MULTIBLOCK;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(MEK_MULTIBLOCK)
public final class MEKReactorScenes {

    private MEKReactorScenes() {}

    @PonderScene(groups = FISSION_REACTOR, file = "ponder_fission_reactor", order = 6)
    public static void fission(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("fission_reactor", "Building and Starting a Fission Reactor");
        var reactor = new MekStructure(scene, util);
        var sel = util.select();

        reactor.show(sel.layer(1));
        reactor.explain(
            "Start with Fission Reactor Casing. The base can be 3 to 18 blocks across and the reactor 4 to 18 tall."
        );
        var fuel = reactor.show(GeneratorsBlocks.FISSION_FUEL_ASSEMBLY.get());
        reactor.highlight(
            fuel, PonderPalette.OUTPUT,
            "Stack fuel assemblies without gaps. A checkerboard layout exposes more surface to coolant."
        );
        var rods = reactor.show(GeneratorsBlocks.CONTROL_ROD_ASSEMBLY.get());
        reactor.highlight(
            rods, PonderPalette.GREEN,
            "Place exactly one Control Rod Assembly directly on top of each fuel column."
        );

        scene.addKeyframe();
        reactor.shell(GeneratorsBlocks.FISSION_REACTOR_CASING.get(), GeneratorsBlocks.REACTOR_GLASS.get());
        reactor.explain(
            "Keep the edges solid. Use Reactor Glass for windows and leave room for four ports and a logic adapter."
        );
        reactor.show(GeneratorsBlocks.FISSION_REACTOR_PORT.get());
        reactor.highlight(
            sel.position(2, 2, 1).add(sel.position(4, 2, 1)), PonderPalette.INPUT,
            "Leave two ports in input mode. Supply fissile fuel and a steady flow of water or sodium."
        );
        reactor.configure(util.grid().at(2, 4, 1));
        reactor.highlight(
            sel.position(2, 4, 1), PonderPalette.OUTPUT,
            "Sneak and right-click with a Configurator to select waste output. Route nuclear waste to a safe destination."
        );
        reactor.highlight(
            sel.position(2, 4, 1), PonderPalette.RED,
            "A full waste tank does not stop the reactor. Overflow releases radiation even without a meltdown."
        );
        reactor.highlight(
            sel.position(4, 4, 1), PonderPalette.OUTPUT,
            "Set the last port to heated coolant output. Send steam to a turbine or superheated sodium to a boiler."
        );

        scene.addKeyframe();
        var logic = reactor.show(GeneratorsBlocks.FISSION_REACTOR_LOGIC_ADAPTER.get());
        reactor.highlight(
            logic, PonderPalette.GREEN,
            "Set the Logic Adapter to activation mode. Cutting its redstone signal shuts the reactor down."
        );
        reactor.explain(
            "Fill the coolant tank and check both outputs. Start at 0.1 mB/t and wait for the temperature and coolant level to stabilize."
        );
        reactor.highlight(
            fuel, PonderPalette.OUTPUT,
            "These ten assemblies allow up to 10 mB/t. This is a fuel limit, not a safe operating rate."
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = FISSION_REACTOR, file = "ponder_fission_reactor", order = 7)
    public static void fissionMeltdown(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("fission_meltdown", "Fission Reactor Meltdowns and Emergency Shutdown");
        var reactor = new MekStructure(scene, util);
        var sel = util.select();
        var grid = util.grid();
        var vessel = sel.fromTo(1, 1, 1, 5, 5, 5);
        var inlet = grid.at(4, 2, 1);
        var water = new PonderMechanicalPipe(inlet.north(), Direction.SOUTH, 1);
        reactor.show(vessel);
        water.place(scene, util);
        water.waterLevel(scene, 1);
        scene.idle(16);
        reactor.highlight(
            sel.position(4, 4, 1), PonderPalette.OUTPUT,
            "This reactor relies on water from a turbine. When the turbine fills with energy, it stops consuming steam and returning water."
        );
        water.waterLevel(scene, 0);
        reactor.highlight(
            sel.position(water.start()).add(sel.position(inlet)), PonderPalette.RED,
            "With no fresh water, the remaining coolant boils away. Fuel keeps burning and the temperature climbs."
        );

        scene.addKeyframe();
        var smoke = scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.08, 0));
        scene.effects().emitParticles(util.vector().topOf(3, 5, 3), smoke, 0.4f, 165);
        reactor.highlight(
            vessel, PonderPalette.RED,
            "Above 1200 K the reactor takes damage. At 1800 K or hotter, it takes only about 33 seconds to go from zero to 100%% damage."
        );
        reactor.explain(
            "At 100%% damage and at least 1200 K, the default meltdown chance is 0.1%% per tick. More damage raises the odds."
        );
        rupture(scene, sel.fromTo(2, 3, 1, 4, 4, 2), util.vector().centerOf(3, 4, 1));
        rupture(scene, sel.fromTo(1, 4, 2, 3, 5, 4), util.vector().centerOf(2, 5, 3));
        reactor.explain(
            "A meltdown can cause a series of explosions and release radiation from the reactor contents."
        );

        scene.addKeyframe();
        scene.world().restoreBlocks(vessel);
        var activation = grid.at(1, 3, 3);
        var alarm = activation.above();
        var cutoff = activation.west();
        var lever = Blocks.LEVER.defaultBlockState()
            .setValue(LeverBlock.FACING, Direction.WEST)
            .setValue(LeverBlock.POWERED, true);
        scene.world().setBlock(alarm, GeneratorsBlocks.FISSION_REACTOR_LOGIC_ADAPTER.get().defaultBlockState());
        scene.world().setBlock(cutoff, lever);
        scene.world().showSection(sel.position(cutoff), Direction.EAST);
        scene.idle(16);
        scene.effects().indicateRedstone(alarm);
        reactor.highlight(
            sel.position(alarm), PonderPalette.RED,
            "Back before the accident: a second Logic Adapter in High Temperature mode signals at 1200 K. It cannot shut down the reactor by itself."
        );
        scene.overlay().showControls(cutoff.getCenter(), Pointing.RIGHT, 25).rightClick();
        scene.idle(25);
        scene.world().toggleRedstonePower(sel.position(cutoff));
        reactor.highlight(
            sel.position(activation).add(sel.position(cutoff)), PonderPalette.GREEN,
            "Press SCRAM or cut the Activation signal. For automatic shutdown, latch the alarm until a manual reset."
        );
        water.waterLevel(scene, 1);
        scene.effects().indicateSuccess(inlet);
        reactor.highlight(
            sel.position(inlet), PonderPalette.INPUT,
            "Keep cooling after shutdown. Below 1200 K, damage slowly repairs itself. Fix the supply before restarting."
        );
        scene.markAsFinished();
    }

    private static void rupture(SFTSceneBuilder scene, Selection breach, Vec3 center) {
        scene.world().setBlocks(breach, Blocks.AIR.defaultBlockState());
        var effects = scene.effects();
        var smoke = effects.particleEmitterWithinBlockSpace(ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.08, 0));
        var blast = effects.particleEmitterWithinBlockSpace(ParticleTypes.EXPLOSION, Vec3.ZERO);
        effects.emitParticles(center, blast, 3, 4);
        effects.emitParticles(center, smoke, 1, 25);
        scene.idle(12);
    }

    @PonderScene(groups = MEK_FUSION_REACTOR, file = "ponder_mek_fusion_reactor", order = 8)
    public static void fusion(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mek_fusion_reactor", "Building and Igniting a Fusion Reactor");
        var reactor = new MekStructure(scene, util);
        var sel = util.select();
        var vec = util.vector();

        reactor.show(sel.layer(1));
        reactor.explain("Each face fits a 5 by 5 square. Build a diamond with rows of 1, 3, 5, 3 and 1 blocks.");
        reactor.show(GeneratorsBlocks.FUSION_REACTOR_FRAME.get());
        reactor.explain("Repeat the frame on all six faces. Leave the corners out and keep the entire interior empty.");
        reactor.shell(GeneratorsBlocks.FUSION_REACTOR_FRAME.get(), GeneratorsBlocks.REACTOR_GLASS.get());
        var controller = reactor.show(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER.get());
        reactor.highlight(
            controller, PonderPalette.GREEN,
            "The only controller goes in the center of the roof. Fill other windows with Reactor Glass."
        );

        scene.addKeyframe();
        reactor.show(GeneratorsBlocks.FUSION_REACTOR_PORT.get());
        reactor.ports(
            sel.fromTo(2, 3, 4, 2, 3, 5), sel.position(2, 3, 3),
            "Supply deuterium and tritium separately. Set a third port to output with a Configurator to export power."
        );
        var focus = reactor.show(GeneratorsBlocks.LASER_FOCUS_MATRIX.get());
        reactor.highlight(
            focus, PonderPalette.INPUT,
            "Fit a Laser Focus Matrix in a face. Keep a clear line of sight to it from outside."
        );

        scene.addKeyframe();
        scene.overlay().showControls(vec.topOf(4, 5, 4), Pointing.DOWN, 55)
            .withItem(GeneratorsItems.HOHLRAUM.asStack());
        reactor.explain(
            "Fill a Hohlraum completely with D-T Fuel and put it in the controller. Check that both fuels are flowing."
        );
        var amplifier = reactor.show(MekanismBlocks.LASER_AMPLIFIER.get());
        reactor.highlight(
            amplifier, PonderPalette.OUTPUT,
            "Aim a Laser Amplifier at the matrix. Charge it with lasers and hold the pulse until it has over 1 GJ."
        );
        scene.overlay().showBigLine(PonderPalette.RED, vec.of(4.5, 3.5, 1), vec.of(4.5, 3.5, 2), 55);
        reactor.explain("Fire one pulse to heat the plasma past 100 MK. Keep supplying fuel to sustain the reaction.");
        scene.markAsFinished();
    }

    @PonderScene(groups = SPS, file = "ponder_sps", order = 9)
    public static void sps(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("sps", "Making Antimatter in a Supercritical Phase Shifter");
        var sps = new MekStructure(scene, util);
        var sel = util.select();

        sps.show(sel.layer(1));
        sps.explain("Build a 7 by 7 face with rows of 3, 5, 7, 7, 7, 5 and 3 blocks. Use SPS Casing along the rim.");
        sps.highlight(
            sel.position(4, 1, 4), PonderPalette.INPUT,
            "Place an SPS Port in the base. Connect a power cable to this port from below."
        );

        scene.addKeyframe();
        var coil = sps.show(MekanismBlocks.SUPERCHARGED_COIL.get());
        sps.highlight(
            coil, PonderPalette.OUTPUT,
            "Place the Supercharged Coil against the inside of its power port. Every coil needs a matching port."
        );
        sps.show(MekanismBlocks.SPS_CASING.get());
        sps.explain("Repeat the same outline on the other five faces. Adjacent faces share their edges.");
        sps.shell(MekanismBlocks.SPS_CASING.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        sps.explain("Fill the windows with Structural Glass or more casing. Leave two slots for chemical ports.");

        scene.addKeyframe();
        sps.show(MekanismBlocks.SPS_PORT.get());
        sps.configure(util.grid().at(5, 4, 1));
        sps.ports(
            sel.position(3, 4, 1), sel.position(5, 4, 1),
            "Feed polonium into the blue port. Sneak and right-click the other port with a Configurator to output antimatter."
        );
        sps.explain(
            "Use Pressurized Tubes on both chemical ports. If progress stops, check power at the port behind the coil."
        );
        scene.markAsFinished();
    }
}
