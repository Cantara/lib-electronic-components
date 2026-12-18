package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CapacitorPartNumberDecoderTest {

    @ParameterizedTest(name = "{0}: {1} F, {2} V, {3}")
    @CsvSource({
            "GRM188R71H104KA93D, 1.0e-7,  50,  X7R",
            "GRM188R71H105KA12D, 1.0e-6,  50,  X7R",
            "GRM188R71H103KA01D, 1.0e-8,  50,  X7R",
            "GRM188R61E106MA73D, 1.0e-5,  25,  X5R",
            "GRM188R61H104KA93D, 1.0e-7,  50,  X5R",
            "GRM188R71C104KA93D, 1.0e-7,  16,  X7R",
            "GRM1555C1H100JA01D, 1.0e-11, 50,  C0G",
            "GRM1885C1H101JA01D, 1.0e-10, 50,  C0G",
            "GRM1555C1H1R0BA01D, 1.0e-12, 50,  C0G",
            "C0603C104K5RACTU,   1.0e-7,  50,  X7R",
            "C0603C105K5RACTU,   1.0e-6,  50,  X7R",
            "C0805C106K8PACTU,   1.0e-5,  10,  X5R",
            "C0402C103K4RACTU,   1.0e-8,  16,  X7R",
            "C0603C100J5GACTU,   1.0e-11, 50,  C0G",
    })
    void decodes(String mpn, double farads, double volts, String dielectric) {
        var d = CapacitorPartNumberDecoder.decode(mpn);
        assertTrue(d.farads().isPresent(), mpn + " capacitance not decoded");
        assertEquals(farads, d.farads().getAsDouble(), farads * 1e-9, mpn);
        assertTrue(d.volts().isPresent(), mpn + " voltage not decoded");
        assertEquals(volts, d.volts().getAsDouble(), 1e-9, mpn);
        assertEquals(dielectric, d.dielectric().orElse(null), mpn);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "LM358", "XYZ-104K-A", "RC0603FR-0710KL", "GRM", "C0603", "104", "GRM188R71H"})
    void unreadableGivesEmpty(String mpn) {
        var d = CapacitorPartNumberDecoder.decode(mpn);
        assertTrue(d.farads().isEmpty(), "capacitance for: " + mpn);
        assertTrue(d.volts().isEmpty(), "voltage for: " + mpn);
        assertTrue(d.dielectric().isEmpty(), "dielectric for: " + mpn);
    }
}
