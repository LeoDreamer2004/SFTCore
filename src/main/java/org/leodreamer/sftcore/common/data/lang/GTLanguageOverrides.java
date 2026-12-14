package org.leodreamer.sftcore.common.data.lang;

import org.leodreamer.sftcore.api.annotation.DataGenScanned;
import org.leodreamer.sftcore.api.annotation.RegisterLanguage;

import net.minecraft.MethodsReturnNonnullByDefault;

import javax.annotation.ParametersAreNonnullByDefault;

/** Replacements for existing GTCEu translation keys. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@DataGenScanned
public final class GTLanguageOverrides {

    private GTLanguageOverrides() {}

    @RegisterLanguage("§7Cheaper Circuits")
    private static final String BASIC_INTEGRATED_CIRCUIT = "item.gtceu.basic_integrated_circuit.tooltip.0";

    @RegisterLanguage("§7Smaller and More Powerful")
    private static final String GOOD_INTEGRATED_CIRCUIT = "item.gtceu.good_integrated_circuit.tooltip.0";

    @RegisterLanguage("§7Integrated Manufacturing, Trustworthy and Reliable")
    private static final String ADVANCED_INTEGRATED_CIRCUIT = "item.gtceu.advanced_integrated_circuit.tooltip.0";

    @RegisterLanguage("§7Transistors Packed Tight")
    private static final String MICRO_PROCESSOR = "item.gtceu.micro_processor.tooltip.0";

    @RegisterLanguage("§7Exquisitely Crafted")
    private static final String MICRO_PROCESSOR_ASSEMBLY = "item.gtceu.micro_processor_assembly.tooltip.0";

    @RegisterLanguage("§7Intricately Interconnected Circuits")
    private static final String MICRO_PROCESSOR_COMPUTER = "item.gtceu.micro_processor_computer.tooltip.0";

    @RegisterLanguage("§7Amazing Computation Speed!")
    private static final String MICRO_PROCESSOR_MAINFRAME = "item.gtceu.micro_processor_mainframe.tooltip.0";

    @RegisterLanguage("§7Advanced Nanotechnology")
    private static final String NANO_PROCESSOR = "item.gtceu.nano_processor.tooltip.0";

    @RegisterLanguage("§7Smaller than Ever")
    private static final String NANO_PROCESSOR_ASSEMBLY = "item.gtceu.nano_processor_assembly.tooltip.0";

    @RegisterLanguage("§7Process Nearing Picometer")
    private static final String NANO_PROCESSOR_COMPUTER = "item.gtceu.nano_processor_computer.tooltip.0";

    @RegisterLanguage("§7The Limit of Moore's Law")
    private static final String NANO_PROCESSOR_MAINFRAME = "item.gtceu.nano_processor_mainframe.tooltip.0";

    @RegisterLanguage("§7Quantum Superposition")
    private static final String QUANTUM_PROCESSOR = "item.gtceu.quantum_processor.tooltip.0";

    @RegisterLanguage("§7Around Thirty Thousand Hadamard Gates")
    private static final String QUANTUM_PROCESSOR_ASSEMBLY = "item.gtceu.quantum_processor_assembly.tooltip.0";

    @RegisterLanguage("§7Error Rate Less Than One in a Billion")
    private static final String QUANTUM_PROCESSOR_COMPUTER = "item.gtceu.quantum_processor_computer.tooltip.0";

    @RegisterLanguage("§7Quantum Computing Comes to Life!")
    private static final String QUANTUM_PROCESSOR_MAINFRAME = "item.gtceu.quantum_processor_mainframe.tooltip.0";

    @RegisterLanguage("§7Taking Advantage of Crystal Engraving")
    private static final String CRYSTAL_PROCESSOR = "item.gtceu.crystal_processor.tooltip.0";

    @RegisterLanguage("§7As If You Can Hear the Crystals Grow")
    private static final String CRYSTAL_PROCESSOR_ASSEMBLY = "item.gtceu.crystal_processor_assembly.tooltip.0";

    @RegisterLanguage("§7Perfect Unit Cells")
    private static final String CRYSTAL_PROCESSOR_COMPUTER = "item.gtceu.crystal_processor_computer.tooltip.0";

    @RegisterLanguage("§7The Strongest Inorganic Creation")
    private static final String CRYSTAL_PROCESSOR_MAINFRAME = "item.gtceu.crystal_processor_mainframe.tooltip.0";

    @RegisterLanguage("Null")
    private static final String DUMMY = "gtceu.dummy";

    @RegisterLanguage("• §7For every 1 level above §6Cupronickel§7, recipe energy consumption is reduced by 10%%")
    private static final String CRACKER = "gtceu.machine.cracker.tooltip.1";
}
