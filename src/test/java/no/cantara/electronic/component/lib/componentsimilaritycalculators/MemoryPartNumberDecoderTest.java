package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Every table entry of {@link MemoryPartNumberDecoder} as an absolute value. The values are those of the
 * manufacturer documents cited in the decoder.
 */
class MemoryPartNumberDecoderTest {

    private static final long K = 1024L;
    private static final long M = 1024L * 1024L;
    private static final String A012 = "I2C, address pins A0 A1 A2";
    private static final String A12 = "I2C, address pins A1 A2";
    private static final String A01 = "I2C, address pins A0 A1";
    private static final String A2 = "I2C, address pin A2";
    private static final String NONE = "I2C, no address pins";

    private static MemoryPartNumberDecoder.Decoded d(String mpn) {
        return MemoryPartNumberDecoder.decode(mpn);
    }

    /** EEPROM without ordering suffix: package unknown, no flash identity. */
    private static void eeprom(String mpn, long bits, String bus, double minV, double maxV, int page) {
        MemoryPartNumberDecoder.Decoded x = d(mpn);
        assertEquals("EEPROM", x.type().orElse(null), mpn);
        assertEquals(bits, x.bits().orElse(-1), mpn);
        assertEquals(bus, x.bus().orElse(null), mpn);
        assertEquals(minV, x.minVolts().orElse(-1), 1e-9, mpn);
        assertEquals(maxV, x.maxVolts().orElse(-1), 1e-9, mpn);
        assertEquals(page, x.pageBytes().orElse(-1), mpn);
        assertTrue(x.identity().isEmpty(), mpn);
        assertTrue(x.packageName().isEmpty(), mpn);
    }

    /** EEPROM whose supply range is an ordering option that this part number does not carry. */
    private static void eepromNoVolts(String mpn, long bits, String bus, int page) {
        MemoryPartNumberDecoder.Decoded x = d(mpn);
        assertEquals("EEPROM", x.type().orElse(null), mpn);
        assertEquals(bits, x.bits().orElse(-1), mpn);
        assertEquals(bus, x.bus().orElse(null), mpn);
        assertEquals(page, x.pageBytes().orElse(-1), mpn);
        assertTrue(x.minVolts().isEmpty(), mpn);
        assertTrue(x.maxVolts().isEmpty(), mpn);
    }

    private static void flash(String mpn, long bits, double minV, double maxV, String identity, String pkg) {
        MemoryPartNumberDecoder.Decoded x = d(mpn);
        assertEquals("NOR Flash", x.type().orElse(null), mpn);
        assertEquals(bits, x.bits().orElse(-1), mpn);
        assertEquals("SPI", x.bus().orElse(null), mpn);
        assertEquals(minV, x.minVolts().orElse(-1), 1e-9, mpn);
        assertEquals(maxV, x.maxVolts().orElse(-1), 1e-9, mpn);
        assertTrue(x.pageBytes().isEmpty(), mpn);
        assertEquals(identity, x.identity().orElse(null), mpn);
        assertEquals(pkg, x.packageName().orElse(null), mpn);
    }

    private static void pkg(String mpn, String expected) {
        assertEquals(expected, d(mpn).packageName().orElse(null), mpn);
        assertFalse(d(mpn).isEmpty(), mpn);
    }

    private static void empty(String mpn) {
        assertTrue(d(mpn).isEmpty(), mpn + " -> " + d(mpn));
    }

