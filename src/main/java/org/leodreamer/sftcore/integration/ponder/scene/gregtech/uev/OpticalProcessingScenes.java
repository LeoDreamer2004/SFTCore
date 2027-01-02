package org.leodreamer.sftcore.integration.ponder.scene.gregtech.uev;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.client.renderer.MagneticFieldRenderer;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.createmod.ponder.foundation.instruction.RotateSceneInstruction;

import static com.gregtechceu.gtceu.api.GTValues.UHV;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.IS_ACTIVE;
import static com.gregtechceu.gtceu.common.data.GTMachines.ENERGY_INPUT_HATCH_16A;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static org.leodreamer.sftcore.api.optics.OpticalBand.IR;
import static org.leodreamer.sftcore.api.optics.OpticalBand.NUV;
import static org.leodreamer.sftcore.api.optics.OpticalBand.VIS;
import static org.leodreamer.sftcore.common.block.ChemicalPanelBlock.Display.PANEL;
import static org.leodreamer.sftcore.common.block.ChemicalPanelBlock.Display.STRIP_START;
import static org.leodreamer.sftcore.common.block.ChemicalPanelBlock.Display.STRIP_WIDTH;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DISPLAY;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CHEMICAL_DOCKING_PORT;
import static org.leodreamer.sftcore.common.data.SFTBlocks.FIELD_DISPLAY_BLOCK;
import static org.leodreamer.sftcore.common.data.SFTBlocks.MU_METAL_SHIELDING_CASING;
import static org.leodreamer.sftcore.common.data.SFTItems.POLED_LITHIUM_NIOBATE_WAFER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.CHEMICAL_CONTROL_CORE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines.MAGNETIC_CONTROL_HATCH;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.LASER_ANNEALING_FURNACE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.LASER_ZONE_REFINER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ANNEALING_FURNACE_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.LASER_ZONE_REFINER_RECIPES;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.PHOTOCHEMICAL_REACTION_MODULE_RECIPES;
import static org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderPowerLine.placeMachine;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_ANNEALING;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_PHOTOCHEMISTRY;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.OPTICAL_REFINER;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.MOLECULAR_CHEMISTRY;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.OPTICS;

@PonderSceneScanned
@WithPonderTags(OPTICS)
public final class OpticalProcessingScenes {

    private static final int CAPTION = 95;

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final OpticalDemo demo;

    private OpticalProcessingScenes(SFTSceneBuilder scene, SceneBuildingUtil util) {
        this.scene = scene;
        this.util = util;
        demo = new OpticalDemo(scene, util);
    }

    @PonderScene(groups = OPTICAL_ANNEALING, file = "ponder_gt_base", order = 50)
    public static void annealing(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_annealing", "Laser Annealing: Minimum and Exact Bands");
        new OpticalProcessingScenes(scene, util).anneal();
        scene.markAsFinished();
    }

    @PonderScene(groups = OPTICAL_REFINER, file = "ponder_gt_base", order = 51)
    public static void refining(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_refining", "Laser Zone Refining: Light per Batch");
        new OpticalProcessingScenes(scene, util).refine();
        scene.markAsFinished();
    }

    @PonderScene(groups = OPTICAL_REFINER, file = "ponder_gt_base", order = 52)
    public static void crystalGrowth(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_crystal_growth", "Growing Magnetarium Crystals");
        new OpticalProcessingScenes(scene, util).growCrystals();
        scene.markAsFinished();
    }

    @WithPonderTags(MOLECULAR_CHEMISTRY)
    @PonderScene(groups = OPTICAL_PHOTOCHEMISTRY, file = "ponder_gt_base", order = 53)
    public static void photochemistry(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("optics_photochemistry", "Connecting a Photochemical Reaction Module");
        new OpticalProcessingScenes(scene, util).activate();
        scene.markAsFinished();
    }

