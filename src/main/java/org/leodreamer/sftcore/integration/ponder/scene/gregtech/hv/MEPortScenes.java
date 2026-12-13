package org.leodreamer.sftcore.integration.ponder.scene.gregtech.hv;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.capability.ChemicalRecipeCapability;
import org.leodreamer.sftcore.common.data.machine.SFTPartMachines;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.ae2.PonderMECable;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTAEMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import me.ramidzkh.mekae2.AMItems;
import mekanism.common.registries.MekanismBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.EV;
import static com.gregtechceu.gtceu.api.GTValues.HV;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_MACHINES)
public class MEPortScenes {

    private static MEPortDemo inputs(SFTSceneBuilder scene, SceneBuildingUtil util, boolean stocking) {
        var demo = new MEPortDemo(scene, util, false);
        placeMachine(scene, demo.left.above(), GTMachines.ITEM_EXPORT_BUS[HV].getBlock(), Direction.NORTH);
        placeMachine(scene, demo.right.above(), GTMachines.FLUID_EXPORT_HATCH[HV].getBlock(), Direction.NORTH);
        var bus = stocking ? GTAEMachines.STOCKING_IMPORT_BUS_ME : GTAEMachines.ITEM_IMPORT_BUS_ME;
        var hatch = stocking ? GTAEMachines.STOCKING_IMPORT_HATCH_ME : GTAEMachines.FLUID_IMPORT_HATCH_ME;
        demo.build(bus.getBlock(), hatch.getBlock());
        return demo;
    }

    @PonderScene(groups = ME_INPUTS, file = "ponder_gt_base")
    public static void regular(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_me_inputs", "Keeping Ingredients in ME Inputs");
        var demo = inputs(scene, util, false);
        demo.highlight(
            demo.left, "Replace an item input bus with an ME Input Bus. It brings items from storage into the machine.",
            PonderPalette.INPUT
        );
        demo.highlight(
            demo.right, "Use an ME Input Hatch for fluids. The direction is always relative to the multiblock.",
            PonderPalette.INPUT
        );
        scene.text(
            110,
            "Connect both front faces to a powered ME network with item and fluid storage. The reactor still needs EU."
        );
        demo.connect();
        scene.idle(70);

        scene.addKeyframe();
        scene.text(
            110,
            "One batch of soda ash needs 6 sodium hydroxide dust and 1000 mB of carbon dioxide. Set up two batches."
        );
        var anchor = Vec3.atCenterOf(demo.left);
        scene.mui(
            anchor, 330, (level, tick) -> MEPortPanel.inputs(
                false,
                () -> tick.getAsInt() < 225 ? 6 : 4, () -> tick.getAsInt() < 225 ? 0 : 2
            )
        );
        scene.idle(115);
        scene.text(
            100,
            "Set the top slot with an item or a filled container. Left-click it empty-handed to edit the amount. Right-click to clear."
        );
        scene.idle(110);
        scene.text(
            95,
            "The lower slots fill up. The drive on the left already has fewer ingredients, even before the first batch."
        );
        scene.idle(115);
        scene.addKeyframe();
        scene.text(
            110,
            "The reactor takes one batch from its local supply. The inputs fetch only what is missing to reach the target again."
        );
        scene.mui(
            anchor, 125, (level, tick) -> MEPortPanel.inputs(
                false,
                () -> tick.getAsInt() < 64 ? 4 : 3, () -> tick.getAsInt() < 64 ? 1 : 2
            )
        );
        demo.work(60);
        scene.idle(75);
        scene.text(
            100,
            "Keep enough for at least one batch, including parallels. Ingredients waiting here cannot supply another machine."
        );
        scene.idle(110);
        scene.markAsFinished();
    }