    @Test
    @DisplayName("Microchip 24xx devices (DS21930B Table 1-1, DS20001941L)")
    void microchip24Devices() {
        eeprom("24AA01", 1 * K, NONE, 1.7, 5.5, 8);
        eeprom("24LC01B", 1 * K, NONE, 2.5, 5.5, 8);
        eeprom("24AA014", 1 * K, A012, 1.7, 5.5, 16);
        eeprom("24LC014", 1 * K, A012, 2.5, 5.5, 16);
        eeprom("24C01C", 1 * K, A012, 4.5, 5.5, 16);
        eeprom("24AA02", 2 * K, NONE, 1.7, 5.5, 8);
        eeprom("24LC02B", 2 * K, NONE, 2.5, 5.5, 8);
        eeprom("24AA024", 2 * K, A012, 1.7, 5.5, 16);
        eeprom("24LC024", 2 * K, A012, 2.5, 5.5, 16);
        eeprom("24AA025", 2 * K, A012, 1.7, 5.5, 16);
        eeprom("24LC025", 2 * K, A012, 2.5, 5.5, 16);
        eeprom("24C02C", 2 * K, A012, 4.5, 5.5, 16);
        eeprom("24AA04", 4 * K, NONE, 1.7, 5.5, 16);
        eeprom("24LC04B", 4 * K, NONE, 2.5, 5.5, 16);
        eeprom("24AA08", 8 * K, NONE, 1.7, 5.5, 16);
        eeprom("24LC08B", 8 * K, NONE, 2.5, 5.5, 16);
        eeprom("24AA16", 16 * K, NONE, 1.7, 5.5, 16);
        eeprom("24LC16B", 16 * K, NONE, 2.5, 5.5, 16);
        eeprom("24AA32A", 32 * K, A012, 1.7, 5.5, 32);
        eeprom("24LC32A", 32 * K, A012, 2.5, 5.5, 32);
        eeprom("24AA64", 64 * K, A012, 1.7, 5.5, 32);
        eeprom("24LC64", 64 * K, A012, 2.5, 5.5, 32);
        eeprom("24FC64", 64 * K, A012, 1.7, 5.5, 32);
        eeprom("24AA128", 128 * K, A012, 1.7, 5.5, 64);
        eeprom("24LC128", 128 * K, A012, 2.5, 5.5, 64);
        eeprom("24FC128", 128 * K, A012, 1.7, 5.5, 64);
        eeprom("24AA256", 256 * K, A012, 1.7, 5.5, 64);
        eeprom("24LC256", 256 * K, A012, 2.5, 5.5, 64);
        eeprom("24FC256", 256 * K, A012, 1.7, 5.5, 64);
        eeprom("24AA512", 512 * K, A012, 1.7, 5.5, 128);
        eeprom("24LC512", 512 * K, A012, 2.5, 5.5, 128);
        eeprom("24FC512", 512 * K, A012, 1.7, 5.5, 128);
        eeprom("24AA1025", 1024 * K, A01, 1.7, 5.5, 128);
        eeprom("24LC1025", 1024 * K, A01, 2.5, 5.5, 128);
        eeprom("24FC1025", 1024 * K, A01, 1.8, 5.5, 128);
        assertEquals(262144L, d("24LC256").bits().orElse(-1));
    }

    @Test
    @DisplayName("Microchip 24xx ordering suffix: T, temperature, package")
    void microchip24Suffix() {
        pkg("24LC256-I/P", "PDIP-8");
        pkg("24LC256-E/SN", "SOIC-8 3.90mm");
        pkg("24LC256T-I/SN", "SOIC-8 3.90mm");
        pkg("24FC512-I/SM", "SOIC-8 5.28mm");
        pkg("24LC256-I/ST", "TSSOP-8");
        pkg("24LC32A-E/MS", "MSOP-8");
        pkg("24AA02T-I/OT", "SOT-23-5");
        pkg("24LC64T-I/MC", "DFN-8 2x3mm");
        pkg("24LC256-I/MF", "DFN-8 5x6mm");
        pkg("24LC256-I/ST14", "TSSOP-14");
        pkg("24LC256T", null);
        pkg("24LC256-I/ZZ", null);      // a package code the document does not list: package unknown
        assertEquals(262144L, d("24lc256t-i/sn").bits().orElse(-1));
    }

    @Test
    @DisplayName("Microchip 24xx: not in the table or not in the documented format gives nothing")
    void microchip24Unknown() {
        empty("24LC257");
        empty("24C02");
        empty("24AA00");
        empty("24LC256X");
        empty("24LC256-I");
        empty("24LC256/SN");
        empty("24LC256-I/E/SM");
        empty("24LC2560");
    }

