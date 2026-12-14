package org.leodreamer.sftcore;

import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.common.data.*;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeCapabilities;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.event.WirelessNetworkEvents;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternDecoder;
import org.leodreamer.sftcore.common.stage.PlayerStages;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler;

import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import appeng.api.crafting.PatternDetailsHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mod(SFTCore.MOD_ID)
public class SFTCore {

    public static final String MOD_ID = "sftcore";
    public static final GTRegistrate REGISTRATE = GTRegistrate.create(MOD_ID);
    public static final String NAME = "SFTCore";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public SFTCore(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SFTConfig.SPEC);
        REGISTRATE.registerEventListeners(bus);

        SFTRecipeCapabilities.register(bus);
        SFTDataComponents.register(bus);
        SFTRecipeConditions.register(bus);
        SFTCriteriaTriggers.register(bus);
        SFTCreativeTabs.init();
        SFTCovers.init();
        SFTRecipeTypes.init();
        SFTItems.init();
        SFTBlocks.init();
        SFTMachines.init();
        SFTDataGen.init();

        bus.addListener(this::commonSetup);
        bus.addListener(SFTPacketHandler::register);
        bus.addListener(PlayerStages::register);
        bus.addListener(WirelessNetworkEvents::registerPayloads);
        WirelessNetworkEvents.register();
        bus.addListener(EventPriority.LOWEST, SFTDataGen::gatherData);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            bus.addListener(SFTClient::registerHud);
            bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(SFTClient::init));
        }
    }

    public static ResourceLocation id(String path) {
        if (path.isBlank()) {
            return ResourceLocation.fromNamespaceAndPath(MOD_ID, "");
        }
        int i = path.indexOf(':');
        if (i > 0) {
            return ResourceLocation.parse(path);
        } else if (i == 0) {
            path = path.substring(i + 1);
        }
        // only convert it to camel_case if it has any uppercase to begin with
        if (FormattingUtil.hasUpperCase(path)) {
            path = FormattingUtil.toLowerCaseUnderscore(path);
        }
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(SFTRecipeLookupIngredients::init);
        event.enqueueWork(() -> PatternDetailsHelper.registerDecoder(WildcardPatternDecoder.INSTANCE));
    }
}
