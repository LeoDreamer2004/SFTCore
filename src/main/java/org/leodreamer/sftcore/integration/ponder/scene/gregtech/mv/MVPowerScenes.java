package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderTurbinePanel;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtSingle;
import static com.gregtechceu.gtceu.common.data.GTMaterials.AnnealedCopper;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.LATHE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.TURBINE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.setup;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.MV_GENERATORS;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.MV_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class MVPowerScenes {

    @PonderScene(groups = MV_MACHINES, file = "ponder_gt_base", order = 1)
    public static void overclock(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mv_overclock", "Overclocking and Energy per Batch");
        var line = setup(scene, util, LV, LV);
        scene.world().showSection(line.connect(scene, util, cableGtSingle, AnnealedCopper), Direction.DOWN);
        scene.idle(15);
        scene.world().setMachineWorking(TURBINE, true);
        scene.focus(Vec3.atCenterOf(LATHE), 1.4f);
        scene.text(105, "An LV lathe draws 16 EU/t to turn an iron ingot into rods. Watch the progress bar.");
        turnRod(scene, line, 96);
        scene.resetFocus();

        scene.addKeyframe();
        scene.world().setMachineWorking(TURBINE, false);
        placeMachine(scene, LATHE, GTMachines.LATHE[MV].getBlock(), Direction.NORTH);
        placeMachine(scene, TURBINE, GTMachines.STEAM_TURBINE[MV].getBlock(), Direction.WEST);
        scene.overlay().showOutlineWithText(util.select().position(LATHE), 95)
            .text("Upgrade the lathe and its supply to MV. The lathe automatically overclocks this LV recipe.");
        scene.idle(105);
        scene.world().setMachineWorking(TURBINE, true);
        scene.focus(Vec3.atCenterOf(LATHE), 1.4f);
        scene.text(85, "One standard overclock quadruples power to 64 EU/t and roughly halves the processing time.");
        turnRod(scene, line, 48);
        scene.resetFocus();
        scene.text(
            95, "The output per batch stays the same. Four times the power for half the time costs about twice the EU."
        );
        scene.idle(105);

        scene.addKeyframe();
        var second = LATHE.north(2);
        var supply = TURBINE.north(2);
        placeMachine(scene, LATHE, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        placeMachine(scene, TURBINE, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.WEST);
        placeMachine(scene, second, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        placeMachine(scene, supply, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.WEST);
        var parallel = new PonderPowerLine(supply, second);
        scene.world().showSection(
            parallel.connect(scene, util, cableGtSingle, AnnealedCopper)
                .add(util.select().position(second)).add(util.select().position(supply)),
            Direction.DOWN
        );
        scene.idle(20);
        for (var pos : new BlockPos[] { TURBINE, LATHE, supply, second }) {
            scene.world().setMachineWorking(pos, true);
        }
        scene.text(110, "Two LV lathes working in parallel draw only 32 EU/t together for roughly the same throughput.")
            .colored(PonderPalette.GREEN);
        PonderPowerLine.transmitTogether(scene, 120, 1, line, parallel);
        scene.markAsFinished();
    }

    private static void turnRod(SFTSceneBuilder scene, PonderPowerLine line, int workTicks) {
        var panel = new PonderGTRecipePanel(GTRecipeTypes.LATHE_RECIPES, GTCEu.id("lathe_iron_to_rod"), 18, workTicks);
        panel.show(scene, Vec3.atBottomCenterOf(LATHE.above()), 25);
        line.transmit(scene, panel.insertTicks());
        scene.world().setMachineWorking(LATHE, true);
        line.transmit(scene, panel.workTicks());
        scene.world().setMachineWorking(LATHE, false);
        scene.idle(35);
    }

    @PonderScene(groups = MV_GENERATORS, file = "ponder_gt_base", order = 1)
    public static void fuel(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("mv_fuel", "Generator Output and Fuel Consumption");
        scene.showBasePlate(5, 3);
        var lv = new BlockPos(1, 1, 2);
        var mv = lv.east(2);
        placeMachine(scene, lv, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.NORTH);
        placeMachine(scene, mv, GTMachines.STEAM_TURBINE[MV].getBlock(), Direction.NORTH);
        scene.world().showSection(util.select().position(lv).add(util.select().position(mv)), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(util.select().position(lv), 75)
            .text("At full load the LV steam turbine generates 32 EU/t.");
        scene.idle(85);
        scene.overlay().showOutlineWithText(util.select().position(mv), 85)
            .text("The MV turbine generates 128 EU/t, as much as four LV turbines.");
        scene.idle(95);

        scene.addKeyframe();
        var panel = new PonderTurbinePanel(100);
        scene.text(95, "Give each turbine 2560 mB of steam. Watch ten ticks at full load in slow motion.");
        scene.mui(Vec3.atBottomCenterOf(lv.east().above()), panel.workTicks() + 95, panel);
        scene.world().setMachineWorking(lv, true);
        scene.world().setMachineWorking(mv, true);
        scene.idle(panel.workTicks());
        scene.world().setMachineWorking(lv, false);
        scene.world().setMachineWorking(mv, false);
        scene.text(90, "LV used 640 mB and MV used 2560 mB. Both spend 2 mB of steam per EU.");
        scene.idle(105);

        scene.addKeyframe();
        scene
            .text(100, "Size the steam supply for four times the flow. The same fuel now runs out four times as fast.");
        scene.idle(110);
        placeMachine(scene, lv, GTMachines.GAS_TURBINE[MV].getBlock(), Direction.NORTH);
        placeMachine(scene, mv, GTMachines.COMBUSTION[MV].getBlock(), Direction.NORTH);
        scene.text(
            105,
            "Gas turbines and combustion generators also scale fuel with power. Overclocking the load costs extra EU per batch."
        );
        scene.idle(115);
        scene.markAsFinished();
    }
}
