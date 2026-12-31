package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.machine.expandable.ExpansionLink;
import org.leodreamer.sftcore.client.renderer.structure.PreviewScene;

import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import org.jetbrains.annotations.Nullable;

import java.util.*;

final class TerminalModel implements PreviewScene.Source {

    record Material(Block block, int count) {}

    record Port(BlockPos pos, Direction side) {}

    private record Slice(List<BlockPos> positions, BoundingBox bounds, Map<Block, List<BlockPos>> byBlock)
        implements PreviewScene.View {

        @Override
        public List<BlockPos> positions(Block block) {
            return byBlock.getOrDefault(block, List.of());
        }
    }

    private final TerminalSession session;
    private TerminalSettings settings;
    private MutableSchema schema;
    private Slice view;
    private Map<BlockPos, BlockState> blocks;
    private Block dockingPort = Blocks.AIR;
    private int layer;
    BoundingBox bounds;
    List<Material> materials;
    final List<Port> ports = new ArrayList<>();

    TerminalModel(TerminalSession session) {
        this.session = session;
        rebuild(session.settings());
    }

    void update() {
        var current = session.settings();
        if (
            !current.dimensions().equals(settings.dimensions()) || !current.tiers().equals(settings.tiers()) ||
                current.enabled(TerminalSettings.Option.FLIP) != settings.enabled(TerminalSettings.Option.FLIP)
        ) {
            rebuild(current);
        }
        var port = session.docking.getValue().port();
        if (port != dockingPort) {
            dockingPort = port;
            ports.clear();
            blocks.forEach((pos, state) -> {
                if (state.is(port)) {
                    var outward = ExpansionLink.exposedSide(pos, blocks::containsKey);
                    if (outward != null) {
                        ports.add(new Port(pos, outward));
                    }
                }
            });
        }
    }

    private void rebuild(TerminalSettings current) {
        settings = current;
        var layout = new TerminalLayout(session.plan, session.info, current, BlockPos.ZERO);
        blocks = layout.preview(session.info);
        var states = new Long2ReferenceOpenHashMap<BlockState>(blocks.size());
        var counts = new LinkedHashMap<Block, Integer>();
        blocks.forEach((pos, state) -> {
            states.put(pos.asLong(), state);
            if (!pos.equals(BlockPos.ZERO)) {
                counts.merge(state.getBlock(), 1, Integer::sum);
            }
        });
        materials = counts.entrySet().stream().sorted(Map.Entry.<Block, Integer>comparingByValue().reversed())
            .map(e -> new Material(e.getKey(), e.getValue())).toList();
        schema = new MutableSchema(states);
        bounds = BoundingBox.encapsulatingPositions(blocks.keySet()).orElseThrow();
        dockingPort = Blocks.AIR;
        ports.clear();
        selectLayer(Math.min(layer, bounds.getYSpan()));
    }

    void selectLayer(int index) {
        layer = Math.floorMod(index, bounds.getYSpan() + 1);
        var positions = new ArrayList<BlockPos>();
        var groups = new IdentityHashMap<Block, List<BlockPos>>();
        blocks.forEach((pos, state) -> {
            if (whole() || pos.getY() == bounds.minY() + layer - 1) {
                positions.add(pos);
                groups.computeIfAbsent(state.getBlock(), ignored -> new ArrayList<>()).add(pos);
            }
        });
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
        return pos == null ? null : blocks.get(pos).getBlock();
    }

    @Override
    public PreviewScene.View view() {
        return view;
    }

    @Override
    public MutableSchema schema() {
        return schema;
    }

    @Override
    public boolean whole() {
        return layer == 0;
    }
}
