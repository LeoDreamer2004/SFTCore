package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.ParametersAreNonnullByDefault;

import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;

/** Static item instructions. Stack-dependent values are supplied by their item behaviors. */
@DataGenScanned
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class SFTItemTooltips {

    private SFTItemTooltips() {}

    @Accent(SKY)
    @RegisterLanguage("Right-click a block: Set the first corner of the selection")
    private static final String FIRST_CORNER = "item.sftcore.select_stick.tooltip.first";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click a block: Set the opposite corner")
    private static final String SECOND_CORNER = "item.sftcore.select_stick.tooltip.second";

    public static SFTTooltipsBuilder selectStick() {
        return SFTTooltipsBuilder.of().component(FIRST_CORNER).component(SECOND_CORNER);
    }

    @RegisterLanguage("Previews and builds GregTech multiblocks")
    private static final String GT_TERMINAL = "item.sftcore.advanced_terminal.tooltip.description";

    @Accent(SKY)
    @RegisterLanguage("Right-click in the air: Configure tiers, repetitions and build options")
    private static final String CONFIGURE = "item.sftcore.advanced_terminal.tooltip.configure";

    @Accent(SAND)
    @RegisterLanguage("Right-click the controller: Preview the structure")
    private static final String PREVIEW = "item.sftcore.advanced_terminal.tooltip.preview";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click the controller: Build with the selected settings")
    private static final String BUILD = "item.sftcore.advanced_terminal.tooltip.build";

    public static SFTTooltipsBuilder advancedTerminal() {
        return SFTTooltipsBuilder.of().description(GT_TERMINAL).component(CONFIGURE).component(PREVIEW)
            .component(BUILD);
    }

    @RegisterLanguage("Builds Mekanism multiblocks")
    private static final String MEK_TERMINAL = "item.sftcore.mek_terminal.tooltip.description";

    @Accent(SKY)
    @RegisterLanguage("Right-click: Choose a structure and configure its dimensions")
    private static final String SELECT = "item.sftcore.mek_terminal.tooltip.select";

    @Accent(MINT)
    @RegisterLanguage("Sneak-right-click the required starting block: Build the structure")
    private static final String ASSEMBLE = "item.sftcore.mek_terminal.tooltip.assemble";

    public static SFTTooltipsBuilder mekTerminal() {
        return SFTTooltipsBuilder.of().description(MEK_TERMINAL).component(SELECT).component(ASSEMBLE);
    }

    @Accent(SKY)
    @RegisterLanguage("Right-click in the air: View stored energy and power flow on the wireless grid")
    private static final String MONITOR = "item.sftcore.wireless_energy_terminal.tooltip.monitor";

    @Accent(SAND)
    @RegisterLanguage("Right-click a battery buffer containing batteries or a formed power substation to link it")
    private static final String BIND = "item.sftcore.wireless_energy_binding_tool.tooltip.bind";

    @Accent(TEAL)
    @RegisterLanguage("With wireless limits enabled, the linked storage sets the limit per transfer")
    private static final String LIMIT = "item.sftcore.wireless_energy_binding_tool.tooltip.limit";

    public static SFTTooltipsBuilder wirelessTerminal() {
        return SFTTooltipsBuilder.of().component(MONITOR).component(BIND).component(LIMIT);
    }

    public static SFTTooltipsBuilder bindingTool() {
        return SFTTooltipsBuilder.of().component(BIND).component(LIMIT);
    }

    @Accent(SKY)
    @RegisterLanguage("Multiblock casing: Common Factory")
    public static final String COMMON_FACTORY_CASING = "block.sftcore.multi_functional_casing.tooltip";

    @RegisterLanguage("A versatile material that can be shaped into other resources")
    private static final String UU_MATTER = "item.sftcore.uu_matter.tooltip.description";

    @Accent(LILAC)
    @RegisterLanguage("The arrangement in the crafting grid determines the product")
    private static final String SHAPE = "item.sftcore.uu_matter.tooltip.shape";

    public static SFTTooltipsBuilder uuMatter() {
        return SFTTooltipsBuilder.of().description(UU_MATTER).component(SHAPE).textureComeFrom("Industrial Craft 2");
    }

    @Accent(SAND)
    @RegisterLanguage("Sequenced assembly result: %s")
    private static final String INTERMEDIATE = "item.sftcore.sequenced_assembly.tooltip";

    public static SFTTooltipsBuilder intermediate(ResourceLocation product) {
        return SFTTooltipsBuilder.of().component(INTERMEDIATE, Component.translatable(product.toLanguageKey("item")));
    }

    @RegisterLanguage("Installs upgrades without being consumed")
    public static final String REUSABLE_UPGRADE = "sftcore.item.super_upgrade.tooltip.description";
}
