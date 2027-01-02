package org.leodreamer.sftcore.client.particle;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.dimension.space.EuropaPlumes;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class IcePlumeParticle extends TextureSheetParticle {

    private static final int RANGE = 96;
    private static final int FRAMES = 8;
    private final SpriteSet sprites;

    private IcePlumeParticle(
        SpriteSet sprites,
        ClientLevel level,
        double x,
        double y,
        double z,
        double vx,
        double vy,
        double vz
    ) {
        super(level, x, y, z);
        this.sprites = sprites;
        lifetime = random.nextIntBetweenInclusive(24, 36);
        quadSize = 0.32F + random.nextFloat() * 0.40F;
        friction = 0.99F;
        // Open jets do not need a collision sweep for each crystal on every tick.
        hasPhysics = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) > y;
        setParticleSpeed(vx, vy == 0 ? 1 : vy, vz);
        setSprite(sprites.get(0, FRAMES - 1));
    }

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(
            EuropaPlumes.ICE_PLUME,
            sprites -> (type, level, x, y, z, vx, vy, vz) -> new IcePlumeParticle(sprites, level, x, y, z, vx, vy, vz)
        );
    }

    @SubscribeEvent
    public static void emit(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        var level = client.level;
        if (level == null || level.dimension() != SFTDimensions.EUROPA || client.isPaused()) {
            return;
        }
        var detail = client.options.particles().get();
        var camera = client.gameRenderer.getMainCamera();
        if (detail == ParticleStatus.MINIMAL || !camera.isInitialized()) {
            return;
        }
        var eye = camera.getBlockPosition();
        EuropaPlumes.forEachNearby(eye, RANGE, field -> {
            for (var vent : field.vents()) {
                double distance = eye.distSqr(vent);
                if (distance > RANGE * RANGE || field.status(level, vent) != EuropaPlumes.VentStatus.ACTIVE) {
                    continue;
                }
                boolean main = vent.equals(field.mainVent());
                int count = main ? 5 : 2;
                if (detail == ParticleStatus.DECREASED || distance > 64 * 64) {
                    count /= 2;
                }
                float speed = (main ? 1.25F : 0.97F) * field.pressure(level.getGameTime());
                emitJet(level, vent, count, speed);
            }
        });
    }

    private static void emitJet(ClientLevel level, BlockPos vent, int count, float speed) {
        var random = level.random;
        for (int i = 0; i < count; i++) {
            double dx = random.triangle(0, 0.38);
            double dz = random.triangle(0, 0.38);
            // Emission is already range- and detail-limited. Vanilla would discard visible jets beyond 32 blocks.
            level.addParticle(
                EuropaPlumes.ICE_PLUME, true, vent.getX() + 0.5 + dx, vent.getY() + 1.05, vent.getZ() + 0.5 + dz,
                dx * 0.21, speed * (0.75 + random.nextDouble() * 0.5), dz * 0.21
            );
        }
    }

    @Override
    public void tick() {
        xd *= 1.045;
        zd *= 1.045;
        super.tick();
        if (age >= lifetime || yo == y) {
            remove();
            return;
        }
        // SpriteSet normally reaches the last frame only at age == lifetime, when the particle has faded.
        setSprite(sprites.get(age * FRAMES / lifetime, FRAMES - 1));
        alpha = Mth.clamp((lifetime - age) * 4.0F / lifetime, 0, 1);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
