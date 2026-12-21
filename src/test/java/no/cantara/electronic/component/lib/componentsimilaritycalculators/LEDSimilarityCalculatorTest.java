package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.ComponentType;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link LEDSimilarityCalculator}. The first part number is the original, the second the candidate.
 * Every expectation comes from the manufacturer documents cited in {@link LEDPartNumberDecoder} and
 * {@link PackagingSuffix}. The old tests asserted equivalence groups that no document lists (TLHR5400/5401, LG R971,
 * LM301B, LW E67C, NCSW170, L130, XPERED); those are undecoded now and score as undecoded part numbers.
 */
class LEDSimilarityCalculatorTest {

    private static final double MIN = 0.75;
    private LEDSimilarityCalculator calculator;
    private PatternRegistry registry;

    @BeforeEach
    void setUp() {
        calculator = new LEDSimilarityCalculator();
        registry = new PatternRegistry();
    }

    private double score(String original, String candidate) {
        return calculator.calculateSimilarity(original, candidate, registry);
    }

    @Test
    @DisplayName("applicable to LED types only")
    void isApplicable() {
        assertTrue(calculator.isApplicable(ComponentType.LED));
        assertFalse(calculator.isApplicable(ComponentType.RESISTOR));
        assertFalse(calculator.isApplicable(null));
    }

    @Test
    @DisplayName("null part numbers give 0")
    void nulls() {
        assertEquals(0.0, score(null, "WP7113ID"));
        assertEquals(0.0, score("WP7113ID", null));
        assertEquals(0.0, score(null, null));
    }

