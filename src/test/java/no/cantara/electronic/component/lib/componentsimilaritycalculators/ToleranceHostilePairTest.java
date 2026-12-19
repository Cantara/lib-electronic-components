package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resistor and capacitor pairs that differ only (or also) in the tolerance letter of the part number.
 *
 * <p>The first argument is the original part, the second the candidate replacement. A replacement with a
 * tighter or equal tolerance is accepted, a looser one is not. The tolerance letters are from the manufacturer
 * documents cited in {@link ResistorValueExtractor} and {@link CapacitorPartNumberDecoder}; the pairs marked
 * "truth" are rows of {@code truth/truth-pairs.tsv} (which carry their own source URL).</p>
 */
class ToleranceHostilePairTest {

    private static final double MINIMUM = SimilarityProfile.REPLACEMENT.getMinimumScore();

    private final ResistorSimilarityCalculator resistors = new ResistorSimilarityCalculator();
    private final CapacitorSimilarityCalculator capacitors = new CapacitorSimilarityCalculator();
    private final PatternRegistry registry = new PatternRegistry();

    /** Replacement is looser than the original: critical for a resistor, so exactly 0.0. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "CRCW0603562RFKEA | CRCW0603562RJNEA | truth: Vishay 1% replaced by 5%",
            "CRCW0805562RFKEA | CRCW0805562RJNEA | Vishay 1% replaced by 5%, 0805",
            "RC0603FR-0756RL | RC0603JR-0756RL | truth: Yageo 1% replaced by 5%",
            "ERJ-3EKF1002V | ERJ-3GEYJ103V | truth: Panasonic 1% replaced by 5%, same 10k",
            "ERJ-3RBD1002V | ERJ-3EKF1002V | Panasonic 0.5% replaced by 1%",
            "ERJ-3RBD1002V | ERJ-3GEYJ103V | Panasonic 0.5% replaced by 5%",
            "CRCW0603562RFKEA | RC0603JR-07562RL | cross vendor: Vishay 1% replaced by Yageo 5%",
            "RC0603FR-07562RL | ERJ-3GEYJ562V | cross vendor: Yageo 1% replaced by Panasonic 5%",
    })
    void resistorLooserToleranceIsZero(String original, String replacement, String why) {
        assertEquals(0.0, resistors.calculateSimilarity(original, replacement, registry), why);
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, replacement), why + " (facade)");
    }

    /** Replacement is tighter than the original, everything else the same: accepted. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "CRCW0603562RJNEA | CRCW0603562RFKEA | Vishay 5% replaced by 1%",
            "RC0603JR-0756RL | RC0603FR-0756RL | Yageo 5% replaced by 1%",
            "ERJ-3GEYJ103V | ERJ-3EKF1002V | Panasonic 5% replaced by 1%",
            "ERJ-3EKF1002V | ERJ-3RBD1002V | Panasonic 1% replaced by 0.5%",
            "CRCW0603562RJNEA | RC0603FR-07562RL | cross vendor: Vishay 5% replaced by Yageo 1%",
            "CRCW0603562RFKEA | RC0603FR-07562RL | cross vendor, same 1%",
    })
    void resistorTighterOrEqualToleranceIsAccepted(String original, String replacement, String why) {
        assertTrue(resistors.calculateSimilarity(original, replacement, registry) >= MINIMUM, why);
    }

    /** A tolerance letter that no cited document lists is unreadable; it is a mismatch where the other part reads it. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "ERJ-3EKG1002V | ERJ-3EKF1002V | unlisted letter G against F",
            "ERJ-3EKF1002V | ERJ-3EKG1002V | F against unlisted letter G",
            "CRCW0603562RFKEA | CRCW0603562RZKEA | unlisted letter Z (jumper) against F",
            "RC0603FR-0756RL | RC0603GR-0756RL | unlisted letter G against F",
    })
    void resistorUnreadableToleranceAgainstReadableIsZero(String original, String replacement, String why) {
        assertEquals(0.0, resistors.calculateSimilarity(original, replacement, registry), why);
    }

    /** A bare value carries no tolerance; against a full part number that reads one it is a mismatch. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "562R | CRCW0603562RFKEA | bare value against Vishay",
            "CRCW0603562RFKEA | 562R | Vishay against bare value",
    })
    void resistorBareValueAgainstPartNumberIsZero(String original, String replacement, String why) {
        assertEquals(0.0, resistors.calculateSimilarity(original, replacement, registry), why);
    }

    /** Capacitor: a looser replacement is held below the profile minimum (tolerance is HIGH, not critical). */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "C0805C104K5RACTU | C0805C104M5RACTU | truth: KEMET 10% replaced by 20%",
            "C0805C104J5RACTU | C0805C104K5RACTU | KEMET 5% replaced by 10%",
            "C0805C104J5RACTU | C0805C104M5RACTU | KEMET 5% replaced by 20%",
            "GRM188B11H102KA01D | GRM188B11H102MA01D | truth: Murata 10% replaced by 20%",
            "GRM188B11H102JA01D | GRM188B11H102KA01D | Murata 5% replaced by 10%",
            "GRM188B11H102FA01D | GRM188B11H102JA01D | Murata 1% replaced by 5%",
            "GRM188B11H102GA01D | GRM188B11H102KA01D | Murata 2% replaced by 10%",
    })
    void capacitorLooserToleranceIsNotADropIn(String original, String replacement, String why) {
        double score = capacitors.calculateSimilarity(original, replacement, registry);
        assertTrue(score < MINIMUM, why + " scored " + score);
        assertTrue(score > 0.0, why + ": still the same value, size and voltage, not critical");
        assertTrue(MPNUtils.calculateSimilarity(original, replacement) < MINIMUM, why + " (facade)");
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "C0805C104M5RACTU | C0805C104K5RACTU | KEMET 20% replaced by 10%",
            "C0805C104K5RACTU | C0805C104J5RACTU | KEMET 10% replaced by 5%",
            "GRM188B11H102MA01D | GRM188B11H102KA01D | Murata 20% replaced by 10%",
            "GRM188B11H102KA01D | GRM188B11H102FA01D | Murata 10% replaced by 1%",
    })
    void capacitorTighterToleranceIsAccepted(String original, String replacement, String why) {
        assertTrue(capacitors.calculateSimilarity(original, replacement, registry) >= MINIMUM, why);
    }

    /** A letter the part's own table does not list (Murata R, KEMET F on X7R) is unreadable: a mismatch against a readable one. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "GRM188B11H102RA01D | GRM188B11H102KA01D | Murata R (individual standards) against K",
            "GRM188B11H102KA01D | GRM188B11H102RA01D | Murata K against R",
            "C0805C104F5RACTU | C0805C104K5RACTU | KEMET X7R table lists no F against K",
    })
    void capacitorUnreadableToleranceAgainstReadableIsNotADropIn(String original, String replacement, String why) {
        assertTrue(capacitors.calculateSimilarity(original, replacement, registry) < MINIMUM, why);
    }

    /** pF tolerances are compared as a percentage of the capacitance: 0.25 pF on 10 pF (2.5 %) is tighter than 10 %. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "GRM1555C1H100KA01D | C0402C100C5GACTU | Murata 10 pF 10 % replaced by KEMET 0.25 pF (2.5 %)",
            "GRM1555C1H100KA01D | GRM1555C1H100CA01D | Murata 10 pF 10 % replaced by 0.25 pF (2.5 %)",
    })
    void capacitorPicofaradToleranceIsComparedAsPercent(String original, String replacement, String why) {
        assertTrue(capacitors.calculateSimilarity(original, replacement, registry) >= MINIMUM, why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "GRM1555C1H100CA01D | GRM1555C1H100KA01D | Murata 0.25 pF (2.5 %) replaced by 10 %",
            "GRM1555C1H1R0JA01D | GRM1555C1H1R0DA01D | Murata 1 pF 5 % replaced by 0.5 pF (50 %)",
    })
    void capacitorPicofaradLooserIsNotADropIn(String original, String replacement, String why) {
        assertTrue(capacitors.calculateSimilarity(original, replacement, registry) < MINIMUM, why);
    }

    /** Same tolerance, packaging code only: nothing moves. */
    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @CsvSource(delimiter = '|', value = {
            "C0805C104K5RACTU | C0805C104K5RAC7210 | KEMET packaging only",
            "GRM188B11H102KA01D | GRM188B11H102KA01J | Murata packaging only",
            "GRM188B11H102RA01D | GRM188B11H102RA01J | Murata unreadable on both sides, packaging only",
    })
    void sameToleranceIsUnchanged(String original, String replacement, String why) {
        assertTrue(capacitors.calculateSimilarity(original, replacement, registry) >= MINIMUM, why);
    }
}
