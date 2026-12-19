package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Diode pairs that look alike but are not interchangeable, and pairs that are.
 *
 * <p>Every pair is asserted at two levels: the calculator called directly and the facade
 * {@link MPNUtils#calculateSimilarity(String, String)}. The first argument is the original part, the second the
 * candidate replacement. The ratings are from the manufacturer documents cited in {@link DiodePartNumberDecoder}.</p>
 */
class DiodeHostilePairTest {

    /** A score below this is not accepted as a drop-in replacement. */
    private static final double MINIMUM = SimilarityProfile.REPLACEMENT.getMinimumScore();

    private final DiodeSimilarityCalculator calculator = new DiodeSimilarityCalculator();
    private final PatternRegistry registry = new PatternRegistry();

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            // Schottky rectifiers, onsemi 1N5817/D: VRRM 20 / 30 / 40 V
            "1N5819 | 1N5817 | 40 V Schottky replaced by a 20 V one",
            "1N5819 | 1N5818 | 40 V Schottky replaced by a 30 V one",
            "1N5818RLG | 1N5817G | 30 V replaced by 20 V, onsemi ordering suffixes",
            "1N5822 | 1N5820 | 40 V 3 A Schottky replaced by a 20 V one (onsemi 1N5820/D)",
            // Small-signal Schottky, Vishay BAT46 (100 V, 150 mA) and BAT42/BAT43 (30 V, 200 mA)
            "BAT46 | BAT43 | 100 V replaced by 30 V",
            "BAT43 | BAT46 | 200 mA replaced by 150 mA",
            "BAT46-TR | BAT42-TR | 100 V replaced by 30 V, Vishay ordering codes",
            // Ultrafast rectifiers, onsemi MUR120/D (MUR160 600 V), MUR180E/D (MUR1100E 1000 V)
            "MUR160 | MUR120 | 600 V replaced by 200 V",
            "MUR1100E | MUR160 | 1000 V replaced by 600 V",
            "MUR460 | MUR420 | 600 V replaced by 200 V (onsemi MUR420/D)",
            "MUR860 | MUR820 | 600 V replaced by 200 V (onsemi MUR820/D)",
            "MUR160 | MUR1100 | MUR1100 without E is in no onsemi document: unknown",
            "MUR1100 | MUR160 | MUR1100 without E is in no onsemi document: unknown",
            "UF4007 | UF4001 | 1000 V replaced by 50 V (Vishay UF4001)",
            // Standard rectifiers, onsemi 1N4001/D and 1N5400/D
            "1N4007 | 1N4001 | 1000 V replaced by 50 V",
            "1N4004 | 1N4002 | 400 V replaced by 100 V",
            "1N5408 | 1N5401 | 1000 V replaced by 100 V",
            "1N5408 | 1N4007 | 3 A replaced by 1 A",
            "RL207 | RL201 | 1000 V replaced by 50 V (MCC RL201 THRU RL207)",
            "RL207 | 1N4007 | 2 A replaced by 1 A",
            // Function differs
            "1N4148 | 1N4007 | signal diode replaced by a rectifier",
            "1N4007 | 1N4148 | rectifier replaced by a signal diode",
            "1N4007 | 1N5819 | standard rectifier replaced by a Schottky",
            "1N4007 | UF4007 | function differs (standard and ultrafast recovery)",
            "1N4148 | BAT42 | signal diode replaced by a Schottky",
            // Zener voltage is in the type number
            "1N4733A | 1N4742A | 5.1 V zener replaced by 12 V (Vishay 1N4728A)",
            "1N4742A | 1N4733A | 12 V zener replaced by 5.1 V",
            "1N5231B | 1N5242B | 5.1 V zener replaced by 12 V (Vishay 1N5221)",
            "1N5242B | 1N5231B | 12 V zener replaced by 5.1 V",
            "BZX84C5V1 | BZX84C12 | 5.1 V zener replaced by 12 V (onsemi BZX84C2V4LT1/D)",
            "BZX84C12LT1G | BZX84C5V1LT1G | 12 V zener replaced by 5.1 V",
            "BZX84C3V3 | BZX84C3V6 | 3.3 V zener replaced by 3.6 V (Diodes Inc. BZX84C2V4 - BZX84C51)",
            "BZX55C3V3 | BZX55C5V1 | 3.3 V zener replaced by 5.1 V (Vishay BZX55)",
            "BZX85C5V1 | BZX85C12 | 5.1 V zener replaced by 12 V (Vishay BZX85)",
            "1N4733A | 1N4007 | zener replaced by a rectifier",
            "1N4733A | 1N4001 | zener replaced by a rectifier",
            // Decoded against a part number no cited document covers
            "1N4007 | 1N4007W | suffix W is in no cited document",
            "1N4148 | 1N4148WS | other package, not decoded",
            "1N4733A | 1N4733 | the Vishay document lists only the A types: the other side is unknown",
            "BZX84C5V1 | BZX84-C5V1 | hyphenated form not decoded (Nexperia document could not be read)",
    })
    void criticalMismatchScoresZero(String original, String candidate, String why) {
        assertEquals(0.0, calculator.calculateSimilarity(original, candidate, registry), 1e-9,
                "calculator: " + original + " -> " + candidate + " (" + why + ")");
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9,
                "facade: " + original + " -> " + candidate + " (" + why + ")");
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            // Diodes Inc. BAT54 /A /C /S: single, common anode, common cathode, series in the same SOT-23 body
            "BAT54A | BAT54S | common anode replaced by series pair",
            "BAT54S | BAT54A | series pair replaced by common anode",
            "BAT54C | BAT54S | common cathode replaced by series pair",
            "BAT54 | BAT54S | single diode replaced by series pair",
            "BAT54S | BAT54 | series pair replaced by a single diode",
            // Same ratings or better, other package
            "1N5819 | 1N5822 | DO-41 replaced by DO-201AD",
            "1N4007 | 1N5408 | DO-41 replaced by DO-201AD",
            "1N4007 | RL207 | DO-41 replaced by DO-15 (MCC RL201 THRU RL207: 2 A, DO-15)",
            "1N4001 | RL201 | DO-41 replaced by DO-15",
            "1N5231B | 1N4733A | DO-35 replaced by DO-41, same 5.1 V",
            "BZX55C5V1 | BZX85C5V1 | DO-35 replaced by DO-41, same 5.1 V",
    })
    void packageOrPinoutMismatchStaysBelowTheMinimum(String original, String candidate, String why) {
        double direct = calculator.calculateSimilarity(original, candidate, registry);
        double facade = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(direct < MINIMUM, "calculator: " + original + " -> " + candidate + " (" + why + ") was " + direct);
        assertTrue(facade < MINIMUM, "facade: " + original + " -> " + candidate + " (" + why + ") was " + facade);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            // No manufacturer document was read for these families: nothing is known, so never "equivalent"
            "BAV21 | BAV20 | BAV2x not decoded",
            "BZX79C6V2 | BZX79C5V1 | BZX79 not decoded",
            "1N4148W | 1N4148WS | SMD 1N4148 variants not decoded",
            "SS14 | SS16 | SS1x not decoded",
            "MUR1520 | MUR1560 | MUR15xx not decoded",
            "1N914A | 1N914B | 1N914 A and B grades not decoded",
            "BAT85 | BAT86 | BAT8x not decoded",
            "1N4733 | 1N4737 | 1N47xx without the A not decoded",
            "BZX84-C5V1 | BZX84-C12 | hyphenated BZX84 form not decoded",
            "BZT52C5V1 | BZT52C12 | BZT52 not decoded",
    })
    void undecodedFamiliesAreCapped(String original, String candidate, String why) {
        double direct = calculator.calculateSimilarity(original, candidate, registry);
        double facade = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(direct <= UndecodedPartScore.CAP + 1e-9,
                "calculator: " + original + " -> " + candidate + " (" + why + ") was " + direct);
        assertTrue(facade <= UndecodedPartScore.CAP + 1e-9,
                "facade: " + original + " -> " + candidate + " (" + why + ") was " + facade);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            // Same part, documented ordering suffix
            "1N4007 | 1N4007G | onsemi Pb-free",
            "1N4007 | 1N4007RL | onsemi tape and reel",
            "1N4007RLG | 1N4007 | onsemi tape and reel, Pb-free",
            "1N4007 | 1N4007-E3/54 | Vishay ordering code",
            "1N4007 | 1N4007-T | Diodes Inc. tape and reel",
            "1N5819 | 1N5819RLG | onsemi",
            "1N5819 | 1N5819-E3/73 | Vishay",
            "1N5408 | 1N5408G | onsemi",
            "1N4148 | 1N4148TR | onsemi / Vishay tape and reel",
            "1N4148 | 1N4148-T50A | onsemi ammo",
            "1N914 | 1N914TR | onsemi",
            "MUR160 | MUR160RLG | onsemi",
            "MUR1100E | MUR1100ERLG | onsemi",
            "UF4007 | UF4007-E3/54 | Vishay",
            "BAT42 | BAT42-TR | Vishay",
            "BAT46 | BAT46-TAP | Vishay",
            "BAT54S | BAT54S-7-F | Diodes Inc.",
            "BAT54S-7-F | BAT54SLT1G | Diodes Inc. and onsemi, both series pair in SOT-23, 30 V, 200 mA",
            "1N4733A | 1N4733A-TR | Vishay",
            "1N5231B | 1N5231B-TR | Vishay",
            "BZX55C5V1 | BZX55C5V1-TR | Vishay",
            "BZX84C5V1LT1G | BZX84C5V1-7-F | onsemi and Diodes Inc. ordering forms of BZX84C5V1",
            "BZX84C5V1 | BZX84C5V1-7-F | Diodes Inc. ordering form",
            "BZX84C5V1LT1G | BZX84B5V1LT1G | onsemi 5 % grade replaced by the 2 % grade of the same 5.1 V type",
            "bzx84c5v1 | BZX84C5V1 | case",
            // Documented equivalents
            "1N4148 | 1N914 | one onsemi data sheet, same maximum ratings",
            "1N914 | 1N4148 | one onsemi data sheet, same maximum ratings",
            "1N4733A | BZX85C5V1 | Vishay: 5.1 V, 1.3 W, DO-41",
            "1N5231B | BZX55C5V1 | Vishay: 5.1 V, 500 mW, DO-35",
            // A higher voltage rating in the same series and package is accepted
            "1N4001 | 1N4007 | 50 V replaced by 1000 V",
            "1N4001 | 1N4002 | 50 V replaced by 100 V",
            "1N5817 | 1N5819 | 20 V replaced by 40 V",
            "MUR120 | MUR160 | 200 V replaced by 600 V",
            "MUR160 | MUR1100E | 600 V replaced by 1000 V",
            "BAT42 | BAT43 | same ratings (Vishay BAT42, BAT43)",
            "1N5401 | 1N5408 | 100 V replaced by 1000 V",
            "RL201 | RL207 | 50 V replaced by 1000 V",
            "RL207 | RL207-TP | MCC tape and reel",
    })
    void equivalentPartsStayHigh(String original, String candidate, String why) {
        double direct = calculator.calculateSimilarity(original, candidate, registry);
        double facade = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(direct >= 0.9, "calculator: " + original + " -> " + candidate + " (" + why + ") was " + direct);
        assertTrue(facade >= 0.9, "facade: " + original + " -> " + candidate + " (" + why + ") was " + facade);
    }
}
