package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.client.renderer.MultiblockModelRenderer;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.data.model.builder.MachineModelBuilder;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;

import com.tterrag.registrate.builders.BuilderCallback;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public final class SFTMachineBuilder<M extends MetaMachine>
    extends MachineBuilder<MachineDefinition, M, SFTMachineBuilder<M>> {

    SFTMachineBuilder(GTRegistrate owner, String name, BuilderCallback callback, MachineInstanceFactory<M> factory) {
        super(owner, name, callback, factory);
    }

    public SFTMachineBuilder<M> tooltips(UnaryOperator<SFTTooltipsBuilder> configure) {
        var tips = SFTTooltipsBuilder.machine(getOwner().makeResourceLocation(getName()));
        return tooltips(configure.apply(tips).array());
    }

    public SFTMachineBuilder<M> dynamicModel(Consumer<MachineModelBuilder<BlockModelBuilder>> configure) {
        configureDynamicModel(this, configure);
        return this;
    }

    /** Parts and controllers can both render beyond their own block. Use the model's full bounds for culling. */
    static void configureDynamicModel(
        MachineBuilder<?, ?, ?> builder, Consumer<MachineModelBuilder<BlockModelBuilder>> configure
    ) {
        var model = Objects.requireNonNull(builder.properties().model(), "Configure the machine model first");
        builder.model(model.andThen(configure))
            .hasBER(false)
            .onBlockEntityRegister(type -> {
                if (GTCEu.isClientSide()) {
                    BlockEntityRenderers.register(type, MultiblockModelRenderer::new);
                }
            });
    }
}
