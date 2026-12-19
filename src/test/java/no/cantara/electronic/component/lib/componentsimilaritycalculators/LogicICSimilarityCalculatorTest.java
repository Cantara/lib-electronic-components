package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for LogicICSimilarityCalculator
 */
class LogicICSimilarityCalculatorTest {

    private LogicICSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new LogicICSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base LOGIC_IC type")
        void shouldBeApplicableForLogicIc() {
            assertTrue(calculator.isApplicable(ComponentType.LOGIC_IC));
        }

        @Test
        @DisplayName("Should be applicable for IC type")
        void shouldBeApplicableForIcType() {
            assertTrue(calculator.isApplicable(ComponentType.IC));
        }

        @Test
        @DisplayName("Should be applicable for manufacturer-specific logic IC types")
        void shouldBeApplicableForManufacturerLogicIcTypes() {
            assertTrue(calculator.isApplicable(ComponentType.LOGIC_IC_NEXPERIA));
            assertTrue(calculator.isApplicable(ComponentType.LOGIC_IC_DIODES));
        }

        @Test
        @DisplayName("Should not be applicable for non-logic-IC types")
        void shouldNotBeApplicableForNonLogicIcTypes() {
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
    @DisplayName("CD4000 series tests")
    class Cd4000SeriesTests {

        @Test
        @DisplayName("Same CD4001 is the same part")
        void sameCd4001() {
            assertEquals(1.0, calculator.calculateSimilarity("CD4001BE", "CD4001BE", registry), 1e-9);
        }

        @Test
        @DisplayName("CD4001 in PDIP against SOIC is not accepted as a replacement")
        void cd4001DifferentPackages() {
            double similarity = calculator.calculateSimilarity("CD4001BE", "CD4001BM", registry);
            assertTrue(similarity < 0.75 && similarity > 0.0, "was: " + similarity);
        }

        @Test
        @DisplayName("Different CD4000 ICs score 0.0")
        void differentCd4000Ics() {
            assertEquals(0.0, calculator.calculateSimilarity("CD4001BE", "CD4011BE", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("74xx series tests")
    class Series74xxTests {

        @Test
        @DisplayName("Different technologies are held below the profile minimum")
        void differentTechnologies() {
            assertTrue(calculator.calculateSimilarity("74LS00", "74HC00", registry) < 0.75);
        }

        @Test
        @DisplayName("Same function and technology, one part number without a package: high")
        void sameTechnologyBare() {
            assertTrue(calculator.calculateSimilarity("74HC04", "SN74HC04N", registry) >= 0.9);
        }

        @Test
        @DisplayName("Different functions score 0.0")
        void differentFunctions() {
            assertEquals(0.0, calculator.calculateSimilarity("74LS00", "74LS74", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("Technology tests")
    class TechnologyTests {

        @Test
        @DisplayName("LS and ALS differ (TI: LS 4.75-5.25 V, ALS 4.5-5.5 V)")
        void lsAndAls() {
            assertTrue(calculator.calculateSimilarity("74LS04", "74ALS04", registry) < 0.75);
        }

        @Test
        @DisplayName("HC and HCT differ (input thresholds and supply range)")
        void hcAndHct() {
            assertTrue(calculator.calculateSimilarity("74HC04", "74HCT04", registry) < 0.75);
        }

        @Test
        @DisplayName("F and LS differ")
        void fAndLs() {
            assertTrue(calculator.calculateSimilarity("74F04", "74LS04", registry) < 0.75);
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "74LS00", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("74LS00", null, registry));
        }

        @Test
        @DisplayName("Both null should return 0")
        void bothNullShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, null, registry));
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            double sim1 = calculator.calculateSimilarity("74LS00", "74HC00", registry);
            double sim2 = calculator.calculateSimilarity("74HC00", "74LS00", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"74LS00", "74HC04", "CD4001BE", "CD4011BE"};
            for (String mpn1 : testMpns) {
                for (String mpn2 : testMpns) {
                    double sim = calculator.calculateSimilarity(mpn1, mpn2, registry);
                    assertTrue(sim >= 0.0 && sim <= 1.0,
                            String.format("Similarity for %s vs %s should be in [0,1], was %f", mpn1, mpn2, sim));
                }
            }
        }
    }
}
