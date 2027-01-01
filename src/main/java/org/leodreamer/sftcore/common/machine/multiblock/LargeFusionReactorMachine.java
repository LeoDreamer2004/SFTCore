package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.FusionReactorMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.LongSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import lombok.Getter;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LuV;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class LargeFusionReactorMachine extends ExpandableMultiblockMachine {

    private static final String START_ENERGY = "eu_to_start";

    @RegisterLanguage("Fusion module tier too low")
    private static final String INSUFFICIENT_MODULE = "gui.sftcore.fusion.insufficient_module";

    @RegisterLanguage("Heat: %s EU")
    private static final String HEAT = "gui.sftcore.fusion.heat";

    @RegisterLanguage("Ignition: %1$s / %2$s EU")
    private static final String IGNITION = "gui.sftcore.fusion.ignition";

    public enum DisplayPhase {
        IDLE,
        HEAT,
        RUN,
        END
    }

    @Getter
    @SyncToClient
    private DisplayPhase displayPhase = DisplayPhase.IDLE;
    @Getter
    @SyncToClient
    private int displayPercent;
    private long ignitionTarget;
    private int completionTicks;

    @SaveField
    private long heat;
    @SaveField
    private long charge;
    private long capacity;
    @Nullable
    private TickableSubscription cooling;

    public LargeFusionReactorMachine(BlockEntityCreationInfo info) {
        super(info, new FusionLogic());
    }

    /** Check the original recipe before hatch parallels and overclocks change its power. */
    public static ModifierFunction checkFusion(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof LargeFusionReactorMachine reactor)) {
            return RecipeModifier.nullWrongType(LargeFusionReactorMachine.class, machine);
        }
        long start = recipe.data.getLong(START_ENERGY);
        if (
            start <= 0 || start > reactor.capacity ||
                RecipeHelper.getPreOCRecipeEuTier(recipe) > LuV + reactor.getExpansionTier() - 1
        ) {
            return ModifierFunction.cancel(Component.translatable(INSUFFICIENT_MODULE));
        }
        return ModifierFunction.IDENTITY;
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        if (recipe == null || energyContainer == null) {
            return false;
        }
        long start = recipe.data.getLong(START_ENERGY);
        if (start <= 0 || start > capacity) {
            return false;
        }
        // Only draw ignition power after the inputs and output space have matched.
        long missing = start - heat - charge;
        if (missing > 0) {
            charge += energyContainer.removeEnergy(missing);
            if (heat + charge < start) {
                ignitionTarget = start;
                RecipeLogic.putFailureReason(
                    this, recipe, Component.translatable("gui.gtceu.recipe_modifier.insufficient_eu_to_start_fusion")
                );
                return false;
            }
        }
        if (!super.beforeWorking(recipe)) {
            return false;
        }
        if (start > heat) {
            charge -= start - heat;
            heat = start;
            cooling = subscribeServerTick(cooling, this::coolDown);
        }
        return true;
    }

    private void coolDown() {
        if (completionTicks > 0 && --completionTicks == 0) {
            updateDisplay();
        }
        if (!recipeLogic.isActive()) {
            heat = Math.max(0, heat - 10_000);
        }
        if (heat == 0 || !isFormed()) {
            unsubscribe(cooling);
            cooling = null;
        }
    }

    @Override
    protected void onExpansionTierChanged(int tier) {
        if (!(getLevel() instanceof ServerLevel)) {
            return;
        }
        // A complete module provides the capacity of a fully equipped GTM ring, regardless of hatch count.
        capacity = tier == 0 ? 0 : FusionReactorMachine.calculateEnergyStorageFactor(LuV + tier - 1, 16);
        heat = Math.min(heat, capacity);
        charge = Math.min(charge, capacity - heat);
        if (heat > 0) {
            cooling = subscribeServerTick(cooling, this::coolDown);
        }
        ignitionTarget = 0;
        completionTicks = 0;
        if (tier == 0) {
            setDisplay(DisplayPhase.IDLE, 0);
        } else {
            updateDisplay();
        }
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var thermal = new LongSyncValue(() -> heat);
        var stored = new LongSyncValue(() -> charge);
        var maximum = new LongSyncValue(() -> capacity);
        syncManager.syncValue("fusionHeat", thermal);
        syncManager.syncValue("fusionCharge", stored);
        syncManager.syncValue("fusionCapacity", maximum);
        widgets.add(
            Text.dynamic(() -> Component.translatable(HEAT, energy(thermal)))
                .asWidget().setEnabledIf(widget -> maximum.getValue() > 0)
        );
        widgets.add(
            Text.dynamic(() -> Component.translatable(IGNITION, energy(stored), energy(maximum)))
                .asWidget().setEnabledIf(widget -> maximum.getValue() > 0)
        );
        return widgets;
    }

    private static Component energy(LongSyncValue value) {
        return Component.literal(FormattingUtil.formatNumbers(value.getValue())).withStyle(ChatFormatting.GOLD);
    }

    private void updateDisplay() {
        int duration = recipeLogic.getMaxProgress();
        if (recipeLogic.isActive() && duration > 0) {
            if (completionTicks > 0 && recipeLogic.getProgress() == 0) {
                return;
            }
            setDisplay(DisplayPhase.RUN, (int) (100L * recipeLogic.getProgress() / duration));
        } else if (ignitionTarget > 0) {
            setDisplay(DisplayPhase.HEAT, (int) Math.min(100, (heat + charge) * 100 / ignitionTarget));
        } else if (completionTicks == 0) {
            setDisplay(DisplayPhase.IDLE, 0);
        }
    }

    private void setDisplay(DisplayPhase phase, int percent) {
        if (displayPhase != phase) {
            displayPhase = phase;
            getSyncDataHolder().markClientSyncFieldDirty("displayPhase");
        }
        if (displayPercent != percent) {
            displayPercent = percent;
            getSyncDataHolder().markClientSyncFieldDirty("displayPercent");
        }
    }

    private static final class FusionLogic extends SFTRecipeLogic {

        @Override
        public void serverTick() {
            var reactor = (LargeFusionReactorMachine) getMachine();
            // Only beforeWorking can nominate an ignition target for this search.
            reactor.ignitionTarget = 0;
            super.serverTick();
            reactor.updateDisplay();
        }

        @Override
        public void onRecipeFinish() {
            super.onRecipeFinish();
            // GTM may already have started another batch and reset progress to zero.
            var reactor = (LargeFusionReactorMachine) getMachine();
            reactor.completionTicks = 10;
            reactor.setDisplay(DisplayPhase.END, 100);
        }
    }
}
