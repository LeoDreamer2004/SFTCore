package org.leodreamer.sftcore.common.item.mekterminal;

import org.leodreamer.sftcore.common.data.SFTDataComponents;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MekTerminalData {

    private MekTerminalData() {}

    public static CompoundTag read(ItemStack terminal) {
        return terminal.getOrDefault(SFTDataComponents.MEK_TERMINAL_CONFIG, CustomData.EMPTY).copyTag();
    }

    public static void saveConfig(ItemStack terminal, String key, CompoundTag configuration) {
        CustomData.update(
            SFTDataComponents.MEK_TERMINAL_CONFIG.get(), terminal,
            root -> root.put(key, configuration.copy())
        );
    }
}
