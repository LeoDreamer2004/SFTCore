package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.world.item.Item;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import com.blakebr0.extendedcrafting.init.ModBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import mekanism.common.registration.impl.FluidRegistryObject;
import mekanism.common.registration.impl.ItemRegistryObject;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.registries.MekanismItems;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.resource.ResourceType;
import mekanism.generators.common.registries.GeneratorsFluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.Objects;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.GAS;
import static com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys.LIQUID;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static mekanism.common.resource.ResourceType.*;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTMaterialBindings {

    private SFTMaterialBindings() {}

    @SubscribeEvent
    public static void bind(PostMaterialEvent ignored) {
        bindMekanism();
        bindCreate();
        gem.setIgnored(CertusQuartz, AEItems.CERTUS_QUARTZ_CRYSTAL.holder());
        dust.setIgnored(CertusQuartz, AEItems.CERTUS_QUARTZ_DUST.holder());
        block.setIgnoredBlock(CertusQuartz, DeferredBlock.createBlock(AEBlocks.QUARTZ_BLOCK.id()));
        dust.setIgnored(EnderPearl, AEItems.ENDER_DUST.holder());
        block.setIgnoredBlock(NetherStar, ModBlocks.NETHER_STAR_BLOCK);
        bindFluids();
    }

    public static ItemRegistryObject<Item> processedItem(ResourceType type, PrimaryResource resource) {
        return Objects.requireNonNull(
            MekanismItems.PROCESSED_RESOURCES.get(type, resource),
            () -> "Missing Mekanism item for " + resource + " / " + type
        );
    }

    private static void bindMekanism() {
        bindMetal(Tin, PrimaryResource.TIN);
        bindMetal(Lead, PrimaryResource.LEAD);
        bindMetal(Osmium, PrimaryResource.OSMIUM);

        ingot.setIgnored(Bronze, MekanismItems.BRONZE_INGOT);
        nugget.setIgnored(Bronze, MekanismItems.BRONZE_NUGGET);
        dust.setIgnored(Bronze, MekanismItems.BRONZE_DUST);
        block.setIgnoredBlock(Bronze, MekanismBlocks.BRONZE_BLOCK);
        ingot.setIgnored(Steel, MekanismItems.STEEL_INGOT);
        nugget.setIgnored(Steel, MekanismItems.STEEL_NUGGET);
        dust.setIgnored(Steel, MekanismItems.STEEL_DUST);
        block.setIgnoredBlock(Steel, MekanismBlocks.STEEL_BLOCK);
        block.setIgnoredBlock(Charcoal, MekanismBlocks.CHARCOAL_BLOCK);

        dust.setIgnored(Gold, processedItem(DUST, PrimaryResource.GOLD));
        dust.setIgnored(Iron, processedItem(DUST, PrimaryResource.IRON));
        dust.setIgnored(Copper, processedItem(DUST, PrimaryResource.COPPER));
        dust.setIgnored(Charcoal, MekanismItems.CHARCOAL_DUST);
        dust.setIgnored(Coal, MekanismItems.COAL_DUST);
        dust.setIgnored(Diamond, MekanismItems.DIAMOND_DUST);
        dust.setIgnored(Emerald, MekanismItems.EMERALD_DUST);
        dust.setIgnored(Sulfur, MekanismItems.SULFUR_DUST);
        dust.setIgnored(Lithium, MekanismItems.LITHIUM_DUST);
        dust.setIgnored(Obsidian, MekanismItems.OBSIDIAN_DUST);
        dust.setIgnored(Lapis, MekanismItems.LAPIS_LAZULI_DUST);
        dust.setIgnored(Netherite, MekanismItems.NETHERITE_DUST);
        dust.setIgnored(Salt, MekanismItems.SALT);
        dust.setIgnored(NetherQuartz, MekanismItems.QUARTZ_DUST);
    }

    private static void bindMetal(MaterialRegistryEntry material, PrimaryResource resource) {
        var blocks = MekanismBlocks.PROCESSED_RESOURCE_BLOCKS;
        ingot.setIgnored(material, processedItem(INGOT, resource));
        nugget.setIgnored(material, processedItem(NUGGET, resource));
        dust.setIgnored(material, processedItem(DUST, resource));
        block.setIgnoredBlock(material, blocks.get(resource));
        if (resource != PrimaryResource.OSMIUM) {
            rawOre.setIgnored(material, processedItem(RAW, resource));
            rawOreBlock.setIgnoredBlock(material, blocks.get(resource.getRawResourceBlockInfo()));
        }
    }

    private static void bindCreate() {
        ingot.setIgnored(Brass, AllItems.BRASS_INGOT);
        nugget.setIgnored(Brass, AllItems.BRASS_NUGGET);
        block.setIgnoredBlock(Brass, AllBlocks.BRASS_BLOCK);
        ingot.setIgnored(Zinc, AllItems.ZINC_INGOT);
        nugget.setIgnored(Zinc, AllItems.ZINC_NUGGET);
        block.setIgnoredBlock(Zinc, AllBlocks.ZINC_BLOCK);
        nugget.setIgnored(Copper, AllItems.COPPER_NUGGET);
        plate.setIgnored(Brass, AllItems.BRASS_SHEET);
        plate.setIgnored(Copper, AllItems.COPPER_SHEET);
        plate.setIgnored(Iron, AllItems.IRON_SHEET);
        plate.setIgnored(Gold, AllItems.GOLDEN_SHEET);
    }

    private static void bindFluids() {
        // The key selects the original GT material slot, not the state of the replacement fluid.
        bindFluid(Steam, GAS, MekanismFluids.STEAM);
        bindFluid(Lithium, LIQUID, MekanismFluids.LITHIUM);
        bindFluid(SulfuricAcid, LIQUID, MekanismFluids.SULFURIC_ACID);
        bindFluid(HydrofluoricAcid, LIQUID, MekanismFluids.HYDROFLUORIC_ACID);
        bindFluid(HydrochloricAcid, LIQUID, MekanismFluids.HYDROGEN_CHLORIDE);
        bindFluid(Oxygen, GAS, MekanismFluids.OXYGEN);
        bindFluid(Hydrogen, GAS, MekanismFluids.HYDROGEN);
        bindFluid(Chlorine, GAS, MekanismFluids.CHLORINE);
        bindFluid(SulfurDioxide, GAS, MekanismFluids.SULFUR_DIOXIDE);
        bindFluid(SulfurTrioxide, GAS, MekanismFluids.SULFUR_TRIOXIDE);
        bindFluid(UraniumHexafluoride, GAS, MekanismFluids.URANIUM_HEXAFLUORIDE);
        bindFluid(Deuterium, GAS, GeneratorsFluids.DEUTERIUM);
        bindFluid(Tritium, GAS, GeneratorsFluids.TRITIUM);
    }

    private static void bindFluid(
        MaterialRegistryEntry material, FluidStorageKey key, FluidRegistryObject<?, ?, ?, ?, ?> fluid
    ) {
        material.value().getPropertyOrThrow(PropertyKey.FLUID).store(key, fluid, null);
    }
}
