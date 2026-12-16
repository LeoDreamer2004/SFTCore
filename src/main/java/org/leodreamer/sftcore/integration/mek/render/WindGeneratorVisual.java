package org.leodreamer.sftcore.integration.mek.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizerRegistry;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.util.ResourceReloadHolder;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import mekanism.client.render.MekanismRenderer;
import mekanism.common.config.MekanismConfig;
import mekanism.generators.client.model.ModelWindGenerator;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.registries.GeneratorsTileEntityTypes;
import mekanism.generators.common.tile.TileEntityWindGenerator;

import java.util.List;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

/** One stationary tower and one rigid rotor per generator, shared across all orientations. */
@ParametersAreNonnullByDefault
public final class WindGeneratorVisual extends AbstractBlockEntityVisual<TileEntityWindGenerator>
    implements SimpleDynamicVisual {

    private static final ResourceReloadHolder<Parts> MODELS = new ResourceReloadHolder<>(Parts::bake);
    private final TransformedInstance tower;
    private final TransformedInstance rotor;
    private boolean visible = true;
    private float lastAngle = Float.NaN;

    public static void register() {
        var type = GeneratorsTileEntityTypes.WIND_GENERATOR.get();
        if (VisualizerRegistry.getVisualizer(type) == null) {
            SimpleBlockEntityVisualizer.builder(type).factory(WindGeneratorVisual::new).apply();
        }
    }

    private WindGeneratorVisual(VisualizationContext context, TileEntityWindGenerator tile, float partialTick) {
        super(context, tile, partialTick);
        var parts = MODELS.get();
        tower = instancerProvider().instancer(InstanceTypes.TRANSFORMED, parts.tower()).createInstance();
        rotor = instancerProvider().instancer(InstanceTypes.TRANSFORMED, parts.rotor()).createInstance();
        var pose = new PoseStack();
        pose.translate(visualPos.getX() + 0.5, visualPos.getY() + 1.5, visualPos.getZ() + 0.5);
        MekanismRenderer.rotate(pose, tile.getDirection(), 0, 180, 90, 270);
        pose.mulPose(Axis.ZP.rotationDegrees(180));
        tower.setTransform(pose).setChanged();
        rotate(partialTick);
    }

    @Override
    public void beginFrame(Context context) {
        boolean inRange = pos.closerToCenterThan(context.camera().getPosition(), MekanismConfig.client.berRange.get());
        if (visible != inRange) {
            visible = inRange;
            tower.setVisible(visible);
            rotor.setVisible(visible);
        }
        if (visible) {
            rotate(context.partialTick());
        }
    }

    private void rotate(float partialTick) {
        float angle = blockEntity.getAngle();
        if (blockEntity.getActive() && partialTick > 0) {
            angle = (angle + blockEntity.getHeightSpeedRatio() * partialTick) % 360;
        }
        if (lastAngle != angle) {
            lastAngle = angle;
            rotor.setTransform(tower.pose).translate(0, -3, 0).rotateZ(angle * Mth.DEG_TO_RAD).setChanged();
        }
    }

    @Override
    public void updateLight(float partialTick) {
        relight(tower, rotor);
    }

    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        consumer.accept(tower);
        consumer.accept(rotor);
    }

    @Override
    protected void _delete() {
        tower.delete();
        rotor.delete();
    }

    private record Parts(Model tower, Model rotor) {

        private static Parts bake() {
            var root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelWindGenerator.GENERATOR_LAYER);
            var material = SimpleMaterial.builder().texture(MekanismGenerators.rl("render/wind_generator.png"))
                .mipmap(false).build();
            var blades = List.of(
                "blade1a", "blade1b", "blade2a", "blade2b", "blade3a", "blade3b",
                "bladeCap", "bladeCenter"
            );
            var tower = new ModelVertices();
            var rotor = new ModelVertices();
            var pose = new PoseStack();
            for (var name : blades) {
                root.getChild(name).visible = false;
            }
            root.render(pose, tower, 0, OverlayTexture.NO_OVERLAY);
            // Mekanism's animation reverses the second and third blade angles relative to the layer pose.
            // Bake angle zero around the common hub at y = -48 model pixels.
            pose.translate(0, 3, 0);
            for (var name : blades) {
                var part = root.getChild(name);
                part.visible = true;
                if (name.startsWith("blade2")) {
                    part.zRot -= 120 * Mth.DEG_TO_RAD;
                } else if (name.startsWith("blade3")) {
                    part.zRot += 120 * Mth.DEG_TO_RAD;
                }
                part.render(pose, rotor, 0, OverlayTexture.NO_OVERLAY);
            }
            return new Parts(tower.build(material), rotor.build(material));
        }
    }
}