    @Test
    @DisplayName("Microchip 25xx devices (DS22040A)")
    void microchip25Devices() {
        eeprom("25LC010A", 1 * K, "SPI", 2.5, 5.5, 16);
        eeprom("25AA010A", 1 * K, "SPI", 1.8, 5.5, 16);
        eeprom("25LC020A", 2 * K, "SPI", 2.5, 5.5, 16);
        eeprom("25AA020A", 2 * K, "SPI", 1.8, 5.5, 16);
        eeprom("25LC040A", 4 * K, "SPI", 2.5, 5.5, 16);
        eeprom("25AA040A", 4 * K, "SPI", 1.8, 5.5, 16);
        eeprom("25LC080A", 8 * K, "SPI", 2.5, 5.5, 16);
        eeprom("25AA080A", 8 * K, "SPI", 1.8, 5.5, 16);
        eeprom("25LC080B", 8 * K, "SPI", 2.5, 5.5, 32);
        eeprom("25AA080B", 8 * K, "SPI", 1.8, 5.5, 32);
        eeprom("25LC160A", 16 * K, "SPI", 2.5, 5.5, 16);
        eeprom("25AA160A", 16 * K, "SPI", 1.8, 5.5, 16);
        eeprom("25LC160B", 16 * K, "SPI", 2.5, 5.5, 32);
        eeprom("25AA160B", 16 * K, "SPI", 1.8, 5.5, 32);
        eeprom("25LC320A", 32 * K, "SPI", 2.5, 5.5, 32);
        eeprom("25AA320A", 32 * K, "SPI", 1.8, 5.5, 32);
        eeprom("25LC640A", 64 * K, "SPI", 2.5, 5.5, 32);
        eeprom("25AA640A", 64 * K, "SPI", 1.8, 5.5, 32);
        eeprom("25LC128", 128 * K, "SPI", 2.5, 5.5, 64);
        eeprom("25AA128", 128 * K, "SPI", 1.8, 5.5, 64);
        eeprom("25LC256", 256 * K, "SPI", 2.5, 5.5, 64);
        eeprom("25AA256", 256 * K, "SPI", 1.8, 5.5, 64);
        eeprom("25LC512", 512 * K, "SPI", 2.5, 5.5, 128);
        eeprom("25AA512", 512 * K, "SPI", 1.8, 5.5, 128);
        eeprom("25LC1024", 1024 * K, "SPI", 2.5, 5.5, 256);
        eeprom("25AA1024", 1024 * K, "SPI", 1.8, 5.5, 256);
        pkg("25AA010A-I/SN", "SOIC-8 3.90mm");
        pkg("25LC1024-I/SM", "SOIC-8 5.28mm");
        pkg("25LC256T-E/ST", "TSSOP-8");
        pkg("25LC256-I/P", "PDIP-8");
        pkg("25AA040A-I/MS", "MSOP-8");
        pkg("25LC040A-I/MC", "DFN-8 2x3mm");
        pkg("25LC256-I/MF", "DFN-8 5x6mm");
        pkg("25LC040AT-I/OT", null);
        empty("25LC1024-I/E/SM");
        empty("25LC300");
        empty("25C256");
    }

    @Test
    @DisplayName("Microchip 93xx devices (DS21929D)")
    void microchip93Devices() {
        String w8 = "Microwire, 8-bit words";
        String w16 = "Microwire, 16-bit words";
        String org = "Microwire, word size selected by ORG pin";
        eeprom("93AA46A", 1 * K, w8, 1.8, 5.5, 1);
        eeprom("93LC46B", 1 * K, w16, 2.5, 5.5, 1);
        eeprom("93C46C", 1 * K, org, 4.5, 5.5, 1);
        eeprom("93LC56B", 2 * K, w16, 2.5, 5.5, 1);
        eeprom("93LC66B", 4 * K, w16, 2.5, 5.5, 1);
        eeprom("93AA76C", 8 * K, org, 1.8, 5.5, 1);
        eeprom("93C86A", 16 * K, w8, 4.5, 5.5, 1);
        eeprom("93LC46BX", 1 * K, w16 + ", rotated pinout", 2.5, 5.5, 1);
        pkg("93AA46A-I/MS", "MSOP-8");
        pkg("93AA46BT-I/OT", "SOT-23-6");
        pkg("93LC46B-I/CH", "SOT-23-6");
        pkg("93AA46BX-I/SN", "SOIC-8 3.90mm");
        pkg("93LC66A-E/P", "PDIP-8");
        pkg("93LC66A-I/ST", "TSSOP-8");
        pkg("93LC66A-I/MC", "DFN-8 2x3mm");
        empty("93C46");
        empty("93LC46");
        empty("93LC96B");
    }

