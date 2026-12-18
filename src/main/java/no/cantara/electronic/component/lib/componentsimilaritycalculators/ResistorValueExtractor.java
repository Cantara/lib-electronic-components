package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the resistance value, in ohms, from a chip resistor part number or from a bare value string.
 *
 * <p>Only formats that are decoded explicitly are recognised: Vishay {@code CRCW}, Yageo {@code RC} and
 * Panasonic {@code ERJ} part numbers, and bare values such as {@code 4K7}, {@code 100R} or {@code 10K}.
 * Any other input gives an empty result. The extractor never guesses a value from the first number it finds.</p>
 *
 * <p>Value notations:</p>
 * <ul>
 *   <li>RKM code: the letter {@code R}, {@code K} or {@code M} marks the decimal point and the multiplier
 *       (ohm, kilo-ohm, mega-ohm): {@code 4K7} = 4700, {@code 10K0} = 10000, {@code 100R} = 100,
 *       {@code R100} = 0.1, {@code 1M} = 1000000.</li>
 *   <li>EIA code of 3 or 4 digits: all digits but the last are the mantissa, the last is the power of ten:
 *       {@code 103} = 10000, {@code 1002} = 10000, {@code 1003} = 100000.</li>
 * </ul>
 */
public final class ResistorValueExtractor {

    private static final String RKM = "(?:\\d+[RKM]\\d*|[RKM]\\d+)";

    /** Vishay CRCW: CRCW + 4-digit case size + value (RKM code or 0000) + tolerance letter. */
    private static final Pattern VISHAY_CRCW =
            Pattern.compile("^CRCW\\d{4}(" + RKM + "|0000)(?=[A-Z])");

    /** Yageo RC: RC + case size + tolerance and packaging letters + dash + 2-digit packaging code + value + suffix. */
    private static final Pattern YAGEO_RC =
            Pattern.compile("^RC\\d{4}[A-Z]{1,2}-\\d{2}(" + RKM + ")[A-Z]*$");

    /** Panasonic ERJ: ERJ + size + series letters + 3 or 4 digit EIA code or RKM code + suffix letter. */
    private static final Pattern PANASONIC_ERJ =
            Pattern.compile("^ERJ-?(?:\\d{1,2}|P\\d{2})[A-Z]{2,4}(" + RKM + "|\\d{3,4})[A-Z]?$");

    /** Standard chip resistor case size codes. As a bare string they are not read as EIA value codes. */
    private static final Set<String> CASE_SIZES =
            Set.of("0100", "0201", "0402", "0603", "0805", "1206", "1210", "1218", "1812", "2010", "2512");

    private static final Pattern RKM_CODE = Pattern.compile("^(\\d*)([RKM])(\\d*)$");
    private static final Pattern EIA_CODE = Pattern.compile("^\\d{3,4}$");

    private ResistorValueExtractor() {
    }

    /**
     * Resistance in ohms from a part number or a bare value, or empty if the format is not recognised.
     */
    public static OptionalDouble ohms(String input) {
        if (input == null) {
            return OptionalDouble.empty();
        }
        String s = input.trim().toUpperCase(Locale.ROOT).replace("Ω", "").replace("OHMS", "").replace("OHM", "").replaceAll("\\s+", "");
        if (s.isEmpty()) {
            return OptionalDouble.empty();
        }

        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.find()) {
            return decode(m.group(1));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return decode(m.group(1));
        }
        m = PANASONIC_ERJ.matcher(s);
        if (m.matches()) {
            return decode(m.group(1));
        }
        // A bare string of digits that is a standard chip case size is a case size, not an EIA value code
        if (CASE_SIZES.contains(s)) {
            return OptionalDouble.empty();
        }
        return decode(s);
    }

    /** Decodes a bare value: an RKM code or a 3 or 4 digit EIA code. */
    private static OptionalDouble decode(String code) {
        Matcher rkm = RKM_CODE.matcher(code);
        if (rkm.matches()) {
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
            int power = code.charAt(mantissaDigits) - '0';
            return OptionalDouble.of(mantissa * Math.pow(10, power));
        }
        return OptionalDouble.empty();
    }
}
