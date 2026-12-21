package org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv;

import org.leodreamer.sftcore.integration.ae2.gui.AEMuiStyle;
import org.leodreamer.sftcore.integration.ponder.api.SFTSceneBuilder;

import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.client.gui.Icon;
import appeng.core.localization.ButtonToolTips;
import appeng.parts.storagebus.StorageBusPart;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiDraw;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.layout.Flow;
import net.createmod.catnip.gui.element.ScreenElement;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.AnimatedOverlayElementBase;
import net.createmod.ponder.foundation.instruction.FadeInOutInstruction;
import net.createmod.ponder.foundation.ui.PonderUI;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.integration.ponder.scene.gregtech.iv.AssemblyLineScenes.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class AssemblyLineLabels extends FadeInOutInstruction {

    enum Mode {
        PORTS,
        SWAPPED,
        LOADED,
        PRIORITY
    }

    private final Mode mode;
    private final boolean items;
    private final boolean fluids;
    private Labels labels;

    static ModularPanel<?> blockingMode() {
        return setting(Icon.BLOCKING_MODE_YES, ButtonToolTips.InterfaceBlockingMode, ButtonToolTips.Blocking);
    }

    static ModularPanel<?> resultLock() {
        return setting(Icon.ENTER, ButtonToolTips.LockCraftingMode, ButtonToolTips.LockCraftingUntilResultReturned);
    }

    private static ModularPanel<?> setting(Icon icon, ButtonToolTips title, ButtonToolTips value) {
        var button = new Widget<>().size(18).background(AEMuiStyle.BUTTON).overlay(AEMuiStyle.icon(icon));
        var text = Flow.column().coverChildren().childPadding(3)
            .child(
                Text.of(Component.translatable(title.getTranslationKey())).color(AEMuiStyle::textColor).shadow(false)
                    .asWidget()
            )
            .child(
                Text.of(Component.translatable(value.getTranslationKey())).color(AEMuiStyle::textColor).shadow(false)
                    .asWidget()
            );
        return new ModularPanel<>("ponder_assembly_provider").background(AEMuiStyle.PANEL).padding(7)
            .child(
                Flow.row().coverChildren().crossAxisAlignment(Alignment.CrossAxis.CENTER).childPadding(6)
                    .child(button).child(text)
            )
            .coverChildren();
    }

    AssemblyLineLabels(int duration, Mode mode, boolean items, boolean fluids) {
        super(duration);
        this.mode = mode;
        this.items = items;
        this.fluids = fluids;
    }

    @Override
    protected void show(PonderScene scene) {
        labels = new Labels();
        scene.addElement(labels);
    }

    @Override
    protected void hide(PonderScene scene) {
        labels.setVisible(false);
    }

    @Override
    protected void applyFade(PonderScene scene, float fade) {
        labels.setFade(fade);
    }

    private class Labels extends AnimatedOverlayElementBase {

        @Override
        public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks, float fade) {
            if (fade <= 0) {
                return;
            }
            if (items) {
                column(scene, graphics, partialTicks, fade, ITEM, 16);
            }
            if (fluids) {
                column(scene, graphics, partialTicks, fade, FLUID, 4);
            }
        }

        private void column(
            PonderScene scene, GuiGraphics graphics, float pt, float fade,
            BlockPos first, int count
        ) {
            boolean isItem = first.equals(ITEM);
            boolean showStack = mode == Mode.SWAPPED || mode == Mode.LOADED;
            var origin = Vec3.atCenterOf(first).relative(Direction.EAST, mode == Mode.PRIORITY ? 0.85 : 0.5);
            var transform = scene.getTransform();
            double spacing = transform.sceneToScreen(origin.add(0, 1, 0), pt).y -
                transform.sceneToScreen(origin, pt).y;
            float scale = (float) Math.min(1, Math.abs(spacing) / (showStack ? 21 : 12)) * fade;
            for (int i = 0; i < count; i++) {
                var port = first.above(i);
                int number = i + 1;
                if (mode == Mode.PRIORITY) {
                    if (
                        !(scene.getWorld().getBlockEntity(port.east()) instanceof CableBusBlockEntity cable) ||
                            !(cable.getPart(Direction.WEST) instanceof StorageBusPart bus)
                    ) {
                        continue;
                    }
                    number = bus.getPriority();
                }
                var icon = showStack ? contents(scene, port) : null;
                if (showStack && icon == null) {
                    continue;
                }
                var at = transform.sceneToScreen(origin.add(0, i, 0), pt);
                int color = isItem ? 0xFF69DAFF : 0xFFE3AAFF;
                if (mode == Mode.SWAPPED && isItem && i < 2) {
                    color = 0xFFFF635D;
                }
                badge(graphics, at, scale, !isItem, number, color, icon);
            }
        }
    }

    private static @Nullable ScreenElement contents(PonderScene scene, BlockPos pos) {
        var part = scene.getWorld().getBlockEntity(pos);
        if (part instanceof ItemBusPartMachine bus) {
            var stack = bus.getInventory().getStackInSlot(0);
            return stack.isEmpty() ? null : SFTSceneBuilder.countedItem(stack);
        }
        if (part instanceof FluidHatchPartMachine hatch) {
            var stack = hatch.tank.getFluidInTank(0);
            if (!stack.isEmpty()) {
                return (graphics, x, y) -> {
                    GuiDraw.drawFluidTexture(graphics, stack, x, y, 16, 16, 0);
                    var pose = graphics.pose();
                    pose.pushPose();
                    pose.translate(x + 16, y + 11, 1);
                    pose.scale(0.5f, 0.5f, 1);
                    String amount = FormattingUtil.formatBuckets(stack.getAmount());
                    var font = Minecraft.getInstance().font;
                    graphics.drawString(font, amount, -font.width(amount), 0, 0xFFFFFFFF);
                    pose.popPose();
                };
            }
        }
        return null;
    }

    private static void badge(
        GuiGraphics graphics, Vec2 at, float scale, boolean right, int value,
        int color, @Nullable ScreenElement icon
    ) {
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(at.x, at.y, 410);
        pose.scale(scale, scale, 1);
        int width = icon == null ? 17 : 36;
        int half = icon == null ? 5 : 9;
        int x = right ? 10 : -10 - width;
        graphics.fill(right ? 0 : -10, 0, right ? 10 : 0, 1, color);
        graphics.fill(x, -half, x + width, half, 0xEB101827);
        graphics.fill(right ? x : x + width - 1, -half, right ? x + 1 : x + width, half, color);
        graphics.drawCenteredString(
            Minecraft.getInstance().font, Integer.toString(value), right ? x + 8 : x + width - 8, -4, color
        );
        if (icon != null) {
            icon.render(graphics, right ? x + 18 : x + 2, -8);
        }
        pose.popPose();
    }
}
