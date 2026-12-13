package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.item.VirtualItemProviderBehavior;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderEnergyBuffer;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.item.behavior.IntCircuitBehaviour;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

import appeng.core.definitions.AEBlocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.neoforged.neoforge.fluids.FluidStack;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LV;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderGroup.*;
import static org.leodreamer.sftcore.integration.ponder.misc.SFTPonderTag.GT_COVERS;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@PonderSceneScanned
@WithPonderTags(GT_COVERS)
public final class SFTCoverScenes {

    @PonderScene(groups = COVER_WIRELESS_ITEMS, file = "ponder_gt_base")
    public static void wirelessItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_wireless_items", "Sending items to a bound inventory");
        var d = new PonderCoverDemo(scene, util, COVER_WIRELESS_ITEMS.representative());
        wireless(d, false, false);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_SORTED_ITEMS, file = "ponder_gt_base")
    public static void sortedItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_sorted_items", "Routing items to different inventories");
        var d = new PonderCoverDemo(scene, util, COVER_SORTED_ITEMS.representative());
        wireless(d, false, true);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_WIRELESS_FLUIDS, file = "ponder_gt_base")
    public static void wirelessFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_wireless_fluids", "Sending fluids to a bound tank");
        var d = new PonderCoverDemo(scene, util, COVER_WIRELESS_FLUIDS.representative());
        wireless(d, true, false);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_SORTED_FLUIDS, file = "ponder_gt_base")
    public static void sortedFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_sorted_fluids", "Routing fluids to different tanks");
        var d = new PonderCoverDemo(scene, util, COVER_SORTED_FLUIDS.representative());
        wireless(d, true, true);
        scene.markAsFinished();
    }

    private static void wireless(PonderCoverDemo d, boolean fluid, boolean advanced) {
        d.machine(fluid ? GTMachines.STEEL_DRUM : GTMachines.STEEL_CRATE);
        d.wide();
        if (fluid) {
            d.machine(d.remote, GTMachines.BRONZE_DRUM);
        } else {
            d.place(d.remote, Blocks.CHEST.defaultBlockState());
        }
        d.caption(
            fluid ? "Sneak and right-click the receiving tank with the cover to bind its input face." :
                "Sneak and right-click the receiving chest with the cover to bind its input face."
        );
        d.scene.overlay().showControls(Vec3.atCenterOf(d.remote), Pointing.DOWN, 45)
            .rightClick().whileSneaking().withItem(d.item);
        d.highlight(d.remote, PonderPalette.OUTPUT);
        d.scene.idle(90);
        d.install("Release sneak and install the bound cover on the source. It sends output to the recorded face.");
        if (advanced) {
            d.caption(
                fluid ? "Fit a fluid filter to route only water. Another cover can send a different fluid elsewhere." :
                    "Fit an item filter to route only copper. Another cover can send a different item elsewhere."
            );
            d.sample(d.host, fluid ? GTItems.FLUID_FILTER.asStack() : GTItems.ITEM_FILTER.asStack());
            d.scene.idle(50);
        }
        var route = d.flow(d.host, d.remote);
        if (fluid) {
            route.send(d.scene, new FluidStack(Fluids.WATER, 1000));
        } else {
            route.send(d.scene, new ItemStack(Items.COPPER_INGOT));
        }
        d.scene.idle(45);
        d.scene.effects().indicateSuccess(d.remote);
        d.caption(
            "To change the destination, recover the cover and sneak-right-click in the air to clear its binding."
        );
        d.remove();
        d.scene.overlay().showControls(Vec3.atCenterOf(d.host.above()), Pointing.DOWN, 45)
            .rightClick().whileSneaking().withItem(d.item);
        d.scene.idle(90);
    }

    @PonderScene(groups = COVER_RECEIVER, file = "ponder_gt_base")
    public static void receiver(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_receiver", "Receiving wireless EU");
        var d = new PonderCoverDemo(scene, util, COVER_RECEIVER.representative());
        receiver(d, false);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_RECEIVER_4A, file = "ponder_gt_base")
    public static void receiver4A(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_receiver_4a", "Receiving up to four amps");
        var d = new PonderCoverDemo(scene, util, COVER_RECEIVER_4A.representative());
        receiver(d, true);
        scene.markAsFinished();
    }

    private static void receiver(PonderCoverDemo d, boolean fourAmps) {
        d.machine(GTMachines.MACERATOR[LV]);
        d.install(
            "Install the receiver on a compatible machine of the same or a higher tier. It draws EU from the owner's grid."
        );
        d.wide();
        d.machine(d.remote, GTMachines.BATTERY_BUFFER_4[LV]);
        d.caption(
            "The grid needs stored energy and transfer capacity. Use the binding tool on a populated battery buffer."
        );
        d.scene.overlay().showControls(Vec3.atCenterOf(d.remote), Pointing.DOWN, 45)
            .rightClick().withItem(SFTItems.WIRELESS_ENERGY_BINDING_TOOL.asStack());
        d.scene.idle(90);
        d.caption(
            fourAmps ?
                "The 4 A receiver raises the current limit, not the voltage tier. The machine only draws what fits." :
                "The standard receiver supplies up to one amp at its own tier. The machine can run without an input cable."
        );
        d.scene.mui(d.face, 75, new PonderEnergyBuffer(0, fourAmps ? 128 : 32));
        d.scene.idle(45);
        d.scene.world().setMachineWorking(d.host, true);
        d.scene.idle(45);
    }

    @PonderScene(groups = COVER_ACCELERATOR, file = "ponder_gt_base")
    public static void accelerate(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_accelerator", "Speeding up processing");
        var d = new PonderCoverDemo(scene, util, COVER_ACCELERATOR.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("One accelerator per compatible machine speeds up processing. Generator recipes are excluded.");
        d.wide();
        d.machine(d.remote, GTMachines.MACERATOR[LV]);
        d.caption("Start the same batch in both machines. The one with the accelerator finishes first.");
        scene.world().setMachineWorking(d.host, true);
        scene.world().setMachineWorking(d.remote, true);
        scene.idle(60);
        var dust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Copper);
        scene.world().setMachineWorking(d.host, false);
        d.sample(d.host, dust);
        scene.idle(30);
        scene.world().setMachineWorking(d.remote, false);
        d.sample(d.remote, dust);
        scene.idle(50);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_PROGRAMMABLE, file = "ponder_gt_base")
    public static void programmable(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_programmable", "Changing circuits between orders");
        var d = new PonderCoverDemo(scene, util, COVER_PROGRAMMABLE.representative());
        d.machine(GTMachines.WIREMILL[LV]);
        d.install("A programmable cover lets the circuit slot accept virtual catalysts sent with an order.");
        d.place(d.host.east(), AEBlocks.PATTERN_PROVIDER.block().defaultBlockState());
        d.caption("Encode circuit 1 as a virtual catalyst. One copper ingot yields two single wires.");
        wireOrder(d, 1, ChemicalHelper.get(TagPrefix.wireGtSingle, GTMaterials.Copper, 2));
        scene.addKeyframe();
        d.caption("The next order sends circuit 2. The same ingot now yields one double wire without a manual change.");
        wireOrder(d, 2, ChemicalHelper.get(TagPrefix.wireGtDouble, GTMaterials.Copper));
        scene.markAsFinished();
    }

    private static void wireOrder(PonderCoverDemo d, int number, ItemStack result) {
        var circuit = IntCircuitBehaviour.stack(number);
        d.sample(d.host.east(), new ItemStack(Items.COPPER_INGOT));
        d.scene.idle(45);
        var virtual = VirtualItemProviderBehavior.setVirtualItem(SFTItems.VIRTUAL_ITEM_PROVIDER.asStack(), circuit);
        d.flow(d.host.east(), d.host).send(d.scene, virtual);
        d.scene.idle(40);
        d.sample(d.host, circuit);
        d.scene.world().setMachineWorking(d.host, true);
        d.scene.idle(50);
        d.scene.world().setMachineWorking(d.host, false);
        d.sample(d.host, result);
        d.scene.idle(45);
    }

    @PonderScene(groups = COVER_CREATIVE, file = "ponder_gt_base")
    public static void creative(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_creative", "Powering a test machine");
        var d = new PonderCoverDemo(scene, util, COVER_CREATIVE.representative());
        d.machine(GTMachines.MACERATOR[LV]);
        d.install("Use this creative-only cover to supply a test machine without building a power network.");
        d.caption(
            "The cover replenishes the internal EU buffer. The machine still needs the ingredients for its recipe."
        );
        scene.mui(d.face, 60, new PonderEnergyBuffer(0, 32));
        scene.idle(70);
        d.sample(d.host, new ItemStack(Items.COPPER_INGOT));
        scene.idle(25);
        scene.world().setMachineWorking(d.host, true);
        scene.idle(40);
        scene.world().setMachineWorking(d.host, false);
        d.sample(d.host, ChemicalHelper.get(TagPrefix.dust, GTMaterials.Copper));
        scene.idle(45);
        scene.markAsFinished();
    }
}
