package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines;
import org.leodreamer.sftcore.common.dimension.space.OrbitPlatform;
import org.leodreamer.sftcore.common.dimension.space.SpaceLanding;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.NotifiableItemStackHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** One server-side launch transaction. A blocked build, cancelled mount or failed release restores both sides. */
@DataGenScanned
final class CoreDeployment implements AutoCloseable {

    @RegisterLanguage("Missing: %s × %s")
    private static final String MISSING = "gui.sftcore.launch.missing";
    @RegisterLanguage("No clear site for the core")
    private static final String NO_SITE = "gui.sftcore.launch.site";
    @RegisterLanguage("Core deployment failed")
    private static final String FAILED = "gui.sftcore.launch.deployment_failed";

    private record Withdrawal(NotifiableItemStackHandler bus, int slot, ItemStack stack) {}

    private final LaunchComplexMachine pad;
    private final List<Withdrawal> cargo = new ArrayList<>();
    private final List<BlockSnapshot> placed = new ArrayList<>();

    CoreDeployment(LaunchComplexMachine pad) {
        this.pad = pad;
    }

    @Nullable
    Component deploy(ServerPlayer pilot, ServerLevel target) {
        if (SpaceRoutes.teamLanding(pilot, target) != null) {
            return null;
        }
        boolean orbit = target.dimension() == SFTDimensions.LOW_EARTH_ORBIT;
        var machine = orbit ? SFTSpaceMachines.STATION_CORE : SFTSpaceMachines.OUTPOST_CORE;
        var plan = Objects.requireNonNull(StructurePlan.create(machine.get())).facing(Direction.SOUTH);
        var blocks = new LinkedHashMap<BlockPos, BlockState>();
        var needs = new LinkedHashMap<Item, Integer>();
        plan.populate().getStructureBlocks().forEach((pos, info) -> {
            var state = info.getBlockState();
            blocks.put(pos, state);
            needs.merge(state.getBlock().asItem(), 1, Integer::sum);
        });
        var control = plan.controllerPos();
        var bounds = BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow();
        var missing = load(needs);
        if (missing != null) {
            return missing;
        }
        var offset = findSite(pilot, target, bounds, orbit);
        if (offset == null) {
            return Component.translatable(NO_SITE);
        }
        // Place the controller last so a partial structure cannot announce itself on the team network.
        var controller = blocks.remove(control);
        for (var entry : blocks.entrySet()) {
            if (!place(target, entry.getKey().offset(offset), entry.getValue())) {
                return Component.translatable(FAILED);
            }
        }
        var pos = control.offset(offset);
        if (!place(target, pos, controller) || !(target.getBlockEntity(pos) instanceof ModularCoreMachine core)) {
            return Component.translatable(FAILED);
        }
        core.setOwnerUUID(pilot.getUUID());
        core.setFrontFacing(Direction.SOUTH);
        if (EventHooks.onMultiBlockPlace(pilot, placed, Direction.UP)) {
            return Component.translatable(FAILED);
        }
        core.checkAndFormStructure();
        if (!core.isFormed() || SpaceRoutes.teamLanding(pilot, target) == null) {
            return Component.translatable(FAILED);
        }
        return null;
    }

    @Nullable
    private Component load(Map<Item, Integer> needs) {
        for (var handler : pad.getCapabilitiesFlat(IO.IN, ItemRecipeCapability.CAP)) {
            if (
                !(handler instanceof NotifiableItemStackHandler bus) || bus.handlerIO != IO.IN ||
                    !bus.shouldSearchContent()
            ) {
                continue;
            }
            for (int slot = 0; slot < bus.getSlots(); slot++) {
                var stack = bus.getStackInSlot(slot);
                var item = stack.getItem();
                int required = needs.getOrDefault(item, 0);
                if (required == 0) {
                    continue;
                }
                var taken = bus.extractItemInternal(slot, required, false);
                if (taken.isEmpty()) {
                    continue;
                }
                cargo.add(new Withdrawal(bus, slot, taken));
                if (!taken.is(item) || taken.getCount() > required) {
                    return Component.translatable(FAILED);
                }
                if (taken.getCount() == required) {
                    needs.remove(item);
                } else {
                    needs.put(item, required - taken.getCount());
                }
            }
        }
        if (needs.isEmpty()) {
            return null;
        }
        var shortage = Component.empty();
        needs.forEach((item, count) -> {
            if (!shortage.getSiblings().isEmpty()) {
                shortage.append("\n");
            }
            shortage.append(Component.translatable(MISSING, item.getDescription(), count));
        });
        return shortage;
    }

    /** Keep the public pad free, and keep planetary deployments on Mercury's twilight meridian. */
    @Nullable
    private static BlockPos findSite(ServerPlayer pilot, ServerLevel level, BoundingBox box, boolean orbit) {
        var anchor = SpaceLanding.ANCHOR;
        int half = box.getZSpan() / 2;
        var center = box.getCenter().atY(box.minY());
        for (int index = 0; index < 8; index++) {
            int dz = OrbitPlatform.RADIUS + 1 + half + (index / 2) * (box.getZSpan() + 8);
            var base = anchor.offset(0, 0, index % 2 == 0 ? dz : -dz);
            var offset = base.subtract(center);
            int floor = anchor.getY();
            if (!orbit) {
                for (int x = box.minX(); x <= box.maxX(); x++) {
                    for (int z = box.minZ(); z <= box.maxZ(); z++) {
                        floor = Math.max(
                            floor, level.getHeight(Heightmap.Types.WORLD_SURFACE, x + offset.getX(), z + offset.getZ())
                        );
                    }
                }
                if (floor > anchor.getY() + 6) {
                    continue;
                }
                offset = offset.atY(floor - box.minY());
            }
            var site = box.moved(offset.getX(), offset.getY(), offset.getZ());
            if (clear(pilot, level, site)) {
                return offset;
            }
        }
        return null;
    }

    private static boolean clear(ServerPlayer pilot, ServerLevel level, BoundingBox site) {
        for (
            var pos : BlockPos
                .betweenClosed(site.minX(), site.minY(), site.minZ(), site.maxX(), site.maxY(), site.maxZ())
        ) {
            if (!level.isInWorldBounds(pos) || !level.mayInteract(pilot, pos) || !level.isEmptyBlock(pos)) {
                return false;
            }
        }
        return level.getEntities(null, AABB.of(site)).isEmpty();
    }

    private boolean place(ServerLevel level, BlockPos pos, BlockState state) {
        if (!level.isEmptyBlock(pos)) {
            return false;
        }
        placed.add(BlockSnapshot.create(level.dimension(), level, pos));
        return level.setBlock(pos, state, Block.UPDATE_ALL);
    }

    void commit() {
        placed.clear();
        cargo.clear();
    }

    @Override
    public void close() {
        for (var snapshot : placed.reversed()) {
            snapshot.restore(Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
        for (var withdrawal : cargo.reversed()) {
            CargoTransfer.restore(pad, withdrawal.bus(), withdrawal.slot(), withdrawal.stack());
        }
    }
}
