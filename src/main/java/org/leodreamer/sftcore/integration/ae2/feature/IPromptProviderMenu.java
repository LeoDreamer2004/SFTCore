package org.leodreamer.sftcore.integration.ae2.feature;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public interface IPromptProviderMenu {

    String sftcore$getPrompt();

    void sftcore$setPrompt(String prompt);
}
