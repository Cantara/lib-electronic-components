package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tolerance letters as read from the numbering documents cited in the two decoders. Unlisted letters give empty. */
class ToleranceDecoderTest {

    @ParameterizedTest(name = "{0} = {1} %")
    @CsvSource({
            "CRCW0603562RFKEA, 1", "CRCW0603562RJNEA, 5", "CRCW060310K0FKEA, 1",
            "RC0603FR-0756RL, 1", "RC0603JR-0756RL, 5", "RC0603FR-07562RL, 1",
            "ERJ-3EKF1002V, 1", "ERJ-3GEYJ103V, 5", "ERJ-3RBD1002V, 0.5", "ERJ-6ENF1002V, 1",
    })
    void resistorTolerance(String mpn, double percent) {
        assertEquals(percent, ResistorValueExtractor.tolerancePercent(mpn).getAsDouble());
    }

    @ParameterizedTest
    @ValueSource(strings = {"CRCW0603562RZKEA", "CRCW06030000Z0EA", "RC0603GR-0756RL", "ERJ-3EKG1002V",
            "ERJ2BWGR047X", "562R", "4K7", "10K", "", "GRM188B11H102KA01D"})
    void resistorToleranceUnreadable(String mpn) {
        assertTrue(ResistorValueExtractor.tolerancePercent(mpn).isEmpty(), mpn);
    }

    @ParameterizedTest(name = "{0} = {1} %")
    @CsvSource({
            "GRM188B11H102FA01D, 1", "GRM188B11H102GA01D, 2", "GRM188B11H102JA01D, 5",
            "GRM188B11H102KA01D, 10", "GRM188B11H102MA01D, 20",
            "C0805C104J5RACTU, 5", "C0805C104K5RACTU, 10", "C0805C104M5RACTU, 20",
    })
    void capacitorTolerance(String mpn, double percent) {
        assertEquals(percent, CapacitorPartNumberDecoder.decode(mpn).tolerancePercent().getAsDouble());
    }

    /** Absolute tolerances in pF become a percentage of the decoded capacitance. */
    @ParameterizedTest(name = "{0} = {1} %")
    @CsvSource({
            "GRM1555C1H1R0BA01D, 10",     // 0.1 pF on 1.0 pF
            "GRM1555C1H1R0CA01D, 25",     // 0.25 pF on 1.0 pF
            "GRM1555C1H1R0DA01D, 50",     // D is 0.5 pF below 10 pF
            "GRM1555C1H1R0WA01D, 5",      // 0.05 pF on 1.0 pF
            "GRM1555C1H100DA01D, 0.5",    // D is 0.5 % from 10 pF up
            "GRM1555C1H101CA01D, 0.25",   // 0.25 pF on 100 pF
            "C0603C109C5GACTU, 25",       // KEMET C0G: 0.25 pF on 1.0 pF
            "C0603C109B5GACTU, 10",
            "C0603C229D5GACTU, 22.727272727272727",
            "C0402C100F5GACTU, 1",        // C0G table lists F = 1 %
    })
    void capacitorToleranceFromPicofarads(String mpn, double percent) {
        assertEquals(percent, CapacitorPartNumberDecoder.decode(mpn).tolerancePercent().getAsDouble(), 1e-9);
    }

    @ParameterizedTest
    @ValueSource(strings = {"GRM188B11H102RA01D", "C0805C104F5RACTU", "C0805C104J8PACTU",
            "C0805C104D5RACTU", "C0805C104B5RACTU"})
    void capacitorToleranceUnreadable(String mpn) {
        CapacitorPartNumberDecoder.Decoded d = CapacitorPartNumberDecoder.decode(mpn);
        assertTrue(d.tolerancePercent().isEmpty(), mpn);
        assertTrue(d.farads().isPresent(), mpn + " is still decoded");
    }
}
