package org.leodreamer.sftcore;

import org.leodreamer.sftcore.api.registry.SFTRegistrate;
import org.leodreamer.sftcore.common.advancement.SFTCriteriaTriggers;
import org.leodreamer.sftcore.common.data.*;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeCapabilities;
import org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes;
import org.leodreamer.sftcore.common.item.wildcard.WildcardPatternDecoder;
import org.leodreamer.sftcore.integration.ae2.sync.SFTPacketHandler;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.cover.CoverDefinition;
import com.gregtechceu.gtceu.api.data.chemical.material.event.MaterialEvent;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.condition.RecipeConditionType;
import com.gregtechceu.gtceu.utils.FormattingUtil;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import appeng.api.crafting.PatternDetailsHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(SFTCore.MOD_ID)
public class SFTCore {

    public static final String MOD_ID = "sftcore";
    public static final SFTRegistrate REGISTRATE = SFTRegistrate.create(MOD_ID);
    public static final String NAME = "SFTCore";
    public static final Logger LOGGER = LogManager.getLogger(NAME);

    public SFTCore(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, SFTConfig.SPEC);
        SFTPacketHandler.init();

        var bus = context.getModEventBus();
        REGISTRATE.registerEventListeners(bus);
        bus.register(this);

        bus.addListener(this::commonSetup);
        bus.addGenericListener(RecipeCapability.class, this::registerRecipeCapabilities);
        bus.addGenericListener(GTRecipeType.class, this::registerRecipeTypes);
        bus.addGenericListener(MachineDefinition.class, this::registerMachines);
        bus.addGenericListener(RecipeConditionType.class, this::registerRecipeConditions);
        bus.addGenericListener(CoverDefinition.class, this::registerCovers);
        bus.addListener(EventPriority.LOWEST, SFTDataGen::gatherData);

        DistExecutor.safeRunWhenOn(Dist.CLIENT, () -> SFTClient::init);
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
        event.enqueueWork(SFTCriteriaTriggers::register);
        event.enqueueWork(SFTRecipeLookupIngredients::init);
        event.enqueueWork(() -> PatternDetailsHelper.registerDecoder(WildcardPatternDecoder.INSTANCE));
    }

    @SubscribeEvent
    public void registerRecipeCapabilities(GTCEuAPI.RegisterEvent<ResourceLocation, RecipeCapability<?>> event) {
        SFTRecipeCapabilities.init();
    }

    @SubscribeEvent
    public void registerRecipeTypes(GTCEuAPI.RegisterEvent<ResourceLocation, GTRecipeType> event) {
        SFTRecipeTypes.init();
    }

    @SubscribeEvent
    public void registerMachines(GTCEuAPI.RegisterEvent<ResourceLocation, MachineDefinition> event) {
        SFTMachines.init();
    }

    @SubscribeEvent
    public void registerRecipeConditions(GTCEuAPI.RegisterEvent<ResourceLocation, RecipeConditionType<?>> event) {
        SFTRecipeConditions.init();
    }

    @SubscribeEvent
    public void registerCovers(GTCEuAPI.RegisterEvent<ResourceLocation, CoverDefinition> event) {
        SFTCovers.init();
    }

    @SubscribeEvent
    public void registerMaterials(MaterialEvent event) {
        SFTMaterials.init();
    }
}
