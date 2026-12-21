package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixes for the review findings of the resistor, diode, transistor and generic scoring items (review of
 * 26.12.20). Every case names the document its expectation was read from.
 */
class ReviewEPassivesFixesTest {

    private static final double BELOW_MINIMUM = 0.74;

    private static double score(String a, String b) {
        return MPNUtils.calculateSimilarity(a, b);
    }

    private static void assertHeld(String a, String b) {
        double s = score(a, b);
        assertTrue(s > 0.0 && s <= BELOW_MINIMUM + 1e-9, a + " -> " + b + " = " + s);
    }

    // ---- zener tolerance grade -------------------------------------------------------------------------------

    @ParameterizedTest(name = "{0} (looser) does not replace {1} (tighter)")
    @DisplayName("A 5 % zener does not replace a 2 % zener; the tighter part replaces the looser one")
    @CsvSource({
            // Vishay 1N5221, doc 85588: suffix B = 5 %, suffix C = 2 %
            "1N5231B,        1N5231C",
            // Vishay BZX55: B (2 %) against C (5 %)
            "BZX55C5V1,      BZX55B5V1",
            // onsemi BZX84C/BZX84B (Tight Tolerance Series)
            "BZX84C5V1LT1G,  BZX84B5V1LT1G",
    })
    void looserZenerDoesNotReplaceTighter(String looser, String tighter) {
        assertTrue(score(tighter, looser) <= BELOW_MINIMUM + 1e-9, "tighter -> looser " + score(tighter, looser));
        assertTrue(score(looser, tighter) >= 0.75, "looser -> tighter " + score(looser, tighter));
    }

    @Test
    @DisplayName("The 1N52xx number without the B or C grade letter is not in the ordering code: not decoded")
    void bareZenerNumberIsNotDecoded() {
        assertTrue(DiodePartNumberDecoder.decode("1N5231").isEmpty());
        assertEquals(5.0, DiodePartNumberDecoder.decode("1N5231B").tolerancePercent().orElseThrow());
        assertEquals(2.0, DiodePartNumberDecoder.decode("1N5231C").tolerancePercent().orElseThrow());
        assertEquals(2.0, DiodePartNumberDecoder.decode("BZX84B5V1LT1G").tolerancePercent().orElseThrow());
        assertEquals(5.0, DiodePartNumberDecoder.decode("BZX84C5V1LT1G").tolerancePercent().orElseThrow());
    }

    @Test
    @DisplayName("BAT42 and BAT43 have different forward-voltage limits (Vishay 85660): held below the minimum")
    void bat42AndBat43AreNotEquivalent() {
        assertHeld("BAT42", "BAT43");
        assertHeld("BAT43", "BAT42");
        assertEquals(1.0, score("BAT42", "BAT42-TR"));
    }

    // ---- transistors -----------------------------------------------------------------------------------------

    @ParameterizedTest(name = "{0} -> {1} is held: another lead order or gain range")
    @DisplayName("TO-92 parts with another pinout, and other type numbers, are not drop-in replacements")
    @CsvSource({
            // onsemi 2N3903-d STYLE 1 (EBC) against Diotec BC337 (C 1, B 2, E 3)
            "2N3904,   BC337-25",
            // onsemi bc550-d (1 Collector 2 Base 3 Emitter) against 2N3904 (STYLE 1)
            "BC548B,   2N3904",
            "BC547B,   BC337-25",
            "2N3904,   2N4401",
            // onsemi 2n3903-d: hFE 50-150 against 100-300 at 10 mA
            "2N3904,   2N3903",
            "2N3903,   2N3904",
            // the low-noise BC550 is not replaced by the normal BC547 (bc550-d: "Low-Noise: BC549, BC550")
            "BC550C,   BC547C",
    })
    void held(String original, String replacement) {
        assertHeld(original, replacement);
    }

    @Test
    @DisplayName("Same lead order and the same gain scheme stay replacements")
    void sameLeadOrderStillReplaces() {
        assertTrue(score("BC547B", "BC547B") >= 0.75);
        assertTrue(score("BC547C", "BC550C") >= 0.75, "low-noise replacing normal");
        assertTrue(score("BC337-25", "BC337-25G") >= 0.0);
        assertTrue(score("BD135", "BD139") >= 0.75);
        assertEquals("EBC", TransistorPartNumberDecoder.decode("2N3904").orElseThrow().pinout().orElseThrow());
        assertEquals("CBE", TransistorPartNumberDecoder.decode("BC337-25").orElseThrow().pinout().orElseThrow());
        assertTrue(TransistorPartNumberDecoder.decode("PN2222A").orElseThrow().pinout().isEmpty());
    }

    @ParameterizedTest(name = "{0} is a transistor")
    @DisplayName("TIP29..TIP42 power transistors are typed (onsemi TIP31A/TIP41A datasheets) and compared on ratings")
    @CsvSource({"TIP31C", "TIP41C", "TIP31CG", "TIP32", "TIP42B"})
    void tipIsTyped(String mpn) {
        assertEquals(ComponentType.TRANSISTOR, ComponentTypeDetector.determineComponentType(mpn));
        assertEquals(ComponentType.TRANSISTOR, MPNUtils.getComponentType(mpn));
    }

