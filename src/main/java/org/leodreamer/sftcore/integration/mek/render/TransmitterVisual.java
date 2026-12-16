package org.leodreamer.sftcore.integration.mek.render;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.config.SFTClientConfig;
import org.leodreamer.sftcore.common.data.SFTBlockEntities;
import org.leodreamer.sftcore.integration.IntegrateMods;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;

import dev.engine_room.flywheel.api.backend.Backend;
import dev.engine_room.flywheel.api.backend.BackendManager;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.visual.AbstractVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import mekanism.api.MekanismAPI;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.ModelRenderer;
import mekanism.common.config.MekanismConfig;
import mekanism.common.registries.MekanismTileEntityTypes;
import mekanism.common.tile.transmitter.TileEntityMechanicalPipe;
import mekanism.common.tile.transmitter.TileEntityPressurizedTube;
import mekanism.common.tile.transmitter.TileEntityTransmitter;
import mekanism.common.tile.transmitter.TileEntityUniversalCable;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Flywheel owns the visuals. Only the render thread may read networks and bake Mekanism models. */
public final class TransmitterVisual extends AbstractVisual implements BlockEntityVisual<TileEntityTransmitter> {

    private static final ResourceLocation INDIRECT = ResourceLocation
        .fromNamespaceAndPath(IntegrateMods.FLYWHEEL, "indirect");
    private static final ResourceLocation IRIS_INSTANCING = ResourceLocation
        .fromNamespaceAndPath(IntegrateMods.IRIS_FLYWHEEL_COMPAT, "iris_instancing");
    private static final ConcurrentHashMap<TileEntityTransmitter, TransmitterVisual> LIVE = new ConcurrentHashMap<>();
    private static Backend lastBackend;
    private static volatile boolean invalidated;
    private static boolean active;
    private static boolean failed;
    private final TileEntityTransmitter tile;
    private OrientedInstance instance;
    private TextureAtlasSprite sprite;
    private int shape;
    private int stage;
    private int color;
    private int light;

