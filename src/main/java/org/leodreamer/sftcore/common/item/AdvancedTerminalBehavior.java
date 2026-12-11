package org.leodreamer.sftcore.common.item;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.pattern.AdvancedBlockNoAEPattern;
import org.leodreamer.sftcore.api.pattern.AdvancedBlockPattern;
import org.leodreamer.sftcore.api.pattern.Hatch;
import org.leodreamer.sftcore.api.pattern.TerminalBlockCategories;
import org.leodreamer.sftcore.util.TagUtils;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.item.component.IInteractionItem;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.mui.GTGuiScreen;
import com.gregtechceu.gtceu.api.mui.IItemUIHolder;
import com.gregtechceu.gtceu.api.mui.MultiblockSchemaInfo;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.util.AbstractStructureHelper;
import com.gregtechceu.gtceu.api.multiblock.util.BlockInfo;
import com.gregtechceu.gtceu.client.mui.schema.MutableSchema;
import com.gregtechceu.gtceu.client.renderer.PatternPreviewRenderer;
import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.drawable.Icon;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import brachy.modularui.screen.UISettings;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.BooleanSyncValue;
import brachy.modularui.value.sync.IntSyncValue;
import brachy.modularui.value.sync.InteractionSyncHandler;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.ToggleButton;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.longs.Long2ReferenceOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import lombok.Getter;
import lombok.Setter;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.*;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.api.pattern.TerminalBlockCategories.MAP;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class AdvancedTerminalBehavior implements IInteractionItem, IItemUIHolder {

    private static final String REPEAT_COUNT = "repeatCount";

    private static final String REPLACE_MODE = "isReplaceMode";

    private static final String DEMOLITION_MODE = "isDemolitionMode";

    private static final String USE_AE_MODE = "isUseAEMode";

    private static final String FLIP_MODE = "isFlipMode";

    private static final String NO_HATCH = "isNoHatchMode";

    @RegisterLanguage("§bAdvanced Terminal")
    private static final String TITLE = "item.sftcore.advanced_terminal.setting.title";

    @RegisterLanguage("Number of repetitions of the structure")
    private static final String REPEAT_LABEL = "item.sftcore.advanced_terminal.setting.1";

    @RegisterLanguage(
        "Used to set the number of repetitions for the placement of repeating parts in structures like distillation towers, assembly lines, etc."
    )
    private static final String REPEAT_TOOLTIP = "item.sftcore.advanced_terminal.setting.1.tooltip";

    @RegisterLanguage("No Hatch mode")
    private static final String NO_HATCH_LABEL = "item.sftcore.advanced_terminal.setting.2";

    @RegisterLanguage(
        "Whether to enable the no-Hatch mode (Dark: not enabled, Bright: enabled)\nAfter enabling the no-Hatch mode, various Hatches will not be placed when they are not unique."
    )
    private static final String NO_HATCH_TOOLTIP = "item.sftcore.advanced_terminal.setting.2.tooltip";

    @RegisterLanguage("Replace mode")
    private static final String REPLACE_LABEL = "item.sftcore.advanced_terminal.setting.3";

    @RegisterLanguage(
        "Whether to enable the Tier Block replace mode (Dark: not enabled, Bright: enabled)\nAfter enabling the Tier Block replace mode, all coils will be replaced by the Tier Block specified in the Tier Block setting."
    )
    private static final String REPLACE_TOOLTIP = "item.sftcore.advanced_terminal.setting.3.tooltip";

    @RegisterLanguage("Use AE Items")
    private static final String USE_AE_LABEL = "item.sftcore.advanced_terminal.setting.4";

    @RegisterLanguage(
        "Whether to use AE items (Dark: not enabled, Bright: enabled)\nAfter enabling 'Use AE Items', it will connect to the corresponding AE network via the AE Terminal in the inventory and use the items from it for construction."
    )
    private static final String USE_AE_TOOLTIP = "item.sftcore.advanced_terminal.setting.4.tooltip";

    @RegisterLanguage("Mirror Building")
    private static final String FLIP_LABEL = "item.sftcore.advanced_terminal.setting.5";

    @RegisterLanguage(
        "Whether to enable Mirror Building (Dark: not enabled, Bright: enabled)\nAfter enabling Mirror Building, it will build the mirror image of all structures."
    )
    private static final String FLIP_TOOLTIP = "item.sftcore.advanced_terminal.setting.5.tooltip";

    @RegisterLanguage("Dismantle mode")
    private static final String DEMOLITION_LABEL = "item.sftcore.advanced_terminal.setting.6";

    @RegisterLanguage(
        "Whether to enable Dismantle mode (Dark: not enabled, Bright: enabled)\nAfter enabling Dismantle mode, it will dismantle the structural parts for which the number of repetitions has been set.\nWarning: All blocks within the structure will be dismantled."
    )
    private static final String DEMOLITION_TOOLTIP = "item.sftcore.advanced_terminal.setting.6.tooltip";

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (
            player == null ||
                !(MetaMachine.getMachine(level, context.getClickedPos()) instanceof MultiblockControllerMachine machine)
        ) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                autoBuild(getAutoBuildSetting(stack), machine, player);
            }
        } else if (level.isClientSide()) {
            showPreview(machine);
        }
        return InteractionResult.SUCCESS;
    }

    private void autoBuild(AutoBuildSetting settings, MultiblockControllerMachine machine, Player player) {
        if (settings.isDemolitionMode()) {
            machine.invalidateStructure();
            machine.onPartUnload();
        } else {
            machine.checkAndFormStructure();
        }
        var pattern = machine.getDefaultStructurePattern();
        var advancedPattern = GTCEu.Mods.isAE2Loaded() ? AdvancedBlockPattern.getAdvancedBlockPattern(pattern) : null;
        if (advancedPattern != null) {
            advancedPattern.autoBuild(player, machine.getDefaultPatternState(), settings);
        } else {
            var fallback = AdvancedBlockNoAEPattern.getAdvancedBlockPattern(pattern);
            if (fallback != null) {
                fallback.autoBuild(player, machine.getDefaultPatternState(), settings);
            }
        }
        if (!settings.isDemolitionMode()) {
            machine.checkAndFormStructure();
            machine.onPartUnload();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private void showPreview(MultiblockControllerMachine machine) {
        var pattern = machine.getDefaultStructurePattern();
        AbstractStructureHelper structureHelper = null;
        if (pattern instanceof BlockPattern blockPattern) {
            var slices = new Int2IntArrayMap();
            for (int i = 0; i < blockPattern.getSlices().length; i++) {
                slices.put(i, blockPattern.getSlices()[i].getMinRepeats());
            }
            structureHelper = AbstractStructureHelper.blockPattern(slices);
        }
        if (structureHelper == null) {
            return;
        }
        var resultStructure = new HashMap<BlockPos, BlockInfo>();
        var schemaInfo = new MultiblockSchemaInfo(machine.getDefinition());
        schemaInfo.setIgnorePreviewCount(true);
        structureHelper.populate(
            schemaInfo, resultStructure, pattern, null, machine.getFrontFacing(), machine.getUpwardsFacing(),
            machine.isFlipped()
        );
        var blocks = new Long2ReferenceOpenHashMap<BlockState>();
        resultStructure.forEach((blockPos, info) -> blocks.put(blockPos.asLong(), info.getBlockState()));
        var schema = new MutableSchema(blocks);
        var origin = machine.getBlockPos().mutable().move(schema.getControllerPos().multiply(-1));
        PatternPreviewRenderer.INSTANCE
            .showPreviewCycleLevel(origin, schema, ConfigHolder.INSTANCE.client.inWorldPreviewDuration * 20);
    }

    @Override
    public ModularPanel<?> buildUI(PlayerInventoryGuiData<?> data, PanelSyncManager syncManager, UISettings settings) {
        var stack = data.getUsedItemStack();
        return ModularPanel.defaultPanel("advanced_terminal", 176, 190).background(GTGuiTextures.BACKGROUND).child(
            Flow.column().margin(7).childPadding(3).widthRel(1).heightRel(1)
                .child(Text.lang(TITLE).asWidget().horizontalCenter().marginBottom(3))
                .child(createNumberRow(stack, syncManager))
                .child(createToggleRow(stack, syncManager, NO_HATCH, true, NO_HATCH_LABEL, NO_HATCH_TOOLTIP))
                .child(createToggleRow(stack, syncManager, REPLACE_MODE, false, REPLACE_LABEL, REPLACE_TOOLTIP))
                .child(createToggleRow(stack, syncManager, USE_AE_MODE, false, USE_AE_LABEL, USE_AE_TOOLTIP))
                .child(createToggleRow(stack, syncManager, FLIP_MODE, false, FLIP_LABEL, FLIP_TOOLTIP))
                .child(
                    createToggleRow(stack, syncManager, DEMOLITION_MODE, false, DEMOLITION_LABEL, DEMOLITION_TOOLTIP)
                )
                .child(createTierBlockList(stack, syncManager))
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public ModularScreen createScreen(PlayerInventoryGuiData<?> data, ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }

    private IWidget createNumberRow(ItemStack stack, PanelSyncManager syncManager) {
        var value = new IntSyncValue(
            () -> getIntTag(stack, REPEAT_COUNT), v -> setIntTag(stack, REPEAT_COUNT, Math.clamp(v, 0, 1000))
        ).allowC2S();
        syncManager.syncValue(REPEAT_COUNT, value);
        return Flow.row().widthRel(1).height(20)
            .child(Text.lang(REPEAT_LABEL).asWidget().expanded().tooltip(t -> t.addLine(Text.lang(REPEAT_TOOLTIP))))
            .child(
                new TextFieldWidget().width(42).height(18)
                    .value(new StringValue.Dynamic(value::getStringValue, value::setStringValue)).setNumbers(0, 1000)
                    .setTextAlignment(Alignment.Center).setTextColor(Color.WHITE.main)
            );
    }

    private IWidget createToggleRow(
        ItemStack stack, PanelSyncManager syncManager, String key, boolean def, String labelKey, String tooltipKey
    ) {
        var value = new BooleanSyncValue(
            () -> getBooleanTag(stack, key, def), v -> setBooleanTag(stack, key, v)
        ).allowC2S();
        syncManager.syncValue(key, value);
        return Flow.row().widthRel(1).height(18)
            .child(Text.lang(labelKey).asWidget().expanded().tooltip(t -> t.addLine(Text.lang(tooltipKey)))).child(
                new ToggleButton().size(18).value(value).background(GuiTextures.MC_BUTTON)
                    .background(true, GuiTextures.MC_BUTTON_PRESSED).overlay(
                        Text.dynamic(() -> Component.translatable(value.getBoolValue() ? "options.on" : "options.off"))
                            .fallbackStyle(ChatFormatting.WHITE).scale(0.55f)
                    )
            );
    }

    private IWidget createTierBlockList(ItemStack stack, PanelSyncManager syncManager) {
        var list = new ListWidget<>().widthRel(1).height(68).childSeparator(Icon.EMPTY_2PX)
            .crossAxisAlignment(Alignment.CrossAxis.START).background(GTGuiTextures.DISPLAY);
        for (var entry : TerminalBlockCategories.MAP.entrySet()) {
            String key = entry.getKey();
            var blocks = entry.getValue();
            if (blocks == null || blocks.length == 0) {
                continue;
            }
            list.child(createTierBlockRow(stack, syncManager, key, blocks));
        }
        return list;
    }

    private IWidget createTierBlockRow(ItemStack stack, PanelSyncManager syncManager, String key, Block[] blocks) {
        var value = new IntSyncValue(
            () -> getTierBlock(stack, key), v -> setTierBlock(stack, key, Math.clamp(blocks.length, 0, v))
        ).allowC2S();
        syncManager.syncValue("tier_block_" + key, value);
        return Flow.row().widthRel(1).height(18).child(Text.str(key).asWidget().expanded())
            .child(new ButtonWidget<>().size(42, 18).overlay(Text.dynamic(() -> {
                int tier = value.getIntValue();
                return Component.literal(tier <= 0 ? "-" : Integer.toString(tier));
            }).fallbackStyle(ChatFormatting.WHITE))
                .syncHandler(new InteractionSyncHandler().setOnMousePressed(mouse -> {
                    int tier = value.getIntValue();
                    value.setIntValue(tier >= blocks.length ? 0 : tier + 1, true, true);
                }))
            );
    }

    private int getTierBlock(ItemStack stack, String key) {
        return TagUtils.getTag(stack).getCompound("blocks").getInt(key);
    }

    private void setTierBlock(ItemStack stack, String key, int tier) {
        TagUtils.updateTag(stack, tag -> {
            var blocks = tag.getCompound("blocks");
            if (tier <= 0) {
                blocks.remove(key);
            } else {
                blocks.putInt(key, tier);
            }
            tag.put("blocks", blocks);
        });
    }

    private AutoBuildSetting getAutoBuildSetting(ItemStack mainHandItem) {
        var autoBuildSetting = new AutoBuildSetting();
        var tag = TagUtils.getTag(mainHandItem);
        autoBuildSetting.setRepeatCount(tag.getInt(REPEAT_COUNT));
        autoBuildSetting.setReplaceMode(tag.getBoolean(REPLACE_MODE));
        autoBuildSetting.setDemolitionMode(tag.getBoolean(DEMOLITION_MODE));
        autoBuildSetting.setUseAEMode(tag.getBoolean(USE_AE_MODE));
        autoBuildSetting.setFlipMode(tag.getBoolean(FLIP_MODE));
        autoBuildSetting.setNoHatchMode(!tag.contains(NO_HATCH) || tag.getBoolean(NO_HATCH));
        var blocks = tag.getCompound("blocks");
        if (!blocks.isEmpty()) {
            var blockSet = new ReferenceOpenHashSet<Block>();
            for (var entry : TerminalBlockCategories.MAP.entrySet()) {
                String key = entry.getKey();
                var blockArray = entry.getValue();
                int blockTier = blocks.getInt(key);
                if (blockTier > 0 && blockTier <= blockArray.length) {
                    blockSet.addAll(Arrays.asList(blockArray));
                } else {
                    blockTier = 0;
                }
                autoBuildSetting.getTierBlocks().put(key, blockTier);
            }
            autoBuildSetting.setBlocks(blockSet);
        }
        return autoBuildSetting;
    }

    private int getIntTag(ItemStack stack, String key) {
        return TagUtils.getTag(stack).getInt(key);
    }

    private void setIntTag(ItemStack itemStack, String key, int value) {
        TagUtils.updateTag(itemStack, tag -> tag.putInt(key, value));
    }

    private boolean getBooleanTag(ItemStack itemStack, String key, boolean def) {
        var tag = TagUtils.getTag(itemStack);
        return tag.contains(key) ? tag.getBoolean(key) : def;
    }

    private void setBooleanTag(ItemStack itemStack, String key, boolean value) {
        TagUtils.updateTag(itemStack, tag -> tag.putBoolean(key, value));
    }

    @Setter
    @Getter
    public static class AutoBuildSetting {

        private final Object2IntOpenHashMap<String> tierBlocks = new Object2IntOpenHashMap<>();

        private Set<Block> blocks = Collections.emptySet();

        private int repeatCount;

        private boolean noHatchMode = true;
        private boolean replaceMode;
        private boolean useAEMode;
        private boolean flipMode;
        private boolean demolitionMode;

        private AutoBuildSetting() {}

        public List<Block> apply(Block[] blocks) {
            if (blocks.length == 0) {
                return Collections.emptyList();
            }
            if (blocks.length > 1) {
                for (var block : blocks) {
                    String category = TerminalBlockCategories.getCategory(block);
                    int tier = this.tierBlocks.getInt(category);
                    if (tier > 0 && this.blocks.contains(block)) {
                        var tieredBlocks = MAP.get(category);
                        if (tieredBlocks != null && tieredBlocks.length > 0) {
                            var selected = tieredBlocks[Math.min(tieredBlocks.length, tier) - 1];
                            return Collections.singletonList(selected);
                        }
                    }
                }
            }
            var candidates = new ObjectArrayList<Block>();
            for (var block : blocks) {
                if (block != Blocks.AIR) {
                    candidates.add(block);
                }
            }
            return candidates;
        }

        public Block[] getPlaceableCandidates(Block[] blocks, boolean allowHatches) {
            if (blocks.length == 0) {
                return new Block[0];
            }
            var candidates = new ObjectArrayList<Block>(blocks.length);
            for (var block : blocks) {
                if (block == null) {
                    continue;
                }
                if (!allowHatches && this.noHatchMode && isHatch(block)) {
                    continue;
                }
                candidates.add(block);
            }
            return candidates.toArray(Block[]::new);
        }

        private boolean isHatch(Block block) {
            return block instanceof MetaMachineBlock machineBlock && Hatch.getBlockSet().contains(machineBlock);
        }
    }

    @RegisterLanguage("Disabled")
    public static final String DISABLED = "sftcore.value.boolean.disabled";

    @RegisterLanguage("Enabled")
    public static final String ENABLED = "sftcore.value.boolean.enabled";
}
