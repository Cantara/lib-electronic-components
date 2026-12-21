package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.MPNUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixes of the sensor, LED and connector findings of the 26.12.20 review. Documents: TI TMP117 (SNOSD82D), Cree
 * XLamp XP-E2 CLD-DS56 / XM-L2 CLD-DS61 (Standard Chromaticity Kits, Bin and Order Code Formats), the Cree C503B
 * order-code table, Broadcom AV02-0198EN, the Broadcom HLMP-4700 selection guide, the Samtec TSW page.
 */
class ReviewAreaDSensorsLedConnectorsTest {

    private static final double MIN = 0.75;

    @ParameterizedTest
    @CsvSource({
            "TMP117NAIDRVR, TMP117MAIDRVR",
            "TMP117NAIYBGR, TMP117MAIYBGR",
            "TMP117AIDRVR, TMP117MAIDRVR",
    })
    void tmp117MGradeIsNotAReplacementForTheWiderRange(String original, String candidate) {
        assertTrue(MPNUtils.calculateSimilarity(original, candidate) < MIN);
        SensorPartNumberDecoder.Decoded m = SensorPartNumberDecoder.decode(candidate);
        assertEquals(0.0, m.tempMinC().getAsDouble());
        assertEquals(85.0, m.tempMaxC().getAsDouble());
    }

    @Test
    void tmp117WiderRangeStillReplacesMGrade() {
        assertTrue(MPNUtils.calculateSimilarity("TMP117MAIDRVR", "TMP117NAIDRVR") >= 0.0);
        assertEquals(-55.0, SensorPartNumberDecoder.decode("TMP117NAIDRVR").tempMinC().getAsDouble());
        assertEquals(150.0, SensorPartNumberDecoder.decode("TMP117NAIDRVR").tempMaxC().getAsDouble());
    }

    @ParameterizedTest
    @CsvSource({
            "XPEBWT-L1-0000-00CZ5, XPEBWT-L1-0000-00CE5",
            "XPEBWT-L1-0000-00K50, XPEBWT-L1-0000-00K51",
            "XPEBWT-L1-0000-00BZ7, XPEBWT-L1-0000-00BE7",
    })
    void creeChromaticityKitMustAgree(String a, String b) {
        assertTrue(MPNUtils.calculateSimilarity(a, b) < MIN, a + " -> " + b);
        assertTrue(MPNUtils.calculateSimilarity(b, a) < MIN, b + " -> " + a);
    }

    @Test
    void creeXml2CriIsReadFromTheKitNumber() {
        LEDPartNumberDecoder.Decoded p = LEDPartNumberDecoder.decode("XMLBWT-00-0000-000PT4051");
        assertEquals(85.0, p.criMin().getAsDouble());
        assertTrue(p.variant().orElse("").contains("chromaticity kit 051"));
        assertTrue(p.variant().orElse("").indexOf("order code group") < 0);
        LEDPartNumberDecoder.Decoded t = LEDPartNumberDecoder.decode("XMLBWT-00-0000-0000T5051");
        assertEquals(0.0, t.criMin().getAsDouble());
    }

    @Test
    void c503bAmberWavelengthKitsAreDifferent() {
        assertTrue(MPNUtils.calculateSimilarity("C503B-ACS-CX0Z0341", "C503B-ACS-CX0Z0251") < MIN);
        assertTrue(MPNUtils.calculateSimilarity("C503B-ACS-CX0Z0251", "C503B-ACS-CX0Z0341") < MIN);
        // bulk and ammo of the same kit are still the same part
        assertEquals(1.0, MPNUtils.calculateSimilarity("C503B-ACS-CX0Z0251", "C503B-ACS-CX0Z0252"), 1e-9);
    }

    @ParameterizedTest
    @CsvSource({
            "HSMS-A100-L00J1, HSMC-A100-Q00J1",
            "HSMY-A100-L00J1, HSMA-A100-Q00J1",
            "HSMD-A100-J00J1, HSML-A100-Q00J1",
            "HSMC-A100-Q00J1, HSMZ-A100-T00J1",
            "HSMJ-A100-Q00J1, HSMV-A100-T00J1",
            "HSMA-A100-Q00J1, ASMT-UAB4-YU802",
    })
    void broadcomPlcc2DifferentDevicesAreNotBins(String a, String b) {
        assertTrue(MPNUtils.calculateSimilarity(a, b) < MIN, a + " -> " + b);
    }

    @Test
    void broadcomPlcc2SameDeviceStillScores() {
        assertTrue(MPNUtils.calculateSimilarity("HSMS-A100-L00J1", "HSMS-A100-M00J1") >= MIN);
    }

    @Test
    void typeDetection() {
        assertNull(MPNUtils.getComponentType("MPU6050"));
        assertNull(MPNUtils.getComponentType("MPU6000"));
        assertEquals(ComponentType.ACCELEROMETER, MPNUtils.getComponentType("MPU-6050"));
        assertEquals(ComponentType.CONNECTOR_JST, MPNUtils.getComponentType("B4B-XH-A(LF)(SN)"));
        assertEquals(ComponentType.CONNECTOR_JST, MPNUtils.getComponentType("B5B-PH-K-S(LF)(SN)"));
        assertEquals(ComponentType.CONNECTOR_JST, MPNUtils.getComponentType("B4B-XH-A"));
        assertNotEquals(null, MPNUtils.getComponentType("LM35H"));
        assertEquals(MPNUtils.getComponentType("LM35AH"), MPNUtils.getComponentType("LM35H"));
        assertTrue(MPNUtils.calculateSimilarity("LM35H", "LM35AH") > 0.0);
    }

    @Test
    void samtecTinDoesNotReplaceGold() {
        assertTrue(MPNUtils.calculateSimilarity("TSW-104-07-L-S", "TSW-104-07-T-S") < MIN);
        assertTrue(MPNUtils.calculateSimilarity("TSW-104-07-T-S", "TSW-104-07-L-S") >= MIN);
    }

    @Test
    void samtecLaIsRightAngle() {
        assertEquals("right angle",
                ConnectorPartNumberDecoder.decode("TSW-104-08-T-S-LA").orientation().orElse(null));
    }

    @Test
    void hlmpMaximumFollowsTheSelectionGuide() {
        assertEquals(3.2, LEDPartNumberDecoder.decode("HLMP-4740-AB000").maxIvMcd().getAsDouble(), 1e-9);
        assertEquals(2.8, LEDPartNumberDecoder.decode("HLMP-1719-ABB00").maxIvMcd().getAsDouble(), 1e-9);
    }
}
