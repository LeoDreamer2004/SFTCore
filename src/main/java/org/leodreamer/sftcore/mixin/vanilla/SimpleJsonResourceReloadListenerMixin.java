package org.leodreamer.sftcore.mixin.vanilla;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.leodreamer.sftcore.integration.IntegrateMods.IDS;

@Mixin(SimpleJsonResourceReloadListener.class)
public abstract class SimpleJsonResourceReloadListenerMixin {

    @Unique
    private static final List<ResourceLocation> SKIPPED_FILES = Stream.of(
        "crafting/facade",
        "special/facade",
        "special/clear_facade",
        "squeezer/convenience/squeezer_facade",
        "mechanical_squeezer/convenience/mechanical_squeezer_facade"
    ).map(path -> ResourceLocation.fromNamespaceAndPath(IDS, "recipe/" + path + ".json")).toList();

    @ModifyExpressionValue(
        method = "scanDirectory", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/resources/FileToIdConverter;listMatchingResources(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;"
        )
    )
    private static Map<ResourceLocation, Resource> sftcore$skipIDFacadeRecipeFiles(
        Map<ResourceLocation, Resource> resources, @Local(argsOnly = true) String directory
    ) {
        if (Registries.elementsDirPath(Registries.RECIPE).equals(directory)) {
            SKIPPED_FILES.forEach(resources::remove);
        }
        return resources;
    }
}
