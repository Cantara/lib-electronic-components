package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads channel count, input type, supply range, gain-bandwidth product, temperature range and package from an
 * op-amp part number.
 *
 * <p>Only devices and orderable part numbers of the documents cited next to each table are recognised. A value
 * the cited document does not state is empty, never a default and never a guess from digits: a part number that
 * is not in a table gives an empty result for the whole part number.</p>
 *
 * <p>Decoded families (every orderable of the TI "Package Option Addendum" tables, see
 * {@link OpAmpOrderables}): LM158/LM258/LM358/LM2904 (dual), LM124/LM224/LM324/LM2902 (quad), TL071/TL072/TL074,
 * TL081/TL082/TL084, NE5532/SA5532 (dual), NE5534/SA5534 (single), LMV321/LMV358/LMV324, OP07C/OP07D; the plain
 * device names LM741, LM741A, LM741C; the onsemi LM258/LM358/LM2904 ordering table; Microchip MCP6001, MCP6002,
 * MCP6004 in the ordering format of DS20001733L.</p>
 *
 * <p>Not decoded (every field empty): other vendors' orderables of the same device names (ST, NXP, ...: their
 * suffixes are in documents not read), MC1458, RC4558, MC3403, LM2902K/KV/KAV and LM324K/KA (the TI table states
 * conditional supply ranges for them), OP27, OP37, OPA1xx/2xx/3xx, AD8xxx, MCP6001R/U (other pinout), MCP60xx other
 * than 6001/6002/6004, MCP62xx, LMV7xx.</p>
 */
public final class OpAmpPartNumberDecoder {

