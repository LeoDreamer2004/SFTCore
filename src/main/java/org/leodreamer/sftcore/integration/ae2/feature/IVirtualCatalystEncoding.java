package org.leodreamer.sftcore.integration.ae2.feature;

import appeng.api.stacks.GenericStack;

import java.util.List;

public interface IVirtualCatalystEncoding {

    boolean sftcore$getVirtualCatalystsEnabled();

    void sftcore$setVirtualCatalystsEnabled(boolean enabled);

    void sftcore$setVirtualCatalysts(List<GenericStack> catalysts);
}
