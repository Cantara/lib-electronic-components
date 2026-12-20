package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.ConnectorPartNumberDecoder.Decoded;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Documents: TE product pages (te.com/en/product-1-284392-0.html and others), Samtec TSW and SSW, JST series pages, Harwin M20-999. */
class ConnectorPartNumberDecoderTest {

    @Test
    void teBuchananAndAmpCt() {
        Decoded a = ConnectorPartNumberDecoder.decode("1-284392-0");
        assertEquals("3.81", a.pitchMm().get());
        assertEquals(10, a.positions().getAsInt());
        assertEquals(12, ConnectorPartNumberDecoder.decode("1-284392-2").positions().getAsInt());
        assertEquals(2, ConnectorPartNumberDecoder.decode("282836-2").positions().getAsInt());
        assertEquals("5.00", ConnectorPartNumberDecoder.decode("282836-2").pitchMm().get());
        assertEquals("10.00", ConnectorPartNumberDecoder.decode("282838-2").pitchMm().get());
        Decoded ct = ConnectorPartNumberDecoder.decode("1-292161-0");
        assertEquals("2.00", ct.pitchMm().get());
        assertEquals("male", ct.gender().get());
        assertEquals(10, ct.positions().getAsInt());
        assertTrue(ConnectorPartNumberDecoder.decode("2-284392-0").isEmpty(), "prefix 2- is not read");
        assertTrue(ConnectorPartNumberDecoder.decode("282999-2").isEmpty());
    }

    @Test
    void samtecKeyIsReadFromTheCatalogPages() {
        Decoded d = ConnectorPartNumberDecoder.decode("TSW-105-07-L-D");
        assertEquals("2.54", d.pitchMm().get());
        assertEquals(10, d.positions().getAsInt());
        assertEquals(2, d.rows().getAsInt());
        assertEquals("male", d.gender().get());
        assertEquals("THT", d.mounting().get());
        assertEquals("female", ConnectorPartNumberDecoder.decode("SSW-105-01-L-S").gender().get());
        assertEquals("right angle", ConnectorPartNumberDecoder.decode("TSW-105-07-L-S-RA").orientation().get());
        assertEquals("5.08", ConnectorPartNumberDecoder.decode("TSW-205-07-L-S").pitchMm().get());
        assertTrue(ConnectorPartNumberDecoder.decode("TSW-105-07-G-S").isEmpty(), "G is a SSW plating code, not TSW");
        assertTrue(ConnectorPartNumberDecoder.decode("TSW-155-07-L-S").isEmpty(), "pins per row 01 to 50");
        assertTrue(ConnectorPartNumberDecoder.decode("TSW-105-07-L-S-ZZ").isEmpty(), "option not in the page list");
    }

    @Test
    void jstSeries() {
        assertEquals("2.5", ConnectorPartNumberDecoder.decode("B4B-XH-A").pitchMm().get());
        assertEquals(4, ConnectorPartNumberDecoder.decode("B4B-XH-A").positions().getAsInt());
        assertEquals(12, ConnectorPartNumberDecoder.decode("XHP-12").positions().getAsInt());
        assertEquals("2.0", ConnectorPartNumberDecoder.decode("PHR-4").pitchMm().get());
        assertEquals("1.0", ConnectorPartNumberDecoder.decode("SM04B-SRSS-TB").pitchMm().get());
        assertEquals("1.25", ConnectorPartNumberDecoder.decode("SM04B-GHS-TB").pitchMm().get());
        assertEquals("1.5", ConnectorPartNumberDecoder.decode("B4B-ZR-SM4-TF").pitchMm().get());
        assertTrue(ConnectorPartNumberDecoder.decode("B4B-XH-A").mounting().isEmpty(), "the page does not say");
        assertTrue(ConnectorPartNumberDecoder.decode("B4B-XH-A").gender().isEmpty());
        assertTrue(ConnectorPartNumberDecoder.decode("B4B-XH-A-1").isEmpty(), "not in the XH table");
        assertTrue(ConnectorPartNumberDecoder.decode("B25B-XH-A").isEmpty());
    }

    @Test
    void harwinM20() {
        Decoded d = ConnectorPartNumberDecoder.decode("M20-9990345");
        assertEquals("2.54", d.pitchMm().get());
        assertEquals(3, d.positions().getAsInt());
        assertEquals("Au", d.plating().get());
        assertTrue(ConnectorPartNumberDecoder.decode("M20-9991145").isEmpty(), "11 positions is not listed");
        assertTrue(ConnectorPartNumberDecoder.decode("M20-9990346").plating().isEmpty());
    }

    @Test
    void notDecoded() {
        for (String p : new String[]{"43045-0400", "22-01-2047", "61300411121", "505478-0001", "", "XYZ"}) {
            assertTrue(ConnectorPartNumberDecoder.decode(p).isEmpty(), p);
        }
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("hostile connector pairs through MPNUtils: 0.0 on pitch, pins, rows, gender; below 0.75 on series or variant")
    @CsvSource(delimiter = '|', value = {
            "1-292161-0       | 1-284392-0       | 0.0  | 2 mm AMP CT header against 3.81 mm Buchanan terminal block (1.000 before)",
            "1-284392-0       | 1-284392-2       | 0.0  | 10 against 12 positions",
            "282836-2         | 282836-4         | 0.0  | 2 against 4 positions",
            "282837-2         | 282838-2         | 0.0  | 5.08 against 10 mm",
            "B4B-XH-A         | B5B-XH-A         | 0.0  | 4 against 5 circuits",
            "B4B-XH-A         | B4B-PH-K-S       | 0.0  | 2.5 against 2.0 mm",
            "TSW-105-07-L-S   | TSW-105-07-L-D   | 0.0  | single against double row",
            "TSW-105-07-L-S   | TSW-205-07-L-S   | 0.0  | 2.54 against 5.08 mm",
            "TSW-105-07-L-S   | SSW-105-07-L-S   | 0.0  | male against female",
            "M20-9990345      | M20-9990445      | 0.0  | 3 against 4 positions",
    })
    void zero(String original, String candidate, double expected, String why) {
        assertEquals(expected, MPNUtils.calculateSimilarity(original, candidate), 1e-9, why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("same pitch, pins and rows but another series, form or lead style stays below 0.75")
    @CsvSource(delimiter = '|', value = {
            "282842-2         | 282838-2         | both 2 positions at 10 mm, different series",
            "XHP-4            | B4B-XH-A         | housing against header form",
            "B4B-XH-A         | S4B-XH-A         | other form",
            "TSW-105-07-L-S   | TSW-105-08-L-S   | other lead style",
            "TSW-105-07-L-S   | TSW-105-07-L-S-RA| straight against right angle",
            "M20-9990345      | M20-9990346      | other size or finish code",
            "M20-9990345      | TSW-103-07-L-S   | other vendor, same pitch, count and rows",
    })
    void belowMinimum(String original, String candidate, String why) {
        double s = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(s < 0.75, why + " scored " + s);
    }

    @Test
    @DisplayName("plating alone does not make a pair a mismatch")
    void platingOnly() {
        double s = MPNUtils.calculateSimilarity("TSW-105-07-L-S", "TSW-105-07-F-S");
        assertTrue(s >= 0.75, "scored " + s);
        assertTrue(s < 1.0);
    }
}
