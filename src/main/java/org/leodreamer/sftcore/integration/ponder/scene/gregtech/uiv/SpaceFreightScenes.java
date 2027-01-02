package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.dimension.space.EuropaPlumes;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderOptics;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;

import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.List;

import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static com.gregtechceu.gtceu.api.GTValues.UV;
import static net.createmod.ponder.api.PonderPalette.*;
import static net.minecraft.core.Direction.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.INPUT_PORT;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.SPACEFLIGHT;

@PonderSceneScanned
@WithPonderTags(SPACEFLIGHT)
public final class SpaceFreightScenes extends SpaceLesson {

    private SpaceFreightScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        super(scene, util);
    }

    @PonderScene(groups = { MERCURY_FREIGHT, STATION_CAPTURE }, file = "ponder_gt_base", order = 13)
    public static void cargo(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_cargo", "Sending Cargo from Mercury to Orbit");
        new SpaceFreightScenes(scene, util).freight();
        scene.markAsFinished();
    }

    private void freight() {
        var target = BASE.east(12);
        var core = new SpaceAssembly(STATION_CORE, target.north(10));
        var ring = core.attach(ORBITAL_CAPTURE_RING, SOUTH);
        var output = target.offset(2, 1, 3);
        var port = ring.find(INPUT_PORT.getBlock());
        ring.hatch(output, GTMachines.ITEM_EXPORT_BUS[UV].getBlock(), SOUTH);
        view(target.north(6).above(5), 31, -29, 28);
        show(core);
        var wing = core.attach(RADIATOR_WING, EAST);
        show(wing);
        show(ring);
        mark(
            ring.controller(), GREEN,
            "Prepare the receiving end first. Connect an Orbital Capture Ring to your team's station and keep it loaded."
        );
        mark(wing.controller(), INPUT, "The ring needs 8 cooling to catch a shipment. The core alone provides only 4.");
        scene.addKeyframe();
        view(port.south(2), 14, -23, 45);
        illuminate(port, OpticalBand.NUV);
        mark(
            port, INPUT,
            "Open the input and supply NUV light for the Mass Driver. DUV selects plume collection instead."
        );
        view(output, 12, -20, -25);
        mark(output, GREEN, "Leave room for a whole stack in the output bus and take items out promptly.");

        scene.addKeyframe();
        var site = BASE.west(14);
        var outpost = new SpaceAssembly(OUTPOST_CORE, site.north(13));
        var driver = outpost.attach(MASS_DRIVER, SOUTH);
        var feed = site.offset(2, 1, 6);
        driver.hatch(feed, GTMachines.ITEM_IMPORT_BUS[UV].getBlock(), SOUTH);
        driver.hatch(site.offset(-2, 1, 6), GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), SOUTH);
        view(site.north(4).above(10), 34, -23, 26);
        show(outpost);
        show(driver);
        mark(
            driver.controller(), INPUT,
            "Connect a Mass Driver to an outpost anywhere on Mercury. It runs on electricity alone."
        );
        view(feed, 12, -18, 25);
        var cargo = new ItemStack(Items.COPPER_INGOT, 64);
        scene.overlay().showControls(util.vector().topOf(feed), Pointing.DOWN, 48).withItem(cargo);
        mark(
            feed, INPUT,
            "Load the input bus. The driver automatically sends up to eight stacks in one pulse each second."
        );
        view(BASE.above(9), 44, -28, 5);
        scene.idle(22);
        ship(feed, output, cargo);
        mark(output, GREEN, "If the cargo stays put, check the team, beam, cooling and output space at the ring.");
    }

    private void ship(BlockPos from, BlockPos to, ItemStack cargo) {
        var arc = new PonderPipeFlow(
            List.of(from.getCenter(), from.above(16).getCenter(), to.above(16).getCenter(), to.getCenter()), 18
        );
        arc.send(scene, cargo);
        scene.idle(arc.ticks());
        scene.effects().indicateSuccess(to);
        scene.idle(16);
    }

    @PonderScene(groups = { PLUME_COLLECTION, STATION_CAPTURE }, file = "ponder_gt_base", order = 14)
    public static void plume(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_plume", "Harvesting Europa's Plumes");
        new SpaceFreightScenes(scene, util).collect();
        scene.markAsFinished();
    }

    private void collect() {
        var vent = BASE.below(6);
        var ice = box(vent.offset(-8, -1, -8), vent.offset(8, 0, 8));
        scene.world().setBlocks(ice, PRESSURE_ICE.getDefaultState());
        scene.world().setBlock(vent, OCEAN_FISSURE.getDefaultState());
        view(vent.above(2), 15, -33, 31);
        scene.world().showSection(ice, DOWN);
        scene.idle(18);
        var jet = scene.effects().particleEmitterWithinBlockSpace(EuropaPlumes.ICE_PLUME, new Vec3(0, .25, 0));
        scene.effects().emitParticles(vent.above().getCenter(), jet, 3, 93);
        mark(vent, INPUT, "Find a natural vent on Europa. Placing a fissure block elsewhere will not create a vent.");
        var gap = box(vent.above(), BASE.below());
        var plug = vent.above(3);
        scene.world().setBlock(plug, PRESSURE_ICE.getDefaultState());
        scene.world().showSection(util.select().position(plug), DOWN);
        scene.idle(16);
        mark(
            gap, RED,
            "Align the middle of the tower base six blocks above the fissure. All five spaces between must be air."
        );
        scene.world().hideSection(util.select().position(plug), UP);
        scene.idle(18);
        scene.world().setBlock(plug, Blocks.AIR.defaultBlockState());
        scene.effects().emitParticles(vent.above().getCenter(), jet, 2, 136);
        var core = new SpaceAssembly(OUTPOST_CORE, BASE.north(13));
        view(BASE.north(4).above(3), 34, -13, 28);
        show(core);
        var tower = core.attach(PLUME_LAUNCHER, SOUTH);
        var power = BASE.offset(-2, 1, 6);
        var bus = BASE.offset(2, 1, 6);
        fitTower(tower, power, bus);
        var body = show(tower);
        mark(
            power, INPUT,
            "Connect the tower to the outpost and supply EU. Nearby vents in a cluster share the same pressure cycle."
        );
        view(bus, 14, -14, 32);
        scene.overlay().showControls(util.vector().topOf(bus), Pointing.DOWN, 48).withItem(ICE_SPIRES.asStack());
        mark(bus, GREEN, "Tier I harvests ice spires locally. Leave space in the output bus.");

        scene.addKeyframe();
        view(BASE.above(10), 36, -16, 31);
        scene.world().hideIndependentSection(body, UP);
        scene.idle(20);
        scene.world().setBlocks(tower.body(util), Blocks.AIR.defaultBlockState());
        var upgraded = new SpaceAssembly(PLUME_LAUNCHER, BASE, SOUTH, true);
        fitTower(upgraded, power, bus);
        show(upgraded);
        mark(
            BASE.above(22), INPUT,
            "Rebuild the tower to Tier II. Its launch window opens only at the peak of a magnetic storm."
        );
        var target = BASE.east(14);
        view(target.north(3).above(5), 26, -24, 31);
        var station = new SpaceAssembly(STATION_CORE, target.north(10));
        var ring = station.attach(ORBITAL_CAPTURE_RING, SOUTH);
        var output = target.offset(2, 1, 3);
        ring.hatch(output, GTMachines.ITEM_EXPORT_BUS[UV].getBlock(), SOUTH);
        show(station);
        show(station.attach(RADIATOR_WING, EAST));
        show(ring);
        var port = ring.find(INPUT_PORT.getBlock());
        view(port.south(2), 14, -23, 45);
        illuminate(port, OpticalBand.DUV);
        mark(port, INPUT, "Supply DUV to a capture ring on your team's station. An NUV ring will not accept a plume.");
        view(BASE.east(9).above(10), 43, -19, 13);
        scene.idle(26);
        scene.effects().emitParticles(vent.above().getCenter(), jet, 3, 76);
        var tip = BASE.above(26);
        scene.effects().emitParticles(tip.getCenter(), jet, 4, 18);
        ship(tip, output, ICE_SPIRES.asStack(16));
        mark(
            output, GREEN,
            "With enough launch energy and a ready ring, the whole harvest goes to orbit instead of the local bus."
        );
        mark(bus, INPUT, "Outside the peak, or if the launch fails, the tower returns to local collection.");
    }

    private static void fitTower(SpaceAssembly tower, BlockPos power, BlockPos bus) {
        tower.hatch(power, GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), SOUTH);
        tower.hatch(bus, GTMachines.ITEM_EXPORT_BUS[UV].getBlock(), SOUTH);
    }

    private void illuminate(BlockPos port, OpticalBand band) {
        var optics = new PonderOptics(scene, util);
        var source = port.south(7);
        optics.port(source, NORTH, false);
        scene.world().showSection(util.select().position(source), DOWN);
        optics.fiber(source.north(), port.south());
        scene.idle(20);
        optics.light(source.north(), port.south(), band, OpticalFlux.SOURCE_FLUX);
        optics.signal(source, band);
        optics.signal(port, band);
    }
}
