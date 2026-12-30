package org.leodreamer.sftcore.client.molecule;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.config.SFTClientConfig;
import org.leodreamer.sftcore.common.config.SFTClientConfig.MoleculeDisplay;
import org.leodreamer.sftcore.integration.Integrations;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.item.GTDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

import brachy.modularui.drawable.TooltipComponentIcon;
import com.mojang.datafixers.util.Either;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class MoleculeTooltipHandler {

    @RegisterLanguage("Hold Shift for structure")
    private static final String HOLD_SHIFT = SFTCore.MOD_ID + ".molecule.hold_shift";

    // Keep GTM's English name while distinguishing HOCH2CN from acetonitrile in the Chinese translation.
    @RegisterLanguage("Glycolonitrile")
    private static final String GLYCOLONITRILE = "material." + Integrations.GTM + ".glycolonitrile";

    private static final Component HINT = Component.translatable(HOLD_SHIFT).withStyle(ChatFormatting.GRAY);
    private static final MoleculeLibrary LIBRARY = new MoleculeLibrary();

    private MoleculeTooltipHandler() {}

    public static boolean hasStructure(Material material) {
        return LIBRARY.get(material.getResourceLocation()) != null;
    }

    @Nullable
    public static ClientTooltipComponent structureRenderer(@Nullable Object component) {
        // ModularUI wraps the original renderer when forwarding a recipe slot's tooltip to JEI.
        var renderer = component instanceof TooltipComponentIcon icon ? icon.clientComponent() : component;
        return renderer instanceof MoleculeTooltip diagram ? diagram : null;
    }

    @SubscribeEvent
    public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(LIBRARY);
    }

    @SubscribeEvent
    public static void registerTooltipFactory(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(MoleculeTooltip.class, tooltip -> tooltip);
    }

    @SubscribeEvent
    public static void onItemTooltip(RenderTooltipEvent.GatherComponents event) {
        var stack = event.getItemStack();
        if (!stack.isEmpty()) {
            insert(stack, event.getTooltipElements(), event.getScreenWidth(), event.getScreenHeight());
        }
    }

    public static void onJeiIngredient(Object ingredient, List<Either<FormattedText, TooltipComponent>> lines) {
        var window = Minecraft.getInstance().getWindow();
        insert(ingredient, lines, window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    @Nullable
    private static Material material(Object ingredient) {
        if (ingredient instanceof FluidStack fluid && !fluid.isEmpty()) {
            return ChemicalHelper.getMaterial(fluid.getFluid());
        }
        if (!(ingredient instanceof ItemStack stack) || stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof BucketItem bucket) {
            return ChemicalHelper.getMaterial(bucket.content);
        }
        var contents = stack.get(GTDataComponents.FLUID_CONTENT);
        if (contents != null && !contents.isEmpty()) {
            return ChemicalHelper.getMaterial(contents.getFluid());
        }
        var entry = ChemicalHelper.getMaterialEntry(stack.getItem());
        return entry == null ? null : entry.material();
    }

    private static void insert(
        Object ingredient, List<Either<FormattedText, TooltipComponent>> lines, int width, int height
    ) {
        var mode = SFTClientConfig.MOLECULE_DISPLAY.get();
        if (mode == MoleculeDisplay.OFF || lines.isEmpty()) {
            return;
        }
        var material = material(ingredient);
        if (material == null) {
            return;
        }
        // Isomers can share a formula. Use it only to locate GTM's original line, never to select a drawing.
        var diagram = LIBRARY.get(material.getResourceLocation());
        if (diagram == null) {
            return;
        }
        // Mixtures have no single formula. In that case put the diagram below the ingredient name.
        String formula = material.getChemicalFormula();
        int index = 1;
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            var text = line.left().orElse(null);
            if (text == HINT || structureRenderer(line.right().orElse(null)) != null) {
                return;
            }
            if (
                !formula.isEmpty() && text instanceof Component component &&
                    component.getContents() instanceof PlainTextContents literal && literal.text().equals(formula)
            ) {
                index = i + 1;
            }
        }
        boolean needsShift = mode == MoleculeDisplay.SHIFT || mode == MoleculeDisplay.AUTO && diagram.isLarge();
        if (needsShift && !Screen.hasShiftDown()) {
            lines.add(index, Either.left(HINT));
        } else {
            lines.add(index, Either.right(MoleculeTooltip.fit(diagram, width, height)));
        }
    }
}
