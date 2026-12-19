package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the resistance and the case size from a chip resistor part number.
 *
 * <p>Only the numbering schemes decoded explicitly are recognised: Vishay {@code CRCW}, Yageo {@code RC} and
 * Panasonic {@code ERJ} part numbers, and bare RKM values such as {@code 4K7} or {@code 100R}. Anything else
 * gives an empty result. The extractor never guesses a value from the first number it finds, and a bare string
 * of digits is never read as a value (it is as likely to be a case size or a part number fragment).</p>
 *
 * <p>Value notations:</p>
 * <ul>
 *   <li>RKM code: the letter {@code R}, {@code K} or {@code M} marks the decimal point and the multiplier
 *       (ohm, kilo-ohm, mega-ohm): {@code 4K7} = 4700, {@code 10K0} = 10000, {@code 100R} = 100,
 *       {@code R047} = 0.047, {@code 1M} = 1000000.</li>
 *   <li>EIA code of 3 or 4 digits, Panasonic ERJ only: all digits but the last are the mantissa, the last is the
 *       power of ten: {@code 103} = 10000, {@code 1002} = 10000.</li>
 * </ul>
 * Sources: Vishay CRCW datasheets (dcrcwe3, crcw0201e3, crcw01005e3), Yageo RC_GROUP_51 datasheet,
 * Panasonic ERJ datasheets (AOA0000C301, C304, C313).
 */
public final class ResistorValueExtractor {

    private static final String RKM = "(?:\\d+[RKM]\\d*|[RKM]\\d+)";

    /** Vishay CRCW: CRCW + 4-digit case size + value (RKM code or 0000) + tolerance letter. */
    private static final Pattern VISHAY_CRCW =
            Pattern.compile("^CRCW(\\d{4})(" + RKM + "|0000)(?<tol>[A-Z])");

    /** Yageo RC: RC + case size + tolerance and packaging letters + dash + 2-digit reel code + value + suffix. */
    private static final Pattern YAGEO_RC =
            Pattern.compile("^RC(\\d{4})(?<tol>[A-Z])[A-Z]?-\\d{2}(" + RKM + ")[A-Z]*$");

    /**
     * Panasonic ERJ: ERJ + size + series letters + 3 or 4 digit EIA code or RKM code + suffix letter.
     * The series letters are matched lazily so that a value starting with R (ERJ2BWGR047X = 47 mohm)
     * is not swallowed by them.
     */
    private static final Pattern PANASONIC_ERJ =
            Pattern.compile("^ERJ-?(\\d{1,2}|P\\d{2})(?<series>[A-Z]{2,4}?)(" + RKM + "|\\d{3,4})[A-Z]?$");

    /** Panasonic ERJ size codes, from the datasheets (ERJ2 = 0402, ERJ3 = 0603, ERJ6 = 0805, ERJ8 = 1206). */
    private static final Map<String, String> PANASONIC_SIZES =
            Map.of("2", "0402", "3", "0603", "6", "0805", "8", "1206");

    /** Panasonic ERJ size codes whose "Explanation of part numbers" the two cited documents print (1, 2, 3, 6, 8, 12, 14). */
    private static final java.util.Set<String> PANASONIC_TOLERANCE_SERIES =
            java.util.Set.of("1", "2", "3", "6", "8", "12", "14");
    private static final Map<String, Double> VISHAY_TOLERANCE = Map.of("F", 1.0, "J", 5.0);
    private static final Map<String, Double> YAGEO_TOLERANCE = Map.of("F", 1.0, "J", 5.0);
    private static final Map<String, Double> PANASONIC_TOLERANCE = Map.of("D", 0.5, "F", 1.0, "J", 5.0);

    /** A bare value: an RKM code with at least one digit, a leading R with at most three digits. */
    private static final Pattern BARE_RKM = Pattern.compile("^(?:\\d+[RKM]\\d*|R\\d{1,3}|[KM]\\d+)$");
    private static final Pattern RKM_CODE = Pattern.compile("^(\\d*)([RKM])(\\d*)$");
    private static final Pattern EIA_CODE = Pattern.compile("^\\d{3,4}$");

    private ResistorValueExtractor() {
    }

    /** Resistance in ohms from a part number or a bare RKM value, or empty if the format is not recognised. */
    public static OptionalDouble ohms(String input) {
        String s = clean(input);
        if (s == null) {
            return OptionalDouble.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.find()) {
            return decode(m.group(2));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return decode(m.group(3));
        }
        m = PANASONIC_ERJ.matcher(s);
        if (m.matches()) {
            return decode(m.group(3));
        }
        if (BARE_RKM.matcher(s).matches()) {
            return decode(s);
        }
        return OptionalDouble.empty();
    }