    @Test
    @DisplayName("Atmel AT24C and AT25, current ordering scheme")
    void atmelCurrent() {
        eeprom("AT24C01C", 1 * K, A012, 1.7, 5.5, 8);
        eeprom("AT24C02C", 2 * K, A012, 1.7, 5.5, 8);
        eeprom("AT24C04C", 4 * K, A12, 1.7, 5.5, 16);
        eeprom("AT24C08C", 8 * K, A2, 1.7, 5.5, 16);
        eeprom("AT24C16C", 16 * K, NONE, 1.7, 5.5, 16);
        eeprom("AT24C32D", 32 * K, A012, 1.7, 5.5, 32);
        eeprom("AT24C128C", 128 * K, A012, 1.7, 5.5, 64);
        eeprom("AT24C256C", 256 * K, A012, 1.7, 5.5, 64);
        eeprom("AT25010B", 1 * K, "SPI", 1.8, 5.5, 8);
        eeprom("AT25020B", 2 * K, "SPI", 1.8, 5.5, 8);
        eeprom("AT25040B", 4 * K, "SPI", 1.8, 5.5, 8);
        eeprom("AT25128B", 128 * K, "SPI", 1.8, 5.5, 64);
        eeprom("AT25256B", 256 * K, "SPI", 1.8, 5.5, 64);
        // Two supply options: unknown without the voltage letter
        eepromNoVolts("AT24C512C", 512 * K, A012, 128);
        eepromNoVolts("AT24CM01", 1024 * K, A12, 256);
        eepromNoVolts("AT24CM02", 2048 * K, A2, 256);
        assertEquals(1.7, d("AT24C512C-SSHM-T").minVolts().orElse(-1), 1e-9);
        assertEquals(3.6, d("AT24C512C-SSHM-T").maxVolts().orElse(-1), 1e-9);
        assertEquals(2.5, d("AT24C512C-SSHD-T").minVolts().orElse(-1), 1e-9);
        assertEquals(5.5, d("AT24C512C-SSHD-T").maxVolts().orElse(-1), 1e-9);
        assertEquals(1.7, d("AT24CM01-SSHM-T").minVolts().orElse(-1), 1e-9);
        assertEquals(5.5, d("AT24CM01-SSHM-T").maxVolts().orElse(-1), 1e-9);
        assertEquals(2.5, d("AT24CM01-XHD-B").minVolts().orElse(-1), 1e-9);
        assertEquals(2.5, d("AT24CM02-SSHD-T").minVolts().orElse(-1), 1e-9);
        assertEquals(1.7, d("AT24CM02-SSHM-B").minVolts().orElse(-1), 1e-9);
        pkg("AT24C256C-SSHL-T", "SOIC-8 3.90mm");
        pkg("AT24C256C-SSHL-B", "SOIC-8 3.90mm");
        pkg("AT24C512C-SHD-T", "SOIC-8 5.28mm");
        pkg("AT24C256C-XHL-T", "TSSOP-8");
        pkg("AT24C02C-PUM", "PDIP-8");
        pkg("AT24C02C-STUM-T", "SOT-23-5");
        pkg("AT24C256C-MAHL-E", "UDFN-8");
        pkg("AT24C16C-MEHM-T", "XDFN-8");
        pkg("AT24C256C-CUL-T", "VFBGA-8");
        pkg("AT24CM02-U1UM-T", null);
        empty("AT24C256C-SSHM-T");     // M is not a voltage letter of the AT24C256C
        empty("AT24C256C-XYZ");
        empty("AT24C256CN");
    }

