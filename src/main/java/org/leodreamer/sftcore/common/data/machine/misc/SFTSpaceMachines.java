package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
import org.leodreamer.sftcore.common.data.lang.TooltipEntry;
import org.leodreamer.sftcore.common.dimension.space.SpaceDestination;
import org.leodreamer.sftcore.common.machine.multiblock.optical.OpticalRecipeModifiers;
import org.leodreamer.sftcore.common.machine.multiblock.space.*;

import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineInstanceFactory;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.multiblock.MultiPredicate;
import com.gregtechceu.gtceu.api.multiblock.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.multiblock.pattern.MultiblockPatternBuilder;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.world.level.block.Block;

import com.tterrag.registrate.util.entry.BlockEntry;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.EXPORT_FLUIDS;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.EXPORT_ITEMS;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_FLUIDS;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.IMPORT_ITEMS;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.INPUT_ENERGY;
import static com.gregtechceu.gtceu.api.multiblock.Predicates.*;
import static com.gregtechceu.gtceu.common.data.GCYMRecipeTypes.ALLOY_BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeModifiers.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.BLAST_RECIPES;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.DUMMY_RECIPES;
import static java.util.Map.entry;
import static org.leodreamer.sftcore.api.registry.SFTRegistrate.REGISTRATE;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class SFTSpaceMachines {

    private static final String SIX_WAY = "truss_node";
    private static final String FOUR_WAY = "truss_crossing";

    private SFTSpaceMachines() {}

    public static void init() {}

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> facility(
        String id, boolean canTilt, MachineInstanceFactory<MultiblockControllerMachine> factory
    ) {
        return facility(id, id, canTilt, factory);
    }

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> facility(
        String id, String panel, boolean canTilt, MachineInstanceFactory<MultiblockControllerMachine> factory
    ) {
        return REGISTRATE.multiblock(id, factory)
            .rotationState(canTilt ? RotationState.ALL : RotationState.NON_Y_AXIS)
            .allowExtendedFacing(canTilt).allowFlip(false)
            .appearanceBlock(TITANIUM_ALUMINIUM_CASING)
            .workableCasingModel(
                SFTCore.id("block/space/titanium_aluminium_casing"), SFTCore.id("block/multiblock/" + panel)
            );
    }

    // Ground
    public static final MachineEntry<MultiblockMachineDefinition> LAUNCH_COMPLEX = facility(
        "launch_complex", false, info -> new LaunchComplexMachine(info, false)
    ).lang("Cargo Launch Complex")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> tiered(
                def, "launch_complex_2", OBSERVATION_CONSOLE_FLIGHT,
                () -> poweredHull().and(required(IMPORT_ITEMS)).and(required(IMPORT_FLUIDS))
            )
        )
        .tooltips(tips -> tips.intro("Launches cargo to an orbital capture ring using rocket fuel"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> LAUNCH_COMPLEX_CREW = facility(
        "launch_complex_crew", "launch_complex", false, info -> new LaunchComplexMachine(info, true)
    ).lang("Crew Launch Complex")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> tiered(
                def, "launch_complex_2_crew", OBSERVATION_CONSOLE_FLIGHT,
                () -> poweredHull().and(required(IMPORT_FLUIDS))
            )
        )
        .tooltips(tips -> tips.intro("Tier I reaches orbit, Tier II also reaches Europa and Mercury"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MAGNETO_OPTIC_MODULATOR = facility(
        "magneto_optic_modulator", false, MagnetoOpticModulatorMachine::new
    ).lang("Magneto-Optic Modulator")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PHASE, hull()))
        .tooltips(tips -> pairingTips(tips.intro("Local field: 2 T for power, 3 T for light, 6 T for travel")))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COHERENT_UPLINK = facility(
        "coherent_uplink", false, CoherentUplinkMachine::new
    ).lang("Coherent Orbital Uplink")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_TRACKING, hull().and(abilities(INPUT_ENERGY).setExactLimit(1))
            )
        )
        .tooltips(tips -> pairingTips(tips.intro("Sends power and light to the team’s orbital receiver")))
        .register();

    private static SFTTooltipsBuilder pairingTips(SFTTooltipsBuilder tips) {
        return tips.entry(TooltipEntry.SAND, "Pair one modulator with one uplink in the same dimension")
            .entry(TooltipEntry.TEAL, "Sneak-right-click one controller with a data stick, then right-click the other")
            .entry(TooltipEntry.NOTE, "Left-click either controller with a data stick to unpair");
    }

    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE = facility(
        "celestial_gate", false, info -> new CelestialGateMachine(info, SpaceDestination.ORBIT)
    ).lang("Celestial Gate: Low Earth Orbit")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(tips -> tips.intro("Requires a linked uplink and a field of at least 6 T"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE_EUROPA = facility(
        "celestial_gate_europa", "celestial_gate", false,
        info -> new CelestialGateMachine(info, SpaceDestination.EUROPA)
    ).lang("Celestial Gate: Europa")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(tips -> tips.intro("Requires a linked uplink and a field of at least 6 T"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE_MERCURY = facility(
        "celestial_gate_mercury", "celestial_gate", false,
        info -> new CelestialGateMachine(info, SpaceDestination.MERCURY)
    ).lang("Celestial Gate: Mercury")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(tips -> tips.intro("Requires a linked uplink and a field of at least 6 T"))
        .register();

    // Low Earth orbit
    public static final MachineEntry<MultiblockMachineDefinition> STATION_CORE = facility(
        "station_core", true, StationCoreMachine::new
    ).lang("Space Station Core")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FLIGHT, hull()))
        .tooltips(tips -> tips.intro("Manages cooling across the station"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> TRUSS_NODE = junction(
        SIX_WAY, SpaceNetwork.ORBIT, SIX_WAY
    ).lang("Six-Way Orbital Truss")
        .tooltips(tips -> tips.intro("Branches the station network in six directions"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> TRUSS_CROSSING = junction(
        FOUR_WAY, SpaceNetwork.ORBIT, FOUR_WAY
    ).lang("Four-Way Orbital Truss")
        .tooltips(tips -> tips.intro("Connects four station branches on one level"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_CORRIDOR = facility(
        "orbital_corridor", SIX_WAY, true, info -> new SpaceJunctionMachine(info, SpaceNetwork.ORBIT)
    ).lang("Orbital Corridor")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE, hull()))
        .tooltips(tips -> tips.intro("Extends the station without drawing power or cooling"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_RECEIVER = facility(
        "orbital_receiver", true, OrbitalReceiverMachine::new
    ).lang("Orbital Receiver")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(tips -> tips.intro("Feeds the wireless grid and relays the incoming beam at full flux"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> INDUSTRIAL_HABITAT = facility(
        "industrial_habitat", true, info -> new HabitatMachine(info, false)
    ).lang("Pressurized Industrial Habitat")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PRESSURE, hull()))
        .tooltips(tips -> tips.intro("Maintains operating pressure for enclosed machines"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_CAPTURE_RING = facility(
        "orbital_capture_ring", true, OrbitalCaptureRingMachine::new
    ).lang("Orbital Capture Ring")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, hull().and(required(EXPORT_ITEMS))))
        .tooltips(tips -> tips.intro("NUV captures cargo, DUV captures Europa’s plumes"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MICROGRAVITY_LAB = facility(
        "microgravity_lab", true, MicrogravityLabMachine::new
    ).lang("Microgravity Laboratory")
        .recipeType(MICROGRAVITY_LAB_RECIPES).recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, processingHull()))
        .tooltips(tips -> tips.intro("Suspends processing when cooling runs short"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SOLAR_WIND_SAIL = facility(
        "solar_wind_sail", true, SolarWindSailMachine::new
    ).lang("Solar Wind Collector")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_POWER, hull().and(abilities(EXPORT_FLUIDS).setMinGlobalLimited(1, 2))
            )
        )
        .tooltips(tips -> tips.intro("Harvests hydrogen and helium-3 from the solar wind"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> RADIATOR_WING = facility(
        "radiator_wing", true, RadiatorWingMachine::new
    ).lang("Radiator Wing")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_HEAT, hull()))
        .tooltips(tips -> tips.intro("Supplies cooling when both radiating faces are clear"))
        .register();

    // Planetary outposts
    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CORE = facility(
        "outpost_core", false, OutpostCoreMachine::new
    ).lang("Planetary Outpost Core")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FLIGHT, hull()))
        .tooltips(tips -> tips.intro("Connects a planetary base to the team’s orbital station"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_JUNCTION = junction(
        "outpost_junction", SpaceNetwork.OUTPOST, SIX_WAY
    ).lang("Six-Way Outpost Junction")
        .tooltips(tips -> tips.intro("Connects four outpost branches and two vertical shafts"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CROSSING = junction(
        "outpost_crossing", SpaceNetwork.OUTPOST, FOUR_WAY
    ).lang("Four-Way Outpost Junction")
        .tooltips(tips -> tips.intro("Connects four outpost branches on one level"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CORRIDOR = facility(
        "outpost_corridor", "outpost_core", true, info -> new SpaceJunctionMachine(info, SpaceNetwork.OUTPOST)
    ).lang("Outpost Corridor")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE, hull()))
        .tooltips(tips -> tips.intro("Extends the outpost across the terminator or between floors"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SHIELDED_HABITAT = facility(
        "shielded_habitat", false, info -> new HabitatMachine(info, true)
    ).lang("Shielded Habitat")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PRESSURE, hull()))
        .tooltips(tips -> tips.intro("Admits Europa’s magnetic field while maintaining pressure"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FLUX_RESERVOIR = facility(
        "flux_reservoir", false, FluxReservoirMachine::new
    ).lang("Magnetic Flux Reservoir")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, hull()))
        .tooltips(tips -> tips.intro("Stabilizes the field inside linked Europan habitats at 16 T"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PLUME_LAUNCHER = facility(
        "plume_launcher", false, PlumeLauncherMachine::new
    ).lang("Cryoplume Launcher")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> tiered(
                def, "plume_launcher_2", OBSERVATION_CONSOLE_FIELD,
                () -> poweredHull().and(abilities(EXPORT_ITEMS).setExactLimit(1))
            )
        )
        .tooltips(tips -> tips.intro("Tier II can launch plume material into orbit during storms"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SOLAR_FURNACE = facility(
        "solar_furnace", false, SolarFurnaceMachine::new
    ).lang("Solar Concentrator Furnace")
        .recipeTypes(BLAST_RECIPES, ALLOY_BLAST_RECIPES, SOLAR_FURNACE_RECIPES)
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_HEAT, processingHull().and(autoAbilities(false, false, true))
            )
        )
        .recipeModifiers(true, PARALLEL_HATCH, SolarFurnaceMachine::solarOverclock, BATCH_MODE)
        .tooltips(
            tips -> tips.intro("Mercury’s dayside supplies up to 12,600 K")
                .availableTypes(BLAST_RECIPES, ALLOY_BLAST_RECIPES).parallelizable()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MANTLE_EXTRACTOR = facility(
        "mantle_extractor", false, MantleExtractorMachine::new
    ).lang("Deep Mantle Extractor")
        .recipeType(MANTLE_EXTRACTOR_RECIPES).recipeModifiers(OC_NON_PERFECT)
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_DEPTH, poweredHull().and(required(EXPORT_ITEMS)).and(abilities(EXPORT_FLUIDS))
            )
        )
        .tooltips(tips -> tips.intro("Extracts mantle rock anywhere on Mercury"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MASS_DRIVER = facility(
        "mass_driver", false, MassDriverMachine::new
    ).lang("Mercurian Mass Driver")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_POWER, poweredHull().and(required(IMPORT_ITEMS))))
        .tooltips(tips -> tips.intro("Launches bulk cargo to an orbital capture ring"))
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> STELLAR_PUMP = facility(
        "stellar_pump", false, StellarPumpMachine::new
    ).lang("Stellar-Pumped Laser Array")
        .recipeType(STELLAR_PUMP_RECIPES).recipeModifiers(true, OC_NON_PERFECT, OpticalRecipeModifiers::amplifyLaser)
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PHASE, poweredHull()))
        .tooltips(tips -> tips.intro("Pumps an infrared laser on Mercury’s dayside without distilled water"))
        .register();

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> junction(
        String id, SpaceNetwork network, String blueprint
    ) {
        boolean orbital = network == SpaceNetwork.ORBIT;
        return facility(
            id, orbital ? SIX_WAY : "outpost_core", orbital, info -> new SpaceJunctionMachine(info, network)
        )
            .recipeType(DUMMY_RECIPES).noRecipeModifier()
            .pattern(def -> {
                // Both networks share the same openings and deck heights, but use different docking hardware.
                var builder = MultiblockFileReader.start(blueprint)
                    .where('S', controller(def))
                    .where('.', air())
                    .where('W', hull())
                    .where('T', blocks(TITANIUM_SPAR.get()))
                    .where('e', blocks(ORBITAL_LIGHT.get()))
                    .where('H', blocks(orbital ? ORBITAL_TRUSS.get() : STORM_ARMOR.get()))
                    .where('G', blocks(orbital ? PANORAMA_GLASS.get() : SHIELDING_GLASS.get()))
                    .where('D', blocks(orbital ? ORBITAL_DOCKING_FRAME.get() : OUTPOST_DOCKING_FRAME.get()));
                var port = orbital ? ORBITAL_DOCKING_PORT.get() : OUTPOST_DOCKING_PORT.get();
                return withFittings(builder, Map.of('P', port, 'v', OBSERVATION_CONSOLE.get()));
            });
    }

    private static MultiPredicate hull() {
        return blocks(TITANIUM_ALUMINIUM_CASING.get());
    }

    private static MultiPredicate required(PartAbility ability) {
        return abilities(ability).setMinGlobalLimited(1, 1);
    }

    private static MultiPredicate poweredHull() {
        return hull().and(abilities(INPUT_ENERGY).setGlobalMinMax(1, 2).setPreviewCount(1));
    }

    private static MultiPredicate processingHull() {
        return poweredHull()
            .and(abilities(IMPORT_ITEMS).setPreviewCount(1))
            .and(abilities(EXPORT_ITEMS).setPreviewCount(1))
            .and(abilities(IMPORT_FLUIDS).setPreviewCount(1))
            .and(abilities(EXPORT_FLUIDS).setPreviewCount(1));
    }

    private static ExpandablePattern tiered(
        MultiblockMachineDefinition definition, String upgrade, BlockEntry<Block> console, Supplier<MultiPredicate> hull
    ) {
        return ExpandablePattern.rebuildable(
            List.of(
                layout(definition, console, hull.get()), layout(definition, upgrade, console, hull.get())
            )
        );
    }

    private static SpaceLayout layout(
        MultiblockMachineDefinition definition, BlockEntry<Block> console, MultiPredicate hull
    ) {
        return layout(definition, definition.getName(), console, hull);
    }

    private static SpaceLayout layout(
        MultiblockMachineDefinition definition, String name, BlockEntry<Block> console, MultiPredicate hull
    ) {
        var builder = MultiblockFileReader.start(name)
            .where('S', controller(definition))
            .where('.', air())
            .where('W', hull)
            .where('D', blocks(ORBITAL_DOCKING_FRAME.get()))
            .where('d', blocks(OUTPOST_DOCKING_FRAME.get()))
            .where('B', blocks(UPLINK_FRAME.get()))
            .where('T', blocks(TITANIUM_SPAR.get()))
            .where('F', blocks(MLI_FOIL.get()))
            .where('H', blocks(ORBITAL_TRUSS.get()))
            .where('A', blocks(STORM_ARMOR.get()))
            .where('L', blocks(SOLAR_LINING.get()))
            .where('R', blocks(ELECTROMAGNETIC_RAIL.get()))
            .where('G', blocks(PANORAMA_GLASS.get()))
            .where('g', blocks(SHIELDING_GLASS.get()))
            .where('V', blocks(FLIGHT_TANK.get()))
            .where('K', blocks(ABLATIVE_TILE.get()))
            .where('U', blocks(STRAP_BOOSTER.get()))
            .where('C', blocks(PAYLOAD_FAIRING.get()))
            .where('N', blocks(ENGINE_BELL.get()))
            .where('h', blocks(HEAT_RADIATOR.get()))
            .where('M', blocks(ACCELERATION_COIL.get()))
            .where('a', blocks(PHASED_ARRAY.get()))
            .where('e', blocks(ORBITAL_LIGHT.get()))
            .where('j', blocks(AURORA_LIGHT.get()))
            .where('k', blocks(SOLAR_LIGHT.get()))
            .where('J', blocks(FLUX_COIL.get()))
            .where('O', blocks(FURNACE_CORE.get()))
            .where('I', blocks(COLD_FOCUS.get()))
            .where('u', blocks(CORE_DRILL.get()))
            .where('r', blocks(MAGMA_CONDUIT.get()))
            .where('E', blocks(PULSE_CAPACITOR.get()))
            .where('t', blocks(CREW_WINDOW.get()))
            .where('c', blocks(CAPTURE_FIELD.get()))
            .where('w', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()));

        var fittings = Map.ofEntries(
            entry('P', ORBITAL_DOCKING_PORT.get()),
            entry('p', OUTPOST_DOCKING_PORT.get()),
            entry('b', UPLINK_PORT.get()),
            entry('s', ION_COLLECTOR.get()),
            entry('m', HELIOSTAT.get()),
            entry('l', LOCK_LOWER.get()),
            entry('i', LOCK_UPPER.get()),
            entry('y', LOCK_LOWER.get()),
            entry('z', LOCK_UPPER.get()),
            entry('v', console.get()),
            entry('X', console.get()),
            entry('Y', console.get()),
            entry('Z', console.get()),
            entry('q', SFTOpticalMachines.INPUT_PORT.getBlock()),
            entry('o', SFTOpticalMachines.OUTPUT_PORT.getBlock())
        );
        return withFittings(builder, fittings);
    }

    private static SpaceLayout withFittings(MultiblockPatternBuilder builder, Map<Character, Block> fittings) {
        fittings.forEach((symbol, block) -> builder.where(symbol, blocks(block)));
        return new SpaceLayout((BlockPattern) builder.build(), fittings);
    }
}
