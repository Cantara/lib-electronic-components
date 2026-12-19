package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads capacitance, rated voltage, dielectric and case size from a multilayer ceramic chip capacitor part number.
 *
 * <p>Only the numbering schemes decoded explicitly are recognised: Murata {@code GRM} and KEMET
 * {@code C0603C...} style part numbers. For any other input every field is empty. Nothing is guessed from
 * the first digits found in the part number: case size codes such as {@code 188} or {@code 0603} are never read
 * as a value. A code that is not in the tables below also gives an empty field.</p>
 *
 * <p>Capacitance code: three characters.</p>
 * <ul>
 *   <li>Two significant digits and a power of ten in picofarads: {@code 104} = 10 x 10^4 pF = 100 nF.</li>
 *   <li>Murata: {@code R} as decimal point below 10 pF ({@code 1R0} = 1.0 pF, {@code R50} = 0.5 pF).</li>
 *   <li>KEMET: a third digit 9 means a multiplier of 0.1 and 8 means 0.01
 *       ({@code 229} = 2.2 pF, {@code 109} = 1.0 pF, {@code 508} = 0.5 pF).</li>
 * </ul>
 * Sources: Murata part numbering guide (SMD ceramic capacitors) and KEMET C-series ordering tables
 * (KEM_C1002_X7R_SMD, KEM_C1003_C0G_SMD, KEM_C1006_X5R_SMD).
 */
public final class CapacitorPartNumberDecoder {

    /** Decoded fields. Each is empty when it could not be read. */
    public record Decoded(OptionalDouble farads, OptionalDouble volts, Optional<String> dielectric,
                          Optional<String> size, OptionalDouble tolerancePercent) {
        static final Decoded EMPTY = new Decoded(OptionalDouble.empty(), OptionalDouble.empty(),
                Optional.empty(), Optional.empty(), OptionalDouble.empty());

        /** True when nothing at all could be read: the part number is not in a decoded format. */
        public boolean isEmpty() {
            return farads.isEmpty() && volts.isEmpty() && dielectric.isEmpty() && size.isEmpty()
                    && tolerancePercent.isEmpty();
        }
    }

    private static final String MURATA_CAP = "(\\d{3}|\\dR\\d|R\\d{2})";
    private static final String KEMET_CAP = "(\\d{3})";

    /** Murata GRM: GRM + size(2) + thickness(1) + temperature code(2) + voltage code(2) + capacitance(3) + tolerance. */
    private static final Pattern MURATA =
            Pattern.compile("^GRM([0-9A-Z]{2})[0-9A-Z]([0-9A-Z]{2})([0-9A-Z]{2})" + MURATA_CAP + "([A-Z])");

    /** KEMET C-series: C + EIA size(4) + C + capacitance(3) + tolerance + voltage code(1) + dielectric(1). */
    private static final Pattern KEMET =
            Pattern.compile("^C(\\d{4})C" + KEMET_CAP + "([A-Z])([0-9A])([A-Z])");

    private static final Map<String, String> MURATA_SIZES = Map.of(
            "03", "0201", "15", "0402", "18", "0603", "21", "0805",
            "31", "1206", "32", "1210", "42", "1808", "43", "1812", "55", "2220");

    private static final Map<String, Double> MURATA_VOLTS = Map.ofEntries(
            Map.entry("0D", 2.0), Map.entry("0E", 2.5), Map.entry("0G", 4.0), Map.entry("0J", 6.3),
            Map.entry("1A", 10.0), Map.entry("1C", 16.0), Map.entry("1E", 25.0), Map.entry("YA", 35.0),
            Map.entry("1H", 50.0), Map.entry("1J", 63.0), Map.entry("1K", 80.0), Map.entry("2A", 100.0),
            Map.entry("2D", 200.0), Map.entry("2E", 250.0), Map.entry("BB", 350.0), Map.entry("2W", 450.0),
            Map.entry("2H", 500.0), Map.entry("2J", 630.0), Map.entry("3A", 1000.0), Map.entry("3B", 1250.0),
            Map.entry("3D", 2000.0), Map.entry("3F", 3150.0));

    private static final Map<String, String> MURATA_DIELECTRIC = Map.ofEntries(
            Map.entry("B1", "B"), Map.entry("B3", "B"), Map.entry("5C", "C0G"), Map.entry("5G", "X8G"), Map.entry("7U", "U2J"), Map.entry("C6", "X5S"),
            Map.entry("C7", "X7S"), Map.entry("C8", "X6S"), Map.entry("D6", "X5T"), Map.entry("D7", "X7T"),
            Map.entry("D8", "X6T"), Map.entry("E7", "X7U"), Map.entry("R6", "X5R"), Map.entry("R7", "X7R"),
            Map.entry("R9", "X8R"));

    private static final Map<String, Double> KEMET_VOLTS = Map.of(
            "7", 4.0, "9", 6.3, "8", 10.0, "4", 16.0, "3", 25.0, "6", 35.0, "5", 50.0, "1", 100.0,
            "2", 200.0);
    // "A" = 250 V is listed in the KEMET X7R table
    private static final Map<String, Double> KEMET_VOLTS_EXTRA = Map.of("A", 250.0);

    private static final Map<String, String> KEMET_DIELECTRIC = Map.of("R", "X7R", "P", "X5R", "G", "C0G");