    @Test
    @DisplayName("Atmel AT24C and AT25, earlier ordering scheme: supply range only from -2.7 / -1.8")
    void atmelEarlier() {
        eepromNoVolts("AT24C01A", 1 * K, A012, 8);
        eepromNoVolts("AT24C02", 2 * K, A012, 8);
        eepromNoVolts("AT24C04", 4 * K, A12, 16);
        eepromNoVolts("AT24C08A", 8 * K, A2, 16);
        eepromNoVolts("AT24C16A", 16 * K, NONE, 16);
        eepromNoVolts("AT24C32", 32 * K, A012, 32);
        eepromNoVolts("AT24C64", 64 * K, A012, 32);
        eepromNoVolts("AT24C128", 128 * K, A01, 64);
        eepromNoVolts("AT24C256", 256 * K, A01, 64);
        eepromNoVolts("AT24C512", 512 * K, A01, 128);
        eepromNoVolts("AT25128A", 128 * K, "SPI", 64);
        eepromNoVolts("AT25256A", 256 * K, "SPI", 64);
        eepromNoVolts("AT24C256-PU", 256 * K, A01, 64);
        eeprom("AT24C256B", 256 * K, A012, 1.8, 5.5, 64);
        eeprom("AT24C256BN-SH-T", 256 * K, A012, 1.8, 5.5, 64);
        eeprom("AT24C02-10PU-2.7", 2 * K, A012, 2.7, 5.5, 8);
        eeprom("AT24C02-10PU-1.8", 2 * K, A012, 1.8, 5.5, 8);
        eeprom("AT24C64N-10SI-2.7", 64 * K, A012, 2.7, 5.5, 32);
        eeprom("AT24C64N-10SI-1.8", 64 * K, A012, 1.8, 5.5, 32);
        eeprom("AT24C256N-10SU-2.7", 256 * K, A01, 2.7, 5.5, 64);
        eeprom("AT24C256N-10SU-1.8", 256 * K, A01, 1.8, 3.6, 64);
        eeprom("AT24C128-10PU-1.8", 128 * K, A01, 1.8, 3.6, 64);
        eeprom("AT24C512W-10SU-2.7", 512 * K, A01, 2.7, 5.5, 128);
        eeprom("AT24C512C1-10CU-1.8", 512 * K, A01, 1.8, 3.6, 128);
        eeprom("AT25256AN-10SU-2.7", 256 * K, "SPI", 2.7, 5.5, 64);
        eeprom("AT25128A-10PU-1.8", 128 * K, "SPI", 1.8, 5.5, 64);
        eeprom("AT24C01A-10SU-1.8", 1 * K, A012, 1.8, 5.5, 8);
        eeprom("AT24C04-10PU-2.7", 4 * K, A12, 2.7, 5.5, 16);
        eeprom("AT24C08A-10PU-2.7", 8 * K, A2, 2.7, 5.5, 16);
        eeprom("AT24C16A-10PU-2.7", 16 * K, NONE, 2.7, 5.5, 16);
        eeprom("AT24C32-10PI-1.8", 32 * K, A012, 1.8, 5.5, 32);
        empty("AT24C1024");
        empty("AT25080");
        empty("AT25256");
        empty("AT25DF321");
        empty("AT24C02X");
    }

