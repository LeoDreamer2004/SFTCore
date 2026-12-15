package org.leodreamer.sftcore.common.advancement;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.common.advancement.trigger.FormedGTMultiblockTrigger;
import org.leodreamer.sftcore.common.advancement.trigger.RecipeExecutedTrigger;
import org.leodreamer.sftcore.common.advancement.trigger.SimpleAnyTrigger;
import org.leodreamer.sftcore.common.data.SFTAdvancements;
import org.leodreamer.sftcore.util.RLUtils;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;

import java.util.Arrays;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class SFTAdvancementBuilder {

    private final String id;
    private final Advancement.Builder builder;
    private boolean show = true;
    private boolean hidden = false;
    private AdvancementType frame = AdvancementType.TASK;
    private static final ResourceLocation BACKGROUND = SFTCore.id("textures/gui/base/advancement_background.png");
    public static final Object2ObjectArrayMap<String, String> LANG = new Object2ObjectArrayMap<>();

    private SFTAdvancementBuilder(String id) {
        this.id = id;
        this.builder = Advancement.Builder.advancement();
    }

    public static SFTAdvancementBuilder create(String id) {
        return new SFTAdvancementBuilder(id);
    }

    public SFTAdvancementBuilder parent(AdvancementHolder parent) {
        builder.parent(parent);
        return this;
    }

    public AdvancementHolder buildAndRegister() {
        var advancement = builder.build(SFTCore.id(id));
        SFTAdvancements.ADVANCEMENTS.add(advancement);
        return advancement;
    }

    /// ---------- Display ----------

    public SFTAdvancementBuilder show(boolean show) {
        this.show = show;
        return this;
    }

    public SFTAdvancementBuilder silent() {
        return show(false);
    }

    public SFTAdvancementBuilder hidden() {
        this.hidden = true;
        return this;
    }

    public SFTAdvancementBuilder frame(AdvancementType frame) {
        this.frame = frame;
        return this;
    }

    public SFTAdvancementBuilder goal() {
        return frame(AdvancementType.GOAL);
    }

    public SFTAdvancementBuilder challenge() {
        return frame(AdvancementType.CHALLENGE);
    }

    public SFTAdvancementBuilder display(ItemLike icon, String title, String description) {
        var titleKey = "advancements.sftcore." + id + ".title";
        var descriptionKey = "advancements.sftcore." + id + ".description";
        LANG.put(titleKey, title);
        LANG.put(descriptionKey, description);

        builder.display(
            icon,
            Component.translatable(titleKey),
            Component.translatable(descriptionKey),
            BACKGROUND,
            frame,
            show,
            show,
            hidden
        );
        return this;
    }

    /// ---------- Criteria ----------

    public SFTAdvancementBuilder criterion(String key, Criterion<?> instance) {
        builder.addCriterion(key, instance);
        return this;
    }

    public SFTAdvancementBuilder any() {
        builder.requirements(AdvancementRequirements.Strategy.OR);
        return this;
    }

    public SFTAdvancementBuilder free() {
        return criterion("free", InventoryChangeTrigger.TriggerInstance.hasItems(new Item[0]));
    }

    private static String rlToStr(ResourceLocation rl) {
        return rl.getNamespace() + "_" + rl.getPath();
    }

    public SFTAdvancementBuilder obtain(ItemLike... what) {
        return obtain(Arrays.asList(what));
    }

    public SFTAdvancementBuilder obtain(Iterable<? extends ItemLike> what) {
        for (var item : what) {
            var rl = RLUtils.getItemRL(item);
            criterion("has_" + rlToStr(rl), InventoryChangeTrigger.TriggerInstance.hasItems(item));
        }

        return this;
    }

    public SFTAdvancementBuilder simple(SimpleAnyTrigger trigger) {
        return criterion(trigger.getId().getPath(), trigger.instance());
    }

    public SFTAdvancementBuilder form(MachineEntry<? extends MachineDefinition> controller) {
        var id = controller.getId();
        return criterion("formed_" + rlToStr(id), FormedGTMultiblockTrigger.Instance.machine(id));
    }

    public SFTAdvancementBuilder form(Iterable<? extends MachineEntry<?>> controllers) {
        controllers.forEach(this::form);
        return this;
    }

    public SFTAdvancementBuilder recipeExecute(GTRecipeTypeEntry recipeType, String... recipeIds) {
        // execute_{recipeType}_{recipeId}*
        var typeId = recipeType.getId();

        return criterion(
            "execute_" + rlToStr(typeId) + "_" + String.join("_", recipeIds),
            RecipeExecutedTrigger.Instance.recipes(
                Arrays.stream(recipeIds)
                    .map(id -> typeId.withSuffix("/" + id))
                    .toArray(ResourceLocation[]::new)
            )
        );
    }
}
