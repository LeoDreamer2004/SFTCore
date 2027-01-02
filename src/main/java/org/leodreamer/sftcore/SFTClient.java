package org.leodreamer.sftcore;

import org.leodreamer.sftcore.client.gui.StagePlaque;
import org.leodreamer.sftcore.client.gui.WirelessHudOverlay;
import org.leodreamer.sftcore.client.renderer.ChemicalMonitorRenderer;
import org.leodreamer.sftcore.client.renderer.CrystalReactorRenderer;
import org.leodreamer.sftcore.client.renderer.LargeFusionReactorRenderer;
import org.leodreamer.sftcore.client.renderer.LargeImplosionCompressorRenderer;
import org.leodreamer.sftcore.client.renderer.LevitationSmelterRenderer;
import org.leodreamer.sftcore.client.renderer.MagneticFieldRenderer;
import org.leodreamer.sftcore.client.renderer.OpticalFiberRenderer;
import org.leodreamer.sftcore.client.renderer.OpticalMachineRenderer;
import org.leodreamer.sftcore.client.renderer.PulsedPhaseTransitionRenderer;
import org.leodreamer.sftcore.client.renderer.StrokeSignalCasingRenderer;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;
import org.leodreamer.sftcore.common.config.SFTClientConfig;
import org.leodreamer.sftcore.common.machine.multiblock.space.CrewRocketEntity;
import org.leodreamer.sftcore.integration.mek.render.TransmitterVisual;
import org.leodreamer.sftcore.integration.mek.render.WindGeneratorVisual;
import org.leodreamer.sftcore.integration.ponder.SFTPonderPlugin;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;

import com.simibubi.create.content.contraptions.render.ContraptionEntityRenderer;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleEntityVisualizer;
import net.createmod.ponder.foundation.PonderIndex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = SFTCore.MOD_ID, dist = Dist.CLIENT)
public final class SFTClient {

    public SFTClient(IEventBus bus, ModContainer container) {
        DynamicRenderManager.register(SFTCore.id("chemical_monitor"), ChemicalMonitorRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("crystal_reactor"), CrystalReactorRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("large_fusion_reactor"), LargeFusionReactorRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("large_implosion_compressor"), LargeImplosionCompressorRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("pulsed_phase_transition"), PulsedPhaseTransitionRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("containerless_levitation_smelter"), LevitationSmelterRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("magnetic_control_hatch"), MagneticFieldRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("optical_machine"), OpticalMachineRenderer.TYPE);
        DynamicRenderManager.register(SFTCore.id("stroke_signal_casing"), StrokeSignalCasingRenderer.TYPE);
        OpticalFiberBlockEntity.onVisibilityChanged = OpticalFiberRenderer::update;
        container.registerConfig(ModConfig.Type.CLIENT, SFTClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener(OpticalMachineRenderer::registerModels);
        bus.addListener(this::registerHud);
        bus.addListener(this::registerRenderers);
        bus.addListener(this::clientSetup);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CrewRocketEntity.TYPE.get(), ContraptionEntityRenderer::new);
    }

    private void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(SFTCore.id("wireless_hud"), new WirelessHudOverlay());
        event.registerAboveAll(SFTCore.id("stage_plaque"), StagePlaque::render);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            PonderIndex.addPlugin(new SFTPonderPlugin());
            TransmitterVisual.register();
            WindGeneratorVisual.register();
            SimpleEntityVisualizer.builder(CrewRocketEntity.TYPE.get()).factory(ContraptionVisual::new)
                .skipVanillaRender(entity -> false).apply();
        });
    }
}
