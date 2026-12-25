package org.leodreamer.sftcore.api.registry;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.renderer.MultiblockModelRenderer;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.AdditionalDisplayWidgetProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAppearanceProvider;
import com.gregtechceu.gtceu.api.machine.multiblock.PartSorter;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.mui.factory.PanelFactory;
import com.gregtechceu.gtceu.api.multiblock.pattern.IBlockPattern;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MultiblockMachineBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.data.model.builder.MachineModelBuilder;
import com.gregtechceu.gtceu.utils.lang.GTCustomTooltip;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.google.gson.JsonObject;
import com.tterrag.registrate.builders.BuilderCallback;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.ProviderType;
import com.tterrag.registrate.providers.RegistrateProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.tterrag.registrate.util.nullness.NonNullConsumer;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.*;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider.MODEL;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class SFTMultiblockMachineBuilder<M extends MultiblockControllerMachine>
    extends MultiblockMachineBuilder<M> {

    public static final ResourceLocation GCYM_FACING = gtFacing("gcym/large_mixer");
    public static final ResourceLocation CHEMICAL_REACTOR_FACING = gtFacing("large_chemical_reactor");
    public static final ResourceLocation CRACKING_UNIT_FACING = gtFacing("cracking_unit");
    public static final ResourceLocation BLAST_ALLOY_SMELTER_FACING = gtFacing("gcym/blast_alloy_smelter");
    public static final ResourceLocation PLASMA_TURBINE_FACING = gtFacing("generator/large_plasma_turbine");
    public static final ResourceLocation FUSION_REACTOR_FACING = gtFacing("fusion_reactor");
    public static final ResourceLocation MINER_FACING = SFTCore.id("block/machines/miner");

    private static ResourceLocation gtFacing(String path) {
        return GTCEu.id("block/multiblock/" + path);
    }

    SFTMultiblockMachineBuilder(
        GTRegistrate owner,
        String name,
        BuilderCallback callback,
        MachineInstanceFactory<M> factory
    ) {
        super(owner, name, callback, factory);
    }

    public SFTMultiblockMachineBuilder<M> tooltips(UnaryOperator<SFTTooltipsBuilder> configure) {
        var tips = SFTTooltipsBuilder.machine(getOwner().makeResourceLocation(getName()));
        return tooltips(configure.apply(tips).array());
    }

    public SFTMultiblockMachineBuilder<M> recoverAsh() {
        return recoveryItems(
            () -> new ItemLike[] { ChemicalHelper.getItemOrThrow(TagPrefix.dustTiny, GTMaterials.Ash) }
        );
    }

    /** Use the appearance block's cube-all texture unless the machine needs a custom casing. */
    public SFTMultiblockMachineBuilder<M> workableCasingModel(ResourceLocation facing) {
        modelProperty(GTMachineModelProperties.RECIPE_LOGIC_STATUS, RecipeLogic.Status.IDLE);
        return model((ctx, provider, builder) -> {
            var casing = getCasingTexture(provider, builder.getOwner());
            GTMachineModels.createWorkableCasingMachineModel(casing, facing).configureModel(ctx, provider, builder);
        });
    }

    /** Configure dynamic rendering during model generation, after the base model is ready. */
    public SFTMultiblockMachineBuilder<M> dynamicModel(Consumer<MachineModelBuilder<BlockModelBuilder>> configure) {
        var model = Objects.requireNonNull(getProperties().model(), "Configure the machine model first");
        return model(model.andThen(configure))
            .hasBER(false)
            .onBlockEntityRegister(type -> {
                if (GTCEu.isClientSide()) {
                    BlockEntityRenderers.register(type, MultiblockModelRenderer::new);
                }
            });
    }

    private static ResourceLocation getCasingTexture(GTBlockstateProvider provider, MachineDefinition machine) {
        var modelId = ModelLocationUtils.getModelLocation(machine.getAppearance().get().getBlock());
        var textures = readCasingModel(provider, modelId).getAsJsonObject("textures");
        String texture = textures == null ? "" : GsonHelper.getAsString(textures, "all", "");
        var casing = texture.isBlank() ? null : ResourceLocation.tryParse(texture);
        if (casing == null) {
            throw new IllegalStateException(
                modelId + " has no direct textures.all; specify the casing for " + machine.getId()
            );
        }
        return casing;
    }

    private static JsonObject readCasingModel(GTBlockstateProvider provider, ResourceLocation modelId) {
        // Our own casings are generated in this same pass, before they exist on disk.
        var generated = provider.models().generatedModels.get(modelId);
        if (generated != null) {
            return generated.toJson();
        }
        var files = provider.getExistingFileHelper();
        try (
            var reader = files.getResource(modelId, MODEL.getPackType(), MODEL.getSuffix(), MODEL.getPrefix())
                .openAsReader()
        ) {
            return GsonHelper.parse(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read casing model " + modelId, e);
        }
    }

    // GTM's DeferredHolder varargs method is final. This overload keeps our type for GT recipe entries.
    public SFTMultiblockMachineBuilder<M> recipeTypes(GTRecipeTypeEntry... types) {
        super.recipeTypes(types);
        return this;
    }

    // -------------------------- Fluent overrides --------------------------
    // GTM fixes SELF to MultiblockMachineBuilder. Delegate each operation and narrow only its return type.

    // --- MultiblockMachineBuilder ---

    @Override
    public SFTMultiblockMachineBuilder<M> generator(boolean generator) {
        super.generator(generator);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> pattern(Function<MultiblockMachineDefinition, IBlockPattern> pattern) {
        super.pattern(pattern);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> pattern(
        String structureName, Function<MultiblockMachineDefinition, IBlockPattern> pattern
    ) {
        super.pattern(structureName, pattern);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> allowFlip(boolean allowFlip) {
        super.allowFlip(allowFlip);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> partSorter(PartSorter partSorter) {
        super.partSorter(partSorter);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> partAppearance(PartAppearanceProvider partAppearanceProvider) {
        super.partAppearance(partAppearanceProvider);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> additionalDisplay(AdditionalDisplayWidgetProvider additionalDisplay) {
        super.additionalDisplay(additionalDisplay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recoveryItems(Supplier<ItemLike[]> items) {
        super.recoveryItems(items);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recoveryStacks(Supplier<ItemStack[]> stacks) {
        super.recoveryStacks(stacks);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> partSorter(Comparator<MultiblockPartMachine> sorter) {
        super.partSorter(sorter);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> renderMultiblockWorldPreview(boolean renderMultiblockWorldPreview) {
        super.renderMultiblockWorldPreview(renderMultiblockWorldPreview);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> renderMultiblockXEIPreview(boolean renderMultiblockXEIPreview) {
        super.renderMultiblockXEIPreview(renderMultiblockXEIPreview);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> multiblockPreviewRenderer(
        boolean multiblockWorldPreview, boolean multiblockXEIPreview
    ) {
        super.multiblockPreviewRenderer(multiblockWorldPreview, multiblockXEIPreview);
        return this;
    }

    // --- MachineBuilder ---

    @Override
    public SFTMultiblockMachineBuilder<M> getThis() {
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> instanceFactory(MachineInstanceFactory<M> instanceFactory) {
        super.instanceFactory(instanceFactory);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> machine(MachineInstanceFactory<M> instanceFactory) {
        super.machine(instanceFactory);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> blockModel(
        @Nullable NonNullBiConsumer<DataGenContext<Block, ? extends Block>, GTBlockstateProvider> blockModel
    ) {
        super.blockModel(blockModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> shape(VoxelShape shape) {
        super.shape(shape);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> rotationState(RotationState rotationState) {
        super.rotationState(rotationState);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> allowExtendedFacing(boolean allowExtendedFacing) {
        super.allowExtendedFacing(allowExtendedFacing);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> hasBER(boolean hasBER) {
        super.hasBER(hasBER);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> onBlockEntityRegister(
        NonNullConsumer<BlockEntityType<M>> onBlockEntityRegister
    ) {
        super.onBlockEntityRegister(onBlockEntityRegister);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tier(int tier) {
        super.tier(tier);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeOutputLimits(Reference2IntMap<RecipeCapability<?>> recipeOutputLimits) {
        super.recipeOutputLimits(recipeOutputLimits);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> paintingColor(IntSupplier paintingColor) {
        super.paintingColor(paintingColor);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> alwaysTryModifyRecipe(boolean alwaysTryModifyRecipe) {
        super.alwaysTryModifyRecipe(alwaysTryModifyRecipe);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> beforeWorking(BiPredicate<IRecipeLogicMachine, GTRecipe> beforeWorking) {
        super.beforeWorking(beforeWorking);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> onWorking(Predicate<IRecipeLogicMachine> onWorking) {
        super.onWorking(onWorking);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> onWaiting(Consumer<IRecipeLogicMachine> onWaiting) {
        super.onWaiting(onWaiting);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> afterWorking(Consumer<IRecipeLogicMachine> afterWorking) {
        super.afterWorking(afterWorking);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> regressWhenWaiting(boolean regressWhenWaiting) {
        super.regressWhenWaiting(regressWhenWaiting);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> allowCoverOnFront(boolean allowCoverOnFront) {
        super.allowCoverOnFront(allowCoverOnFront);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> appearance(Supplier<BlockState> appearance) {
        super.appearance(appearance);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> ui(PanelFactory ui) {
        super.ui(ui);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> lang(String langValue) {
        super.lang(langValue);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeType(DeferredHolder<RecipeType<?>, GTRecipeType> type) {
        super.recipeType(type);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> model(@Nullable ModelInitializer model) {
        super.model(model);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> simpleModel(ResourceLocation modelName) {
        super.simpleModel(modelName);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> defaultModel() {
        super.defaultModel();
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tieredHullModel(ResourceLocation model) {
        super.tieredHullModel(model);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> overlayTieredHullModel(String name) {
        super.overlayTieredHullModel(name);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> overlayTieredHullModel(ResourceLocation overlayModel) {
        super.overlayTieredHullModel(overlayModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlayTieredHullModel(String overlay) {
        super.colorOverlayTieredHullModel(overlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlayTieredHullModel(
        String overlay, @Nullable String pipeOverlay, @Nullable String emissiveOverlay
    ) {
        super.colorOverlayTieredHullModel(overlay, pipeOverlay, emissiveOverlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlayTieredHullModel(ResourceLocation overlay) {
        super.colorOverlayTieredHullModel(overlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlayTieredHullModel(
        ResourceLocation overlay, @Nullable ResourceLocation pipeOverlay, @Nullable ResourceLocation emissiveOverlay
    ) {
        super.colorOverlayTieredHullModel(overlay, pipeOverlay, emissiveOverlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> overlaySteamHullModel(String name) {
        super.overlaySteamHullModel(name);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> overlaySteamHullModel(ResourceLocation overlayModel) {
        super.overlaySteamHullModel(overlayModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlaySteamHullModel(String overlay) {
        super.colorOverlaySteamHullModel(overlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlaySteamHullModel(
        String overlay, @Nullable String pipeOverlay, @Nullable String emissiveOverlay
    ) {
        super.colorOverlaySteamHullModel(overlay, pipeOverlay, emissiveOverlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlaySteamHullModel(
        String overlay, @Nullable ResourceLocation pipeOverlay, @Nullable String emissiveOverlay
    ) {
        super.colorOverlaySteamHullModel(overlay, pipeOverlay, emissiveOverlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlaySteamHullModel(ResourceLocation overlay) {
        super.colorOverlaySteamHullModel(overlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> colorOverlaySteamHullModel(
        ResourceLocation overlay, @Nullable ResourceLocation pipeOverlay, @Nullable ResourceLocation emissiveOverlay
    ) {
        super.colorOverlaySteamHullModel(overlay, pipeOverlay, emissiveOverlay);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> workableTieredHullModel(ResourceLocation workableModel) {
        super.workableTieredHullModel(workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> simpleGeneratorModel(ResourceLocation workableModel) {
        super.simpleGeneratorModel(workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> workableSteamHullModel(
        boolean isHighPressure, ResourceLocation workableModel
    ) {
        super.workableSteamHullModel(isHighPressure, workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> workableCasingModel(
        ResourceLocation baseCasing, ResourceLocation workableModel
    ) {
        super.workableCasingModel(baseCasing, workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> sidedOverlayCasingModel(
        ResourceLocation baseCasing, ResourceLocation workableModel
    ) {
        super.sidedOverlayCasingModel(baseCasing, workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> sidedWorkableCasingModel(
        ResourceLocation baseCasing, ResourceLocation workableModel
    ) {
        super.sidedWorkableCasingModel(baseCasing, workableModel);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> appearanceBlock(Supplier<? extends Block> block) {
        super.appearanceBlock(block);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tooltipLang(String... langs) {
        super.tooltipLang(langs);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tooltipLang(List<String> langs) {
        super.tooltipLang(langs);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> defaultTooltip() {
        super.defaultTooltip();
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tooltip(GTCustomTooltip<ItemStack> tooltip) {
        super.tooltip(tooltip);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tooltip(Consumer<GTCustomTooltip<ItemStack>> tooltipOperator) {
        super.tooltip(tooltipOperator);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> tooltips(@Nullable Component... components) {
        super.tooltips(components);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> abilities(PartAbility... abilities) {
        super.abilities(abilities);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> themeId(String themeId) {
        super.themeId(themeId);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> themeId(Function<Integer, String> themeId) {
        super.themeId(themeId);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> modelProperty(Property<?> property) {
        super.modelProperty(property);
        return this;
    }

    @Override
    public <T extends Comparable<T>> SFTMultiblockMachineBuilder<M> modelProperty(
        Property<T> property, @Nullable T defaultValue
    ) {
        super.modelProperty(property, defaultValue);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> modelProperties(Property<?>... properties) {
        super.modelProperties(properties);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> modelProperties(Collection<Property<?>> modelProperties) {
        super.modelProperties(modelProperties);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> modelProperties(Map<Property<?>, ? extends Comparable<?>> modelProperties) {
        super.modelProperties(modelProperties);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> removeModelProperty(Property<?> property) {
        super.removeModelProperty(property);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> clearModelProperties() {
        super.clearModelProperties();
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeModifier(RecipeModifier recipeModifier) {
        super.recipeModifier(recipeModifier);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> addRecipeModifier(RecipeModifier recipeModifier) {
        super.addRecipeModifier(recipeModifier);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeModifier(RecipeModifier recipeModifier, boolean alwaysTryModifyRecipe) {
        super.recipeModifier(recipeModifier, alwaysTryModifyRecipe);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeModifiers(RecipeModifier... recipeModifiers) {
        super.recipeModifiers(recipeModifiers);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> recipeModifiers(
        boolean alwaysTryModifyRecipe, RecipeModifier... recipeModifiers
    ) {
        super.recipeModifiers(alwaysTryModifyRecipe, recipeModifiers);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> noRecipeModifier() {
        super.noRecipeModifier();
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> addOutputLimit(RecipeCapability<?> capability, int limit) {
        super.addOutputLimit(capability, limit);
        return this;
    }

    // --- Registrate ---

    @Override
    public SFTMultiblockMachineBuilder<M> asOptional() {
        super.asOptional();
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> lang(NonNullFunction<MultiblockMachineDefinition, String> langKeyProvider) {
        super.lang(langKeyProvider);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> lang(
        NonNullFunction<MultiblockMachineDefinition, String> langKeyProvider, String name
    ) {
        super.lang(langKeyProvider, name);
        return this;
    }

    @Override
    public <D extends RegistrateProvider> SFTMultiblockMachineBuilder<M> setData(
        ProviderType<? extends D> type,
        NonNullBiConsumer<DataGenContext<MachineDefinition, MultiblockMachineDefinition>, D> consumer
    ) {
        super.setData(type, consumer);
        return this;
    }

    @Override
    public <D extends RegistrateProvider> SFTMultiblockMachineBuilder<M> addMiscData(
        ProviderType<? extends D> type, NonNullConsumer<? extends D> consumer
    ) {
        super.addMiscData(type, consumer);
        return this;
    }

    @Override
    public <D> SFTMultiblockMachineBuilder<M> dataMap(DataMapType<MachineDefinition, D> type, D value) {
        super.dataMap(type, value);
        return this;
    }

    @Override
    public <D> SFTMultiblockMachineBuilder<M> dataMap(
        DataMapType<MachineDefinition, D> type,
        NonNullFunction<DataGenContext<MachineDefinition, MultiblockMachineDefinition>, D> factory
    ) {
        super.dataMap(type, factory);
        return this;
    }

    @Override
    public SFTMultiblockMachineBuilder<M> onRegister(NonNullConsumer<? super MultiblockMachineDefinition> callback) {
        super.onRegister(callback);
        return this;
    }

    @Override
    public <OR> SFTMultiblockMachineBuilder<M> onRegisterAfter(
        ResourceKey<? extends Registry<OR>> dependencyType,
        NonNullConsumer<? super MultiblockMachineDefinition> callback
    ) {
        super.onRegisterAfter(dependencyType, callback);
        return this;
    }
}
