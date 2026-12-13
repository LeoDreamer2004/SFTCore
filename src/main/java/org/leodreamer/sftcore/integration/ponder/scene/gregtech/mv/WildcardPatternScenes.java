package org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternLogic;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPipeFlow;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;
import com.gregtechceu.gtceu.common.machine.trait.AutoOutputTrait;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import appeng.block.crafting.PatternProviderBlock;
import appeng.block.crafting.PushDirection;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.SPOOLING_RECIPES;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.WILDCARD_PATTERN;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.AE_AUTOMATION_EXAMPLES;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_MACHINES;
import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.mv.WildcardPatternPanels.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags({ GT_MACHINES, AE_AUTOMATION_EXAMPLES })
public final class WildcardPatternScenes {

    @PonderScene(groups = WILDCARD_PATTERN, file = "ponder_gt_base", order = 1)
    public static void edit(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("wildcard_pattern", "One Wiremill Pattern for Many Metals");
        var mill = workstation(scene, util, GTMachines.WIREMILL[LV].getBlock());
        var anchor = util.vector().blockSurface(mill, Direction.NORTH);
        scene.overlay().showControls(util.vector().topOf(mill.west()), Pointing.DOWN, 80)
            .withItem(ChemicalHelper.get(wireGtSingle, Copper));
        scene.overlay().showControls(util.vector().topOf(mill.east()), Pointing.DOWN, 80)
            .withItem(ChemicalHelper.get(wireGtSingle, Tin));
        say(scene, "Copper wire and tin wire use the same steps. Teach both to AE with one Wildcard Pattern.");
        scene.overlay().showControls(anchor, Pointing.DOWN, 70).rightClick()
            .withItem(SFTItems.WILDCARD_PATTERN.asStack());
        say(scene, "Hold the Wildcard Pattern and right-click in the air to open its editor.");
        scene.text(90, "Inputs are on the left, outputs on the right. Save needs a wildcard tag on each side.");
        scene.mui(anchor, 90, (level, tick) -> empty());
        scene.idle(STEP);

        scene.addKeyframe();
        scene.text(90, "In JEI, find the Wiremill recipe for two single copper wires with circuit 1. Click +.");
        WIRE_RECIPE.show(scene, anchor, 35);
        scene.idle(STEP);
        scene.text(90, "The purple rows say Ingot and 1x Wire. The icons are examples. Only the forms are fixed.");
        scene.mui(anchor, STEP * 6 - 10, draft());
        scene.idle(STEP);
        say(scene, "JEI imports circuit 1 as a fixed virtual item. Every metal uses this same circuit.");
        scene.addKeyframe();
        say(scene, "To enter a tag by hand, click Add Wildcard Tag and drag a sample from JEI into the slot.");
        say(scene, "Set amounts for one operation. Use 1 ingot on the left and 2 single wires on the right.");
        say(
            scene,
            "Use Add Fixed Entry for a shared item or fluid. Right-click to clear its slot or use × to delete the row."
        );
        say(scene, "JEI fills a draft. Click Save to write the changes and refresh the preview above.");
        scene.addKeyframe();
        scene.text(
            90, "The preview cycles through materials with both an ingot and a single wire. Each gets its own pattern."
        );
        scene.mui(anchor, 90, (level, tick) -> saved(wire(level), false));
        scene.idle(STEP);
        scene.text(90, "Copper ingots make copper wires. All tags use the same metal within one pattern.");
        scene.mui(anchor, 90, (level, tick) -> preview(wire(level), Copper.value(), 1));
        scene.idle(STEP);
        scene.text(90, "Switch to tin and both tags change together. Circuit 1 and the amounts stay the same.");
        scene.mui(anchor, 90, (level, tick) -> preview(wire(level), Tin.value(), 1));
        scene.idle(STEP);
        scene.addKeyframe();
        scene.text(
            90, "For a dedicated mill, set circuit 1 on the machine. Delete the fixed circuit row and save again."
        );
        scene.mui(anchor, 90, (level, tick) -> dedicatedMill(wire(level), tick));
        scene.idle(STEP);
        scene.overlay().showControls(anchor, Pointing.DOWN, 65).withItem(circuit());
        say(scene, "To send the circuit with each job instead, keep that row. The next page shows the setup.");
        scene.markAsFinished();
    }

