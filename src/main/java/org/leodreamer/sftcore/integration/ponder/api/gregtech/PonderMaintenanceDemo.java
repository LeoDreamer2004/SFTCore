package org.leodreamer.sftcore.integration.ponder.api.gregtech;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PonderMaintenanceDemo {

    private final SFTSceneBuilder scene;
    private final SceneBuildingUtil util;
    private final PonderMultiblock reactor;
    private final BlockPos hatch;
    private final Vec3 face;
    private float duration = 1;

    public PonderMaintenanceDemo(SFTSceneBuilder scene, SceneBuildingUtil util, MachineEntry<MachineDefinition> part) {
        this(scene, util, part, LV);
    }

    public PonderMaintenanceDemo(
        SFTSceneBuilder scene,
        SceneBuildingUtil util,
        MachineEntry<MachineDefinition> part,
        int energyTier
    ) {
        this.scene = scene;
        this.util = util;
        scene.scaleSceneView(0.85f);
        scene.setSceneOffsetY(-1);
        scene.showBasePlate(7, 4);
        reactor = new PonderMultiblock(
            GTMultiMachines.LARGE_CHEMICAL_REACTOR.get(), util.grid().at(2, 1, 2), Direction.NORTH,
            GTBlocks.CASING_PTFE_INERT.get()
        );
        var controller = reactor.getController();
        hatch = controller.east();
        face = util.vector().blockSurface(hatch, Direction.NORTH);
        var select = util.select();
        reactor.placeBlocks(scene);
        reactor.install(scene, select.position(controller.west()), GTMachines.ITEM_IMPORT_BUS[LV].getBlock());
        reactor.install(scene, select.position(controller.west().below()), GTMachines.ITEM_EXPORT_BUS[LV].getBlock());
        reactor.install(
            scene, select.fromTo(controller.west().above(), controller.above()),
            GTMachines.FLUID_IMPORT_HATCH[LV].getBlock()
        );
        reactor.install(scene, select.position(hatch.above()), GTMachines.FLUID_EXPORT_HATCH[LV].getBlock());
        reactor.install(scene, select.position(hatch.below()), GTMachines.ENERGY_INPUT_HATCH[energyTier].getBlock());
        reactor.install(scene, select.position(hatch), part.getBlock());
        reactor.form(scene);
        scene.world().showSection(select.fromTo(controller.west().below(), hatch.above().south(2)), Direction.DOWN);
        scene.rotateCameraY(25);
        scene.idle(30);
        scene.focus(Vec3.atCenterOf(controller).add(0.5, 0, 0), 1.6f);
    }

    public void replace(MachineEntry<MachineDefinition> part) {
        scene.addKeyframe();
        reactor.invalidate(scene);
        scene.world().hideSection(util.select().position(hatch), Direction.UP);
        scene.idle(18);
        reactor.install(scene, util.select().position(hatch), part.getBlock());
        scene.world().showSection(util.select().position(hatch), Direction.DOWN);
        scene.idle(18);
        reactor.form(scene);
        scene.effects().indicateSuccess(hatch);
    }

    public void highlight(String text, PonderPalette color) {
        scene.overlay().showOutlineWithText(util.select().position(hatch), 85).colored(color).text(text);
        scene.idle(95);
    }

    public void repairPanel(boolean repair) {
        scene.mui(face, 75, (world, tick) -> {
            var slots = Flow.row().coverChildren().childPadding(3)
                .child(
                    new ItemDisplayWidget().size(18).background(GTGuiTextures.SLOT, GTGuiTextures.DUCT_TAPE_OVERLAY)
                        .item(ItemStack.EMPTY)
                )
                .child(GTGuiTextures.BUTTON_MAINTENANCE.asWidget().size(18));
            var tools = Flow.row().coverChildren();
            for (byte i = 0; i < 6; i++) {
                tools.child(new ItemDisplayWidget().size(16).item(GTUtil.getMaintenanceText(i).getFirst()));
            }
            var content = Flow.column().coverChildren().padding(5).childPadding(3)
                .child(slots)
                .child(
                    Text.dynamic(
                        () -> Component.translatable(
                            repair && tick.getAsInt() >= 35 ?
                                "gui.gtceu.machine.maintenance.fixed" : "gui.gtceu.machine.maintenance.broken"
                        )
                    ).asWidget()
                )
                .child(tools.setEnabledIf(w -> !repair || tick.getAsInt() < 35));
            return new ModularPanel<>("maintenance_tools").background(GTGuiTextures.BACKGROUND)
                .child(content).coverChildren();
        });
        scene.idle(95);
    }

    public void tape() {
        scene.overlay().showControls(face, Pointing.DOWN, 55).rightClick().withItem(GTItems.DUCT_TAPE.asStack());
        scene.idle(25);
        scene.world().setMachineProperty(hatch, GTMachineModelProperties.IS_TAPED, true);
        scene.effects().indicateSuccess(hatch);
        scene.idle(65);
    }

    public void configure(float multiplier) {
        duration = multiplier;
        scene.overlay().showControls(face, Pointing.DOWN, 25).rightClick();
        scene.idle(30);
        scene.world().modifyBlockEntity(
            hatch, MaintenanceHatchPartMachine.class,
            part -> part.setDurationMultiplier(multiplier)
        );
        scene.mui(face, 75, (world, tick) -> {
            var column = Flow.column().coverChildren().padding(6).childPadding(4)
                .child(
                    Flow.row().coverChildren().childPadding(4)
                        .child(Text.lang("gui.gtceu.machine.maintenance.configurable_duration.modify").asWidget())
                        .child(
                            Text.str(FormattingUtil.formatNumber2Places(multiplier)).asWidget()
                                .size(36, 14).background(GTGuiTextures.SLOT)
                        )
                );
            if (world.getBlockEntity(hatch) instanceof MaintenanceHatchPartMachine part && !part.isFullAuto()) {
                column.child(
                    Text.lang("gui.gtceu.machine.maintenance.configurable_time", part.getTimeMultiplier()).asWidget()
                );
            }
            return new ModularPanel<>("maintenance_duration").background(GTGuiTextures.BACKGROUND)
                .child(column).coverChildren();
        });
        scene.idle(95);
    }

    public void makeRubber() {
        run("raw_rubber_from_air");
    }

    public void etchBoard() {
        run("extreme_circuit_board_persulfate");
    }

    public void growStemCells() {
        run("stem_cells");
    }

    private void run(String id) {
        var panel = new PonderGTRecipePanel(
            GTRecipeTypes.LARGE_CHEMICAL_RECIPES, GTCEu.id(id), 18,
            Math.round(100 * duration)
        );
        var controller = reactor.getController();
        panel.show(scene, Vec3.atCenterOf(controller), 22);
        scene.idle(panel.insertTicks());
        scene.world().setMachineWorking(controller, true);
        scene.idle(panel.workTicks());
        scene.world().setMachineWorking(controller, false);
        scene.effects().indicateSuccess(controller.west().below());
        scene.idle(35);
    }

    public void showProduct(ItemStack product) {
        scene.overlay().showControls(Vec3.atCenterOf(reactor.getController()), Pointing.DOWN, 70)
            .withItem(product);
        scene.idle(95);
    }

    public void showSeparateMachine(String text) {
        scene.resetFocus();
        var neighbor = hatch.east(2).below();
        var position = util.select().position(neighbor);
        reactor.install(scene, position, GTMachines.CHEMICAL_REACTOR[LV].getBlock());
        scene.world().showSection(position, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showOutlineWithText(position, 85).colored(PonderPalette.RED).text(text);
        scene.idle(95);
    }

    public void finish() {
        scene.resetFocus();
        scene.idle(15);
        scene.markAsFinished();
    }
}
