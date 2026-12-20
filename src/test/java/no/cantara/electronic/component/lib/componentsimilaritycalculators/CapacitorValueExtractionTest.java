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
 * Capacitors with different capacitance, a lower voltage rating or another dielectric must not score as
 * interchangeable. Part numbers are built from the manufacturers' published numbering schemes.
 *
 * <p>"Not interchangeable" means the score is below the minimum of the REPLACEMENT profile, the library's own
 * acceptance threshold. A mismatch on a mandatory spec (capacitance, voltage, dielectric) gives 0.0; a case size
 * mismatch is held just below the threshold.</p>
 */
class CapacitorValueExtractionTest {

    private CapacitorSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new CapacitorSimilarityCalculator();
        registry = new PatternRegistry();
    }

    private double score(String original, String candidate) {
        return calculator.calculateSimilarity(original.trim(), candidate.trim(), registry);
    }

    @ParameterizedTest(name = "{0} vs {1} has different capacitance")
    @DisplayName("Different capacitance scores low")
    @CsvSource({
            // Murata GRM: 100 nF vs 1 uF, vs 10 nF, vs 100 pF
            "GRM188R71H104KA93D, GRM188R71H105KA12D",
            "GRM188R71H104KA93D, GRM188R71H103KA01D",
            "GRM188R71H104KA93D, GRM1885C1H101JA01D",
            // KEMET C-series
            "C0603C104K5RACTU,   C0603C105K5RACTU",
            "C0603C104K5RACTU,   C0603C103K5RACTU",
            // across vendors
            "GRM188R71H104KA93D, C0603C105K5RACTU",
            "C0603C104K5RACTU,   GRM188R71H474KA12D",
    })
    void differentCapacitanceIsNotEquivalent(String a, String b) {
        double s = score(a, b);
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(s), a + " vs " + b + " scored " + s);
    }

    @Test
    @DisplayName("The same capacitor from two vendors scores high")
    void sameCapacitorAcrossVendors() {
        // 100 nF, 50 V, X7R, 0603
        double s = score("GRM188R71H104KA93D", "C0603C104K5RACTU");
        assertTrue(s >= 0.9, "scored " + s);
        assertTrue(SimilarityProfile.REPLACEMENT.meetsThreshold(s));
    }

    @Test
    @DisplayName("A lower voltage rating is not an acceptable replacement, a higher one is")
    void voltageDirection() {
        double same = score("GRM188R71H104KA93D", "GRM188R71H104KA93D");
        double lowerVoltageReplacement = score("GRM188R71H104KA93D", "GRM188R71C104KA93D");   // 50 V -> 16 V
        double higherVoltageReplacement = score("GRM188R71C104KA93D", "GRM188R71H104KA93D"); // 16 V -> 50 V
        assertEquals(1.0, same, 1e-9);
        assertEquals(0.0, lowerVoltageReplacement, 1e-9, "50 V -> 16 V");
        assertTrue(higherVoltageReplacement >= 0.95, "16 V -> 50 V scored " + higherVoltageReplacement);
    }

    @Test
    @DisplayName("X7R and X5R are not the same dielectric")
    void dielectricMismatch() {
        double x7rVsX5r = score("GRM188R71H104KA93D", "GRM188R61H104KA93D");
        assertEquals(0.0, x7rVsX5r, 1e-9, "X7R vs X5R");
    }

    @Test
    @DisplayName("Different case sizes are not the same part, even with the same value and voltage")
    void differentCaseSizes() {
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("C0603C104K5RACTU", "C0402C104K5RACTU")));
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("GRM188R71H104KA93D", "GRM21BR71H104KA01L")));
    }

    @Test
    @DisplayName("Sub-10 pF KEMET values keep their magnitude")
    void kemetSubTenPicofarad() {
        // both 1.0 pF 50 V C0G 0603; the Murata B (0.1 pF) replacement is tighter than the KEMET C (0.25 pF)
        assertEquals(1.0, score("C0603C109C5GACTU", "GRM1885C1H1R0BA01D"), 0.01);
        assertTrue(score("C0603C109C5GACTU", "GRM1885C1H1R0BA01D") >= 0.75);
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("C0603C109C5GACTU", "C0603C229C5GACTU")));
    }

    @Test
    @DisplayName("Part numbers in a format we cannot decode never score above the cap, and are not 0 when nearly identical")
    void undecodedNeverAboveCap() {
        double samePartOtherPackaging = score("CC0603KRX7R9BB104", "CC0603KRX7R9BB10X");   // Yageo CC: not decoded (document not readable)
        assertTrue(samePartOtherPackaging > 0.0 && samePartOtherPackaging <= UndecodedPartScore.CAP,
                "scored " + samePartOtherPackaging);
    }

    @Test
    @DisplayName("A part number from an unknown format is not scored as equivalent to another one")
    void unknownFormat() {
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("XYZ-104K-A", "XYZ-105K-B")));
    }

    @Test
    @DisplayName("Case size codes in the part number are not read as the capacitance")
    void caseSizeIsNotTheValue() {
        // Same size code 188 and same 0603, values 100 nF and 1 uF differ
        assertFalse(SimilarityProfile.REPLACEMENT.meetsThreshold(score("GRM188R71H104KA93D", "GRM188R71H105KA93D")));
    }
}
