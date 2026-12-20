package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads capacitance, rated voltage, dielectric and case size from a multilayer ceramic chip capacitor part number.
 *
 * <p>Only the numbering schemes decoded explicitly are recognised: Murata {@code GRM} and KEMET
 * {@code C0603C...} style part numbers, and the vendors in {@link #SCHEMES} (TDK C-series, Samsung CL, AVX MLCC, Vishay
 * 293D/592D, KEMET T491, Nichicon, Chemi-con MVE/KMQ, Rubycon ZLH), each with the URL of the document it was read from. TDK
 * CGA/CGJ, Yageo CC and AVX TAJ/TPS are not decoded: their documents could not be read. For any other input every field is empty. Nothing is guessed from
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

    // ---------------------------------------------------------------------------------------------------------
    // Further vendors. Each scheme was read from the document named next to it; a code that the document does not
    // list is not in the pattern or table, so the part number is then not matched (every field empty). Case sizes
    // that a document states in inches (or as an EIA metric/inch pair) are returned as inch codes; where a document
    // gives only a letter or a manufacturer code the size is that code with its series (an opaque key that equals
    // only the same code of the same series).
    // ---------------------------------------------------------------------------------------------------------

    private record Scheme(String vendor, Pattern pattern, java.util.function.Function<Matcher, Decoded> decoder) {
    }

    private static final String PF3 = "(\\d{3}|\\dR\\d|R\\d{2})";

    /** Picofarads from a 3 character code (2 digits and a power of ten, or an R decimal point). */
    private static OptionalDouble picofarads(String code) {
        return murataFarads(code);
    }

    /** Microfarads from a 3 character code: 2 significant digits and a power of ten, or an R decimal point. */
    private static OptionalDouble microfarads(String code) {
        OptionalDouble pf = murataFarads(code);
        return pf.isPresent() ? OptionalDouble.of(pf.getAsDouble() * 1.0e6) : pf;
    }

    /** Volts from "2 digits and a power of ten" (Chemi-con 250 = 25 V, 101 = 100 V) or "6R3" (6.3 V). */
    private static OptionalDouble codedVolts(String code) {
        if (code.matches("\\d{3}")) {
            return OptionalDouble.of(Integer.parseInt(code.substring(0, 2)) * Math.pow(10, code.charAt(2) - '0'));
        }
        if (code.matches("\\dR\\d")) {
            return OptionalDouble.of(Double.parseDouble(code.charAt(0) + "." + code.charAt(2)));
        }
        return OptionalDouble.empty();
    }

    /** Volts printed in 3 characters ("010", "016", "6R3"). */
    private static OptionalDouble printedVolts(String code) {
        if (code.matches("\\d{3}")) {
            return OptionalDouble.of(Integer.parseInt(code));
        }
        if (code.matches("\\dR\\d")) {
            return OptionalDouble.of(Double.parseDouble(code.charAt(0) + "." + code.charAt(2)));
        }
        return OptionalDouble.empty();
    }

    /**
     * A letter tolerance table: percent letters, and absolute-pF letters turned into a percentage of the capacitance.
     * A letter not in either table (an asymmetric tolerance such as +80/-20 %) is empty.
     */
    private static OptionalDouble tolerance(String letter, Map<String, Double> percent, Map<String, Double> pf,
                                            OptionalDouble farads) {
        Double p = percent.get(letter);
        if (p != null) {
            return OptionalDouble.of(p);
        }
        return absolutePicofarads(pf.get(letter), farads);
    }

    private static Decoded decoded(OptionalDouble farads, OptionalDouble volts, String dielectric, String size,
                                   OptionalDouble tol) {
        return new Decoded(farads, volts, Optional.ofNullable(dielectric), Optional.ofNullable(size), tol);
    }

    // TDK C series. Short form C3216X7R1H105KT (2010 Product Guide, "Part Number Description",
    // https://www.farnell.com/datasheets/1537204.pdf, a distributor copy) and long form C1608X7R1H104K080AA
    // ("Catalog number construction", https://www.farnell.com/datasheets/3184272.pdf, TDK "C series mid voltage",
    // a distributor copy): size, temperature characteristic, voltage, capacitance in pF, tolerance, then a packaging
    // letter (B, T, C) or a thickness code (3 digits), reel code (A, B, K) and an internal code (A, B, C, N).
    // The size code is metric (1608 = 1.6 x 0.8 mm); the documents name the inch size (CC0603 and so on) for the
    // sizes in TDK_SIZES. The automotive CGA/CGJ construction was not read and is not decoded.
    private static final Map<String, String> TDK_SIZES = Map.of(
            "1005", "0402", "1608", "0603", "2012", "0805", "3216", "1206", "3225", "1210", "4532", "1812",
            "5750", "2220");
    private static final Map<String, Double> TDK_VOLTS = Map.ofEntries(
            Map.entry("0G", 4.0), Map.entry("0J", 6.3), Map.entry("1A", 10.0), Map.entry("1C", 16.0),
            Map.entry("1E", 25.0), Map.entry("1V", 35.0), Map.entry("1H", 50.0), Map.entry("2A", 100.0),
            Map.entry("2D", 200.0), Map.entry("2E", 250.0), Map.entry("2J", 630.0), Map.entry("3A", 1000.0),
            Map.entry("3D", 2000.0), Map.entry("3F", 3000.0), Map.entry("2V", 350.0), Map.entry("2W", 450.0));
    private static final Map<String, Double> TDK_TOL = Map.of("F", 1.0, "G", 2.0, "J", 5.0, "K", 10.0, "M", 20.0);
    private static final Map<String, Double> TDK_TOL_PF = Map.of("C", 0.25, "D", 0.5);

    // Samsung Electro-Mechanics CL: size, dielectric, capacitance, tolerance, voltage, thickness, design, 2 control
    // codes, packaging. https://m.samsungsem.com/resources/file/jp/support/product_catalog/MLCC_2512.pdf (December
    // 2025, "Part Numbering"). The thickness, design and control codes and the packaging are not electrical specs.
    private static final Map<String, String> SAMSUNG_SIZES = Map.of(
            "03", "0201", "05", "0402", "10", "0603", "21", "0805", "31", "1206", "32", "1210", "42", "1808",
            "43", "1812", "55", "2220");
    private static final Map<String, String> SAMSUNG_DIELECTRIC = Map.ofEntries(
            Map.entry("C", "C0G"), Map.entry("G", "X8G"), Map.entry("A", "X5R"), Map.entry("X", "X6S"),
            Map.entry("W", "X6T"), Map.entry("B", "X7R"), Map.entry("K", "X7R(S)"), Map.entry("Y", "X7S"),
            Map.entry("Z", "X7T"), Map.entry("F", "Y5V"), Map.entry("M", "X8M"), Map.entry("E", "X8L"),
            Map.entry("J", "B"));
    private static final Map<String, Double> SAMSUNG_VOLTS = Map.ofEntries(
            Map.entry("S", 2.5), Map.entry("R", 4.0), Map.entry("Q", 6.3), Map.entry("P", 10.0),
            Map.entry("O", 16.0), Map.entry("A", 25.0), Map.entry("L", 35.0), Map.entry("B", 50.0),
            Map.entry("C", 100.0), Map.entry("D", 200.0), Map.entry("E", 250.0), Map.entry("F", 350.0),
            Map.entry("G", 500.0), Map.entry("H", 630.0), Map.entry("I", 1000.0), Map.entry("J", 2000.0),
            Map.entry("K", 3000.0));
    private static final Map<String, Double> SAMSUNG_TOL = Map.of("G", 2.0, "J", 5.0, "K", 10.0, "M", 20.0);
    private static final Map<String, Double> SAMSUNG_TOL_PF = Map.of(
            "N", 0.03, "A", 0.05, "B", 0.1, "C", 0.25, "D", 0.5);

    // AVX MLCC: size, voltage, dielectric, capacitance, tolerance, failure rate, termination, packaging, special.
    // https://www.farnell.com/datasheets/2118263.pdf ("Part Number Explanation", a distributor copy of the AVX catalogue).
    private static final Map<String, String> AVX_SIZES = Map.of(
            "0101", "01005", "0201", "0201", "0402", "0402", "0603", "0603", "0805", "0805", "1206", "1206",
            "1210", "1210", "1812", "1812", "1825", "1825", "2220", "2220");
    private static final Map<String, Double> AVX_VOLTS = Map.ofEntries(
            Map.entry("4", 4.0), Map.entry("6", 6.3), Map.entry("Z", 10.0), Map.entry("Y", 16.0),
            Map.entry("3", 25.0), Map.entry("D", 35.0), Map.entry("5", 50.0), Map.entry("1", 100.0),
            Map.entry("2", 200.0), Map.entry("7", 500.0), Map.entry("F", 63.0), Map.entry("E", 150.0),
            Map.entry("V", 250.0), Map.entry("9", 300.0), Map.entry("X", 350.0), Map.entry("8", 400.0));
    private static final Map<String, String> AVX_DIELECTRIC = Map.of(
            "A", "C0G", "C", "X7R", "D", "X5R", "F", "X8R", "G", "Y5V", "U", "U", "W", "X6S", "Z", "X7S");
    private static final Map<String, Double> AVX_TOL = Map.of("F", 1.0, "G", 2.0, "J", 5.0, "K", 10.0, "M", 20.0);
    private static final Map<String, Double> AVX_TOL_PF = Map.of("B", 0.10, "C", 0.25, "D", 0.50);

    // Tantalum. Vishay 293D (doc 40002, https://www.vishay.com/docs/40002/293d.pdf) and 592D (doc 40004,
    // https://www.vishay.com/docs/40004/592d.pdf): capacitance in pF code, tolerance X0 20 %, X9 10 %, voltage printed
    // in volts, case letter. KEMET T491 (https://content.kemet.com/datasheets/KEM_T2005_T491.pdf): case letter,
    // capacitance, tolerance K 10 %, M 20 %, voltage code. The case letter is returned with its EIA size from the
    // 293D and T491 documents (A 3216-18, B 3528-21, C 6032-28, D 7343-31, ...); the 592D document's letters are not
    // mapped to an EIA size there and are returned as "592D-<letter>".
    private static final String TANTALUM = "tantalum";
    private static final Map<String, String> T293D_CASES = Map.of(
            "A", "3216-18", "B", "3528-21", "C", "6032-28", "D", "7343-31", "E", "7343-43");
    private static final Map<String, String> T491_CASES = Map.ofEntries(
            Map.entry("A", "3216-18"), Map.entry("B", "3528-21"), Map.entry("C", "6032-28"),
            Map.entry("D", "7343-31"), Map.entry("X", "7343-43"), Map.entry("E", "7360-38"),
            Map.entry("M", "3528-15"), Map.entry("S", "3216-12"), Map.entry("T", "3528-12"),
            Map.entry("U", "6032-15"), Map.entry("V", "7343-20"), Map.entry("W", "7343-15"));
    private static final Map<String, Double> T491_VOLTS = Map.of(
            "2R5", 2.5, "003", 3.0, "004", 4.0, "006", 6.3, "010", 10.0, "016", 16.0, "020", 20.0, "025", 25.0,
            "035", 35.0, "050", 50.0);

    // Aluminium electrolytic. Nichicon (generic guide https://www.nichicon.com/getmedia/89511a38-f5ea-4ee9-a981-597080f9dea0/e-partnumbering-1.pdf:
    // voltage code, capacitance in microfarads as 2 digits and a power of ten, tolerance K 10 %, M 20 %; series UWT,
    // UCD (https://www.nichicon.com/getmedia/a7a75426-cecc-4dfa-8e50-a9e2541da7cb/e-chip.pdf), UHE and UWX read only for
    // the layout) and Chemi-con (https://www.chemi-con.co.jp/products/relatedfiles/capacitor/catalog/al-pns_all-e.pdf and
    // al-appendix-e.pdf: series MVE (SMD) and KMQ (radial), 3 character voltage code, capacitance in microfarads,
    // tolerance M 20 %, size code) and Rubycon ZLH
    // (https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/ZLH-Aluminium-Capacitor_Rubycon.pdf:
    // voltage and microfarads printed as digits, M = 20 %, diameter X length). The configuration or size code is
    // returned as an opaque size key.
    private static final String ALUMINIUM = "aluminium electrolytic";
    private static final Map<String, Double> NICHICON_VOLTS = Map.ofEntries(
            Map.entry("0E", 2.5), Map.entry("0G", 4.0), Map.entry("0L", 5.5), Map.entry("0J", 6.3),
            Map.entry("1A", 10.0), Map.entry("1C", 16.0), Map.entry("1D", 20.0), Map.entry("1E", 25.0),
            Map.entry("1V", 35.0), Map.entry("1H", 50.0), Map.entry("1J", 63.0), Map.entry("1K", 80.0),
            Map.entry("2A", 100.0), Map.entry("2Q", 110.0), Map.entry("2B", 125.0), Map.entry("2C", 160.0),
            Map.entry("2Z", 180.0), Map.entry("2D", 200.0), Map.entry("2P", 220.0), Map.entry("2E", 250.0),
            Map.entry("2F", 315.0), Map.entry("2V", 350.0), Map.entry("2G", 400.0), Map.entry("W6", 420.0),
            Map.entry("2W", 450.0), Map.entry("2H", 500.0), Map.entry("2L", 550.0), Map.entry("2X", 600.0));

    private static final List<Scheme> SCHEMES = List.of(
            new Scheme("TDK C", Pattern.compile("^C(?<size>1005|1608|2012|3216|3225|4532|5750)"
                    + "(?<diel>CH|C0G|JB|X5R|X6S|X7R|X7S|X7T|X8R|JF|Y5V)"
                    + "(?<volt>0G|0J|1A|1C|1E|1V|1H|2A|2D|2E|2J|3A|3D|3F|2V|2W)" + PF3.replace("(", "(?<cap>")
                    + "(?<tol>[CDFGJKM])(?:[BTC]|\\d{3}[ABK][ABCN])?$"), m -> {
                OptionalDouble f = picofarads(m.group("cap"));
                return decoded(f, OptionalDouble.of(TDK_VOLTS.get(m.group("volt"))), m.group("diel"),
                        TDK_SIZES.get(m.group("size")), tolerance(m.group("tol"), TDK_TOL, TDK_TOL_PF, f));
            }),
            new Scheme("Samsung CL", Pattern.compile("^CL(?<size>03|05|10|21|31|32|42|43|55)"
                    + "(?<diel>[CGAXWBKYZFMEJ])" + PF3.replace("(", "(?<cap>") + "(?<tol>[NABCDFGJKM])(?<volt>[SRQPOALBCDEFGHIJK])"
                    + "[0-9A-Z][A-Z][0-9A-Z][A-Z][0-9A-Z]$"), m -> {
                OptionalDouble f = picofarads(m.group("cap"));
                String tol = m.group("tol");
                OptionalDouble t;
                if (tol.equals("F")) {
                    // F is 1 % from 10 pF up and 1 pF below
                    t = f.isPresent() && f.getAsDouble() >= 10.0e-12 - 1e-24 ? OptionalDouble.of(1.0)
                            : absolutePicofarads(1.0, f);
                } else {
                    t = tolerance(tol, SAMSUNG_TOL, SAMSUNG_TOL_PF, f);
                }
                return decoded(f, OptionalDouble.of(SAMSUNG_VOLTS.get(m.group("volt"))),
                        SAMSUNG_DIELECTRIC.get(m.group("diel")), SAMSUNG_SIZES.get(m.group("size")), t);
            }),
            new Scheme("AVX MLCC", Pattern.compile("^(?<size>0101|0201|0402|0603|0805|1206|1210|1812|1825|2220)"
                    + "(?<volt>[46ZY3D5127FEV9X8])(?<diel>[ACDFGUWZ])" + PF3.replace("(", "(?<cap>")
                    + "(?<tol>[BCDFGJKM])[A4][T7UZX1][24U][AKHJ1]$"), m -> {
                OptionalDouble f = picofarads(m.group("cap"));
                return decoded(f, OptionalDouble.of(AVX_VOLTS.get(m.group("volt"))),
                        AVX_DIELECTRIC.get(m.group("diel")), AVX_SIZES.get(m.group("size")),
                        tolerance(m.group("tol"), AVX_TOL, AVX_TOL_PF, f));
            }),
            new Scheme("Vishay 293D", Pattern.compile("^293D(?<cap>\\d{2}[0-7])(?<tol>X0|X9)(?<volt>\\d{3}|\\dR\\d)"
                    + "(?<case>[A-E])(?:2TE3|2WE3|2DE3|2RE3|8T|8W|8D|8R)$"), m -> decoded(
                    picofarads(m.group("cap")), printedVolts(m.group("volt")), TANTALUM,
                    T293D_CASES.get(m.group("case")),
                    OptionalDouble.of(m.group("tol").equals("X0") ? 20.0 : 10.0))),
            new Scheme("Vishay 592D", Pattern.compile("^592D(?<cap>\\d{2}[0-7])(?<tol>X0|X9)(?<volt>\\d{3}|\\dR\\d)"
                    + "(?<case>[ABCDMRSX])[248][TW]\\d{2}H$"), m -> decoded(
                    picofarads(m.group("cap")), printedVolts(m.group("volt")), TANTALUM,
                    "592D-" + m.group("case"), OptionalDouble.of(m.group("tol").equals("X0") ? 20.0 : 10.0))),
            new Scheme("KEMET T491", Pattern.compile("^T491(?<case>[ABCDEMSTUVWX])(?<cap>\\d{2}[0-7])(?<tol>[KM])"
                    + "(?<volt>2R5|003|004|006|010|016|020|025|035|050)A[THGNM](?:7280)?$"), m -> decoded(
                    picofarads(m.group("cap")), OptionalDouble.of(T491_VOLTS.get(m.group("volt"))), TANTALUM,
                    T491_CASES.get(m.group("case")), OptionalDouble.of(m.group("tol").equals("K") ? 10.0 : 20.0))),
            new Scheme("Nichicon", Pattern.compile("^U(?:WT|CD|HE|WX)(?<volt>0E|0G|0L|0J|1A|1C|1D|1E|1V|1H|1J|1K|2A|2Q"
                    + "|2B|2C|2Z|2D|2P|2E|2F|2V|2G|W6|2W|2H|2L|2X)" + PF3.replace("(", "(?<cap>")
                    + "(?<tol>[KM])(?<size>[A-Z]{2}\\d?)(?:G[BS]|MS)?$"), m -> decoded(
                    microfarads(m.group("cap")), OptionalDouble.of(NICHICON_VOLTS.get(m.group("volt"))), ALUMINIUM,
                    "Nichicon-" + m.group("size"), OptionalDouble.of(m.group("tol").equals("K") ? 10.0 : 20.0))),
            new Scheme("Chemi-con MVE", Pattern.compile("^EMVE(?<volt>\\d{3}|\\dR\\d)[AGJ](?:RA|TR)"
                    + PF3.replace("(", "(?<cap>") + "M(?<size>[EFHJKLM][0-9A-Z]{2})[GS]$"), m -> decoded(
                    microfarads(m.group("cap")), codedVolts(m.group("volt")), ALUMINIUM,
                    "Chemi-con-" + m.group("size"), OptionalDouble.of(20.0))),
            new Scheme("Chemi-con KMQ", Pattern.compile("^EKMQ(?<volt>\\d{3}|\\dR\\d)E(?:LL|C3|C5|FC|TD|TE|MC|BC|BD|IJ)"
                    + PF3.replace("(", "(?<cap>") + "M(?<size>[EFHJKULM][0-9A-Z]{2})[SH]$"), m -> decoded(
                    microfarads(m.group("cap")), codedVolts(m.group("volt")), ALUMINIUM,
                    "Chemi-con-" + m.group("size"), OptionalDouble.of(20.0))),
            new Scheme("Rubycon ZLH", Pattern.compile("^(?<volt>6\\.3|10|16|25|35|50|63|80|100)ZLH(?<uf>\\d+)MEFC"
                    + "(?<size>\\d+(?:\\.\\d)?X\\d+(?:\\.\\d)?)$"), m -> decoded(
                    OptionalDouble.of(Double.parseDouble(m.group("uf")) * 1.0e-6),
                    OptionalDouble.of(Double.parseDouble(m.group("volt"))), ALUMINIUM,
                    "Rubycon-" + m.group("size"), OptionalDouble.of(20.0))));

    private CapacitorPartNumberDecoder() {
    }

    public static Decoded decode(String mpn) {
        if (mpn == null) {
            return Decoded.EMPTY;
        }
        String s = mpn.trim().toUpperCase(java.util.Locale.ROOT);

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
        for (Scheme scheme : SCHEMES) {
            m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return scheme.decoder().apply(m);
            }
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
