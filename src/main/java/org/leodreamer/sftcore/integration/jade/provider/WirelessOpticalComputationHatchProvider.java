package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.LinkedCWUHatchPartMachine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

@DataGenScanned
public class WirelessOpticalComputationHatchProvider
    implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final WirelessOpticalComputationHatchProvider INSTANCE = new WirelessOpticalComputationHatchProvider();

    @RegisterLanguage("[SFTCore] Point-to-point wireless computation")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.wireless_optical_computation_hatch_provider";

    private static final String PRESENT = "wireless_computation_present";

    private static final String TRANSMITTER = "wireless_computation_transmitter";

    private static final String POSITION = "wireless_computation_position";

    @RegisterLanguage("Already bound to the receiving hatch (%s).")
    private static final String TRANSMITTER_BIND = "machine.sftcore.transmitter_hatch.bind";

    @RegisterLanguage("Not bound to the receiving hatch.")
    private static final String TRANSMITTER_UNBIND = "machine.sftcore.transmitter_hatch.unbind";

    @RegisterLanguage("Already bound to the transmitting hatch (%s).")
    private static final String RECEIVER_BIND = "machine.sftcore.receiver_hatch.bind";

    @RegisterLanguage("Not bound to the transmitting hatch")
    private static final String RECEIVER_UNBIND = "machine.sftcore.receiver_hatch.unbind";

    private WirelessOpticalComputationHatchProvider() {}

    @Override
    public ResourceLocation getUid() {
        return SFTCore.id("wireless_optical_computation_hatch_provider");
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof LinkedCWUHatchPartMachine holder)) {
            return;
        }
        tag.putBoolean(PRESENT, true);
        tag.putBoolean(TRANSMITTER, holder.isTransmitter());
        var partner = holder.partner();
        if (partner != null) {
            tag.putString(POSITION, partner.getBlockPos().toShortString());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var tag = accessor.getServerData();
        if (!tag.getBoolean(PRESENT)) {
            return;
        }
        boolean transmitter = tag.getBoolean(TRANSMITTER);
        if (tag.contains(POSITION)) {
            tooltip
                .add(Component.translatable(transmitter ? TRANSMITTER_BIND : RECEIVER_BIND, tag.getString(POSITION)));
        } else {
            tooltip.add(Component.translatable(transmitter ? TRANSMITTER_UNBIND : RECEIVER_UNBIND));
        }
    }
}
