package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Values the decoder reads, each checked against the document cited in {@link OpAmpPartNumberDecoder}, and part
 * numbers it must not read.
 */
class OpAmpPartNumberDecoderTest {

    private static OpAmpPartNumberDecoder.Decoded d(String mpn) {
        return OpAmpPartNumberDecoder.decode(mpn);
    }

    private static void assertDevice(String mpn, int channels, String input, double minV, double maxV, Double gbw,
                                     int tMin, int tMax, String pkg) {
        OpAmpPartNumberDecoder.Decoded r = d(mpn);
        assertEquals(channels, r.channels().orElse(-1), mpn + " channels");
        assertEquals(input, r.inputType().orElse(null), mpn + " input");
        assertEquals(minV, r.minVolts().orElse(Double.NaN), 1e-9, mpn + " min supply");
        assertEquals(maxV, r.maxVolts().orElse(Double.NaN), 1e-9, mpn + " max supply");
        if (gbw == null) {
            assertTrue(r.gbwMhz().isEmpty(), mpn + " gbw should be empty");
        } else {
            assertEquals(gbw, r.gbwMhz().orElse(Double.NaN), 1e-9, mpn + " gbw");
        }
        assertEquals(tMin, r.minTempC().orElse(-999), mpn + " Tmin");
        assertEquals(tMax, r.maxTempC().orElse(-999), mpn + " Tmax");
        assertEquals(pkg, r.packageName().orElse(null), mpn + " package");
    }

    @Test
    @DisplayName("TI SLOS068AB (lm358.pdf): family comparison, 5.3 and the orderable table")
    void ti358() {
        assertDevice("LM358P", 2, null, 3, 30, 0.7, 0, 70, "PDIP-8");
        assertDevice("LM358DR", 2, null, 3, 30, 0.7, 0, 70, "SOIC-8");
        assertDevice("LM358PWR", 2, null, 3, 30, 0.7, 0, 70, "TSSOP-8");
        assertDevice("LM358BIDR", 2, null, 3, 36, 1.2, -40, 85, "SOIC-8");
        assertDevice("LM358BAIDDFR", 2, null, 3, 36, 1.2, -40, 85, "SOT-23-THIN-8");
        assertDevice("LM258P", 2, null, 3, 30, 0.7, -25, 85, "PDIP-8");
        assertDevice("LM2904P", 2, null, 3, 26, 0.7, -40, 125, "PDIP-8");
        assertDevice("LM2904VQDR", 2, null, 3, 30, 0.7, -40, 125, "SOIC-8");
        assertDevice("LM2904BIDR", 2, null, 3, 36, 1.2, -40, 125, "SOIC-8");
        assertEquals("Q", d("LM2904QDR").qualification().orElse(""));
    }

    @Test
    @DisplayName("TI SLOS066AE (lm324.pdf): quad devices")
    void ti324() {
        assertDevice("LM324N", 4, null, 3, 30, null, 0, 70, "PDIP-14");
        assertDevice("LM324DR", 4, null, 3, 30, null, 0, 70, "SOIC-14");
        assertDevice("LM324BIDR", 4, null, 3, 36, 1.2, -40, 85, "SOIC-14");
        assertDevice("LM224N", 4, null, 3, 30, null, -25, 85, "PDIP-14");
        assertDevice("LM2902DR", 4, null, 3, 26, null, -40, 125, "SOIC-14");
    }

