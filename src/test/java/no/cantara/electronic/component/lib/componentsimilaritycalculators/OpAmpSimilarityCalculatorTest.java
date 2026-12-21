package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OpAmpSimilarityCalculator
 */
class OpAmpSimilarityCalculatorTest {

    private static final double HIGH_SIMILARITY = 0.9;
    /** REPLACEMENT profile minimum. */
    private static final double MINIMUM = 0.75;

    private OpAmpSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new OpAmpSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base OPAMP type")
        void shouldBeApplicableForOpAmp() {
            assertTrue(calculator.isApplicable(ComponentType.OPAMP));
        }

        @Test
        @DisplayName("Should be applicable for manufacturer-specific op-amp types")
        void shouldBeApplicableForManufacturerOpAmpTypes() {
            assertTrue(calculator.isApplicable(ComponentType.OPAMP_TI));
        }

        @Test
        @DisplayName("Should NOT be applicable for generic IC types (to avoid intercepting other ICs)")
        void shouldNotBeApplicableForGenericICTypes() {
            // OpAmpSimilarityCalculator should only handle specific OPAMP types
            // to avoid intercepting logic ICs, memory ICs, etc.
            assertFalse(calculator.isApplicable(ComponentType.IC));
            assertFalse(calculator.isApplicable(ComponentType.ANALOG_IC));
        }

        @Test
        @DisplayName("Should not be applicable for non-op-amp types")
        void shouldNotBeApplicableForNonOpAmpTypes() {
            assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
            assertFalse(calculator.isApplicable(ComponentType.TRANSISTOR));
            assertFalse(calculator.isApplicable(ComponentType.MOSFET));
        }

        @Test
        @DisplayName("Should handle null type")
        void shouldHandleNullType() {
            assertFalse(calculator.isApplicable(null));
        }
    }

    @Nested
    @DisplayName("No invented equivalent families")
    class NoInventedFamiliesTests {

        @Test
        @DisplayName("LM358 and MC1458 are not decoded from any document read: no equivalence claimed")
        void lm358AndMc1458() {
            // The old family table said 0.9. LM358 runs from a single 3 V supply, a 1458 does not.
            double similarity = calculator.calculateSimilarity("LM358P", "MC1458P", registry);
            assertTrue(similarity < MINIMUM, "Expected below " + MINIMUM + " but was: " + similarity);
        }

        @Test
        @DisplayName("TL072 and LM358 are both dual but FET against bipolar input: not accepted")
        void tl072AndLm358() {
            double similarity = calculator.calculateSimilarity("TL072CP", "LM358P", registry);
            assertTrue(similarity < MINIMUM, "Expected below " + MINIMUM + " but was: " + similarity);
        }

        @Test
        @DisplayName("LM324 and TL074 are both quad but FET against bipolar input: not accepted")
        void lm324AndTl074() {
            double similarity = calculator.calculateSimilarity("LM324N", "TL074CN", registry);
            assertTrue(similarity < MINIMUM, "Expected below " + MINIMUM + " but was: " + similarity);
        }

        @Test
        @DisplayName("Two dual op-amps of different series are not accepted (LM358 / NE5532)")
        void dualOpAmpsOfDifferentSeries() {
            double similarity = calculator.calculateSimilarity("LM358P", "NE5532P", registry);
            assertTrue(similarity < MINIMUM, "Expected below " + MINIMUM + " but was: " + similarity);
        }
    }

    @Nested
    @DisplayName("Function matching tests")
    class FunctionTests {

        @Test
        @DisplayName("Dual against quad is 0.0")
        void dualVsQuad() {
            assertEquals(0.0, calculator.calculateSimilarity("LM358P", "LM324N", registry), 1e-9);
        }

        @Test
        @DisplayName("Dual against single is 0.0")
        void dualVsSingle() {
            assertEquals(0.0, calculator.calculateSimilarity("LM358P", "TL071CP", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "LM358", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("LM358", null, registry));
        }

        @Test
        @DisplayName("Non-op-amp MPNs should return 0")
        void nonOpAmpMpnsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("2N2222", "BC547", registry);
            assertEquals(0.0, similarity, "Non-op-amp parts should return 0");
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            double sim1 = calculator.calculateSimilarity("LM358P", "LM358DR", registry);
            double sim2 = calculator.calculateSimilarity("LM358DR", "LM358P", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
        }

        @Test
        @DisplayName("Identical MPNs should have high similarity")
        void identicalMpnsShouldHaveHighSimilarity() {
            double similarity = calculator.calculateSimilarity("LM358", "LM358", registry);
            assertTrue(similarity >= HIGH_SIMILARITY,
                    "Identical MPNs - Expected >= " + HIGH_SIMILARITY + " but was: " + similarity);
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"LM358", "MC1458", "TL072", "LM324", "TL074"};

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
    @DisplayName("Package code handling")
    class PackageCodeTests {

        @Test
        @DisplayName("Same op-amp, tube and tape and reel of one package is accepted")
        void sameOpAmpSamePackageDifferentDelivery() {
            double similarity = calculator.calculateSimilarity("LM358D", "LM358DR", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "Expected >= " + HIGH_SIMILARITY + " but was: " + similarity);
        }

        @Test
        @DisplayName("Same op-amp in DIP and in SOIC is not a drop-in on the same footprint")
        void differentPackagesAreHeldBelowMinimum() {
            double similarity = calculator.calculateSimilarity("LM358P", "LM358DR", registry);
            assertTrue(similarity < MINIMUM, "Expected below " + MINIMUM + " but was: " + similarity);
        }

        @Test
        @DisplayName("A part number that does not say the package scores below the same part number with a package")
        void unknownPackageIsAMismatch() {
            double bare = calculator.calculateSimilarity("LM358", "LM358P", registry);
            double same = calculator.calculateSimilarity("LM358P", "LM358P", registry);
            assertTrue(bare < same, "bare " + bare + " same " + same);
        }

        @Test
        @DisplayName("A bare device name is held below the minimum against an orderable of that device, both ways")
        void bareNameAgainstOrderableIsHeld() {
            assertTrue(calculator.calculateSimilarity("LM358", "LM358P", registry) < MINIMUM);
            assertTrue(calculator.calculateSimilarity("LM358P", "LM358", registry) < MINIMUM);
            assertTrue(calculator.calculateSimilarity("TL072", "TL072CP", registry) < MINIMUM);
        }
    }
}