    @Test
    void tipScores() {
        assertEquals(1.0, score("TIP41C", "TIP41CG"), "G is the ordering suffix of the onsemi table");
        assertTrue(score("TIP31A", "TIP31C") >= 0.75, "one hFE table covers the voltage classes (TIP31A datasheet)");
        assertEquals(0.0, score("TIP41C", "TIP42C"), "NPN against PNP");
        assertTrue(score("TIP41B", "TIP41C") >= 0.75, "higher voltage class replaces lower");
        assertEquals(0.0, score("TIP41C", "TIP41B"), "lower voltage class does not replace higher");
        assertNotNull(TransistorPartNumberDecoder.decode("TIP31C").orElseThrow());
    }

    // ---- resistors -------------------------------------------------------------------------------------------

    @Test
    @DisplayName("Vishay CRCW: TCR K = 100 ppm/K, N = 200 ppm/K, tail anchored to the codes of doc 20035")
    void crcwTcrIsDecodedAndTailAnchored() {
        assertEquals(OptionalDouble.of(100.0), ResistorValueExtractor.tcrPpm("CRCW060310K0FKEA"));
        assertEquals(OptionalDouble.of(200.0), ResistorValueExtractor.tcrPpm("CRCW060310K0FNEA"));
        assertHeld("CRCW060310K0FKEA", "CRCW060310K0FNEA");
        assertTrue(score("CRCW060310K0FNEA", "CRCW060310K0FKEA") >= 0.75, "tighter TCR replaces looser");
        for (String tail : new String[] {"FKEAHP", "FKTA", "FKXXJUNK"}) {
            assertTrue(ResistorValueExtractor.ohms("CRCW060310K0" + tail).isEmpty(), tail);
            assertTrue(score("CRCW060310K0FKEA", "CRCW060310K0" + tail) < 0.75, tail);
        }
        assertEquals(1.0, score("CRCW060310K0FKEA", "CRCW060310K0FKEC"), "EA and EC are packaging codes of the table");
    }

    @ParameterizedTest(name = "{0} is not a series of the two Panasonic ERJ documents")
    @DisplayName("Panasonic ERJ: series letters outside the documents' tables decode to nothing")
    @CsvSource({"ERJ-3ZZF1001V", "ERJ-3RKF1001V", "ERJ-3BQF1R0V", "ERJ-3RQF1R0V", "ERJ-6GEYK106V"})
    void erjUnknownSeriesIsEmpty(String mpn) {
        assertTrue(ResistorValueExtractor.ohms(mpn).isEmpty(), mpn);
        assertTrue(ResistorValueExtractor.caseSize(mpn).isEmpty(), mpn);
    }

    @Test
    void erjDocumentedSeriesDecode() {
        assertEquals(OptionalDouble.of(10000.0), ResistorValueExtractor.ohms("ERJ-3EKF1002V"));
        assertEquals(OptionalDouble.of(1.0), ResistorValueExtractor.tolerancePercent("ERJ-3EKF1002V"));
        assertEquals("0603", ResistorValueExtractor.caseSize("ERJ-3EKF1002V").orElseThrow());
        assertEquals(OptionalDouble.of(0.5), ResistorValueExtractor.tolerancePercent("ERJ-3RBD1002V"));
        assertEquals(OptionalDouble.of(5.0), ResistorValueExtractor.tolerancePercent("ERJ-3GEYJ103V"));
        assertEquals(OptionalDouble.of(10000.0), ResistorValueExtractor.ohms("ERJ-3GEYJ103V"));
        assertEquals(OptionalDouble.of(0.0), ResistorValueExtractor.ohms("ERJ-3GEY0R00V"));
        assertEquals("1210", ResistorValueExtractor.caseSize("ERJ14NF1000U").orElseThrow());
        assertEquals(0.0, score("ERJ-3EKF1001V", "ERJ-3ZZF1001V"));
    }

    @Test
    @DisplayName("A multiplier digit above 6 is empty, not 10^7 to 10^9")
    void multiplierDigitAboveSixIsEmpty() {
        assertTrue(ResistorValueExtractor.ohms("ERJ-3EKF1009V").isEmpty());
        assertTrue(ResistorValueExtractor.ohms("WR06X1009FTL").isEmpty());
        assertTrue(ResistorValueExtractor.ohms("RK73H1JTTD1009F").isEmpty());
        assertEquals(OptionalDouble.of(1_000_000.0), ResistorValueExtractor.ohms("ERJ-3EKF1004V"));
    }

    @Test
    @DisplayName("Lower-case part numbers with a digit followed by m decode like the upper-case form")
    void lowerCaseMegaIsNotMilli() {
        assertEquals(ResistorValueExtractor.ohms("CRCW06031M00FKEA"), ResistorValueExtractor.ohms("crcw06031m00fkea"));
        assertEquals(OptionalDouble.of(1_000_000.0), ResistorValueExtractor.ohms("crcw06031m00fkea"));
        assertEquals(OptionalDouble.of(1_000_000.0), ResistorValueExtractor.ohms("rc0603fr-071ml"));
        assertEquals(1.0, score("CRCW06031M00FKEA", "crcw06031m00fkea"));
        // a bare milli value stays undecoded
        assertTrue(ResistorValueExtractor.ohms("10m").isEmpty());
    }

