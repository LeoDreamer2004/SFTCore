package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.common.data.lang.SFTLangHandler;
import org.leodreamer.sftcore.common.data.tag.SFTItemTagLoader;
import org.leodreamer.sftcore.integration.create.SFTCreateRecipeGen;

import com.tterrag.registrate.providers.ProviderType;

import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

public class SFTDataGen {

    public static void init() {
        REGISTRATE.addDataGenerator(ProviderType.ADVANCEMENT, SFTAdvancements::init);
        REGISTRATE.addDataGenerator(ProviderType.LANG, SFTLangHandler::init);
        REGISTRATE.addDataGenerator(ProviderType.ITEM_TAGS, SFTItemTagLoader::init);
        REGISTRATE.addDataGenerator(ProviderType.RECIPE, SFTCreateRecipeGen::init);
    }
}
