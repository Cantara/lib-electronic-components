package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.OptionalDouble;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Gives topology, fixed or adjustable, polarity, output voltage, output current class, package, temperature range
 * and tolerance class of a voltage regulator part number, from the manufacturers' ordering documents listed below.
 *
 * <p>A part number is decoded only when it follows an ordering code or device name printed in one of those
 * documents. Every other input gives {@link Decoded#EMPTY}: unknown, never a guess. That includes a vendor-less
 * {@code 7805} (no manufacturer prints one), {@code LM7809} (Texas Instruments prints none and has deleted the
 * LM7808), the automotive {@code NCV78xx} parts (separate qualified devices), {@code LM337T} (the documents read
 * print {@code LM337KCSE3}, not a T package) and every family whose document was not readable
 * (Microchip MCP1700 and MCP1702, MP1584, and the TPS7 and TLV7 families not listed below: undecoded).</p>
 *
 * <p>The fields: {@code series} is the equivalence group a datasheet family belongs to. Three vendors print a 78xx
 * 1 A series (onsemi MC78, ST L78, TI LM78/LM340), with the same output voltages, pinout and the same package
 * names, so they share the series {@code 78xx}. The three 800 mA 1117 families (TI LM1117, AMS1117, ST LD1117) are
 * three series ({@code LM1117}, {@code AMS1117}, {@code LD1117}): no document read states that the fixed parts of
 * the three vendors are interchangeable (the AMS1117 document says only "pin compatible with other three-terminal
 * SCSI regulators", the LD1117 document that the adjustable LD1117 is pin to pin compatible with "the other
 * standard" adjustable regulators, the LM1117 document names no other vendor), and their reference tolerance,
 * dropout and quiescent current limits differ. Every other family is its own series. {@code amps} is the output current class the document
 * names: for the 78xx and 79xx series it is the 1.0 A they are tested at (the TI and ST documents also say
 * "up to 1.5 A with adequate heat sinking", onsemi "in excess of 1.0 A"; one number is used so that vendors are
 * comparable). {@code volts} is the nominal output voltage as a magnitude (empty for an adjustable part; the sign
 * is the polarity). The package, temperature range and tolerance are empty when the part number does not give
 * them (a bare {@code LM7805} names no package). Package names are the common outline: D2PAK (onsemi, ST) and
 * DDPAK (TI) are written {@code TO-263}, DPAK is written {@code TO-252} (the TI, ST and AMS documents print both
 * names for the same outline).</p>
 *
 * <p>Where a document prints a table of ordering codes, only the names of that table decode
 * ({@link VoltageRegulatorOrderables}, one block per document): the grammar crosses every voltage with every grade
 * and package letter, and a combination no document prints (LM2940CMP-5.0, LM7815S, MC7809CDT) is unknown, not a
 * part. A bare device name (MC7805, LM7805) names no grade or package and decodes for the voltages its document
 * has an electrical characteristics table for.</p>
 *
 * <p>The packaging, tape-and-reel and Pb-free codes of the onsemi, ST L78/L78L and Diodes tables are removed by
 * {@link PackagingSuffix} first (each rule cites its table); the TI orderable codes {@code X} (reel size) and
 * {@code /NOPB} (lead-free finish) are part of the grammar below.</p>
 *
 * <p>Documents (each was fetched and read; the table is the ordering table or order-code table of the document):</p>
 * <ul>
 *   <li>onsemi MC7800: https://www.onsemi.com/pdf/datasheet/mc7800-d.pdf</li>
 *   <li>onsemi MC7900: https://www.onsemi.com/pdf/datasheet/mc7900-d.pdf</li>
 *   <li>onsemi LM317: https://www.onsemi.com/download/data-sheet/pdf/lm317-d.pdf</li>
 *   <li>STMicroelectronics L78: https://www.st.com/resource/en/datasheet/l78.pdf</li>
 *   <li>STMicroelectronics L78L: https://www.st.com/resource/en/datasheet/l78l.pdf</li>
 *   <li>STMicroelectronics LD1117: https://www.st.com/resource/en/datasheet/ld1117.pdf</li>
 *   <li>Texas Instruments LM340 / LM7805 / LM7812 / LM7815: https://www.ti.com/lit/ds/symlink/lm340.pdf</li>
 *   <li>Texas Instruments LM317: https://www.ti.com/lit/ds/symlink/lm317.pdf</li>
 *   <li>Texas Instruments LM337: https://www.ti.com/lit/ds/symlink/lm337.pdf</li>
 *   <li>Texas Instruments LM1117: https://www.ti.com/lit/ds/symlink/lm1117.pdf</li>
 *   <li>Texas Instruments LM2940: https://www.ti.com/lit/ds/symlink/lm2940-n.pdf</li>
 *   <li>Texas Instruments LM2937: https://www.ti.com/lit/ds/symlink/lm2937.pdf</li>
 *   <li>Texas Instruments LM2596: https://www.ti.com/lit/ds/symlink/lm2596.pdf</li>
 *   <li>Texas Instruments LM2576: https://www.ti.com/lit/ds/symlink/lm2576.pdf</li>
 *   <li>Advanced Monolithic Systems AMS1117: https://files.waveshare.com/upload/b/b8/AMS1117-datasheet.pdf</li>
 *   <li>Diodes Incorporated AP2112: https://www.diodes.com/assets/Datasheets/AP2112.pdf</li>
 *   <li>Diodes Incorporated AP2127: https://www.diodes.com/assets/Datasheets/AP2127.pdf</li>
 *   <li>onsemi NCP115: https://www.onsemi.com/pdf/datasheet/ncp115-d.pdf</li>
 *   <li>Texas Instruments TLV758P: https://www.ti.com/lit/ds/symlink/tlv758p.pdf</li>
 *   <li>Texas Instruments TLV755P: https://www.ti.com/lit/ds/symlink/tlv755p.pdf</li>
 *   <li>Texas Instruments TPS731: https://www.ti.com/lit/ds/symlink/tps731.pdf</li>
 *   <li>Texas Instruments TLV733P: https://www.ti.com/lit/ds/symlink/tlv733p.pdf</li>
 *   <li>Texas Instruments TLV700: https://www.ti.com/lit/ds/symlink/tlv700.pdf</li>
 *   <li>Texas Instruments TLV62569: https://www.ti.com/lit/ds/symlink/tlv62569.pdf</li>
 * </ul>
 */
public final class VoltageRegulatorPartNumberDecoder {

    /** Output polarity. */
    public enum Polarity { POSITIVE, NEGATIVE }

    /** Fixed output voltage or set by two resistors. */
    public enum Kind { FIXED, ADJUSTABLE }

    /** Linear regulator or step-down switching regulator. */
    public enum Topology { LINEAR, BUCK }

    /**
     * Decoded fields. {@code series}, {@code topology}, {@code kind}, {@code polarity} and {@code amps} are all
     * present or all empty; {@code volts} is present for a fixed part; package, temperature range and tolerance
     * are present only when the part number gives them.
     */
    public record Decoded(Optional<String> series, Optional<Topology> topology, Optional<Kind> kind,
                          Optional<Polarity> polarity, OptionalDouble volts, OptionalDouble amps,
                          Optional<String> packageName, Optional<String> temperatureRange,
                          Optional<String> tolerance) {
        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());

        /** True when the part number is not an ordering code or device name of a listed document. */
        public boolean isEmpty() {
            return series.isEmpty();
        }
    }

    private static final String TO220 = "TO-220";
    private static final String TO263 = "TO-263";
    private static final String TO252 = "TO-252";
    private static final String SOT223 = "SOT-223";
    private static final String COMMERCIAL = "0..125";
    private static final String EXTENDED = "-40..125";
    private static final String SOT223_RANGE = "-40..85";
    private static final String STANDARD = "standard";

    /** A regex over the normalised part number and the function that turns a match into fields. */
    private record Rule(Pattern pattern, Function<Matcher, Decoded> decoder, Set<String> listed,
                        Pattern removable) {
        /**
         * True when the matched part number is printed in the ordering table of its document: a rule without a
         * table accepts every match; with a table, only a name in it (after the grammar's own optional codes are
         * taken off), or a bare device name that carries no grade, package or voltage code to check.
         */
        boolean accepts(String normalised) {
            if (listed == null) {
                return true;
            }
            String key = removable == null ? normalised : removable.matcher(normalised).replaceFirst("");
            return listed.contains(key) || BARE_NAME.matcher(normalised).matches();
        }
    }

    /** A device name with no grade, package or voltage code after the type number (MC7805, L7812, LM7805). */
    private static final Pattern BARE_NAME = Pattern.compile("^(?:MC78|MC79|L78L?|LM78)\\d\\d$");

    private static final List<Rule> RULES = new ArrayList<>();

    private static void rule(String regex, Function<Matcher, Decoded> decoder) {
        RULES.add(new Rule(Pattern.compile("^" + regex + "$"), decoder, null, null));
    }

    /** A rule whose names must be listed in the ordering table of its document ({@code removable}: optional codes). */
    private static void rule(String regex, Set<String> listed, String removable, Function<Matcher, Decoded> decoder) {
        RULES.add(new Rule(Pattern.compile("^" + regex + "$"), decoder, listed,
                removable == null ? null : Pattern.compile(removable)));
    }

    private static Decoded linearFixed(String series, Polarity polarity, double volts, double amps,
                                       String pkg, String temp, String tolerance) {
        return new Decoded(Optional.of(series), Optional.of(Topology.LINEAR), Optional.of(Kind.FIXED),
                Optional.of(polarity), OptionalDouble.of(volts), OptionalDouble.of(amps),
                Optional.ofNullable(pkg), Optional.ofNullable(temp), Optional.ofNullable(tolerance));
    }

    private static Decoded adjustable(String series, Topology topology, Polarity polarity, double amps,
                                      String pkg, String temp) {
        return new Decoded(Optional.of(series), Optional.of(topology), Optional.of(Kind.ADJUSTABLE),
                Optional.of(polarity), OptionalDouble.empty(), OptionalDouble.of(amps),
                Optional.ofNullable(pkg), Optional.ofNullable(temp), Optional.empty());
    }

    private static Decoded buck(String series, Kind kind, double volts, double amps, String pkg, String temp) {
        return new Decoded(Optional.of(series), Optional.of(Topology.BUCK), Optional.of(kind),
                Optional.of(Polarity.POSITIVE), kind == Kind.FIXED ? OptionalDouble.of(volts) : OptionalDouble.empty(),
                OptionalDouble.of(amps), Optional.ofNullable(pkg), Optional.ofNullable(temp), Optional.empty());
    }

    /** "05" to 5.0 ... as the two digits of a 78xx / 79xx type number (xx = nominal voltage; 85 = 8.5 V). */
    private static double xx(String digits) {
        return digits.equals("85") ? 8.5 : Double.parseDouble(digits);
    }

    private static final Map<String, String> ONSEMI_PACKAGE = Map.of("T", TO220, "D2T", TO263, "DT", TO252);

    static {
        // ---- onsemi MC7800 (ordering table of mc7800-d.pdf). Voltages with an electrical characteristics table:
        // 5.0 8.0 9.0 12 15 18 24 V. Package suffix T = TO-220 (case 221AB), D2T = D2PAK (case 936), DT = DPAK.
        // B = TJ -40..125 C, C = TJ 0..125 C (the table's temperature column); A = the 2 % version, AE = another
        // tolerance option the document names (1.5 %), no A = the standard 4 % version.
        rule("MC78(05|08|09|12|15|18|24)(?:(AE|A)?([BC])(T|D2T|DT))?", VoltageRegulatorOrderables.MC7800, null, m -> {
            boolean graded = m.group(3) != null;
            String tolerance = !graded ? null : m.group(2) == null ? STANDARD : m.group(2).equals("A") ? "2%" : "AE";
            return linearFixed("78xx", Polarity.POSITIVE, xx(m.group(1)), 1.0,
                    graded ? ONSEMI_PACKAGE.get(m.group(4)) : null,
                    graded ? (m.group(3).equals("B") ? EXTENDED : COMMERCIAL) : null, tolerance);
        });
        // ---- onsemi MC7900 (ordering table of mc7900-d.pdf): -5.0 -6.0 -12 -15 -18 V, T = TO-220, D2T = D2PAK,
        // A = the 2 % version (others 4 %), B = -40..125 C, C = 0..125 C.
        rule("MC79(05|06|12|15|18)(?:(A)?([BC])(T|D2T))?", VoltageRegulatorOrderables.MC7900, null, m -> {
            boolean graded = m.group(3) != null;
            return linearFixed("79xx", Polarity.NEGATIVE, xx(m.group(1)), 1.0,
                    graded ? ONSEMI_PACKAGE.get(m.group(4)) : null,
                    graded ? (m.group(3).equals("B") ? EXTENDED : COMMERCIAL) : null,
                    !graded ? null : m.group(2) == null ? STANDARD : "2%");
        });
        // ---- STMicroelectronics L78 (Table 27 order codes of l78.pdf): output voltages 5 6 8 8.5 9 12 15 18 24 V.
        // C = TJ 0..125 C, AC = 0..125 C 2 %, AB = -40..125 C 2 % ("TJ = 0 to 125 C (L7805AC), -40 to 125 C (L7805AB)").
        // V = TO-220 (V-DG: the dual gauge lead frame of the same TO-220 column), DT = DPAK, D2T = D2PAK,
        // P = TO-220FP; -TR (tape and reel) is dropped by PackagingSuffix.
        rule("L78(05|06|08|85|09|12|15|18|24)(?:(AB|AC|C)(V|V-DG|DT|D2T|P)?)?", VoltageRegulatorOrderables.L78, null, m -> {
            String grade = m.group(2);
            String pkg = m.group(3) == null ? null : switch (m.group(3)) {
                case "V", "V-DG" -> TO220;
                case "DT" -> TO252;
                case "D2T" -> TO263;
                default -> "TO-220FP";
            };
            return linearFixed("78xx", Polarity.POSITIVE, xx(m.group(1)), 1.0, pkg,
                    grade == null ? null : grade.equals("AB") ? EXTENDED : COMMERCIAL,
                    grade == null ? null : grade.equals("C") ? STANDARD : "2%");
        });
        // ---- Texas Instruments LM7805 / LM7812 / LM7815 (orderable addendum of lm340.pdf): CT = TO-220 (NDE),
        // S = DDPAK/TO-263 (KTT), SX = the same in tape and reel, MP / MPX = SOT-223 (DCY); every listed part is
        // 0..125 C. /NOPB is the lead-free orderable. The LM340 names (LM340T-5.0, LM340AT-5.0, LM340S-12,
        // LM340MP-5.0) are the same devices; the A version is the 2 % one.
        rule("LM78(05|12|15)(?:(CT|SX|S|MPX|MP)(?:/NOPB)?)?", VoltageRegulatorOrderables.LM78, "/NOPB$", m -> {
            String code = m.group(2);
            String pkg = code == null ? null : switch (code) {
                case "CT" -> TO220;
                case "S", "SX" -> TO263;
                default -> SOT223;
            };
            return linearFixed("78xx", Polarity.POSITIVE, xx(m.group(1)), 1.0, pkg,
                    code == null ? null : COMMERCIAL, code == null ? null : STANDARD);
        });
        rule("LM340(A)?(T|SX|S|MPX|MP)-(5\\.0|12|15)(?:/NOPB)?", VoltageRegulatorOrderables.LM340, "/NOPB$", m -> {
            String pkg = switch (m.group(2)) {
                case "T" -> TO220;
                case "S", "SX" -> TO263;
                default -> SOT223;
            };
            return linearFixed("78xx", Polarity.POSITIVE, Double.parseDouble(m.group(3)), 1.0, pkg, COMMERCIAL,
                    m.group(1) == null ? STANDARD : "2%");
        });
        // ---- STMicroelectronics L78L (Table 29 of l78l.pdf): 3.3 5 6 8 9 10 12 15 18 24 V, 100 mA.
        // D / D13 = SO-8, Z = TO-92, U = SOT-89; AC / C = 0..125 C, AB = -40..125 C ("for L78LxxAB -40 to 125");
        // A versions +-4 %, C version +-8 %.
        rule("L78L(33|05|06|08|09|10|12|15|18|24)(?:(AB|AC|C)(D13|D|Z|U))?", VoltageRegulatorOrderables.L78L, null, m -> {
            String grade = m.group(2);
            String pkg = m.group(3) == null ? null : switch (m.group(3)) {
                case "Z" -> "TO-92";
                case "U" -> "SOT-89";
                default -> "SO-8";
            };
            double volts = m.group(1).equals("33") ? 3.3 : Double.parseDouble(m.group(1));
            return linearFixed("78Lxx", Polarity.POSITIVE, volts, 0.1, pkg,
                    grade == null ? null : grade.equals("AB") ? EXTENDED : COMMERCIAL,
                    grade == null ? null : grade.equals("C") ? "8%" : "4%");
        });
        // ---- LM317 (onsemi lm317-d.pdf: T = TO-220, D2T = D2PAK-3, B = -40..125 C otherwise 0..125 C; Texas
        // Instruments lm317.pdf: DCY(R) = SOT-223, KCS = TO-220, KTTR = DDPAK/TO-263, all 0..125 C; the G3 / E3
        // endings are printed on listed orderable codes and carry no other meaning here). 1.5 A, positive,
        // adjustable 1.25 V to 37 V.
        rule("LM317(?:(B)?(T|D2T)|(DCYR?|DCYRG3|DCYG3|KCSE3|KCS|KTTRG3|KTTR))?", m -> {
            if (m.group(2) != null) {
                return adjustable("LM317", Topology.LINEAR, Polarity.POSITIVE, 1.5, ONSEMI_PACKAGE.get(m.group(2)),
                        m.group(1) != null ? EXTENDED : COMMERCIAL);
            }
            String code = m.group(3);
            String pkg = code == null ? null : code.startsWith("DCY") ? SOT223 : code.startsWith("KCS") ? TO220 : TO263;
            return adjustable("LM317", Topology.LINEAR, Polarity.POSITIVE, 1.5, pkg, code == null ? null : COMMERCIAL);
        });
        // ---- LM337 (Texas Instruments lm337.pdf: KCSE3 = TO-220, KTTR = DDPAK/TO-263, KVURG3 = TO-252; 1.5 A,
        // negative, adjustable, 0..125 C)
        rule("LM337(?:(KCSE3|KTTRG3|KTTR|KVURG3))?", m -> {
            String code = m.group(1);
            String pkg = code == null ? null : code.startsWith("KCS") ? TO220 : code.startsWith("KTT") ? TO263 : TO252;
            return adjustable("LM337", Topology.LINEAR, Polarity.NEGATIVE, 1.5, pkg, code == null ? null : COMMERCIAL);
        });
        // ---- Texas Instruments LM1117 (orderable addendum of lm1117.pdf): 1.8 2.5 3.3 5.0 V and ADJ, 800 mA.
        // DT(X) = TO-252 (NDP), MP(X) = SOT-223 (DCY), LD(X) = WSON (NGN), S(X) = DDPAK/TO-263 (KTT), T = TO-220
        // (NDE); I = -40..125 C, otherwise 0..125 C. The bare device name LM1117-3.3 names no package.
        rule("LM1117(?:(I)?(DTX|DT|MPX|MP|LDX|LD|SX|S|T))?-(1\\.8|2\\.5|3\\.3|5\\.0|ADJ)(?:/NOPB)?", VoltageRegulatorOrderables.LM1117, "/NOPB$", m -> {
            String code = m.group(2);
            String pkg = code == null ? null : switch (code) {
                case "DT", "DTX" -> TO252;
                case "MP", "MPX" -> SOT223;
                case "LD", "LDX" -> "WSON-8";
                case "S", "SX" -> TO263;
                default -> TO220;
            };
            String temp = code == null ? null : m.group(1) != null ? EXTENDED : COMMERCIAL;
            return fixedOrAdjustable1117("LM1117", m.group(3), pkg, temp);
        });
        // ---- AMS1117 (ordering information of the AMS1117 datasheet): AMS1117 and AMS1117-x = SOT-223, AMS1117CD
        // and AMS1117CD-x = TO-252; x = 1.5 1.8 2.5 2.85 3.3 5.0 V; no voltage = the adjustable version; 0..125 C.
        rule("AMS1117(CD)?(?:-(1\\.5|1\\.8|2\\.5|2\\.85|3\\.3|5\\.0))?", m ->
                fixedOrAdjustable1117("AMS1117", m.group(2), m.group(1) == null ? SOT223 : TO252, COMMERCIAL));
        // ---- STMicroelectronics LD1117 (Table 26 order codes of ld1117.pdf): S = SOT-223, D = SO-8, DT = DPAK,
        // V = TO-220 (-DG dual gauge); 12 18 25 33 50 = 1.2 1.8 2.5 3.3 5.0 V, no digits = adjustable;
        // C = the -40..125 C version, otherwise 0..125 C ("for C version -40 to +125, for standard version 0 to +125");
        // TR = tape and reel, -R likewise (LD1117SC-R).
        rule("LD1117(DT|S|D|V)(12|18|25|33|50)?(C)?(?:-DG|TR|-R)?", VoltageRegulatorOrderables.LD1117, "(?:-DG|TR|-R)$", m -> {
            String pkg = switch (m.group(1)) {
                case "S" -> SOT223;
                case "D" -> "SO-8";
                case "DT" -> TO252;
                default -> TO220;
            };
            String v = m.group(2) == null ? null : switch (m.group(2)) {
                case "12" -> "1.2";
                case "18" -> "1.8";
                case "25" -> "2.5";
                case "33" -> "3.3";
                default -> "5.0";
            };
            return fixedOrAdjustable1117("LD1117", v, pkg, m.group(3) != null ? EXTENDED : COMMERCIAL);
        });
        // ---- Texas Instruments LM2940 (orderable addendum of lm2940-n.pdf), 1 A. C = 0..125 C (CT, CS, CSX);
        // T, S, SX and LD are -40..125 C; the SOT-223 parts IMP / IMPX (package DCY) are -40..85 C (section 6.3
        // "LM2940-N DCY -40 85" and the operating temperature column of every IMP row of the addendum).
        // T = TO-220, S / SX = DDPAK/TO-263, MP / MPX = SOT-223, LD = WSON. Voltages 5.0 8.0 9.0 10 12 15 V.
        rule("LM2940(C|I)?(T|SX|S|MPX|MP|LDX|LD)-(5\\.0|8\\.0|9\\.0|10(?:\\.0)?|12(?:\\.0)?|15)(?:/NOPB)?", VoltageRegulatorOrderables.LM2940, "/NOPB$", m -> {
            String pkg = switch (m.group(2)) {
                case "T" -> TO220;
                case "S", "SX" -> TO263;
                case "MP", "MPX" -> SOT223;
                default -> "WSON-8";
            };
            String temp = "C".equals(m.group(1)) ? COMMERCIAL : pkg.equals(SOT223) ? SOT223_RANGE : EXTENDED;
            return linearFixed("LM2940", Polarity.POSITIVE, Double.parseDouble(m.group(3)), 1.0, pkg, temp, null);
        });
        // ---- Texas Instruments LM2937 (orderable addendum of lm2937.pdf), 500 mA: ET = TO-220 and ES / ESX =
        // DDPAK/TO-263 are -40..125 C, IMP / IMPX = SOT-223 (DCY) is -40..85 C (section 6.3 "LM2937IMP (DCY) -40 85");
        // 2.5 3.3 5.0 8.0 10 12 15 V.
        rule("LM2937(E|I)(T|SX|S|MPX|MP)-(2\\.5|3\\.3|5\\.0|8\\.0|10|12|15)(?:/NOPB)?", VoltageRegulatorOrderables.LM2937, "/NOPB$", m -> {
            String pkg = switch (m.group(2)) {
                case "T" -> TO220;
                case "S", "SX" -> TO263;
                default -> SOT223;
            };
            return linearFixed("LM2937", Polarity.POSITIVE, Double.parseDouble(m.group(3)), 0.5, pkg,
                    pkg.equals(SOT223) ? SOT223_RANGE : EXTENDED, null);
        });
        // ---- Diodes Incorporated AP2112 (ordering information of AP2112.pdf), 600 mA, -40..85 C: K = SOT-25,
        // M = SO-8, R5 and R5A = two SOT-89-5 variants (their marking differs); 1.2 1.8 2.5 2.6 3.3 V;
        // TRG1 (tape and reel, green) is dropped by PackagingSuffix.
        rule("AP2112(K|M|R5A|R5)-(1\\.2|1\\.8|2\\.5|2\\.6|3\\.3)", m -> {
            String pkg = switch (m.group(1)) {
                case "K" -> "SOT-25";
                case "M" -> "SO-8";
                case "R5" -> "SOT-89-5 (R5)";
                default -> "SOT-89-5 (R5A)";
            };
            return linearFixed("AP2112", Polarity.POSITIVE, Double.parseDouble(m.group(2)), 0.6, pkg, "-40..85", null);
        });
        // ---- Texas Instruments LM2596 (orderable addendum of lm2596.pdf): 150 kHz 3 A step-down switching
        // regulator, 3.3 5.0 12 V and ADJ; T = TO-220 (5 leads), S / SX = DDPAK/TO-263 (5 leads); -40..125 C.
        rule("LM2596(T|SX|S)-(3\\.3|5\\.0|12|ADJ)(?:/NOPB)?", m ->
                buck("LM2596", m.group(2).equals("ADJ") ? Kind.ADJUSTABLE : Kind.FIXED,
                        m.group(2).equals("ADJ") ? 0 : Double.parseDouble(m.group(2)), 3.0,
                        m.group(1).equals("T") ? "TO-220-5" : "TO-263-5", EXTENDED));
        // ---- Texas Instruments LM2576 / LM2576HV (orderable addendum of lm2576.pdf): 52 kHz 3 A step-down
        // switching regulator, 3.3 5.0 12 15 V and ADJ (HV = the 60 V input version, a series of its own).
        rule("LM2576(HV)?(T|SX|S)-(3\\.3|5\\.0|12|15|ADJ)(?:/NOPB)?", VoltageRegulatorOrderables.LM2576, "/NOPB$", m ->
                buck(m.group(1) == null ? "LM2576" : "LM2576HV",
                        m.group(3).equals("ADJ") ? Kind.ADJUSTABLE : Kind.FIXED,
                        m.group(3).equals("ADJ") ? 0 : Double.parseDouble(m.group(3)), 3.0,
                        m.group(2).equals("T") ? "TO-220-5" : "TO-263-5", EXTENDED));
    }

    // ---- Texas Instruments LDOs and the TLV62569 buck converter (S-regulators-2). The voltage code follows the
    // "Device Nomenclature" table of each document: two digits for a voltage with 100 mV resolution, three otherwise
    // (28 = 2.8 V, 125 = 1.25 V); 01 = the adjustable version where the table says so (TLV758P, TPS731). After the
    // package designator come the quantity letter (R = reel, T = tape; J = the jumbo reel the TLV758P addendum prints)
    // and the suffixes the tables name: M3 = the latest manufacturing flow (TLV755P, TPS731), 3 = the alternative
    // tape orientation (TLV733P). They are removed only to look the name up in the addendum (a name decodes only
    // when it, or its device and package, is printed there: TI_REMOVABLE); G4 and R1G4 rows are printed and decode,
    // but no table explains G4, so it is not a packaging code. Packages: DBV = SOT-23 (5 pins), written SOT-25 as
    // the AP2112 document names the same outline; DYD = the 5-pin SOT-23 with a thermal pad (TLV755P: "SOT-23-5
    // (DYD) with thermal" pad, a footprint of its own), DQN = X2SON (4), DRV = WSON (6, 2 x 2 mm),
    // DSE = WSON (6, 1.5 x 1.5 mm), DCK = SC70 (5), DRL = SOT-5X3 (6). Operating junction temperature -40..125 C
    // in every document's recommended operating conditions.
    private static final String TI_REMOVABLE = "(?:[RTJ](?:M3|G4|1G4|3)?)$";
    private static final Map<String, String> TI_PACKAGE = Map.of("DBV", "SOT-25", "DYD", "SOT-25 thermal pad (DYD)",
            "DQN", "X2SON-4", "DRV", "WSON-6 (DRV)", "DSE", "WSON-6 (DSE)", "DCK", "SC70-5", "DRL", "SOT-5X3-6");

    /** The names of an addendum with the quantity letter and the named suffixes taken off (TI_REMOVABLE). */
    private static Set<String> tiBases(Set<String> printed) {
        Pattern removable = Pattern.compile(TI_REMOVABLE);
        Set<String> out = new java.util.HashSet<>(printed);
        printed.forEach(n -> out.add(removable.matcher(n).replaceFirst("")));
        return Set.copyOf(out);
    }

    /** A TI voltage code: 2 digits = d.d V, 3 digits = d.dd V; null for 01 (adjustable) when the table says so. */
    private static String tiVolts(String code, boolean adjustable01) {
        if (adjustable01 && code.equals("01")) {
            return null;
        }
        return code.charAt(0) + "." + code.substring(1);
    }

    private static Decoded tiLdo(String series, String code, boolean adjustable01, double amps, String pkgCode) {
        String v = tiVolts(code, adjustable01);
        String pkg = TI_PACKAGE.get(pkgCode);
        return v == null ? adjustable(series, Topology.LINEAR, Polarity.POSITIVE, amps, pkg, EXTENDED)
                : linearFixed(series, Polarity.POSITIVE, Double.parseDouble(v), amps, pkg, EXTENDED, null);
    }

    static {
        // TLV758P (tlv758p.pdf): 500 mA, adjustable only (01), "TLV758 xx(x)Pyyyz"; DBV, DRV.
        rule("TLV758(01)P(DBV|DRV)(?:[RTJ](?:G4)?)?", tiBases(VoltageRegulatorOrderables.TLV758P), TI_REMOVABLE,
                m -> tiLdo("TLV758P", m.group(1), true, 0.5, m.group(2)));
        // TLV755P (tlv755p.pdf): 500 mA, fixed, "TLV755xx(x)Pyyyz(M3)"; DBV, DQN, DRV, DYD.
        rule("TLV755(\\d{2,3})P(DBV|DQN|DRV|DYD)(?:[RT](?:M3|G4)?)?", tiBases(VoltageRegulatorOrderables.TLV755P),
                TI_REMOVABLE, m -> tiLdo("TLV755P", m.group(1), false, 0.5, m.group(2)));
        // TPS731 (tps731.pdf): 150 mA, "TPS731xx yyy z (M3)", xx = 01 adjustable (Table 8-1); DBV.
        rule("TPS731(\\d{2,3})(DBV)(?:[RT](?:M3|G4|1G4)?)?", tiBases(VoltageRegulatorOrderables.TPS731),
                TI_REMOVABLE, m -> tiLdo("TPS731", m.group(1), true, 0.15, m.group(2)));
        // TLV733P (tlv733p.pdf): 300 mA, fixed, "TLV733xx(x)Pyyyz(3)"; DBV, DQN.
        rule("TLV733(\\d{2,3})P(DBV|DQN)(?:[RT](?:3|G4)?)?", tiBases(VoltageRegulatorOrderables.TLV733P),
                TI_REMOVABLE, m -> tiLdo("TLV733P", m.group(1), false, 0.3, m.group(2)));
        // TLV700 (tlv700.pdf): 200 mA, fixed, "TLV700xx yyyz" (no P); DCK, DSE.
        rule("TLV700(\\d{2})(DCK|DSE)(?:[RT](?:G4)?)?", tiBases(VoltageRegulatorOrderables.TLV700),
                TI_REMOVABLE, m -> tiLdo("TLV700", m.group(1), false, 0.2, m.group(2)));
        // TLV62569 (tlv62569.pdf): 2 A synchronous buck, output adjustable from 0.6 V; the P versions have the
        // power good output (a pin of their own: a series of its own); DBV, DRL.
        rule("TLV62569(P)?(DBV|DRL)(?:[RT](?:G4)?)?", tiBases(VoltageRegulatorOrderables.TLV62569), TI_REMOVABLE,
                m -> buck(m.group(1) == null ? "TLV62569" : "TLV62569P", Kind.ADJUSTABLE, 0, 2.0,
                        TI_PACKAGE.get(m.group(2)), EXTENDED));
        // ---- Diodes Incorporated AP2127 (ordering information of AP2127.pdf), 300 mA, -40..85 C: N = SOT-23,
        // N3 = SOT-23-3, K = SOT-23-5, R = SOT-89; ADJ and 1.0 to 4.75 V; TRG1 is dropped by PackagingSuffix.
        rule("AP2127(N3|N|K|R)-(ADJ|\\d\\.\\d{1,2})", VoltageRegulatorOrderables.AP2127, null, m -> {
            String pkg = switch (m.group(1)) {
                case "N" -> "SOT-23";
                case "N3" -> "SOT-23-3";
                case "K" -> "SOT-25";   // the table's SOT-23-5, the outline the AP2112 document calls SOT-25
                default -> "SOT-89";
            };
            return m.group(2).equals("ADJ") ? adjustable("AP2127", Topology.LINEAR, Polarity.POSITIVE, 0.3, pkg, "-40..85")
                    : linearFixed("AP2127", Polarity.POSITIVE, Double.parseDouble(m.group(2)), 0.3, pkg, "-40..85", null);
        });
        // ---- onsemi NCP115 (ordering information of ncp115-d.pdf), 300 mA with active discharge: A = normal and
        // C = slow slew rate (two descriptions in the table: two series), MX = XDFN4, SN = TSOP-5; three voltage
        // digits (105 = 1.05 V); electrical characteristics for -40..85 C. The T1G / T2G / TBG / TCG endings are
        // part of the printed names.
        rule("NCP115(A|C)(MX|SN)(\\d{3})(T1G|T2G|TBG|TCG)", VoltageRegulatorOrderables.NCP115, null, m ->
                linearFixed("NCP115" + m.group(1), Polarity.POSITIVE,
                        Double.parseDouble(m.group(3).charAt(0) + "." + m.group(3).substring(1)), 0.3,
                        m.group(2).equals("MX") ? "XDFN4" : "TSOP-5", "-40..85", null));
    }

    private static Decoded fixedOrAdjustable1117(String series, String volts, String pkg, String temp) {
        if (volts == null || volts.equals("ADJ")) {
            return adjustable(series, Topology.LINEAR, Polarity.POSITIVE, 0.8, pkg, temp);
        }
        return linearFixed(series, Polarity.POSITIVE, Double.parseDouble(volts), 0.8, pkg, temp, null);
    }

    private VoltageRegulatorPartNumberDecoder() {
    }

    /**
     * Decodes the part number (case and surrounding blanks ignored, packaging codes of cited tables removed).
     * Never null; {@link Decoded#EMPTY} when the part number is not an ordering code or device name of a listed
     * document.
     */
    public static Decoded decode(String mpn) {
        if (mpn == null || mpn.isBlank()) {
            return Decoded.EMPTY;
        }
        String normalised = PackagingSuffix.base(mpn.trim().toUpperCase(Locale.ROOT));
        if (normalised == null) {
            return Decoded.EMPTY;
        }
        normalised = normalised.trim().toUpperCase(Locale.ROOT);
        for (Rule rule : RULES) {
            Matcher m = rule.pattern().matcher(normalised);
            if (m.matches() && rule.accepts(normalised)) {
                return rule.decoder().apply(m);
            }
        }
        return Decoded.EMPTY;
    }
}
