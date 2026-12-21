package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.ColourClass;
import no.cantara.electronic.component.lib.componentsimilaritycalculators.LEDPartNumberDecoder.Decoded;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every expected value is read from the document cited next to it (also in {@link LEDPartNumberDecoder}). */
class LEDPartNumberDecoderTest {

    @Test
    void kingbright() {
        // https://www.kingbrightusa.com/images/catalog/SPEC/APT2012SGC.pdf : Super Bright Green (GaP), 160 degrees, 2.0 x 1.25 mm
        Decoded d = LEDPartNumberDecoder.decode("APT2012SGC");
        assertEquals(ColourClass.GREEN, d.colour().get());
        assertEquals(160, d.viewingAngleDeg().getAsDouble());
        assertEquals("2.0x1.25x0.75 SMD", d.packageName().get());
        assertTrue(d.minIvMcd().isEmpty(), "no bin code is printed");
        // https://www.kingbrightusa.com/images/catalog/SPEC/WP7113QBC-D.pdf : Blue (InGaN), 20 degrees, T-1 3/4
        d = LEDPartNumberDecoder.decode("WP7113QBC/D");
        assertEquals(ColourClass.BLUE, d.colour().get());
        assertEquals(20, d.viewingAngleDeg().getAsDouble());
    }

    @Test
    void broadcomHlmp() {
        // https://users.ece.utexas.edu/~valvano/mspm0/HLMP-4700.pdf : HLMP-4700-CD0FH is not decoded (FH)
        assertTrue(LEDPartNumberDecoder.decode("HLMP-4700-CD0FH").isEmpty());
        Decoded d = LEDPartNumberDecoder.decode("HLMP-4700-CD000");
        assertEquals(ColourClass.RED, d.colour().get());
        assertEquals(1.5, d.minIvMcd().getAsDouble());
        assertEquals(3.8, d.maxIvMcd().getAsDouble());
        assertEquals(50, d.viewingAngleDeg().getAsDouble());
        // yellow bin A is printed as 0.9 mcd in the selection guide (4719-A00xx)
        assertEquals(0.9, LEDPartNumberDecoder.decode("HLMP-4719-A0000").minIvMcd().getAsDouble());
        // green bin C 2.9 mcd (Intensity Bin Limits, green)
        assertEquals(2.9, LEDPartNumberDecoder.decode("HLMP-4740-C0000").minIvMcd().getAsDouble());
        assertEquals("T-1 (3 mm)", LEDPartNumberDecoder.decode("HLMP-1700").packageName().get());
        assertEquals("T-1 3/4 (5 mm) crimped leads", LEDPartNumberDecoder.decode("HLMP-4700-C0001").packageName().get());
        // not a device of the document, wrong bin letter for the colour, B1 is a T-1 3/4 option only
        assertTrue(LEDPartNumberDecoder.decode("HLMP-4701").isEmpty());
        assertTrue(LEDPartNumberDecoder.decode("HLMP-4700-A0000").isEmpty(), "red has no bin A");
        assertTrue(LEDPartNumberDecoder.decode("HLMP-1700-C00B1").isEmpty());
        assertTrue(LEDPartNumberDecoder.decode("HLMP-4700-DC000").isEmpty(), "max bin below min bin");
    }

    @Test
    void creeC503b() {
        // C503B order code table: kit C503B-RAS-CY0B0AA1: Red, 15 degrees, 5860-23500 mcd, Bulk, standoff Yes
        Decoded d = LEDPartNumberDecoder.decode("C503B-RAS-CY0B0AA1");
        assertEquals(ColourClass.RED, d.colour().get());
        assertEquals(15, d.viewingAngleDeg().getAsDouble());
        assertEquals(5860, d.minIvMcd().getAsDouble());
        assertEquals(23500, d.maxIvMcd().getAsDouble());
        assertEquals("5 mm round with standoff", d.packageName().get());
        assertEquals(d, LEDPartNumberDecoder.decode("C503B-RAS-CY0B0AA2"));
        assertEquals(ColourClass.AMBER, LEDPartNumberDecoder.decode("C503B-ACN-CX0Z0342").colour().get());
        assertTrue(LEDPartNumberDecoder.decode("C503B-RAS-CY0B0AA3").isEmpty());
        assertTrue(LEDPartNumberDecoder.decode("C503B-RAS-CZ0Z0AA1").isEmpty(), "kit not in the table");
    }

