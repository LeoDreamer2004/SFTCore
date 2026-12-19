package org.leodreamer.sftcore.client.gui.tooltip;

enum TooltipIcon {

    MACHINE(0),
    CIRCUIT(10),
    BATTERY(20),
    INGOT(30),
    ORE(40),
    ORGANIC(50, 0xff5ce4b2),
    ACID(60, 0xffff8856),
    LIQUID(70, 0xff6db7ff),
    GAS(80, 0xff79e1e4),
    PLASMA(90, 0xffd797ff),
    TOOL(100, 0xff5adcce),
    EQUIPMENT(110, 0xffff8f99),

    WIRE(80, 10, 0),
    PIPE(90, 10, 0);

    final int u;
    final int v;
    final int tint;

    TooltipIcon(int u) {
        this(u, 0);
    }

    TooltipIcon(int u, int tint) {
        this(u, 0, tint);
    }

    TooltipIcon(int u, int v, int tint) {
        this.u = u;
        this.v = v;
        this.tint = tint;
    }
}
