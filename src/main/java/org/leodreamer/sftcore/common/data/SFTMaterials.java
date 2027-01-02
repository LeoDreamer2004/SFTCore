package org.leodreamer.sftcore.common.data;

import org.leodreamer.sftcore.SFTCore;

import com.gregtechceu.gtceu.api.data.chemical.Element;
import com.gregtechceu.gtceu.api.data.chemical.material.MaterialBuilder;
import com.gregtechceu.gtceu.api.data.chemical.material.event.PostMaterialEvent;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.BlastProperty.GasTier;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

import javax.annotation.ParametersAreNonnullByDefault;

import static com.gregtechceu.gtceu.api.GTValues.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;
import static org.leodreamer.sftcore.SFTCore.REGISTRATE;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
@EventBusSubscriber(modid = SFTCore.MOD_ID)
public final class SFTMaterials {

    // Use the animated liquid texture and inherit solid parts from GT's dull icon set.
    private static final Holder<MaterialIconSet> MOLECULE = REGISTRATE.materialIconSet("molecule");

    public static final MaterialRegistryEntry PHENYLENEDIAMINE = molecule(
        "phenylenediamine", "p-Phenylenediamine", 0xCB8A82, "C6H8N2"
    );
    public static final MaterialRegistryEntry HYDROQUINONE = molecule(
        "hydroquinone", "Hydroquinone", 0x86D0B8, "C6H6O2"
    );
    public static final MaterialRegistryEntry DIPHENYL_SULFONE = molecule(
        "diphenyl_sulfone", "Diphenyl Sulfone", 0xC0ACDC, "C12H10O2S"
    );
    public static final MaterialRegistryEntry CHLOROBENZOYL_CHLORIDE = molecule(
        "chlorobenzoyl_chloride", "4-Chlorobenzoyl Chloride", 0x76B38D, "C7H4Cl2O"
    );
    public static final MaterialRegistryEntry DICHLOROBENZOPHENONE = molecule(
        "dichlorobenzophenone", "4,4'-Dichlorobenzophenone", 0x83B947, "C13H8Cl2O"
    );
    public static final MaterialRegistryEntry PEEK_SUSPENSION = liquid(
        "peek_suspension", "PEEK Suspension", 0x9A765A, null
    );
    public static final MaterialRegistryEntry WET_DIPHENYL_SULFONE = liquid(
        "wet_diphenyl_sulfone", "Wet Diphenyl Sulfone", 0x81729E, null
    );
    public static final MaterialRegistryEntry HYDROQUINONE_MONOACETATE = molecule(
        "hydroquinone_monoacetate", "Hydroquinone Monoacetate", 0xE8D486, "C8H8O3"
    );
    public static final MaterialRegistryEntry DURENE = molecule(
        "durene", "Durene", 0xE0AB76, "C10H14"
    );
    public static final MaterialRegistryEntry PYROMELLITIC_ACID = molecule(
        "pyromellitic_acid", "Pyromellitic Acid", 0xD5A79F, "C10H6O8"
    );
    public static final MaterialRegistryEntry PYROMELLITIC_DIANHYDRIDE = molecule(
        "pyromellitic_dianhydride", "Pyromellitic Dianhydride", 0xF0D5B2, "C10H2O6"
    );
    public static final MaterialRegistryEntry IMIDIZATION_CONDENSATE = liquid(
        "imidization_condensate", "Imidization Condensate", 0xB76846, null
    );
    public static final MaterialRegistryEntry TEREPHTHALALDEHYDE = molecule(
        "terephthalaldehyde", "Terephthalaldehyde", 0xF7E58D, "C8H6O2"
    );
    public static final MaterialRegistryEntry TEREPHTHALOYL_CHLORIDE = molecule(
        "terephthaloyl_chloride", "Terephthaloyl Chloride", 0xDABE42, "C8H4Cl2O2"
    );
    public static final MaterialRegistryEntry POLYAMIC_ACID = molecule(
        "polyamic_acid", "Polyamic Acid", 0xED9F43, "(C16H10N2O6)n"
    );
    public static final MaterialRegistryEntry CHLORODIFLUOROETHANE = molecule(
        "chlorodifluoroethane", "1-Chloro-1,1-difluoroethane", 0x7AABC9, "C2H3ClF2"
    );
    public static final MaterialRegistryEntry VINYLIDENE_FLUORIDE = molecule(
        "vinylidene_fluoride", "Vinylidene Fluoride", 0xA9EEF9, "C2H2F2"
    );
    public static final MaterialRegistryEntry TRIFLUOROETHYLENE_CUT = liquid(
        "trifluoroethylene_cut", "Crude Trifluoroethylene", 0x69A1AE, null
    );
    public static final MaterialRegistryEntry TRIFLUOROETHYLENE = molecule(
        "trifluoroethylene", "Trifluoroethylene", 0x72C9DF, "C2HF3"
    );
    public static final MaterialRegistryEntry FLUOROOLEFIN_CUT = liquid(
        "fluoroolefin_cut", "Fluoroolefin Cracking Fraction", 0x667793, null
    );
    public static final MaterialRegistryEntry HEXAFLUOROPROPYLENE = molecule(
        "hexafluoropropylene", "Hexafluoropropylene", 0x8CA0FC, "C3F6"
    );
    public static final MaterialRegistryEntry HEXAFLUOROPROPYLENE_OXIDE = molecule(
        "hexafluoropropylene_oxide", "Hexafluoropropylene Oxide", 0xBCADF4, "C3F6O"
    );
    public static final MaterialRegistryEntry THIOPHENE = molecule(
        "thiophene", "Thiophene", 0xB88DDC, "C4H4S"
    );
    public static final MaterialRegistryEntry ETHYLENEDIOXYTHIOPHENE = molecule(
        "ethylenedioxythiophene", "3,4-Ethylenedioxythiophene", 0x6562CB, "C6H6O2S"
    );
    public static final MaterialRegistryEntry HEXYLTHIOPHENE = molecule(
        "hexylthiophene", "3-Hexylthiophene", 0xD07352, "C10H16S"
    );
    public static final MaterialRegistryEntry DICHLOROHEXYLTHIOPHENE = molecule(
        "dichlorohexylthiophene", "2,5-Dichloro-3-hexylthiophene", 0xA39230, "C10H14Cl2S"
    );
    public static final MaterialRegistryEntry ETHYLENE_GLYCOL = molecule(
        "ethylene_glycol", "Ethylene Glycol", 0x8DBB74, "C2H6O2"
    );

