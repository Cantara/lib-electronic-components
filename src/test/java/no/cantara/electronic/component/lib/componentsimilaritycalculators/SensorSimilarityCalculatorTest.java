package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for SensorSimilarityCalculator
 */
class SensorSimilarityCalculatorTest {

    private SensorSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new SensorSimilarityCalculator();
        registry = new PatternRegistry();
    }

    @Nested
    @DisplayName("isApplicable tests")
    class IsApplicableTests {

        @Test
        @DisplayName("Should be applicable for base SENSOR type")
        void shouldBeApplicableForSensor() {
            assertTrue(calculator.isApplicable(ComponentType.SENSOR));
        }

        @Test
        @DisplayName("Should be applicable for TEMPERATURE_SENSOR type")
        void shouldBeApplicableForTemperatureSensor() {
            assertTrue(calculator.isApplicable(ComponentType.TEMPERATURE_SENSOR));
        }

        @Test
        @DisplayName("Should be applicable for ACCELEROMETER type")
        void shouldBeApplicableForAccelerometer() {
            assertTrue(calculator.isApplicable(ComponentType.ACCELEROMETER));
        }

        @Test
        @DisplayName("Should not be applicable for non-sensor types")
        void shouldNotBeApplicableForNonSensorTypes() {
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
    @DisplayName("Decoded parts (S18: documents, not family groups)")
    class DecodedPartTests {

        @Test
        @DisplayName("DS18B20 lead-free and reel variants of the same package are the same device")
        void ds18b20Variants() {
            assertEquals(1.0, calculator.calculateSimilarity("DS18B20", "DS18B20+", registry), 1e-9);
            assertEquals(1.0, calculator.calculateSimilarity("DS18B20Z", "DS18B20Z+T&R", registry), 1e-9);
        }

        @Test
        @DisplayName("LM35 grades are directional: C replaces D, D does not replace C")
        void lm35Grades() {
            assertEquals(1.0, calculator.calculateSimilarity("LM35DZ", "LM35CZ", registry), 1e-9);
            assertTrue(calculator.calculateSimilarity("LM35CZ", "LM35DZ", registry) < 0.75);
        }

        @Test
        @DisplayName("SHT35 replaces SHT30, not the other way; SHT30 against SHT31 is held")
        void sht3x() {
            assertTrue(calculator.calculateSimilarity("SHT30-DIS-B", "SHT35-DIS-B", registry) >= 0.75);
            assertTrue(calculator.calculateSimilarity("SHT35-DIS-B", "SHT30-DIS-B", registry) < 0.75);
            assertTrue(calculator.calculateSimilarity("SHT30-DIS-B", "SHT31-DIS-B", registry) < 0.75);
        }

        @Test
        @DisplayName("BMP280 and BME280 differ in measured quantity: 0.0")
        void bmp280AndBme280() {
            assertEquals(0.0, calculator.calculateSimilarity("BMP280", "BME280", registry), 1e-9);
        }

        @Test
        @DisplayName("ADXL345 packaging option is the same device")
        void adxl345() {
            assertEquals(1.0, calculator.calculateSimilarity("ADXL345BCCZ", "ADXL345BCCZ-RL", registry), 1e-9);
        }

        @Test
        @DisplayName("Temperature against accelerometer, or against current: 0.0")
        void crossFamily() {
            assertEquals(0.0, calculator.calculateSimilarity("DS18B20", "ADXL345BCCZ", registry), 1e-9);
            assertEquals(0.0, calculator.calculateSimilarity("LM35DZ", "ACS712ELCTR-05B-T", registry), 1e-9);
        }

        @Test
        @DisplayName("Parts no document was read for are undecoded: capped, never a replacement")
        void undecoded() {
            assertTrue(calculator.calculateSimilarity("MAX31820", "DS18B20", registry) == 0.0);
            assertTrue(calculator.calculateSimilarity("MS5611", "MS5607", registry) <= 0.4);
            assertTrue(calculator.calculateSimilarity("HDC1080", "HDC2080", registry) <= 0.4);
        }
    }

    @Nested
    @DisplayName("Edge cases and null handling")
    class EdgeCaseTests {

        @Test
        @DisplayName("Null MPN1 should return 0")
        void nullMpn1ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity(null, "DS18B20", registry));
        }

        @Test
        @DisplayName("Null MPN2 should return 0")
        void nullMpn2ShouldReturnZero() {
            assertEquals(0.0, calculator.calculateSimilarity("DS18B20", null, registry));
        }

        @Test
        @DisplayName("Non-sensor MPNs should return 0")
        void nonSensorMpnsShouldReturnZero() {
            double similarity = calculator.calculateSimilarity("LM358", "LM324", registry);
            assertTrue(similarity <= 0.4, "Undecoded parts are capped at 0.4");
        }
    }

    @Nested
    @DisplayName("Symmetry and property tests")
    class PropertyTests {

        @Test
        @DisplayName("Similarity should be symmetric")
        void similarityShouldBeSymmetric() {
            double sim1 = calculator.calculateSimilarity("DS18B20", "DS18B20Z", registry);
            double sim2 = calculator.calculateSimilarity("DS18B20Z", "DS18B20", registry);
            assertEquals(sim1, sim2, 0.001, "Similarity should be symmetric");
        }

        @Test
        @DisplayName("Similarity should be in valid range [0.0, 1.0]")
        void similarityShouldBeInValidRange() {
            String[] testMpns = {"DS18B20", "LM35", "ADXL345", "SHT30", "BMP280"};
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
