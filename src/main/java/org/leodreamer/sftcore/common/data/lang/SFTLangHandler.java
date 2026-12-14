package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.advancement.SFTAdvancementBuilder;
import org.leodreamer.sftcore.integration.ponder.SFTPonderPlugin;
import org.leodreamer.sftcore.util.ReflectUtils;

import com.gregtechceu.gtceu.data.lang.LangHandler;

import net.minecraft.MethodsReturnNonnullByDefault;

import com.tterrag.registrate.providers.RegistrateLangProvider;
import net.createmod.ponder.foundation.PonderIndex;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SFTLangHandler extends LangHandler {

    public static void init(RegistrateLangProvider provider) {
        for (var entry : SFTTooltipsBuilder.LANG.entrySet()) {
            provider.add(entry.getKey(), entry.getValue());
        }

        for (var entry : SFTAdvancementBuilder.LANG.entrySet()) {
            provider.add(entry.getKey(), entry.getValue());
        }

        for (var clazz : ReflectUtils.getClassesWithAnnotation(DataGenScanned.class)) {
            var languageFields = ReflectUtils
                .getStaticFieldsWithAnnotation(clazz, RegisterLanguage.class, String.class);
            for (var entry : languageFields) {
                String key = entry.getValue();
                String translation = entry.getKey().value();
                provider.add(key, translation);
            }
        }

        PonderIndex.addPlugin(new SFTPonderPlugin());
        PonderIndex.getLangAccess().provideLang(SFTCore.MOD_ID, provider::add);
    }
}
