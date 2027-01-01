package org.leodreamer.sftcore.client.renderer;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.data.SFTItems;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField;
import org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticFields;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines.CONTAINERLESS_LEVITATION_SMELTER;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTOpticalMachines.LASER_ZONE_REFINER;
import static org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile.GRADIENT;
import static org.leodreamer.sftcore.common.machine.multiblock.magnetic.FieldProfile.UNIFORM;
import static org.leodreamer.sftcore.common.machine.multiblock.magnetic.MagneticField.MAX_TESLA;

/** A client-local placement guide. A preview never changes the excitation of the hall. */
@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class GaussmeterProjection {

    @RegisterLanguage("Live center %s T")
    private static final String LIVE = "item.sftcore.gaussmeter.live";
    @RegisterLanguage("Preview %s T")
    private static final String PREVIEW = "item.sftcore.gaussmeter.preview";
    @RegisterLanguage("Safe to shift one block")
    private static final String SAFE = "item.sftcore.gaussmeter.safe";
    @RegisterLanguage("Valid position")
    private static final String VALID = "item.sftcore.gaussmeter.valid";
    @RegisterLanguage("Outside the chamber")
    private static final String OUTSIDE = "item.sftcore.gaussmeter.outside";
    @RegisterLanguage("Field below 6 T")
    private static final String LOW = "item.sftcore.gaussmeter.low";
    @RegisterLanguage("Uneven field")
    private static final String UNEVEN = "item.sftcore.gaussmeter.uneven";
    @RegisterLanguage("Weak gradient")
    private static final String WEAK = "item.sftcore.gaussmeter.weak";
    @RegisterLanguage("Move XYZ (%s)")
    private static final String MOVE = "item.sftcore.gaussmeter.move";

    private static final int GREEN = 0x62E8AC;
    private static final int YELLOW = 0xFFCE64;
    private static final int RED = 0xFF766E;
    private static final int MACHINE_RADIUS = 3;
    private static final int HELIUM_TESLA = 6;
    private static final int[] PRESETS = { 0, HELIUM_TESLA, MAX_TESLA };
    private static int mode;
    private static @Nullable Projection projection;

    private GaussmeterProjection() {}

    @SubscribeEvent
    public static void scroll(InputEvent.MouseScrollingEvent event) {
        var client = Minecraft.getInstance();
        if (
            projection == null || !active(client) || !client.options.keyShift.isDown() ||
                event.getScrollDeltaY() == 0
        ) {
            return;
        }
        event.setCanceled(true);
        // Each furnace has three settings: actual field, helium and sub-kelvin.
        mode = Math.floorMod(mode - (int) Math.signum(event.getScrollDeltaY()), PRESETS.length * 2);
    }

    private static boolean active(Minecraft client) {
        var player = client.player;
        return player != null && !player.isSpectator() && player.isHolding(SFTItems.GAUSSMETER.get()) &&
            client.screen == null && !client.options.hideGui;
    }

    @SubscribeEvent
    public static void update(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        if (
            !active(client) || client.level == null || !(client.hitResult instanceof BlockHitResult hit) ||
                hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != Direction.UP
        ) {
            projection = null;
            return;
        }
        var floor = hit.getBlockPos().above();
        var field = MagneticFields.at(client.level, floor);
        if (field == null || !field.contains(floor)) {
            projection = null;
            return;
        }
        var profile = mode < PRESETS.length ? UNIFORM : GRADIENT;
        int preset = PRESETS[mode % PRESETS.length];
        if (preset != 0) {
            field = new MagneticField(field.center(), preset, field.shim(), preset == MAX_TESLA && field.bypass());
        }
        // Only the refiner has a base layer below its controller.
        var controller = profile == UNIFORM ? floor.above() : floor;
        var front = client.player.getDirection().getOpposite();
        var target = new Target(field, profile, controller, profile.focus(controller, front), preset == 0);
        if (projection == null || !projection.target.equals(target)) {
            projection = target.evaluate();
        }
    }

    private record Target(
        MagneticField field, FieldProfile profile, BlockPos controller, BlockPos focus, boolean live
    ) {

        private int halfHeight() {
            return profile == UNIFORM ? 5 : 3;
        }

        private boolean fits(BlockPos point) {
            return field.contains(point.offset(-MACHINE_RADIUS, -halfHeight(), -MACHINE_RADIUS)) &&
                field.contains(point.offset(MACHINE_RADIUS, halfHeight(), MACHINE_RADIUS));
        }

        private boolean valid(BlockPos point) {
            return fits(point) && field.qualifies(point, profile, HELIUM_TESLA, MAX_TESLA);
        }

        private Projection evaluate() {
            var machine = profile == UNIFORM ? LASER_ZONE_REFINER : CONTAINERLESS_LEVITATION_SMELTER;
            String strength = String.format(Locale.ROOT, "%.2f", field.tesla());
            var header = machine.getBlock().getName().append("  ")
                .append(Component.translatable(live ? LIVE : PREVIEW, strength));
            if (valid(focus)) {
                for (var side : Direction.Plane.HORIZONTAL) {
                    if (!valid(focus.relative(side))) {
                        return new Projection(this, YELLOW, header, Component.translatable(VALID), null);
                    }
                }
                return new Projection(this, GREEN, header, Component.translatable(SAFE), null);
            }
            String reason = !fits(focus) ? OUTSIDE : field.tesla() < HELIUM_TESLA ? LOW :
                profile == UNIFORM ? UNEVEN : WEAK;
            var hint = Component.translatable(reason);
            var offset = nearestOffset();
            if (offset != null) {
                hint.append("  ").append(Component.translatable(MOVE, offset.toShortString()));
            }
            return new Projection(this, RED, header, hint, offset);
        }

        // Test only geometry and the shared six-point field function. No access to world blocks.
        private @Nullable BlockPos nearestOffset() {
            if (field.tesla() < HELIUM_TESLA) {
                return null;
            }
            int r = MagneticField.RADIUS - MACHINE_RADIUS;
            int dy = MagneticField.HALF_HEIGHT - halfHeight();
            var center = field.center();
            BlockPos best = null;
            double distance = Double.POSITIVE_INFINITY;
            for (var point : BlockPos.betweenClosed(center.offset(-r, -dy, -r), center.offset(r, dy, r))) {
                double next = point.distSqr(focus);
                if (next < distance && field.qualifies(point, profile, HELIUM_TESLA, MAX_TESLA)) {
                    distance = next;
                    best = point.immutable();
                }
            }
            return best == null ? null : best.subtract(focus);
        }
    }

    private record Projection(Target target, int color, Component header, Component hint, @Nullable BlockPos offset) {}

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (projection == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        var target = projection.target;
        var camera = event.getCamera().getPosition().reverse();
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        var lines = RenderType.lines();
        var out = buffers.getBuffer(lines);
        var pose = event.getPoseStack();
        float r = ARGB32.red(projection.color) / 255f;
        float g = ARGB32.green(projection.color) / 255f;
        float b = ARGB32.blue(projection.color) / 255f;
        var focus = new AABB(target.focus).move(camera);
        var controller = new AABB(target.controller).move(camera).deflate(0.005);
        var bounds = focus.inflate(MACHINE_RADIUS, target.halfHeight(), MACHINE_RADIUS).deflate(0.002);
        LevelRenderer.renderLineBox(pose, out, bounds, r, g, b, 0.32f);
        LevelRenderer.renderLineBox(pose, out, focus.deflate(0.25), r, g, b, 0.9f);
        LevelRenderer.renderLineBox(pose, out, controller, r, g, b, 1f);
        if (projection.offset != null) {
            LevelRenderer.renderLineBox(pose, out, controller.move(projection.offset), 0.42f, 0.85f, 1f, 1f);
        }
        buffers.endBatch(lines);
    }

    @SubscribeEvent
    public static void renderHud(RenderGuiEvent.Post event) {
        if (projection == null) {
            return;
        }
        var graphics = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int x = graphics.guiWidth() / 2;
        int y = graphics.guiHeight() / 2 + 18;
        int half = Math.max(font.width(projection.header), font.width(projection.hint)) / 2 + 5;
        graphics.fill(x - half, y - 3, x + half, y + 2 * font.lineHeight + 4, 0xA010151D);
        graphics.drawCenteredString(font, projection.header, x, y, 0xFFFFFF);
        graphics.drawCenteredString(font, projection.hint, x, y + font.lineHeight + 2, projection.color);
    }
}
