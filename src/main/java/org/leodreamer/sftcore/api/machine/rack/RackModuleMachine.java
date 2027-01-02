package org.leodreamer.sftcore.api.machine.rack;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.multiblock.MultiblockWorldSavedData;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** An independently formed machine that can work only in a single compatible host's socket. */
public class RackModuleMachine<H extends MultiblockControllerMachine> extends WorkableElectricMultiblockMachine {

    private final Class<H> hostType;
    private final List<ModuleRack> racks = new ArrayList<>(1);

    public RackModuleMachine(BlockEntityCreationInfo info, Class<H> hostType) {
        super(info);
        this.hostType = hostType;
    }

    protected RackModuleMachine(BlockEntityCreationInfo info, Class<H> hostType, RecipeLogic recipeLogic) {
        super(info, recipeLogic);
        this.hostType = hostType;
    }

    final boolean accepts(MultiblockControllerMachine host) {
        return host != this && hostType.isInstance(host);
    }

    /** Server-side only. Overlapping hosts cannot share a module, regardless of formation order. */
    @Nullable
    public final H getHost() {
        var rack = getRack();
        return rack == null ? null : hostType.cast(rack.getMachine());
    }

    @Nullable
    private ModuleRack getRack() {
        if (racks.size() != 1) {
            return null;
        }
        var rack = racks.getFirst();
        return rack.contains(this) ? rack : null;
    }

    final void mount(ModuleRack rack) {
        racks.add(rack);
        refreshConnection();
    }

    final void unmount(ModuleRack rack) {
        racks.remove(rack);
        refreshConnection();
    }

    final void refreshConnection() {
        if (isRemoved()) {
            return;
        }
        var logic = getRecipeLogic();
        getRecipeVersions().inputVersion++;
        logic.markLastRecipeDirty();
        if (logic.isWorking() && !isRecipeLogicAvailable()) {
            // Keep the paid inputs and progress. GT unsubscribes the waiting logic until reconnection.
            logic.setStatus(RecipeLogic.Status.WAITING);
        } else {
            logic.updateTickSubscription();
        }
        onRackChanged();
    }

    /** Refresh non-recipe services when a host is attached, detached or switched. */
    protected void onRackChanged() {}

    @Override
    public boolean isRecipeLogicAvailable() {
        var rack = getRack();
        return rack != null && rack.isEnabled() && getDefaultPatternState().isFormed() &&
            super.isRecipeLogicAvailable();
    }

    @Override
    public boolean beforeWorking(@Nullable GTRecipe recipe) {
        return isRecipeLogicAvailable() && super.beforeWorking(recipe);
    }

    @Override
    public void onRotated(Direction oldFacing, Direction newFacing) {
        super.onRotated(oldFacing, newFacing);
        if (oldFacing != newFacing) {
            ModuleRack.recheckAfterRotation(this);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleForNextServerTick(this::findRacks);
    }

    private void findRacks() {
        if (isRemoved() || !(getLevel() instanceof ServerLevel level)) {
            return;
        }
        // The host chunk may have stayed loaded while this module was unloaded.
        var structures = MultiblockWorldSavedData.getOrCreate(level);
        for (var pattern : structures.getPatternsInChunk(new ChunkPos(getBlockPos()))) {
            var host = pattern.getController();
            if (host == null || !pattern.isFormed() || pattern != host.getDefaultPatternState()) {
                continue;
            }
            var rack = host.getTrait(ModuleRack.class);
            if (rack != null) {
                rack.attach(this);
            }
        }
        if (racks.isEmpty()) {
            refreshConnection();
        }
    }

    @Override
    public void onUnload() {
        for (var rack : List.copyOf(racks)) {
            rack.detach(this);
        }
        super.onUnload();
    }
}