    @Test
    @DisplayName("Winbond W25Q: density, supply, option and the per-device package letters")
    void winbond() {
        flash("W25Q16JV", 16 * M, 2.7, 3.6, null, null);
        flash("W25Q32JV", 32 * M, 2.7, 3.6, null, null);
        flash("W25Q64JV", 64 * M, 2.7, 3.6, null, null);
        flash("W25Q128JV", 128 * M, 2.7, 3.6, null, null);
        flash("W25Q128FV", 128 * M, 2.7, 3.6, null, null);
        flash("W25Q256JV", 256 * M, 2.7, 3.6, null, null);
        assertEquals(33554432L, d("W25Q32JV").bits().orElse(-1));

        flash("W25Q16JVSNIQ", 16 * M, 2.7, 3.6, "Winbond W25Q16JV option Q", "SOIC-8 150mil");
        flash("W25Q16JVSSIM", 16 * M, 2.7, 3.6, "Winbond W25Q16JV option M", "SOIC-8 208mil");
        pkg("W25Q16JVUXIQ", "USON-8 2x3mm");
        pkg("W25Q16JVUUIQ", "USON-8 4x3mm");
        pkg("W25Q16JVXGIQ", "XSON-8 4x4mm");
        pkg("W25Q16JVZPIQ", "WSON-8 6x5mm");
        pkg("W25Q16JVBYIQ", "WLCSP-8");

        flash("W25Q32JVSSIQ", 32 * M, 2.7, 3.6, "Winbond W25Q32JV option Q", "SOIC-8 208mil");
        flash("W25Q32JVSFJM", 32 * M, 2.7, 3.6, "Winbond W25Q32JV option M", "SOIC-16 300mil");
        pkg("W25Q32JVSNIQ", "SOIC-8 150mil");
        pkg("W25Q32JVSTIQ", "VSOP-8 208mil");
        pkg("W25Q32JVDAIQ", "PDIP-8 300mil");
        pkg("W25Q32JVZPIQ", "WSON-8 6x5mm");
        pkg("W25Q32JVZEIQ", "WSON-8 8x6mm");
        pkg("W25Q32JVXGIQ", "XSON-8 4x4mm");
        pkg("W25Q32JVTBIQ", "TFBGA-24 8x6mm 5x5");
        pkg("W25Q32JVTCIQ", "TFBGA-24 8x6mm 6x4");

        flash("W25Q64JVSSIQ", 64 * M, 2.7, 3.6, "Winbond W25Q64JV option Q", "SOIC-8 208mil");
        pkg("W25Q64JVSFIQ", "SOIC-16 300mil");
        pkg("W25Q64JVZPIQ", "WSON-8 6x5mm");
        pkg("W25Q64JVZEIQ", "WSON-8 8x6mm");
        pkg("W25Q64JVXGIQ", "XSON-8 4x4mm");
        pkg("W25Q64JVTBIQ", "TFBGA-24 8x6mm 5x5");
        pkg("W25Q64JVTCIQ", "TFBGA-24 8x6mm 6x4");
        pkg("W25Q64JVBYIQ", "WLCSP-12");

        flash("W25Q128JVSIQ", 128 * M, 2.7, 3.6, "Winbond W25Q128JV option Q", "SOIC-8 208mil");
        flash("W25Q128JVSIM", 128 * M, 2.7, 3.6, "Winbond W25Q128JV option M", "SOIC-8 208mil");
        flash("W25Q128JVFIN", 128 * M, 2.7, 3.6, "Winbond W25Q128JV option N", "SOIC-16 300mil");
        pkg("W25Q128JVPIQ", "WSON-8 6x5mm");
        pkg("W25Q128JVEJQ", "WSON-8 8x6mm");
        pkg("W25Q128JVBIQ", "TFBGA-24 8x6mm 5x5");
        pkg("W25Q128JVCIQ", "TFBGA-24 8x6mm 6x4");
        pkg("W25Q128JVYIQ", "WLCSP-24");

        flash("W25Q128FVSIG", 128 * M, 2.7, 3.6, "Winbond W25Q128FV option G", "SOIC-8 208mil");
        flash("W25Q128FVSIQ", 128 * M, 2.7, 3.6, "Winbond W25Q128FV option Q", "SOIC-8 208mil");
        flash("W25Q128FVFIF", 128 * M, 2.7, 3.6, "Winbond W25Q128FV option F", "SOIC-16 300mil");
        pkg("W25Q128FVTIG", "VSOP-8 208mil");
        pkg("W25Q128FVAIG", "PDIP-8 300mil");
        pkg("W25Q128FVPIG", "WSON-8 6x5mm");
        pkg("W25Q128FVEIG", "WSON-8 8x6mm");
        pkg("W25Q128FVBIG", "TFBGA-24 8x6mm 5x5");
        pkg("W25Q128FVCIG", "TFBGA-24 8x6mm 6x4");

        flash("W25Q256JVEIQ", 256 * M, 2.7, 3.6, "Winbond W25Q256JV option Q", "WSON-8 8x6mm");
        flash("W25Q256JVFIM", 256 * M, 2.7, 3.6, "Winbond W25Q256JV option M", "SOIC-16 300mil");
        pkg("W25Q256JVBIQ", "TFBGA-24 8x6mm 5x5");
        pkg("W25Q256JVCIQ", "TFBGA-24 8x6mm 6x4");

        empty("W25Q32JVS");
        empty("W25Q32JVSSIX");        // option not in the document
        empty("W25Q128FVSJQ");        // FV is listed for temperature I only
        empty("W25Q256JVEJQ");
        empty("W25Q32FW");
        empty("W25Q256JWEIQ");
        empty("W25Q128");
        empty("W25Q80DV");
        empty("W25X10CLSNIG");
    }