    @Test
    @DisplayName("TI SLOS080W / SLOS081O (tl072.pdf, tl081.pdf): PS and NS packages and M devices are 10 V to 30 V")
    void tl07x() {
        assertDevice("TL071CP", 1, "FET", 4.5, 40, 5.25, 0, 70, "PDIP-8");
        assertDevice("TL072CP", 2, "FET", 4.5, 40, 5.25, 0, 70, "PDIP-8");
        assertDevice("TL072CPS", 2, "FET", 10, 30, 3.0, 0, 70, "SO-8");
        assertDevice("TL074CN", 4, "FET", 4.5, 40, 5.25, 0, 70, "PDIP-14");
        assertDevice("TL074ACNSR", 4, "FET", 10, 30, 3.0, 0, 70, "SOP-14");
        assertDevice("TL072IP", 2, "FET", 4.5, 40, 5.25, -40, 85, "PDIP-8");
        assertDevice("TL072HIDR", 2, "FET", 4.5, 40, 5.25, -40, 125, "SOIC-8");
        assertDevice("TL072MJG", 2, "FET", 10, 30, 3.0, -55, 125, "CDIP-8");
        assertDevice("TL082CP", 2, "FET", 4.5, 40, 5.25, 0, 70, "PDIP-8");
        assertDevice("TL084CN", 4, "FET", 4.5, 40, 5.25, 0, 70, "PDIP-14");
        assertEquals("TL072", d("TL072ACP").series().get());
        assertEquals("A", d("TL072ACP").grade().get());
    }

    @Test
    @DisplayName("TI SLOS075K / SLOS070D (ne5532.pdf, ne5534.pdf): plus or minus 5 V to 15 V is 10 V to 30 V")
    void ne553x() {
        assertDevice("NE5532P", 2, null, 10, 30, 12.0, 0, 70, "PDIP-8");
        assertDevice("SA5532ADR", 2, null, 10, 30, 12.0, -40, 85, "SOIC-8");
        assertDevice("NE5534P", 1, null, 10, 30, 10.0, 0, 70, "PDIP-8");
    }

    @Test
    @DisplayName("TI LMV321, LMV358, LMV324 (lmv321.pdf)")
    void lmv() {
        assertDevice("LMV321IDBVR", 1, null, 2.7, 5.5, 1.0, -40, 125, "SOT-23-5");
        assertDevice("LMV358IDR", 2, null, 2.7, 5.5, 1.0, -40, 125, "SOIC-8");
        assertDevice("LMV324IPWR", 4, null, 2.7, 5.5, 1.0, -40, 125, "TSSOP-14");
    }

    @Test
    @DisplayName("TI OP07 (op07.pdf) bipolar input; LM741 plain names (lm741.pdf)")
    void op07AndLm741() {
        assertDevice("OP07CP", 1, "BIPOLAR", 6, 36, 0.6, 0, 70, "PDIP-8");
        assertDevice("LM741C", 1, null, 20, 36, null, 0, 70, null);
        assertDevice("LM741", 1, null, 20, 44, null, -55, 125, null);
    }

    @Test
    @DisplayName("onsemi lm358-d.pdf ordering table")
    void onsemi() {
        assertDevice("LM358DG", 2, null, 3, 32, null, 0, 70, "SOIC-8");
        assertDevice("LM358DR2G", 2, null, 3, 32, null, 0, 70, "SOIC-8");
        assertDevice("LM258DG", 2, null, 3, 32, null, -25, 85, "SOIC-8");
        assertDevice("LM2904DG", 2, null, 3, 32, null, -40, 105, "SOIC-8");
        assertDevice("LM2904VDG", 2, null, 3, 32, null, -40, 125, "SOIC-8");
        assertDevice("LM358NG", 2, null, 3, 32, null, 0, 70, "PDIP-8");
    }

    @Test
    @DisplayName("Microchip DS20001733L product identification system")
    void mcp600x() {
        assertDevice("MCP6001T-I/OT", 1, "CMOS", 1.8, 6.0, 1.0, -40, 85, "SOT-23-5");
        assertDevice("MCP6002-E/SN", 2, "CMOS", 1.8, 6.0, 1.0, -40, 125, "SOIC-8");
        assertDevice("MCP6004-I/ST", 4, "CMOS", 1.8, 6.0, 1.0, -40, 85, "TSSOP-14");
    }