    @Test
    void osramM676() {
        // LG M676 v1.4: LG M676-N2Q1-24 35.5 ... 90.0 mcd, green 570 nm, 120 degrees
        Decoded d = LEDPartNumberDecoder.decode("LG M676-N2Q1-24");
        assertEquals(35.5, d.minIvMcd().getAsDouble());
        assertEquals(90.0, d.maxIvMcd().getAsDouble());
        assertEquals(570, d.dominantNm().getAsDouble());
        // LP M676 v1.5: LP M676-L1M2-25 11.2 ... 28.0 mcd, pure green 560 nm
        d = LEDPartNumberDecoder.decode("LP M676-L1M2-25");
        assertEquals(11.2, d.minIvMcd().getAsDouble());
        assertEquals(ColourClass.PURE_GREEN, d.colour().get());
        assertTrue(LEDPartNumberDecoder.decode("LG M676-L1M2-25").isEmpty(), "L1 is not a group of the LG document");
        assertTrue(LEDPartNumberDecoder.decode("LSY T676-P2R1-1-0+Q2S1-35").isEmpty());
    }

    @Test
    void vishayRohmEverlightBroadcomChip() {
        // Vishay 82437 parts table
        Decoded d = LEDPartNumberDecoder.decode("VLMY1301-GS08");
        assertEquals(71, d.minIvMcd().getAsDouble());
        assertEquals(180, d.maxIvMcd().getAsDouble());
        assertEquals(130, d.viewingAngleDeg().getAsDouble());
        assertTrue(LEDPartNumberDecoder.decode("VLMY1301").isEmpty(), "only the listed order codes");
        // Vishay 83178
        assertEquals(7500, LEDPartNumberDecoder.decode("TLCR5800").minIvMcd().getAsDouble());
        // Rohm SML-D12 data sheet Rev.008
        assertEquals(16, LEDPartNumberDecoder.decode("SML-D12Y3W").minIvMcd().getAsDouble());
        // Everlight 19-217/BHC-ZL1M2RY/3T: Blue, 120, L1 11.5 to M2 28.5 mcd, forward voltage group R
        d = LEDPartNumberDecoder.decode("19-217/BHC-ZL1M2RY/3T");
        assertEquals("R (2.5-3.1 V)", d.forwardVoltageGroup().get());
        // Broadcom AV02-0551EN: HSMG-C190 green, 170 degrees, 1.6x0.8x0.8; no HSMY-C120 and no HSMG-C198
        d = LEDPartNumberDecoder.decode("HSMG-C190");
        assertEquals(170, d.viewingAngleDeg().getAsDouble());
        assertTrue(LEDPartNumberDecoder.decode("HSMY-C120").isEmpty());
        assertTrue(LEDPartNumberDecoder.decode("HSMG-C198").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "LED", "LTST-C190KRKT", "LTST-C150CKT", "TLHR5400", "XPERED-L1-FKA", "LM301B", "NCSW170",
            "L130-5580", "WP7113SEC/J2", "WP7113MGC", "APTL3216SGC", "SML-D12Y1WT86", "19-217/G7C-AL1M2B/3T"})
    void unknownIsEmpty(String mpn) {
        assertTrue(LEDPartNumberDecoder.decode(mpn).isEmpty(), mpn);
    }

    // ---- LED widening (S20): Broadcom PLCC-2 keys and Cree XLamp order codes --------------------------------------

    @Test
    void broadcomHsmA10x() {
        // https://docs.broadcom.com/doc/HSMx-A10x-xxxxx-PLCC-2-SMT-LED-Indicator-DS : Device Selection Guide
        Decoded d = LEDPartNumberDecoder.decode("HSMC-A100-Q00J1");
        assertEquals(ColourClass.RED, d.colour().get());
        assertEquals(626, d.dominantNm().getAsDouble());
        assertEquals(120, d.viewingAngleDeg().getAsDouble());
        assertEquals(71.5, d.minIvMcd().getAsDouble());
        assertTrue(d.maxIvMcd().isEmpty(), "x6 = 0 is the full distribution");
        assertEquals("PLCC-2", d.packageName().get());
        // x6 = 4: 4 half bins from Q1 (71.5 - 180 mcd in the guide)
        d = LEDPartNumberDecoder.decode("HSMC-A100-Q40J1");
        assertEquals(71.5, d.minIvMcd().getAsDouble());
        assertEquals(180, d.maxIvMcd().getAsDouble());
        // x6 = 8: 4 half bins from R2, x7 = W colour bins C and D only (guide: 140 - 355 mcd)
        d = LEDPartNumberDecoder.decode("HSMA-A101-R8WJ1");
        assertEquals(ColourClass.AMBER, d.colour().get());
        assertEquals(140, d.minIvMcd().getAsDouble());
        assertEquals(355, d.maxIvMcd().getAsDouble());
        assertTrue(d.variant().isPresent());
        // J2 = 10 mA test current is a different guarantee
        assertEquals("device HSMD, 10 mA test current", LEDPartNumberDecoder.decode("HSMD-A100-L00J2").variant().get());
        assertEquals(ColourClass.BLUE, LEDPartNumberDecoder.decode("HSMN-A100-S4YJ1").colour().get());
        assertEquals(ColourClass.RED_ORANGE, LEDPartNumberDecoder.decode("HSMJ-A100-T40J1").colour().get());
    }

