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
            // with unit text and case
            "10k, 10000", "10 kΩ, 10000", "R047, 0.047", "R22, 0.22",
            // Vishay CRCW
            "CRCW060310K0FKEA, 10000", "CRCW06034K70FKEA, 4700", "CRCW0603100RFKEA, 100",
            "CRCW06031M00FKEA, 1000000", "CRCW06030000Z0EA, 0", "CRCW080549R9FKEA, 49.9",
            // Yageo RC
            "RC0603FR-0710KL, 10000", "RC0603FR-071KL, 1000", "RC0603FR-0747KL, 47000",
            "RC0603FR-074K7L, 4700", "RC0603FR-07100RL, 100", "RC0603FR-070RL, 0", "RC0402JR-07100KL, 100000",
            // Panasonic ERJ
            "ERJ-3EKF1002V, 10000", "ERJ-3GEYJ103V, 10000", "ERJ-3EKF1003V, 100000", "ERJ-2RKF1001X, 1000",
            // Panasonic ERJ jumper (+-5 % document: R00 after the tolerance code 0) and a +-1 % value with R
            "ERJ-3GEY0R00V, 0", "ERJ-3EKF1R00V, 1",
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
    @ValueSource(strings = {" ", "LM358", "GRM188R71H104KA93D", "XYZ-1234-A", "0603", "10-pin", "ABC", "RC", "CRCW0603",
            // bare digits are never read as a value (case sizes, part number fragments, EIA codes without a vendor)
            "7805", "555", "1608", "0075", "103", "1002", "100", "000",
            // no digit, or milli
            "R", "K", "M", "ROHM", "R2512", "10m", "10mΩ",
            // Panasonic low-resistance series (2BW, 3BW, 8BW, 6BW, 8RQ, 3LW, 3RQ) are in neither cited ERJ document
            "ERJ2BWGR047X", "ERJ-3BWFR020V", "ERJ-8BWFR010V", "ERJ-6BWFR100V", "ERJ-8RQFR102V", "ERJ-3LWFR005V",
            "ERJ-3RQFR22V"})
    void unreadableInputGivesEmpty(String input) {
        assertTrue(ResistorValueExtractor.ohms(input).isEmpty(), "gave a value for: " + input);
    }

    @ParameterizedTest(name = "{0} is case size {1}")
    @CsvSource({
            "CRCW060310K0FKEA, 0603", "CRCW080549R9FKEA, 0805", "RC0402JR-07100KL, 0402", "RC0603FR-0710KL, 0603",
            "ERJ-3EKF1002V, 0603", "ERJ-1GNF1002C, 0201", "ERJ-6ENF1002V, 0805", "ERJ-8ENF1001V, 1206",
    })
    void caseSize(String mpn, String size) {
        assertEquals(size, ResistorValueExtractor.caseSize(mpn).orElse(null), mpn);
    }

    @Test
    void caseSizeIsEmptyForUnknownFormats() {
        assertTrue(ResistorValueExtractor.caseSize("XYZ-1234").isEmpty());
        assertTrue(ResistorValueExtractor.caseSize("ERJ2BWGR047X").isEmpty()); // series not in the ERJ documents
        assertTrue(ResistorValueExtractor.caseSize(null).isEmpty());
    }

    @Test
    void caseSizeIsNeverReadAsValue() {
        // 0603 is a case size. As a bare string it is a 4-digit EIA code (60 x 10^3) and is not a part number.
        assertTrue(ResistorValueExtractor.ohms("RC0603FR").isEmpty());
        assertTrue(ResistorValueExtractor.ohms("CRCW0603").isEmpty());
    }
}
