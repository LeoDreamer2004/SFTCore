package org.leodreamer.sftcore.common.data.recipe.machine;

import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.tag.TagPrefix.*;
import static com.gregtechceu.gtceu.common.data.GTBlocks.SUPERCONDUCTING_COIL;
import static com.gregtechceu.gtceu.common.data.GTItems.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.HULL;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.common.data.SFTBlocks.*;
import static org.leodreamer.sftcore.common.data.SFTItems.*;
import static org.leodreamer.sftcore.common.data.SFTMaterials.*;
import static org.leodreamer.sftcore.common.data.machine.misc.SFTMagneticMachines.*;

public final class MagneticConstructionRecipes {

    private MagneticConstructionRecipes() {}

    public static void init(RecipeOutput provider) {
        cryogenics(provider);
        magnets(provider);
        shielding(provider);
        fieldControls(provider);
        instrumentation(provider);
        controllers(provider);
    }

    private static void cryogenics(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(CRYOGENIC_CHAMBER_CASING.getId())
            .inputItems(CRYOGENIC_INSULATION_CASING)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 4)
            .inputItems(plate, MU_METAL, 2)
            .inputItems(ring, HASTELLOY_E_20, 2)
            .inputItems(foil, Aluminium, 16)
            .inputItems(bolt, Molybdenum, 8)
            .inputFluids(FLUORORUBBER, L)
            .outputItems(CRYOGENIC_CHAMBER_CASING)
            .duration(340).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(PARAMAGNETIC_SALT_CORE.getId())
            .inputItems(frameGt, HASTELLOY_E_20)
            .inputItems(dust, GADOLINIUM_CHLORIDE, 4)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET)
            .inputItems(foil, Copper, 16)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(Helium.getFluid(FluidStorageKeys.LIQUID, 500))
            .outputItems(PARAMAGNETIC_SALT_CORE)
            .duration(440).EUt(VA[UV]).save(provider);
    }

    private static void magnets(RecipeOutput provider) {
        // Each moving plate has a 16-block rim and a 3x3 active face.
        ASSEMBLER_RECIPES.recipeBuilder(SUPERCONDUCTING_POLE_CASING.getId())
            .inputItems(SUPERCONDUCTING_MAGNET)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 4)
            .inputItems(pipeTinyFluid, NiobiumTitanium, 4)
            .inputItems(rodLong, TungstenSteel, 2)
            .inputItems(springSmall, NiobiumTitanium, 4)
            .inputItems(foil, MU_METAL, 4)
            .inputFluids(HASTELLOY_E_20, L)
            .outputItems(SUPERCONDUCTING_POLE_CASING)
            .duration(480).EUt(VA[UV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(MAGNETIC_POLE_FACE.getId())
            .inputItems(frameGt, MU_METAL)
            .inputItems(rodLong, SamariumMagnetic, 2)
            .inputItems(plate, GADOLINIUM_GALLIUM_GARNET)
            .inputItems(foil, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(plate, HASTELLOY_E_20)
            .outputItems(MAGNETIC_POLE_FACE)
            .duration(320).EUt(VA[ZPM]).save(provider);

        SPOOLING_RECIPES.recipeBuilder(LEVITATION_COIL_CASING.getId())
            .inputItems(VOLTAGE_COIL_UEV)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 4)
            .inputItems(foil, MAGNETARIUM, 4)
            .inputFluids(MU_METAL, L)
            .outputItems(LEVITATION_COIL_CASING)
            .duration(600).EUt(VA[UHV]).save(provider);

        WELDER_RECIPES.recipeBuilder(LEVITATION_WINDOW_GLASS.getId())
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(ring, HASTELLOY_E_20, 4)
            .inputItems(plate, ZIRCONIA, 2)
            .inputItems(foil, TUNGSTEN_RHENIUM, 4)
            .inputFluids(Indium, L / 2)
            .outputItems(LEVITATION_WINDOW_GLASS)
            .duration(380).EUt(VA[LuV]).save(provider);
    }

    private static void shielding(RecipeOutput provider) {
        // One charge of B4C jackets two frames. These panels cover the entire floor and roof.
        BLAST_RECIPES.recipeBuilder(BORON_CARBIDE_CASING.getId())
            .inputItems(frameGt, TungstenSteel, 2)
            .inputItems(dust, Boron, 4)
            .inputItems(dust, Carbon)
            .inputFluids(Argon, 250)
            .outputItems(BORON_CARBIDE_CASING, 2)
            .blastFurnaceTemp(7200)
            .duration(480).EUt(VA[IV]).save(provider);

        // A reflector and a double plate are split across a pair of shielding panels.
        WELDER_RECIPES.recipeBuilder(ACCELERATOR_PROTECTION_CASING.getId())
            .inputItems(frameGt, TungstenSteel, 2)
            .inputItems(NEUTRON_REFLECTOR)
            .inputItems(plateDouble, NaquadahAlloy)
            .inputItems(plate, ZIRCONIA, 4)
            .inputFluids(Lead, 4 * L)
            .outputItems(ACCELERATOR_PROTECTION_CASING, 2)
            .duration(540).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MU_METAL_SHIELDING_CASING.getId())
            .inputItems(frameGt, MU_METAL)
            .inputItems(plateDouble, Aluminium, 2)
            .inputItems(foil, MU_METAL, 8)
            .inputItems(foil, POLYIMIDE, 4)
            .inputItems(bolt, TungstenSteel, 8)
            .inputFluids(PEEK, L)
            .outputItems(MU_METAL_SHIELDING_CASING)
            .duration(320).EUt(VA[LuV]).save(provider);

        FORMING_PRESS_RECIPES.recipeBuilder(ELECTROMAGNETIC_SHIELDING_GLASS.getId())
            .inputItems(CHEMICAL_GRADE_GLASS)
            .inputItems(frameGt, MU_METAL)
            .inputItems(foil, MU_METAL, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputItems(foil, POLYIMIDE, 2)
            .outputItems(ELECTROMAGNETIC_SHIELDING_GLASS)
            .duration(260).EUt(VA[IV]).save(provider);
    }

    private static void fieldControls(RecipeOutput provider) {
        SPOOLING_RECIPES.recipeBuilder(MAGNETIC_CONSTRAINT_COIL_UV.getId())
            .inputItems(SUPERCONDUCTING_MAGNET)
            .inputItems(wireGtDouble, EnrichedNaquadahTriniumEuropiumDuranide, 4)
            .inputItems(foil, MU_METAL, 4)
            .inputFluids(HASTELLOY_E_20, L)
            .outputItems(MAGNETIC_CONSTRAINT_COIL_UV)
            .duration(360).EUt(VA[ZPM]).save(provider);

        // Rewind the first hall's GT coils with the cuprate made in its gradient field.
        SPOOLING_RECIPES.recipeBuilder(MAGNETIC_CONSTRAINT_COIL_UHV.getId())
            .inputItems(SUPERCONDUCTING_COIL)
            .inputItems(wireGtDouble, RutheniumTriniumAmericiumNeutronate, 4)
            .inputItems(foil, MU_METAL, 4)
            .inputFluids(ASTERIUM_GADOLINIUM_CUPRATE, L / 4)
            .outputItems(MAGNETIC_CONSTRAINT_COIL_UHV)
            .duration(510).EUt(VA[UV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ENERGY_CONTROL_CASING_MK1.getId())
            .inputItems(MAGTECH_CASING)
            .inputItems(VOLTAGE_COIL_UHV, 2)
            .inputItems(SENSOR_UHV)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(foil, MU_METAL, 8)
            .inputItems(springSmall, STARWEAVE, 4)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(ENERGY_CONTROL_CASING_MK1)
            .duration(420).EUt(VA[UV]).save(provider);

        ASSEMBLY_LINE_RECIPES.recipeBuilder(ENERGY_CONTROL_CASING_MK2.getId())
            .inputItems(ENERGY_CONTROL_CASING_MK1)
            .inputItems(VOLTAGE_COIL_UEV, 2)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM)
            .inputItems(CustomTags.UEV_CIRCUITS)
            .inputItems(PRINTED_SMD_INDUCTOR, 8)
            .inputItems(PRINTED_SMD_CAPACITOR, 8)
            .inputItems(wireFine, MAGNETARIUM, 16)
            .inputItems(springSmall, SCANDIUM_STARWEAVE, 4)
            .inputItems(screw, HASTELLOY_E_20, 8)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 2)
            .inputFluids(SolderingAlloy, 4 * L)
            .inputFluids(DIELECTRIC_INK, L)
            .inputFluids(SILVER_ZIRCONIUM_COPPER, L)
            .outputItems(ENERGY_CONTROL_CASING_MK2)
            .duration(720).EUt(VA[UHV]).save(provider);
    }

    private static void instrumentation(RecipeOutput provider) {
        CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(FIELD_DISPLAY_BLOCK.getId())
            .inputItems(COVER_SCREEN)
            .inputItems(OPTICAL_QUARTZ_GLASS)
            .inputItems(CustomTags.ZPM_CIRCUITS)
            .inputItems(PRINTED_SMD_DIODE, 8)
            .inputItems(foil, MU_METAL, 4)
            .inputItems(wireFine, SILVER_ZIRCONIUM_COPPER, 8)
            .inputFluids(SolderingAlloy, L)
            .outputItems(FIELD_DISPLAY_BLOCK)
            .duration(360).EUt(VA[LuV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(GAUSSMETER.getId())
            .inputItems(SENSOR_UHV)
            .inputItems(COVER_SCREEN)
            .inputItems(FLEXIBLE_PRINTED_CIRCUIT_BOARD)
            .inputItems(PRINTED_SMD_TRANSISTOR, 4)
            .inputItems(foil, MU_METAL, 4)
            .inputItems(wireFine, STARWEAVE, 16)
            .inputFluids(SolderingAlloy, L)
            .outputItems(GAUSSMETER)
            .duration(180).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ADR_STROKE_SIGNAL_HATCH.getId())
            .inputItems(CRYOGENIC_CHAMBER_CASING)
            .inputItems(SENSOR_UHV)
            .inputItems(CustomTags.UHV_CIRCUITS)
            .inputItems(PRINTED_SMD_TRANSISTOR, 8)
            .inputItems(Items.REDSTONE, 16)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(ADR_STROKE_SIGNAL_HATCH)
            .duration(240).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(MAGNETIC_CONTROL_HATCH.getId())
            .inputItems(HULL[UEV])
            .inputItems(SUPERCONDUCTING_POLE_CASING)
            .inputItems(GAUSSMETER)
            .inputItems(VOLTAGE_COIL_UEV, 2)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 4 * L)
            .outputItems(MAGNETIC_CONTROL_HATCH)
            .duration(360).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(OPTICAL_PASSTHROUGH_HATCH.getId())
            .inputItems(HULL[UEV])
            .inputItems(OPTICAL_FIBER_PIPE, 2)
            .inputItems(OPTICAL_QUARTZ_GLASS, 2)
            .inputItems(IRIS_DIAPHRAGM, 2)
            .inputItems(foil, MU_METAL, 16)
            .inputFluids(SolderingAlloy, 2 * L)
            .outputItems(OPTICAL_PASSTHROUGH_HATCH)
            .duration(240).EUt(VA[UHV]).save(provider);
    }

    private static void controllers(RecipeOutput provider) {
        ASSEMBLER_RECIPES.recipeBuilder(SUPERCONDUCTING_MAGNETIC_HALL.getId())
            .inputItems(MAGNETIC_CONTROL_HATCH)
            .inputItems(POWER_TRANSMISSION_CASING, 4)
            .inputItems(VOLTAGE_COIL_UEV, 4)
            .inputItems(COUNTERFLOW_HEAT_EXCHANGER, 2)
            .inputItems(ELECTRIC_PUMP_UEV)
            .inputItems(CustomTags.UEV_CIRCUITS, 2)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 8 * L)
            .outputItems(SUPERCONDUCTING_MAGNETIC_HALL)
            .duration(900).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(ADIABATIC_DEMAGNETIZATION_REFRIGERATOR.getId())
            .inputItems(CRYOGENIC_CHAMBER_CASING, 3)
            .inputItems(COUNTERFLOW_HEAT_EXCHANGER, 2)
            .inputItems(ELECTRIC_PUMP_UEV)
            .inputItems(ELECTRIC_PISTON_UEV)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 8 * L)
            .outputItems(ADIABATIC_DEMAGNETIZATION_REFRIGERATOR)
            .duration(600).EUt(VA[UHV]).save(provider);

        ASSEMBLER_RECIPES.recipeBuilder(CONTAINERLESS_LEVITATION_SMELTER.getId())
            .inputItems(TUNGSTEN_ALLOY_IMPACT_RESISTANT_CASING, 4)
            .inputItems(LEVITATION_COIL_CASING, 4)
            .inputItems(gem, HIGH_PURITY_MAGNETARIUM, 2)
            .inputItems(EMITTER_UEV)
            .inputItems(CustomTags.UHV_CIRCUITS, 2)
            .inputItems(cableGtSingle, SCANDIUM_STARWEAVE, 4)
            .inputFluids(SolderingAlloy, 8 * L)
            .outputItems(CONTAINERLESS_LEVITATION_SMELTER)
            .duration(600).EUt(VA[UHV]).save(provider);
    }
}