    @PonderScene(groups = ME_STOCKING_INPUTS, file = "ponder_gt_base")
    public static void stocking(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_me_stocking", "On-Demand ME Stocking Inputs");
        var demo = inputs(scene, util, true);
        demo.highlight(
            demo.left, "The ME Stocking Input Bus selects items without reserving them.", PonderPalette.INPUT
        );
        demo.highlight(
            demo.right, "The ME Stocking Input Hatch does the same for fluids. Select the type, not a target amount.",
            PonderPalette.INPUT
        );
        demo.connect();
        scene.addKeyframe();
        scene.text(
            95,
            "The bottom slots show what the network can supply. The 36 dust and 6000 mB on both sides are the same stock."
        );
        scene.mui(Vec3.atCenterOf(demo.left), 215, (level, tick) -> {
            IntSupplier batches = () -> tick.getAsInt() < 105 ? 6 : 5;
            return MEPortPanel.inputs(true, batches, batches);
        });
        scene.idle(105);
        scene.text(
            105,
            "Only now does the reactor draw 6 dust and 1000 mB. Other machines see the remaining stock, not another copy."
        );
        demo.work(60);
        scene.idle(65);
        scene.addKeyframe();
        scene.overlay().showControls(util.vector().topOf(demo.left), Pointing.DOWN, 80).rightClick()
            .withItem(ToolHelper.get(GTToolType.SCREWDRIVER, GTMaterials.Bronze));
        scene.text(
            105,
            "Use a screwdriver to toggle auto-pull. It selects up to 16 of the most abundant eligible types in the network."
        );
        scene.idle(115);
        scene.text(
            105,
            "The list changes with inventory. For a dedicated line, turn auto-pull off and select the ingredients manually."
        );
        scene.idle(115);
        scene.markAsFinished();
    }

    @PonderScene(groups = ME_OUTPUTS, file = "ponder_gt_base")
    public static void outputs(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_me_outputs", "Returning Products to ME Storage");
        var demo = new MEPortDemo(scene, util, false);
        placeMachine(scene, demo.left.above(), GTMachines.ITEM_IMPORT_BUS[HV].getBlock(), Direction.NORTH);
        placeMachine(scene, demo.right.above(), GTMachines.FLUID_IMPORT_HATCH[HV].getBlock(), Direction.NORTH);
        demo.build(GTAEMachines.ITEM_EXPORT_BUS_ME.getBlock(), GTAEMachines.FLUID_EXPORT_HATCH_ME.getBlock());
        var recipe = new PonderGTRecipePanel(
            GTRecipeTypes.LARGE_CHEMICAL_RECIPES, GTCEu.id("soda_ash_from_carbon_dioxide")
        );
        demo.machine.feed(scene, recipe, ItemRecipeCapability.CAP, 0, demo.left.above(), Pointing.LEFT, 60);
        demo.machine.feed(scene, recipe, FluidRecipeCapability.CAP, 0, demo.right.above(), Pointing.RIGHT, 60);
        scene.text(80, "Feed the ingredients above. The two ME outputs below need no ingredient list.");
        scene.idle(90);
        demo.connect();
        demo.work(48);
        demo.machine.showPort(scene, recipe, IO.OUT, ItemRecipeCapability.CAP, 0, demo.left, Pointing.LEFT, 80);
        demo.machine.showPort(scene, recipe, IO.OUT, FluidRecipeCapability.CAP, 0, demo.right, Pointing.RIGHT, 80);
        scene.text(
            100,
            "The bus returns soda ash and the hatch returns water. Check the network connection and free storage for each type."
        );
        scene.idle(110);
        scene.addKeyframe();
        demo.machine.invalidate(scene);
        scene.world().setBlock(demo.right, GTBlocks.CASING_PTFE_INERT.get().defaultBlockState());
        scene.world()
            .setBlocks(util.select().fromTo(demo.right.north(), demo.right.north(2)), Blocks.AIR.defaultBlockState());
        scene.world().setBlock(demo.controller.north(2), Blocks.AIR.defaultBlockState());
        scene.world().setBlock(demo.left.north(2), Blocks.AIR.defaultBlockState());
        PonderMECable.place(scene, demo.left.north(2), Direction.WEST, Direction.SOUTH);
        placeMachine(scene, demo.left, SFTPartMachines.ME_EXPORT_BUFFER.getBlock(), Direction.NORTH);
        demo.machine.form(scene);
        demo.online(demo.left);
        demo.highlight(
            demo.left,
            "Where both outputs are allowed, one ME Output Buffer handles items and fluids together. Chemicals need their own hatch.",
            PonderPalette.OUTPUT
        );
        scene.markAsFinished();
    }

