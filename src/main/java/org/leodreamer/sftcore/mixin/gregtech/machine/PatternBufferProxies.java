package org.leodreamer.sftcore.mixin.gregtech.machine;

import com.gregtechceu.gtceu.integration.ae2.machine.MEPatternBufferPartMachine;

import net.minecraft.core.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(value = MEPatternBufferPartMachine.class, remap = false)
public interface PatternBufferProxies {

    @Accessor("proxies")
    Set<BlockPos> sftcore$proxyPositions();
}
