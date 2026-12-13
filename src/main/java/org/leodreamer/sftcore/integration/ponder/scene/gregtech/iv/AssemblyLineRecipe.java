package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.part.DataAccessHatchMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.ItemStack;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.GenericStack;
import brachy.modularui.drawable.progress.ProgressDrawable;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.value.DoubleValue;
import brachy.modularui.widgets.FluidDisplayWidget;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.ProgressWidget;
import net.createmod.ponder.api.level.PonderLevel;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv.AssemblyLineScenes.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
record AssemblyLineRecipe(List<ItemStack> items, List<FluidStack> fluids, ItemStack result, ItemStack research) {

    private static final PonderGTRecipePanel MOTOR = new PonderGTRecipePanel(
        GTRecipeTypes.ASSEMBLY_LINE_RECIPES, GTCEu.id("electric_motor_luv")
    );

    static @Nullable AssemblyLineRecipe read(PonderLevel level) {
        var recipe = MOTOR.recipe(level);
        if (recipe == null) {
            return null;
        }
        var items = recipe.getInputContents(ItemRecipeCapability.CAP).stream().map(PonderGTRecipePanel::item).toList();
        var fluids = recipe.getInputContents(FluidRecipeCapability.CAP).stream().map(PonderGTRecipePanel::fluid)
            .toList();
        var outputs = recipe.getOutputContents(ItemRecipeCapability.CAP);
        if (
            items.size() > 16 || fluids.size() > 4 || outputs.isEmpty() ||
                items.stream().anyMatch(ItemStack::isEmpty) ||
                fluids.stream().anyMatch(FluidStack::isEmpty)
        ) {
            return null;
        }
        return new AssemblyLineRecipe(
            items, fluids, PonderGTRecipePanel.item(outputs.getFirst()), PonderGTRecipePanel.research(recipe)
        );
    }

    // The Assembly Line has a custom JEI layout. Keep fluids and research outside the 4x4 item grid.
    static @Nullable ModularPanel<?> panel(PonderLevel level, IntSupplier tick) {
        var recipe = read(level);
        if (recipe == null) {
            return null;
        }
        var panel = new ModularPanel<>("ponder_assembly_line").size(160, 88).background(GTGuiTextures.BACKGROUND);
        var progress = new DoubleValue.Dynamic(() -> Math.min(1, tick.getAsInt() / 80.0), null);
        panel.child(
            new ProgressWidget().size(54, 72).pos(80, 8)
                .texture(GTGuiTextures.PROGRESS_BAR_ASSEMBLY_LINE, ProgressDrawable.Direction.RIGHT).value(progress)
        );
        for (int i = 0; i < 16; i++) {
            var stack = i < recipe.items.size() ? recipe.items.get(i) : ItemStack.EMPTY;
            panel.child(
                new ItemDisplayWidget().item(stack).displayAmount(true).background(GTGuiTextures.SLOT)
                    .pos(8 + 18 * (i % 4), 8 + 18 * (i / 4))
            );
        }
        for (int i = 0; i < 4; i++) {
            var fluid = i < recipe.fluids.size() ? recipe.fluids.get(i) : FluidStack.EMPTY;
            panel.child(
                new FluidDisplayWidget().value(fluid).displayAmount(true).background(GTGuiTextures.FLUID_SLOT)
                    .pos(98, 8 + 18 * i)
            );
        }
        panel.child(new ItemDisplayWidget().item(recipe.result).background(GTGuiTextures.SLOT).pos(134, 8));
        panel.child(
            new ProgressWidget().size(10, 18).pos(138, 26)
                .texture(GTGuiTextures.PROGRESS_BAR_ASSEMBLY_LINE_ARROW, ProgressDrawable.Direction.UP).value(progress)
        );
        panel.child(new ItemDisplayWidget().item(recipe.research).background(GTGuiTextures.SLOT).pos(134, 44));
        return panel;
    }

    void installResearch(PonderLevel level) {
        if (level.getBlockEntity(DATA) instanceof DataAccessHatchMachine hatch) {
            hatch.importItems.setStackInSlot(0, research.copy());
        }
    }

    ItemStack encode() {
        var inputs = new ArrayList<GenericStack>();
        items.forEach(item -> inputs.add(GenericStack.fromItemStack(item)));
        fluids.forEach(fluid -> inputs.add(GenericStack.fromFluidStack(fluid)));
        return PatternDetailsHelper.encodeProcessingPattern(inputs, List.of(GenericStack.fromItemStack(result)));
    }

    void load(PonderLevel level, boolean swapFirstPair) {
        for (int i = 0; i < items.size(); i++) {
            int slot = swapFirstPair && i < 2 && items.size() >= 2 ? 1 - i : i;
            insertItem(level, i, slot);
        }
        for (int i = 0; i < fluids.size(); i++) {
            insertFluid(level, i);
        }
    }

    void insertItem(PonderLevel level, int index, int slot) {
        if (slot < items.size() && level.getBlockEntity(ITEM.above(index)) instanceof ItemBusPartMachine bus) {
            bus.getInventory().setStackInSlot(0, items.get(slot).copy());
        }
    }

    void insertFluid(PonderLevel level, int index) {
        if (index < fluids.size() && level.getBlockEntity(FLUID.above(index)) instanceof FluidHatchPartMachine hatch) {
            hatch.tank.setFluidInTank(0, fluids.get(index).copy());
        }
    }

    void consume(PonderLevel level) {
        for (int i = 0; i < items.size(); i++) {
            if (level.getBlockEntity(ITEM.above(i)) instanceof ItemBusPartMachine bus) {
                bus.getInventory().setStackInSlot(0, ItemStack.EMPTY);
            }
        }
        for (int i = 0; i < fluids.size(); i++) {
            if (level.getBlockEntity(FLUID.above(i)) instanceof FluidHatchPartMachine hatch) {
                hatch.tank.setFluidInTank(0, FluidStack.EMPTY);
            }
        }
    }
}
