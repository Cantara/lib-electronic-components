package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link VoltageRegulatorPartNumberDecoder}: every row is an ordering code (or a device name) printed in the
 * manufacturer document cited in the decoder, with the fields that document gives. The column format is
 * {@code series|topology kind|polarity|volts|amps|package|temperature range|tolerance}, {@code -} for "not given".
 */
class VoltageRegulatorPartNumberDecoderTest {

    private static String fmt(VoltageRegulatorPartNumberDecoder.Decoded d) {
        if (d.isEmpty()) {
            return "EMPTY";
        }
        return String.join("|",
                d.series().orElse("-"),
                d.topology().map(Enum::name).orElse("-") + " " + d.kind().map(Enum::name).orElse("-"),
                d.polarity().map(Enum::name).orElse("-"),
                d.volts().isPresent() ? String.valueOf(d.volts().getAsDouble()) : "-",
                d.amps().isPresent() ? String.valueOf(d.amps().getAsDouble()) : "-",
                d.packageName().orElse("-"),
                d.temperatureRange().orElse("-"),
                d.tolerance().orElse("-"));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("Ordering codes of the cited manufacturer documents decode to the document's fields")
    @CsvSource(delimiter = ';', value = {
            // onsemi MC7800 (mc7800-d.pdf ordering table): B = -40..125, C = 0..125, A = 2 % tolerance
            "MC7805CTG; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|standard",
            "MC7805CT; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|standard",
            "MC7805ABD2TR4G; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-263|-40..125|2%",
            "MC7805BDTRKG; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-252|-40..125|standard",
            "MC7808AEBTG; 78xx|LINEAR FIXED|POSITIVE|8.0|1.0|TO-220|-40..125|AE",
            "MC7815CD2TG; 78xx|LINEAR FIXED|POSITIVE|15.0|1.0|TO-263|0..125|standard",
            "MC7824CD2TR4G; 78xx|LINEAR FIXED|POSITIVE|24.0|1.0|TO-263|0..125|standard",
            "MC7805; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|-|-|-",
            // onsemi MC7900 (mc7900-d.pdf)
            "MC7905ACD2TR4G; 79xx|LINEAR FIXED|NEGATIVE|5.0|1.0|TO-263|0..125|2%",
            "MC7905BTG; 79xx|LINEAR FIXED|NEGATIVE|5.0|1.0|TO-220|-40..125|standard",
            "MC7906CTG; 79xx|LINEAR FIXED|NEGATIVE|6.0|1.0|TO-220|0..125|standard",
            "MC7912BD2TR4G; 79xx|LINEAR FIXED|NEGATIVE|12.0|1.0|TO-263|-40..125|standard",
            "MC7915ACD2TG; 79xx|LINEAR FIXED|NEGATIVE|15.0|1.0|TO-263|0..125|2%",
            // STMicroelectronics L78 (l78.pdf Table 27 order codes)
            "L7805CV; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|standard",
            "L7805ABV-DG; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|-40..125|2%",
            "L7805ACD2T-TR; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-263|0..125|2%",
            "L7805CDT-TR; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-252|0..125|standard",
            "L7805CP; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220FP|0..125|standard",
            "L7885CV; 78xx|LINEAR FIXED|POSITIVE|8.5|1.0|TO-220|0..125|standard",
            "L7812CV; 78xx|LINEAR FIXED|POSITIVE|12.0|1.0|TO-220|0..125|standard",
            "L7805C; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|-|0..125|standard",
            // Texas Instruments LM340 / LM7805 family (lm340.pdf package option addendum)
            "LM7805CT/NOPB; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|standard",
            "LM7812SX/NOPB; 78xx|LINEAR FIXED|POSITIVE|12.0|1.0|TO-263|0..125|standard",
            "LM7815CT; 78xx|LINEAR FIXED|POSITIVE|15.0|1.0|TO-220|0..125|standard",
            "LM340AT-5.0/NOPB; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|2%",
            "LM340S-12/NOPB; 78xx|LINEAR FIXED|POSITIVE|12.0|1.0|TO-263|0..125|standard",
            "LM7805; 78xx|LINEAR FIXED|POSITIVE|5.0|1.0|-|-|-",
            // STMicroelectronics L78L (l78l.pdf Table 29)
            "L78L05ACZ; 78Lxx|LINEAR FIXED|POSITIVE|5.0|0.1|TO-92|0..125|4%",
            "L78L05ABD13TR; 78Lxx|LINEAR FIXED|POSITIVE|5.0|0.1|SO-8|-40..125|4%",
            "L78L05CZ; 78Lxx|LINEAR FIXED|POSITIVE|5.0|0.1|TO-92|0..125|8%",
            "L78L33ACUTR; 78Lxx|LINEAR FIXED|POSITIVE|3.3|0.1|SOT-89|0..125|4%",
            // LM317 / LM337: onsemi lm317-d.pdf, Texas Instruments lm317.pdf and lm337.pdf
            "LM317TG; LM317|LINEAR ADJUSTABLE|POSITIVE|-|1.5|TO-220|0..125|-",
            "LM317BD2TR4G; LM317|LINEAR ADJUSTABLE|POSITIVE|-|1.5|TO-263|-40..125|-",
            "LM317KTTR; LM317|LINEAR ADJUSTABLE|POSITIVE|-|1.5|TO-263|0..125|-",
            "LM317DCYR; LM317|LINEAR ADJUSTABLE|POSITIVE|-|1.5|SOT-223|0..125|-",
            "LM317KCS; LM317|LINEAR ADJUSTABLE|POSITIVE|-|1.5|TO-220|0..125|-",
            "LM337KCSE3; LM337|LINEAR ADJUSTABLE|NEGATIVE|-|1.5|TO-220|0..125|-",
            "LM337KVURG3; LM337|LINEAR ADJUSTABLE|NEGATIVE|-|1.5|TO-252|0..125|-",
            // 800 mA 1117 family: TI lm1117.pdf, AMS1117 datasheet, ST ld1117.pdf
            "LM1117MPX-3.3/NOPB; LM1117|LINEAR FIXED|POSITIVE|3.3|0.8|SOT-223|0..125|-",
            "LM1117IDT-ADJ/NOPB; LM1117|LINEAR ADJUSTABLE|POSITIVE|-|0.8|TO-252|-40..125|-",
            "LM1117T-5.0/NOPB; LM1117|LINEAR FIXED|POSITIVE|5.0|0.8|TO-220|0..125|-",
            "LM1117LD-1.8/NOPB; LM1117|LINEAR FIXED|POSITIVE|1.8|0.8|WSON-8|0..125|-",
            "LM1117-3.3; LM1117|LINEAR FIXED|POSITIVE|3.3|0.8|-|-|-",
            "AMS1117-3.3; AMS1117|LINEAR FIXED|POSITIVE|3.3|0.8|SOT-223|0..125|-",
            "AMS1117-2.85; AMS1117|LINEAR FIXED|POSITIVE|2.85|0.8|SOT-223|0..125|-",
            "AMS1117CD-5.0; AMS1117|LINEAR FIXED|POSITIVE|5.0|0.8|TO-252|0..125|-",
            "AMS1117; AMS1117|LINEAR ADJUSTABLE|POSITIVE|-|0.8|SOT-223|0..125|-",
            "AMS1117CD; AMS1117|LINEAR ADJUSTABLE|POSITIVE|-|0.8|TO-252|0..125|-",
            "LD1117S33TR; LD1117|LINEAR FIXED|POSITIVE|3.3|0.8|SOT-223|0..125|-",
            "LD1117V33C; LD1117|LINEAR FIXED|POSITIVE|3.3|0.8|TO-220|-40..125|-",
            "LD1117DT12TR; LD1117|LINEAR FIXED|POSITIVE|1.2|0.8|TO-252|0..125|-",
            "LD1117D33TR; LD1117|LINEAR FIXED|POSITIVE|3.3|0.8|SO-8|0..125|-",
            "LD1117V50-DG; LD1117|LINEAR FIXED|POSITIVE|5.0|0.8|TO-220|0..125|-",
            "LD1117STR; LD1117|LINEAR ADJUSTABLE|POSITIVE|-|0.8|SOT-223|0..125|-",
            // TI LM2940 (1 A) and LM2937 (500 mA)
            "LM2940CT-5.0/NOPB; LM2940|LINEAR FIXED|POSITIVE|5.0|1.0|TO-220|0..125|-",
            "LM2940IMP-12/NOPB; LM2940|LINEAR FIXED|POSITIVE|12.0|1.0|SOT-223|-40..85|-",
            "LM2940S-5.0/NOPB; LM2940|LINEAR FIXED|POSITIVE|5.0|1.0|TO-263|-40..125|-",
            "LM2937ET-3.3/NOPB; LM2937|LINEAR FIXED|POSITIVE|3.3|0.5|TO-220|-40..125|-",
            "LM2937IMPX-10/NOPB; LM2937|LINEAR FIXED|POSITIVE|10.0|0.5|SOT-223|-40..85|-",
            // Diodes Incorporated AP2112 (600 mA)
            "AP2112K-3.3TRG1; AP2112|LINEAR FIXED|POSITIVE|3.3|0.6|SOT-25|-40..85|-",
            "AP2112M-1.8TRG1; AP2112|LINEAR FIXED|POSITIVE|1.8|0.6|SO-8|-40..85|-",
            "AP2112R5-3.3TRG1; AP2112|LINEAR FIXED|POSITIVE|3.3|0.6|SOT-89-5 (R5)|-40..85|-",
            "AP2112R5A-3.3TRG1; AP2112|LINEAR FIXED|POSITIVE|3.3|0.6|SOT-89-5 (R5A)|-40..85|-",
            // TI LM2596 / LM2576 step-down switching regulators (3 A)
            "LM2596T-5.0/NOPB; LM2596|BUCK FIXED|POSITIVE|5.0|3.0|TO-220-5|-40..125|-",
            "LM2596SX-ADJ/NOPB; LM2596|BUCK ADJUSTABLE|POSITIVE|-|3.0|TO-263-5|-40..125|-",
            "LM2576T-12/NOPB; LM2576|BUCK FIXED|POSITIVE|12.0|3.0|TO-220-5|-40..125|-",
            "LM2576HVSX-ADJ/NOPB; LM2576HV|BUCK ADJUSTABLE|POSITIVE|-|3.0|TO-263-5|-40..125|-",
    })
    void decodesDocumentedOrderCodes(String mpn, String expected) {
        assertEquals(expected.trim(), fmt(VoltageRegulatorPartNumberDecoder.decode(mpn.trim())));
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("A part number no cited document lists decodes to nothing: unknown, never a guess")
    @ValueSource(strings = {
            "7805",                // bare digits: no manufacturer prints a vendor-less 7805
            "LM7808", "LM7809CT/NOPB",   // TI deleted the LM7808 and prints no LM7809
            "NCV7805BTG",          // automotive part: a separate qualified device, not decoded
            "MC7805CK", "MC7805.2CT", "LM7805K",   // suffixes no cited table lists
            "L7805CX", "L7807CV",  // not a listed voltage / package
            "LM338K", "LM350T", "LM317LZ", "LM337T",   // devices of documents not read
            "LM1117", "LM1117-1.2", "LM1117MP-2.85/NOPB",
            "AMS1117-ADJ", "AMS1117-1.2",
            "MCP1700-3302E/TT", "MCP1702-3302E/CB",     // Microchip document not readable here
            "TPS73233DBVR", "TLV70033DBVR",
            "LM2596-5.0", "LM2596S-6.0", "MP1584EN",
            "LM7905", "L7905CV",   // no negative-series document for these names
            // combinations of grade, package and voltage that the ordering tables do not print
            "LM2940CMP-5.0", "LM2937IT-5.0", "LM1117IS-3.3", "LM340AMP-5.0", "LM7815S", "LM7812MP",
            "LM2576HVT-3.3", "MC7809CDT", "MC7824AECD2T", "L7885ABV", "L7818ABV", "L7809CDT", "L78L10ABZ",
            "L78L18ABZ", "L78L05CU",
            "", "   ", "LM358", "NE555"})
    void unknownDecodesToNothing(String mpn) {
        assertTrue(VoltageRegulatorPartNumberDecoder.decode(mpn).isEmpty(), mpn);
    }

    @Test
    @DisplayName("null decodes to nothing, case and blanks are ignored")
    void nullAndCase() {
        assertTrue(VoltageRegulatorPartNumberDecoder.decode(null).isEmpty());
        assertEquals(fmt(VoltageRegulatorPartNumberDecoder.decode("MC7805CTG")),
                fmt(VoltageRegulatorPartNumberDecoder.decode("  mc7805ctg ")));
        assertEquals("LM1117|LINEAR FIXED|POSITIVE|3.3|0.8|SOT-223|0..125|-",
                fmt(VoltageRegulatorPartNumberDecoder.decode("lm1117mp-3.3/nopb")));
    }
}
