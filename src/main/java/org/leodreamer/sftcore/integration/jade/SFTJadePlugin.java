package org.leodreamer.sftcore.integration.jade;

import org.leodreamer.sftcore.common.machine.multiblock.part.LinkedCWUHatchPartMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.TeamCWUHatchPartMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.WildcardMEPatternBufferPartMachine;
import org.leodreamer.sftcore.integration.jade.provider.ChemicalRecipeOutputProvider;
import org.leodreamer.sftcore.integration.jade.provider.ConfigurableMaintenanceHatchProvider;
import org.leodreamer.sftcore.integration.jade.provider.MachineTickTimeProvider;
import org.leodreamer.sftcore.integration.jade.provider.MultiblockErrorProvider;
import org.leodreamer.sftcore.integration.jade.provider.PatternContainerProvider;
import org.leodreamer.sftcore.integration.jade.provider.WirelessCWUProvider;
import org.leodreamer.sftcore.integration.jade.provider.WirelessEnergyProvider;
import org.leodreamer.sftcore.integration.jade.provider.WirelessOpticalComputationHatchProvider;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import appeng.block.AEBaseEntityBlock;
import appeng.blockentity.AEBaseBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class SFTJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(MultiblockErrorProvider.INSTANCE, MultiblockControllerMachine.class);
        registration.registerBlockDataProvider(MachineTickTimeProvider.INSTANCE, MetaMachine.class);
        // Energy covers may be attached to any GTM machine.
        registration.registerBlockDataProvider(WirelessEnergyProvider.INSTANCE, MetaMachine.class);
        registration.registerBlockDataProvider(WirelessCWUProvider.INSTANCE, TeamCWUHatchPartMachine.class);
        registration
            .registerBlockDataProvider(
                WirelessOpticalComputationHatchProvider.INSTANCE, LinkedCWUHatchPartMachine.class
            );
        registration.registerBlockDataProvider(
            ConfigurableMaintenanceHatchProvider.INSTANCE, MaintenanceHatchPartMachine.class
        );
        registration.registerBlockDataProvider(PatternContainerProvider.INSTANCE, AEBaseBlockEntity.class);
        registration.registerBlockDataProvider(PatternContainerProvider.INSTANCE, MEPatternBufferPartMachine.class);
        registration
            .registerBlockDataProvider(PatternContainerProvider.INSTANCE, WildcardMEPatternBufferPartMachine.class);
        registration.registerBlockDataProvider(ChemicalRecipeOutputProvider.INSTANCE, MetaMachine.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(MultiblockErrorProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(MachineTickTimeProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(WirelessEnergyProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(WirelessCWUProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(WirelessOpticalComputationHatchProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(ConfigurableMaintenanceHatchProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(PatternContainerProvider.INSTANCE, MetaMachineBlock.class);
        registration.registerBlockComponent(PatternContainerProvider.INSTANCE, AEBaseEntityBlock.class);
        registration.registerBlockComponent(ChemicalRecipeOutputProvider.INSTANCE, MetaMachineBlock.class);
    }
}
