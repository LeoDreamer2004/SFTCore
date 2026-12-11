package org.leodreamer.sftcore.integration.jech;

import me.towdium.jecharacters.utils.Match;
import net.neoforged.fml.ModList;

import static org.leodreamer.sftcore.integration.IntegrateMods.JECH;

public final class JECHSearch {

    private JECHSearch() {}

    public static boolean contains(String text, String query) {
        return ModList.get().isLoaded(JECH) ? Match.contains(text, query) : text.contains(query);
    }
}
