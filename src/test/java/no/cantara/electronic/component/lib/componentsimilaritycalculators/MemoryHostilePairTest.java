package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import no.cantara.electronic.component.lib.MPNUtils;
import no.cantara.electronic.component.lib.PatternRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Memory parts that look alike but are not interchangeable, and parts that are.
 *
 * <p>Every pair is asserted at two levels: the calculator called directly and the facade
 * {@link MPNUtils#calculateSimilarity(String, String)}. The reason a pair differs is cited from the
 * manufacturer document next to it. The first argument is the original part, the second the replacement.</p>
 *
 * <p>Documents:</p>
 * <ul>
 *   <li>Microchip DS21930B, 24AAXX/24LCXX/24FCXX family, Table 1-1:
 *       https://ww1.microchip.com/downloads/en/DeviceDoc/21930B.pdf</li>
 *   <li>Microchip DS22040A, 25AAXXXX/25LCXXXX family, device selection table:
 *       https://ww1.microchip.com/downloads/en/DeviceDoc/22040A.pdf</li>
 *   <li>Microchip DS21929D, 93XX46X/56X/66X/76X/86X, Table 1-1:
 *       https://ww1.microchip.com/downloads/en/DeviceDoc/21929D.pdf</li>
 *   <li>Atmel 0180 (AT24C01A/02/04/08A/16A): https://ww1.microchip.com/downloads/en/DeviceDoc/doc0180.pdf</li>
 *   <li>Atmel 0670 (AT24C128/256): https://ww1.microchip.com/downloads/en/DeviceDoc/doc0670.pdf</li>
 *   <li>Atmel 8568 (AT24C256C):
 *       https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8568-SEEPROM-AT24C256C-Datasheet.pdf</li>
 *   <li>Winbond W25Q16JV, W25Q32JV, W25Q64JV, W25Q128JV datasheets, chapter "Ordering information"
 *       (URLs in {@code MemoryPartNumberDecoder})</li>
 *   <li>Macronix MX25L3233F, MX25L12833F, MX25L12835F, MX25U12835F datasheets, "Part name description"
 *       (URLs in {@code MemoryPartNumberDecoder})</li>
 * </ul>
 */
class MemoryHostilePairTest {

    /** REPLACEMENT profile minimum: a score below it means "not accepted as a replacement". */
    private static final double MINIMUM = 0.75;

    private final MemorySimilarityCalculator calculator = new MemorySimilarityCalculator();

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

    private void assertAccepted(String original, String candidate) {
        double d = direct(original, candidate);
        double f = MPNUtils.calculateSimilarity(original, candidate);
        assertTrue(d >= 0.9, "calculator " + original + " -> " + candidate + " = " + d);
        assertTrue(f >= 0.9, "facade " + original + " -> " + candidate + " = " + f);
    }

    // ---------------------------------------------------------------- different capacity

    @Test
    @DisplayName("24LC256 / 24LC512: 256 Kbit and 512 Kbit (DS21930B Table 1-1)")
    void microchipI2cCapacity() {
        assertZeroBothWays("24LC256", "24LC512");
    }

    @Test
    @DisplayName("AT24C02 / AT24C256: 2 Kbit and 256 Kbit (Atmel 0180, 0670)")
    void atmelI2cCapacity() {
        assertZeroBothWays("AT24C02", "AT24C256");
    }

    @Test
    @DisplayName("W25Q16JV / W25Q128JV: 16 Mbit and 128 Mbit (Winbond ordering information)")
    void winbondCapacity() {
        assertZeroBothWays("W25Q16JV", "W25Q128JV");
    }

    @Test
    @DisplayName("W25Q32JVSSIQ / W25Q64JVSSIQ: 32 Mbit and 64 Mbit, same package")
    void winbondCapacityFullPartNumbers() {
        assertZeroBothWays("W25Q32JVSSIQ", "W25Q64JVSSIQ");
    }

    @Test
    @DisplayName("25LC256 / 25LC512: 256 Kbit and 512 Kbit (DS22040A)")
    void microchipSpiCapacity() {
        assertZeroBothWays("25LC256", "25LC512");
    }

    @Test
    @DisplayName("24LC32A / 24LC512 and 24AA1025 / 24AA256: other capacities of the same family")
    void microchipI2cOtherCapacities() {
        assertZeroBothWays("24LC32A", "24LC512");
        assertZeroBothWays("24AA1025", "24AA256");
    }

    @Test
    @DisplayName("MX25L3233F / MX25L12833F: 32 Mbit and 128 Mbit (Macronix part name description)")
    void macronixCapacity() {
        assertZeroBothWays("MX25L3233F", "MX25L12833F");
    }

    @Test
    @DisplayName("93LC46B / 93LC56B: 1 Kbit and 2 Kbit (DS21929D Table 1-1)")
    void microwireCapacity() {
        assertZeroBothWays("93LC46B", "93LC56B");
    }

    // ---------------------------------------------------------------- different interface or organisation

    @Test
    @DisplayName("24LC256 / 25LC256: I2C and SPI at the same capacity")
    void i2cAgainstSpi() {
        assertZeroBothWays("24LC256", "25LC256");
    }

    @Test
    @DisplayName("93LC46A / 93LC46B: 128 x 8 bit and 64 x 16 bit words (DS21929D Table 1-1)")
    void microwireWordSize() {
        assertZeroBothWays("93LC46A", "93LC46B");
    }

    @Test
    @DisplayName("25LC256 / W25Q128JV: EEPROM and NOR flash")
    void eepromAgainstFlash() {
        assertZeroBothWays("25LC256", "W25Q128JV");
    }

    // ---------------------------------------------------------------- supply voltage

    @Test
    @DisplayName("MX25L12835F (2.7 to 3.6 V) / MX25U12835F (1.65 to 2.0 V): not accepted either way")
    void macronixSupplyVoltage() {
        assertRejected("MX25L12835F", "MX25U12835F");
        assertRejected("MX25U12835F", "MX25L12835F");
    }

    @Test
    @DisplayName("24AA256 (1.7 to 5.5 V) is not replaced by 24LC256 (2.5 to 5.5 V); the other way is accepted")
    void microchipSupplyVoltageDirection() {
        assertRejected("24AA256", "24LC256");
        assertAccepted("24LC256", "24AA256");
    }

    @Test
    @DisplayName("24LC256 / AT24C256: the earlier AT24C256 decodes A0 A1 only and its supply range is an ordering option (Atmel 0670)")
    void atmelWithoutVoltageOption() {
        assertRejected("24LC256", "AT24C256");
        assertRejected("AT24C256", "24LC256");
    }

    @Test
    @DisplayName("24LC02B (no address pins) / AT24C02C (A0 A1 A2): the bus address differs on a shared bus")
    void addressPins() {
        assertZeroBothWays("24LC02B", "AT24C02C");
    }

    @Test
    @DisplayName("25LC040A (16 byte page) is not replaced by AT25040B (8 byte page); the other way the page fits")
    void pageSize() {
        assertRejected("25LC040A", "AT25040B");
        assertRejected("25LC1024", "AT24CM01");
    }

    @Test
    @DisplayName("W25Q32JVSSIQ (QE fixed at 1) / W25Q32JVSSIM (QE 0, other device ID): not accepted")
    void winbondFactoryOption() {
        assertRejected("W25Q32JVSSIQ", "W25Q32JVSSIM");
        assertRejected("W25Q32JVSSIM", "W25Q32JVSSIQ");
    }

    @Test
    @DisplayName("W25Q32JVSSIQ / MX25L3233FM2I-08G: same density, different vendor command set and device ID")
    void flashAcrossVendors() {
        assertRejected("W25Q32JVSSIQ", "MX25L3233FM2I-08G");
        assertRejected("MX25L3233FM2I-08G", "W25Q32JVSSIQ");
    }

    @Test
    @DisplayName("93LC46B / 93LC46BX: alternate pinout (DS21929D)")
    void microwireRotatedPinout() {
        assertZeroBothWays("93LC46B", "93LC46BX");
    }

    @Test
    @DisplayName("Undecoded families are capped: M24C256 / CAT24C256, S25FL128S / S25FL256S")
    void undecodedFamiliesAreCapped() {
        assertTrue(direct("M24C256", "CAT24C256") <= 0.4);
        assertTrue(direct("S25FL128S", "S25FL256S") <= 0.4);
        assertTrue(direct("IS25LP128", "IS25LP128F") <= 0.4);
        assertTrue(MPNUtils.calculateSimilarity("S25FL128S", "S25FL256S") < MINIMUM);
        assertEquals(0.0, direct("24LC256", "M24C256"), 1e-9);
    }

    // ---------------------------------------------------------------- equivalent parts

    @Test
    @DisplayName("Same flash, other package or temperature grade: W25Q32JVSSIQ / W25Q32JVSFIQ / W25Q32JVSSJQ")
    void flashSameDeviceOtherPackage() {
        assertAccepted("W25Q32JVSSIQ", "W25Q32JVSFIQ");
        assertEquals(1.0, direct("W25Q32JVSSIQ", "W25Q32JVSSJQ"), 1e-9);
        assertEquals(1.0, direct("MX25U12835FZNI-10G", "MX25U12835FZNI-08G"), 1e-9);
    }

    @Test
    @DisplayName("25LC256 is replaced by AT25256B: 256 Kbit SPI, 64 byte page, 1.8 to 5.5 V covers 2.5 to 5.5 V")
    void crossVendorSpi() {
        assertAccepted("25LC256", "AT25256B");
        assertAccepted("25LC256-I/SN", "AT25256B-SSHL-T");
    }

    @Test
    @DisplayName("Tape and reel is the same part: 24LC256-I/SN and 24LC256T-I/SN")
    void tapeAndReel() {
        assertAccepted("24LC256-I/SN", "24LC256T-I/SN");
        assertAccepted("24LC256T-I/SN", "24LC256-I/SN");
        assertEquals(1.0, direct("24LC256-I/SN", "24LC256T-I/SN"), 1e-9);
    }

    @Test
    @DisplayName("Atmel shipping carrier is the same part: AT24C256C-SSHL-T and AT24C256C-SSHL-B")
    void atmelCarrier() {
        assertAccepted("AT24C256C-SSHL-T", "AT24C256C-SSHL-B");
        assertEquals(1.0, direct("AT24C256C-SSHL-T", "AT24C256C-SSHL-B"), 1e-9);
    }

    @Test
    @DisplayName("24LC256 is replaced by AT24C256C: 256 Kbit I2C, 1.7 to 5.5 V covers 2.5 to 5.5 V (DS21930B, Atmel 8568)")
    void crossVendorI2c() {
        assertAccepted("24LC256", "AT24C256C");
        assertAccepted("24LC256-I/SN", "AT24C256C-SSHL-T");
        assertEquals(1.0, direct("24LC256-I/SN", "AT24C256C-SSHL-T"), 1e-9);
    }

    @Test
    @DisplayName("AT24C256C (1.7 V) is not replaced by 24LC256 (2.5 V minimum)")
    void crossVendorI2cReverse() {
        assertRejected("AT24C256C", "24LC256");
    }

    @Test
    @DisplayName("25LC256 is replaced by 25AA256: same device, 1.8 to 5.5 V covers 2.5 to 5.5 V (DS22040A)")
    void microchipSpiVoltageGrades() {
        assertAccepted("25LC256", "25AA256");
        assertRejected("25AA256", "25LC256");
    }
}