    @PonderScene(groups = WILDCARD_PATTERN, file = "ponder_gt_base", order = 2)
    public static void automate(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("wildcard_wiremill", "Ordering Wire with a Virtual Circuit");
        var demo = new PonderCoverDemo(scene, util, SFTItems.PROGRAMMABLE_COVER, Direction.UP);
        var mill = demo.host;
        var provider = mill.north();
        var drive = provider.east();
        var receiver = mill.east();
        var bench = mill.west(2);
        var turbine = mill.south(2);
        var power = new PonderPowerLine(turbine, mill);
        demo.machine(GTMachines.WIREMILL[LV]);
        demo.install("Fit a Programmable Cover so the Wiremill can accept the virtual circuit sent with each order.");
        scene.resetFocus();
        placeMachine(scene, turbine, GTMachines.STEAM_TURBINE[LV].getBlock(), Direction.NORTH);
        scene.world().showSection(
            power.connect(scene, util, cableGtSingle, AnnealedCopper).add(util.select().position(turbine)),
            Direction.DOWN
        );
        demo.place(
            provider, AEBlocks.PATTERN_PROVIDER.block().defaultBlockState()
                .setValue(PatternProviderBlock.PUSH_DIRECTION, PushDirection.SOUTH)
        );
        scene.idle(20);
        scene.overlay().showOutlineWithText(util.select().position(provider), 90)
            .text("Power the Wiremill and point an ME Pattern Provider into an input side.");
        scene.idle(STEP);
        demo.place(receiver, AEBlocks.INTERFACE.block().defaultBlockState());
        scene.world().modifyBlockEntity(mill, SimpleTieredMachine.class, machine -> {
            var output = machine.getTraitOrThrow(AutoOutputTrait.class);
            output.setItemOutputDirection(Direction.EAST);
            output.setAllowAutoOutputItems(true);
        });
        scene.overlay().showOutlineWithText(util.select().position(receiver), 90)
            .text("Point the item output at an ME Interface and enable automatic item output to return the wires.");
        scene.idle(STEP);

        scene.addKeyframe();
        demo.place(drive, AEBlocks.DRIVE.block().defaultBlockState());
        demo.place(drive.east(), AEBlocks.CRAFTING_STORAGE_1K.block().defaultBlockState());
        demo.place(drive.east().above(), AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState());
        scene.idle(16);
        scene.world().modifyBlockEntity(
            drive, DriveBlockEntity.class,
            block -> block.getInternalInventory().setItemDirect(0, AEItems.ITEM_CELL_1K.stack())
        );
        demo.sample(drive, AEItems.ITEM_CELL_1K.stack());
        say(
            scene,
            "Connect both to a powered ME network with a crafting CPU. Store copper and tin ingots in an item cell."
        );
        demo.place(bench, AEBlocks.CELL_WORKBENCH.block().defaultBlockState());
        scene.idle(16);
        demo.sample(bench, SFTItems.VIRTUAL_ITEM_PROVIDER.asStack());
        scene.text(90, "Right-click a Virtual Item Provider and put a circuit set to 1 in its slot.");
        scene.idle(44);
        demo.sample(bench, circuit());
        scene.idle(56);
        var cell = cell();
        scene.text(90, "In the Cell Workbench, configure a Virtual Item Provider Cell with that filled provider.");
        demo.sample(bench, SFTItems.VIRTUAL_ITEM_PROVIDER_CELL.asStack());
        scene.idle(44);
        demo.sample(bench, circuit());
        scene.idle(56);
        demo.flow(bench, drive).send(scene, cell);
        scene.text(
            90, "Put the cell in the ME Drive. It supplies virtual circuits for every run. Stock only the ingots."
        );
        scene.idle(40);
        scene.world().modifyBlockEntity(
            drive, DriveBlockEntity.class,
            block -> block.getInternalInventory().setItemDirect(1, cell.copy())
        );
        demo.sample(drive, cell);
        scene.idle(60);

        scene.addKeyframe();
        scene.world().hideSection(util.select().position(bench), Direction.UP);
        scene.focus(Vec3.atCenterOf(mill).add(0.7, 0.35, -0.4), 1.55f);
        var pattern = scene.overlay().showControls(util.vector().topOf(provider), Pointing.DOWN, 65);
        scene.addInstruction(ponder -> {
            var level = ponder.getWorld();
            var encoded = WildcardPatternPanels.pattern(wire(level));
            pattern.withItem(encoded);
            if (level.getBlockEntity(provider) instanceof PatternProviderBlockEntity block) {
                block.getLogic().getPatternInv().setItemDirect(0, encoded);
            }
        });
        demo.highlight(provider, PonderPalette.INPUT);
        say(
            scene, "Insert the saved Wildcard Pattern in one provider slot. AE now lists each enabled wire separately."
        );
        demo.sample(drive, AEParts.TERMINAL.stack());
        say(scene, "In the ME Terminal, select the wire you want and enter the number of wires to craft.");
        order(
            demo, power, Copper, new ItemStack(Items.COPPER_INGOT, 4), 4, false,
            "Request 8 copper wires. AE plans four batches of 2 and needs 4 copper ingots."
        );
        order(
            demo, power, Tin, ChemicalHelper.get(ingot, Tin, 2), 2, true,
            "The same pattern turns 2 tin ingots into 4 tin wires."
        );
        new WildcardWiremillUpgrade(scene, util).show(provider);
        scene.markAsFinished();
    }

