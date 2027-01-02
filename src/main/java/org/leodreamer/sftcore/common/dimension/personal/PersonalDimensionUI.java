package org.leodreamer.sftcore.common.dimension.personal;

import org.leodreamer.sftcore.client.gui.dimension.DimensionEditor;
import org.leodreamer.sftcore.common.block.VoidPortalBlockEntity;
import org.leodreamer.sftcore.common.data.SFTDimensions;

import com.gregtechceu.gtceu.utils.GTUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

import brachy.modularui.factory.PosGuiData;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.PanelSyncManager;
import io.netty.buffer.ByteBuf;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class PersonalDimensionUI {

    private static final StreamCodec<ByteBuf, PersonalDimensionSettings> SETTINGS = ByteBufCodecs
        .fromCodec(PersonalDimensionSettings.CODEC);
    private static final String LOAD = "load";
    private static final String SAVE = "save";

    private PersonalDimensionUI() {}

    public static ModularPanel<?> build(
        VoidPortalBlockEntity portal, PosGuiData data, PanelSyncManager sync, UISettings settings
    ) {
        var panel = ModularPanel.defaultPanel("personal_dimension", 310, 188);
        // MUI requires the action on both sides, including the sender.
        if (data.getPlayer() instanceof ServerPlayer player) {
            settings.canInteractWith(other -> other == player && PortalTravel.canEdit(player, portal));
            if (!PortalTravel.canEdit(player, portal)) {
                return panel;
            }
            var initial = PersonalDimensions.get(player.serverLevel().getServer()).settings(player.getUUID());
            sync.registerClientSyncedAction(LOAD, ignored -> {});
            sync.registerServerSyncedAction(
                SAVE, packet -> PortalTravel.apply(player, portal, SETTINGS.decode(packet), initial == null)
            );
            sync.addOpenListener(
                ignored -> sync.callSyncedAction(LOAD, packet -> packet.writeNullable(initial, SETTINGS))
            );
            return panel;
        }
        var editor = new DimensionEditor();
        sync.registerServerSyncedAction(SAVE, ignored -> {});
        sync.registerClientSyncedAction(LOAD, packet -> editor.load(packet.readNullable(SETTINGS)));
        var title = GTUtil.getDimensionName(SFTDimensions.personal(data.getPlayer().getUUID()));
        return editor
            .build(panel, title, value -> sync.callSyncedAction(SAVE, packet -> SETTINGS.encode(packet, value)));
    }
}
