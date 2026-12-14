package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.cover.WirelessTransferTarget;
import org.leodreamer.sftcore.common.item.cepattern.CEPatternData;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternData;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.CustomData;

import appeng.api.stacks.GenericStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

public final class SFTDataComponents {

    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister
        .createDataComponents(Registries.DATA_COMPONENT_TYPE, SFTCore.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CEPatternData>> CE_PATTERN = COMPONENTS
        .registerComponentType(
            "ce_pattern", builder -> builder.persistent(CEPatternData.CODEC)
                .networkSynchronized(ByteBufCodecs.fromCodec(CEPatternData.CODEC))
        );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WildcardPatternData>> WILDCARD_PATTERN = COMPONENTS
        .registerComponentType(
            "wildcard_pattern", builder -> builder.persistent(WildcardPatternData.CODEC)
                .networkSynchronized(WildcardPatternData.STREAM_CODEC)
        );
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> MEK_TERMINAL_CONFIG = COMPONENTS
        .registerComponentType(
            "mek_terminal_config", builder -> builder.persistent(CustomData.CODEC)
                .networkSynchronized(ByteBufCodecs.COMPOUND_TAG.map(CustomData::of, CustomData::copyTag))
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

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> CWU_LINK = COMPONENTS
        .registerComponentType(
            "cwu_link", builder -> builder.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC)
        );

    private SFTDataComponents() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }
}
