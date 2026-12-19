package org.leodreamer.sftcore.mixin.jei;

import org.leodreamer.sftcore.integration.jei.DeferredTooltipSearch;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.common.search.PrefixedSearchable;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import mezz.jei.gui.search.ElementSearch;
import mezz.jei.gui.search.ElementSearchIndex;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = ElementSearch.class, remap = false)
public abstract class ElementSearchMixin {

    @WrapOperation(
        method = "rebuildSearchIndex",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/gui/search/ElementSearch;createSearchable(Lmezz/jei/common/search/PrefixInfo;Ljava/util/Collection;)Lmezz/jei/common/search/PrefixedSearchable;"
        )
    )
    private PrefixedSearchable<IListElementInfo<?>, IListElement<?>> sftcore$deferTooltips(
        PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo, Collection<IListElementInfo<?>> infos,
        Operation<PrefixedSearchable<IListElementInfo<?>, IListElement<?>>> original,
        @Local(argsOnly = true) ElementSearchIndex searchIndex
    ) {
        if (searchIndex == ElementSearchIndex.TOOLTIPS) {
            return new DeferredTooltipSearch(prefixInfo, infos);
        }
        return original.call(prefixInfo, infos);
    }

    @WrapOperation(
        method = "updateExistingIndexes",
        at = @At(
            value = "INVOKE",
            target = "Lmezz/jei/common/search/PrefixInfo;getStrings(Ljava/lang/Object;)Ljava/util/Collection;"
        )
    )
    private Collection<String> sftcore$updateQueuedTooltip(
        PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo, Object element,
        Operation<Collection<String>> original
    ) {
        if (element instanceof IListElementInfo<?> info && DeferredTooltipSearch.enqueueUpdate(prefixInfo, info)) {
            return List.of();
        }
        return original.call(prefixInfo, element);
    }
}
