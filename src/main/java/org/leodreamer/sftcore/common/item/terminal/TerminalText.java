package org.leodreamer.sftcore.common.item.terminal;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

@DataGenScanned
final class TerminalText {

    private TerminalText() {}

    @RegisterLanguage("Right-click in the air to open settings")
    static final String CONFIGURE = "gui.sftcore.terminal.configure";

    @RegisterLanguage("Shift + right-click controller to build")
    static final String BUILD = "gui.sftcore.terminal.build";

    @RegisterLanguage("Shift + right-click controller to dismantle")
    static final String REMOVE = "gui.sftcore.terminal.remove";

    @RegisterLanguage("Scan controller first")
    static final String SCAN_FIRST = "gui.sftcore.terminal.scan_first";

    @RegisterLanguage("Build")
    static final String CONSTRUCT = "gui.sftcore.terminal.construct";

    @RegisterLanguage("No layout")
    static final String UNSUPPORTED = "gui.sftcore.terminal.unsupported";

    @RegisterLanguage("Settings")
    static final String GENERAL = "gui.sftcore.terminal.general";

    @RegisterLanguage("Structure")
    static final String STRUCTURE = "gui.sftcore.terminal.structure";

    @RegisterLanguage("Materials")
    static final String MATERIALS = "gui.sftcore.terminal.materials";

    @RegisterLanguage("Docking")
    static final String DOCKING = "gui.sftcore.terminal.docking";

    @RegisterLanguage("ME supply")
    static final String USE_AE = "gui.sftcore.terminal.use_ae";

    @RegisterLanguage("ME first, then inventory")
    static final String USE_AE_TIP = "gui.sftcore.terminal.use_ae_tip";

    @RegisterLanguage("Mirror")
    static final String FLIP = "gui.sftcore.terminal.flip";

    @RegisterLanguage("Mirror layout")
    static final String FLIP_TIP = "gui.sftcore.terminal.flip_tip";

    @RegisterLanguage("Replace")
    static final String REPLACE = "gui.sftcore.terminal.replace";

    @RegisterLanguage("Only replace tiered blocks and end-column crystals")
    static final String REPLACE_TIP = "gui.sftcore.terminal.replace_tip";

    @RegisterLanguage("Dismantle")
    static final String DISMANTLE = "gui.sftcore.terminal.dismantle";

    @RegisterLanguage("Keep controller")
    static final String DISMANTLE_TIP = "gui.sftcore.terminal.dismantle_tip";

    @RegisterLanguage("Auto")
    static final String AUTOMATIC = "gui.sftcore.terminal.automatic";

    @RegisterLanguage("Repeats")
    static final String REPEATS = "gui.sftcore.terminal.repeats";

    @RegisterLanguage("Module tier")
    static final String LEVEL = "gui.sftcore.terminal.level";

    @RegisterLanguage("Fixed layout")
    static final String FIXED = "gui.sftcore.terminal.fixed";

    @RegisterLanguage("All layers")
    static final String ALL = "gui.sftcore.terminal.all";

    @RegisterLanguage("Layer %s/%s")
    static final String LAYER = "gui.sftcore.terminal.layer";

    @RegisterLanguage("Reset view")
    static final String RESET = "gui.sftcore.terminal.reset";

    @RegisterLanguage("Inventory")
    static final String SUPPLY = "gui.sftcore.terminal.supply";

    @RegisterLanguage("Port %s/%s")
    static final String PORT = "gui.sftcore.terminal.port";

    @RegisterLanguage("Dock here")
    static final String TARGET = "gui.sftcore.terminal.target";

    @RegisterLanguage("Modules")
    static final String MODULES = "gui.sftcore.terminal.modules";

    @RegisterLanguage("Open")
    static final String AVAILABLE = "gui.sftcore.terminal.available";

    @RegisterLanguage("Connected")
    static final String CONNECTED = "gui.sftcore.terminal.connected";

    @RegisterLanguage("Stopped")
    static final String DISABLED = "gui.sftcore.terminal.disabled";

    @RegisterLanguage("No core")
    static final String NO_CORE = "gui.sftcore.terminal.no_core";

    @RegisterLanguage("Core conflict")
    static final String CONFLICT = "gui.sftcore.terminal.conflict";

    @RegisterLanguage("Unformed")
    static final String UNFORMED = "gui.sftcore.terminal.unformed";

    @RegisterLanguage("Offline")
    static final String OFFLINE = "gui.sftcore.terminal.offline";

    @RegisterLanguage("North")
    static final String NORTH = "gui.sftcore.terminal.north";

    @RegisterLanguage("South")
    static final String SOUTH = "gui.sftcore.terminal.south";

    @RegisterLanguage("West")
    static final String WEST = "gui.sftcore.terminal.west";

    @RegisterLanguage("East")
    static final String EAST = "gui.sftcore.terminal.east";

    @RegisterLanguage("Up")
    static final String UP = "gui.sftcore.terminal.up";

    @RegisterLanguage("Down")
    static final String DOWN = "gui.sftcore.terminal.down";

    @RegisterLanguage("Previous")
    static final String PREVIOUS = "gui.sftcore.terminal.previous";

    @RegisterLanguage("Next")
    static final String NEXT = "gui.sftcore.terminal.next";
}
