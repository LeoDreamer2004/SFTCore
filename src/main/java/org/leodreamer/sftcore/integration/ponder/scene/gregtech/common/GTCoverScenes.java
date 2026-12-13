package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup;
import org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.COVER_CONVEYOR;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(SFTPonderTag.GT_COVERS)
public final class GTCoverScenes {

    @PonderScene(groups = SFTPonderGroup.GT_COVERS, file = "ponder_gt_base", order = -1)
    public static void basics(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_basics", "Installing, configuring and removing covers");
        var d = new PonderCoverDemo(scene, util, COVER_CONVEYOR.representative(), Direction.UP);
        d.machine(GTMachines.MACERATOR[LV]);
        scene.showTopGrid(d.face.add(0, 0.02, 0), 90);
        d.caption(
            "Use the grid to pick a face. The center selects the top here, edges the sides and corners the bottom."
        );
        scene.idle(90);
        d.install("Right-click a free face with the cover. Each face holds one cover and must support its function.");
        d.caption("Right-click a configurable cover with a screwdriver to open its settings.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(45);
        d.direction(IO.OUT);
        scene.idle(45);
        d.caption("You can also sneak and right-click with an empty hand. Switch this conveyor from export to import.");
        scene.overlay().showControls(d.face, Pointing.DOWN, 35).rightClick().whileSneaking();
        scene.idle(45);
        d.direction(IO.IN);
        scene.idle(45);
        scene.addKeyframe();
        d.caption("Right-click the same face with a crowbar to recover the cover and free the face.");
        d.tool(GTToolType.CROWBAR);
        scene.idle(45);
        d.remove();
        d.sample(d.host, d.item);
        scene.idle(45);
        scene.markAsFinished();
    }
}
