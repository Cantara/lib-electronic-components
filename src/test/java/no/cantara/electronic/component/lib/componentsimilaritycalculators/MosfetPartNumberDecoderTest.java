package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.MosfetPartNumberDecoder.Channel;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.MosfetPartNumberDecoder.Decoded;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every entry of {@link MosfetPartNumberDecoder} as absolute values, as printed in the datasheet cited next to the
 * entry in the decoder (volts and amperes as magnitudes, on-resistance in ohms).
 */
class MosfetPartNumberDecoderTest {

    @ParameterizedTest(name = "{0}: {2}-channel {3} V {4} A {5} Ohm {6}")
    @DisplayName("Every order code gives the datasheet values")
    @CsvSource({
            // order code,   device,    channel, volts, amps, rdsOn,  package
            "IRF510,         IRF510,    N, 100, 5.6,  0.54,   TO-220",
            "IRF510PBF,      IRF510,    N, 100, 5.6,  0.54,   TO-220",
            "IRF510PBF-BE3,  IRF510,    N, 100, 5.6,  0.54,   TO-220",
            "IRF520,         IRF520,    N, 100, 9.2,  0.27,   TO-220",
            "IRF520PBF,      IRF520,    N, 100, 9.2,  0.27,   TO-220",
            "IRF520PBF-BE3,  IRF520,    N, 100, 9.2,  0.27,   TO-220",
            "IRF530,         IRF530,    N, 100, 14,   0.16,   TO-220",
            "IRF530PBF,      IRF530,    N, 100, 14,   0.16,   TO-220",
            "IRF530PBF-BE3,  IRF530,    N, 100, 14,   0.16,   TO-220",
            "SIHF530-GE3,    IRF530,    N, 100, 14,   0.16,   TO-220",
            "IRF540,         IRF540,    N, 100, 28,   0.077,  TO-220",
            "IRF540PBF,      IRF540,    N, 100, 28,   0.077,  TO-220",
            "IRF540PBF-BE3,  IRF540,    N, 100, 28,   0.077,  TO-220",
            "IRF640,         IRF640,    N, 200, 18,   0.18,   TO-220",
            "IRF640PBF,      IRF640,    N, 200, 18,   0.18,   TO-220",
            "IRF640PBF-BE3,  IRF640,    N, 200, 18,   0.18,   TO-220",
            "IRF9530,        IRF9530,   P, 100, 12,   0.30,   TO-220",
            "IRF9530PBF,     IRF9530,   P, 100, 12,   0.30,   TO-220",
            "IRF9530PBF-BE3, IRF9530,   P, 100, 12,   0.30,   TO-220",
            "IRF9540,        IRF9540,   P, 100, 19,   0.20,   TO-220",
            "IRF9540PBF,     IRF9540,   P, 100, 19,   0.20,   TO-220",
            "IRF9540PBF-BE3, IRF9540,   P, 100, 19,   0.20,   TO-220",
            "IRF3205,        IRF3205,   N, 55,  110,  0.008,  TO-220",
            "IRF3205PBF,     IRF3205,   N, 55,  110,  0.008,  TO-220",
            "IRF4905,        IRF4905,   P, 55,  74,   0.02,   TO-220",
            "IRF4905PBF,     IRF4905,   P, 55,  74,   0.02,   TO-220",
            "IRF5305,        IRF5305,   P, 55,  31,   0.06,   TO-220",
            "IRF5305PBF,     IRF5305,   P, 55,  31,   0.06,   TO-220",
            "IRF530N,        IRF530N,   N, 100, 17,   0.090,  TO-220",
            "IRF530NPBF,     IRF530N,   N, 100, 17,   0.090,  TO-220",
            "IRF540N,        IRF540N,   N, 100, 33,   0.044,  TO-220",
            "IRF540NPBF,     IRF540N,   N, 100, 33,   0.044,  TO-220",
            "IRF640N,        IRF640N,   N, 200, 18,   0.15,   TO-220",
            "IRF640NPBF,     IRF640N,   N, 200, 18,   0.15,   TO-220",
            "IRF9530N,       IRF9530N,  P, 100, 14,   0.20,   TO-220",
            "IRF9530NPBF,    IRF9530N,  P, 100, 14,   0.20,   TO-220",
            "IRF9540N,       IRF9540N,  P, 100, 23,   0.117,  TO-220",
            "IRF9540NPBF,    IRF9540N,  P, 100, 23,   0.117,  TO-220",
            "IRFZ44N,        IRFZ44N,   N, 55,  49,   0.0175, TO-220",
            "IRFZ44NPBF,     IRFZ44N,   N, 55,  49,   0.0175, TO-220",
            "FQP30N06,       FQP30N06,  N, 60,  30,   0.040,  TO-220",
            "FQP50N06,       FQP50N06,  N, 60,  50,   0.022,  TO-220",
            "FQP13N10,       FQP13N10,  N, 100, 12.8, 0.180,  TO-220",
            "FQP44N10,       FQP44N10,  N, 100, 43.5, 0.039,  TO-220",
            "FQP47P06,       FQP47P06,  P, 60,  47,   0.026,  TO-220",
            "FDS6680A,       FDS6680A,  N, 30,  12.5, 0.0095, SO-8",
            "FDS4435BZ,      FDS4435BZ, P, 30,  8.8,  0.020,  SO-8",
            "STP55NF06,      STP55NF06, N, 60,  50,   0.018,  TO-220",
            "STP80NF70,      STP80NF70, N, 68,  98,   0.0098, TO-220",
    })
    void everyOrderCode(String orderCode, String device, Channel channel, double volts, double amps, double rdsOn,
                        String packageName) {
        Decoded d = MosfetPartNumberDecoder.decode(orderCode);
        assertFalse(d.isEmpty());
        assertEquals(device, d.device().orElseThrow());
        assertEquals(channel, d.channel().orElseThrow());
        assertEquals(volts, d.volts().orElseThrow(), 0.0);
        assertEquals(amps, d.amps().orElseThrow(), 0.0);
        assertEquals(rdsOn, d.rdsOnOhms().orElseThrow(), 0.0);
        assertEquals(packageName, d.packageName().orElseThrow());
    }

