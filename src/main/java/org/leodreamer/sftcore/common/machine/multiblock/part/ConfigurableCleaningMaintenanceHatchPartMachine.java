package org.leodreamer.sftcore.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.BlockEntityCreationInfo;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.machine.trait.CleanroomProviderTrait;
import com.gregtechceu.gtceu.common.machine.trait.CleanroomReceiverTrait;

import net.minecraft.MethodsReturnNonnullByDefault;

import lombok.Getter;

import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.LuV;
import static com.gregtechceu.gtceu.api.GTValues.ZPM;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class ConfigurableCleaningMaintenanceHatchPartMachine
    extends ConfigurableAutoMaintenanceHatchPartMachine {

    private final CleanroomProviderTrait cleanroomProvider;

    @Getter
    private final CleanroomType cleanroomType;

    public ConfigurableCleaningMaintenanceHatchPartMachine(
        BlockEntityCreationInfo info,
        CleanroomType cleanroomType
    ) {
        super(info, tierFor(cleanroomType));
        this.cleanroomType = cleanroomType;
        // GTM checks exact membership. A sterile room alone cannot satisfy a standard recipe.
        var providedTypes = cleanroomType == CleanroomType.STERILE_CLEANROOM ?
            Set.of(CleanroomType.CLEANROOM, CleanroomType.STERILE_CLEANROOM) : Set.of(cleanroomType);
        cleanroomProvider = attachTrait(new CleanroomProviderTrait(providedTypes));
        cleanroomProvider.setActive(true);
    }

    public static int tierFor(CleanroomType cleanroomType) {
        return cleanroomType == CleanroomType.STERILE_CLEANROOM ? ZPM : LuV;
    }

    @Override
    public void addedToController(MultiblockControllerMachine controller, String name) {
        super.addedToController(controller, name);
        controller.getTraitOptional(CleanroomReceiverTrait.class)
            .ifPresent(t -> t.setCleanroomProvider(cleanroomProvider));
    }

    @Override
    public void removedFromController(MultiblockControllerMachine controller) {
        super.removedFromController(controller);
        controller.getTraitOptional(CleanroomReceiverTrait.class)
            .ifPresent(CleanroomReceiverTrait::removeCleanroom);
    }
}