    @Test
    @DisplayName("Macronix MX25: density, supply, option, packages")
    void macronix() {
        flash("MX25L3233F", 32 * M, 2.65, 3.6, null, null);
        flash("MX25L6433F", 64 * M, 2.65, 3.6, null, null);
        flash("MX25L12833F", 128 * M, 2.7, 3.6, null, null);
        flash("MX25L12835F", 128 * M, 2.7, 3.6, null, null);
        flash("MX25U12835F", 128 * M, 1.65, 2.0, null, null);
        flash("MX25R6435F", 64 * M, 1.65, 3.6, null, null);

        flash("MX25L3233FM1I-08G", 32 * M, 2.65, 3.6, "Macronix MX25L3233F option G", "SOP-8 150mil");
        flash("MX25L3233FM2I-08Q", 32 * M, 2.65, 3.6, "Macronix MX25L3233F option Q", "SOP-8 200mil");
        pkg("MX25L3233FZBI-08G", "USON-8 4x3mm");
        pkg("MX25L3233FMI-08G", "SOP-16 300mil");
        pkg("MX25L3233FZNI-08G", "WSON-8 6x5mm");
        pkg("MX25L3233FZCI-08Q", "XSON-8 4x4mm");

        flash("MX25L6433FM2J-08G", 64 * M, 2.65, 3.6, "Macronix MX25L6433F option G", "SOP-8 200mil");
        flash("MX25L6433FMK-09Q", 64 * M, 2.65, 3.6, "Macronix MX25L6433F option Q", "SOP-16 300mil");
        pkg("MX25L6433FZNJ-08Q", "WSON-8 6x5mm");
        pkg("MX25L6433FZ2J-08G", "WSON-8 8x6mm");
        pkg("MX25L6433FXDJ-08Q", "TFBGA-24 6x8mm 5x5");

        flash("MX25L12833FM2I-10G", 128 * M, 2.7, 3.6, "Macronix MX25L12833F option G", "SOP-8 200mil");
        pkg("MX25L12833FMI-10G", "SOP-16 300mil");
        pkg("MX25L12833FZNI-10G", "WSON-8 6x5mm");
        pkg("MX25L12833FZ2I-10G", "WSON-8 8x6mm");

        flash("MX25L12835FMI-10G", 128 * M, 2.7, 3.6, "Macronix MX25L12835F option G", "SOP-16 300mil");
        pkg("MX25L12835FM2I-10G", "SOP-8 200mil");
        pkg("MX25L12835FZNI-10G", "WSON-8 6x5mm");
        pkg("MX25L12835FZ2I-10G", "WSON-8 8x6mm");

        flash("MX25U12835FMI-10G", 128 * M, 1.65, 2.0, "Macronix MX25U12835F option G", "SOP-16 300mil");
        flash("MX25U12835FZNI-08G", 128 * M, 1.65, 2.0, "Macronix MX25U12835F option G", "WSON-8 6x5mm");
        pkg("MX25U12835FZ2I-10G", "WSON-8 8x6mm");
        pkg("MX25U12835FBBI-10G", "WLCSP");
        pkg("MX25U12835FM2I-10G", "SOP-8 200mil");
        pkg("MX25U12835FXDI-10G", "BGA-24 5x5");

        flash("MX25R6435FM2IL0", 64 * M, 1.65, 3.6, "Macronix MX25R6435F option L0", "SOP-8 200mil");
        flash("MX25R6435FM2IH0", 64 * M, 1.65, 3.6, "Macronix MX25R6435F option H0", "SOP-8 200mil");
        flash("MX25R6435FZNIL1", 64 * M, 1.65, 3.6, "Macronix MX25R6435F option L1", "WSON-8 6x5mm");
        flash("MX25R6435FZAIH1", 64 * M, 1.65, 3.6, "Macronix MX25R6435F option H1", "USON-8 4x4mm");
        pkg("MX25R6435FZBIL0", "USON-8 4x3mm");
        pkg("MX25R6435FBDIL0", "WLCSP-22 0.52mm");
        pkg("MX25R6435FBFIL0", "WLCSP-22 0.395mm");

        empty("MX25L6433FMI-08G");    // the cited J/K grade datasheet does not list temperature I
        empty("MX25L12835FMI-08G");   // speed 08 is not listed for this device
        empty("MX25L12835FMI");
        empty("MX25L25635F");
        empty("MX25L128");
        empty("MX25R1635F");
        empty("MX66L51235F");
    }

    @Test
    @DisplayName("Other vendors, other memories, other parts and junk give nothing")
    void notDecoded() {
        for (String s : new String[]{"M24C256", "M95256", "CAT24C256", "SST25VF512", "S25FL128S", "IS25LP128",
                "IS25LP128F", "GD25Q64CSIG", "FM24V10-G", "AS6C4008-55PCN", "MT25QL512ABB8ESF-0SIT", "LM358",
                "256", "", "  ", "24", "W25Q"}) {
            empty(s);
        }
        assertTrue(MemoryPartNumberDecoder.decode(null).isEmpty());
    }
}
