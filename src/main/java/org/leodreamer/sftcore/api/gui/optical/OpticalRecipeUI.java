package org.leodreamer.sftcore.api.gui.optical;

import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.api.recipe.capability.OpticalRecipeCapability;

import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeTypeUILayout;
import com.gregtechceu.gtceu.api.recipe.gui.GTRecipeViewerWidget;
import com.gregtechceu.gtceu.api.recipe.gui.RecipeUIModifier;

import net.minecraft.network.chat.Component;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.screen.RichTooltip;

public final class OpticalRecipeUI {

    public static final RecipeUIModifier LIGHT = (recipe, viewer) -> {
        var cap = OpticalRecipeCapability.CAP;
        for (var input : recipe.getTickInputContents(cap)) {
            addLine(viewer, OpticalFlux.INPUT, cap.of(input.content()));
        }
        for (var output : recipe.getTickOutputContents(cap)) {
            addLine(viewer, OpticalFlux.OUTPUT, cap.of(output.content()));
        }
    };

    private OpticalRecipeUI() {}

    public static GTRecipeTypeUILayout.Builder apply(GTRecipeTypeUILayout.Builder builder) {
        return builder.addRecipeUIModifier(LIGHT);
    }

    private static void addLine(GTRecipeViewerWidget viewer, String label, OpticalFlux light) {
        var text = Component.translatable(label, light.displayForPanel());
        var description = light.band().description();
        viewer.textComponents.child(
            Text.dynamic(() -> text).asWidget()
                .tooltip(new RichTooltip().addLine(Text.dynamic(() -> description)))
        );
    }
}
