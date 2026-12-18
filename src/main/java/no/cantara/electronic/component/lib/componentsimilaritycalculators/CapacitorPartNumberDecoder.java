package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads capacitance, rated voltage and dielectric from a multilayer ceramic chip capacitor part number.
 *
 * <p>Only the numbering schemes decoded explicitly are recognised: Murata {@code GRM} and KEMET
 * {@code C0603C...} style part numbers. For any other input every field is empty. Nothing is guessed from
 * the first digits found in the part number: case size codes such as {@code 188} or {@code 0603} are never read
 * as a value. A code that is not in the tables below also gives an empty field.</p>
 *
 * <p>Capacitance code: three characters, two significant digits and a power of ten in picofarads
 * ({@code 104} = 10 x 10^4 pF = 100 nF), or {@code R} as decimal point for values below 10 pF
 * ({@code 1R0} = 1.0 pF).</p>
 */
public final class CapacitorPartNumberDecoder {

    /** Decoded fields. Each is empty when it could not be read. */
    public record Decoded(OptionalDouble farads, OptionalDouble volts, Optional<String> dielectric) {
        static final Decoded EMPTY = new Decoded(OptionalDouble.empty(), OptionalDouble.empty(), Optional.empty());
    }

    private static final String CAP = "(\\d{3}|\\dR\\d|R\\d{2})";

    /** Murata GRM: GRM + size(2) + thickness(1) + temperature code(2) + voltage code(2) + capacitance(3) + tolerance. */
    private static final Pattern MURATA =
            Pattern.compile("^GRM\\d{2}[0-9A-Z]([0-9A-Z]{2})([0-9A-Z]{2})" + CAP + "[A-Z]");

    /** KEMET C-series: C + EIA size(4) + C + capacitance(3) + tolerance + voltage code(1) + dielectric(1). */
    private static final Pattern KEMET =
            Pattern.compile("^C\\d{4}C" + CAP + "[A-Z]([0-9A])([A-Z])");

    private static final Map<String, Double> MURATA_VOLTS = Map.of(
            "0J", 6.3, "1A", 10.0, "1C", 16.0, "1E", 25.0, "1H", 50.0,
            "2A", 100.0, "2D", 200.0, "2E", 250.0);

    private static final Map<String, String> MURATA_DIELECTRIC = Map.of(
            "R7", "X7R", "R6", "X5R", "5C", "C0G");

    private static final Map<String, Double> KEMET_VOLTS = Map.of(
            "9", 6.3, "8", 10.0, "4", 16.0, "3", 25.0, "6", 35.0, "5", 50.0, "1", 100.0, "2", 200.0, "A", 250.0);

    private static final Map<String, String> KEMET_DIELECTRIC = Map.of(
            "R", "X7R", "P", "X5R", "G", "C0G", "U", "Z5U", "V", "Y5V");

    private CapacitorPartNumberDecoder() {
    }

    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase();

        Matcher m = MURATA.matcher(s);
        if (m.find()) {
            return new Decoded(
                    farads(m.group(3)),
                    lookupVolts(MURATA_VOLTS, m.group(2)),
                    Optional.ofNullable(MURATA_DIELECTRIC.get(m.group(1))));
        }
        m = KEMET.matcher(s);
        if (m.find()) {
            return new Decoded(
                    farads(m.group(1)),
                    lookupVolts(KEMET_VOLTS, m.group(2)),
                    Optional.ofNullable(KEMET_DIELECTRIC.get(m.group(3))));
        }
        return Decoded.EMPTY;
    }

    private static OptionalDouble lookupVolts(Map<String, Double> table, String code) {
        Double v = table.get(code);
        return v == null ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    /** Picofarad code to farads. */
    private static OptionalDouble farads(String code) {
        double picofarads;
        if (code.matches("\\d{3}")) {
            picofarads = Integer.parseInt(code.substring(0, 2)) * Math.pow(10, code.charAt(2) - '0');
        } else if (code.matches("\\dR\\d")) {
            picofarads = Double.parseDouble(code.charAt(0) + "." + code.charAt(2));
        } else if (code.matches("R\\d{2}")) {
            picofarads = Double.parseDouble("0." + code.substring(1));
        } else {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(picofarads * 1.0e-12);
    }
}
