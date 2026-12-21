package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the function, ratings and package of a diode from its part number.
 *
 * <p>Only type numbers that a manufacturer document lists are decoded, and only with an ordering suffix that the
 * same family's documents list. Every table below names its document. Anything else gives
 * {@link Decoded#EMPTY}: unknown, never a guess and never a default.</p>
 *
 * <p>The current figure is the continuous or average forward current the cited document rates the part for.
 * Vendors rate the same type number under different conditions, so the figure is the cited document's, not a
 * universal one.</p>
 *
 * <p>Not decoded (no manufacturer document could be read for them, or the document does not settle it):
 * BAV/BAS/BAW, BAT41, BAT85 and other BAT types, SS/SB/SR/MBR Schottky rectifiers, FR10x, MUR15xx and larger, BZX79,
 * BZX384, BZT52, the hyphenated BZX84-C form, 1N47xx without the A and 1N52xx without the B or C (the Vishay
 * documents list only the graded ordering codes),
 * the surface-mount 1N4148W variants, 1N914A/B and 1N4448, and every ordering suffix not listed here.</p>
 */
final class DiodePartNumberDecoder {

    /** What a diode is for. Two diodes of different function are not interchangeable. */
    enum Function { SIGNAL, RECTIFIER, ULTRAFAST_RECTIFIER, SCHOTTKY, ZENER }

    /**
     * One decoded diode. Either every field is present or the value is {@link #EMPTY}.
     *
     * @param function    what the diode is for
     * @param volts       repetitive peak reverse voltage, or the nominal zener voltage for a zener
     * @param milliamps   continuous or average forward current in mA; empty for a zener
     * @param milliwatts  total power dissipation in mW for a zener; empty otherwise
     * @param packageName case name and, for a three-pin package, the circuit configuration
     * @param tolerancePercent zener voltage tolerance grade in percent (2 or 5); empty for every other diode
     * @param ratingSet   the type number, for the types whose document prints electrical limits (forward voltage) that
     *                    differ between the type numbers of one family (BAT42, BAT43); empty otherwise. Two parts with
     *                    different rating sets are not interchangeable although the decoded ratings are equal.
     */
    record Decoded(Optional<Function> function, Optional<Double> volts, Optional<Integer> milliamps,
                   Optional<Integer> milliwatts, Optional<String> packageName, Optional<Double> tolerancePercent,
                   Optional<String> ratingSet) {

        static final Decoded EMPTY = new Decoded(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

        boolean isEmpty() {
            return function.isEmpty();
        }
    }

    static final String DO_41 = "DO-41";
    static final String DO_35 = "DO-35";
    static final String DO_15 = "DO-15";
    static final String DO_201AD = "DO-201AD";
    static final String TO_220AC = "TO-220AC";
    static final String SOT_23 = "SOT-23";

    /** A family of type numbers with fixed ratings: base type number to voltage, and the suffixes its documents list. */
    private record Family(Function function, Map<String, Double> voltsByBase, int milliamps, String packageName,
                          Set<String> suffixes) {
    }

    // ---- Ordering suffixes, each from the ordering table of the document cited at the family that uses it ----

    /** onsemi axial parts: G = Pb-free, RL = tape and reel. */
    private static final Set<String> ONSEMI_AXIAL = Set.of("", "G", "RL", "RLG");
    /** onsemi adds FFG (fan-fold box) for 1N4006, 1N4007 and MUR460; accepted for the whole family. */
    private static final Set<String> ONSEMI_AXIAL_FF = Set.of("", "G", "RL", "RLG", "FFG");
    /** Vishay General Semiconductor: "-E3/54" (reel) and "-E3/73" (ammo). */
    private static final Set<String> VISHAY_E3 = Set.of("-E3/54", "-E3/73");
    /** Diodes Incorporated axial parts: "-T" = tape and reel. */
    private static final Set<String> DIODES_T = Set.of("-T");
    /** Vishay Semiconductors small-signal and zener parts: "-TR" (reel) and "-TAP" (ammo). */
    private static final Set<String> VISHAY_TR = Set.of("", "-TR", "-TAP");

    /** Types whose document gives limits that differ from their family neighbours' (see {@link Decoded#ratingSet()}). */
    private static final Set<String> RATING_SET_TYPES = Set.of("BAT42", "BAT43");

    private static final Family[] FAMILIES = {
            // Standard recovery rectifiers 1N4001..1N4007: VRRM 50/100/200/400/600/800/1000 V, IO 1.0 A, DO-41.
            // onsemi 1N4001/D rev. 18: https://www.onsemi.com/pdf/datasheet/1n4001-d.pdf (ratings; G, RL, RLG, FFG)
            // Vishay 1N4001..1N4007: https://www.vishay.com/docs/88503/1n4001.pdf (same ratings; -E3/54, -E3/73)
            // Diodes Inc. 1N4001-1N4007: https://www.diodes.com/assets/Datasheets/ds28002.pdf (-T)
            new Family(Function.RECTIFIER, volts("1N4001", 50, "1N4002", 100, "1N4003", 200, "1N4004", 400,
                    "1N4005", 600, "1N4006", 800, "1N4007", 1000), 1000, DO_41,
                    union(ONSEMI_AXIAL_FF, VISHAY_E3, DIODES_T)),

            // Standard recovery rectifiers 1N5400..1N5408: IF(AV) 3.0 A, DO-201AD.
            // Vishay 1N5400..1N5408: https://www.vishay.com/docs/88516/1n5400.pdf
            //   VRRM 50/100/200/300/400/500/600/800/1000 V; -E3/54, -E3/73
            // onsemi 1N5400/D: https://www.onsemi.com/pdf/datasheet/1n5400-d.pdf (same values, no 1N5403/1N5405; G, RLG)
            new Family(Function.RECTIFIER, volts("1N5400", 50, "1N5401", 100, "1N5402", 200, "1N5403", 300,
                    "1N5404", 400, "1N5405", 500, "1N5406", 600, "1N5407", 800, "1N5408", 1000), 3000, DO_201AD,
                    union(ONSEMI_AXIAL, VISHAY_E3)),

            // Standard recovery rectifiers RL201..RL207: VRRM 50/100/200/400/600/800/1000 V, IF(AV) 2 A, DO-15.
            // Micro Commercial Components RL201 THRU RL207:
            //   https://www.mccsemi.com/pdf/Products/RL201-RL207(DO-15).pdf (-TP reel, -AP ammo, -BP bulk)
            // Same voltages as 1N4001..1N4007, but twice the current in a larger body: not the same part.
            new Family(Function.RECTIFIER, volts("RL201", 50, "RL202", 100, "RL203", 200, "RL204", 400,
                    "RL205", 600, "RL206", 800, "RL207", 1000), 2000, DO_15, Set.of("", "-TP", "-AP", "-BP")),

            // Schottky rectifiers 1N5817/1N5818/1N5819: VRRM 20/30/40 V, IO 1.0 A, DO-41.
            // onsemi 1N5817/D: https://www.onsemi.com/pdf/datasheet/1n5817-d.pdf (G, RL, RLG)
            // Vishay 1N5817..1N5819: https://www.vishay.com/docs/88525/1n5817.pdf (-E3/54, -E3/73)
            // Diodes Inc. 1N5817-1N5819: https://www.diodes.com/assets/Datasheets/ds23001.pdf (-T)
            new Family(Function.SCHOTTKY, volts("1N5817", 20, "1N5818", 30, "1N5819", 40), 1000, DO_41,
                    union(ONSEMI_AXIAL, VISHAY_E3, DIODES_T)),

            // Schottky rectifiers 1N5820/1N5821/1N5822: VRRM 20/30/40 V, IO 3.0 A, case 267-05 (DO-201AD).
            // onsemi 1N5820/D: https://www.onsemi.com/pdf/datasheet/1n5820-d.pdf (G, RL, RLG)
            new Family(Function.SCHOTTKY, volts("1N5820", 20, "1N5821", 30, "1N5822", 40), 3000, DO_201AD,
                    ONSEMI_AXIAL),

            // Small-signal Schottky BAT42 and BAT43: VRRM 30 V, forward continuous current 200 mA, DO-35.
            // Vishay BAT42, BAT43: https://www.vishay.com/docs/85660/bat42.pdf (-TR, -TAP)
            // The same document gives them different forward-voltage limits (BAT42 VF 400 mV at 10 mA, BAT43 VF
            // 330 mV max at 2 mA), so each is its own rating set ({@link #RATING_SET_TYPES}).
            new Family(Function.SCHOTTKY, volts("BAT42", 30, "BAT43", 30), 200, DO_35, VISHAY_TR),

            // Small-signal Schottky BAT46: VRRM 100 V, forward continuous current 150 mA, DO-35.
            // Vishay BAT46: https://www.vishay.com/docs/85662/bat46.pdf (-TR, -TAP)
            new Family(Function.SCHOTTKY, volts("BAT46", 100), 150, DO_35, VISHAY_TR),

            // Small-signal Schottky BAT48: VRRM 40 V, continuous forward current 350 mA, DO-35 (order code BAT48RL).
            // STMicroelectronics BAT48: https://www.st.com/resource/en/datasheet/bat48.pdf
            new Family(Function.SCHOTTKY, volts("BAT48", 40), 350, DO_35, Set.of("", "RL")),

            // Ultrafast rectifiers MUR105..MUR160: VRRM 50/100/150/200/300/400/600 V, IF(AV) 1.0 A, case 59 (DO-41).
            // onsemi MUR120/D: https://www.onsemi.com/pdf/datasheet/mur120-d.pdf (G, RL, RLG)
            // MUR180E / MUR1100E: VRRM 800 / 1000 V, IF(AV) 1.0 A, case 59.
            // onsemi MUR180E/D: https://www.onsemi.com/pdf/datasheet/mur180e-d.pdf
            // The digits are not a code: MUR1100E is 1 A 1000 V and MUR1520 is 15 A 200 V, so only listed types decode.
            new Family(Function.ULTRAFAST_RECTIFIER, volts("MUR105", 50, "MUR110", 100, "MUR115", 150, "MUR120", 200,
                    "MUR130", 300, "MUR140", 400, "MUR160", 600, "MUR180E", 800, "MUR1100E", 1000), 1000, DO_41,
                    ONSEMI_AXIAL),

            // Ultrafast rectifiers MUR405..MUR460: VRRM 50/100/150/200/400/600 V, IF(AV) 4.0 A, case 267 (DO-201AD).
            // onsemi MUR420/D: https://www.onsemi.com/pdf/datasheet/mur420-d.pdf (G, RLG, MUR460FFG)
            new Family(Function.ULTRAFAST_RECTIFIER, volts("MUR405", 50, "MUR410", 100, "MUR415", 150, "MUR420", 200,
                    "MUR440", 400, "MUR460", 600), 4000, DO_201AD, ONSEMI_AXIAL_FF),

            // Ultrafast rectifiers MUR805..MUR860: VRRM 50/100/150/200/400/600 V, IF(AV) 8.0 A, TO-220AC.
            // onsemi MUR820/D: https://www.onsemi.com/pdf/datasheet/mur820-d.pdf (G)
            new Family(Function.ULTRAFAST_RECTIFIER, volts("MUR805", 50, "MUR810", 100, "MUR815", 150, "MUR820", 200,
                    "MUR840", 400, "MUR860", 600), 8000, TO_220AC, Set.of("", "G")),

            // Ultrafast rectifiers UF4001..UF4007: VRRM 50/100/200/400/600/800/1000 V, IF(AV) 1.0 A, DO-41.
            // Vishay UF4001..UF4007: https://www.vishay.com/docs/88755/uf4001.pdf (-E3/54, -E3/73)
            new Family(Function.ULTRAFAST_RECTIFIER, volts("UF4001", 50, "UF4002", 100, "UF4003", 200, "UF4004", 400,
                    "UF4005", 600, "UF4006", 800, "UF4007", 1000), 1000, DO_41, union(Set.of(""), VISHAY_E3)),

            // Small-signal diodes 1N914 and 1N4148: one data sheet, the same maximum ratings for both:
            // VRRM 100 V, average rectified forward current 200 mA, DO-35.
            // onsemi 1N91x, 1N4x48: https://www.onsemi.com/pdf/datasheet/1n914-d.pdf
            //   (1N914, 1N914-T50A, 1N914TR, 1N4148, 1N4148TA, 1N4148-T26A, 1N4148-T50A, 1N4148TR, 1N4148-T50R)
            // Vishay 1N4148: https://www.vishay.com/docs/81857/1n4148.pdf (1N4148-TAP, 1N4148TR)
            // Vishay 1N914: https://www.vishay.com/docs/85622/1n914.pdf (1N914TR, 1N914TAP)
            // 1N914A, 1N914B and 1N4448 have other forward-voltage limits and are not decoded.
            new Family(Function.SIGNAL, volts("1N914", 100, "1N4148", 100), 200, DO_35,
                    Set.of("", "TR", "TA", "TAP", "-TAP", "-T26A", "-T50A", "-T50R")),
    };

    /**
     * Schottky pairs BAT54 / BAT54A / BAT54C / BAT54S: VRRM 30 V, IO 200 mA, SOT-23. The letter is the circuit:
     * none = single, A = common anode, C = common cathode, S = series. The four do not replace each other.
     * Diodes Inc. BAT54 /A /C /S: https://www.diodes.com/assets/Datasheets/ds11005.pdf (-7-F, -13-F)
     * onsemi BAT54SLT1/D (series pair, 30 V, 200 mA, SOT-23): https://www.onsemi.com/pdf/datasheet/bat54slt1-d.pdf
     */
    private static final Pattern BAT54 = Pattern.compile("BAT54([ACS]?)(|-7-F|-13-F)");
    private static final String BAT54S_ONSEMI = "BAT54SLT1G";

    // ---- Zener diodes: the type number gives the nominal zener voltage ----

    /** A zener series whose type number is a registered number looked up in a table. */
    private record ZenerTable(Pattern pattern, Map<String, Double> voltsByNumber, int milliwatts, String packageName,
                              Map<String, Double> toleranceByGrade) {
    }

    private static final ZenerTable[] ZENER_TABLES = {
            // 1N4728A..1N4761A: 3.3 V to 75 V, Ptot 1300 mW, DO-41. The table is the document's, entry by entry.
            // Vishay 1N4728A to 1N4761A: https://www.vishay.com/docs/85816/1n4728a.pdf (-TR, -TAP)
            // The document lists only the A types (5 %), so the number without the A is not decoded.
            new ZenerTable(Pattern.compile("(1N47\\d\\d)(A)(|-TR|-TAP)"), volts(
                    "1N4728", 3.3, "1N4729", 3.6, "1N4730", 3.9, "1N4731", 4.3, "1N4732", 4.7, "1N4733", 5.1,
                    "1N4734", 5.6, "1N4735", 6.2, "1N4736", 6.8, "1N4737", 7.5, "1N4738", 8.2, "1N4739", 9.1,
                    "1N4740", 10, "1N4741", 11, "1N4742", 12, "1N4743", 13, "1N4744", 15, "1N4745", 16,
                    "1N4746", 18, "1N4747", 20, "1N4748", 22, "1N4749", 24, "1N4750", 27, "1N4751", 30,
                    "1N4752", 33, "1N4753", 36, "1N4754", 39, "1N4755", 43, "1N4756", 47, "1N4757", 51,
                    "1N4758", 56, "1N4759", 62, "1N4760", 68, "1N4761", 75), 1300, DO_41, Map.of("A", 5.0)),

            // 1N5221..1N5267 (suffix B = 5 %, C = 2 %): 2.4 V to 75 V, Ptot 500 mW, DO-35. The grade letter is
            // read and compared; the number without a grade letter is not in the ordering code and is not decoded.
            // Vishay 1N5221 to 1N5267: https://www.vishay.com/docs/85588/1n5221.pdf (-TR, -TAP)
            new ZenerTable(Pattern.compile("(1N52\\d\\d)([BC])(|-TR|-TAP)"), volts(
                    "1N5221", 2.4, "1N5222", 2.5, "1N5223", 2.7, "1N5224", 2.8, "1N5225", 3.0, "1N5226", 3.3,
                    "1N5227", 3.6, "1N5228", 3.9, "1N5229", 4.3, "1N5230", 4.7, "1N5231", 5.1, "1N5232", 5.6,
                    "1N5233", 6.0, "1N5234", 6.2, "1N5235", 6.8, "1N5236", 7.5, "1N5237", 8.2, "1N5238", 8.7,
                    "1N5239", 9.1, "1N5240", 10, "1N5241", 11, "1N5242", 12, "1N5243", 13, "1N5244", 14,
                    "1N5245", 15, "1N5246", 16, "1N5247", 17, "1N5248", 18, "1N5249", 19, "1N5250", 20,
                    "1N5251", 22, "1N5252", 24, "1N5253", 25, "1N5254", 27, "1N5255", 28, "1N5256", 30,
                    "1N5257", 33, "1N5258", 36, "1N5259", 39, "1N5260", 43, "1N5261", 47, "1N5262", 51,
                    "1N5263", 56, "1N5264", 60, "1N5265", 62, "1N5266", 68, "1N5267", 75), 500, DO_35, Map.of("B", 5.0, "C", 2.0)),
    };

    /**
     * A zener series whose type number spells the voltage: digits are volts and "V" stands for the decimal point
     * ("5V1" = 5.1 V, "12" = 12 V). Only the nominal voltages the series' document lists are accepted.
     */
    private record ZenerSeries(Pattern pattern, Set<String> codes, int milliwatts, String packageName,
                               Map<String, Double> toleranceByGrade) {
    }

    /** The voltage codes 2V4 to 75 as the BZX55, BZX84 and BZX85 tables print them. */
    private static final String[] VOLTAGE_CODES = {
            "2V4", "2V7", "3V0", "3V3", "3V6", "3V9", "4V3", "4V7", "5V1", "5V6", "6V2", "6V8", "7V5", "8V2", "9V1",
            "10", "11", "12", "13", "15", "16", "18", "20", "22", "24", "27", "30", "33", "36", "39", "43", "47",
            "51", "56", "62", "68", "75"};

    private static final ZenerSeries[] ZENER_SERIES = {
            // BZX55B (2 %) and BZX55C (5 %) 2V4..75: Ptot 500 mW, DO-35. The document prints the limits (B: 2.35 to
            // 2.45 V at 2V4; C: 2.28 to 2.56 V), not a percentage; the grade percentages are the nominal ones.
            // Vishay BZX55-Series: https://www.vishay.com/docs/85604/bzx55.pdf (-TR, -TAP)
            new ZenerSeries(Pattern.compile("BZX55([BC])(\\d+V\\d|\\d\\d)(|-TR|-TAP)"), codes(0, 37), 500, DO_35,
                    Map.of("B", 2.0, "C", 5.0)),

            // BZX85C 3V3..75: Ptot 1300 mW, DO-41.
            // Vishay BZX85: https://www.vishay.com/docs/85607/bzx85.pdf (-TR, -TAP)
            new ZenerSeries(Pattern.compile("BZX85(C)(\\d+V\\d|\\d\\d)(|-TR|-TAP)"), codes(3, 37), 1300, DO_41,
                    Map.of("C", 5.0)),

            // BZX84CxxxLT1G (5 %) 2V4..75: 250 mW on FR-5 board, SOT-23. LT1 is the older form the same document
            // still prints for some types.
            // onsemi BZX84C2V4LT1/D: https://www.onsemi.com/pdf/datasheet/bzx84c2v4lt1-d.pdf
            new ZenerSeries(Pattern.compile("BZX84(C)(\\d+V\\d|\\d\\d)(LT1|LT1G)"), codes(0, 37), 250, SOT_23,
                    Map.of("C", 5.0)),

            // BZX84BxxxLT1G (2 %, "Tight Tolerance Series"): the same document lists these seventeen voltages only.
            new ZenerSeries(Pattern.compile("BZX84(B)(\\d+V\\d|\\d\\d)(LT1G)"), Set.of("3V3", "4V7", "5V1", "5V6",
                    "6V2", "6V8", "7V5", "8V2", "9V1", "10", "12", "15", "16", "18", "22", "24", "27"), 250, SOT_23,
                    Map.of("B", 2.0)),

            // BZX84C2V4..BZX84C51, the type number alone or with -7-F / -13-F: SOT23.
            // Diodes Inc. BZX84C2V4 - BZX84C51: https://www.diodes.com/assets/Datasheets/ds18001.pdf
            // Diodes Inc. rates its parts at 350 mW and onsemi at 250 mW, under different mounting conditions. It is
            // one type number, so the lower documented figure is used for both.
            new ZenerSeries(Pattern.compile("BZX84(C)(\\d+V\\d|\\d\\d)(|-7-F|-13-F)"), codes(0, 33), 250, SOT_23,
                    Map.of("C", 5.0)),
    };

    private DiodePartNumberDecoder() {
    }

    static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(Locale.ROOT);
        if (s.isEmpty()) {
            return Decoded.EMPTY;
        }
        for (Family family : FAMILIES) {
            for (Map.Entry<String, Double> e : family.voltsByBase().entrySet()) {
                String base = e.getKey();
                if (s.startsWith(base) && family.suffixes().contains(s.substring(base.length()))) {
                    Decoded d = rated(family.function(), e.getValue(), family.milliamps(), family.packageName());
                    return RATING_SET_TYPES.contains(base)
                            ? new Decoded(d.function(), d.volts(), d.milliamps(), d.milliwatts(), d.packageName(),
                                    Optional.empty(), Optional.of(base))
                            : d;
                }
            }
        }
        Matcher bat54 = BAT54.matcher(s);
        if (bat54.matches()) {
            return rated(Function.SCHOTTKY, 30, 200, SOT_23 + " " + bat54Circuit(bat54.group(1)));
        }
        if (s.equals(BAT54S_ONSEMI)) {
            return rated(Function.SCHOTTKY, 30, 200, SOT_23 + " " + bat54Circuit("S"));
        }
        for (ZenerTable table : ZENER_TABLES) {
            Matcher m = table.pattern().matcher(s);
            if (m.matches()) {
                Double volts = table.voltsByNumber().get(m.group(1));
                return volts == null ? Decoded.EMPTY
                        : zener(volts, table.milliwatts(), table.packageName(), table.toleranceByGrade().get(m.group(2)));
            }
        }
        for (ZenerSeries series : ZENER_SERIES) {
            Matcher m = series.pattern().matcher(s);
            if (m.matches()) {
                String code = m.group(2);
                return series.codes().contains(code)
                        ? zener(Double.parseDouble(code.replace('V', '.')), series.milliwatts(), series.packageName(),
                                series.toleranceByGrade().get(m.group(1)))
                        : Decoded.EMPTY;
            }
        }
        return Decoded.EMPTY;
    }

    private static String bat54Circuit(String letter) {
        return switch (letter) {
            case "A" -> "common anode";
            case "C" -> "common cathode";
            case "S" -> "series";
            default -> "single";
        };
    }

    private static Decoded rated(Function function, double volts, int milliamps, String packageName) {
        return new Decoded(Optional.of(function), Optional.of(volts), Optional.of(milliamps), Optional.empty(),
                Optional.of(packageName), Optional.empty(), Optional.empty());
    }

    private static Decoded zener(double volts, int milliwatts, String packageName, double tolerancePercent) {
        return new Decoded(Optional.of(Function.ZENER), Optional.of(volts), Optional.empty(),
                Optional.of(milliwatts), Optional.of(packageName), Optional.of(tolerancePercent), Optional.empty());
    }

    private static Set<String> codes(int from, int to) {
        return Set.of(java.util.Arrays.copyOfRange(VOLTAGE_CODES, from, to));
    }

    @SafeVarargs
    private static Set<String> union(Set<String>... sets) {
        Set<String> out = new java.util.LinkedHashSet<>();
        for (Set<String> set : sets) {
            out.addAll(set);
        }
        return Set.copyOf(out);
    }

    /** Builds an ordered map from alternating type number and voltage arguments. */
    private static Map<String, Double> volts(Object... pairs) {
        Map<String, Double> out = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            out.put((String) pairs[i], ((Number) pairs[i + 1]).doubleValue());
        }
        return out;
    }
}