    /**
     * Decoded fields. Each is empty when the cited documents do not state it.
     *
     * @param series        the device number without version letter (LM358 for LM358, LM358A, LM358B); two parts of
     *                      different series are not interchangeable unless a document says so
     * @param grade         version letters of the device (A, B, BA, V, AV, H, C, D): offset grade, supply or
     *                      automotive version; empty string for the plain device
     * @param qualification Q when the orderable carries the TI automotive Q grade letter, else empty
     * @param channels      1, 2 or 4
     * @param inputType     BIPOLAR, FET or CMOS, only where a cited document states the input stage
     * @param minVolts      lowest total supply voltage (V+ minus V-)
     * @param maxVolts      highest total supply voltage
     * @param gbwMhz        gain-bandwidth product in MHz as the document states it
     * @param minTempC      lowest specified ambient temperature
     * @param maxTempC      highest specified ambient temperature
     * @param packageName   package and pin count, for example SOIC-8
     * @param device        the device the data came from (series plus grade plus the conditions that change the
     *                      numbers), used to tell "the same device" from "two devices"
     */
    public record Decoded(Optional<String> series, Optional<String> grade, Optional<String> qualification,
                          OptionalInt channels, Optional<String> inputType, OptionalDouble minVolts,
                          OptionalDouble maxVolts, OptionalDouble gbwMhz, OptionalInt minTempC, OptionalInt maxTempC,
                          Optional<String> packageName, Optional<String> device) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                OptionalInt.empty(), Optional.empty(), OptionalDouble.empty(), OptionalDouble.empty(),
                OptionalDouble.empty(), OptionalInt.empty(), OptionalInt.empty(), Optional.empty(), Optional.empty());

        /** True when nothing could be read: the part number is not in a decoded format. */
        public boolean isEmpty() {
            return series.isEmpty() && channels.isEmpty();
        }
    }

    public static final String BIPOLAR = "BIPOLAR";
    public static final String FET = "FET";
    public static final String CMOS = "CMOS";

    /** Electrical data of one device name. NaN or null means the document does not state it. */
    private record Device(String series, String grade, int channels, String input, double minV, double maxV,
                          double gbw) {
    }

    private static Device d(String series, String grade, int channels, String input, double minV, double maxV,
                            double gbw) {
        return new Device(series, grade, channels, input, minV, maxV, gbw);
    }

    private static final double NA = Double.NaN;

    /** One orderable line of {@link OpAmpOrderables}. */
    private record Orderable(String packageName, String code, int pins, String carrier, int minT, int maxT) {
        String packageLabel() {
            return packageName.replace('_', '-') + "-" + pins;
        }
    }

    private static Map<String, Orderable> table(String block) {
        Map<String, Orderable> m = new HashMap<>();
        for (String line : block.strip().split("\n")) {
            String[] f = line.strip().split(";");
            m.put(f[0], new Orderable(f[1], f[2], Integer.parseInt(f[3]), f[4], Integer.parseInt(f[5]),
                    Integer.parseInt(f[6])));
        }
        return m;
    }

    // ------------------------------------------------------------------ TI LM158/LM258/LM358/LM2904 (dual)
    // TI SLOS068AB, "Family Comparison" (supply voltage, gain bandwidth product), 5.3 Recommended Operating
    // Conditions, and the Package Option Addendum for the orderables:
    // https://www.ti.com/lit/ds/symlink/lm358.pdf
    // The TI document does not state the input stage of any of these devices (its text has no "PNP" or "bipolar"):
    // empty. The ST datasheet of the same device names ("input PNP transistor",
    // https://www.st.com/resource/en/datasheet/lm158.pdf) describes ST's devices and is not carried over to the
    // TI or onsemi orderables.
    // The TI table gives LM258 -25 to 85 C in the family table and the orderables, -20 to 85 C in 5.3; the orderable
    // rows (and the onsemi ordering table) say -25.
    private static final Map<String, Orderable> TI_358 = table(OpAmpOrderables.LM358);
    private static final Map<String, Device> DEV_358 = new HashMap<>();

    static {
        DEV_358.put("LM358", d("LM358", "", 2, null, 3, 30, 0.7));
        DEV_358.put("LM358A", d("LM358", "A", 2, null, 3, 30, 0.7));
        DEV_358.put("LM358B", d("LM358", "B", 2, null, 3, 36, 1.2));
        DEV_358.put("LM358BA", d("LM358", "BA", 2, null, 3, 36, 1.2));
        DEV_358.put("LM258", d("LM258", "", 2, null, 3, 30, 0.7));
        DEV_358.put("LM258A", d("LM258", "A", 2, null, 3, 30, 0.7));
        DEV_358.put("LM158", d("LM158", "", 2, null, 3, 30, 0.7));
        DEV_358.put("LM158A", d("LM158", "A", 2, null, 3, 30, 0.7));
        DEV_358.put("LM2904", d("LM2904", "", 2, null, 3, 26, 0.7));
        DEV_358.put("LM2904V", d("LM2904", "V", 2, null, 3, 30, 0.7));
        DEV_358.put("LM2904AV", d("LM2904", "AV", 2, null, 3, 30, 0.7));
        DEV_358.put("LM2904B", d("LM2904", "B", 2, null, 3, 36, 1.2));
        DEV_358.put("LM2904BA", d("LM2904", "BA", 2, null, 3, 36, 1.2));
    }

    // ------------------------------------------------------------------ TI LM124/LM224/LM324/LM2902 (quad)
    // TI SLOS066AE, "Related Products" specification table (supply voltage, temperature), 6.3 Recommended Operating
    // Conditions and the Package Option Addendum: https://www.ti.com/lit/ds/symlink/lm324.pdf
    // The TI document states no input stage for any of these devices: empty (the ST datasheet of the same names,
    // https://www.st.com/resource/en/datasheet/lm324.pdf, describes ST's devices and is not carried over).
    // The K, KA, KV and KAV versions state supply ranges that depend on the version letter in a note: not decoded.
    // Gain bandwidth of the non-B devices is stated for VCC = +-15 V only in a separate table: left empty.
    private static final Map<String, Orderable> TI_324 = table(OpAmpOrderables.LM324);
    private static final Map<String, Device> DEV_324 = new HashMap<>();

    static {
        DEV_324.put("LM324", d("LM324", "", 4, null, 3, 30, NA));
        DEV_324.put("LM324A", d("LM324", "A", 4, null, 3, 30, NA));
        DEV_324.put("LM324B", d("LM324", "B", 4, null, 3, 36, 1.2));
        DEV_324.put("LM324BA", d("LM324", "BA", 4, null, 3, 36, 1.2));
        DEV_324.put("LM224", d("LM224", "", 4, null, 3, 30, NA));
        DEV_324.put("LM224A", d("LM224", "A", 4, null, 3, 30, NA));
        DEV_324.put("LM124", d("LM124", "", 4, null, 3, 30, NA));
        DEV_324.put("LM124A", d("LM124", "A", 4, null, 3, 30, NA));
        DEV_324.put("LM2902", d("LM2902", "", 4, null, 3, 26, NA));
        DEV_324.put("LM2902B", d("LM2902", "B", 4, null, 3, 36, 1.2));
        DEV_324.put("LM2902BA", d("LM2902", "BA", 4, null, 3, 36, 1.2));
    }

    // ------------------------------------------------------------------ TI TL071/72/74 and TL081/82/84
    // TI SLOS080W "TL07xx Low-Noise, FET-Input Operational Amplifiers": TL071x single, TL072x dual, TL074x quad,
    // 5.3 Recommended Operating Conditions (4.5 V to 40 V; all NS and PS packages and all TL07xM devices 10 V to 30 V),
    // gain-bandwidth product (5.25 MHz; NS, PS and TL07xM 3 MHz): https://www.ti.com/lit/ds/symlink/tl072.pdf
    // TI SLOS081O "TL08xx FET-Input Operational Amplifiers", the same conditions:
    // https://www.ti.com/lit/ds/symlink/tl081.pdf
    // TL07x is the low-noise family (document title), TL08x is not: different series.
    private static final Map<String, Orderable> TI_TL07 = table(OpAmpOrderables.TL07);
    private static final Map<String, Orderable> TI_TL08 = table(OpAmpOrderables.TL08);
    private static final Pattern TL = Pattern.compile("^(TL0[78][124])([AB]|H)?([CIM])(.+)$");

    // ------------------------------------------------------------------ TI NE5532 / NE5534
    // TI SLOS075K NE5532, NE5532A, SA5532, SA5532A (dual): 5.3 supply VCC+ 5 V to 15 V and VCC- -5 V to -15 V (10 V to
    // 30 V total), unity-gain bandwidth 12 MHz typ: https://www.ti.com/lit/ds/symlink/ne5532.pdf
    // TI SLOS070D NE5534, NE5534A, SA5534, SA5534A (single): same supply, unity-gain bandwidth 10 MHz typ:
    // https://www.ti.com/lit/ds/symlink/ne5534.pdf
    // The documents do not state the input stage: empty.
    private static final Map<String, Orderable> TI_5532 = table(OpAmpOrderables.NE5532);
    private static final Map<String, Orderable> TI_5534 = table(OpAmpOrderables.NE5534);
    private static final Pattern NE55 = Pattern.compile("^((?:NE|SA)55(?:32|34))(A)?(.+)$");

    // ------------------------------------------------------------------ TI LMV321 / LMV358 / LMV324
    // TI SLOS263Y 5.3 Recommended Operating Conditions (single supply 2.7 V to 5.5 V), unity-gain bandwidth 1 MHz:
    // https://www.ti.com/lit/ds/symlink/lmv321.pdf
    private static final Map<String, Orderable> TI_LMV = table(OpAmpOrderables.LMV);
    private static final Pattern LMV = Pattern.compile("^(LMV3(?:21|58|24))([IQ])(.+)$");

    // ------------------------------------------------------------------ TI OP07
    // TI SLOS099H OP07C, OP07D: bipolar-input-transistor amplifier (section 3), 6.3 supply 6 V to 36 V single or
    // +-3 V to +-18 V dual, unity gain bandwidth 0.6 MHz typ: https://www.ti.com/lit/ds/symlink/op07.pdf
    private static final Map<String, Orderable> TI_OP07 = table(OpAmpOrderables.OP07);
    private static final Pattern OP07 = Pattern.compile("^(OP07)([CD])(.+)$");

    // ------------------------------------------------------------------ TI LM741 (plain device names)
    // TI SNOSC25D 6.3 Recommended Operating Conditions: supply +-10 V to +-22 V (LM741, LM741A) or +-18 V (LM741C),
    // temperature -55 to 125 C (LM741, LM741A) or 0 to 70 C (LM741C): https://www.ti.com/lit/ds/symlink/lm741.pdf
    // The document states no gain-bandwidth product and no input stage: empty.
    private static final Pattern LM741 = Pattern.compile("^LM741([AC])?$");

    // ------------------------------------------------------------------ onsemi LM258/LM358/LM2904
    // onsemi LM258, LM358, LM358A, LM358E, LM2904, LM2904A, LM2904E, LM2904V, NCV2904, "ORDERING INFORMATION" table
    // (device, operating temperature range, package, shipping) and Features ("Single Supply Operation: 3.0 V to
    // 32 V"): https://www.onsemi.com/pdf/datasheet/lm358-d.pdf
    // Suffixes of the table: G = Pb-free, DR2G = SOIC-8 tape and reel, DMR2G = Micro8 tape and reel, NG = PDIP-8.
    private static final java.util.Set<String> ONSEMI = java.util.Set.of(
            "LM358ADR2G", "LM358DG", "LM358DR2G", "LM358EDR2G", "LM358DMR2G", "LM358NG",
            "LM258DG", "LM258DR2G", "LM258DMR2G", "LM258NG",
            "LM2904DG", "LM2904DR2G", "LM2904EDR2G", "LM2904DMR2G", "LM2904NG", "LM2904ADMG", "LM2904ADMR2G",
            "LM2904ANG", "LM2904VDG", "LM2904VDR2G", "LM2904VDMR2G", "LM2904VNG");

    // ------------------------------------------------------------------ Microchip MCP6001/2/4
    // Microchip DS20001733L, features (1 MHz gain bandwidth, "Supply Voltage: 1.8V to 6.0V", CMOS process) and
    // Product Identification System (I = -40 to +85 C, E = -40 to +125 C, packages per device, T = tape and reel):
    // https://ww1.microchip.com/downloads/en/DeviceDoc/MCP6001-1R-1U-2-4-1-MHz-Low-Power-Op-Amp-DS20001733L.pdf
    private static final Pattern MCP = Pattern.compile("^MCP(6001|6002|6004)(T)?-([IE])/([A-Z]{1,2})$");
    // Orderable forms the Product Identification System lists: MCP6001 only as MCP6001T (LT, OT); MCP6002 as MS, MC, P, SN
    // and MCP6002T as MS, MC, SN; MCP6004 as P, SL, ST and MCP6004T as SL, ST. Anything else is not an orderable code.
    private static final java.util.Set<String> MCP_ORDERABLE = java.util.Set.of(
            "6001/T/LT", "6001/T/OT",
            "6002//MS", "6002//MC", "6002//P", "6002//SN", "6002/T/MS", "6002/T/MC", "6002/T/SN",
            "6004//P", "6004//SL", "6004//ST", "6004/T/SL", "6004/T/ST");
    private static final Map<String, String> MCP_PACKAGES = Map.of(
            "6001/LT", "SC-70-5", "6001/OT", "SOT-23-5",
            "6002/MS", "MSOP-8", "6002/MC", "DFN-8", "6002/P", "PDIP-8", "6002/SN", "SOIC-8",
            "6004/P", "PDIP-14", "6004/SL", "SOIC-14", "6004/ST", "TSSOP-14");

    private OpAmpPartNumberDecoder() {
    }

    /** Decodes an op-amp part number, or returns a result with every field empty. */
    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        if (s.isEmpty()) {
            return Decoded.EMPTY;
        }
        Decoded r;
        if ((r = decodeTi(s, TI_358, DEV_358)) != null) return r;
        if ((r = decodeTi(s, TI_324, DEV_324)) != null) return r;
        if ((r = decodeTl(s)) != null) return r;
        if ((r = decodeNe55(s)) != null) return r;
        if ((r = decodeLmv(s)) != null) return r;
        if ((r = decodeOp07(s)) != null) return r;
        if ((r = decodeLm741(s)) != null) return r;
        if ((r = decodeOnsemi(s)) != null) return r;
        if ((r = decodeMcp(s)) != null) return r;
        if ((r = decodeBare(s)) != null) return r;
        return Decoded.EMPTY;
    }

    private static Decoded build(Device dev, String qualification, Orderable o, double minV, double maxV, double gbw,
                                 int tMin, int tMax, String pkg, String deviceKey) {
        return new Decoded(Optional.of(dev.series()), Optional.of(dev.grade()),
                Optional.ofNullable(qualification).filter(q -> !q.isEmpty()),
                OptionalInt.of(dev.channels()), Optional.ofNullable(dev.input()),
                OptionalDouble.of(minV), OptionalDouble.of(maxV),
                Double.isNaN(gbw) ? OptionalDouble.empty() : OptionalDouble.of(gbw),
                OptionalInt.of(tMin), OptionalInt.of(tMax), Optional.ofNullable(pkg), Optional.of(deviceKey));
    }

    /** LM358 and LM324 documents: the orderable must be in the table, the device name is its longest known prefix. */
    private static Decoded decodeTi(String s, Map<String, Orderable> orderables, Map<String, Device> devices) {
        Orderable o = orderables.get(s);
        if (o == null) {
            return null;
        }
        String name = null;
        for (String candidate : devices.keySet()) {
            if (s.startsWith(candidate) && (name == null || candidate.length() > name.length())) {
                name = candidate;
            }
        }
        if (name == null) {
            return Decoded.EMPTY;   // in the table but a version this decoder does not read (K, KV, ...)
        }
        Device dev = devices.get(name);
        String rest = s.substring(name.length());
        // what follows the device name is the grade letter (I, Q), the package code and R (tape and reel) of the row
        if (!rest.matches("[IQ]?" + o.code() + "R?")) {
            return Decoded.EMPTY;
        }
        String qualification = rest.startsWith("Q") ? "Q" : "";
        return build(dev, qualification, o, dev.minV(), dev.maxV(), dev.gbw(), o.minT(), o.maxT(),
                o.packageLabel(), name);
    }

    private static Decoded decodeTl(String s) {
        Matcher m = TL.matcher(s);
        if (!m.matches()) {
            return null;
        }
        Map<String, Orderable> orderables = s.startsWith("TL07") ? TI_TL07 : TI_TL08;
        Orderable o = orderables.get(s);
        if (o == null) {
            return null;
        }
        int channels = switch (m.group(1).charAt(4)) {
            case '1' -> 1;
            case '2' -> 2;
            default -> 4;
        };
        String version = m.group(2) == null ? "" : m.group(2);
        String grade = m.group(3);
        boolean narrow = o.code().equals("PS") || o.code().equals("NS") || grade.equals("M");
        Device dev = d(m.group(1), version, channels, FET, narrow ? 10 : 4.5, narrow ? 30 : 40, narrow ? 3 : 5.25);
        return build(dev, "", o, dev.minV(), dev.maxV(), dev.gbw(), o.minT(), o.maxT(), o.packageLabel(),
                m.group(1) + version + grade + (narrow ? "/narrow" : ""));
    }

    private static Decoded decodeNe55(String s) {
        Matcher m = NE55.matcher(s);
        if (!m.matches()) {
            return null;
        }
        boolean dual = m.group(1).endsWith("32");
        Orderable o = (dual ? TI_5532 : TI_5534).get(s);
        if (o == null) {
            return null;
        }
        String version = m.group(2) == null ? "" : m.group(2);
        Device dev = d(m.group(1), version, dual ? 2 : 1, null, 10, 30, dual ? 12 : 10);
        return build(dev, "", o, 10, 30, dev.gbw(), o.minT(), o.maxT(), o.packageLabel(), m.group(1) + version);
    }

    private static Decoded decodeLmv(String s) {
        Matcher m = LMV.matcher(s);
        if (!m.matches()) {
            return null;
        }
        Orderable o = TI_LMV.get(s);
        if (o == null) {
            return null;
        }
        int channels = switch (m.group(1)) {
            case "LMV321" -> 1;
            case "LMV358" -> 2;
            default -> 4;
        };
        Device dev = d(m.group(1), "", channels, null, 2.7, 5.5, 1);
        return build(dev, m.group(2).equals("Q") ? "Q" : "", o, 2.7, 5.5, 1, o.minT(), o.maxT(), o.packageLabel(),
                m.group(1));
    }

    private static Decoded decodeOp07(String s) {
        Matcher m = OP07.matcher(s);
        if (!m.matches()) {
            return null;
        }
        Orderable o = TI_OP07.get(s);
        if (o == null) {
            return null;
        }
        Device dev = d("OP07", m.group(2), 1, BIPOLAR, 6, 36, 0.6);
        return build(dev, "", o, 6, 36, 0.6, o.minT(), o.maxT(), o.packageLabel(), "OP07" + m.group(2));
    }

    private static Decoded decodeLm741(String s) {
        Matcher m = LM741.matcher(s);
        if (!m.matches()) {
            return null;
        }
        boolean commercial = "C".equals(m.group(1));
        Device dev = d("LM741", m.group(1) == null ? "" : m.group(1), 1, null, 20, commercial ? 36 : 44, NA);
        return build(dev, "", null, dev.minV(), dev.maxV(), NA, commercial ? 0 : -55, commercial ? 70 : 125, null,
                s);
    }

    private static Decoded decodeOnsemi(String s) {
        if (!ONSEMI.contains(s)) {
            return null;
        }
        String name = s.replaceAll("(DMR2G|DMG|DR2G|DG|NG)$", "");
        int tMin = name.equals("LM258") ? -25 : name.startsWith("LM358") ? 0 : -40;
        int tMax = name.equals("LM258") ? 85 : name.startsWith("LM358") ? 70 : name.endsWith("V") ? 125 : 105;
        String pkg = s.endsWith("NG") ? "PDIP-8" : s.contains("DM") ? "Micro8-8" : "SOIC-8";
        String series = name.replaceAll("[AEV]$", "");
        Device dev = d(series, name.substring(series.length()), 2, null, 3, 32, NA);
        return build(dev, "", null, 3, 32, NA, tMin, tMax, pkg, "onsemi " + name);
    }

    // ------------------------------------------------------------------ bare device names (no ordering suffix)
    // A device name without package or grade letters is read from the same documents' device tables: the family
    // comparison tables of lm358.pdf and lm324.pdf (temperature per device), ne5532.pdf and ne5534.pdf (5.3), the
    // TL07x/TL08x titles and device tables, lmv321.pdf, op07.pdf (OP07C, OP07D: 0 to 70 C), DS20001733L. What the
    // name alone does not fix (temperature grade and package of a TL07x, MCP600x grade) stays empty; the package
    // is always empty.
    private static final Map<String, int[]> BARE_TEMP = new HashMap<>();

    static {
        for (String n : List.of("LM358", "LM358A", "LM324", "LM324A", "NE5532", "NE5532A", "NE5534", "NE5534A",
                "OP07C", "OP07D")) {
            BARE_TEMP.put(n, new int[]{0, 70});
        }
        for (String n : List.of("LM358B", "LM358BA", "LM324B", "LM324BA")) {
            BARE_TEMP.put(n, new int[]{-40, 85});
        }
        for (String n : List.of("LM258", "LM258A", "LM224", "LM224A")) {
            BARE_TEMP.put(n, new int[]{-25, 85});
        }
        for (String n : List.of("LM158", "LM158A", "LM124", "LM124A")) {
            BARE_TEMP.put(n, new int[]{-55, 125});
        }
        for (String n : List.of("LM2904", "LM2904V", "LM2904AV", "LM2904B", "LM2904BA", "LM2902", "LM2902B",
                "LM2902BA", "LMV321", "LMV358", "LMV324")) {
            BARE_TEMP.put(n, new int[]{-40, 125});
        }
        for (String n : List.of("SA5532", "SA5532A", "SA5534", "SA5534A")) {
            BARE_TEMP.put(n, new int[]{-40, 85});
        }
    }

    private static final Pattern TL_BARE = Pattern.compile("^(TL0[78][124])([AB]|H)?$");

    private static Decoded decodeBare(String s) {
        Device dev = DEV_358.get(s);
        if (dev == null) {
            dev = DEV_324.get(s);
        }
        double minV = Double.NaN;
        double maxV = Double.NaN;
        double gbw = Double.NaN;
        int[] temp = BARE_TEMP.get(s);
        if (dev != null) {
            minV = dev.minV();
            maxV = dev.maxV();
            gbw = dev.gbw();
        } else if (s.matches("(NE|SA)55(32|34)A?")) {
            boolean dual = s.contains("32");
            dev = d(s.replaceAll("A$", ""), s.endsWith("A") ? "A" : "", dual ? 2 : 1, null, 10, 30, dual ? 12 : 10);
            minV = 10;
            maxV = 30;
            gbw = dev.gbw();
        } else if (s.matches("LMV(321|358|324)")) {
            dev = d(s, "", s.endsWith("321") ? 1 : s.endsWith("358") ? 2 : 4, null, 2.7, 5.5, 1);
            minV = 2.7;
            maxV = 5.5;
            gbw = 1;
        } else if (s.matches("OP07[CD]")) {
            dev = d("OP07", s.substring(4), 1, BIPOLAR, 6, 36, 0.6);
            minV = 6;
            maxV = 36;
            gbw = 0.6;
        } else if (s.matches("MCP600[124]")) {
            dev = d(s, "", s.endsWith("1") ? 1 : s.endsWith("2") ? 2 : 4, CMOS, 1.8, 6.0, 1);
            minV = 1.8;
            maxV = 6.0;
            gbw = 1;
        } else {
            Matcher m = TL_BARE.matcher(s);
            if (!m.matches()) {
                return null;
            }
            int ch = switch (m.group(1).charAt(4)) {
                case '1' -> 1;
                case '2' -> 2;
                default -> 4;
            };
            String version = m.group(2) == null ? "" : m.group(2);
            dev = d(m.group(1), version, ch, FET, NA, NA, NA);
            if (version.equals("H")) {   // TL07xH, TL08xH: -40 to 125 C, 4.5 V to 40 V, 5.25 MHz (5.3, 5.7)
                temp = new int[]{-40, 125};
                minV = 4.5;
                maxV = 40;
                gbw = 5.25;
            }
        }
        return new Decoded(Optional.of(dev.series()), Optional.of(dev.grade()), Optional.empty(),
                OptionalInt.of(dev.channels()), Optional.ofNullable(dev.input()),
                Double.isNaN(minV) ? OptionalDouble.empty() : OptionalDouble.of(minV),
                Double.isNaN(maxV) ? OptionalDouble.empty() : OptionalDouble.of(maxV),
                Double.isNaN(gbw) ? OptionalDouble.empty() : OptionalDouble.of(gbw),
                temp == null ? OptionalInt.empty() : OptionalInt.of(temp[0]),
                temp == null ? OptionalInt.empty() : OptionalInt.of(temp[1]),
                Optional.empty(), Optional.of(dev.series() + dev.grade()));
    }

    private static Decoded decodeMcp(String s) {
        Matcher m = MCP.matcher(s);
        if (!m.matches()) {
            return null;
        }
        String pkg = MCP_PACKAGES.get(m.group(1) + "/" + m.group(4));
        String form = m.group(1) + "/" + (m.group(2) == null ? "" : "T") + "/" + m.group(4);
        if (pkg == null || !MCP_ORDERABLE.contains(form)) {
            return Decoded.EMPTY;
        }
        int channels = switch (m.group(1)) {
            case "6001" -> 1;
            case "6002" -> 2;
            default -> 4;
        };
        Device dev = d("MCP" + m.group(1), "", channels, CMOS, 1.8, 6.0, 1);
        return build(dev, "", null, 1.8, 6.0, 1, -40, m.group(3).equals("I") ? 85 : 125, pkg,
                "MCP" + m.group(1));
    }
}
