package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.gui.monitor.WirelessMonitorSettings;
import org.leodreamer.sftcore.common.cover.WirelessTransferTarget;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternData;
import org.leodreamer.sftcore.common.item.mekterminal.MekTerminalData;
import org.leodreamer.sftcore.common.item.terminal.TerminalSettings;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternData;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Unit;

import appeng.api.stacks.GenericStack;
import com.mojang.serialization.Codec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTDataComponents {

    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister
        .createDataComponents(Registries.DATA_COMPONENT_TYPE, SFTCore.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> VIRTUAL_ITEM = flag(
        "virtual_item"
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> CREATIVE_FLUID_ACCURATE = flag(
        "creative_fluid_accurate"
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CREATIVE_FLUID_CAPACITY = COMPONENTS
        .registerComponentType(
            "creative_fluid_capacity", builder -> builder.persistent(ExtraCodecs.POSITIVE_INT)
                .networkSynchronized(ByteBufCodecs.VAR_INT)
        );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<TerminalSettings>> TERMINAL_SETTINGS = register(
        "terminal_settings", TerminalSettings.CODEC
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WirelessMonitorSettings>> WIRELESS_MONITOR = register(
        "wireless_monitor", WirelessMonitorSettings.CODEC
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CEPatternData>> CE_PATTERN = register(
        "ce_pattern", CEPatternData.CODEC
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WildcardPatternData>> WILDCARD_PATTERN = COMPONENTS
        .registerComponentType(
            "wildcard_pattern", builder -> builder.persistent(WildcardPatternData.CODEC)
                .networkSynchronized(WildcardPatternData.STREAM_CODEC)
        );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MekTerminalData.Settings>> MEK_TERMINAL_CONFIG = register(
        "mek_terminal_config", MekTerminalData.Settings.CODEC
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> MEK_SELECTED_BUILDER = COMPONENTS
        .registerComponentType(
            "mek_selected_builder", builder -> builder.persistent(ResourceLocation.CODEC)
                .networkSynchronized(ResourceLocation.STREAM_CODEC)
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WirelessTransferTarget>> WIRELESS_TRANSFER_TARGET = COMPONENTS
        .registerComponentType(
            "wireless_transfer_target", builder -> builder.persistent(WirelessTransferTarget.CODEC)
                .networkSynchronized(ByteBufCodecs.fromCodec(WirelessTransferTarget.CODEC))
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<GenericStack>>> ME_OUTPUT_BUFFER = COMPONENTS
        .registerComponentType(
            "me_output_buffer", builder -> builder.persistent(GenericStack.FAULT_TOLERANT_LIST_CODEC)
                .networkSynchronized(GenericStack.STREAM_CODEC.apply(ByteBufCodecs.list()))
        );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> CWU_LINK = position(
        "cwu_link"
    );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> UPLINK_PAIR = position(
        "uplink_pair"
    );

    private SFTDataComponents() {}

    private static DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> position(String name) {
        return COMPONENTS.registerComponentType(
            name, builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC)
        );
    }

    private static DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> flag(String name) {
        return COMPONENTS.registerComponentType(
            name, builder -> builder.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
        );
    }

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(
        String name, Codec<T> codec
    ) {
        return COMPONENTS.registerComponentType(
            name, builder -> builder.persistent(codec).networkSynchronized(ByteBufCodecs.fromCodec(codec))
        );
    }

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }
}