    public static void register() {
        register(MekanismTileEntityTypes.BASIC_MECHANICAL_PIPE.get());
        register(MekanismTileEntityTypes.ADVANCED_MECHANICAL_PIPE.get());
        register(MekanismTileEntityTypes.ELITE_MECHANICAL_PIPE.get());
        register(MekanismTileEntityTypes.ULTIMATE_MECHANICAL_PIPE.get());
        register(SFTBlockEntities.PRISMATIC_MECHANICAL_PIPE.get());
        register(MekanismTileEntityTypes.BASIC_PRESSURIZED_TUBE.get());
        register(MekanismTileEntityTypes.ADVANCED_PRESSURIZED_TUBE.get());
        register(MekanismTileEntityTypes.ELITE_PRESSURIZED_TUBE.get());
        register(MekanismTileEntityTypes.ULTIMATE_PRESSURIZED_TUBE.get());
        register(MekanismTileEntityTypes.BASIC_UNIVERSAL_CABLE.get());
        register(MekanismTileEntityTypes.ADVANCED_UNIVERSAL_CABLE.get());
        register(MekanismTileEntityTypes.ELITE_UNIVERSAL_CABLE.get());
        register(MekanismTileEntityTypes.ULTIMATE_UNIVERSAL_CABLE.get());
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, TransmitterVisual::prepare);
        NeoForge.EVENT_BUS.addListener(TransmitterVisual::unload);
    }

    private static void unload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            // Flywheel will delete the instances as its level manager shuts down.
            LIVE.values().removeIf(visual -> visual.level == event.getLevel());
        }
    }

    private static <T extends TileEntityTransmitter> void register(BlockEntityType<T> type) {
        if (VisualizerRegistry.getVisualizer(type) == null) {
            // Keep the normal renderer available until the instance is actually resident.
            SimpleBlockEntityVisualizer.builder(type).factory(TransmitterVisual::new).neverSkipVanillaRender().apply();
        }
    }

    private TransmitterVisual(VisualizationContext context, TileEntityTransmitter tile, float partialTick) {
        super(context, tile.getLevel(), partialTick);
        this.tile = tile;
        if (level == Minecraft.getInstance().level) {
            LIVE.put(tile, this);
        }
    }

    public static boolean isInstanced(TileEntityTransmitter tile) {
        if (!active) {
            return false;
        }
        var visual = LIVE.get(tile);
        return visual != null && visual.instance != null;
    }

    public static void invalidateModels() {
        invalidated = true;
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {}

    @Override
    protected synchronized void _delete() {
        LIVE.remove(tile, this);
        clear();
    }

    private synchronized void clear() {
        if (instance != null) {
            instance.delete();
            instance = null;
            sprite = null;
        }
    }

    private static void prepare(RenderFrameEvent.Pre event) {
        var backend = BackendManager.currentBackend();
        if (invalidated || backend != lastBackend) {
            lastBackend = backend;
            invalidated = false;
            failed = false;
            LIVE.values().forEach(TransmitterVisual::clear);
            TransmitterMesh.reset();
        }
        var mc = Minecraft.getInstance();
        // Translucent contents require an order-independent transparency pass.
        var backendId = Backend.REGISTRY.getId(backend);
        boolean available = !failed && mc.level != null && !LIVE.isEmpty() &&
            (INDIRECT.equals(backendId) || IRIS_INSTANCING.equals(backendId)) &&
            VisualizationManager.supportsVisualization(mc.level) && !MekanismConfig.client.opaqueTransmitters.get();
        boolean pipes = available && SFTClientConfig.MECHANICAL_PIPES.getAsBoolean();
        boolean tubes = available && SFTClientConfig.PRESSURIZED_TUBES.getAsBoolean();
        boolean cables = available && SFTClientConfig.UNIVERSAL_CABLES.getAsBoolean();
        if (!pipes && !tubes && !cables) {
            if (active) {
                LIVE.values().forEach(TransmitterVisual::clear);
                active = false;
            }
            return;
        }
        active = true;
        var camera = mc.gameRenderer.getMainCamera().getPosition();
        int range = MekanismConfig.client.berRange.get();
        try {
            for (var visual : LIVE.values()) {
                visual.sync(mc, camera, range, pipes, tubes, cables);
            }
        } catch (RuntimeException exception) {
            active = false;
            failed = true;
            LIVE.values().forEach(TransmitterVisual::clear);
            SFTCore.LOGGER.error("Falling back to Mekanism rendering on backend {}", backendId, exception);
        }
    }

    private synchronized void sync(Minecraft mc, Vec3 camera, int range, boolean pipes, boolean tubes, boolean cables) {
        if (deleted || tile.isRemoved() || level != mc.level || !tile.getBlockPos().closerToCenterThan(camera, range)) {
            clear();
            return;
        }
        switch (tile) {
            case TileEntityMechanicalPipe pipe when pipes -> {
                var network = pipe.getTransmitter().getTransmitterNetwork();
                if (
                    network != null && network.currentScale > 0 && !network.lastFluid.isEmpty() &&
                        !network.fluidTank.isEmpty()
                ) {
                    var fluid = network.lastFluid;
                    int fill = Math.max(3, ModelRenderer.getStage(fluid, 100, network.currentScale));
                    int brightness = LevelRenderer.getLightColor(level, tile.getBlockPos());
                    updateModel(
                        MekanismRenderer.getFluidTexture(fluid, MekanismRenderer.FluidTextureType.STILL), fill,
                        MekanismRenderer.getColorARGB(fluid, network.currentScale),
                        MekanismRenderer.calculateGlowLight(brightness, fluid)
                    );
                    return;
                }
            }
            case TileEntityPressurizedTube tube when tubes -> {
                var network = tube.getTransmitter().getTransmitterNetwork();
                if (
                    network != null && network.currentScale > 0 &&
                        !network.lastChemical.is(MekanismAPI.EMPTY_CHEMICAL_KEY) &&
                        !network.getChemicalTank().isEmpty()
                ) {
                    int tint = MekanismRenderer.getTint(network.lastChemical);
                    int alpha = (int) (255 * Math.max(0.2F, network.currentScale));
                    updateModel(
                        MekanismRenderer.getChemicalTexture(network.lastChemical), 0,
                        FastColor.ARGB32.color(alpha, tint), LightTexture.FULL_BRIGHT
                    );
                    return;
                }
            }
            case TileEntityUniversalCable cable when cables -> {
                var network = cable.getTransmitter().getTransmitterNetwork();
                if (network != null && network.currentScale > 0) {
                    updateModel(
                        MekanismRenderer.energyIcon, 0,
                        FastColor.ARGB32.color((int) (255 * network.currentScale), 0xFFFFFF), LightTexture.FULL_BRIGHT
                    );
                    return;
                }
            }
            default -> {}
        }
        clear();
    }

    private void updateModel(TextureAtlasSprite icon, int fill, int argb, int brightness) {
        int key = TransmitterModel.connectionKey(tile);
        if (instance == null || key != shape || sprite != icon || stage != fill) {
            clear();
            var model = TransmitterMesh.get(tile, icon, key, fill);
            if (model == null) {
                return;
            }
            shape = key;
            sprite = icon;
            stage = fill;
            var pos = tile.getBlockPos();
            var origin = renderOrigin();
            instance = instancerProvider().instancer(InstanceTypes.ORIENTED, model).createInstance();
            instance.position(pos.getX() - origin.getX(), pos.getY() - origin.getY(), pos.getZ() - origin.getZ());
        } else if (argb == color && brightness == light) {
            return;
        }
        color = argb;
        light = brightness;
        instance.colorArgb(color);
        instance.light(light);
        instance.setChanged();
    }
}
