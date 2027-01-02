package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.context.UseOnContext;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.concurrent.TimeUnit;

@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class TerminalBuildQueue {

    private static final long TICK_BUDGET = TimeUnit.MILLISECONDS.toNanos(4);
    private static final ArrayDeque<Job> JOBS = new ArrayDeque<>();

    private TerminalBuildQueue() {}

    private record Job(ServerPlayer player, TerminalBuilder builder) {}

    static void submit(
        ServerPlayer player, MultiblockControllerMachine controller, StructurePlan plan, UseOnContext context
    ) {
        for (var job : JOBS) {
            if (job.player == player || job.builder.targets(controller)) {
                return;
            }
        }
        JOBS.addLast(new Job(player, new TerminalBuilder(controller, plan, context)));
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        if (JOBS.isEmpty()) {
            return;
        }
        // Share the tick budget across all players. Resume with the next job if time runs out.
        long deadline = System.nanoTime() + TICK_BUDGET;
        for (int remaining = JOBS.size(); remaining > 0; remaining--) {
            var job = JOBS.removeFirst();
            if (!job.builder.advance(job.player, deadline)) {
                JOBS.addLast(job);
            }
            if (System.nanoTime() >= deadline) {
                break;
            }
        }
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
        JOBS.clear();
    }
}
