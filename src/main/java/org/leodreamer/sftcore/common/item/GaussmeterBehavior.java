package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTBlocks;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.MagneticFieldDisplay;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Locale;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@DataGenScanned
public final class GaussmeterBehavior extends TooltipBehavior implements IInteractionItem {

    @Accent(TEAL)
    @RegisterLanguage("Right-click a block in the hall, a control hatch or a display cell to measure the field")
    private static final String USE = "item.sftcore.gaussmeter.tooltip";

    @Accent(SKY)
    @RegisterLanguage(
        "Aim at the floor to preview machine and focus placement (green: safe, yellow: valid, red: invalid)"
    )
    private static final String PROJECT = "item.sftcore.gaussmeter.project";

    @Accent(SKY)
    @RegisterLanguage("Sneak and scroll to cycle machines and preview fields (live / 6 T / 12 T)")
    private static final String SCROLL = "item.sftcore.gaussmeter.scroll";

    @RegisterLanguage("Magnetic field: %s T")
    private static final String FIELD = "item.sftcore.gaussmeter.reading";

    public GaussmeterBehavior() {
        super(Component.translatable(USE), Component.translatable(PROJECT), Component.translatable(SCROLL));
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        var level = context.getLevel();
        var pos = context.getClickedPos();
        var state = level.getBlockState(pos);
        float field;
        if (state.is(SFTBlocks.FIELD_DISPLAY_BLOCK.get())) {
            var facing = state.getValue(HORIZONTAL_FACING);
            if (context.getClickedFace() != facing) {
                return InteractionResult.PASS;
            }
            field = MagneticFieldDisplay.sample(level, pos, facing, context.getClickLocation());
        } else {
            var hall = MagneticFields.at(level, pos);
            if (level.getBlockEntity(pos) instanceof MagneticControlHatchMachine) {
                field = hall == null ? 0 : hall.tesla();
            } else if (hall != null) {
                // A click on the room shell probes the adjacent interior voxel.
                var sample = hall.contains(pos) ? pos : pos.relative(context.getClickedFace());
                if (!hall.contains(sample)) {
                    return InteractionResult.PASS;
                }
                field = hall.strength(sample);
            } else {
                return InteractionResult.PASS;
            }
        }
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable(FIELD, String.format(Locale.ROOT, "%.2f", field)), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
