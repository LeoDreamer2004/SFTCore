package org.leodreamer.sftcore.integration.jei;

import org.leodreamer.sftcore.SFTCore;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;

import lombok.Getter;
import lombok.Setter;
import mezz.jei.common.config.SearchMode;
import mezz.jei.common.search.PrefixInfo;
import mezz.jei.common.search.PrefixedSearchable;
import mezz.jei.gui.ingredients.IListElement;
import mezz.jei.gui.ingredients.IListElementInfo;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.function.Consumer;

import javax.annotation.ParametersAreNonnullByDefault;

/** Populates JEI's own tooltip storage on the render thread. Queries see it only after the last batch. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID, value = Dist.CLIENT)
public final class DeferredTooltipSearch extends PrefixedSearchable<IListElementInfo<?>, IListElement<?>> {

    private static final long FRAME_BUDGET_NS = 1_000_000L;
    private static final long TERRAIN_FRAME_BUDGET_NS = 8_000_000L;

    private static @Nullable DeferredTooltipSearch pending;
    @Setter
    private static @Nullable Runnable refresh;
    @Getter
    private static boolean indexing;

    private final PrefixInfo<IListElementInfo<?>, IListElement<?>> prefix;
    private final LinkedHashMap<IListElement<?>, IListElementInfo<?>> queue = new LinkedHashMap<>();

    public DeferredTooltipSearch(
        PrefixInfo<IListElementInfo<?>, IListElement<?>> prefixInfo,
        Collection<IListElementInfo<?>> infos
    ) {
        super(prefixInfo.createStorageBuilder().build(), prefixInfo);
        this.prefix = prefixInfo;
        if (prefixInfo.getMode() != SearchMode.DISABLED) {
            for (var info : infos) {
                queue.put(info.getElement(), info);
            }
        }
        // A resource reload or config change supersedes the previous build.
        pending = queue.isEmpty() ? null : this;
    }

    static void clear() {
        pending = null;
        refresh = null;
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Post event) {
        var search = pending;
        var onReady = refresh;
        if (search == null || onReady == null) {
            return;
        }
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.getOverlay() != null) {
            return;
        }

        long budget = minecraft.screen instanceof ReceivingLevelScreen ? TERRAIN_FRAME_BUDGET_NS : FRAME_BUDGET_NS;
        long start = System.nanoTime();
        indexing = true;
        try {
            do {
                var info = search.queue.pollFirstEntry().getValue();
                for (var string : search.prefix.getStrings(info)) {
                    String key = string.trim();
                    if (!key.isEmpty()) {
                        search.getSearchStorage().put(key, info.getElement());
                    }
                }
            } while (!search.queue.isEmpty() && System.nanoTime() - start < budget);
        } finally {
            indexing = false;
        }

        if (pending == search && search.queue.isEmpty()) {
            pending = null;
            onReady.run();
        }
    }

    // JEI removes the old strings before updating an element. Replace any queued copy as well.
    public static boolean enqueueUpdate(
        PrefixInfo<IListElementInfo<?>, IListElement<?>> prefix, IListElementInfo<?> info
    ) {
        if (pending == null || prefix != pending.prefix) {
            return false;
        }
        pending.queue.put(info.getElement(), info);
        return true;
    }

    @Override
    public Collection<String> getStrings(IListElementInfo<?> info) {
        if (pending == this) {
            queue.put(info.getElement(), info);
            return List.of();
        }
        return super.getStrings(info);
    }

    @Override
    public void getSearchResults(String token, Consumer<Collection<IListElement<?>>> resultsConsumer) {
        if (pending != this) {
            super.getSearchResults(token, resultsConsumer);
        }
    }

    @Override
    public void getAllElements(Consumer<Collection<IListElement<?>>> resultsConsumer) {
        if (pending != this) {
            super.getAllElements(resultsConsumer);
        }
    }
}
