package org.leodreamer.sftcore.client.model;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/** A single-threaded, invalidatable cache for dependency reachability queries. */
public final class DependencyPredicateCache<K, V> {

    private final Function<K, V> resolver;
    private final Function<V, Collection<K>> dependencies;
    private final Predicate<K> predicate;
    private final Map<V, List<K>> dependencyCache = new IdentityHashMap<>();
    private final Map<K, Boolean> directMatches = new HashMap<>();
    private final Set<K> negative = new HashSet<>();
    private int generation;

    public DependencyPredicateCache(
        Function<K, V> resolver,
        Function<V, Collection<K>> dependencies,
        Predicate<K> predicate
    ) {
        this.resolver = resolver;
        this.dependencies = dependencies;
        this.predicate = predicate;
    }

    public boolean test(K rootName, V root) {
        int revision = generation;
        if (matches(rootName)) {
            return true;
        }
        var seen = new HashSet<K>();
        var pending = new ArrayDeque<K>();
        seen.add(rootName);
        boolean complete = true;
        var children = children(root);
        while (true) {
            for (var child : children) {
                // The root can be a blockstate variant, not resolver.apply(rootName).
                // A root back-edge therefore cannot establish a global negative result.
                if (child.equals(rootName)) {
                    complete = false;
                }
                if (seen.add(child)) {
                    pending.push(child);
                }
            }
            if (pending.isEmpty()) {
                break;
            }
            var name = pending.pop();
            if (negative.contains(name)) {
                children = List.of();
                continue;
            }
            var model = resolver.apply(name);
            if (matches(name)) {
                return true;
            }
            children = children(model);
        }
        if (complete && revision == generation) {
            seen.remove(rootName);
            negative.addAll(seen);
        }
        return false;
    }

    public void invalidate() {
        generation++;
        dependencyCache.clear();
        directMatches.clear();
        negative.clear();
    }

    private List<K> children(V model) {
        var cached = dependencyCache.get(model);
        if (cached == null) {
            int revision = generation;
            cached = List.copyOf(dependencies.apply(model));
            if (revision == generation) {
                dependencyCache.put(model, cached);
            }
        }
        return cached;
    }

    private boolean matches(K name) {
        var cached = directMatches.get(name);
        if (cached == null) {
            int revision = generation;
            cached = predicate.test(name);
            if (revision == generation) {
                directMatches.put(name, cached);
            }
        }
        return cached;
    }
}
