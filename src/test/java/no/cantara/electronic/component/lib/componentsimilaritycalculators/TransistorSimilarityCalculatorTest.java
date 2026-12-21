package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TransistorSimilarityCalculator
 */
class TransistorSimilarityCalculatorTest {

    private static final double HIGH_SIMILARITY = 0.9;
    private static final double MEDIUM_SIMILARITY = 0.7;
    private static final double LOW_SIMILARITY = 0.3;

    private TransistorSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new TransistorSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base TRANSISTOR type")
        void shouldBeApplicableForTransistor() {
            assertTrue(calculator.isApplicable(ComponentType.TRANSISTOR));
        }

        @Test
        @DisplayName("Should be applicable for manufacturer-specific transistor types")
        void shouldBeApplicableForManufacturerTransistorTypes() {
            assertTrue(calculator.isApplicable(ComponentType.TRANSISTOR_NXP));
            assertTrue(calculator.isApplicable(ComponentType.TRANSISTOR_VISHAY));
        }

        @Test
        @DisplayName("Should not be applicable for non-transistor types")
        void shouldNotBeApplicableForNonTransistorTypes() {
            assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
            assertFalse(calculator.isApplicable(ComponentType.CAPACITOR));
            assertFalse(calculator.isApplicable(ComponentType.MOSFET));
            assertFalse(calculator.isApplicable(ComponentType.DIODE));
        }