    private void anneal() {
        demo.start(11, 10, 0.57f, -3.4f);
        var furnace = demo.machine(LASER_ANNEALING_FURNACE.get(), new BlockPos(5, 2, 2), Direction.NORTH);
        // A standard 2A UEV hatch searches at UEV, leaving no headroom for the second wafer batch.
        furnace
            .replace(furnace.energy(), OpticalLayout.facing(ENERGY_INPUT_HATCH_16A[UHV].getBlock(), Direction.NORTH));
        furnace.show();
        scene.idle(20);
        view(furnace.input(), 1.55f, -52, 145);
        connect(furnace);
        mark(
            furnace.input(), PonderPalette.INPUT, "Run a fiber straight down into the port at the center of the roof."
        );
        view(furnace.controller().above(), 1.3f, -18, 168);
        mark(
            furnace.energy(), PonderPalette.INPUT,
            "The furnace also needs EU. Here a 16 A UHV hatch powers a UEV recipe with room for parallel batches."
        );
        var wafer = new PonderGTRecipePanel(LASER_ANNEALING_FURNACE_RECIPES, POLED_LITHIUM_NIOBATE_WAFER.getId());
        material(wafer, IO.IN, furnace.itemsIn(), ItemRecipeCapability.CAP);
        say("Feed one nonlinear crystal block. Its recipe asks for 16 Φ ≥ IR.");

        scene.addKeyframe();
        view(furnace.input().below(), 1.15f, -24, 150);
        shine(furnace, IR, 8);
        mark(
            furnace.input(), PonderPalette.RED,
            "8 Φ of infrared reaches the furnace, but the monitors stay dark. The flux is too low."
        );
        shine(furnace, IR, 16);
        furnace.indicate(IR);
        mark(
            furnace.monitor(), PonderPalette.GREEN,
            "At 16 Φ the monitors light up. Keep the beam on throughout the batch."
        );
        finish(furnace, wafer);
        material(wafer, IO.OUT, furnace.itemsOut(), ItemRecipeCapability.CAP);
        say("One block yields three poled wafers. The ≥ sign also permits higher bands at the same flux.");

        scene.addKeyframe();
        var pair = new PonderGTRecipePanel(
            LASER_ANNEALING_FURNACE_RECIPES, POLED_LITHIUM_NIOBATE_WAFER.getId(), 24, 64, 2
        );
        shine(furnace, IR, 32);
        material(pair, IO.IN, furnace.itemsIn(), ItemRecipeCapability.CAP);
        mark(
            furnace.energy(), PonderPalette.INPUT,
            "With enough power and output space, 32 Φ heats two blocks at once and yields six wafers."
        );
        furnace.indicate(IR);
        finish(furnace, pair);

        scene.addKeyframe();
        var cermet = new PonderGTRecipePanel(LASER_ANNEALING_FURNACE_RECIPES, SFTCore.id("starweave_cermet"));
        material(cermet, IO.IN, furnace.itemsIn(), ItemRecipeCapability.CAP);
        say("Now feed eight portions of Starweave Cermet Blend. This recipe says 16 Φ VIS, without ≥.");
        shine(furnace, NUV, 16);
        mark(
            furnace.input(), PonderPalette.RED,
            "Even 16 Φ of near ultraviolet fails. A higher frequency cannot replace an exact band."
        );
        shine(furnace, VIS, 16);
        furnace.indicate(VIS);
        mark(
            furnace.monitor(), PonderPalette.GREEN,
            "Set the tower to visible green. A 64 Φ infrared feed gives exactly 16 Φ VIS."
        );
        finish(furnace, cermet);
        material(cermet, IO.OUT, furnace.itemsOut(), ItemRecipeCapability.CAP);
        scene.idle(65);
    }

