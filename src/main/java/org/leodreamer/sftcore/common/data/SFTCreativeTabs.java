package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import com.gregtechceu.gtceu.common.data.GTCreativeModeTabs;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

import com.tterrag.registrate.util.entry.RegistryEntry;

import static org.leodreamer.sftcore.SFTCore.*;

@DataGenScanned
public final class SFTCreativeTabs {

    @RegisterLanguage("Starter For Technology")
    private static final String CREATIVE_TAB_NAME = "sftcore.creative_tab.sftcore";

    public static final RegistryEntry<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = REGISTRATE
        .defaultCreativeTab(
            MOD_ID,
            builder -> builder
                .displayItems(
                    new GTCreativeModeTabs.RegistrateDisplayItemsGenerator(
                        MOD_ID, REGISTRATE
                    )
                )
                .title(Component.translatable(CREATIVE_TAB_NAME))
                .icon(SFTItems.UU_MATTER::asStack)
                .build()
        )
        .register();

    static {
        REGISTRATE.defaultCreativeTab((ResourceKey<CreativeModeTab>) null);
        REGISTRATE.creativeModeTab(() -> CREATIVE_TAB);
    }

    public static void init() {}
}
