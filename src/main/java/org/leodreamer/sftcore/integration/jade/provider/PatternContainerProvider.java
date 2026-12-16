package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.util.RLUtils;

import com.gregtechceu.gtceu.integration.jade.GTElementHelper;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.api.ui.IElementHelper;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public class PatternContainerProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final PatternContainerProvider INSTANCE = new PatternContainerProvider();

    @RegisterLanguage("Pattern Providers")
    static final String JADE_CONFIG = "config.jade.plugin_sftcore.pattern_container_provider";

    private static final String ITEM_PATTERNS = "ae_patterns_item";

    private static final String FLUID_PATTERNS = "ae_patterns_fluid";

    private static final int MAX_DISPLAY = 6;

    @RegisterLanguage("Patterns: ")
    private static final String TOOLTIP_PATTERNS = "sftcore.jade.ae2.pattern_provider.patterns";

    private PatternContainerProvider() {}

    @Override
    public ResourceLocation getUid() {
        return SFTCore.id("pattern_container_provider");
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var tag = accessor.getServerData();
        if (!tag.contains(ITEM_PATTERNS)) {
            return;
        }
        var itemPatterns = tag.getList(ITEM_PATTERNS, Tag.TAG_STRING);
        var fluidPatterns = tag.getList(FLUID_PATTERNS, Tag.TAG_STRING);
        if (itemPatterns.isEmpty() && fluidPatterns.isEmpty()) {
            return;
        }
        tooltip.add(Component.translatable(TOOLTIP_PATTERNS));
        for (var pattern : itemPatterns) {
            var item = RLUtils.getItemByName(pattern.getAsString());
            if (item == null) {
                continue;
            }
            var icon = IElementHelper.get().smallItem(new ItemStack(item));
            tooltip.append(icon);
        }
        for (var pattern : fluidPatterns) {
            var fluid = RLUtils.getFluidByName(pattern.getAsString());
            if (fluid == null) {
                continue;
            }
            var icon = GTElementHelper.smallFluid(JadeFluidObject.of(fluid));
            tooltip.append(icon);
        }
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        var provider = switch (accessor.getBlockEntity()) {
            case PatternProviderLogicHost host -> host.getLogic();
            case ICraftingProvider buffer when buffer instanceof PatternContainer -> buffer;
            case null, default -> null;
        };
        if (provider == null) {
            return;
        }

        var patterns = provider.getAvailablePatterns();
        var itemPatterns = new ListTag();
        var fluidPatterns = new ListTag();
        for (int i = 0; i < Math.min(MAX_DISPLAY, patterns.size()); i++) {
            var key = patterns.get(i).getPrimaryOutput().what();
            if (key instanceof AEItemKey) {
                itemPatterns.add(StringTag.valueOf(key.getId().toString()));
            } else if (key instanceof AEFluidKey) {
                fluidPatterns.add(StringTag.valueOf(key.getId().toString()));
            }
        }
        if (!itemPatterns.isEmpty() || !fluidPatterns.isEmpty()) {
            tag.put(ITEM_PATTERNS, itemPatterns);
            tag.put(FLUID_PATTERNS, fluidPatterns);
        }
    }
}