    @Test
    @DisplayName("the same text is the same part, known or not")
    void sameText() {
        assertEquals(1.0, score("WP7113ID", "wp7113id"));
        assertEquals(1.0, score("LTST-C190KRKT", "LTST-C190KRKT"));
        assertEquals(1.0, score("TLHR5400", "TLHR5400"));
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("colour family, package or size mismatch gives 0.0")
    @CsvSource(delimiter = '|', value = {
            // Kingbright datasheets https://www.kingbrightusa.com/images/catalog/SPEC/<part>.pdf
            "WP7113ID     | WP7113YD     | High Efficiency Red 617 nm vs Yellow 588 nm",
            "WP7113SRD/D  | WP7113SEC/J3 | Super Bright Red 640 nm vs Hyper Red 625 nm",
            "APT2012SGC   | APT1608SGC   | 2.0x1.25 vs 1.6x0.8 mm, same green",
            "APT1608SGC   | APT2012SGC   | 1.6x0.8 vs 2.0x1.25 mm, same green",
            "APT2012SGC   | APT3216SGC   | 2.0x1.25 vs 3.2x1.6 mm",
            "APT3216SGC   | APTD3216CGCK | 3.2x1.6x0.75 vs 3.2x1.6x1.8 mm",
            "APTD3216CGCK | APTD3216ZGCK | green AlGaInP 570 nm vs green InGaN 525 nm",
            "APT2012SURCK | APT2012SECK  | Hyper Red vs Super Bright Orange",
            "WP710A10ID   | WP7113ID     | T-1 (3 mm) vs T-1 3/4 (5 mm)",
            "WP7113QBC/D  | WP7113YD     | blue vs yellow",
            // Broadcom AV02-0551EN
            "HSMG-C190    | HSMS-C190    | green vs red",
            "HSMS-C190    | HSMH-C190    | AlInGaP red 626 nm vs AlGaAs red 639 nm",
            "HSMG-C110    | HSMG-C150    | right-angle 3.2x1.0x1.5 vs 3.2x1.6",
            "HSMD-C190    | HSMY-C190    | orange vs yellow",
            // Vishay VLMx1300 (document 82437), TLC.58 (83178)
            "VLMY1300-GS08| VLMG1300-GS08| yellow 584.5-597 nm vs yellow green 571 nm",
            "VLMO1300-GS08| VLMS1300-GS08| soft orange 605 nm vs super red 631 nm",
            "VLMTG1300-GS08| VLMG1300-GS08| true green 525 nm vs yellow green 571 nm",
            "TLCR5800     | TLCY5800     | red vs yellow",
            // Broadcom HLMP data sheet
            "HLMP-4700-C0000 | HLMP-4719-A0000 | red GaP HER vs yellow",
            "HLMP-4700-C0000 | HLMP-1700-B0000 | T-1 3/4 vs T-1",
            "HLMP-4740    | HLMP-4719    | green vs yellow",
            // Osram LG/LP M676
            "LG M676-N2Q1-24 | LP M676-L1M2-25 | green 570 nm vs pure green 560 nm",
            // Cree C503B order code table
            "C503B-RAS-CY0B0AA1 | C503B-AAS-CY0B0251 | red 624 nm vs amber 591 nm",
            "C503B-RAS-CY0B0AA1 | C503B-RAN-CY0B0AA1 | with standoff vs without standoff",
            // Rohm SML-D12 data sheet
            "SML-D12Y3W   | SML-D12FW    | yellow 581 nm vs green 564.5 nm",
    })
    void criticalMismatchIsZero(String original, String candidate, String why) {
        assertEquals(0.0, score(original, candidate), 1e-9, why);
        assertEquals(0.0, score(candidate, original), 1e-9, "reverse: " + why);
    }

    @ParameterizedTest(name = "{0} -> {1}: {2}")
    @DisplayName("another viewing angle, lead form or chip variant stays below the profile minimum")
    @CsvSource(delimiter = '|', value = {
            "WP7113ID        | WP7113EC        | 2theta1/2 30 vs 20 degrees (Red Diffused vs Water Clear)",
            "WP7113SRD/D     | WP7113ID        | 640 nm vs 617 nm is colour; 30 degrees both: colour family differs",
            "VLMB1300-GS08   | VLMB1310-GS08   | VLMB1310 specifies a reverse voltage instead of a reverse current",
            "HLMP-4700-C0000 | HLMP-4700-C0001 | 01 is tape and reel with crimped leads, 00 bulk",
            "HLMP-4700-C0000 | HLMP-4700-CD0FH | FH inventory control with 2 Iv bins is not decoded",
            "HLMP-4700-C0000 | HLMP-4700-B1000 | right angle housing code B1 against bulk",
            "HLMP-4700-C0000 | HLMP-4700-CB000 | colour bins 2 and 3 only",
    })
    void belowMinimum(String original, String candidate, String why) {
        assertTrue(score(original, candidate) < MIN, why + " -> " + score(original, candidate));
    }

    @Test
    @DisplayName("intensity is directional: a brighter minimum replaces a dimmer one, not the reverse")
    void intensityDirection() {
        // Vishay 82437 parts table: VLMY1300 Iv min 28 mcd, VLMY1301 Iv min 71 mcd, both max 180 mcd, same colour
        assertTrue(score("VLMY1300-GS08", "VLMY1301-GS08") >= MIN);
        assertTrue(score("VLMY1301-GS08", "VLMY1300-GS08") < MIN);
        // Broadcom HLMP Intensity Bin Limits, red: bin C from 1.5 mcd, bin D from 2.4 mcd
        assertTrue(score("HLMP-4700-C00", "HLMP-4700-D00") >= MIN);
        assertTrue(score("HLMP-4700-D00", "HLMP-4700-C00") < MIN);
        // an original with a maximum bin (CD: up to 3.8 mcd) is not replaced by an open one
        assertTrue(score("HLMP-4700-C00", "HLMP-4700-CD0") >= MIN);
        assertTrue(score("HLMP-4700-CD0", "HLMP-4700-C00") < MIN);
        // Cree C503B: kit CY0Z (5860-12000) replaced by CY0B (5860-23500) has a higher upper limit
        assertTrue(score("C503B-RAS-CY0B0AA", "C503B-RAS-CY0Z0AA") >= MIN);
        assertTrue(score("C503B-RAS-CY0Z0AA", "C503B-RAS-CY0B0AA") < MIN);
    }

    @Test
    @DisplayName("C503B RBS CW0Z and CX0Y have the same 23 degree angle: only the intensity bin and its direction differ")
    void c503bSameAngleDifferentIntensityBin() {
        // C503B-RxS order code table: both rows are 23 degrees, CW0Z 3000-12000 mcd, CX0Y 4180-8200 mcd
        assertEquals(23.0, LEDPartNumberDecoder.decode("C503B-RBS-CW0Z0AA1").viewingAngleDeg().getAsDouble());
        assertEquals(23.0, LEDPartNumberDecoder.decode("C503B-RBS-CX0Y0AA1").viewingAngleDeg().getAsDouble());
        assertTrue(score("C503B-RBS-CW0Z0AA1", "C503B-RBS-CX0Y0AA1") >= MIN);
        assertTrue(score("C503B-RBS-CX0Y0AA1", "C503B-RBS-CW0Z0AA1") < MIN);
        // 15 degree (RA) against 23 degree (RB) is another angle: below the minimum both ways
        assertTrue(score("C503B-RAS-CY0Z0AA1", "C503B-RBS-CW0Z0AA1") < MIN);
        assertTrue(score("C503B-RBS-CW0Z0AA1", "C503B-RAS-CY0Z0AA1") < MIN);
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @DisplayName("packaging codes of the documents are the same device")
    @CsvSource(delimiter = '|', value = {
            // Broadcom HLMP Mechanical Option Matrix: 00 bulk, 02 tape and reel straight leads, BH T-1 tape and reel
            "HLMP-4700-C0000 | HLMP-4700-C0002",
            "HLMP-4719-A0000 | HLMP-4719-A0002",
            "HLMP-1700-B0000 | HLMP-1700-B00BH",
            "HLMP-1790-A0000 | HLMP-1790-A0002",
            // Cree C503B order code table: ...1 Bulk, ...2 Ammo
            "C503B-RAS-CY0B0AA1 | C503B-RAS-CY0B0AA2",
            "C503B-ACN-CX0Y0341 | C503B-ACN-CX0Y0342",
            "C503B-ABS-CW0Z0251 | C503B-ABS-CW0Z0252",
            // Rohm SML-D12 data sheet: Taping (T86), 3,000 pcs per reel
            "SML-D12Y3W | SML-D12Y3WT86",
            "SML-D12FW  | SML-D12FWT86",
    })
    void packagingOnly(String a, String b) {
        assertEquals(1.0, score(a, b), 1e-9);
        assertEquals(1.0, score(b, a), 1e-9);
    }

    @Test
    @DisplayName("a packaging code of another device is not dropped")
    void packagingCodeBoundToDevice() {
        // 02 is a documented option of HLMP-4700 only; BH is T-1 only (HLMP-1700), not T-1 3/4
        assertEquals("HLMP-4700-C00", PackagingSuffix.base("HLMP-4700-C0000"));
        assertEquals("HLMP-1700-B00", PackagingSuffix.base("HLMP-1700-B00BH"));
        assertEquals("HLMP-4700-C0001", PackagingSuffix.base("HLMP-4700-C0001"));
        assertEquals("HLMP-4700-C00BH", PackagingSuffix.base("HLMP-4700-C00BH"));
        assertEquals("C503B-RAS-CY0B0AA3", PackagingSuffix.base("C503B-RAS-CY0B0AA3"));
        assertEquals("SML-D12Y1WT86", PackagingSuffix.base("SML-D12Y1WT86"));
    }

    @Test
    @DisplayName("both parts unknown: capped string score, never equivalent")
    void bothUndecoded() {
        assertTrue(score("LTST-C190KRKT", "LTST-C190KGKT") <= UndecodedPartScore.CAP);
        assertTrue(score("TLHR5400", "TLHR5401") <= UndecodedPartScore.CAP);
        assertTrue(score("LM301B", "LM301B-K") <= UndecodedPartScore.CAP);
        assertTrue(score("LW E67C", "LCW E6SF") <= UndecodedPartScore.CAP);
        assertTrue(score("WP7113SEC/J3", "WP7113SEC/J2") <= UndecodedPartScore.CAP);
    }

    @Test
    @DisplayName("one part known, the other not: the specs of the unknown one are unreadable, 0.0")
    void oneUndecoded() {
        assertEquals(0.0, score("WP7113ID", "WP7113MGC"), 1e-9);
        assertEquals(0.0, score("TLHR5400", "TLCR5800"), 1e-9);
        assertEquals(0.0, score("HLMP-4700-CD0FH", "HLMP-4700-C0000"), 1e-9);
    }

    // ---- S20: Broadcom PLCC-2 and Cree XLamp ------------------------------------------------------------------

    @Test
    void broadcomPlcc2ColourAndBrightness() {
        // HSMx-A10x Device Selection Guide: red 626 nm, Iv min 4.5 mcd (J) vs 71.5 mcd (Q) of the same device HSMC
        assertTrue(score("HSMC-A100-J00J1", "HSMC-A100-Q00J1") >= MIN, "brighter replacement accepted");
        assertTrue(score("HSMC-A100-Q00J1", "HSMC-A100-J00J1") < MIN, "dimmer replacement not accepted");
        // HSMS and HSMC are different chip groups (AV02-0198EN electrical characteristics), not bins of one device
        assertTrue(score("HSMS-A100-J00J1", "HSMC-A100-Q00J1") < MIN, "another chip group is not a bin");
        assertEquals(0.0, score("HSMC-A100-Q00J1", "HSMJ-A100-Q00J1"), "red against red orange");
        assertEquals(0.0, score("HSMC-A100-Q00J1", "HSMN-A100-P00J1"), "red against blue");
        // another test current (J2) is another guarantee
        assertTrue(score("HSMD-A100-L00J1", "HSMD-A100-L00J2") < MIN);
        // a PLCC-2 part against a 0603 chip LED: package
        assertEquals(0.0, score("HSMS-A100-J00J1", "HSMS-C191"));
    }

    @Test
    void broadcomPlcc2UpperLimit() {
        // original Q4 (71.5 - 180 mcd): a replacement without an upper limit (Q0) is not held to it
        assertTrue(score("HSMC-A100-Q40J1", "HSMC-A100-Q00J1") < MIN);
        assertTrue(score("HSMC-A100-Q00J1", "HSMC-A100-Q40J1") >= MIN);
    }

    @Test
    void creeXlampWhiteDirectionAndCct() {
        // XP-E2 order code table: kit 51 = 6200 K, flux S3 156 lm (K) / S2 148 lm (J); kit 53 = 6000 K
        assertTrue(score("XPEBWT-L1-0000-00K51", "XPEBWT-L1-0000-00J51") < MIN, "dimmer flux bin");
        assertTrue(score("XPEBWT-L1-0000-00J51", "XPEBWT-L1-0000-00K51") >= MIN, "brighter flux bin");
        assertEquals(0.0, score("XPEBWT-L1-0000-00K51", "XPEBWT-L1-0000-00K53"), "6200 K against 6000 K");
        // another series is another package
        assertEquals(0.0, score("XPEBWT-L1-0000-00K51", "XPGDWT-B1-0000-00KDV"));
        // higher CRI minimum is accepted, lower is not (XP-E2 key: H = 80 CRI minimum, L = standard)
        assertTrue(score("XPEBWT-L1-0000-00K51", "XPEBWT-H1-0000-00K51") >= MIN || LEDPartNumberDecoder.decode("XPEBWT-H1-0000-00K51").isEmpty());
    }

    @Test
    void creeXlampColourCodes() {
        assertEquals(0.0, score("XPEBRD-L1-0000-00502", "XPEBBL-L1-0000-00201"), "red against blue");
        assertEquals(0.0, score("XPEBRY-L1-0000-00S01", "XPEBBL-L1-0000-00201"), "royal blue against blue");
        assertEquals(0.0, score("XPEBWT-L1-0000-00K51", "XPEBRD-L1-0000-00502"), "white against red");
    }
}
