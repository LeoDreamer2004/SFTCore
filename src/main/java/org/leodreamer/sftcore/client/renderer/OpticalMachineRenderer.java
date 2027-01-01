package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.optics.OpticalDevice;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.client.model.machine.IControllerModelRenderer;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import brachy.modularui.drawable.schema.SchemaLevel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.machine.SFTMultiMachines.WAFER_FABRICATION_CENTER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class OpticalMachineRenderer extends DynamicRender<MultiblockControllerMachine, OpticalMachineRenderer>
    implements IControllerModelRenderer {

    public static final DynamicRenderType<MultiblockControllerMachine, OpticalMachineRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(OpticalMachineRenderer::new)
    );

    private final OpticalBeamEffect effect = new OpticalBeamEffect();
    private final Map<WorkableMultiblockMachine, SpindleRotation> spindles = new WeakHashMap<>();

    @Override
    public DynamicRenderType<MultiblockControllerMachine, OpticalMachineRenderer> getType() {
        return TYPE;
    }

    @Override
    public void renderPartModel(
        List<BakedQuad> quads, MultiblockControllerMachine controller, MultiblockPartMachine part,
        Direction frontFacing, @Nullable Direction side, RandomSource rand, ModelData modelData,
        @Nullable RenderType renderType
    ) {
        // GT requests several render layers, but the hatch casing belongs to the cutout pass.
        if (side == null || (renderType != null && renderType != RenderType.cutout())) {
            return;
        }
        var casing = controller.getPartAppearance(part, side, null, null);
        if (casing == null) {
            return;
        }
        // A vertical hatch rotates its texture keys as well. Keep the casing caps aligned with the wall.
        if (frontFacing.getAxis().isHorizontal() && casing == controller.getDefinition().getAppearance().get()) {
            return;
        }
        // GT applies CTM to the combined face after the part's casing has been replaced.
        var model = Minecraft.getInstance().getBlockRenderer().getBlockModel(casing);
        quads.addAll(model.getQuads(casing, side, rand, ModelData.EMPTY, renderType));
    }

    @Override
    public AABB getRenderBoundingBox(MultiblockControllerMachine machine) {
        return new AABB(machine.getBlockPos()).inflate(16);
    }

    @Override
    public boolean shouldRender(MultiblockControllerMachine machine, Vec3 cameraPos) {
        // The spindles remain visible at rest. Preview positions are independent of the player's world camera.
        return machine.isFormed() &&
            (machine.getDefinition() == WAFER_FABRICATION_CENTER.get() ||
                !(machine instanceof WorkableMultiblockMachine workable) || workable.recipeLogic.isWorking()) &&
            (machine.getBlockPos().closerToCenterThan(cameraPos, 64) || machine.getLevel() instanceof SchemaLevel);
    }

    @Override
    public void render(
        MultiblockControllerMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        if (level == null || !(machine instanceof OpticalDevice device)) {
            return;
        }
        var type = machine.getDefinition();
        if (type == WAFER_FABRICATION_CENTER.get() && machine instanceof WorkableMultiblockMachine wafer) {
            var spindle = spindles.computeIfAbsent(wafer, ignored -> new SpindleRotation());
            float angle = spindle.advance(level.getGameTime() + (double) partialTick, wafer.recipeLogic.isWorking());
            renderSpindles(poses, buffers, machine.getFrontFacing(), angle, packedLight, packedOverlay);
            return;
        }
        var ports = device.getOpticalPorts();
        ports.refresh(machine);
        var origin = machine.getBlockPos().getCenter();
        if (type == FREQUENCY_CONVERSION_TOWER.get()) {
            if (!ports.canRoute()) {
                return;
            }
            var input = ports.getInputs().getFirst();
            var output = ports.getOutputs().getFirst();
            if (input.getFlux() > 0 && output.getFlux() > 0) {
                effect.begin(poses.last().pose(), 0.5f, 0.5f, 0.5f);
                effect.beam(
                    buffers.getBuffer(OpticalBeamEffect.LAYER),
                    input.getBlockPos().getCenter().subtract(origin), output.getBlockPos().getCenter().subtract(origin),
                    input.getBand(), OpticalBeamEffect.radius(input.getFlux()),
                    output.getBand(), OpticalBeamEffect.radius(output.getFlux())
                );
            }
            return;
        }
        var front = Vec3.atLowerCornerOf(machine.getFrontFacing().getNormal());
        var up = Vec3.atLowerCornerOf(machine.getUpwardsFacing().getNormal());
        var left = Vec3.atLowerCornerOf(
            RelativeDirection.LEFT
                .getRelativeFacing(machine.getFrontFacing(), machine.getUpwardsFacing()).getNormal()
        );
        var focus = front.scale(-3).add(up.scale(2));
        if (type == TURNING_MIRROR.get() || type == COLLIMATING_STATION.get()) {
            focus = up.subtract(front);
        } else if (type == ACTIVE_BEAM_SPLITTER.get()) {
            focus = up.scale(2).subtract(front);
        } else if (type == MASTER_OSCILLATOR_LASER.get()) {
            // The rear mirror sits five blocks from the cavity center, opposite the output port.
            focus = focus.subtract(left.scale(5));
        } else if (type == LASER_ZONE_REFINER.get()) {
            focus = focus.add(up.scale(2));
            renderFeed(poses, buffers, focus, packedLight, packedOverlay);
        }
        var out = buffers.getBuffer(OpticalBeamEffect.LAYER);
        effect.begin(poses.last().pose(), 0.5f, 0.5f, 0.5f);
        for (var port : ports.getInputs()) {
            if (port.getFlux() == 0) {
                continue;
            }
            var start = port.getBlockPos().getCenter().subtract(origin);
            if (type == INTERFERENCE_WRITER.get()) {
                var bend = start.add(front.scale(4));
                var mirror = bend.add(left.scale(start.dot(left) > 0 ? -1 : 1));
                var lens = mirror.subtract(up);
                beam(out, port, start, bend);
                beam(out, port, bend, mirror);
                beam(out, port, mirror, lens);
                beam(out, port, lens, up.scale(1.5).subtract(front.scale(4)));
            } else if (type == PROJECTION_STEPPER.get()) {
                beam(out, port, start, focus.subtract(up.scale(0.5)));
            } else if (type == LASER_DIRECT_WRITER.get()) {
                var head = focus.add(up.scale(2));
                beam(out, port, start, head);
                beam(out, port, head, focus.subtract(up.scale(0.5)));
            } else if (type == LASER_ANNEALING_FURNACE.get()) {
                var center = focus.add(up);
                beam(out, port, start, center);
                for (int column = -2; column <= 2; column += 2) {
                    var lens = center.add(left.scale(column));
                    if (column != 0) {
                        beam(out, port, center, lens);
                    }
                    beam(out, port, lens, lens.subtract(up.scale(1.5)));
                }
            } else if (type == PHOTOCHEMICAL_REACTION_MODULE.get()) {
                beam(out, port, start, start.subtract(up));
            } else {
                beam(out, port, start, focus);
                if (type == LASER_ZONE_REFINER.get()) {
                    beam(out, port, focus.add(left), focus);
                    beam(out, port, focus.subtract(left), focus);
                    beam(out, port, focus.add(front), focus);
                    beam(out, port, focus.subtract(front), focus);
                }
            }
        }
        for (var port : ports.getOutputs()) {
            if (port.getFlux() > 0) {
                beam(out, port, focus, port.getBlockPos().getCenter().subtract(origin));
            }
        }
    }

    private void beam(VertexConsumer out, OpticalPortMachine port, Vec3 from, Vec3 to) {
        effect.beam(out, from, to, port.getBand(), OpticalBeamEffect.radius(port.getFlux()));
    }

    private static final ModelResourceLocation FEED_ROD = ModelResourceLocation
        .standalone(SFTCore.id("block/optical/silicon_feed_rod"));
    private static final ModelResourceLocation MOLTEN_ZONE = ModelResourceLocation
        .standalone(SFTCore.id("block/optical/molten_zone_active"));
    private static final ModelResourceLocation SPINDLE = ModelResourceLocation
        .standalone(SFTCore.id("block/optical/wafer_dicing_spindle"));

    public static void registerModels(ModelEvent.RegisterAdditional event) {
        event.register(FEED_ROD);
        event.register(MOLTEN_ZONE);
        event.register(SPINDLE);
    }

    private static void renderSpindles(
        PoseStack poses, MultiBufferSource buffers, Direction front, float angle, int light, int overlay
    ) {
        var client = Minecraft.getInstance();
        var renderer = client.getBlockRenderer().getModelRenderer();
        var model = client.getModelManager().getModel(SPINDLE);
        var layer = RenderType.solid();
        var vertices = buffers.getBuffer(layer);

        // In wafer_fabrication_center.mbp the two C mounts flank the optical axis, three back and two up from K.
        poses.pushPose();
        poses.translate(0.5, 2.5, 0.5);
        poses.mulPose(Axis.YP.rotationDegrees(-front.toYRot()));
        for (int x = -1; x <= 1; x += 2) {
            poses.pushPose();
            poses.translate(x, 0, -3);
            poses.mulPose(Axis.YP.rotation(angle));
            poses.translate(-0.5, -0.5, -0.5);
            renderer.renderModel(poses.last(), vertices, null, model, 1, 1, 1, light, overlay, ModelData.EMPTY, layer);
            poses.popPose();
        }
        poses.popPose();
    }

    // The renderer is shared. Each controller keeps its own phase while paused, without retaining unloaded machines.
    private static final class SpindleRotation {

        private double lastFrame = -1;
        private float angle;

        private float advance(double time, boolean working) {
            if (!working) {
                lastFrame = -1;
                return angle;
            }
            if (lastFrame >= 0) {
                // Cap the first step after culling rather than catching up a whole off-screen interval.
                float elapsed = Mth.clamp((float) (time - lastFrame), 0, 2);
                angle = (angle + elapsed * Mth.TWO_PI / 12) % Mth.TWO_PI;
            }
            lastFrame = time;
            return angle;
        }
    }

    private static void renderFeed(PoseStack poses, MultiBufferSource buffers, Vec3 center, int light, int overlay) {
        var client = Minecraft.getInstance();
        var renderer = client.getBlockRenderer().getModelRenderer();
        for (int y = -2; y <= 2; y++) {
            var model = client.getModelManager().getModel(y == 0 ? MOLTEN_ZONE : FEED_ROD);
            var layer = y == 0 ? RenderType.cutout() : RenderType.solid();
            poses.pushPose();
            poses.translate(center.x, center.y + y, center.z);
            renderer.renderModel(
                poses.last(), buffers.getBuffer(layer), null, model, 1, 1, 1,
                y == 0 ? LightTexture.FULL_BRIGHT : light, overlay, ModelData.EMPTY, layer
            );
            poses.popPose();
        }
    }
}
