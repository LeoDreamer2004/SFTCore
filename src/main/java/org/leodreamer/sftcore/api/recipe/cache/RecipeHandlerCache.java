package org.leodreamer.sftcore.api.recipe.cache;

import org.leodreamer.sftcore.api.feature.IRecipeHandlerCache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroupColor;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RecipeHandlerCache {

    private final EnumMap<IO, Groups> groups = new EnumMap<>(IO.class);

    public void clear() {
        groups.clear();
    }

    public HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> getGroups(IO io, List<RecipeHandlerList> handlers) {
        var known = groups.get(io);
        if (known == null || !known.matches(handlers, false)) {
            // Ordinary GTM callers only need groups. Avoid building flat routes until one is requested.
            known = new Groups(handlers, false);
            groups.put(io, known);
        }
        return known.grouped();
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
        var known = cache.groups.get(io);
        if (known != null && known.routesChecked) {
            // A single pattern slot or distinct bus still rules out a flat route. GTM will check the full groups.
            if (known.blocked(current)) {
                return null;
            }
            if (known.matches(current, sort)) {
                return known.routes;
            }
        }
        if (sort && current.size() > 1) {
            current.sort(RecipeHandlerList.COMPARATOR.reversed());
        }
        // An outer attempt may still be using the previous layout when a handler re-enters recipe processing.
        var next = new Groups(current, true);
        cache.groups.put(io, next);
        return next.routes;
    }

    private static final class Groups {

        private final Port[] ports;
        private final boolean routesChecked;
        private final int specialPort;
        private final @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> routes;
        private @Nullable HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> grouped;

        private Groups(List<RecipeHandlerList> current, boolean checkRoutes) {
            routesChecked = checkRoutes;
            ports = new Port[current.size()];
            int special = -1;
            boolean collect = checkRoutes;
            for (int i = 0; i < ports.length; i++) {
                var port = new Port(current.get(i), collect);
                ports[i] = port;
                if (collect && port.bindings == null) {
                    special = i;
                    collect = false;
                }
            }
            specialPort = special;
            routes = collect ? collectRoutes() : null;
        }

        private boolean blocked(List<RecipeHandlerList> current) {
            return specialPort >= 0 && specialPort < current.size() &&
                ports[specialPort].matches(current.get(specialPort));
        }

        private @Nullable Map<RecipeCapability<?>, List<IRecipeHandler<?>>> collectRoutes() {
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

        private HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> grouped() {
            if (grouped == null) {
                grouped = new HashMap<>();
                for (var port : ports) {
                    RecipeHelper.addToRecipeHandlerMap(port.key, port.list, grouped);
                }
            }
            return grouped;
        }

        private boolean matches(List<RecipeHandlerList> current, boolean sort) {
            if (ports.length != current.size()) {
                return false;
            }
            for (int i = 0; i < ports.length; i++) {
                var port = current.get(i);
                if (!ports[i].matches(port)) {
                    return false;
                }
                // Lock priority and the empty/non-empty tie breaker can change without a re-form.
                if (sort && i > 0 && RecipeHandlerList.COMPARATOR.compare(ports[i - 1].list, port) < 0) {
                    return false;
                }
            }
            return true;
        }
    }

    private static final class Port {

        private final RecipeHandlerList list;
        private final RecipeHandlerGroup key;
        private final boolean bypass;
        private final Binding @Nullable [] bindings;

        private Port(RecipeHandlerList list, boolean collectBindings) {
            this.list = list;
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
