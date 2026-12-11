package org.leodreamer.sftcore.common.data.machine;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.level.ItemLike;

import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;

import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMachineBuilders {

    private SFTMachineBuilders() {}

    public static <D extends MachineDefinition, M extends MetaMachine,
        S extends MachineBuilder<D, M, S>> NonNullUnaryOperator<S> tooltips(
            UnaryOperator<SFTTooltipsBuilder> configure
        ) {
        return builder -> builder
            .tooltips(configure.apply(SFTTooltipsBuilder.machine(SFTCore.id(builder.getName()))).list());
    }

    public static <
        M extends MultiblockControllerMachine> NonNullUnaryOperator<MultiblockMachineBuilder<M>> recoverAsh() {
        return builder -> builder
            .recoveryItems(() -> new ItemLike[] { ChemicalHelper.getItemOrThrow(TagPrefix.dustTiny, GTMaterials.Ash) });
    }
}