    private void refine() {
        demo.start(15, 12, 0.48f, -4.7f);
        var refiner = demo.machine(LASER_ZONE_REFINER.get(), new BlockPos(7, 2, 3), Direction.NORTH);
        refiner.show();
        scene.idle(22);
        mark(
            refiner.controller(), PonderPalette.WHITE,
            "The Laser Zone Refiner runs on light alone. No energy hatch or fuel is needed."
        );
        view(refiner.input(), 1.4f, -25, 34);
        connect(refiner);
        shine(refiner, IR, 1);
        mark(
            refiner.input(), PonderPalette.INPUT,
            "Feed the rear port at the height of the focusing ring. Start with just 1 Φ IR."
        );
        view(refiner.controller().above(), 1.5f, -16, 154);
        stack(refiner.itemsIn(), new ItemStack(Items.COBBLESTONE, 64));
        refiner.indicate(IR);
        say("Try a stack of cobblestone. The refiner checks its own recipes first, then ordinary furnace recipes.");
        refiner.indicate(null);
        stack(refiner.itemsOut(), new ItemStack(Items.STONE, 64));
        say("That single unit of flux heats the entire stack. For ordinary smelting it covers up to 256 operations.");

        scene.addKeyframe();
        var silicon = new PonderGTRecipePanel(LASER_ZONE_REFINER_RECIPES, SFTCore.id("silicon"), 24, 72, 64);
        material(silicon, IO.IN, refiner.itemsIn(), ItemRecipeCapability.CAP);
        say("Switch to silicon dust. This refining recipe takes 4 Φ per group, even for a single ingot.");
        view(refiner.input().north(2), 1.2f, -19, 73);
        shine(refiner, IR, 7);
        refiner.indicate(IR);
        mark(
            refiner.input(), PonderPalette.INPUT,
            "7 Φ pays for one group of up to 256. The remaining 3 Φ cannot start a second group."
        );
        finish(refiner, silicon);
        shine(refiner, IR, 8);
        mark(
            refiner.input(), PonderPalette.GREEN,
            "8 Φ allows two groups: up to 512 ingots if both buses have enough space and stock."
        );

        scene.addKeyframe();
        view(refiner.controller().above(4).south(3), 1f, -15, 128);
        shine(refiner, IR, 4);
        scene.text(105, "Compare two equal batches. This one uses 4 Φ IR at the base speed.");
        refiner.indicate(IR);
        finish(refiner, silicon);
        shine(refiner, VIS, 4);
        scene.text(105, "At 4 Φ VIS the same batch takes half the time. The beam carries four times the power.");
        refiner.indicate(VIS);
        finish(refiner, new PonderGTRecipePanel(LASER_ZONE_REFINER_RECIPES, SFTCore.id("silicon"), 24, 36, 64));
        view(refiner.input().south(), 1.28f, -19, 38);
        mark(
            refiner.input(), PonderPalette.GREEN,
            "Raise the band for speed or add flux for larger batches. Keep the same band until the batch ends."
        );
    }

