package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hostile LED pairs asserted through the facade {@link MPNUtils#calculateSimilarity}. Only the Kingbright WP7113 and
 * WP710A10 families are detected as LEDs today (the other families of {@link LEDPartNumberDecoder} are not recognised by
 * the detector, so the facade never reaches the LED calculator for them); their pairs are asserted at both levels here
 * and in {@link LEDSimilarityCalculatorTest}. Datasheets: https://www.kingbrightusa.com/images/catalog/SPEC/
 */
class LEDHostilePairTest {

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("red against yellow, 617 nm against 640 nm, T-1 against T-1 3/4: 0.0 through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "WP7113ID    | WP7113YD     | High Efficiency Red vs Yellow",
            "WP7113YD    | WP7113ID     | Yellow vs High Efficiency Red",
            "WP7113SRD/D | WP7113SEC/J3 | Super Bright Red 640 nm vs Hyper Red 625 nm",
            "WP710A10ID  | WP7113ID     | T-1 (3 mm) vs T-1 3/4 (5 mm)",
            "WP7113QBC/D | WP7113YD     | blue vs yellow",
            "WP710A10SGD | WP710A10ID   | green vs red",
    })
    void zero(String original, String candidate, String why) {
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("another viewing angle stays below 0.75 through MPNUtils")
    @CsvSource(delimiter = '|', value = {
            "WP7113ID | WP7113EC | 30 vs 20 degrees",
            "WP7113EC | WP7113ID | 20 vs 30 degrees",
    })
    void belowMinimum(String original, String candidate, String why) {
        assertTrue(MPNUtils.calculateSimilarity(original, candidate) < 0.75, why);
    }

    @org.junit.jupiter.api.Test
    @DisplayName("the same part is 1.0 through MPNUtils")
    void same() {
        assertEquals(1.0, MPNUtils.calculateSimilarity("WP7113ID", "WP7113ID"), 1e-9);
    }
}
