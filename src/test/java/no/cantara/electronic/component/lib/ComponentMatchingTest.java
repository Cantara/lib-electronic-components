package no.cantara.electronic.component.lib;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ComponentMatchingTest {

    @Test
    void testOpAmpAlternatives() {
        // No document read says these are pin and function compatible: not equivalent (S16)
        assertLowSimilarity("LM358", "MC1458", "MC1458 is not decoded");
        assertLowSimilarity("LM358", "TL072", "Bipolar against FET input");

        // Package variations: different footprints are held below the profile minimum, delivery is not
        assertHighSimilarity("TL072CPS", "TL072CPSR", "Same op-amp, tube against tape and reel");
        assertTrue(MPNUtils.calculateSimilarity("LM358P", "LM358DR") < 0.75, "DIP against SOIC");

        // Should not match
//        assertLowSimilarity("LM358", "LM317", "Op-amp vs voltage regulator");
    }

    @Test
    void testMosfetAlternatives() {
        // Direct equivalents across manufacturers
        // IRF540N (Infineon, 100 V 33 A 44 mOhm) can replace IRF540 (Vishay, 100 V 28 A 77 mOhm)
        assertHighSimilarity("IRF540", "IRF540N", "Compatible MOSFETs across manufacturers");
        // FQP50N06 (60 V 50 A 22 mOhm) can replace FQP30N06 (60 V 30 A 40 mOhm)
        assertHighSimilarity("FQP30N06", "FQP50N06", "Compatible N-channel MOSFETs");
        // FQP30N06 is a 60 V part and cannot replace the 100 V IRF530N; STF530 is in no cited datasheet
        assertLowSimilarity("IRF530N", "FQP30N06", "Lower voltage rating");
        assertLowSimilarity("IRF530", "STF530", "Unknown ratings");

        // Package variations
        assertHighSimilarity("IRF530", "IRF530PBF", "Same MOSFET with/without lead-free suffix");
        // IRF530N is another device (17 A, 90 mOhm), not a package variant of the 14 A IRF530
        assertLowSimilarity("IRF530N", "IRF530", "Lower current rating");

        // Should not match
        assertLowSimilarity("IRF530", "IRF9530", "N-channel vs P-channel");
    }

    @Test
    void testTransistorAlternatives() {
        // Same type with a documented ordering code (onsemi ordering tables, see TransistorPartNumberDecoder)
        assertHighSimilarity("2N3904", "2N3904RLRAG", "Same transistor on tape and reel");
        assertHighSimilarity("BC547B", "BC547BTA", "Same transistor in an ammo pack");

        // A higher documented rating replaces a lower one
        assertHighSimilarity("BC548", "BC547", "30 V replaced by 45 V");

        // No datasheet was found for the bare 2N2222, PN2222 and 2N2907: nothing is known, so no match
        assertLowSimilarity("2N2222", "PN2222", "Neither type is in a cited datasheet");
        assertLowSimilarity("2N2907", "PN2907", "2N2907 is in no cited datasheet");
        assertLowSimilarity("2N2222A", "2N2222", "2N2222 is in no cited datasheet");

        // Should not match
        assertLowSimilarity("2N2222", "2N3904", "Different transistor types");
    }

    @Test
    void testICAlternatives() {
        // Logic IC equivalents
//        assertHighSimilarity("74LS00", "74HC00", "Compatible logic ICs");
        // Bare CD4001 names no series letter (B or UB) and no package: it is not decoded, so no match.
        // The same device in the same package with a TI finish code is the same part (TI SLYB236: E4 makes no difference).
        assertHighSimilarity("CD4001BE", "CD4001BEE4", "Same IC, finish code only");
        assertLowSimilarity("CD4001", "CD4001BE", "Series letter and package unknown");

        // Should not match
        assertLowSimilarity("74LS00", "74LS04", "Different logic functions");
    }

    @Test
    void testPassiveComponentAlternatives() {
        // Resistors
        assertHighSimilarity("CRCW060310K0FKEA", "RC0603FR-0710KL",
                "Same value resistors from different manufacturers");

        // Capacitors: both are 100 nF, 50 V, X7R, 0603 (KEMET voltage code 5 = 50 V, Murata 1H = 50 V)
        assertHighSimilarity("GRM188R71H104KA93D", "C0603C104K5RACTU",
                "Same capacitor from different manufacturers");

        // Same capacitance, but the candidate is rated 10 V (KEMET voltage code 8) against 50 V: not a replacement
        double lowerVoltage = MPNUtils.calculateSimilarity("GRM188R71H104KA93D", "C0603C104K8RACTU");
        assertTrue(lowerVoltage < 0.75,
                "A 10 V part must not be accepted as a replacement for a 50 V part, got " + lowerVoltage);

        // Should not match
        assertLowSimilarity("CRCW060310K0FKEA", "CRCW06031K00FKEA",
                "Different value resistors");
    }

    @Test
    void testVoltageRegulatorAlternatives() {
        // Fixed voltage regulators
        assertHighSimilarity("LM7805", "MC7805", "Same voltage rating across manufacturers");
        assertHighSimilarity("LM7805CT/NOPB", "MC7805CTG", "Same 5 V TO-220 0..125 C regulator from TI and onsemi (ordering codes)");
        assertLowSimilarity("LM7805", "LM7812", "Different voltage ratings");

        // Adjustable regulators
        assertHighSimilarity("LM317D2TG", "LM317D2TR4G", "Same adjustable regulator, rail vs tape and reel");
        // LM317K (TO-3) and LM350 are in no manufacturer document read: unknown, never a replacement for a known part
        assertLowSimilarity("LM317", "LM7805", "Adjustable vs fixed regulator");
    }

    @Test
    void testDiodeAlternatives() {
        // Rectifier diodes
        assertHighSimilarity("1N4001", "1N4002", "Compatible rectifier diodes");
        assertHighSimilarity("1N4007", "1N4007-E3/54", "Same part, onsemi type number and Vishay ordering code");

        // Small signal diodes
        assertHighSimilarity("1N4148", "1N914", "Known equivalent signal diodes");
        assertHighSimilarity("BAT54S", "BAT54S-7-F", "Same diode with ordering suffix");

        // Zener diodes
        assertHighSimilarity("1N4733A", "1N4733A-TR", "Same zener with ordering suffix");
        assertLowSimilarity("1N4733", "1N4737", "Different zener voltages");
    }

    @Disabled
    @Test
    void testCrystalOscillatorAlternatives() {
        // Crystals
        assertHighSimilarity("HC49/US 16MHz", "HC49/S 16MHz", "Same frequency different packages");
        assertLowSimilarity("HC49/US 16MHz", "HC49/US 20MHz", "Different frequencies");

        // Oscillators
        assertHighSimilarity("SG-8002DC 25MHz", "SG-8002JC 25MHz", "Same oscillator different packages");
        assertLowSimilarity("SG-8002DC 25MHz", "SG-8002DC 24MHz", "Different frequencies");
    }

    @Disabled
    @Test
    void testInductorAlternatives() {
        // Power inductors
        assertHighSimilarity("IHLP2525CZER100M01", "IHLP2525CZER101M01", "Same value different codes");
        assertHighSimilarity("744771147", "744771147 47uH", "Same part with/without value in MPN");

        // Common mode chokes
        assertHighSimilarity("DLW21SN102SQ2L", "DLW21SN102SQ2", "Same choke different suffix");
        assertLowSimilarity("DLW21SN102SQ2L", "DLW21SN222SQ2L", "Different impedance values");
    }

    @Test
    void testConnectorAlternatives() {
        // Headers
        // Wuerth WR-PHD: no document read, undecoded (S19): capped string similarity, never a replacement
        assertLowSimilarity("61300211121", "61300211021", "Undecoded Wuerth header: capped score");
        assertLowSimilarity("61300211121", "61300411121", "Different pin counts");

        // Terminal blocks (TE product pages: the number after the last dash is the position count, 1- adds ten)
        assertLowSimilarity("282836-2", "282836-5", "Same series, 2 against 5 positions");
        assertLowSimilarity("1-284392-0", "1-284392-1", "Same series, 10 against 11 positions");
        assertHighSimilarity("TSW-105-07-L-S", "TSW-105-07-F-S", "Same Samtec header, plating option only");
    }

    @Test
    void testLEDAlternatives() {
        // No document read lists TLHR5400/5401, LG R971 or CLVBA bins as interchangeable (S17): undecoded parts score
        // as capped string similarity, never as a replacement.
        assertLowSimilarity("TLHR5400", "TLHR5401", "Undecoded LED family: capped score");
        assertLowSimilarity("LG R971", "LG R971-KN", "Undecoded LED suffix: capped score");
        assertLowSimilarity("CLVBA-FKA", "CLVBA-FKB", "Undecoded RGB LED bins: capped score");
        assertLowSimilarity("CLVBA-FKA", "CLVBA-FCA", "Different color temperatures");
        assertHighSimilarity("TLHR5400", "TLHR5400", "Same LED");
    }

    @Test
    void testSensorAlternatives() {
        // Temperature sensors
        assertLowSimilarity("LM35DZ", "LM35DT", "TO-92 against TO-220: another package and pinout (S18)");
        assertHighSimilarity("LM35DZ", "LM35CZ", "C grade is tighter and wider than D, same TO-92");
        assertHighSimilarity("DS18B20", "DS18B20+", "Same sensor with/without plus");

        // Accelerometers
        assertHighSimilarity("ADXL345BCCZ", "ADXL345BCCZ-RL", "Same accelerometer different packaging");
        assertLowSimilarity("ADXL345", "ADXL346", "Not in the ordering guide read: undecoded, capped score (S18)");
    }

    @Test
    void testMemoryAlternatives() {
        // EEPROM
        assertHighSimilarity("24LC256-I/P", "24LC256-I/SN", "Same EEPROM different packages");
        // The replacement (second part) must cover the original's supply range: AT24C256C 1.7-5.5 V, 24LC256 2.5-5.5 V
        assertHighSimilarity("24LC256", "AT24C256C", "Compatible EEPROMs different manufacturers");

        // Flash
        assertHighSimilarity("W25Q32JVSSIQ", "W25Q32JVSIQ", "Same flash with/without suffix");
        // Capacity must match. These two names carry no generation or voltage letter and are not decoded: capped score
        assertLowSimilarity("W25Q32", "W25Q64", "Different capacities");
        assertLowSimilarity("W25Q32JVSSIQ", "W25Q64JVSSIQ", "Different capacities, full part numbers");
    }

    @Disabled
    @Test
    void testMixedComponentTypes() {
        // Should all have very low or zero similarity
        assertLowSimilarity("1N4148", "BC547", "Diode vs Transistor");
        assertLowSimilarity("LM358", "LM7805", "Op-amp vs Voltage Regulator");
        assertLowSimilarity("IRF530", "2N2222", "MOSFET vs BJT");
        assertLowSimilarity("100nF", "100Ω", "Capacitor vs Resistor");
    }

    private void assertHighSimilarity(String mpn1, String mpn2, String message) {
        double similarity = MPNUtils.calculateSimilarity(mpn1, mpn2);
        assertTrue(similarity > 0.7,
                message + " - Expected high similarity but got " + similarity +
                        " for " + mpn1 + " and " + mpn2);
    }

    private void assertMediumSimilarity(String mpn1, String mpn2, String message) {
        double similarity = MPNUtils.calculateSimilarity(mpn1, mpn2);
        assertTrue(similarity >= 0.55 && similarity < 0.9,
                message + " - Expected medium similarity (0.55-0.9) but got " + similarity +
                        " for " + mpn1 + " and " + mpn2);
    }

    private void assertLowSimilarity(String mpn1, String mpn2, String message) {
        double similarity = MPNUtils.calculateSimilarity(mpn1, mpn2);
        assertTrue(similarity < 0.55,
                message + " - Expected low similarity but got " + similarity +
                        " for " + mpn1 + " and " + mpn2);
    }

    private void assertExactSimilarity(String mpn1, String mpn2, double expectedSimilarity, String message) {
        double similarity = MPNUtils.calculateSimilarity(mpn1, mpn2);
        assertEquals(expectedSimilarity, similarity, 0.01,
                message + " - Expected similarity " + expectedSimilarity + " but got " + similarity +
                        " for " + mpn1 + " and " + mpn2);
    }
}