package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

@DataGenScanned
public final class StructureLabels {

    private StructureLabels() {}

    @RegisterLanguage("Heating Coils")
    public static final String COILS = "sftcore.structure.heating_coils";
    @RegisterLanguage("Cleanroom Filters")
    public static final String FILTERS = "sftcore.structure.cleanroom_filters";
    @RegisterLanguage("Batteries")
    public static final String BATTERIES = "sftcore.structure.batteries";
    @RegisterLanguage("Lamp")
    public static final String LAMP = "sftcore.structure.lamp";
    @RegisterLanguage("Borderless Lamp")
    public static final String BORDERLESS_LAMP = "sftcore.structure.borlamp";
    @RegisterLanguage("Glass")
    public static final String GLASS = "sftcore.structure.glass";
    @RegisterLanguage("Muffler Hatch")
    public static final String MUFFLER = "sftcore.structure.muffler_hatch";
    @RegisterLanguage("Rotor Holder")
    public static final String ROTOR = "sftcore.structure.rotor_hatch";
}
