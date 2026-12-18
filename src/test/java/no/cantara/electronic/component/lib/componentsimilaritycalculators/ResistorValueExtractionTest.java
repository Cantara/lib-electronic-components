package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.PatternRegistry;
import no.cantara.electronic.component.lib.similarity.config.SimilarityProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Resistors with different resistance values must not score as equivalent,
 * and resistors with the same value written in different manufacturers' formats must.
 * Part numbers are built from the manufacturers' published numbering schemes.
 */
class ResistorValueExtractionTest {

    private static final double NOT_EQUIVALENT_BELOW = 0.5;
    private static final double EQUIVALENT_AT_LEAST = 0.9;

    private ResistorSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new ResistorSimilarityCalculator();
        registry = new PatternRegistry();
    }

    private double score(String a, String b) {
        return calculator.calculateSimilarity(a, b, registry);
    }

    @ParameterizedTest(name = "{0} vs {1} is not equivalent")
    @DisplayName("Different resistance values score low")
    @CsvSource({
            // Yageo RC: 1k vs 47k, 100 ohm vs 100k, 4.7k vs 10k, 0 ohm vs 10k
            "RC0603FR-071KL,   RC0603FR-0747KL",
            "RC0603FR-07100RL, RC0603FR-07100KL",
            "RC0603FR-074K7L,  RC0603FR-0710KL",
            "RC0603FR-070RL,   RC0603FR-0710KL",
            // Vishay CRCW
            "CRCW06034K70FKEA, CRCW060310K0FKEA",
            "CRCW0603100RFKEA, CRCW06031K00FKEA",
            "CRCW06031M00FKEA, CRCW060310K0FKEA",
            // Panasonic ERJ with 4-digit and 3-digit codes
            "ERJ-3EKF1002V,    ERJ-3EKF1003V",
            "ERJ-3GEYJ103V,    ERJ-3GEYJ104V",
    })
    void differentValuesAreNotEquivalent(String a, String b) {
        double s = score(a.trim(), b.trim());
        assertTrue(s < NOT_EQUIVALENT_BELOW, a + " vs " + b + " scored " + s);
    }

    @ParameterizedTest(name = "{0} vs {1} is the same value")
    @DisplayName("Same resistance value written in different manufacturers' formats scores high")
    @CsvSource({
            "CRCW060310K0FKEA, RC0603FR-0710KL",
            "CRCW06034K70FKEA, RC0603FR-074K7L",
            "CRCW0603100RFKEA, RC0603FR-07100RL",
            "CRCW06031M00FKEA, RC0603FR-071ML",
    })
    void sameValueIsEquivalent(String a, String b) {
        double s = score(a.trim(), b.trim());
        assertTrue(s >= EQUIVALENT_AT_LEAST, a + " vs " + b + " scored " + s);
    }

    @Test
    @DisplayName("A part number from an unknown format is not scored as equivalent to another one")
    void unknownFormatIsNotEquivalent() {
        double s = score("XYZ-1234-A", "XYZ-5678-B");
        assertTrue(s < NOT_EQUIVALENT_BELOW, "scored " + s);
    }

    @Test
    @DisplayName("Different case sizes are not the same part, even with the same value")
    void differentCaseSizes() {
        // 0603 vs 0805: not accepted as a form/fit/function replacement
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("CRCW060310K0FKEA", "ERJ-6ENF1002V")));
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("RC0603FR-0710KL", "RC0805FR-0710KL")));
    }

    @Test
    @DisplayName("Low-resistance Panasonic parts keep their value")
    void lowResistance() {
        assertTrue(score("ERJ-8RQFR102V", "ERJ-8ENF1001V") < NOT_EQUIVALENT_BELOW);       // 0.102 ohm vs 1 kohm
        assertTrue(score("ERJ2BWGR047X", "ERJ2BWGR047X") >= EQUIVALENT_AT_LEAST);
    }

    @Test
    @DisplayName("Part numbers in a format we cannot decode never score above the cap")
    void undecodedNeverAboveCap() {
        double samePartOtherPackaging = score("XYZ-1234-A", "XYZ-1234-B");
        assertTrue(samePartOtherPackaging > 0.0 && samePartOtherPackaging <= UndecodedPartScore.CAP,
                "scored " + samePartOtherPackaging);
        assertTrue(score("XYZ-1234-A", "QQQ-9999-Z") < samePartOtherPackaging);
    }

    @Test
    @DisplayName("Case size codes are not read as resistance values")
    void caseSizeIsNotTheValue() {
        // Same case size 0603, different values: must differ, which fails if the size code is read as the value
        assertTrue(score("RC0603FR-0733KL", "RC0603FR-07330KL") < NOT_EQUIVALENT_BELOW);
    }

    @Test
    @DisplayName("Identical part numbers score 1.0")
    void identicalPartNumbers() {
        assertEquals(1.0, score("CRCW060310K0FKEA", "CRCW060310K0FKEA"), 1e-9);
        assertEquals(1.0, score("RC0603FR-0710KL", "RC0603FR-0710KL"), 1e-9);
    }
}
