package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMaintenanceDemo;

import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LuV;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.AUTO_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CLEANING_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CONFIGURABLE_AUTO_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CONFIGURABLE_CLEANING_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CONFIGURABLE_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.CONFIGURABLE_STERILE_MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.MAINTENANCE;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class MaintenanceScenes {

    @PonderScene(groups = MAINTENANCE, file = "ponder_gt_base")
    public static void manual(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_maintenance", "Maintenance and Repairs");
        var demo = new PonderMaintenanceDemo(scene, util, GTMachines.MAINTENANCE_HATCH);
        demo.highlight(
            "A new maintenance hatch starts with six faults. The reactor forms but cannot start a recipe.",
            PonderPalette.RED
        );
        scene.text(85, "Right-click the hatch. The icons show which tools are missing for the repair.");
        demo.repairPanel(false);
        scene.text(85, "Carry the tools in your inventory and click the repair button beside the tape slot.");
        demo.repairPanel(true);

        scene.addKeyframe();
        scene.text(
            80, "Alternatively, right-click a faulty hatch with one roll of duct tape to fix all current faults."
        );
        demo.tape();
        scene.text(85, "Once repaired, the reactor can start. More faults can develop as it runs.");
        demo.makeRubber();
        demo.highlight(
            "Stock the tape slot to repair future faults automatically. Each multiblock needs its own hatch.",
            PonderPalette.GREEN
        );
        demo.finish();
    }

    @PonderScene(groups = CONFIGURABLE_MAINTENANCE, file = "ponder_gt_base")
    public static void configurable(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_configurable_maintenance", "Duration and Maintenance Frequency");
        var demo = new PonderMaintenanceDemo(scene, util, GTMachines.CONFIGURABLE_MAINTENANCE_HATCH);
        demo.highlight(
            "This hatch still needs repairs. Open it to check the tools or use duct tape.", PonderPalette.INPUT
        );
        scene.text(80, "Repair the hatch before adjusting its duration multiplier.");
        demo.tape();
        scene.text(110, "The duration multiplier ranges from 0.90 to 1.10. Start at 1.00.");
        demo.configure(1f);
        scene.text(85, "Use this batch as a reference. Changing duration alone does not change EU/t.");
        demo.makeRubber();

        scene.addKeyframe();
        scene.text(110, "At 0.90 a batch takes 10%% less time, but maintenance checks occur three times as often.");
        demo.configure(0.9f);
        scene.text(85, "The same batch finishes sooner. Keep spare tape in the hatch.");
        demo.makeRubber();
        scene.text(110, "At 1.10 a batch takes 10%% longer, but checks occur only one fifth as often.");
        demo.configure(1.1f);
        demo.finish();
    }

    @PonderScene(groups = AUTO_MAINTENANCE, file = "ponder_gt_base")
    public static void automatic(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_auto_maintenance", "Automatic Maintenance");
        var demo = new PonderMaintenanceDemo(scene, util, GTMachines.MAINTENANCE_HATCH);
        demo.highlight(
            "An ordinary hatch can run out of tape. Unrepaired faults block the next recipe.", PonderPalette.RED
        );

        demo.replace(GTMachines.AUTO_MAINTENANCE_HATCH);
        demo.highlight(
            "Replace the old hatch in the same position. The automatic hatch needs neither tools nor tape.",
            PonderPalette.GREEN
        );
        scene.text(85, "Automatic maintenance prevents new maintenance faults, but does not speed up processing.");
        demo.makeRubber();
        demo.highlight(
            "There is no settings screen. Use a configurable automatic hatch to change duration.", PonderPalette.INPUT
        );
        demo.finish();
    }

    @PonderScene(groups = CONFIGURABLE_AUTO_MAINTENANCE, file = "ponder_gt_base")
    public static void configurableAuto(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_configurable_auto_maintenance", "Automatic Maintenance and Recipe Timing");
        var demo = new PonderMaintenanceDemo(scene, util, SFTPartMachines.CONFIGURABLE_AUTO_MAINTENANCE_HATCH);
        demo.highlight(
            "This hatch combines automatic maintenance with a wider range of duration settings.", PonderPalette.GREEN
        );
        scene.text(85, "Watch the progress bar for a batch at the default multiplier of 1.00.");
        demo.makeRubber();

        scene.addKeyframe();
        scene.text(110, "Right-click the hatch and enter 0.20. This is a duration multiplier, not a speed multiplier.");
        demo.configure(0.2f);
        scene.text(85, "The same batch now takes one fifth of the time at the same EU/t.");
        demo.makeRubber();
        scene.text(110, "At 5.00 the recipe takes five times as long. Neither setting causes maintenance faults.");
        demo.configure(5f);
        demo.finish();
    }

    @PonderScene(groups = CLEANING_MAINTENANCE, file = "ponder_gt_base")
    public static void cleaning(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cleaning_maintenance", "Cleanroom Conditions for a Multiblock");
        var demo = new PonderMaintenanceDemo(scene, util, GTMachines.AUTO_MAINTENANCE_HATCH);
        scene.text(85, "Etching this fiber-reinforced printed circuit board requires a cleanroom.");
        demo.showProduct(GTItems.EXTREME_CIRCUIT_BOARD.asStack());
        demo.highlight(
            "An automatic hatch prevents faults, but cannot satisfy the cleanroom requirement.", PonderPalette.RED
        );

        demo.replace(GTMachines.CLEANING_MAINTENANCE_HATCH);
        demo.highlight(
            "A cleaning hatch both maintains the reactor and supplies a cleanroom to its controller.",
            PonderPalette.GREEN
        );
        scene.text(85, "This reactor can now etch the board without a separate cleanroom structure.");
        demo.etchBoard();
        demo.showSeparateMachine(
            "The effect does not extend to a machine beside it. Sterile recipes also need a different setup."
        );
        demo.finish();
    }

    @PonderScene(groups = CONFIGURABLE_CLEANING_MAINTENANCE, file = "ponder_gt_base")
    public static void configurableCleaning(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_configurable_cleaning_maintenance", "Cleanroom Processing with Adjustable Duration");
        var demo = new PonderMaintenanceDemo(scene, util, SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH);
        demo.highlight(
            "This hatch provides automatic maintenance and a regular cleanroom to this reactor alone.",
            PonderPalette.GREEN
        );
        scene.text(85, "Use a recipe that needs a cleanroom. A sterile cleanroom is a different requirement.");
        demo.showProduct(GTItems.EXTREME_CIRCUIT_BOARD.asStack());
        scene.text(85, "At 1.00 the reactor meets the cleanroom requirement and runs at its usual speed.");
        demo.etchBoard();

        scene.addKeyframe();
        scene.text(110, "Set the duration to 0.50. The range is 0.20 to 5.00, independent of the cleanroom condition.");
        demo.configure(0.5f);
        scene.text(85, "The next batch takes half as long, without tools, tape or a separate cleanroom.");
        demo.etchBoard();
        demo.finish();
    }

    @PonderScene(groups = CONFIGURABLE_STERILE_MAINTENANCE, file = "ponder_gt_base")
    public static void configurableSterile(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_configurable_sterile_maintenance", "One Hatch for Standard and Sterile Recipes");
        var demo = new PonderMaintenanceDemo(scene, util, SFTPartMachines.CONFIGURABLE_CLEANING_MAINTENANCE_HATCH, LuV);
        demo.highlight(
            "This hatch supplies a standard cleanroom. Stem cells require sterile conditions.", PonderPalette.RED
        );
        scene.text(85, "Grow your first stem cells in a sterile cleanroom. Use 64 to assemble the new hatch.");
        demo.showProduct(GTItems.STEM_CELLS.asStack(64));

        demo.replace(SFTPartMachines.CONFIGURABLE_STERILE_MAINTENANCE_HATCH);
        demo.highlight(
            "The new hatch keeps automatic maintenance and supplies both cleanroom types to this reactor.",
            PonderPalette.GREEN
        );
        scene
            .text(110, "You can still adjust the duration from 0.20 to 5.00. Set it to 0.50 to halve the recipe time.");
        demo.configure(0.5f);
        scene.text(85, "The reactor now grows stem cells under sterile conditions.");
        demo.growStemCells();

        scene.addKeyframe();
        scene.text(85, "A sterile cleanroom alone cannot etch this board. It needs a standard cleanroom.");
        demo.showProduct(GTItems.EXTREME_CIRCUIT_BOARD.asStack());
        scene.text(85, "Keep the same hatch and settings. The reactor can etch the board immediately.");
        demo.etchBoard();
        demo.highlight(
            "This is a complete upgrade to the configurable maintenance hatches. No room switching is needed.",
            PonderPalette.GREEN
        );
        demo.finish();
    }
}
