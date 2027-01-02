package org.leodreamer.sftcore.client.renderer.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.dimension.space.MercuryEnvironment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;

import com.mojang.blaze3d.platform.NativeImage;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

import java.io.IOException;

@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
final class MercuryLighting {

    private static int[] horizon = new int[0];
    private static float night;

    private MercuryLighting() {}

    static void reload(ResourceProvider resources, ResourceLocation texture) throws IOException {
        try (var stream = resources.open(texture); var image = NativeImage.read(stream)) {
            horizon = image.getPixelsRGBA();
        }
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor event) {
        var camera = event.getCamera();
        if (
            !camera.isInitialized() || !(camera.getEntity().level() instanceof ClientLevel level) ||
                level.effects() != SpaceSky.MERCURY ||
                horizon.length == 0 || camera.getFluidInCamera() != FogType.NONE ||
                !level.getFluidState(camera.getBlockPosition()).isEmpty()
        ) {
            return;
        }

        // Match the half-texel offset and edge clamp of the GPU's linear sampler.
        double u = MercuryEnvironment.nightFactor(camera.getPosition().x);
        double x = Mth.clamp(u * horizon.length - 0.5, 0.0, horizon.length - 1.0);
        int index = (int) x;
        float delta = (float) (x - index);
        int left = horizon[index];
        int right = horizon[Math.min(index + 1, horizon.length - 1)];
        event.setRed(Mth.lerp(delta, ABGR32.red(left), ABGR32.red(right)) / 255f);
        event.setGreen(Mth.lerp(delta, ABGR32.green(left), ABGR32.green(right)) / 255f);
        event.setBlue(Mth.lerp(delta, ABGR32.blue(left), ABGR32.blue(right)) / 255f);
    }

    static void adjust(Vector3f colors, float skyLight, int blockIndex, int skyIndex) {
        if (blockIndex == 0 && skyIndex == 0) {
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            double u = MercuryEnvironment.nightFactor(camera.getPosition().x);
            night = (float) Mth.smoothstep(Mth.clamp((u - 0.12) / 0.65, 0, 1));
        }
        // Only subtract from the fixed-noon sky component, never from a lamp's own emission.
        colors.sub(0.85f * skyLight * night, 0.76f * skyLight * night, 0.54f * skyLight * night);
    }
}
