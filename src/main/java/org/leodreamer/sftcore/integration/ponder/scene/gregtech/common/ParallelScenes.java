package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderParallelDemo;

import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.PARALLEL_HATCHES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.PARALLEL_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class ParallelScenes {

    @PonderScene(groups = { PARALLEL_HATCHES, PARALLEL_MACHINES }, file = "ponder_gt_base", order = 20)
    public static void parallel(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_parallel", "Parallel Processing and Throughput");
        var demo = new PonderParallelDemo(scene, util);
        scene.text(
            95,
            "Parallel processing runs several copies of the same recipe together. Let's charge 128 crystals in a Crystal Reactor."
        );
        scene.idle(105);
        scene.text(
            130,
            "At MV, one batch charges 32 Certus Quartz Crystals with 1 B of water at 120 EU/t. We need four batches."
        );
        demo.charge(1, 88);

        scene.addKeyframe();
        demo.upgradePower();
        scene.overlay().showOutlineWithText(util.select().position(demo.energy), 85)
            .text("With an HV energy hatch, the reactor can spend 480 EU/t on a single overclocked batch.");
        scene.idle(95);
        scene.text(100, "Each batch now takes about half as long but still yields just 32 crystals.");
        demo.charge(1, 44);

        scene.addKeyframe();
        demo.installHatch();
        scene.focus(Vec3.atCenterOf(demo.hatch), 1.65f);
        scene.overlay().showOutlineWithText(util.select().position(demo.hatch), 100)
            .text(
                "On compatible machines, replace an eligible casing with a Parallel Control Hatch. Check the structure preview."
            );
        scene.idle(110);
        scene.text(115, "Right-click to set the limit. This IV hatch supports up to 16 parallels. Set it to four.");
        demo.configureHatch();
        scene.resetFocus();

        scene.addKeyframe();
        scene.text(
            135, "Parallel processing comes first. Four copies use 4 B of water and draw 4 × 120 = 480 EU/t together."
        );
        demo.charge(4, 88);
        scene.text(
            105,
            "All 128 crystals finish in one cycle. The overclocked reactor only finishes two batches, or 64 crystals, in that time."
        )
            .colored(PonderPalette.GREEN);
        scene.idle(115);
        scene.text(
            100,
            "At the same power, that's twice the throughput and half the energy per crystal compared with standard overclocking."
        );
        scene.idle(110);

        scene.addKeyframe();
        scene.overlay().showOutlineWithText(util.select().position(demo.energy), 100)
            .text(
                "The setting is a ceiling. Even set to 16, this HV reactor only has room for four copies at 120 EU/t."
            );
        scene.idle(110);
        scene.text(
            110,
            "Only 2 B of water left? Just two copies can run. The same applies if only 64 more crystals fit in the output."
        );
        demo.charge(2, 88);

        scene.addKeyframe();
        demo.clear();
        var factory = new BlockPos(4, 1, 4);
        var smelter = factory.west(2);
        var collector = factory.east(2);
        placeMachine(scene, smelter, GTMultiMachines.MULTI_SMELTER.getBlock(), Direction.NORTH);
        placeMachine(scene, factory, SFTMultiMachines.COMMON_FACTORY.getBlock(), Direction.NORTH);
        placeMachine(scene, collector, SFTMultiMachines.LARGE_GAS_COLLECTOR.getBlock(), Direction.NORTH);
        scene.world().showSection(util.select().fromTo(smelter, collector), Direction.DOWN);
        scene.focus(Vec3.atCenterOf(factory), 1.35f);
        scene.idle(20);
        scene.text(85, "Some machines have built-in parallel processing and need no Parallel Control Hatch.");
        scene.idle(95);
        scene.overlay().showControls(Vec3.atCenterOf(smelter.above()), Pointing.DOWN, 85)
            .withItem(GTBlocks.COIL_CUPRONICKEL.asStack());
        scene.text(95, "Multi Smelter: Cupronickel coils allow up to 32 parallels. Kanthal raises that to 64.");
        scene.idle(105);
        scene.overlay().showControls(Vec3.atCenterOf(factory.above()), Pointing.DOWN, 85)
            .withItem(GTBlocks.COIL_KANTHAL.asStack());
        scene.text(95, "Common Factory: Cupronickel starts at four parallels. Each coil tier adds four more.");
        scene.idle(105);
        scene.overlay().showOutlineWithText(util.select().position(collector), 100)
            .text(
                "Large Gas Collector: virtually no built-in cap. Power and space for the collected fluid still matter."
            );
        scene.idle(110);
        scene.text(
            105,
            "Other machines use stress, process fuel in parallel, or convert sub-tick overclocks into extra output. Check the machine's own rules."
        );
        scene.idle(115);
        scene.markAsFinished();
    }
}
