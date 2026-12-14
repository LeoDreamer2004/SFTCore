package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.jei.gui.CEPatternJeiViewer;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import appeng.client.gui.style.PaletteColor;
import appeng.core.definitions.AEItems;
import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.text.TextRenderer;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.SlotGroup;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class CEPatternUIProvider {

    @RegisterLanguage("Use JEI's + button to add Create recipes")
    public static final String EMPTY = "item.sftcore.create_encapsulation_pattern.empty";

    @RegisterLanguage("Net Recipe")
    private static final String SUMMARY = "item.sftcore.create_encapsulation_pattern.summary";

    @RegisterLanguage("Encode")
    public static final String GENERATE_BUTTON = "item.sftcore.create_encapsulation_pattern.generate.button";

    @RegisterLanguage("View in JEI")
    public static final String VIEW = "item.sftcore.create_encapsulation_pattern.view";

    @RegisterLanguage("Select a recipe to view its details")
    private static final String SELECT_RECIPE = "item.sftcore.create_encapsulation_pattern.select_recipe";

    @RegisterLanguage("Missing recipe")
    private static final String MISSING_RECIPE = "item.sftcore.create_encapsulation_pattern.missing_recipe";

    @RegisterLanguage("Insert a blank or encoded pattern")
    private static final String MISSING_PATTERN = "item.sftcore.create_encapsulation_pattern.missing_pattern";

    @RegisterLanguage("Remove the pattern from the output slot first")
    private static final String OUTPUT_OCCUPIED = "item.sftcore.create_encapsulation_pattern.output_occupied";

    @RegisterLanguage("The net recipe has no valid inputs or outputs, or exceeds ME pattern slot limits")
    private static final String INVALID_ENCODING = "item.sftcore.create_encapsulation_pattern.invalid_encoding";

    public static final String PANEL_NAME = "create_encapsulation_pattern";
    public static final String ADD_RECIPE_ACTION = "ce_pattern_add_recipe";
    private static final String REMOVE_RECIPE_ACTION = "ce_pattern_remove_recipe";
    private static final String SET_MULTIPLIER_ACTION = "ce_pattern_set_multiplier";
    private static final String GENERATE_ACTION = "ce_pattern_generate";
    private static final String DATA_ACTION = "ce_pattern_data";
    private static final int LIST_WIDTH = 152;
    private static final int DETAILS_WIDTH = 184;
    private static final int BODY_HEIGHT = 104;
    private static final IDrawable ROW_BACKGROUND = AEMuiStyle.INSET.withColorOverride(0xFFFFFFFF);
    private static final IDrawable ROW_SELECTED = AEMuiStyle.INSET.withColorOverride(0xFFD4DAE4);

    private final Level level;
    private final ItemStack stack;
    private final Consumer<ItemStack> onSave;
    private CEPatternData data;
    private final Map<ResourceLocation, CERecipeStep> recipes = new HashMap<>();
    private final SingleChildWidget<?> recipeList = new SingleChildWidget<>().size(LIST_WIDTH, BODY_HEIGHT);
    private final SingleChildWidget<?> summary = new SingleChildWidget<>().size(248, 36);
    private final SingleChildWidget<?> details = new SingleChildWidget<>().size(DETAILS_WIDTH, BODY_HEIGHT);
    private final CustomItemStackHandler inputInventory = new CustomItemStackHandler(1);
    private final CustomItemStackHandler outputInventory = new CustomItemStackHandler(1);
    private int selected;
    private boolean encodable;

    public CEPatternUIProvider(
        Level level,
        ItemStack stack,
        Consumer<ItemStack> onSave
    ) {
        this.level = level;
        this.stack = stack;
        this.onSave = onSave;
        this.data = CEPatternData.read(stack);
        this.inputInventory.setFilter(
            item -> AEItems.BLANK_PATTERN.is(item) || PatternDetailsHelper.isEncodedPattern(item)
        );
    }

    public ModularPanel<?> buildUI(PanelSyncManager syncManager) {
        registerActions(syncManager);
        syncManager.addCloseListener(this::onClose);
        if (syncManager.isClient()) {
            refresh(syncManager, true);
        } else {
            syncManager.addOpenListener(player -> sendData(syncManager));
        }

        return ModularPanel.defaultPanel(PANEL_NAME, 356, 296)
            .background(AEMuiStyle.PANEL)
            .child(
                Flow.column()
                    .margin(6)
                    .childPadding(4)
                    .widthRel(1)
                    .heightRel(1)
                    .child(
                        Text.of(stack.getHoverName()).color(AEMuiStyle::textColor).shadow(false)
                            .asWidget().widthRel(1).height(12).textAlign(Alignment.Center)
                    )
                    .child(
                        Flow.column().widthRel(1).height(56).padding(4).childPadding(2)
                            .background(AEMuiStyle.INSET)
                            .child(Text.lang(SUMMARY).color(AEMuiStyle::textColor).shadow(false).asWidget().height(10))
                            .child(summary.horizontalCenter())
                    )
                    .child(Flow.row().widthRel(1).height(BODY_HEIGHT).childPadding(8).child(recipeList).child(details))
                    .child(createGenerateRow(syncManager))
                    .child(
                        SlotGroupWidget.playerInventory(
                            false, (index, slot) -> slot
                                .background(AEMuiStyle.SLOT).disableHoverBackground()
                        )
                            .horizontalCenter().disableSortButtons()
                    )
            );
    }

    private void registerActions(PanelSyncManager syncManager) {
        syncManager.registerServerSyncedAction(ADD_RECIPE_ACTION, packet -> {
            var id = packet.readResourceLocation();
            if (CERecipeStep.fromId(id, level).isPresent() && data.addRecipe(id)) {
                commit(syncManager);
            }
        });
        syncManager.registerServerSyncedAction(REMOVE_RECIPE_ACTION, packet -> {
            if (data.removeRecipe(packet.readVarInt())) {
                commit(syncManager);
            }
        });
        syncManager.registerServerSyncedAction(SET_MULTIPLIER_ACTION, packet -> {
            if (setMultiplier(packet.readVarInt(), packet.readUtf())) {
                commit(syncManager);
            }
        });
        syncManager.registerServerSyncedAction(GENERATE_ACTION, packet -> generatePattern());
        syncManager.registerClientSyncedAction(DATA_ACTION, packet -> {
            var updated = CEPatternData.STREAM_CODEC.decode(packet);
            boolean rebuild = !data.recipeIds().equals(updated.recipeIds());
            if (rebuild && recipeList.isValid()) {
                recipeList.getContext().removeFocus();
            }
            if (updated.size() > data.size()) {
                selected = updated.size() - 1;
            }
            data = updated;
            refresh(syncManager, rebuild);
        });
    }

    private void sendData(PanelSyncManager syncManager) {
        syncManager.callSyncedAction(DATA_ACTION, packet -> CEPatternData.STREAM_CODEC.encode(packet, data));
    }

    private void refresh(PanelSyncManager syncManager, boolean rebuildList) {
        if (rebuildList) {
            selected = Math.clamp(selected, 0, Math.max(0, data.size() - 1));
            recipes.clear();
            for (var id : data.recipeIds()) {
                CERecipeStep.fromId(id, level).ifPresent(recipe -> recipes.put(id, recipe));
            }
            recipeList.child(createStepList(syncManager));
            details.child(createDetails());
        }
        var compiled = data.compile(level);
        encodable = data.recipeIds().stream().allMatch(recipes::containsKey) &&
            !compiled.makeAEProcessingPattern().isEmpty();
        summary.child(CEPatternRecipePreview.create(compiled, () -> 1, 6, 2));
    }

    private IWidget createStepList(PanelSyncManager syncManager) {
        var list = new ListWidget<>()
            .widthRel(1)
            .heightRel(1)
            .padding(6)
            .background(AEMuiStyle.INSET);
        if (data.recipeIds().isEmpty()) {
            list.child(
                new TextWidget<>(Component.translatable(EMPTY)).color(AEMuiStyle::textColor).shadow(false)
                    .scale(0.8f).widthRel(1).heightRel(1).textAlign(Alignment.Center)
            );
            return list;
        }

        for (int i = 0; i < data.recipeIds().size(); i++) {
            list.child(createStepRow(syncManager, i));
        }
        return list;
    }

    private IWidget createStepRow(PanelSyncManager syncManager, int index) {
        var id = data.recipeIds().get(index);
        var recipe = recipes.get(id);
        var result = recipe == null ? null : recipe.primaryResult();
        var name = result == null ? recipe == null ? Component.translatable(MISSING_RECIPE) : recipe.typeName() :
            result.what().getDisplayName();
        var icon = result == null ? new GenericStack(AEItemKey.of(SFTItems.CREATE_ENCAPSULATION_PATTERN.asItem()), 1) :
            result;
        var multiplier = new StringValue.Dynamic(
            () -> Integer.toString(multiplier(index)),
            text -> syncManager.callSyncedAction(SET_MULTIPLIER_ACTION, buf -> {
                buf.writeVarInt(index);
                buf.writeUtf(text);
            })
        );

        return Flow.row()
            .widthRel(1)
            .height(28)
            .marginTop(index == 0 ? 0 : 4)
            .padding(5)
            .childPadding(4)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .background(
                (context, x, y, width, height, theme) -> (selected == index ? ROW_SELECTED : ROW_BACKGROUND)
                    .draw(context, x, y, width, height, theme)
            )
            .child(
                new ButtonWidget<>().expanded().height(18).background(IDrawable.EMPTY).disableHoverBackground()
                    .child(
                        Flow.row().widthRel(1).height(18).childPadding(4)
                            .child(CEPatternRecipePreview.icon(icon))
                            .child(
                                Flow.column().expanded().height(18)
                                    .child(title(name, 10, 0.75f, AEMuiStyle::textColor).widthRel(1))
                                    .child(
                                        new TextWidget<>(
                                            recipe == null ? Component.translatable(MISSING_RECIPE) : recipe.typeName()
                                        )
                                            .color(0xFF394252).scale(0.55f)
                                            .shadow(false).widthRel(1).height(8)
                                    )
                            )
                    )
                    .onMousePressed((context, button) -> {
                        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                            return false;
                        }
                        selected = index;
                        details.child(createDetails());
                        return true;
                    })
            )
            .child(
                AEMuiStyle.textField()
                    .size(28, 16)
                    .value(multiplier)
                    .setNumbers(1, CEPatternData.MAX_MULTIPLIER)
                    .setMaxLength(3)
                    .setTextAlignment(Alignment.Center)
            )
            .child(
                AEMuiStyle.button(
                    16, AEMuiStyle.icon(Icon.CLEAR).asIcon().size(8),
                    () -> {
                        if (index < selected || index == selected && selected == data.size() - 1) {
                            selected = Math.max(0, selected - 1);
                        }
                        syncManager.callSyncedAction(REMOVE_RECIPE_ACTION, buf -> buf.writeVarInt(index));
                    }
                )
            );
    }

    private IWidget createDetails() {
        var content = Flow.column().size(DETAILS_WIDTH, BODY_HEIGHT).padding(4).childPadding(2)
            .background(AEMuiStyle.INSET);
        if (data.isEmpty()) {
            return content.child(
                new TextWidget<>(Component.translatable(SELECT_RECIPE)).color(AEMuiStyle::textColor)
                    .scale(0.8f).shadow(false).widthRel(1).height(88).textAlign(Alignment.Center)
            );
        }
        int index = selected;
        var id = data.recipeIds().get(index);
        var recipe = recipes.get(id);
        if (recipe == null) {
            return content.child(
                new TextWidget<>(Component.translatable(MISSING_RECIPE).withStyle(ChatFormatting.RED))
                    .shadow(false).widthRel(1).height(88).textAlign(Alignment.Center)
                    .tooltipBuilder(tooltip -> tooltip.addLine(Component.literal(id.toString())))
            );
        }
        var result = recipe.primaryResult();
        return content
            .child(
                title(
                    result == null ? recipe.typeName() : result.what().getDisplayName(), 12, 0.8f,
                    AEMuiStyle::textColor
                ).widthRel(1)
            )
            .child(
                Flow.row().widthRel(1).height(18).childPadding(3)
                    .child(
                        new ItemDisplayWidget().item(recipe.machineIcon()).background(AEMuiStyle.SLOT)
                            .disableHoverBackground()
                            .tooltipBuilder(tooltip -> tooltip.addFromItem(recipe.machineIcon()))
                    )
                    .child(
                        new TextWidget<>(recipe.typeName()).color(() -> AEMuiStyle.color(PaletteColor.MUTED_TEXT_COLOR))
                            .scale(0.7f).shadow(false).expanded().height(18)
                    )
                    .child(
                        AEMuiStyle.button(
                            18, AEMuiStyle.icon(Icon.TAB_PROCESSING).asIcon().size(16),
                            () -> CEPatternJeiViewer.openRecipe(id)
                        ).marginRight(CEPatternRecipePreview.GRID_SCROLLBAR_WIDTH)
                            .tooltip(tooltip -> tooltip.addLine(Component.translatable(VIEW)))
                    )
            )
            .child(
                CEPatternRecipePreview
                    .create(new CECompiledRecipe(recipe), () -> multiplier(index), 4, 3)
            );
    }

    private int multiplier(int index) {
        return index < data.size() ? data.multipliers().get(index) : 1;
    }

    private static Widget<?> title(Component text, int height, float scale, IntSupplier color) {
        var widget = new Widget<>().height(height);
        return widget.overlay((context, x, y, width, drawHeight, theme) -> {
            var renderer = TextRenderer.SHARED;
            renderer.setAlignment(Alignment.CenterLeft, width, drawHeight);
            renderer.setPos(x, y);
            renderer.setScale(scale);
            renderer.setColor(color.getAsInt());
            renderer.setShadow(false);
            renderer.setSimulate(false);
            renderer.drawScrolling(
                context.getGraphics(), renderer.line(text.getVisualOrderText()),
                (float) (0.5 - 0.5 * Math.cos(context.getTick() / 40.0)), widget.getArea(), context
            );
        }).tooltipBuilder(tooltip -> tooltip.addLine(text));
    }

    private IWidget createGenerateRow(PanelSyncManager syncManager) {
        var patternSlots = new SlotGroup(PANEL_NAME, 2);
        syncManager.registerSlotGroup(patternSlots);
        return Flow.row()
            .widthRel(1)
            .height(20)
            .childPadding(6)
            .mainAxisAlignment(Alignment.MainAxis.CENTER)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(createPatternSlot(inputInventory, patternSlots, true))
            .child(createEncodeButton(syncManager))
            .child(createPatternSlot(outputInventory, patternSlots, false));
    }

    private static ItemSlot createPatternSlot(CustomItemStackHandler inventory, SlotGroup group, boolean input) {
        var icon = AEMuiStyle.icon(input ? Icon.BACKGROUND_BLANK_PATTERN : Icon.BACKGROUND_ENCODED_PATTERN).asIcon()
            .size(16);
        return new ItemSlot().slot(new ModularSlot(inventory, 0).slotGroup(group).accessibility(input, true))
            .background(AEMuiStyle.SLOT, (context, x, y, width, height, theme) -> {
                if (inventory.getStackInSlot(0).isEmpty()) {
                    icon.draw(context, x, y, width, height, theme);
                }
            }).disableHoverBackground();
    }

    private ButtonWidget<?> createEncodeButton(PanelSyncManager syncManager) {
        return new ButtonWidget<>().size(58, 18)
            .overlay(
                Text.lang(GENERATE_BUTTON).scale(0.8f).shadow(false)
                    .color(() -> encodingError() == null ? 0xFFFFFFFF : 0xFFA0A0A0)
            )
            .background(
                (
                    context, x, y, width, height, theme
                ) -> (encodingError() == null ? AEMuiStyle.BUTTON : AEMuiStyle.BUTTON_DISABLED)
                    .draw(context, x, y, width, height, theme)
            )
            .hoverBackground(
                (
                    context, x, y, width, height, theme
                ) -> (encodingError() == null ? AEMuiStyle.BUTTON_HOVERED : AEMuiStyle.BUTTON_DISABLED)
                    .draw(context, x, y, width, height, theme)
            )
            .onMousePressed((context, button) -> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT || encodingError() != null) {
                    return false;
                }
                syncManager.callSyncedAction(GENERATE_ACTION);
                return true;
            })
            .tooltipAutoUpdate(true).tooltipDynamic(tooltip -> {
                String error = encodingError();
                if (error != null) {
                    tooltip.addLine(Component.translatable(error).withStyle(ChatFormatting.RED));
                }
            });
    }

    private @Nullable String encodingError() {
        if (data.isEmpty()) {
            return EMPTY;
        }
        if (!encodable) {
            return INVALID_ENCODING;
        }
        if (inputInventory.getStackInSlot(0).isEmpty()) {
            return MISSING_PATTERN;
        }
        return outputInventory.getStackInSlot(0).isEmpty() ? null : OUTPUT_OCCUPIED;
    }

    private void onClose(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        giveToPlayer(player, inputInventory.getStackInSlot(0));
        giveToPlayer(player, outputInventory.getStackInSlot(0));
        inputInventory.setStackInSlot(0, ItemStack.EMPTY);
        outputInventory.setStackInSlot(0, ItemStack.EMPTY);
    }

    private boolean setMultiplier(int index, String text) {
        int multiplier;
        try {
            multiplier = Integer.parseInt(text);
        } catch (NumberFormatException ignored) {
            multiplier = 1;
        }
        return data.setMultiplier(index, multiplier);
    }

    private void generatePattern() {
        if (data.isEmpty() || !outputInventory.getStackInSlot(0).isEmpty()) {
            return;
        }

        var input = inputInventory.getStackInSlot(0);
        if (input.isEmpty() || !inputInventory.isItemValid(0, input)) {
            return;
        }

        var encoded = data.compile(level).makeAEProcessingPattern();
        if (encoded.isEmpty()) {
            return;
        }
        if (!outputInventory.insertItem(0, encoded, true).isEmpty()) {
            return;
        }

        outputInventory.insertItem(0, encoded, false);
        inputInventory.extractItem(0, 1, false);
    }

    private void commit(PanelSyncManager syncManager) {
        data.save(stack);
        onSave.accept(stack);
        sendData(syncManager);
    }

    private static void giveToPlayer(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.addItem(stack.copy())) {
            player.drop(stack.copy(), false);
        }
    }
}
