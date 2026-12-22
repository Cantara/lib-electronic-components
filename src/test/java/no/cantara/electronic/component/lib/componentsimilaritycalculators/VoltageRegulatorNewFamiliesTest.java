package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.ComponentTypeDetector;
import no.cantara.electronic.component.lib.MPNUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The regulator families decoded from their ordering documents in this change: Texas Instruments TLV758P, TLV755P,
 * TPS731, TLV733P, TLV700 and TLV62569 (package option addendum and device nomenclature table of each datasheet),
 * Diodes Incorporated AP2127 and onsemi NCP115 (ordering information tables). Every expected value was read from the
 * document named in the decoder.
 */
class VoltageRegulatorNewFamiliesTest {

    private static VoltageRegulatorPartNumberDecoder.Decoded decode(String mpn) {
        return VoltageRegulatorPartNumberDecoder.decode(mpn);
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("an ordering code of the table decodes: series, kind, topology, volts, amps, package, temperature")
    @CsvSource({
            // TI: two voltage digits = d.d V, three = d.dd V (Device Nomenclature)
            "TLV75533PDBVR,    TLV755P,   FIXED,      LINEAR, 3.3,  0.5,  SOT-25,                   -40..125",
            "TLV75533PDRVR,    TLV755P,   FIXED,      LINEAR, 3.3,  0.5,  WSON-6 (DRV),             -40..125",
            "TLV755185PDQNR,   TLV755P,   FIXED,      LINEAR, 1.85, 0.5,  X2SON-4,                  -40..125",
            "TLV755075PDQNR,   TLV755P,   FIXED,      LINEAR, 0.75, 0.5,  X2SON-4,                  -40..125",
            "TLV75533PDYDR,    TLV755P,   FIXED,      LINEAR, 3.3,  0.5,  SOT-25 thermal pad (DYD), -40..125",
            "TLV75533PDQNRM3,  TLV755P,   FIXED,      LINEAR, 3.3,  0.5,  X2SON-4,                  -40..125",
            // 01 = adjustable where the table says so
            "TLV75801PDBVR,    TLV758P,   ADJUSTABLE, LINEAR, ,     0.5,  SOT-25,                   -40..125",
            "TLV75801PDBVJ,    TLV758P,   ADJUSTABLE, LINEAR, ,     0.5,  SOT-25,                   -40..125",
            "TPS73101DBVR,     TPS731,    ADJUSTABLE, LINEAR, ,     0.15, SOT-25,                   -40..125",
            "TPS731125DBVR,    TPS731,    FIXED,      LINEAR, 1.25, 0.15, SOT-25,                   -40..125",
            "TPS73118DBVR1G4,  TPS731,    FIXED,      LINEAR, 1.8,  0.15, SOT-25,                   -40..125",
            "TLV73312PDQNR3,   TLV733P,   FIXED,      LINEAR, 1.2,  0.3,  X2SON-4,                  -40..125",
            "TLV733285PDBVR,   TLV733P,   FIXED,      LINEAR, 2.85, 0.3,  SOT-25,                   -40..125",
            "TLV70033DCKR,     TLV700,    FIXED,      LINEAR, 3.3,  0.2,  SC70-5,                   -40..125",
            "TLV70036DSET,     TLV700,    FIXED,      LINEAR, 3.6,  0.2,  WSON-6 (DSE),             -40..125",
            "TLV62569DBVR,     TLV62569,  ADJUSTABLE, BUCK,   ,     2.0,  SOT-25,                   -40..125",
            "TLV62569PDRLR,    TLV62569P, ADJUSTABLE, BUCK,   ,     2.0,  SOT-5X3-6,                -40..125",
            // Diodes AP2127: TRG1 (tape and reel, green) is a packaging code
            "AP2127K-3.3TRG1,  AP2127,    FIXED,      LINEAR, 3.3,  0.3,  SOT-25,                   -40..85",
            "AP2127K-4.75TRG1, AP2127,    FIXED,      LINEAR, 4.75, 0.3,  SOT-25,                   -40..85",
            "AP2127N3-1.5TRG1, AP2127,    FIXED,      LINEAR, 1.5,  0.3,  SOT-23-3,                 -40..85",
            "AP2127K-ADJTRG1,  AP2127,    ADJUSTABLE, LINEAR, ,     0.3,  SOT-25,                   -40..85",
            // onsemi NCP115: A normal, C slow slew rate; three voltage digits
            "NCP115AMX330TCG,  NCP115A,   FIXED,      LINEAR, 3.3,  0.3,  XDFN4,                    -40..85",
            "NCP115CMX105TCG,  NCP115C,   FIXED,      LINEAR, 1.05, 0.3,  XDFN4,                    -40..85",
            "NCP115ASN180T1G,  NCP115A,   FIXED,      LINEAR, 1.8,  0.3,  TSOP-5,                   -40..85",
    })
    void decodes(String mpn, String series, String kind, String topology, Double volts, double amps, String pkg,
                 String temp) {
        VoltageRegulatorPartNumberDecoder.Decoded d = decode(mpn);
        assertEquals(series, d.series().orElse(null), mpn);
        assertEquals(kind, d.kind().map(Enum::name).orElse(null));
        assertEquals(topology, d.topology().map(Enum::name).orElse(null));
        if (volts == null) {
            assertTrue(d.volts().isEmpty(), "adjustable: no voltage");
        } else {
            assertEquals(volts, d.volts().orElseThrow(), 1e-9);
        }
        assertEquals(amps, d.amps().orElseThrow(), 1e-9);
        assertEquals(pkg, d.packageName().orElse(null));
        assertEquals(temp, d.temperatureRange().orElse(null));
        assertEquals("POSITIVE", d.polarity().map(Enum::name).orElse(null));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("a name the tables do not print is unknown, never a guess")
    @ValueSource(strings = {
            "TLV75533PDCKR",      // TLV755P is not offered in DCK
            "TLV75534PDBVR",      // no 3.4 V TLV755P in the addendum
            "TLV75833PDBVR",      // TLV758P is adjustable only
            "TPS73233DBVR",       // TPS732: another document
            "TLV73312PQDRVRQ1",   // the automotive Q1 parts: another document
            "TLV70033DBVR",       // TLV700 is not offered in DBV
            "TLV62569PDBVR",      // the P (power good) version is printed in DRL only
            "AP2127N3-3.3TRG1",   // SOT-23-3 only in 1.2 and 1.5 V
            "NCP115AMX330",       // without the shipping code the table prints
            "NCP115AMX340TCG",    // no 3.4 V option
            "TLV7553PDBVR",       // TLV755 needs two or three voltage digits
    })
    void unknown(String mpn) {
        assertTrue(decode(mpn).isEmpty(), mpn);
    }

    @Test
    @DisplayName("the TI families are typed (they were untyped, and an untyped pair scores 0.0)")
    void typed() {
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("TLV75533PDBVR"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("TPS73101DBVR"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, ComponentTypeDetector.determineComponentType("TLV70033DCKR"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_SWITCHING_TI, ComponentTypeDetector.determineComponentType("TLV62569DBVR"));
        assertEquals(ComponentType.VOLTAGE_REGULATOR_LINEAR_TI, MPNUtils.getComponentType("TLV73312PDQNR"));
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("scores: the same device in another quantity is 1.0; another voltage 0.0; another package, series or variant held at 0.74")
    @CsvSource({
            "TLV75533PDBVR,   TLV75533PDBVT,   1.0",
            "TPS73133DBVR,    TPS73133DBVRM3,  1.0",
            "AP2127K-3.3TRG1, AP2127K-3.3,     1.0",
            "TLV75533PDBVR,   TLV75518PDBVR,   0.0",
            "TPS73101DBVR,    TPS73133DBVR,    0.0",
            "TLV75533PDBVR,   TLV75533PDRVR,   0.74",
            "TLV73333PDBVR,   TLV75533PDBVR,   0.74",
            "NCP115AMX330TCG, NCP115CMX330TCG, 0.74",
            "TLV62569DBVR,    TLV62569PDRLR,   0.74",
    })
    void scores(String a, String b, double expected) {
        assertEquals(expected, MPNUtils.calculateSimilarity(a, b), 1e-9);
    }
}
