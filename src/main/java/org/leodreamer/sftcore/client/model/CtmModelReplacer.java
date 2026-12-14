package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.mixin.vanilla.ModelBakeryInvoker;

import com.gregtechceu.gtceu.client.model.ctm.CTMBakedModel;
import com.gregtechceu.gtceu.client.util.AssetEventListener;
import com.gregtechceu.gtceu.client.util.TextureMetadataHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

import com.google.common.collect.Multimap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class CtmModelReplacer implements AssetEventListener.BakedModelReplacement {

    private static final ThreadLocal<DependencyPredicateCache<ResourceLocation, UnbakedModel>> CURRENT = new ThreadLocal<>();

    private final AssetEventListener.BakedModelReplacement original;
    private final Object2BooleanMap<ModelResourceLocation> wrappedModels;

    public CtmModelReplacer(
        AssetEventListener.BakedModelReplacement original,
        Object2BooleanMap<ModelResourceLocation> wrappedModels
    ) {
        this.original = original;
        this.wrappedModels = wrappedModels;
    }

    public static void duringBake(ModelBakery bakery, Multimap<ResourceLocation, Material> textures, Runnable bake) {
        var previous = CURRENT.get();
        CURRENT.set(
            new DependencyPredicateCache<>(
                ((ModelBakeryInvoker) bakery)::sftcore$getModel,
                UnbakedModel::getDependencies,
                id -> {
                    // Metadata loading can discover more textures; iterate a stable snapshot.
                    for (var material : List.copyOf(textures.get(id))) {
                        if (TextureMetadataHelper.getMetadata(material).isPresent()) {
                            return true;
                        }
                    }
                    return false;
                }
            )
        );
        try {
            bake.run();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static void invalidate() {
        var cache = CURRENT.get();
        if (cache != null) {
            cache.invalidate();
        }
    }

    @Override
    public BakedModel modifyBakedModel(
        ModelResourceLocation location, BakedModel model, @Nullable UnbakedModel root, ModelBakery bakery
    ) {
        var cache = CURRENT.get();
        if (cache == null || model.isCustomRenderer() || root == null || model instanceof CTMBakedModel<?>) {
            // In particular, keep ModernFix's later on-demand baking on the original path.
            return original.modifyBakedModel(location, model, root, bakery);
        }
        try {
            boolean wrap;
            if (wrappedModels.containsKey(location)) {
                wrap = wrappedModels.getBoolean(location);
            } else {
                wrap = cache.test(location.id(), root);
                wrappedModels.put(location, wrap);
            }
            return wrap ? new CTMBakedModel<>(model) : model;
        } catch (RuntimeException exception) {
            cache.invalidate();
            // Preserve upstream's exception handling and diagnostics for unusual models.
            return original.modifyBakedModel(location, model, root, bakery);
        }
    }
}