    private void readField() {
        var hatch = new BlockPos(7, 1, 7);
        var center = hatch.above(MagneticFieldDisplay.CENTER_HEIGHT);
        int r = MagneticFieldDisplay.RADIUS;
        var screen = util.select().fromTo(center.west(r).below(r), center.east(r).above(r));
        var wall = util.select().fromTo(hatch.west(r + 1), center.east(r + 1).above(r + 1));
        var front = Direction.NORTH;
        scene.world().setBlocks(wall, MU_METAL_SHIELDING_CASING.getDefaultState());
        scene.world().setBlocks(screen, FIELD_DISPLAY_BLOCK.getDefaultState().setValue(HORIZONTAL_FACING, front));
        placeMachine(scene, hatch, MAGNETIC_CONTROL_HATCH.getBlock(), front);
        scene.world().showSection(wall, Direction.DOWN);
        view(center, 0.92f, -8, 170);
        var display = new AnimatedSceneElementBase() {

            final MagneticFieldRenderer.Panel panel = new MagneticFieldRenderer.Panel(hatch, front);
            MagneticField field;

            void setField(double tesla) {
                field = new MagneticField(BlockPos.ZERO, MagneticField.toUnits(tesla), false, false);
            }

            @Override
            protected void renderLast(
                PonderLevel level, MultiBufferSource buffers, GuiGraphics graphics, float fade, float partialTicks
            ) {
                graphics.pose().translate(hatch.getX(), hatch.getY(), hatch.getZ());
                panel.render(level, field, graphics.pose(), buffers);
            }
        };
        scene.addInstruction(ponder -> {
            display.setVisible(true);
            display.setField(3.75);
            ponder.addElement(display);
        });
        say(
            "Check the recipe's range against actual excitation at the controller. The hall display maps the local field."
        );
        view(center, 2.5f, 0, 180);
        say("Right-click a cell empty-handed to read its field strength. Compare nearby readings for uniformity.");
        scene.addKeyframe();
        view(center, 0.92f, -8, 170);
        scene.addInstruction(ponder -> display.setField(8.25));
        say("Set 0.01–12 T or enter 0 for auto. Liquid helium caps at 6 T. Use sub-kelvin coolant above that.");
        view(hatch.above(), 2.15f, -13, 165);
        scene.overlay().showControls(util.vector().blockSurface(hatch, front), Pointing.DOWN, 60)
            .rightClick().withItem(ToolHelper.get(GTToolType.SCREWDRIVER, GTMaterials.Bronze));
        scene.world()
            .setMachineProperty(hatch, MagneticControlHatchMachine.MODE, MagneticControlHatchMachine.Mode.REDSTONE);
        scene.world().setMachineProperty(hatch, MagneticControlHatchMachine.LEVEL, 12);
        scene.addInstruction(ponder -> display.setField(9.6));
        mark(
            hatch, PonderPalette.RED,
            "For redstone control, switch the control hatch with a screwdriver. The signal overrides the setpoint."
        );
        scene.addInstruction(ponder -> display.setVisible(false));
        scene.world().hideSection(wall, Direction.UP);
        scene.idle(18);
        scene.world().setBlocks(wall, Blocks.AIR.defaultBlockState());
    }

    private void growCrystals() {
        demo.start(15, 12, 0.48f, -4.7f);
        readField();
        scene.addKeyframe();
        var refiner = demo.machine(LASER_ZONE_REFINER.get(), new BlockPos(7, 2, 3), Direction.NORTH);
        refiner.show();
        scene.idle(22);
        view(refiner.input(), 1.4f, -25, 34);
        connect(refiner);
        shine(refiner, IR, 16);
        mark(refiner.input(), PonderPalette.INPUT, "Supply at least 16 Φ of infrared light to the refiner.");
        view(refiner.controller().above(), 1.5f, -16, 154);
        var growth = new PonderGTRecipePanel(LASER_ZONE_REFINER_RECIPES, SFTCore.id("magnetarium_crystal_growth"));
        material(growth, IO.IN, refiner.itemsIn(), ItemRecipeCapability.CAP);
        say("Insert a Magnetarium Ingot to grow a high-purity crystal.");
        refiner.indicate(IR);
        finish(refiner, growth);
        material(growth, IO.OUT, refiner.itemsOut(), ItemRecipeCapability.CAP);
        scene.effects().indicateSuccess(refiner.itemsOut());
        scene.idle(70);
    }

