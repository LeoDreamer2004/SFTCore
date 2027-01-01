package org.leodreamer.sftcore.client.model;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.optics.OpticalBand;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalMonitorMachine;

import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;
import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;
import com.gregtechceu.gtceu.client.model.machine.overlays.WorkableOverlays;
import com.gregtechceu.gtceu.common.data.models.GTMachineModels;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.CLEANROOM_LITHOGRAPHY_CASING;
import static org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine.PORT_MODE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class OpticalMachineModels {

    private static final MachineBuilder.ModelInitializer TIERED_HULL = (ctx, provider, builder) -> {
        builder.part(GTMachineModels.tieredHullModel(provider.models(), builder));
        if (builder.getOwner().defaultRenderState().hasProperty(IS_FORMED)) {
            builder.addReplaceableTextures("bottom", "top", "side");
        }
    };

    private OpticalMachineModels() {}

    public static MachineBuilder.ModelInitializer controller(BlockEntry<Block> casing) {
        return (ctx, provider, builder) -> {
            var side = casing.getId().withPrefix("block/optical/");
            var cap = casing == CLEANROOM_LITHOGRAPHY_CASING ? side : side.withSuffix("_top");
            var overlays = WorkableOverlays.get(
                builder.getOwner().getId().withPrefix("block/optical/controller/"), provider.getExistingFileHelper()
            );
            builder.forAllStatesModelsExcept(state -> {
                var status = state.hasProperty(IS_ACTIVE) ?
                    (state.getValue(IS_ACTIVE) ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE) :
                    state.getValue(RECIPE_LOGIC_STATUS);
                var model = provider.models().nested()
                    .parent(provider.models().getExistingFile(GTMachineModels.SIDED_SIDED_OVERLAY_MODEL))
                    .texture("side", side).texture("top", cap).texture("bottom", cap);
                return GTMachineModels.addWorkableOverlays(overlays, status, model);
            }, IS_FORMED);
            builder.addTextureOverride("side", side);
            builder.addTextureOverride("top", cap);
            builder.addTextureOverride("bottom", cap);
        };
    }

    public static MachineBuilder.ModelInitializer hatch() {
        return (ctx, provider, builder) -> {
            var path = builder.getOwner().getId().withPrefix("block/optical/");
            builder.addReplaceableTextures("bottom", "top", "side");
            builder.forAllStatesModelsExcept(state -> {
                String suffix = state.getValue(RECIPE_LOGIC_STATUS) == RecipeLogic.Status.WORKING ? "_active" : "";
                return provider.models().getExistingFile(path.withSuffix(suffix));
            }, IS_FORMED);
        };
    }

    public static MachineBuilder.ModelInitializer port(ResourceLocation portId) {
        var path = portId.withPrefix("block/optical/");
        return TIERED_HULL.andThen(
            (ctx, provider, builder) -> builder.forAllStatesModelsExcept(
                state -> provider.models().getExistingFile(path.withSuffix(state.getValue(PORT_MODE).suffix())),
                IS_FORMED
            )
        );
    }

    public static MachineBuilder.ModelInitializer monitor() {
        return TIERED_HULL.andThen((ctx, provider, builder) -> builder.forAllStatesModelsExcept(state -> {
            var model = provider.models().nested()
                .texture("particle", "#panel")
                .texture("panel", SFTCore.id("block/optical/optical_indicator"));
            model.element().from(2, 3, -0.005f).to(14, 13, -0.005f)
                .face(Direction.NORTH).uvs(2, 3, 14, 13).texture("#panel").cullface(Direction.NORTH).end().end();
            int light = state.getValue(OpticalMonitorMachine.LIGHT);
            if (light != 0) {
                int color = OpticalBand.values()[light - 1].getColor() | 0xFF000000;
                model.texture("lamp", "neoforge:white");
                for (int y = 6; y < 10; y++) {
                    int tint = y == 9 ? FastColor.ARGB32.lerp(0.45f, color, -1) :
                        FastColor.ARGB32.lerp((8 - y) * 0.15f, color, 0xFF000000);
                    model.element().from(3, y, -0.01f).to(13, y + 1, -0.01f)
                        .shade(false).emissivity(15, 15).ao(false).color(tint)
                        .face(Direction.NORTH).texture("#lamp").cullface(Direction.NORTH).end().end();
                }
            }
            return model;
        }, IS_FORMED));
    }
}