    @PonderScene(groups = CHEMICAL_HATCHES, file = "ponder_gt_base", order = 1)
    public static void chemicals(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("hv_chemical_hatches", "Mekanism Chemicals and ME Hatches");
        var demo = new MEPortDemo(scene, util, true);
        demo.build(
            SFTPartMachines.CHEMICAL_IMPORT_HATCH[EV].getBlock(), SFTPartMachines.CHEMICAL_EXPORT_HATCH[EV].getBlock()
        );
        demo.highlight(
            demo.left,
            "Mekanism chemicals are not fluids. Use chemical hatches in supported positions on the Mekanism processing factory.",
            PonderPalette.INPUT
        );
        var tanks = util.select().position(demo.left.north()).add(util.select().position(demo.right.north()));
        scene.world().setBlocks(tanks, MekanismBlocks.BASIC_CHEMICAL_TANK.get().defaultBlockState());
        scene.world().showSection(tanks, Direction.DOWN);
        scene.text(
            100,
            "Face ordinary hatches toward chemical tanks or pressurized tubes. The left side takes chemicals in; the right sends them out."
        );
        scene.idle(110);
        scene.world().hideSection(tanks, Direction.UP);
        scene.idle(18);
        scene.world().setBlocks(tanks, Blocks.AIR.defaultBlockState());
        demo.machine.invalidate(scene);
        placeMachine(scene, demo.left, SFTPartMachines.CHEMICAL_IMPORT_HATCH_4X[EV].getBlock(), Direction.NORTH);
        placeMachine(scene, demo.right, SFTPartMachines.CHEMICAL_EXPORT_HATCH_9X[EV].getBlock(), Direction.NORTH);
        demo.machine.form(scene);
        scene.text(
            95, "A single tank holds one type. The 4x and 9x variants have separate tanks for different chemicals."
        );
        scene.idle(105);
        scene.addKeyframe();
        demo.machine.invalidate(scene);
        placeMachine(scene, demo.left, SFTPartMachines.ME_CHEMICAL_INPUT_HATCH.getBlock(), Direction.NORTH);
        placeMachine(scene, demo.right, SFTPartMachines.ME_CHEMICAL_OUTPUT_HATCH.getBlock(), Direction.NORTH);
        demo.machine.form(scene);
        demo.connect();
        scene.overlay().showControls(util.vector().topOf(demo.drive), Pointing.DOWN, 80)
            .withItem(AMItems.CHEMICAL_CELL_1K.toStack());
        scene.text(100, "For ME hatches, provide chemical storage on the network. A fluid cell will not work.");
        scene.idle(110);
        var recipe = new PonderGTRecipePanel(
            SFTRecipeTypes.MEKANISM_PROCESSING_RECIPES, SFTCore.id("chemical/fusion_fuel")
        );
        scene.overlay().showControls(util.vector().topOf(demo.controller.above()), Pointing.DOWN, 70)
            .withItem(IntCircuitBehaviour.stack(6));
        scene.text(
            95,
            "Set circuit 6 in the item bus. Configure two slots in the ME Chemical Input Hatch for deuterium and tritium."
        );
        scene.idle(105);
        for (int i = 0; i < 2; i++) {
            demo.machine.feed(scene, recipe, ChemicalRecipeCapability.CAP, i, demo.left, Pointing.LEFT, 40);
            scene.idle(52);
        }
        demo.work(48);
        demo.machine.showPort(scene, recipe, IO.OUT, ChemicalRecipeCapability.CAP, 0, demo.right, Pointing.RIGHT, 80);
        scene.text(90, "The ME Chemical Output Hatch returns the resulting D-T fuel to the network.");
        scene.idle(100);
        demo.machine.invalidate(scene);
        placeMachine(scene, demo.left, SFTPartMachines.ME_CHEMICAL_STOCKING_INPUT_HATCH.getBlock(), Direction.NORTH);
        demo.machine.form(scene);
        demo.online(demo.left);
        demo.highlight(
            demo.left,
            "Switch to a stocking hatch to leave both chemicals in ME storage until the recipe consumes them.",
            PonderPalette.INPUT
        );
        scene.markAsFinished();
    }
}
