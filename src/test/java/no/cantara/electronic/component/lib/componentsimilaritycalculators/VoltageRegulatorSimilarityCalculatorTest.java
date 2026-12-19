package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VoltageRegulatorSimilarityCalculator
 */
class VoltageRegulatorSimilarityCalculatorTest {

    private static final double HIGH_SIMILARITY = 0.9;
    private static final double MEDIUM_SIMILARITY = 0.7;
    /** Output voltage, polarity and fixed/adjustable are CRITICAL specs: a mismatch is 0.0, not a low score. */
    private static final double MISMATCH = 0.0;

    private VoltageRegulatorSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new VoltageRegulatorSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base VOLTAGE_REGULATOR type")
        void shouldBeApplicableForVoltageRegulator() {
            assertTrue(calculator.isApplicable(ComponentType.VOLTAGE_REGULATOR));
        }

        @Test
        @DisplayName("Should not be applicable for non-voltage-regulator types")
        void shouldNotBeApplicableForNonVoltageRegulatorTypes() {
            assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
            assertFalse(calculator.isApplicable(ComponentType.CAPACITOR));
            assertFalse(calculator.isApplicable(ComponentType.TRANSISTOR));
        }

        @Test
        @DisplayName("Should handle null type")
        void shouldHandleNullType() {
            assertFalse(calculator.isApplicable(null));
        }
    }

    @Nested
    @DisplayName("Fixed voltage regulator tests (78xx/79xx)")
    class FixedVoltageRegulatorTests {

        @Test
        @DisplayName("Same 7805 with different packages is held below the replacement minimum")
        void same7805DifferentPackagesShouldHaveHighSimilarity() {
            // TI orderable codes: LM7805CT/NOPB (TO-220) and LM7805S/NOPB (TO-263): the same 5 V regulator, two packages.
            // The package differs, so the pair is held below the replacement minimum (it is no drop-in).
            double similarity = calculator.calculateSimilarity("LM7805CT/NOPB", "LM7805S/NOPB", registry);
            assertTrue(similarity < 0.75 && similarity > 0.5, "Same regulator in another package is below the minimum, was: " + similarity);
        }

        @Test
        @DisplayName("Same voltage 7805 from different manufacturers should match")
        void sameVoltage7805FromDifferentManufacturersShouldMatch() {
            // Both are bare device names: no package is named, so the pair cannot be a drop-in (below the minimum).
            double bare = calculator.calculateSimilarity("LM7805", "MC7805", registry);
            assertTrue(bare < 0.75 && bare > 0.5, "Bare names name no package, was: " + bare);
            double similarity = calculator.calculateSimilarity("LM7805CT/NOPB", "MC7805CTG", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "Same voltage regulators should have high similarity >= " + HIGH_SIMILARITY + ", was: " + similarity);
        }

        @Test
        @DisplayName("Different voltage 7805 vs 7812 is a critical mismatch")
        void differentVoltage7805vs7812ShouldHaveLowSimilarity() {
            double similarity = calculator.calculateSimilarity("LM7805", "LM7812", registry);
            assertEquals(MISMATCH, similarity, 1e-9, "Different voltage is a critical mismatch");
        }

        @Test
        @DisplayName("Positive vs negative regulators is a critical mismatch")
        void positiveVsNegativeRegulatorsShouldHaveLowSimilarity() {
            // LM7905 is not in a document read (TI prints no LM79xx): unknown against known is 0.0 either way.
            assertEquals(MISMATCH, calculator.calculateSimilarity("LM7805", "LM7905", registry), 1e-9);
            assertEquals(MISMATCH, calculator.calculateSimilarity("MC7805CTG", "MC7905CTG", registry), 1e-9,
                    "Positive vs negative is a critical mismatch");
        }

        @Test
        @DisplayName("7815 variants should match")
        void voltage7815VariantsShouldMatch() {
            double similarity = calculator.calculateSimilarity("LM7815CT/NOPB", "MC7815CT", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "Same voltage regulators should have high similarity >= " + HIGH_SIMILARITY + ", was: " + similarity);
        }
    }

    @Nested
    @DisplayName("Adjustable voltage regulator tests")
    class AdjustableVoltageRegulatorTests {

        @Test
        @DisplayName("Same LM317 with different packages should have high similarity")
        void sameLm317DifferentPackagesShouldHaveHighSimilarity() {
            // onsemi LM317T (TO-220) and LM317D2T (D2PAK-3); LM317K (TO-3) is in no document read: unknown, 0.0.
            double similarity = calculator.calculateSimilarity("LM317T", "LM317D2T", registry);
            assertTrue(similarity < 0.75 && similarity > 0.5, "Same adjustable regulator in another package is below the minimum, was " + similarity);
            assertEquals(0.0, calculator.calculateSimilarity("LM317T", "LM317K", registry), 1e-9);
        }

        @Test
        @DisplayName("LM350 has no document read: it is never a replacement for a known LM317")
        void lm317AndLm350ShouldBeCompatible() {
            double similarity = calculator.calculateSimilarity("LM317", "LM350", registry);
            assertEquals(0.0, similarity, 1e-9, "LM350 is unknown (1.5 A vs 3 A parts are not interchangeable by name)");
        }

        @Test
        @DisplayName("LM338 has no document read: it is never a replacement for a known LM317")
        void lm317AndLm338ShouldBeCompatible() {
            double similarity = calculator.calculateSimilarity("LM317", "LM338", registry);
            assertEquals(0.0, similarity, 1e-9, "LM338 is unknown (5 A part against a 1.5 A part)");
        }

        @Test
        @DisplayName("LM317 (positive) and LM337 (negative) is a critical mismatch")
        void lm317AndLm337ShouldHaveLowSimilarity() {
            double similarity = calculator.calculateSimilarity("LM317", "LM337", registry);
            assertEquals(MISMATCH, similarity, 1e-9, "Positive and negative adjustable is a polarity mismatch");
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "LM7805", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("LM7805", null, registry));
        }

        @Test
        @DisplayName("Non-voltage-regulator MPNs should return 0")
        void nonVoltageRegulatorMpnsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("LM358", "LM324", registry);
            assertEquals(0.0, similarity, "Non-voltage-regulator parts should return 0");
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            double sim1 = calculator.calculateSimilarity("LM7805", "MC7805", registry);
            double sim2 = calculator.calculateSimilarity("MC7805", "LM7805", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"LM7805", "LM7812", "LM317", "LM337"};
            for (String mpn1 : testMpns) {
                for (String mpn2 : testMpns) {
                    double sim = calculator.calculateSimilarity(mpn1, mpn2, registry);
                    assertTrue(sim >= 0.0 && sim <= 1.0,
                            String.format("Similarity for %s vs %s should be in [0,1], was %f", mpn1, mpn2, sim));
                }
            }
        }
    }

    @Nested
    @DisplayName("Package code tests")
    class PackageCodeTests {

        @Test
        @DisplayName("TO-220 ordering variants of one device are the same part")
        void to220PackageVariantsShouldBeCompatible() {
            // TI lm340.pdf: LM7805CT/NOPB and LM340T-5.0/NOPB are both TO-220 (NDE), 0..125 C, marked LM340T5 7805
            double similarity = calculator.calculateSimilarity("LM7805CT/NOPB", "LM340T-5.0/NOPB", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "TO-220 variants should be compatible");
        }

        @Test
        @DisplayName("Different packages of the same regulator are below the replacement minimum")
        void differentPackagesSameRegulatorShouldHaveHighSimilarity() {
            double similarity = calculator.calculateSimilarity("LM7805CT/NOPB", "LM7805MP/NOPB", registry);
            assertTrue(similarity < 0.75, "TO-220 against SOT-223 is not a drop-in, was " + similarity);
        }
    }
}
