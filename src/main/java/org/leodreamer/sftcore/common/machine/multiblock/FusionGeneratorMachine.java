package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.expandable.ExpandableMultiblockMachine;
import org.leodreamer.sftcore.common.machine.trait.SFTRecipeLogic;

import com.gregtechceu.gtceu.api.block.ICoilType;
import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.multiblock.error.CoilMatchingError;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.block.CoilBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class FusionGeneratorMachine extends ExpandableMultiblockMachine {

    public static final int SPACING = 5;
    private static final int DISCONNECTED = -1;

    @RegisterLanguage("No matching Large Fusion Reactor")
    private static final String MISSING = "gui.sftcore.fusion_generator.missing";
    @RegisterLanguage("Large Fusion Reactor not formed")
    private static final String UNFORMED = "gui.sftcore.fusion_generator.unformed";
    @RegisterLanguage("Generator tier %1$s exceeds reactor tier %2$s")
    private static final String OVER_TIER = "gui.sftcore.fusion_generator.over_tier";
    @RegisterLanguage("Connected to reactor tier %s")
    private static final String CONNECTED = "gui.sftcore.fusion_generator.connected";

    public FusionGeneratorMachine(BlockEntityCreationInfo info) {
        super(info, new GeneratorLogic());
    }

    @Override
    protected @Nullable CoilMatchingError validateExpansions(PatternState state) {
        // Check the full layout here so a mixed extension cannot silently fall back a tier.
        var counts = new Reference2IntOpenHashMap<ICoilType>();
        for (var info : state.getCache().values()) {
            if (info.getBlockState().getBlock() instanceof CoilBlock coil) {
                counts.addTo(coil.coilType, 1);
            }
        }
        if (counts.size() <= 1) {
            return null;
        }
        // Highlight a misplaced coil even if it was the first one in the cache.
        var expected = Collections.max(counts.keySet(), Comparator.comparingInt(counts::getInt));
        for (var entry : Long2ObjectMaps.fastIterable(state.getCache())) {
            if (entry.getValue().getBlockState().getBlock() instanceof CoilBlock coil && coil.coilType != expected) {
                return new CoilMatchingError(BlockPos.of(entry.getLongKey()), expected, coil.coilType);
            }
        }
        return null;
    }

    // Both controllers face the same way. Never load a chunk just to check the interlock.
    private int reactorTier() {
        if (!(getLevel() instanceof ServerLevel level)) {
            return DISCONNECTED;
        }
        var front = getFrontFacing();
        var pos = getBlockPos().relative(front.getOpposite(), SPACING).above();
        if (
            !level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof LargeFusionReactorMachine reactor) ||
                reactor.isRemoved() || reactor.getFrontFacing() != front
        ) {
            return DISCONNECTED;
        }
        return reactor.getDefaultPatternState().hasErrors() ? 0 : reactor.getExpansionTier();
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && getExpansionTier() > 0 && reactorTier() >= getExpansionTier();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        return isRecipeLogicAvailable() && super.beforeWorking(recipe);
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        var tier = new IntSyncValue(this::reactorTier);
        syncManager.syncValue("fusionReactorTier", tier);
        widgets.addFirst(
            Text.dynamic(() -> connection(tier.getIntValue())).asWidget()
                .setEnabledIf(widget -> getExpansionTier() > 0)
        );
        return widgets;
    }

    private Component connection(int tier) {
        if (tier == DISCONNECTED) {
            return Component.translatable(MISSING).withStyle(ChatFormatting.RED);
        }
        if (tier == 0) {
            return Component.translatable(UNFORMED).withStyle(ChatFormatting.RED);
        }
        if (tier < getExpansionTier()) {
            return Component.translatable(OVER_TIER, getExpansionTier(), tier).withStyle(ChatFormatting.RED);
        }
        return Component.translatable(CONNECTED, tier).withStyle(ChatFormatting.GREEN);
    }

    private static final class GeneratorLogic extends SFTRecipeLogic {

        @Override
        public void updateTickSubscription() {
            // An upgrade can break the interlock and unsubscribe us before the next tick.
            if (isWorking() && !getRLMachine().isRecipeLogicAvailable()) {
                setStatus(Status.WAITING);
                return;
            }
            super.updateTickSubscription();
        }

        @Override
        public void serverTick() {
            // GTM checks availability when subscribing, not before committing each tick's output.
            if (getRLMachine().isRecipeLogicAvailable()) {
                super.serverTick();
            } else {
                updateTickSubscription();
            }
        }
    }
}
