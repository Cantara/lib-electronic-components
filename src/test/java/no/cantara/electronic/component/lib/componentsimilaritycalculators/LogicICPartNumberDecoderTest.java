package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.LogicICPartNumberDecoder.Decoded;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LogicICPartNumberDecoder.PackageState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every code of the decoder tables, each from the document cited in {@link LogicICPartNumberDecoder}.
 */
class LogicICPartNumberDecoderTest {

    /** mpn, series, grade, technology, function, revision, package state, package */
    @ParameterizedTest(name = "{0}")
    @CsvSource({
            // TI SN74: ordering tables of the cited datasheets
            "SN74HC00DR,       74xx, 74, HC,    00,   '', KNOWN, SOIC",
            "SN74HC00DRG4,     74xx, 74, HC,    00,   '', KNOWN, SOIC",
            "SN74HC00D,        74xx, 74, HC,    00,   '', KNOWN, SOIC",
            "SN74HC00N,        74xx, 74, HC,    00,   '', KNOWN, PDIP",
            "SN74HC00NE4,      74xx, 74, HC,    00,   '', KNOWN, PDIP",
            "SN74HC00NSR,      74xx, 74, HC,    00,   '', KNOWN, SOP-NS",
            "SN74HC00PWR,      74xx, 74, HC,    00,   '', KNOWN, TSSOP",
            "SN74HC00DBR,      74xx, 74, HC,    00,   '', KNOWN, SSOP",
            "SN74HC244DWR,     74xx, 74, HC,    244,  '', KNOWN, SOIC-WIDE",
            "SN74HC574APWR,    74xx, 74, HC,    574,  A,  KNOWN, TSSOP",
            "SN74HC574DBR,     74xx, 74, HC,    574,  '', KNOWN, SSOP",
            "SN74HC138DT,      74xx, 74, HC,    138,  '', KNOWN, SOIC",
            "SN74HCT00DR,      74xx, 74, HCT,   00,   '', KNOWN, SOIC",
            "SN74LS00N,        74xx, 74, LS,    00,   '', KNOWN, PDIP",
            "SN74LS00NSRG4,    74xx, 74, LS,    00,   '', KNOWN, SOP-NS",
            "SN74S00N,         74xx, 74, S,     00,   '', KNOWN, PDIP",
            "SN7400N,          74xx, 74, STD,   00,   '', KNOWN, PDIP",
            "SN74AHC00RGYR,    74xx, 74, AHC,   00,   '', KNOWN, VQFN",
            "SN74AHC00DGVR,    74xx, 74, AHC,   00,   '', KNOWN, TVSOP",
            "SN74AHCT00NE4,    74xx, 74, AHCT,  00,   '', KNOWN, PDIP",
            "SN74LVC00AD,      74xx, 74, LVC,   00,   A,  KNOWN, SOIC",
            "SN74LVC00ADT,     74xx, 74, LVC,   00,   A,  KNOWN, SOIC",
            "SN74LVC1G00DBVR,  74xx, 74, LVC,   1G00, '', KNOWN, SOT-23",
            "SN74LVC1G00DCKRG4,74xx, 74, LVC,   1G00, '', KNOWN, SC70",
            "SN74LVC1G00DPWR,  74xx, 74, LVC,   1G00, '', KNOWN, X2SON",
            "SN74LVC2G00DCUR,  74xx, 74, LVC,   2G00, '', KNOWN, VSSOP",
            "SN74LVC2G00DCTR,  74xx, 74, LVC,   2G00, '', KNOWN, SSOP-DCT",
            "SN74LVC2G00YZPR,  74xx, 74, LVC,   2G00, '', KNOWN, DSBGA",
            "SN74LVCH245APWR,  74xx, 74, LVCH,  245,  A,  KNOWN, TSSOP",
            "SN54HC00J,        74xx, 54, HC,    00,   '', KNOWN, CDIP",
            "SN54HC00W,        74xx, 54, HC,    00,   '', KNOWN, CFP",
            // TI CD74HC and CD4000 (Harris heritage)
            "CD74HC00E,        74xx, 74, HC,    00,   '', KNOWN, PDIP",
            "CD74HC00M96G4,    74xx, 74, HC,    00,   '', KNOWN, SOIC",
            "CD74HC4066PWR,    74xx, 74, HC,    4066, '', KNOWN, TSSOP",
            "CD74HCT00E,       74xx, 74, HCT,   00,   '', KNOWN, PDIP",
            "CD4011BE,         4000, '', 4000B, 4011, '', KNOWN, PDIP",
            "CD4011BEE4,       4000, '', 4000B, 4011, '', KNOWN, PDIP",
            "CD4011BM96,       4000, '', 4000B, 4011, '', KNOWN, SOIC",
            "CD4069UBNSR,      4000, '', 4000UB, 4069, '', KNOWN, SOP-NS",
            "CD4011BF3A,       4000, '', 4000B, 4011, '', KNOWN, CDIP",
            // onsemi
            "MC74HC00ADG,      74xx, 74, HC,    00,   A,  KNOWN, SOIC",
            "MC74HC00ADR2G,    74xx, 74, HC,    00,   A,  KNOWN, SOIC",
            "MC74HC00ADTR2G,   74xx, 74, HC,    00,   A,  KNOWN, TSSOP",
            "MC74HC244ADWR2G,  74xx, 74, HC,    244,  A,  KNOWN, SOIC-WIDE",
            "MC74HCT138ADTR2G, 74xx, 74, HCT,   138,  A,  KNOWN, TSSOP",
            "MC74VHC00DTR2G,   74xx, 74, VHC,   00,   '', KNOWN, TSSOP",
            "MC74VHCT00ADR2G,  74xx, 74, VHCT,  00,   A,  KNOWN, SOIC",
            "MC74LCX245DWR2G,  74xx, 74, LCX,   245,  '', KNOWN, SOIC-WIDE",
            "MC74AC00DG,       74xx, 74, AC,    00,   '', KNOWN, SOIC",
            "MC74ACT00DR2G,    74xx, 74, ACT,   00,   '', KNOWN, SOIC",
            "MC14017BDG,       4000, '', 4000B, 4017, '', KNOWN, SOIC",
            "MC14093BDTR2G,    4000, '', 4000B, 4093, '', KNOWN, TSSOP",
            "MC14051B,         4000, '', 4000B, 4051, '', NOT_STATED, ",
    })
    void decodes(String mpn, String series, String grade, String technology, String function, String revision,
                 PackageState state, String packageName) {
        Decoded d = LogicICPartNumberDecoder.decode(mpn);
        assertEquals(series, d.series().orElse(null), mpn);
        assertEquals(grade, d.grade().orElse(""), mpn);
        assertEquals(technology, d.technology().orElse(null), mpn);
        assertEquals(function, d.function().orElse(null), mpn);
        assertEquals(revision, d.revision(), mpn);
        assertEquals(state, d.packageState(), mpn);
        assertEquals(packageName, d.packageName().orElse(null), mpn);
    }

