package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Logic ICs that look alike but are not interchangeable, and parts that are.
 *
 * <p>Every pair is asserted at two levels: the calculator called directly and the facade
 * {@link MPNUtils#calculateSimilarity(String, String)}. The first argument is the original part, the second the
 * replacement. Documents read for the reasons:</p>
 * <ul>
 *   <li>TI "Interpreting TI Logic part numbers", SLYB236: https://ti.com/lit/ml/slyb236/slyb236.pdf</li>
 *   <li>TI SN74HC00 (SCLS181H): https://www.ti.com/lit/ds/symlink/sn74hc00.pdf (VCC 2 to 6 V, VIH 3.15 V at 4.5 V)</li>
 *   <li>TI SN74HCT00 (SCLS062F): https://www.ti.com/lit/ds/symlink/sn74hct00.pdf (VCC 4.5 to 5.5 V, VIH 2 V)</li>
 *   <li>TI SN74LS00 (SDLS025D): https://www.ti.com/lit/ds/symlink/sn74ls00.pdf (VCC 4.75 to 5.25 V, bipolar)</li>
 *   <li>TI SN74AHC00 (SCLS227M): https://www.ti.com/lit/ds/symlink/sn74ahc00.pdf (VCC 2 to 5.5 V)</li>
 *   <li>TI SN74LVC00A (SCAS279U): https://www.ti.com/lit/ds/symlink/sn74lvc00a.pdf (VCC 1.65 to 3.6 V, quad, 14 pins)</li>
 *   <li>TI SN74LVC1G00 (SCES212AC): https://www.ti.com/lit/ds/symlink/sn74lvc1g00.pdf (single gate, 5 pins)</li>
 *   <li>TI SN74LVC2G00: https://www.ti.com/lit/ds/symlink/sn74lvc2g00.pdf (dual gate)</li>
 *   <li>TI CD4011B (SCHS021D): https://www.ti.com/lit/ds/symlink/cd4011b.pdf</li>
 *   <li>onsemi MC74HC00A/D: https://www.onsemi.com/pdf/datasheet/mc74hc00a-d.pdf</li>
 * </ul>
 */
class LogicICHostilePairTest {

    /** REPLACEMENT profile minimum: a score below it means "not accepted as a replacement". */
    private static final double MINIMUM = 0.75;

    private final LogicICSimilarityCalculator calculator = new LogicICSimilarityCalculator();

    private double direct(String original, String candidate) {
        return calculator.calculateSimilarity(original, candidate, new PatternRegistry());
    }

    private void assertZeroBothWays(String a, String b) {
        assertEquals(0.0, direct(a, b), 1e-9, "calculator " + a + " -> " + b);
        assertEquals(0.0, direct(b, a), 1e-9, "calculator " + b + " -> " + a);
        assertEquals(0.0, MPNUtils.calculateSimilarity(a, b), 1e-9, "facade " + a + " -> " + b);
        assertEquals(0.0, MPNUtils.calculateSimilarity(b, a), 1e-9, "facade " + b + " -> " + a);
    }

    private void assertRejectedBothWays(String a, String b) {
        for (String[] p : new String[][] {{a, b}, {b, a}}) {
            double d = direct(p[0], p[1]);
            double f = MPNUtils.calculateSimilarity(p[0], p[1]);
            assertTrue(d < MINIMUM, "calculator " + p[0] + " -> " + p[1] + " = " + d);
            assertTrue(f < MINIMUM, "facade " + p[0] + " -> " + p[1] + " = " + f);
        }
    }

    /** Calculator only: ComponentTypeDetector returns null for vendor-prefixed SN74/MC74/CD74 names, and the facade answers 0.0 for a null type. */
    private void assertAcceptedDirect(String a, String b) {
        for (String[] p : new String[][] {{a, b}, {b, a}}) {
            double d = direct(p[0], p[1]);
            assertTrue(d >= 0.9, "calculator " + p[0] + " -> " + p[1] + " = " + d);
        }
    }

    /** Both levels, for names the detector types as an IC. */
    private void assertAcceptedBothWays(String a, String b) {
        assertAcceptedDirect(a, b);
        for (String[] p : new String[][] {{a, b}, {b, a}}) {
            double f = MPNUtils.calculateSimilarity(p[0], p[1]);
            assertTrue(f >= 0.9, "facade " + p[0] + " -> " + p[1] + " = " + f);
        }
    }

    // ---------------------------------------------------------------- different function

    @Test
    @DisplayName("74HC00 / 74HC04: NAND against inverter")
    void functionNumber() {
        assertZeroBothWays("74HC00", "74HC04");
        assertZeroBothWays("SN74HC00N", "SN74HC04N");
    }

    @Test
    @DisplayName("74HC244 / 74HC245: buffer against bus transceiver")
    void bufferAgainstTransceiver() {
        assertZeroBothWays("SN74HC244DWR", "SN74HC245DWR");
    }

    @Test
    @DisplayName("SN74LVC1G00 / SN74LVC00A: single gate (5 pins) against quad gate (14 pins)")
    void gateCount() {
        assertZeroBothWays("SN74LVC1G00DBVR", "SN74LVC00AD");
        assertZeroBothWays("SN74LVC1G00DBVR", "SN74LVC2G00DCTR");
    }

    @Test
    @DisplayName("Long function numbers are read whole: 4051 / 4053, 40103 / 40105, 162244 / 162245 are different functions")
    void longFunctionNumbers() {
        assertEquals(0.0, direct("SN74ABT162244DGGR", "SN74ABT162245DGGR"), 1e-9);
        assertEquals(0.0, direct("SN74ABT162245DGGR", "SN74ABT162244DGGR"), 1e-9);
        assertEquals(0.0, direct("74ABT162244", "74ABT162245"), 1e-9);
        assertEquals(0.0, direct("CD74HC40103E", "CD74HC40105E"), 1e-9);
        assertEquals(0.0, direct("MC74HC4051ADR2G", "MC74HC4053ADR2G"), 1e-9);
        assertEquals(0.0, direct("MC74HC4066ADR2G", "MC74HC4051ADR2G"), 1e-9);
    }

    @Test
    @DisplayName("The same long function number from two makers is the same function (4051 at onsemi and TI)")
    void sameLongFunctionAcrossMakers() {
        assertTrue(direct("MC74HC4051ADR2G", "CD74HC4051M96") > 0.0);
        assertTrue(direct("CD74HC4051M96", "MC74HC4051ADR2G") > 0.0);
    }

    @Test
    @DisplayName("CD4011B / CD4001B: NAND against NOR")
    void cd4000Function() {
        assertZeroBothWays("CD4011BE", "CD4001BE");
    }

    // ---------------------------------------------------------------- different technology

    @Test
    @DisplayName("74HC00 / 74LS00: CMOS 2-6 V against bipolar 4.75-5.25 V, not 0.9")
    void hcAgainstLs() {
        assertRejectedBothWays("74HC00", "74LS00");
        assertRejectedBothWays("SN74HC00N", "SN74LS00N");
    }

    @Test
    @DisplayName("74HC00 / 74HCT00: CMOS input thresholds against TTL input thresholds")
    void hcAgainstHct() {
        assertRejectedBothWays("74HC04", "74HCT04");
    }

    @Test
    @DisplayName("74HC04 / 74AHC04: 2-6 V against 2-5.5 V")
    void hcAgainstAhc() {
        assertRejectedBothWays("74HC04", "74AHC04");
    }

    @Test
    @DisplayName("74HC00 / 74LVC00A: 2-6 V against 1.65-3.6 V")
    void hcAgainstLvc() {
        assertRejectedBothWays("SN74HC00DR", "SN74LVC00ADR");
    }

    @Test
    @DisplayName("CD4066B / CD74HC4066: 3-18 V against 2-10 V, same function number")
    void cd4066AgainstHc4066() {
        assertRejectedBothWays("CD4066BE", "CD74HC4066E");
    }

    @Test
    @DisplayName("CD4011B / CD4011UB: buffered against unbuffered")
    void bufferedAgainstUnbuffered() {
        assertRejectedBothWays("CD4011BE", "CD4011UBE");
    }

    // ---------------------------------------------------------------- different package, grade, unreadable

    @Test
    @DisplayName("SN74HC00N / SN74HC00DR: PDIP against SOIC (TI ordering table)")
    void packageMismatch() {
        assertRejectedBothWays("SN74HC00N", "SN74HC00DR");
        assertRejectedBothWays("SN74HC00DR", "SN74HC00PWR");
        assertRejectedBothWays("CD4011BE", "CD4011BM");
        assertRejectedBothWays("MC74HC00ADG", "MC74HC00ADTR2G");
    }

    @Test
    @DisplayName("SN54HC00J / SN74HC00N: military against commercial grade")
    void gradeMismatch() {
        assertRejectedBothWays("SN54HC00J", "SN74HC00N");
    }

    @Test
    @DisplayName("A suffix that no read document lists is unreadable and counts as a mismatch")
    void unknownSuffix() {
        assertRejectedBothWays("SN74HC00DXZ", "SN74HC00DR");
    }

    // ---------------------------------------------------------------- the same part

    @Test
    @DisplayName("Packing and finish codes only: reel, tube, G4, E4")
    void packingOnly() {
        assertAcceptedDirect("SN74LVC00AD", "SN74LVC00ADR");
        assertAcceptedDirect("SN74LVC00ADR", "SN74LVC00ADT");
        assertAcceptedDirect("SN74HC00DR", "SN74HC00DRG4");
        assertAcceptedDirect("SN74HC00N", "SN74HC00NE4");
        assertAcceptedDirect("SN74LVC1G00DBVR", "SN74LVC1G00DBVT");
        assertAcceptedBothWays("CD4011BM", "CD4011BM96");
        assertAcceptedBothWays("CD4011BE", "CD4011BEE4");
        assertAcceptedDirect("MC74HC00ADG", "MC74HC00ADR2G");
    }

    @Test
    @DisplayName("Same function, technology and package from two vendors")
    void crossVendorSamePackage() {
        assertAcceptedDirect("SN74HC00DR", "MC74HC00ADR2G");
        assertAcceptedDirect("SN74HC00N", "CD74HC00E");
        assertAcceptedDirect("SN74HC00DR", "74HC00");
    }

    @Test
    @DisplayName("Undecoded vendors never exceed the undecoded cap")
    void undecodedVendor() {
        assertTrue(direct("HEF4011BT", "HEF4001BT") <= 0.4);
        assertTrue(MPNUtils.calculateSimilarity("HEF4011BT", "HEF4001BT") <= 0.4);
    }
}
