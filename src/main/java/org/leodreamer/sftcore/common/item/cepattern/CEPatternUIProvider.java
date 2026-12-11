package org.leodreamer.sftcore.common.item.cepattern;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.jei.gui.CEPatternJeiViewer;

import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.client.gui.Icon;
import appeng.core.definitions.AEItems;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.utils.Alignment;
import brachy.modularui.utils.Color;
import brachy.modularui.value.StringValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.SingleChildWidget;
import brachy.modularui.widgets.ItemDisplayWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.SlotGroupWidget;
import brachy.modularui.widgets.TextWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.slot.ItemSlot;
import brachy.modularui.widgets.slot.ModularSlot;
import brachy.modularui.widgets.slot.SlotGroup;

import java.util.function.Consumer;
import java.util.regex.Pattern;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class CEPatternUIProvider {

    @RegisterLanguage("Recipe ID")
    public static final String RECIPE_ID = "item.sftcore.create_encapsulation_pattern.recipe_id";

    @RegisterLanguage("Add")
    public static final String ADD = "item.sftcore.create_encapsulation_pattern.add";

    @RegisterLanguage("No Create recipes added")
    public static final String EMPTY = "item.sftcore.create_encapsulation_pattern.empty";

    @RegisterLanguage("Generate Pattern")
    public static final String GENERATE = "item.sftcore.create_encapsulation_pattern.generate";

    @RegisterLanguage("Generate")
    public static final String GENERATE_BUTTON = "item.sftcore.create_encapsulation_pattern.generate.button";

    @RegisterLanguage("View")
    public static final String VIEW = "item.sftcore.create_encapsulation_pattern.view";

    public static final String PANEL_NAME = "create_encapsulation_pattern";
    public static final String ADD_RECIPE_ACTION = "ce_pattern_add_recipe";
    private static final String REMOVE_RECIPE_ACTION = "ce_pattern_remove_recipe";
    private static final String SET_MULTIPLIER_ACTION = "ce_pattern_set_multiplier";
    private static final String GENERATE_ACTION = "ce_pattern_generate";
    private static final String DATA_ACTION = "ce_pattern_data";
    private static final Pattern RECIPE_ID_PATTERN = Pattern.compile("[a-z0-9_./:-]*");

    private final Level level;
    private final ItemStack stack;
    private final Consumer<ItemStack> onSave;
    private CEPatternData data;
    private final SingleChildWidget<?> recipeList = new SingleChildWidget<>().widthRel(1).height(112);
    private final CustomItemStackHandler inputInventory = new CustomItemStackHandler(1);
    private final CustomItemStackHandler outputInventory = new CustomItemStackHandler(1);
    private String recipeIdText = "";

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
            recipeList.child(createStepList(syncManager));
        } else {
            syncManager.addOpenListener(player -> sendData(syncManager));
        }

        return ModularPanel.defaultPanel(PANEL_NAME, 230, 276)
            .background(AEMuiStyle.PANEL)
            .child(
                Flow.column()
                    .margin(6)
                    .childPadding(4)
                    .widthRel(1)
                    .heightRel(1)
                    .child(
                        Text.of(stack.getHoverName()).color(AEMuiStyle::textColor).shadow(false)
                            .asWidget().widthRel(1).height(14).textAlign(Alignment.Center)
                    )
                    .child(createRecipeIdRow(syncManager))
                    .child(recipeList)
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
            data = updated;
            if (rebuild) {
                recipeList.child(createStepList(syncManager));
            }
        });
    }

    private void sendData(PanelSyncManager syncManager) {
        syncManager.callSyncedAction(DATA_ACTION, packet -> CEPatternData.STREAM_CODEC.encode(packet, data));
    }

    private IWidget createRecipeIdRow(PanelSyncManager syncManager) {
        return Flow.row()
            .widthRel(1)
            .height(20)
            .childPadding(4)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(Text.lang(RECIPE_ID).color(AEMuiStyle::textColor).shadow(false).asWidget().width(52))
            .child(
                AEMuiStyle.textField()
                    .width(126)
                    .height(18)
                    .value(new StringValue.Dynamic(() -> recipeIdText, text -> recipeIdText = text))
                    .setPattern(RECIPE_ID_PATTERN)
                    .setMaxLength(128)
            )
            .child(AEMuiStyle.button(32, Text.lang(ADD).scale(0.8f), () -> {
                var id = ResourceLocation.tryParse(recipeIdText);
                if (id != null) {
                    syncManager.callSyncedAction(ADD_RECIPE_ACTION, buf -> buf.writeResourceLocation(id));
                }
            }));
    }

    private IWidget createStepList(PanelSyncManager syncManager) {
        var list = new ListWidget<>()
            .widthRel(1)
            .heightRel(1)
            .padding(4)
            .crossAxisAlignment(Alignment.CrossAxis.START)
            .background(AEMuiStyle.INSET);
        if (data.recipeIds().isEmpty()) {
            list.child(
                new TextWidget<>(Text.lang(EMPTY).color(AEMuiStyle::textColor).shadow(false)).height(18).margin(3)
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
        var recipe = CERecipeStep.fromId(id, level).orElse(null);
        var icon = recipe == null ? SFTItems.CREATE_ENCAPSULATION_PATTERN.asStack() : recipe.machineIcon().copy();
        var multiplier = new StringValue.Dynamic(
            () -> Integer.toString(data.multipliers().get(index)),
            text -> syncManager.callSyncedAction(SET_MULTIPLIER_ACTION, buf -> {
                buf.writeVarInt(index);
                buf.writeUtf(text);
            })
        );

        return Flow.row()
            .widthRel(1)
            .height(24)
            .marginBottom(2)
            .padding(3, 2)
            .childPadding(3)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .background(AEMuiStyle.BUTTON_DISABLED)
            .child(
                new ItemDisplayWidget().item(icon)
                    .background(AEMuiStyle.SLOT).disableHoverBackground()
                    .tooltipBuilder(tooltip -> tooltip.addFromItem(icon))
            )
            .child(
                Text.of(recipe == null ? Component.literal(id.toString()) : recipe.typeName())
                    .color(Color.WHITE.main).shadow(true).scale(0.8f)
                    .asWidget().expanded().height(18).textAlign(Alignment.CenterLeft)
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
                AEMuiStyle.button(32, Text.lang(VIEW).scale(0.8f), () -> CEPatternJeiViewer.openRecipe(id))
                    .tooltip(
                        recipe == null ? new RichTooltip().addLine(Component.literal(id.toString())) :
                            new RichTooltip().addDrawableLine(
                                CEPatternRecipePreview.create(recipe, () -> data.multipliers().get(index))
                            )
                    )
            )
            .child(
                AEMuiStyle.button(
                    16, AEMuiStyle.icon(Icon.CLEAR).asIcon().size(8),
                    () -> syncManager.callSyncedAction(REMOVE_RECIPE_ACTION, buf -> buf.writeVarInt(index))
                )
            );
    }

    private IWidget createGenerateRow(PanelSyncManager syncManager) {
        var patternSlots = new SlotGroup("ce_patterns", 2);
        syncManager.registerSlotGroup(patternSlots);
        var patternIcon = AEMuiStyle.icon(Icon.BACKGROUND_BLANK_PATTERN).asIcon().size(16);
        return Flow.row()
            .widthRel(1)
            .height(26)
            .childPadding(4)
            .crossAxisAlignment(Alignment.CrossAxis.CENTER)
            .child(Text.lang(GENERATE).color(AEMuiStyle::textColor).shadow(false).asWidget().width(68))
            .child(
                new ItemSlot()
                    .slot(new ModularSlot(inputInventory, 0).slotGroup(patternSlots))
                    .background(AEMuiStyle.SLOT, (context, x, y, width, height, theme) -> {
                        if (inputInventory.getStackInSlot(0).isEmpty()) {
                            patternIcon.draw(context, x, y, width, height, theme);
                        }
                    }).disableHoverBackground()
            )
            .child(AEMuiStyle.icon(Icon.ARROW_RIGHT).asWidget().size(16))
            .child(
                new ItemSlot()
                    .slot(new ModularSlot(outputInventory, 0).accessibility(false, true).slotGroup(patternSlots))
                    .background(AEMuiStyle.SLOT).disableHoverBackground()
            )
            .child(
                AEMuiStyle.button(
                    54, Text.lang(GENERATE_BUTTON).scale(0.8f),
                    () -> syncManager.callSyncedAction(GENERATE_ACTION)
                )
            );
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
