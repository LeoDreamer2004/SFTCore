package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.client.renderer.StrokeSignalCasingRenderer;
import org.leodreamer.sftcore.common.machine.multiblock.part.AdrStrokeSignalHatchMachine.Stroke;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;
import com.gregtechceu.gtceu.data.model.builder.MachineModelBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockModelProvider;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CRYOGENIC_CHAMBER_CASING;
import static org.leodreamer.sftcore.common.machine.multiblock.part.AdrStrokeSignalHatchMachine.STROKE;
import static org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine.LEVEL;
import static org.leodreamer.sftcore.common.machine.multiblock.part.MagneticControlHatchMachine.MODE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class MagneticMachineModels {

    private static final String MAGNETIC = "block/magnetic/";

    private MagneticMachineModels() {}

    public static MachineBuilder.ModelInitializer magnetConsole() {
        return (ctx, provider, builder) -> {
            var casing = GTCEu.id("block/casings/solid/machine_casing_robust_tungstensteel");
            var front = SFTCore.id(MAGNETIC + "magnet_console/overlay_front");
            var parent = provider.models().getExistingFile(GTMachineModels.CUBE_ALL_SIDED_OVERLAY_MODEL);
            builder.addTextureOverride("all", casing);
            for (var status : RECIPE_LOGIC_STATUS.getPossibleValues()) {
                String lamps = status == RecipeLogic.Status.WORKING ? "_active_emissive" : "_emissive";
                var model = provider.models().nested().parent(parent).texture("all", casing)
                    .texture("overlay_front", front).texture("overlay_front_emissive", front.withSuffix(lamps));
                builder.partialState().with(RECIPE_LOGIC_STATUS, status).setModel(model);
            }
        };
    }

    public static MachineBuilder.ModelInitializer controller(BlockEntry<Block> casing) {
        return (ctx, provider, builder) -> {
            var front = builder.getOwner().getId().withPrefix(MAGNETIC);
            boolean refrigerator = casing == CRYOGENIC_CHAMBER_CASING;
            var side = casing.getId().withPrefix(refrigerator ? MAGNETIC : "block/casings/");
            var body = provider.models().nested().texture("particle", "#side")
                .texture("side", side).texture("front", front);
            var cube = body.element().cube("#side");
            if (refrigerator) {
                // Keep only the instrument panel. Its painted two-pixel border would cover the connected casing.
                body.element().from(2, 2, -0.005f).to(14, 14, -0.005f)
                    .face(Direction.NORTH).texture("#front").cullface(Direction.NORTH).uvs(2, 2, 14, 14);
                builder.addDynamicRenderer(StrokeSignalCasingRenderer::new);
            } else {
                cube.face(Direction.NORTH).texture("#front");
            }
            builder.part(body);
            builder.part(glow(provider.models(), front.withSuffix("_active"), Direction.NORTH))
                .condition(RECIPE_LOGIC_STATUS, RecipeLogic.Status.WORKING);
            builder.addTextureOverride("all", side);
        };
    }

    public static MachineBuilder.ModelInitializer strokeSignal() {
        return (ctx, provider, builder) -> {
            var front = builder.getOwner().getId().withPrefix(MAGNETIC);
            hatch(provider.models(), builder, front, SFTCore.id(MAGNETIC + "cryogenic_hatch_back"));
            for (var stroke : STROKE.getPossibleValues()) {
                if (stroke != Stroke.IDLE) {
                    var light = front.withSuffix("_" + stroke.getSerializedName());
                    builder.part(glow(provider.models(), light, Direction.NORTH)).condition(STROKE, stroke);
                }
            }
        };
    }

    public static MachineBuilder.ModelInitializer control() {
        return (ctx, provider, builder) -> {
            var front = builder.getOwner().getId().withPrefix(MAGNETIC);
            hatch(provider.models(), builder, front, SFTCore.id(MAGNETIC + "magnetic_hatch_back"));
            // The level bar and mode lamp occupy separate pixels and change independently.
            for (int level : LEVEL.getPossibleValues()) {
                if (level > 0) {
                    var bar = front.withSuffix("_level_" + level);
                    builder.part(glow(provider.models(), bar, Direction.NORTH)).condition(LEVEL, level);
                }
            }
            for (var mode : MODE.getPossibleValues()) {
                var lamp = front.withSuffix("_" + mode.getSerializedName());
                builder.part(glow(provider.models(), lamp, Direction.NORTH)).condition(MODE, mode);
            }
        };
    }

    public static MachineBuilder.ModelInitializer passthrough() {
        return (ctx, provider, builder) -> {
            var front = builder.getOwner().getId().withPrefix(MAGNETIC);
            hatch(provider.models(), builder, front, front);
            builder.part(glow(provider.models(), front.withSuffix("_emissive"), Direction.NORTH, Direction.SOUTH));
        };
    }

    private static void hatch(
        BlockModelProvider models, MachineModelBuilder<BlockModelBuilder> builder,
        ResourceLocation front, ResourceLocation back
    ) {
        var end = front.withSuffix("_end");
        var body = models.nested().texture("particle", "#side")
            .texture("front", front).texture("back", back)
            .texture("side", front.withSuffix("_side")).texture("top", end).texture("bottom", end);
        body.element().cube("#side")
            .face(Direction.NORTH).texture("#front").end()
            .face(Direction.SOUTH).texture("#back").end()
            .face(Direction.UP).texture("#top").end()
            .face(Direction.DOWN).texture("#bottom");
        builder.part(body);
        builder.addReplaceableTextures("bottom", "top", "side");
    }

    private static BlockModelBuilder glow(BlockModelProvider models, ResourceLocation texture, Direction... faces) {
        var model = models.nested().texture("particle", "#light").texture("light", texture);
        var layer = model.element().from(0, 0, -0.01f).to(16, 16, 16.01f)
            .shade(false).emissivity(15, 15).ao(false);
        for (var face : faces) {
            layer.face(face).texture("#light").cullface(face).uvs(0, 0, 16, 16);
        }
        return model;
    }
}