        @Test
        @DisplayName("Should handle null type")
        void shouldHandleNullType() {
            assertFalse(calculator.isApplicable(null));
        }
    }

    @Nested
    @DisplayName("No equivalence without a document")
    class EquivalentGroupTests {

        // The calculator used to carry hand-written equivalence groups (2N2222 = PN2222, 2N3904 = PN3904,
        // BC547 = BC337). No datasheet was found that states them, so they are gone: two types are replacements
        // only through their documented ratings (see TransistorPartNumberDecoder for the documents).

        @Test
        @DisplayName("2N2222 and PN2222: neither bare number is in a cited datasheet, capped string score")
        void shouldNotMatch2N2222andPN2222() {
            double similarity = calculator.calculateSimilarity("2N2222", "PN2222", registry);
            assertTrue(similarity <= 0.4, "nothing is known about either part (got: " + similarity + ")");
        }

        @Test
        @DisplayName("2N2222 and 2N2222A: only 2N2222A is in a cited datasheet")
        void shouldNotMatch2N2222andVariant() {
            assertEquals(0.0, calculator.calculateSimilarity("2N2222", "2N2222A", registry));
        }

        @Test
        @DisplayName("2N3904 and PN3904: only 2N3904 is in a cited datasheet")
        void shouldNotMatch2N3904andPN3904() {
            assertEquals(0.0, calculator.calculateSimilarity("2N3904", "PN3904", registry));
        }

        @Test
        @DisplayName("2N2907 and PN2907: only PN2907 is in a cited datasheet")
        void shouldNotMatch2N2907andPN2907() {
            assertEquals(0.0, calculator.calculateSimilarity("2N2907", "PN2907", registry));
        }

        @Test
        @DisplayName("BC547 and BC547B: same type, the gain group of BC547 is not stated")
        void shouldMatchBC547Variants() {
            double similarity = calculator.calculateSimilarity("BC547", "BC547B", registry);
            assertTrue(similarity >= HIGH_SIMILARITY && similarity < 1.0, "got: " + similarity);
        }
    }

    @Nested
    @DisplayName("NPN vs PNP tests")
    class PolarityTests {

        @Test
        @DisplayName("NPN and PNP transistors should have low similarity")
        void npnAndPnpShouldBeLowSimilarity() {
            // 2N2222A is NPN, 2N2907A is PNP (ST datasheets) - completely incompatible
            double similarity = calculator.calculateSimilarity("2N2222A", "2N2907A", registry);
            assertEquals(0.0, similarity);
            assertTrue(similarity <= LOW_SIMILARITY, "NPN and PNP should have low similarity (got: " + similarity + ")");
        }

        @Test
        @DisplayName("2N3904 (NPN) and 2N3906 (PNP) should have low similarity")
        void shouldDistinguish3904and3906() {
            double similarity = calculator.calculateSimilarity("2N3904", "2N3906", registry);
            assertTrue(similarity <= LOW_SIMILARITY, "NPN and PNP complementary pair should differ (got: " + similarity + ")");
        }
    }

    @Nested
    @DisplayName("Same series tests")
    class SameSeriesTests {

        @Test
        @DisplayName("BC337 (800 mA) replaced by BC547 (100 mA) is 0.0; the other way the ratings are met but the hFE ranges differ")
        void sameFamily() {
            assertEquals(0.0, calculator.calculateSimilarity("BC337", "BC547", registry));
            double up = calculator.calculateSimilarity("BC547", "BC337", registry);
            // The ratings are met (45 V, TO-92 CBE on both, 800 mA covers 100 mA), but the BC546-550 and BC337-338
            // datasheets give different hFE groups: held below the minimum, not a drop-in
            assertTrue(up > 0.0 && up < 0.75, "different hFE groups (got: " + up + ")");
        }

        @Test
        @DisplayName("Different transistor families")
        void differentFamilies() {
            // PN2222A: 1 A, BC547: 100 mA - not a replacement
            assertEquals(0.0, calculator.calculateSimilarity("PN2222A", "BC547", registry));
            // 2N2222 is in no cited datasheet: its ratings are unreadable
            assertEquals(0.0, calculator.calculateSimilarity("2N2222", "BC547", registry));
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "2N2222", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("2N2222", null, registry));
        }

        @Test
        @DisplayName("Non-transistor MPNs should return 0")
        void nonTransistorMpnsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("LM358", "MC1458", registry);
            assertEquals(0.0, similarity, "Non-transistor parts should return 0");
        }

        @Test
        @DisplayName("Mixed transistor and non-transistor should return 0")
        void mixedPartsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("2N2222", "LM358", registry);
            assertEquals(0.0, similarity, "Mixed part types should return 0");
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            // Symmetric when nothing is decoded and for the same type; not for ratings (a higher rating replaces
            // a lower one, not the other way round)
            double sim1 = calculator.calculateSimilarity("2N2222", "PN2222", registry);
            double sim2 = calculator.calculateSimilarity("PN2222", "2N2222", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
            assertEquals(calculator.calculateSimilarity("BC547B", "BC547BTA", registry),
                    calculator.calculateSimilarity("BC547BTA", "BC547B", registry), 0.001);
        }

        @Test
        @DisplayName("Identical MPNs should have high similarity")
        void identicalMpnsShouldHaveHighSimilarity() {
            double similarity = calculator.calculateSimilarity("2N2222", "2N2222", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "Identical MPNs should have high similarity (got: " + similarity + ")");
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"2N2222", "PN2222", "BC547", "2N3904", "2N2907"};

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
    @DisplayName("Part number suffix handling")
    class SuffixHandlingTests {

        @Test
        @DisplayName("Should ignore common suffixes")
        void shouldIgnoreCommonSuffixes() {
            // -T, -TR, -TA are common tape/reel suffixes
            // Only suffixes of the datasheet's ordering table are read: 2N3904TA (ammo) and 2N3904TFR (tape and reel)
            double sim1 = calculator.calculateSimilarity("2N3904", "2N3904TA", registry);
            double sim2 = calculator.calculateSimilarity("2N3904", "2N3904TFR", registry);

            assertTrue(sim1 >= HIGH_SIMILARITY, "Should read the TA suffix (got: " + sim1 + ")");
            assertTrue(sim2 >= HIGH_SIMILARITY, "Should read the TFR suffix (got: " + sim2 + ")");
            // A suffix that is in no ordering table is not ignored
            assertEquals(0.0, calculator.calculateSimilarity("2N3904", "2N3904-T", registry));
            assertTrue(calculator.calculateSimilarity("2N2222", "2N2222-T", registry) <= 0.4);
        }

        @Test
        @DisplayName("Should handle case variations")
        void shouldHandleCaseVariations() {
            double similarity = calculator.calculateSimilarity("2n2222", "2N2222", registry);
            // Same part, different case - should be perfect match (1.0)
            assertTrue(similarity >= HIGH_SIMILARITY, "Should be case insensitive (got: " + similarity + ")");
        }
    }

    @Nested
    @DisplayName("Known characteristics comparison")
    class CharacteristicsTests {

        @Test
        @DisplayName("Transistors with similar characteristics should match")
        void similarCharacteristicsShouldMatch() {
            // BC548 (30 V) replaced by BC547 (45 V): same polarity, current, package and gain class
            double similarity = calculator.calculateSimilarity("BC548", "BC547", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "got: " + similarity);
        }

        @Test
        @DisplayName("2N3904 (low power) vs 2N4401 (higher power) should have lower similarity")
        void differentPowerRatingsShouldDiffer() {
            double similarity = calculator.calculateSimilarity("2N3904", "2N4401", registry);
            // Both NPN but different current ratings (0.2A vs 0.6A)
            // Metadata-driven approach: minimumRequired for current means higher is acceptable
            assertTrue(similarity >= MEDIUM_SIMILARITY,
                    "Different power ratings but compatible characteristics (got: " + similarity + ")");
        }
    }
}
