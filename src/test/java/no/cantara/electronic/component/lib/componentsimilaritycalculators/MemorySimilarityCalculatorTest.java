package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for MemorySimilarityCalculator
 */
class MemorySimilarityCalculatorTest {

    private static final double HIGH_SIMILARITY = 0.9;
    private static final double MEDIUM_SIMILARITY = 0.7;
    private static final double LOW_SIMILARITY = 0.3;

    private MemorySimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new MemorySimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base MEMORY type")
        void shouldBeApplicableForMemory() {
            assertTrue(calculator.isApplicable(ComponentType.MEMORY));
        }

        @Test
        @DisplayName("Should be applicable for null type (handle unrecognized memory)")
        void shouldBeApplicableForNullType() {
            assertTrue(calculator.isApplicable(null));
        }

        @Test
        @DisplayName("Should not be applicable for non-memory types")
        void shouldNotBeApplicableForNonMemoryTypes() {
            assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
            assertFalse(calculator.isApplicable(ComponentType.CAPACITOR));
            assertFalse(calculator.isApplicable(ComponentType.TRANSISTOR));
        }
    }

    @Nested
    @DisplayName("I2C EEPROM tests")
    class I2cEepromTests {

        @Test
        @DisplayName("Same I2C EEPROM should have high similarity")
        void sameI2cEepromShouldHaveHighSimilarity() {
            double similarity = calculator.calculateSimilarity(
                    "24LC256", "24LC256", registry);
            assertEquals(1.0, similarity, 0.01, "Same EEPROM should have similarity 1.0");
        }

        @Test
        @DisplayName("24LC256 is replaced by AT24C256C (same capacity, address pins, page; wider supply range)")
        void i2cEepromVariantsShouldBeEquivalent() {
            double similarity = calculator.calculateSimilarity(
                    "24LC256", "AT24C256C", registry);
            assertTrue(similarity >= 0.9, "24LC256 -> AT24C256C was " + similarity);
        }

        @Test
        @DisplayName("24LC256 and the earlier AT24C256 decode different address pins (A0-A2 against A0-A1)")
        void earlierAtmelPartIsNotEquivalent() {
            assertEquals(0.0, calculator.calculateSimilarity("24LC256", "AT24C256", registry), 1e-9);
        }

        @Test
        @DisplayName("A decoded part against an undecoded part scores 0")
        void microchipAndStI2cEepromsShouldBeEquivalent() {
            double similarity = calculator.calculateSimilarity(
                    "24LC256", "M24C256", registry);
            // M24C256 is not in a decoded numbering scheme: nothing is known about it
            assertEquals(0.0, similarity, 1e-9, "24LC256 against an undecoded part");
        }

        @Test
        @DisplayName("A device name that is not in the manufacturer's table is not decoded")
        void sameEepromDifferentRevisionShouldMatch() {
            double similarity = calculator.calculateSimilarity(
                    "24LC256", "24LC256A", registry);
            assertEquals(0.0, similarity, 1e-9, "24LC256A is not a device of DS21930B");
        }
    }

    @Nested
    @DisplayName("SPI EEPROM tests")
    class SpiEepromTests {

        @Test
        @DisplayName("SPI EEPROM equivalents should match")
        void spiEepromEquivalentsShouldMatch() {
            double similarity = calculator.calculateSimilarity(
                    "25LC256", "AT25256B", registry);
            assertTrue(similarity >= 0.9, "25LC256 -> AT25256B was " + similarity);
        }

        @Test
        @DisplayName("Different capacity SPI EEPROMs are not replacements, in either direction")
        void differentCapacitySpiEepromsShouldBeCompatible() {
            double similarity = calculator.calculateSimilarity(
                    "25LC256", "25LC512", registry);
            assertEquals(0.0, similarity, 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("25LC512", "25LC256", registry), 1e-9);
        }
    }

    @Nested
    @DisplayName("SPI Flash tests")
    class SpiFlashTests {

        @Test
        @DisplayName("W25Q32FW (1.8 V series) is not decoded and is not a W25Q32JV equivalent")
        void w25q32VariantsShouldBeEquivalent() {
            double similarity = calculator.calculateSimilarity(
                    "W25Q32JV", "W25Q32FW", registry);
            assertEquals(0.0, similarity, 1e-9);
        }

        @Test
        @DisplayName("Winbond and Macronix flash of one density are similar but not accepted as replacements")
        void winbondAndMacronixFlashShouldBeEquivalent() {
            double similarity = calculator.calculateSimilarity(
                    "W25Q32JV", "MX25L3233F", registry);
            assertTrue(similarity >= 0.3 && similarity < 0.75, "W25Q32JV -> MX25L3233F was " + similarity);
        }

        @Test
        @DisplayName("Different size flash is not a replacement")
        void differentSizeFlashShouldBeCompatible() {
            double similarity = calculator.calculateSimilarity(
                    "W25Q32JV", "W25Q128JV", registry);
            assertEquals(0.0, similarity, 1e-9);
        }
    }

    @Nested
    @DisplayName("Package variation tests")
    class PackageVariationTests {

        @Test
        @DisplayName("Same memory different package should have high similarity")
        void sameMemoryDifferentPackageShouldHaveHighSimilarity() {
            double similarity = calculator.calculateSimilarity(
                    "W25Q32JVSSIQ", "W25Q32JVSFIQ", registry);
            assertTrue(similarity >= 0.9 && similarity < 1.0, "other package was " + similarity);
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "24LC256", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("24LC256", null, registry));
        }

        @Test
        @DisplayName("Part numbers that do not decode get the capped pattern score")
        void nonMemoryMpnsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("LM358", "LM324", registry);
            assertEquals(UndecodedPartScore.score("LM358", "LM324"), similarity, 1e-9);
            assertTrue(similarity <= UndecodedPartScore.CAP);
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            double sim1 = calculator.calculateSimilarity("24LC256", "AT24C256", registry);
            double sim2 = calculator.calculateSimilarity("AT24C256", "24LC256", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"24LC256", "AT24C256", "W25Q32JV", "MX25L3233F"};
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
    @DisplayName("Interface compatibility tests")
    class InterfaceCompatibilityTests {

        @Test
        @DisplayName("I2C and SPI memory should have low similarity")
        void i2cAndSpiMemoryShouldHaveLowSimilarity() {
            double similarity = calculator.calculateSimilarity(
                    "24LC256", "25LC256", registry);
            assertTrue(similarity <= MEDIUM_SIMILARITY, "I2C and SPI memory should have lower similarity");
        }
    }
}
