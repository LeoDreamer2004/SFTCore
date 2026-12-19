package org.leodreamer.sftcore.client.molecule;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
final class MoleculeLibrary extends SimplePreparableReloadListener<Map<ResourceLocation, MoleculeDiagram>> {

    private static final ResourceLocation FILE = SFTCore.id("molecules.json");

    private volatile Map<ResourceLocation, MoleculeDiagram> diagrams = Map.of();

    @Nullable
    MoleculeDiagram get(ResourceLocation material) {
        return diagrams.get(material);
    }

    @Override
    protected Map<ResourceLocation, MoleculeDiagram> prepare(ResourceManager resources, ProfilerFiller profiler) {
        var result = new HashMap<ResourceLocation, MoleculeDiagram>();
        // One file per pack, lowest priority first. A pack can replace or hide individual materials.
        for (var resource : resources.getResourceStack(FILE)) {
            try (var reader = resource.openAsReader()) {
                var entries = JsonParser.parseReader(reader).getAsJsonObject();
                for (var entry : entries.entrySet()) {
                    try {
                        var id = ResourceLocation.parse(entry.getKey());
                        var value = entry.getValue();
                        if (value.isJsonNull()) {
                            result.remove(id);
                        } else {
                            result.put(id, MoleculeLayout.compile(value.getAsJsonObject()));
                        }
                    } catch (RuntimeException ex) {
                        SFTCore.LOGGER
                            .warn("Invalid structure for {} in {}", entry.getKey(), resource.sourcePackId(), ex);
                    }
                }
            } catch (IOException | RuntimeException ex) {
                SFTCore.LOGGER.warn("Cannot read {} from {}", FILE, resource.sourcePackId(), ex);
            }
        }
        return Map.copyOf(result);
    }

    @Override
    protected void apply(
        Map<ResourceLocation, MoleculeDiagram> diagrams, ResourceManager resources, ProfilerFiller profiler
    ) {
        this.diagrams = diagrams;
    }
}