    /**
     * Tolerance of the resistance in percent, read from the tolerance letter of the part number, or empty. Only the
     * letters that a numbering document lists are read; any other letter (a jumper code, a tolerance this class has
     * no document for) is empty, never a guess. A bare value has no tolerance.
     *
     * <ul>
     *   <li>Vishay CRCW, letter after the value: F = 1 %, J = 5 % (Z = jumper is not a tolerance).
     *       https://www.vishay.com/docs/20035/dcrcwe3.pdf, "Part numbering" (tolerance column).</li>
     *   <li>Yageo RC, first letter after the size: F = 1 %, J = 5 %.
     *       https://izoteh.perm.ru/GoodsRes/110715_6447.pdf, "Yageo ordering code" (1) TOLERANCE.</li>
     *   <li>Panasonic ERJ, last series letter before the value: D = 0.5 % (ERJ 1R/2R/3R/6R), F = 1 %
     *       (ERJ 1GN/2RK/3EK/6EN/14N/12N ...), J = 5 % (ERJ 1GJ/2GE/3GE/6GE ...). Only for the size codes of
     *       the series the two documents explain ({@link #PANASONIC_TOLERANCE_SERIES}).
     *       https://docs.rs-online.com/7dc0/A700000015191638.pdf (D, F) and
     *       https://www.farnell.com/datasheets/3928847.pdf (J), "Explanation of part numbers".</li>
     * </ul>
     */
    public static OptionalDouble tolerancePercent(String input) {
        String s = clean(input);
        if (s == null) {
            return OptionalDouble.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.find()) {
            return lookup(VISHAY_TOLERANCE, m.group("tol"));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return lookup(YAGEO_TOLERANCE, m.group("tol"));
        }
        m = PANASONIC_ERJ.matcher(s);
        if (m.matches() && PANASONIC_TOLERANCE_SERIES.contains(m.group(1))) {
            String series = m.group("series");
            return lookup(PANASONIC_TOLERANCE, series.substring(series.length() - 1));
        }
        return OptionalDouble.empty();
    }

    private static OptionalDouble lookup(Map<String, Double> table, String letter) {
        Double v = table.get(letter);
        return v == null ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    /** Imperial case size (0402, 0603, ...) from a recognised part number, or empty. */
    public static Optional<String> caseSize(String input) {
        String s = clean(input);
        if (s == null) {
            return Optional.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.find()) {
            return Optional.of(m.group(1));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return Optional.of(m.group(1));
        }
        m = PANASONIC_ERJ.matcher(s);
        if (m.matches()) {
            return Optional.ofNullable(PANASONIC_SIZES.get(m.group(1)));
        }
        return Optional.empty();
    }

    /** Upper-cased input without units or blanks. Null if empty or if it uses milli ("10m"), which is not decoded. */
    private static String clean(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.matches(".*\\dm.*")) {
            return null; // lower-case m after a digit is milli, not mega; upper-casing it would give mega
        }
        String s = trimmed.toUpperCase().replace("Ω", "").replace("OHMS", "").replace("OHM", "").replaceAll("\\s+", "");
        return s.isEmpty() ? null : s;
    }

    /** Decodes an RKM code, or a 3 or 4 digit EIA code. */
    private static OptionalDouble decode(String code) {
        Matcher rkm = RKM_CODE.matcher(code);
        if (rkm.matches() && !(rkm.group(1) + rkm.group(3)).isEmpty()) {
            String whole = rkm.group(1).isEmpty() ? "0" : rkm.group(1);
            String fraction = rkm.group(3).isEmpty() ? "0" : rkm.group(3);
            double multiplier = switch (rkm.group(2)) {
                case "K" -> 1_000.0;
                case "M" -> 1_000_000.0;
                default -> 1.0;
            };
            return OptionalDouble.of(Double.parseDouble(whole + "." + fraction) * multiplier);
        }
        if (EIA_CODE.matcher(code).matches()) {
            int mantissaDigits = code.length() - 1;
            double mantissa = Double.parseDouble(code.substring(0, mantissaDigits));
            return OptionalDouble.of(mantissa * Math.pow(10, code.charAt(mantissaDigits) - '0'));
        }
        return OptionalDouble.empty();
    }
}
