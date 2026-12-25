package org.leodreamer.sftcore.mixin.gregtech.blockentity;

import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.machine.trait.notifiable.RecipeAmperageEnergyContainer;
import com.gregtechceu.gtceu.common.pipelike.cable.EnergyRoutePath;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = EnergyRoutePath.class, remap = false)
public abstract class EnergyRoutePathMixin {

    @Unique
    private @Nullable BlockCapabilityCache<IEnergyContainer, Direction> sftcore$destination;

    @WrapMethod(
        method = "getHandler(Lnet/minecraft/world/level/Level;)Lcom/gregtechceu/gtceu/api/capability/IEnergyContainer;"
    )
    private @Nullable IEnergyContainer sftcore$resolveDestination(
        Level world, Operation<IEnergyContainer> original
    ) {
        // The route fixes the position and face. NeoForge handles replacement and chunk unload.
        var cache = sftcore$destination;
        // The server owns the level. We only compare its identity.
        // noinspection resource
        if (cache != null && cache.level() == world) {
            var target = cache.getCapability();
            if (!(target instanceof RecipeAmperageEnergyContainer energy)) {
                sftcore$destination = null;
                return target;
            }
            if (!energy.getMachine().isRemoved() && energy.hasCapability(cache.context())) {
                return energy;
            }
        }

        // Cable handlers must still refresh their network, and external bridges may change dynamically.
        sftcore$destination = null;
        var target = original.call(world);
        if (world instanceof ServerLevel level && target instanceof RecipeAmperageEnergyContainer) {
            var path = (EnergyRoutePath) (Object) this;
            var facing = path.getTargetFacing();
            sftcore$destination = BlockCapabilityCache.create(
                GTCapability.CAPABILITY_ENERGY_CONTAINER, level, path.getTargetPipePos().relative(facing),
                facing.getOpposite()
            );
        }
        return target;
    }
}
