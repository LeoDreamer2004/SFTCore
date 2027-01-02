package org.leodreamer.sftcore.common.data.machine.misc;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.machine.expandable.ExpandablePattern;
import org.leodreamer.sftcore.api.machine.pattern.MultiblockFileReader;
import org.leodreamer.sftcore.api.machine.rack.ModuleRack;
import org.leodreamer.sftcore.api.registry.SFTMultiblockMachineBuilder;
import org.leodreamer.sftcore.common.data.lang.SFTTooltipsBuilder;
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
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import com.simibubi.create.AllBlocks;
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
import static org.leodreamer.sftcore.common.data.lang.TooltipEntry.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

public final class SFTSpaceMachines {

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
        return facility(id, panel, canTilt, TITANIUM_ALUMINIUM_CASING, factory);
    }

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> outpost(
        String id, BlockEntry<Block> casing, MachineInstanceFactory<MultiblockControllerMachine> factory
    ) {
        return facility(id, id, false, casing, factory);
    }

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> facility(
        String id, String panel, boolean canTilt, BlockEntry<Block> casing,
        MachineInstanceFactory<MultiblockControllerMachine> factory
    ) {
        return REGISTRATE.multiblock(id, factory)
            .rotationState(canTilt ? RotationState.ALL : RotationState.NON_Y_AXIS)
            .allowExtendedFacing(canTilt).allowFlip(false)
            .appearanceBlock(casing)
            .workableCasingModel(
                casing.getId().withPrefix("block/space/"), SFTCore.id("block/multiblock/" + panel)
            );
    }

    // Ground
    public static final MachineEntry<MultiblockMachineDefinition> LAUNCH_COMPLEX_CREW = facility(
        "launch_complex_crew", "launch_complex", false, LaunchComplexMachine::new
    ).lang("Crew Launch Complex")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> tiered(
                def, "launch_complex_2_crew", OBSERVATION_CONSOLE_FLIGHT,
                () -> poweredHull().and(required(IMPORT_FLUIDS)).and(abilities(IMPORT_ITEMS).setPreviewCount(1))
            )
        )
        .tooltips(
            tips -> tips.intro("Crewed planetary launch pad")
                .entry(SKY, "Supply core materials through input buses to deploy a station or outpost on arrival")
                .entry(MINT, "Tier I reaches Low Earth Orbit, Tier II unlocks Europa and Mercury")
                .entry(ROSE, "One-way expendable rocket, the vehicle cannot be recovered after launch")
                .entry(ROSE, "Sneak-use the landing floor empty-handed to return to the launch site")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MAGNETO_OPTIC_MODULATOR = facility(
        "magneto_optic_modulator", false, MagnetoOpticModulatorMachine::new
    ).lang("Magneto-Optic Modulator")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PHASE, hull()))
        .tooltips(
            tips -> pairingTips(
                tips.intro("Bridges magnetic halls to space uplinks")
                    .entry(
                        SKY,
                        "Must sit completely inside a ground superconducting magnetic hall, no uniformity check required"
                    )
                    .entry(
                        SKY,
                        "Local field unlocks 2 T for remote power, 3 T for optical relay, and 6 T for player travel"
                    )
            )
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> COHERENT_UPLINK = facility(
        "coherent_uplink", false, CoherentUplinkMachine::new
    ).lang("Coherent Orbital Uplink")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(
            tips -> pairingTips(
                tips.lore(
                    "A vast phased array locks onto a single speck in the dark, braiding megawatts and coherent light into an invisible bridge. When the uplink locks, orbit is no longer far away."
                )
                    .entry(SKY, "Supplies wireless grid power and relays the paired modulator's optical beam to orbit")
                    .entry(SKY, "Eight optional gate slots. Duplicate destinations are allowed")
            )
        )
        .register();

    private static SFTTooltipsBuilder pairingTips(SFTTooltipsBuilder tips) {
        return tips.entry(
            SAND,
            "With a data stick, sneak-right-click one and right-click the other to pair in the same dimension, or left-click to unpair"
        );
    }

    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE = gate(
        "celestial_gate", "Low Earth Orbit", SpaceDestination.ORBIT, TITANIUM_ALUMINIUM_CASING
    );
    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE_EUROPA = gate(
        "celestial_gate_europa", "Europa", SpaceDestination.EUROPA, TITANIUM_ALUMINIUM_CASING
    );
    public static final MachineEntry<MultiblockMachineDefinition> CELESTIAL_GATE_MERCURY = gate(
        "celestial_gate_mercury", "Mercury", SpaceDestination.MERCURY, SOLAR_LINING
    );

    public static final List<MachineEntry<MultiblockMachineDefinition>> GATE_MODULES = List.of(
        CELESTIAL_GATE, CELESTIAL_GATE_EUROPA, CELESTIAL_GATE_MERCURY
    );

    private static MachineEntry<MultiblockMachineDefinition> gate(
        String id, String name, SpaceDestination destination, BlockEntry<Block> casing
    ) {
        return facility(id, "celestial_gate", false, casing, info -> new CelestialGateMachine(info, destination))
            .lang(name + " Celestial Gate")
            .recipeType(DUMMY_RECIPES).noRecipeModifier()
            .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, blocks(casing.get())))
            .tooltips(
                tips -> tips.intro("Direct transit gate to " + name)
                    .requiresCore(COHERENT_UPLINK)
                    .entry(SKY, "Requires the paired magneto-optic modulator to reach at least 6 T")
                    .entry(SKY, "Fly here by rocket first. The gate also enables remote power delivery")
            )
            .register();
    }

    // Low Earth orbit
    public static final MachineEntry<MultiblockMachineDefinition> STATION_CORE = facility(
        "station_core", true, StationCoreMachine::new
    ).lang("Space Station Core")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FLIGHT, hull()))
        .tooltips(
            tips -> tips.lore(
                "Beneath the viewport hangs a curved blue horizon, quiet as glass. Out here there is no ground to lean on, only steel trusses, clear radiators, and the steady hum of an artificial sky."
            )
                .entry(SKY, "Coordinates cooling across all linked modules and provides 4 passive cooling")
                .entry(SKY, "Trusses and corridors connect on all six sides. Keep the industrial habitat upright")
                .entry(MINT, "Controller UI provides direct return to the ground uplink")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> TRUSS_NODE = junction(
        "truss_node", SpaceNetwork.ORBIT, true, TITANIUM_ALUMINIUM_CASING
    ).lang("Six-Way Orbital Truss")
        .tooltips(
            tips -> tips.intro("Six-axis structural hub for orbital expansion")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Branches the station network across all six faces with no heat draw")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> TRUSS_CROSSING = junction(
        "truss_crossing", SpaceNetwork.ORBIT, true, TITANIUM_ALUMINIUM_CASING
    ).lang("Four-Way Orbital Truss")
        .tooltips(
            tips -> tips.intro("Four-way planar hub for orbital decks")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Connects four coplanar station branches with no heat draw")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_CORRIDOR = junction(
        "orbital_corridor", SpaceNetwork.ORBIT, true, TITANIUM_ALUMINIUM_CASING
    ).lang("Orbital Corridor")
        .tooltips(
            tips -> tips.intro("Straight extension span for orbital layouts")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Extends station reach without consuming power or cooling")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_RECEIVER = facility(
        "orbital_receiver", true, OrbitalReceiverMachine::new
    ).lang("Orbital Receiver")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_TRACKING, hull()))
        .tooltips(
            tips -> tips.intro("Downlink terminal for ground power and light")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Draws EU from paired ground uplinks into the team's wireless grid")
                .entry(SKY, "Relays the modulator's beam at original band and full flux with reset range")
                .entry(PEACH, "Consumes 2 station cooling while active")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> INDUSTRIAL_HABITAT = facility(
        "industrial_habitat", false, info -> new HabitatMachine(info, false)
    ).lang("Pressurized Industrial Habitat")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PRESSURE, hull()))
        .tooltips(
            tips -> tips.intro("Pressurized orbital workshop bay")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Regular machines cannot run in vacuum, place them inside the sealed workshop")
                .entry(SKY, "Keep at least one door closed in each airlock to maintain pressure")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> ORBITAL_CAPTURE_RING = facility(
        "orbital_capture_ring", true, OrbitalCaptureRingMachine::new
    ).lang("Orbital Capture Ring")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, hull().and(required(EXPORT_ITEMS))))
        .tooltips(
            tips -> tips.intro("Optical capture aperture for orbital deliveries")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Supply NUV light to capture cargo from Mercury's mass driver")
                .entry(SKY, "Supply DUV light to capture ionized plumes launched from Europa")
                .entry(PEACH, "Requires 8 station cooling per capture and an item output bus")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MICROGRAVITY_LAB = facility(
        "microgravity_lab", true, MicrogravityLabMachine::new
    ).lang("Microgravity Laboratory")
        .recipeType(MICROGRAVITY_LAB_RECIPES).recipeModifiers(OC_NON_PERFECT, BATCH_MODE)
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, processingHull(hull())))
        .tooltips(
            tips -> tips.intro("Zero-gravity precision fabrication bay")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Runs orbital-exclusive recipes in microgravity")
                .entry(PEACH, "Requires 10 station cooling, pauses without losing progress when cooling runs short")
        )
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
        .tooltips(
            tips -> tips.intro("Passive collector for solar wind gases")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(SKY, "Continuously harvests 1,000 mB/s Hydrogen and 10 mB/s Helium-3 into fluid hatches")
                .entry(PEACH, "Requires 4 station cooling while collecting")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> RADIATOR_WING = facility(
        "radiator_wing", true, RadiatorWingMachine::new
    ).lang("Radiator Wing")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_HEAT, hull()))
        .tooltips(
            tips -> tips.intro("Thermal rejection fin array")
                .requiresCoreViaJunction(STATION_CORE)
                .entry(MINT, "Provides +20 station cooling when both front and back radiator faces are unobstructed")
        )
        .register();

    // Planetary outposts
    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CORE = outpost(
        "outpost_core", STORM_ARMOR, OutpostCoreMachine::new
    ).lang("Planetary Outpost Core")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FLIGHT, outpostHull()))
        .tooltips(
            tips -> tips.lore(
                "Wherever a beacon takes root, across fractured ice plains or scorched twilight dust, a hostile world becomes a workshop. Step out of the airlock, and the horizon belongs to industry."
            )
                .entry(SKY, "Shared core for all planetary outposts, binds attached modules to your team")
                .entry(MINT, "Right-click the BACK display beside the controller to return to ground")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_JUNCTION = junction(
        "outpost_junction", SpaceNetwork.OUTPOST, false, THERMAL_CERAMIC_CASING
    ).lang("Six-Way Outpost Junction")
        .tooltips(
            tips -> tips.intro("Six-way hub for multi-level outposts")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Branches four horizontal bays and two vertical shafts")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CROSSING = junction(
        "outpost_crossing", SpaceNetwork.OUTPOST, false, STORM_ARMOR
    ).lang("Four-Way Outpost Junction")
        .tooltips(
            tips -> tips.intro("Four-way hub for surface outpost wings")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Connects four outpost branches on the same level")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> OUTPOST_CORRIDOR = junction(
        "outpost_corridor", SpaceNetwork.OUTPOST, true, OUTPOST_GIRDER
    ).lang("Outpost Corridor")
        .tooltips(
            tips -> tips.intro("Modular bridge for spanning planetary zones")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Chains horizontally across Mercury's terminator or vertically between floors")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SHIELDED_HABITAT = outpost(
        "shielded_habitat", STORM_ARMOR, info -> new HabitatMachine(info, true)
    ).lang("Shielded Habitat")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PRESSURE, outpostHull()))
        .tooltips(
            tips -> tips.intro("Radiation-shielded planetary workshop")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Maintains operating pressure for regular machines on Europa and Mercury")
                .entry(
                    SKY,
                    "Admits Europa's periodic Jovian magnetic field, and enables Mercury nightside cooling discounts"
                )
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> FLUX_RESERVOIR = outpost(
        "flux_reservoir", THERMAL_CERAMIC_CASING, FluxReservoirMachine::new
    ).lang("Magnetic Flux Reservoir")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_FIELD, outpostHull()))
        .tooltips(
            tips -> tips.intro("Jovian magnetic storm stabilizer")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Operates on Europa, smooths storm peaks to lock linked shielded habitats at 16 T")
                .entry(SAND, "Accelerates recipes with minimum field thresholds without bypassing field-type checks")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> PLUME_LAUNCHER = outpost(
        "plume_launcher", THERMAL_CERAMIC_CASING, PlumeLauncherMachine::new
    ).lang("Cryoplume Launcher")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(
            def -> tiered(
                def, "plume_launcher_2", OBSERVATION_CONSOLE_FIELD,
                () -> poweredHull(outpostHull()).and(abilities(EXPORT_ITEMS).setExactLimit(1))
            )
        )
        .tooltips(
            tips -> tips.intro("Cryovolcanic plume harvester and launcher")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Center the base 6 blocks above an active Europa plume vent with a clear intake shaft")
                .entry(
                    MINT,
                    "Tier I harvests cryoplume ice locally, Tier II launches ionized plumes to a DUV capture ring during storms"
                )
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> SOLAR_FURNACE = outpost(
        "solar_furnace", THERMAL_CERAMIC_CASING, SolarFurnaceMachine::new
    ).lang("Solar Concentrator Furnace")
        .recipeTypes(BLAST_RECIPES, ALLOY_BLAST_RECIPES, SOLAR_FURNACE_RECIPES)
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_HEAT, processingHull(outpostHull()).and(autoAbilities(false, false, true))
            )
        )
        .recipeModifiers(true, PARALLEL_HATCH, SolarFurnaceMachine::solarOverclock, BATCH_MODE)
        .tooltips(
            tips -> tips.intro("Heliostat high-temperature smelter")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Operates on Mercury's dayside, focusing sunlight to a fixed 12,600 K thermal ceiling")
                .entry(SKY, "Runs native solar furnace recipes alongside switchable EBF and ABS modes")
                .availableTypes(BLAST_RECIPES, ALLOY_BLAST_RECIPES).parallelizable()
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MANTLE_EXTRACTOR = outpost(
        "mantle_extractor", THERMAL_CERAMIC_CASING, MantleExtractorMachine::new
    ).lang("Deep Mantle Extractor")
        .recipeType(MANTLE_EXTRACTOR_RECIPES).recipeModifiers(OC_NON_PERFECT)
        .pattern(
            def -> layout(
                def, OBSERVATION_CONSOLE_DEPTH,
                poweredHull(outpostHull()).and(required(EXPORT_ITEMS)).and(abilities(EXPORT_FLUIDS))
            )
        )
        .tooltips(
            tips -> tips.intro("Deep-crust metallic mantle drill")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Operates anywhere on Mercury, extracting 16 Mantle Ore every 10 seconds")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> MASS_DRIVER = outpost(
        "mass_driver", THERMAL_CERAMIC_CASING, MassDriverMachine::new
    ).lang("Mercurian Mass Driver")
        .recipeType(DUMMY_RECIPES).noRecipeModifier()
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_POWER, poweredHull(outpostHull()).and(required(IMPORT_ITEMS))))
        .tooltips(
            tips -> tips.intro("Electromagnetic orbital cargo railgun")
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Operates anywhere on Mercury, launching up to 8 stacks per pulse to an NUV capture ring")
        )
        .register();

    public static final MachineEntry<MultiblockMachineDefinition> STELLAR_PUMP = outpost(
        "stellar_pump", THERMAL_CERAMIC_CASING, StellarPumpMachine::new
    ).lang("Stellar-Pumped Laser Array")
        .recipeType(STELLAR_PUMP_RECIPES).recipeModifiers(true, OC_NON_PERFECT, OpticalRecipeModifiers::amplifyLaser)
        .pattern(def -> layout(def, OBSERVATION_CONSOLE_PHASE, poweredHull(outpostHull())))
        .tooltips(
            tips -> tips.lore(
                "Seven suns' worth of glare pour straight into the crystal spine, leaving water pumps and oscillators to the past. Out on Mercury's dayside, the star itself becomes the laser."
            )
                .requiresCoreViaJunction(OUTPOST_CORE)
                .entry(SKY, "Operates on Mercury's dayside, pumping 16× IR laser flux without distilled water")
                .entry(SAND, "Open the top optical output port pointing upward to emit the beam")
        )
        .register();

    private static SFTMultiblockMachineBuilder<MultiblockControllerMachine> junction(
        String id, SpaceNetwork network, boolean canTilt, BlockEntry<Block> casing
    ) {
        boolean orbital = network == SpaceNetwork.ORBIT;
        return facility(
            id, orbital ? "truss_node" : "outpost_core", canTilt, casing,
            info -> new SpaceJunctionMachine(info, network)
        )
            .recipeType(DUMMY_RECIPES).noRecipeModifier()
            .pattern(def -> layout(def, OBSERVATION_CONSOLE, orbital ? hull() : outpostHull()));
    }

    private static MultiPredicate outpostHull() {
        return blocks(THERMAL_CERAMIC_CASING.get());
    }

    private static MultiPredicate hull() {
        return blocks(TITANIUM_ALUMINIUM_CASING.get());
    }

    private static MultiPredicate required(PartAbility ability) {
        return abilities(ability).setMinGlobalLimited(1, 1);
    }

    private static MultiPredicate poweredHull() {
        return poweredHull(hull());
    }

    private static MultiPredicate poweredHull(MultiPredicate casing) {
        return casing.and(abilities(INPUT_ENERGY).setGlobalMinMax(1, 2).setPreviewCount(1));
    }

    private static MultiPredicate processingHull(MultiPredicate casing) {
        return poweredHull(casing)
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
            .where('T', blocks(TITANIUM_SPAR.get()))
            .where('f', blocks(OUTPOST_GIRDER.get()))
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
            .where('n', blocks(OUTPOST_BEACON.get()))
            .where('j', blocks(AURORA_LIGHT.get()))
            .where('k', blocks(SOLAR_LIGHT.get()))
            .where('J', blocks(FLUX_COIL.get()))
            .where('O', blocks(FURNACE_CORE.get()))
            .where('I', blocks(COLD_FOCUS.get()))
            .where('u', blocks(CORE_DRILL.get()))
            .where('r', blocks(MAGMA_CONDUIT.get()))
            .where('E', blocks(PULSE_CAPACITOR.get()))
            .where('t', blocks(CREW_WINDOW.get()))
            .where('Q', blocks(AllBlocks.SEATS.get(DyeColor.CYAN).get()))
            .where('c', blocks(CAPTURE_FIELD.get()))
            .where('w', blocks(CLEANROOM_LITHOGRAPHY_CASING.get()));

        var fittings = Map.ofEntries(
            entry('P', ORBITAL_DOCKING_PORT.get()),
            entry('p', OUTPOST_DOCKING_PORT.get()),
            entry('s', ION_COLLECTOR.get()),
            entry('m', HELIOSTAT.get()),
            entry('l', AIRLOCK_DOOR.get()),
            entry('i', AIRLOCK_DOOR.get()),
            entry('y', AIRLOCK_DOOR.get()),
            entry('z', AIRLOCK_DOOR.get()),
            entry('v', console.get()),
            entry('<', OBSERVATION_CONSOLE_FLIGHT.get()),
            entry('X', console.get()),
            entry('Y', console.get()),
            entry('Z', console.get()),
            entry('q', SFTOpticalMachines.INPUT_PORT.getBlock()),
            entry('o', SFTOpticalMachines.OUTPUT_PORT.getBlock())
        );
        fittings.forEach((symbol, block) -> builder.where(symbol, blocks(block)));
        if (definition == COHERENT_UPLINK.get()) {
            builder.where('B', ModuleRack.socket(CelestialGateMachine.class))
                .where('b', abilities(INPUT_ENERGY));
        }
        return new SpaceLayout((BlockPattern) builder.build(), fittings);
    }
}