    private void activate() {
        demo.start(34, 12, 0.24f, -4);
        var module = demo.machine(PHOTOCHEMICAL_REACTION_MODULE.get(), new BlockPos(5, 2, 11), Direction.NORTH);
        orientDockingPorts(module);
        view(module.controller().east(3).south(4).above(2), 2.15f, -29, 155);
        module.show();
        scene.idle(18);
        connect(module);
        shine(module, NUV, 1);
        mark(
            module.input(), PonderPalette.INPUT,
            "The roof receives 1 Φ of near ultraviolet. This is enough to activate Blended Extractant."
        );
        mark(
            module.controller(), PonderPalette.RED,
            "The structure has formed, but it cannot process anything on its own."
        );

        scene.addKeyframe();
        var port = module.positions(CHEMICAL_DOCKING_PORT.get()).getFirst();
        view(port, 4.5f, -18, 248);
        scene.overlay().showControls(util.vector().topOf(port.above()), Pointing.DOWN, 70)
            .withItem(CHEMICAL_DOCKING_PORT.asStack());
        var frame = util.select().fromTo(port.north().below(), port.south().above());
        scene.overlay().showOutlineWithText(frame, CAPTION).colored(PonderPalette.INPUT)
            .text("Find the 3×3 docking frame on the side. The center port must touch its counterpart.");
        scene.idle(CAPTION + 10);
        var core = dockCore(module, port);
        mark(
            core.controller(), PonderPalette.GREEN,
            "Connect one enabled Chemical Control Core. A junction can extend the connection."
        );

        scene.addKeyframe();
        view(module.controller().east(4).above(), 2.75f, -19, 177);
        mark(
            module.energy(), PonderPalette.INPUT,
            "Supply EU to the module itself. The docking port does not carry power or ingredients."
        );
        var reagent = new PonderGTRecipePanel(
            PHOTOCHEMICAL_REACTION_MODULE_RECIPES, SFTCore.id("activated_extractant")
        );
        material(reagent, IO.IN, module.fluidsIn(), FluidRecipeCapability.CAP);
        say("Fill the module's fluid input with 1,000 mB of Blended Extractant. Leave the output empty.");
        view(module.controller().south(3).above(3), 2.45f, -30, 140);
        module.indicate(NUV);
        mark(
            module.monitor(), PonderPalette.GREEN,
            "The purple monitor shows the reaction is running. Maintain 1 Φ NUV for the full batch."
        );
        finish(module, reagent);
        view(module.fluidsOut().above(), 3.45f, -22, 177);
        material(reagent, IO.OUT, module.fluidsOut(), FluidRecipeCapability.CAP);
        say("Collect 1,000 mB of Activated Extractant from the module. The core stays free for other work.");

        scene.addKeyframe();
        var leachate = new PonderGTRecipePanel(
            PHOTOCHEMICAL_REACTION_MODULE_RECIPES, SFTCore.id("magnetarium_photoactivation")
        );
        material(leachate, IO.IN, module.fluidsIn(), FluidRecipeCapability.CAP);
        say("Empty the hatches and feed Magnetarium Leachate instead. This batch takes 10,000 mB.");
        view(module.input().below(2), 2.4f, -32, 148);
        mark(module.input(), PonderPalette.RED, "Same band, different demand. At 1 Φ the new reaction cannot start.");
        shine(module, NUV, 2);
        module.indicate(NUV);
        mark(module.input(), PonderPalette.GREEN, "Raise the incoming flux to 2 Φ. No change to the core is needed.");
        finish(module, leachate);
        view(module.fluidsOut().above(), 3.45f, -22, 177);
        material(leachate, IO.OUT, module.fluidsOut(), FluidRecipeCapability.CAP);
        scene.effects().indicateSuccess(module.fluidsOut());
        scene.idle(65);
        scene.resetFocus();
    }

    // Port rotation and panel updates normally happen in a ServerLevel, never in Ponder.
    private static void orientDockingPorts(OpticalDemo.Rig rig) {
        for (var pos : rig.positions(CHEMICAL_DOCKING_PORT.get())) {
            var state = CHEMICAL_DOCKING_PORT.getDefaultState();
            var side = ModularLink.dockingSide(pos, state, rig.blocks::containsKey);
            if (side != null) {
                rig.replace(pos, state.setValue(HORIZONTAL_FACING, side));
            }
        }
    }

