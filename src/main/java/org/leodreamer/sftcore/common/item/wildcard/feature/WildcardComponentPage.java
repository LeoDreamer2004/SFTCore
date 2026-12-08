package org.leodreamer.sftcore.common.item.wildcard.feature;

import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternUIProvider;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;

import brachy.modularui.api.ISyncedAction;
import brachy.modularui.api.drawable.Text;
import brachy.modularui.api.widget.IWidget;
import brachy.modularui.utils.Alignment;
import brachy.modularui.value.sync.DynamicLinkedSyncHandler;
import brachy.modularui.value.sync.GenericSyncValue;
import brachy.modularui.value.sync.PanelSyncManager;
import brachy.modularui.widget.EmptyWidget;
import brachy.modularui.widget.ParentWidget;
import brachy.modularui.widgets.ButtonWidget;
import brachy.modularui.widgets.ListWidget;
import brachy.modularui.widgets.dynamic.DynamicWidget;
import brachy.modularui.widgets.layout.Flow;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class WildcardComponentPage<T extends WildcardComponentUI> {

    public static final int MAX_COMPONENTS = 6;

    @Getter
    protected final List<T> components;
    protected final String syncPrefix;
    protected final PanelSyncManager syncManager;

    // Sync handlers capture component instances, so deleting a row must not change the remaining keys.
    private final List<Integer> componentIds = new ArrayList<>();
    private final Function<CompoundTag, List<T>> reader;
    private final BiConsumer<CompoundTag, List<T>> writer;
    private final GenericSyncValue<RegistryFriendlyByteBuf, CompoundTag> structureValue;
    private final List<Supplier<ButtonWidget<?>>> addButtonSuppliers = new ArrayList<>();
    private CompoundTag structure;
    private int nextId;

    protected WildcardComponentPage(
        String syncPrefix,
        List<T> components,
        PanelSyncManager syncManager,
        Function<CompoundTag, List<T>> reader,
        BiConsumer<CompoundTag, List<T>> writer
    ) {
        this.syncPrefix = syncPrefix;
        this.syncManager = syncManager;
        this.reader = reader;
        this.writer = writer;
        this.components = components.stream().filter(Objects::nonNull).limit(MAX_COMPONENTS)
            .collect(Collectors.toCollection(ArrayList::new));
        this.components.forEach(component -> componentIds.add(nextId++));
        structure = writeStructure();
        structureValue = GenericSyncValue.<RegistryFriendlyByteBuf, CompoundTag>builder(CompoundTag.class)
            .getter(() -> structure).setter(this::readStructure)
            .serializer((buf, tag) -> buf.writeNbt(tag)).deserializer(buf -> buf.readNbt())
            .copy(CompoundTag::copy).build();
        syncManager.syncValue(syncPrefix + "_components", structureValue);
        registerPageAction("remove", packet -> removeComponent(componentIds.indexOf(packet.readVarInt())));
    }

    public IWidget createWidget(Runnable onSave) {
        var dynamic = new DynamicLinkedSyncHandler<>(structureValue)
            .widgetProvider((sm, value) -> createList());
        syncManager.syncValue(syncPrefix + "_page", dynamic);
        var buttons = Flow.row().width(WildcardPatternUIProvider.PAGE_WIDTH).height(20).bottom(0).childPadding(2);
        addButtonSuppliers.forEach(button -> buttons.child(button.get()));
        var spacer = new EmptyWidget();
        spacer.resizer().expanded(true);
        buttons.child(spacer);
        buttons.child(
            WildcardPatternUIProvider.createButton(
                32,
                Text.lang(WildcardPatternUIProvider.SAVE_LABEL).scale(0.7f), onSave
            )
        );
        return new ParentWidget<>().size(WildcardPatternUIProvider.PAGE_WIDTH, WildcardPatternUIProvider.EDITOR_HEIGHT)
            .child(new DynamicWidget<>().size(WildcardPatternUIProvider.PAGE_WIDTH, 154).syncHandler(dynamic))
            .child(buttons);
    }

    private IWidget createList() {
        var list = new ListWidget<>().width(WildcardPatternUIProvider.PAGE_WIDTH).height(154)
            .crossAxisAlignment(Alignment.CrossAxis.START);
        for (int i = 0; i < components.size(); i++) {
            int id = componentIds.get(i);
            list.child(
                new ParentWidget<>().size(WildcardPatternUIProvider.ROW_WIDTH, 25)
                    .child(
                        components.get(i).createLine(
                            () -> syncManager.callSyncedAction(syncPrefix + "_remove", buf -> buf.writeVarInt(id)),
                            syncManager, syncPrefix + "_row_" + id
                        )
                    )
            );
        }
        return list;
    }

    protected void addComponent(T component) {
        if (components.size() >= MAX_COMPONENTS) return;
        saveDrafts();
        components.add(component);
        componentIds.add(nextId++);
        refreshStructure();
    }

    private void removeComponent(int index) {
        if (index < 0 || index >= components.size()) return;
        saveDrafts();
        components.remove(index);
        componentIds.remove(index);
        refreshStructure();
    }

    private CompoundTag writeStructure() {
        var tag = new CompoundTag();
        writer.accept(tag, components);
        tag.putIntArray("rows", componentIds);
        return tag;
    }

    private void readStructure(CompoundTag tag) {
        saveDrafts();
        var decoded = reader.apply(tag);
        var ids = tag.getIntArray("rows");
        var next = new ArrayList<T>();
        for (int i = 0; i < decoded.size(); i++) {
            int existing = componentIds.indexOf(ids[i]);
            next.add(
                existing >= 0 && components.get(existing).getClass() == decoded.get(i).getClass() ?
                    components.get(existing) : decoded.get(i)
            );
        }
        components.clear();
        components.addAll(next);
        componentIds.clear();
        for (int id : ids) componentIds.add(id);
        structure = tag;
    }

    private void refreshStructure() {
        structure = writeStructure();
        structureValue.notifyUpdate();
    }

    public void saveDrafts() {
        components.forEach(WildcardComponentUI::onSave);
    }

    protected void register(String action, Supplier<T> componentSupplier, String label, String tooltip) {
        registerPageAction(action, packet -> addComponent(componentSupplier.get()));
        addButtonSuppliers.add(
            () -> WildcardPatternUIProvider.createButton(
                32, Text.lang(label).scale(0.65f), () -> syncManager.callSyncedAction(syncPrefix + "_" + action)
            ).tooltipDynamic(tooltips -> tooltips.addLine(Text.lang(tooltip)))
        );
    }

    protected void registerPageAction(String action, ISyncedAction handler) {
        syncManager.registerServerSyncedAction(syncPrefix + "_" + action, handler);
    }
}
