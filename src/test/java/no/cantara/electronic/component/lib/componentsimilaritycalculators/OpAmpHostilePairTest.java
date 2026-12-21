package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Op-amps that look alike but are not interchangeable, and parts that are.
 *
 * <p>Every pair is asserted at two levels: the calculator called directly and the facade
 * {@link MPNUtils#calculateSimilarity(String, String)}. The reason a pair differs is cited from the
 * manufacturer document next to it. The first argument is the original part, the second the replacement.</p>
 *
 * <p>Documents (all read in full for the family comparison, recommended operating conditions and orderable table):</p>
 * <ul>
 *   <li>TI SLOS068 LM158/LM258/LM358/LM2904 (dual): https://www.ti.com/lit/ds/symlink/lm358.pdf</li>
 *   <li>TI SLOS066 LM124/LM224/LM324/LM2902 (quad): https://www.ti.com/lit/ds/symlink/lm324.pdf</li>
 *   <li>TI SLOS080 TL071/TL072/TL074 (single, dual, quad, FET input): https://www.ti.com/lit/ds/symlink/tl072.pdf</li>
 *   <li>TI SLOS081 TL081/TL082/TL084: https://www.ti.com/lit/ds/symlink/tl081.pdf</li>
 *   <li>TI SLOS075 NE5532 (dual): https://www.ti.com/lit/ds/symlink/ne5532.pdf</li>
 *   <li>TI SLOS070 NE5534 (single): https://www.ti.com/lit/ds/symlink/ne5534.pdf</li>
 *   <li>TI LMV321/LMV358/LMV324: https://www.ti.com/lit/ds/symlink/lmv321.pdf</li>
 *   <li>Microchip DS20001733L MCP6001/2/4:
 *       https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf</li>
 *   <li>ST LM158/LM258/LM358 (input PNP transistor): https://www.st.com/resource/en/datasheet/lm158.pdf</li>
 * </ul>
 */
class OpAmpHostilePairTest {

    /** REPLACEMENT profile minimum: a score below it means "not accepted as a replacement". */
    private static final double MINIMUM = 0.75;

    private final OpAmpSimilarityCalculator calculator = new OpAmpSimilarityCalculator();

    private double direct(String original, String candidate) {
        return calculator.calculateSimilarity(original, candidate, new PatternRegistry());
    }

    private void assertZeroBothWays(String a, String b) {
        assertEquals(0.0, direct(a, b), 1e-9, "calculator " + a + " -> " + b);
        assertEquals(0.0, direct(b, a), 1e-9, "calculator " + b + " -> " + a);
        assertEquals(0.0, MPNUtils.calculateSimilarity(a, b), 1e-9, "facade " + a + " -> " + b);
        assertEquals(0.0, MPNUtils.calculateSimilarity(b, a), 1e-9, "facade " + b + " -> " + a);
    }

    private void assertRejected(String original, String candidate) {
        double d = direct(original, candidate);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(d < MINIMUM, "calculator " + original + " -> " + candidate + " = " + d);
        assertTrue(f < MINIMUM, "facade " + original + " -> " + candidate + " = " + f);
    }

    private void assertRejectedBothWays(String a, String b) {
        assertRejected(a, b);
        assertRejected(b, a);
    }

    private void assertAccepted(String original, String candidate) {
        double d = direct(original, candidate);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(d >= 0.9, "calculator " + original + " -> " + candidate + " = " + d);
        assertTrue(f >= 0.9, "facade " + original + " -> " + candidate + " = " + f);
    }

    // ---------------------------------------------------------------- channel count (pinout differs)

    @Test
    @DisplayName("LM358 / LM324: dual and quad (TI lm358.pdf, lm324.pdf)")
    void dualVersusQuad() {
        assertZeroBothWays("LM358P", "LM324N");
        assertZeroBothWays("LM358DR", "LM324DR");
    }

    @Test
    @DisplayName("Bare device names: LM358 / LM324 / TL071 / TL072 / TL074 / LM741")
    void bareNames() {
        assertZeroBothWays("LM358", "LM324");
        assertZeroBothWays("LM358", "TL071");
        assertZeroBothWays("TL071", "TL072");
        assertZeroBothWays("TL072", "TL074");
        assertZeroBothWays("LM358", "LM741");
        assertRejectedBothWays("LM358", "TL072");
        assertRejectedBothWays("LM358", "NE5532");
    }

    @Test
    @DisplayName("TL071 / TL072 / TL074: single, dual, quad (TI tl072.pdf device table)")
    void tl07xChannelCount() {
        assertZeroBothWays("TL071CP", "TL072CP");
        assertZeroBothWays("TL072CP", "TL074CN");
        assertZeroBothWays("TL071CP", "TL074CN");
    }

    @Test
    @DisplayName("LM358 / TL071 / LM741: dual against single")
    void dualVersusSingle() {
        assertZeroBothWays("LM358P", "TL071CP");
        assertZeroBothWays("LM358P", "LM741CN");
    }

    @Test
    @DisplayName("NE5532 / NE5534: dual and single (TI ne5532.pdf, ne5534.pdf)")
    void ne553xChannelCount() {
        assertZeroBothWays("NE5532P", "NE5534P");
    }

    @Test
    @DisplayName("LMV321 / LMV358 / LMV324 and MCP6001 / MCP6002 / MCP6004: single, dual, quad")
    void lowVoltageChannelCount() {
        assertZeroBothWays("LMV321IDBVR", "LMV358IDR");
        assertZeroBothWays("LMV358IDR", "LMV324IDR");
        assertZeroBothWays("MCP6002-I/SN", "MCP6004-I/SL");
    }

    @Test
    @DisplayName("An op-amp against another kind of part is 0.0")
    void opAmpAgainstOtherParts() {
        assertZeroBothWays("LM358P", "LM317T");
        assertZeroBothWays("TL072CP", "2N3904");
    }

    // ---------------------------------------------------------------- input stage

    @Test
    @DisplayName("LM358 / TL072: input stage unstated by TI lm358.pdf against FET input (TI tl072.pdf title)")
    void bipolarVersusFetInput() {
        assertRejectedBothWays("LM358P", "TL072CP");
        assertRejectedBothWays("LM324N", "TL074CN");
    }

    @Test
    @DisplayName("LM358 / NE5532: 3 V to 30 V single supply, 0.7 MHz against plus or minus 5 V to 15 V, 12 MHz")
    void lm358VersusNe5532() {
        assertRejectedBothWays("LM358P", "NE5532P");
    }

    // ---------------------------------------------------------------- supply range, temperature grade, series

    @Test
    @DisplayName("LM358 / LM2904: 0 to 70 C and 3 V to 30 V against -40 to 125 C and 3 V to 26 V (TI lm358.pdf)")
    void lm358VersusLm2904() {
        assertRejectedBothWays("LM358P", "LM2904P");
    }

    @Test
    @DisplayName("LM358 / LM258: 0 to 70 C against -25 to 85 C (TI lm358.pdf orderable table)")
    void lm358VersusLm258() {
        assertRejectedBothWays("LM358P", "LM258P");
    }

    @Test
    @DisplayName("LM358 / LM358B: 3 V to 30 V, 0 to 70 C, 0.7 MHz against 3 V to 36 V, -40 to 85 C, 1.2 MHz")
    void lm358VersusLm358b() {
        assertRejectedBothWays("LM358DR", "LM358BIDR");
    }

    @Test
    @DisplayName("TL072C / TL072I: 0 to 70 C against -40 to 85 C (TI tl072.pdf)")
    void tl072Temperature() {
        assertRejectedBothWays("TL072CP", "TL072IP");
    }

    @Test
    @DisplayName("TL072 / TL082: different series (TI tl072.pdf and tl081.pdf are separate families)")
    void tl072VersusTl082() {
        assertRejectedBothWays("TL072CP", "TL082CP");
    }

    @Test
    @DisplayName("TL072CP / TL072CPS: the PS (SO) package is specified 10 V to 30 V, other packages 4.5 V to 40 V")
    void tl072PsPackageSupply() {
        assertRejectedBothWays("TL072CP", "TL072CPS");
    }

    @Test
    @DisplayName("LMV358 / LM358: 2.7 V to 5.5 V against 3 V to 30 V")
    void lmv358VersusLm358() {
        assertRejectedBothWays("LMV358IDR", "LM358DR");
    }

    @Test
    @DisplayName("MCP6001T-I/OT keeps its T through the calculator and decodes (DS20001733L: orderable code is MCP6001T)")
    void mcp6001tSurvivesPackagingStrip() {
        assertEquals("MCP6001T-I/OT", PackagingSuffix.base("MCP6001T-I/OT"));
        assertEquals("MCP6002-I/SN", PackagingSuffix.base("MCP6002T-I/SN"));
        assertEquals("MCP6002T-I/P", PackagingSuffix.base("MCP6002T-I/P"));
        double d = direct("OP07CP", "MCP6001T-I/OT");
        assertTrue(d > 0.0, "OP07CP -> MCP6001T-I/OT must still be scored, was " + d);
        assertEquals(1.0, direct("MCP6001T-I/OT", "MCP6001T-I/OT"), 1e-9);
    }

    @Test
    @DisplayName("MCP6002-I / MCP6002-E: -40 to 85 C against -40 to 125 C (Microchip DS20001733L)")
    void mcp6002Temperature() {
        assertRejectedBothWays("MCP6002-I/SN", "MCP6002-E/SN");
    }

    // ---------------------------------------------------------------- package

    @Test
    @DisplayName("LM358 SOIC against PDIP: not a drop-in on the same footprint (TI lm358.pdf package table)")
    void differentPackage() {
        assertRejectedBothWays("LM358DR", "LM358P");
        assertRejectedBothWays("TL072CP", "TL072CDR");
    }

    // ---------------------------------------------------------------- same device, delivery differs

    @Test
    @DisplayName("Tube against tape and reel of the same orderable (TI orderable tables)")
    void deliveryDiffers() {
        assertAccepted("TL072CPS", "TL072CPSR");
        assertAccepted("LM358DR", "LM358D");
    }

    @Test
    @DisplayName("E4 and G4 variants that the TI orderable table lists with identical package, carrier and temperature")
    void tiSuffixVariants() {
        assertAccepted("TL071CP", "TL071CPE4");
        assertAccepted("LM2904P", "LM2904PE4");
        assertAccepted("LM324ANSR", "LM324ANSRG4");
        assertAccepted("NE5532DR", "NE5532DRG4");
    }

    @Test
    @DisplayName("onsemi LM358 ordering table: rail against tape and reel, same SOIC-8 0 to 70 C part")
    void onsemiDelivery() {
        assertAccepted("LM358DG", "LM358DR2G");
    }

    @Test
    @DisplayName("onsemi LM358 against LM258: 0 to +70 C against -25 to +85 C (lm358-d.pdf ordering table)")
    void onsemiTemperature() {
        assertRejectedBothWays("LM358DG", "LM258DG");
        assertRejectedBothWays("LM358DG", "LM2904DG");
    }

    // ---------------------------------------------------------------- no invented equivalence

    @Test
    @DisplayName("Parts without a read document are never called equivalent (no pin-compatibility statement read)")
    void noInventedEquivalence() {
        // MC1458, RC4558, MC3403 and LM358: the family tables used to call them 0.9 equivalent. No document read
        // for this change says they are pin and function compatible (LM358 runs from 3 V single supply).
        assertRejected("LM358P", "MC1458P");
        assertRejected("LM324N", "MC3403P");
        assertRejected("LM358P", "RC4558P");
    }
}
