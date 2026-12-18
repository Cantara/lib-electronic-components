package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MosfetSimilarityCalculator
 */
class MosfetSimilarityCalculatorTest {

    private static final double HIGH_SIMILARITY = 0.9;
    private static final double MEDIUM_SIMILARITY = 0.7;
    private static final double LOW_SIMILARITY = 0.3;

    private MosfetSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new MosfetSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base MOSFET type")
        void shouldBeApplicableForMosfet() {
            assertTrue(calculator.isApplicable(ComponentType.MOSFET));
        }

        @Test
        @DisplayName("Should be applicable for manufacturer-specific MOSFET types")
        void shouldBeApplicableForManufacturerMosfetTypes() {
            assertTrue(calculator.isApplicable(ComponentType.MOSFET_INFINEON));
            assertTrue(calculator.isApplicable(ComponentType.MOSFET_ST));
            assertTrue(calculator.isApplicable(ComponentType.MOSFET_NXP));
        }

        @Test
        @DisplayName("Should not be applicable for non-MOSFET types")
        void shouldNotBeApplicableForNonMosfetTypes() {
            assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
            assertFalse(calculator.isApplicable(ComponentType.TRANSISTOR));
            assertFalse(calculator.isApplicable(ComponentType.DIODE));
        }

        @Test
        @DisplayName("Should handle null type - returns true for MOSFET detection")
        void shouldHandleNullType() {
            // MosfetSimilarityCalculator returns true for null to handle unrecognized MOSFETs
            assertTrue(calculator.isApplicable(null));
        }
    }

    @Nested
    @DisplayName("Datasheet-backed comparison (first argument is the original, second the replacement)")
    class DatasheetTests {

        @Test
        @DisplayName("IRF530 and its lead-free order code IRF530PBF are the same device")
        void sameDeviceOtherOrderCode() {
            assertEquals(1.0, calculator.calculateSimilarity("IRF530", "IRF530PBF", registry), 1e-9);
            assertEquals(1.0, calculator.calculateSimilarity("IRF530", "SIHF530-GE3", registry), 1e-9);
        }

        @Test
        @DisplayName("IRF530N (17 A, 90 mOhm) can replace IRF530 (14 A, 160 mOhm), not the other way round")
        void upgradeIsOneDirection() {
            double up = calculator.calculateSimilarity("IRF530", "IRF530N", registry);
            assertTrue(up >= HIGH_SIMILARITY, "IRF530N replaces IRF530 (got: " + up + ")");
            assertEquals(0.0, calculator.calculateSimilarity("IRF530N", "IRF530", registry), 1e-9,
                    "IRF530 has a lower current rating than IRF530N");
        }

        @Test
        @DisplayName("IRF540 (28 A) can replace IRF530 (14 A) at the same 100 V")
        void higherCurrentSameVoltage() {
            double similarity = calculator.calculateSimilarity("IRF530", "IRF540", registry);
            assertTrue(similarity >= HIGH_SIMILARITY, "got: " + similarity);
            assertEquals(0.0, calculator.calculateSimilarity("IRF540", "IRF530", registry), 1e-9);
        }

        @Test
        @DisplayName("STF530 has no datasheet entry: unknown, never equivalent to IRF530")
        void unknownPartIsNotEquivalent() {
            assertEquals(0.0, calculator.calculateSimilarity("IRF530", "STF530", registry), 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("IRF540", "STF540", registry), 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("IRF530N", "STF530N", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("N-Channel vs P-Channel tests")
    class PolarityTests {

        @Test
        @DisplayName("N-Channel and P-Channel MOSFETs score 0.0")
        void nChannelAndPChannelAreIncompatible() {
            // IRF530 is N-channel, IRF9530 is P-channel
            assertEquals(0.0, calculator.calculateSimilarity("IRF530", "IRF9530", registry), 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("IRF9530", "IRF530", registry), 1e-9);
        }

        @Test
        @DisplayName("The same MOSFET scores 1.0")
        void sameNChannelShouldMatch() {
            assertEquals(1.0, calculator.calculateSimilarity("IRF530", "IRF530", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "IRF530", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("IRF530", null, registry));
        }

        @Test
        @DisplayName("Two part numbers without a datasheet entry get the capped string score, never above 0.4")
        void unknownPartNumbersAreCapped() {
            double similarity = calculator.calculateSimilarity("LM358", "LM324", registry);
            assertEquals(UndecodedPartScore.score("LM358", "LM324"), similarity, 1e-9);
            assertTrue(similarity <= UndecodedPartScore.CAP);
            assertEquals(1.0, calculator.calculateSimilarity("IRF1404", "IRF1404", registry), 1e-9,
                    "the same part number is the same part");
            assertTrue(calculator.calculateSimilarity("IRF1404", "IRF1404A", registry) <= UndecodedPartScore.CAP,
                    "one more letter is another, unknown part");
        }

        @Test
        @DisplayName("A known MOSFET against a part that is not one scores 0.0")
        void knownAgainstOtherTypeIsZero() {
            assertEquals(0.0, calculator.calculateSimilarity("IRF530", "LM358", registry), 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("LM358", "IRF530", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("Property tests")
    class PropertyTests {

        @Test
        @DisplayName("The same device under two order codes is symmetric")
        void sameDeviceIsSymmetric() {
            double sim1 = calculator.calculateSimilarity("IRF530", "IRF530PBF", registry);
            double sim2 = calculator.calculateSimilarity("IRF530PBF", "IRF530", registry);
            assertEquals(sim1, sim2, 0.0);
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"IRF530", "IRF530N", "STF530", "IRF540", "IRF9530", "FDS6680A", "AO3401", ""};

            for (String mpn1 : testMpns) {
                for (String mpn2 : testMpns) {
                    double sim = calculator.calculateSimilarity(mpn1, mpn2, registry);
                    assertTrue(sim >= 0.0 && sim <= 1.0,
                            String.format("Similarity for %s vs %s should be in [0,1], was %f", mpn1, mpn2, sim));
                }
            }
        }

        @Test
        @DisplayName("Exact scores: weighted average of the five spec scores")
        void exactScores() {
            // channel 1.0, voltage 1.0, current 0.95 (higher), rdsOn 0.98 (lower), package 1.0;
            // weights 1, 1, 1, 0.49, 0.16
            double expected = (1.0 + 1.0 + 0.95 + 0.49 * 0.98 + 0.16) / 3.65;
            assertEquals(expected, calculator.calculateSimilarity("IRF540", "IRF540N", registry), 1e-9);
            // IRF3205 (TO-220) to IRF4905: other channel
            assertEquals(0.0, calculator.calculateSimilarity("IRF3205", "IRF4905", registry), 1e-9);
            // FQP30N06 (60 V, 30 A, 40 mOhm) to FQP50N06 (60 V, 50 A, 22 mOhm)
            assertEquals(expected, calculator.calculateSimilarity("FQP30N06", "FQP50N06", registry), 1e-9);
            // IRF9530N (0.20 Ohm, 14 A) to IRF9540 (0.20 Ohm, 19 A): same rdsOn
            assertEquals((1.0 + 1.0 + 0.95 + 0.49 + 0.16) / 3.65,
                    calculator.calculateSimilarity("IRF9530N", "IRF9540", registry), 1e-9);
        }

        @Test
        @DisplayName("On-resistance at the 1.2 x limit scores 0.7 on that spec; lower ratings give 0.0")
        void rdsOnLimitAndLowerRatings() {
            // IRF640N (200 V, 18 A, 0.15 Ohm) to IRF640 (200 V, 18 A, 0.18 Ohm): 0.18 is 1.2 x 0.15, the limit
            assertEquals((3.0 + 0.49 * 0.7 + 0.16) / 3.65,
                    calculator.calculateSimilarity("IRF640N", "IRF640", registry), 1e-6);
            // IRF9540N (23 A, 0.117 Ohm) to IRF9540 (19 A, 0.20 Ohm): the current is already too low
            assertEquals(0.0, calculator.calculateSimilarity("IRF9540N", "IRF9540", registry), 1e-9);
            // IRF3205 (55 V, 110 A, TO-220) to FDS6680A (30 V, 12.5 A, SO-8): voltage and current too low
            assertEquals(0.0, calculator.calculateSimilarity("IRF3205", "FDS6680A", registry), 1e-9);
        }
    }
}
