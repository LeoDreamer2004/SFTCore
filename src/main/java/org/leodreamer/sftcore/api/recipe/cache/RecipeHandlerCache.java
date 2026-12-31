package org.leodreamer.sftcore.api.recipe.cache;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupColor;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class RecipeHandlerCache {

    private final EnumMap<IO, Routes> byIO = new EnumMap<>(IO.class);

    public void clear() {
        byIO.clear();
    }

    /** Only ordinary, undyed groups can share a single route. Inventory contents are never cached. */
    public static @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> getRoutes(
        IRecipeCapabilityHolder holder, IO io, boolean sort
    ) {
        if (!(holder instanceof IRecipeHandlerCache cached)) {
            return null;
        }
        var cache = cached.sftcore$getRecipeHandlerCache();
        var current = holder.getCapabilitiesForIO(io);
        var known = cache.byIO.get(io);
        if (known != null) {
            // A single pattern slot or distinct bus still rules out a flat route. GTM will check the full groups.
            if (known.blocked(current)) {
                return null;
            }
            if (known.matches(current)) {
                return known.routes(sort);
            }
        }
        // An outer attempt may still be using the previous layout when a handler re-enters recipe processing.
        var next = new Routes(current);
        cache.byIO.put(io, next);
        return next.routes(sort);
    }

    private static final class Routes {

        private static final Comparator<Port> OUTPUT_ORDER = Comparator
            .comparing((Port port) -> port.list, RecipeHandlerList.COMPARATOR.reversed())
            .thenComparingInt(port -> port.index);

        private final Port[] ports;
        private final int specialPort;
        private final @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> routes;
        private Port @Nullable [] ordered;
        private @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> orderedRoutes;

        private Routes(List<RecipeHandlerList> current) {
            ports = new Port[current.size()];
            int special = -1;
            boolean collect = true;
            for (int i = 0; i < ports.length; i++) {
                var port = new Port(current.get(i), i, collect);
                ports[i] = port;
                if (collect && port.bindings == null) {
                    special = i;
                    collect = false;
                }
            }
            specialPort = special;
            routes = collect ? collectRoutes(ports) : null;
        }

        // GTM sorts only non-tick outputs. Keep the holder's registration order intact for all other operations.
        private @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> routes(boolean sort) {
            if (!sort || ports.length < 2 || routes == null) {
                return routes;
            }
            if (ordered == null) {
                ordered = ports.clone();
            } else if (inOrder(ordered)) {
                return orderedRoutes;
            }
            Arrays.sort(ordered, OUTPUT_ORDER);
            orderedRoutes = Arrays.equals(ports, ordered) ? routes : collectRoutes(ordered);
            return orderedRoutes;
        }

        private static boolean inOrder(Port[] order) {
            for (int i = 1; i < order.length; i++) {
                if (OUTPUT_ORDER.compare(order[i - 1], order[i]) > 0) {
                    return false;
                }
            }
            return true;
        }

        private boolean blocked(List<RecipeHandlerList> current) {
            return specialPort >= 0 && specialPort < current.size() &&
                ports[specialPort].matches(current.get(specialPort));
        }

        private static @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> collectRoutes(Port[] ports) {
            var result = new IdentityHashMap<RecipeCapability<?>, List<IRecipeHandler<?>>>();
            var seen = Collections.newSetFromMap(new IdentityHashMap<IRecipeHandler<?>, Boolean>());
            for (var port : ports) {
                if (port.bindings == null) {
                    return null;
                }
                for (var binding : port.bindings) {
                    var route = result.computeIfAbsent(binding.cap, ignored -> new ArrayList<>());
                    for (var handler : binding.handlers) {
                        // The same storage must never count twice during a preflight.
                        if (!seen.add(handler)) {
                            return null;
                        }
                        route.add(handler);
                    }
                }
            }
            result.replaceAll((cap, handlers) -> List.copyOf(handlers));
            return Collections.unmodifiableMap(result);
        }

        private boolean matches(List<RecipeHandlerList> current) {
            if (ports.length != current.size()) {
                return false;
            }
            for (int i = 0; i < ports.length; i++) {
                if (!ports[i].matches(current.get(i))) {
                    return false;
                }
            }
            return true;
        }
    }

    private static final class Port {

        private final RecipeHandlerList list;
        private final int index;
        private final RecipeHandlerGroup key;
        private final boolean bypass;
        private final Binding @Nullable [] bindings;

        private Port(RecipeHandlerList list, int index, boolean collectBindings) {
            this.list = list;
            this.index = index;
            key = list.getGroup();
            bypass = list.doesCapabilityBypassDistinct();
            if (!collectBindings || !simple()) {
                bindings = null;
                return;
            }
            bindings = new Binding[list.getHandlerMap().size()];
            int i = 0;
            for (var entry : list.getHandlerMap().entrySet()) {
                bindings[i++] = new Binding(entry.getKey(), entry.getValue().toArray(IRecipeHandler<?>[]::new));
            }
        }

        private boolean simple() {
            if (list.getClass() != RecipeHandlerList.class || !RecipeHandlerGroupColor.UNDYED.equals(key)) {
                return false;
            }
            // GTM moves the entire port into BYPASS_DISTINCT if any capability requests it.
            return !bypass || list.getCapabilities().stream().allMatch(RecipeCapability::shouldBypassDistinct);
        }

        private boolean matches(RecipeHandlerList current) {
            if (current != list || current.getGroup() != key) {
                return false;
            }
            if (bindings == null) {
                return current.doesCapabilityBypassDistinct() == bypass;
            }
            if (current.getHandlerMap().size() != bindings.length) {
                return false;
            }
            for (var binding : bindings) {
                if (!binding.matches(current)) {
                    return false;
                }
            }
            return true;
        }
    }

    // A list may gain handlers or re-sort a capability in place without changing its group.
    private record Binding(RecipeCapability<?> cap, IRecipeHandler<?>[] handlers) {

        private boolean matches(RecipeHandlerList port) {
            var current = port.getHandlerMap().get(cap);
            if (current == null || current.size() != handlers.length) {
                return false;
            }
            for (int i = 0; i < handlers.length; i++) {
                if (current.get(i) != handlers[i]) {
                    return false;
                }
            }
            return true;
        }
    }
}
