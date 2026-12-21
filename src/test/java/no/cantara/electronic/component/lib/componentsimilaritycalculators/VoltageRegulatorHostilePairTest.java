package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hostile pairs for {@link VoltageRegulatorSimilarityCalculator}: regulators that are not interchangeable and must
 * not score as a replacement, asserted at two levels: the calculator called directly, and
 * {@link MPNUtils#calculateSimilarity}. The first argument is the original, the second the candidate. The ratings
 * come from the manufacturer documents cited in {@link VoltageRegulatorPartNumberDecoder}.
 */
class VoltageRegulatorHostilePairTest {

    private static final double MINIMUM = SimilarityProfile.REPLACEMENT.getMinimumScore();

    private final VoltageRegulatorSimilarityCalculator calculator = new VoltageRegulatorSimilarityCalculator();

    private double direct(String original, String candidate) {
        return calculator.calculateSimilarity(original, candidate, new PatternRegistry());
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("A mismatch on output voltage, polarity, fixed/adjustable or linear/switching gives 0.0, direct and through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "MC7805CTG          | MC7812CTG          | 5.0 V vs 12 V",
            "MC7812CTG          | MC7805CTG          | 12 V vs 5.0 V",
            "MC7805CTG          | MC7905CTG          | +5 V vs -5 V (7805 vs 7905)",
            "MC7905CTG          | MC7805CTG          | -5 V vs +5 V",
            "MC7812CTG          | MC7912CTG          | +12 V vs -12 V",
            "MC7905CTG          | MC7912CTG          | -5 V vs -12 V",
            "MC7905CTG          | MC7906CTG          | -5.0 V vs -6.0 V",
            "L7805CV            | L7812CV            | 5 V vs 12 V",
            "L7808CV            | L7809CV            | 8 V vs 9 V",
            "LM7805CT/NOPB      | LM7812CT/NOPB      | 5 V vs 12 V",
            "LM7812CT/NOPB      | LM7815CT/NOPB      | 12 V vs 15 V",
            "LM7805CT/NOPB      | MC7905CTG          | +5 V vs -5 V across vendors",
            "L7805CV            | MC7905CTG          | +5 V vs -5 V across vendors",
            "MC7805CTG          | L7885CV            | 5 V vs 8.5 V",
            "LM317TG            | MC7805CTG          | adjustable vs fixed 5 V",
            "MC7805CTG          | LM317TG            | fixed 5 V vs adjustable",
            "LM317TG            | LM337KCSE3         | positive vs negative adjustable",
            "LM337KCSE3         | LM317TG            | negative vs positive adjustable",
            "LM1117-ADJ         | LM1117-3.3         | adjustable vs fixed 3.3 V",
            "LM1117-3.3         | LM1117-ADJ         | fixed 3.3 V vs adjustable",
            "LM1117-3.3         | LM1117-5.0         | 3.3 V vs 5 V",
            "LM1117-1.8         | LM1117-2.5         | 1.8 V vs 2.5 V",
            "LM1117-2.5         | LM1117-3.3         | 2.5 V vs 3.3 V",
            "AMS1117-3.3        | AMS1117-5.0        | 3.3 V vs 5.0 V",
            "AMS1117-1.8        | AMS1117-2.5        | 1.8 V vs 2.5 V",
            "AMS1117-1.5        | AMS1117-1.8        | 1.5 V vs 1.8 V",
            "AMS1117-3.3        | AMS1117-2.85       | 3.3 V vs 2.85 V",
            "AMS1117-3.3        | AMS1117CD          | fixed 3.3 V vs adjustable",
            "LM1117MP-3.3/NOPB  | AMS1117-5.0        | 3.3 V vs 5.0 V across vendors",
            "LD1117S33TR        | LD1117S50TR        | 3.3 V vs 5.0 V",
            "LD1117S33TR        | LD1117STR          | fixed 3.3 V vs adjustable",
            "AP2112K-3.3TRG1    | AP2112K-1.8TRG1    | 3.3 V vs 1.8 V",
            "LM2940CT-5.0/NOPB  | LM2940CT-12/NOPB   | 5 V vs 12 V",
            "LM2937ET-3.3/NOPB  | LM2937ET-5.0/NOPB  | 3.3 V vs 5 V",
            "LM2596T-5.0/NOPB   | LM2596T-3.3/NOPB   | 5 V vs 3.3 V",
            "LM2576T-5.0/NOPB   | LM2576T-12/NOPB    | 5 V vs 12 V",
            "LM2596T-ADJ/NOPB   | LM2596T-5.0/NOPB   | adjustable vs fixed 5 V",
            "LM2596T-5.0/NOPB   | LM7805CT/NOPB      | step-down switcher vs linear 5 V regulator",
            "LM7805CT/NOPB      | LM2596T-5.0/NOPB   | linear 5 V regulator vs step-down switcher",
            "L78L05ACZ          | L78L12ACZ          | 5 V vs 12 V",
    })
    void criticalMismatchIsZero(String original, String candidate, String why) {
        assertEquals(0.0, direct(original, candidate), 1e-9, "direct: " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, "MPNUtils: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("Another package, grade, current rating or family stays below the replacement minimum, direct and through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "MC7805CTG          | MC7805CD2TG        | TO-220 vs D2PAK",
            "MC7805CD2TG        | MC7805CTG          | D2PAK vs TO-220",
            "MC7805CTG          | MC7805CDTRKG       | TO-220 vs DPAK",
            "MC7805CTG          | MC7805BTG          | 0..125 C vs -40..125 C",
            "MC7805BTG          | MC7805CTG          | -40..125 C vs 0..125 C",
            "MC7905CTG          | MC7905BTG          | -5 V, 0..125 C vs -40..125 C",
            "MC7805CTG          | MC7805ACTG         | standard tolerance vs 2 % tolerance",
            "LM317TG            | LM317BTG           | 0..125 C vs -40..125 C",
            "LM317TG            | LM317D2TG          | TO-220 vs D2PAK",
            "LM317TG            | LM317DCYR          | TO-220 vs SOT-223",
            "L7805CV            | L7805CD2T-TR       | TO-220 vs D2PAK",
            "L7805CV            | L7805ABV           | 0..125 C vs -40..125 C",
            "LM7805CT/NOPB      | LM7805S/NOPB       | TO-220 vs DDPAK",
            "LM7805CT/NOPB      | LM7805MP/NOPB      | TO-220 vs SOT-223",
            "LM7805CT/NOPB      | L78L05ACZ          | 1 A original, 100 mA candidate in TO-92",
            "L78L05ACZ          | LM7805CT/NOPB      | TO-92 original, TO-220 candidate",
            "L78L05ACZ          | L78L05ACD13TR      | TO-92 vs SO-8",
            "L78L05ACZ          | L78L05ABZ          | 0..125 C vs -40..125 C",
            "LM1117MP-3.3/NOPB  | LM1117DT-3.3/NOPB  | SOT-223 vs TO-252",
            "LM1117MP-3.3/NOPB  | LM1117IMP-3.3/NOPB | 0..125 C vs -40..125 C",
            "LM1117T-5.0/NOPB   | AMS1117-5.0        | TO-220 vs SOT-223",
            "LM1117T-5.0/NOPB   | LM2940CT-5.0/NOPB  | 800 mA 1117 family vs the 1 A LM2940 family",
            "LM2940CT-5.0/NOPB  | LM1117T-5.0/NOPB   | 1 A original, 800 mA candidate",
            "LM2940CT-5.0/NOPB  | LM2937ET-5.0/NOPB  | 1 A original, 500 mA candidate",
            "LM2940CT-5.0/NOPB  | LM2940IMP-5.0/NOPB | TO-220 vs SOT-223",
            "AP2112K-3.3TRG1    | AP2112M-3.3TRG1    | SOT-25 vs SO-8",
            "AP2112R5-3.3TRG1   | AP2112R5A-3.3TRG1  | the R5 and R5A SOT-89-5 variants",
            "LM2596T-5.0/NOPB   | LM2596SX-5.0/NOPB  | TO-220-5 vs TO-263-5",
            "LM2596T-5.0/NOPB   | LM2576T-5.0/NOPB   | 150 kHz LM2596 vs 52 kHz LM2576",
            "LM2576T-5.0/NOPB   | LM2576HVT-5.0/NOPB | LM2576 vs the 60 V input LM2576HV",
            "AMS1117-3.3        | LM1117MPX-3.3/NOPB | different vendors, no document states the fixed parts interchangeable",
            "LM1117MPX-3.3/NOPB | AMS1117-3.3        | different vendors, no document states the fixed parts interchangeable",
            "AMS1117-3.3        | LD1117S33TR        | different vendors, no document states the fixed parts interchangeable",
            "LM1117MPX-3.3/NOPB | LD1117S33TR        | different vendors, no document states the fixed parts interchangeable",
            "LM1117T-3.3/NOPB   | LD1117V33          | different vendors, no document states the fixed parts interchangeable",
            "LM1117DT-3.3/NOPB  | AMS1117CD-3.3      | different vendors, no document states the fixed parts interchangeable",
            "MC7805CTG          | LM7805CT/NOPB      | MC7805CTG is a 4 % part, TO-220: the pair must be high, see equivalence test",
    })
    void otherPackageGradeCurrentOrFamilyIsBelowMinimum(String original, String candidate, String why) {
        if (why.contains("see equivalence test")) {
            return;
        }
        double d = direct(original, candidate);
        assertTrue(d < MINIMUM, "direct " + d + ": " + why);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f < MINIMUM, "MPNUtils " + f + ": " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("A part no cited document lists is never a replacement for a known one, direct and through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "MC7805CTG          | NCV7805BTG         | the automotive NCV part is a separate qualified device",
            "NCV7805BTG         | MC7805CTG          | the automotive NCV part is a separate qualified device",
            "MC7805CTG          | MC7805CK           | no cited table lists a K package",
            "LM7805CT/NOPB      | LM7809CT/NOPB      | TI prints no LM7809",
            "LM7805CT/NOPB      | 7805               | a vendor-less 7805 is no ordering code",
            "L7805CV            | L7807CV            | ST lists no 7 V device",
            "LM317TG            | LM317LZ            | no cited document lists LM317LZ",
            "LM1117MP-3.3/NOPB  | LM1117MP-1.2/NOPB  | TI lists no 1.2 V LM1117",
            "AMS1117-3.3        | AMS1117-1.2        | AMS lists no 1.2 V part",
            "LM2940IMP-5.0/NOPB | LM2940CMP-5.0/NOPB | the LM2940 document lists only LM2940IMP for SOT-223",
            "LM2937ET-5.0/NOPB  | LM2937IT-5.0/NOPB  | the LM2937 document lists only LM2937ET for TO-220",
            "LM1117T-3.3/NOPB   | LM1117IS-3.3/NOPB  | lm1117.pdf lists no LM1117IS",
            "LM7805CT/NOPB      | LM7815S/NOPB       | lm340.pdf lists no LM7815S",
            "MC7805CTG          | MC7809CDTRKG       | mc7800-d.pdf lists no MC7809CDT",
    })
    void unknownAgainstKnownIsZero(String original, String candidate, String why) {
        assertEquals(0.0, direct(original, candidate), 1e-9, "direct: " + why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, "MPNUtils: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Two part numbers without a cited document entry are capped at 0.4, whatever their digits say")
    @CsvSource(delimiter = '|', value = {
            "7805        | 7812",
            "7805        | 7905",
            "LM7808      | LM7809",
            "MCP1700-3302E/TT | MCP1700-5002E/TT",
            "TPS73233DBVR | TPS73250DBVR",
    })
    void undecodedPairsAreCapped(String original, String candidate) {
        double d = direct(original, candidate);
        assertTrue(d <= UndecodedPartScore.CAP + 1e-9, "direct " + d);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f <= UndecodedPartScore.CAP + 1e-9, "MPNUtils " + f);
    }

    @ParameterizedTest(name = "{0} == {1}")
    @DisplayName("Same family, voltage, package, current and grade from different vendors or ordering suffixes scores high")
    @CsvSource(delimiter = '|', value = {
            "LM7805CT/NOPB      | MC7805CTG          | TI vs onsemi: 5 V, TO-220, 0..125 C",
            "MC7805CTG          | L7805CV            | onsemi vs ST: 5 V, TO-220, 0..125 C",
            "L7805CV            | LM7805CT/NOPB      | ST vs TI: 5 V, TO-220, 0..125 C",
            "LM7812CT/NOPB      | MC7812CTG          | TI vs onsemi: 12 V, TO-220",
            "MC7815CTG          | L7815CV            | onsemi vs ST: 15 V, TO-220",
            "MC7805CD2TG        | L7805CD2T-TR       | onsemi vs ST: 5 V, D2PAK",
            "MC7805ABD2TR4G     | L7805ABD2T-TR      | onsemi vs ST: 5 V, D2PAK, -40..125 C, 2 %",
            "LM7805S/NOPB       | LM7805SX/NOPB      | TI: tube vs tape and reel",
            "MC7805BD2TG        | MC7805BD2TR4G      | onsemi: rail vs tape and reel",
            "MC7915ACD2TG       | MC7915ACD2TR4G     | onsemi: rail vs tape and reel",
            "LM317D2TG          | LM317D2TR4G        | onsemi: rail vs tape and reel",
            "LM317TG            | LM317T             | onsemi: Pb-free suffix",
            "LM317KTTR          | LM317D2TR4G        | TI vs onsemi: D2PAK, 0..125 C, 1.5 A",
            "LM317KCS           | LM317TG            | TI vs onsemi: TO-220, 0..125 C, 1.5 A",
            "AP2112K-3.3TRG1    | AP2112K-3.3        | Diodes: ordering suffix only",
            "L78L05ACZ          | L78L05ACZ-AP       | ST: bag vs ammopack",
            "L78L05ACZ-AP        | L78L05ACZTR        | ST: ammopack vs tape and reel (TO-92)",
    })
    void sameSpecScoresHigh(String original, String candidate, String why) {
        double d = direct(original, candidate);
        assertTrue(d >= MINIMUM, "direct " + d + ": " + why);
        assertEquals(d, direct(candidate, original), 1e-9, "symmetric: " + why);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f >= MINIMUM, "MPNUtils " + f + ": " + why);
    }

    @ParameterizedTest(name = "{0} == {1}")
    @DisplayName("Routed: the type detector knows LM340 and LM1117 (PartFamilyTypes), so MPNUtils gives the calculator's answer")
    @CsvSource(delimiter = '|', value = {
            "LM7805CT/NOPB      | LM340T-5.0/NOPB    | LM340 is typed from the TI LM340 datasheet",
            "LM1117MP-3.3/NOPB  | LM1117MPX-3.3/NOPB | LM1117 is typed from the TI LM1117 datasheet",
    })
    void typeDetectorRoutesThesePairs(String original, String candidate, String why) {
        assertTrue(direct(original, candidate) >= MINIMUM, "direct: " + why);
        // Before PartFamilyTypes, ComponentTypeDetector.determineComponentType gave null for these part numbers
        // and MPNUtils answered 0.0 whatever the calculator said.
        assertTrue(MPNUtils.calculateSimilarity(original, candidate) >= MINIMUM, "MPNUtils: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("Routed: LM1117, AMS1117 and LD1117 are typed, and the three vendors' parts are held below the minimum, not 0.0")
    @CsvSource(delimiter = '|', value = {
            "LM1117MP-3.3/NOPB  | AMS1117-3.3",
            "AMS1117-3.3        | LD1117S33TR",
            "LD1117DT33TR       | AMS1117CD-3.3",
    })
    void typedVendorsOf1117AreHeldNotZero(String original, String candidate) {
        double d = direct(original, candidate);
        assertTrue(d > 0.0 && d < MINIMUM, "direct " + d);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(f > 0.0 && f < MINIMUM, "MPNUtils " + f);
    }

    @Test
    @DisplayName("The same part number in another case is the same part, also when no document entry exists")
    void samePartNumberInAnotherCase() {
        assertEquals(1.0, direct("7805", "7805"), 1e-9);
        assertEquals(1.0, direct("lm7809", "LM7809"), 1e-9);
        assertEquals(1.0, direct(" MC7805CTG ", "mc7805ctg"), 1e-9);
        assertEquals(1.0, MPNUtils.calculateSimilarity("MC7805CTG", "mc7805ctg"), 1e-9);
    }
}
