package org.leodreamer.sftcore.integration.ponder.scene.gregtech.common;

import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderScene;
import org.leodreamer.sftcore.integration.ponder.api.annotation.PonderSceneScanned;
import org.leodreamer.sftcore.integration.ponder.api.annotation.WithPonderTags;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderCoverDemo;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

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
public final class CoverTransportScenes {

    @PonderScene(groups = COVER_CONVEYOR, file = "ponder_gt_base")
    public static void conveyor(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_conveyor", "Moving items with a conveyor");
        var d = new PonderCoverDemo(scene, util, COVER_CONVEYOR.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install("A conveyor actively moves items between its host and the inventory touching this face.");
        d.direction(IO.OUT);
        scene.idle(45);
        d.place(d.adjacent, Blocks.CHEST.defaultBlockState());
        d.caption("Export sends items out of the crate. The rate setting limits how many move each second.");
        scene.idle(20);
        d.flow(d.host, d.adjacent).send(d.scene, new ItemStack(Items.COPPER_INGOT, 8));
        scene.idle(70);
        d.direction(IO.IN);
        scene.idle(45);
        d.caption("Import reverses the route. Insert a filter in the conveyor to bring back only copper.");
        d.sample(d.host, GTItems.ITEM_FILTER.asStack());
        scene.idle(45);
        d.flow(d.adjacent, d.host).send(d.scene, new ItemStack(Items.COPPER_INGOT, 8));
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ROBOT_ARM, file = "ponder_gt_base")
    public static void arm(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_robot_arm", "Delivering exact item counts");
        var d = new PonderCoverDemo(scene, util, COVER_ROBOT_ARM.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install("A robot arm can move exact batches. Set the batch size to 4 copper ingots.");
        d.place(d.adjacent, Blocks.CHEST.defaultBlockState());
        d.caption("Three ingots must wait. The arm needs a full batch and room for all four at the destination.");
        d.sample(d.host, new ItemStack(Items.COPPER_INGOT, 3));
        d.highlight(d.host, PonderPalette.RED);
        scene.idle(90);
        var batch = new ItemStack(Items.COPPER_INGOT, 4);
        d.sample(d.host, batch);
        scene.idle(45);
        d.flow(d.host, d.adjacent).send(d.scene, batch);
        scene.idle(40);
        scene.addKeyframe();
        d.caption("Keep Exact tops up the destination. With a target of 6 and 4 already inside, only 2 more move.");
        d.sample(d.adjacent, batch);
        scene.idle(45);
        d.flow(d.host, d.adjacent).send(d.scene, new ItemStack(Items.COPPER_INGOT, 2));
        scene.idle(45);
        d.sample(d.adjacent, new ItemStack(Items.COPPER_INGOT, 6));
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_PUMP, file = "ponder_gt_base")
    public static void pump(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_pump", "Moving fluids with a pump");
        var d = new PonderCoverDemo(scene, util, COVER_PUMP.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install("A drum can store water without pushing it out. Put the pump on the face where water should leave.");
        d.direction(IO.OUT);
        scene.idle(45);
        d.machine(d.adjacent, GTMachines.BRONZE_DRUM);
        d.caption("Export pumps water into the adjacent drum. Set a rate and check the unit before adjusting it.");
        scene.idle(25);
        d.flow(d.host, d.adjacent).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        scene.idle(65);
        d.caption("Switch to import to draw water back into the steel drum. The pump stays on the same face.");
        d.direction(IO.IN);
        scene.idle(45);
        d.flow(d.adjacent, d.host).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_REGULATOR, file = "ponder_gt_base")
    public static void regulator(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_regulator", "Metering fluids");
        var d = new PonderCoverDemo(scene, util, COVER_REGULATOR.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install("A fluid regulator can meter a batch. Choose Exact and set a dose of 250 mB.");
        d.machine(d.adjacent, GTMachines.BRONZE_DRUM);
        d.caption("The whole dose must fit. A nearly full tank with just 100 mB free receives nothing.");
        d.highlight(d.adjacent, PonderPalette.RED);
        scene.idle(90);
        d.caption("Keep Exact instead tops up a reserve. With 750 mB left in a 1,000 mB reserve, it sends 250 mB.");
        d.volume(d.adjacent, 750);
        scene.idle(45);
        d.flow(d.host, d.adjacent).send(d.scene, new FluidStack(Fluids.WATER, 250));
        scene.idle(45);
        scene.effects().indicateSuccess(d.adjacent);
        d.volume(d.adjacent, 1000);
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ITEMS, file = "ponder_gt_base")
    public static void itemFilter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_items", "Filtering individual items");
        var d = new PonderCoverDemo(scene, util, COVER_ITEMS.representative());
        itemGate(
            d, "Whitelist copper ingots. The filter checks items crossing this face but cannot move them itself.",
            new ItemStack(Items.IRON_INGOT), new ItemStack(Items.COPPER_INGOT)
        );
        d.caption("Change to a blacklist to reject copper instead. Choose whether to filter input, output or both.");
        d.tool(GTToolType.SCREWDRIVER);
        scene.idle(90);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ITEM_TAG, file = "ponder_gt_base")
    public static void itemTag(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_item_tag", "Filtering by item tag");
        var d = new PonderCoverDemo(scene, util, COVER_ITEM_TAG.representative());
        itemGate(
            d, "Use the tag c:ingots to accept ingots of many metals without listing every item.",
            new ItemStack(Items.COPPER_BLOCK), new ItemStack(Items.COPPER_INGOT)
        );
        d.flow(d.adjacent, d.host).send(d.scene, new ItemStack(Items.IRON_INGOT));
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_SMART, file = "ponder_gt_base")
    public static void smart(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_smart", "Sorting items by recipe");
        var d = new PonderCoverDemo(scene, util, COVER_SMART.representative());
        itemGate(
            d, "Choose a recipe type. In sifter mode only items with a sifter recipe pass.",
            new ItemStack(Items.COPPER_INGOT), ChemicalHelper.get(TagPrefix.crushedPurified, GTMaterials.Ruby)
        );
        d.caption("The other modes look for centrifuge or electrolyzer recipes. Match the mode to the next machine.");
        d.sample(d.host, GTMachines.CENTRIFUGE[LV].asStack());
        scene.idle(90);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_COMPOSITE_ITEMS, file = "ponder_gt_base")
    public static void combinedItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_composite_items", "Combining item filters");
        var d = new PonderCoverDemo(scene, util, COVER_COMPOSITE_ITEMS.representative());
        itemGate(
            d, "Combine up to nine item filters. A match in any one of them lets the item pass.",
            new ItemStack(Items.STICK), new ItemStack(Items.COPPER_INGOT)
        );
        d.caption("For example, combine an ingot tag filter with a second filter for redstone dust.");
        d.flow(d.adjacent, d.host).send(d.scene, new ItemStack(Items.REDSTONE));
        scene.idle(90);
        scene.markAsFinished();
    }

    private static void itemGate(PonderCoverDemo d, String rule, ItemStack rejected, ItemStack accepted) {
        d.machine(GTMachines.STEEL_CRATE);
        d.install(rule);
        d.place(
            d.adjacent, Blocks.HOPPER.defaultBlockState()
                .setValue(HopperBlock.FACING, Direction.SOUTH)
        );
        d.caption("The hopper pushes both items. The first stays in the hopper and the second enters the crate.");
        d.sample(d.adjacent, rejected);
        d.highlight(d.adjacent, PonderPalette.RED);
        d.scene.idle(50);
        d.flow(d.adjacent, d.host).send(d.scene, accepted);
        d.scene.idle(40);
        d.sample(d.host, accepted);
        d.scene.effects().indicateSuccess(d.host);
        d.scene.idle(45);
    }

    @PonderScene(groups = COVER_FLUIDS, file = "ponder_gt_base")
    public static void fluidFilter(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_fluids", "Filtering individual fluids");
        var d = new PonderCoverDemo(scene, util, COVER_FLUIDS.representative());
        fluidGate(d, "Select water in the whitelist. This face now rejects other fluids even when the drum is empty.");
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_FLUID_TAG, file = "ponder_gt_base")
    public static void fluidTag(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_fluid_tag", "Filtering by fluid tag");
        var d = new PonderCoverDemo(scene, util, COVER_FLUID_TAG.representative());
        fluidGate(d, "Use the fluid tag minecraft:water to accept water and reject fluids outside the tag.");
        scene.markAsFinished();
    }

    private static void fluidGate(PonderCoverDemo d, String rule) {
        d.machine(GTMachines.STEEL_DRUM);
        d.install(rule);
        d.machine(d.adjacent, GTMachines.BRONZE_DRUM);
        d.attach(d.adjacent, GTItems.ELECTRIC_PUMP_LV.asStack(), IO.OUT, Direction.SOUTH);
        d.caption("The pump pushes fluid from the other drum. The filter only decides what can enter.");
        d.sample(d.adjacent, new ItemStack(Items.LAVA_BUCKET));
        d.highlight(d.adjacent, PonderPalette.RED);
        d.scene.idle(50);
        d.flow(d.adjacent, d.host).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        d.scene.idle(40);
        d.scene.effects().indicateSuccess(d.host);
        d.scene.idle(20);
    }

    @PonderScene(groups = COVER_COMPOSITE_FLUIDS, file = "ponder_gt_base")
    public static void combinedFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_composite_fluids", "Combining fluid filters");
        var d = new PonderCoverDemo(scene, util, COVER_COMPOSITE_FLUIDS.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.caption("Sneak and right-click the filter in the air. Combine fluid filters for water and milk.");
        scene.overlay().showControls(d.face, Pointing.DOWN, 45).rightClick().whileSneaking().withItem(d.item);
        scene.idle(90);
        d.attach(d.host, GTItems.ELECTRIC_PUMP_LV.asStack(), IO.OUT);
        d.caption("Put the combined filter in a pump. Matching any one of the nested filters is enough.");
        d.sample(d.host, d.item);
        scene.idle(50);
        d.machine(d.adjacent, GTMachines.BRONZE_DRUM);
        d.flow(d.host, d.adjacent).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        scene.idle(45);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_WATER, file = "ponder_gt_base")
    public static void water(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_water", "Supplying water on site");
        var d = new PonderCoverDemo(scene, util, COVER_WATER.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install("An infinite water cover supplies its own tank with up to 16 buckets of water each second.");
        d.caption("Keep another face free for a pump. The cover fills the drum and the pump feeds the next tank.");
        var target = d.host.west();
        d.attach(d.host, GTItems.ELECTRIC_PUMP_LV.asStack(), IO.OUT, Direction.WEST);
        scene.idle(30);
        d.machine(target, GTMachines.BRONZE_DRUM);
        d.flow(d.host, target).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        scene.idle(60);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_VOID_ITEMS, file = "ponder_gt_base")
    public static void voidItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_void_items", "Removing unwanted items");
        var d = new PonderCoverDemo(scene, util, COVER_VOID_ITEMS.representative());
        voiding(d, false, false);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_OVERFLOW_ITEMS, file = "ponder_gt_base")
    public static void overflowItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_overflow_items", "Keeping an item reserve");
        var d = new PonderCoverDemo(scene, util, COVER_OVERFLOW_ITEMS.representative());
        voiding(d, false, true);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_VOID_FLUIDS, file = "ponder_gt_base")
    public static void voidFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_void_fluids", "Removing unwanted fluids");
        var d = new PonderCoverDemo(scene, util, COVER_VOID_FLUIDS.representative());
        voiding(d, true, false);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_OVERFLOW_FLUIDS, file = "ponder_gt_base")
    public static void overflowFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_overflow_fluids", "Keeping a fluid reserve");
        var d = new PonderCoverDemo(scene, util, COVER_OVERFLOW_FLUIDS.representative());
        voiding(d, true, true);
        scene.markAsFinished();
    }

    private static void voiding(PonderCoverDemo d, boolean fluid, boolean overflow) {
        d.machine(fluid ? GTMachines.STEEL_DRUM : GTMachines.STEEL_CRATE);
        d.install(
            fluid ? "This cover permanently deletes fluids. Set a filter before enabling it." :
                "This cover permanently deletes items. Set a filter before enabling it."
        );
        if (overflow) {
            d.caption(
                fluid ? "Choose Overflow and keep 1,000 mB. Only water above this amount will be voided." :
                    "Choose Overflow and keep 16 sticks. Only sticks above this count will be voided."
            );
        } else {
            d.caption(
                fluid ? "Allow only waste fluid. Without a filter every accessible fluid is at risk." :
                    "Allow only unwanted items. Without a filter every accessible stack is at risk."
            );
        }
        d.sample(d.host, fluid ? GTItems.FLUID_FILTER.asStack() : GTItems.ITEM_FILTER.asStack());
        d.scene.idle(45);
        if (overflow) {
            if (fluid) {
                d.volume(d.host, 1500);
            } else {
                d.sample(d.host, new ItemStack(Items.STICK, 24));
            }
        }
        d.scene.idle(45);
        d.caption("The cover starts disabled. Right-click it with a soft mallet to start or stop voiding.");
        d.tool(GTToolType.SOFT_MALLET);
        d.scene.idle(45);
        d.scene.effects().emitParticles(
            d.face, d.scene.effects().simpleParticleEmitter(
                ParticleTypes.SMOKE,
                new Vec3(0, 0.05, 0)
            ), 3, 8
        );
        d.scene.idle(45);
        if (overflow) {
            if (fluid) {
                d.volume(d.host, 1000);
            } else {
                d.sample(d.host, new ItemStack(Items.STICK, 16));
            }
            d.scene.idle(45);
        }
    }

    @PonderScene(groups = COVER_ENDER_ITEMS, file = "ponder_gt_base")
    public static void enderItems(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_ender_items", "Linking inventories by channel");
        var d = new PonderCoverDemo(scene, util, COVER_ENDER_ITEMS.representative());
        d.machine(GTMachines.STEEL_CRATE);
        d.install(
            "An ender item link connects the crate to a shared inventory. Choose a channel color and access mode."
        );
        d.wide();
        d.machine(d.remote, GTMachines.STEEL_CRATE);
        link(d);
        d.flow(d.host, d.remote).send(d.scene, new ItemStack(Items.COPPER_INGOT));
        scene.idle(55);
        scene.markAsFinished();
    }

    @PonderScene(groups = COVER_ENDER_FLUIDS, file = "ponder_gt_base")
    public static void enderFluids(SFTSceneBuilder scene, SceneBuildingUtil util) {
        scene.title("gt_cover_ender_fluids", "Linking tanks by channel");
        var d = new PonderCoverDemo(scene, util, COVER_ENDER_FLUIDS.representative());
        d.machine(GTMachines.STEEL_DRUM);
        d.install(
            "An ender fluid link connects the drum to a shared tank. Use separate channels for different fluids."
        );
        d.wide();
        d.machine(d.remote, GTMachines.BRONZE_DRUM);
        link(d);
        d.flow(d.host, d.remote).send(d.scene, new FluidStack(Fluids.WATER, 1000));
        scene.idle(55);
        scene.markAsFinished();
    }

    static void link(PonderCoverDemo d) {
        d.attach(d.host, d.item, IO.IN);
        d.attach(d.remote, d.item, IO.OUT);
        d.caption("Match the channel and access on both ends. IN feeds the channel and OUT draws from it.");
        d.highlight(d.host, PonderPalette.INPUT);
        d.scene.idle(40);
        d.highlight(d.remote, PonderPalette.OUTPUT);
    }
}
