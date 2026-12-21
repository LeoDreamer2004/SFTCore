package org.leodreamer.sftcore.integration.ponder.scene.mek;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.mekanism.PonderMechanicalPipe;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

import mekanism.api.SerializationConstants;
import mekanism.api.text.EnumColor;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tile.TileEntityTeleporter;
import mekanism.common.util.NBTUtils;
import mekanism.generators.common.registries.GeneratorsBlocks;
import mekanism.generators.common.registries.GeneratorsItems;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.MEK_MULTIBLOCK;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(MEK_MULTIBLOCK)
public final class MEKMultiblockScenes {

    private MEKMultiblockScenes() {}

    @PonderScene(groups = DYNAMIC_TANK, file = "ponder_dynamic_tank", order = 1)
    public static void dynamicTank(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("dynamic_tank", "Storing Fluids and Chemicals in a Dynamic Tank");
        var tank = new MekStructure(scene, util);
        var sel = util.select();

        tank.show(MekanismBlocks.DYNAMIC_TANK.get());
        tank.explain("Build all twelve edges with Dynamic Tanks. Each outside dimension can be 3 to 18 blocks.");
        tank.highlight(
            sel.fromTo(2, 2, 2, 4, 3, 4), PonderPalette.BLUE,
            "Leave the inside empty. Increasing the outer volume adds capacity."
        );

        scene.addKeyframe();
        tank.shell(MekanismBlocks.DYNAMIC_TANK.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        tank.explain("Close the faces with more Dynamic Tanks or Structural Glass. Leave two openings for valves.");
        var valves = tank.show(MekanismBlocks.DYNAMIC_VALVE.get());
        tank.highlight(
            valves, PonderPalette.INPUT,
            "Both Dynamic Valves access the same tank. Use Mechanical Pipes for fluids or Pressurized Tubes for chemicals."
        );

        scene.addKeyframe();
        var pipe = new PonderMechanicalPipe(util.grid().at(4, 2, 0), Direction.NORTH, 1);
        pipe.connect(scene);
        tank.show(MekanismBlocks.BASIC_MECHANICAL_PIPE.get());
        tank.configure(pipe.start());
        pipe.inlet(scene, ConnectionType.PULL);
        pipe.waterLevel(scene, 1);
        tank.explain("Set the pipe or tube connection to Pull to drain the tank. Empty it before changing contents.");
        scene.markAsFinished();
    }

    @PonderScene(groups = THERMAL_EVAPORATION, file = "ponder_thermal_evaporation", order = 2)
    public static void evaporation(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thermal_evaporation", "Evaporating Water into Brine and Lithium");
        var tower = new MekStructure(scene, util);
        var sel = util.select();

        tower.show(MekanismBlocks.THERMAL_EVAPORATION_BLOCK.get());
        tower.explain("Build a 4 by 4 base and raise the corner posts. The entire plant must be 3 to 18 blocks tall.");
        tower.shell(MekanismBlocks.THERMAL_EVAPORATION_BLOCK.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        tower.highlight(
            sel.fromTo(2, 5, 2, 3, 5, 3), PonderPalette.BLUE,
            "Fill the walls but leave the central 2 by 2 shaft open through the top."
        );

        scene.addKeyframe();
        var controller = tower.show(MekanismBlocks.THERMAL_EVAPORATION_CONTROLLER.get());
        tower.highlight(
            controller, PonderPalette.GREEN,
            "Fit exactly one Thermal Evaporation Controller in a wall. Check the temperature and production rate here."
        );
        tower.show(MekanismBlocks.THERMAL_EVAPORATION_VALVE.get());
        tower.highlight(
            sel.fromTo(2, 2, 1, 3, 2, 1), PonderPalette.INPUT,
            "Feed water through one valve and extract brine through another. A second plant turns brine into liquid lithium."
        );

        scene.addKeyframe();
        var heater = tower.show(MekanismBlocks.RESISTIVE_HEATER.get());
        tower.highlight(
            heater, PonderPalette.OUTPUT,
            "Place a Resistive Heater against a third valve. Power it from the side and set its energy usage."
        );
        scene.overlay().showControls(util.vector().topOf(1, 5, 1), Pointing.DOWN, 55)
            .withItem(GeneratorsBlocks.ADVANCED_SOLAR_GENERATOR.asItem().getDefaultInstance());
        tower.explain(
            "For solar heating, replace the four top corners with Advanced Solar Generators exposed to sunlight."
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = INDUCTION_MATRIX, file = "ponder_induction_matrix", order = 3)
    public static void inductionMatrix(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("induction_matrix", "Induction Matrix Capacity and Transfer Rate");
        var matrix = new MekStructure(scene, util);
        var sel = util.select();

        matrix.show(sel.layer(1));
        matrix.explain(
            "Start with Induction Casing. Each side can be 3 to 18 blocks long. Leave room for two internal parts."
        );
        var cells = matrix.show(sel.fromTo(2, 2, 2, 4, 2, 4));
        matrix.highlight(
            cells, PonderPalette.GREEN,
            "Induction Cells store energy. Their capacities add up, even when you mix tiers."
        );

        scene.addKeyframe();
        var providers = matrix.show(MekanismBlocks.BASIC_INDUCTION_PROVIDER.get());
        matrix.highlight(
            providers, PonderPalette.OUTPUT,
            "Induction Providers set the transfer limit per tick. Add providers if the matrix fills or drains too slowly."
        );
        matrix.shell(MekanismBlocks.INDUCTION_CASING.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        matrix.explain(
            "Keep the edges solid. Use casing or Structural Glass on the faces and leave unused space inside empty."
        );

        scene.addKeyframe();
        matrix.show(MekanismBlocks.INDUCTION_PORT.get());
        matrix.configure(util.grid().at(4, 2, 1));
        matrix.ports(
            sel.position(2, 2, 1), sel.position(4, 2, 1),
            "Induction Ports start in input mode. Sneak and right-click one with a Configurator to output energy."
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = THERMOELECTRIC_BOILER, file = "ponder_thermoelectric_boiler", order = 4)
    public static void boiler(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("thermoelectric_boiler", "Boiling Water with Heat or Superheated Sodium");
        var boiler = new MekStructure(scene, util);
        var sel = util.select();

        boiler.show(sel.layer(1));
        boiler.explain(
            "Start with Boiler Casing. This 5 by 5 boiler is six blocks tall, with separate water and steam chambers."
        );
        var heaters = boiler.show(MekanismBlocks.SUPERHEATING_ELEMENT.get());
        boiler.highlight(
            heaters, PonderPalette.OUTPUT,
            "Connect all Superheating Elements face to face in the lower chamber. More elements raise the boiling limit."
        );
        scene.addKeyframe();
        var divider = boiler.show(MekanismBlocks.PRESSURE_DISPERSER.get());
        boiler.highlight(
            divider, PonderPalette.BLUE,
            "Cover one entire interior layer with Pressure Dispersers. Keep the space above them clear for steam."
        );
        boiler.shell(MekanismBlocks.BOILER_CASING.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        boiler.explain(
            "Use casing on the edges and Structural Glass or casing on the faces. The divider separates water and steam."
        );

        scene.addKeyframe();
        boiler.show(MekanismBlocks.BOILER_VALVE.get());
        boiler.highlight(
            sel.position(2, 2, 1).add(sel.position(4, 2, 1)), PonderPalette.INPUT,
            "Feed water into a Boiler Valve. Use a second valve for external heat or superheated sodium from a fission reactor."
        );
        boiler.configure(util.grid().at(2, 5, 1));
        boiler.highlight(
            sel.position(2, 5, 1), PonderPalette.OUTPUT,
            "Sneak and right-click with a Configurator to select steam output. Route steam to an Industrial Turbine."
        );
        boiler.highlight(
            sel.position(4, 5, 1), PonderPalette.GREEN,
            "When using sodium, set a separate valve to coolant output and return the cooled sodium to the reactor."
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = TURBINE, file = "ponder_turbine", order = 5)
    public static void turbine(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("turbine", "Industrial Turbine and Water Recovery");
        var turbine = new MekStructure(scene, util);
        var sel = util.select();

        turbine.show(sel.layer(1));
        turbine.explain(
            "Use odd base dimensions from 5 to 17 blocks and a height of up to 18. This turbine is 5 by 5 by 7."
        );
        var shaft = turbine.show(GeneratorsBlocks.TURBINE_ROTOR.get());
        turbine.use(util.grid().at(3, 3, 3), GeneratorsItems.TURBINE_BLADE.asStack());
        turbine.highlight(
            shaft, PonderPalette.GREEN,
            "Stack rotors in the center. Right-click to fit up to two blades per rotor. This shaft carries six."
        );

        scene.addKeyframe();
        var hub = turbine.show(GeneratorsBlocks.ROTATIONAL_COMPLEX.get());
        turbine.highlight(
            hub, PonderPalette.OUTPUT,
            "Cap the uninterrupted shaft with a single Rotational Complex."
        );
        var divider = turbine.show(MekanismBlocks.PRESSURE_DISPERSER.get());
        turbine.highlight(
            divider, PonderPalette.BLUE,
            "Fill every other space in the same interior layer with Pressure Dispersers."
        );
        var coils = turbine.show(GeneratorsBlocks.ELECTROMAGNETIC_COIL.get());
        turbine.highlight(
            coils, PonderPalette.OUTPUT,
            "Start the connected coils directly above the hub. Each supports four blades by default, so use two here."
        );

        scene.addKeyframe();
        var condensers = turbine.show(GeneratorsBlocks.SATURATING_CONDENSER.get());
        turbine.highlight(
            condensers, PonderPalette.INPUT,
            "Saturating Condensers turn spent steam back into water. More condensers raise the recovery limit, not power output."
        );
        turbine.explain(
            "If an infinite water source keeps up at full load, skip the condensers and return pipes. Unused interior space above the divider can stay empty."
        );
        turbine.shell(GeneratorsBlocks.TURBINE_CASING.get(), MekanismBlocks.STRUCTURAL_GLASS.get());
        turbine.explain(
            "Build the edges with Turbine Casing. Seal the faces with casing or Structural Glass, leaving spaces for vents and valves."
        );
        var vents = turbine.show(GeneratorsBlocks.TURBINE_VENT.get());
        turbine.highlight(
            sel.fromTo(1, 7, 1, 5, 7, 5), PonderPalette.BLUE,
            "Seal the entire roof. Here, 20 casing blocks and five vents cover all 25 spaces."
        );
        turbine.highlight(
            vents, PonderPalette.GREEN,
            "Even without water recovery, at least one Turbine Vent must sit at or above the Rotational Complex."
        );

        scene.addKeyframe();
        turbine.highlight(
            vents, PonderPalette.INPUT,
            "To reuse the water, run Mechanical Pipes from the vents back to the boiler or water-cooled reactor."
        );
        var valves = turbine.show(GeneratorsBlocks.TURBINE_VALVE.get());
        turbine.highlight(
            valves, PonderPalette.INPUT,
            "Feed steam to a Turbine Valve with Pressurized Tubes. Connect a Universal Cable to a valve to take out power."
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = MEK_TELEPORTER, file = "ponder_mek_teleporter", order = 10)
    public static void teleporter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mek_teleporter", "Linking Two Teleporters");
        var gates = new MekStructure(scene, util);
        var sel = util.select();
        var source = util.grid().at(6, 1, 3);
        var destination = util.grid().at(2, 1, 5);

        gates.show(sel.position(source));
        gates.explain("Place a Teleporter at the bottom center of the doorway. Leave room for power underneath.");
        gates.show(sel.fromTo(5, 1, 3, 7, 4, 3));
        gates.highlight(
            sel.fromTo(source.above(), source.above(2)), PonderPalette.BLUE,
            "Use nine Teleporter Frames to complete a 3 by 4 rectangle. Leave the two spaces above the machine clear."
        );

        scene.addKeyframe();
        gates.show(sel.fromTo(1, 1, 5, 3, 4, 5));
        gates.explain(
            "Build another gate at the destination. Keep both ends loaded and power both machines for a round trip."
        );
        var terminals = sel.position(source).add(sel.position(destination));
        gates.highlight(
            terminals, PonderPalette.INPUT,
            "Create a frequency on the first Teleporter and select that same frequency on the second."
        );

        scene.addKeyframe();
        scene.addInstruction(ponder -> {
            // Only sync the visible field. The schematic must not register a real frequency.
            var level = ponder.getWorld();
            var update = new CompoundTag();
            update.putBoolean(SerializationConstants.RENDERING, true);
            NBTUtils.writeEnum(update, SerializationConstants.COLOR, EnumColor.AQUA);
            for (var pos : terminals) {
                if (level.getBlockEntity(pos) instanceof TileEntityTeleporter tile) {
                    tile.handleUpdateTag(update, level.registryAccess());
                }
            }
            ponder.getBaseWorldSection().queueRedraw();
        });
        gates.explain(
            "Walk into the active field to travel. Use a separate frequency for each pair to keep routes predictable."
        );
        scene.overlay().showControls(util.vector().topOf(destination), Pointing.DOWN, 55)
            .withItem(MekanismItems.PORTABLE_TELEPORTER.asStack());
        gates.explain(
            "A charged Portable Teleporter on the same frequency can take you to a gate without a local frame."
        );
        scene.markAsFinished();
    }
}
