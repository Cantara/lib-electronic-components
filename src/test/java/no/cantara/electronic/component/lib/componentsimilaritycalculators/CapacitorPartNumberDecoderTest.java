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
            // KEMET sub-10 pF codes: third digit 9 = x0.1, 8 = x0.01 (KEMET C0G datasheet)
            "C1206C229C5GACTU,   2.2e-12, 50,  C0G",
            "C0603C109C5GACTU,   1.0e-12, 50,  C0G",
            "C0603C508C5GACTU,   5.0e-13, 50,  C0G",
            // every KEMET voltage code
            "C0603C104K9RACTU,   1.0e-7,  6.3, X7R",
            "C0603C104K8RACTU,   1.0e-7,  10,  X7R",
            "C0603C104K4RACTU,   1.0e-7,  16,  X7R",
            "C0603C104K3RACTU,   1.0e-7,  25,  X7R",
            "C0603C104K6RACTU,   1.0e-7,  35,  X7R",
            "C0603C104K1RACTU,   1.0e-7,  100, X7R",
            "C0603C104K2RACTU,   1.0e-7,  200, X7R",
            "C0603C104KARACTU,   1.0e-7,  250, X7R",
            "C0603C104K7PACTU,   1.0e-7,  4,   X5R",
            // every Murata voltage code in the Murata part numbering table
            "GRM188R70J104KA01D, 1.0e-7,  6.3,  X7R",
            "GRM188R71A104KA01D, 1.0e-7,  10,   X7R",
            "GRM188R71C104KA01D, 1.0e-7,  16,   X7R",
            "GRM188R71E104KA01D, 1.0e-7,  25,   X7R",
            "GRM188R6YA105KA12D, 1.0e-6,  35,   X5R",
            "GRM155R60G105ME19D, 1.0e-6,  4,    X5R",
            "GRM188R72A104KA01D, 1.0e-7,  100,  X7R",
            "GRM188R72D104KA01D, 1.0e-7,  200,  X7R",
            "GRM188R72E104KA01D, 1.0e-7,  250,  X7R",
            "GRM188R71J104KA01D, 1.0e-7,  63,   X7R",
            "GRM188R72H104KA01D, 1.0e-7,  500,  X7R",
            // other Murata temperature characteristics
            "GRM188C71H104KA01D, 1.0e-7,  50,   X7S",
            "GRM188C61H104KA01D, 1.0e-7,  50,   X5S",
    })
    void decodes(String mpn, double farads, double volts, String dielectric) {
        var d = CapacitorPartNumberDecoder.decode(mpn);
        assertTrue(d.farads().isPresent(), mpn + " capacitance not decoded");
        assertEquals(farads, d.farads().getAsDouble(), farads * 1e-9, mpn);
        assertTrue(d.volts().isPresent(), mpn + " voltage not decoded");
        assertEquals(volts, d.volts().getAsDouble(), 1e-9, mpn);
        assertEquals(dielectric, d.dielectric().orElse(null), mpn);
    }

    @ParameterizedTest(name = "{0} is case size {1}")
    @CsvSource({
            "GRM188R71H104KA93D, 0603", "GRM155R60G105ME19D, 0402", "GRM21BR71H104KA01L, 0805",
            "GRM31CR71H105KA12L, 1206", "GRM033R71C104KE14D, 0201", "GRM32ER71H106KA12L, 1210",
            "C0603C104K5RACTU, 0603", "C0402C103K4RACTU, 0402", "C0805C106K8PACTU, 0805",
    })
    void decodesSize(String mpn, String size) {
        assertEquals(size, CapacitorPartNumberDecoder.decode(mpn).size().orElse(null), mpn);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "LM358", "XYZ-104K-A", "RC0603FR-0710KL", "GRM", "C0603", "104", "GRM188R71H", "GRM188R71H104"})
    void unreadableGivesEmpty(String mpn) {
        var d = CapacitorPartNumberDecoder.decode(mpn);
        assertTrue(d.farads().isEmpty(), "capacitance for: " + mpn);
        assertTrue(d.volts().isEmpty(), "voltage for: " + mpn);
        assertTrue(d.dielectric().isEmpty(), "dielectric for: " + mpn);
    }
}
