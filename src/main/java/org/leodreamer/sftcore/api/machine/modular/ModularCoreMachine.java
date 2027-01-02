package org.leodreamer.sftcore.api.machine.modular;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.capability.IControllable;
import com.gregtechceu.gtceu.api.sync_system.annotations.SaveField;
import com.gregtechceu.gtceu.api.sync_system.annotations.SyncToClient;

import lombok.Getter;

/** Owns the network switch, not the recipe logic of the connected machines. */
public abstract class ModularCoreMachine extends ModularUnitMachine implements IControllable {

    @Getter
    @SaveField
    @SyncToClient
    private boolean workingEnabled = true;

    protected ModularCoreMachine(BlockEntityCreationInfo info, ModularLink link) {
        super(info, link);
    }

    @Override
    public void setWorkingEnabled(boolean enabled) {
        if (workingEnabled == enabled || isRemote()) {
            return;
        }
        workingEnabled = enabled;
        getSyncDataHolder().markClientSyncFieldDirty("workingEnabled");
        setChanged();
        link.setCoreEnabled(enabled);
    }
}
