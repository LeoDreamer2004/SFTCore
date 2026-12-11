package org.leodreamer.sftcore.mixin.gregtech.data;

import com.gregtechceu.gtceu.api.registry.registrate.builder.MachineBuilder;

import net.minecraft.MethodsReturnNonnullByDefault;

import net.neoforged.fml.ModContainer;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.core.Filter;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.core.filter.CompositeFilter;
import org.apache.logging.log4j.core.filter.MarkerFilter;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@Mixin(value = MachineBuilder.class, remap = false)
public abstract class MachineBuilderMixin {

    static {
        var logger = (Logger) LogManager.getLogger(ModContainer.class);
        var configuration = logger.getContext().getConfiguration();
        var filter = configuration.getFilter();
        var filters = filter instanceof CompositeFilter composite ? composite :
            filter == null ? List.<Filter>of() : List.of(filter);
        for (var candidate : filters) {
            // The default LOADING marker's ACCEPT bypasses logger levels entirely.
            // MarkerFilter.toString() exposes its marker name; preserve explicit DENY rules.
            if (
                candidate instanceof MarkerFilter && "LOADING".equals(candidate.toString()) &&
                    candidate.getOnMatch() == Filter.Result.ACCEPT && candidate.getOnMismatch() == Filter.Result.NEUTRAL
            ) {
                configuration.removeFilter(candidate);
            }
        }
        if (logger.getLevel().intLevel() > Level.DEBUG.intLevel()) {
            logger.setLevel(Level.DEBUG);
        }
    }
}