    public static final MaterialRegistryEntry POLYIMIDE = REGISTRATE.material(
        "polyimide", builder -> builder.lang("Polyimide").polymer().liquid().color(0xEC6B23)
            .flags(GENERATE_FINE_WIRE, GENERATE_RING)
            .components(Carbon, 16, Hydrogen, 6, Nitrogen, 2, Oxygen, 4)
            .formula("(C16H6N2O4)n")
    );
    public static final MaterialRegistryEntry PEEK = REGISTRATE.material(
        "peek", builder -> builder.lang("Polyether Ether Ketone").polymer().liquid().color(0xB3996D)
            .flags(GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD, GENERATE_FRAME)
            .components(Carbon, 19, Hydrogen, 12, Oxygen, 3)
            .formula("(C19H12O3)n")
    );
    public static final MaterialRegistryEntry ARAMID = molecule(
        "aramid", "Aramid", 0xF5CF31, "(C14H10N2O2)n"
    );

    public static final MaterialRegistryEntry FLUORORUBBER = REGISTRATE.material(
        "fluororubber", builder -> builder.lang("Fluororubber").polymer().liquid().iconSet(MOLECULE)
            .color(0x428989).flags(GENERATE_RING, GENERATE_FOIL)
            .formula("(C2H2F2)m(C3F6)n")
    );
    public static final MaterialRegistryEntry PFPE = molecule(
        "pfpe", "Perfluoropolyether", 0x4FB3E5, "(C3F6O)n"
    );
    public static final MaterialRegistryEntry FERROELECTRIC_POLYMER = molecule(
        "ferroelectric_polymer", "Ferroelectric Copolymer", 0xF66EAB, "(C2H2F2)m(C2HF3)n"
    );
    public static final MaterialRegistryEntry P3HT = molecule(
        "p3ht", "Poly(3-hexylthiophene)", 0x8D3758, "(C10H14S)n"
    );
    public static final MaterialRegistryEntry PEDOT_PSS = molecule(
        "pedot_pss", "PEDOT:PSS Dispersion", 0x282F65, null
    );

    public static final MaterialRegistryEntry CONDUCTIVE_INK = liquid(
        "conductive_ink", "Conductive Polymer Ink", 0x4B5D95, null
    );
    public static final MaterialRegistryEntry SEMICONDUCTOR_INK = liquid(
        "semiconductor_ink", "Organic Semiconductor Ink", 0xB14370, null
    );
    public static final MaterialRegistryEntry DICHLOROMETHANE = molecule(
        "dichloromethane", "Dichloromethane", 0xBCDFB4, "CH2Cl2"
    );
    public static final MaterialRegistryEntry MALONONITRILE = molecule(
        "malononitrile", "Malononitrile", 0x93ADCD, "C3H2N2"
    );
    public static final MaterialRegistryEntry FLUORANIL = molecule(
        "fluoranil", "Fluoranil", 0xE9C940, "C6F4O2"
    );
    public static final MaterialRegistryEntry F4TCNQ = molecule(
        "f4tcnq", "F4TCNQ", 0xE78A38, "C12F4N4"
    );
    public static final MaterialRegistryEntry DOPED_SEMICONDUCTOR_INK = liquid(
        "doped_semiconductor_ink", "P-Doped Semiconductor Ink", 0x309E90, null
    );
    public static final MaterialRegistryEntry GERMANOSILICATE_SOL = liquid(
        "germanosilicate_sol", "Germanosilicate Sol", 0xE691BA, null
    );
    public static final MaterialRegistryEntry DIELECTRIC_INK = liquid(
        "dielectric_ink", "Dielectric Ink", 0xDBC5F9, null
    );
    public static final MaterialRegistryEntry PHOTORESIST_RESIN = liquid(
        "photoresist_resin", "Photoresist Resin", 0xD49A54, null
    );
    public static final MaterialRegistryEntry PHOTORESIST = liquid(
        "photoresist", "Photoresist", 0xBF4335, null
    );
    public static final MaterialRegistryEntry ELECTRONIC_GRADE_SOLVENT = molecule(
        "electronic_grade_solvent", "Electronic-Grade Solvent", 0xD8F7E4, "C3H6O"
    );
    public static final MaterialRegistryEntry ACETYLACETONE = molecule(
        "acetylacetone", "Acetylacetone", 0xF0D590, "C5H8O2"
    );
    public static final MaterialRegistryEntry MAGNESIUM_ACETYLACETONATE = liquid(
        "magnesium_acetylacetonate", "Magnesium Acetylacetonate Solution", 0xADCCF4, "Mg(C5H7O2)2"
    );
    public static final MaterialRegistryEntry MAGNETARIUM_ACETYLACETONATE = liquid(
        "magnetarium_acetylacetonate", "Magnetarium Acetylacetonate Solution", 0x37C2AF, "Mgt(C5H7O2)2"
    );
    public static final MaterialRegistryEntry SPIN_POLARIZED_INK = liquid(
        "spin_polarized_ink", "Spin-Polarized Ink", 0x653D9F, null
    );
    public static final MaterialRegistryEntry MAGNETARIUM_PHOTORESIST = liquid(
        "magnetarium_photoresist", "Magnetarium-Doped Photoresist", 0xD24D93, null
    );
    public static final MaterialRegistryEntry DIMETHYLDIETHOXYSILANE = molecule(
        "dimethyldiethoxysilane", "Dimethyldiethoxysilane", 0x98E1ED, "(CH3)2Si(OC2H5)2"
    );
    public static final MaterialRegistryEntry SILOXANE_SOL = liquid(
        "siloxane_sol", "Siloxane Sol", 0x8DABE5, null
    );
    public static final MaterialRegistryEntry SPIN_ON_GLASS = liquid(
        "spin_on_glass", "Spin-On Glass", 0xE5E6FC, null
    );
    public static final MaterialRegistryEntry INDEX_MATCHING_GEL = liquid(
        "index_matching_gel", "Index-Matching Gel", 0x67DDE2, null
    );
    public static final MaterialRegistryEntry ANISOTROPIC_CONDUCTIVE_ADHESIVE = liquid(
        "anisotropic_conductive_adhesive", "Anisotropic Conductive Adhesive", 0xBF8237, null
    );
    public static final MaterialRegistryEntry NANOSILVER_PASTE = liquid(
        "nanosilver_paste", "Nanosilver Sintering Paste", 0xACB6C4, null
    );
    public static final MaterialRegistryEntry DIAMOND_THERMAL_PASTE = liquid(
        "diamond_thermal_paste", "Diamond Thermal Paste", 0x488EAD, null
    );
    public static final MaterialRegistryEntry CROWN_ETHER = molecule(
        "crown_ether", "18-Crown-6", 0x38DACB, "C12H24O6"
    );

