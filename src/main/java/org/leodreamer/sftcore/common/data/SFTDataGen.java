package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.common.data.lang.SFTLangHandler;
import org.leodreamer.sftcore.common.data.tag.SFTItemTagLoader;
import org.leodreamer.sftcore.integration.create.SFTCreateDataGen;

import com.tterrag.registrate.providers.ProviderType;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public class SFTDataGen {

    public static void init() {
        REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, SFTAdvancements::init);
        REGISTRATE.addDataGenerator(ProviderType.LANG, SFTLangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, SFTItemTagLoader::init);
    }

    public static void gatherData(GatherDataEvent event) {
        SFTCreateDataGen.gatherData(event);
    }
}
