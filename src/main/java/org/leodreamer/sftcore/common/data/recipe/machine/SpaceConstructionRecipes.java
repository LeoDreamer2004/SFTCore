package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MachineEntry;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.CASING_LAMINATED_GLASS;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static com.gregtechceu.gtceu.data.recipe.GTCraftingComponents.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines.MAGNETIC_CONTROL_HATCH;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTSpaceMachines.*;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.MICROGRAVITY_LAB_RECIPES;

public final class SpaceConstructionRecipes {

    private SpaceConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        airframe(provider);
        docking(provider);
        instruments(provider);
        powerAndOptics(provider);
        ground(provider);
        station(provider);
        outposts(provider);
    }

    private static void airframe(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(TITANIUM_SPAR.getId())
            .inputItems(rodLong, Titanium, 2)
            .inputItems(bolt, Titanium, 4)
            .inputItems(ARAMID_FIBER, 2)
            .inputFluids(Aluminium, L / 2)
            .outputItems(TITANIUM_SPAR)
            .duration(54).EUt(VA[IV]).save(provider);

        WELDER_RECIPES.recipeBuilder(TITANIUM_ALUMINIUM_CASING.getId())
            .inputItems(frameGt, Aluminium)
            .inputItems(plate, Titanium, 2)
            .inputItems(foil, POLYIMIDE, 2)
            .inputItems(bolt, Titanium, 4)
            .inputFluids(Aluminium, L)
            .outputItems(TITANIUM_ALUMINIUM_CASING)
            .duration(75).EUt(VA[IV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ORBITAL_TRUSS.getId())
            .inputItems(TITANIUM_SPAR, 2)
            .inputItems(frameGt, Aluminium)
            .inputItems(ARAMID_FIBER, 4)
            .inputItems(bolt, Titanium, 8)
            .inputFluids(PEEK, L / 2)
            .outputItems(ORBITAL_TRUSS)
            .duration(90).EUt(VA[LuV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(MLI_FOIL.getId())
            .inputItems(foil, Gold, 4)
            .inputItems(foil, Aluminium, 8)
            .inputItems(foil, POLYIMIDE, 4)
            .inputItems(ARAMID_FIBER)
            .outputItems(MLI_FOIL)
            .duration(72).EUt(VA[IV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(PANORAMA_GLASS.getId())
            .inputItems(CASING_LAMINATED_GLASS)
            .inputItems(plate, PEEK)
            .inputItems(wireFine, BorosilicateGlass, 4)
            .inputItems(foil, POLYIMIDE, 2)
            .outputItems(PANORAMA_GLASS)
            .duration(96).EUt(VA[LuV]).save(provider);

        WELDER_RECIPES.recipeBuilder(SHIELDING_GLASS.getId())
            .inputItems(PANORAMA_GLASS)
            .inputItems(foil, MU_METAL, 4)
            .inputItems(plate, Lead)
            .inputItems(ring, SiliconeRubber, 2)
            .inputFluids(Indium, L / 4)
            .outputItems(SHIELDING_GLASS)
            .duration(120).EUt(VA[ZPM]).save(provider);

        WELDER_RECIPES.recipeBuilder(FLIGHT_TANK.getId())
            .inputItems(plate, Titanium, 2)
            .inputItems(foil, Aluminium, 8)
            .inputItems(ring, SiliconeRubber, 2)
            .inputItems(ARAMID_FIBER, 4)
            .inputFluids(FLUORORUBBER, L / 2)
            .outputItems(FLIGHT_TANK)
            .duration(108).EUt(VA[LuV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(ABLATIVE_TILE.getId())
            .inputItems(dust, ZIRCONIA, 2)
            .inputItems(dust, Carbon, 2)
            .inputItems(ARAMID_FIBER, 4)
            .inputItems(plate, PEEK)
            .outputItems(ABLATIVE_TILE)
            .duration(78).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PAYLOAD_FAIRING.getId())
            .inputItems(TITANIUM_SPAR)
            .inputItems(MLI_FOIL)
            .inputItems(plate, PEEK, 2)
            .inputItems(bolt, Titanium, 4)
            .inputFluids(FLUORORUBBER, L / 2)
            .outputItems(PAYLOAD_FAIRING)
            .duration(150).EUt(VA[LuV]).save(provider);

        WELDER_RECIPES.recipeBuilder(ENGINE_BELL.getId())
            .inputItems(PIPE_NORMAL.get(UEV), 2)
            .inputItems(ring, HASTELLOY_E_20, 4)
            .inputItems(plateDouble, TungstenCarbide, 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputFluids(HASTELLOY_E_20, 2 * L)
            .outputItems(ENGINE_BELL)
            .duration(510).EUt(VA[UV]).save(provider);

        WELDER_RECIPES.recipeBuilder(CREW_WINDOW.getId())
            .inputItems(SHIELDING_GLASS)
            .inputItems(ABLATIVE_TILE)
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(foil, Gold, 4)
            .inputFluids(Indium, L)
            .outputItems(CREW_WINDOW)
            .duration(300).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(STRAP_BOOSTER.getId())
            .inputItems(pipeNormalFluid, Titanium)
            .inputItems(plate, HASTELLOY_E_20, 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 4)
            .inputItems(bolt, TungstenSteel, 4)
            .inputFluids(FLUORORUBBER, L)
            .outputItems(STRAP_BOOSTER)
            .duration(150).EUt(VA[ZPM]).save(provider);
    }

    private static void docking(RecipeOutput provider) {
        WELDER_RECIPES.recipeBuilder(ORBITAL_DOCKING_FRAME.getId())
            .inputItems(TITANIUM_SPAR, 2)
            .inputItems(plate, PEEK, 2)
            .inputItems(ring, SiliconeRubber, 4)
            .inputItems(bolt, Titanium, 4)
            .inputFluids(FLUORORUBBER, L)
            .outputItems(ORBITAL_DOCKING_FRAME)
            .duration(144).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ORBITAL_DOCKING_PORT.getId())
            .inputItems(ORBITAL_DOCKING_FRAME, 2)
            .inputItems(PISTON.get(UHV), 2)
            .inputItems(SENSOR.get(UHV))
            .inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(CABLE.get(UHV), 2)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(ORBITAL_DOCKING_PORT)
            .duration(360).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(AIRLOCK_DOOR.getId())
            .inputItems(ORBITAL_DOCKING_FRAME)
            .inputItems(SHIELDING_GLASS)
            .inputItems(plate, Titanium, 4)
            .inputItems(PISTON.get(ZPM), 2)
            .inputItems(ring, SiliconeRubber, 8)
            .inputFluids(FLUORORUBBER, 2 * L)
            .outputItems(AIRLOCK_DOOR)
            .duration(240).EUt(VA[ZPM]).save(provider);

        WELDER_RECIPES.recipeBuilder(OUTPOST_GIRDER.getId())
            .inputItems(TITANIUM_SPAR)
            .inputItems(rod, TungstenSteel, 2)
            .inputItems(bolt, IRIDIUM_ECLIPSE_STEEL, 4)
            .inputFluids(HASTELLOY_E_20, L / 2)
            .outputItems(OUTPOST_GIRDER)
            .duration(93).EUt(VA[LuV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(STORM_ARMOR.getId())
            .inputItems(plate, Lead, 2)
            .inputItems(plate, MU_METAL)
            .inputItems(foil, MU_METAL, 4)
            .inputItems(plate, PEEK)
            .inputItems(ARAMID_FIBER, 4)
            .outputItems(STORM_ARMOR)
            .duration(114).EUt(VA[ZPM]).save(provider);

        WELDER_RECIPES.recipeBuilder(THERMAL_CERAMIC_CASING.getId())
            .inputItems(frameGt, TungstenSteel)
            .inputItems(HULL_PLATE.get(UIV), 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 2)
            .inputItems(bolt, TungstenSteel, 4)
            .inputFluids(HASTELLOY_E_20, L / 2)
            .outputItems(THERMAL_CERAMIC_CASING)
            .duration(144).EUt(VA[LuV]).save(provider);

        WELDER_RECIPES.recipeBuilder(OUTPOST_DOCKING_FRAME.getId())
            .inputItems(OUTPOST_GIRDER, 2)
            .inputItems(STORM_ARMOR)
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(bolt, TungstenCarbide, 4)
            .inputFluids(FLUORORUBBER, L)
            .outputItems(OUTPOST_DOCKING_FRAME)
            .duration(180).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OUTPOST_DOCKING_PORT.getId())
            .inputItems(OUTPOST_DOCKING_FRAME, 2)
            .inputItems(PISTON.get(UEV), 2)
            .inputItems(SENSOR.get(UEV))
            .inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(CABLE.get(UEV), 4)
            .inputFluids(SolderingAlloy, 3 * L)
            .outputItems(OUTPOST_DOCKING_PORT)
            .duration(450).EUt(VA[UHV]).save(provider);
    }

    private static void instruments(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(ORBITAL_LIGHT.getId())
            .inputItems(Items.CYAN_DYE)
            .inputItems(Items.GLOWSTONE_DUST, 2)
            .inputItems(wireFine, BorosilicateGlass, 4)
            .inputItems(foil, Aluminium, 2)
            .inputFluids(SiliconeRubber, L / 2)
            .outputItems(ORBITAL_LIGHT)
            .duration(96).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OUTPOST_BEACON.getId())
            .inputItems(ORBITAL_LIGHT)
            .inputItems(SHIELDING_GLASS)
            .inputItems(Items.ORANGE_DYE)
            .inputItems(foil, MU_METAL, 2)
            .inputFluids(FLUORORUBBER, L / 2)
            .outputItems(OUTPOST_BEACON)
            .duration(150).EUt(VA[ZPM]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(AURORA_LIGHT.getId())
            .inputItems(ORBITAL_LIGHT)
            .inputItems(Items.LIME_DYE)
            .inputItems(foil, MAGNETARIUM, 2)
            .inputItems(wireFine, NiobiumTitanium, 4)
            .inputFluids(Indium, L / 2)
            .outputItems(AURORA_LIGHT)
            .duration(180).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SOLAR_LIGHT.getId())
            .inputItems(ORBITAL_LIGHT)
            .inputItems(Items.YELLOW_DYE)
            .inputItems(foil, TUNGSTEN_RHENIUM, 2)
            .inputItems(wireFine, Platinum, 4)
            .inputFluids(Indium, L / 2)
            .outputItems(SOLAR_LIGHT)
            .duration(180).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE.getId())
            .inputItems(COVER_SCREEN)
            .inputItems(PANORAMA_GLASS)
            .inputItems(CIRCUIT.get(UHV))
            .inputItems(PRINTED_SMD_DIODE, 4)
            .inputItems(OPTICAL_INTERCONNECT_CHIP)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(ANISOTROPIC_CONDUCTIVE_ADHESIVE, 125)
            .outputItems(OBSERVATION_CONSOLE)
            .duration(240).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_TRACKING.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(SENSOR.get(UHV))
            .inputItems(GRATING_COUPLER, 2)
            .inputFluids(NANOSILVER_PASTE, 125)
            .outputItems(OBSERVATION_CONSOLE_TRACKING)
            .duration(330).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_PRESSURE.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(SENSOR.get(UV))
            .inputItems(PIEZOELECTRIC_FILM, 4)
            .inputFluids(NANOSILVER_PASTE, 125)
            .outputItems(OBSERVATION_CONSOLE_PRESSURE)
            .duration(270).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_POWER.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(VOLTAGE_COIL.get(UEV))
            .inputItems(PRINTED_SMD_RESISTOR, 8)
            .inputFluids(NANOSILVER_PASTE, 125)
            .outputItems(OBSERVATION_CONSOLE_POWER)
            .duration(270).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_HEAT.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(MICROCHANNEL_COLD_PLATE)
            .inputItems(wireFine, Platinum, 8)
            .inputItems(foil, TUNGSTEN_RHENIUM, 2)
            .inputFluids(NANOSILVER_PASTE, 125)
            .outputItems(OBSERVATION_CONSOLE_HEAT)
            .duration(270).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_FLIGHT.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(SENSOR.get(UHV))
            .inputItems(FERROELECTRIC_MEMORY, 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 2)
            .inputFluids(NANOSILVER_PASTE, 250)
            .outputItems(OBSERVATION_CONSOLE_FLIGHT)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_FIELD.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 2)
            .inputItems(foil, MU_METAL, 8)
            .inputFluids(NANOSILVER_PASTE, 250)
            .outputItems(OBSERVATION_CONSOLE_FIELD)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_DEPTH.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(EMITTER.get(UHV))
            .inputItems(SENSOR.get(UHV))
            .inputItems(PIEZOELECTRIC_FILM, 8)
            .inputFluids(NANOSILVER_PASTE, 125)
            .outputItems(OBSERVATION_CONSOLE_DEPTH)
            .duration(300).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OBSERVATION_CONSOLE_PHASE.getId())
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 2)
            .inputItems(PHASE_MATCHING_GRATING)
            .inputItems(wireFine, MAGNETARIUM_STARWEAVE, 4)
            .inputFluids(NANOSILVER_PASTE, 250)
            .outputItems(OBSERVATION_CONSOLE_PHASE)
            .duration(360).EUt(VA[UHV]).save(provider);
    }

    private static void powerAndOptics(RecipeOutput provider) {
        // The ground array alone takes 1,136 panels. Put the active emitters in its controller.
        ASSEMBLER_RECIPES.recipeBuilder(PHASED_ARRAY.getId())
            .inputItems(plate, POLYIMIDE)
            .inputItems(foil, Copper, 8)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 4)
            .inputItems(PRINTED_SMD_INDUCTOR, 2)
            .inputItems(PRINTED_SMD_CAPACITOR, 2)
            .inputFluids(SolderingAlloy, L / 4)
            .outputItems(PHASED_ARRAY)
            .duration(120).EUt(VA[ZPM]).save(provider);

        SPOOLING_RECIPES.recipeBuilder(ACCELERATION_COIL.getId())
            .inputItems(ring, NaquadahAlloy, 2)
            .inputItems(WIRE_QUAD.get(UEV))
            .inputItems(foil, MU_METAL, 4)
            .inputFluids(HASTELLOY_E_20, L)
            .outputItems(ACCELERATION_COIL)
            .duration(270).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CAPTURE_FIELD.getId())
            .inputItems(ACCELERATION_COIL)
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(FIELD_GENERATOR.get(UHV))
            .inputItems(EMITTER.get(UHV), 2)
            .inputItems(PRINTED_SMD_CAPACITOR, 8)
            .inputFluids(INDEX_MATCHING_GEL, 250)
            .outputItems(CAPTURE_FIELD)
            .duration(420).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(COLD_FOCUS.getId())
            .inputItems(COLLIMATING_LENS_BLOCK)
            .inputItems(NONLINEAR_CRYSTAL_BLOCK)
            .inputItems(PHASE_MATCHING_GRATING)
            .inputItems(MICROCHANNEL_COLD_PLATE, 2)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(COLD_FOCUS)
            .duration(480).EUt(VA[UHV]).save(provider);

        WELDER_RECIPES.recipeBuilder(HEAT_RADIATOR.getId())
            .inputItems(plate, HASTELLOY_E_20, 2)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 4)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputItems(MICROCHANNEL_COLD_PLATE)
            .inputFluids(Indium, L)
            .outputItems(HEAT_RADIATOR)
            .duration(270).EUt(VA[UV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(ION_COLLECTOR.getId())
            .inputItems(MLI_FOIL)
            .inputItems(foil, Platinum, 2)
            .inputItems(wireFine, Gold, 4)
            .inputItems(foil, POLYIMIDE, 2)
            .outputItems(ION_COLLECTOR)
            .duration(87).EUt(VA[ZPM]).save(provider);

        SPOOLING_RECIPES.recipeBuilder(FLUX_COIL.getId())
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(WIRE_QUAD.get(UIV))
            .inputItems(foil, MAGNETARIUM, 4)
            .inputFluids(MU_METAL, L)
            .outputItems(FLUX_COIL)
            .duration(330).EUt(VA[UHV]).save(provider);

        WELDER_RECIPES.recipeBuilder(SOLAR_LINING.getId())
            .inputItems(HULL_PLATE.get(UIV), 2)
            .inputItems(plate, TungstenCarbide)
            .inputItems(foil, TUNGSTEN_RHENIUM, 6)
            .inputItems(bolt, TungstenCarbide, 4)
            .inputFluids(HASTELLOY_E_20, L)
            .outputItems(SOLAR_LINING)
            .duration(210).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(HELIOSTAT.getId())
            .inputItems(HIGH_REFLECTIVITY_MIRROR)
            .inputItems(MOTOR.get(ZPM), 2)
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 2)
            .inputFluids(Indium, L / 2)
            .outputItems(HELIOSTAT)
            .duration(240).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(FURNACE_CORE.getId())
            .inputItems(SOLAR_LINING, 2)
            .inputItems(COLLIMATING_LENS_BLOCK)
            .inputItems(ring, Osmiridium, 4)
            .inputItems(COIL_HEATING.get(UIV), 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 8)
            .inputFluids(HASTELLOY_E_20, 2 * L)
            .outputItems(FURNACE_CORE)
            .duration(480).EUt(VA[UHV]).save(provider);

        WELDER_RECIPES.recipeBuilder(CORE_DRILL.getId())
            .inputItems(rodLong, IRIDIUM_ECLIPSE_STEEL, 4)
            .inputItems(PLATE.get(UIV), 4)
            .inputItems(plate, TungstenCarbide, 4)
            .inputItems(bolt, TungstenCarbide, 8)
            .inputFluids(HASTELLOY_E_20, 3 * L)
            .outputItems(CORE_DRILL)
            .duration(480).EUt(VA[UHV]).save(provider);

        WELDER_RECIPES.recipeBuilder(MAGMA_CONDUIT.getId())
            .inputItems(PIPE_NORMAL.get(UIV), 2)
            .inputItems(SOLAR_LINING)
            .inputItems(ring, HASTELLOY_E_20, 4)
            .inputItems(foil, TUNGSTEN_RHENIUM, 4)
            .inputFluids(HASTELLOY_E_20, 2 * L)
            .outputItems(MAGMA_CONDUIT)
            .duration(330).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ELECTROMAGNETIC_RAIL.getId())
            .inputItems(OUTPOST_GIRDER, 2)
            .inputItems(ACCELERATION_COIL, 2)
            .inputItems(rodLong, Iridium, 2)
            .inputItems(WIRE_QUAD.get(UIV), 2)
            .inputFluids(MU_METAL, 2 * L)
            .outputItems(ELECTROMAGNETIC_RAIL)
            .duration(420).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PULSE_CAPACITOR.getId())
            .inputItems(plate, PEEK, 2)
            .inputItems(foil, NiobiumTitanium, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 16)
            .inputItems(wireFine, MAGNETARIUM_STARWEAVE, 8)
            .inputFluids(SolderingAlloy, L)
            .outputItems(PULSE_CAPACITOR)
            .duration(300).EUt(VA[UV]).save(provider);
    }

    private static void ground(RecipeOutput provider) {
        // The launch pad and both rocket tiers must be obtainable before any off-world sample.
        ASSEMBLY_LINE_RECIPES.recipeBuilder(LAUNCH_COMPLEX_CREW.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_FLIGHT)
            .inputItems(ENGINE_BELL, 2)
            .inputItems(FRAME.get(UIV))
            .inputItems(PUMP.get(UEV), 2)
            .inputItems(SENSOR.get(UEV))
            .inputItems(ROBOT_ARM.get(UEV))
            .inputItems(CIRCUIT.get(UIV))
            .inputItems(FERROELECTRIC_MEMORY, 8)
            .inputItems(CABLE.get(UIV), 4)
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(HASTELLOY_E_20, 4 * L)
            .outputItems(LAUNCH_COMPLEX_CREW)
            .duration(1500).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(MAGNETO_OPTIC_MODULATOR.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_PHASE)
            .inputItems(MAGNETIC_CONTROL_HATCH)
            .inputItems(COIL_ELECTRIC.get(UIV), 2)
            .inputItems(COLD_FOCUS, 2)
            .inputItems(MAGNETIC_TUNNEL_JUNCTION_ARRAY, 8)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 8)
            .inputItems(FIELD_GENERATOR.get(UEV))
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .outputItems(MAGNETO_OPTIC_MODULATOR)
            .duration(1200).EUt(VA[UEV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(COHERENT_UPLINK.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_TRACKING)
            .inputItems(ENERGY_CONTROL_CASING_MK2, 2)
            .inputItems(PHASED_ARRAY, 16)
            .inputItems(EMITTER.get(UEV), 4)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 16)
            .inputItems(CIRCUIT.get(UIV), 2)
            .inputItems(WIRE_QUAD.get(UIV), 4)
            .inputFluids(NANOSILVER_PASTE, 2000)
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .outputItems(COHERENT_UPLINK)
            .duration(1800).EUt(VA[UEV]).save(provider);
        gate(provider, CELESTIAL_GATE, SOLAR_WIND_FOIL, 1, ACCELERATION_COIL, 1800);
        gate(provider, CELESTIAL_GATE_EUROPA, ICE_SPIRES, 4, FLUX_COIL, 2100);
        gate(provider, CELESTIAL_GATE_MERCURY, MANTLE_ORE, 4, SOLAR_LINING, 2100);
    }

    private static void station(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(STATION_CORE.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(ORBITAL_DOCKING_PORT, 2)
            .inputItems(OBSERVATION_CONSOLE_FLIGHT)
            .inputItems(ENERGY_CONTROL_CASING_MK2)
            .inputItems(CABLE.get(UIV), 4)
            .inputItems(SENSOR.get(UEV), 2)
            .inputItems(PUMP.get(UEV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputItems(FERROELECTRIC_MEMORY, 8)
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(FLUORORUBBER, 4 * L)
            .outputItems(STATION_CORE)
            .duration(1440).EUt(VA[UEV]).save(provider);
        junction(provider, TRUSS_NODE, 6, false);
        junction(provider, TRUSS_CROSSING, 4, false);
        junction(provider, ORBITAL_CORRIDOR, 2, false);

        ASSEMBLER_RECIPES.recipeBuilder(ORBITAL_RECEIVER.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_TRACKING)
            .inputItems(PHASED_ARRAY, 8)
            .inputItems(WIRE_QUAD.get(UIV), 2)
            .inputItems(COLD_FOCUS, 2)
            .inputItems(SENSOR.get(UEV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(ORBITAL_RECEIVER)
            .duration(810).EUt(VA[UEV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(INDUSTRIAL_HABITAT.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_PRESSURE)
            .inputItems(AIRLOCK_DOOR, 2)
            .inputItems(PUMP.get(UEV), 2)
            .inputItems(SENSOR.get(UEV))
            .inputItems(CIRCUIT.get(UEV), 2)
            .inputFluids(FLUORORUBBER, 4 * L)
            .outputItems(INDUSTRIAL_HABITAT)
            .duration(750).EUt(VA[UHV]).save(provider);

        // Keep capture equipment off the path to automated foil production. UIV motors consume the foil.
        ASSEMBLER_RECIPES.recipeBuilder(ORBITAL_CAPTURE_RING.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_FIELD)
            .inputItems(CAPTURE_FIELD, 4)
            .inputItems(COLD_FOCUS, 2)
            .inputItems(FIELD_GENERATOR.get(UEV))
            .inputItems(ROBOT_ARM.get(UIV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .outputItems(ORBITAL_CAPTURE_RING)
            .duration(1020).EUt(VA[UIV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(MICROGRAVITY_LAB.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_FIELD)
            .inputItems(CLEANROOM_LITHOGRAPHY_CASING, 4)
            .inputItems(PIEZO_FLEXURE_STAGE, 2)
            .inputItems(VOLTAGE_COIL.get(UIV), 4)
            .inputItems(COLD_FOCUS)
            .inputItems(SENSOR.get(UEV), 2)
            .inputItems(ROBOT_ARM.get(UEV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(INDEX_MATCHING_GEL, 500)
            .outputItems(MICROGRAVITY_LAB)
            .duration(1440).EUt(VA[UEV]).save(provider);

        // The landing pad supplies the first sample. The sail and lab automate subsequent batches.
        MICROGRAVITY_LAB_RECIPES.recipeBuilder(SOLAR_WIND_FOIL.getId())
            .inputItems(MLI_FOIL)
            .inputFluids(Helium3, 100)
            .outputItems(SOLAR_WIND_FOIL)
            .duration(600).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(SOLAR_WIND_SAIL.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_POWER)
            .inputItems(ION_COLLECTOR, 8)
            .inputItems(CABLE.get(UEV), 4)
            .inputItems(PUMP.get(UEV), 2)
            .inputItems(VOLTAGE_COIL.get(UEV), 2)
            .inputItems(CIRCUIT.get(UEV))
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(SOLAR_WIND_SAIL)
            .duration(600).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(RADIATOR_WING.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_HEAT)
            .inputItems(HEAT_RADIATOR, 4)
            .inputItems(PIPE_LARGE.get(UEV), 2)
            .inputItems(PUMP.get(UEV))
            .inputItems(MICROCHANNEL_COLD_PLATE, 4)
            .inputItems(CIRCUIT.get(UEV))
            .inputFluids(Indium, 2 * L)
            .outputItems(RADIATOR_WING)
            .duration(540).EUt(VA[UHV]).save(provider);
    }

    private static void outposts(RecipeOutput provider) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(OUTPOST_CORE.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OUTPOST_DOCKING_PORT, 2)
            .inputItems(OBSERVATION_CONSOLE_FLIGHT)
            .inputItems(ENERGY_CONTROL_CASING_MK2)
            .inputItems(CABLE_DOUBLE.get(UIV), 4)
            .inputItems(STORM_ARMOR, 4)
            .inputItems(SENSOR.get(UEV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputItems(FERROELECTRIC_MEMORY, 8)
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(IRIDIUM_ECLIPSE_STEEL, 4 * L)
            .outputItems(OUTPOST_CORE)
            .duration(1680).EUt(VA[UEV]).save(provider);
        junction(provider, OUTPOST_JUNCTION, 6, true);
        junction(provider, OUTPOST_CROSSING, 4, true);
        junction(provider, OUTPOST_CORRIDOR, 2, true);

        ASSEMBLER_RECIPES.recipeBuilder(SHIELDED_HABITAT.getId())
            .inputItems(INDUSTRIAL_HABITAT)
            .inputItems(STORM_ARMOR, 8)
            .inputItems(FRAME.get(UIV), 2)
            .inputItems(THERMAL_CERAMIC_CASING, 4)
            .inputItems(FIELD_GENERATOR.get(UEV))
            .inputItems(PUMP.get(UEV))
            .inputItems(CIRCUIT.get(UEV), 2)
            .inputFluids(FLUORORUBBER, 6 * L)
            .outputItems(SHIELDED_HABITAT)
            .duration(840).EUt(VA[UEV]).save(provider);

        // A UIV field generator needs both planets. Let each outpost start with its own local sample.
        ASSEMBLER_RECIPES.recipeBuilder(FLUX_RESERVOIR.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_FIELD)
            .inputItems(FLUX_COIL, 8)
            .inputItems(VOLTAGE_COIL.get(UIV), 8)
            .inputItems(MAGNETIC_CONTROL_HATCH)
            .inputItems(ICE_SPIRES, 4)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(SUB_KELVIN_COOLANT, 1000)
            .outputItems(FLUX_RESERVOIR)
            .duration(1020).EUt(VA[UIV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PLUME_LAUNCHER.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_FIELD)
            .inputItems(FLUX_COIL, 4)
            .inputItems(PUMP.get(UIV), 4)
            .inputItems(EMITTER.get(UIV), 2)
            .inputItems(ICE_SPIRES, 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(MU_METAL, 4 * L)
            .outputItems(PLUME_LAUNCHER)
            .duration(960).EUt(VA[UIV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(SOLAR_FURNACE.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_HEAT)
            .inputItems(FURNACE_CORE, 4)
            .inputItems(HELIOSTAT, 8)
            .inputItems(MANTLE_ORE, 4)
            .inputItems(SENSOR.get(UIV), 2)
            .inputItems(MOTOR.get(UIV), 4)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(IRIDIUM_ECLIPSE_STEEL, 8 * L)
            .outputItems(SOLAR_FURNACE)
            .duration(1800).EUt(VA[UIV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MANTLE_EXTRACTOR.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_DEPTH)
            .inputItems(CORE_DRILL, 4)
            .inputItems(PISTON.get(UIV), 2)
            .inputItems(MAGMA_CONDUIT, 4)
            .inputItems(MOTOR.get(UIV), 4)
            .inputItems(PUMP.get(UIV), 2)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(IRIDIUM_ECLIPSE_STEEL, 6 * L)
            .outputItems(MANTLE_EXTRACTOR)
            .duration(1080).EUt(VA[UIV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(MASS_DRIVER.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_POWER)
            .inputItems(ELECTROMAGNETIC_RAIL, 4)
            .inputItems(PULSE_CAPACITOR, 8)
            .inputItems(CONVEYOR.get(UIV), 2)
            .inputItems(ROBOT_ARM.get(UIV), 2)
            .inputItems(FIELD_GENERATOR.get(UEV), 2)
            .inputItems(MANTLE_ORE, 4)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(MU_METAL, 4 * L)
            .outputItems(MASS_DRIVER)
            .duration(1560).EUt(VA[UIV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(STELLAR_PUMP.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(OBSERVATION_CONSOLE_PHASE)
            .inputItems(FURNACE_CORE, 2)
            .inputItems(LASER_GAIN_ROD, 4)
            .inputItems(COIL_HEATING_DOUBLE.get(UIV), 4)
            .inputItems(EMITTER.get(UIV), 2)
            .inputItems(ACTIVE_PHOTONIC_CHIP, 8)
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(INDEX_MATCHING_GEL, 1000)
            .outputItems(STELLAR_PUMP)
            .duration(1200).EUt(VA[UIV]).save(provider);
    }

    private static void gate(
        RecipeOutput provider, MachineEntry<MultiblockMachineDefinition> gate,
        ItemLike sample, int samples, ItemLike stabilizer, int duration
    ) {
        ASSEMBLY_LINE_RECIPES.recipeBuilder(gate.getId())
            .inputItems(HULL.get(UIV))
            .inputItems(sample, samples)
            .inputItems(CAPTURE_FIELD, 2)
            .inputItems(stabilizer, 4)
            .inputItems(VOLTAGE_COIL.get(UIV), 2)
            .inputItems(FIELD_GENERATOR.get(UEV), 2)
            .inputItems(SENSOR.get(UEV))
            .inputItems(EMITTER.get(UEV))
            .inputItems(CIRCUIT.get(UIV))
            .inputFluids(NANOSILVER_PASTE, 1000)
            .inputFluids(SUB_KELVIN_COOLANT, gate == CELESTIAL_GATE ? 1000 : 2000)
            .outputItems(gate)
            .duration(duration).EUt(VA[UEV]).save(provider);
    }

    private static void junction(
        RecipeOutput provider, MachineEntry<MultiblockMachineDefinition> machine, int ports, boolean outpost
    ) {
        // Port counts alone do not distinguish these recipes in the GT lookup tree.
        ASSEMBLER_RECIPES.recipeBuilder(machine.getId())
            .circuitMeta(ports)
            .inputItems(outpost ? OUTPOST_DOCKING_PORT : ORBITAL_DOCKING_PORT, ports)
            .inputItems(outpost ? OUTPOST_GIRDER : ORBITAL_TRUSS, ports)
            .inputItems(OBSERVATION_CONSOLE)
            .inputItems(OPTICAL_FIBER_PIPE, ports)
            .inputItems(CABLE.get(outpost ? UIV : UEV), ports)
            .inputItems(CIRCUIT.get(ports == 2 ? UHV : UEV))
            .inputFluids(outpost ? HASTELLOY_E_20 : SolderingAlloy, ports * L / 2)
            .outputItems(machine)
            .duration((outpost ? 180 : 120) + ports * 60).EUt(VA[UHV]).save(provider);
    }
}
