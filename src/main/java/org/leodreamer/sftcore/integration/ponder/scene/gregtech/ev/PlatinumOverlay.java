package org.leodreamer.sftcore.integration.ponder.scene.gregtech.ev;

import org.leodreamer.sftcore.common.data.machine.SFTMultiMachines;
import org.leodreamer.sftcore.integration.ponder.api.gregtech.PonderGTRecipePanel;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.integration.ae2.gui.AEGuiHelper;
import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.client.gui.Icon;
import net.createmod.ponder.api.element.PonderOverlayElement;
import net.createmod.ponder.foundation.PonderScene;
import net.createmod.ponder.foundation.element.PonderElementBase;
import net.createmod.ponder.foundation.ui.PonderUI;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class PlatinumOverlay extends PonderElementBase implements PonderOverlayElement {

    static final int STEP_TICKS = 65;
    private static final int WIDTH = 268;
    private static final int BACKGROUND = 0xF0151923;
    private final List<Card> cards = new ArrayList<>();
    private int start;
    private int first;
    private final double initialX = Minecraft.getInstance().mouseHandler.xpos();
    private final double initialY = Minecraft.getInstance().mouseHandler.ypos();
    private boolean mouseMoved;

    void show(PonderScene scene, List<PlatinumStation> stations) {
        first = cards.size();
        start = scene.getCurrentTime();
        for (var station : stations) {
            var recipe = station.recipe().recipe(scene.getWorld());
            if (recipe == null) {
                continue;
            }
            var inputs = contents(recipe, IO.IN);
            station.configure(scene.getWorld(), inputs);
            var title = recipe.getType().getName();
            if (!station.reactor() && !station.tower()) {
                title = Component.translatable(
                    PlatinumScenes.FACTORY_MODE,
                    SFTMultiMachines.COMMON_FACTORY.getBlock().getName(), title
                );
            }
            if (station.recovery()) {
                title = Component.translatable(PlatinumScenes.RECOVERY, title);
            }
            var energy = recipe.getInputEUt();
            int tier = GTUtil.getTierByVoltage(energy.voltage());
            String voltage = energy.getTotalEU() + " EU/t (" + GTValues.VN[tier] + ")";
            cards.add(
                new Card(
                    station, station.mode(), title, voltage, 0xFF000000 | GTValues.VCM[tier], inputs,
                    contents(recipe, IO.OUT)
                )
            );
        }
    }

    private static List<GenericStack> contents(GTRecipe recipe, IO io) {
        var stacks = new ArrayList<GenericStack>();
        var items = io == IO.IN ? recipe.getInputContents(ItemRecipeCapability.CAP) :
            recipe.getOutputContents(ItemRecipeCapability.CAP);
        for (var item : items) {
            var stack = PonderGTRecipePanel.item(item);
            if (!stack.isEmpty()) {
                stacks.add(GenericStack.fromItemStack(stack));
            }
        }
        var fluids = io == IO.IN ? recipe.getInputContents(FluidRecipeCapability.CAP) :
            recipe.getOutputContents(FluidRecipeCapability.CAP);
        for (var fluid : fluids) {
            var stack = PonderGTRecipePanel.fluid(fluid);
            if (!stack.isEmpty()) {
                stacks.add(GenericStack.fromFluidStack(stack));
            }
        }
        return stacks;
    }

    @Override
    public void render(PonderScene scene, PonderUI screen, GuiGraphics graphics, float partialTicks) {
        if (cards.isEmpty()) {
            return;
        }
        var client = Minecraft.getInstance();
        // The cursor starts over the middle of the line when Ponder opens.
        mouseMoved |= client.mouseHandler.xpos() != initialX || client.mouseHandler.ypos() != initialY;
        int active = Math.clamp(first + (scene.getCurrentTime() - start) / STEP_TICKS, 0, cards.size() - 1);
        if (mouseMoved) {
            active = hovered(scene, partialTicks, active);
        }
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(0, 0, 450);
        var font = client.font;
        var transform = scene.getTransform();
        for (int i = 0; i < cards.size(); i++) {
            var card = cards.get(i);
            var pos = transform
                .sceneToScreen(Vec3.atCenterOf(card.station.controller()).relative(Direction.NORTH, 0.5), partialTicks);
            int cx = Math.round(pos.x);
            int cy = Math.round(pos.y);
            int z = card.station.controller().getZ();
            boolean main = z == PlatinumScenes.PINK;
            int color = main ? 0xFFFFA6CF : 0xFF85D7FF;
            if (i == 0 || cards.get(i - 1).station.controller().getZ() != z) {
                var edge = transform.sceneToScreen(new Vec3(PlatinumScenes.SPINE + 1, 2.5, z + 1), partialTicks);
                stageLabel(graphics, Math.round(edge.x), Math.round(edge.y), main, color);
            }
            graphics.fill(cx - 7, cy - 6, cx + 7, cy + 6, i == active ? color : BACKGROUND);
            graphics.fill(cx - 7, cy + 5, cx + 7, cy + 6, color);
            String number = Integer.toString(i + 1);
            graphics.drawString(
                font, number, cx - font.width(number) / 2, cy - 4, i == active ? 0xFF151923 : 0xFFFFFFFF, false
            );
        }
        int titleWidth = Math.min(180, font.width(scene.getTitle()));
        var top = transform.sceneToScreen(new Vec3(4, 5, PlatinumScenes.PINK + 5), partialTicks);
        cards.get(active).draw(screen, graphics, active + 1, titleWidth, top.y - 12);
        pose.popPose();
    }

    private static void stageLabel(GuiGraphics graphics, int edge, int y, boolean main, int color) {
        var font = Minecraft.getInstance().font;
        String tier = GTValues.VN[main ? GTValues.EV : GTValues.IV];
        String elements = main ? "Pt Pd Ru Rh" : "Ir Os";
        int width = font.width("Pt Pd Ru Rh") + 12;
        boolean compact = edge < width + 10;
        if (compact) {
            width = 20;
        }
        int x = Math.max(2, edge - width - 6);
        int height = compact ? 9 : 15;
        graphics.fill(x, y - height, x + width, y + height, BACKGROUND);
        graphics.fill(x + width - 2, y - height, x + width, y + height, color);
        graphics.drawString(font, tier, x + (width - font.width(tier)) / 2, y - (compact ? 4 : 10), color, false);
        if (!compact) {
            graphics.drawString(font, elements, x + 5, y + 2, 0xFFFFFFFF, false);
        }
    }

    private int hovered(PonderScene scene, float partialTicks, int active) {
        var client = Minecraft.getInstance();
        var window = client.getWindow();
        double x = client.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth();
        double y = client.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight();
        var transform = scene.getTransform();
        var from = transform.screenToScene(x, y, 1000, partialTicks);
        var to = transform.screenToScene(x, y, -100, partialTicks);
        double nearest = Double.MAX_VALUE;
        for (int i = 0; i < cards.size(); i++) {
            var station = cards.get(i).station;
            var hit = station.bounds().clip(from, to);
            if (hit.isPresent()) {
                // Break ties on shared casing walls by distance to the controller.
                double distance = from.distanceTo(hit.get()) +
                    .01 * hit.get().distanceToSqr(Vec3.atCenterOf(station.controller()));
                if (distance < nearest) {
                    nearest = distance;
                    active = i;
                }
            }
        }
        return active;
    }

    private record Card(
        PlatinumStation station, ItemStack mode, Component title, String voltage, int color, List<GenericStack> inputs,
        List<GenericStack> outputs
    ) {

        void draw(PonderUI screen, GuiGraphics graphics, int number, int titleWidth, float maxHeight) {
            float available = (screen.width - titleWidth - 76f) / WIDTH;
            if (available <= 0) {
                return;
            }
            int rows = Math.max(inputs.size(), outputs.size());
            int height = 24 + rows * 18;
            float scale = Math.min(available, Math.clamp(maxHeight / height, .75f, 1.08f));
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(screen.width - WIDTH * scale - 8, 8, 0);
            pose.scale(scale, scale, 1);
            graphics.fill(0, 0, WIDTH, height, BACKGROUND);
            graphics.fill(0, 0, WIDTH, 2, color);
            graphics.renderItem(mode, 4, 4);
            int textColor = FastColor.ARGB32.lerp(.35f, color, 0xFFFFFFFF);
            int voltageX = WIDTH - Minecraft.getInstance().font.width(voltage) - 6;
            label(graphics, "[" + number + "] " + title.getString(), 24, 8, voltageX - 30, textColor);
            label(graphics, voltage, voltageX, 8, WIDTH - voltageX, textColor);
            graphics.fill(4, 21, WIDTH - 4, 22, FastColor.ARGB32.color(100, color));
            Icon.ARROW_RIGHT.getBlitter().dest(WIDTH / 2 - 8, (height + 22) / 2 - 8, 16, 16).blit(graphics);
            column(graphics, inputs, 4);
            column(graphics, outputs, WIDTH / 2 + 10);
            pose.popPose();
        }

        private static void column(GuiGraphics graphics, List<GenericStack> stacks, int x) {
            int y = 23;
            for (var stack : stacks) {
                String amount = Long.toString(stack.amount());
                if (stack.what() instanceof AEItemKey key) {
                    graphics.renderItem(key.toStack(), x, y);
                } else {
                    AEGuiHelper.drawFluid(graphics, stack, x, y);
                    amount += "mB";
                }
                label(
                    graphics, amount + " " + stack.what().getDisplayName().getString(), x + 18, y + 4, 102, 0xFFFFFFFF
                );
                y += 18;
            }
        }

        private static void label(GuiGraphics graphics, String text, int x, int y, int width, int color) {
            var font = Minecraft.getInstance().font;
            float scale = Math.min(1f, (float) width / font.width(text));
            var pose = graphics.pose();
            pose.pushPose();
            pose.translate(x, y + 4 * (1 - scale), 0);
            pose.scale(scale, scale, 1);
            graphics.drawString(font, text, 0, 0, color, false);
            pose.popPose();
        }
    }
}
