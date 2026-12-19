package org.leodreamer.sftcore.client.gui.tooltip;

import org.leodreamer.sftcore.client.molecule.MoleculeTooltipHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.PlainTextContents;

import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class TooltipLayout {

    final TooltipPlate plate;
    private final Font font;
    private final int limit;
    private final String identifier;
    private final @Nullable String modName;
    private boolean showSource;
    private boolean showId;

    TooltipLayout(TooltipStyle style, FormattedText name, Font font, int screenWidth, int maxWidth) {
        this.font = font;
        // Leave enough room on either side of the pointer. Plain text is still wrapped by the host.
        int halfScreen = Math.max(1, screenWidth / 2 - 20);
        limit = maxWidth > 0 ? Math.min(halfScreen, maxWidth) : halfScreen;
        plate = new TooltipPlate(style, name, font, limit);
        identifier = style.id().toString();
        var mod = ModList.get().getModContainerById(style.id().getNamespace()).orElse(null);
        modName = mod == null ? null : ChatFormatting.stripFormatting(mod.getModInfo().getDisplayName());
    }

    boolean collectMetadata(Object element) {
        // A slot callback can append text after the attribution. JEI and another mod can both add it.
        if (!(element instanceof Component line) || !(line.getContents() instanceof PlainTextContents literal)) {
            return false;
        }
        String text = line.getSiblings().isEmpty() ? literal.text() : line.getString();
        if (text.indexOf(ChatFormatting.PREFIX_CODE) >= 0) {
            text = ChatFormatting.stripFormatting(text);
        }
        if (identifier.equals(text)) {
            showId = true;
            return true;
        }
        if (modName != null && !modName.isBlank() && modName.equals(text)) {
            showSource = true;
            return true;
        }
        return false;
    }

    @Nullable
    TooltipFooter footer(boolean hasBody) {
        if (!showSource && !showId) {
            return null;
        }
        return new TooltipFooter(plate, font, limit, showSource ? modName : null, showId, hasBody);
    }

    @Nullable
    ClientTooltipComponent body(Object element) {
        if (plate.style.theme() != TooltipTheme.GREGTECH) {
            return null;
        }
        if (element instanceof FormattedText text) {
            return TooltipListRow.create(text, font, limit);
        }
        var diagram = MoleculeTooltipHandler.structureRenderer(element);
        return diagram != null && diagram.getWidth(font) <= limit ? new StructurePanel(plate, diagram, limit) : null;
    }
}
