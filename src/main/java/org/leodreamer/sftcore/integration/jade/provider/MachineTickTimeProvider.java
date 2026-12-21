package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.integration.gregtech.MachineTickTime;

import com.gregtechceu.gtceu.utils.lang.FormattingUtil;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class MachineTickTimeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final MachineTickTimeProvider INSTANCE = new MachineTickTimeProvider();

    @RegisterLanguage("Machine Tick Time")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.machine_tick_time";

    @RegisterLanguage("Machine Tick Time: %s µs/t")
    private static final String TOOLTIP = "sftcore.jade.gtceu.machine_tick_time";

    private static final ResourceLocation ID = SFTCore.id("machine_tick_time");
    private static final String MICROS = ID.toString();

    private MachineTickTimeProvider() {}

    @Override
    public ResourceLocation getUid() {
        return ID;
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof MachineTickTime.Source machine) {
            double micros = machine.sftcore$observeTickMicros();
            if (micros > 0) {
                tag.putFloat(MICROS, (float) micros);
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        float micros = accessor.getServerData().getFloat(MICROS);
        if (micros > 0) {
            var value = Component.literal(FormattingUtil.formatNumber2Places(micros)).withColor(color(micros));
            tooltip.add(Component.translatable(TOOLTIP, value).withStyle(ChatFormatting.GRAY));
        }
    }

    private static int color(float micros) {
        if (micros < 10) {
            return 0x55FF55;
        }
        if (micros < 50) {
            return 0xFFFF55;
        }
        return micros < 100 ? 0xFF8C00 : 0xFF5555;
    }
}
