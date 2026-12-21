package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.item.advterminal.AdvTerminalMultiblockBuilder;
import org.leodreamer.sftcore.common.item.advterminal.AdvTerminalUI;

import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.mui.GTGuiScreen;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.common.item.behavior.TooltipBehavior;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class AdvancedTerminalBehavior extends TooltipBehavior implements IInteractionItem, IItemUIHolder {

    @RegisterLanguage("Previews and builds GregTech multiblocks")
    private static final String DESCRIPTION = "item.sftcore.advanced_terminal.tooltip.description";

    @Accent(SKY)
    @RegisterLanguage("Right-click in the air: Configure tiers, repetitions and build options")
    private static final String CONFIGURE = "item.sftcore.advanced_terminal.tooltip.configure";

    @Accent(SAND)
    @RegisterLanguage("Right-click the controller: Preview the structure")
    private static final String PREVIEW = "item.sftcore.advanced_terminal.tooltip.preview";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click the controller: Build with the selected settings")
    private static final String BUILD = "item.sftcore.advanced_terminal.tooltip.build";

    public AdvancedTerminalBehavior() {
        super(
            SFTTooltipsBuilder.of()
                .description(DESCRIPTION)
                .component(CONFIGURE)
                .component(PREVIEW)
                .component(BUILD)
                .array()
        );
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (
            player == null ||
                !(MetaMachine
                    .getMachine(level, context.getClickedPos()) instanceof MultiblockControllerMachine machine) ||
                !(machine.getDefaultStructurePattern() instanceof BlockPattern pattern)
        ) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (player instanceof ServerPlayer serverPlayer) {
                new AdvTerminalMultiblockBuilder(machine, pattern, stack).build(serverPlayer);
            }
        } else if (level.isClientSide()) {
            new AdvTerminalMultiblockBuilder(machine, pattern, stack).preview();
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        return AdvTerminalUI.build(data.getUsedItemStack(), syncManager);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ModularScreen createScreen(PlayerInventoryGuiData<?> data, ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }
}
