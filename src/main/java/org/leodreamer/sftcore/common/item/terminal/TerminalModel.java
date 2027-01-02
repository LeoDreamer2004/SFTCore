package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.pattern.StructurePlan;
import org.leodreamer.sftcore.client.renderer.structure.PreviewCache;
import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.common.item.behavior.TerminalBehavior.ControllerInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import it.unimi.dsi.fastutil.longs.Long2ReferenceMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.CompletableFuture;

final class TerminalModel implements PreviewScene.Source {

    record Material(Block block, int count) {}

    private record Slice(List<BlockPos> positions, BoundingBox bounds, Map<Block, List<BlockPos>> byBlock)
        implements PreviewScene.View {

        @Override
        public List<BlockPos> positions(Block block) {
            return byBlock.getOrDefault(block, List.of());
        }
    }

    private record Key(
        MultiblockMachineDefinition machine, Direction front, Direction up, boolean flipped,
        List<Integer> dimensions, Map<String, Integer> tiers, Block port
    ) {}

    private record Layout(
        Long2ReferenceMap<BlockState> states, Slice whole, List<Material> materials, List<ModularLink.Port> ports
    ) {}

    private static final PreviewCache<Key, Layout> LAYOUTS = new PreviewCache<>(
        12, layout -> 2048L + 96L * layout.states.size()
    );

    private final TerminalSession session;
    @Nullable
    private TerminalSettings settings;
    @Nullable
    private CompletableFuture<Layout> pending;
    private Layout layout;
    private Slice view;
    private Block dockingPort = Blocks.AIR;
    private int layer;
    BoundingBox bounds;
    List<Material> materials = List.of();
    List<ModularLink.Port> ports = List.of();

    TerminalModel(TerminalSession session) {
        this.session = session;
    }

    void update() {
        var current = session.settings();
        var port = session.docking.getValue().port();
        if (
            settings == null || dockingPort != port ||
                !current.dimensions().equals(settings.dimensions()) || !current.tiers().equals(settings.tiers()) ||
                current.enabled(TerminalSettings.Option.FLIP) != settings.enabled(TerminalSettings.Option.FLIP)
        ) {
            rebuild(current, port);
        }
        poll();
    }

    private void rebuild(TerminalSettings current, Block port) {
        settings = current;
        dockingPort = port;
        var info = session.info;
        var key = new Key(
            info.definition(), info.facing(), info.upFace(),
            current.enabled(TerminalSettings.Option.FLIP) != info.flipped(),
            current.dimensions(), current.tiers(), port
        );
        ports = List.of();
        materials = List.of();
        pending = LAYOUTS.request(
            key, () -> TerminalLayout.prepare(session.plan, current, plan -> layout(plan, info, current, port))
        );
    }

    @Override
    @Nullable
    public CompletableFuture<?> pending() {
        return pending;
    }

    private void poll() {
        if (pending == null || !pending.isDone() || pending.isCompletedExceptionally()) {
            return;
        }
        layout = pending.resultNow();
        pending = null;
        materials = layout.materials;
        ports = layout.ports;
        bounds = layout.whole.bounds;
        selectLayer(Math.min(layer, bounds.getYSpan()));
    }

    private static Layout layout(StructurePlan plan, ControllerInfo info, TerminalSettings current, Block port) {
        var layout = new TerminalLayout(plan, info, current, BlockPos.ZERO);
        var blocks = layout.preview(info);
        var states = new Long2ReferenceOpenHashMap<BlockState>(blocks.size());
        var groups = new LinkedHashMap<Block, List<BlockPos>>();
        var ports = new ArrayList<ModularLink.Port>();
        blocks.forEach((pos, state) -> {
            if (state.is(port)) {
                var socket = ModularLink.resolvePort(pos, state, layout.selector.orientation, blocks::containsKey);
                if (socket != null) {
                    ports.add(socket);
                    state = socket.aligned(state);
                }
            }
            states.put(pos.asLong(), state);
            groups.computeIfAbsent(state.getBlock(), ignored -> new ArrayList<>()).add(pos);
        });
        var whole = new Slice(
            List.copyOf(blocks.keySet()), BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow(), groups
        );
        var controller = info.definition().getBlock();
        var materials = groups.entrySet().stream()
            .map(e -> {
                int count = StructurePlan.materialCount(e.getKey(), e.getValue(), states);
                return new Material(e.getKey(), count - (e.getKey() == controller ? 1 : 0));
            })
            .filter(material -> material.count() > 0)
            .sorted(Comparator.comparingInt(Material::count).reversed()).toList();
        return new Layout(states, whole, materials, List.copyOf(ports));
    }

    void selectLayer(int index) {
        if (layout == null || !ready()) {
            return;
        }
        layer = Math.floorMod(index, bounds.getYSpan() + 1);
        if (whole()) {
            view = layout.whole;
            return;
        }
        var positions = new ArrayList<BlockPos>();
        var groups = new IdentityHashMap<Block, List<BlockPos>>();
        for (var pos : layout.whole.positions) {
            if (pos.getY() == bounds.minY() + layer - 1) {
                positions.add(pos);
                var block = layout.states.get(pos.asLong()).getBlock();
                groups.computeIfAbsent(block, ignored -> new ArrayList<>()).add(pos);
            }
        }
        view = new Slice(positions, bounds, groups);
    }

    @Nullable
    Block first(TierBlockCategory category) {
        for (var material : materials) {
            if (TierBlockCategory.of(material.block()) == category) {
                return material.block();
            }
        }
        return null;
    }

    int layer() {
        return layer;
    }

    @Nullable
    Block blockAt(@Nullable BlockPos pos) {
        return pos == null ? null : layout.states.get(pos.asLong()).getBlock();
    }

    @Override
    public PreviewScene.View view() {
        return view;
    }

    @Override
    public Long2ReferenceMap<BlockState> states() {
        return layout.states;
    }

    @Override
    public boolean whole() {
        return layer == 0;
    }
}
