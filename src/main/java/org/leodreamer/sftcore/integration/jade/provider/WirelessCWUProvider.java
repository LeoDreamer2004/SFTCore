package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.common.machine.multiblock.part.TeamCWUHatchPartMachine;
import org.leodreamer.sftcore.util.TeamUtils;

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
public class WirelessCWUProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final WirelessCWUProvider INSTANCE = new WirelessCWUProvider();

    @RegisterLanguage("[SFTCore] Wireless CWU Monitor")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.wireless_cwu_provider";

    private static final String PRESENT = "wireless_cwu_present";

    private static final String OWNER = "wireless_cwu_owner";

    private static final String CWU = "wireless_cwu_stored";

    @RegisterLanguage("Available: %s CWU/t")
    private static final String TOOLTIP_CWU = "config.jade.plugin_sftcore.wireless_cwu_hatch_provider.tooltip.1";

    @RegisterLanguage("No owner")
    private static final String TOOLTIP_1 = "sftcore.jade.wireless_cwu.no_owner";

    @RegisterLanguage("Bind to: %s")
    private static final String TOOLTIP_2 = "sftcore.jade.wireless_cwu.bound";

    @RegisterLanguage("Bind to unknown user: %s")
    private static final String TOOLTIP_3 = "sftcore.jade.wireless_cwu.unknown_owner";

    private WirelessCWUProvider() {}

    @Override
    public ResourceLocation getUid() {
        return SFTCore.id("wireless_cwu_provider");
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof TeamCWUHatchPartMachine holder)) {
            return;
        }
        tag.putBoolean(PRESENT, true);
        var owner = holder.getOwnerUUID();
        var container = holder.getNetwork();
        if (owner != null && container != null) {
            tag.putUUID(OWNER, owner);
            tag.putInt(CWU, container.getAvailableCWUt());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var tag = accessor.getServerData();
        if (!tag.getBoolean(PRESENT)) {
            return;
        }
        if (!tag.hasUUID(OWNER)) {
            tooltip.add(Component.translatable(TOOLTIP_1));
            return;
        }
        var owner = tag.getUUID(OWNER);
        if (TeamUtils.hasOwner(accessor.getLevel(), owner)) {
            tooltip.add(
                Component.translatable(
                    TOOLTIP_2, TeamUtils.getName(accessor.getLevel(), owner)
                )
            );
        } else {
            tooltip.add(Component.translatable(TOOLTIP_3, owner));
        }
        var amount = Component.literal(FormattingUtil.formatNumberReadable(tag.getInt(CWU)))
            .withStyle(ChatFormatting.GOLD);
        tooltip.add(Component.translatable(TOOLTIP_CWU, amount));
    }
}
