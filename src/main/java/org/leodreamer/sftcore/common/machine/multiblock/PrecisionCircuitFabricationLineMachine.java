package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.block.BondingHeadBlock;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.ProcessMasterHatchMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class PrecisionCircuitFabricationLineMachine extends OpticalWorkableMachine {

    public static final String REQUIRED_TIER = "bondingHeadTier";
    public static final int MAX_LIGHT_BONUS = 128;

    @RegisterLanguage("All bonding heads must be of the same tier")
    private static final String MIXED = "machine.sftcore.circuit_fabrication.mixed_heads";
    @RegisterLanguage("Requires tier %s bonding heads")
    private static final String REQUIREMENT = "machine.sftcore.circuit_fabrication.requirement";
    @RegisterLanguage("Matching circuit master missing from the process master hatch")
    private static final String MISSING_MASTER = "machine.sftcore.circuit_fabrication.missing_master";
    @RegisterLanguage("Bonding heads: %s")
    private static final String HEADS = "gui.sftcore.circuit_fabrication.heads";
    @RegisterLanguage("Parallel limit: %s")
    private static final String LIMIT = "gui.sftcore.circuit_fabrication.limit";
    @RegisterLanguage("Light: %1$s Φ %2$s (+%3$s)")
    private static final String LIGHT = "gui.sftcore.circuit_fabrication.light";

    @SyncToClient
    private int headTier;

    public PrecisionCircuitFabricationLineMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (!isFormed() || isRemote()) {
            return;
        }
        var pattern = getPatternState(name);
        int tier = 0;
        for (var entry : pattern.getCache().long2ObjectEntrySet()) {
            if (entry.getValue().getBlockState().getBlock() instanceof BondingHeadBlock head) {
                if (tier != 0 && tier != head.getTier()) {
                    pattern.setError(
                        PatternStringError.of(Component.translatable(MIXED), BlockPos.of(entry.getLongKey()))
                    );
                    invalidateStructure(name);
                    return;
                }
                tier = head.getTier();
            }
        }
        if (headTier != tier) {
            headTier = tier;
            getSyncDataHolder().markClientSyncFieldDirty("headTier");
        }
        recipeLogic.markLastRecipeDirty();
    }

    public int getHeadTier() {
        return isFormed() ? headTier : 0;
    }

    private @Nullable OpticalPortMachine incidentLight() {
        var ports = getOpticalPorts();
        if (isRemote()) {
            ports.refresh(this);
        }
        var inputs = ports.getInputs();
        return inputs.isEmpty() || inputs.getFirst().getFlux() <= 0 ? null : inputs.getFirst();
    }

    private static int lightBonus(OpticalPortMachine port) {
        return (int) Math.min(MAX_LIGHT_BONUS, (long) port.getFlux() << port.getBand().ordinal());
    }

    public int getParallelLimit() {
        if (getHeadTier() == 0) {
            return 0;
        }
        var port = incidentLight();
        return (4 << headTier) + (port == null ? 0 : lightBonus(port));
    }

    public static Component requirement(GTRecipe recipe) {
        int tier = recipe.data.getInt(REQUIRED_TIER);
        return Component.translatable(REQUIREMENT, tier >= 1 && tier <= 3 ? FormattingUtil.toRomanNumeral(tier) : "?");
    }

    private boolean hasMaster(GTRecipe recipe) {
        var items = recipe.getInputContents(ItemRecipeCapability.CAP);
        if (items.isEmpty() || items.getFirst().chance() != 0) {
            return false;
        }
        var master = ItemRecipeCapability.CAP.of(items.getFirst().content());
        for (var part : getParts()) {
            if (part instanceof ProcessMasterHatchMachine hatch) {
                return hatch.contains(master);
            }
        }
        return false;
    }

    @Override
    public @Nullable GTRecipe doModifyRecipe(GTRecipe recipe) {
        int required = recipe.data.getInt(REQUIRED_TIER);
        if (required < 1 || getHeadTier() < required) {
            RecipeLogic.putFailureReason(this, recipe, requirement(recipe));
            return null;
        }
        if (!hasMaster(recipe)) {
            RecipeLogic.putFailureReason(this, recipe, Component.translatable(MISSING_MASTER));
            return null;
        }
        var modified = super.doModifyRecipe(recipe);
        if (modified != null) {
            modified.duration = Math.max(1, modified.duration >> (headTier - required));
        }
        return modified;
    }

    public static ModifierFunction parallel(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof PrecisionCircuitFabricationLineMachine line)) {
            return RecipeModifier.nullWrongType(PrecisionCircuitFabricationLineMachine.class, machine);
        }
        int parallels = ParallelLogic.getParallelAmount(line, recipe, line.getParallelLimit());
        if (parallels <= 0) {
            var reason = line.recipeLogic.getBestFailureReason();
            return reason == null ? ModifierFunction.NULL : ModifierFunction.cancel(reason);
        }
        if (parallels == 1) {
            return ModifierFunction.IDENTITY;
        }
        return ModifierFunction.builder()
            .modifyAllContents(ContentModifier.multiplier(parallels))
            .eutMultiplier(parallels)
            .parallels(parallels)
            .build();
    }

    public static ModifierFunction overclock(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof PrecisionCircuitFabricationLineMachine line)) {
            return RecipeModifier.nullWrongType(PrecisionCircuitFabricationLineMachine.class, machine);
        }
        var port = line.incidentLight();
        boolean perfect = line.getHeadTier() > recipe.data.getInt(REQUIRED_TIER) ||
            port != null && port.getBand().compareTo(OpticalBand.DUV) >= 0;
        return (perfect ? GTRecipeModifiers.OC_PERFECT : GTRecipeModifiers.OC_NON_PERFECT)
            .getModifier(machine, recipe);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.addFirst(Text.dynamic(() -> {
            var port = incidentLight();
            return port == null ? Component.empty() :
                Component.translatable(LIGHT, port.getFlux(), port.getBand().label(), lightBonus(port))
                    .withStyle(ChatFormatting.GRAY);
        }).asWidget().setEnabledIf(widget -> isFormed() && incidentLight() != null));
        widgets.addFirst(
            Text.dynamic(
                () -> Component.translatable(
                    LIMIT,
                    Component.literal(Integer.toString(getParallelLimit())).withStyle(ChatFormatting.GREEN)
                ).withStyle(ChatFormatting.GRAY)
            ).asWidget().setEnabledIf(widget -> isFormed())
        );
        widgets.addFirst(
            Text.dynamic(
                () -> Component.translatable(
                    HEADS,
                    Component.literal(FormattingUtil.toRomanNumeral(getHeadTier())).withStyle(ChatFormatting.AQUA)
                ).withStyle(ChatFormatting.GRAY)
            ).asWidget().setEnabledIf(widget -> getHeadTier() > 0)
        );
        return widgets;
    }
}