    @Test
    void broadcomHsmGreenLettersNeedAColourBinSelection() {
        // the sheet lists HSMG/HSME as yellow green (bins E-H) and as emerald green (bins A-D): only x7 tells
        assertEquals(ColourClass.PURE_GREEN, LEDPartNumberDecoder.decode("HSMG-A100-H01J1").colour().get());
        assertEquals(ColourClass.YELLOW_GREEN, LEDPartNumberDecoder.decode("HSMG-A100-J02J1").colour().get());
        assertTrue(LEDPartNumberDecoder.decode("HSMG-A100-J00J1").isEmpty());
        assertTrue(LEDPartNumberDecoder.decode("HSME-A100-L03J1").isEmpty(), "x7 = 3 spans bins B-E");
    }

    @ParameterizedTest
    @ValueSource(strings = {"HSMC-A100-Q10J1", "HSMC-A100-A00J1", "HSMC-A200-Q00J1", "HSMC-A100-Q00J3", "HSMX-A100-Q00J1",
            "HSMC-A100-Q00", "ASMT-URB4-PU802", "ASMT-URB4-YU102", "ASMT-UXB4-YU802", "ASMT-URB4-YA802"})
    void broadcomPlcc2UnknownKeys(String mpn) {
        assertTrue(LEDPartNumberDecoder.decode(mpn).isEmpty(), mpn);
    }

    @Test
    void broadcomAsmtUxB4() {
        // https://docs.broadcom.com/doc/ASMT-UxB4-Yxxxx-DS : Device Selection Guide
        Decoded d = LEDPartNumberDecoder.decode("ASMT-UAB4-YU4C2");
        assertEquals(ColourClass.AMBER, d.colour().get());
        assertEquals(450, d.minIvMcd().getAsDouble());
        assertEquals(1125, d.maxIvMcd().getAsDouble());
        d = LEDPartNumberDecoder.decode("ASMT-URB4-YV302");
        assertEquals(715, d.minIvMcd().getAsDouble());
        assertEquals(1400, d.maxIvMcd().getAsDouble());
        assertTrue(d.dominantNm().isEmpty(), "the sheet gives no red colour bins");
        assertEquals(ColourClass.RED_ORANGE, LEDPartNumberDecoder.decode("ASMT-UHB4-YU802").colour().get());
    }

    @Test
    void creeXlampWhite() {
        // https://downloads.cree-led.com/files/ds/x/XLamp-XPE2.pdf : order code XPEBWT-L1-0000-00K51, flux code S3, 156 lm, kit 51 = 6200 K
        Decoded d = LEDPartNumberDecoder.decode("XPEBWT-L1-0000-00K51");
        assertEquals(ColourClass.WHITE, d.colour().get());
        assertEquals(6200, d.cctK().getAsDouble());
        assertEquals(156, d.minIvMcd().getAsDouble());
        assertEquals(110, d.viewingAngleDeg().getAsDouble());
        assertEquals(0, d.criMin().getAsDouble());
        // https://downloads.cree-led.com/files/ds/x/XLamp-XML2.pdf : XMLBWT-00-0000-0000U4051, U4 = 340 lm, kit 051 = 6200 K
        d = LEDPartNumberDecoder.decode("XMLBWT-00-0000-0000U4051");
        assertEquals(6200, d.cctK().getAsDouble());
        assertEquals(340, d.minIvMcd().getAsDouble());
        assertEquals(120, d.viewingAngleDeg().getAsDouble());
        // https://downloads.cree-led.com/files/ds/x/XLamp-XPG3.pdf : XPGDWT-B1-0000-00NDT, 70 CRI minimum, kit DT = 7000 K
        d = LEDPartNumberDecoder.decode("XPGDWT-B1-0000-00NDT");
        assertEquals(7000, d.cctK().getAsDouble());
        assertEquals(70, d.criMin().getAsDouble());
        assertEquals(125, d.viewingAngleDeg().getAsDouble());
        // XP-E2 colour order codes decode to the colour of the BBL / BRD / BRY code
        assertEquals(ColourClass.RED, LEDPartNumberDecoder.decode("XPEBRD-L1-0000-00502").colour().get());
        assertEquals(ColourClass.ROYAL_BLUE, LEDPartNumberDecoder.decode("XPEBRY-L1-0000-00S01").colour().get());
    }

    @ParameterizedTest
    @ValueSource(strings = {"XPEBWT-L1-0000-00K99", "XPEBWT-X1-0000-00K51", "XPEBWT-L1-0000-00ZZZ", "XPEBBL-L1-0000-00ZZ9",
            "XPEWT-L1-0000-00K51", "XMLBWT-00-0000-0000U4999", "XPGDWT-B1-0000-00NDT1", "XPEBWT-L1-0000"})
    void creeXlampUnlistedCodes(String mpn) {
        assertTrue(LEDPartNumberDecoder.decode(mpn).isEmpty(), mpn);
    }
}
