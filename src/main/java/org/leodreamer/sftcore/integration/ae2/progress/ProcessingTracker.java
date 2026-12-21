package org.leodreamer.sftcore.integration.ae2.progress;

import org.leodreamer.sftcore.mixin.gregtech.machine.PartControllerPositions;
import org.leodreamer.sftcore.mixin.gregtech.machine.PatternBufferProxies;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferProxyPartMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEKey;
import appeng.menu.me.common.IncrementalUpdateHelper;
import com.google.common.collect.LinkedHashMultimap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class ProcessingTracker {

    public interface Cpu {

        ProcessingTracker sftcore$tracker();
    }

    public interface Provider {

        @Nullable
        MetaMachine sftcore$deliveryTarget();
    }

    // Keep coordinates, not live block entities, for the lifetime of the outstanding outputs.
    private final LinkedHashMultimap<AEKey, GlobalPos> targets = LinkedHashMultimap.create();

    public void dispatched(ICraftingProvider provider, IPatternDetails pattern) {
        var target = switch (provider) {
            case Provider source -> source.sftcore$deliveryTarget();
            case MetaMachine machine -> machine;
            default -> null;
        };
        if (target == null) {
            return;
        }
        var level = target.getLevel();
        if (level == null) {
            return;
        }
        observe(level, target, pattern);
        if (target instanceof MEPatternBufferPartMachine buffer) {
            // GT's resolving getters may load chunks. Only follow links that are already loaded.
            for (var pos : ((PatternBufferProxies) buffer).sftcore$proxyPositions()) {
                if (
                    level.hasChunkAt(pos) &&
                        MetaMachine.getMachine(level, pos) instanceof MEPatternBufferProxyPartMachine proxy
                ) {
                    observe(level, proxy, pattern);
                }
            }
        }
    }

    private void observe(Level level, MetaMachine machine, IPatternDetails pattern) {
        if (machine instanceof MultiblockPartMachine part) {
            for (var pos : ((PartControllerPositions) part).sftcore$controllerPositions()) {
                record(level, pos, pattern);
            }
        } else if (machine instanceof IRecipeLogicMachine) {
            record(level, machine.getBlockPos(), pattern);
        }
    }

    private void record(Level level, BlockPos pos, IPatternDetails pattern) {
        var target = GlobalPos.of(level.dimension(), pos);
        for (var output : pattern.getOutputs()) {
            targets.put(output.what(), target);
        }
    }

    public void completed(AEKey key) {
        targets.removeAll(key);
    }

    public void clear() {
        targets.clear();
    }

    public ProcessingStatus status(MinecraftServer server, IncrementalUpdateHelper entries) {
        if (targets.isEmpty()) {
            return ProcessingStatus.EMPTY;
        }
        var result = new HashMap<Long, List<ProcessingStatus.Cycle>>();
        for (var delivery : targets.entries()) {
            var output = delivery.getKey();
            var serial = entries.getSerial(output);
            if (serial == null) {
                continue;
            }
            var target = delivery.getValue();
            var level = server.getLevel(target.dimension());
            if (level == null || !level.hasChunkAt(target.pos())) {
                continue;
            }
            var machine = MetaMachine.getMachine(level, target.pos());
            if (machine instanceof IRecipeLogicMachine processing) {
                var cycle = MachineCycle.read(processing, output);
                if (cycle != null) {
                    result.computeIfAbsent(serial, ignored -> new ArrayList<>()).add(cycle);
                }
            }
        }
        return result.isEmpty() ? ProcessingStatus.EMPTY : new ProcessingStatus(result);
    }
}