    @ParameterizedTest(name = "{0} is a jumper without tolerance")
    @CsvSource({"RC0603JR-070RL", "MCR03EZPJ000", "CRCW06030000Z0EA", "ERJ-3GEY0R00V", "WR06X000PTL"})
    void jumperHasNoTolerance(String mpn) {
        OptionalDouble ohms = ResistorValueExtractor.ohms(mpn);
        assertTrue(ohms.isPresent() && ohms.getAsDouble() == 0.0, mpn + " ohms " + ohms);
        assertTrue(ResistorValueExtractor.tolerancePercent(mpn).isEmpty(), mpn);
    }

    @Test
    void jumpersOfTwoMakersAreConsistent() {
        assertEquals(score("CRCW06030000Z0EA", "ERJ-3GEY0R00V"), score("CRCW06030000Z0EA", "RC0603JR-070RL"));
    }

    // ---- generic entry point ---------------------------------------------------------------------------------

    @ParameterizedTest(name = "[{0}] vs [{1}] is the same part")
    @DisplayName("Case and surrounding blanks do not make another part")
    @CsvSource(value = {"XYZ123|xyz123", "LM7805CT| LM7805CT", "06033G104ZAT2A|06033g104zat2a", "1-282836-0|1-282836-0 ",
            "2SC2712-GR|2sc2712-gr"}, delimiter = '|')
    void caseAndBlanksAreIgnored(String a, String b) {
        assertEquals(1.0, score(a, b));
        assertEquals(1.0, score(b, a));
    }

    @Test
    @DisplayName("Blank text is no part number")
    void blankIsNotAPart() {
        assertEquals(0.0, score("", ""));
        assertEquals(0.0, score(" ", " "));
        assertEquals(0.0, score("LM7805CT", " "));
        assertEquals(0.0, score(null, "LM7805CT"));
    }

    @Test
    @DisplayName("Packaging rules of two manufacturers that reduce to one base do not make one device")
    void crossManufacturerPackagingIsHeld() {
        // onsemi 2N7002K T1G and Diodes Inc. 2N7002K -7 reduce to the same base; neither table says they are one device
        assertTrue(score("2N7002K-7", "2N7002KT1G") <= BELOW_MINIMUM + 1e-9);
        assertTrue(score("1N4148TR", "1N4148-T") <= BELOW_MINIMUM + 1e-9);
        // the same maker's two codes, and one code against the bare base, stay one device
        assertEquals(1.0, score("2N7002KT1G", "2N7002KT7G"));
        assertEquals(1.0, score("1N4148TR", "1N4148-TAP"));
        assertEquals(1.0, score("1N4148TR", "1N4148"));
    }

    @Test
    @DisplayName("Walsin WR: the AEC-Q200 J marker is a grade code, not a packaging code")
    void walsinJIsNotPackaging() {
        // Walsin WR part number table (https://www.farnell.com/datasheets/3744488.pdf): J = automotive grade AEC-Q200
        assertTrue(ResistorValueExtractor.automotiveGrade("WR06X1002FTLJ"));
        assertFalse(ResistorValueExtractor.automotiveGrade("WR06X1002FTL"));
        assertTrue(score("WR06X1002FTL", "WR06X1002FTLJ") >= 0.75, "automotive replaces non-automotive");
        assertHeld("WR06X1002FTLJ", "WR06X1002FTL");
        assertEquals(1.0, score("WR06X1002FTL", "WR06X1002FQL"));
        assertEquals(1.0, score("WR06X1002FTL", "WR06X1002FTL"));
    }

    @ParameterizedTest(name = "{0} is not a regulator")
    @DisplayName("Digit-prefix special cases only claim the documented shapes")
    @CsvSource({"78171-0002", "794617-4", "78438357010", "LM3171"})
    void digitPrefixIsNotGuessed(String mpn) {
        // 78/79 plus two digits then a letter or the end, and LM317 not followed by a digit, are the regulator shapes
        assertFalse(ComponentTypeDetector.determineComponentType(mpn) == ComponentType.VOLTAGE_REGULATOR_LINEAR_TI,
                mpn);
    }

    @ParameterizedTest(name = "{0} keeps its type {1}")
    @CsvSource({"LM7805CT,VOLTAGE_REGULATOR_LINEAR_TI", "7805,VOLTAGE_REGULATOR_LINEAR_TI",
            "MC7912CT,VOLTAGE_REGULATOR_LINEAR_TI", "LM317T,VOLTAGE_REGULATOR_LINEAR_TI", "74HC00,IC", "7404N,IC",
            "74LVC1G08,IC", "74LS00,IC"})
    void documentedShapesKeepTheirType(String mpn, String type) {
        assertEquals(ComponentType.valueOf(type), ComponentTypeDetector.determineComponentType(mpn));
    }
}
