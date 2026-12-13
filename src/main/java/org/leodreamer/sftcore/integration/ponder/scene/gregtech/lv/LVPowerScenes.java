package org.leodreamer.sftcore.integration.ponder.scene.gregtech.lv;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtDouble;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtSingle;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtSingle;
import static com.gregtechceu.gtceu.common.data.GTMaterials.ManganesePhosphide;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Tin;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.LATHE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.TURBINE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.setup;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.LV_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class LVPowerScenes {

    private static final Vec3 PANEL = Vec3.atBottomCenterOf(LATHE.above());

    @PonderScene(groups = LV_MACHINES, file = "ponder_gt_base", order = 1)
    public static void firstPower(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_power", "Your First LV Circuit");
        var line = setup(scene, util, LV, LV);
        scene.text(75, "The LV Steam Turbine outputs EU through its front. Face it towards the cable.")
            .pointAt(line.outlet()).placeNearTarget();
        scene.idle(85);
        scene.world().showSection(line.connect(scene, util, cableGtSingle, Tin), Direction.DOWN);
        scene.idle(15);
        scene.world().setMachineWorking(TURBINE, true);
        scene.text(80, "Voltage (V) is the size of each packet. An LV turbine sends 32 EU per packet.")
            .pointAt(line.outlet());
        line.transmit(scene, 90);
        scene.text(85, "Current (A) counts packets per tick. One packet per tick: 32 V × 1 A = 32 EU/t.");
        line.transmit(scene, 95);

        scene.addKeyframe();
        scene.text(85, "Four tin cables leave 28 EU per packet. The idle lathe stores up to 2,048 EU.");
        scene.mui(PANEL, 85, new PonderEnergyBuffer(0, 28));
        line.transmit(scene, 95);
        scene.addKeyframe();
        scene.text(70, "Turning iron into rods costs 16 EU/t. The buffer pays for each tick of work.");
        var rods = new PonderGTRecipePanel(GTRecipeTypes.LATHE_RECIPES, GTCEu.id("lathe_iron_to_rod"));
        rods.show(scene, PANEL, 25);
        line.transmit(scene, rods.insertTicks());
        scene.world().setMachineWorking(LATHE, true);
        line.transmit(scene, rods.workTicks());
        scene.world().setMachineWorking(LATHE, false);
        scene.idle(32);

        scene.addKeyframe();
        scene.world().setMachineWorking(TURBINE, false);
        scene.text(90, "With the turbine off, the lathe can keep working until its stored EU runs out.");
        scene.world().setMachineWorking(LATHE, true);
        scene.mui(PANEL, 135, new PonderEnergyBuffer(2048, -16));
        scene.idle(138);
        PonderPowerLine.stall(scene, LATHE);
        scene.text(65, "A buffer buys time. It cannot make up a sustained power deficit.")
            .colored(PonderPalette.RED).pointAt(Vec3.atCenterOf(LATHE));
        scene.idle(75);
        scene.markAsFinished();
    }

    @PonderScene(groups = LV_MACHINES, file = "ponder_gt_base", order = 2)
    public static void lineLoss(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_loss", "Why a Powered Machine Can Stall");
        var line = setup(scene, util, LV, LV);
        var cable = line.connect(scene, util, cableGtSingle, Tin);
        scene.world().showSection(cable, Direction.DOWN);
        scene.idle(15);
        scene.world().setMachineWorking(TURBINE, true);
        scene.text(70, "Each insulated tin cable takes 1 EU from every 32 EU packet.").pointAt(line.center());
        line.transmit(scene, 80);
        for (int i = 1; i <= 4; i++) {
            var pos = TURBINE.west(i);
            scene.overlay().showOutlineWithText(util.select().position(pos), 32)
                .colored(PonderPalette.OUTPUT).text((32 - i) + " V");
            line.transmit(scene, 36);
        }

        scene.addKeyframe();
        scene.world().setMachineWorking(LATHE, true);
        scene.text(75, "28 EU/t covers the 16 EU/t iron rod recipe. The buffer refills.").colored(PonderPalette.GREEN);
        scene.mui(PANEL, 75, new PonderEnergyBuffer(480, 12));
        line.transmit(scene, 85);
        scene.text(85, "An exquisite diamond lens recipe needs 30 EU/t. Each tick now costs 2 EU from storage.");
        var lens = new PonderGTRecipePanel(GTRecipeTypes.LATHE_RECIPES, GTCEu.id("lathe_diamond_gem_to_lens"));
        lens.show(scene, PANEL, 20);
        line.transmit(scene, 115);
        scene.text(85, "After sustained use, the buffer runs dry. The lathe stalls even with the turbine running.")
            .colored(PonderPalette.RED);
        scene.mui(PANEL, 85, new PonderEnergyBuffer(128, -2));
        line.transmit(scene, 64);
        line.transmit(scene, 24);
        PonderPowerLine.stall(scene, LATHE);
        line.transmit(scene, 45);

        scene.addKeyframe();
        line.connect(scene, util, cableGtDouble, Tin);
        scene.text(75, "Double tin carries 2 A but still loses 1 V per block. A thicker cable alone will not help.")
            .pointAt(line.center());
        line.transmit(scene, 85);
        line.connect(scene, util, wireGtSingle, ManganesePhosphide);
        scene.text(85, "Shorten the run or use a superconductor. Now all 32 EU arrive, enough for the lens.")
            .colored(PonderPalette.GREEN);
        scene.world().setMachineWorking(LATHE, true);
        scene.mui(PANEL, 85, new PonderEnergyBuffer(0, 2));
        line.transmit(scene, 95);
        scene.markAsFinished();
    }
}