    @ParameterizedTest(name = "{0}: function {1}")
    @CsvSource({
            // the example of SLYB236 ("SN74 ABT H 16 2 224 A DGG R"), the 16-bit options and the 4000-family numbers
            "SN74ABTH162224ADGGR, 162224",
            "SN74ABT162244DGGR,   162244",
            "SN74ABT162245DGGR,   162245",
            "CD74HC40103E,        40103",
            "CD74HC40105E,        40105",
            "MC74HC4051ADR2G,     4051",
            "MC74HC4053ADR2G,     4053",
            "MC74HC4066ADR2G,     4066",
            "MC74LCX16245DTR2G,   16245",
            "CD74HC4051M96,       4051",
    })
    void longFunctionNumbersAreNotTruncated(String mpn, String function) {
        assertEquals(function, LogicICPartNumberDecoder.decode(mpn).function().orElse(null), mpn);
    }

    @Test
    @DisplayName("A bare name states no package; a letter after it is unreadable")
    void bareNames() {
        Decoded d = LogicICPartNumberDecoder.decode("74HC00");
        assertEquals("HC", d.technology().get());
        assertEquals(PackageState.NOT_STATED, d.packageState());
        assertEquals(PackageState.UNREADABLE, LogicICPartNumberDecoder.decode("74HC00N").packageState());
    }

    @ParameterizedTest(name = "{0} is not decoded")
    @CsvSource({
            // vendors whose documents could not be read, families not in SLYB236, codes no document defines
            "HEF4011BT", "NC7SZ00P5X", "M74HC00B1R", "74LVC1G00GW", "MC14011BDR2G", "MC14070BDG", "SNJ54HC00J", "5962-8403701VCA",
            "MC74HC00AN", "SN74HC00DRG3", "SN74HC00DXZ", "SN74CBT3245APWR", "CD4011AE", "CD74ACT00M", "74HC",
            "SN74LV00ADR", "LM358", "NE555"
    })
    void notDecodedOrNoPackage(String mpn) {
        Decoded d = LogicICPartNumberDecoder.decode(mpn);
        // either nothing is decoded, or the unlisted suffix is flagged unreadable: never a guessed package
        assertTrue(d.isEmpty() || d.packageState() == PackageState.UNREADABLE, mpn + " -> " + d);
        assertTrue(d.packageName().isEmpty(), mpn);
    }

    @Test
    @DisplayName("null is not decoded")
    void nullInput() {
        assertTrue(LogicICPartNumberDecoder.decode(null).isEmpty());
        assertTrue(LogicICPartNumberDecoder.decode("").isEmpty());
    }
}