    @Test
    @DisplayName("The table above lists every order code the decoder knows")
    void tableIsComplete() {
        assertEquals(49, MosfetPartNumberDecoder.orderCodeCount());
    }

    @Test
    @DisplayName("Case and surrounding blanks do not matter")
    void caseAndBlanks() {
        assertEquals("IRF540N", MosfetPartNumberDecoder.decode(" irf540npbf ").device().orElseThrow());
        assertEquals("IRF530", MosfetPartNumberDecoder.decode("SiHF530-GE3").device().orElseThrow());
        assertEquals("FQP30N06", MosfetPartNumberDecoder.decode("Fqp30N06").device().orElseThrow());
    }

    @ParameterizedTest
    @DisplayName("Anything that is not a listed order code is unknown: every field empty, no guess, no default")
    @ValueSource(strings = {
            "", " ", "IRF", "IRF53", "IRF5300", "IRF531", "IRF1404", "IRF1405",
            // other devices that share a prefix with a listed one
            "IRF540Z", "IRF540A", "IRF540S", "IRF540NS", "IRF540NL", "IRF640NS", "IRF640NL", "IRFI540N",
            "IRL540N", "IRL530N", "IRFP150N", "IRFP260N", "IRFB3077", "IRFB4227", "IRL7833", "IRL2203N", "IRLZ44",
            "FQP30N06L", "FQP50N06L", "FQP13N10L", "FQD30N06", "FQU30N06", "FQPF30N06", "FQP19P10", "FQP9N25",
            "FDS6680", "FDS4435", "FDS6680P", "FDS4435A", "FDP30N06L",
            "STB55NF06", "STP55NF06FP", "STP55NF06L", "STF530", "STF530N", "STF540", "STP20N20", "STB80NF55",
            // suffixes no listed datasheet prints for that device
            "IRF540N-ND", "IRF540NTRPBF", "FQP30N06PBF", "STP55NF06PBF", "IRF3205PBF-BE3", "SIHF540-GE3",
            "IRF530-BE3", "IRF530PBFBE3", "IRF530 PBF",
            // other vendors and other component types
            "AO3401", "AO3401A", "PSMN3R5-30YL", "IPP060N06N", "BSC0902NS", "TK39A60W", "DMP3099L", "SI2302",
            "2N7000", "2N7002", "BSS138", "BSS84", "LM358", "CRCW060310K0FKEA", "GRM188R71H104KA93D",
    })
    void unknownIsEmpty(String mpn) {
        Decoded d = MosfetPartNumberDecoder.decode(mpn);
        assertTrue(d.isEmpty(), mpn);
        assertTrue(d.device().isEmpty());
        assertTrue(d.channel().isEmpty());
        assertTrue(d.volts().isEmpty());
        assertTrue(d.amps().isEmpty());
        assertTrue(d.rdsOnOhms().isEmpty());
        assertTrue(d.packageName().isEmpty());
    }

    @Test
    @DisplayName("null is unknown")
    void nullIsEmpty() {
        assertTrue(MosfetPartNumberDecoder.decode(null).isEmpty());
    }
}