    /**
     * Murata capacitance tolerance letters that are a percentage: F 1 %, G 2 %, J 5 %, K 10 %, M 20 %, and D 0.5 %
     * from 10 pF up. https://pim.murata.com/asset/pim4/ceramicCapacitorSMD/SMD-EN_PDF_CERAMICCAPACITORSMD
     * ("Part Numbering", 7 Capacitance Tolerance).
     */
    private static final Map<String, Double> MURATA_TOLERANCE =
            Map.of("F", 1.0, "G", 2.0, "J", 5.0, "K", 10.0, "M", 20.0);

    /**
     * Murata letters that are an absolute tolerance in picofarads: B 0.1, C 0.25, W 0.05, and D 0.5 below 10 pF.
     * They are turned into a percentage of the decoded capacitance (so 0.25 pF on 10 pF is 2.5 %). R "depends on
     * individual standards" and is not read.
     */
    private static final Map<String, Double> MURATA_TOLERANCE_PF = Map.of("B", 0.1, "C", 0.25, "W", 0.05);

    /**
     * KEMET C-series tolerance letters, by dielectric (each ordering table lists its own):
     * X7R J 5 %, K 10 %, M 20 % (https://content.kemet.com/datasheets/KEM_C1002_X7R_SMD.pdf);
     * X5R K 10 %, M 20 % (https://content.kemet.com/datasheets/KEM_C1006_X5R_SMD.pdf);
     * C0G F 1 %, G 2 %, J 5 %, K 10 %, M 20 % and, in pF, B 0.10, C 0.25, D 0.5
     * (https://content.kemet.com/datasheets/KEM_C1003_C0G_SMD.pdf). A letter that the table of the part's dielectric
     * does not list is not read.
     */
    private static final Map<String, Map<String, Double>> KEMET_TOLERANCE = Map.of(
            "R", Map.of("J", 5.0, "K", 10.0, "M", 20.0),
            "P", Map.of("K", 10.0, "M", 20.0),
            "G", Map.of("F", 1.0, "G", 2.0, "J", 5.0, "K", 10.0, "M", 20.0));
    private static final Map<String, Double> KEMET_TOLERANCE_PF_C0G = Map.of("B", 0.10, "C", 0.25, "D", 0.5);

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
                    murataFarads(m.group(4)),
                    volts(MURATA_VOLTS.get(m.group(3))),
                    Optional.ofNullable(MURATA_DIELECTRIC.get(m.group(2))),
                    Optional.ofNullable(MURATA_SIZES.get(m.group(1))),
                    murataTolerance(m.group(5), murataFarads(m.group(4))));
        }
        m = KEMET.matcher(s);
        if (m.find()) {
            Double v = KEMET_VOLTS.get(m.group(4));
            if (v == null) {
                v = KEMET_VOLTS_EXTRA.get(m.group(4));
            }
            return new Decoded(
                    kemetFarads(m.group(2)),
                    volts(v),
                    Optional.ofNullable(KEMET_DIELECTRIC.get(m.group(5))),
                    Optional.of(m.group(1)),
                    kemetTolerance(m.group(3), m.group(5), kemetFarads(m.group(2))));
        }
        return Decoded.EMPTY;
    }

    private static OptionalDouble murataTolerance(String letter, OptionalDouble farads) {
        Double pct = MURATA_TOLERANCE.get(letter);
        if (letter.equals("D") && farads.isPresent() && farads.getAsDouble() >= 10.0e-12 - 1e-24) {
            pct = 0.5;
        }
        if (pct != null) {
            return OptionalDouble.of(pct);
        }
        Double pf = MURATA_TOLERANCE_PF.get(letter);
        if (letter.equals("D") && farads.isPresent() && farads.getAsDouble() < 10.0e-12 - 1e-24) {
            pf = 0.5;
        }
        return absolutePicofarads(pf, farads);
    }

    private static OptionalDouble kemetTolerance(String letter, String dielectricCode, OptionalDouble farads) {
        Map<String, Double> table = KEMET_TOLERANCE.get(dielectricCode);
        if (table != null && table.containsKey(letter)) {
            return OptionalDouble.of(table.get(letter));
        }
        if (dielectricCode.equals("G")) {
            return absolutePicofarads(KEMET_TOLERANCE_PF_C0G.get(letter), farads);
        }
        return OptionalDouble.empty();
    }

    /** An absolute tolerance in pF as a percentage of the capacitance; empty if either is unknown. */
    private static OptionalDouble absolutePicofarads(Double pf, OptionalDouble farads) {
        if (pf == null || farads.isEmpty() || farads.getAsDouble() <= 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of(pf * 1.0e-12 / farads.getAsDouble() * 100.0);
    }

    private static OptionalDouble volts(Double v) {
        return v == null ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    private static OptionalDouble murataFarads(String code) {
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

    private static OptionalDouble kemetFarads(String code) {
        int mantissa = Integer.parseInt(code.substring(0, 2));
        int digit = code.charAt(2) - '0';
        double multiplier = switch (digit) {
            case 9 -> 0.1;
            case 8 -> 0.01;
            default -> Math.pow(10, digit);
        };
        return OptionalDouble.of(mantissa * multiplier * 1.0e-12);
    }
}
