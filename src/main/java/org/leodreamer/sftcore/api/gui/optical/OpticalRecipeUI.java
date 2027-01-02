package org.leodreamer.sftcore.api.gui.optical;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;

import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.InventoryMenu;

import brachy.modularui.api.drawable.IDrawable;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.drawable.GuiTextures;
import brachy.modularui.integration.recipeviewer.RecipeViewerSlotWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.layout.Flow;

import java.util.Locale;

@DataGenScanned
public final class OpticalRecipeUI {

    @RegisterLanguage("Requires this exact frequency band")
    private static final String EXACT_BAND = "sftcore.optics.exact_band";

    private OpticalRecipeUI() {}

    public static GTRecipeTypeUILayout.Builder apply(GTRecipeTypeUILayout.Builder builder) {
        return builder.addRecipeUIModifier((recipe, viewer) -> {
            var cap = OpticalRecipeCapability.CAP;
            for (var input : recipe.getTickInputContents(cap)) {
                addSlot(viewer.inputColumn, cap.of(input.content()), true);
            }
            for (var output : recipe.getTickOutputContents(cap)) {
                addSlot(viewer.outputColumn, cap.of(output.content()), false);
            }
        });
    }

    private static void addSlot(Flow column, OpticalFlux light, boolean input) {
        String band = (light.minimum() ? "≥" : "") + light.band().name();
        var header = Component.literal(light.flux() + " Φ ")
            .append(Component.literal(band).withColor(light.band().getColor()));
        var slot = new Widget<>().size(18).padding(2).background(GuiTextures.SLOT_ITEM)
            .overlay(
                lamp(light.band()),
                caption(band, Alignment.TopLeft),
                caption(light.flux() + "Φ", Alignment.BottomRight)
            )
            .tooltip(tooltip -> {
                tooltip.addLine(header);
                tooltip.addLine(light.band().description());
                if (input && !light.minimum()) {
                    tooltip.addLine(Component.translatable(EXACT_BAND).withStyle(ChatFormatting.RED));
                }
            });

        // Keep the last single item or fluid and the beam on the same row.
        var children = column.getChildren();
        if (!children.isEmpty() && children.getLast() instanceof RecipeViewerSlotWidget<?, ?> last) {
            column.remove(children.size() - 1);
            column.child(Flow.row().coverChildren().child(last).child(slot));
        } else {
            column.child(slot);
        }
    }

    private static IDrawable lamp(OpticalBand band) {
        var id = SFTCore.id("block/optical/optical_indicator_" + band.name().toLowerCase(Locale.ROOT) + "_emissive");
        var sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(id);
        // Bind the textured shader explicitly after JEI draws the adjacent item or fluid.
        IDrawable lamp = (context, x, y, w, h, theme) -> context.getGraphics().blit(x, y, 0, w, h, sprite, 1, 1, 1, 1);
        // The monitor's emissive layer has a 10×4 strip centered in a transparent 16×16 frame.
        return lamp.asIcon().size(22, 16);
    }

    private static Text caption(String text, Alignment alignment) {
        return Text.str(text).scale(0.5f).alignment(alignment).color(0xFFFFFFFF).shadow(true);
    }
}