    public static final MaterialRegistryEntry ZIRCONIA = REGISTRATE.material(
        "zirconia", builder -> builder.lang("Zirconia Ceramic").dust().color(0xE9E6DC)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION)
            .components(Zirconium, 1, Oxygen, 2)
    );
    public static final MaterialRegistryEntry ZIRCONIUM_HAFNIUM_LIQUOR = liquid(
        "zirconium_hafnium_liquor", "Zirconium-Hafnium Leachate", 0x7DADBE, "(Zr,Hf)Cl4(aq)"
    );
    public static final MaterialRegistryEntry HAFNIUM_EXTRACT = molecule(
        "hafnium_extract", "Hafnium-Rich Extract", 0x479E9F, null
    );
    public static final MaterialRegistryEntry RHENIUM_RICH_FLUE_GAS = REGISTRATE.material(
        "rhenium_rich_flue_gas", builder -> builder.lang("Rhenium-Rich Flue Gas")
            .gas().color(0xBF985A).formula("Re2O7·(SO2)x")
    );
    public static final MaterialRegistryEntry GERMANIUM_TETRACHLORIDE = molecule(
        "germanium_tetrachloride", "Germanium Tetrachloride", 0xBABFED, "GeCl4"
    );
    public static final MaterialRegistryEntry SPENT_EXTRACTANT = liquid(
        "spent_extractant", "Spent Extractant", 0x755039, null
    );

    public static final MaterialRegistryEntry TRIETHYL_PHOSPHATE = liquid(
        "triethyl_phosphate", "Triethyl Phosphate", 0xE4DAA5, "C6H15O4P"
    );
    public static final MaterialRegistryEntry BLENDED_EXTRACTANT = molecule(
        "blended_extractant", "Blended Extractant", 0x87CCC1, null
    );
    public static final MaterialRegistryEntry ACTIVATED_EXTRACTANT = molecule(
        "activated_extractant", "Activated Extractant", 0x67F7CD, null
    );
    public static final MaterialRegistryEntry SPENT_RARE_EARTH_EXTRACTANT = liquid(
        "spent_rare_earth_extractant", "Spent Rare Earth Extractant", 0x756757, null
    );
    public static final MaterialRegistryEntry OPTICAL_CERIA = REGISTRATE.material(
        "optical_ceria", builder -> builder.lang("Optical-Grade Ceria").dust().color(0xFBE3A2).formula("CeO2")
    );
    public static final MaterialRegistryEntry LANTHANUM_NEODYMIUM_LEACHATE = liquid(
        "lanthanum_neodymium_leachate", "Lanthanum-Neodymium Leachate", 0xBC98C9, null
    );
    public static final MaterialRegistryEntry LANTHANUM_RAFFINATE = liquid(
        "lanthanum_raffinate", "Lanthanum-Rich Raffinate", 0xBCD5F5, null
    );
    public static final MaterialRegistryEntry NEODYMIUM_EXTRACT = molecule(
        "neodymium_extract", "Neodymium-Loaded Organic Phase", 0x9564C8, null
    );
    public static final MaterialRegistryEntry LANTHANUM_WAVEGUIDE_SOL = liquid(
        "lanthanum_waveguide_sol", "Lanthanum Waveguide Sol", 0x87BDF8, null
    );
    public static final MaterialRegistryEntry NEODYMIUM_DOPANT = liquid(
        "neodymium_dopant", "Neodymium Dopant Solution", 0xC494FF, null
    );
    public static final MaterialRegistryEntry PHOTOSENSITIVE_CADMIUM_SULFIDE = REGISTRATE.material(
        "photosensitive_cadmium_sulfide", builder -> builder.lang("Photosensitive Cadmium Sulfide")
            .dust().color(0xF6BA31).formula("CdS")
    );
    public static final MaterialRegistryEntry SAMARIUM_YTTRIUM_LEACHATE = liquid(
        "samarium_yttrium_leachate", "Samarium-Yttrium Leachate", 0xBDA16B, null
    );
    public static final MaterialRegistryEntry YTTRIUM_RAFFINATE = liquid(
        "yttrium_raffinate", "Yttrium-Rich Raffinate", 0xB0EBCE, null
    );
    public static final MaterialRegistryEntry SAMARIUM_EXTRACT = molecule(
        "samarium_extract", "Samarium-Loaded Organic Phase", 0xDB854B, null
    );
    public static final MaterialRegistryEntry SAMARIUM_SENSITIZER = liquid(
        "samarium_sensitizer", "Samarium Sensitizer Solution", 0xFFD582, null
    );
    public static final MaterialRegistryEntry CERIA_SLURRY = liquid(
        "ceria_slurry", "Ceria Polishing Slurry", 0xE2C68F, null
    );
    public static final MaterialRegistryEntry PHOTOSENSITIVE_INK = liquid(
        "photosensitive_ink", "Photosensitive Ink", 0xB65536, null
    );

    public static final MaterialRegistryEntry SCANDIUM_LEACHATE = liquid(
        "scandium_leachate", "Scandium Leachate", 0xBE9D99, null
    );
    public static final MaterialRegistryEntry SCANDIUM_EXTRACT = molecule(
        "scandium_extract", "Scandium-Loaded Organic Phase", 0x8BAFCD, null
    );
    public static final MaterialRegistryEntry SCANDIUM_HYDROXIDE = REGISTRATE.material(
        "scandium_hydroxide", builder -> builder.lang("Scandium Hydroxide").dust().color(0xEAE7DA)
            .flags(DISABLE_DECOMPOSITION)
            .components(Scandium, 1, Oxygen, 3, Hydrogen, 3).formula("Sc(OH)3")
    );
    public static final MaterialRegistryEntry SCANDIUM_OXIDE = REGISTRATE.material(
        "scandium_oxide", builder -> builder.lang("Scandium Oxide").dust().color(0xD6D4EF)
            .flags(DISABLE_DECOMPOSITION)
            .components(Scandium, 2, Oxygen, 3)
    );
    public static final MaterialRegistryEntry ALUMINIUM_SCANDIUM_NITRIDE = REGISTRATE.material(
        "aluminium_scandium_nitride", builder -> builder.lang("Aluminium Scandium Nitride").dust().color(0x8CC4EE)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION)
            .components(Aluminium, 3, Scandium, 1, Nitrogen, 4)
    );
    public static final MaterialRegistryEntry ALUMINIUM_SCANDIUM = alloy(
        "aluminium_scandium", 9000, UV, 480, builder -> builder.lang("Aluminium-Scandium Alloy")
            .color(0xB5DADB).secondaryColor(0x5978A7).iconSet(SHINY)
            .components(Aluminium, 15, Scandium, 1)
            .flags(GENERATE_FRAME, GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD)
    );

    public static final MaterialRegistryEntry BLISTER_COPPER = REGISTRATE.material(
        "blister_copper", builder -> builder.lang("Blister Copper").dust().iconSet(ROUGH)
            .color(0xCB7451).secondaryColor(0x603741)
    );
    public static final MaterialRegistryEntry ANODE_SLIME = REGISTRATE.material(
        "anode_slime", builder -> builder.lang("Anode Slime").dust().iconSet(FINE)
            .color(0x75585C).secondaryColor(0x493951)
    );
    public static final MaterialRegistryEntry SELENIUM_DIOXIDE = REGISTRATE.material(
        "selenium_dioxide", builder -> builder.lang("Selenium Dioxide").gas().color(0xE4D8A1).formula("SeO2")
    );
    public static final MaterialRegistryEntry SELENOUS_ACID = liquid(
        "selenous_acid", "Selenous Acid", 0xDAB178, "H2SeO3"
    );
    public static final MaterialRegistryEntry TELLURIUM_DIOXIDE = REGISTRATE.material(
        "tellurium_dioxide", builder -> builder.lang("Tellurium Dioxide").dust().color(0xDFE4C4)
            .flags(DISABLE_DECOMPOSITION).components(Tellurium, 1, Oxygen, 2)
    );
    public static final MaterialRegistryEntry SODIUM_TELLURITE_SOLUTION = liquid(
        "sodium_tellurite_solution", "Sodium Tellurite Solution", 0x8EC99C, "Na2TeO3(aq)"
    );
    public static final MaterialRegistryEntry ZINC_SELENIDE = REGISTRATE.material(
        "zinc_selenide", builder -> builder.lang("Zinc Selenide").dust().iconSet(SHINY)
            .color(0xFFB23C).secondaryColor(0xAD4C18)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION).components(Zinc, 1, Selenium, 1)
    );
    public static final MaterialRegistryEntry GERMANIUM_ANTIMONY_TELLURIUM = alloy(
        "germanium_antimony_tellurium", 10800, UV, 1800, builder -> builder.lang("Germanium-Antimony-Tellurium")
            .color(0x9098BC).secondaryColor(0x5F365F).iconSet(SHINY)
            .components(Germanium, 2, Antimony, 2, Tellurium, 5)
            .flags(GENERATE_FOIL)
    );
    public static final MaterialRegistryEntry BISMUTH_TELLURIDE = alloy(
        "bismuth_telluride", 9700, UV, 1200, builder -> builder.lang("Bismuth Telluride")
            .color(0x7EA4BE).secondaryColor(0x33365C).iconSet(METALLIC)
            .components(Bismuth, 2, Tellurium, 3)
            .flags(GENERATE_FOIL)
    );

    public static final MaterialRegistryEntry ALKALI_CHLORIDE_BRINE = liquid(
        "alkali_chloride_brine", "Mixed Alkali Chloride Brine", 0x98B8BA, null
    );
    public static final MaterialRegistryEntry RUBIDIUM_CAESIUM_BRINE = liquid(
        "rubidium_caesium_brine", "Rubidium-Caesium Brine", 0xD19297, null
    );
    public static final MaterialRegistryEntry RUBIDIUM_CHLORIDE = REGISTRATE.material(
        "rubidium_chloride", builder -> builder.lang("Rubidium Chloride").dust().color(0xF3CEC7)
            .components(Rubidium, 1, Chlorine, 1)
    );
    public static final MaterialRegistryEntry CAESIUM_CHLORIDE = REGISTRATE.material(
        "caesium_chloride", builder -> builder.lang("Caesium Chloride").dust().color(0xF5E1B8)
            .components(Caesium, 1, Chlorine, 1)
    );

    public static final MaterialRegistryEntry GADOLINIUM_CHLORIDE_SOLUTION = liquid(
        "gadolinium_chloride_solution", "Gadolinium Chloride Solution", 0xC5B8E5, "GdCl3(aq)"
    );
    public static final MaterialRegistryEntry GADOLINIUM_CHLORIDE = REGISTRATE.material(
        "gadolinium_chloride", builder -> builder.lang("Gadolinium Chloride").dust().color(0xE1DEF6)
            .flags(DISABLE_DECOMPOSITION)
            .components(Gadolinium, 1, Chlorine, 3)
    );
    public static final MaterialRegistryEntry GADOLINIUM_GALLIUM_GARNET = REGISTRATE.material(
        "gadolinium_gallium_garnet", builder -> builder.lang("Gadolinium Gallium Garnet").dust()
            .color(0xC5EEFC).secondaryColor(0x695C95).iconSet(SHINY)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION)
            .components(Gadolinium, 3, Gallium, 5, Oxygen, 12)
    );
    // GT fluid temperatures are positive whole kelvins. Use the coldest representable value.
    public static final MaterialRegistryEntry SUB_KELVIN_COOLANT = REGISTRATE.material(
        "sub_kelvin_coolant", builder -> builder.lang("Sub-Kelvin Coolant").liquid(1)
            .iconSet(FLUID).color(0x8ED8FF).formula("He")
    );
    // The copper-bearing grade uses circuit 4. Circuit 3 would also accept the nickel and iron as Invar.
    public static final MaterialRegistryEntry MU_METAL = alloy(
        "mu_metal", 10800, UHV, 1200, builder -> builder.lang("Mu-Metal")
            .color(0xADAFC9).secondaryColor(0x3D465C).iconSet(METALLIC)
            .components(Nickel, 15, Iron, 3, Copper, 1, Molybdenum, 1)
            .flags(GENERATE_FOIL, GENERATE_FRAME)
    );

    public static final MaterialRegistryEntry BARIUM_CARBONATE = REGISTRATE.material(
        "barium_carbonate", builder -> builder.lang("Barium Carbonate").dust().color(0xF4F0CB)
            .flags(DISABLE_DECOMPOSITION).components(Barium, 1, Carbon, 1, Oxygen, 3)
    );
    public static final MaterialRegistryEntry BARIUM_CUPRATE = REGISTRATE.material(
        "barium_cuprate", builder -> builder.lang("Barium Cuprate").dust().color(0x46556B)
            .flags(DISABLE_DECOMPOSITION).components(Barium, 1, Copper, 1, Oxygen, 2)
    );
    public static final MaterialRegistryEntry GADOLINIUM_211_PRECURSOR = REGISTRATE.material(
        "gadolinium_211_precursor", builder -> builder.lang("Gd-211 Precursor")
            .dust().color(0x92A8A1).formula("Gd2O3 + BaCuO2", true)
    );
    public static final MaterialRegistryEntry GADOLINIUM_211 = REGISTRATE.material(
        "gadolinium_211", builder -> builder.lang("Gadolinium Barium Cuprate (Gd-211)").dust().color(0x65A979)
            .flags(DISABLE_DECOMPOSITION).components(Gadolinium, 2, Barium, 1, Copper, 1, Oxygen, 5)
    );

    private static final Holder<Element> MAGNETARIUM_ELEMENT = REGISTRATE.element(
        "magnetarium", 123, 188, "Magnetarium", "Mgt"
    );
    public static final MaterialRegistryEntry MAGNETARIUM = REGISTRATE.material(
        "magnetarium", builder -> builder.lang("Magnetarium").element(MAGNETARIUM_ELEMENT)
            .ingot(6).liquid(30000)
            .color(0x54EAD5).secondaryColor(0x482984).iconSet(MAGNETIC)
            .flags(GENERATE_FINE_WIRE, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_FRAME)
    );
    public static final MaterialRegistryEntry HIGH_PURITY_MAGNETARIUM = REGISTRATE.material(
        "high_purity_magnetarium", builder -> builder.lang("High-Purity Magnetarium Crystal").gem(6)
            .color(0x93FFED).secondaryColor(0x7260CE).iconSet(GEM_VERTICAL)
            .flags(NO_SMASHING, NO_SMELTING)
            .formula("Mgt")
    );
    public static final MaterialRegistryEntry DESILICATED_RESIDUE = REGISTRATE.material(
        "desilicated_residue", builder -> builder.lang("Desilicated Residue").dust().color(0xAB876A)
    );
    public static final MaterialRegistryEntry SODIUM_SILICATE_LIQUOR = liquid(
        "sodium_silicate_liquor", "Sodium Silicate Liquor", 0xBBDBB5, "Na2SiO3(aq)"
    );
    public static final MaterialRegistryEntry MAGNETIC_RESIDUE = REGISTRATE.material(
        "magnetic_residue", builder -> builder.lang("Magnetic Residue").dust().color(0x675972)
    );
    public static final MaterialRegistryEntry MAGNETARIUM_CONCENTRATE = REGISTRATE.material(
        "magnetarium_concentrate", builder -> builder.lang("Magnetarium Concentrate").dust().color(0x397E80)
    );
    public static final MaterialRegistryEntry MAGNETARIUM_LEACHATE = liquid(
        "magnetarium_leachate", "Magnetarium Leachate", 0x558D93, null
    );
    public static final MaterialRegistryEntry ACTIVATED_MAGNETARIUM_LEACHATE = molecule(
        "activated_magnetarium_leachate", "Photoactivated Magnetarium Leachate", 0x28F1DF, null
    );
    public static final MaterialRegistryEntry MAGNETARIUM_EXTRACT = molecule(
        "magnetarium_extract", "Magnetarium-Loaded Organic Phase", 0x25B8A7, null
    );
    public static final MaterialRegistryEntry MAGNETARIUM_RAFFINATE = liquid(
        "magnetarium_raffinate", "Magnetarium Raffinate", 0x747D9B, null
    );
    public static final MaterialRegistryEntry MAGNETARIUM_CHLORIDE_SOLUTION = liquid(
        "magnetarium_chloride_solution", "Magnetarium Chloride Solution", 0x9DEDE7, "MgtCl2(aq)"
    );
    public static final MaterialRegistryEntry MAGNETARIUM_HYDROXIDE = REGISTRATE.material(
        "magnetarium_hydroxide", builder -> builder.lang("Magnetarium Hydroxide").dust().color(0xC6F5EE)
            .flags(DISABLE_DECOMPOSITION)
            .components(MAGNETARIUM, 1, Oxygen, 2, Hydrogen, 2).formula("Mgt(OH)2")
    );
    public static final MaterialRegistryEntry MAGNETARIUM_OXIDE = REGISTRATE.material(
        "magnetarium_oxide", builder -> builder.lang("Magnetarium Oxide").dust().color(0x387D95)
            .flags(DISABLE_DECOMPOSITION)
            .components(MAGNETARIUM, 1, Oxygen, 1)
    );

    public static final MaterialRegistryEntry SILICON_GERMANIUM = alloy(
        "silicon_germanium", 9600, UV, 1200, builder -> builder.lang("Silicon-Germanium")
            .color(0x8F93C7).secondaryColor(0x303A66).iconSet(METALLIC)
            .components(Silicon, 3, Germanium, 1)
            .flags(GENERATE_FOIL)
    );
    public static final MaterialRegistryEntry SILVER_ZIRCONIUM_COPPER = alloy(
        "silver_zirconium_copper", 9700, UV, 1200, builder -> builder.lang("Silver-Zirconium Copper")
            .color(0xFFAE82).secondaryColor(0x94454C).iconSet(SHINY)
            .components(Copper, 14, Silver, 1, Zirconium, 1)
            .flags(GENERATE_FINE_WIRE, GENERATE_SPRING, GENERATE_SPRING_SMALL)
            .cableProperties(V[UHV], 4, 8)
    );
    public static final MaterialRegistryEntry TUNGSTEN_RHENIUM = alloy(
        "tungsten_rhenium", 10800, UV, 1800, builder -> builder.lang("Tungsten-Rhenium")
            .color(0xA3B5C0).secondaryColor(0x493F55).iconSet(SHINY)
            .components(Tungsten, 3, Rhenium, 1)
            .flags(GENERATE_FOIL, GENERATE_SPRING)
            .cableProperties(V[UV], 2, 32)
    );
    public static final MaterialRegistryEntry TANTALUM_HAFNIUM_CARBIDE = alloy(
        "tantalum_hafnium_carbide", 10800, UV, 1800, builder -> builder.lang("Tantalum Hafnium Carbide")
            .color(0x617A80).secondaryColor(0x193643).iconSet(METALLIC)
            .components(Tantalum, 4, Hafnium, 1, Carbon, 5)
            .flags(GENERATE_FOIL)
    );
    public static final MaterialRegistryEntry HAFNIUM_HIGH_ENTROPY_ALLOY = alloy(
        "hafnium_high_entropy_alloy", 12300, UHV, 3000, builder -> builder.lang("Hafnium High-Entropy Alloy")
            .color(0x8BCABB).secondaryColor(0x214260).iconSet(METALLIC)
            .components(Hafnium, 1, Molybdenum, 1, Niobium, 1, Tantalum, 1, Tungsten, 1)
            .flags(GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD, GENERATE_ROTOR, GENERATE_FRAME)
    );

    private static final Holder<Element> ASTERIUM_ELEMENT = REGISTRATE.element("asterium", 121, 184, "Asterium", "Ast");
    public static final MaterialRegistryEntry ASTERIUM = REGISTRATE.material(
        "asterium", builder -> builder.lang("Asterium").element(ASTERIUM_ELEMENT)
            .ingot(6).liquid(26000)
            .color(0xFFCF78).secondaryColor(0xA94792).iconSet(BRIGHT)
            .flags(GENERATE_LONG_ROD, GENERATE_FINE_WIRE)
    );
    private static final Holder<Element> ECLIPSIUM_ELEMENT = REGISTRATE.element(
        "eclipsium", 122, 181, "Eclipsium", "Ec"
    );
    public static final MaterialRegistryEntry ECLIPSIUM = REGISTRATE.material(
        "eclipsium", builder -> builder.lang("Eclipsium").element(ECLIPSIUM_ELEMENT)
            .ingot(6).liquid(28000)
            .color(0xF28AE6).secondaryColor(0x52144F).iconSet(BRIGHT)
            .flags(GENERATE_LONG_ROD, GENERATE_ROUND, GENERATE_ROTOR, GENERATE_GEAR, GENERATE_SMALL_GEAR)
    );

    public static final MaterialRegistryEntry DOPED_ASTERIUM = REGISTRATE.material(
        "doped_asterium", builder -> builder.lang("Molecularly Doped Asterium").dust()
            .color(0x4BCAB5).secondaryColor(0x215E3D).iconSet(METALLIC)
            .flags(GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
    );
    public static final MaterialRegistryEntry STARWEAVE = alloy(
        "starweave", 10800, UV, 1800, builder -> builder.lang("Starweave")
            .color(0x73E3FF).secondaryColor(0x203F88).iconSet(BRIGHT)
            .components(SILVER_ZIRCONIUM_COPPER, 8, Trinium, 2, NaquadahEnriched, 1, ASTERIUM, 1)
            .flags(GENERATE_FINE_WIRE, GENERATE_SPRING, GENERATE_SPRING_SMALL)
            .cableProperties(V[UHV], 4, 4)
    );
    public static final MaterialRegistryEntry ECLIPSE_STEEL = alloy(
        "eclipse_steel", 12500, UHV, 3000, builder -> builder.lang("Eclipse Steel")
            .color(0xB69DFF).secondaryColor(0x2C1D55).iconSet(METALLIC)
            .components(HAFNIUM_HIGH_ENTROPY_ALLOY, 5, Tritanium, 2, Neutronium, 1, ECLIPSIUM, 1)
            .flags(GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD, GENERATE_ROTOR, GENERATE_FRAME)
    );
    public static final MaterialRegistryEntry EVERBURN_ALLOY = alloy(
        "everburn_alloy", 10800, UV, 1800, builder -> builder.lang("Everburn Alloy")
            .color(0xFF8D42).secondaryColor(0x771831).iconSet(SHINY)
            .components(TUNGSTEN_RHENIUM, 4, TANTALUM_HAFNIUM_CARBIDE, 2, Naquadria, 1, Duranium, 1, ASTERIUM, 1)
            .flags(GENERATE_FOIL, GENERATE_SPRING)
            .cableProperties(V[UHV], 2, 32)
    );
    public static final MaterialRegistryEntry PHASE_SILICIDE = alloy(
        "phase_silicide", 10800, UV, 1800, builder -> builder.lang("Phase Silicide")
            .color(0xB8FF77).secondaryColor(0x265642).iconSet(SHINY)
            .components(SILICON_GERMANIUM, 4, Trinium, 2, Naquadria, 1, ECLIPSIUM, 1)
            .flags(GENERATE_FOIL)
    );

    // Both UEV drive and conductor alloys predate optical processing.
    public static final MaterialRegistryEntry HASTELLOY_E_20 = alloy(
        "hastelloy_e_20", 12600, UHV, 1800, builder -> builder.lang("Hastelloy E-20")
            .color(0x86CFA6).secondaryColor(0x244258).iconSet(METALLIC)
            .components(Nickel, 10, Molybdenum, 4, Chromium, 3, Rhenium, 1, Scandium, 1, ECLIPSIUM, 1)
            .flags(
                GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD, GENERATE_ROUND, GENERATE_ROTOR, GENERATE_FRAME,
                GENERATE_FOIL
            )
    );
    public static final MaterialRegistryEntry SCANDIUM_STARWEAVE = alloy(
        "scandium_starweave", 12600, UHV, 1800, builder -> builder.lang("Scandium-Doped Starweave")
            .color(0xA7FFCD).secondaryColor(0x3051AF).iconSet(BRIGHT)
            .components(STARWEAVE, 8, RutheniumTriniumAmericiumNeutronate, 2, Scandium, 1, ECLIPSIUM, 1)
            .flags(GENERATE_FINE_WIRE, GENERATE_SPRING, GENERATE_SPRING_SMALL)
            .cableProperties(V[UEV], 4, 4)
    );
    public static final MaterialRegistryEntry HAFNIUM_DIBORIDE = REGISTRATE.material(
        "hafnium_diboride", builder -> builder.lang("Hafnium Diboride")
            .ingot().liquid(3650)
            .color(0x65DEC4).secondaryColor(0x3B4170).iconSet(METALLIC)
            .components(Hafnium, 1, Boron, 2)
            .flags(DISABLE_DECOMPOSITION, GENERATE_SPRING)
            .cableProperties(V[UEV], 2, 32)
    );
    // The unsintered powder must not acquire the finished cermet's smelting or wire recipes.
    public static final MaterialRegistryEntry STARWEAVE_CERMET_BLEND = REGISTRATE.material(
        "starweave_cermet_blend", builder -> builder.lang("Starweave Cermet Blend")
            .dust().color(0x67A89F).iconSet(ROUGH)
    );
    public static final MaterialRegistryEntry STARWEAVE_CERMET = REGISTRATE.material(
        "starweave_cermet", builder -> builder.lang("Starweave Cermet")
            .ingot().color(0x66CFB8).secondaryColor(0x234455).iconSet(METALLIC)
            .components(HAFNIUM_DIBORIDE, 2, TANTALUM_HAFNIUM_CARBIDE, 1, SCANDIUM_STARWEAVE, 1)
            .flags(DISABLE_DECOMPOSITION)
            .cableProperties(V[UEV], 1, 64)
    );
    public static final MaterialRegistryEntry HEXAGONAL_BORON_NITRIDE = REGISTRATE.material(
        "hexagonal_boron_nitride", builder -> builder.lang("Hexagonal Boron Nitride")
            .dust().color(0xE5E9FA).iconSet(ROUGH)
            .flags(DISABLE_DECOMPOSITION).components(Boron, 1, Nitrogen, 1)
    );
    public static final MaterialRegistryEntry CUBIC_BORON_NITRIDE = REGISTRATE.material(
        "cubic_boron_nitride", builder -> builder.lang("Cubic Boron Nitride")
            .gem(6).color(0xFFC475).secondaryColor(0x924925).iconSet(GEM_VERTICAL)
            .flags(DISABLE_DECOMPOSITION, NO_SMASHING, NO_SMELTING).components(Boron, 1, Nitrogen, 1)
    );
    // One Gd-211 unit and three BaCuO2 units yield two Gd-123 units with the extra copper and oxygen.
    public static final MaterialRegistryEntry ASTERIUM_GADOLINIUM_CUPRATE = alloy(
        "asterium_gadolinium_cuprate", 14400, UEV, 2400,
        builder -> builder.lang("Asterium-Doped Gadolinium Barium Cuprate")
            .color(0xD18DFF).secondaryColor(0x38468A).iconSet(BRIGHT)
            .components(GADOLINIUM_211, 9, BARIUM_CUPRATE, 12, CupricOxide, 4, ASTERIUM, 1, Oxygen, 1)
            .formula("Ast(GdBa2Cu3O7)2", true)
            .flags(GENERATE_FINE_WIRE, DISABLE_ALLOY_BLAST)
            .cableProperties(V[UEV], 32, 0, true, 2)
    );

    // All three alloys must be smeltable with UEV power and the existing 14,400 K coils.
    public static final MaterialRegistryEntry MAGNETARIUM_STARWEAVE = alloy(
        "magnetarium_starweave", 14400, UEV, 2400, builder -> builder.lang("Magnetarium-Doped Starweave")
            .color(0xFFCA65).secondaryColor(0xA44241).iconSet(BRIGHT)
            .components(SCANDIUM_STARWEAVE, 8, ASTERIUM_GADOLINIUM_CUPRATE, 2, MAGNETARIUM, 1, Iridium, 1)
            .flags(GENERATE_FINE_WIRE, GENERATE_SPRING, GENERATE_SPRING_SMALL)
            .cableProperties(V[UIV], 4, 4)
    );
    public static final MaterialRegistryEntry IRIDIUM_ECLIPSE_STEEL = alloy(
        "iridium_eclipse_steel", 13800, UEV, 2400, builder -> builder.lang("Iridium-Reinforced Eclipse Steel")
            .color(0xC9B5F2).secondaryColor(0x433C76).iconSet(METALLIC)
            .components(ECLIPSE_STEEL, 6, HASTELLOY_E_20, 3, Iridium, 2, Neutronium, 1)
            .flags(
                GENERATE_GEAR, GENERATE_SMALL_GEAR, GENERATE_LONG_ROD, GENERATE_ROUND, GENERATE_ROTOR, GENERATE_FRAME
            )
    );
    public static final MaterialRegistryEntry RHENIUM_HAFNIUM_DIBORIDE = alloy(
        "rhenium_hafnium_diboride", 14400, UEV, 2700, builder -> builder.lang("Rhenium-Doped Hafnium Diboride")
            .color(0xF99873).secondaryColor(0x783541).iconSet(SHINY)
            .components(HAFNIUM_DIBORIDE, 4, Rhenium, 1, TANTALUM_HAFNIUM_CARBIDE, 1)
            .flags(GENERATE_SPRING)
            .cableProperties(V[UIV], 2, 32)
    );

    private SFTMaterials() {}

    public static void init() {}

    @SubscribeEvent
    public static void enableMaterialForms(PostMaterialEvent ignored) {
        var elements = List
            .of(Hafnium, Rhenium, Zirconium, Germanium, Scandium, Selenium, Tellurium, Rubidium, Gadolinium);
        for (var element : elements) {
            element.getProperties().ensureSet(PropertyKey.DUST);
        }
        RutheniumTriniumAmericiumNeutronate.get().addFlags(GENERATE_FINE_WIRE);
    }

    // GTM generates alloy blast recipes unless the material requires a different synthesis route.
    private static MaterialRegistryEntry alloy(
        String id, int temperature, int tier, int duration, UnaryOperator<MaterialBuilder> configure
    ) {
        return REGISTRATE.material(
            id, builder -> configure.apply(
                builder.ingot().liquid()
                    .flags(DISABLE_DECOMPOSITION)
                    .blast(
                        blast -> blast.temp(temperature, tier >= UHV ? GasTier.HIGHEST : GasTier.HIGHER)
                            .blastStats(VA[tier], duration)
                            .vacuumStats(VA[tier], duration / 3)
                    )
            )
        );
    }

    private static MaterialRegistryEntry molecule(String id, String name, int color, @Nullable String formula) {
        return liquid(id, name, color, formula, MOLECULE);
    }

    private static MaterialRegistryEntry liquid(String id, String name, int color, @Nullable String formula) {
        return liquid(id, name, color, formula, FLUID);
    }

    private static MaterialRegistryEntry liquid(
        String id, String name, int color, @Nullable String formula, Holder<MaterialIconSet> icons
    ) {
        return REGISTRATE.material(id, builder -> {
            builder.lang(name).liquid().iconSet(icons).color(color);
            return formula == null ? builder : builder.formula(formula);
        });
    }
}
