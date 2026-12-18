package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResistorValueExtractorTest {

    @ParameterizedTest(name = "{0} = {1} ohm")
    @CsvSource({
            // bare RKM codes
            "10K, 10000", "4K7, 4700", "10K0, 10000", "100R, 100", "R100, 0.1", "4R70, 4.7", "1M, 1000000",
            "0R, 0", "1K5, 1500", "2M2, 2200000", "47K, 47000",
            // bare EIA codes
            "103, 10000", "1002, 10000", "1003, 100000", "471, 470", "4701, 4700", "000, 0", "0000, 0",
            // with unit text and case
            "10k, 10000", "10 kΩ, 10000", "4.7k, ",
            // Vishay CRCW
            "CRCW060310K0FKEA, 10000", "CRCW06034K70FKEA, 4700", "CRCW0603100RFKEA, 100",
            "CRCW06031M00FKEA, 1000000", "CRCW06030000Z0EA, 0", "CRCW080549R9FKEA, 49.9",
            // Yageo RC
            "RC0603FR-0710KL, 10000", "RC0603FR-071KL, 1000", "RC0603FR-0747KL, 47000",
            "RC0603FR-074K7L, 4700", "RC0603FR-07100RL, 100", "RC0603FR-070RL, 0", "RC0402JR-07100KL, 100000",
            // Panasonic ERJ
            "ERJ-3EKF1002V, 10000", "ERJ-3GEYJ103V, 10000", "ERJ-3EKF1003V, 100000", "ERJ-2RKF1001X, 1000",
    })
    void decodes(String input, Double expectedOhms) {
        var result = ResistorValueExtractor.ohms(input);
        if (expectedOhms == null) {
            assertTrue(result.isEmpty(), input + " should be unreadable but gave " + result);
        } else {
            assertTrue(result.isPresent(), input + " not decoded");
            assertEquals(expectedOhms, result.getAsDouble(), 1e-9, input);
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "LM358", "GRM188R71H104KA93D", "XYZ-1234-A", "0603", "10-pin", "ABC", "RC", "CRCW0603"})
    void unreadableInputGivesEmpty(String input) {
        assertTrue(ResistorValueExtractor.ohms(input).isEmpty(), "gave a value for: " + input);
    }

    @Test
    void caseSizeIsNeverReadAsValue() {
        // 0603 is a case size. As a bare string it is a 4-digit EIA code (60 x 10^3) and is not a part number.
        assertTrue(ResistorValueExtractor.ohms("RC0603FR").isEmpty());
        assertTrue(ResistorValueExtractor.ohms("CRCW0603").isEmpty());
    }
}
