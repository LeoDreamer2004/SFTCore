package org.leodreamer.sftcore.client.renderer.space;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.EuropaStorm;
import org.leodreamer.sftcore.common.dimension.space.MercuryEnvironment;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.io.IOException;
import java.util.List;

/** One fullscreen triangle per sky. Each shader owns its named samplers, not the block atlas or shader slots. */
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
final class SpaceSky extends DimensionSpecialEffects {

    private static final SpaceSky ORBIT = new SpaceSky(
        "orbit", "surface", "clouds", "terminator", "city_lights", "airglow"
    );
    private static final SpaceSky EUROPA = new SpaceSky("europa", "jupiter_bands", "jupiter_shade", "aurora", "sun");
    static final SpaceSky MERCURY = new SpaceSky("mercury", "sky_lut", "sky_x", "sun");

    private final String name;
    private final String[] layers;
    private final Matrix4f inverseViewProjection = new Matrix4f();
    @Nullable
    private ShaderInstance shader;
    private boolean bound;

    private SpaceSky(String name, String... layers) {
        super(Float.NaN, false, SkyType.NONE, false, false);
        this.name = name;
        this.layers = layers;
    }

    @SubscribeEvent
    public static void registerEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(SFTDimensions.LOW_EARTH_ORBIT.location(), ORBIT);
        event.register(SFTDimensions.EUROPA.location(), EUROPA);
        event.register(SFTDimensions.MERCURY.location(), MERCURY);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        for (var sky : List.of(ORBIT, EUROPA, MERCURY)) {
            var id = SFTCore.id("space/" + sky.name);
            event.registerShader(
                new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.POSITION),
                loaded -> {
                    sky.shader = loaded;
                    sky.bound = false;
                }
            );
        }
        MercuryLighting.reload(event.getResourceProvider(), MERCURY.texture("sky_x"));
    }

    private ResourceLocation texture(String layer) {
        String folder = "deep_field".equals(layer) ? "common" : name;
        return SFTCore.id("textures/environment/" + folder + "/" + layer + ".png");
    }

    private void bind(ShaderInstance program, String layer) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(texture(layer));
        if (texture != MissingTextureAtlasSprite.getTexture()) {
            texture.setFilter(true, false);
            boolean wrap = "deep_field".equals(layer);
            RenderSystem.texParameter(
                GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, wrap ? GL11.GL_REPEAT : GL12.GL_CLAMP_TO_EDGE
            );
            RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        }
        program.setSampler(layer, texture);
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof ClientLevel level && level.effects() instanceof SpaceSky sky && sky.bound) {
            var textures = Minecraft.getInstance().getTextureManager();
            textures.release(sky.texture("deep_field"));
            for (var layer : sky.layers) {
                textures.release(sky.texture(layer));
            }
            sky.bound = false;
        }
    }

    @Override
    public boolean renderSky(
        ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera, Matrix4f projection,
        boolean foggy, Runnable setupFog
    ) {
        setupFog.run();
        var program = shader;
        if (program == null || foggy || !canSeeSky(camera)) {
            return true;
        }
        if (!bound) {
            bind(program, "deep_field");
            for (var layer : layers) {
                bind(program, layer);
            }
            bound = true;
        }

        program.safeGetUniform("InverseViewProjection").set(inverseViewProjection.set(projection).mul(view).invert());
        if (this == EUROPA) {
            long time = level.getGameTime();
            var fog = RenderSystem.getShaderFogColor();
            program.safeGetUniform("Horizon").set(fog[0], fog[1], fog[2]);
            // Reduce whole ticks first to preserve interpolation in long-running saves.
            program.safeGetUniform("Longitude").set((time % 6000 + partialTick) / 6000f);
            program.safeGetUniform("AuroraFrame").set((time % 160 + partialTick) / 10f);
            program.safeGetUniform("Storm").set(EuropaStorm.intensity(time));
        } else if (this == MERCURY) {
            program.safeGetUniform("NightFactor").set((float) MercuryEnvironment.nightFactor(camera.getPosition().x));
        }

        RenderSystem.depthMask(false);
        try {
            program.apply();
            var triangle = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
            triangle.addVertex(-1, -1, 0);
            triangle.addVertex(3, -1, 0);
            triangle.addVertex(-1, 3, 0);
            BufferUploader.draw(triangle.buildOrThrow());
        } finally {
            program.clear();
            RenderSystem.depthMask(true);
        }
        return true;
    }

    private static boolean canSeeSky(Camera camera) {
        if (camera.getFluidInCamera() != FogType.NONE) {
            return false;
        }
        return !(camera.getEntity() instanceof LivingEntity entity) ||
            !(entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS));
    }

    @Override
    public void adjustLightmapColors(
        ClientLevel level, float partialTick, float skyDarken, float blockFlicker, float skyLight,
        int blockIndex, int skyIndex, Vector3f colors
    ) {
        if (this == MERCURY) {
            MercuryLighting.adjust(colors, skyLight, blockIndex, skyIndex);
        }
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        return fogColor;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return false;
    }

    @Override
    public float @Nullable [] getSunriseColor(float timeOfDay, float partialTicks) {
        return null;
    }
}
