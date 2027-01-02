package org.leodreamer.sftcore.integration.ae2.gui;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.simple.GTWirelessControllerMachine;
import org.leodreamer.sftcore.common.machine.simple.me.WirelessGridHolder;
import org.leodreamer.sftcore.common.save.WirelessSavedData;
import org.leodreamer.sftcore.common.save.WirelessSavedData.State;

import com.gregtechceu.gtceu.common.mui.GTGuiTextures;
import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.Widget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.layout.Flow;
import brachy.modularui.widgets.menu.AbstractMenuButton;
import brachy.modularui.widgets.menu.Menu;
import brachy.modularui.widgets.textfield.TextFieldWidget;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.machine.simple.GTWirelessControllerMachine.NAME_LIMIT;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class WirelessMEPanel {

    @RegisterLanguage("Select network")
    public static final String CHOOSE = "gui.sftcore.wireless_me.choose";

    @RegisterLanguage("Saved networks")
    public static final String SAVED = "gui.sftcore.wireless_me.saved";

    @RegisterLanguage("Online")
    public static final String ONLINE = "gui.sftcore.wireless_me.online";

    @RegisterLanguage("Offline")
    public static final String OFFLINE = "gui.sftcore.wireless_me.offline";

    @RegisterLanguage("Wired")
    public static final String CABLED = "gui.sftcore.wireless_me.cabled";

    @RegisterLanguage("Conflict")
    public static final String CONFLICT = "gui.sftcore.wireless_me.conflict";

    @RegisterLanguage("Locked")
    public static final String LOCKED = "gui.sftcore.wireless_me.locked";

    @RegisterLanguage("No networks")
    public static final String NONE = "gui.sftcore.wireless_me.none";

    @RegisterLanguage("Disconnect")
    public static final String UNLINK = "gui.sftcore.wireless_me.unlink";

    @RegisterLanguage("Network name")
    public static final String NAME = "gui.sftcore.wireless_me.name";

    @RegisterLanguage("Create")
    public static final String CREATE = "gui.sftcore.wireless_me.create";

    @RegisterLanguage("Rename")
    public static final String RENAME = "gui.sftcore.wireless_me.rename";

    @RegisterLanguage("Name taken. Select the saved network above.")
    public static final String TAKEN = "gui.sftcore.wireless_me.taken";

    @RegisterLanguage("Create a network or select a saved one to restore its links.")
    public static final String HELP = "gui.sftcore.wireless_me.help";

    @RegisterLanguage("Renaming keeps all bindings. Right-click the name to detach.")
    public static final String KEEP = "gui.sftcore.wireless_me.keep";

    @RegisterLanguage("Use one name per ME grid and one grid per name. Wireless paused.")
    public static final String WARN = "gui.sftcore.wireless_me.warn";

    @RegisterLanguage("Cable in use. Unplug to resume the saved wireless link.")
    public static final String CABLE_HELP = "gui.sftcore.wireless_me.cable_help";

    @RegisterLanguage("Click to select. A single available network connects immediately.")
    public static final String QUICK = "gui.sftcore.wireless_me.quick";

    @RegisterLanguage("Shift-click to bind unwired, unassigned parts of this multiblock.")
    public static final String BATCH = "gui.sftcore.wireless_me.batch";

    @RegisterLanguage("Right-click to detach without deleting the network.")
    public static final String RIGHT = "gui.sftcore.wireless_me.right";

    @RegisterLanguage("No loaded controller. The binding is retained.")
    public static final String MISSING = "gui.sftcore.wireless_me.missing";

    @RegisterLanguage("Only the owning team can configure this device.")
    public static final String DENIED = "gui.sftcore.wireless_me.denied";

    private static final String SELECT_ACTION = "wireless_select";
    private static final String NAME_ACTION = "wireless_name";

    private record Entry(UUID id, String name, State state) {}

    private record View(@Nullable UUID selected, boolean online, boolean wired, boolean editable, List<Entry> entries) {

        private static final View EMPTY = new View(null, false, false, false, List.of());

        private @Nullable Entry current() {
            return entries.stream().filter(e -> e.id.equals(selected)).findFirst().orElse(null);
        }

        private boolean conflict() {
            var current = current();
            return current != null && current.state == State.CONFLICT;
        }

        private void write(RegistryFriendlyByteBuf buf) {
            buf.writeNullable(selected, UUIDUtil.STREAM_CODEC);
            buf.writeBoolean(online);
            buf.writeBoolean(wired);
            buf.writeBoolean(editable);
            buf.writeCollection(entries, (b, entry) -> {
                b.writeUUID(entry.id);
                b.writeUtf(entry.name, NAME_LIMIT);
                b.writeEnum(entry.state);
            });
        }

        private static View read(RegistryFriendlyByteBuf buf) {
            return new View(
                buf.readNullable(UUIDUtil.STREAM_CODEC), buf.readBoolean(), buf.readBoolean(),
                buf.readBoolean(),
                buf.readList(b -> new Entry(b.readUUID(), b.readUtf(NAME_LIMIT), b.readEnum(State.class)))
            );
        }
    }

    private final PanelSyncManager sync;
    private final GenericSyncValue<RegistryFriendlyByteBuf, View> view;
    private final boolean controller;

    private WirelessMEPanel(IGridConnectedMachine machine, PanelSyncManager sync) {
        this.sync = sync;
        controller = machine instanceof GTWirelessControllerMachine;
        view = GenericSyncValue.<RegistryFriendlyByteBuf, View>builder(View.class)
            .getter(() -> snapshot(machine)).serializer((buf, value) -> value.write(buf)).deserializer(View::read)
            .copyImmutable().equalsDefault().build();
        sync.syncValue("wireless_view", view);
        sync.registerServerSyncedAction(SELECT_ACTION, packet -> {
            var id = packet.readNullable(UUIDUtil.STREAM_CODEC);
            if (machine instanceof GTWirelessControllerMachine endpoint) {
                endpoint.select(sync.getPlayer(), id);
            } else {
                machine.self().getTraitOrThrow(WirelessGridHolder.class)
                    .select(sync.getPlayer(), id, packet.readBoolean());
            }
        });
    }

    private View snapshot(IGridConnectedMachine machine) {
        var self = machine.self();
        if (!(self.getLevel() instanceof ServerLevel level) || !sync.isInitialised()) {
            return View.EMPTY;
        }
        var player = sync.getPlayer();
        var online = machine.getMainNode().isOnline() && machine.getMainNode().isPowered();
        if (!WirelessSavedData.mayConfigure(self, player)) {
            return new View(null, online, false, false, List.of());
        }
        var data = WirelessSavedData.get(level);
        var entries = data.forTeam(player).entrySet().stream()
            .map(e -> new Entry(e.getKey(), e.getValue().name(), data.state(e.getKey())))
            .sorted(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER)).toList();
        if (machine instanceof GTWirelessControllerMachine endpoint) {
            return new View(endpoint.getNetworkId(), online, false, true, entries);
        }
        var port = self.getTraitOrThrow(WirelessGridHolder.class);
        return new View(port.getTarget(), online, port.isWired(), true, entries);
    }

    public static IWidget header(IGridConnectedMachine machine, PanelSyncManager sync) {
        return new WirelessMEPanel(machine, sync).bar(machine instanceof MEPatternBufferPartMachine ? 162 : 144);
    }

    private Flow bar(int width) {
        var status = new Widget<>().size(48, 14).background(GTGuiTextures.DISPLAY)
            .overlay((context, x, y, w, h, theme) -> {
                var current = view.getValue();
                var error = !current.wired && current.conflict();
                var label = error ? CONFLICT : current.online ? ONLINE : OFFLINE;
                var graphics = context.getGraphics();
                var color = error || !current.online ? 0xFFFF6868 : 0xFF67EAC5;
                graphics.fill(x + 4, y + 5, x + 8, y + 9, color);
                graphics.drawString(
                    Minecraft.getInstance().font, Component.translatable(label), x + 11, y + 3, color, false
                );
            }).tooltipAutoUpdate(true)
            .tooltipDynamic(t -> t.addLine(Text.lang(view.getValue().online ? ONLINE : OFFLINE)));
        return Flow.row().size(width, 14).marginBottom(2).childPadding(2).child(status)
            .child(new NetworkButton().size(width - 50, 14));
    }

    public static IWidget controller(GTWirelessControllerMachine machine, PanelSyncManager sync) {
        var panel = new WirelessMEPanel(machine, sync);
        sync.registerServerSyncedAction(
            NAME_ACTION,
            buf -> machine.rename(sync.getPlayer(), buf.readNullable(UUIDUtil.STREAM_CODEC), buf.readUtf(NAME_LIMIT))
        );
        var field = new TextFieldWidget().setMaxLength(NAME_LIMIT).size(112, 18);
        var save = new ButtonWidget<>().size(44, 18)
            .overlay(
                Text.dynamic(() -> Component.translatable(panel.view.getValue().selected == null ? CREATE : RENAME))
            )
            .onMousePressed((context, button) -> {
                var current = panel.view.getValue();
                var name = field.getText().strip();
                if (button == 0 && current.editable && !name.isEmpty() && !taken(current, name)) {
                    sync.callSyncedAction(NAME_ACTION, buf -> {
                        buf.writeNullable(current.selected, UUIDUtil.STREAM_CODEC);
                        buf.writeUtf(name, NAME_LIMIT);
                    });
                }
                return true;
            });
        return Flow.col().width(160).coverChildrenHeight().center().childPadding(4)
            .child(panel.bar(160))
            .child(Text.lang(NAME).asWidget().width(160).color(0xFF404653))
            .child(Flow.row().size(160, 18).childPadding(4).child(field).child(save))
            .child(Text.dynamic(() -> {
                var current = panel.view.getValue();
                if (!current.editable) {
                    return Component.translatable(DENIED);
                }
                if (current.conflict() || taken(current, field.getText().strip())) {
                    return Component.translatable(current.conflict() ? WARN : TAKEN)
                        .withColor(0xAB2531);
                }
                return Component.translatable(current.selected == null ? HELP : KEEP);
            }).asWidget().width(160).height(32).color(0xFF454A55));
    }

    private static boolean taken(View current, String name) {
        return current.entries.stream().anyMatch(e -> !e.id.equals(current.selected) && e.name.equalsIgnoreCase(name));
    }

    private final class NetworkButton extends AbstractMenuButton<NetworkButton> {

        private String label(View current, @Nullable Entry entry) {
            if (!current.editable) {
                return Component.translatable(LOCKED).getString();
            }
            if (current.wired) {
                return Component.translatable(CABLED).getString() + (entry == null ? "" : " / " + entry.name);
            }
            return entry == null ? Component.translatable(controller ? SAVED : CHOOSE).getString() : entry.name;
        }

        private NetworkButton() {
            super("wireless_networks");
            openOnHover = false;
            overlay((context, x, y, width, height, theme) -> {
                var current = view.getValue();
                var entry = current.current();
                var font = Minecraft.getInstance().font;
                var graphics = context.getGraphics();
                var label = label(current, entry);
                var color = theme.getTextColor();
                for (int i = 0; i < 3; i++) {
                    graphics.fill(x + 4 + i * 3, y + 8 - i * 2, x + 6 + i * 3, y + 10, color);
                    if (current.editable && !current.wired) {
                        graphics.fill(x + width - 10 + i, y + 6 + i, x + width - 5 - i, y + 7 + i, color);
                    }
                }
                graphics.drawString(
                    font, font.plainSubstrByWidth(label, width - 28), x + 15, y + 3, color, theme.isTextShadow()
                );
            });
            tooltipAutoUpdate(true).tooltipDynamic(t -> {
                var current = view.getValue();
                var entry = current.current();
                if (!current.editable) {
                    t.addLine(Text.lang(DENIED));
                    return;
                }
                if (entry != null) {
                    t.addLine(Text.str(entry.name));
                }
                if (current.wired) {
                    t.addLine(Text.lang(CABLE_HELP));
                } else {
                    if (current.conflict()) {
                        t.addLine(Text.lang(WARN));
                    } else if (entry != null && entry.state == State.MISSING) {
                        t.addLine(Text.lang(MISSING));
                    }
                    if (!controller) {
                        t.addLine(Text.lang(QUICK)).addLine(Text.lang(BATCH));
                    }
                }
                if (current.selected != null) {
                    t.addLine(Text.lang(RIGHT));
                }
            });
        }

        private void select(@Nullable UUID id) {
            sync.callSyncedAction(SELECT_ACTION, buf -> {
                buf.writeNullable(id, UUIDUtil.STREAM_CODEC);
                if (!controller) {
                    buf.writeBoolean(Screen.hasShiftDown());
                }
            });
            closeMenu(false);
        }

        @Override
        public Result onMousePressed(int button) {
            var current = view.getValue();
            if (!current.editable) {
                return Result.SUCCESS;
            }
            if (button == 1 && current.selected != null) {
                select(null);
                return Result.SUCCESS;
            }
            if (current.wired || button != 0) {
                return Result.SUCCESS;
            }
            if (!isOpen()) {
                if (!controller && current.selected == null) {
                    var available = current.entries.stream().filter(e -> e.state == State.AVAILABLE).toList();
                    if (available.size() == 1) {
                        select(available.getFirst().id);
                        return Result.SUCCESS;
                    }
                }
                setMenu(null);
            }
            return super.onMousePressed(button);
        }

        @Override
        protected Menu<?> createMenu() {
            var current = view.getValue();
            var rows = new ListWidget<>().widthRel(1f).maxSize(96);
            for (var entry : current.entries) {
                var enabled = controller || entry.state == State.AVAILABLE;
                rows.child(
                    new ButtonWidget<>().widthRel(1f).height(16)
                        .overlay((context, x, y, w, h, theme) -> {
                            var graphics = context.getGraphics();
                            var font = Minecraft.getInstance().font;
                            var color = switch (entry.state) {
                                case AVAILABLE -> 0xFF1D7963;
                                case MISSING -> 0xFF696E7B;
                                case CONFLICT -> 0xFFB32538;
                            };
                            graphics.fill(x + 4, y + 6, x + 8, y + 10, color);
                            if (entry.id.equals(current.selected)) {
                                graphics.renderOutline(x + 2, y + 4, 8, 8, theme.getTextColor());
                            }
                            graphics.drawString(
                                font, font.plainSubstrByWidth(entry.name, w - 15), x + 11, y + 4,
                                theme.getTextColor(), theme.isTextShadow()
                            );
                        })
                        .tooltipDynamic(t -> {
                            t.addLine(Text.str(entry.name));
                            if (entry.state != State.AVAILABLE) {
                                t.addLine(Text.lang(entry.state == State.MISSING ? MISSING : WARN));
                            }
                        })
                        .onMousePressed((context, button) -> {
                            if (button == 0 && enabled) {
                                select(entry.id);
                            }
                            return true;
                        })
                );
            }
            if (current.selected != null) {
                rows.child(
                    new ButtonWidget<>().widthRel(1f).height(16).overlay(Text.lang(UNLINK))
                        .onMousePressed((context, button) -> {
                            select(null);
                            return true;
                        })
                );
            } else if (current.entries.isEmpty()) {
                rows.child(Text.lang(NONE).asWidget().widthRel(1f).height(12).textAlign(Alignment.Center));
            }
            return new Menu<>().widthRel(1f).coverChildrenHeight().padding(2).child(rows);
        }
    }
}
