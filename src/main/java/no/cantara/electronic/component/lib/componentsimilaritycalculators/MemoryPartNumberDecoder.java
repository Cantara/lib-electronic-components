package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads memory type, capacity, bus, supply range, write page size and package from a serial memory part number.
 *
 * <p>Only devices listed in the manufacturer documents cited next to each table are recognised, and only in the
 * ordering format those documents describe. For any other input every field is empty. Nothing is read from
 * digits alone: a device name that is not in a table gives no capacity, and an ordering suffix that does not
 * follow the documented scheme gives an empty result for the whole part number.</p>
 *
 * <p>Decoded families:</p>
 * <ul>
 *   <li>Microchip 24AA/24LC/24FC/24C I2C EEPROM, 25AA/25LC SPI EEPROM, 93AA/93LC/93C Microwire EEPROM</li>
 *   <li>Atmel (now Microchip) AT24C I2C EEPROM and AT25 SPI EEPROM, the devices of the cited datasheets</li>
 *   <li>Winbond W25Q16JV, W25Q32JV, W25Q64JV, W25Q128JV, W25Q128FV, W25Q256JV serial NOR flash</li>
 *   <li>Macronix MX25L3233F, MX25L6433F (J/K grade), MX25L12833F, MX25L12835F, MX25U12835F, MX25R6435F</li>
 * </ul>
 *
 * <p>Not decoded (every field empty): ISSI IS25, Winbond 1.8 V series (W25Q..JW/FW) and other densities, ST M24/M95,
 * onsemi CAT24, SST25, Spansion/Infineon S25FL, GigaDevice GD25, parallel memories, SRAM and DRAM.</p>
 */
public final class MemoryPartNumberDecoder {

    public static final String EEPROM = "EEPROM";
    public static final String NOR_FLASH = "NOR Flash";

