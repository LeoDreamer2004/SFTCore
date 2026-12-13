package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.GTValues.MV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtDouble;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.cableGtSingle;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.wireGtSingle;
import static com.gregtechceu.gtceu.common.data.GTMaterials.AnnealedCopper;
import static com.gregtechceu.gtceu.common.data.GTMaterials.ManganesePhosphide;
import static com.gregtechceu.gtceu.common.data.GTMaterials.Tin;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.LATHE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.TURBINE;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerDemo.setup;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.GT_CABLES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.LV_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class GTCableScenes {

    @PonderScene(groups = { LV_MACHINES, GT_CABLES }, file = "ponder_gt_base", order = 3)
    public static void sharedLine(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_current", "Two Machines on One Line");
        var line = setup(scene, util, LV, LV);
        var select = util.select();
        var feed = TURBINE.west();
        var split = LATHE.east();
        var secondTurbine = feed.south();
        var secondLathe = split.north();
        var trunk = new PonderPowerLine(feed, split);
        var cables = line.connect(scene, util, wireGtSingle, ManganesePhosphide);
        var common = trunk.connect(scene, util, cableGtDouble, Tin);
        scene.world().showSection(cables, Direction.DOWN);
        scene.idle(15);
        scene.world().setMachineWorking(TURBINE, true);
        scene.world().setMachineWorking(LATHE, true);
        scene.overlay().showOutlineWithText(common, 85).colored(PonderPalette.GREEN)
            .text("Two double tin cables between lossless junctions: 2 A capacity, 30 EU per packet.");
        line.transmit(scene, 95);

        scene.addKeyframe();
        placeMachine(scene, secondLathe, GTMachines.LATHE[LV].getBlock(), Direction.NORTH);
        PonderPowerLine.branch(scene, split, Direction.NORTH);
        scene.world().showSection(select.position(secondLathe), Direction.DOWN);
        scene.idle(20);
        scene.world().setMachineWorking(secondLathe, true);
        scene.text(85, "Two lathes each need 30 EU/t. The cable can carry 2 A, but the turbine only sends 1 A.")
            .pointAt(line.outlet());
        line.transmit(scene, 95);
        PonderPowerLine.stall(scene, secondLathe);
        scene.overlay().showOutlineWithText(select.position(secondLathe), 75).colored(PonderPalette.RED)
            .text("Only 30 of the required 60 EU/t arrives. One machine runs out of stored EU.");
        line.transmit(scene, 85);

        scene.addKeyframe();
        placeMachine(scene, secondTurbine, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.NORTH);
        PonderPowerLine.branch(scene, feed, Direction.SOUTH);
        scene.world().showSection(select.position(secondTurbine), Direction.DOWN);
        scene.idle(18);
        scene.world().setMachineWorking(secondTurbine, true);
        scene.world().setMachineWorking(secondLathe, true);
        scene.overlay().showOutlineWithText(common, 85).colored(PonderPalette.GREEN)
            .text("A second turbine supplies the missing packet. Both packets cross this shared trunk.");
        trunk.transmit(scene, 95, 2);

        scene.addKeyframe();
        scene.world().setMachineWorking(secondLathe, false);
        trunk.connect(scene, util, cableGtSingle, Tin);
        scene.overlay().showOutlineWithText(common, 70)
            .text("What if this trunk were single tin? One lathe alone can run on 1 A.");
        line.transmit(scene, 80);
        scene.world().setMachineWorking(secondLathe, true);
        scene.overlay().showOutlineWithText(common, 80).colored(PonderPalette.RED)
            .text("Start both and 2 A flows through a 1 A cable. Sustained overload burns it out.");
        trunk.transmit(scene, 62, 2);
        PonderPowerLine.burn(scene, feed.west());
        scene.world().setMachineWorking(LATHE, false);
        scene.world().setMachineWorking(secondLathe, false);
        scene.idle(20);
        trunk.connect(scene, util, cableGtDouble, Tin);
        scene.world().setMachineWorking(LATHE, true);
        scene.world().setMachineWorking(secondLathe, true);
        scene.overlay().showOutlineWithText(common, 80).colored(PonderPalette.GREEN)
            .text("Size the whole shared run for the combined current. Double tin handles 2 A.");
        trunk.transmit(scene, 90, 2);
        scene.markAsFinished();
    }

    @PonderScene(groups = { LV_MACHINES, GT_CABLES }, file = "ponder_gt_base", order = 5)
    public static void cableVoltage(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_cable_rating", "Check Every Cable Before Powering On");
        var line = setup(scene, util, MV, MV);
        var weak = TURBINE.west(2);
        var cable = line.connect(scene, util, cableGtSingle, AnnealedCopper);
        scene.world().showSection(cable, Direction.DOWN);
        scene.idle(20);
        scene.text(70, "Both machines are MV. Can you spot the problem in this 128 V circuit?");
        line.connect(scene, util, cableGtDouble, Tin, 2, 2);
        scene.idle(80);
        scene.focus(Vec3.atCenterOf(weak), 1.6f);
        scene.overlay().showOutlineWithText(util.select().position(weak), 85).colored(PonderPalette.RED)
            .text("This double tin cable carries 2 A but is only rated for 32 V. Even 1 A at MV overheats it.");
        scene.world().setMachineWorking(TURBINE, true);
        line.transmit(scene, 70);
        PonderPowerLine.burn(scene, weak);
        scene.world().setMachineWorking(TURBINE, false);
        scene.idle(18);
        scene.addKeyframe();
        line.connect(scene, util, cableGtSingle, AnnealedCopper);
        scene.effects().indicateSuccess(weak);
        scene.resetFocus();
        scene
            .text(
                90, "Use MV-rated cable along the entire route. Thicker wire raises the current limit, not the voltage."
            )
            .colored(PonderPalette.GREEN).pointAt(line.center());
        scene.world().setMachineWorking(TURBINE, true);
        scene.world().setMachineWorking(LATHE, true);
        line.transmit(scene, 100);
        scene.markAsFinished();
    }

    @PonderScene(groups = { LV_MACHINES, GT_CABLES }, file = "ponder_gt_base", order = 6)
    public static void conductors(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("lv_conductors", "Bare Wire, Insulation and Superconductors");
        var line = setup(scene, util, LV, LV);
        var wire = line.connect(scene, util, wireGtSingle, Tin);
        scene.world().showSection(wire, Direction.DOWN);
        scene.idle(18);
        scene.world().setMachineWorking(TURBINE, true);
        scene.world().setMachineWorking(LATHE, true);
        scene.overlay().showOutlineWithText(wire, 80).colored(PonderPalette.RED)
            .text("Bare tin: 32 V, 1 A. Each block loses 2 EU per packet, leaving 24 EU after four.");
        line.transmit(scene, 90);
        scene.effects().emitParticles(
            line.center(), scene.effects().particleEmitterWithinBlockSpace(
                ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO
            ), 2, 16
        );
        scene.text(75, "Touch a bare wire carrying current and you can get shocked.").colored(PonderPalette.RED)
            .pointAt(line.center()).placeNearTarget();
        line.transmit(scene, 85);

        scene.addKeyframe();
        line.connect(scene, util, cableGtSingle, Tin);
        scene.overlay().showOutlineWithText(wire, 85).colored(PonderPalette.GREEN)
            .text("Insulated tin prevents shocks and halves the loss to 1 EU per block. It still carries only 1 A.");
        line.transmit(scene, 95);
        scene.addKeyframe();
        line.connect(scene, util, wireGtSingle, ManganesePhosphide);
        scene.overlay().showOutlineWithText(wire, 90).colored(PonderPalette.GREEN)
            .text("Manganese phosphide is a lossless LV superconductor. One strand carries 2 A without shocking you.");
        line.transmit(scene, 100);
        scene.text(75, "Zero loss does not mean unlimited power. Check both voltage and current ratings.");
        line.transmit(scene, 85);
        scene.markAsFinished();
    }
}