    @Test
    @DisplayName("MCP600x: only the orderable forms DS20001733L lists decode")
    void mcp600xOrderableForms() {
        assertDevice("MCP6001T-I/LT", 1, "CMOS", 1.8, 6.0, 1.0, -40, 85, "SC-70-5");
        assertDevice("MCP6002T-I/MS", 2, "CMOS", 1.8, 6.0, 1.0, -40, 85, "MSOP-8");
        assertDevice("MCP6002T-E/MC", 2, "CMOS", 1.8, 6.0, 1.0, -40, 125, "DFN-8");
        assertDevice("MCP6004T-I/SL", 4, "CMOS", 1.8, 6.0, 1.0, -40, 85, "SOIC-14");
        assertDevice("MCP6004-I/P", 4, "CMOS", 1.8, 6.0, 1.0, -40, 85, "PDIP-14");
        for (String mpn : List.of("MCP6001-I/OT",      // the single is listed only as MCP6001T
                "MCP6002T-I/P", "MCP6004T-I/P")) {      // tape and reel is not listed for PDIP
            assertTrue(d(mpn).isEmpty(), mpn + " must not decode: " + d(mpn));
        }
    }

    @Test
    @DisplayName("Part numbers no cited document describes are empty")
    void undecoded() {
        for (String mpn : List.of("MC1458P", "RC4558P", "MC3403P", "OP27GP", "OP37GS", "OPA2134PA", "OPA340NA",
                "AD8065ARZ", "AD8599", "LM358N",           // ST/NXP suffix, document not read
                "LM2902KDR", "LM324KDR",                    // conditional supply range in the TI table
                "MCP6001RT-I/OT", "MCP6002-I/LT",           // other pinout; package the table lists for MCP6001 only
                "LM358DRG4",                                // not in the table: E4/G4 only through PackagingSuffix
                "LM317T", "2N3904", "", "  ")) {
            assertTrue(d(mpn).isEmpty(), mpn + " must not decode: " + d(mpn));
        }
        assertTrue(OpAmpPartNumberDecoder.decode(null).isEmpty());
    }

    @Test
    @DisplayName("A bare device name is read from the device tables; what the name does not fix stays empty")
    void bareName() {
        OpAmpPartNumberDecoder.Decoded lm358 = d("LM358");
        assertEquals(2, lm358.channels().getAsInt());
        assertEquals(0, lm358.minTempC().getAsInt());
        assertEquals(70, lm358.maxTempC().getAsInt());
        assertEquals(30.0, lm358.maxVolts().getAsDouble(), 1e-9);
        assertTrue(lm358.packageName().isEmpty());
        OpAmpPartNumberDecoder.Decoded tl072 = d("TL072");
        assertEquals(2, tl072.channels().getAsInt());
        assertEquals("FET", tl072.inputType().get());
        assertTrue(tl072.minTempC().isEmpty() && tl072.minVolts().isEmpty() && tl072.gbwMhz().isEmpty());
        assertEquals(-40, d("TL072H").minTempC().getAsInt());
        assertEquals(4, d("LM324").channels().getAsInt());
        assertEquals(1, d("TL071").channels().getAsInt());
    }

    @Test
    @DisplayName("Every orderable of the TI tables decodes, except the K versions the TI table gives conditional ranges")
    void everyOrderableOfTheTables() {
        int decoded = 0;
        for (String block : List.of(OpAmpOrderables.LM358, OpAmpOrderables.LM324, OpAmpOrderables.TL07,
                OpAmpOrderables.TL08, OpAmpOrderables.NE5532, OpAmpOrderables.NE5534, OpAmpOrderables.LMV,
                OpAmpOrderables.OP07)) {
            for (String line : block.strip().split("\n")) {
                String mpn = line.strip().split(";")[0];
                OpAmpPartNumberDecoder.Decoded r = d(mpn);
                if (r.isEmpty()) {
                    assertTrue(mpn.matches("LM(2902|324|224)K.*|TL08[0-9]Q.*|.*(FKB|JGB|JB|WB|UB)"),
                            "not decoded: " + mpn);
                } else {
                    decoded++;
                    assertEquals(Integer.parseInt(line.strip().split(";")[5]),
                            r.minTempC().getAsInt(), mpn + " Tmin from the table row");
                    assertEquals(Integer.parseInt(line.strip().split(";")[6]), r.maxTempC().getAsInt(), mpn + " Tmax");
                }
            }
        }
        assertTrue(decoded > 200, "decoded " + decoded);
    }
}