    private static void order(
        PonderCoverDemo demo, PonderPowerLine power, Holder<Material> material, ItemStack ingots, int batches,
        boolean quick,
        String text
    ) {
        var scene = demo.scene;
        var mill = demo.host;
        var provider = mill.north();
        var drive = provider.east();
        var wires = ChemicalHelper.get(wireGtSingle, material, batches * 2);
        scene.addKeyframe();
        int duration = quick ? 55 : 90;
        scene.text(duration, text);
        scene.mui(Vec3.atCenterOf(drive), duration, (level, tick) -> preview(wire(level), material.value(), batches));
        scene.idle(duration + 10);
        var feed = new PonderPipeFlow(List.of(Vec3.atCenterOf(provider), Vec3.atCenterOf(mill)), quick ? 12 : 25);
        feed.send(scene, ingots);
        scene.idle(feed.ticks() + 5);
        feed.send(scene, circuit());
        scene.idle(feed.ticks() + 5);
        scene.world().modifyBlockEntity(
            mill, SimpleTieredMachine.class,
            machine -> machine.getTraitOrThrow(ProgrammableCircuitSlotTrait.class).setCurrentCircuit(1)
        );
        if (!quick) {
            demo.sample(mill, IntCircuitBehaviour.stack(1));
        }
        scene.world().setMachineWorking(mill, true);
        scene.world().setMachineWorking(mill.south(2), true);
        var result = new PonderPipeFlow(
            List.of(Vec3.atCenterOf(mill), Vec3.atCenterOf(mill.east()), Vec3.atCenterOf(drive)), quick ? 9 : 18
        );
        power.transmit(scene, quick ? 20 : 40);
        scene.world().setMachineWorking(mill, false);
        scene.world().setMachineWorking(mill.south(2), false);
        result.send(scene, wires);
        scene.idle(result.ticks());
        scene.effects().indicateSuccess(drive);
        int displayTicks = quick ? 20 : 35;
        scene.overlay().showControls(Vec3.atBottomCenterOf(drive.above()), Pointing.DOWN, displayTicks)
            .showing(SFTSceneBuilder.countedItem(wires));
        scene.idle(displayTicks + 10);
    }

    @PonderScene(groups = WILDCARD_PATTERN, file = "ponder_gt_base", order = 3)
    public static void filter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("wildcard_materials", "Filtering Out Exceptions");
        var spooler = workstation(scene, util, GTMachines.SPOOLER[LV].getBlock());
        var anchor = util.vector().blockSurface(spooler, Direction.NORTH);
        var cable = cable();
        scene.text(
            90, "Try a separate pattern for cables. Use two tags, 1x Wire and 1x Cable, and fix rubber at 144 mB."
        );
        scene.mui(anchor, 90, (level, tick) -> saved(cable, false));
        scene.idle(STEP);
        say(
            scene,
            "Tags only check which forms exist. The preview cannot tell whether every recipe works in the Spooler."
        );
        scene.addKeyframe();
        scene.text(90, "Aluminium has both forms, so the pattern offers an aluminium cable for one wire and rubber.");
        scene.mui(anchor, 90, (level, tick) -> preview(cable, Aluminium.value(), 1));
        scene.idle(STEP);
        scene.text(
            90,
            "Check JEI. Coating aluminium with rubber also needs PVC foil. This pattern would leave the machine waiting."
        )
            .colored(PonderPalette.RED);
        new PonderGTRecipePanel(SPOOLING_RECIPES, GTCEu.id("cover_aluminium_wire_gt_single_rubber"), 10, 30)
            .show(scene, anchor, 50);
        scene.idle(STEP);

        scene.addKeyframe();
        scene.text(90, "Save the template first. Click the gear beside the number of available patterns.");
        scene.mui(anchor, 90, (level, tick) -> saved(cable, true));
        scene.idle(STEP);
        scene.text(90, "Search by material name or ID. Hover a material to check its generated inputs and outputs.");
        scene.mui(anchor, 90, (level, tick) -> WildcardPatternPanels.filter(false, false));
        scene.idle(STEP);
        scene.text(90, "Find aluminium and click the checked entry to blacklist it on this pattern.");
        scene.mui(anchor, 90, (level, tick) -> WildcardPatternPanels.filter(true, false));
        scene.idle(STEP);
        scene.text(90, "The switch takes effect immediately. Click again to restore it, or use the arrow to go back.");
        scene.mui(anchor, 90, (level, tick) -> WildcardPatternPanels.filter(true, true));
        scene.idle(STEP);
        var filtered = WildcardPatternLogic.on(WildcardPatternPanels.pattern(cable));
        filtered.setMaterialEnabled(Aluminium.value(), false);
        scene.text(90, "One fewer pattern is available. Check the remaining metals and exclude any other exceptions.");
        scene.mui(anchor, 90, (level, tick) -> saved(filtered.getData(), false));
        scene.idle(STEP);
        say(
            scene,
            "Give aluminium its own processing pattern with the extra foil. Other Wildcard Patterns can still use aluminium."
        );
        scene.markAsFinished();
    }

    private static BlockPos workstation(
        SFTSceneBuilder scene, SceneBuildingUtil util, MetaMachineBlock machine
    ) {
        var pos = util.grid().at(2, 1, 2);
        scene.showBasePlate(5, 3);
        placeMachine(scene, pos, machine, Direction.NORTH);
        scene.world().showSection(util.select().position(pos), Direction.DOWN);
        scene.idle(20);
        return pos;
    }

    private static void say(SFTSceneBuilder scene, String text) {
        scene.text(STEP - 10, text);
        scene.idle(STEP);
    }
}
