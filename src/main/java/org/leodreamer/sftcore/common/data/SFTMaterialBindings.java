package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKey;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.TagPrefixEntry;
import com.gregtechceu.gtceu.utils.memoization.GTMemoizer;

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

import java.util.Objects;
import java.util.function.Supplier;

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
        bindItem(gem, CertusQuartz, AEItems.CERTUS_QUARTZ_CRYSTAL);
        bindItem(dust, CertusQuartz, AEItems.CERTUS_QUARTZ_DUST);
        block.setIgnored(CertusQuartz, GTMemoizer.memoizeBlockSupplier(AEBlocks.QUARTZ_BLOCK::block));
        bindItem(dust, EnderPearl, AEItems.ENDER_DUST);
        block.setIgnored(NetherStar, ModBlocks.NETHER_STAR_BLOCK);
        bindFluids();
    }

    // Select GT's supplier overload for registry entries that also implement ItemLike.
    private static void bindItem(TagPrefixEntry prefix, MaterialRegistryEntry material, Supplier<? extends Item> item) {
        prefix.setIgnored(material, item);
    }

    private static ItemRegistryObject<Item> processedItem(ResourceType type, PrimaryResource resource) {
        return Objects.requireNonNull(
            MekanismItems.PROCESSED_RESOURCES.get(type, resource),
            () -> "Missing Mekanism item for " + resource + " / " + type
        );
    }

    private static void bindMekanism() {
        bindMetal(Tin, PrimaryResource.TIN);
        bindMetal(Lead, PrimaryResource.LEAD);
        bindMetal(Osmium, PrimaryResource.OSMIUM);

        bindItem(ingot, Bronze, MekanismItems.BRONZE_INGOT);
        bindItem(nugget, Bronze, MekanismItems.BRONZE_NUGGET);
        bindItem(dust, Bronze, MekanismItems.BRONZE_DUST);
        block.setIgnored(Bronze, GTMemoizer.memoizeBlockSupplier(MekanismBlocks.BRONZE_BLOCK));
        bindItem(ingot, Steel, MekanismItems.STEEL_INGOT);
        bindItem(nugget, Steel, MekanismItems.STEEL_NUGGET);
        bindItem(dust, Steel, MekanismItems.STEEL_DUST);
        block.setIgnored(Steel, GTMemoizer.memoizeBlockSupplier(MekanismBlocks.STEEL_BLOCK));
        block.setIgnored(Charcoal, GTMemoizer.memoizeBlockSupplier(MekanismBlocks.CHARCOAL_BLOCK));

        bindItem(dust, Gold, processedItem(DUST, PrimaryResource.GOLD));
        bindItem(dust, Iron, processedItem(DUST, PrimaryResource.IRON));
        bindItem(dust, Copper, processedItem(DUST, PrimaryResource.COPPER));
        bindItem(dust, Charcoal, MekanismItems.CHARCOAL_DUST);
        bindItem(dust, Coal, MekanismItems.COAL_DUST);
        bindItem(dust, Diamond, MekanismItems.DIAMOND_DUST);
        bindItem(dust, Emerald, MekanismItems.EMERALD_DUST);
        bindItem(dust, Sulfur, MekanismItems.SULFUR_DUST);
        bindItem(dust, Lithium, MekanismItems.LITHIUM_DUST);
        bindItem(dust, Obsidian, MekanismItems.OBSIDIAN_DUST);
        bindItem(dust, Lapis, MekanismItems.LAPIS_LAZULI_DUST);
        bindItem(dust, Netherite, MekanismItems.NETHERITE_DUST);
        bindItem(dust, Salt, MekanismItems.SALT);
        bindItem(dust, NetherQuartz, MekanismItems.QUARTZ_DUST);
    }

    private static void bindMetal(MaterialRegistryEntry material, PrimaryResource resource) {
        var blocks = MekanismBlocks.PROCESSED_RESOURCE_BLOCKS;
        bindItem(ingot, material, processedItem(INGOT, resource));
        bindItem(nugget, material, processedItem(NUGGET, resource));
        bindItem(dust, material, processedItem(DUST, resource));
        block.setIgnored(material, GTMemoizer.memoizeBlockSupplier(() -> blocks.get(resource).get()));
        if (resource != PrimaryResource.OSMIUM) {
            bindItem(rawOre, material, processedItem(RAW, resource));
            rawOreBlock.setIgnored(
                material, GTMemoizer.memoizeBlockSupplier(() -> blocks.get(resource.getRawResourceBlockInfo()).get())
            );
        }
    }

    private static void bindCreate() {
        bindItem(ingot, Brass, AllItems.BRASS_INGOT);
        bindItem(nugget, Brass, AllItems.BRASS_NUGGET);
        block.setIgnored(Brass, GTMemoizer.memoizeBlockSupplier(AllBlocks.BRASS_BLOCK));
        bindItem(ingot, Zinc, AllItems.ZINC_INGOT);
        bindItem(nugget, Zinc, AllItems.ZINC_NUGGET);
        block.setIgnored(Zinc, GTMemoizer.memoizeBlockSupplier(AllBlocks.ZINC_BLOCK));
        bindItem(nugget, Copper, AllItems.COPPER_NUGGET);
        bindItem(plate, Brass, AllItems.BRASS_SHEET);
        bindItem(plate, Copper, AllItems.COPPER_SHEET);
        bindItem(plate, Iron, AllItems.IRON_SHEET);
        bindItem(plate, Gold, AllItems.GOLDEN_SHEET);
    }

    private static void bindFluids() {
        // The key selects the original GT material slot, not the state of the replacement fluid.
        bindFluid(Steam, GAS, MekanismFluids.STEAM);
        bindFluid(Lithium, LIQUID, MekanismFluids.LITHIUM);
        bindFluid(SulfuricAcid, LIQUID, MekanismFluids.SULFURIC_ACID);
        bindFluid(HydrofluoricAcid, LIQUID, MekanismFluids.HYDROFLUORIC_ACID);
        bindFluid(HydrochloricAcid, LIQUID, MekanismFluids.HYDROGEN_CHLORIDE);
        bindFluid(Oxygen, LIQUID, MekanismFluids.OXYGEN);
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
