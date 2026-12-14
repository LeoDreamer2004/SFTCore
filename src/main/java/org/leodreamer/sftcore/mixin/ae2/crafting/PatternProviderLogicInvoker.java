package org.leodreamer.sftcore.mixin.ae2.crafting;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Direction;

import appeng.helpers.patternprovider.PatternProviderLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Set;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = PatternProviderLogic.class, remap = false)
public interface PatternProviderLogicInvoker {

    @Invoker("getActiveSides")
    Set<Direction> sftcore$getActiveSides();
}
