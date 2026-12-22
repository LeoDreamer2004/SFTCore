package org.leodreamer.sftcore.common.item.mekterminal.builder;

import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.mekterminal.api.BuildPlan;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IPatternShapedBuilder extends IMekMultiblockBuilder {

    Pattern pattern();

    @Override
    default void plan(BuildPlan plan, MekTerminalData data) {
        for (var cell : pattern().cells) {
            plan.choose(cell.pos, cell.choices);
        }
    }

    /** Compile once in placement order: layers go up, rows go south and columns go east. */
    final class Pattern {

        private record Cell(BlockPos pos, List<Holder<? extends Block>> choices) {}

        private final List<Cell> cells;

        private Pattern(List<Cell> cells) {
            this.cells = List.copyOf(cells);
        }

        public static Builder start() {
            return new Builder();
        }

        public static final class Builder {

            private final List<String[]> layers = new ArrayList<>();
            private final Map<Character, List<Holder<? extends Block>>> rules = new HashMap<>();

            public Builder layer(String... rows) {
                if (rows.length == 0) {
                    throw new IllegalArgumentException("Empty pattern layer");
                }
                layers.add(rows);
                return this;
            }

            public Builder where(char symbol, Holder<? extends Block> block) {
                return where(symbol, List.of(block));
            }

            public Builder where(char symbol, List<Holder<? extends Block>> choices) {
                if (symbol == ' ' || choices.isEmpty() || rules.putIfAbsent(symbol, List.copyOf(choices)) != null) {
                    throw new IllegalArgumentException("Invalid or duplicate pattern symbol: " + symbol);
                }
                return this;
            }

            public Pattern build() {
                var cells = new ArrayList<Cell>();
                for (int y = 0; y < layers.size(); y++) {
                    var rows = layers.get(y);
                    for (int z = 0; z < rows.length; z++) {
                        String row = rows[z];
                        for (int x = 0; x < row.length(); x++) {
                            char symbol = row.charAt(x);
                            if (symbol == ' ') {
                                continue;
                            }
                            var choices = rules.get(symbol);
                            if (choices == null) {
                                throw new IllegalArgumentException("Unmapped pattern symbol: " + symbol);
                            }
                            cells.add(new Cell(new BlockPos(x, y, z), choices));
                        }
                    }
                }
                if (cells.isEmpty()) {
                    throw new IllegalArgumentException("Empty pattern");
                }
                return new Pattern(cells);
            }
        }
    }
}