    /**
     * Decoded fields. Each is empty when it could not be read.
     *
     * @param type        {@link #EEPROM} or {@link #NOR_FLASH}
     * @param bits        capacity in bits
     * @param bus         bus and what a board or driver must match on it: for I2C the address pins the device
     *                    decodes, for Microwire the word size and pinout
     * @param minVolts    lowest supply voltage
     * @param maxVolts    highest supply voltage
     * @param pageBytes   write page size of an EEPROM in bytes (1 when the device has no page write)
     * @param identity    for flash: the device series and factory option that software sees (device ID, QE default)
     * @param packageName package, normalised per family
     */
    public record Decoded(Optional<String> type, OptionalLong bits, Optional<String> bus,
                          OptionalDouble minVolts, OptionalDouble maxVolts, OptionalInt pageBytes,
                          Optional<String> identity, Optional<String> packageName) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), OptionalLong.empty(), Optional.empty(),
                OptionalDouble.empty(), OptionalDouble.empty(), OptionalInt.empty(), Optional.empty(),
                Optional.empty());

        /** True when nothing at all could be read: the part number is not in a decoded format. */
        public boolean isEmpty() {
            return type.isEmpty() && bits.isEmpty() && bus.isEmpty() && minVolts.isEmpty() && maxVolts.isEmpty()
                    && pageBytes.isEmpty() && identity.isEmpty() && packageName.isEmpty();
        }
    }

    private static final long KBIT = 1024L;
    private static final long MBIT = 1024L * 1024L;

    static final String I2C_A0_A1_A2 = "I2C, address pins A0 A1 A2";
    static final String I2C_A1_A2 = "I2C, address pins A1 A2";
    static final String I2C_A0_A1 = "I2C, address pins A0 A1";
    static final String I2C_A2 = "I2C, address pin A2";
    static final String I2C_NONE = "I2C, no address pins";
    static final String SPI = "SPI";

    /** An EEPROM device: capacity, bus, supply range (NaN when it is an ordering option), page size. */
    private record Eeprom(long bits, String bus, double minV, double maxV, int page) {
    }

    private static Eeprom e(long kbit, String bus, double minV, double maxV, int page) {
        return new Eeprom(kbit * KBIT, bus, minV, maxV, page);
    }

    // ------------------------------------------------------------------ Microchip 24xx (I2C)
    // Microchip DS21930B "24AAXX/24LCXX/24FCXX", Table 1-1 Device Selection Table (capacity, VCC range, page size,
    // functional address pins) and Product Identification System (T = tape and reel, I/E temperature, package):
    // https://ww1.microchip.com/downloads/en/DeviceDoc/21930B.pdf
    // 24xx1025: Microchip DS20001941L, Device Selection Table, "128-Byte Page Write Buffer", A2 must be tied to VCC:
    // https://ww1.microchip.com/downloads/en/DeviceDoc/20001941L.pdf
    // The 128-bit 24xx00 devices of Table 1-1 have no page write and are not decoded.
    private static final Map<String, Eeprom> MICROCHIP_24 = new HashMap<>();

    static {
        m24("24AA01", "24LC01B", 1, I2C_NONE, 8);
        m24("24AA014", "24LC014", 1, I2C_A0_A1_A2, 16);
        MICROCHIP_24.put("24C01C", e(1, I2C_A0_A1_A2, 4.5, 5.5, 16));
        m24("24AA02", "24LC02B", 2, I2C_NONE, 8);
        m24("24AA024", "24LC024", 2, I2C_A0_A1_A2, 16);
        m24("24AA025", "24LC025", 2, I2C_A0_A1_A2, 16);
        MICROCHIP_24.put("24C02C", e(2, I2C_A0_A1_A2, 4.5, 5.5, 16));
        m24("24AA04", "24LC04B", 4, I2C_NONE, 16);
        m24("24AA08", "24LC08B", 8, I2C_NONE, 16);
        m24("24AA16", "24LC16B", 16, I2C_NONE, 16);
        m24("24AA32A", "24LC32A", 32, I2C_A0_A1_A2, 32);
        m24("24AA64", "24LC64", 64, I2C_A0_A1_A2, 32);
        MICROCHIP_24.put("24FC64", e(64, I2C_A0_A1_A2, 1.7, 5.5, 32));
        m24("24AA128", "24LC128", 128, I2C_A0_A1_A2, 64);
        MICROCHIP_24.put("24FC128", e(128, I2C_A0_A1_A2, 1.7, 5.5, 64));
        m24("24AA256", "24LC256", 256, I2C_A0_A1_A2, 64);
        MICROCHIP_24.put("24FC256", e(256, I2C_A0_A1_A2, 1.7, 5.5, 64));
        m24("24AA512", "24LC512", 512, I2C_A0_A1_A2, 128);
        MICROCHIP_24.put("24FC512", e(512, I2C_A0_A1_A2, 1.7, 5.5, 128));
        m24("24AA1025", "24LC1025", 1024, I2C_A0_A1, 128);
        MICROCHIP_24.put("24FC1025", e(1024, I2C_A0_A1, 1.8, 5.5, 128));
    }

    /** 24AA = 1.7 V to 5.5 V, 24LC = 2.5 V to 5.5 V (DS21930B Table 1-1, DS20001941L). */
    private static void m24(String aa, String lc, long kbit, String bus, int page) {
        MICROCHIP_24.put(aa, e(kbit, bus, 1.7, 5.5, page));
        MICROCHIP_24.put(lc, e(kbit, bus, 2.5, 5.5, page));
    }

    // DS21930B Product Identification System and Table 1-1 note 5
    private static final Map<String, String> MICROCHIP_24_PACKAGES = Map.of(
            "P", "PDIP-8", "SN", "SOIC-8 3.90mm", "SM", "SOIC-8 5.28mm", "ST", "TSSOP-8", "MS", "MSOP-8",
            "OT", "SOT-23-5", "MC", "DFN-8 2x3mm", "MF", "DFN-8 5x6mm", "ST14", "TSSOP-14");

    private static final Pattern MICROCHIP_24_FORMAT =
            Pattern.compile("^(24(?:AA|LC|FC|C)\\d{2,4}[ABC]?)(T)?(?:-([IE])/([A-Z0-9]{1,5}))?$");

    // ------------------------------------------------------------------ Microchip 25xx (SPI)
    // Microchip DS22040A "25AAXXXX/25LCXXXX", Device Selection Table (density, VCC range, page size) and Product
    // Identification System (AA = 1.8 V to 5.5 V, LC = 2.5 V to 5.5 V, density codes, packages):
    // https://ww1.microchip.com/downloads/en/DeviceDoc/22040A.pdf
    private static final Map<String, long[]> MICROCHIP_25 = Map.ofEntries(   // density code -> {Kbit, page bytes}
            Map.entry("010A", new long[]{1, 16}), Map.entry("020A", new long[]{2, 16}),
            Map.entry("040A", new long[]{4, 16}), Map.entry("080A", new long[]{8, 16}),
            Map.entry("080B", new long[]{8, 32}), Map.entry("160A", new long[]{16, 16}),
            Map.entry("160B", new long[]{16, 32}), Map.entry("320A", new long[]{32, 32}),
            Map.entry("640A", new long[]{64, 32}), Map.entry("128", new long[]{128, 64}),
            Map.entry("256", new long[]{256, 64}), Map.entry("512", new long[]{512, 128}),
            Map.entry("1024", new long[]{1024, 256}));

    private static final Map<String, String> MICROCHIP_25_PACKAGES = Map.of(
            "P", "PDIP-8", "SN", "SOIC-8 3.90mm", "SM", "SOIC-8 5.28mm", "ST", "TSSOP-8", "MS", "MSOP-8",
            "MC", "DFN-8 2x3mm", "MF", "DFN-8 5x6mm");

    private static final Pattern MICROCHIP_25_FORMAT =
            Pattern.compile("^25(AA|LC)(\\d{3,4}[AB]?)(T)?(?:-([IE])/([A-Z0-9]{1,5}))?$");

    // ------------------------------------------------------------------ Microchip 93xx (Microwire)
    // Microchip DS21929D "93XX46X/56X/66X/76X/86X", Table 1-1 Device Selection Table and Product Identification
    // System (AA = 1.8 V to 5.5 V, LC = 2.5 V to 5.5 V, C = 4.5 V to 5.5 V; 46/56/66/76/86 = 1/2/4/8/16 Kbit;
    // A = x8, B = x16, C = selectable by ORG pin; X = alternate pinout, die rotated 90 degrees):
    // https://ww1.microchip.com/downloads/en/DeviceDoc/21929D.pdf
    private static final Map<String, Long> MICROCHIP_93_KBIT = Map.of("46", 1L, "56", 2L, "66", 4L, "76", 8L, "86", 16L);
    private static final Map<String, double[]> MICROCHIP_93_VOLTS = Map.of(
            "AA", new double[]{1.8, 5.5}, "LC", new double[]{2.5, 5.5}, "C", new double[]{4.5, 5.5});
    private static final Map<String, String> MICROCHIP_93_WORDS = Map.of(
            "A", "8-bit words", "B", "16-bit words", "C", "word size selected by ORG pin");
    private static final Map<String, String> MICROCHIP_93_PACKAGES = Map.of(
            "P", "PDIP-8", "SN", "SOIC-8 3.90mm", "ST", "TSSOP-8", "MS", "MSOP-8", "MC", "DFN-8 2x3mm",
            "OT", "SOT-23-6", "CH", "SOT-23-6");

    private static final Pattern MICROCHIP_93_FORMAT =
            Pattern.compile("^93(AA|LC|C)(46|56|66|76|86)([ABC])(X)?(T)?(?:-([IE])/([A-Z0-9]{1,5}))?$");

    // ------------------------------------------------------------------ Atmel AT24C / AT25, current ordering scheme
    // "Ordering Code Detail" of each datasheet: device, "-", package option, device grade (H or U), operating
    // voltage letter, optional "-" and shipping carrier (B bulk, T/E tape and reel). The voltage letter means a
    // different range per device, so it is looked up per device. Address pins from "Pin Descriptions", page size
    // from the feature list.
    //   AT24C01C/02C  Atmel-8700: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8700-SEEPROM-AT24C01C-02C-Datasheet.pdf
    //   AT24C04C/08C  Atmel-8787: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8787-SEEPROM-AT24C04C-08C-Datasheet.pdf
    //   AT24C16C      Atmel-8719: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8719-SEEPROM-AT24C16C-Datasheet.pdf
    //   AT24C32D      Atmel-8866: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8866-SEEPROM-AT24C32D-Datasheet.pdf
    //   AT24C128C     Atmel-8734: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8734-SEEPROM-AT24C128C-Datasheet.pdf
    //   AT24C256C     Atmel-8568: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8568-SEEPROM-AT24C256C-Datasheet.pdf
    //   AT24C512C     Atmel-8720: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8720-SEEPROM-AT24C512C-Datasheet.pdf
    //   AT24CM01      Atmel-8812: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8812-SEEPROM-AT24CM01-Datasheet.pdf
    //   AT24CM02      Atmel-8828: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8828-SEEPROM-AT24CM02-Datasheet.pdf
    //   AT25010B/020B/040B Atmel-8707: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8707-SEEPROM-AT25010B-020B-040B-Datasheet.pdf
    //   AT25128B/256B Atmel-8698: https://ww1.microchip.com/downloads/en/DeviceDoc/Atmel-8698-SEEPROM-AT25128B-256B-Datasheet.pdf
    private record AtmelDevice(long bits, String bus, int page, Map<String, double[]> volts) {
    }

    private static final double[] V17_55 = {1.7, 5.5};
    private static final double[] V17_36 = {1.7, 3.6};
    private static final double[] V18_55 = {1.8, 5.5};
    private static final double[] V18_36 = {1.8, 3.6};
    private static final double[] V25_55 = {2.5, 5.5};
    private static final double[] V27_55 = {2.7, 5.5};

    private static final Map<String, AtmelDevice> ATMEL = Map.ofEntries(
            Map.entry("AT24C01C", new AtmelDevice(1 * KBIT, I2C_A0_A1_A2, 8, Map.of("M", V17_55))),
            Map.entry("AT24C02C", new AtmelDevice(2 * KBIT, I2C_A0_A1_A2, 8, Map.of("M", V17_55))),
            Map.entry("AT24C04C", new AtmelDevice(4 * KBIT, I2C_A1_A2, 16, Map.of("M", V17_55))),
            Map.entry("AT24C08C", new AtmelDevice(8 * KBIT, I2C_A2, 16, Map.of("M", V17_55))),
            Map.entry("AT24C16C", new AtmelDevice(16 * KBIT, I2C_NONE, 16, Map.of("M", V17_55))),
            Map.entry("AT24C32D", new AtmelDevice(32 * KBIT, I2C_A0_A1_A2, 32, Map.of("M", V17_55))),
            Map.entry("AT24C128C", new AtmelDevice(128 * KBIT, I2C_A0_A1_A2, 64, Map.of("M", V17_55))),
            Map.entry("AT24C256C", new AtmelDevice(256 * KBIT, I2C_A0_A1_A2, 64, Map.of("L", V17_55))),
            Map.entry("AT24C512C", new AtmelDevice(512 * KBIT, I2C_A0_A1_A2, 128,
                    Map.of("M", V17_36, "D", V25_55))),
            Map.entry("AT24CM01", new AtmelDevice(1024 * KBIT, I2C_A1_A2, 256, Map.of("M", V17_55, "D", V25_55))),
            Map.entry("AT24CM02", new AtmelDevice(2048 * KBIT, I2C_A2, 256, Map.of("M", V17_55, "D", V25_55))),
            Map.entry("AT25010B", new AtmelDevice(1 * KBIT, SPI, 8, Map.of("M", V18_55))),
            Map.entry("AT25020B", new AtmelDevice(2 * KBIT, SPI, 8, Map.of("M", V18_55))),
            Map.entry("AT25040B", new AtmelDevice(4 * KBIT, SPI, 8, Map.of("M", V18_55))),
            Map.entry("AT25128B", new AtmelDevice(128 * KBIT, SPI, 64, Map.of("L", V18_55))),
            Map.entry("AT25256B", new AtmelDevice(256 * KBIT, SPI, 64, Map.of("L", V18_55))));

    // Package option of the Ordering Code Detail. SS = JEDEC SOIC (3.90 mm body), S = EIAJ SOIC (5.28 mm body).
    private static final Map<String, String> ATMEL_PACKAGES = Map.of(
            "SS", "SOIC-8 3.90mm", "S", "SOIC-8 5.28mm", "X", "TSSOP-8", "P", "PDIP-8", "ST", "SOT-23-5",
            "MA", "UDFN-8", "ME", "XDFN-8", "C", "VFBGA-8");

    private static final Pattern ATMEL_FORMAT = Pattern.compile(
            "^(AT24C(?:01C|02C|04C|08C|16C|32D|128C|256C|512C|M01|M02)|AT25(?:010B|020B|040B|128B|256B))"
                    + "(?:-(SS|ST|S|X|MA|ME|P|C|U[12]?)([HU])([LMD])(?:-([BTE]))?)?$");

    // ------------------------------------------------------------------ Atmel AT24C / AT25, earlier ordering scheme
    // Ordering codes such as AT24C256N-10SU-2.7: the supply range is the trailing "-2.7" or "-1.8" and means a
    // different range per datasheet (feature list). Without it the supply range is unknown. The package of these
    // codes is not decoded.
    //   AT24C01A/02/04/08A/16A  doc0180: https://ww1.microchip.com/downloads/en/DeviceDoc/doc0180.pdf
    //   AT24C32/64              doc0336: https://ww1.microchip.com/downloads/en/DeviceDoc/doc0336.pdf
    //   AT24C128/256            doc0670: https://ww1.microchip.com/downloads/en/DeviceDoc/doc0670.pdf
    //   AT24C256B               doc5279: https://ww1.microchip.com/downloads/en/DeviceDoc/doc5279.pdf (1.8 V to 5.5 V only)
    //   AT24C512                doc1116: https://ww1.microchip.com/downloads/en/DeviceDoc/doc1116.pdf
    //   AT25128A/256A           doc3368: https://ww1.microchip.com/downloads/en/DeviceDoc/doc3368.pdf
    private static final Map<String, AtmelDevice> ATMEL_EARLIER = Map.ofEntries(
            Map.entry("AT24C01A", new AtmelDevice(1 * KBIT, I2C_A0_A1_A2, 8, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C02", new AtmelDevice(2 * KBIT, I2C_A0_A1_A2, 8, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C04", new AtmelDevice(4 * KBIT, I2C_A1_A2, 16, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C08A", new AtmelDevice(8 * KBIT, I2C_A2, 16, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C16A", new AtmelDevice(16 * KBIT, I2C_NONE, 16, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C32", new AtmelDevice(32 * KBIT, I2C_A0_A1_A2, 32, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C64", new AtmelDevice(64 * KBIT, I2C_A0_A1_A2, 32, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT24C128", new AtmelDevice(128 * KBIT, I2C_A0_A1, 64, Map.of("2.7", V27_55, "1.8", V18_36))),
            Map.entry("AT24C256", new AtmelDevice(256 * KBIT, I2C_A0_A1, 64, Map.of("2.7", V27_55, "1.8", V18_36))),
            Map.entry("AT24C256B", new AtmelDevice(256 * KBIT, I2C_A0_A1_A2, 64, Map.of("", V18_55))),
            Map.entry("AT24C512", new AtmelDevice(512 * KBIT, I2C_A0_A1, 128, Map.of("2.7", V27_55, "1.8", V18_36))),
            Map.entry("AT25128A", new AtmelDevice(128 * KBIT, SPI, 64, Map.of("2.7", V27_55, "1.8", V18_55))),
            Map.entry("AT25256A", new AtmelDevice(256 * KBIT, SPI, 64, Map.of("2.7", V27_55, "1.8", V18_55))));

    private static final Pattern ATMEL_EARLIER_FORMAT = Pattern.compile(
            "^(AT24C(?:01A|02|04|08A|16A|32|64|128|256B|256|512)|AT25(?:128A|256A))"
                    + "(?:N|W|C1|[UY]\\d)?(?:-[0-9A-Z.]+)*?(?:-(2\\.7|1\\.8))?$");

    // ------------------------------------------------------------------ Winbond W25Q
    // Chapter "Ordering Information" of each datasheet: W 25Q <density and generation> V <package> <temperature>
    // <option>. V = 2.7 V to 3.6 V. The package letters differ per device. Options: Q = QE fixed at 1, M = QE 0 and a
    // new device ID, N (128JV) = QE 1 with 75 % drive; for the FV generation G, Q and F. The option decides what
    // software reads from the device, so it is part of the identity.
    //   W25Q16JV  Rev H: https://www.winbond.com/resource-files/w25q16jv%20spi%20revh%2004082019%20plus.pdf
    //   W25Q32JV  Rev G: https://www.winbond.com/resource-files/w25q32jv%20revg%2003272018%20plus.pdf
    //   W25Q64JV  Rev J: https://www.winbond.com/resource-files/w25q64jv%20revj%2003272018%20plus.pdf
    //   W25Q128JV Rev I: https://www.winbond.com/resource-files/W25Q128JV%20RevI%2008232021%20Plus.pdf
    //   W25Q128FV Rev M: https://www.winbond.com/resource-files/w25q128fv%20rev.m%2005132016%20kms.pdf
    //   W25Q256JV Rev G: https://www.winbond.com/resource-files/w25q256jv%20spi%20revg%2008032017.pdf
    private record Flash(long bits, double minV, double maxV, Map<String, String> packages, String temperatures,
                         String options) {
    }

    private static final Map<String, Flash> WINBOND = Map.of(
            "16J", new Flash(16 * MBIT, 2.7, 3.6, Map.of("SN", "SOIC-8 150mil", "SS", "SOIC-8 208mil",
                    "UX", "USON-8 2x3mm", "UU", "USON-8 4x3mm", "XG", "XSON-8 4x4mm", "ZP", "WSON-8 6x5mm",
                    "BY", "WLCSP-8"), "IJ", "QM"),
            "32J", new Flash(32 * MBIT, 2.7, 3.6, Map.of("SN", "SOIC-8 150mil", "SS", "SOIC-8 208mil",
                    "ST", "VSOP-8 208mil", "SF", "SOIC-16 300mil", "DA", "PDIP-8 300mil", "ZP", "WSON-8 6x5mm",
                    "ZE", "WSON-8 8x6mm", "XG", "XSON-8 4x4mm", "TB", "TFBGA-24 8x6mm 5x5",
                    "TC", "TFBGA-24 8x6mm 6x4"), "IJ", "QM"),
            "64J", new Flash(64 * MBIT, 2.7, 3.6, Map.of("SS", "SOIC-8 208mil", "SF", "SOIC-16 300mil",
                    "ZP", "WSON-8 6x5mm", "ZE", "WSON-8 8x6mm", "XG", "XSON-8 4x4mm", "TB", "TFBGA-24 8x6mm 5x5",
                    "TC", "TFBGA-24 8x6mm 6x4", "BY", "WLCSP-12"), "IJ", "QM"),
            "128J", new Flash(128 * MBIT, 2.7, 3.6, Map.of("S", "SOIC-8 208mil", "F", "SOIC-16 300mil",
                    "P", "WSON-8 6x5mm", "E", "WSON-8 8x6mm", "B", "TFBGA-24 8x6mm 5x5", "C", "TFBGA-24 8x6mm 6x4",
                    "Y", "WLCSP-24"), "IJ", "QMN"),
            "128F", new Flash(128 * MBIT, 2.7, 3.6, Map.of("S", "SOIC-8 208mil", "T", "VSOP-8 208mil",
                    "A", "PDIP-8 300mil", "F", "SOIC-16 300mil", "P", "WSON-8 6x5mm", "E", "WSON-8 8x6mm",
                    "B", "TFBGA-24 8x6mm 5x5", "C", "TFBGA-24 8x6mm 6x4"), "I", "GQF"),
            "256J", new Flash(256 * MBIT, 2.7, 3.6, Map.of("F", "SOIC-16 300mil", "E", "WSON-8 8x6mm",
                    "B", "TFBGA-24 8x6mm 5x5", "C", "TFBGA-24 8x6mm 6x4"), "I", "QM"));

    private static final Pattern WINBOND_FORMAT =
            Pattern.compile("^W25Q(16J|32J|64J|128J|128F|256J)V(?:([A-Z]{1,2})([A-Z])([A-Z]))?$");

    // ------------------------------------------------------------------ Macronix MX25
    // "Part Name Description" and "Ordering Information" of each datasheet: MX 25 <type> <density and mode>
    // <package> <temperature> - <speed> <option>; MX25R: <package> <temperature> <mode L/H> <option 0/1>.
    // Supply range from the feature list.
    //   MX25L3233F  PM2113 Rev 1.7: https://www.macronix.com/Lists/Datasheet/Attachments/8933/MX25L3233F,%203V,%2032Mb,%20v1.7.pdf
    //   MX25R6435F  PM2138 Rev 1.6: https://www.macronix.com/Lists/Datasheet/Attachments/8868/MX25R6435F,%20Wide%20Range,%2064Mb,%20v1.6.pdf
    //   MX25L6433F (J/K grade) PM2399 Rev 1.3, MX25L12833F PM2517 Rev 1.1, MX25L12835F PM1795 Rev 1.7,
    //   MX25U12835F PM1728 Rev 1.9: datasheets on https://www.macronix.com (product pages of each device)
    private static final Map<String, Flash> MACRONIX = Map.of(
            "MX25L3233F", new Flash(32 * MBIT, 2.65, 3.6, Map.of("M1", "SOP-8 150mil", "M2", "SOP-8 200mil",
                    "ZB", "USON-8 4x3mm", "M", "SOP-16 300mil", "ZN", "WSON-8 6x5mm", "ZC", "XSON-8 4x4mm"),
                    "I", "08G,08Q"),
            "MX25L6433F", new Flash(64 * MBIT, 2.65, 3.6, Map.of("M", "SOP-16 300mil", "M2", "SOP-8 200mil",
                    "ZN", "WSON-8 6x5mm", "Z2", "WSON-8 8x6mm", "XD", "TFBGA-24 6x8mm 5x5"),
                    "JK", "08G,08Q,09G,09Q"),
            "MX25L12833F", new Flash(128 * MBIT, 2.7, 3.6, Map.of("M2", "SOP-8 200mil", "M", "SOP-16 300mil",
                    "ZN", "WSON-8 6x5mm", "Z2", "WSON-8 8x6mm"), "I", "10G"),
            "MX25L12835F", new Flash(128 * MBIT, 2.7, 3.6, Map.of("M2", "SOP-8 200mil", "M", "SOP-16 300mil",
                    "ZN", "WSON-8 6x5mm", "Z2", "WSON-8 8x6mm"), "I", "10G"),
            "MX25U12835F", new Flash(128 * MBIT, 1.65, 2.0, Map.of("M", "SOP-16 300mil", "ZN", "WSON-8 6x5mm",
                    "Z2", "WSON-8 8x6mm", "BB", "WLCSP", "M2", "SOP-8 200mil", "XD", "BGA-24 5x5"),
                    "I", "10G,08G"),
            "MX25R6435F", new Flash(64 * MBIT, 1.65, 3.6, Map.of("M2", "SOP-8 200mil", "ZN", "WSON-8 6x5mm",
                    "ZA", "USON-8 4x4mm", "ZB", "USON-8 4x3mm", "BD", "WLCSP-22 0.52mm", "BF", "WLCSP-22 0.395mm"),
                    "I", "L0,L1,H0,H1"));

    private static final Pattern MACRONIX_FORMAT = Pattern.compile(
            "^(MX25L3233F|MX25L6433F|MX25L12833F|MX25L12835F|MX25U12835F|MX25R6435F)"
                    + "(?:([A-Z][A-Z0-9]?)([IJK])(?:-(\\d{2}[A-Z])|([LH][01])))?$");

    private MemoryPartNumberDecoder() {
    }

    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(java.util.Locale.ROOT);

        Matcher m = MICROCHIP_24_FORMAT.matcher(s);
        if (m.matches()) {
            Eeprom d = MICROCHIP_24.get(m.group(1));
            return d == null ? Decoded.EMPTY
                    : eeprom(d.bits(), d.bus(), d.minV(), d.maxV(), d.page(), pkg(MICROCHIP_24_PACKAGES, m.group(4)));
        }
        m = MICROCHIP_25_FORMAT.matcher(s);
        if (m.matches()) {
            long[] d = MICROCHIP_25.get(m.group(2));
            boolean aa = "AA".equals(m.group(1));
            return d == null ? Decoded.EMPTY
                    : eeprom(d[0] * KBIT, SPI, aa ? 1.8 : 2.5, 5.5, (int) d[1], pkg(MICROCHIP_25_PACKAGES, m.group(5)));
        }
        m = MICROCHIP_93_FORMAT.matcher(s);
        if (m.matches()) {
            double[] v = MICROCHIP_93_VOLTS.get(m.group(1));
            String bus = "Microwire, " + MICROCHIP_93_WORDS.get(m.group(3))
                    + (m.group(4) != null ? ", rotated pinout" : "");
            // Microwire EEPROMs write one word at a time: page size 1
            return eeprom(MICROCHIP_93_KBIT.get(m.group(2)) * KBIT, bus, v[0], v[1], 1,
                    pkg(MICROCHIP_93_PACKAGES, m.group(7)));
        }
        m = ATMEL_FORMAT.matcher(s);
        if (m.matches()) {
            AtmelDevice d = ATMEL.get(m.group(1));
            double[] v;
            if (m.group(4) != null) {
                v = d.volts().get(m.group(4));
                if (v == null) {
                    return Decoded.EMPTY;   // a voltage letter the datasheet does not list for this device
                }
            } else {
                // No ordering suffix: known only when the device has a single supply option
                v = d.volts().size() == 1 ? d.volts().values().iterator().next() : null;
            }
            return eeprom(d.bits(), d.bus(), v == null ? Double.NaN : v[0], v == null ? Double.NaN : v[1], d.page(),
                    pkg(ATMEL_PACKAGES, m.group(2)));
        }
        m = ATMEL_EARLIER_FORMAT.matcher(s);
        if (m.matches()) {
            AtmelDevice d = ATMEL_EARLIER.get(m.group(1));
            double[] v = d.volts().get(d.volts().containsKey("") ? "" : String.valueOf(m.group(2)));
            return eeprom(d.bits(), d.bus(), v == null ? Double.NaN : v[0], v == null ? Double.NaN : v[1], d.page(),
                    Optional.empty());
        }
        m = WINBOND_FORMAT.matcher(s);
        if (m.matches()) {
            Flash d = WINBOND.get(m.group(1));
            if (m.group(2) == null) {
                return flash(d, Optional.empty(), Optional.empty());
            }
            if (d.temperatures().indexOf(m.group(3).charAt(0)) < 0 || d.options().indexOf(m.group(4).charAt(0)) < 0) {
                return Decoded.EMPTY;
            }
            return flash(d, Optional.of("Winbond W25Q" + m.group(1) + "V option " + m.group(4)),
                    pkg(d.packages(), m.group(2)));
        }
        m = MACRONIX_FORMAT.matcher(s);
        if (m.matches()) {
            Flash d = MACRONIX.get(m.group(1));
            if (m.group(2) == null) {
                return flash(d, Optional.empty(), Optional.empty());
            }
            String option = m.group(4) != null ? m.group(4) : m.group(5);
            if (d.temperatures().indexOf(m.group(3).charAt(0)) < 0
                    || !java.util.List.of(d.options().split(",")).contains(option)) {
                return Decoded.EMPTY;
            }
            // The two speed digits are a clock rating, not what software sees: only the option letter counts
            String visible = m.group(4) != null ? option.substring(2) : option;
            return flash(d, Optional.of("Macronix " + m.group(1) + " option " + visible),
                    pkg(d.packages(), m.group(2)));
        }
        return Decoded.EMPTY;
    }

    private static Optional<String> pkg(Map<String, String> table, String code) {
        return code == null ? Optional.empty() : Optional.ofNullable(table.get(code));
    }

    private static OptionalDouble volts(double v) {
        return Double.isNaN(v) ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    private static Decoded eeprom(long bits, String bus, double minV, double maxV, int page, Optional<String> pkg) {
        return new Decoded(Optional.of(EEPROM), OptionalLong.of(bits), Optional.of(bus), volts(minV), volts(maxV),
                OptionalInt.of(page), Optional.empty(), pkg);
    }

    private static Decoded flash(Flash d, Optional<String> identity, Optional<String> pkg) {
        return new Decoded(Optional.of(NOR_FLASH), OptionalLong.of(d.bits()), Optional.of(SPI),
                OptionalDouble.of(d.minV()), OptionalDouble.of(d.maxV()), OptionalInt.empty(), identity, pkg);
    }
}
