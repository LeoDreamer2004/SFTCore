package org.leodreamer.sftcore.client.gui;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.event.ArmorVisibility;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.InventoryMenu;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class ArmorVisibilityButton extends AbstractButton {

    @RegisterLanguage("Hide equipment in this slot")
    private static final String HIDE = "gui.sftcore.armor.hide";
    @RegisterLanguage("Show equipment in this slot")
    private static final String SHOW = "gui.sftcore.armor.show";

    private final EquipmentSlot slot;
    private boolean hidden;

    private ArmorVisibilityButton(EquipmentSlot slot) {
        super(0, 0, 5, 5, Component.translatable(HIDE));
        this.slot = slot;
        setTooltip(Tooltip.create(getMessage()));
    }

    @SubscribeEvent
    public static void init(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            for (var slot : EquipmentSlot.values()) {
                if (slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
                    event.addListener(new ArmorVisibilityButton(slot));
                }
            }
        }
    }

    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        var screen = event.getScreen();
        if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) {
            return;
        }
        // Switching creative tabs or opening the recipe book moves slots without rebuilding widgets.
        for (var child : screen.children()) {
            if (child instanceof ArmorVisibilityButton button) {
                button.update((AbstractContainerScreen<?>) screen);
            }
        }
    }

    private void update(AbstractContainerScreen<?> screen) {
        var player = Minecraft.getInstance().player;
        visible = player != null && screen.getMenu().getCarried().isEmpty() &&
            (!(screen instanceof CreativeModeInventoryScreen creative) || creative.isInventoryOpen());
        if (!visible) {
            return;
        }
        var armor = screen.getMenu().getSlot(InventoryMenu.ARMOR_SLOT_END - 1 - slot.getIndex());
        setPosition(screen.getGuiLeft() + armor.x, screen.getGuiTop() + armor.y);
        boolean nowHidden = ArmorVisibility.isHidden(player, slot);
        if (hidden != nowHidden) {
            hidden = nowHidden;
            setMessage(Component.translatable(hidden ? SHOW : HIDE));
            setTooltip(Tooltip.create(getMessage()));
        }
    }

    @Override
    public void onPress() {
        PacketDistributor.sendToServer(new ArmorVisibility.Toggle((byte) slot.getIndex()));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Container screens draw slots after widgets. Draw the dot in the foreground pass instead.
    }

    @SubscribeEvent
    public static void renderDots(ContainerScreenEvent.Render.Foreground event) {
        var screen = event.getContainerScreen();
        if (!(screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen)) {
            return;
        }
        var graphics = event.getGuiGraphics();
        graphics.pose().pushPose();
        graphics.pose().translate(-screen.getGuiLeft(), -screen.getGuiTop(), 300);
        for (var child : screen.children()) {
            if (child instanceof ArmorVisibilityButton button && button.visible) {
                button.drawDot(graphics);
            }
        }
        graphics.pose().popPose();
    }

    @SubscribeEvent
    public static void suppressEquipmentTooltip(RenderTooltipEvent.Pre event) {
        var screen = Minecraft.getInstance().screen;
        if (
            (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) &&
                !event.getItemStack().isEmpty() &&
                screen.getChildAt(event.getX(), event.getY()).orElse(null) instanceof ArmorVisibilityButton
        ) {
            event.setCanceled(true);
        }
    }

    private void drawDot(GuiGraphics graphics) {
        int x = getX();
        int y = getY();
        graphics.fill(x + 1, y, x + 4, y + 1, 0xFF373737);
        graphics.fill(x, y + 1, x + 1, y + 4, 0xFF373737);
        graphics.fill(x + 1, y + 4, x + 4, y + 5, 0xFFFFFFFF);
        graphics.fill(x + 4, y + 1, x + 5, y + 4, 0xFFFFFFFF);
        graphics.fill(x + 1, y + 1, x + 4, y + 4, hidden ? 0xFF8B8B8B : 0xFF62C653);
        if (isHoveredOrFocused()) {
            graphics.fill(x + 1, y + 1, x + 4, y + 4, 0x60FFFFFF);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
