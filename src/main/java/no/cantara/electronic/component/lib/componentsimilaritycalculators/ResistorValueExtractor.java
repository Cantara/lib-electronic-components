package no.cantara.electronic.component.lib.componentsimilaritycalculators;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the resistance and the case size from a chip resistor part number.
 *
 * <p>Only the numbering schemes decoded explicitly are recognised: Vishay {@code CRCW}, Yageo {@code RC} and
 * Panasonic {@code ERJ} part numbers, bare RKM values such as {@code 4K7} or {@code 100R}, and the vendors in
 * {@link #SCHEMES} (KOA RK73/RN73H, ROHM MCR, Bourns CR/CRM/CRA, Stackpole RMCF/RMCP, Walsin WR, Kamaya RMC, Vishay
 * TNPW/MRS/PTN, Panasonic ERA, Susumu RG, Yageo RT), each with the URL of the document it was read from. TE CRGP and
 * Yageo AC are not decoded: their numbering documents could not be read. Anything else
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

    /**
     * Vishay CRCW e3 (doc 20035, "Part number and product description"): CRCW + 4-digit case size + value (RKM code
     * or 0000) + tolerance (F = 1 %, J = 5 %, Z = jumper) + TCR (K = 100 ppm/K, N = 200 ppm/K, 0 = jumper) + packaging
     * (EA, EC, ED, EE, EF, EG, EH, EI, EK). A tail the document does not list (HP, TA, XXJUNK) is not matched.
     * https://www.vishay.com/docs/20035/dcrcwe3.pdf
     */
    private static final Pattern VISHAY_CRCW =
            Pattern.compile("^CRCW(\\d{4})(?:(?<val>" + RKM + ")(?<tol>[FJ])(?<tcr>[KN])|(?<jump>0000)Z0)E[ACDEFGHIK]$");
    private static final Map<String, Double> VISHAY_TCR = Map.of("K", 100.0, "N", 200.0);

    /** Yageo RC: RC + case size + tolerance and packaging letters + dash + 2-digit reel code + value + suffix. */
    private static final Pattern YAGEO_RC =
            Pattern.compile("^RC(\\d{4})(?<tol>[A-Z])[A-Z]?-\\d{2}(" + RKM + ")[A-Z]*$");

    /**
     * Panasonic ERJ, only the series the two cited "Explanation of part numbers" documents print:
     * https://docs.rs-online.com/7dc0/A700000015191638.pdf (precision, +-0.5 % and +-1 %) and
     * https://www.farnell.com/datasheets/3928847.pdf (+-5 %). Layout: ERJ + series (size and power code) + letters
     * + value + packaging (Y, U, C, X, V). The letters are, per document: +-0.5 % series 1R/2R/3R/6R: TCR code
     * (H 1R/2R, K 2R, B 3R/6R, E 3R/6R) then D; +-1 % series: F; +-5 % series: J, with an optional Y marking code
     * before it. A jumper has the series (optional Y) and the value 0R00. Any other series or letters (3BQ, 3RQ, 8RQ,
     * 2BW, ...) are not in these documents: empty. The size is the inch size of the document's table.
     */
    private record ErjEntry(String series, String size, double tolerance, String letters) {
    }

    private static final List<ErjEntry> ERJ_ENTRIES = erjEntries();

    private static List<ErjEntry> erjEntries() {
        java.util.ArrayList<ErjEntry> out = new java.util.ArrayList<>();
        // +-0.5 %: size code, TCR code, tolerance D
        for (String[] e : new String[][] {{"1R", "0201", "HD"}, {"2R", "0402", "HD"}, {"2R", "0402", "KD"},
                {"3R", "0603", "BD"}, {"3R", "0603", "ED"}, {"6R", "0805", "BD"}, {"6R", "0805", "ED"}}) {
            out.add(new ErjEntry(e[0], e[1], 0.5, e[2]));
        }
        // +-1 %: series code, tolerance F
        for (String[] e : new String[][] {{"XGN", "01005"}, {"1GN", "0201"}, {"1GJ", "0201"}, {"2RC", "0402"},
                {"2RK", "0402"}, {"3EK", "0603"}, {"6EN", "0805"}, {"8EN", "1206"}, {"14N", "1210"},
                {"12N", "1812"}, {"12S", "2010"}, {"1TN", "2512"}}) {
            out.add(new ErjEntry(e[0], e[1], 1.0, "F"));
        }
        // +-5 %: series code, optional marking Y, tolerance J
        for (String[] e : new String[][] {{"XGN", "01005"}, {"1GN", "0201"}, {"1GJ", "0201"}, {"2GE", "0402"},
                {"3GE", "0603"}, {"6GE", "0805"}, {"8GE", "1206"}, {"14", "1210"}, {"12", "1812"}, {"12Z", "2010"},
                {"1T", "2512"}}) {
            out.add(new ErjEntry(e[0], e[1], 5.0, "J"));
            out.add(new ErjEntry(e[0], e[1], 5.0, "YJ"));
            // jumper: tolerance code 0 and value R00 of the +-5 % document
            out.add(new ErjEntry(e[0], e[1], Double.NaN, ""));
            out.add(new ErjEntry(e[0], e[1], Double.NaN, "Y"));
        }
        return List.copyOf(out);
    }

    /** One decoded ERJ number: inch size, tolerance (empty for a jumper) and the value code. */
    private record Erj(String size, OptionalDouble tolerance, String value) {
    }

    private static final Pattern ERJ_VALUE_PRECISION = Pattern.compile("^(" + RKM + "|\\d{4})[YUCXV]?$");
    private static final Pattern ERJ_VALUE_5PCT = Pattern.compile("^(" + RKM + "|\\d{3})[YUCXV]?$");
    private static final Pattern ERJ_VALUE_JUMPER = Pattern.compile("^(0R00)[YUCXV]?$");

    private static Optional<Erj> erj(String s) {
        if (!s.startsWith("ERJ")) {
            return Optional.empty();
        }
        String rest = s.substring(3);
        if (rest.startsWith("-")) {
            rest = rest.substring(1);
        }
        for (ErjEntry e : ERJ_ENTRIES) {
            String prefix = e.series() + e.letters();
            if (!rest.startsWith(prefix)) {
                continue;
            }
            String tail = rest.substring(prefix.length());
            boolean jumper = Double.isNaN(e.tolerance());
            Pattern valuePattern = jumper ? ERJ_VALUE_JUMPER
                    : e.tolerance() == 5.0 ? ERJ_VALUE_5PCT : ERJ_VALUE_PRECISION;
            Matcher m = valuePattern.matcher(tail);
            if (m.matches()) {
                return Optional.of(new Erj(e.size(),
                        jumper ? OptionalDouble.empty() : OptionalDouble.of(e.tolerance()), m.group(1)));
            }
        }
        return Optional.empty();
    }

    private static final Map<String, Double> VISHAY_TOLERANCE = Map.of("F", 1.0, "J", 5.0);
    private static final Map<String, Double> YAGEO_TOLERANCE = Map.of("F", 1.0, "J", 5.0);

    /** A bare value: an RKM code with at least one digit, a leading R with at most three digits. */
    private static final Pattern BARE_RKM = Pattern.compile("^(?:\\d+[RKM]\\d*|R\\d{1,3}|[KM]\\d+)$");
    private static final Pattern RKM_CODE = Pattern.compile("^(\\d*)([RKM])(\\d*)$");
    private static final Pattern EIA_CODE = Pattern.compile("^\\d{3,4}$");

    // ---------------------------------------------------------------------------------------------------------
    // Further vendors. Each scheme below was read from the document named next to it. A code that the document
    // does not list is not in the table, so the part number is then not matched (every field empty). Sizes that
    // a document does not state in inches (ROHM MCR, Vishay MRS) are the series code itself (an opaque key that
    // equals only the same series), never a guessed inch size.
    // ---------------------------------------------------------------------------------------------------------

    /** One numbering scheme: a full-match pattern with named groups {@code val}, {@code tol}, {@code tcr}, {@code size}. */
    private record Scheme(String vendor, Pattern pattern, Map<String, String> sizes, Map<String, Double> tol,
                          Map<String, Double> tcr, java.util.function.Function<Matcher, OptionalDouble> valueFn) {
        static Scheme of(String vendor, String regex, Map<String, String> sizes, Map<String, Double> tol,
                         Map<String, Double> tcr) {
            return new Scheme(vendor, Pattern.compile(regex), sizes, tol, tcr, null);
        }

        Scheme withValue(java.util.function.Function<Matcher, OptionalDouble> fn) {
            return new Scheme(vendor, pattern, sizes, tol, tcr, fn);
        }

        private static boolean has(Matcher m, String group) {
            try {
                return m.group(group) != null;
            } catch (IllegalArgumentException e) {
                return false;
            }
        }

        OptionalDouble value(Matcher m) {
            return valueFn != null ? valueFn.apply(m) : decode(m.group("val"));
        }

        OptionalDouble tolerance(Matcher m) {
            return tol == null || !has(m, "tol") ? OptionalDouble.empty() : lookup(tol, m.group("tol"));
        }

        OptionalDouble tcr(Matcher m) {
            return tcr == null || !has(m, "tcr") ? OptionalDouble.empty() : lookup(tcr, m.group("tcr"));
        }

        Optional<String> size(Matcher m) {
            if (!has(m, "size")) {
                return Optional.empty();
            }
            return sizes == null ? Optional.of(m.group("size")) : Optional.ofNullable(sizes.get(m.group("size")));
        }
    }

    private static final String VAL_RKM = "(?:\\d+[RKM]\\d*|[RKM]\\d+)";
    private static final String VAL_ANY = "(?:\\d{3,4}|" + VAL_RKM + ")";

    private static final Map<String, String> SAME = null;

    /**
     * KOA Speer. RK73H/RK73B/RK73G and RN73H: type, size, termination, packaging, value, tolerance (RN73H also a
     * TCR number). Size codes map to inches in the datasheets' size table; W2H, 2H and 3A are not mapped by those
     * sheets and read as empty. https://www.koaspeer.com/pdfs/RK73H.pdf, RK73B.pdf, RK73G.pdf, RN73H.pdf ("Part
     * Designation"): tolerance RK73H D 0.5 %, F 1 %; RK73B G 2 %, J 5 %; RK73G C 0.25 %, D 0.5 %, F 1 %;
     * RN73H A 0.05 %, B 0.1 %, C 0.25 %, D 0.5 %, F 1 %, TCR 05/10/25/50/100 ppm. RK73H/RK73G value: 3 digits plus a
     * multiplier digit, RK73B: 2 digits plus a multiplier digit, R as the decimal point.
     */
    private static final Map<String, String> KOA_SIZES = Map.of(
            "1F", "01005", "1H", "0201", "1E", "0402", "1J", "0603", "2A", "0805", "2B", "1206", "2E", "1210",
            "W3A", "2512", "W3A2", "2512");
    private static final String KOA_SIZE = "(?<size>1F|1H|1E|1J|2A|2B|2E|W3A2|W3A|W2H|2H|3A)";
    private static final String KOA_PACK = "(?:TX|TBL|TCM|TPL|TP|TD|TE)";

    /** Bourns CR, CRM, CRA: https://www.bourns.com/docs/Product-Datasheets/CR.pdf, CRM.pdf, CRA.pdf ("How to Order"). */
    private static final Map<String, Double> BOURNS_TCR_CR = Map.of("X", 100.0, "W", 200.0, "V", 300.0, "Z", 400.0);

    /**
     * Susumu RG: https://rhopointcomponents.com/download/susumu-rg-series-datasheet (a distributor copy of the
     * catalogue sheet; Susumu's own RG sheet was not reachable).
     */
    private static final Map<String, String> SUSUMU_SIZES =
            Map.of("0603", "0201", "1005", "0402", "1608", "0603", "2012", "0805", "3216", "1206");

    private static final List<Scheme> SCHEMES = List.of(
            Scheme.of("KOA RK73H", "^RK73H" + KOA_SIZE + "[TG]" + KOA_PACK + "(?<val>\\d{4}|\\d+R\\d*|R\\d+)(?<tol>[DF])$",
                    KOA_SIZES, Map.of("D", 0.5, "F", 1.0), null),
            Scheme.of("KOA RK73B", "^RK73B" + KOA_SIZE + "[TG]" + KOA_PACK + "(?<val>\\d{3}|\\d+R\\d*|R\\d+)(?<tol>[GJ])$",
                    KOA_SIZES, Map.of("G", 2.0, "J", 5.0), null),
            Scheme.of("KOA RK73G", "^RK73G" + KOA_SIZE + "[TL]" + KOA_PACK + "(?<val>\\d{4}|\\d+R\\d*|R\\d+)(?<tol>[CDF])$",
                    KOA_SIZES, Map.of("C", 0.25, "D", 0.5, "F", 1.0), null),
            Scheme.of("KOA RN73H", "^RN73H(?<size>1H|1E|1J|2A|2B|2E)[TG]" + KOA_PACK + "(?<val>\\d{4}|\\d+R\\d*|R\\d+)(?<tol>[ABCDF])(?<tcr>05|10|25|50|100)$",
                    KOA_SIZES, Map.of("A", 0.05, "B", 0.1, "C", 0.25, "D", 0.5, "F", 1.0),
                    Map.of("05", 5.0, "10", 10.0, "25", 25.0, "50", 50.0, "100", 100.0)),

            // ROHM MCR01/MCR03/MCR10: packaging (EZP/MZP), tolerance, optional special code, value; 4 digits for D and F,
            // 3 digits for J. https://fscdn.rohm.com/en/products/databook/datasheet/passive/resistor/chip_resistor/mcr03-e.pdf
            // (and mcr01-e.pdf, mcr10-e.pdf), "Part No. Explanation". X (MCR03) = TCR 100 ppm. The sheets do not give the
            // inch size, so the size is the series code.
            Scheme.of("ROHM MCR", "^(?<size>MCR(?:01|03|10))(?:EZP|MZP)(?<tol>[DF])[LX]?(?<val>\\d{4}|\\d+R\\d*|R\\d+)$",
                    SAME, Map.of("D", 0.5, "F", 1.0), null),
            Scheme.of("ROHM MCR J", "^(?<size>MCR(?:01|03|10))(?:EZP|MZP)(?<tol>J)(?<val>\\d{3}|\\d+R\\d*|R\\d+)$",
                    SAME, Map.of("J", 5.0), null),

            // Bourns CR: case size, tolerance, TCR, value, packaging G or E, termination LF. Value of a 1 % part: 3 digits
            // plus a multiplier digit (4 digits); of a 5 % part 2 digits plus a multiplier digit (3 digits).
            Scheme.of("Bourns CR 1%", "^CR(?<size>01005|0201|0402|0603|0805|1206|2010|2512)-(?<tol>F)(?<tcr>[XWVZ/])-(?<val>\\d{4}|\\d{1,3}R\\d{1,2}|R\\d{2,3})[GE]LF$",
                    SAME, Map.of("F", 1.0), Map.of("X", 100.0, "W", 200.0, "V", 300.0, "Z", 400.0)),
            Scheme.of("Bourns CR 5%", "^CR(?<size>01005|0201|0402|0603|0805|1206|2010|2512)-(?<tol>J)(?<tcr>[XWVZ/])-(?<val>\\d{3}|\\d{1,2}R\\d|R\\d{2})[GE]LF$",
                    SAME, Map.of("J", 5.0), Map.of("X", 100.0, "W", 200.0, "V", 300.0, "Z", 400.0)),
            Scheme.of("Bourns CRM", "^CRM(?<size>2512)-(?<tol>[FJ])(?<tcr>[WX])-(?<val>R\\d{3}|\\d{3,4}|\\d{1,3}R\\d{1,2})ELF$",
                    SAME, Map.of("F", 1.0, "J", 5.0), Map.of("W", 200.0, "X", 100.0)),
            Scheme.of("Bourns CRA", "^CRA(?<size>2512)-(?<tol>[FJ])(?<tcr>Z)-(?<val>R\\d{3})ELF$",
                    SAME, Map.of("F", 1.0, "J", 5.0), Map.of("Z", 50.0)),

            // Stackpole RMCF/RMCP: series, size, tolerance, packaging T/G/B, 4-character value with the multiplier
            // letter as decimal point. Z = jumper has no tolerance. Datasheet revision 08/12/2013 (a copy on szlcsc.com),
            // https://atta.szlcsc.com/upload/public/pdf/source/20180629/C237801_B7DB01B3D2F6C1B2C1D6D7D6A1D2F6E6.pdf
            Scheme.of("Stackpole RMCF/RMCP", "^RM(?:CF|CP)(?<size>0201|0402|0603|0805|1206|1210|2010|2512)(?<tol>[FJ])[TGB](?<val>" + VAL_RKM + ")$",
                    SAME, Map.of("F", 1.0, "J", 5.0), null),

            // Walsin WR: size code, type code X or W, value, tolerance (P = jumper), packaging, termination L, special J
            // (J = automotive grade AEC-Q200 compliant, read from the same document's part number table).
            // https://www.farnell.com/datasheets/3744488.pdf (Walsin WR_J_V05, a distributor copy of the Walsin sheet)
            Scheme.of("Walsin WR", "^WR(?<size>10|12|08|06|04)[XW](?<val>\\d{3,4}|\\d+R\\d*|R\\d+)(?<tol>[FJP])[TQGD]L(?<auto>J)?$",
                    Map.of("10", "1210", "12", "1206", "08", "0805", "06", "0603", "04", "0402"),
                    Map.of("F", 1.0, "J", 5.0), null),

            // Kamaya RMC: size code, optional dash, value, tolerance F/G/J, packaging.
            // https://assets.sourcengine.com/datasheets/d93d5be0-ca8c-489f-97d4-a301ac83fd27.pdf (distributor copy)
            Scheme.of("Kamaya RMC", "^RMC(?<size>16S|16|10|18|14|12|01)-?(?<val>\\d{3,4}|\\d+R\\d*|R\\d+)(?<tol>[FGJ])(?:TH|TP|BA|T|B)$",
                    Map.of("16S", "0402", "16", "0603", "10", "0805", "18", "1206", "14", "1210", "12", "2010", "01", "2512"),
                    Map.of("F", 1.0, "G", 2.0, "J", 5.0), null),

            // Vishay TNPW e3 (doc 28758, 10-Apr-2026): size, 4-character value, tolerance, TCR, packaging ED/EA/EC, optional
            // 2-digit special. https://docs.rs-online.com/3272/A700000015009971.pdf (a distributor copy of vishay.com/docs/28758)
            Scheme.of("Vishay TNPW", "^TNPW(?<size>0201|0402|0603|0805|1206|1210)(?<val>" + VAL_RKM + ")(?<tol>[BDF])(?<tcr>[HEXY])(?:ED|EA|EC)(?:\\d{2}|0H)?$",
                    SAME, Map.of("B", 0.1, "D", 0.5, "F", 1.0), Map.of("H", 50.0, "E", 25.0, "X", 15.0, "Y", 10.0)),

            // Vishay MRS16/MRS25 (doc 28724, 07-Mar-16): type, 000, TCR C = 50 ppm, 3 digits plus a multiplier digit
            // (7 = 10^-3 ... 9 = 10^-1, 0 = 10^0 ... 6 = 10^6), tolerance F = 1 %, packaging RP/CT/C1, special 00.
            // https://docs.rs-online.com/b69a/A700000015807037.pdf (a distributor copy). Size = the series code.
            Scheme.of("Vishay MRS", "^(?<size>MRS(?:16|25))000(?<tcr>C)(?<val>\\d{4})(?<tol>F)(?:RP|CT|C1)(?:\\d{2})?$",
                    SAME, Map.of("F", 1.0), Map.of("C", 50.0)).withValue(m -> {
                String v = m.group("val");
                int multiplier = v.charAt(3) - '0';
                int exponent = multiplier >= 7 ? multiplier - 10 : multiplier;
                return OptionalDouble.of(Integer.parseInt(v.substring(0, 3)) * Math.pow(10, exponent));
            }),

            // Vishay PTN (doc 60026, 05-Aug-2025): case, TCR, value (3 digits plus zeros, R = decimal point), tolerance,
            // termination B/G/S, packaging. https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/PTN_SMD-Resistor-High-Precision-Series_(VISHAY).pdf
            Scheme.of("Vishay PTN", "^PTN(?<size>0402|0502|0505|0603|0805|1005|1010|1206|1505|2208|2010|2512)(?<tcr>[DEHKLY])(?<val>\\d{4}|\\d+R\\d*|R\\d+)(?<tol>[ABDFGJ])(?<term>[BGS])(?:BS|W0|WS|WI|WP|T0|T1|T3|T5|TF|TS|TI|TP)$",
                    SAME, Map.of("A", 0.05, "B", 0.1, "D", 0.5, "F", 1.0, "G", 2.0, "J", 5.0),
                    Map.of("D", 15.0, "E", 25.0, "H", 50.0, "K", 100.0, "L", 200.0, "Y", 10.0)),

            // Panasonic ERA thin film: size/power, TCR, tolerance, value (3 or 4 figures), packaging C/X/V.
            // https://industrial.panasonic.com/cdbs/www-data/pdf/RDM0000/AOA0000C307.pdf ("Explanation of part numbers")
            Scheme.of("Panasonic ERA", "^ERA-?(?<size>1A|2A|3A|6A|8A)(?<tcr>[RPEHK])(?<tol>[WBCD])(?<val>\\d{3,4}|\\d+R\\d*|R\\d+)[CXV]$",
                    Map.of("1A", "0201", "2A", "0402", "3A", "0603", "6A", "0805", "8A", "1206"),
                    Map.of("W", 0.05, "B", 0.1, "C", 0.25, "D", 0.5),
                    Map.of("R", 10.0, "P", 15.0, "E", 25.0, "H", 50.0, "K", 100.0)),

            // Susumu RG: size, TCR, value (3 digits E24 or 4 digits E96), tolerance, packaging T5/T10.
            Scheme.of("Susumu RG", "^RG(?<size>0603|1005|1608|2012|3216)(?<tcr>[VNPQR])-(?<val>\\d{3,4}|\\d+R\\d*|R\\d+)-(?<tol>[WBD])-(?:T5|T10)$",
                    SUSUMU_SIZES, Map.of("W", 0.05, "B", 0.1, "D", 0.5),
                    Map.of("V", 5.0, "N", 10.0, "P", 25.0, "Q", 50.0, "R", 100.0)),

            // Yageo RT thin film (the 25-May-2004 datasheet, V.1; the current revision was not readable):
            // size, tolerance, R paper / K embossed, TCR, reel 07/13, value, L lead-free.
            // https://mm.digikey.com/Volume0/opasdata/d220001/medias/docus/968/RT.pdf
            Scheme.of("Yageo RT", "^RT(?<size>0201|0402|0603|0805|1206|1210|2010|2512)(?<tol>[LWBCDF])[RK](?<tcr>[BCDE])(?:07|13)(?<val>" + VAL_RKM + ")L$",
                    SAME, Map.of("L", 0.01, "W", 0.05, "B", 0.1, "C", 0.25, "D", 0.5, "F", 1.0),
                    Map.of("B", 10.0, "C", 15.0, "D", 25.0, "E", 50.0)));

    private ResistorValueExtractor() {
    }

    /** Resistance in ohms from a part number or a bare RKM value, or empty if the format is not recognised. */
    public static OptionalDouble ohms(String input) {
        String s = clean(input);
        if (s == null) {
            return OptionalDouble.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.matches()) {
            return decode(m.group("val") != null ? m.group("val") : m.group("jump"));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return decode(m.group(3));
        }
        Optional<Erj> erj = erj(s);
        if (erj.isPresent()) {
            return decode(erj.get().value());
        }
        if (BARE_RKM.matcher(s).matches()) {
            return decode(s);
        }
        for (Scheme scheme : SCHEMES) {
            m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return scheme.value(m);
            }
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
     *   <li>Panasonic ERJ: D = 0.5 % (series 1R/2R/3R/6R), F = 1 % (XGN, 1GN, 1GJ, 2RC, 2RK, 3EK, 6EN, 8EN, 14N, 12N,
     *       12S, 1TN), J = 5 % (XGN, 1GN, 1GJ, 2GE, 3GE, 6GE, 8GE, 14, 12, 12Z, 1T); only for those series and letter
     *       combinations ({@link #ERJ_ENTRIES}). A jumper has none.
     *       https://docs.rs-online.com/7dc0/A700000015191638.pdf (D, F) and
     *       https://www.farnell.com/datasheets/3928847.pdf (J), "Explanation of part numbers".</li>
     * </ul>
     */
    public static OptionalDouble tolerancePercent(String input) {
        String s = clean(input);
        if (s == null) {
            return OptionalDouble.empty();
        }
        // A 0 ohm jumper has no tolerance, whatever letter its part number carries
        OptionalDouble value = ohms(input);
        if (value.isPresent() && value.getAsDouble() == 0.0) {
            return OptionalDouble.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.matches()) {
            // The jumper (0000, Z) has no tolerance
            return m.group("tol") == null ? OptionalDouble.empty() : lookup(VISHAY_TOLERANCE, m.group("tol"));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return lookup(YAGEO_TOLERANCE, m.group("tol"));
        }
        Optional<Erj> erj = erj(s);
        if (erj.isPresent()) {
            return erj.get().tolerance();
        }
        for (Scheme scheme : SCHEMES) {
            m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return scheme.tolerance(m);
            }
        }
        return OptionalDouble.empty();
    }

    /**
     * Temperature coefficient (the largest deviation) in ppm per kelvin, from the TCR code of the part number, or
     * empty. Only the vendors whose numbering document lists a TCR code are read (see {@link #SCHEMES} and Vishay
     * CRCW: K = 100, N = 200 ppm/K, doc 20035); the Yageo RC and Panasonic ERJ schemes carry none, so they are empty.
     */
    public static OptionalDouble tcrPpm(String input) {
        String s = clean(input);
        if (s == null) {
            return OptionalDouble.empty();
        }
        Matcher crcw = VISHAY_CRCW.matcher(s);
        if (crcw.matches()) {
            return crcw.group("tcr") == null ? OptionalDouble.empty() : lookup(VISHAY_TCR, crcw.group("tcr"));
        }
        for (Scheme scheme : SCHEMES) {
            Matcher m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return scheme.tcr(m);
            }
        }
        return OptionalDouble.empty();
    }

    private static OptionalDouble lookup(Map<String, Double> table, String letter) {
        Double v = table.get(letter);
        return v == null ? OptionalDouble.empty() : OptionalDouble.of(v);
    }

    /**
     * Termination code of a Vishay PTN part number: B = wraparound Sn/Pb solder (Sn63) with nickel barrier,
     * G = wraparound gold over nickel, S = wraparound electroplated 100 % pure matte tin. Different terminations are
     * different parts (lead-bearing, gold, lead-free). Empty for every other part number: no other scheme here
     * reads one. "Global Part Number Information", PTN datasheet (doc 60026):
     * https://sy-dep-epc-lpc.web.cern.ch/components/datasheets/epc-lpc%20(converters)/PTN_SMD-Resistor-High-Precision-Series_(VISHAY).pdf
     */
    public static Optional<String> terminationCode(String input) {
        String s = clean(input);
        if (s == null) {
            return Optional.empty();
        }
        for (Scheme scheme : SCHEMES) {
            Matcher m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return Scheme.has(m, "term") ? Optional.of(m.group("term")) : Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * True for a Walsin WR part number with the trailing J, which the Walsin document defines as "Automotive grade
     * AEC Q200 compliant" (https://www.farnell.com/datasheets/3744488.pdf, part number table). No other scheme read
     * here carries an automotive grade code, so this is false for every other part number.
     */
    public static boolean automotiveGrade(String input) {
        String s = clean(input);
        if (s == null) {
            return false;
        }
        for (Scheme scheme : SCHEMES) {
            Matcher m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return Scheme.has(m, "auto") && m.group("auto") != null;
            }
        }
        return false;
    }

    /** Imperial case size (0402, 0603, ...) from a recognised part number, or empty. */
    public static Optional<String> caseSize(String input) {
        String s = clean(input);
        if (s == null) {
            return Optional.empty();
        }
        Matcher m = VISHAY_CRCW.matcher(s);
        if (m.matches()) {
            return Optional.of(m.group(1));
        }
        m = YAGEO_RC.matcher(s);
        if (m.matches()) {
            return Optional.of(m.group(1));
        }
        Optional<Erj> erj = erj(s);
        if (erj.isPresent()) {
            return Optional.of(erj.get().size());
        }
        for (Scheme scheme : SCHEMES) {
            m = scheme.pattern().matcher(s);
            if (m.matches()) {
                return scheme.size(m);
            }
        }
        return Optional.empty();
    }

    /** Upper-cased input without units or blanks. Null if empty or if it uses milli ("10m"), which is not decoded. */
    private static String clean(String input) {
        if (input == null) {
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.matches("\\d[\\d.]*m\\d*(?:ohms?|\u03a9)?")) {
            return null; // a bare value with a lower-case m after a digit is milli, not mega; upper-casing would give mega
        }
        String s = trimmed.toUpperCase(java.util.Locale.ROOT).replace("Ω", "").replace("OHMS", "").replace("OHM", "").replaceAll("\\s+", "");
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
            // Multiplier digits 0 to 6 are the ones the documents print (Vishay MRS doc 28724: 0 = 10^0 ... 6 = 10^6);
            // 7, 8 and 9 mean 10^-3 to 10^-1 in some schemes and are not defined in others: empty, not 10^7 to 10^9.
            if (code.charAt(code.length() - 1) > '6') {
                return OptionalDouble.empty();
            }
            int mantissaDigits = code.length() - 1;
            double mantissa = Double.parseDouble(code.substring(0, mantissaDigits));
            return OptionalDouble.of(mantissa * Math.pow(10, code.charAt(mantissaDigits) - '0'));
        }
        return OptionalDouble.empty();
    }
}
