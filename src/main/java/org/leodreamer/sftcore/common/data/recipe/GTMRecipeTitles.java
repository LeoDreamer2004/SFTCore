package org.leodreamer.sftcore.common.data.recipe;

import org.leodreamer.sftcore.SFTCore;
import org.leodreamer.sftcore.api.recipe.RecipeTitle;

import com.gregtechceu.gtceu.api.registry.registrate.entry.GTRecipeTypeEntry;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static com.gregtechceu.gtceu.common.data.GTRecipeTypes.*;
import static org.leodreamer.sftcore.api.recipe.RecipeTitle.Category.*;
import static org.leodreamer.sftcore.common.data.SFTItems.ORGANIC_SEMICONDUCTOR_WAFER;
import static org.leodreamer.sftcore.common.data.SFTMaterials.CAESIUM_CHLORIDE;
import static org.leodreamer.sftcore.common.data.SFTMaterials.RUBIDIUM_CHLORIDE;
import static org.leodreamer.sftcore.common.data.recipe.SFTRecipeTypes.*;

/** Localized titles indexed by the final recipe IDs of GTM and SFT recipes. */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public final class GTMRecipeTitles {

    public static final Map<String, String> LANG = new HashMap<>();
    private static final Map<ResourceLocation, RecipeTitle> TITLES = new HashMap<>();

    static {
        earlyIndustry();
        metallurgy();
        mineralExtraction();
        platinumGroup();
        rareEarths();
        functionalMaterials();
        naquadah();

        gases();
        industrialChemistry();
        petrochemistry();
        polymers();
        nuclearProcesses();

        boules();
        wafers();
        circuitBoards();
        circuits();
    }

    private GTMRecipeTitles() {}

    public static @Nullable RecipeTitle get(ResourceLocation id) {
        return TITLES.get(id);
    }

    private static RecipeTitle title(RecipeTitle.Category category, String id, String english) {
        String key = SFTCore.id(id).toLanguageKey("recipe_title");
        LANG.put(key, english);
        return new RecipeTitle(category, key);
    }

    private static void add(ResourceLocation typeId, RecipeTitle title, String... names) {
        for (String name : names) {
            TITLES.put(typeId.withSuffix("/" + name), title);
        }
    }

    private static void add(GTRecipeTypeEntry type, RecipeTitle title, String... names) {
        add(type.getId(), title, names);
    }

    private static void add(GTRecipeTypeEntry type, RecipeTitle.Category category, String id, String english) {
        add(type, title(category, id, english), id);
    }

    // SFT recipes running in GTM machines keep the SFT namespace.
    private static void addSft(GTRecipeTypeEntry type, RecipeTitle title, String... names) {
        add(SFTCore.id(type.getId().getPath()), title, names);
    }

    private static void addSft(GTRecipeTypeEntry type, RecipeTitle.Category category, String id, String english) {
        addSft(type, title(category, id, english), id);
    }

    private static void chemical(RecipeTitle title, String... names) {
        add(CHEMICAL_RECIPES, title, names);
        add(LARGE_CHEMICAL_RECIPES, title, names);
    }

    private static void chemical(String id, String english, String... names) {
        chemical(title(CHEMISTRY, id, english), names);
    }

    private static void electrolyze(MaterialRegistryEntry mineral, String id, String english) {
        add(ELECTROLYZER_RECIPES, title(CHEMISTRY, id, english), "decomposition_electrolyzing_" + mineral.getName());
    }

    private static void centrifuge(MaterialRegistryEntry mineral, String id, String english) {
        // GTM's centrifuge decomposition prefix already ends with an underscore before the material suffix.
        add(CENTRIFUGE_RECIPES, title(PROCESSING, id, english), "decomposition_centrifuging__" + mineral.getName());
    }

    private static void airProcessing(String gas, String grade) {
        String suffix = "_" + grade.toLowerCase(Locale.ROOT);

        var separation = title(PROCESSING, "air_separation" + suffix, "Atmospheric Separation " + grade);
        var liquefaction = title(PROCESSING, "liquefaction" + suffix, "Cryogenic Liquefaction " + grade);
        var cryogenic = title(PROCESSING, "cryogenic_separation" + suffix, "Cryogenic Air Separation " + grade);
        add(CENTRIFUGE_RECIPES, separation, gas + "_separation");
        add(VACUUM_RECIPES, liquefaction, "liquid_" + gas);
        add(DISTILLATION_RECIPES, cryogenic, "distill_liquid_" + gas);
    }

    private static void cut(RecipeTitle title, String... materials) {
        for (String material : materials) {
            String name = "cut_" + material;
            add(CUTTER_RECIPES, title, name, name + "_water", name + "_distilled_water");
        }
    }

    private static void engrave(RecipeTitle title, String wafer, String... chips) {
        for (String chip : chips) {
            add(LASER_ENGRAVER_RECIPES, title, "engrave_" + chip + "_" + wafer);
        }
    }

    private record CircuitSeries(String id, String name) {

        private RecipeTitle grade(String rank) {
            return title(CIRCUIT, id + "_" + rank.toLowerCase(Locale.ROOT), name + " " + rank);
        }

        private void assemble(String rank, String... recipes) {
            var title = grade(rank);
            for (String recipe : recipes) {
                add(CIRCUIT_ASSEMBLER_RECIPES, title, recipe, recipe + "_soldering_alloy");
            }
        }

        private void assembleSft(String rank, String recipe) {
            addSft(CIRCUIT_ASSEMBLER_RECIPES, grade(rank), recipe, recipe + "_soldering_alloy");
        }

        private void line(String rank, String recipe) {
            add(ASSEMBLY_LINE_RECIPES, grade(rank), recipe);
        }

        private void lineSft(String rank, String... recipes) {
            addSft(ASSEMBLY_LINE_RECIPES, grade(rank), recipes);
        }

        private void fabrication(String rank, String circuit) {
            var title = grade(rank);
            addSft(ASSEMBLY_LINE_RECIPES, title, circuit);
            add(PRECISION_CIRCUIT_FABRICATION_RECIPES, title, circuit + "_master");
        }
    }

    private static void earlyIndustry() {
        add(WHALE_CULTIVATION_RECIPES, PROCESSING, "deepseek_doll", "Precision Assembly of Large Aquatic Organisms");

        var wood = title(HEATING, "wood_distillation", "Wood Pyrolysis");
        var coal = title(HEATING, "coal_distillation", "Coal Carbonization");
        add(COKE_OVEN_RECIPES, wood, "log_to_charcoal");
        add(COKE_OVEN_RECIPES, coal, "coal_to_coke", "coal_to_coke_block");
        add(
            PYROLYSE_RECIPES, wood,
            "log_to_charcoal_byproducts", "log_to_wood_tar", "log_to_wood_tar_nitrogen", "log_to_wood_gas",
            "log_to_wood_gas_nitrogen", "log_to_wood_vinegar", "log_to_wood_vinegar_nitrogen",
            "log_to_creosote", "log_to_creosote_nitrogen", "log_to_heavy_oil", "log_to_coal_gas"
        );
        add(
            PYROLYSE_RECIPES, coal,
            "coal_to_coke_creosote", "coal_to_coke_creosote_nitrogen", "coal_block_to_coke_creosote",
            "coal_block_to_coke_creosote_nitrogen", "coal_to_coal_gas", "coal_block_to_coal_gas",
            "coal_to_coal_tar"
        );
    }

    private static void metallurgy() {
        var carburization = title(HEATING, "carburization", "Carburization");
        for (String fuel : List.of("coal", "charcoal", "coke")) {
            for (String form : List.of("gem", "dust", "block")) {
                String name = "steel_from_" + fuel + "_" + form;
                add(PRIMITIVE_BLAST_FURNACE_RECIPES, carburization, name, name + "_wrought");
            }
        }
        add(BLAST_RECIPES, title(HEATING, "steel", "Oxygen Steelmaking"), "steel_from_iron", "steel_from_wrought_iron");
        add(BLAST_RECIPES, title(HEATING, "rutile", "Iron and Titanium Separation"), "rutile_from_ilmenite");
        chemical("chlorination", "Fluidized Bed Chlorination", "titanium_tetrachloride");
        add(BLAST_RECIPES, title(HEATING, "kroll", "Kroll Process"), "titanium_from_tetrachloride");
        add(
            ELECTROLYZER_RECIPES, title(CHEMISTRY, "tungsten", "Tungsten by Acid Leaching"),
            "tungstic_acid_electrolysis"
        );
        chemical(
            "indium_recovery", "Rudimentary Indium Extraction",
            "indium_concentrate_separation", "indium_concentrate_separation_4x"
        );
    }

    private static void mineralExtraction() {
        var aluminium = title(HEATING, "gem_aluminium", "Aluminium from Gemstones");
        for (var gem : List.of(Ruby, Sapphire, GreenSapphire)) {
            String base = "aluminium_from_" + gem.getName();
            add(BLAST_RECIPES, aluminium, base + "_dust", base + "_gem");
        }
        add(ELECTROLYZER_RECIPES, CHEMISTRY, "bauxite_electrolysis", "Bauxite Electrolysis");
        add(
            LARGE_CHEMICAL_RECIPES, title(CHEMISTRY, "wet_aluminium", "Aluminium Hydrometallurgy"),
            "bauxite_sludge_from_slurry"
        );
        add(ELECTROLYZER_RECIPES, title(CHEMISTRY, "phosphorus", "Phosphorus from Apatite"), "apatite_electrolysis");
        add(CENTRIFUGE_RECIPES, title(PROCESSING, "gallium", "Gallium from Red Mud"), "bauxite_sludge_centrifuge");
        chemical("iodine", "Iodine from Seaweed", "iodine");

        electrolyze(Ruby, "ruby_chromium", "Chromium from Rubies");
        electrolyze(Chromite, "chromite", "Chromite Metallurgy");
        electrolyze(SiliconDioxide, "silicon", "Industrial Silicon Production");
        electrolyze(Pyrolusite, "manganese", "Manganese from Pyrolusite");
        electrolyze(Magnesite, "magnesium", "Magnesium from Magnesite");
        electrolyze(Spodumene, "lithium", "Lithium from Spodumene");
        electrolyze(Emerald, "beryllium", "Beryllium from Beryl");
        electrolyze(Pollucite, "caesium", "Caesium from Pollucite");
        electrolyze(RUBIDIUM_CHLORIDE, "rubidium_electrolysis", "Electrolytic Rubidium Recovery");
        electrolyze(CAESIUM_CHLORIDE, "caesium_electrolysis", "Electrolytic Caesium Recovery");
        electrolyze(Borax, "boron", "Boron from Borax");
        electrolyze(Pyrochlore, "niobium", "Niobium from Pyrochlore");
        electrolyze(Tantalite, "tantalum", "Tantalum from Tantalite");
        centrifuge(Realgar, "realgar", "Realgar Decomposition");
        centrifuge(Cinnabar, "mercury", "Mercury from Cinnabar");
        centrifuge(Stibnite, "antimony", "Antimony from Stibnite");
        centrifuge(VanadiumMagnetite, "vanadium", "Vanadium and Iron Separation");

        addSft(CENTRIFUGE_RECIPES, CHEMISTRY, "zirconium_hafnium_extraction", "Zirconium Extraction");
        addSft(LARGE_CHEMICAL_RECIPES, CHEMISTRY, "hafnium_reduction", "Magnesium Reduction of Hafnium");
        add(CHEMICAL_PLANT_RECIPES, CHEMISTRY, "zirconium_hafnium_separation", "Crown Ether Extraction");
        add(CLEAVAGE_RECIPES, CHEMISTRY, "rhenium_recovery", "Rhenium from Flue Gas");
        addSft(LARGE_CHEMICAL_RECIPES, CHEMISTRY, "germanium_reduction", "Germanium by Hydrogen Reduction");
        addSft(LARGE_CHEMICAL_RECIPES, CHEMISTRY, "selenium_precipitation", "Reductive Selenium Precipitation");
        addSft(ELECTROLYZER_RECIPES, CHEMISTRY, "tellurium_electrowinning", "Tellurium Electrowinning");
    }

    private static void platinumGroup() {
        add(CENTRIFUGE_RECIPES, title(CHEMISTRY, "platinum_leaching", "Aqua Regia Leaching"), "pgs_separation");
        add(ELECTROLYZER_RECIPES, title(CHEMISTRY, "platinum", "Platinum Electrorefining"), "raw_platinum_separation");
        chemical("palladium", "Crude Palladium Refining", "raw_palladium_separation");
        add(
            ELECTROLYZER_RECIPES, title(CHEMISTRY, "rhodium", "Electrolytic Rhodium Recovery"),
            "rhodium_sulfate_separation"
        );
        chemical("ruthenium", "Carbothermic Ruthenium Recovery", "ruthenium_tetroxide_separation");
        chemical("osmium", "Osmium by Hydrogen Reduction", "osmium_tetroxide_separation");
        chemical("iridium", "Iridium by Hydrogen Reduction", "iridium_chloride_separation");
    }

    private static void rareEarths() {
        add(
            MIXER_RECIPES, title(CHEMISTRY, "rare_earth_leaching", "Rare Earth Acid Leaching"),
            "rare_earth_sludge_mixture_from_pure_rare_earth"
        );
        add(
            ELECTROMAGNETIC_SEPARATOR_RECIPES, title(PROCESSING, "light_rare_earths", "Light Rare Earth Separation"),
            "sift_light_rare_earth_sludge"
        );
        add(
            ELECTROMAGNETIC_SEPARATOR_RECIPES, title(PROCESSING, "heavy_rare_earths", "Heavy Rare Earth Separation"),
            "sift_heavy_rare_earth_sludge"
        );
        add(
            ELECTROMAGNETIC_SEPARATOR_RECIPES,
            title(PROCESSING, "rare_earth_magnetics", "Rare Earth Magnetic Separation"),
            "separate_monazite_pure_dust_to_dust", "separate_bastnasite_pure_dust_to_dust"
        );

        addSft(
            CENTRIFUGE_RECIPES, title(CHEMISTRY, "lanthanum_neodymium", "La–Nd Separation"),
            "lanthanum_neodymium_separation"
        );
        addSft(
            CENTRIFUGE_RECIPES, title(CHEMISTRY, "samarium_yttrium", "Sm–Y Separation"), "samarium_yttrium_separation"
        );
        add(SUBSTITUTION_RECIPES, CHEMISTRY, "neodymium_stripping", "Neodymium Stripping");
        add(SUBSTITUTION_RECIPES, CHEMISTRY, "samarium_stripping", "Samarium Stripping");
        addSft(BLAST_RECIPES, HEATING, "scandium_reduction", "Calciothermic Scandium Recovery");
        addSft(BLAST_RECIPES, HEATING, "gadolinium_reduction", "Calciothermic Gadolinium Recovery");
        addSft(
            DISTILLATION_RECIPES, title(CHEMISTRY, "rare_earth_extractant", "Extractant Regeneration"),
            "rare_earth_extractant_regeneration"
        );
        addSft(LARGE_CHEMICAL_RECIPES, title(CHEMISTRY, "nd_yag", "Nd:YAG Coprecipitation"), "nd_yag_feedstock");
    }

    private static void functionalMaterials() {
        addSft(BLAST_RECIPES, HEATING, "aluminium_scandium_nitride", "AlScN Synthesis");
        addSft(BLAST_RECIPES, HEATING, "gadolinium_gallium_garnet", "GGG Synthesis");
        add(LASER_ZONE_REFINER_RECIPES, HEATING, "magnetarium_crystal_growth", "Magnetarium Crystal Growth");
        add(ELECTRIC_IMPLOSION_RECIPES, PROCESSING, "cubic_boron_nitride", "Cubic Boron Nitride Crystallization");
    }

    private static void naquadah() {
        chemical("superacid", "Superacid Synthesis", "fluoroantimonic_acid");
        add(
            BLAST_RECIPES, title(HEATING, "enriched_naquadah", "Enriched Naquadah Smelting"),
            "enriched_naquadah_sulfate_separation"
        );
        add(BLAST_RECIPES, title(HEATING, "naquadria", "Naquadria Smelting"), "naquadria_sulfate_separation");
        add(BLAST_RECIPES, title(HEATING, "trinium", "Zinc Reduction of Trinium"), "trinium_sulfide_separation");
    }

    private static void gases() {
        airProcessing("air", "I");
        airProcessing("nether_air", "II");
        airProcessing("ender_air", "III");
        add(EXTRACTOR_RECIPES, title(PROCESSING, "helium", "Helium from Rare Earths"), "monazite_extraction");
        add(
            LARGE_CHEMICAL_RECIPES, title(CHEMISTRY, "radon", "Radon from Uranium and Plutonium"),
            "radon_from_uranium_238"
        );
        add(VACUUM_RECIPES, PROCESSING, "liquid_helium", "Ultra-Low Temperature Refrigeration");
    }

    private static void industrialChemistry() {
        chemical("ammonia", "Industrial Ammonia Synthesis", "ammonia_from_elements");
        add(LARGE_CHEMICAL_RECIPES, title(CHEMISTRY, "methane_ammonia", "Ammonia from Methane"), "ammonia_shortcut");
        add(LARGE_CHEMICAL_RECIPES, title(CHEMISTRY, "ostwald", "Ostwald Process"), "nitric_acid_from_ammonia");
        chemical("contact_process", "Contact Process", "sulfur_trioxide");
        add(ELECTROLYZER_RECIPES, title(CHEMISTRY, "chlor_alkali", "Chloralkali Process"), "salt_water_electrolysis");
        chemical("solvay", "Solvay Process", "sodium_bicarbonate_from_salt");
        chemical("ammonia_recovery", "Solvay Ammonia Recovery", "calcium_chloride_from_quicklime");
        chemical("phosphoric_acid", "Wet Process Phosphoric Acid", "phosphoric_acid_from_apatite");
        chemical("methanol", "Methanol from Syngas", "methanol_from_monoxide");
        chemical("carbonylation", "Methanol Carbonylation", "acetic_acid_from_methanol");
        chemical("hydroformylation", "Hydroformylation", "butraldehyde");
        add(CYCLIZATION_RECIPES, CHEMISTRY, "crown_ether", "Macrocycle Templating");
    }

    private static void petrochemistry() {
        add(
            DISTILLATION_RECIPES, title(CHEMISTRY, "oil_distillation", "Atmospheric Distillation"),
            "distill_oil", "distill_light_oil", "distill_heavy_oil", "distill_raw_oil"
        );
        add(
            DESULFURIZE_RECIPES, title(CHEMISTRY, "adsorptive_desulfurization", "Adsorptive Desulfurization"),
            "heavy_fuel", "light_fuel", "naphtha", "gas"
        );
        chemical(
            "hydrodesulfurization", "Hydrodesulfurization", "desulfurize_heavy_fuel", "desulfurize_light_fuel",
            "desulfurize_naphtha", "desulfurize_refinery_gas", "desulfurize_natural_gas"
        );

        var steamCracking = title(CHEMISTRY, "steam_cracking", "Steam Cracking for Olefins");
        var hydrocracking = title(CHEMISTRY, "hydrocracking", "Heavy Oil Upgrading");
        for (String degree : List.of("lightly", "severely")) {
            String steam = degree + "_steam_crack_naphtha";
            String hydro = degree + "_hydro_crack_heavy_fuel";
            add(CRACKING_RECIPES, steamCracking, steam);
            add(CRACKING_RECIPES, hydrocracking, hydro);
            chemical(steamCracking, steam);
            chemical(hydrocracking, hydro);
        }
        chemical("ethanol_dehydration", "Ethanol Dehydration", "ethylene_from_ethanol");

        var transesterification = title(CHEMISTRY, "transesterification", "Transesterification");
        for (String oil : List.of("seed_oil", "fish_oil")) {
            for (String alcohol : List.of("methanol", "ethanol")) {
                String name = "glycerol_from_" + oil + "_" + alcohol;
                chemical(transesterification, name);
                add(LARGE_CHEMICAL_RECIPES, transesterification, name + "_9");
            }
        }

        var cumene = title(CHEMISTRY, "cumene", "Cumene Process");
        chemical(cumene, "phenol_from_cumene");
        add(LARGE_CHEMICAL_RECIPES, cumene, "phenol_acetone_shortcut");

        var blending = title(CHEMISTRY, "blending", "Distillate Blending");
        add(MIXER_RECIPES, blending, "diesel");
        add(LARGE_CHEMICAL_RECIPES, blending, "diesel_shortcut");

        var upgrading = title(CHEMISTRY, "fuel_upgrading", "Fuel Upgrading");
        add(MIXER_RECIPES, upgrading, "cetane_diesel_from_biodiesel", "cetane_diesel_from_diesel");
        add(
            LARGE_CHEMICAL_RECIPES, upgrading, "cetane_diesel_from_bio_diesel_shortcut",
            "cetane_diesel_from_diesel_shortcut"
        );
    }

    private static void polymers() {
        chemical("vulcanization", "Rubber Vulcanization", "rubber", "styrene_butadiene_rubber");
        var polyethylene = title(CHEMISTRY, "ethylene_polymerization", "Ethylene Polymerization");
        var pvc = title(CHEMISTRY, "vinyl_chloride", "Vinyl Chloride Radical Polymerization");
        var ptfe = title(CHEMISTRY, "fluoropolymer", "Fluoropolymer Synthesis");
        var emulsion = title(CHEMISTRY, "emulsion", "Emulsion Copolymerization");
        var zieglerNatta = title(CHEMISTRY, "ziegler_natta", "Ziegler-Natta Polymerization");
        for (String gas : List.of("air", "oxygen")) {
            chemical(polyethylene, "polyethylene_from_" + gas);
            chemical(pvc, "polyvinyl_chloride_from_" + gas);
            chemical(ptfe, "ptfe_from_" + gas);
            chemical(emulsion, "raw_sbr_from_" + gas);
            add(LARGE_CHEMICAL_RECIPES, zieglerNatta, "polyethylene_from_tetrachloride_" + gas);
            add(LARGE_CHEMICAL_RECIPES, pvc, "polyvinyl_chloride_from_tetrachloride_" + gas);
            add(LARGE_CHEMICAL_RECIPES, ptfe, "ptfe_from_tetrachloride_" + gas);
        }

        var epoxy = title(CHEMISTRY, "epoxy", "Epoxy Polycondensation");
        chemical(epoxy, "epoxy_from_bisphenol_a");
        add(LARGE_CHEMICAL_RECIPES, epoxy, "epoxy_shortcut");
        chemical("beckmann", "Beckmann Rearrangement", "caprolactam");
        add(BLAST_RECIPES, title(HEATING, "nylon", "Nylon 6 Ring Opening"), "polycaprolactam");
        chemical("pbi", "Aromatic Heterocycle Polymerization", "polybenzimidazole");
        add(CHEMICAL_PLANT_RECIPES, CHEMISTRY, "integrated_polyimide", "One-Pot Imidization");
    }

    private static void nuclearProcesses() {
        chemical("uranium_fluorination", "Uranium Ore Fluorination", "uranium_hexafluoride");
        add(
            CENTRIFUGE_RECIPES, title(PROCESSING, "uranium_plutonium", "Uranium and Plutonium Separation"),
            "uranium_238_separation"
        );
        add(
            CENTRIFUGE_RECIPES, title(PROCESSING, "plutonium_isotopes", "Plutonium Isotope Separation"),
            "plutonium_239_separation"
        );

        add(
            FUSION_RECIPES, title(HEATING, "dt_fusion", "Deuterium-Tritium Fusion"),
            "deuterium_and_tritium_to_helium_plasma"
        );
        add(
            FUSION_RECIPES, title(HEATING, "europium", "Europium Transmutation"),
            "neodymium_and_hydrogen_to_europium_plasma"
        );
        add(
            FUSION_RECIPES, title(HEATING, "americium", "Americium Transmutation"),
            "lutenium_and_chromium_to_americium_plasma", "plutonium_241_and_hydrogen_gas_to_americium_plasma"
        );
        add(
            FUSION_RECIPES, title(HEATING, "darmstadtium", "Superheavy Element Synthesis"),
            "arsenic_and_ruthenium_to_darmstadtium_plasma"
        );
        add(
            FUSION_RECIPES, title(HEATING, "neutronium", "Degenerate Matter Condensation"),
            "americium_and_naquadria_to_neutronium_plasma"
        );
    }

    private static void boules() {
        var silicon = title(CIRCUIT, "silicon_boule", "Silicon Crystal Growth");
        var phosphorus = title(CIRCUIT, "phosphorus_boule", "N-Type Semiconductor Doping");
        var naquadah = title(CIRCUIT, "naquadah_boule", "Superheavy Element Doping");
        var neutronium = title(CIRCUIT, "neutronium_boule", "Neutronium Doping");

        add(BLAST_RECIPES, silicon, "silicon_boule");
        add(BLAST_RECIPES, phosphorus, "phosphorus_boule");
        add(SEMICONDUCTOR_BLAST_RECIPES, silicon, "semiconductor/boule");
        add(SEMICONDUCTOR_BLAST_RECIPES, phosphorus, "semiconductor/phosphorus_boule");
        add(SEMICONDUCTOR_BLAST_RECIPES, naquadah, "semiconductor/naquadah_boule");
        add(SEMICONDUCTOR_BLAST_RECIPES, neutronium, "semiconductor/neutronium_boule");
    }

    private static void wafers() {
        add(
            LASER_DIRECT_WRITER_RECIPES, title(CIRCUIT, "photonic_direct", "Maskless Direct Writing"), "photonic_wafer"
        );
        add(PROJECTION_STEPPER_RECIPES, title(CIRCUIT, "photonic_projection", "Mask Projection"), "photonic_wafer");
        add(WAFER_FABRICATION_RECIPES, CIRCUIT, "active_photonic_chip", "Photonic Wafer Dicing");

        cut(
            title(CIRCUIT, "slicing", "Boule Slicing"), "silicon_boule", "phosphorus_boule", "naquadah_boule",
            "neutronium_boule"
        );
        cut(
            title(CIRCUIT, "dicing", "Wafer Dicing"), "hasoc", "asoc", "soc", "ssoc", "ram", "qbit_cpu", "ulpic",
            "lpic", "pic", "hpic", "uhpic", "nor", "nand", "cpu", "ilc", "nano_cpu"
        );

        var lithography = title(CIRCUIT, "lithography", "Wafer Lithography");
        for (String wafer : List.of("silicon", "phosphorus", "naquadah", "neutronium")) {
            engrave(lithography, wafer, "ilc", "ram", "cpu", "ulpic", "lpic", "ssoc");
        }
        for (String wafer : List.of("phosphorus", "naquadah", "neutronium")) {
            engrave(lithography, wafer, "nand", "nor", "pic", "soc");
        }
        engrave(lithography, "naquadah", "asoc");
        engrave(lithography, "neutronium", "asoc", "hasoc");
        chemical(title(CIRCUIT, "power_wafer", "Power Wafer Enhancement"), "hpic_wafer", "uhpic_wafer");
        chemical(title(CIRCUIT, "nano_wafer", "Nanoscale Wafer Integration"), "nano_cpu_wafer");
        chemical(title(CIRCUIT, "qubit", "Qubit Engineering"), "qbit_cpu_wafer_quantum_eye", "qbit_cpu_wafer_radon");
        add(
            AUTOCLAVE_RECIPES, title(CIRCUIT, "crystal_growth", "Seed Crystal Growth"),
            "raw_crystal_chip_emerald", "raw_crystal_chip_olivine", "raw_crystal_chip_from_part_europium",
            "raw_crystal_chip_from_part_mutagen", "raw_crystal_chip_from_part_bacterial_sludge"
        );
        add(
            BLAST_RECIPES, title(CIRCUIT, "crystal_imprint", "Crystal Imprinting"),
            "engraved_crystal_chip_from_emerald", "engraved_crystal_chip_from_olivine"
        );
        add(
            LASER_ENGRAVER_RECIPES, title(CIRCUIT, "crystal_logic", "Crystal Logic Lithography"),
            "crystal_cpu", "crystal_soc"
        );

        var coating = title(CIRCUIT, "organic_wafer_coating", "Organic Semiconductor Coating");
        String organicWafer = ORGANIC_SEMICONDUCTOR_WAFER.getId().getPath();
        addSft(CHEMICAL_RECIPES, coating, organicWafer);
        addSft(LARGE_CHEMICAL_RECIPES, coating, organicWafer);
        add(ROLL_TO_ROLL_RECIPES, coating, organicWafer);
    }

    private static void circuitBoards() {
        var lamination = title(CIRCUIT, "board_lamination", "Copper Clad Lamination");
        add(ASSEMBLER_RECIPES, lamination, "basic_circuit_board");
        add(ASSEMBLER_RECIPES, CIRCUIT, "phenolic_board", "Phenolic Board Pressing");
        chemical(
            lamination, "plastic_board_polyethylene", "plastic_board_pvc", "plastic_board_ptfe",
            "plastic_board_pbi", "fiber_board"
        );
        chemical(title(CIRCUIT, "foil_lamination", "Gold Clad Lamination"), "epoxy_board");
        chemical(title(CIRCUIT, "multilayer_board", "Multilayer Lamination"), "multilayer_fiber_board");

        var etching = title(CIRCUIT, "etching", "Chemical Etching");
        for (String grade : List.of("good", "plastic", "advanced", "extreme", "elite", "wetware")) {
            chemical(etching, grade + "_circuit_board_iron3", grade + "_circuit_board_persulfate");
        }
        add(CIRCUIT_ASSEMBLER_RECIPES, CIRCUIT, "wetware_board", "Bioelectronic Interface");
        add(CIRCUIT_ASSEMBLER_RECIPES, CIRCUIT, "neuro_processor", "Neural Integration");
    }

    private static void circuits() {
        var electronic = new CircuitSeries("electronic", "Discrete Integration");
        electronic.assemble("I", "electronic_circuit_lv");
        electronic.assemble("II", "electronic_circuit_mv");

        var integrated = new CircuitSeries("integrated", "Logic Integration");
        integrated.assemble("I", "integrated_circuit_lv");
        integrated.assemble("II", "integrated_circuit_mv");
        integrated.assemble("III", "integrated_circuit_hv");

        var nand = new CircuitSeries("nand", "NAND Integration");
        nand.assemble("Ia", "nand_chip_ulv_good_board");
        nand.assemble("Ib", "nand_chip_ulv_plastic_board");

        var microprocessor = new CircuitSeries("microprocessor", "Microprocessor Integration");
        microprocessor.assemble("Ia", "microprocessor_lv");
        microprocessor.assemble("Ib", "microprocessor_lv_soc");

        // SoCs increase yield (Ib). Faster SMD variants keep the original grade.
        var processor = new CircuitSeries("processor", "Microscale Integration");
        processor.assemble("Ia", "processor_mv");
        processor.assemble("Ib", "processor_mv_soc");
        processor.assemble("II", "processor_assembly_hv");
        processor.assemble("III", "workstation_ev");
        processor.assemble("IV", "mainframe_iv", "mainframe_iv_asmd");

        var nano = new CircuitSeries("nano", "Nanoscale Integration");
        nano.assemble("Ia", "nano_processor_hv", "nano_processor_hv_asmd");
        nano.assembleSft("Ia", "nano_processor_hv_psmd");
        nano.assemble("Ib", "nano_processor_hv_soc");
        nano.assemble("II", "nano_processor_assembly_ev", "nano_processor_assembly_ev_asmd");
        nano.assembleSft("II", "nano_processor_assembly_ev_psmd");
        nano.assemble("III", "nano_computer_iv", "nano_computer_iv_asmd");
        nano.assembleSft("III", "nano_computer_iv_psmd");
        nano.assemble("IV", "nano_mainframe_luv", "nano_mainframe_luv_asmd");
        nano.assembleSft("IV", "nano_mainframe_luv_psmd");

        var quantum = new CircuitSeries("quantum", "Quantum Integration");
        quantum.assemble("Ia", "quantum_processor_ev", "quantum_processor_ev_asmd");
        quantum.assembleSft("Ia", "quantum_processor_ev_psmd");
        quantum.assemble("Ib", "quantum_processor_ev_soc");
        quantum.assemble("II", "quantum_assembly_iv", "quantum_assembly_iv_asmd");
        quantum.assembleSft("II", "quantum_assembly_iv_psmd");
        quantum.assemble("III", "quantum_computer_luv", "quantum_computer_luv_asmd");
        quantum.assembleSft("III", "quantum_computer_luv_psmd");
        quantum.assemble("IV", "quantum_mainframe_zpm", "quantum_mainframe_zpm_asmd");
        quantum.assembleSft("IV", "quantum_mainframe_zpm_psmd");

        var crystal = new CircuitSeries("crystal", "Crystal Integration");
        crystal.assemble("Ia", "crystal_processor_iv");
        crystal.assembleSft("Ia", "crystal_processor_iv_psmd");
        crystal.assemble("Ib", "crystal_processor_iv_soc");
        crystal.assemble("II", "crystal_assembly_luv");
        crystal.assembleSft("II", "crystal_assembly_luv_psmd");
        crystal.assemble("III", "crystal_computer_zpm");
        crystal.line("IV", "crystal_mainframe_uv");
        crystal.lineSft("IV", "crystal_mainframe_uv_psmd");

        var wetware = new CircuitSeries("wetware", "Artificial Neural Network");
        wetware.assemble("Ia", "wetware_processor_luv");
        wetware.assembleSft("Ia", "wetware_processor_luv_psmd");
        wetware.assemble("Ib", "wetware_processor_luv_soc");
        wetware.assemble("II", "wetware_processor_assembly_zpm");
        wetware.assembleSft("II", "wetware_processor_assembly_zpm_psmd");
        wetware.line("III", "wetware_super_computer_uv");
        wetware.lineSft("III", "wetware_super_computer_uv_psmd");
        wetware.line("IV", "wetware_mainframe_uhv");
        wetware.lineSft("IV", "wetware_mainframe_uhv_psmd");

        var molecular = new CircuitSeries("molecular", "Molecular Condensation");
        molecular.assembleSft("Ia", "molecular_processor_zpm");
        add(ROLL_TO_ROLL_RECIPES, molecular.grade("Ib"), "molecular_processor_zpm_array");
        molecular.lineSft("II", "molecular_processor_assembly_uv");
        molecular.lineSft("III", "molecular_supercomputer_uhv");
        molecular.lineSft("IV", "molecular_mainframe_uev", "molecular_mainframe_uev_photonic");

        var spintronic = new CircuitSeries("spintronic", "Spin Coherence");
        addSft(CIRCUIT_ASSEMBLER_RECIPES, spintronic.grade("Ia"), "spintronic_processor_uv");
        add(ROLL_TO_ROLL_RECIPES, spintronic.grade("Ib"), "spintronic_processor_uv_array");
        spintronic.fabrication("II", "spintronic_processor_assembly");
        spintronic.fabrication("III", "spintronic_supercomputer");
        spintronic.fabrication("IV", "spintronic_mainframe");
    }
}
