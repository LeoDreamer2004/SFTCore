package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.machine.multiblock.LargeFusionReactorMachine;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.serialization.MapCodec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

import java.io.IOException;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class LargeFusionReactorRenderer
    extends DynamicRender<LargeFusionReactorMachine, LargeFusionReactorRenderer> {

    public static final DynamicRenderType<LargeFusionReactorMachine, LargeFusionReactorRenderer> TYPE = new DynamicRenderType<>(
        MapCodec.unit(LargeFusionReactorRenderer::new)
    );

    private static ShaderInstance shader;
    // Screen blending keeps the intersecting beams luminous in either draw order.
    private static final RenderStateShard.TransparencyStateShard LIGHT = new RenderStateShard.TransparencyStateShard(
        "fusion_plasma", () -> {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR);
        }, () -> {
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    );
    private static final RenderType PLASMA = RenderType.create(
        SFTCore.MOD_ID + ":large_fusion_reactor", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS,
        65536,
        RenderType.CompositeState.builder()
            .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
            .setTransparencyState(LIGHT)
            .setWriteMaskState(RenderStateShard.COLOR_WRITE)
            .createCompositeState(false)
    );

    private final Cache<LargeFusionReactorMachine, Chamber> chambers = CacheBuilder.newBuilder().weakKeys().build();

    @Override
    public DynamicRenderType<LargeFusionReactorMachine, LargeFusionReactorRenderer> getType() {
        return TYPE;
    }

    @SubscribeEvent
    public static void registerBuffer(RegisterRenderBuffersEvent event) {
        event.registerRenderBuffer(PLASMA);
    }

    @SubscribeEvent
    public static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(
            new ShaderInstance(event.getResourceProvider(), SFTCore.id("large_fusion_reactor"), PLASMA.format()),
            loaded -> shader = loaded
        );
    }

    @Override
    public int getViewDistance() {
        return FusionPlasma.RANGE;
    }

    @Override
    public boolean shouldRenderOffScreen(LargeFusionReactorMachine machine) {
        // The far chamber can be visible without the controller. Chunk builders must not touch the render cache.
        return machine.recipeLogic.isWorking();
    }

    @Override
    public AABB getRenderBoundingBox(LargeFusionReactorMachine machine) {
        return chamber(machine).bounds;
    }

    @Override
    public boolean shouldRender(LargeFusionReactorMachine machine, Vec3 cameraPos) {
        var chamber = chamber(machine);
        int rangeSquared = getViewDistance() * getViewDistance();
        return chamber.tier > 0 && (chamber.screen.distanceToSqr(cameraPos) < rangeSquared ||
            (machine.recipeLogic.isWorking() || chamber.power > 0) &&
                chamber.bounds.distanceToSqr(cameraPos) < rangeSquared);
    }

    @Override
    public void render(
        LargeFusionReactorMachine machine, float partialTick, PoseStack poses, MultiBufferSource buffers,
        int packedLight, int packedOverlay
    ) {
        var level = machine.getLevel();
        var chamber = chamber(machine);
        if (level == null || chamber.tier == 0) {
            return;
        }
        double time = level.getGameTime() + (double) partialTick;
        float power = chamber.advance(time, machine.recipeLogic.isWorking());
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        var eye = camera.subtract(machine.getBlockPos().getCenter()).yRot(chamber.front.toYRot() * Mth.DEG_TO_RAD);
        var matrix = poses.last().pose().mul(chamber.transform, new Matrix4f());
        if (eye.z > 0.5 && chamber.screen.distanceToSqr(camera) < getViewDistance() * getViewDistance()) {
            if (!machine.recipeLogic.isWaiting() && !machine.recipeLogic.isSuspend()) {
                chamber.frame = FusionMonitor.frame(level.getGameTime());
            }
            FusionMonitor.draw(buffers, matrix, machine, chamber.frame);
        }
        if (power > 0) {
            FusionPlasma.draw(buffers.getBuffer(PLASMA), matrix, eye, chamber.tier, time, power);
        }
    }

    private Chamber chamber(LargeFusionReactorMachine machine) {
        var chamber = chambers.getIfPresent(machine);
        var front = machine.getFrontFacing();
        int tier = machine.getModuleTier();
        if (chamber == null || chamber.front != front || chamber.tier != tier) {
            chamber = new Chamber(machine.getBlockPos(), front, tier);
            chambers.put(machine, chamber);
        }
        return chamber;
    }

    private static final class Chamber {

        private final Direction front;
        private final int tier;
        private final Matrix4f transform;
        private final AABB bounds;
        private final AABB screen;
        private int frame;
        private double lastFrame = -1;
        private float power;

        private Chamber(BlockPos pos, Direction front, int tier) {
            this.front = front;
            this.tier = tier;
            transform = new Matrix4f().translation(0.5f, 0.5f, 0.5f).rotateY(-front.toYRot() * Mth.DEG_TO_RAD);
            int width = tier >= 2 ? 33 : 13;
            var right = front.getCounterClockWise();
            screen = AABB.encapsulatingFullBlocks(pos.relative(right, -3).above(), pos.relative(right, 3).above(4));
            bounds = tier == 0 ? new AABB(pos) : AABB.encapsulatingFullBlocks(
                pos.relative(right, width),
                pos.relative(right, -width).relative(front, tier == 3 ? -56 : -15).above(tier == 3 ? 19 : 11)
            );
        }

        private float advance(double time, boolean working) {
            float elapsed = lastFrame < 0 ? 0 : (float) Math.max(0, time - lastFrame);
            power = Mth.clamp(power + elapsed * (working ? 1f / 9 : -1f / 14), 0, 1);
            lastFrame = !working && power == 0 ? -1 : time;
            return power * power * (3 - 2 * power);
        }
    }
}
