package org.leodreamer.sftcore.common.machine.multiblock;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import net.minecraft.world.level.block.Block;

import com.google.common.base.Suppliers;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;

import java.util.Set;
import java.util.function.Supplier;

public class SFTPartAbility {

    public static final PartAbility MECHANICAL_PATTERN_HATCH = new PartAbility("mechanical_pattern_hatch");
    public static final PartAbility INPUT_KINETIC = new PartAbility("input_kinetic");
    public static final PartAbility INPUT_LIGHT = new PartAbility("input_light");
    public static final PartAbility OUTPUT_LIGHT = new PartAbility("output_light");
    public static final PartAbility OPTICAL_MASK = new PartAbility("optical_mask");
    public static final PartAbility WAFER_TRANSFER = new PartAbility("wafer_transfer");

    public static final PartAbility IMPORT_CHEMICALS = new PartAbility("import_chemicals");
    public static final PartAbility EXPORT_CHEMICALS = new PartAbility("export_chemicals");

    public static final PartAbility IMPORT_CHEMICALS_1X = new PartAbility("import_chemicals_1x");
    public static final PartAbility IMPORT_CHEMICALS_4X = new PartAbility("import_chemicals_4x");
    public static final PartAbility IMPORT_CHEMICALS_9X = new PartAbility("import_chemicals_9x");

    public static final PartAbility EXPORT_CHEMICALS_1X = new PartAbility("export_chemicals_1x");
    public static final PartAbility EXPORT_CHEMICALS_4X = new PartAbility("export_chemicals_4x");
    public static final PartAbility EXPORT_CHEMICALS_9X = new PartAbility("export_chemicals_9x");

    // Abilities are declared before their machine blocks are registered. Index them only on first use.
    private static final Supplier<Set<Block>> PART_BLOCKS = Suppliers.memoize(() -> {
        var blocks = new ReferenceOpenHashSet<Block>();
        for (var ability : PartAbility.VALUES.values()) {
            blocks.addAll(ability.getAllBlocks());
        }
        return blocks;
    });

    public static boolean isPartBlock(Block block) {
        return PART_BLOCKS.get().contains(block);
    }
}
