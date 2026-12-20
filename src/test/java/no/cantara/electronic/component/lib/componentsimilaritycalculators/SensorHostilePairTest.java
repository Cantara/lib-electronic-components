package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Hostile sensor pairs (S18), asserted through the facade {@link MPNUtils#calculateSimilarity}. Documents: TI LM35
 * (https://www.ti.com/lit/ds/symlink/lm35.pdf), Bosch BME280 and BMP280 data sheets, Maxim DS18B20, Allegro ACS712
 * (https://www.sparkfun.com/datasheets/BreakoutBoards/0712.pdf), TI TMP117, Sensirion SHT3x-DIS.
 */
class SensorHostilePairTest {

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("another measured quantity, interface or package is 0.0")
    @CsvSource(delimiter = '|', value = {
            "BME280            | BMP280            | humidity+pressure+temperature against pressure+temperature (0.900 before)",
            "BMP280            | BME280            | pressure+temperature against humidity+pressure+temperature",
            "LM35DZ            | TMP117AIDRVR      | analog against I2C",
            "LM35DZ            | DS18B20           | analog against 1-Wire",
            "DS18B20           | DS18B20Z          | TO-92 against SO-8",
            "LM35DZ            | LM35DT            | TO-92 against TO-220",
            "LM35DZ            | LM35DH            | TO-92 against TO-46",
            "TMP117AIDRVR      | TMP117AIYBGR      | WSON-6 against DSBGA-6",
            "ACS712ELCTR-20A-T | LM35DZ            | current against temperature",
            "SHT31-DIS-B       | BME280            | humidity+temperature against humidity+pressure+temperature",
            "BMP280            | BMP180            | I2C+SPI LGA 2.0x2.5 against I2C LGA 3.6x3.8",
    })
    void zero(String original, String candidate, String why) {
        assertEquals(0.0, MPNUtils.calculateSimilarity(original, candidate), 1e-9, why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("looser accuracy, narrower range, another full scale or variant stays below 0.75")
    @CsvSource(delimiter = '|', value = {
            "LM35CZ            | LM35DZ            | D grade +-1.5 C over 0 to 100 C replaces C grade +-1 C over -40 to 110 C",
            "LM35CAZ           | LM35CZ            | +-1 C replaces +-0.5 C",
            "LM35AH            | LM35CAH           | -40 to 110 C replaces -55 to 150 C",
            "TMP117AIDRVR      | TMP117MAIDRVR     | M grade +-0.15 C replaces +-0.1 C",
            "TMP117MAIDRVR     | TMP117NAIDRVR     | N grade +-0.25 C replaces +-0.15 C",
            "SHT35-DIS-B       | SHT30-DIS-B       | SHT30 replaces SHT35",
            "SHT30-DIS-B       | SHT31-DIS-B       | same typical values, different maximum curves: not the same class",
            "ACS712ELCTR-05B-T | ACS712ELCTR-20A-T | +-20 A, 100 mV/A replaces +-5 A, 185 mV/A",
            "ACS712ELCTR-30A-T | ACS712ELCTR-20A-T | +-20 A replaces +-30 A",
            "LM35DZ/NOPB       | LM35DZ/LFT1       | lead form option",
            "LM75BIM-3/NOPB    | LM75BIM-5/NOPB    | specified at 3.3 V against 5 V",
            "DS18B20/T&R       | DS18B20-SL/T&R    | formed leads against straight leads",
    })
    void belowMinimum(String original, String candidate, String why) {
        double s = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(s < 0.75, why + " scored " + s);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("a tighter or wider replacement, or a packaging-only difference, is accepted")
    @CsvSource(delimiter = '|', value = {
            "LM35DZ            | LM35CZ            | C grade is tighter and wider than D",
            "LM35CZ            | LM35CAZ           | CA +-0.5 C replaces C +-1 C",
            "LM35CAH           | LM35AH            | -55 to 150 C replaces -40 to 110 C",
            "TMP117MAIDRVR     | TMP117AIDRVR      | +-0.1 C replaces +-0.15 C",
            "SHT30-DIS-B2.5kS  | SHT35-DIS-B2.5kS  | SHT35 replaces SHT30",
            "SHT30-DIS-B2.5kS  | SHT30-DIS-B10kS   | reel quantity only",
            "DS18B20           | DS18B20+          | lead-free marking only",
            "DS18B20Z          | DS18B20Z/T&R      | tape and reel only",
            "DS18B20           | DS18B20-SL/T&R    | straight leads both",
            "LM75BIMX-3/NOPB   | LM75BIMX-3        | lead-free finish only",
            "LM35CH            | LM35CH/NOPB       | lead-free finish only",
            "ADXL345BCCZ       | ADXL345BCCZ-RL    | reel option",
    })
    void accepted(String original, String candidate, String why) {
        double s = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(s >= 0.75, why + " scored " + s);
    }

    @Test
    @DisplayName("a decoded part against an unknown part is 0.0; two unknown parts stay below 0.4")
    void unknown() {
        assertEquals(0.0, new SensorSimilarityCalculator().calculateSimilarity("BME280", "XYZ123", null), 1e-9);
        assertTrue(new SensorSimilarityCalculator().calculateSimilarity("ABC123", "ABC124", null) <= 0.4);
    }

    @Test
    @DisplayName("the same part is 1.0")
    void same() {
        assertEquals(1.0, MPNUtils.calculateSimilarity("BME280", "BME280"), 1e-9);
    }
}
