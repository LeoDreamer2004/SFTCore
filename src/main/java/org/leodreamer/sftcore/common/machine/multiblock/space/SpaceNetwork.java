package org.leodreamer.sftcore.common.machine.multiblock.space;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.machine.modular.ModularCoreMachine;
import org.leodreamer.sftcore.api.machine.modular.ModularLink;
import org.leodreamer.sftcore.api.machine.modular.ModularNetwork;
import org.leodreamer.sftcore.common.data.SFTDimensions;
import org.leodreamer.sftcore.common.data.machine.misc.SpaceLayout;

import com.gregtechceu.gtceu.api.block.ActiveBlock;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.recipe.RecipeLogic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;
import org.jetbrains.annotations.Nullable;

import static com.gregtechceu.gtceu.api.block.property.GTBlockStateProperties.ACTIVE;
import static com.gregtechceu.gtceu.api.machine.property.GTMachineModelProperties.RECIPE_LOGIC_STATUS;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;

@DataGenScanned
public enum SpaceNetwork {

    GROUND(CoherentUplinkMachine.class, UPLINK_PORT),
    ORBIT(StationCoreMachine.class, ORBITAL_DOCKING_PORT),
    OUTPOST(OutpostCoreMachine.class, OUTPOST_DOCKING_PORT);

    @RegisterLanguage("Requires the Overworld or a personal dimension")
    private static final String GROUND_ONLY = "gui.sftcore.space.ground_only";
    @RegisterLanguage("Requires low Earth orbit")
    private static final String ORBIT_ONLY = "gui.sftcore.space.orbit_only";
    @RegisterLanguage("Requires Europa or Mercury")
    private static final String OUTPOST_ONLY = "gui.sftcore.space.outpost_only";

    private final Class<? extends ModularCoreMachine> core;
    private final BlockEntry<Block> port;

    SpaceNetwork(Class<? extends ModularCoreMachine> core, BlockEntry<Block> port) {
        this.core = core;
        this.port = port;
    }

    public boolean accepts(Level level) {
        return switch (this) {
            case GROUND -> level.dimension() == Level.OVERWORLD || SFTDimensions.isPersonal(level);
            case ORBIT -> level.dimension() == SFTDimensions.LOW_EARTH_ORBIT;
            case OUTPOST -> level.dimension() == SFTDimensions.EUROPA || level.dimension() == SFTDimensions.MERCURY;
        };
    }

    public interface Member {

        default void onNetworkChanged(ModularNetwork network) {}
    }

    ModularLink link() {
        return new ModularLink(core, port.get()) {

            @Override
            protected @Nullable Component unavailableReason() {
                if (accepts(getLevel())) {
                    return null;
                }
                String reason = switch (SpaceNetwork.this) {
                    case GROUND -> GROUND_ONLY;
                    case ORBIT -> ORBIT_ONLY;
                    case OUTPOST -> OUTPOST_ONLY;
                };
                return Component.translatable(reason).withStyle(ChatFormatting.RED);
            }

            @Override
            protected void prepareStructure() {
                SpaceLayout.align(getMachine());
            }

            @Override
            public void onMachineDestroyed() {
                if (
                    SpaceNetwork.this != GROUND && getMachine() instanceof ModularCoreMachine machine &&
                        getLevel() instanceof ServerLevel level
                ) {
                    SpaceRoutes.updateSite(level, machine.getBlockPos(), null);
                }
            }

            @Override
            protected void onNetworkChanged(ServerLevel level, ModularNetwork network) {
                var machine = getMachine();
                if (machine instanceof SpaceRoutes.Endpoint) {
                    SpaceRoutes.track(level, machine, network.enabled());
                }
                if (machine instanceof Member member) {
                    member.onNetworkChanged(network);
                } else {
                    setActive(machine, network.enabled());
                }
            }
        };
    }

    /** Passive modules use the same controller panels and lit blocks as GT recipe machines. */
    static void setActive(MultiblockControllerMachine machine, boolean active) {
        if (!(machine.getLevel() instanceof ServerLevel level) || machine.isRemoved()) {
            return;
        }
        var render = machine.getRenderState();
        var status = active ? RecipeLogic.Status.WORKING : RecipeLogic.Status.IDLE;
        if (render.getValue(RECIPE_LOGIC_STATUS) == status) {
            return;
        }
        machine.setRenderState(render.setValue(RECIPE_LOGIC_STATUS, status));
        for (var entry : machine.getDefaultPatternState().getCache().long2ObjectEntrySet()) {
            var block = entry.getValue().getBlockState().getBlock();
            if (!(block instanceof ActiveBlock)) {
                continue;
            }
            var pos = BlockPos.of(entry.getLongKey());
            if (level.isLoaded(pos)) {
                var state = level.getBlockState(pos);
                if (state.is(block) && state.getValue(ACTIVE) != active) {
                    level
                        .setBlock(pos, state.setValue(ACTIVE, active), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }
}
