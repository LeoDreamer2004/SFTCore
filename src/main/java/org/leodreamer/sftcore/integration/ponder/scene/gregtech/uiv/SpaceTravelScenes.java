package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.block.SpacePanelBlock.FlightDisplay;
import org.leodreamer.sftcore.common.dimension.space.OrbitPlatform;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderOptics;

import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.ButtonWidget;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static net.createmod.ponder.api.PonderPalette.*;
import static net.minecraft.core.Direction.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.INPUT_PORT;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.OUTPUT_PORT;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines.*;
import static org.leodreamer.sftcore.common.dimension.space.SpaceDestination.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.SPACEFLIGHT;

@PonderSceneScanned
@WithPonderTags(SPACEFLIGHT)
public final class SpaceTravelScenes extends SpaceLesson {

    private SpaceTravelScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        super(scene, util);
    }

    private void button(BlockPos pos, String action, SpaceDestination target) {
        var name = Component.translatable(target.dimension().location().toLanguageKey("dimension"));
        scene.mui(
            pos.getCenter(), CAPTION, (level, tick) -> new ModularPanel<>("ponder_launch").size(164, 18)
                .child(
                    new ButtonWidget<>().size(164, 18).background(GuiTextures.MC_BUTTON)
                        .overlay(Text.of(Component.translatable(action, name)))
                )
        );
    }

    @PonderScene(groups = CREW_LAUNCH, file = "ponder_gt_base", order = 1)
    public static void crew(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_crew", "Crew Launch and Core Deployment");
        new SpaceTravelScenes(scene, util).launch();
        scene.markAsFinished();
    }

    private void launch() {
        var pad = new SpaceAssembly(LAUNCH_COMPLEX_CREW, BASE);
        var control = pad.controller();
        var power = control.below().west();
        var tank = control.below();
        var materials = control.west();
        pad.hatch(materials, GTMachines.ITEM_IMPORT_BUS[UEV].getBlock(), NORTH);
        pad.hatch(power, GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), NORTH);
        pad.hatch(tank, GTMachines.FLUID_IMPORT_HATCH[UEV].getBlock(), NORTH);
        var rocket = box(BASE.offset(-2, 6, -2), BASE.offset(2, 29, 2));
        view(BASE.above(14), 34, -16, 208);
        pad.place(scene);
        var gantry = scene.world().showIndependentSection(pad.body(util).substract(rocket), DOWN);
        var vehicle = scene.world().showIndependentSection(rocket, DOWN);
        scene.idle(22);
        say("Build a Crew Launch Complex in the Overworld or your personal dimension. No gate or station is needed.");
        view(control, 8, -14, 192);
        mark(
            power, INPUT,
            "Store the full launch cost in the energy hatches. The display shows EU per launch, not EU per tick."
        );
        scene.overlay().showControls(util.vector().topOf(tank), Pointing.DOWN, 42)
            .withItem(GTMaterials.RocketFuel.value().getBucket().getDefaultInstance());
        mark(tank, INPUT, "Supply 1,000 mB of Rocket Fuel for a Tier I flight.");
        mark(
            materials, INPUT,
            "Optional: load the complete station or outpost core, including its controller, into the input buses."
        );
        scene.addKeyframe();
        use(control);
        scene.idle(25);
        button(control, "gui.sftcore.launch.depart", ORBIT);
        say("Select a destination. Switch from Landing Only to core deployment if you brought the materials.");
        say("Bring spare gold insulation foil to orbit. Sneak-use it on the landing floor to collect solar wind.");
        view(BASE.above(16), 34, -15, 208);
        var exhaust = scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.FLAME, new Vec3(0, -.35, 0));
        var smoke = scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.CLOUD, new Vec3(0, -.06, 0));
        scene.effects().emitParticles(BASE.above(5).getCenter(), smoke, 3, 20);
        scene.idle(8);
        scene.world().moveSection(vehicle, new Vec3(0, 5, 0), 15);
        for (int i = 0; i < 5; i++) {
            scene.effects().emitParticles(BASE.above(5 + i).getCenter(), exhaust, 4, 4);
            scene.idle(3);
        }
        scene.world().moveSection(vehicle, new Vec3(0, 27, 0), 18);
        scene.idle(9);
        scene.addInstruction(new SpaceTransit(ORBIT));
        scene.idle(9);
        scene.world().hideIndependentSection(vehicle, UP);
        scene.world().hideIndependentSection(gantry, DOWN);
        var floor = BASE.east(18);
        view(floor.above(), 16, -42, 150);
        int radius = OrbitPlatform.RADIUS;
        var platform = box(floor.offset(-radius, 0, -radius), floor.offset(radius, 0, radius));
        scene.addInstruction(ponder -> {
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    ponder.getWorld()
                        .setBlockAndUpdate(floor.offset(x, 0, z), OrbitPlatform.tile(x, z).defaultBlockState());
                }
            }
        });
        var padSection = scene.world().showIndependentSection(platform, DOWN);
        scene.idle(54);
        scene.addKeyframe();
        scene.effects().indicateSuccess(floor);
        mark(
            floor, GREEN,
            "Your first landing is on this platform. Later flights prefer a safe spot inside your team's station."
        );
        say(
            "With deployment enabled you land inside the new core. An existing team core is reused at no material cost."
        );
        scene.world().hideIndependentSection(padSection, DOWN);
        scene.world().setBlocks(pad.body(util), Blocks.AIR.defaultBlockState());
        scene.idle(20);
        view(control, 11, -18, 205);
        var upgrade = new SpaceAssembly(LAUNCH_COMPLEX_CREW, BASE, SOUTH, true);
        upgrade.hatch(power, GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), NORTH);
        upgrade.hatch(tank, GTMachines.FLUID_IMPORT_HATCH[UEV].getBlock(), NORTH);
        upgrade.hatch(materials, GTMachines.ITEM_IMPORT_BUS[UEV].getBlock(), NORTH);
        show(upgrade);
        mark(
            control, GREEN,
            "The pad and hatches stay on the ground. Rebuild the rocket for another launch, or use a celestial gate."
        );
        scene.addKeyframe();
        view(BASE.above(17), 40, -14, 212);
        mark(
            box(BASE.offset(-1, 9, -5), BASE.offset(1, 19, -3)), INPUT,
            "Rebuild to Tier II and recheck the structure to reach Europa and Mercury."
        );
        say("Every Tier II flight costs 4,000 mB and four times the energy, even when flying to orbit.");
    }

    @PonderScene(groups = { CELESTIAL_GATES, UPLINK, MODULATOR }, file = "ponder_gt_base", order = 2)
    public static void travel(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_gates", "Opening a Celestial Gate");
        new SpaceTravelScenes(scene, util).gate();
        scene.markAsFinished();
    }

    private Selection gateBay(BlockPos base) {
        return box(base.offset(-10, 0, -17), base.offset(10, 4, -11));
    }

    private Selection gateBody(SpaceAssembly gate) {
        return gate.body(util).substract(util.select().position(gate.controller().below()));
    }

    private void gate() {
        var uplink = new SpaceAssembly(COHERENT_UPLINK, BASE);
        var power = uplink.controller().above();
        uplink.hatch(power, GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), SOUTH);
        var gate = new SpaceAssembly(CELESTIAL_GATE_EUROPA, BASE.offset(6, 1, -15));
        var modulator = new SpaceAssembly(MAGNETO_OPTIC_MODULATOR, BASE.offset(25, 0, -12));
        view(BASE.above(11), 55, -28, 155);
        uplink.place(scene);
        var shell = scene.world().showIndependentSection(uplink.body(util).substract(gateBay(BASE)), DOWN);
        var array = scene.world().showIndependentSection(gateBay(BASE).substract(gateBody(gate)), DOWN);
        scene.idle(20);
        say("Build the uplink in the Overworld or a personal dimension. Its eight gate slots can stay empty.");
        scene.world().hideIndependentSection(shell, UP);
        scene.idle(24);
        view(power, 11, -21, 161);
        mark(power, INPUT, "Fit one energy hatch and keep the uplink enabled.");
        view(modulator.controller(), 10, -23, 152);
        var cavity = show(modulator);
        mark(
            modulator.body(util), INPUT,
            "Enclose the whole modulator in a working magnetic hall in the same dimension. Read the local field at the cavity."
        );
        scene.addKeyframe();
        var stick = GTItems.TOOL_DATA_STICK.asStack();
        scene.overlay().showControls(util.vector().topOf(modulator.controller()), Pointing.DOWN, 55)
            .rightClick().whileSneaking().withItem(stick);
        say("Use a blank data stick. Sneak and right-click the modulator controller to record its position.");
        view(uplink.controller(), 12, -21, 167);
        scene.overlay().showControls(util.vector().topOf(uplink.controller()), Pointing.DOWN, 55).rightClick()
            .withItem(stick);
        say("Release Sneak and right-click your team's uplink. Both controllers now list their partner's coordinates.");
        scene.overlay().showControls(util.vector().topOf(uplink.controller()), Pointing.DOWN, 35).leftClick()
            .withItem(stick);
        say("Each controller has one partner. Left-click either with the stick to unpair them.");
        scene.addKeyframe();
        var socket = gate.controller();
        var center = socket.east(2);
        view(center, 17, -29, 149);
        mark(
            socket.below(), INPUT,
            "Place any gate controller on the gold foil facing inward. You can repeat destinations. Here we use Europa."
        );
        gate.place(scene);
        var door = scene.world().showIndependentSection(gateBody(gate), DOWN);
        scene.idle(20);
        scene.effects().indicateSuccess(socket);
        var opening = box(center.west().below(), center.east().above());
        view(center, 11, -12, 160);
        mark(
            opening, GREEN,
            "Each traveller must first reach this destination by rocket. Leave the front of the field clear for returning players."
        );
        mark(
            box(center.north().west().below(), center.north().east().above()), INPUT,
            "At 6 T, stand in the magnetic capture field for 4 seconds to travel. Step out to cancel."
        );
        use(gate.controller());
        scene.idle(25);
        button(gate.controller(), "gui.sftcore.space.gate.travel", EUROPA);
        say("You can also select Travel to Europa on the controller. Neither method requires an optical beam.");
        var focus = center.north().getCenter();
        for (int radius = 5; radius > 0; radius--) {
            var edge = new Vec3(.5 * radius, .4 * radius, .03);
            scene.overlay().chaseBoundingBoxOutline(
                INPUT, gate, new AABB(focus.subtract(edge), focus.add(edge)), 10
            );
            scene.idle(4);
        }
        scene.effects().emitParticles(
            focus, scene.effects().particleEmitterWithinBlockSpace(ParticleTypes.END_ROD, Vec3.ZERO), 6, 3
        );
        scene.addInstruction(new SpaceTransit(EUROPA));
        scene.idle(9);
        for (var section : List.of(array, door, cavity)) {
            scene.world().hideIndependentSection(section, DOWN);
        }
        var site = BASE.south(23);
        view(site.above(2), 14, -44, 164);
        var ice = box(site.offset(-8, -1, -8), site.offset(8, -1, 8));
        scene.world().setBlocks(ice, PRESSURE_ICE.getDefaultState());
        scene.world().showSection(ice, DOWN);
        var outpost = new SpaceAssembly(OUTPOST_CORE, site);
        outpost.place(scene);
        scene.world().showSection(box(site.offset(-6, 0, -6), site.offset(6, 3, 6)), DOWN);
        scene.idle(54);
        scene.addKeyframe();
        scene.effects().indicateSuccess(site);
        mark(
            site, GREEN,
            "On either planet, expect to land inside your team's outpost. Without a safe cabin, you land near the original site."
        );
        var back = outpost.find(state -> state.getOptionalValue(FlightDisplay.BACK).orElse(false));
        view(back, 6, -20, 192);
        scene.idle(18);
        use(back);
        mark(
            back, GREEN,
            "Right-click BACK beside the outpost core to return. You can also sneak and right-click the landing block with both hands empty."
        );
        scene.world().showSection(box(site.offset(-6, 4, -6), site.offset(6, 10, 6)), DOWN);
        view(site.above(4), 20, -30, 164);
        say(
            "Rocket passengers can return to their launch site. Gate passengers need the matching gate and 6 T link."
        );
    }

    @PonderScene(groups = { MODULATOR, UPLINK, CELESTIAL_GATES, STATION_RECEIVER }, file = "ponder_gt_base", order = 15)
    public static void relay(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_relay", "Wireless Power and Optical Relay");
        new SpaceTravelScenes(scene, util).downlink();
        scene.markAsFinished();
    }

    private void downlink() {
        var ground = BASE.west(12);
        var array = new SpaceAssembly(COHERENT_UPLINK, ground);
        var feed = array.controller().above();
        array.hatch(feed, GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), SOUTH);
        var modulator = new SpaceAssembly(MAGNETO_OPTIC_MODULATOR, ground.north(22));
        var gate = new SpaceAssembly(CELESTIAL_GATE, ground.offset(6, 1, -15));
        view(ground.north(15).above(2), 28, -28, 164);
        array.place(scene);
        gate.place(scene);
        scene.world().showIndependentSection(gateBay(ground), DOWN);
        scene.idle(18);
        show(modulator);
        mark(
            array.controller(), INPUT,
            "Pair the modulator with an uplink in your wireless grid's home dimension. Fit the gate for the target world."
        );
        view(gate.controller(), 14, -33, 222);
        mark(
            gate.controller(), GREEN,
            "At 2 T the gate extends your team's existing grid to its destination. Both ends use the same balance."
        );
        say(
            "A gate grants access without a receiver. Losing the gate or field cuts off remote access, not the stored EU."
        );
        scene.addKeyframe();
        var station = new SpaceAssembly(STATION_CORE, BASE.east(16).north(11));
        var antenna = station.attach(ORBITAL_RECEIVER, SOUTH);
        view(BASE.east(16).north(4).above(5), 24, -24, 28);
        show(station);
        show(antenna);
        mark(
            antenna.controller(), INPUT,
            "To receive energy from the ground hatch, install an Orbital Receiver on the station. One receiver handles the team downlink."
        );
        view(feed, 12, -23, 150);
        mark(
            feed, INPUT,
            "Use the Low Earth Orbit gate and supply this hatch. Reception needs 2 points of station cooling."
        );
        scene.addKeyframe();
        var optics = new PonderOptics(scene, util);
        var input = modulator.find(INPUT_PORT.getBlock());
        var source = input.north(6);
        view(input.north(2), 14, -24, 139);
        optics.port(source, SOUTH, false);
        scene.world().showSection(util.select().position(source), DOWN);
        optics.fiber(source.south(), input.north());
        scene.idle(22);
        optics.light(source.south(), input.north(), OpticalBand.NUV, OpticalFlux.SOURCE_FLUX);
        optics.signal(source, OpticalBand.NUV);
        optics.signal(input, OpticalBand.NUV);
        mark(input, INPUT, "At 3 T the modulator can also relay light. Here the input receives a 64 Φ NUV beam.");
        var output = antenna.find(OUTPUT_PORT.getBlock());
        view(output.south(2), 16, -24, 42);
        optics.fiber(output.south(), output.south(6));
        scene.idle(24);
        optics.light(output.south(), output.south(6), OpticalBand.NUV, OpticalFlux.SOURCE_FLUX);
        optics.signal(output, OpticalBand.NUV);
        mark(
            output, GREEN,
            "Open the antenna output. The beam still carries 64 Φ of NUV light and starts a fresh range here."
        );
        optics.dark(source.south(), input.north());
        optics.signal(source, null);
        optics.signal(input, null);
        optics.dark(output.south(), output.south(6));
        optics.signal(output, null);
        mark(output, RED, "If the ground beam stops, the relay goes dark. Wireless power still works at 2 T.");
    }
}
