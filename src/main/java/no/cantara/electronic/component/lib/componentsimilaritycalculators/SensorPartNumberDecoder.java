package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Measured quantity, interface, package, accuracy class, supply range and full-scale range of a sensor part number,
 * read only from the manufacturers' documents listed below. A part number that is not an entry (or a documented key)
 * of those documents decodes to {@link Decoded#EMPTY}: unknown, never a guess and never a default.
 *
 * <p>Each family is one regular expression that accepts exactly the orderable names of the document's ordering
 * table, with the code letters taken from that table. A code the table does not list (for example an LM35 package
 * letter in a grade the table does not offer) is not decoded. Reel and lead-free codes the table lists
 * ({@code /NOPB}, {@code X} in {@code LM75BIMX}, {@code R}/{@code T} in {@code TMP117...}, {@code -RL}) do not change the
 * decoded device; codes that change the part (lead form {@code /LFT1}, supply test condition {@code -3}/{@code -5},
 * the {@code M} and {@code N} accuracy grades of the TMP117) are kept in {@link Decoded#variant()} or in the
 * accuracy class.</p>
 *
 * <p>Documents read:</p>
 * <ul>
 *   <li>TI LM35 (SNIS159H): orderable table and electrical characteristics of LM35, LM35A, LM35C, LM35CA, LM35D.
 *       https://www.ti.com/lit/ds/symlink/lm35.pdf</li>
 *   <li>Maxim/Analog Devices DS18B20 ordering information (DS18B20, U, Z; "+", "T&amp;R", "-SL").
 *       https://cdn-shop.adafruit.com/datasheets/DS18B20.pdf</li>
 *   <li>TI TMP117 (orderable table, accuracy by grade TMP117 / M / N).
 *       https://www.ti.com/lit/ds/symlink/tmp117.pdf</li>
 *   <li>TI LM75B (SNIS153D) orderable table, supply conditions -3 (3.3 V) and -5 (5 V).
 *       https://www.ti.com/lit/ds/symlink/lm75b.pdf</li>
 *   <li>Bosch BME280 (BST-BME280-DS002), BMP280 (BST-BMP280-DS001-26), BMP180 (BST-BMP180-DS000-09).
 *       https://www.bosch-sensortec.com/media/boschsensortec/downloads/datasheets/bst-bme280-ds002.pdf,
 *       .../bst-bmp280-ds001.pdf, https://cdn-shop.adafruit.com/datasheets/BST-BMP180-DS000-09.pdf</li>
 *   <li>Sensirion SHT3x-DIS, Table 23 "SHT3x-DIS ordering options" (Datasheet version 7).
 *       https://sensirion.com/media/documents/213E6A3B/63A5A569/Datasheet_SHT3x_DIS.pdf</li>
 *   <li>Analog Devices ADXL345 ordering guide (Rev. 0, via
 *       https://www.sparkfun.com/datasheets/Sensors/Accelerometer/ADXL345.pdf).</li>
 *   <li>ST LIS3DH, Table 1 device summary (order code LIS3DHTR).
 *       https://www.st.com/resource/en/datasheet/lis3dh.pdf</li>
 *   <li>Allegro ACS712 selection guide (ACS712ELCTR-05B-T, -20A-T, -30A-T).
 *       https://www.sparkfun.com/datasheets/BreakoutBoards/0712.pdf</li>
 *   <li>Analog Devices TMP35/TMP36/TMP37 (Rev. F), Ordering Guide: TMP36 is an Analog Devices part (not TI), grades F
 *       and G, SOIC_N / SOT-23 / TO-92, the Z RoHS and REEL codes listed there. Read from a mirror of the
 *       manufacturer's PDF because analog.com does not answer.
 *       https://cdn.sparkfun.com/datasheets/Sensors/Temp/TMP35_36_37.pdf (original: analog.com TMP35_36_37.pdf)</li>
 *   <li>InvenSense/TDK MPU-6000/MPU-6050 Product Specification PS-MPU-6000A-00 Rev. 3.4 (section 4.3 "Primary
 *       differences between MPU-6000 and MPU-6050": VDD, VLOGIC, serial interfaces). The document has no ordering table:
 *       only the device names "MPU-6000" and "MPU-6050" are decoded, not package or reel suffixes, and not the
 *       spelling without a hyphen. Read from a mirror because invensense.tdk.com answers 503.
 *       https://components101.com/sites/default/files/component_datasheet/MPU6050-DataSheet.pdf</li>
 * </ul>
 * <p>Not decoded: every other sensor.</p>
 */
public final class SensorPartNumberDecoder {

    /** What the part measures, as the document names it. */
    public enum Measurand {
        TEMPERATURE, PRESSURE_TEMPERATURE, HUMIDITY_PRESSURE_TEMPERATURE, HUMIDITY_TEMPERATURE,
        ACCELERATION_3_AXIS, GYRO_ACCELERATION_6_AXIS, CURRENT
    }

    /** Digital or analog output interface. */
    public enum Interface { ANALOG, ONE_WIRE, I2C, I2C_SPI }

    /**
     * Decoded fields. {@code accuracy} is the document's maximum (or typical, see {@code accuracyBasis}) error, smaller
     * is better, in the unit of the measurand (deg C, %RH). {@code range} is a full-scale range such as "+-20 A".
     */
    public record Decoded(Optional<String> device, Optional<String> vendor, Optional<Measurand> measurand,
                          Optional<Interface> iface, Optional<String> packageName, OptionalDouble accuracy,
                          Optional<String> accuracyClass, OptionalDouble supplyMinV, OptionalDouble supplyMaxV,
                          OptionalDouble tempMinC, OptionalDouble tempMaxC, Optional<String> range,
                          String variant) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), OptionalDouble.empty(), Optional.empty(), OptionalDouble.empty(),
                OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty(), "");

        /** True when the part number is not in a listed document. */
        public boolean isEmpty() {
            return device.isEmpty();
        }
    }

    private SensorPartNumberDecoder() {
    }

    private static Decoded d(String vendor, String device, Measurand m, Interface i, String pkg, double accuracy,
                             String accuracyClass, double vMin, double vMax, double tMin, double tMax, String range,
                             String variant) {
        return new Decoded(Optional.of(device), Optional.of(vendor), Optional.of(m), Optional.of(i),
                Optional.ofNullable(pkg), Double.isNaN(accuracy) ? OptionalDouble.empty() : OptionalDouble.of(accuracy),
                Optional.ofNullable(accuracyClass), OptionalDouble.of(vMin), OptionalDouble.of(vMax),
                Double.isNaN(tMin) ? OptionalDouble.empty() : OptionalDouble.of(tMin),
                Double.isNaN(tMax) ? OptionalDouble.empty() : OptionalDouble.of(tMax),
                Optional.ofNullable(range), variant);
    }

    private static final double NA = Double.NaN;

    // LM35 (SNIS159H): grade, package letter(s). The orderable table lists exactly these combinations.
    private static final Pattern LM35 = Pattern.compile("^LM35(CA|A|C|D)?(H|Z|T|MX)(?:/(NOPB|LFT1|LFT4))?$");
    // DS18B20 ordering information: "-SL" straight leads on TO-92 reels, "+" lead-free, "T&R" tape and reel.
    private static final Pattern DS18B20 =
            Pattern.compile("^DS18B20(U|Z)?(?:(\\+)|(/T&R)|(\\+T&R)|(-SL/T&R)|(-SL\\+T&R))?$");
    // TMP117 orderable table: grade letter (none, M, N), AI, package DRV or YBG, reel code R or T (+ G4 on DRV).
    private static final Pattern TMP117 = Pattern.compile("^TMP117([MN])?AI(DRV|YBG)(RG4|R|T)$");
    // LM75B orderable table: IM (SOIC-8) or IMM (VSSOP-8), optional X reel, -3 or -5, optional /NOPB.
    private static final Pattern LM75B = Pattern.compile("^LM75BI(MM|M)(X)?-(3|5)(?:/NOPB)?$");
    private static final Pattern SHT3X = Pattern.compile("^SHT3([015])-DIS-B(2\\.5KS|10KS)?$");
    private static final Pattern ADXL345 = Pattern.compile("^ADXL345BCCZ(-RL7|-RL)?$");
    // TMP35/36/37 Ordering Guide rows of the TMP36: F grade SOIC_N, G grade SOT-23 / SOIC_N / TO-92; Z = RoHS.
    private static final Pattern TMP36 = Pattern.compile("^TMP36(?:FSZ?(?:-REEL)?|GRTZ?-REEL7"
            + "|GSZ?(?:-REEL7|-REEL)?|GT9Z?)$");
    private static final Pattern ACS712 = Pattern.compile("^ACS712ELCTR-(05B|20A|30A)-T$");

    /** Decodes a part number; {@link Decoded#EMPTY} when no listed document has it. */
    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String p = mpn.trim().toUpperCase(java.util.Locale.ROOT);
        if (p.isEmpty()) {
            return Decoded.EMPTY;
        }
        Matcher m;
        if ((m = LM35.matcher(p)).matches()) {
            return lm35(m);
        }
        if ((m = DS18B20.matcher(p)).matches()) {
            return ds18b20(m);
        }
        if ((m = TMP117.matcher(p)).matches()) {
            return tmp117(m);
        }
        if ((m = LM75B.matcher(p)).matches()) {
            // supply 3 V to 5.5 V (features list); +-2 deg C over -25 to 100 (accuracy table); the -3 / -5 code is the
            // supply the limits are specified at (3.3 V or 5 V), the device range is the same.
            return d("Texas Instruments", "LM75B", Measurand.TEMPERATURE, Interface.I2C,
                    m.group(1).equals("MM") ? "VSSOP-8" : "SOIC-8", 2.0, "LM75B", 3.0, 5.5, -55, 125, null,
                    "-" + m.group(3));
        }
        if ((m = TMP36.matcher(p)).matches()) {
            // maximum error at 25 deg C: F +-2, G +-3 (Ordering Guide); -40 to +125 deg C; supply 2.7 to 5.5 V; analog
            // 10 mV per deg C; SOIC_N (R-8), SOT-23 (RJ-5), TO-92 (T-3)
            String body = p.substring(5);
            boolean f = body.startsWith("F");
            String pkg = body.startsWith("GRT") ? "SOT-23" : body.contains("T9") ? "TO-92" : "SOIC_N";
            return d("Analog Devices", "TMP36", Measurand.TEMPERATURE, Interface.ANALOG, pkg, f ? 2.0 : 3.0,
                    "TMP36" + (f ? "F" : "G"), 2.7, 5.5, -40, 125, null, "");
        }
        if (p.equals("MPU-6050")) {
            return d("InvenSense", "MPU-6050", Measurand.GYRO_ACCELERATION_6_AXIS, Interface.I2C, "QFN-24 4x4x0.9",
                    NA, null, 2.375, 3.46, -40, 85, "gyro +-250/500/1000/2000 dps, accel +-2/4/8/16 g", "");
        }
        if (p.equals("MPU-6000")) {
            return d("InvenSense", "MPU-6000", Measurand.GYRO_ACCELERATION_6_AXIS, Interface.I2C_SPI,
                    "QFN-24 4x4x0.9", NA, null, 2.375, 3.46, -40, 85,
                    "gyro +-250/500/1000/2000 dps, accel +-2/4/8/16 g", "");
        }
        if (p.equals("BME280")) {
            return d("Bosch Sensortec", "BME280", Measurand.HUMIDITY_PRESSURE_TEMPERATURE, Interface.I2C_SPI,
                    "LGA-8 2.5x2.5", NA, null, 1.71, 3.6, -40, 85, null, "");
        }
        if (p.equals("BMP280")) {
            return d("Bosch Sensortec", "BMP280", Measurand.PRESSURE_TEMPERATURE, Interface.I2C_SPI,
                    "LGA-8 2.0x2.5", NA, null, 1.71, 3.6, -40, 85, null, "");
        }
        if (p.equals("BMP180")) {
            return d("Bosch Sensortec", "BMP180", Measurand.PRESSURE_TEMPERATURE, Interface.I2C,
                    "LGA 3.6x3.8", NA, null, 1.8, 3.6, -40, 85, null, "");
        }
        if ((m = SHT3X.matcher(p)).matches()) {
            // typical RH accuracy 2 / 2 / 1.5 %RH (SHT30 / SHT31 / SHT35, Table 1); DFN-8 2.5 x 2.5; 2.15 to 5.5 V
            String x = m.group(1);
            double rh = x.equals("5") ? 1.5 : 2.0;
            return d("Sensirion", "SHT3x-DIS", Measurand.HUMIDITY_TEMPERATURE, Interface.I2C, "DFN-8 2.5x2.5", rh,
                    "SHT3" + x, 2.15, 5.5, -40, 125, null, "B");
        }
        if (ADXL345.matcher(p).matches()) {
            return d("Analog Devices", "ADXL345", Measurand.ACCELERATION_3_AXIS, Interface.I2C_SPI,
                    "LGA-14 CC-14-1", NA, null, 2.0, 3.6, -40, 85, "+-2/4/8/16 g", "BCCZ");
        }
        if (p.equals("LIS3DHTR") || p.equals("LIS3DH")) {
            return d("STMicroelectronics", "LIS3DH", Measurand.ACCELERATION_3_AXIS, Interface.I2C_SPI, "LGA-16",
                    NA, null, 1.71, 3.6, -40, 85, "+-2/4/8/16 g", "");
        }
        if ((m = ACS712.matcher(p)).matches()) {
            String code = m.group(1);
            String range = code.equals("05B") ? "+-5 A" : code.equals("20A") ? "+-20 A" : "+-30 A";
            return d("Allegro", "ACS712", Measurand.CURRENT, Interface.ANALOG, "SOIC-8", NA, null, 4.5, 5.5,
                    -40, 85, range, "ELC");
        }
        return Decoded.EMPTY;
    }

    private static Decoded lm35(Matcher m) {
        String grade = m.group(1) == null ? "" : m.group(1);
        String pkgCode = m.group(2);
        String suffix = m.group(3);
        // Combinations of the orderable table: LM35H, LM35AH, LM35CH, LM35CAH, LM35DH (TO-46), LM35CAZ, LM35CZ,
        // LM35DZ (TO-92), LM35DT (TO-220), LM35DMX (SOIC-8). Suffixes: /NOPB on all listed rows, /LFT1 on CZ and DZ,
        // /LFT4 on CAZ and DZ. Anything else is not in the table.
        String key = grade + pkgCode;
        String pkg;
        switch (key) {
            case "H", "AH", "CH", "CAH", "DH" -> pkg = "TO-46";
            case "CAZ", "CZ", "DZ" -> pkg = "TO-92";
            case "DT" -> pkg = "TO-220";
            case "DMX" -> pkg = "SOIC-8";
            default -> {
                return Decoded.EMPTY;
            }
        }
        if (suffix != null && !suffix.equals("NOPB")) {
            boolean ok = (suffix.equals("LFT1") && (key.equals("CZ") || key.equals("DZ")))
                    || (suffix.equals("LFT4") && (key.equals("CAZ") || key.equals("DZ")));
            if (!ok) {
                return Decoded.EMPTY;
            }
        }
        // Accuracy at 25 deg C, tested limit: A, CA +-0.5; plain and C +-1; D +-1.5. Range: LM35 and A -55 to 150,
        // C and CA -40 to 110, D 0 to 100. Supply 4 V to 30 V. Analog output, 10 mV per deg C.
        double acc;
        double tMin;
        double tMax;
        switch (grade) {
            case "A" -> { acc = 0.5; tMin = -55; tMax = 150; }
            case "CA" -> { acc = 0.5; tMin = -40; tMax = 110; }
            case "C" -> { acc = 1.0; tMin = -40; tMax = 110; }
            case "D" -> { acc = 1.5; tMin = 0; tMax = 100; }
            default -> { acc = 1.0; tMin = -55; tMax = 150; }
        }
        String variant = suffix != null && suffix.startsWith("LFT") ? suffix : "";
        return d("Texas Instruments", "LM35", Measurand.TEMPERATURE, Interface.ANALOG, pkg, acc,
                null, 4.0, 30.0, tMin, tMax, null, variant);
    }

    private static Decoded ds18b20(Matcher m) {
        String pkgLetter = m.group(1);
        boolean reel = m.group(3) != null || m.group(4) != null || m.group(5) != null || m.group(6) != null;
        boolean straightReel = m.group(5) != null || m.group(6) != null;
        String pkg = pkgLetter == null ? "TO-92" : pkgLetter.equals("U") ? "uSOP-8" : "SO-8";
        if (pkgLetter != null && straightReel) {
            return Decoded.EMPTY; // "-SL" is only listed for the TO-92
        }
        // "TO-92 packages in tape and reel can be ordered with straight or formed leads. Choose SL for straight leads.
        // Bulk TO-92 orders are straight leads only."
        String variant = "";
        if (pkgLetter == null) {
            variant = (reel && !straightReel) ? "formed leads" : "straight leads";
        }
        return d("Maxim Integrated", "DS18B20", Measurand.TEMPERATURE, Interface.ONE_WIRE, pkg, 0.5, "DS18B20", 3.0,
                5.5, -55, 125, null, variant);
    }

    private static Decoded tmp117(Matcher m) {
        String grade = m.group(1) == null ? "" : m.group(1);
        String pkg = m.group(2);
        String reel = m.group(3);
        // Orderable table: DRV with R and RG4, YBG with R and T (grades none, M, N all present).
        if (pkg.equals("DRV") && reel.equals("T")) {
            return Decoded.EMPTY;
        }
        if (pkg.equals("YBG") && reel.equals("RG4")) {
            return Decoded.EMPTY;
        }
        // Accuracy table: TMP117 +-0.1 deg C (-20 to 50), M +-0.15 (0 to 70), N +-0.25 (-55 to 125).
        double acc = grade.isEmpty() ? 0.1 : grade.equals("M") ? 0.15 : 0.25;
        // The orderable addendum of the same document gives the operating temperature per grade: 0 to 85 C for the
        // M grade (accuracy specified only over 0 to 70 and 0 to 85 C), -55 to 150 C for the plain and N rows.
        // Accuracy figures of different spans are not comparable, so the M grade must not pass as a replacement
        // for a part specified over the wider range (the directional temperature rule rejects it).
        double tMin = grade.equals("M") ? 0 : -55;
        double tMax = grade.equals("M") ? 85 : 150;
        return d("Texas Instruments", "TMP117", Measurand.TEMPERATURE, Interface.I2C,
                pkg.equals("DRV") ? "WSON-6" : "DSBGA-6", acc, "TMP117" + grade, 1.8, 5.5, tMin, tMax, null, "");
    }
}
