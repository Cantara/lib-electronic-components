package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Colour family, package, viewing angle, luminous-intensity and forward-voltage codes of an LED part number, read
 * only from the manufacturers' datasheets listed below. Any part number that is not an entry (or a documented key) of
 * those documents decodes to {@link Decoded#EMPTY}: unknown, never a guess and never a default.
 *
 * <p>Most LED part numbers do not carry the specs in letters a manufacturer documents (Kingbright {@code SGC},
 * Broadcom {@code HSMG}), so those families are tables keyed by the exact part number, one row per part the
 * datasheet lists. Where a document defines a key (Broadcom HLMP part numbering system, Cree C503B order code table,
 * Osram type designation) the key is parsed and every code is checked against the document's table.</p>
 *
 * <p>Intensity is the guaranteed minimum luminous intensity in mcd (the lower limit of the minimum bin, or the
 * minimum of the parts table) and, when the document gives one, the upper limit of the maximum bin. Viewing angle
 * is the full angle 2&theta;1/2 in degrees (a document that gives &plusmn;65&deg; is stored as 130). The colour class
 * is the document's own colour word ({@code Hyper Red} is RED, {@code Yellow green} is YELLOW_GREEN, Osram
 * {@code P} pure green is PURE_GREEN); the dominant wavelength is the document's typical value (the middle of a
 * range when only a range is given).</p>
 */
public final class LEDPartNumberDecoder {

    /** Colour words of the documents. */
    public enum ColourClass { RED, RED_ORANGE, ORANGE, AMBER, YELLOW, YELLOW_GREEN, GREEN, PURE_GREEN, BLUE, ROYAL_BLUE, WHITE }

