package org.leodreamer.sftcore.integration.ponder.scene.gregtech.ev;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderMultiblock;

import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEItems;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static net.minecraft.core.Direction.DOWN;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.PLATINUM_GROUP;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
@PonderSceneScanned
@WithPonderTags(AE_AUTOMATION)
public class PlatinumScenes {

    @RegisterLanguage("%1$s (%2$s)")
    public static final String FACTORY_MODE = "sftcore.ponder.platinum_line.factory_mode";

    @RegisterLanguage("Byproduct Recovery: %s")
    public static final String RECOVERY = "sftcore.ponder.platinum_line.recovery";

    static final int PINK = 14;
    static final int BLUE = 6;
    static final int SPINE = 26;

    @PonderScene(groups = PLATINUM_GROUP, file = "ponder_platinum_line")
    public static void platinum(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("platinum_line", "Platinum Group Processing");
        var main = List.of(
            new PlatinumStation(23, PINK, LARGE_CHEMICAL_RECIPES, "pgs_from_cooperite"),
            new PlatinumStation(20, PINK, MIXER_RECIPES, "aqua_regia"),
            new PlatinumStation(18, PINK, CENTRIFUGE_RECIPES, "pgs_separation"),
            new PlatinumStation(16, PINK, ELECTROLYZER_RECIPES, "raw_platinum_separation"),
            new PlatinumStation(13, PINK, LARGE_CHEMICAL_RECIPES, "raw_palladium_separation"),
            new PlatinumStation(11, PINK, LARGE_CHEMICAL_RECIPES, "inert_metal_mixture_separation"),
            new PlatinumStation(9, PINK, LARGE_CHEMICAL_RECIPES, "ruthenium_tetroxide_separation"),
            new PlatinumStation(6, PINK, ELECTROLYZER_RECIPES, "rhodium_sulfate_separation"),
            PlatinumStation.recovery(4, ELECTROLYZER_RECIPES, GTMaterials.SulfuricNickelSolution),
            PlatinumStation.recovery(2, CENTRIFUGE_RECIPES, GTMaterials.PlatinumSludgeResidue)
        );
        var branch = List.of(
            new PlatinumStation(23, BLUE, LARGE_CHEMICAL_RECIPES, "rarest_metal_mixture_separation"),
            new PlatinumStation(20, BLUE, CENTRIFUGE_RECIPES, "iridium_metal_residue_separation"),
            new PlatinumStation(17, BLUE, LARGE_CHEMICAL_RECIPES, "iridium_chloride_separation"),
            new PlatinumStation(14, BLUE, DISTILLATION_RECIPES, "acidic_osmium_solution_separation"),
            new PlatinumStation(11, BLUE, LARGE_CHEMICAL_RECIPES, "osmium_tetroxide_separation")
        );

        scene.configureBasePlate(0, 0, SPINE + 1);
        scene.addInstruction(ponder -> {
            var window = Minecraft.getInstance().getWindow();
            // Ponder renders 30 pixels per block. Leave space for the stage labels and playback controls.
            float horizontal = (window.getGuiScaledWidth() - 56f) / ((SPINE + 1) * 30);
            float vertical = (window.getGuiScaledHeight() - 100f) / (14 * 30);
            scene.scaleSceneView(Math.min(0.42f, Math.min(horizontal, vertical)));
        });
        scene.setSceneOffsetY(-1);
        scene.addInstruction(new RotateSceneInstruction(-42, 180, false));
        var select = util.select();
        scene.showBasePlate();
        scene.idle(12);

        scene.world().modifyBlockEntity(new BlockPos(SPINE, 3, BLUE + 4), DriveBlockEntity.class, drive -> {
            drive.getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_64K.stack());
            drive.getInternalInventory().setItemDirect(1, AEItems.FLUID_CELL_64K.stack());
        });
        scene.world().showSection(select.fromTo(SPINE, 1, BLUE + 4, SPINE, 4, PINK + 4), DOWN);
        scene.idle(12);
        scene.text(60, "Hover over a machine to inspect its recipe.");
        scene.addInstruction(ponder -> ponder.addElement(new PlatinumOverlay()));
        showLine(scene, util, main);
        showLine(scene, util, branch);
        scene.markAsFinished();
    }

    private static void showLine(SFTSceneBuilder scene, SceneBuildingUtil util, List<PlatinumStation> stations) {
        int z = stations.getFirst().controller().getZ();
        stations.forEach(station -> PonderMultiblock.form(scene, station.controller()));
        scene.world().showSection(util.select().fromTo(1, 1, z, SPINE - 1, 4, z + 4), DOWN);
        scene.idle(15);
        stations.forEach(station -> station.start(scene));
        scene
            .addInstruction(ponder -> ponder.forEach(PlatinumOverlay.class, overlay -> overlay.show(ponder, stations)));
        for (int i = 0; i < stations.size(); i++) {
            scene.addKeyframe();
            scene.idle(PlatinumOverlay.STEP_TICKS);
        }
    }
}