    private OpticalDemo.Rig dockCore(OpticalDemo.Rig module, BlockPos port) {
        var core = demo.machine(CHEMICAL_CONTROL_CORE.get(), port.east(9).north(7), Direction.NORTH);
        orientDockingPorts(core);
        var panels = core.positions(CHEMICAL_DISPLAY.get());
        for (var pos : panels) {
            int offset = core.controller().getX() - pos.getX();
            var middle = pos.east(offset);
            int index = 0;
            if (panels.contains(middle)) {
                int center = panels.contains(middle.east(STRIP_WIDTH / 2)) ? STRIP_START + STRIP_WIDTH / 2 : 2;
                index = center + offset;
            }
            core.replace(pos, CHEMICAL_DISPLAY.getDefaultState().setValue(PANEL, index));
        }
        view(port.above(), 1.15f, -34, 164);
        core.place();
        var section = scene.world().showIndependentSection(core.body(), Direction.DOWN);
        scene.world().moveSection(section, new Vec3(4, 0, 0), 0);
        scene.idle(18);
        scene.overlay().showOutline(PonderPalette.INPUT, port, util.select().position(port), 30);
        scene.overlay().showOutline(PonderPalette.GREEN, core, util.select().position(port.east(5)), 30);
        scene.idle(30);
        scene.world().moveSection(section, new Vec3(-4, 0, 0), 20);
        scene.idle(20);
        // Only the photochemical position and the network light are active on the upper strip.
        for (var pos : panels) {
            int index = core.blocks.get(pos).getValue(PANEL);
            if (index < STRIP_START || index == 6 || index == 8) {
                scene.world().modifyBlock(pos, state -> state.setValue(LIT, true));
            }
        }
        var panel = module.positions(CHEMICAL_DISPLAY.get()).getFirst();
        scene.world().modifyBlock(panel, state -> state.setValue(LIT, true));
        scene.world().setMachineProperty(core.controller(), IS_ACTIVE, true);
        scene.world().setMachineProperty(module.controller(), IS_ACTIVE, true);
        scene.effects().indicateSuccess(port);
        return core;
    }

    private void connect(OpticalDemo.Rig rig) {
        var inlet = rig.input();
        var side = rig.facing(inlet);
        demo.fiber(inlet.relative(side, 4), inlet.relative(side));
        scene.idle(18);
    }

    private void shine(OpticalDemo.Rig rig, OpticalBand band, int flux) {
        var inlet = rig.input();
        var side = rig.facing(inlet);
        demo.light(inlet.relative(side, 4), inlet.relative(side), band, flux);
        demo.signal(inlet, band);
    }

    private void finish(OpticalDemo.Rig rig, PonderGTRecipePanel recipe) {
        recipe.show(scene, util.vector().topOf(rig.controller()), 26);
        scene.idle(recipe.insertTicks() + recipe.workTicks());
        rig.indicate(null);
        if (recipe.type() == PHOTOCHEMICAL_REACTION_MODULE_RECIPES) {
            scene.world().setMachineProperty(rig.controller(), IS_ACTIVE, true);
        }
        scene.idle(32);
    }

    private void material(PonderGTRecipePanel recipe, IO io, BlockPos port, RecipeCapability<?> capability) {
        var bubble = scene.overlay().showControls(util.vector().topOf(port), Pointing.DOWN, 60);
        scene.addInstruction(ponder -> recipe.showContent(ponder.getWorld(), io, capability, 0, bubble));
        var color = io == IO.IN ? PonderPalette.INPUT : PonderPalette.OUTPUT;
        scene.overlay().showOutline(color, port, util.select().position(port), 60);
    }

    private void stack(BlockPos port, ItemStack stack) {
        scene.overlay().showControls(util.vector().topOf(port), Pointing.DOWN, 65)
            .showing(SFTSceneBuilder.countedItem(stack));
    }

    private void view(BlockPos center, float zoom, int pitch, int yaw) {
        scene.addInstruction(new RotateSceneInstruction(pitch, yaw, false));
        scene.focus(Vec3.atCenterOf(center), zoom);
        scene.idle(12);
    }

    private void mark(BlockPos pos, PonderPalette color, String caption) {
        scene.overlay().showOutlineWithText(util.select().position(pos), CAPTION).colored(color).text(caption);
        scene.idle(CAPTION + 10);
    }

    private void say(String caption) {
        scene.text(CAPTION, caption);
        scene.idle(CAPTION + 10);
    }
}
