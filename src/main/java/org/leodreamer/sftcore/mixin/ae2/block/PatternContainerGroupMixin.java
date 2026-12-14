package org.leodreamer.sftcore.mixin.ae2.block;

import org.leodreamer.sftcore.integration.ae2.logic.GTMachineTarget;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.machine.trait.ProgrammableCircuitSlotTrait;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import appeng.api.implementations.blockentities.PatternContainerGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PatternContainerGroup.class, remap = false)
public abstract class PatternContainerGroupMixin {

    @Inject(method = "fromMachine", at = @At("HEAD"), cancellable = true)
    private static void createGroupForGTMachine(
        Level level, BlockPos pos, Direction side, CallbackInfoReturnable<PatternContainerGroup> cir
    ) {
        var machine = MetaMachine.getMachine(level, pos);
        if (machine != null && machine.getTrait(ProgrammableCircuitSlotTrait.class) != null) {
            cir.setReturnValue(GTMachineTarget.of(machine).terminalGroup());
        }
    }
}
