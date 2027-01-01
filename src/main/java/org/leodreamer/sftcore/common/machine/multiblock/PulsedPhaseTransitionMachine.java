package org.leodreamer.sftcore.common.machine.multiblock;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.pattern.RelativeBlockInfo;
import org.leodreamer.sftcore.common.block.PressureAnvilBlock;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalWorkableMachine;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.Predicates;
import com.gregtechceu.gtceu.api.multiblock.error.PatternStringError;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.value.sync.PanelSyncManager;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.VERTICAL_DIRECTION;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class PulsedPhaseTransitionMachine extends OpticalWorkableMachine {

    @RegisterLanguage("Anvil tier: %s")
    private static final String TIER = "gui.sftcore.phase_transition.anvil_tier";
    @TooltipEntry.Accent(TooltipEntry.SKY)
    @RegisterLanguage("Fit matching anvils with both tips facing the sample")
    public static final String PAIR = "sftcore.phase_transition.anvil_pair";
    @TooltipEntry.Accent(TooltipEntry.TEAL)
    @RegisterLanguage("For recipes without light, a pressure containment casing can replace the side optical input")
    public static final String OPTICAL = "sftcore.phase_transition.optical";

    @SyncToClient
    private int anvilTier;

    public PulsedPhaseTransitionMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    public static MultiPredicate anvil(RelativeDirection tip) {
        return Predicates.builder("PressureAnvil")
            .predicate(context -> {
                var state = context.state();
                if (
                    !(state.getBlock() instanceof PressureAnvilBlock) ||
                        state.getValue(VERTICAL_DIRECTION) != tip.getAbsoluteValue()
                ) {
                    return false;
                }
                // Only the upper die needs to compare the two blocks across the sample gap.
                return tip == RelativeDirection.UP ||
                    context.level().getBlockState(context.pos().below(2)).is(state.getBlock());
            })
            .errorFunction(context -> PatternStringError.of(Component.translatable(PAIR), context.pos()))
            .candidates(
                List.of(
                    new RelativeBlockInfo(BORON_NITRIDE_ANVIL.get(), tip),
                    new RelativeBlockInfo(DIAMOND_ANVIL.get(), tip),
                    new RelativeBlockInfo(LONSDALEITE_ANVIL.get(), tip)
                )
            )
            .toMultiPredicate();
    }

    public BlockPos samplePos() {
        return getBlockPos().relative(getFrontFacing(), -4).above(4);
    }

    @Override
    public void formStructure(String name) {
        super.formStructure(name);
        if (!isFormed() || isRemote()) {
            return;
        }
        var lower = getPatternState(name).getCache().get(samplePos().below().asLong());
        int tier = lower != null && lower.getBlockState().getBlock() instanceof PressureAnvilBlock anvil ?
            anvil.getTier() : 0;
        if (anvilTier != tier) {
            anvilTier = tier;
            getSyncDataHolder().markClientSyncFieldDirty("anvilTier");
        }
    }

    public int getAnvilTier() {
        return isFormed() ? anvilTier : 0;
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.addFirst(
            Text.dynamic(
                () -> Component.translatable(
                    TIER, Component.literal(Integer.toString(getAnvilTier())).withStyle(ChatFormatting.AQUA)
                ).withStyle(ChatFormatting.GRAY)
            ).asWidget().setEnabledIf(widget -> getAnvilTier() > 0)
        );
        return widgets;
    }
}