    /**
     * Decoded fields. A part is either an entry of a document (device present) or empty. Optional fields are empty
     * when the document does not state that code for the part.
     */
    public record Decoded(Optional<String> device, Optional<ColourClass> colour, OptionalDouble dominantNm,
                          Optional<String> packageName, OptionalDouble viewingAngleDeg, OptionalDouble minIvMcd,
                          OptionalDouble maxIvMcd, Optional<String> forwardVoltageGroup, Optional<String> variant,
                          Optional<String> vendor, OptionalDouble cctK, OptionalDouble criMin) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), OptionalDouble.empty(),
                Optional.empty(), OptionalDouble.empty(), OptionalDouble.empty(), OptionalDouble.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());

        /** A part without a stated correlated colour temperature or colour rendering minimum. */
        public Decoded(Optional<String> device, Optional<ColourClass> colour, OptionalDouble dominantNm,
                       Optional<String> packageName, OptionalDouble viewingAngleDeg, OptionalDouble minIvMcd,
                       OptionalDouble maxIvMcd, Optional<String> forwardVoltageGroup, Optional<String> variant,
                       Optional<String> vendor) {
            this(device, colour, dominantNm, packageName, viewingAngleDeg, minIvMcd, maxIvMcd, forwardVoltageGroup,
                    variant, vendor, OptionalDouble.empty(), OptionalDouble.empty());
        }

        /** True when the part number is not in a listed document. */
        public boolean isEmpty() {
            return device.isEmpty();
        }
    }

    private static final Map<String, Decoded> TABLE = new HashMap<>();

    private static OptionalDouble od(double v) {
        return Double.isNaN(v) ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    private static Optional<String> os(String s) {
        return Optional.ofNullable(s);
    }

    private static void put(String vendor, String device, ColourClass colour, double nm, String pkg, double angle,
                            double minIv, double maxIv, String vf, String variant) {
        Decoded d = new Decoded(Optional.of(device), Optional.of(colour), od(nm), Optional.of(pkg), od(angle),
                od(minIv), od(maxIv), os(vf), os(variant), Optional.of(vendor));
        if (TABLE.put(device, d) != null) {
            throw new IllegalStateException("duplicate LED entry " + device);
        }
    }

    private static final double NA = Double.NaN;

    static {
        // ---- Kingbright (selection guide + electrical/optical table of each datasheet) --------------------------
        // One document per part, https://www.kingbrightusa.com/images/catalog/SPEC/<part with / written as ->.pdf
        // Columns: emitting colour (material), dominant wavelength typ (nm), size from the title / features line,
        // viewing angle 2theta1/2. The documents print no bin code in the part number, so no intensity is decoded.
        String k = "Kingbright";
        String s1608 = "1.6x0.8x0.75 SMD", s2012 = "2.0x1.25x0.75 SMD", s3216 = "3.2x1.6x0.75 SMD",
                d3216 = "3.2x1.6x1.8 SMD", t134 = "T-1 3/4 (5 mm)", t1 = "T-1 (3 mm)";
        put(k, "APT1608CGCK", ColourClass.GREEN, 570, s1608, 120, NA, NA, null, "AlGaInP");
        put(k, "APT1608QBC/D", ColourClass.BLUE, 465, s1608, 130, NA, NA, null, "InGaN");
        put(k, "APT1608SECK", ColourClass.ORANGE, 605, s1608, 120, NA, NA, null, null);
        put(k, "APT1608SGC", ColourClass.GREEN, 568, s1608, 150, NA, NA, null, "GaP");
        put(k, "APT2012QBC/D", ColourClass.BLUE, 465, s2012, 140, NA, NA, null, "InGaN");
        put(k, "APT2012SECK", ColourClass.ORANGE, 605, s2012, 140, NA, NA, null, null);
        put(k, "APT2012SGC", ColourClass.GREEN, 568, s2012, 160, NA, NA, null, "GaP");
        put(k, "APT2012SURCK", ColourClass.RED, 630, s2012, 140, NA, NA, null, "AlGaInP");
        put(k, "APT2012SYCK", ColourClass.YELLOW, 590, s2012, 140, NA, NA, null, null);
        put(k, "APT2012YC", ColourClass.YELLOW, 588, s2012, 160, NA, NA, null, "GaAsP/GaP");
        put(k, "APT3216SGC", ColourClass.GREEN, 568, s3216, 160, NA, NA, null, "GaP");
        put(k, "APTD3216CGCK", ColourClass.GREEN, 570, d3216, 40, NA, NA, null, "AlGaInP");
        put(k, "APTD3216SURCK", ColourClass.RED, 630, d3216, 40, NA, NA, null, "AlGaInP");
        put(k, "APTD3216ZGCK", ColourClass.GREEN, 525, d3216, 30, NA, NA, null, "InGaN");
        put(k, "WP710A10ID", ColourClass.RED, 617, t1, 50, NA, NA, null, "Red Diffused");
        put(k, "WP710A10SGD", ColourClass.GREEN, 568, t1, 50, NA, NA, null, "Green Diffused");
        put(k, "WP7113EC", ColourClass.RED, 617, t134, 20, NA, NA, null, "Water Clear");
        put(k, "WP7113ID", ColourClass.RED, 617, t134, 30, NA, NA, null, "Red Diffused");
        put(k, "WP7113QBC/D", ColourClass.BLUE, 465, t134, 20, NA, NA, null, "Water Clear");
        put(k, "WP7113SEC/J3", ColourClass.RED, 625, t134, 20, NA, NA, null, "Water Clear");
        put(k, "WP7113SRD/D", ColourClass.RED, 640, t134, 30, NA, NA, null, "Red Diffused");
        put(k, "WP7113YD", ColourClass.YELLOW, 588, t134, 30, NA, NA, null, "Yellow Diffused");

        // ---- Broadcom HSMx-Cxxx ChipLEDs: Device Selection Guide, Optical Characteristics ------------------------
        // https://docs.broadcom.com/doc/AV02-0551EN : colour letter G green, S red, D orange, Y yellow (AlInGaP),
        // H red (AlGaAs); package code C110 ... C265 with the size the description gives; Iv min, dominant and
        // viewing angle per colour and package group. The document prints Iv bins (A..Y) but no ordering key, so
        // only the plain device is decoded.
        record Hsm(String letter, ColourClass colour, double nm, double minIv, String material, String[] codes) { }
        List<Hsm> hsm = List.of(
                new Hsm("G", ColourClass.GREEN, 572, 4.5, "AlInGaP",
                        new String[]{"C110", "C120", "C150", "C170", "C177", "C190", "C191", "C197", "C265"}),
                new Hsm("S", ColourClass.RED, 626, 2.8, "AlInGaP",
                        new String[]{"C110", "C120", "C150", "C170", "C177", "C190", "C191", "C197"}),
                new Hsm("D", ColourClass.ORANGE, 604, 2.8, "AlInGaP",
                        new String[]{"C110", "C120", "C150", "C170", "C177", "C190", "C191", "C197"}),
                new Hsm("Y", ColourClass.YELLOW, 586, 2.8, "AlInGaP",
                        new String[]{"C110", "C150", "C170", "C177", "C190", "C191", "C197"}),
                new Hsm("H", ColourClass.RED, 639, 7.2, "AlGaAs",
                        new String[]{"C110", "C120", "C150", "C170", "C190", "C191", "C265"}));
        Map<String, String> hsmPackage = Map.of(
                "C110", "3.2x1.0x1.5 right-angle", "C120", "1.6x0.6x1.0 right-angle", "C150", "3.2x1.6 SMD",
                "C170", "2.0x1.25x0.8 SMD", "C177", "2.0x1.25x0.4 SMD", "C190", "1.6x0.8x0.8 SMD",
                "C191", "1.6x0.8x0.6 SMD", "C197", "1.6x0.8x0.4 SMD", "C265", "3.4x1.25x1.1 reverse-mount");
        for (Hsm h : hsm) {
            for (String code : h.codes()) {
                double angle = switch (code) {
                    case "C110", "C177", "C197" -> 130;
                    case "C120" -> 155;
                    default -> 170;
                };
                // HSMH-C177 and C197 do not exist; HSMH-C110 is 130, C120 155, the rest 170: same table rows.
                put("Broadcom", "HSM" + h.letter() + "-" + code, h.colour(), h.nm(), hsmPackage.get(code), angle,
                        h.minIv(), NA, null, h.material());
            }
        }

        // ---- Vishay VLMx1300 ChipLED 0603: parts table ---------------------------------------------------------
        // https://cdn.sparkfun.com/assets/f/2/f/b/5/VLMO1300_datasheet.pdf (mirror of the Vishay document 82437)
        String v = "Vishay";
        String vp = "1.6x0.8x0.8 ChipLED";
        put(v, "VLMS1300-GS08", ColourClass.RED, 631, vp, 130, 18, NA, null, null);
        put(v, "VLMO1300-GS08", ColourClass.ORANGE, 605, vp, 130, 45, NA, null, null);
        put(v, "VLMY1300-GS08", ColourClass.YELLOW, 590.75, vp, 130, 28, 180, null, null);
        put(v, "VLMY1301-GS08", ColourClass.YELLOW, 590.75, vp, 130, 71, 180, null, null);
        put(v, "VLMG1300-GS08", ColourClass.YELLOW_GREEN, 571, vp, 130, 18, NA, null, null);
        put(v, "VLMTG1300-GS08", ColourClass.GREEN, 525, vp, 130, 71, 450, null, null);
        put(v, "VLMB1300-GS08", ColourClass.BLUE, 470, vp, 130, 28, 180, null, null);
        // VLMB1310 differs from VLMB1300 by a reverse voltage of 0.6 to 1.2 V at 10 mA instead of IR at 5 V.
        put(v, "VLMB1310-GS08", ColourClass.BLUE, 470, vp, 130, 28, 180, null, "reverse voltage 0.6-1.2 V at 10 mA");

        // ---- Vishay TLCR5800 / TLCY5800: parts table -----------------------------------------------------------
        // https://www.farnell.com/datasheets/2049435.pdf (Vishay document 83178, Rev. 2.1). The parts table lists
        // TLCR5800-AS21 with the same values as TLCR5800; the document does not explain AS21.
        String tp = "5 mm untinted non-diffused";
        put(v, "TLCR5800", ColourClass.RED, 616, tp, 8, 7500, NA, null, null);
        put(v, "TLCR5800-AS21", ColourClass.RED, 616, tp, 8, 7500, NA, null, null);
        put(v, "TLCY5800", ColourClass.YELLOW, 590, tp, 8, 5750, NA, null, null);

        // ---- Rohm SML-D12 ---------------------------------------------------------------------------------------
        // https://www.farnell.com/datasheets/2943876.pdf (Rohm data sheet, Rev.008): Y3W yellow 578-584 nm (typ.
        // 581), Iv min 16 mcd; FW green 563-566 nm (typ. 564.5), Iv min 14 mcd; 1608 (1.6x0.8, t=0.55 mm).
        put("Rohm", "SML-D12Y3W", ColourClass.YELLOW, 581, "1.6x0.8x0.55", NA, 16, NA, null, null);
        put("Rohm", "SML-D12FW", ColourClass.GREEN, 564.5, "1.6x0.8x0.55", NA, 14, NA, null, null);

        // ---- Everlight 17-21SYGC/S530-E2/TR8 ----------------------------------------------------------------------
        // https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/559/17-21SYGC%2CS530-E2%2CTR8.pdf (DSE-0008955
        // Rev.2): AlGaInP, brilliant yellow green, water clear; Iv min 17 mcd at 20 mA; 2theta1/2 140; dominant 573 nm.
        put("Everlight", "17-21SYGC/S530-E2/TR8", ColourClass.YELLOW_GREEN, 573, "17-21 SMD", 140, 17, NA, null,
                "AlGaInP, water clear");

        // ---- Everlight 19-217/BHC-ZL1M2RY/3T --------------------------------------------------------------------
        // https://en.everlight.com/wp-content/plugins/ItemRelationship/product_files/pdf/19-217-BHC-ZL1M2RY-3T.pdf
        // Blue InGaN, 2theta1/2 120, intensity bins L1 (11.5) to M2 (28.5 mcd), wavelength group Z (465-475 nm),
        // forward-voltage group R (bins 9 to 11, 2.5 to 3.1 V).
        put("Everlight", "19-217/BHC-ZL1M2RY/3T", ColourClass.BLUE, 470, "19-217 SMD", 120, 11.5, 28.5,
                "R (2.5-3.1 V)", null);
    }

    // ---- Cree C503B order code table ---------------------------------------------------------------------------
    // https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/4176/C503B-RxS_RxN_AxS_AxN_2011.pdf
    // Row: <kit number without "C503B-" and without its last digit>|colour R/A|2theta1/2|Iv min|Iv max|standoff S/N
    // The last digit of the kit number is the package column: 1 Bulk, 2 Ammo (every base is listed with both, and
    // the two rows agree in colour, angle, intensity, wavelength bins and standoff).
    private static final String[] C503B_BASES = {
            "AAN-CY0B025|A|15|5860|23500|N",
            "AAN-CY0Z034|A|15|5860|12000|N",
            "AAN-CZ0A034|A|15|8200|16800|N",
            "AAS-CY0B025|A|15|5860|23500|Y",
            "AAS-CY0Z034|A|15|5860|12000|Y",
            "AAS-CZ0A034|A|15|8200|16800|Y",
            "ABN-CW0X034|A|23|3000|5860|N",
            "ABN-CW0Z025|A|23|3000|12000|N",
            "ABN-CX0Y034|A|23|4180|8200|N",
            "ABS-CW0X034|A|23|3000|5860|Y",
            "ABS-CW0Z025|A|23|3000|12000|Y",
            "ABS-CX0Y034|A|23|4180|8200|Y",
            "ACN-CX0Y025|A|30|4180|8200|N",
            "ACN-CX0Y034|A|30|4180|8200|N",
            "ACN-CX0Z025|A|30|4180|12000|N",
            "ACN-CX0Z034|A|30|4180|12000|N",
            "ACN-CY0Z025|A|30|5860|12000|N",
            "ACN-CY0Z034|A|30|5860|12000|N",
            "ACS-CX0Y025|A|30|4180|8200|Y",
            "ACS-CX0Y034|A|30|4180|8200|Y",
            "ACS-CX0Z025|A|30|4180|12000|Y",
            "ACS-CX0Z034|A|30|4180|12000|Y",
            "ACS-CY0Z025|A|30|5860|12000|Y",
            "ACS-CY0Z034|A|30|5860|12000|Y",
            "RAN-CY0B0AA|R|15|5860|23500|N",
            "RAN-CY0Z0AA|R|15|5860|12000|N",
            "RAN-CZ0A0AA|R|15|8200|16800|N",
            "RAS-CY0B0AA|R|15|5860|23500|Y",
            "RAS-CY0Z0AA|R|15|5860|12000|Y",
            "RAS-CZ0A0AA|R|15|8200|16800|Y",
            "RBN-CW0X0AA|R|23|3000|5860|N",
            "RBN-CW0Z0AA|R|23|3000|12000|N",
            "RBN-CX0Y0AA|R|23|4180|8200|N",
            "RBS-CW0X0AA|R|23|3000|5860|Y",
            "RBS-CW0Z0AA|R|23|3000|12000|Y",
            "RBS-CX0Y0AA|R|23|4180|8200|Y",
            "RCN-CW0X0AA|R|30|3000|5860|N",
            "RCN-CW0Z0AA|R|30|3000|12000|N",
            "RCN-CX0Y0AA|R|30|4180|8200|N",
            "RCS-CW0X0AA|R|30|3000|5860|Y",
            "RCS-CW0Z0AA|R|30|3000|12000|Y",
            "RCS-CX0Y0AA|R|30|4180|8200|Y"
    };

    /** Regex alternation of the C503B kit numbers the table lists with both a bulk (1) and an ammo (2) row. */
    static final String C503B_PACKAGED_BASES;

    private static final Map<String, Decoded> C503B = new HashMap<>();

    static {
        StringBuilder alt = new StringBuilder();
        for (String row : C503B_BASES) {
            String[] f = row.split("\\|");
            boolean red = f[1].equals("R");
            String standoff = f[5].equals("Y") ? "with standoff" : "without standoff";
            // The amber kits differ in their dominant-wavelength bins (the table lists A2 584 nm .. A5 596 nm for
            // kit 025 and A3 587 nm .. A4 593 nm for kit 034 with the same angle and intensity), so the three
            // digits of the wavelength kit are kept in the variant and must agree; the red kits all end in 0AA.
            Optional<String> kit = red ? Optional.empty()
                    : Optional.of("wavelength bin kit " + f[0].substring(f[0].length() - 3));
            Decoded d = new Decoded(Optional.of("C503B-" + f[0]), Optional.of(red ? ColourClass.RED : ColourClass.AMBER),
                    OptionalDouble.of(red ? 624 : 591), Optional.of("5 mm round " + standoff),
                    OptionalDouble.of(Double.parseDouble(f[2])), OptionalDouble.of(Double.parseDouble(f[3])),
                    OptionalDouble.of(Double.parseDouble(f[4])), Optional.empty(), kit,
                    Optional.of("Cree"));
            C503B.put("C503B-" + f[0], d);
            if (alt.length() > 0) {
                alt.append('|');
            }
            alt.append("C503B-").append(f[0]);
        }
        C503B_PACKAGED_BASES = alt.toString();
    }

    // ---- Broadcom HLMP-4700 / 1700 family: Part Numbering System ------------------------------------------------
    // https://users.ece.utexas.edu/~valvano/mspm0/HLMP-4700.pdf (Broadcom/Avago data sheet, mirror)
    // HLMP-X7YY-ABCDE : X package (4 = T-1 3/4, 1 = T-1), YY colour (00 red, 19 yellow, 40 or 90 green),
    // A min Iv bin, B max Iv bin (0 = open), C colour bin (0 all, B = bins 2 and 3 only), DE mechanical option.
    private static final Pattern HLMP = Pattern.compile(
            "^HLMP-(4700|4719|4740|1700|1719|1790)(?:-([A-Z])([A-Z0-9])([0B])([A-Z0-9]{2})?)?$");

    // Intensity bin lower and upper limits (mcd) from the "Intensity Bin Limits" tables.
    private static final String RED_BINS = "B 0.9 1.5|C 1.5 2.4|D 2.4 3.8|E 3.8 6.1|F 6.1 9.7|G 9.7 15.5|H 15.5 24.8"
            + "|I 24.8 39.6|J 39.6 63.4|K 63.4 101.5|L 101.5 162.4|M 162.4 234.6|N 234.6 340.0|O 340.0 540.0"
            + "|P 540.0 850.0|Q 850.0 1200.0|R 1200.0 1700.0|S 1700.0 2400.0|T 2400.0 3400.0|U 3400.0 4900.0"
            + "|V 4900.0 7100.0|W 7100.0 10200.0|X 10200.0 14800.0|Y 14800.0 21400.0|Z 21400.0 30900.0";
    private static final String YELLOW_BINS = "A 1.0 1.6|B 1.6 2.5|C 2.5 4.0|D 4.0 6.5|E 6.5 10.3|F 10.3 16.6"
            + "|G 16.6 26.5|H 26.5 42.3|I 42.3 67.7|J 67.7 108.2|K 108.2 173.2|L 173.2 250.0|M 250.0 360.0"
            + "|N 360.0 510.0|O 510.0 800.0|P 800.0 1250.0|Q 1250.0 1800.0|R 1800.0 2900.0|S 2900.0 4700.0"
            + "|T 4700.0 7200.0|U 7200.0 11700.0|V 11700.0 18000.0|W 18000.0 27000.0";
    private static final String GREEN_BINS = "A 1.1 1.8|B 1.8 2.9|C 2.9 4.7|D 4.7 7.6|E 7.6 12.0|F 12.0 19.1"
            + "|G 19.1 30.7|H 30.7 49.1|I 49.1 78.5|J 78.5 125.7|K 125.7 201.1|L 201.1 289.0|M 289.0 417.0"
            + "|N 417.0 680.0|O 680.0 1100.0|P 1100.0 1800.0|Q 1800.0 2700.0|R 2700.0 4300.0|S 4300.0 6800.0"
            + "|T 6800.0 10800.0|U 10800.0 16000.0|V 16000.0 25000.0|W 25000.0 40000.0";

    // Selection Guide rows of the same document that print a maximum: 4740-AB000 3.2 and 1719-ABB00 2.8 (the other
    // two, 4700-CD0FH 4.2 and 1790-AB0FH 3.2, carry the FH option, which is not decoded).
    private static final Map<String, Double> GUIDE_MAX = Map.of("HLMP-4740-AB000", 3.2, "HLMP-1719-ABB00", 2.8);

    private static double[] bin(String table, String letter) {
        for (String row : table.split("\\|")) {
            String[] f = row.split(" ");
            if (f[0].equals(letter)) {
                return new double[]{Double.parseDouble(f[1]), Double.parseDouble(f[2])};
            }
        }
        return null;
    }

    private static Decoded decodeHlmp(String mpn) {
        Matcher m = HLMP.matcher(mpn);
        if (!m.matches()) {
            return Decoded.EMPTY;
        }
        String dev = m.group(1);
        boolean t134 = dev.startsWith("4");
        ColourClass colour;
        double nm;
        String table;
        double guideMin;
        String guideBin;
        switch (dev.substring(2)) {
            case "00" -> { colour = ColourClass.RED; nm = 626; table = RED_BINS; guideMin = t134 ? 1.5 : 0.8;
                guideBin = t134 ? "C" : "B"; }
            case "19" -> { colour = ColourClass.YELLOW; nm = 585; table = YELLOW_BINS; guideMin = 0.9; guideBin = "A"; }
            default -> { colour = ColourClass.GREEN; nm = 569; table = GREEN_BINS; guideMin = 1.0; guideBin = "A"; }
        }
        double min = guideMin;
        double max = Double.NaN;
        String variant = null;
        String pkg = t134 ? "T-1 3/4 (5 mm)" : "T-1 (3 mm)";
        if (m.group(2) != null) {
            double[] lo = bin(table, m.group(2));
            if (lo == null) {
                return Decoded.EMPTY;
            }
            // The selection guide lists the bin it prints a minimum for (4700-C, 4719-A, ...): use its value.
            min = m.group(2).equals(guideBin) ? guideMin : lo[0];
            if (!m.group(3).equals("0")) {
                double[] hi = bin(table, m.group(3));
                if (hi == null || hi[1] <= lo[0]) {
                    return Decoded.EMPTY;
                }
                max = hi[1];
                // The selection guide prints a maximum for two decoded ordering rows (above the bin's upper limit, as
                // its minimum is below the bin's lower limit); use it as the minimum already does.
                Double guideMax = GUIDE_MAX.get(mpn);
                if (guideMax != null) {
                    max = guideMax;
                }
            }
            if (m.group(4).equals("B")) {
                variant = "colour bins 2 and 3 only";
            }
            String mech = m.group(5);
            if (mech != null) {
                switch (mech) {
                    case "00", "02" -> { }
                    case "BH" -> {
                        if (t134) {
                            return Decoded.EMPTY;
                        }
                    }
                    case "01" -> pkg += " crimped leads";
                    case "A1" -> { if (t134) { return Decoded.EMPTY; } pkg += " right-angle uneven leads"; }
                    case "A2" -> { if (t134) { return Decoded.EMPTY; } pkg += " right-angle even leads"; }
                    case "B1" -> { if (!t134) { return Decoded.EMPTY; } pkg += " right-angle uneven leads"; }
                    case "B2" -> { if (!t134) { return Decoded.EMPTY; } pkg += " right-angle even leads"; }
                    default -> { return Decoded.EMPTY; } // FH, R1 and unlisted codes: not decoded
                }
            }
        }
        return new Decoded(Optional.of("HLMP-" + dev), Optional.of(colour), OptionalDouble.of(nm), Optional.of(pkg),
                OptionalDouble.of(50), OptionalDouble.of(min), od(max), Optional.empty(), os(variant),
                Optional.of("Broadcom"));
    }

    // ---- Osram LG M676 / LP M676: ordering information, brightness groups, type designation ------------------
    // https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/694/LG_M676_v1.4_7-16-19.pdf
    // https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/694/LP_M676_v1.5_7-15-19.pdf
    // Type "LG M676-N2Q1-24": colour letter (G green 570 nm, P pure green 560 nm), MiniTOPLED, first and last
    // brightness group, wavelength groups. Radiation 120 degrees.
    private static final Pattern OSRAM = Pattern.compile("^(LG|LP) M676-([A-Z]\\d)([A-Z]\\d)-(\\d)(\\d)$");
    private static final String LG_GROUPS = "N2 35.5 45.0|P1 45.0 56.0|P2 56.0 71.0|Q1 71.0 90.0";
    private static final String LP_GROUPS = "L1 11.2 14.0|L2 14.0 18.0|M1 18.0 22.4|M2 22.4 28.0";

    private static Decoded decodeOsram(String mpn) {
        Matcher m = OSRAM.matcher(mpn);
        if (!m.matches()) {
            return Decoded.EMPTY;
        }
        boolean lg = m.group(1).equals("LG");
        String table = lg ? LG_GROUPS : LP_GROUPS;
        double[] lo = bin(table, m.group(2));
        double[] hi = bin(table, m.group(3));
        int w1 = Integer.parseInt(m.group(4));
        int w2 = Integer.parseInt(m.group(5));
        int wMax = lg ? 4 : 5;
        if (lo == null || hi == null || hi[0] < lo[0] || w1 < 2 || w2 > wMax || w2 < w1) {
            return Decoded.EMPTY;
        }
        // Group names on the label are "brightness group-wavelength group"; the type lists the range of both.
        return new Decoded(Optional.of(m.group(1) + " M676"), Optional.of(lg ? ColourClass.GREEN : ColourClass.PURE_GREEN),
                OptionalDouble.of(lg ? 570 : 560), Optional.of("MiniTOPLED"), OptionalDouble.of(120),
                OptionalDouble.of(lo[0]), OptionalDouble.of(hi[1]), Optional.empty(), Optional.empty(),
                Optional.of("Osram"));
    }

    private LEDPartNumberDecoder() {
    }

    /** Decodes a part number, or returns {@link Decoded#EMPTY} when no listed document defines it. */
    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT).replaceAll("\\s+", " ");
        Decoded d = TABLE.get(s);
        if (d != null) {
            return d;
        }
        if (s.startsWith("HLMP-")) {
            return decodeHlmp(s);
        }
        if (s.startsWith("LG M676") || s.startsWith("LP M676")) {
            return decodeOsram(s);
        }
        if (s.startsWith("HSM") || s.startsWith("ASMT-U")) {
            Decoded b = BroadcomPlcc2.decode(s);
            if (!b.isEmpty()) {
                return b;
            }
        }
        if (s.startsWith("XP") || s.startsWith("XML")) {
            return CreeXLamp.decode(s);
        }
        if (s.startsWith("C503B-")) {
            // a kit number is a base plus the package digit 1 (bulk) or 2 (ammo); the base is the same part
            String base = s.length() > 1 && (s.endsWith("1") || s.endsWith("2")) ? s.substring(0, s.length() - 1) : s;
            Decoded c = C503B.get(base);
            if (c != null && (s.equals(base) || s.length() == base.length() + 1)) {
                return c;
            }
        }
        return Decoded.EMPTY;
    }
}
