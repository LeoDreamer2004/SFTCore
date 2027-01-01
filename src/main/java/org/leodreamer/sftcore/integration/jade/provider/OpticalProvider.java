package org.leodreamer.sftcore.integration.jade.provider;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;
import org.leodreamer.sftcore.api.optics.OpticalFlux;
import org.leodreamer.sftcore.common.block.OpticalFiberBlockEntity;
import org.leodreamer.sftcore.common.machine.CreativeLightSourceMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.FrequencyConversionTowerMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.InterferenceWriterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalProcess;
import org.leodreamer.sftcore.common.machine.multiblock.optical.PoweredOpticalRouterMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.InlineWaferTransferHatchMachine;
import org.leodreamer.sftcore.common.machine.multiblock.part.OpticalPortMachine;
import org.leodreamer.sftcore.common.optics.OpticalBeam;
import org.leodreamer.sftcore.common.optics.OpticalDevice;

import com.gregtechceu.gtceu.api.multiblock.util.RelativeDirection;
import com.gregtechceu.gtceu.utils.lang.FormattingUtil;
import com.gregtechceu.gtceu.utils.lang.GTCommonComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;

import com.mojang.serialization.Codec;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

@DataGenScanned
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class OpticalProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final OpticalProvider INSTANCE = new OpticalProvider();
    private static final Codec<List<Component>> LINES = ComponentSerialization.CODEC.listOf();
    private static final String KEY = "sftcore_optics";

    @RegisterLanguage("Optical system")
    private static final String CONFIG = "config.jade.plugin_sftcore.optics";
    @RegisterLanguage("Conversion mode %s")
    private static final String CONVERSION = "sftcore.jade.optics.conversion";
    @RegisterLanguage("Optical input %s")
    private static final String INPUT = "sftcore.jade.optics.input";
    @RegisterLanguage("Left arm %s")
    private static final String LEFT_ARM = "sftcore.jade.optics.left_arm";
    @RegisterLanguage("Right arm %s")
    private static final String RIGHT_ARM = "sftcore.jade.optics.right_arm";
    @RegisterLanguage("Optical output %s")
    private static final String OUTPUT = "sftcore.jade.optics.output";
    @RegisterLanguage("Optical flux: %s")
    private static final String BEAM = "sftcore.optics.beam";
    @RegisterLanguage("Remaining range: %1$s / %2$s m")
    private static final String RANGE = "sftcore.optics.range";
    @RegisterLanguage("No beam")
    private static final String DARK = "sftcore.optics.dark";
    @RegisterLanguage("Docked")
    private static final String DOCKED = "sftcore.optics.docked";
    @RegisterLanguage("Undocked")
    private static final String UNDOCKED = "sftcore.optics.undocked";

    private OpticalProvider() {}

    @Override
    public ResourceLocation getUid() {
        return SFTCore.id("optics");
    }

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        var lines = new ArrayList<Component>();
        var entity = accessor.getBlockEntity();
        if (entity instanceof OpticalFiberBlockEntity fiber) {
            var beam = fiber.beam();
            if (beam == null) {
                lines.add(Component.translatable(DARK));
            } else {
                lines.add(Component.translatable(BEAM, beam.light().display()));
                lines.add(Component.translatable(RANGE, beam.remaining(), beam.light().band().maxRange()));
            }
        } else if (entity instanceof CreativeLightSourceMachine source) {
            lines.add(status(OUTPUT, source.beam()));
        } else if (entity instanceof OpticalPortMachine port) {
            lines.add(status(port));
            lines.add(
                Component.translatable(port.isWorkingEnabled() ? OpticalPortMachine.OPEN : OpticalPortMachine.CLOSED)
            );
        } else if (entity instanceof InlineWaferTransferHatchMachine hatch) {
            lines.add(Component.translatable(hatch.partner() == null ? UNDOCKED : DOCKED));
        } else if (entity instanceof OpticalProcess process) {
            addProcessLines(lines, process);
        } else if (entity instanceof OpticalDevice device) {
            if (device instanceof FrequencyConversionTowerMachine tower && tower.isFormed()) {
                lines.add(Component.translatable(CONVERSION, tower.getConversionLabel()));
            }
            if (device instanceof PoweredOpticalRouterMachine router && router.getEnergyUsage() > 0) {
                long usage = router.getEnergyUsage();
                long voltage = router.getSupplyVoltage();
                var draw = FormattingUtil.formattedEUt((float) usage / voltage, voltage, true);
                lines.add(
                    Component.translatable("gui.gtceu.machine.energy_using", draw)
                        .append(
                            GTCommonComponents
                                .parenthesize(GTCommonComponents.euPerTick(usage).withStyle(ChatFormatting.WHITE))
                        )
                );
            }
            var ports = device.getOpticalPorts();
            for (var port : ports.getInputs()) {
                lines.add(status(port));
            }
            for (var port : ports.getOutputs()) {
                lines.add(status(port));
            }
        }
        if (!lines.isEmpty()) {
            tag.put(KEY, LINES.encodeStart(NbtOps.INSTANCE, lines).getOrThrow());
        }
    }

    private static void addProcessLines(List<Component> lines, OpticalProcess process) {
        var inputs = process.getOpticalPorts().getInputs();
        if (inputs.isEmpty()) {
            return;
        }
        var status = process.getProcessStatus();
        if (status != null) {
            lines.add(status);
        }
        if (process instanceof InterferenceWriterMachine writer && inputs.size() == 2) {
            // Name the arms as seen facing the controller, independent of part discovery order.
            var left = RelativeDirection.LEFT.getMultiSorter(
                writer.getFrontFacing().getOpposite(), writer.getUpwardsFacing(), false
            );
            var first = inputs.getFirst();
            var second = inputs.getLast();
            boolean firstOnLeft = left.applyAsInt(first) > left.applyAsInt(second);
            lines.add(processInput(LEFT_ARM, firstOnLeft ? first : second));
            lines.add(processInput(RIGHT_ARM, firstOnLeft ? second : first));
        } else {
            for (var input : inputs) {
                lines.add(processInput(INPUT, input));
            }
        }
    }

    private static Component processInput(String label, OpticalPortMachine input) {
        var beam = input.beam();
        return Component.translatable(label, beam == null ? Component.translatable(DARK) : beam.light().display());
    }

    private static Component status(OpticalPortMachine port) {
        return status(port.isInput() ? INPUT : OUTPUT, port.beam());
    }

    private static Component status(String label, @Nullable OpticalBeam beam) {
        return Component.translatable(label, beam == null ? Component.translatable(DARK) : formatFlux(beam.light()));
    }

    private static Component formatFlux(OpticalFlux light) {
        var power = Component.literal(light.power()).withStyle(ChatFormatting.WHITE);
        return Component.literal(FormattingUtil.formatNumbers(light.flux()) + " Φ").withStyle(ChatFormatting.RED)
            .append(Component.literal(" @ ").withStyle(ChatFormatting.GREEN))
            .append(light.band().label())
            .append(GTCommonComponents.parenthesize(power));
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        var data = accessor.getServerData().get(KEY);
        if (data != null) {
            LINES.parse(NbtOps.INSTANCE, data).result().ifPresent(lines -> lines.forEach(tooltip::add));
        }
    }
}
