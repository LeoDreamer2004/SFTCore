package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.tterrag.registrate.builders.BuilderCallback;

import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMachineBuilder<M extends MetaMachine>
    extends MachineBuilder<MachineDefinition, M, SFTMachineBuilder<M>> {

    SFTMachineBuilder(GTRegistrate owner, String name, BuilderCallback callback, MachineInstanceFactory<M> factory) {
        super(owner, name, callback, factory);
    }

    public SFTMachineBuilder<M> tooltips(UnaryOperator<SFTTooltipsBuilder> configure) {
        var tips = SFTTooltipsBuilder.machine(getOwner().makeResourceLocation(getName()));
        return tooltips(configure.apply(tips).array());
    }
}
