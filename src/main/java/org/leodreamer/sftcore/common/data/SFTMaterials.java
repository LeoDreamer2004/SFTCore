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
    public static final MaterialRegistryEntry PEEK_SUSPENSION = molecule(
        "peek_suspension", "PEEK Suspension", 0x9A765A, null
    );
    public static final MaterialRegistryEntry WET_DIPHENYL_SULFONE = molecule(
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
    public static final MaterialRegistryEntry IMIDIZATION_CONDENSATE = molecule(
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
    public static final MaterialRegistryEntry TRIFLUOROETHYLENE_CUT = molecule(
        "trifluoroethylene_cut", "Crude Trifluoroethylene", 0x69A1AE, null
    );
    public static final MaterialRegistryEntry TRIFLUOROETHYLENE = molecule(
        "trifluoroethylene", "Trifluoroethylene", 0x72C9DF, "C2HF3"
    );
    public static final MaterialRegistryEntry FLUOROOLEFIN_CUT = molecule(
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

    public static final MaterialRegistryEntry CONDUCTIVE_INK = molecule(
        "conductive_ink", "Conductive Polymer Ink", 0x4B5D95, null
    );
    public static final MaterialRegistryEntry SEMICONDUCTOR_INK = molecule(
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
    public static final MaterialRegistryEntry DOPED_SEMICONDUCTOR_INK = molecule(
        "doped_semiconductor_ink", "P-Doped Semiconductor Ink", 0x309E90, null
    );
    public static final MaterialRegistryEntry GERMANOSILICATE_SOL = molecule(
        "germanosilicate_sol", "Germanosilicate Sol", 0xE691BA, null
    );
    public static final MaterialRegistryEntry DIELECTRIC_INK = molecule(
        "dielectric_ink", "Dielectric Ink", 0xDBC5F9, null
    );
    public static final MaterialRegistryEntry PHOTORESIST_RESIN = molecule(
        "photoresist_resin", "Photoresist Resin", 0xD49A54, null
    );
    public static final MaterialRegistryEntry PHOTORESIST = molecule(
        "photoresist", "Photoresist", 0xBF4335, null
    );
    public static final MaterialRegistryEntry ELECTRONIC_GRADE_SOLVENT = molecule(
        "electronic_grade_solvent", "Electronic-Grade Solvent", 0xD8F7E4, "C3H6O"
    );
    public static final MaterialRegistryEntry CROWN_ETHER = molecule(
        "crown_ether", "18-Crown-6", 0x38DACB, "C12H24O6"
    );

    public static final MaterialRegistryEntry ZIRCONIA = REGISTRATE.material(
        "zirconia", builder -> builder.lang("Zirconia Ceramic").dust().color(0xE9E6DC)
            .flags(GENERATE_PLATE, DISABLE_DECOMPOSITION)
            .components(Zirconium, 1, Oxygen, 2)
    );
    public static final MaterialRegistryEntry ZIRCONIUM_HAFNIUM_LIQUOR = molecule(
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
    public static final MaterialRegistryEntry SPENT_EXTRACTANT = molecule(
        "spent_extractant", "Spent Extractant", 0x755039, null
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

    private SFTMaterials() {}

    public static void init() {}

    @SubscribeEvent
    public static void enableMaterialForms(PostMaterialEvent ignored) {
        for (var element : List.of(Hafnium, Rhenium, Zirconium, Germanium)) {
            element.getProperties().ensureSet(PropertyKey.DUST);
        }
        RutheniumTriniumAmericiumNeutronate.get().addFlags(GENERATE_FINE_WIRE);
    }

    // GTM generates the sole alloying route from these components in the alloy blast smelter.
    private static MaterialRegistryEntry alloy(
        String id, int temperature, int tier, int duration, UnaryOperator<MaterialBuilder> configure
    ) {
        return REGISTRATE.material(
            id, builder -> configure.apply(
                builder.ingot().liquid()
                    .flags(DISABLE_DECOMPOSITION)
                    .blast(
                        blast -> blast.temp(temperature, tier == UHV ? GasTier.HIGHEST : GasTier.HIGHER)
                            .blastStats(VA[tier], duration)
                            .vacuumStats(VA[tier], duration / 3)
                    )
            )
        );
    }

    private static MaterialRegistryEntry molecule(String id, String name, int color, @Nullable String formula) {
        return REGISTRATE.material(id, builder -> {
            builder.lang(name).liquid().iconSet(MOLECULE).color(color);
            return formula == null ? builder : builder.formula(formula);
        });
    }
}
