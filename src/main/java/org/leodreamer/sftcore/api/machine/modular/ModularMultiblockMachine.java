package org.leodreamer.sftcore.api.machine.modular;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.mui.MachineUIPanelBuilder;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.multiblock.error.PatternError;
import com.gregtechceu.gtceu.api.multiblock.pattern.PatternState;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.RichTooltip;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widgets.ButtonWidget;
import com.mojang.blaze3d.platform.InputConstants;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;

@DataGenScanned
public class ModularMultiblockMachine extends WorkableElectricMultiblockMachine {

    @RegisterLanguage("Current Module Tier: %s")
    private static final String MODULE_TIER = "gui.sftcore.multiblock.module_tier";

    @RegisterLanguage("Recheck Structure and Modules")
    private static final String RECHECK = "gui.sftcore.multiblock.recheck_modules";

    @SyncToClient
    private int moduleTier;
    private long nextRecheck;

    public ModularMultiblockMachine(BlockEntityCreationInfo info) {
        super(info);
    }

    protected ModularMultiblockMachine(BlockEntityCreationInfo info, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
    }

    /** Zero when unformed, otherwise the highest contiguous level built around this controller. */
    public int getModuleTier() {
        return isFormed() ? moduleTier : 0;
    }

    @Override
    public ModularPattern getDefaultStructurePattern() {
        return (ModularPattern) super.getDefaultStructurePattern();
    }

    private void setModuleTier(int tier) {
        if (moduleTier != tier) {
            moduleTier = tier;
            getSyncDataHolder().markClientSyncFieldDirty("moduleTier");
            onModuleTierChanged(tier);
        }
    }

    protected void onModuleTierChanged(int tier) {}

    /** Check constraints spanning the largest complete layout before attaching its parts. */
    protected @Nullable PatternError validateModules(PatternState state) {
        return null;
    }

    @Override
    public void formStructure(String name) {
        var state = getDefaultPatternState();
        if (
            DEFAULT_STRUCTURE.equals(name) && state.getState() == PatternState.CheckState.VALID_UNCACHED &&
                getLevel() instanceof ServerLevel serverLevel
        ) {
            int tier = getDefaultStructurePattern().matchExtensions(serverLevel, this, 1);
            if (tier < moduleTier) {
                // GTM adds chunks after formation but does not prune a still-valid, smaller layout.
                MultiblockWorldSavedData.getOrCreate(serverLevel).removeMapping(state);
            }
            formModules(tier);
            return;
        }
        super.formStructure(name);
    }

    private void formModules(int tier) {
        var state = getDefaultPatternState();
        var error = validateModules(state);
        if (error != null) {
            state.setError(error);
            state.setState(PatternState.CheckState.INVALID_UNCACHED);
            invalidateStructure(DEFAULT_STRUCTURE);
            return;
        }
        if (isFormed() && state.getState() == PatternState.CheckState.VALID_UNCACHED) {
            // A changed layout can lose hatches even when its tier stays the same.
            super.invalidateStructure(DEFAULT_STRUCTURE);
        }
        setModuleTier(tier);
        state.setState(PatternState.CheckState.VALID_UNCACHED);
        super.formStructure(DEFAULT_STRUCTURE);
    }

    @Override
    public void invalidateStructure(String name) {
        if (DEFAULT_STRUCTURE.equals(name)) {
            setModuleTier(0);
        }
        super.invalidateStructure(name);
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (oldFacing != newFacing && getLevel() instanceof ServerLevel) {
            // GTM drops the cache before the block entity receives its new orientation.
            invalidateStructure();
            getDefaultPatternState().setState(PatternState.CheckState.UNINITIALIZED);
            scheduleForNextServerTick(this::checkAndFormStructure);
        }
    }

    @Override
    public void onMachineDestroyed() {
        setModuleTier(0);
        super.onMachineDestroyed();
    }

    /** Only complete modules are tracked by GTM. New construction is picked up on demand. */
    public void recheckModules() {
        if (
            !(getLevel() instanceof ServerLevel serverLevel) || isRemoved() || serverLevel.getGameTime() < nextRecheck
        ) {
            return;
        }
        nextRecheck = serverLevel.getGameTime() + 10;
        refreshActiveBlocks(serverLevel);
        var state = checkDefaultStructurePattern();
        if (!state.getState().isValid()) {
            invalidateStructure(DEFAULT_STRUCTURE);
        } else if (!isFormed() || state.getState() == PatternState.CheckState.VALID_UNCACHED) {
            formStructure(DEFAULT_STRUCTURE);
        } else {
            int tier = getDefaultStructurePattern().matchExtensions(serverLevel, this, moduleTier);
            if (tier == moduleTier) {
                // External conditions can change without changing the structure.
                recipeLogic.updateTickSubscription();
                return;
            }
            formModules(tier);
        }
        MultiblockWorldSavedData.getOrCreate(serverLevel).addMapping(state);
    }

    // GTM ignores coil toggles in block updates, but its manual cache check compares the entire state.
    private void refreshActiveBlocks(ServerLevel level) {
        if (activeBlocks == null) {
            return;
        }
        var cache = getDefaultPatternState().getCache();
        for (long pos : activeBlocks) {
            var info = cache.get(pos);
            if (info != null && info.getBlockState().hasProperty(ACTIVE)) {
                var toggled = info.getBlockState().cycle(ACTIVE);
                if (level.getBlockState(BlockPos.of(pos)) == toggled) {
                    cache.put(pos, info.withBlockState(toggled));
                }
            }
        }
    }

    @Override
    public MachineUIPanelBuilder getPanelBuilder(PosGuiData data, PanelSyncManager syncManager, UISettings settings) {
        syncManager.registerServerSyncedAction(RECHECK, packet -> recheckModules());
        return super.getPanelBuilder(data, syncManager, settings).leftConfigurators(
            buttons -> buttons.child(
                new ButtonWidget<>()
                    .size(18)
                    .overlay(GuiTextures.REFRESH.asIcon().size(16))
                    .tooltip(new RichTooltip().addLine(Text.lang(RECHECK)))
                    .onMousePressed((context, button) -> {
                        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
                            return false;
                        }
                        syncManager.callSyncedAction(RECHECK);
                        return true;
                    })
            )
        );
    }

    @Override
    public List<IWidget> getWidgetsForDisplay(PanelSyncManager syncManager) {
        var widgets = super.getWidgetsForDisplay(syncManager);
        widgets.addFirst(
            Text.dynamic(() -> Component.translatable(MODULE_TIER, getModuleTier()).withStyle(ChatFormatting.GRAY))
                .asWidget().setEnabledIf(widget -> getModuleTier() > 0)
        );
        return widgets;
    }
}
