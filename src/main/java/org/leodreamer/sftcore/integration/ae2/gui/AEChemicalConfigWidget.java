package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.gui.chemical.ChemicalGuiHelper;
import org.leodreamer.sftcore.common.machine.trait.chemical.ExportOnlyAEChemicalList;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.gui.AEConfigSyncHandler;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.api.widget.Interactable;
import brachy.modularui.integration.recipeviewer.handlers.GhostIngredientSlot;
import brachy.modularui.screen.viewport.ModularGuiContext;
import brachy.modularui.theme.WidgetThemeEntry;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.Widget;
import mekanism.api.chemical.ChemicalStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Copy version for chemical from {@link com.gregtechceu.gtceu.integration.ae2.gui.AEConfigWidget}
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class AEChemicalConfigWidget extends Widget<AEChemicalConfigWidget>
    implements Interactable, GhostIngredientSlot<ChemicalStack> {

    private static final int CELL_SIZE = 18;
    private static final int PAIR_HEIGHT = CELL_SIZE * 2 + 2;
    private static final int COLUMNS = 8;

    private final ExportOnlyAEChemicalList chemicalHandler;
    private final int slotCount;
    private @Nullable PanelSyncManager syncManager;
    private @Nullable AEConfigSyncHandler configSyncHandler;

    @OnlyIn(Dist.CLIENT)
    private @Nullable AEAmountEditor editor;
    @OnlyIn(Dist.CLIENT)
    private float lastMouseX;
    @OnlyIn(Dist.CLIENT)
    private float lastMouseY;

    public AEChemicalConfigWidget(ExportOnlyAEChemicalList chemicalHandler, int slotCount) {
        this.chemicalHandler = chemicalHandler;
        this.slotCount = slotCount;
    }

    public AEChemicalConfigWidget syncManager(PanelSyncManager syncManager) {
        this.syncManager = syncManager;
        this.configSyncHandler = new AEConfigSyncHandler(chemicalHandler, slotCount);
        syncManager.syncValue("ae_config_display", configSyncHandler);
        return this;
    }

    @Override
    public void onInit() {
        super.onInit();
        getContext().getRecipeViewerSettings().addGhostIngredientSlot(this);
        if (syncManager != null && !isStocking()) {
            editor = new AEAmountEditor(getPanel(), syncManager);
        }
    }

    private boolean isAutoPull() {
        return chemicalHandler.isAutoPull();
    }

    private boolean isStocking() {
        return chemicalHandler.isStocking();
    }

    private int slotX(int index) {
        return (index % COLUMNS) * CELL_SIZE;
    }

    private int slotY(int index) {
        return (index / COLUMNS) * PAIR_HEIGHT;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void draw(ModularGuiContext context, WidgetThemeEntry<?> widgetTheme) {
        lastMouseX = context.getMouseX();
        lastMouseY = context.getMouseY();
        var graphics = context.getGraphics();
        boolean autoPull = isAutoPull();
        boolean stocking = isStocking();

        for (int i = 0; i < slotCount; i++) {
            int x = slotX(i);
            int y = slotY(i);
            drawSlotBackground(context, x, y, autoPull);

            var config = configSyncHandler != null ? configSyncHandler.getClientConfig(i) : null;
            var stock = configSyncHandler != null ? configSyncHandler.getClientStock(i) : null;

            var configChemical = ChemicalGuiHelper.getChemicalStack(config);
            if (!configChemical.isEmpty()) {
                ChemicalGuiHelper.drawChemical(graphics, configChemical, x + 1, y + 1);
                if (!stocking) {
                    ChemicalGuiHelper.drawAmountOverlay(graphics, configChemical.getAmount(), x + 1, y + 1);
                }
            }

            var stockChemical = ChemicalGuiHelper.getChemicalStack(stock);
            if (!stockChemical.isEmpty()) {
                ChemicalGuiHelper.drawChemical(graphics, stockChemical, x + 1, y + 19);
                ChemicalGuiHelper.drawAmountOverlay(graphics, stockChemical.getAmount(), x + 1, y + 19);
            }

            float mouseX = context.getMouseX();
            float mouseY = context.getMouseY();
            if (mouseX >= x && mouseX < x + CELL_SIZE && mouseY >= y && mouseY < y + CELL_SIZE) {
                AEGuiHelper.drawSelectionOverlay(graphics, x + 1, y + 1, 16, 16);
            } else if (
                mouseX >= x && mouseX < x + CELL_SIZE &&
                    mouseY >= y + CELL_SIZE && mouseY < y + CELL_SIZE * 2
            ) {
                AEGuiHelper.drawSelectionOverlay(graphics, x + 1, y + 19, 16, 16);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void drawForeground(ModularGuiContext context) {
        float mouseX = context.getMouseX();
        float mouseY = context.getMouseY();

        for (int i = 0; i < slotCount; i++) {
            int x = slotX(i);
            int y = slotY(i);

            if (mouseX >= x && mouseX < x + CELL_SIZE && mouseY >= y && mouseY < y + CELL_SIZE * 2) {
                var tooltipStack = mouseY < y + CELL_SIZE ?
                    (configSyncHandler != null ? configSyncHandler.getClientConfig(i) : null) :
                    (configSyncHandler != null ? configSyncHandler.getClientStock(i) : null);
                if (ChemicalGuiHelper.getChemicalStack(tooltipStack).isEmpty()) {
                    return;
                }
                ChemicalGuiHelper.renderTooltip(
                    context.getGraphics(),
                    tooltipStack,
                    context.getAbsMouseX(),
                    context.getAbsMouseY()
                );
            }
        }
    }

    @Override
    public Result onMousePressed(int button) {
        double localX = getContext().getMouseX();
        double localY = getContext().getMouseY();

        int slotIndex = getSlotAtLocal(localX, localY);
        if (slotIndex < 0) {
            return Result.IGNORE;
        }

        int y = slotY(slotIndex);
        boolean overConfig = localY < y + CELL_SIZE;

        if (overConfig && !isAutoPull() && syncManager != null) {
            if (button == 1) {
                syncManager.callSyncedAction("ae_config_clear", buf -> buf.writeVarInt(slotIndex));
                return Result.SUCCESS;
            }
            if (button == 0) {
                var config = configSyncHandler != null ? configSyncHandler.getClientConfig(slotIndex) : null;
                var chemical = ChemicalGuiHelper.getChemicalStack(config);
                boolean holdingItem = Minecraft.getInstance().player != null &&
                    !Minecraft.getInstance().player.containerMenu.getCarried().isEmpty();
                if (!chemical.isEmpty() && !holdingItem) {
                    if (editor != null && config != null) {
                        editor.open(slotIndex, config);
                    }
                } else {
                    syncManager.callSyncedAction("ae_config_set", buf -> buf.writeVarInt(slotIndex));
                }
                return Result.SUCCESS;
            }
        }

        return Result.IGNORE;
    }

    @Override
    public boolean onMouseScrolled(double horizontal, double delta) {
        if (isStocking()) {
            return false;
        }

        double localX = getContext().getMouseX();
        double localY = getContext().getMouseY();
        int slotIndex = getSlotAtLocal(localX, localY);
        if (slotIndex < 0 || localY >= slotY(slotIndex) + CELL_SIZE) {
            return false;
        }

        var config = configSyncHandler != null ? configSyncHandler.getClientConfig(slotIndex) : null;
        var chemical = ChemicalGuiHelper.getChemicalStack(config);
        if (chemical.isEmpty() || delta == 0 || syncManager == null) {
            return false;
        }

        return AEAmountEditor.scroll(syncManager, slotIndex, chemical.getAmount(), delta);
    }

    @Override
    public void setGhostIngredient(ChemicalStack ingredient) {
        if (isAutoPull() || syncManager == null || ingredient.isEmpty()) {
            return;
        }
        int slot = getSlotAtLocal(lastMouseX, lastMouseY);
        if (slot < 0) {
            slot = 0;
            while (
                slot < slotCount - 1 && configSyncHandler != null &&
                    configSyncHandler.getClientConfig(slot) != null
            ) {
                slot++;
            }
        }
        int target = slot;
        syncManager.callSyncedAction("ae_config_set_ghost", buf -> {
            buf.writeVarInt(target);
            ChemicalStack.OPTIONAL_STREAM_CODEC.encode(buf, ingredient);
        });
    }

    @Override
    public @Nullable ChemicalStack castGhostIngredientIfValid(Object ingredient) {
        if (isAutoPull() || !areAncestorsEnabled()) {
            return null;
        }
        var chemical = ingredient instanceof ChemicalStack chemicalStack ? chemicalStack :
            ingredient instanceof ItemStack itemStack ? ChemicalGuiHelper.getContainedChemical(itemStack) :
                ChemicalStack.EMPTY;
        return chemical.isEmpty() ? null : chemical;
    }

    @Override
    public Class<ChemicalStack> ingredientClass() {
        return ChemicalStack.class;
    }

    private int getSlotAtLocal(double localX, double localY) {
        for (int i = 0; i < slotCount; i++) {
            int x = slotX(i);
            int y = slotY(i);
            if (localX >= x && localX < x + CELL_SIZE && localY >= y && localY < y + CELL_SIZE * 2) {
                return i;
            }
        }
        return -1;
    }

    @OnlyIn(Dist.CLIENT)
    private void drawSlotBackground(ModularGuiContext context, int x, int y, boolean autoPull) {
        if (autoPull) {
            GTGuiTextures.SLOT_DARK.draw(context, x, y, 18, 18);
            GTGuiTextures.CONFIG_ARROW.draw(context, x, y, 18, 18);
        } else {
            GTGuiTextures.FLUID_SLOT.draw(context, x, y, 18, 18);
            GTGuiTextures.CONFIG_ARROW_DARK.draw(context, x, y, 18, 18);
        }
        GTGuiTextures.SLOT_DARK.draw(context, x, y + 18, 18, 18);
    }
}
