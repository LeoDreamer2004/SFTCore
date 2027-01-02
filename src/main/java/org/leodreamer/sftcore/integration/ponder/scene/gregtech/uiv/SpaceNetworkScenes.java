package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uiv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.createmod.ponder.api.scene.SceneBuildingUtil;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.UEV;
import static net.createmod.ponder.api.PonderPalette.*;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines.*;
import static org.leodreamer.sftcore.common.dimension.space.SpaceDestination.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.SPACEFLIGHT;

@PonderSceneScanned
@WithPonderTags(SPACEFLIGHT)
public final class SpaceNetworkScenes extends SpaceLesson {

    private SpaceNetworkScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        super(scene, util);
    }

    @PonderScene(groups = SPACE_STATION, file = "ponder_gt_base", order = 10)
    public static void station(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_station", "Building a Space Station");
        new SpaceNetworkScenes(scene, util).orbit();
        scene.markAsFinished();
    }

    private void orbit() {
        var core = new SpaceAssembly(STATION_CORE, BASE.west(12));
        view(BASE.west(12).above(4), 18, -25, 209);
        core.place(scene);
        scene.world().showSection(core.body(util), DOWN);
        scene.idle(18);
        mark(
            core.controller(), GREEN,
            "Start with one enabled station core in low Earth orbit. Every connected branch shares this core."
        );
        var port = core.socket(EAST);
        view(port, 11, -17, 238);
        mark(
            port.above(2), INPUT,
            "Look for the marker on the rim. The open passage, not the marker, is the centre of the connection."
        );
        var node = core.attach(TRUSS_NODE, EAST);
        view(port.east(3), 21, -28, 209);
        dock(
            core, node, EAST, 2,
            "Bring two station frames together. The openings must line up and the two faces must touch."
        );
        scene.addKeyframe();
        view(node.socket(UP), 17, -55, 156);
        mark(
            node.socket(UP), INPUT,
            "A four-way truss branches on one floor. The six-way truss also has openings above and below."
        );
        var shaft = node.attach(ORBITAL_CORRIDOR, UP);
        view(node.socket(UP).above(5), 27, -19, 155);
        show(shaft);
        mark(
            shaft.body(util), GREEN,
            "Rotate a corridor to climb a deck. Corridors can be chained and use no power or cooling."
        );
        scene.addKeyframe();
        var wing = node.attach(RADIATOR_WING, EAST);
        view(node.socket(EAST).east(5), 23, -21, 236);
        show(wing);
        mark(
            wing.controller(), GREEN,
            "A working module ends a branch. To add another one, branch off the core or a truss, not the module."
        );
        var panel = wing.socket(WEST).east(9).above(3);
        var obstruction = panel.east();
        mark(
            panel, GREEN, "The core dissipates 4 heat. Each clear radiator wing adds 20, bringing this station to 24."
        );
        view(panel, 13, -16, 250);
        scene.world().setBlock(obstruction, TITANIUM_ALUMINIUM_CASING.getDefaultState());
        scene.world().showSection(util.select().position(obstruction), WEST);
        scene.idle(18);
        mark(obstruction, RED, "One solid block against either radiating face disables the whole wing.");
        scene.world().hideSection(util.select().position(obstruction), EAST);
        scene.idle(18);
        scene.world().setBlock(obstruction, Blocks.AIR.defaultBlockState());
        scene.effects().indicateSuccess(panel);
        view(BASE.above(6), 39, -26, 164);
        mark(
            core.controller(), GREEN,
            "Read heat demand at the core. If capacity runs short, work waits for cooling. A paused lab keeps its progress."
        );
        say("A second core on the same network stops every branch. Separate the networks or remove the extra core.");
        scene.addKeyframe();
        scene.world().hideSection(core.upperDeck(util), UP);
        scene.idle(20);
        showReturnDisplay(
            core, "With your team's orbit gate online, right-click BACK beside the station core to return to ground."
        );
    }

    @PonderScene(groups = PLANETARY_OUTPOST, file = "ponder_gt_base", order = 11)
    public static void outpost(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_outpost", "Extending a Planetary Outpost");
        new SpaceNetworkScenes(scene, util).outpost();
        scene.markAsFinished();
    }

    private void outpost() {
        var center = BASE.east(52);
        scene.addInstruction(ponder -> ponder.getWorld().setBounds(new BoundingBox(0, 0, 0, 170, 48, 64)));
        var core = new SpaceAssembly(OUTPOST_CORE, center);
        view(center.above(3), 18, -28, 201);
        var floor = center.below();
        var ground = box(floor.offset(-82, 0, -10), floor.offset(82, 0, 10));
        scene.world().setBlocks(ground, TWILIGHT_BASALT.getDefaultState());
        scene.world()
            .setBlocks(box(floor.offset(-82, 0, -10), floor.offset(-49, 0, 10)), RIMED_BASALT.getDefaultState());
        scene.world()
            .setBlocks(box(floor.offset(49, 0, -10), floor.offset(82, 0, 10)), VITRIFIED_BASALT.getDefaultState());
        scene.world().showSection(ground, DOWN);
        show(core);
        mark(
            core.controller(), GREEN,
            "Europa and Mercury use the same outpost core. Build one per network and switch it on."
        );
        var path = core.attach(OUTPOST_CORRIDOR, EAST);
        view(core.socket(EAST).east(3), 21, -28, 215);
        dock(
            core, path, EAST, 2,
            "Meet the two armoured frames face to face. Station airlocks do not connect to outpost corridors."
        );
        var fork = path.attach(OUTPOST_CROSSING, EAST);
        view(path.socket(EAST), 25, -46, 204);
        show(fork);
        mark(
            fork.body(util), INPUT,
            "Use a four-way junction to split the route, or a six-way junction to add a vertical corridor."
        );
        say(
            "A process module ends the route. Check its controller for the connected core before supplying its own hatches."
        );

        scene.addKeyframe();
        view(center.east(36), 62, -35, 173);
        scene.text(
            CAPTION, "On Mercury the terminator stays at X = 0. Chain corridors east towards the permanent daylight."
        );
        for (int i = 0; i < 3; i++) {
            fork = fork.attach(OUTPOST_CORRIDOR, EAST);
            show(fork);
        }
        scene.idle(42);
        var pump = fork.attach(STELLAR_PUMP, EAST);
        pump.hatch(pump.controller().south(), GTMachines.ENERGY_INPUT_HATCH[UEV].getBlock(), SOUTH);
        view(center.east(70).above(7), 30, -26, 137);
        show(pump);
        mark(
            pump.controller(), GREEN,
            "The stellar pump and solar furnace check the X coordinate of their own controller. Both require X > 48."
        );
        scene.addKeyframe();
        view(center.west(30), 74, -34, 181);
        var west = core;
        scene.text(CAPTION, "Extend a second branch west. At X < -48 the ground is in permanent darkness.");
        for (int i = 0; i < 5; i++) {
            west = west.attach(OUTPOST_CORRIDOR, WEST);
            show(west);
        }
        scene.idle(12);
        var workshop = west.attach(SHIELDED_HABITAT, WEST);
        view(center.west(70).above(4), 27, -31, 229);
        show(workshop);
        mark(
            workshop.controller(), GREEN,
            "Inside a pressurized nightside workshop, eligible cryogenic machines save up to 50%% EU. The colder, the better."
        );
        view(center.above(4), 112, -32, 180);
        say("Both wings share the same outpost. Only the local conditions differ.");
    }

    @PonderScene(
        groups = { STATION_WORKSHOP, OUTPOST_WORKSHOP, OUTPOST_FIELD, HABITAT_DOORS }, file = "ponder_gt_base",
        order = 12
    )
    public static void habitat(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("space_habitat", "Operating a Pressurized Workshop");
        new SpaceNetworkScenes(scene, util).workshop();
        scene.markAsFinished();
    }

    private void workshop() {
        var lathe = BASE.above();
        PonderPowerLine.placeMachine(scene, lathe, GTMachines.LATHE[LV].getBlock(), SOUTH);
        scene.world().showSection(util.select().position(lathe), DOWN);
        view(lathe, 7, -24, 28);
        mark(lathe, RED, "Regular machines cannot work in vacuum. Supplying more power will not help.");
        var core = new SpaceAssembly(OUTPOST_CORE, BASE.north(16));
        var cabin = core.attach(SHIELDED_HABITAT, SOUTH);
        view(BASE.north(6).above(3), 33, -33, 30);
        show(core);
        cabin.place(scene);
        var roof = box(BASE.offset(-9, 3, -9), BASE.offset(9, 16, 9));
        scene.world().showSection(cabin.body(util).substract(roof).substract(util.select().position(lathe)), DOWN);
        scene.idle(20);
        mark(
            lathe, GREEN,
            "Put the machine in the main chamber of a connected Shielded Habitat. The airlock is not workshop space."
        );
        scene.world().showSection(roof, DOWN);
        scene.idle(20);
        mark(
            cabin.controller(), INPUT,
            "Check the pressure at the controller. In orbit use an Industrial Habitat and reserve 4 cooling for it."
        );
        scene.addKeyframe();
        var outer = lathe.south(9);
        var inner = lathe.south(6);
        view(outer, 9, -16, 15);
        use(outer);
        scene.idle(16);
        var outside = box(outer, outer.above());
        var inside = box(inner, inner.above());
        scene.world().modifyBlocks(outside, state -> state.setValue(OPEN, true));
        scene.text(CAPTION, "Right-click or use redstone to open the outer door. Step inside and close it behind you.");
        scene.idle(60);
        use(outer);
        scene.idle(12);
        scene.world().modifyBlocks(outside, state -> state.setValue(OPEN, false));
        scene.idle(36);
        scene.world().hideSection(roof, UP);
        view(inner, 12, -55, 25);
        scene.idle(22);
        use(inner);
        scene.idle(16);
        scene.world().modifyBlocks(inside, state -> state.setValue(OPEN, true));
        scene.overlay().showOutline(GREEN, inner, inside, 60);
        scene.overlay().showOutline(RED, outer, outside, 60);
        scene.text(
            CAPTION, "Now open the inner door. Opening both doors of the same airlock depressurizes the workshop."
        );
        scene.idle(60);
        use(inner);
        scene.idle(12);
        scene.world().modifyBlocks(inside, state -> state.setValue(OPEN, false));
        scene.idle(36);
        scene.addKeyframe();
        view(lathe, 23, -46, 30);
        mark(
            lathe, INPUT,
            "On Europa the chamber admits Jupiter's field. It rises from 0.25 T to 16–20 T during a storm."
        );
        var reservoir = core.attach(FLUX_RESERVOIR, EAST);
        view(BASE.north(8).east(5).above(3), 36, -32, 41);
        show(reservoir);
        mark(
            reservoir.controller(), GREEN,
            "Enable a Magnetic Flux Reservoir on this network to hold all its shielded workshops at 16 T."
        );
        mark(lathe, INPUT, "Field strength alone cannot replace a required uniform field or gradient.");
    }
}
