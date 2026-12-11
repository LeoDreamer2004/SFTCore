package org.leodreamer.sftcore.api.recipe.cache;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerGroup;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeHandlerList;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;

import net.minecraft.MethodsReturnNonnullByDefault;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class RecipeHandlerCache {

    private final EnumMap<IO, Groups> groups = new EnumMap<>(IO.class);

    public void clear() {
        groups.clear();
    }

    public HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> getGroups(IO io, List<RecipeHandlerList> handlers) {
        return groups.computeIfAbsent(io, ignored -> new Groups()).get(handlers);
    }

    private static final class Groups {

        private RecipeHandlerList[] handlers = new RecipeHandlerList[0];
        private RecipeHandlerGroup[] keys = new RecipeHandlerGroup[0];
        private boolean[] bypass = new boolean[0];
        private HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> grouped = new HashMap<>();

        private HashMap<RecipeHandlerGroup, List<RecipeHandlerList>> get(List<RecipeHandlerList> current) {
            if (matches(current)) {
                return grouped;
            }
            handlers = current.toArray(RecipeHandlerList[]::new);
            keys = new RecipeHandlerGroup[handlers.length];
            bypass = new boolean[handlers.length];
            // A new map also keeps an outer recipe attempt stable if a handler re-enters recipe processing.
            grouped = new HashMap<>();
            for (int i = 0; i < handlers.length; i++) {
                var handler = handlers[i];
                keys[i] = handler.getGroup();
                bypass[i] = handler.doesCapabilityBypassDistinct();
                RecipeHelper.addToRecipeHandlerMap(keys[i], handler, grouped);
            }
            return grouped;
        }

        private boolean matches(List<RecipeHandlerList> current) {
            if (handlers.length != current.size()) {
                return false;
            }
            for (int i = 0; i < handlers.length; i++) {
                var handler = current.get(i);
                if (
                    handler != handlers[i] || handler.getGroup() != keys[i] ||
                        handler.doesCapabilityBypassDistinct() != bypass[i]
                ) {
                    return false;
                }
            }
            return true;
        }
    }
}
