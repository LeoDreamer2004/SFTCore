package org.leodreamer.sftcore.integration.jei.multiblock;

import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.modular.ModularLink.Port;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.api.multiblock.util.PatternOrientation;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTChemicalMachines.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.PHOTOCHEMICAL_REACTION_MODULE;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines.*;

/** One optional attachment per page. Only the core is context, never another required module. */
record DockingPreview(Block port, List<MultiblockMachineDefinition> machines) {

    private static final DockingPreview CHEMICAL = new DockingPreview(
        CHEMICAL_DOCKING_PORT.get(), List.of(
            CHEMICAL_CONTROL_CORE.get(), CHEMICAL_JUNCTION_MODULE.get(), CHEMICAL_RESEARCH_MODULE.get(),
            MOLECULAR_COUPLING_MODULE.get(), MOLECULAR_CLEAVAGE_MODULE.get(), GROUP_SUBSTITUTION_MODULE.get(),
            MOLECULAR_CYCLIZATION_MODULE.get(), POLYMERIZATION_MODULE.get(), PHOTOCHEMICAL_REACTION_MODULE.get(),
            INTEGRATED_CHEMICAL_MODULE.get(), AUTOMATED_CATALYST_MODULE.get()
        )
    );

    private static final DockingPreview UPLINK = new DockingPreview(
        MLI_FOIL.get(),
        Stream.concat(Stream.of(COHERENT_UPLINK), GATE_MODULES.stream()).map(entry -> entry.get()).toList()
    );

    private static final List<DockingPreview> NETWORKS = List.of(
        CHEMICAL, UPLINK,
        new DockingPreview(
            ORBITAL_DOCKING_PORT.get(), List.of(
                STATION_CORE.get(), TRUSS_NODE.get(), TRUSS_CROSSING.get(), ORBITAL_CORRIDOR.get(),
                ORBITAL_RECEIVER.get(), INDUSTRIAL_HABITAT.get(), ORBITAL_CAPTURE_RING.get(), MICROGRAVITY_LAB.get(),
                SOLAR_WIND_SAIL.get(), RADIATOR_WING.get()
            )
        ),
        new DockingPreview(
            OUTPOST_DOCKING_PORT.get(), List.of(
                OUTPOST_CORE.get(), OUTPOST_JUNCTION.get(), OUTPOST_CROSSING.get(), OUTPOST_CORRIDOR.get(),
                SHIELDED_HABITAT.get(), FLUX_RESERVOIR.get(), PLUME_LAUNCHER.get(), SOLAR_FURNACE.get(),
                MANTLE_EXTRACTOR.get(), MASS_DRIVER.get(), STELLAR_PUMP.get()
            )
        )
    );

    @Nullable
    static DockingPreview find(MultiblockMachineDefinition machine) {
        for (var network : NETWORKS) {
            if (network.machines.contains(machine)) {
                return network;
            }
        }
        return null;
    }

    StructureIndex build(int index) {
        var core = layout(Objects.requireNonNull(StructurePlan.create(machines.getFirst())));
        if (index == 0) {
            return core.index(Map.of());
        }

        var plan = Objects.requireNonNull(StructurePlan.create(machines.get(index)));
        if (this == UPLINK) {
            return gatePreview(core, layout(plan.facing(core.plan.front)));
        }
        var preferred = core.plan.orientation.absolute(RelativeDirection.LEFT);
        core.ports.sort(Comparator.comparing(socket -> socket.side() != preferred));
        var module = layout(plan.definition.getRotationState().test(preferred) ? plan.facing(preferred) : plan);
        var rotations = rotations(module.plan);
        for (var socket : core.ports) {
            for (var rotation : rotations) {
                // Test the normals first. Incompatible orientations never need a populated GTM schema.
                var facing = rotation.transformDirection(socket.side().getOpposite(), module.plan.orientation);
                if (module.ports.stream().noneMatch(inlet -> inlet.side() == facing)) {
                    continue;
                }
                var candidate = rotation.equals(module.plan.orientation) ? module : layout(plan.oriented(rotation));
                var result = candidate.attach(socket, core.blocks);
                if (result != null) {
                    return result;
                }
            }
        }
        // The core is only a reference and must never enter an attachment's material order.
        return module.index(Map.of());
    }

    private StructureIndex gatePreview(Layout core, Layout gate) {
        // Only show the bay around the nearest socket. The full array would hide the gate behind its roof.
        var controller = core.plan.controllerPos();
        var socket = core.blocks.entrySet().stream().filter(entry -> entry.getValue().getBlockState().is(port))
            .map(entry -> entry.getKey().above())
            .filter(pos -> Character.valueOf('B').equals(core.plan.symbolAt(pos)))
            .min(Comparator.comparingDouble(controller::distSqr)).orElse(null);
        if (socket == null) {
            return gate.index(Map.of());
        }
        var offset = gate.plan.controllerPos().subtract(socket);
        var frame = BoundingBox.encapsulatingPositions(gate.blocks.keySet()).orElseThrow().inflatedBy(1);
        var context = new HashMap<BlockPos, BlockInfo>();
        core.blocks.forEach((pos, info) -> {
            var local = pos.offset(offset);
            if (local.getY() < frame.maxY() && frame.isInside(local) && !gate.blocks.containsKey(local)) {
                context.put(local, info);
            }
        });
        return gate.index(context);
    }

    private record Layout(StructurePlan plan, Map<BlockPos, BlockInfo> blocks, List<Port> ports) {

        StructureIndex index(Map<BlockPos, BlockInfo> context) {
            return new StructureIndex(plan, blocks, context);
        }

        @Nullable
        StructureIndex attach(Port socket, Map<BlockPos, BlockInfo> base) {
            for (var inlet : ports) {
                if (inlet.side() != socket.side().getOpposite()) {
                    continue;
                }
                var offset = inlet.target().subtract(socket.center());
                if (base.keySet().stream().anyMatch(pos -> blocks.containsKey(pos.offset(offset)))) {
                    continue;
                }
                var context = new HashMap<BlockPos, BlockInfo>(base.size());
                base.forEach((pos, block) -> context.put(pos.offset(offset), block));
                return index(context);
            }
            return null;
        }
    }

    private static List<PatternOrientation> rotations(StructurePlan plan) {
        var result = new ArrayList<PatternOrientation>();
        result.add(plan.orientation);
        for (var front : Direction.values()) {
            if (front != plan.front && plan.definition.getRotationState().test(front)) {
                result.add(new PatternOrientation(front, Direction.UP, false));
            }
        }
        if (plan.definition.isAllowExtendedFacing()) {
            for (var upright : List.copyOf(result)) {
                for (var up : Direction.values()) {
                    if (up.getAxis() != upright.front().getAxis() && up != upright.upwards()) {
                        result.add(new PatternOrientation(upright.front(), up, false));
                    }
                }
            }
        }
        return result;
    }

    private Layout layout(StructurePlan plan) {
        var blocks = plan.populate().getStructureBlocks();
        var ports = new ArrayList<Port>();
        for (var entry : blocks.entrySet()) {
            var state = entry.getValue().getBlockState();
            if (this == UPLINK || !state.is(port)) {
                continue;
            }
            var socket = ModularLink.resolvePort(entry.getKey(), state, plan.orientation, blocks::containsKey);
            if (socket != null) {
                ports.add(socket);
                var aligned = socket.aligned(state);
                if (aligned != state) {
                    entry.setValue(entry.getValue().withBlockState(aligned));
                }
            }
        }
        return new Layout(plan, blocks, ports);
    }
}
